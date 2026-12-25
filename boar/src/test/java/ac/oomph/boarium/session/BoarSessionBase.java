package ac.oomph.boarium.session;

import ac.boar.anticheat.Boar;
import ac.boar.anticheat.check.impl.timer.Timer;
import ac.boar.anticheat.fault.Fault;
import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.anticheat.violation.ViolationListener;
import ac.boar.protocol.BoarPacketContext;
import ac.boar.protocol.BoarPacketHook;
import ac.oomph.boarium.boar.NoFaults;
import ac.oomph.boarium.boar.TestBoar;
import ac.oomph.boarium.boar.blocks.BedrockBlockTable;
import ac.oomph.boarium.boar.blocks.BedrockBlockUnion;
import ac.oomph.boarium.client.ClientListener;
import ac.oomph.boarium.client.ClientLogin;
import ac.oomph.boarium.client.TestClient;
import ac.oomph.boarium.protocol.Definitions;
import ac.oomph.boarium.server.packet.Flush;
import ac.oomph.boarium.transport.TcpTransport;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.BedrockPong;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.PacketSerializeException;
import org.cloudburstmc.protocol.bedrock.codec.v1001.Bedrock_v1001;
import org.cloudburstmc.protocol.bedrock.data.ClientPlayMode;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.bedrock.data.InputInteractionModel;
import org.cloudburstmc.protocol.bedrock.data.InputMode;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityLinkData;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerId;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.FullContainerName;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.InventoryTransactionType;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.ItemUseTransaction;
import org.cloudburstmc.protocol.bedrock.packet.AddEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.AddPlayerPacket;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventoryContentPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventoryTransactionPacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelChunkPacket;
import org.cloudburstmc.protocol.bedrock.packet.MobEquipmentPacket;
import org.cloudburstmc.protocol.bedrock.packet.NetworkStackLatencyPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayStatusPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerAuthInputPacket;
import org.cloudburstmc.protocol.bedrock.packet.RequestChunkRadiusPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityLinkPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetLocalPlayerAsInitializedPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetPlayerGameTypePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetTimePacket;
import org.cloudburstmc.protocol.bedrock.packet.StartGamePacket;
import org.cloudburstmc.protocol.bedrock.util.EncryptionUtils;
import org.cloudburstmc.protocol.common.util.VarInts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// A client that joins a fake server through boarium with Boar, and the helpers of the session tests. In the session package to reach the fake server's own sends.
@ExtendWith(NoFaults.class)
abstract class BoarSessionBase {
    // Every packet Boar sees, after Boar's work on it.
    static final Recorder RECORDER = new Recorder();
    static final long BOAT_RUNTIME_ID = 20;
    static final long SEAT_RUNTIME_ID = 50;
    static final long BOAT_UNIQUE_ID = -20;
    static final long HORSE_RUNTIME_ID = 21;
    static final long HORSE_UNIQUE_ID = -21;
    // The fake server's items, with their 1.26.30 runtime IDs
    static final SimpleItemDefinition STONE = new SimpleItemDefinition("minecraft:stone", 1, false);
    static final SimpleItemDefinition ELYTRA = new SimpleItemDefinition("minecraft:elytra", 603, false);
    static final SimpleItemDefinition LEATHER_BOOTS = new SimpleItemDefinition("minecraft:leather_boots", 370, false);
    static final SimpleItemDefinition LEATHER_LEGGINGS = new SimpleItemDefinition("minecraft:leather_leggings", 369, false);
    static final List<ItemDefinition> ITEMS = List.of(
            STONE, new SimpleItemDefinition("minecraft:shield", 387, false), new SimpleItemDefinition("minecraft:bow", 331, false),
            ELYTRA, LEATHER_BOOTS, LEATHER_LEGGINGS, new SimpleItemDefinition("minecraft:bucket", 392, false), new SimpleItemDefinition("minecraft:water_bucket", 394, false));

    static Function<ClientLogin, Processor> processors;
    // Cloudburst loads Mojang's login settings from this host once in a JVM, when the proxy first binds, and every later load fails without the first cause.
    private static final String MOJANG_DISCOVERY = "client.discovery.minecraft-services.net";
    private static Throwable mojangFailure;

    EventLoopGroup group;
    ClientListener listener;
    FakeSpectrumServer server;
    TestClient client;
    private CompletableFuture<CompletableFuture<Session>> session;
    private PrintStream stderr;
    final ByteArrayOutputStream logged = new ByteArrayOutputStream();
    // The hooks this test added with insert.
    private final List<BoarPacketHook> inserted = new ArrayList<>();
    StartGamePacket startGame;
    // The address of the fallback server of the session, or null for none
    String fallbackServer;
    // The runtime IDs of air and stone in the client's version when StartGame does not ask for hashed IDs
    final int airRuntimeId = this.table().firstIndex("minecraft:air");
    final int stoneRuntimeId = this.table().firstIndex("minecraft:stone");

    // The client's protocol
    BedrockCodec codec() {
        return Bedrock_v1001.CODEC;
    }

    BedrockBlockTable table() {
        return BedrockBlockTable.forProtocol(this.codec().getProtocolVersion());
    }

    // The runtime ID of the first state of the first custom block that the player's session has.
    static int firstCustomBlock(Session session, BoarPlayer player) throws Exception {
        return onLoop(session, () -> {
            for (int id = 0; ; id++) {
                if (player.gameContent.blocks().toIntermediary().applyAsInt(id) >= BedrockBlockUnion.get().table().paletteSize()) {
                    return id;
                }
            }
        });
    }

    // Once for all the test classes, so that the recorder does not see each packet twice.
    @BeforeAll
    static void startBoar() throws Exception {
        loadMojangsLoginSettings();
        if (processors == null) {
            processors = TestBoar.start();
            Boar.getInstance().getPacketHookRegistry().register(RECORDER);
        }
    }

    private static synchronized void loadMojangsLoginSettings() {
        if (mojangFailure == null) {
            try {
                EncryptionUtils.getMojangPublicKey();
                return;
            } catch (Throwable e) {
                mojangFailure = e;
            }
        }
        throw new IllegalStateException("The session tests need Mojang's discovery service at " + MOJANG_DISCOVERY + ", from which Cloudburst could not load Mojang's login settings", mojangFailure);
    }

    @BeforeEach
    void setUp() throws Exception {
        this.stderr = System.err;
        System.setErr(new PrintStream(new Tee(this.stderr, this.logged), true, StandardCharsets.UTF_8));
        RECORDER.received.clear();
        RECORDER.sent.clear();
        this.group = new NioEventLoopGroup(2);
        this.server = new FakeSpectrumServer(this.group, this.codec());
        this.server.items = ITEMS;
    }

    @AfterEach
    void tearDown() {
        this.inserted.forEach(Boar.getInstance().getPacketHookRegistry()::unregister);
        System.setErr(this.stderr);
        if (this.listener != null) {
            this.listener.close().syncUninterruptibly();
        }
        this.server.close();
        this.group.shutdownGracefully(0, 0, TimeUnit.SECONDS).syncUninterruptibly();
    }

    // Adds this hook after the others, until the test ends.
    void insert(BoarPacketHook hook) {
        this.inserted.add(hook);
        Boar.getInstance().getPacketHookRegistry().register(hook);
    }

    // The violations of this player that Boar flags while this runs, each as its check and details
    List<String> violationsWhile(BoarPlayer player, Callable<?> run) throws Exception {
        List<String> violations = new CopyOnWriteArrayList<>();
        ViolationListener listener = violation -> {
            if (violation.player() == player) {
                violations.add(violation.check().getClass().getSimpleName() + " " + violation.verbose());
            }
        };
        Boar.getInstance().getViolationRegistry().register(listener);
        try {
            run.call();
        } finally {
            Boar.getInstance().getViolationRegistry().unregister(listener);
        }
        return violations;
    }

    // The client's MobEquipment when its player picks this hotbar slot, with an empty item in the packet.
    static MobEquipmentPacket hold(int slot) {
        MobEquipmentPacket equipment = new MobEquipmentPacket();
        equipment.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        equipment.setItem(ItemData.AIR);
        equipment.setContainerId(ContainerId.INVENTORY);
        equipment.setInventorySlot(slot);
        equipment.setHotbarSlot(slot);
        return equipment;
    }

    AddPlayerPacket anotherPlayer() {
        AddPlayerPacket add = new AddPlayerPacket();
        add.setUuid(UUID.randomUUID());
        add.setUsername("Other");
        add.setPlatformChatId("");
        add.setDeviceId("");
        add.setGameType(GameType.SURVIVAL);
        add.setUniqueEntityId(-30);
        add.setRuntimeEntityId(30);
        add.setPosition(this.startGame.getPlayerPosition());
        add.setMotion(Vector3f.ZERO);
        add.setRotation(Vector3f.ZERO);
        add.setHand(ItemData.AIR);
        return add;
    }

    AddEntityPacket addEntity(long runtimeId, long uniqueId, String identifier) {
        AddEntityPacket add = new AddEntityPacket();
        add.setIdentifier(identifier);
        add.setRuntimeEntityId(runtimeId);
        add.setUniqueEntityId(uniqueId);
        add.setPosition(this.startGame.getPlayerPosition().add(2, 0, 0));
        add.setMotion(Vector3f.ZERO);
        add.setRotation(Vector2f.ZERO);
        return add;
    }

    // A click on the top face of this block with the item in hotbar slot 0, as a real client sends it.
    InventoryTransactionPacket place(Vector3i clicked, Vector3f eyes, ItemData inHand) {
        InventoryTransactionPacket place = new InventoryTransactionPacket();
        place.setTransactionType(InventoryTransactionType.ITEM_USE);
        place.setActionType(0);
        place.setTriggerType(ItemUseTransaction.TriggerType.PLAYER_INPUT);
        place.setBlockPosition(clicked);
        place.setBlockFace(1);
        place.setHotbarSlot(0);
        place.setItemInHand(inHand);
        place.setPlayerPosition(eyes);
        place.setClickPosition(Vector3f.from(0.5F, 1, 0.5F));
        place.setBlockDefinition(Definitions.ANY_BLOCK.getDefinition(this.stoneRuntimeId));
        place.setClientInteractPrediction(ItemUseTransaction.PredictedResult.SUCCESS);
        return place;
    }

    // A slot of the player's inventory in an item stack request, with the stack network ID the client thinks it holds
    static ItemStackRequestSlotData slotData(int slot, int netId) {
        return new ItemStackRequestSlotData(ContainerSlotType.HOTBAR_AND_INVENTORY, slot, netId, new FullContainerName(ContainerSlotType.HOTBAR_AND_INVENTORY, null));
    }

    // Has the server put the player in survival, where Boar counts the items the player uses and moves, and returns Boar's player.
    BoarPlayer inSurvival(Session session) throws Exception {
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        SetPlayerGameTypePacket survival = new SetPlayerGameTypePacket();
        survival.setGamemode(GameType.SURVIVAL.ordinal());
        this.server.send(survival);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetPlayerGameTypePacket.class);
        awaitOnLoop(session, () -> player.actorGameType.gameType == GameType.SURVIVAL);
        assertEquals(GameType.SURVIVAL, onLoop(session, () -> player.actorGameType.gameType));
        return player;
    }

    // Has the server send the player's inventory with this item in this slot, which the client acknowledges.
    void giveAndAcknowledge(Session session, BoarPlayer player, int slot, ItemData item) throws Exception {
        this.readItemsOnTheClient();
        List<ItemData> inventory = new ArrayList<>(Collections.nCopies(36, ItemData.AIR));
        inventory.set(slot, item);
        InventoryContentPacket content = new InventoryContentPacket();
        content.setContainerId(ContainerId.INVENTORY);
        content.setContents(inventory);
        this.server.send(content);
        this.server.send(new Flush());
        this.answerLatencyAfter(InventoryContentPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.inventoryContainer.get(slot).isEmpty());
    }

    // Gives the player stone in this hotbar slot and has the client hold it, once the server has all the client's earlier packets.
    void holdStones(Session session, BoarPlayer player, int slot) throws Exception {
        this.readItemsOnTheClient();
        List<ItemData> inventory = new ArrayList<>(Collections.nCopies(36, ItemData.AIR));
        inventory.set(slot, stones());
        InventoryContentPacket content = new InventoryContentPacket();
        content.setContainerId(ContainerId.INVENTORY);
        content.setContents(inventory);
        this.server.send(content);
        this.server.send(new Flush());
        this.answerLatencyAfter(InventoryContentPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.inventoryContainer.get(slot).isEmpty());

        this.client.session.get().sendPacket(hold(slot));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The client's other packets.
        }
        assertEquals(slot, onLoop(session, () -> player.compensatedInventory.heldItemSlot));
    }

    // Answers the latency packets the client gets until this holds, for up to 10 seconds.
    void answerUntil(Session session, BooleanSupplier condition) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (!onLoop(session, condition::getAsBoolean)) {
            assertTrue(System.nanoTime() < deadline, "not within 10 seconds");
            this.answerLatency();
            Thread.sleep(20);
        }
    }

    // A stack of stone as the server and a real client send it, with the block it places.
    ItemData stones() {
        return ItemData.builder().definition(STONE).count(64).blockDefinition(Definitions.ANY_BLOCK.getDefinition(this.stoneRuntimeId)).build();
    }

    // A stack of stone with the stack network ID the server gave it
    ItemData stones(int count, int netId) {
        return stones().toBuilder().count(count).usingNetId(true).netId(netId).build();
    }

    // A link between the vehicle and the player, by their unique IDs.
    static SetEntityLinkPacket link(long vehicleUniqueId, EntityLinkData.Type type) {
        return link(vehicleUniqueId, FakeSpectrumServer.UNIQUE_ID, type);
    }

    static SetEntityLinkPacket link(long vehicleUniqueId, long riderUniqueId, EntityLinkData.Type type) {
        SetEntityLinkPacket link = new SetEntityLinkPacket();
        link.setEntityLink(new EntityLinkData(vehicleUniqueId, riderUniqueId, type, false, false));
        return link;
    }

    // A sub-chunk at Y 0 to 15 with stone at Y 0 and air above, with these runtime IDs.
    static ByteBuf stoneFloor(int air, int stone) {
        ByteBuf data = Unpooled.buffer();
        // Sub-chunk version 9, one layer, at sub-chunk Y 0
        data.writeByte(9).writeByte(1).writeByte(0);
        // One bit per block, with runtime IDs in the palette
        data.writeByte(1 << 1 | 1);
        // Blocks are indexed x << 8 | z << 4 | y, so in each 32-block word the blocks at Y 0 are bits 0 and 16.
        for (int word = 0; word < 4096 / 32; word++) {
            data.writeIntLE(1 | 1 << 16);
        }
        VarInts.writeInt(data, 2);
        VarInts.writeInt(data, air);
        VarInts.writeInt(data, stone);
        return data;
    }

    // A chunk column of the overworld whose sections below this limit the client asks the server for, or all of them with -1. The others are air.
    static LevelChunkPacket requestedChunk(int chunkX, int chunkZ, int limit) {
        LevelChunkPacket chunk = new LevelChunkPacket();
        chunk.setChunkX(chunkX);
        chunk.setChunkZ(chunkZ);
        chunk.setDimension(0);
        chunk.setRequestSubChunks(true);
        chunk.setSubChunkLimit(limit);
        chunk.setData(Unpooled.EMPTY_BUFFER);
        return chunk;
    }

    // A chunk column of the overworld with this sub-chunk.
    static LevelChunkPacket chunk(int chunkX, int chunkZ, ByteBuf data) {
        LevelChunkPacket chunk = new LevelChunkPacket();
        chunk.setChunkX(chunkX);
        chunk.setChunkZ(chunkZ);
        chunk.setDimension(0);
        chunk.setSubChunksLength(1);
        chunk.setData(data);
        return chunk;
    }

    // The server sends this chunk, and the client answers.
    void sendChunk(int chunkX, int chunkZ, ByteBuf data) throws Exception {
        this.server.send(chunk(chunkX, chunkZ, data));
        this.server.send(new Flush());
        this.answerLatencyAfter(LevelChunkPacket.class);
    }

    // The test client has no item or block definitions of its own, and needs them to read the items the server sends.
    void readItemsOnTheClient() throws Exception {
        BedrockCodecHelper clientHelper = this.client.session.get().getPeer().getCodecHelper();
        clientHelper.setItemDefinitions(Definitions.items(this.server.items));
        clientHelper.setBlockDefinitions(Definitions.ANY_BLOCK);
    }

    // Gives Timer 1.9 seconds of inputs to the client's credit, for a test that sends its inputs faster than a client.
    static void creditTimer(Session session, BoarPlayer player) throws Exception {
        onLoop(session, () -> {
            setTimer(player, -TimeUnit.MILLISECONDS.toNanos(1900));
            return null;
        });
    }

    // Sets Timer's balance, with the last input now, no latency answer pending and the current loading screen credited.
    static Timer setTimer(BoarPlayer player, long balance) throws ReflectiveOperationException {
        Timer timer = (Timer) player.getCheckHolder().get(Timer.class);
        setLong(timer, "lastNS", System.nanoTime());
        setLong(timer, "balance", balance);
        setLong(timer, "loseBalance", 0);
        Field beforeAuthInput = Timer.class.getDeclaredField("beforeAuthInput");
        beforeAuthInput.setAccessible(true);
        beforeAuthInput.setBoolean(timer, false);
        Field credited = Timer.class.getDeclaredField("creditedLoadingScreens");
        credited.setAccessible(true);
        credited.setInt(timer, player.loadingScreens);
        return timer;
    }

    static void setLong(Object target, String name, long value) throws ReflectiveOperationException {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.setLong(target, value);
    }

    // Answers each NetworkStackLatency the client was sent, as a real client does.
    void answerLatency() throws Exception {
        for (BedrockPacket packet; (packet = this.client.received.poll()) != null; ) {
            if (packet instanceof NetworkStackLatencyPacket latency && latency.isFromServer()) {
                this.answer(latency);
            }
        }
    }

    // Answers each NetworkStackLatency the client is sent, up to the first after a packet of this type, so Boar applies that packet once the client has it. Returns the last packet of the type.
    <T extends BedrockPacket> T answerLatencyAfter(Class<T> type) throws Exception {
        List<T> seen = new ArrayList<>();
        for (NetworkStackLatencyPacket latency : this.latencyAfter(type, packet -> seen.add(type.cast(packet)))) {
            this.answer(latency);
        }
        return seen.getLast();
    }

    // The packets the client gets before a packet the server sends now, which comes after anything Boar already sent the client.
    List<BedrockPacket> toClientUntilAFence() throws Exception {
        this.server.send(new SetTimePacket());
        this.server.send(new Flush());
        List<BedrockPacket> toClient = new ArrayList<>();
        for (BedrockPacket packet; !((packet = this.client.received.poll(10, TimeUnit.SECONDS)) instanceof SetTimePacket); ) {
            assertNotNull(packet, toClient.toString());
            toClient.add(packet);
        }
        return toClient;
    }

    // The NetworkStackLatency packets from the server that the client gets, up to the first after a packet of this type, without answering them.
    List<NetworkStackLatencyPacket> latencyAfter(Class<? extends BedrockPacket> type) throws Exception {
        return this.latencyAfter(type, packet -> {
        });
    }

    // As above, and gives each packet of the type to seen.
    List<NetworkStackLatencyPacket> latencyAfter(Class<? extends BedrockPacket> type, Consumer<BedrockPacket> seen) throws Exception {
        List<NetworkStackLatencyPacket> latency = new ArrayList<>();
        boolean after = false;
        while (true) {
            BedrockPacket packet = this.client.received.poll(10, TimeUnit.SECONDS);
            assertNotNull(packet, "no NetworkStackLatency after " + type.getSimpleName() + " within 10 seconds");
            if (packet instanceof NetworkStackLatencyPacket latencyPacket && latencyPacket.isFromServer()) {
                latency.add(latencyPacket);
                if (after) {
                    return latency;
                }
            }
            if (type.isInstance(packet)) {
                seen.accept(packet);
                after = true;
            }
        }
    }

    void answer(NetworkStackLatencyPacket latency) throws Exception {
        this.client.session.get().sendPacket(answerTo(latency));
    }

    // A client that is not a PlayStation answers with the timestamp times a million, which Boar's NetworkLatencyPackets divides out.
    static NetworkStackLatencyPacket answerTo(NetworkStackLatencyPacket latency) {
        NetworkStackLatencyPacket answer = new NetworkStackLatencyPacket();
        answer.setTimestamp(latency.getTimestamp() * 1_000_000);
        return answer;
    }

    // Boar's world is read on the client's event loop, where Boar changes it.
    static <T> T onLoop(Session session, Callable<T> read) throws Exception {
        return session.client().session().getPeer().getChannel().eventLoop().submit(read).get(10, TimeUnit.SECONDS);
    }

    // Whether the client has a link that it runs in its next tick, or rides already
    static boolean hasLink(BoarPlayer player) {
        return !player.actorLinks.isEmpty() || player.isPassenger();
    }

    // Runs the links that the client has, as its next tick does at its start
    static void runLinks(Session session, BoarPlayer player) throws Exception {
        onLoop(session, () -> {
            player.tick++;
            for (Runnable link; (link = player.actorLinks.poll()) != null; ) {
                link.run();
            }
            return player.tick--;
        });
    }

    // Whether the client has a link that it runs in its next tick, or is on foot already
    static boolean hasNoRide(BoarPlayer player) {
        return !player.actorLinks.isEmpty() || !player.isPassenger();
    }

    // Fails if the condition does not hold within 10 seconds.
    static void awaitOnLoop(Session session, BooleanSupplier condition) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (!onLoop(session, condition::getAsBoolean)) {
            assertTrue(System.nanoTime() < deadline, "not within 10 seconds");
            Thread.sleep(20);
        }
    }

    Session spawn() throws Exception {
        return this.spawn(processors);
    }

    Session spawn(Function<ClientLogin, Processor> processors) throws Exception {
        return this.spawn(processors, 7);
    }

    Session spawn(Function<ClientLogin, Processor> processors, int deviceOs) throws Exception {
        this.login(processors, deviceOs);
        this.startGame = this.client.await(StartGamePacket.class);
        return this.finishSpawn();
    }

    // Spawns the client that got its StartGame.
    Session finishSpawn() throws Exception {
        RequestChunkRadiusPacket request = new RequestChunkRadiusPacket();
        request.setRadius(8);
        this.client.session.get().sendPacket(request);
        assertEquals(PlayStatusPacket.Status.PLAYER_SPAWN, this.client.await(PlayStatusPacket.class).getStatus());
        SetLocalPlayerAsInitializedPacket initialized = new SetLocalPlayerAsInitializedPacket();
        initialized.setRuntimeEntityId(this.startGame.getRuntimeEntityId());
        this.client.session.get().sendPacket(initialized);
        return this.session.get(10, TimeUnit.SECONDS).get(10, TimeUnit.SECONDS);
    }

    // Logs the client in through boarium, which then sends it the StartGame.
    void login(Function<ClientLogin, Processor> processors, int deviceOs) throws Exception {
        this.session = new CompletableFuture<>();
        BedrockPong pong = new BedrockPong().edition("MCPE").motd("boarium").subMotd("test").protocolVersion(this.codec().getProtocolVersion()).version(this.codec().getMinecraftVersion()).gameType("Survival");
        TcpTransport transport = new TcpTransport(this.group, Duration.ofSeconds(5));
        String addr = this.server.address();
        SessionSettings settings = new SessionSettings(this.fallbackServer, Duration.ofMinutes(1), SessionSettings.DEFAULT.latencyInterval(), processors);
        this.listener = ClientListener.bind(this.group, new InetSocketAddress("127.0.0.1", 0), pong, false, Duration.ofMinutes(1), login -> this.session.complete(Session.login(login, transport, addr, settings)));
        this.client = new TestClient("Tester", this.codec(), this.codec().getProtocolVersion());
        this.client.deviceOs = deviceOs;
        this.client.connect(this.group, this.listener.rakNetAddress());
        this.client.loginDone.get(10, TimeUnit.SECONDS);
    }

    static PlayerAuthInputPacket authInput() {
        PlayerAuthInputPacket input = new PlayerAuthInputPacket();
        input.setRotation(Vector3f.ZERO);
        input.setPosition(Vector3f.from(0, 64, 0));
        input.setMotion(Vector2f.ZERO);
        input.setInputMode(InputMode.MOUSE);
        input.setPlayMode(ClientPlayMode.NORMAL);
        input.setInputInteractionModel(InputInteractionModel.CROSSHAIR);
        input.setDelta(Vector3f.ZERO);
        input.setInteractRotation(Vector2f.ZERO);
        input.setAnalogMoveVector(Vector2f.ZERO);
        input.setVehicleRotation(Vector2f.ZERO);
        input.setCameraOrientation(Vector3f.ZERO);
        input.setRawMoveVector(Vector2f.ZERO);
        input.setTick(1);
        return input;
    }

    // The fault in this place, which the test causes on purpose. assertNothingFailed no longer fails on it, nor on the lines the log has of it.
    Fault expectFault(String place) throws InterruptedException {
        Fault fault = TestBoar.expectFault(place);
        StringWriter trace = new StringWriter();
        if (fault.cause() != null) {
            fault.cause().printStackTrace(new PrintWriter(trace));
        }
        String n = System.lineSeparator();
        // Nothing is logged between the read and the write.
        synchronized (this.logged) {
            String log = this.logged.toString(StandardCharsets.UTF_8);
            int line = log.indexOf(" ERROR Boar - Error in " + place);
            int traceStart = line < 0 ? -1 : log.indexOf(n, line) + n.length();
            if (line >= 0 && log.startsWith(trace.toString(), traceStart)) {
                int lineStart = log.lastIndexOf(n, line) < 0 ? 0 : log.lastIndexOf(n, line) + n.length();
                this.logged.reset();
                this.logged.writeBytes((log.substring(0, lineStart) + log.substring(traceStart + trace.toString().length())).getBytes(StandardCharsets.UTF_8));
            }
        }
        return fault;
    }

    // A server to transfer to, with the first server's items, so that the client and Boar read the same items there
    FakeSpectrumServer nextServer() throws Exception {
        FakeSpectrumServer next = new FakeSpectrumServer(this.group, this.codec());
        next.items = ITEMS;
        return next;
    }

    // Boar reports what its own code throws as a fault, and does not log each fault. boarium logs what it throws, and the log goes to standard error.
    void assertNothingFailed() {
        TestBoar.assertNoFaults();
        String log = this.logged.toString(StandardCharsets.UTF_8);
        assertFalse(log.contains(" ERROR ") || log.contains("Exception"), log);
    }

    // A hook that does this before Boar's work on each packet, from the client and to it.
    static BoarPacketHook everyPacket(Consumer<BoarPacketContext> action) {
        return new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void before(BoarPacketContext context, boolean fromClient) {
                action.accept(context);
            }
        };
    }

    // Records each packet Boar sees, and fails the test in which Boar's work changed the bytes of a packet that it did not report as modified, since boarium would then pass on the bytes the packet came with.
    static final class Recorder implements BoarPacketHook {
        final BlockingQueue<Class<?>> received = new LinkedBlockingQueue<>();
        final BlockingQueue<Class<?>> sent = new LinkedBlockingQueue<>();
        private final Map<BoarPacketContext, byte[]> before = new ConcurrentHashMap<>();

        @Override
        public boolean readsOnly() {
            return true;
        }

        @Override
        public void before(BoarPacketContext context, boolean fromClient) {
            try {
                this.before.put(context, encoded(context));
            } catch (PacketSerializeException e) {
                // Some tests give Boar packets that the library cannot encode, such as a TextPacket without its text.
            }
        }

        @Override
        public void after(BoarPacketContext context, boolean fromClient) {
            (fromClient ? this.received : this.sent).add(context.packet().getClass());
            byte[] before = this.before.remove(context);
            if (before == null) {
                return;
            }
            // As a task after the packet, so that it also sees what the hooks after this one wrote.
            context.postTasks().add(() -> {
                if (!context.modified() && !Arrays.equals(before, encoded(context))) {
                    throw new AssertionError(context.packet().getClass().getSimpleName() + " changed in Boar, which did not report it as modified: " + context.packet());
                }
            });
        }

        // The packet as boarium encodes it for this player's session.
        private static byte[] encoded(BoarPacketContext context) {
            Session session = TestBoar.session(context.player());
            ByteBuf out = Unpooled.buffer();
            try {
                session.codec().tryEncode(session.client().session().getPeer().getCodecHelper(), out, context.packet());
                return ByteBufUtil.getBytes(out);
            } finally {
                out.release();
            }
        }
    }

    private static final class Tee extends OutputStream {
        private final OutputStream first;
        private final OutputStream second;

        Tee(OutputStream first, OutputStream second) {
            this.first = first;
            this.second = second;
        }

        @Override
        public synchronized void write(int b) throws java.io.IOException {
            this.first.write(b);
            this.second.write(b);
        }

        @Override
        public synchronized void write(byte[] b, int off, int len) throws java.io.IOException {
            this.first.write(b, off, len);
            this.second.write(b, off, len);
        }
    }
}
