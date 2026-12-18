package ac.oomph.boarium.client;

import io.netty.buffer.ByteBufUtil;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import org.cloudburstmc.protocol.bedrock.BedrockPong;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v1001.Bedrock_v1001;
import org.cloudburstmc.protocol.bedrock.data.ResourcePackType;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacketHandler;
import org.cloudburstmc.protocol.bedrock.packet.ClientCacheStatusPacket;
import org.cloudburstmc.protocol.bedrock.packet.DisconnectPacket;
import org.cloudburstmc.protocol.bedrock.packet.RequestChunkRadiusPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackChunkDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackChunkRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackClientResponsePacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackDataInfoPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackStackPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePacksInfoPacket;
import org.cloudburstmc.protocol.common.PacketSignal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static ac.oomph.boarium.client.ResourcePackTest.OTHER;
import static ac.oomph.boarium.client.ResourcePackTest.PACK;
import static ac.oomph.boarium.client.ResourcePackTest.manifest;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResourcePackLoginTest {
    private static final BedrockCodec CODEC = Bedrock_v1001.CODEC;
    private static final int CHUNK = 128 * 1024;

    @TempDir
    Path folder;
    private EventLoopGroup group;
    private ClientListener listener;
    private final CompletableFuture<ClientLogin> login = new CompletableFuture<>();

    @BeforeEach
    void setUp() {
        this.group = new NioEventLoopGroup(2);
    }

    @AfterEach
    void tearDown() {
        if (this.listener != null) {
            this.listener.close().syncUninterruptibly();
        }
        this.group.shutdownGracefully(0, 0, TimeUnit.SECONDS).syncUninterruptibly();
    }

    // A pack of the given size near enough, made of bytes that do not compress, so that its chunks can be counted.
    private byte[] writePack(String file, UUID uuid, String version, int size) throws Exception {
        byte[] noise = new byte[size];
        new Random(size).nextBytes(noise);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
            zip.putNextEntry(new ZipEntry("manifest.json"));
            zip.write(manifest(uuid, version, "resources").getBytes(StandardCharsets.UTF_8));
            zip.putNextEntry(new ZipEntry("textures/noise.png"));
            zip.write(noise);
        }
        Files.write(this.folder.resolve(file), bytes.toByteArray());
        return bytes.toByteArray();
    }

    private void listen(boolean required, Map<UUID, String> keys, Duration chunkDelay, Duration loginTimeout) throws Exception {
        ResourcePacks loaded = ResourcePacks.load(this.folder, required, keys);
        BedrockPong pong = new BedrockPong().edition("MCPE").motd("boarium").subMotd("test").protocolVersion(CODEC.getProtocolVersion()).version(CODEC.getMinecraftVersion()).gameType("Survival").playerCount(0).maximumPlayerCount(10);
        this.listener = ClientListener.bind(this.group, new ClientListener.RakNetSettings(new InetSocketAddress("127.0.0.1", 0)), null, pong, false, loginTimeout, new ResourcePacks(loaded.packs, loaded.required, chunkDelay),
                this.login::complete);
    }

    private void listen(Duration chunkDelay) throws Exception {
        this.listen(false, Map.of(), chunkDelay, Duration.ofMinutes(1));
    }

    // A client that stops at ResourcePacksInfo, for the test to play the pack exchange.
    private TestClient connect() {
        TestClient client = new TestClient("Tester", CODEC, CODEC.getProtocolVersion());
        client.answerPacksInfo = false;
        client.connect(this.group, this.listener.rakNetAddress());
        return client;
    }

    private static void respond(TestClient client, ResourcePackClientResponsePacket.Status status, String... packIds) throws Exception {
        client.session.get().sendPacketImmediately(response(status, packIds));
    }

    private static ResourcePackClientResponsePacket response(ResourcePackClientResponsePacket.Status status, String... packIds) {
        ResourcePackClientResponsePacket response = new ResourcePackClientResponsePacket();
        response.setStatus(status);
        response.getPackIds().addAll(List.of(packIds));
        return response;
    }

    private static ResourcePackChunkRequestPacket chunkRequest(UUID pack, String version, int index) {
        ResourcePackChunkRequestPacket request = new ResourcePackChunkRequestPacket();
        request.setPackId(pack);
        request.setPackVersion(version);
        request.setChunkIndex(index);
        return request;
    }

    private static void send(TestClient client, BedrockPacket... packets) throws Exception {
        client.session.get().getPeer().sendPacketsImmediately(0, 0, packets);
    }

    // Asks for every chunk of the pack that info is about, one after the other, and returns the pack's bytes.
    private static byte[] download(TestClient client, ResourcePackDataInfoPacket info) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        for (int i = 0; i < info.getChunkCount(); i++) {
            send(client, chunkRequest(info.getPackId(), info.getPackVersion(), i));
            ResourcePackChunkDataPacket chunk = client.await(ResourcePackChunkDataPacket.class);
            assertEquals(info.getPackId(), chunk.getPackId());
            assertEquals(i, chunk.getChunkIndex());
            assertEquals(bytes.size(), chunk.getProgress());
            bytes.write(ByteBufUtil.getBytes(chunk.getData()));
        }
        return bytes.toByteArray();
    }

    @Test
    void listsThePacksInTheInfoAndTheStack() throws Exception {
        byte[] encrypted = this.writePack("a.zip", PACK, "[1, 2, 3]", 1000);
        byte[] plain = this.writePack("b.zip", OTHER, "\"2.0.0\"", 1000);
        this.listen(true, Map.of(PACK, "0123456789abcdef0123456789abcdef"), Duration.ZERO, Duration.ofMinutes(1));
        TestClient client = this.connect();

        ResourcePacksInfoPacket info = client.await(ResourcePacksInfoPacket.class);
        assertTrue(info.isForcedToAccept());
        assertEquals(List.of(
                new ResourcePacksInfoPacket.Entry(PACK, "1.2.3", encrypted.length, "0123456789abcdef0123456789abcdef", "", PACK.toString(), false, false, false, ""),
                new ResourcePacksInfoPacket.Entry(OTHER, "2.0.0", plain.length, "", "", "", false, false, false, "")), info.getResourcePackInfos());

        respond(client, ResourcePackClientResponsePacket.Status.HAVE_ALL_PACKS);
        List<ResourcePackStackPacket.Entry> stack = client.await(ResourcePackStackPacket.class).getResourcePacks();
        assertEquals(9, stack.size());
        assertEquals(new ResourcePackStackPacket.Entry(PACK.toString(), "1.2.3", ""), stack.get(0));
        assertEquals(new ResourcePackStackPacket.Entry(OTHER.toString(), "2.0.0", ""), stack.get(1));
        assertEquals("b41c2785-c512-4a49-af56-3a87afd47c57", stack.get(2).getPackId());
        client.loginDone.get(10, TimeUnit.SECONDS);
        this.login.get(10, TimeUnit.SECONDS);
    }

    @Test
    void sendsEveryChunkOfAPackOnRequest() throws Exception {
        byte[] file = this.writePack("pack.mcpack", PACK, "[1, 2, 3]", 300_000);
        this.listen(Duration.ZERO);
        TestClient client = this.connect();
        client.await(ResourcePacksInfoPacket.class);

        respond(client, ResourcePackClientResponsePacket.Status.SEND_PACKS, PACK + "_1.2.3");
        ResourcePackDataInfoPacket info = client.await(ResourcePackDataInfoPacket.class);
        assertEquals(PACK, info.getPackId());
        assertEquals("1.2.3", info.getPackVersion());
        assertEquals(CHUNK, info.getMaxChunkSize());
        assertEquals(3, info.getChunkCount());
        assertEquals(file.length, info.getCompressedPackSize());
        assertArrayEquals(MessageDigest.getInstance("SHA-256").digest(file), info.getHash());
        assertFalse(info.isPremium());
        assertEquals(ResourcePackType.RESOURCES, info.getType());
        assertArrayEquals(file, download(client, info));

        respond(client, ResourcePackClientResponsePacket.Status.HAVE_ALL_PACKS);
        assertEquals(PACK.toString(), client.await(ResourcePackStackPacket.class).getResourcePacks().getFirst().getPackId());
        client.loginDone.get(10, TimeUnit.SECONDS);
        this.login.get(10, TimeUnit.SECONDS);
    }

    // The ids name a pack by uuid_version or by its bare uuid; the packs come in the order the client asked for them.
    @Test
    void sendsThePacksOneAtATime() throws Exception {
        byte[] first = this.writePack("a.zip", PACK, "[1, 0, 0]", 200_000);
        byte[] second = this.writePack("b.zip", OTHER, "[2, 0, 0]", 1000);
        this.listen(Duration.ZERO);
        TestClient client = this.connect();
        client.await(ResourcePacksInfoPacket.class);

        respond(client, ResourcePackClientResponsePacket.Status.SEND_PACKS, OTHER.toString(), PACK + "_1.0.0", OTHER + "_2.0.0");
        ResourcePackDataInfoPacket info = client.await(ResourcePackDataInfoPacket.class);
        assertEquals(OTHER, info.getPackId());
        assertArrayEquals(second, download(client, info));
        info = client.await(ResourcePackDataInfoPacket.class);
        assertEquals(PACK, info.getPackId());
        assertEquals(2, info.getChunkCount());
        assertArrayEquals(first, download(client, info));

        respond(client, ResourcePackClientResponsePacket.Status.HAVE_ALL_PACKS);
        client.loginDone.get(10, TimeUnit.SECONDS);
        assertTrue(client.received.stream().noneMatch(ResourcePackDataInfoPacket.class::isInstance));
    }

    @Test
    void sendsNothingForAnEmptyRequest() throws Exception {
        this.writePack("pack.zip", PACK, "[1, 0, 0]", 1000);
        this.listen(Duration.ZERO);
        TestClient client = this.connect();
        client.await(ResourcePacksInfoPacket.class);

        respond(client, ResourcePackClientResponsePacket.Status.SEND_PACKS);
        respond(client, ResourcePackClientResponsePacket.Status.HAVE_ALL_PACKS);
        client.loginDone.get(10, TimeUnit.SECONDS);
        assertTrue(client.received.stream().noneMatch(ResourcePackDataInfoPacket.class::isInstance));
    }

    @Test
    void turnsAwayARequestForAPackItDoesNotHave() throws Exception {
        this.writePack("pack.zip", PACK, "[1, 0, 0]", 1000);
        this.listen(Duration.ZERO);
        for (String id : new String[]{OTHER.toString(), PACK + "_9.9.9", "not a uuid"}) {
            TestClient client = this.connect();
            client.await(ResourcePacksInfoPacket.class);
            respond(client, ResourcePackClientResponsePacket.Status.SEND_PACKS, PACK.toString(), id);
            assertEquals("disconnectionScreen.resourcePack", client.await(DisconnectPacket.class).getKickMessage(), id);
            assertTrue(client.received.stream().noneMatch(ResourcePackDataInfoPacket.class::isInstance), id);
        }
    }

    @Test
    void turnsAwayAChunkOutOfTurn() throws Exception {
        this.writePack("a.zip", PACK, "[1, 0, 0]", 300_000);
        this.writePack("b.zip", OTHER, "[1, 0, 0]", 1000);
        this.listen(Duration.ZERO);
        for (ResourcePackChunkRequestPacket wrong : List.of(chunkRequest(PACK, "1.0.0", 1), chunkRequest(PACK, "1.0.0", -1), chunkRequest(OTHER, "1.0.0", 0))) {
            TestClient client = this.connect();
            client.await(ResourcePacksInfoPacket.class);
            respond(client, ResourcePackClientResponsePacket.Status.SEND_PACKS, PACK.toString());
            client.await(ResourcePackDataInfoPacket.class);
            send(client, wrong);
            assertEquals("disconnectionScreen.resourcePack", client.await(DisconnectPacket.class).getKickMessage(), wrong.toString());
        }
        // The same chunk twice.
        TestClient client = this.connect();
        client.await(ResourcePacksInfoPacket.class);
        respond(client, ResourcePackClientResponsePacket.Status.SEND_PACKS, PACK.toString());
        client.await(ResourcePackDataInfoPacket.class);
        send(client, chunkRequest(PACK, "1.0.0", 0), chunkRequest(PACK, "1.0.0", 0));
        assertEquals(0, client.await(ResourcePackChunkDataPacket.class).getChunkIndex());
        assertEquals("disconnectionScreen.resourcePack", client.await(DisconnectPacket.class).getKickMessage());
    }

    @Test
    void turnsAwayAChunkRequestOutsideADownload() throws Exception {
        this.writePack("pack.zip", PACK, "[1, 0, 0]", 1000);
        this.listen(Duration.ZERO);
        TestClient before = this.connect();
        before.await(ResourcePacksInfoPacket.class);
        send(before, chunkRequest(PACK, "1.0.0", 0));
        assertEquals("disconnectionScreen.internalError.cantConnect", before.await(DisconnectPacket.class).getKickMessage());

        TestClient after = this.connect();
        after.await(ResourcePacksInfoPacket.class);
        respond(after, ResourcePackClientResponsePacket.Status.SEND_PACKS, PACK.toString());
        download(after, after.await(ResourcePackDataInfoPacket.class));
        send(after, chunkRequest(PACK, "1.0.0", 1));
        assertEquals("disconnectionScreen.internalError.cantConnect", after.await(DisconnectPacket.class).getKickMessage());
    }

    // gophertunnel waits after each chunk before it reads the client's next packet, which keeps the packets in order.
    @Test
    void waitsAfterEachChunk() throws Exception {
        this.writePack("pack.zip", PACK, "[1, 0, 0]", 300_000);
        this.listen(Duration.ofMillis(300));
        TestClient client = this.connect();
        client.await(ResourcePacksInfoPacket.class);
        respond(client, ResourcePackClientResponsePacket.Status.SEND_PACKS, PACK.toString());
        client.await(ResourcePackDataInfoPacket.class);

        long sent = System.nanoTime();
        // Every request at once, and the answer to the last chunk with them.
        send(client, chunkRequest(PACK, "1.0.0", 0), chunkRequest(PACK, "1.0.0", 1), chunkRequest(PACK, "1.0.0", 2), response(ResourcePackClientResponsePacket.Status.HAVE_ALL_PACKS));
        long[] arrived = new long[4];
        for (int i = 0; i < 3; i++) {
            assertEquals(i, client.await(ResourcePackChunkDataPacket.class).getChunkIndex());
            arrived[i] = System.nanoTime();
        }
        client.await(ResourcePackStackPacket.class);
        arrived[3] = System.nanoTime();
        // RakNet can deliver one packet late and the next on time, so each gap is checked loosely.
        for (int i = 1; i < 4; i++) {
            long gap = TimeUnit.NANOSECONDS.toMillis(arrived[i] - arrived[i - 1]);
            assertTrue(gap >= 150, "packet " + i + " came " + gap + " ms after the one before");
        }
        long total = TimeUnit.NANOSECONDS.toMillis(arrived[3] - sent);
        assertTrue(total >= 900, "the stack came " + total + " ms after the requests");
        client.loginDone.get(10, TimeUnit.SECONDS);
    }

    // A packet held in the wait after a chunk and sent after COMPLETED goes to the handler the session has by then, as it would have had it not been held.
    @Test
    void handsAPacketHeldPastTheLoginToTheSessionsHandler() throws Exception {
        this.writePack("pack.zip", PACK, "[1, 0, 0]", 1000);
        BlockingQueue<BedrockPacket> afterLogin = new LinkedBlockingQueue<>();
        ResourcePacks loaded = ResourcePacks.load(this.folder, false, Map.of());
        BedrockPong pong = new BedrockPong().edition("MCPE").motd("boarium").subMotd("test").protocolVersion(CODEC.getProtocolVersion()).version(CODEC.getMinecraftVersion()).gameType("Survival").playerCount(0).maximumPlayerCount(10);
        this.listener = ClientListener.bind(this.group, new ClientListener.RakNetSettings(new InetSocketAddress("127.0.0.1", 0)), null, pong, false, Duration.ofMinutes(1), loaded,
                login -> login.session().setPacketHandler(new BedrockPacketHandler() {
                    @Override
                    public PacketSignal handlePacket(BedrockPacket packet) {
                        afterLogin.add(packet);
                        return PacketSignal.HANDLED;
                    }
                }));
        TestClient client = this.connect();
        client.await(ResourcePacksInfoPacket.class);
        respond(client, ResourcePackClientResponsePacket.Status.SEND_PACKS, PACK.toString());
        client.await(ResourcePackDataInfoPacket.class);

        RequestChunkRadiusPacket radius = new RequestChunkRadiusPacket();
        radius.setRadius(8);
        send(client, chunkRequest(PACK, "1.0.0", 0), response(ResourcePackClientResponsePacket.Status.HAVE_ALL_PACKS), response(ResourcePackClientResponsePacket.Status.COMPLETED), radius);
        assertInstanceOf(RequestChunkRadiusPacket.class, afterLogin.poll(10, TimeUnit.SECONDS));
    }

    @Test
    void turnsAwayAFloodWhileItWaits() throws Exception {
        this.writePack("pack.zip", PACK, "[1, 0, 0]", 1000);
        this.listen(Duration.ofSeconds(2));
        TestClient client = this.connect();
        client.await(ResourcePacksInfoPacket.class);
        respond(client, ResourcePackClientResponsePacket.Status.SEND_PACKS, PACK.toString());
        client.await(ResourcePackDataInfoPacket.class);

        send(client, chunkRequest(PACK, "1.0.0", 0));
        client.await(ResourcePackChunkDataPacket.class);
        // One chunk and a full batch may wait; two batches more may not.
        for (int batch = 0; batch < 2; batch++) {
            ClientCacheStatusPacket[] packets = new ClientCacheStatusPacket[ClientBatchDecoder.MAX_PACKETS];
            for (int i = 0; i < packets.length; i++) {
                packets[i] = new ClientCacheStatusPacket();
            }
            send(client, packets);
        }
        assertEquals("disconnectionScreen.internalError.cantConnect", client.await(DisconnectPacket.class).getKickMessage());
    }

    // The login timeout counts again from each chunk, so a download longer than it finishes.
    @Test
    void letsADownloadOutlastTheLoginTimeout() throws Exception {
        this.writePack("pack.zip", PACK, "[1, 0, 0]", 300_000);
        this.listen(false, Map.of(), Duration.ZERO, Duration.ofSeconds(2));
        TestClient client = this.connect();
        client.await(ResourcePacksInfoPacket.class);
        respond(client, ResourcePackClientResponsePacket.Status.SEND_PACKS, PACK.toString());
        client.await(ResourcePackDataInfoPacket.class);

        for (int i = 0; i < 3; i++) {
            if (i > 0) {
                Thread.sleep(1000);
            }
            send(client, chunkRequest(PACK, "1.0.0", i));
            assertEquals(i, client.await(ResourcePackChunkDataPacket.class).getChunkIndex());
        }
        Thread.sleep(1000);
        respond(client, ResourcePackClientResponsePacket.Status.HAVE_ALL_PACKS);
        client.loginDone.get(10, TimeUnit.SECONDS);
        this.login.get(10, TimeUnit.SECONDS);
    }

    @Test
    void timesOutAStalledDownload() throws Exception {
        this.writePack("pack.zip", PACK, "[1, 0, 0]", 300_000);
        this.listen(false, Map.of(), Duration.ZERO, Duration.ofSeconds(1));
        TestClient client = this.connect();
        client.await(ResourcePacksInfoPacket.class);
        respond(client, ResourcePackClientResponsePacket.Status.SEND_PACKS, PACK.toString());
        client.await(ResourcePackDataInfoPacket.class);
        send(client, chunkRequest(PACK, "1.0.0", 0));
        client.await(ResourcePackChunkDataPacket.class);

        assertEquals("disconnectionScreen.timeout", client.await(DisconnectPacket.class).getKickMessage());
    }
}
