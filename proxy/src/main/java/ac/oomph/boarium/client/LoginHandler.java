package ac.oomph.boarium.client;

import ac.oomph.boarium.protocol.BedrockVersions;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.EventLoop;
import org.cloudburstmc.netty.util.nethernet.TransportIdentityBinding;
import org.cloudburstmc.protocol.bedrock.BedrockServerSession;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.data.ExperimentData;
import org.cloudburstmc.protocol.bedrock.data.PacketCompressionAlgorithm;
import org.cloudburstmc.protocol.bedrock.data.auth.AuthType;
import org.cloudburstmc.protocol.bedrock.data.auth.CertificateChainPayload;
import org.cloudburstmc.protocol.bedrock.data.auth.TokenPayload;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacketHandler;
import org.cloudburstmc.protocol.bedrock.packet.ClientCacheStatusPacket;
import org.cloudburstmc.protocol.bedrock.packet.ClientToServerHandshakePacket;
import org.cloudburstmc.protocol.bedrock.packet.LoginPacket;
import org.cloudburstmc.protocol.bedrock.packet.NetworkSettingsPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayStatusPacket;
import org.cloudburstmc.protocol.bedrock.packet.RequestNetworkSettingsPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackChunkDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackChunkRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackClientResponsePacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackDataInfoPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackStackPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePacksInfoPacket;
import org.cloudburstmc.protocol.bedrock.packet.ServerToClientHandshakePacket;
import org.cloudburstmc.protocol.bedrock.util.ChainValidationResult;
import org.cloudburstmc.protocol.bedrock.util.EncryptionUtils;
import org.cloudburstmc.protocol.common.PacketSignal;

import java.security.KeyPair;
import java.security.PublicKey;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Logs a client in the way gophertunnel's listener does, which Spectrum uses: network settings, login, encryption (on RakNet only), then the resource packs.
 * Login packets that arrive out of that order disconnect the client.
 */
final class LoginHandler implements BedrockPacketHandler {
    private static final int COMPRESSION_THRESHOLD = 256;
    // gophertunnel's DefaultResourcePackChunkSize.
    private static final int CHUNK_SIZE = 128 * 1024;
    // gophertunnel's listener always lists these vanilla packs in ResourcePackStack (exemptedPacks in its conn.go).
    private static final List<ResourcePackStackPacket.Entry> EXEMPTED_PACKS = List.of(
            new ResourcePackStackPacket.Entry("b41c2785-c512-4a49-af56-3a87afd47c57", "1.21.30", ""),
            new ResourcePackStackPacket.Entry("a4df0cb3-17be-4163-88d7-fcf7002b935d", "1.21.20", ""),
            new ResourcePackStackPacket.Entry("d19adffe-a2e1-4b02-8436-ca4583368c89", "1.21.10", ""),
            new ResourcePackStackPacket.Entry("85d5603d-2824-4b21-8044-34f441f4fce1", "1.21.0", ""),
            new ResourcePackStackPacket.Entry("e977cd13-0a11-4618-96fb-03dfe9c43608", "1.20.60", ""),
            new ResourcePackStackPacket.Entry("0674721c-a0aa-41a1-9ba8-1ed33ea3e7ed", "1.20.50", ""),
            new ResourcePackStackPacket.Entry("0fba4063-dba1-4281-9b89-ff9390653530", "1.0.0", ""));

    // DOWNLOADING is while the client asks for the chunks of a pack, and RESOURCE_PACKS the rest of the exchange.
    private enum Step { NETWORK_SETTINGS, LOGIN, VERIFYING, HANDSHAKE, RESOURCE_PACKS, DOWNLOADING, DONE, FAILED }

    private static final Executor VERIFIER = Executors.newVirtualThreadPerTaskExecutor();

    private final BedrockServerSession session;
    private final boolean netherNet;
    private final boolean requireXbox;
    private final Duration loginTimeout;
    private final ResourcePacks packs;
    private final Consumer<ClientLogin> onLogin;

    private Step step = Step.NETWORK_SETTINGS;
    private Identity identity;
    private byte[] clientData;
    private boolean xboxAuthenticated;
    private boolean clientCacheSupported;
    private ScheduledFuture<?> timeout;
    // The packs the client asked for that it has not finished, the one it is downloading first, and where that one's next chunk starts.
    private final ArrayDeque<ResourcePack> downloads = new ArrayDeque<>();
    private int offset;
    private boolean waitingAfterChunk;
    private final ArrayDeque<BedrockPacket> held = new ArrayDeque<>();
    private int heldLimit;

    LoginHandler(BedrockServerSession session, boolean requireXbox, Duration timeout, ResourcePacks packs, Consumer<ClientLogin> onLogin) {
        this.session = session;
        this.netherNet = session.getPeer() instanceof NetherNetPeer;
        this.requireXbox = requireXbox;
        this.packs = packs;
        this.onLogin = onLogin;
        if (timeout.toMillis() < 1) {
            throw new IllegalArgumentException("login timeout must be at least 1 ms, got " + timeout);
        }
        this.loginTimeout = timeout;
        this.timeout = this.startTimeout();
    }

    private ScheduledFuture<?> startTimeout() {
        return this.session.getPeer().getChannel().eventLoop().schedule(() -> {
            if (this.step != Step.FAILED && this.session.isConnected()) {
                this.fail("disconnectionScreen.timeout");
            }
        }, this.loginTimeout.toMillis(), TimeUnit.MILLISECONDS);
    }

    @Override
    public void onDisconnect(CharSequence reason) {
        this.timeout.cancel(false);
        this.held.clear();
    }

    // Disconnecting takes Cloudburst a few seconds, so the step makes the rest of this handler ignore the client until then.
    // A null reason sends a Disconnect the client does not show.
    private PacketSignal fail(String reason) {
        this.step = Step.FAILED;
        this.timeout.cancel(false);
        this.held.clear();
        ClientDisconnect.disconnect(this.session, reason);
        return PacketSignal.HANDLED;
    }

    // gophertunnel reads nothing from the client while it waits after a chunk, so what the client sends meanwhile waits its turn here.
    @Override
    public PacketSignal handlePacket(BedrockPacket packet) {
        if (!this.waitingAfterChunk || this.step == Step.FAILED) {
            return packet.handle(this);
        }
        if (this.held.size() >= this.heldLimit) {
            return this.outOfOrder();
        }
        this.held.add(packet);
        return PacketSignal.HANDLED;
    }

    private PacketSignal outOfOrder() {
        return this.step == Step.FAILED ? PacketSignal.HANDLED : this.fail("disconnectionScreen.internalError.cantConnect");
    }

    // Called on the event loop when handling a packet from the client fails.
    void failOnError() {
        this.outOfOrder();
    }

    @Override
    public PacketSignal handle(RequestNetworkSettingsPacket packet) {
        if (this.step != Step.NETWORK_SETTINGS) {
            return this.outOfOrder();
        }

        int protocol = packet.getProtocolVersion();
        BedrockCodec codec = BedrockVersions.codec(protocol);
        if (codec == null) {
            PlayStatusPacket status = new PlayStatusPacket();
            status.setStatus(BedrockVersions.refusal(protocol));
            // Any codec will do here, since PlayStatus is the same in every version.
            this.session.setCodec(BedrockVersions.LATEST);
            this.session.sendPacketImmediately(status);
            // The PlayStatus already shows the client why, as gophertunnel does.
            return this.fail(null);
        }

        this.session.setCodec(codec);
        NetworkSettingsPacket settings = new NetworkSettingsPacket();
        settings.setCompressionAlgorithm(PacketCompressionAlgorithm.ZLIB);
        settings.setCompressionThreshold(COMPRESSION_THRESHOLD);
        this.session.sendPacketImmediately(settings);
        this.session.setCompression(PacketCompressionAlgorithm.ZLIB);
        this.step = Step.LOGIN;
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(LoginPacket packet) {
        if (this.step != Step.LOGIN) {
            return this.outOfOrder();
        }

        // The checks can fetch Mojang's keys over HTTPS, so they run off the event loop.
        // Login packets that arrive meanwhile, including any sent in the Login's own unencrypted batch, fail as out of order, so the handshake reply can only come after encryption is on.
        this.step = Step.VERIFYING;
        EventLoop loop = this.session.getPeer().getChannel().eventLoop();
        VERIFIER.execute(() -> {
            Verified verified;
            try {
                verified = this.verify(packet);
            } catch (Throwable t) {
                verified = null;
            }
            Verified result = verified;
            try {
                loop.execute(() -> this.finishLogin(result));
            } catch (RejectedExecutionException e) {
                // The event loop has shut down, and the connection with it.
            }
        });
        return PacketSignal.HANDLED;
    }

    private record Verified(Identity identity, byte[] clientData, boolean xboxSigned, PublicKey identityKey) {
    }

    private Verified verify(LoginPacket packet) throws Exception {
        assert !this.session.getPeer().getChannel().eventLoop().inEventLoop() : "login checks must not block the event loop";
        if (packet.getAuthPayload().getAuthType() == AuthType.GUEST) {
            throw new IllegalStateException("guest accounts cannot log in");
        }

        ChainValidationResult result = EncryptionUtils.validatePayload(packet.getAuthPayload());
        if (this.requireXbox && !result.signed()) {
            throw new IllegalStateException("not signed by Xbox Live");
        }
        long now = System.currentTimeMillis() / 1000;
        ChainValidationResult.IdentityData data = result.identityClaims().extraData;
        UUID uuid = data.identity;
        if (packet.getAuthPayload() instanceof CertificateChainPayload chain) {
            LoginChecks.checkChain(chain.getChain(), now);
        } else if (packet.getAuthPayload() instanceof TokenPayload token && token.getAuthType() == AuthType.SELF_SIGNED) {
            uuid = LoginChecks.checkSelfSignedToken(token.getToken(), now);
        }
        Identity identity = new Identity(Objects.requireNonNullElse(data.displayName, ""), uuid, Objects.requireNonNullElse(data.xuid, ""), Objects.requireNonNullElse(data.titleId, ""));
        LoginChecks.checkIdentity(identity, result.signed());

        PublicKey identityKey = result.identityClaims().parsedIdentityPublicKey();
        byte[] clientData = EncryptionUtils.verifyClientData(packet.getClientJwt(), identityKey);
        if (clientData == null) {
            throw new IllegalStateException("client data is not signed by the identity key");
        }
        // On RakNet the encryption handshake ties the login chain to the client. NetherNet has none, so the chain's key must be the one the client proved at signaling, or a copied chain could be replayed.
        if (this.netherNet) {
            Channel channel = this.session.getPeer().getChannel();
            String refusal = TransportIdentityBinding.mismatch(channel, identityKey);
            if (refusal != null) {
                throw new IllegalStateException(refusal);
            }
            // mismatch passes any channel that is not a NetherNetChildChannel.
            if (TransportIdentityBinding.state(channel) != TransportIdentityBinding.State.ACCEPTED) {
                throw new IllegalStateException("the transport identity binding was not accepted");
            }
        }
        return new Verified(identity, clientData, result.signed(), identityKey);
    }

    private void finishLogin(Verified verified) {
        assert this.session.getPeer().getChannel().eventLoop().inEventLoop() : "the session is only changed on its event loop";
        if (this.step != Step.VERIFYING || !this.session.isConnected()) {
            return;
        }
        if (verified == null) {
            this.fail("disconnectionScreen.notAuthenticated");
            return;
        }

        this.identity = verified.identity();
        this.clientData = verified.clientData();
        this.xboxAuthenticated = verified.xboxSigned();
        // NetherNet gets no handshake: DTLS already encrypts it, and a client that got one would encrypt packets the proxy cannot read.
        if (this.netherNet) {
            this.startResourcePacks();
            return;
        }
        try {
            KeyPair serverKey = EncryptionUtils.createKeyPair();
            byte[] token = EncryptionUtils.generateRandomToken();
            ServerToClientHandshakePacket handshake = new ServerToClientHandshakePacket();
            handshake.setJwt(EncryptionUtils.createHandshakeJwt(serverKey, token));
            this.session.sendPacketImmediately(handshake);
            this.session.enableEncryption(EncryptionUtils.getSecretKey(serverKey.getPrivate(), verified.identityKey(), token));
        } catch (Exception e) {
            this.fail("disconnectionScreen.internalError.cantConnect");
            return;
        }
        this.step = Step.HANDSHAKE;
    }

    @Override
    public PacketSignal handle(ClientToServerHandshakePacket packet) {
        if (this.step != Step.HANDSHAKE) {
            return this.outOfOrder();
        }
        this.startResourcePacks();
        return PacketSignal.HANDLED;
    }

    private void startResourcePacks() {
        PlayStatusPacket status = new PlayStatusPacket();
        status.setStatus(PlayStatusPacket.Status.LOGIN_SUCCESS);
        this.session.sendPacket(status);

        ResourcePacksInfoPacket info = new ResourcePacksInfoPacket();
        info.setForcedToAccept(this.packs.required);
        info.setWorldTemplateId(new UUID(0, 0));
        info.setWorldTemplateVersion("");
        // gophertunnel's TexturePackInfo, which names the pack's own UUID as its content identity when it is encrypted.
        for (ResourcePack pack : this.packs.packs) {
            String contentId = pack.encrypted() ? pack.uuid().toString() : "";
            info.getResourcePackInfos().add(new ResourcePacksInfoPacket.Entry(pack.uuid(), pack.version(), pack.content().length, pack.contentKey(), "", contentId, false, false, false, ""));
        }
        this.session.sendPacket(info);
        this.step = Step.RESOURCE_PACKS;
    }

    @Override
    public PacketSignal handle(ClientCacheStatusPacket packet) {
        if (this.step == Step.FAILED) {
            return PacketSignal.HANDLED;
        }
        this.clientCacheSupported = packet.isSupported();
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(ResourcePackClientResponsePacket packet) {
        if (this.step != Step.RESOURCE_PACKS) {
            return this.outOfOrder();
        }

        switch (packet.getStatus()) {
            case SEND_PACKS -> {
                Map<UUID, ResourcePack> requested = new LinkedHashMap<>();
                for (String id : packet.getPackIds()) {
                    ResourcePack pack = this.pack(id);
                    if (pack == null) {
                        return this.fail("disconnectionScreen.resourcePack");
                    }
                    requested.put(pack.uuid(), pack);
                }
                if (requested.isEmpty()) {
                    return PacketSignal.HANDLED;
                }
                this.downloads.addAll(requested.values());
                // A client asks for at most the chunks of the packs it downloads, so holding more packets than those and a full batch is a flood.
                this.heldLimit = requested.values().stream().mapToInt(pack -> pack.chunkCount(CHUNK_SIZE)).sum() + ClientBatchDecoder.MAX_PACKETS;
                this.startDownload();
            }
            case HAVE_ALL_PACKS -> {
                ResourcePackStackPacket stack = new ResourcePackStackPacket();
                stack.setGameVersion(this.session.getCodec().getMinecraftVersion());
                stack.getExperiments().add(new ExperimentData("cameras", true));
                for (ResourcePack pack : this.packs.packs) {
                    stack.getResourcePacks().add(new ResourcePackStackPacket.Entry(pack.uuid().toString(), pack.version(), ""));
                }
                stack.getResourcePacks().addAll(EXEMPTED_PACKS);
                this.session.sendPacket(stack);
            }
            case COMPLETED -> {
                this.step = Step.DONE;
                this.timeout.cancel(false);
                this.onLogin.accept(new ClientLogin(this.session, this.identity, this.clientData, this.xboxAuthenticated, this.clientCacheSupported));
            }
            default -> this.fail("disconnectionScreen.resourcePack");
        }
        return PacketSignal.HANDLED;
    }

    // An id is uuid_version or a bare uuid, as gophertunnel's resourcePackQueue.Request takes it.
    private ResourcePack pack(String id) {
        int cut = id.indexOf('_');
        String uuid = cut < 0 ? id : id.substring(0, cut);
        String version = cut < 0 ? "" : id.substring(cut + 1);
        for (ResourcePack pack : this.packs.packs) {
            if (pack.uuid().toString().equals(uuid) && (version.isEmpty() || version.equals(pack.version()))) {
                return pack;
            }
        }
        return null;
    }

    // Packs go one at a time, as in gophertunnel: the client asks for each chunk of the first, and once it has the last one the next pack starts.
    private void startDownload() {
        ResourcePack pack = this.downloads.peek();
        if (pack == null) {
            this.step = Step.RESOURCE_PACKS;
            return;
        }
        ResourcePackDataInfoPacket info = new ResourcePackDataInfoPacket();
        info.setPackId(pack.uuid());
        info.setPackVersion(pack.version());
        info.setMaxChunkSize(CHUNK_SIZE);
        info.setChunkCount(pack.chunkCount(CHUNK_SIZE));
        info.setCompressedPackSize(pack.content().length);
        info.setHash(pack.sha256());
        info.setPremium(false);
        info.setType(pack.type());
        this.session.sendPacketImmediately(info);
        this.offset = 0;
        this.step = Step.DOWNLOADING;
    }

    @Override
    public PacketSignal handle(ResourcePackChunkRequestPacket packet) {
        if (this.step != Step.DOWNLOADING) {
            return this.outOfOrder();
        }
        ResourcePack pack = this.downloads.element();
        if (!pack.uuid().equals(packet.getPackId()) || (long) packet.getChunkIndex() * CHUNK_SIZE != this.offset) {
            return this.fail("disconnectionScreen.resourcePack");
        }
        int length = Math.min(CHUNK_SIZE, pack.content().length - this.offset);
        ResourcePackChunkDataPacket chunk = new ResourcePackChunkDataPacket();
        chunk.setPackId(packet.getPackId());
        chunk.setPackVersion(packet.getPackVersion());
        chunk.setChunkIndex(packet.getChunkIndex());
        chunk.setProgress(this.offset);
        chunk.setData(Unpooled.wrappedBuffer(pack.content(), this.offset, length));
        this.session.sendPacketImmediately(chunk);
        this.offset += length;
        if (this.offset == pack.content().length) {
            this.downloads.remove();
            this.startDownload();
        }
        // The login timeout counts from the last chunk, so a download of any size can finish, and one that stalls still times out.
        this.timeout.cancel(false);
        this.timeout = this.startTimeout();
        this.waitingAfterChunk = true;
        this.session.getPeer().getChannel().eventLoop().schedule(this::stopWaiting, this.packs.chunkDelay.toMillis(), TimeUnit.MILLISECONDS);
        return PacketSignal.HANDLED;
    }

    private void stopWaiting() {
        this.waitingAfterChunk = false;
        while (!this.waitingAfterChunk && this.step != Step.FAILED && this.session.isConnected() && !this.held.isEmpty()) {
            BedrockPacket packet = this.held.remove();
            try {
                this.session.getPacketHandler().handlePacket(packet);
            } catch (RuntimeException e) {
                this.failOnError();
            }
        }
    }
}
