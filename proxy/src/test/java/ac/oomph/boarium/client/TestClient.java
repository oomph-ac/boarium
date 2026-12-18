package ac.oomph.boarium.client;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.socket.nio.NioDatagramChannel;
import org.cloudburstmc.netty.channel.nethernet.NetherNetChannelFactory;
import org.cloudburstmc.netty.channel.nethernet.config.NetherChannelOption;
import org.cloudburstmc.netty.channel.nethernet.signaling.HttpSignalingSettings;
import org.cloudburstmc.netty.channel.nethernet.signaling.NetherNetClientSignaling;
import org.cloudburstmc.netty.channel.nethernet.signaling.NetherNetDiscoverySignaling;
import org.cloudburstmc.netty.channel.nethernet.signaling.NetherNetHTTPClientSignaling;
import org.cloudburstmc.netty.channel.raknet.RakChannelFactory;
import org.cloudburstmc.netty.channel.raknet.config.RakChannelOption;
import org.cloudburstmc.netty.util.nethernet.OperatorIdentity;
import org.cloudburstmc.netty.util.nethernet.TokenTrust;
import org.cloudburstmc.protocol.bedrock.BedrockClientSession;
import org.cloudburstmc.protocol.bedrock.BedrockPeer;
import org.cloudburstmc.protocol.bedrock.PacketDirection;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.data.PacketCompressionAlgorithm;
import org.cloudburstmc.protocol.bedrock.data.auth.AuthType;
import org.cloudburstmc.protocol.bedrock.data.auth.CertificateChainPayload;
import org.cloudburstmc.protocol.bedrock.data.auth.TokenPayload;
import org.cloudburstmc.protocol.bedrock.netty.BedrockPacketWrapper;
import org.cloudburstmc.protocol.bedrock.netty.codec.compression.CompressionCodec;
import org.cloudburstmc.protocol.bedrock.netty.codec.packet.BedrockPacketCodec;
import org.cloudburstmc.protocol.bedrock.netty.codec.packet.BedrockPacketCodec_v3;
import org.cloudburstmc.protocol.bedrock.netty.initializer.BedrockChannelInitializer;
import org.cloudburstmc.protocol.bedrock.netty.initializer.BedrockClientInitializer;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacketHandler;
import org.cloudburstmc.protocol.bedrock.packet.ClientCacheStatusPacket;
import org.cloudburstmc.protocol.bedrock.packet.ClientToServerHandshakePacket;
import org.cloudburstmc.protocol.bedrock.packet.DisconnectPacket;
import org.cloudburstmc.protocol.bedrock.packet.LoginPacket;
import org.cloudburstmc.protocol.bedrock.packet.NetworkSettingsPacket;
import org.cloudburstmc.protocol.bedrock.packet.RequestNetworkSettingsPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackChunkDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackClientResponsePacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackStackPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePacksInfoPacket;
import org.cloudburstmc.protocol.bedrock.packet.ServerToClientHandshakePacket;
import org.cloudburstmc.protocol.bedrock.packet.SubClientLoginPacket;
import org.cloudburstmc.protocol.bedrock.util.EncryptionUtils;
import org.cloudburstmc.protocol.common.PacketSignal;
import org.cloudburstmc.protocol.common.util.VarInts;
import org.jose4j.json.JsonUtil;
import org.jose4j.jws.AlgorithmIdentifiers;
import org.jose4j.jws.JsonWebSignature;
import org.jose4j.jwx.HeaderParameterNames;
import org.jose4j.lang.JoseException;

import java.net.InetSocketAddress;
import java.security.KeyPair;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * A Bedrock client for tests that logs in with an offline identity it signs itself, the way a client without Xbox Live does.
 * Every packet it receives is also put in {@link #received}.
 */
public final class TestClient {
    public static final HttpSignalingSettings PLAIN_HTTP = HttpSignalingSettings.DEFAULT.withScheme(HttpSignalingSettings.Scheme.HTTP);

    final String name;
    final UUID identity = UUID.randomUUID();
    final KeyPair key = EncryptionUtils.createKeyPair();
    public final BlockingQueue<BedrockPacket> received = new LinkedBlockingQueue<>();
    public final CompletableFuture<BedrockClientSession> session = new CompletableFuture<>();
    public final CompletableFuture<Void> loginDone = new CompletableFuture<>();
    // The client data's DeviceOS: 7 is Windows.
    public int deviceOs = 7;
    // How many times RakNet asks to connect before it gives up on a server that refuses it; 10 is the RakNet library's default.
    public int maxConnectionAttempts = 10;

    // Knobs for tests of logins the proxy must turn away.
    KeyPair chainSigner = this.key;
    KeyPair clientDataSigner = this.key;
    long chainLifetimeSeconds = 3600;
    AuthType authType = AuthType.SELF_SIGNED;
    final Map<String, Object> chainClaims = new HashMap<>();
    final Map<String, Object> identityClaims = new HashMap<>();
    boolean loginInOneUnencryptedBatch;
    boolean sendNetworkSettingsRequest = true;
    boolean sendBrokenLogin;
    boolean sendSubClientPacket;
    // When set, the client logs in with a self-signed token holding tokenClaims, as the game does, instead of a one-entry chain.
    boolean sendToken;
    // The compression the client uses after network settings; null uses the one the server picked.
    PacketCompressionAlgorithm compression;
    // When above 0, the client sends this many ClientCacheStatus packets in one batch before its login.
    int packetsBeforeLogin;
    boolean sendEmptyPacket;
    // When false, the client does not answer ResourcePacksInfo, and the test plays the pack exchange itself.
    boolean answerPacksInfo = true;
    final Map<String, Object> tokenClaims = new HashMap<>();

    private final BedrockCodec codec;
    private final int protocolVersion;

    public TestClient(String name, BedrockCodec codec, int protocolVersion) {
        this.name = name;
        this.codec = codec;
        this.protocolVersion = protocolVersion;
        long now = System.currentTimeMillis() / 1000;
        this.tokenClaims.putAll(Map.of(
                "cpk", Base64.getEncoder().encodeToString(this.key.getPublic().getEncoded()),
                "xname", name,
                "leguuid", this.identity.toString(),
                "aud", "api://auth-minecraft-services/multiplayer",
                "nbf", now - 3600,
                "exp", now + 3600));
    }

    /**
     * Waits for the next received packet of {@code type}, dropping the packets before it.
     */
    public <T extends BedrockPacket> T await(Class<T> type) throws InterruptedException {
        while (true) {
            BedrockPacket packet = this.received.poll(10, TimeUnit.SECONDS);
            if (packet == null) {
                throw new IllegalStateException("no " + type.getSimpleName() + " within 10 seconds");
            }
            if (type.isInstance(packet)) {
                return type.cast(packet);
            }
        }
    }

    // A Login (ID 1) cut short after its first byte, sent as ready-made bytes, which the proxy cannot read.
    public static void sendBrokenPacket(BedrockClientSession session) {
        ByteBuf broken = Unpooled.buffer();
        VarInts.writeUnsignedInt(broken, 1);
        broken.writeByte(1);
        session.getPeer().sendPacket(BedrockPacketWrapper.create(1, 0, 0, null, broken));
    }

    public Channel connect(EventLoopGroup group, InetSocketAddress address) {
        return new Bootstrap()
                .group(group)
                .channelFactory(RakChannelFactory.client(NioDatagramChannel.class))
                // Bedrock clients use RakNet protocol 11.
                .option(RakChannelOption.RAK_PROTOCOL_VERSION, 11)
                .option(RakChannelOption.RAK_MAX_CONNECTION_ATTEMPTS, this.maxConnectionAttempts)
                .handler(new BedrockClientInitializer() {
                    @Override
                    protected void initSession(BedrockClientSession session) {
                        TestClient.this.start(session);
                    }
                })
                // Binds to a free port on the target's address first, since letting connect pick the port can fail on macOS with "Address already in use".
                .connect(address, new InetSocketAddress(address.getAddress(), 0))
                .addListener(connected -> {
                    if (!connected.isSuccess()) {
                        this.loginDone.completeExceptionally(new IllegalStateException("could not connect: " + connected.cause(), connected.cause()));
                    }
                })
                .channel();
    }

    /**
     * Connects over NetherNet, through LAN discovery signaling, with the client's pipeline built as NetherNetInitializer builds the proxy's.
     * {@code signalingIdentity} is the identity the offer carries, or null for an offer without one.
     */
    public Channel connectNetherNet(EventLoopGroup group, InetSocketAddress address, OperatorIdentity signalingIdentity, TokenTrust serverTrust) {
        return this.connectNetherNet(group, address, signalingIdentity, serverTrust, new NetherNetDiscoverySignaling());
    }

    /**
     * Joins by address over NetherNet as the game does, through plain HTTP signaling on the address's TCP port, with an offer that carries the client's own key.
     */
    public Channel joinByAddress(EventLoopGroup group, InetSocketAddress address) throws JoseException {
        return this.joinByAddress(group, address, PLAIN_HTTP);
    }

    /**
     * Joins by address over NetherNet with the given signaling settings, such as HTTPS with a certificate the test trusts.
     */
    public Channel joinByAddress(EventLoopGroup group, InetSocketAddress address, HttpSignalingSettings signaling) throws JoseException {
        return this.joinByAddress(group, address, this.signalingIdentity(), signaling);
    }

    /**
     * Joins by address over plain HTTP signaling, as the game does once it has pinned a server's key: the join fails unless the server's answer is signed with a key {@code serverTrust} holds.
     */
    public Channel joinByAddress(EventLoopGroup group, InetSocketAddress address, TokenTrust serverTrust) throws JoseException {
        return this.connectNetherNet(group, address, this.signalingIdentity(), serverTrust, new NetherNetHTTPClientSignaling(PLAIN_HTTP));
    }

    private OperatorIdentity signalingIdentity() throws JoseException {
        return new OperatorIdentity(this.key.getPrivate(), this.key.getPublic(), null, "boarium-test").forPlayer("", this.name);
    }

    // signalingIdentity is null for an offer without one.
    Channel joinByAddress(EventLoopGroup group, InetSocketAddress address, OperatorIdentity signalingIdentity, HttpSignalingSettings signaling) {
        return this.connectNetherNet(group, address, signalingIdentity, null, new NetherNetHTTPClientSignaling(signaling));
    }

    // Joins over the given plain HTTP signaling, such as one that keeps the server's answer for the test to read.
    Channel joinByAddress(EventLoopGroup group, InetSocketAddress address, NetherNetHTTPClientSignaling signaling) throws JoseException {
        return this.connectNetherNet(group, address, this.signalingIdentity(), null, signaling);
    }

    // A null serverTrust leaves the server's answer unchecked.
    private Channel connectNetherNet(EventLoopGroup group, InetSocketAddress address, OperatorIdentity signalingIdentity, TokenTrust serverTrust, NetherNetClientSignaling signaling) {
        Bootstrap bootstrap = new Bootstrap()
                .group(group)
                .channelFactory(NetherNetChannelFactory.client(signaling))
                .handler(new BedrockClientInitializer() {
                    @Override
                    protected void preInitChannel(Channel channel) {
                        channel.attr(PacketDirection.ATTRIBUTE).set(PacketDirection.SERVER_BOUND);
                        channel.pipeline()
                                .addLast(NetherNetFrameCodec.NAME, NetherNetFrameCodec.INSTANCE)
                                .addLast(CompressionCodec.NAME, new CompressionCodec(BedrockChannelInitializer.getCompression(PacketCompressionAlgorithm.ZLIB, NetherNetPeer.RAK_VERSION, true), false));
                    }

                    @Override
                    protected void initPacketCodec(Channel channel) {
                        channel.pipeline().addLast(BedrockPacketCodec.NAME, new BedrockPacketCodec_v3());
                    }

                    @Override
                    protected BedrockPeer createPeer(Channel channel) {
                        return new NetherNetPeer(channel, this::createSession);
                    }

                    @Override
                    protected void initSession(BedrockClientSession session) {
                        TestClient.this.start(session);
                    }
                });
        if (signalingIdentity != null) {
            bootstrap.option(NetherChannelOption.NETHER_CLIENT_IDENTITY, signalingIdentity);
        }
        if (serverTrust != null) {
            bootstrap.option(NetherChannelOption.NETHER_CLIENT_SERVER_TRUST, serverTrust);
        }
        return bootstrap.connect(address)
                .addListener(connected -> {
                    if (!connected.isSuccess()) {
                        this.loginDone.completeExceptionally(new IllegalStateException("could not connect: " + connected.cause(), connected.cause()));
                    }
                })
                .channel();
    }

    private void start(BedrockClientSession session) {
        session.setCodec(this.codec);
        session.setPacketHandler(new Handler(session));
        if (this.sendNetworkSettingsRequest) {
            RequestNetworkSettingsPacket request = new RequestNetworkSettingsPacket();
            request.setProtocolVersion(this.protocolVersion);
            session.sendPacketImmediately(request);
        }
        this.session.complete(session);
    }

    private String sign(Map<String, Object> claims, KeyPair signer) throws Exception {
        JsonWebSignature jws = new JsonWebSignature();
        jws.setAlgorithmHeaderValue(AlgorithmIdentifiers.ECDSA_USING_P384_CURVE_AND_SHA384);
        jws.setHeader(HeaderParameterNames.X509_URL, Base64.getEncoder().encodeToString(this.key.getPublic().getEncoded()));
        jws.setPayload(JsonUtil.toJson(claims));
        jws.setKey(signer.getPrivate());
        return jws.getCompactSerialization();
    }

    LoginPacket login() throws Exception {
        long now = System.currentTimeMillis() / 1000;
        Map<String, Object> extraData = new HashMap<>(Map.of("displayName", this.name, "identity", this.identity.toString(), "XUID", ""));
        extraData.putAll(this.identityClaims);
        Map<String, Object> claims = new HashMap<>(Map.of(
                "extraData", extraData,
                "identityPublicKey", Base64.getEncoder().encodeToString(this.key.getPublic().getEncoded()),
                "nbf", now - this.chainLifetimeSeconds,
                "exp", now + this.chainLifetimeSeconds));
        claims.putAll(this.chainClaims);
        String chain = this.sign(claims, this.chainSigner);
        LoginPacket login = new LoginPacket();
        login.setProtocolVersion(this.protocolVersion);
        login.setAuthPayload(this.sendToken ? new TokenPayload(this.sign(this.tokenClaims, this.chainSigner), this.authType) : new CertificateChainPayload(List.of(chain), this.authType));
        login.setClientJwt(this.sign(Map.of("ThirdPartyName", this.name, "DeviceOS", this.deviceOs, "GameVersion", this.codec.getMinecraftVersion()), this.clientDataSigner));
        return login;
    }

    private final class Handler implements BedrockPacketHandler {
        private final BedrockClientSession session;

        Handler(BedrockClientSession session) {
            this.session = session;
        }

        @Override
        public PacketSignal handlePacket(BedrockPacket packet) {
            // Cloudburst frees a chunk's data once the packet is handled, so the test gets a copy.
            if (packet instanceof ResourcePackChunkDataPacket chunk) {
                ResourcePackChunkDataPacket copy = new ResourcePackChunkDataPacket();
                copy.setPackId(chunk.getPackId());
                copy.setPackVersion(chunk.getPackVersion());
                copy.setChunkIndex(chunk.getChunkIndex());
                copy.setProgress(chunk.getProgress());
                copy.setData(Unpooled.copiedBuffer(chunk.getData()));
                TestClient.this.received.add(copy);
            } else {
                TestClient.this.received.add(packet);
            }
            return BedrockPacketHandler.super.handlePacket(packet);
        }

        @Override
        public PacketSignal handle(NetworkSettingsPacket packet) {
            this.session.setCompression(TestClient.this.compression != null ? TestClient.this.compression : packet.getCompressionAlgorithm());
            try {
                if (TestClient.this.packetsBeforeLogin > 0) {
                    ClientCacheStatusPacket[] packets = new ClientCacheStatusPacket[TestClient.this.packetsBeforeLogin];
                    for (int i = 0; i < packets.length; i++) {
                        packets[i] = new ClientCacheStatusPacket();
                        packets[i].setSupported(true);
                    }
                    this.session.getPeer().sendPacketsImmediately(0, 0, packets);
                }
                if (TestClient.this.sendEmptyPacket) {
                    this.session.getPeer().getChannel().writeAndFlush(BedrockPacketWrapper.create(0, 0, 0, null, Unpooled.buffer()));
                }
                if (TestClient.this.sendSubClientPacket) {
                    // Cloudburst only opens a second player's session with its SubClientLogin.
                    LoginPacket login = TestClient.this.login();
                    SubClientLoginPacket subLogin = new SubClientLoginPacket();
                    subLogin.setAuthPayload(login.getAuthPayload());
                    subLogin.setClientJwt(login.getClientJwt());
                    this.session.getPeer().sendPacketImmediately(0, 1, subLogin);
                    ClientCacheStatusPacket cache = new ClientCacheStatusPacket();
                    cache.setSupported(true);
                    this.session.getPeer().sendPacketImmediately(0, 1, cache);
                }
                if (TestClient.this.sendBrokenLogin) {
                    TestClient.sendBrokenPacket(this.session);
                } else if (TestClient.this.loginInOneUnencryptedBatch) {
                    ResourcePackClientResponsePacket havePacks = new ResourcePackClientResponsePacket();
                    havePacks.setStatus(ResourcePackClientResponsePacket.Status.HAVE_ALL_PACKS);
                    ResourcePackClientResponsePacket completed = new ResourcePackClientResponsePacket();
                    completed.setStatus(ResourcePackClientResponsePacket.Status.COMPLETED);
                    this.session.getPeer().sendPacketsImmediately(0, 0, TestClient.this.login(), new ClientToServerHandshakePacket(), havePacks, completed);
                } else {
                    this.session.sendPacketImmediately(TestClient.this.login());
                }
            } catch (Exception e) {
                TestClient.this.loginDone.completeExceptionally(e);
            }
            return PacketSignal.HANDLED;
        }

        @Override
        public PacketSignal handle(ServerToClientHandshakePacket packet) {
            try {
                JsonWebSignature jws = new JsonWebSignature();
                jws.setCompactSerialization(packet.getJwt());
                byte[] salt = Base64.getDecoder().decode((String) JsonUtil.parseJson(jws.getUnverifiedPayload()).get("salt"));
                this.session.enableEncryption(EncryptionUtils.getSecretKey(TestClient.this.key.getPrivate(), EncryptionUtils.parseKey(jws.getHeader(HeaderParameterNames.X509_URL)), salt));
                this.session.sendPacketImmediately(new ClientToServerHandshakePacket());
            } catch (Exception e) {
                TestClient.this.loginDone.completeExceptionally(e);
            }
            return PacketSignal.HANDLED;
        }

        @Override
        public PacketSignal handle(ResourcePacksInfoPacket packet) {
            if (!TestClient.this.answerPacksInfo) {
                return PacketSignal.HANDLED;
            }
            ClientCacheStatusPacket cache = new ClientCacheStatusPacket();
            cache.setSupported(true);
            this.session.sendPacket(cache);
            ResourcePackClientResponsePacket response = new ResourcePackClientResponsePacket();
            response.setStatus(ResourcePackClientResponsePacket.Status.HAVE_ALL_PACKS);
            this.session.sendPacket(response);
            return PacketSignal.HANDLED;
        }

        @Override
        public PacketSignal handle(ResourcePackStackPacket packet) {
            ResourcePackClientResponsePacket response = new ResourcePackClientResponsePacket();
            response.setStatus(ResourcePackClientResponsePacket.Status.COMPLETED);
            this.session.sendPacket(response);
            TestClient.this.loginDone.complete(null);
            return PacketSignal.HANDLED;
        }

        @Override
        public PacketSignal handle(DisconnectPacket packet) {
            TestClient.this.loginDone.completeExceptionally(new IllegalStateException("disconnected: " + packet.getKickMessage()));
            return PacketSignal.HANDLED;
        }

        @Override
        public void onDisconnect(CharSequence reason) {
            TestClient.this.loginDone.completeExceptionally(new IllegalStateException("disconnected: " + reason));
        }
    }
}
