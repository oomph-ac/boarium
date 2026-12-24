package ac.oomph.boarium.session;

import ac.boar.anticheat.entity.component.ActorRotationComponent;
import ac.boar.anticheat.entity.component.JumpPendingScaleComponent;
import ac.boar.anticheat.entity.component.OnGroundFlagComponent;
import ac.boar.anticheat.entity.component.BoatPaddleComponent;
import ac.boar.anticheat.Boar;
import ac.boar.anticheat.ack.Acknowledgment;
import ac.boar.anticheat.ack.BatchAcknowledgmentTransport;
import ac.boar.anticheat.ack.BoarAcknowledgmentTransport;
import ac.boar.anticheat.check.api.BaseCheck;
import ac.boar.anticheat.check.api.impl.OffsetHandlerCheck;
import ac.boar.anticheat.check.api.impl.PacketCheck;
import ac.boar.anticheat.check.impl.prediction.Prediction;
import ac.boar.anticheat.compensated.CompensatedInventory;
import ac.boar.anticheat.compensated.cache.entity.EntityCache;
import ac.boar.anticheat.compensated.world.base.CompensatedWorld;
import ac.boar.anticheat.compensated.world.base.CompensatedWorld.SpawnSource;
import ac.boar.anticheat.content.GameContent;
import ac.boar.anticheat.entity.component.AABBShapeComponent;
import ac.boar.anticheat.entity.component.WasInWaterFlagComponent;
import ac.boar.anticheat.data.PlayerItemInUse;
import ac.boar.anticheat.data.block.BoarBlockState;
import ac.boar.anticheat.data.effect.Effect;
import ac.boar.anticheat.data.enchantment.Enchantment;
import ac.boar.anticheat.data.inventory.UnknownItem;
import ac.boar.anticheat.data.vanilla.StatusEffect;
import ac.boar.anticheat.fault.BoarFaultRegistry;
import ac.boar.anticheat.fault.Fault;
import ac.boar.anticheat.fault.LogFaultListener;
import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.anticheat.player.data.HorseGround;
import ac.boar.anticheat.player.data.MovingBody;
import ac.boar.anticheat.player.data.PlayerData;
import ac.boar.anticheat.player.data.VehicleData;
import ac.boar.anticheat.player.data.VehicleType;
import ac.boar.anticheat.prediction.vehicle.FollowerHistory;
import ac.boar.anticheat.prediction.vehicle.PositionPassenger;
import ac.boar.anticheat.util.LatencyUtil;
import ac.boar.anticheat.util.MathUtil;
import ac.boar.anticheat.util.block.BlockUtil;
import ac.boar.anticheat.util.geyser.BoarChunk;
import ac.boar.anticheat.util.math.Box;
import ac.boar.anticheat.util.math.Vec3;
import ac.boar.anticheat.violation.Violation;
import ac.boar.anticheat.violation.ViolationListener;
import ac.boar.api.anticheat.annotations.CheckInfo;
import ac.boar.api.anticheat.model.Identifiable;
import ac.boar.api.anticheat.model.MessageRecipient;
import ac.boar.mappings.block.Blocks;
import ac.boar.mappings.block.Properties;
import ac.boar.mappings.entity.EntityDefinitions;
import ac.boar.mappings.entity.EntityTypes;
import ac.boar.mappings.item.Item;
import ac.boar.mappings.item.Items;
import ac.boar.protocol.BoarPacketContext;
import ac.boar.protocol.BoarPacketHook;
import ac.boar.protocol.BoarPipeline;
import ac.oomph.boarium.boar.TestBoar;
import ac.oomph.boarium.boar.blocks.BedrockBlockTable;
import ac.oomph.boarium.boar.blocks.BedrockBlockUnion;
import ac.oomph.boarium.boar.blocks.BedrockPalette;
import ac.oomph.boarium.protocol.Definitions;
import ac.oomph.boarium.server.ServerGameData;
import ac.oomph.boarium.server.packet.Flush;
import ac.oomph.boarium.server.packet.SpectrumPackets;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.cloudburstmc.math.GenericMath;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NBTOutputStream;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.nbt.NbtUtils;
import org.cloudburstmc.protocol.bedrock.codec.v1001.Bedrock_v1001;
import org.cloudburstmc.protocol.bedrock.codec.v2168.Bedrock_v2168;
import org.cloudburstmc.protocol.bedrock.data.Ability;
import org.cloudburstmc.protocol.bedrock.data.AbilityLayer;
import org.cloudburstmc.protocol.bedrock.data.AttributeData;
import org.cloudburstmc.protocol.bedrock.data.BlockPropertyData;
import org.cloudburstmc.protocol.bedrock.data.BuildPlatform;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.bedrock.data.InputMode;
import org.cloudburstmc.protocol.bedrock.data.LevelEvent;
import org.cloudburstmc.protocol.bedrock.data.MovementEffectType;
import org.cloudburstmc.protocol.bedrock.data.PlayerActionType;
import org.cloudburstmc.protocol.bedrock.data.PlayerAuthInputData;
import org.cloudburstmc.protocol.bedrock.data.PlayerBlockActionData;
import org.cloudburstmc.protocol.bedrock.data.PlayerPermission;
import org.cloudburstmc.protocol.bedrock.data.ServerboundLoadingScreenPacketType;
import org.cloudburstmc.protocol.bedrock.data.TrimMaterial;
import org.cloudburstmc.protocol.bedrock.data.TrimPattern;
import org.cloudburstmc.protocol.bedrock.data.command.CommandPermission;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityEventType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityLinkData;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerId;
import org.cloudburstmc.protocol.bedrock.data.inventory.CreativeItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.EnchantData;
import org.cloudburstmc.protocol.bedrock.data.inventory.EnchantOptionData;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemVersion;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.data.inventory.FullContainerName;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.CraftingDataType;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.PotionMixData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.RecipeUnlockingRequirement;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.CraftingRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.MultiRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.RecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.ShapedRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.ShapelessRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.SmithingTransformRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.SmithingTrimRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.DefaultDescriptor;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.ItemDescriptorWithCount;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.ItemTagDescriptor;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.AutoCraftRecipeAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ConsumeAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftCreativeAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftGrindstoneAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftLoomAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftRecipeAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftRecipeOptionalAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftResultsDeprecatedAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CreateAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.DestroyAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.DropAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.LabTableCombineAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.MineBlockAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.PlaceAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.SwapAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.TakeAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponse;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseContainer;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseSlot;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseStatus;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.InventoryActionData;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.InventorySource;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.InventoryTransactionType;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.ItemUseTransaction;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.LegacySetItemSlotData;
import org.cloudburstmc.protocol.bedrock.data.skin.ImageData;
import org.cloudburstmc.protocol.bedrock.data.skin.SerializedSkin;
import org.cloudburstmc.protocol.bedrock.netty.BedrockPacketWrapper;
import org.cloudburstmc.protocol.bedrock.netty.codec.packet.BedrockPacketCodec;
import org.cloudburstmc.protocol.bedrock.packet.AddEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.AddPlayerPacket;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.ChangeDimensionPacket;
import org.cloudburstmc.protocol.bedrock.packet.ClientCacheStatusPacket;
import org.cloudburstmc.protocol.bedrock.packet.ContainerClosePacket;
import org.cloudburstmc.protocol.bedrock.packet.ContainerOpenPacket;
import org.cloudburstmc.protocol.bedrock.packet.CorrectPlayerMovePredictionPacket;
import org.cloudburstmc.protocol.bedrock.packet.CraftingDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.CreativeContentPacket;
import org.cloudburstmc.protocol.bedrock.packet.DisconnectPacket;
import org.cloudburstmc.protocol.bedrock.packet.EntityEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.InteractPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventoryContentPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventorySlotPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventoryTransactionPacket;
import org.cloudburstmc.protocol.bedrock.packet.ItemStackRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.ItemStackResponsePacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelChunkPacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.MobEffectPacket;
import org.cloudburstmc.protocol.bedrock.packet.MobEquipmentPacket;
import org.cloudburstmc.protocol.bedrock.packet.MotionPredictionHintsPacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityAbsolutePacket;
import org.cloudburstmc.protocol.bedrock.packet.MovePlayerPacket;
import org.cloudburstmc.protocol.bedrock.packet.MovementEffectPacket;
import org.cloudburstmc.protocol.bedrock.packet.NetworkStackLatencyPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerAuthInputPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerEnchantOptionsPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket;
import org.cloudburstmc.protocol.bedrock.packet.RemoveEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.RequestChunkRadiusPacket;
import org.cloudburstmc.protocol.bedrock.packet.ServerboundLoadingScreenPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityLinkPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityMotionPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetLocalPlayerAsInitializedPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetPlayerGameTypePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetSpawnPositionPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetTimePacket;
import org.cloudburstmc.protocol.bedrock.packet.StartGamePacket;
import org.cloudburstmc.protocol.bedrock.packet.TextPacket;
import org.cloudburstmc.protocol.bedrock.packet.TrimDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateAbilitiesPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdatePlayerGameTypePacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateAttributesPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateTradePacket;
import org.cloudburstmc.protocol.common.util.VarInts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.LongFunction;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoarSessionTest extends BoarSessionBase {
    // The bundle of the bundle tests, its container in an InventorySlot, and the ID that names it
    private static final SimpleItemDefinition BUNDLE = new SimpleItemDefinition("minecraft:bundle", 1950, false);
    private static final int BUNDLE_CONTAINER = 125;
    private static final int BUNDLE_ID = 1;
    // The results of the recipes of the craft test, which are items of the fake server
    private static final SimpleItemDefinition SHIELD = new SimpleItemDefinition("minecraft:shield", 387, false);
    // A powder snow bucket, with an ID the fake server gives it
    private static final SimpleItemDefinition POWDER_SNOW_BUCKET = new SimpleItemDefinition("minecraft:powder_snow_bucket", 9010, false);
    // Scaffolding, with an ID the fake server gives it
    private static final SimpleItemDefinition SCAFFOLDING = new SimpleItemDefinition("minecraft:scaffolding", 9008, false);
    private static final SimpleItemDefinition BUCKET = new SimpleItemDefinition("minecraft:bucket", 392, false);
    private static final SimpleItemDefinition WATER_BUCKET = new SimpleItemDefinition("minecraft:water_bucket", 394, false);
    // The items of the craft tests that the fake server does not have
    private static final SimpleItemDefinition BANNER = new SimpleItemDefinition("minecraft:banner", 588, false);
    private static final SimpleItemDefinition BOOK = new SimpleItemDefinition("minecraft:book", 425, false);
    private static final SimpleItemDefinition ENCHANTED_BOOK = new SimpleItemDefinition("minecraft:enchanted_book", 522, false);
    private static final SimpleItemDefinition WHITE_SHULKER_BOX = new SimpleItemDefinition("minecraft:white_shulker_box", 230, false);
    private static final SimpleItemDefinition RED_SHULKER_BOX = new SimpleItemDefinition("minecraft:red_shulker_box", 231, false);
    private static final SimpleItemDefinition TRIDENT = new SimpleItemDefinition("minecraft:trident", 1556, false);
    private static final SimpleItemDefinition LAPIS = new SimpleItemDefinition("minecraft:lapis_lazuli", 2001, false);
    private static final SimpleItemDefinition LADDER = new SimpleItemDefinition("minecraft:ladder", 2003, false);
    // The IDs of the enchantments of the craft tests
    private static final int DEPTH_STRIDER = 7;
    private static final int POWER = 19;
    private static final int BINDING = 27;
    private static final int RIPTIDE = 30;
    private static final int LOYALTY = 31;
    private static final int SWIFT_SNEAK = 37;
    // The items of the item use tests. The bow is the fake server's.
    private static final SimpleItemDefinition BOW = new SimpleItemDefinition("minecraft:bow", 331, false);
    private static final SimpleItemDefinition ARROW = new SimpleItemDefinition("minecraft:arrow", 302, false);
    private static final SimpleItemDefinition CHORUS_FRUIT = new SimpleItemDefinition("minecraft:chorus_fruit", 563, false);
    private static final SimpleItemDefinition GOLDEN_APPLE = new SimpleItemDefinition("minecraft:golden_apple", 258, false);
    private static final SimpleItemDefinition POTION = new SimpleItemDefinition("minecraft:potion", 427, false);
    private static final int FENCE_Z = 8;
    private static final int WALL_X = 5;
    // The client skips a block without this compound. Geyser 2.12 writes a block_id in it.
    private static final NbtMap VANILLA_BLOCK_DATA = NbtMap.builder().putInt("block_id", 0).build();
    private static final long PIG_RUNTIME_ID = 30;
    private static final long PIG_UNIQUE_ID = -30;
    private static final long COW_RUNTIME_ID = 31;
    private static final long COW_UNIQUE_ID = -31;

    // The tests that each BoarSession26_*Test also runs
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface EveryCheckedVersion {
    }

    // The clients of these tests go to their own place in their first input, so Boar does not predict it.
    @Override
    Session finishSpawn() throws Exception {
        Session session = super.finishSpawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        if (player != null) {
            onLoop(session, () -> player.lostStateInput = true);
        }
        return session;
    }

    @Test
    void startsWithTheReferencesFilled() {
        assertTrue(Blocks.AIR.find().isPresent());
        assertTrue(Items.BOW.find().isPresent());
        assertEquals(1.8F, EntityDefinitions.PLAYER.find().orElseThrow().height());
    }

    @Test
    void addsThePlayerAtStartGameAndRemovesItAtDisconnect() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        assertNotNull(player);
        // Set by Boar's StartGame step.
        assertEquals(FakeSpectrumServer.RUNTIME_ID, player.runtimeEntityId);
        assertTrue(RECORDER.sent.contains(StartGamePacket.class));
        // Boar's movement checks skip a player in a loading screen.
        assertFalse(player.inLoadingScreen);

        this.client.session.get().disconnect();
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (Boar.getInstance().getPlayerManager().containsKey(session) && System.nanoTime() < deadline) {
            Thread.sleep(20);
        }
        assertFalse(Boar.getInstance().getPlayerManager().containsKey(session));
        assertTrue(player.future.isCancelled());
        this.assertNothingFailed();
    }

    @Test
    void showsBoarTheWorldATransferLeavesBehind() throws Exception {
        FakeSpectrumServer next = this.nextServer();
        try {
            Session session = this.spawn();
            session.transfer(next.address()).get(10, TimeUnit.SECONDS);

            assertTrue(RECORDER.sent.contains(ChangeDimensionPacket.class));
            assertTrue(RECORDER.sent.contains(LevelChunkPacket.class));
            this.assertNothingFailed();
        } finally {
            next.close();
        }
    }

    @Test
    void showsTheClientsAndServersPacketsToBoar() throws Exception {
        this.spawn();
        assertInstanceOf(RequestChunkRadiusPacket.class, this.server.await());
        assertFalse(assertInstanceOf(ClientCacheStatusPacket.class, this.server.await()).isSupported());

        this.client.session.get().sendPacket(authInput());
        while (!(this.server.await() instanceof PlayerAuthInputPacket)) {
            // The client's other packets.
        }
        assertTrue(RECORDER.received.contains(PlayerAuthInputPacket.class));

        SetEntityMotionPacket motion = new SetEntityMotionPacket();
        motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        motion.setMotion(Vector3f.from(0, 0.42, 0));
        this.server.send(motion);
        this.server.send(new Flush());
        this.client.await(SetEntityMotionPacket.class);
        assertTrue(RECORDER.sent.contains(SetEntityMotionPacket.class));
        // Boar's acknowledgment ends the batch.
        BedrockPacket next = this.client.received.poll(10, TimeUnit.SECONDS);
        assertTrue(assertInstanceOf(NetworkStackLatencyPacket.class, next).isFromServer());

        assertTrue(this.client.received.stream().noneMatch(packet -> packet instanceof DisconnectPacket));
        this.assertNothingFailed();
    }

    // A pitch past straight down fails Boar's Bad Packet B, and Boar kicks the player for it.
    @Test
    void logsAFlagToTheConsole() throws Exception {
        this.spawn();
        this.sendPitch(100);

        String flag = " INFO Boar - Boar > Tester failed Bad Packet (B) x1 claimedPitch=100.0, wrappedPitch=90.0" + System.lineSeparator();
        String log = this.awaitLog(flag);
        assertEquals(1, occurrences(log, flag), log);
        assertFalse(log.contains("§"), log);
        String kick = this.client.await(DisconnectPacket.class).getKickMessage();
        assertTrue(kick.endsWith("Invalid auth input packet!"), kick);
        this.assertNothingFailed();
    }

    // TestBoar's boar_alert_limit is 1. The test fails a check of its own, since Boar kicks the player at a flag of Bad Packet B.
    @Test
    void holdsBackFlagsPastTheAlertLimitAndCountsThemWhenThePlayerLeaves() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        BaseCheck check = new BaseCheck(player, "Limit", "", false);
        List<String> flags = this.violationsWhile(player, () -> onLoop(session, () -> {
            for (int i = 0; i < 5; i++) {
                check.fail("held");
            }
            return null;
        }));
        assertEquals(5, flags.size(), flags.toString());
        Thread.sleep(1100);
        onLoop(session, () -> {
            check.fail("held");
            return null;
        });

        String next = " INFO Boar - Boar > Tester failed Limit x6 held (+4 more)" + System.lineSeparator();
        String log = this.awaitLog(next);
        assertEquals(2, occurrences(log, "failed Limit"), log);
        assertTrue(log.contains(" x1 held" + System.lineSeparator()), log);
        assertEquals(1, occurrences(log, next), log);

        // 3 more in the same second, which only the player's leaving reports
        onLoop(session, () -> {
            for (int i = 0; i < 3; i++) {
                check.fail("held");
            }
            return null;
        });
        assertTrue(TestBoar.tracksAlertsOf(player));
        this.client.session.get().disconnect();
        String last = " INFO Boar - Boar > Tester failed Limit (+3 more)" + System.lineSeparator();
        log = this.awaitLog(last);
        assertEquals(3, occurrences(log, "failed Limit"), log);
        assertFalse(TestBoar.tracksAlertsOf(player));
        this.assertNothingFailed();
    }

    @Test
    void kicksForANegativeTickAndKeepsTheInputFromTheServer() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        String[] kick = new String[1];
        List<String> violations = this.violationsWhile(player, () -> {
            PlayerAuthInputPacket input = authInput();
            input.setTick(-5);
            this.client.session.get().sendPacket(input);
            kick[0] = this.client.await(DisconnectPacket.class).getKickMessage();
            return null;
        });
        assertEquals(List.of("BadPacketA impossible tick=-5"), violations);
        assertTrue(kick[0].endsWith("Impossible tick id=-5"), kick[0]);
        for (BedrockPacket packet; (packet = this.server.received.poll(1000, TimeUnit.MILLISECONDS)) != null; ) {
            assertFalse(packet instanceof PlayerAuthInputPacket input && input.getTick() == -5, packet.toString());
        }
        this.assertNothingFailed();
    }

    // A flag whose details have more than one line.
    @Test
    void logsTheLinesAfterTheFirstOfAFlagAtDebug() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        new BaseCheck(player, "MovementCorrection", "", false).fail("o: 0.5\npath: §cprediction\ntick=3");

        String n = System.lineSeparator();
        String log = this.awaitLog(" DEBUG Boar - path: prediction" + n + "tick=3" + n);
        assertEquals(1, occurrences(log, " INFO Boar - Boar > Tester failed MovementCorrection x1 o: 0.5" + n), log);
        this.assertNothingFailed();
    }

    @Test
    void reportsAFaultWhenAHookThrowsOnAClientPacket() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Thrower thrower = new Thrower(PlayerAuthInputPacket.class);
        this.insert(thrower);
        this.client.session.get().sendPacket(authInput());
        // The server still gets the packet.
        while (!(this.server.await() instanceof PlayerAuthInputPacket)) {
            // The client's other packets.
        }
        for (String place : List.of("hook Thrower before PlayerAuthInputPacket from the client", "hook Thrower after PlayerAuthInputPacket from the client")) {
            Fault fault = this.expectFault(place);
            assertSame(player, fault.player());
            assertSame(thrower.thrown, fault.cause());
        }
        this.assertNothingFailed();
    }

    @Test
    void reportsAFaultWhenAHookThrowsOnAServerPacket() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Thrower thrower = new Thrower(SetEntityMotionPacket.class);
        this.insert(thrower);
        SetEntityMotionPacket motion = new SetEntityMotionPacket();
        motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        motion.setMotion(Vector3f.from(0, 0.42, 0));
        this.server.send(motion);
        this.server.send(new Flush());
        // The client still gets the packet.
        assertEquals(Vector3f.from(0, 0.42, 0), this.client.await(SetEntityMotionPacket.class).getMotion());
        for (String place : List.of("hook Thrower before SetEntityMotionPacket to the client", "hook Thrower after SetEntityMotionPacket to the client")) {
            Fault fault = this.expectFault(place);
            assertSame(player, fault.player());
            assertSame(thrower.thrown, fault.cause());
        }
        this.assertNothingFailed();
    }

    @Test
    void reportsAFaultWhenAnAcknowledgmentThrowsAndAppliesTheNext() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        RuntimeException thrown = new IllegalStateException("thrown by the test");
        AtomicBoolean ranNext = new AtomicBoolean();
        this.client.received.clear();
        onLoop(session, () -> {
            player.queueAcknowledgment(new ThrowingAck(thrown));
            player.queueAcknowledgment(new NextAck(ranNext));
            player.getConnection().getChannel().flush();
            return null;
        });
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (!ranNext.get() && System.nanoTime() < deadline) {
            this.answerLatency();
            Thread.sleep(20);
        }
        assertTrue(ranNext.get());
        Fault fault = this.expectFault("acknowledgment ThrowingAck");
        assertSame(player, fault.player());
        assertSame(thrown, fault.cause());
        this.assertNothingFailed();
    }

    @Test
    void ticksOnAfterATickThatThrew() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        RuntimeException thrown = new IllegalStateException("thrown by the test");
        AtomicInteger keepalives = new AtomicInteger();
        BoarAcknowledgmentTransport transport = player.getAckTransport();
        // The next tick with nothing to wait for sends a keepalive, and so does the one after it.
        onLoop(session, () -> {
            player.setAckTransport(new BatchAcknowledgmentTransport(player) {
                @Override
                public void keepalive() {
                    if (keepalives.incrementAndGet() == 2) {
                        player.setAckTransport(transport);
                    }
                    throw thrown;
                }
            });
            return null;
        });
        this.answerUntil(session, () -> keepalives.get() == 2);
        for (int i = 0; i < 2; i++) {
            Fault fault = this.expectFault("tick");
            assertSame(player, fault.player());
            assertSame(thrown, fault.cause());
        }
        this.assertNothingFailed();
    }

    @Test
    void reportsAFaultWhenAPostTaskThrows() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        RuntimeException thrown = new IllegalStateException("thrown by the test");
        BoarPacketHook hook = new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void after(BoarPacketContext context, boolean fromClient) {
                if (!fromClient && context.packet() instanceof SetEntityMotionPacket) {
                    context.postTasks().add(() -> {
                        throw thrown;
                    });
                }
            }
        };
        this.insert(hook);
        SetEntityMotionPacket motion = new SetEntityMotionPacket();
        motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        motion.setMotion(Vector3f.from(0, 0.42, 0));
        this.server.send(motion);
        this.server.send(new Flush());
        // The client still gets the packet.
        assertEquals(Vector3f.from(0, 0.42, 0), this.client.await(SetEntityMotionPacket.class).getMotion());
        Fault fault = this.expectFault("task after SetEntityMotionPacket to the client");
        assertSame(player, fault.player());
        assertSame(thrown, fault.cause());
        assertTrue(fault.serverPacket());
        this.assertNothingFailed();
    }

    @Test
    void runsTheHooksAfterOneThatThrowsWithTheCancelOfTheOnesBeforeIt() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Thrower thrower = new Thrower(TextPacket.class);
        List<Boolean> seenCancelled = new CopyOnWriteArrayList<>();
        BoarPacketHook canceller = everyPacket(context -> context.cancel("cancelled by the test"));
        BoarPacketHook after = everyPacket(context -> seenCancelled.add(context.cancelled()));
        assertTrue(throughPipeline(session, player, true, canceller, thrower, after).cancelled());
        assertTrue(throughPipeline(session, player, false, canceller, thrower, after).cancelled());
        assertEquals(List.of(true, true), seenCancelled);
        for (String place : List.of("hook Thrower before TextPacket from the client", "hook Thrower after TextPacket from the client", "hook Thrower before TextPacket to the client",
                "hook Thrower after TextPacket to the client")) {
            Fault fault = this.expectFault(place);
            assertSame(player, fault.player());
            assertSame(thrower.thrown, fault.cause());
        }
        this.assertNothingFailed();
    }

    // No hook can take back a cancel.
    @Test
    void keepsTheCancelOfAHook() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        BoarPacketHook canceller = everyPacket(context -> context.cancel("cancelled by the test"));
        for (boolean fromClient : new boolean[]{true, false}) {
            BoarPacketContext cancelled = throughPipeline(session, player, fromClient, canceller);
            assertTrue(cancelled.cancelled());
            assertTrue(cancelled.cancelStep().startsWith("hook " + BoarSessionBase.class.getName() + "$"), cancelled.cancelStep());
            assertEquals("cancelled by the test", cancelled.cancelReason());
        }
        this.assertNothingFailed();
    }

    @Test
    void runsTheAfterHooksInTheOrderTheyWereRegistered() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<String> seen = new CopyOnWriteArrayList<>();
        BoarPacketHook first = new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void after(BoarPacketContext context, boolean fromClient) {
                seen.add("first");
            }
        };
        BoarPacketHook second = new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void after(BoarPacketContext context, boolean fromClient) {
                seen.add("second");
            }
        };
        for (boolean fromClient : new boolean[]{true, false}) {
            throughPipeline(session, player, fromClient, first, second);
        }
        assertEquals(List.of("first", "second", "first", "second"), seen);
        this.assertNothingFailed();
    }

    @Test
    void givesThePacketTheHooksSaw() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<BedrockPacket> seen = new CopyOnWriteArrayList<>();
        BoarPacketHook watcher = everyPacket(context -> seen.add(context.packet()));
        for (boolean fromClient : new boolean[]{true, false}) {
            BoarPacketContext context = throughPipeline(session, player, fromClient, watcher);
            assertSame(seen.getLast(), context.packet());
            assertSame(player, context.player());
        }
        this.assertNothingFailed();
    }

    @Test
    void runsNoTaskOfAServerPacketAHookCancelled() throws Exception {
        Session session = this.spawn();
        AtomicInteger ran = new AtomicInteger();
        BoarPacketHook hook = new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void before(BoarPacketContext context, boolean fromClient) {
                if (!fromClient && context.packet() instanceof SetEntityMotionPacket motion && motion.getRuntimeEntityId() == 4242) {
                    context.postTasks().add(ran::incrementAndGet);
                    context.cancel("cancelled by the test");
                }
            }
        };
        this.insert(hook);
        for (long runtimeId : new long[]{4242, FakeSpectrumServer.RUNTIME_ID}) {
            SetEntityMotionPacket motion = new SetEntityMotionPacket();
            motion.setRuntimeEntityId(runtimeId);
            motion.setMotion(Vector3f.ZERO);
            this.server.send(motion);
        }
        this.server.send(new Flush());
        assertEquals(FakeSpectrumServer.RUNTIME_ID, this.client.await(SetEntityMotionPacket.class).getRuntimeEntityId());
        assertEquals(0, onLoop(session, ran::get));
        this.assertNothingFailed();
    }

    @Test
    void reportsAFaultWithTheChunksPositionWhenItCannotDecodeAChunk() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.client.session.get().sendPacket(authInput());
        awaitOnLoop(session, () -> player.tick != -1);
        long tick = onLoop(session, () -> player.tick);
        assertNotEquals(-1, tick);
        // No sub-chunk has version 7.
        this.server.send(chunk(30, -20, Unpooled.wrappedBuffer(new byte[]{7})));
        this.server.send(new Flush());
        // The client still gets the chunk.
        while (this.client.await(LevelChunkPacket.class).getChunkX() != 30) {
            // The chunks from before
        }
        Fault fault = this.expectFault("chunk decode");
        assertSame(player, fault.player());
        assertEquals("chunk 30,-20", fault.detail());
        assertEquals(tick, fault.tick());
        assertEquals("Unknown sub-chunk version: 7", fault.cause().getMessage());
        this.assertNothingFailed();
    }

    @Test
    void reportsAFaultForEachPartOfAnItemItCannotRead() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        PlayerItemInUse tracker = player.getItemInUse();
        Item bucket = Items.BUCKET.find().orElseThrow();
        RuntimeException noComponents = new IllegalStateException("no components");
        RuntimeException noIdentifier = new IllegalStateException("no identifier");
        ItemData item = ItemData.builder().definition(new BrokenItem(noIdentifier, noComponents)).count(1).build();
        assertFalse(onLoop(session, () -> tracker.canBeUsed(item, bucket)));
        Fault useDuration = this.expectFault("use duration read");
        assertSame(player, useDuration.player());
        assertSame(noComponents, useDuration.cause());
        Fault identifier = this.expectFault("item identifier read");
        assertSame(player, identifier.player());
        assertSame(noIdentifier, identifier.cause());

        // The identifier of the item in use is read in another place.
        RuntimeException noIdentifierInUse = new IllegalStateException("no identifier in use");
        ItemData used = ItemData.builder().definition(new BrokenItem(noIdentifierInUse, noComponents)).count(1).build();
        assertFalse(onLoop(session, () -> {
            tracker.setStack(used);
            tracker.setItem(bucket);
            tracker.setWasUsing(true);
            player.actorDataFlag.set(EntityFlag.USING_ITEM, true);
            try {
                return tracker.isPastConsumeDuration();
            } finally {
                tracker.setStack(ItemData.AIR);
                tracker.setItem(null);
                tracker.setWasUsing(false);
                player.actorDataFlag.set(EntityFlag.USING_ITEM, false);
            }
        }));
        assertSame(noIdentifierInUse, this.expectFault("item identifier read").cause());

        // So are its use modifiers, once when its use starts from Boar's held item, and the slowdown is then the client's default.
        this.giveAndAcknowledge(session, player, 0, stones());
        Item bow = Items.BOW.find().orElseThrow();
        assertEquals(0.35F, onLoop(session, () -> {
            try {
                assertTrue(tracker.startFromTransaction(used, bow));
                return tracker.getSlowdownFactor();
            } finally {
                tracker.release();
            }
        }));
        assertSame(noComponents, this.expectFault("use modifiers read").cause());
        assertSame(noComponents, this.expectFault("use duration read").cause());
        assertSame(noComponents, this.expectFault("cooldown read").cause());
        for (int read = 0; read < 3; read++) {
            assertSame(noIdentifierInUse, this.expectFault("item identifier read").cause());
        }
        this.assertNothingFailed();
    }

    @Test
    void logsTheFirstFaultOfAKindThenOneCountAMinute() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        long tick = onLoop(session, () -> player.tick);
        AtomicLong now = new AtomicLong();
        LogFaultListener listener = new LogFaultListener(now::get);
        Throwable cause = new IllegalStateException("thrown by the test");
        String kind = "the log test: java.lang.IllegalStateException at " + BoarSessionTest.class.getName() + ".logsTheFirstFaultOfAKindThenOneCountAMinute(BoarSessionTest.java:" + cause.getStackTrace()[0].getLineNumber() + ")";
        String n = System.lineSeparator();

        listener.onFault(Fault.of(player, "the log test", "the first detail", cause));
        String log = this.logged.toString(StandardCharsets.UTF_8);
        assertEquals(1, occurrences(log, " ERROR Boar - Error in the log test for Tester, tick " + tick + ": the first detail (Boar went on)" + n + "java.lang.IllegalStateException: thrown by the test" + n + "\tat "), log);

        this.logged.reset();
        now.set(TimeUnit.SECONDS.toNanos(59));
        listener.onFault(Fault.of(player, "the log test", "the second detail", cause));
        listener.onFault(Fault.of(null, "the log test", null, cause));
        listener.flush(false);
        assertFalse(this.logged.toString(StandardCharsets.UTF_8).contains("the log test"), this.logged.toString(StandardCharsets.UTF_8));

        // 1 minute after the first line
        now.set(TimeUnit.SECONDS.toNanos(60));
        listener.onFault(Fault.of(player, "the log test", "the third detail", cause));
        log = this.logged.toString(StandardCharsets.UTF_8);
        assertEquals(1, occurrences(log, " ERROR Boar - Error in " + kind + ", 3 more for 1 player" + n), log);
        assertFalse(log.contains("\tat ") || log.contains("detail"), log);

        // With debug-mode on, each fault that gets no report of its own is a line.
        this.logged.reset();
        Boar.getConfig().setDebugMode(true);
        try {
            listener.onFault(Fault.of(player, "the log test", "the fourth detail", cause));
        } finally {
            Boar.getConfig().setDebugMode(false);
        }
        log = this.logged.toString(StandardCharsets.UTF_8);
        assertEquals(1, occurrences(log, " WARN Boar - Tester: error in the log test, the fourth detail: java.lang.IllegalStateException: thrown by the test (Boar went on)" + n), log);
        assertFalse(log.contains(" ERROR "), log);

        // The count of a burst that ended
        this.logged.reset();
        listener.flush(false);
        assertFalse(this.logged.toString(StandardCharsets.UTF_8).contains("the log test"), this.logged.toString(StandardCharsets.UTF_8));
        listener.flush(true);
        log = this.logged.toString(StandardCharsets.UTF_8);
        assertEquals(1, occurrences(log, " ERROR Boar - Error in " + kind + ", 1 more for 1 player" + n), log);

        // A fault with no player, and one with nothing thrown
        this.logged.reset();
        listener.onFault(Fault.of(null, "the log test without a player", null, cause));
        listener.onFault(Fault.of(null, "the log test with nothing thrown", "its detail", null));
        log = this.logged.toString(StandardCharsets.UTF_8);
        assertEquals(1, occurrences(log, " ERROR Boar - Error in the log test without a player (Boar went on)" + n + "java.lang.IllegalStateException: thrown by the test" + n), log);
        assertEquals(1, occurrences(log, " ERROR Boar - Error in the log test with nothing thrown: its detail (Boar went on)" + n), log);
    }

    @Test
    void logsEachErrorOfAFaultListenerOnceAndStillTellsTheOthers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        BoarFaultRegistry registry = new BoarFaultRegistry();
        List<Fault> told = new ArrayList<>();
        registry.register(fault -> {
            if (fault.detail() == null) {
                throw new IllegalStateException("thrown by the test");
            }
            throw new IllegalStateException("thrown in another line");
        });
        registry.register(told::add);
        Fault fault = Fault.of(player, "the registry test", null, new IllegalArgumentException());
        Fault other = Fault.of(player, "the registry test", "a detail", new IllegalArgumentException());
        for (int i = 0; i < 3; i++) {
            registry.dispatch(fault);
        }
        registry.dispatch(other);
        registry.dispatch(other);
        assertEquals(List.of(fault, fault, fault, other, other), told);
        String log = this.logged.toString(StandardCharsets.UTF_8);
        assertEquals(1, occurrences(log, " threw for Tester" + System.lineSeparator() + "java.lang.IllegalStateException: thrown by the test"), log);
        assertEquals(1, occurrences(log, " threw for Tester" + System.lineSeparator() + "java.lang.IllegalStateException: thrown in another line"), log);
        assertEquals(2, occurrences(log, "fault listener "), log);
    }

    @Test
    void alertsTheStaffOfAFault() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Staff staff = new Staff(UUID.randomUUID(), new CopyOnWriteArrayList<>());
        Throwable cause = new IllegalStateException("thrown by the test");
        Boar.getInstance().getAlertManager().addAlert(staff);
        try {
            player.fault("the staff test", "a detail", cause);
        } finally {
            Boar.getInstance().getAlertManager().removeAlert(staff);
        }
        assertEquals(List.of("Boar > Error in the staff test for Tester: IllegalStateException (Boar went on)"), staff.messages().stream().map(message -> message.replaceAll("§.", "")).toList());
        assertSame(cause, this.expectFault("the staff test").cause());
        this.assertNothingFailed();
    }

    // Each fault has a place of its own, so that each is logged in full and expectFault takes it from the log.
    @Test
    void keepsThePlayerAtNineteenFaultsWithinASecondAndRemovesItAtTwenty() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        onLoop(session, () -> {
            for (int i = 0; i < 19; i++) {
                player.fault("the removal test " + i, "a detail");
            }
            return null;
        });
        // A removal would run on the event loop before this.
        assertFalse(onLoop(session, player::isClosed));
        onLoop(session, () -> {
            player.fault("the removal test 19", "a detail");
            return null;
        });

        String kick = this.client.await(DisconnectPacket.class).getKickMessage();
        assertTrue(kick.endsWith(" Something went wrong. Please join again."), kick);
        this.awaitLog(" WARN Boar - Boar removed Tester for faults, the last one: the removal test 19" + System.lineSeparator());
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (Boar.getInstance().getPlayerManager().containsKey(session) && System.nanoTime() < deadline) {
            Thread.sleep(20);
        }
        assertFalse(Boar.getInstance().getPlayerManager().containsKey(session));
        for (int i = 0; i < 20; i++) {
            this.expectFault("the removal test " + i);
        }
        this.assertNothingFailed();
    }

    @Test
    void disconnectsTheClientWhenBoarSendsThePlayerOffTheServer() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        player.getSession().disconnectFromServer("the test's reason");

        assertEquals("the test's reason", this.client.await(DisconnectPacket.class).getKickMessage());
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (Boar.getInstance().getPlayerManager().containsKey(session) && System.nanoTime() < deadline) {
            Thread.sleep(20);
        }
        assertFalse(Boar.getInstance().getPlayerManager().containsKey(session));
        this.assertNothingFailed();
    }

    // The checks step throws at the server's own latency packet. Boar waits for its answer, so the packet must still reach the client, or nothing would end the wait.
    @Test
    void passesTheServersLatencyPacketWhenAStepThrowsAtIt() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        RuntimeException thrown = new IllegalStateException("thrown by the test");
        onLoop(session, () -> player.getCheckHolder().put(ThrowsAtLatency.class, new ThrowsAtLatency(player, thrown)));
        long wait = Boar.getConfig().maxLatencyWait();
        Boar.getConfig().setMaxLatencyWait(1000);
        try {
            NetworkStackLatencyPacket ping = new NetworkStackLatencyPacket();
            ping.setTimestamp(777_777_777L);
            ping.setFromServer(true);
            this.server.send(ping);
            this.server.send(new Flush());
            long end = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(1500);
            boolean got = false;
            while (System.nanoTime() < end) {
                for (BedrockPacket packet; (packet = this.client.received.poll(10, TimeUnit.MILLISECONDS)) != null; ) {
                    assertFalse(packet instanceof DisconnectPacket, packet.toString());
                    if (packet instanceof NetworkStackLatencyPacket latency && latency.isFromServer()) {
                        got |= latency.getTimestamp() == 777_777_777L;
                        this.answer(latency);
                    }
                }
            }
            assertTrue(got);
        } finally {
            Boar.getConfig().setMaxLatencyWait(wait);
        }
        assertFalse(onLoop(session, player::isClosed));
        assertEquals(Fault.Action.STATE_LOST, this.expectFault("step checks on NetworkStackLatencyPacket to the client").action());
        this.assertNothingFailed();
    }

    // The checks step throws at the server's knockback of the player, after the velocity step queued it. The client must still get the knockback, and Boar applies it once
    // the client answers, or Boar and the server would lose it. A motion of another entity is still dropped.
    @Test
    void passesTheKnockbackOfThePlayerWhenAStepThrowsAtIt() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        RuntimeException thrown = new IllegalStateException("thrown by the test");
        onLoop(session, () -> player.getCheckHolder().put(ThrowsAtMotion.class, new ThrowsAtMotion(player, thrown)));
        SetEntityMotionPacket other = new SetEntityMotionPacket();
        other.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID + 100);
        other.setMotion(Vector3f.from(0, 0.2, 0));
        SetEntityMotionPacket knockback = new SetEntityMotionPacket();
        knockback.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        knockback.setMotion(Vector3f.from(0.4, 0.42, 0));
        this.server.send(other);
        this.server.send(knockback);
        this.server.send(new Flush());
        assertEquals(Vector3f.from(0.4, 0.42, 0), this.answerLatencyAfter(SetEntityMotionPacket.class).getMotion());
        awaitOnLoop(session, () -> player.certainVelocity != null && player.certainVelocity.getVelocity().y == 0.42F);
        assertEquals(Fault.Action.DROPPED, this.expectFault("step checks on SetEntityMotionPacket to the client").action());
        assertEquals(Fault.Action.STATE_LOST, this.expectFault("step checks on SetEntityMotionPacket to the client").action());
        this.assertNothingFailed();
    }

    // The server sends a game mode Boar does not know (99). The client gets it, and Boar keeps its game type, with no fault.
    @Test
    void keepsItsGameTypeForAGameModeItDoesNotKnow() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        SetPlayerGameTypePacket unknown = new SetPlayerGameTypePacket();
        unknown.setGamemode(99);
        this.server.send(unknown);
        this.server.send(new Flush());
        assertEquals(99, this.answerLatencyAfter(SetPlayerGameTypePacket.class).getGamemode());
        assertEquals(GameType.SURVIVAL, onLoop(session, () -> player.actorGameType.gameType));
        this.assertNothingFailed();
    }

    // The checks step throws at the player's own game type, metadata, glide boost and ride, with mitigations on. The client gets each, as the server applied them.
    @Test
    void passesThePlayersOwnPacketsWhenAStepThrowsAtThem() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        RuntimeException thrown = new IllegalStateException("thrown by the test");
        onLoop(session, () -> player.getCheckHolder().put(ThrowsAtEveryPacket.class, new ThrowsAtEveryPacket(player, thrown)));
        SetPlayerGameTypePacket setGameType = new SetPlayerGameTypePacket();
        setGameType.setGamemode(GameType.SURVIVAL.ordinal());
        UpdatePlayerGameTypePacket updateGameType = new UpdatePlayerGameTypePacket();
        updateGameType.setGameType(GameType.SURVIVAL);
        updateGameType.setEntityId(FakeSpectrumServer.UNIQUE_ID);
        SetEntityDataPacket data = new SetEntityDataPacket();
        data.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        data.getMetadata().setFlag(EntityFlag.SNEAKING, false);
        MovementEffectPacket boost = new MovementEffectPacket();
        boost.setEntityRuntimeId(FakeSpectrumServer.RUNTIME_ID);
        boost.setEffectType(MovementEffectType.GLIDE_BOOST);
        boost.setDuration(10);
        SetEntityLinkPacket link = new SetEntityLinkPacket();
        link.setEntityLink(new EntityLinkData(BOAT_UNIQUE_ID, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.REMOVE, false, false));
        for (BedrockPacket packet : List.<BedrockPacket>of(setGameType, updateGameType, data, boost, link)) {
            this.server.send(packet);
            this.server.send(new Flush());
            this.answerLatencyAfter(packet.getClass());
            assertEquals(Fault.Action.STATE_LOST, this.expectFault("step checks on " + packet.getClass().getSimpleName() + " to the client").action());
        }
        this.assertNothingFailed();
    }

    // With mitigations off, so that no setback comes between the moves, the checks step throws at the knockback of the player, so Boar may have missed part of it. Boar predicts a move
    // while the answer waits, takes the client's move in the input after the answer, and predicts the next one. A second throw within 5 seconds gives no exempt input.
    @Test
    void takesTheClientsMovementInTheInputAfterTheAnswerToAPacketWhoseStepThrew() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 20);
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        RuntimeException thrown = new IllegalStateException("thrown by the test");
        onLoop(session, () -> player.getCheckHolder().put(ThrowsAtMotion.class, new ThrowsAtMotion(player, thrown)));
        List<NetworkStackLatencyPacket> latency = this.throwAtAKnockback();
        List<String> paths = new ArrayList<>();
        paths.add(this.moveUp(session, player, feet, 1, 21));
        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.lostStateInput);
        paths.add(this.moveUp(session, player, feet, 2, 22));
        paths.add(this.moveUp(session, player, feet, 3, 23));
        for (NetworkStackLatencyPacket packet : this.throwAtAKnockback()) {
            this.answer(packet);
        }
        paths.add(this.moveUp(session, player, feet, 4, 24));
        assertEquals(List.of("prediction", "exempted", "prediction", "prediction"), paths);
        this.assertNothingFailed();
    }

    // Has the server knock the player back, which the test's check throws at, and returns the latency packets after it.
    private List<NetworkStackLatencyPacket> throwAtAKnockback() throws Exception {
        SetEntityMotionPacket knockback = new SetEntityMotionPacket();
        knockback.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        knockback.setMotion(Vector3f.from(0.4, 0.42, 0));
        this.server.send(knockback);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(SetEntityMotionPacket.class);
        assertEquals(Fault.Action.NONE, this.expectFault("step checks on SetEntityMotionPacket to the client").action());
        return latency;
    }

    // Sends an input with this tick whose feet are this many blocks over the floor, with no move in its delta, and returns the path Boar's movement trace took for it.
    private String moveUp(Session session, BoarPlayer player, Vector3i feet, float up, int tick) throws Exception {
        long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
        PlayerAuthInputPacket input = authInput();
        input.setPosition(eyes(feet).add(0, up, 0));
        input.setTick(tick);
        this.client.session.get().sendPacket(input);
        awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() > before);
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        String path = trace.substring(trace.lastIndexOf("path: ") + "path: ".length());
        return path.split("[ \n]", 2)[0];
    }

    // The checks step throws at one of Boar's own keepalives on a quiet server. Boar sends no other keepalive while it waits for that one's answer, so the keepalive must still reach the client.
    @Test
    void passesBoarsOwnKeepaliveWhenAStepThrowsAtIt() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        // Answers what the spawn left waiting, before the short wait.
        this.answerLatencyFor(300);
        RuntimeException thrown = new IllegalStateException("thrown by the test");
        onLoop(session, () -> player.getCheckHolder().put(ThrowsAtKeepalive.class, new ThrowsAtKeepalive(player, thrown)));
        long wait = Boar.getConfig().maxLatencyWait();
        Boar.getConfig().setMaxLatencyWait(500);
        int answered;
        try {
            answered = this.answerLatencyFor(1500);
        } finally {
            Boar.getConfig().setMaxLatencyWait(wait);
        }
        assertTrue(answered >= 3, String.valueOf(answered));
        assertFalse(onLoop(session, player::isClosed));
        Fault fault = this.expectFault("step checks on NetworkStackLatencyPacket to the client");
        assertSame(thrown, fault.cause());
        assertEquals(Fault.Action.STATE_LOST, fault.action());
        this.assertNothingFailed();
    }

    // Answers each latency packet the client gets for this long, fails at a disconnect, and returns how many it answered.
    private int answerLatencyFor(long millis) throws Exception {
        int answered = 0;
        long end = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(millis);
        while (System.nanoTime() < end) {
            for (BedrockPacket packet; (packet = this.client.received.poll(10, TimeUnit.MILLISECONDS)) != null; ) {
                assertFalse(packet instanceof DisconnectPacket, packet.toString());
                if (packet instanceof NetworkStackLatencyPacket latency && latency.isFromServer()) {
                    this.answer(latency);
                    answered++;
                }
            }
        }
        return answered;
    }

    // The client answers each latency packet 600 milliseconds late, within max-latency-wait of a second. A timeout from its last answer would remove it.
    @Test
    void keepsAPlayerWhoseClientAnswersLateButWithinTheWait() throws Exception {
        Session session = this.spawn();
        long wait = Boar.getConfig().maxLatencyWait();
        Boar.getConfig().setMaxLatencyWait(1000);
        try {
            Map<NetworkStackLatencyPacket, Long> due = new HashMap<>();
            long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
            while (System.nanoTime() < end) {
                for (BedrockPacket packet; (packet = this.client.received.poll(10, TimeUnit.MILLISECONDS)) != null; ) {
                    assertFalse(packet instanceof DisconnectPacket, packet.toString());
                    if (packet instanceof NetworkStackLatencyPacket latency && latency.isFromServer()) {
                        due.put(latency, System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(600));
                    }
                }
                for (Iterator<Map.Entry<NetworkStackLatencyPacket, Long>> answers = due.entrySet().iterator(); answers.hasNext(); ) {
                    Map.Entry<NetworkStackLatencyPacket, Long> answer = answers.next();
                    if (System.nanoTime() >= answer.getValue()) {
                        this.answer(answer.getKey());
                        answers.remove();
                    }
                }
            }
        } finally {
            Boar.getConfig().setMaxLatencyWait(wait);
        }
        assertFalse(onLoop(session, () -> Boar.getInstance().getPlayerManager().get(session).isClosed()));
        this.assertNothingFailed();
    }

    // The client answers nothing. It times out, goes to the fallback server, is not timed out there at once, and is timed out there again after the wait.
    @Test
    void timesOutAPlayerAgainOnTheFallbackServerAfterAFullWait() throws Exception {
        FakeSpectrumServer fallback = this.nextServer();
        this.fallbackServer = fallback.address();
        long wait = Boar.getConfig().maxLatencyWait();
        try {
            Session session = this.spawn();
            Boar.getConfig().setMaxLatencyWait(1000);
            fallback.request.get(10, TimeUnit.SECONDS);
            while (!(fallback.await() instanceof SetLocalPlayerAsInitializedPacket)) {
                // The client's packets before its spawn on the fallback server.
            }
            // Half the wait, which the move to the fallback server began again.
            Thread.sleep(500);
            assertFalse(onLoop(session, () -> Boar.getInstance().getPlayerManager().get(session).isClosed()));
            assertTrue(this.client.received.stream().noneMatch(DisconnectPacket.class::isInstance));

            String kick = this.client.await(DisconnectPacket.class).getKickMessage();
            assertTrue(kick.endsWith(" Timed out!"), kick);
            this.assertNothingFailed();
        } finally {
            Boar.getConfig().setMaxLatencyWait(wait);
            fallback.close();
        }
    }

    // 20 faults within a second remove the player, which boarium sends to the fallback server with the same Boar player.
    // 20 more there remove it again, and since it is on the fallback server already, boarium disconnects it.
    @Test
    void sendsThePlayerToTheFallbackServerWhenBoarRemovesIt() throws Exception {
        FakeSpectrumServer fallback = this.nextServer();
        this.fallbackServer = fallback.address();
        try {
            Session session = this.spawn();
            BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
            this.faults(session, player, 0);

            fallback.request.get(10, TimeUnit.SECONDS);
            while (!(fallback.await() instanceof SetLocalPlayerAsInitializedPacket)) {
                // The client's packets before its spawn on the fallback server.
            }
            assertSame(player, Boar.getInstance().getPlayerManager().get(session));
            assertTrue(this.client.received.stream().noneMatch(DisconnectPacket.class::isInstance));
            this.faults(session, player, 20);

            String kick = this.client.await(DisconnectPacket.class).getKickMessage();
            assertTrue(kick.endsWith(" Something went wrong. Please join again."), kick);
            for (int i = 0; i < 40; i++) {
                this.expectFault("the fallback test " + i);
            }
            this.assertNothingFailed();
        } finally {
            fallback.close();
        }
    }

    // 20 faults of places of their own, numbered from first.
    private void faults(Session session, BoarPlayer player, int first) throws Exception {
        onLoop(session, () -> {
            for (int i = first; i < first + 20; i++) {
                player.fault("the fallback test " + i, "a detail");
            }
            return null;
        });
    }

    // A player whose login has not ended is disconnected with Boar's reason, not sent to the fallback server.
    @Test
    void disconnectsAPlayerThatTimesOutBeforeItsLoginEnds() throws Exception {
        FakeSpectrumServer fallback = this.nextServer();
        this.fallbackServer = fallback.address();
        long wait = Boar.getConfig().maxLatencyWait();
        Boar.getConfig().setMaxLatencyWait(300);
        try {
            this.login(processors, 7);
            String kick = this.client.await(DisconnectPacket.class).getKickMessage();
            assertTrue(kick.endsWith(" Timed out!"), kick);
            assertFalse(fallback.request.isDone());
            this.assertNothingFailed();
        } finally {
            Boar.getConfig().setMaxLatencyWait(wait);
            fallback.close();
        }
    }

    // 20 faults during a transfer, which then succeeds, remove the player: the removal was about the server the player left, so it stays on the new one.
    // 20 faults there remove it again, which sends it to the fallback server.
    @Test
    void keepsThePlayerOnTheServerItMovesToWhenBoarRemovesItDuringTheMove() throws Exception {
        FakeSpectrumServer next = this.nextServer();
        FakeSpectrumServer fallback = this.nextServer();
        this.fallbackServer = fallback.address();
        try {
            Session session = this.spawn();
            BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
            CompletableFuture<Void> moved = onLoop(session, () -> session.transfer(next.address()));
            // On the event loop after the transfer began.
            this.faults(session, player, 100);
            moved.get(10, TimeUnit.SECONDS);
            this.awaitLog("Tester is moving to another server, so its removal from the last one is ignored");
            assertEquals(next.address(), session.serverAddress());
            assertFalse(fallback.request.isDone());

            this.faults(session, player, 120);
            fallback.request.get(10, TimeUnit.SECONDS);
            for (int i = 100; i < 140; i++) {
                this.expectFault("the fallback test " + i);
            }
            this.assertNothingFailed();
        } finally {
            next.close();
            fallback.close();
        }
    }

    // Boar removes the player during a transfer to a server that is gone. The removal is ignored, and the failed transfer sends the player to the fallback server.
    @Test
    void sendsThePlayerToTheFallbackServerWhenATransferFailsAfterARemovalDuringIt() throws Exception {
        FakeSpectrumServer gone = this.nextServer();
        gone.close();
        FakeSpectrumServer fallback = this.nextServer();
        this.fallbackServer = fallback.address();
        try {
            Session session = this.spawn();
            BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
            onLoop(session, () -> {
                session.transfer(gone.address());
                player.getSession().disconnectFromServer("the removal");
                return null;
            });
            fallback.request.get(10, TimeUnit.SECONDS);
            this.assertNothingFailed();
        } finally {
            fallback.close();
        }
    }

    // The client answers each latency packet but takes three times max-latency-wait to spawn.
    @Test
    void keepsAPlayerWhoseClientAnswersDuringASlowSpawn() throws Exception {
        long wait = Boar.getConfig().maxLatencyWait();
        Boar.getConfig().setMaxLatencyWait(300);
        try {
            this.login(processors, 7);
            this.startGame = this.client.await(StartGamePacket.class);
            long end = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(900);
            while (System.nanoTime() < end) {
                for (BedrockPacket packet; (packet = this.client.received.poll(20, TimeUnit.MILLISECONDS)) != null; ) {
                    assertFalse(packet instanceof DisconnectPacket, packet.toString());
                    if (packet instanceof NetworkStackLatencyPacket latency && latency.isFromServer()) {
                        this.answer(latency);
                    }
                }
            }
        } finally {
            Boar.getConfig().setMaxLatencyWait(wait);
        }
        Session session = this.finishSpawn();
        assertFalse(onLoop(session, () -> Boar.getInstance().getPlayerManager().get(session).isClosed()));
        this.assertNothingFailed();
    }

    // The test client answers no latency packet.
    @Test
    void takesAPlayerWhoseClientStopsAnsweringOffItsServer() throws Exception {
        this.spawn();
        long wait = Boar.getConfig().maxLatencyWait();
        Boar.getConfig().setMaxLatencyWait(300);
        try {
            String kick = this.client.await(DisconnectPacket.class).getKickMessage();
            assertTrue(kick.endsWith(" Timed out!"), kick);
        } finally {
            Boar.getConfig().setMaxLatencyWait(wait);
        }
        this.assertNothingFailed();
    }

    private void sendPitch(float pitch) throws Exception {
        PlayerAuthInputPacket input = authInput();
        input.setRotation(Vector3f.from(pitch, 0, 0));
        this.client.session.get().sendPacket(input);
    }

    // The log once it has this text. Fails if it does not have it within 10 seconds.
    private String awaitLog(String text) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (!this.logged.toString(StandardCharsets.UTF_8).contains(text) && System.nanoTime() < deadline) {
            Thread.sleep(20);
        }
        String log = this.logged.toString(StandardCharsets.UTF_8);
        assertTrue(log.contains(text), log);
        return log;
    }

    private static int occurrences(String text, String part) {
        return text.split(Pattern.quote(part), -1).length - 1;
    }

    // The server sends a motion hint and player lists as bytes. boarium decodes the hint for Boar, which does not change it, so the hint too passes as the server's bytes. It passes each player list as the server's bytes, also those the library would change or could not read.
    @Test
    @EveryCheckedVersion
    void decodesTheMotionHintsAndPassesThePlayerListsAsTheServersBytes() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<byte[]> lists = this.takeFromTheClient(PlayerListPacket.class);
        MotionPredictionHintsPacket hint = new MotionPredictionHintsPacket();
        hint.setRuntimeEntityId(12345);
        hint.setMotion(Vector3f.from(0.25, -0.5, 1.5));
        hint.setOnGround(true);
        this.server.sendUndecoded(hint);
        this.server.send(new Flush());
        assertArrayEquals(this.encoded(hint), this.encoded(this.client.await(MotionPredictionHintsPacket.class)));
        assertTrue(RECORDER.sent.contains(MotionPredictionHintsPacket.class), RECORDER.sent.toString());

        List<byte[]> variants = this.playerLists();
        for (byte[] list : variants) {
            this.server.sendUndecoded(list);
        }
        this.server.send(new SetTimePacket());
        this.server.send(new Flush());
        this.client.await(SetTimePacket.class);
        assertEquals(variants.size(), lists.size());
        for (int i = 0; i < variants.size(); i++) {
            assertArrayEquals(variants.get(i), lists.get(i), "player list " + i);
        }
        assertTrue(this.client.session.get().isConnected());
        assertFalse(RECORDER.sent.contains(PlayerListPacket.class), RECORDER.sent.toString());
        assertEquals(Map.of(), onLoop(session, () -> Map.copyOf(player.listedPlayers)));
        this.assertNothingFailed();
    }

    // An ordinary list that adds a player and one that removes it, then lists the library would change or could not read: a 64x64 cape, a 512x512 skin, 600 KiB of geometry, 3 bytes after the end, a build platform it does not know, and from protocol 2168 another value in the byte after an entry's action. Each is a packet's header and body.
    private List<byte[]> playerLists() {
        UUID other = new UUID(0, 1);
        List<byte[]> lists = new ArrayList<>();
        lists.add(this.withHeader(playerList(added(other, skin(64, 64, ImageData.EMPTY, 4096)))));
        PlayerListPacket.Entry removed = new PlayerListPacket.Entry(other);
        removed.setAction(PlayerListPacket.Action.REMOVE);
        PlayerListPacket removal = playerList(removed);
        removal.setAction(PlayerListPacket.Action.REMOVE);
        lists.add(this.withHeader(removal));
        lists.add(this.withHeader(playerList(added(other, skin(64, 64, ImageData.of(64, 64, new byte[ImageData.DOUBLE_SKIN_SIZE]), 4096)))));
        lists.add(this.withHeader(playerList(added(other, skin(512, 512, ImageData.EMPTY, 4096)))));
        lists.add(this.withHeader(playerList(added(other, skin(64, 64, ImageData.EMPTY, 600 * 1024)))));
        byte[] ordinary = lists.getFirst();
        byte[] trailing = Arrays.copyOf(ordinary, ordinary.length + 3);
        trailing[ordinary.length] = 1;
        trailing[ordinary.length + 1] = 2;
        trailing[ordinary.length + 2] = 3;
        lists.add(trailing);
        byte[] platform = ordinary.clone();
        // The build platform is a little-endian int right before the skin's ID, which starts with its length.
        byte[] skinId = SKIN_ID.getBytes(StandardCharsets.UTF_8);
        int at = -1;
        for (int i = 0; i + 5 < platform.length && at < 0; i++) {
            if (platform[i] == BuildPlatform.UWP.getId() && platform[i + 1] == 0 && platform[i + 2] == 0 && platform[i + 3] == 0 && platform[i + 4] == skinId.length && platform[i + 5] == skinId[0]) {
                at = i;
            }
        }
        assertTrue(at >= 0);
        platform[at] = 99;
        lists.add(platform);
        if (this.codec().getProtocolVersion() >= 2168) {
            // The header and the entry count take a byte each, then the entry's action, then the byte the library reads past.
            byte[] afterAction = ordinary.clone();
            afterAction[3] = 7;
            lists.add(afterAction);
        }
        return lists;
    }

    private static final String SKIN_ID = "c18e65aa-7b21-4637-9b63-8ad63622ef01.Custom";

    private static PlayerListPacket playerList(PlayerListPacket.Entry entry) {
        PlayerListPacket list = new PlayerListPacket();
        list.setAction(PlayerListPacket.Action.ADD);
        list.getEntries().add(entry);
        return list;
    }

    private static PlayerListPacket.Entry added(UUID uuid, SerializedSkin skin) {
        PlayerListPacket.Entry entry = new PlayerListPacket.Entry(uuid);
        entry.setAction(PlayerListPacket.Action.ADD);
        entry.setEntityId(-50);
        entry.setName("Other");
        entry.setXuid("2535412345678901");
        entry.setPlatformChatId("");
        entry.setBuildPlatform(BuildPlatform.UWP);
        entry.setSkin(skin);
        entry.setTrustedSkin(true);
        entry.setColor(new Color(0xFF445566, true));
        return entry;
    }

    // A skin of this size, cape and length of geometry.
    private static SerializedSkin skin(int width, int height, ImageData cape, int geometryLength) {
        byte[] image = new byte[width * height * 4];
        for (int i = 0; i < image.length; i++) {
            image[i] = (byte) (i * 31 + 7);
        }
        StringBuilder geometry = new StringBuilder("{\"format_version\":\"1.12.0\",\"minecraft:geometry\":[{\"description\":{\"identifier\":\"geometry.custom\"},\"bones\":[");
        while (geometry.length() < geometryLength - 6) {
            geometry.append("{\"name\":\"b").append(geometry.length()).append("\"},");
        }
        geometry.append("{}]}]}");
        return SerializedSkin.builder().skinId(SKIN_ID).playFabId("4a5b6c7d8e9f0a1b").geometryName("geometry.custom").skinResourcePatch("{\"geometry\":{\"default\":\"geometry.custom\"}}")
                .skinData(ImageData.of(width, height, image)).capeData(cape).geometryData(geometry.toString()).geometryDataEngineVersion("1.21.90").primaryUser(true)
                .capeId(cape.getImage().length == 0 ? "" : "cape-id").fullSkinId("c18e65aa-full").skinColor("#b37b62").color(new Color(0xFFB37B62, true)).build();
    }

    // This packet as the client's protocol writes it, without its header.
    private byte[] encoded(BedrockPacket packet) {
        ByteBuf out = Unpooled.buffer();
        try {
            this.codec().tryEncode(this.codec().createHelper(), out, packet);
            return ByteBufUtil.getBytes(out);
        } finally {
            out.release();
        }
    }

    // This packet's header and body, as the client's protocol writes them.
    private byte[] withHeader(BedrockPacket packet) {
        ByteBuf out = Unpooled.buffer();
        try {
            VarInts.writeUnsignedInt(out, this.codec().getPacketDefinition(packet.getClass()).getId());
            this.codec().tryEncode(this.codec().createHelper(), out, packet);
            return ByteBufUtil.getBytes(out);
        } finally {
            out.release();
        }
    }

    // The bytes of each packet of this type the client gets from now on, header and body. The client does not decode them.
    private List<byte[]> takeFromTheClient(Class<? extends BedrockPacket> type) throws Exception {
        int id = this.codec().getPacketDefinition(type).getId();
        List<byte[]> taken = new CopyOnWriteArrayList<>();
        this.client.session.get().getPeer().getChannel().pipeline().addBefore(BedrockPacketCodec.NAME, "taken " + type.getSimpleName(), new ChannelInboundHandlerAdapter() {
            @Override
            public void channelRead(ChannelHandlerContext ctx, Object msg) {
                if (msg instanceof ByteBuf packet && (VarInts.readUnsignedInt(packet.duplicate()) & SpectrumPackets.PACKET_ID_MASK) == id) {
                    taken.add(ByteBufUtil.getBytes(packet));
                    packet.release();
                    return;
                }
                ctx.fireChannelRead(msg);
            }
        });
        return taken;
    }

    // Boar reads the motion hint and does not change it.
    @Test
    @EveryCheckedVersion
    void passesTheClientTheServersBytesOfAPacketBoarDidNotChange() throws Exception {
        this.spawn();
        List<byte[]> hints = this.takeFromTheClient(MotionPredictionHintsPacket.class);
        byte[] sent = withTrailingBytes(this.withHeader(hint()));
        this.sendUndecodedAndAwait(sent);
        assertTrue(RECORDER.sent.contains(MotionPredictionHintsPacket.class), RECORDER.sent.toString());
        assertEquals(1, hints.size());
        assertArrayEquals(sent, hints.getFirst());
        this.assertNothingFailed();
    }

    // Boar reads the ContainerClose, the Interact and the end of a loading screen, and does not change them.
    @Test
    @EveryCheckedVersion
    void passesTheServerTheClientsBytesOfAPacketBoarDidNotChange() throws Exception {
        this.spawn();
        ContainerClosePacket close = new ContainerClosePacket();
        close.setId((byte) 1);
        close.setType(ContainerType.NONE);
        InteractPacket leave = new InteractPacket();
        leave.setAction(InteractPacket.Action.LEAVE_VEHICLE);
        leave.setRuntimeEntityId(BOAT_RUNTIME_ID);
        leave.setMousePosition(Vector3f.ZERO);
        ServerboundLoadingScreenPacket loaded = new ServerboundLoadingScreenPacket();
        loaded.setType(ServerboundLoadingScreenPacketType.END_LOADING_SCREEN);
        loaded.setLoadingScreenId(7);
        Map<Integer, byte[]> sent = new HashMap<>();
        for (BedrockPacket packet : List.of(close, leave, loaded)) {
            int id = this.codec().getPacketDefinition(packet.getClass()).getId();
            sent.put(id, withTrailingBytes(this.withHeader(packet)));
            this.client.session.get().getPeer().sendPacket(BedrockPacketWrapper.create(id, 0, 0, null, Unpooled.wrappedBuffer(sent.get(id))));
        }
        Map<Integer, byte[]> received = new HashMap<>();
        while (received.size() < sent.size()) {
            for (byte[] packet : FakeSpectrumServer.poll(this.server.batches)) {
                int id = VarInts.readUnsignedInt(Unpooled.wrappedBuffer(packet)) & SpectrumPackets.PACKET_ID_MASK;
                if (sent.containsKey(id)) {
                    received.putIfAbsent(id, packet);
                }
            }
        }
        for (Class<?> type : List.of(ContainerClosePacket.class, InteractPacket.class, ServerboundLoadingScreenPacket.class)) {
            assertTrue(RECORDER.received.contains(type), RECORDER.received.toString());
        }
        for (int id : sent.keySet()) {
            assertArrayEquals(sent.get(id), received.get(id), "packet " + id);
        }
        this.assertNothingFailed();
    }

    // The client gets the server's bytes of the hint while only a hook that says it only reads is added, and the library's encoding once a hook that may write is added too.
    @Test
    void encodesAgainAPacketThatAHookWhichMayWriteToItSaw() throws Exception {
        this.spawn();
        List<byte[]> hints = this.takeFromTheClient(MotionPredictionHintsPacket.class);
        this.insert(new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }
        });
        byte[] sent = withTrailingBytes(this.withHeader(hint()));
        this.sendUndecodedAndAwait(sent);
        this.insert(new BoarPacketHook() {
        });
        this.sendUndecodedAndAwait(sent);
        assertEquals(2, hints.size());
        assertArrayEquals(sent, hints.get(0));
        assertArrayEquals(this.withHeader(hint()), hints.get(1));
        this.assertNothingFailed();
    }

    @Test
    void encodesAgainAPacketThatACheckWhichMayWriteToItSaw() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<byte[]> hints = this.takeFromTheClient(MotionPredictionHintsPacket.class);
        onLoop(session, () -> player.getCheckHolder().put(MayWrite.class, new MayWrite(player)));
        this.sendUndecodedAndAwait(withTrailingBytes(this.withHeader(hint())));
        assertEquals(1, hints.size());
        assertArrayEquals(this.withHeader(hint()), hints.getFirst());
        this.assertNothingFailed();
    }

    // A hook that says it only reads, and still changes a packet whose route does not write to it.
    @Test
    void reportsAPacketThatChangedWithoutCountingAsModified() throws Exception {
        this.spawn();
        this.insert(new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void before(BoarPacketContext context, boolean fromClient) {
                if (context.packet() instanceof MotionPredictionHintsPacket hint) {
                    hint.setMotion(Vector3f.ZERO);
                }
            }
        });
        this.sendUndecodedAndAwait(this.withHeader(hint()));
        assertInstanceOf(AssertionError.class, this.expectFault("task after MotionPredictionHintsPacket to the client").cause());
        this.assertNothingFailed();
    }

    // A hook added after the recorder that says it only reads changes a MobEquipment from the client after Boar's work.
    @Test
    void reportsAPacketThatAHookChangedAfterBoarWithoutCountingAsModified() throws Exception {
        this.spawn();
        this.insert(new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void after(BoarPacketContext context, boolean fromClient) {
                if (context.packet() instanceof MobEquipmentPacket equipment && equipment.getHotbarSlot() == 3) {
                    equipment.setHotbarSlot(6);
                }
            }
        });
        this.client.session.get().sendPacket(hold(3));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The client's other packets.
        }
        assertInstanceOf(AssertionError.class, this.expectFault("task after MobEquipmentPacket from the client").cause());
        this.assertNothingFailed();
    }

    private static MotionPredictionHintsPacket hint() {
        MotionPredictionHintsPacket hint = new MotionPredictionHintsPacket();
        hint.setRuntimeEntityId(12345);
        hint.setMotion(Vector3f.from(0.25, -0.5, 1.5));
        hint.setOnGround(true);
        return hint;
    }

    // These bytes of a packet with 3 more after its end, which the library does not write back.
    private static byte[] withTrailingBytes(byte[] packet) {
        byte[] trailing = Arrays.copyOf(packet, packet.length + 3);
        trailing[packet.length] = 1;
        trailing[packet.length + 1] = 2;
        trailing[packet.length + 2] = 3;
        return trailing;
    }

    // Has the server send these bytes of a packet and then a SetTime, and waits until the client has the SetTime.
    private void sendUndecodedAndAwait(byte[] packet) throws Exception {
        this.server.sendUndecoded(packet);
        this.server.send(new SetTimePacket());
        this.server.send(new Flush());
        this.client.await(SetTimePacket.class);
    }

    // A packet check from outside Boar, which does not say that it only reads packets.
    @CheckInfo(name = "MayWrite")
    private static final class MayWrite extends BaseCheck implements PacketCheck {
        MayWrite(BoarPlayer player) {
            super(player);
        }
    }

    @Test
    @EveryCheckedVersion
    void readsTheBlocksOfAChunk() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        assertFalse(this.startGame.isBlockNetworkIdsHashed());

        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        this.sendChunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));

        int x = (chunkX << 4) + 3;
        int z = (chunkZ << 4) + 5;
        awaitOnLoop(session, () -> !player.compensatedWorld.getBlockState(x, 0, z, 0).isAir());
        BoarBlockState floor = onLoop(session, () -> player.compensatedWorld.getBlockState(x, 0, z, 0));
        assertEquals("minecraft:stone", floor.block().toString());
        assertTrue(floor.isFaceSturdy(player));
        assertEquals(this.stoneRuntimeId, floor.definition(player).getRuntimeId());
        assertTrue(onLoop(session, () -> player.compensatedWorld.getBlockState(x, 1, z, 0).isAir()));
        this.assertNothingFailed();
    }

    @Test
    @EveryCheckedVersion
    void standsNextToAFenceLine() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        this.sendChunk(chunkX, chunkZ, fenceLine());

        Vector3i fence = Vector3i.from((chunkX << 4) + 5, 1, (chunkZ << 4) + FENCE_Z);
        awaitOnLoop(session, () -> player.compensatedWorld.getBlockState(fence, 0).block().toString().equals("minecraft:oak_fence"));

        // Standing on the floor, against the fence's south side, as the client says with its eyes 1.62 above its feet.
        Vector3f eyes = Vector3f.from(fence.getX() + 0.5F, fence.getY() + 1.62F, fence.getZ() + 0.925F);
        for (int tick = 1; tick <= 20; tick++) {
            this.answerLatency();
            PlayerAuthInputPacket input = authInput();
            input.setPosition(eyes);
            input.setTick(tick);
            this.client.session.get().sendPacket(input);
            Thread.sleep(50);
        }
        awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= 20);
        // Boar ran its movement prediction there, not only its checks for a teleport or a loading screen.
        assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: prediction"));

        // A fence in the line joins the fences east and west of it: one bar from west to east, as the client's FenceBlock::addCollisionShapes builds it.
        List<Box> expected = List.of(new Box(0, 0, 0.375F, 1, 1.5F, 0.625F).offset(fence.getX(), fence.getY(), fence.getZ()));
        List<Box> boxes = onLoop(session, () -> player.compensatedWorld.getBlockState(fence, 0).findCollision(player, fence, null, false));
        assertArrayEquals(corners(expected), corners(boxes));
        this.assertNothingFailed();
    }

    // cubecraft:pipe sorts before stone and air by name hash, so its 2 states move both by 2.
    @Test
    @EveryCheckedVersion
    void readsTheBlocksOfAChunkWhenTheServerAddsCustomBlocks() throws Exception {
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(pipe())));
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        assertFalse(this.startGame.isBlockNetworkIdsHashed());
        int air = this.airRuntimeId + 2;
        int stone = this.stoneRuntimeId + 2;

        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        this.sendChunk(chunkX, chunkZ, stoneFloor(air, stone));

        int x = (chunkX << 4) + 3;
        int z = (chunkZ << 4) + 5;
        awaitOnLoop(session, () -> !player.compensatedWorld.getBlockState(x, 0, z, 0).isAir());
        BoarBlockState floor = onLoop(session, () -> player.compensatedWorld.getBlockState(x, 0, z, 0));
        assertEquals("minecraft:stone", floor.block().toString());
        assertEquals(stone, floor.definition(player).getRuntimeId());
        assertTrue(onLoop(session, () -> player.compensatedWorld.getBlockState(x, 1, z, 0).isAir()));
        assertEquals(air, player.gameContent.blocks().airId());
        // Without custom blocks, stone has another ID.
        assertNotEquals(floor.intermediaryId(), player.gameContent.blocks().toIntermediary().applyAsInt(this.stoneRuntimeId));

        // The pipe's states are full cubes with IDs of their own, which Boar sends back as the pipe.
        int pipes = 0;
        for (int runtimeId = 0; runtimeId < this.airRuntimeId + 2; runtimeId++) {
            int id = player.gameContent.blocks().toIntermediary().applyAsInt(runtimeId);
            BoarBlockState state = BoarBlockState.create(id, Vector3i.ZERO, 0);
            if (id >= BedrockBlockUnion.get().table().paletteSize()) {
                assertFalse(state.isAir());
                assertArrayEquals(corners(List.of(new Box(0, 0, 0, 1, 1, 1))), corners(state.getCollisionBoxes()));
                assertEquals(runtimeId, state.definition(player).getRuntimeId());
                pipes++;
            }
        }
        assertEquals(2, pipes);
        this.assertNothingFailed();
    }

    // Flowing lava and the top half of a double slab are Bedrock states that Geyser's Java mapping folds into others.
    @Test
    void readsStatesThatOnlyBedrockHas() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        BedrockBlockTable table = this.table();
        int lava = state("minecraft:flowing_lava", "liquid_depth", 3);
        int slab = state("minecraft:oak_double_slab", "minecraft:vertical_half", "top");

        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        int[] blocks = new int[4096];
        Arrays.fill(blocks, this.airRuntimeId);
        blocks[3 << 8 | 5 << 4 | 1] = lava;
        blocks[4 << 8 | 5 << 4 | 1] = slab;
        this.sendChunk(chunkX, chunkZ, subChunk(0, blocks));

        Vector3i lavaPos = Vector3i.from((chunkX << 4) + 3, 1, (chunkZ << 4) + 5);
        Vector3i slabPos = lavaPos.add(1, 0, 0);
        awaitOnLoop(session, () -> !player.compensatedWorld.getBlockState(slabPos, 0).isAir());
        BoarBlockState lavaState = onLoop(session, () -> player.compensatedWorld.getBlockState(lavaPos, 0));
        assertTrue(lavaState.is(Blocks.LAVA));
        assertEquals(3, lavaState.get(Properties.LEVEL));
        assertEquals(BedrockBlockUnion.get().toShared(table.protocol(), lava), lavaState.intermediaryId());
        assertEquals(lava, lavaState.definition(player).getRuntimeId());

        BoarBlockState slabState = onLoop(session, () -> player.compensatedWorld.getBlockState(slabPos, 0));
        assertEquals("minecraft:oak_slab", slabState.block().toString());
        assertEquals("double", slabState.get(Properties.SLAB_TYPE));
        assertEquals("minecraft:oak_double_slab", BedrockBlockUnion.get().table().name(slabState.intermediaryId()));
        assertEquals(slab, slabState.definition(player).getRuntimeId());
        assertArrayEquals(corners(List.of(new Box(0, 0, 0, 1, 1, 1))), corners(slabState.getCollisionBoxes()));
        this.assertNothingFailed();
    }

    // Walks east on top of a line of fences, which holds the player up only where the fences join each other.
    @Test
    @EveryCheckedVersion
    void walksAlongTheTopOfAFenceLine() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        this.sendChunk(chunkX, chunkZ, fenceLine());
        Vector3i fence = Vector3i.from((chunkX << 4) + 2, 1, (chunkZ << 4) + FENCE_Z);
        awaitOnLoop(session, () -> player.compensatedWorld.getBlockState(fence, 0).block().toString().equals("minecraft:oak_fence"));

        List<Violation> violations = new CopyOnWriteArrayList<>();
        ViolationListener listener = violation -> {
            if (violation.player() == player) {
                violations.add(violation);
            }
        };
        Boar.getInstance().getViolationRegistry().register(listener);
        try {
            // Standing still first, then walking east slowly, as the client moves on a block of friction 0.6: its input times 0.98 at speed 0.1 a tick, and velocity times 0.546 after each tick.
            // Each step is shorter than the 0.15 between two places where the posts alone would hold the player, so it stops between posts.
            // The client also sends its velocity after the tick, with the gravity that the block under it stops in the next tick.
            float feetY = fence.getY() + 1.5F;
            float x = fence.getX() + 0.5F;
            float z = fence.getZ() + 0.5F;
            Vec3 velocity = Vec3.ZERO.clone();
            for (int tick = 1; tick <= 70; tick++) {
                boolean walking = tick > 10;
                if (walking) {
                    Vec3 input = MathUtil.getInputVector(new Vec3(0, 0, 0.3F * 0.98F), 0.1F, -90);
                    velocity = velocity.add(input);
                    x += velocity.x;
                    z += velocity.z;
                    velocity = velocity.multiply(0.546F, 1, 0.546F);
                }
                this.answerLatency();
                PlayerAuthInputPacket input = authInput();
                input.setRotation(Vector3f.from(0, -90, -90));
                // A real client's eyes are 1.62001 above its feet.
                input.setPosition(Vector3f.from(x, feetY + 1.62001F, z));
                if (walking) {
                    input.getInputData().add(PlayerAuthInputData.UP);
                    input.setMotion(Vector2f.from(0, 0.3F));
                    input.setRawMoveVector(Vector2f.from(0, 0.3F));
                    input.setAnalogMoveVector(Vector2f.from(0, 0.3F));
                }
                input.setDelta(Vector3f.from(velocity.x, -0.0784F, velocity.z));
                input.setTick(tick);
                this.client.session.get().sendPacket(input);
                Thread.sleep(50);
            }
            awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= 70);
            // The player crossed several fences, and Boar predicted every step there.
            assertTrue(x > fence.getX() + 3, "x " + x);
            assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: prediction"));
            assertTrue(onLoop(session, () -> player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)));
            assertEquals(List.of(), violations.stream().map(violation -> violation.check().getClass().getSimpleName() + " " + violation.verbose()).toList());
        } finally {
            Boar.getInstance().getViolationRegistry().unregister(listener);
        }
        this.assertNothingFailed();
    }

    // A jump in place on a floor of bottom slabs, as the client moves: 0.42 up, then each tick gravity of 0.08 and drag of 0.98, until the slabs stop it.
    @Test
    @EveryCheckedVersion
    void jumpsOnASlabFloor() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        int slab = this.table().defaultIndex("minecraft:oak_slab");
        float[] highest = {0};
        List<String> violations = this.violationsWhile(player, () -> {
            Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, slab, 10, 0.5F);
            float floor = feet.getY() - 0.5F;
            float y = floor;
            float velocity = 0.42F;
            long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
            for (int tick = 11; tick <= 30; tick++) {
                y += velocity;
                if (y < floor) {
                    y = floor;
                    velocity = 0;
                }
                velocity = (velocity - 0.08F) * 0.98F;
                highest[0] = Math.max(highest[0], y - floor);
                this.answerLatency();
                PlayerAuthInputPacket input = authInput();
                input.setPosition(Vector3f.from(feet.getX() + 0.5F, y + 1.62001F, feet.getZ() + 0.5F));
                if (tick == 11) {
                    input.getInputData().add(PlayerAuthInputData.JUMPING);
                    input.getInputData().add(PlayerAuthInputData.START_JUMPING);
                }
                input.setDelta(Vector3f.from(0, velocity, 0));
                input.setTick(tick);
                this.client.session.get().sendPacket(input);
                Thread.sleep(50);
            }
            awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= before + 20);
            return null;
        });
        assertTrue(highest[0] > 1.2F, "jumped " + highest[0]);
        assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: prediction"));
        assertTrue(onLoop(session, () -> player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)));
        assertEquals(List.of(), violations);
        this.assertNothingFailed();
    }

    // A drop's two actions come container first from 1.26.30 and world first before, as Geyser reads them. Boar drops the packet with the other order and lets this one through, which empties the slot.
    @Test
    @EveryCheckedVersion
    void dropsTheItemInTheActionOrderOfItsVersion() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));
        InventoryActionData world = new InventoryActionData(InventorySource.fromWorldInteraction(InventorySource.Flag.DROP_ITEM), 0, ItemData.AIR, stones(64, 1));
        InventoryActionData container = new InventoryActionData(InventorySource.fromContainerWindowId(ContainerId.INVENTORY), 0, stones(64, 1), ItemData.AIR);
        List<InventoryActionData> order = this.codec().getProtocolVersion() >= Bedrock_v1001.CODEC.getProtocolVersion() ? List.of(container, world) : List.of(world, container);
        this.client.session.get().sendPacket(drop(order.reversed()));
        this.client.session.get().sendPacket(drop(order));

        while (!(this.server.await() instanceof InventoryTransactionPacket passed)) {
            // The client's other packets.
        }
        assertEquals(order.stream().map(action -> action.getSource().getType()).toList(), passed.getActions().stream().map(action -> action.getSource().getType()).toList());
        awaitOnLoop(session, () -> player.compensatedInventory.inventoryContainer.get(0).isEmpty());
        assertTrue(onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(0).isEmpty()));
        this.assertNothingFailed();
    }

    // A drop of hotbar slot 0 with these actions
    private static InventoryTransactionPacket drop(List<InventoryActionData> actions) {
        InventoryTransactionPacket drop = new InventoryTransactionPacket();
        drop.setTransactionType(InventoryTransactionType.NORMAL);
        drop.getActions().addAll(actions);
        return drop;
    }

    // Boar resends layer 1 when it undoes a block, and a Bedrock stair holds its water there, which the resend must keep.
    @Test
    @EveryCheckedVersion
    void keepsTheWaterOfAWaterloggedStairBoarResends() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));
        int stairs = this.table().defaultIndex("minecraft:oak_stairs");
        int water = player.gameContent.blocks().waterId();

        // The block undoOutOfReach clicks
        Vector3i clicked = this.startGame.getPlayerPosition().toInt().add(30, -2, 0);
        int[] layer0 = new int[4096];
        int[] layer1 = new int[4096];
        Arrays.fill(layer0, this.airRuntimeId);
        Arrays.fill(layer1, this.airRuntimeId);
        int index = (clicked.getX() & 15) << 8 | (clicked.getZ() & 15) << 4 | clicked.getY() & 15;
        layer0[index] = stairs;
        layer1[index] = water;
        this.sendChunk(clicked.getX() >> 4, clicked.getZ() >> 4, subChunk(clicked.getY() >> 4, layer0, layer1));
        awaitOnLoop(session, () -> player.compensatedWorld.getBlockState(clicked, 1).is(Blocks.WATER));
        assertFalse(onLoop(session, () -> player.compensatedWorld.getBlockState(clicked, 0).isWaterlogged()));

        this.client.received.clear();
        this.undoOutOfReach(session, 0, stones(64, 1));
        List<UpdateBlockPacket> resent = new ArrayList<>();
        // Two layers each for the clicked block, the one next to it, and the ones over and under both.
        while (resent.size() < 8) {
            if (this.client.received.poll(10, TimeUnit.SECONDS) instanceof UpdateBlockPacket update) {
                resent.add(update);
            }
        }
        UpdateBlockPacket stairLayer0 = resent.stream().filter(update -> update.getBlockPosition().equals(clicked) && update.getDataLayer() == 0).findFirst().orElseThrow();
        UpdateBlockPacket stairLayer1 = resent.stream().filter(update -> update.getBlockPosition().equals(clicked) && update.getDataLayer() == 1).findFirst().orElseThrow();
        assertEquals(stairs, stairLayer0.getDefinition().getRuntimeId());
        assertEquals(water, stairLayer1.getDefinition().getRuntimeId());
        assertTrue(onLoop(session, () -> player.compensatedWorld.getBlockState(clicked, 1).is(Blocks.WATER)));
        this.assertNothingFailed();
    }

    @Test
    void givesThePlayerAnEffectTheServerSends() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        MobEffectPacket effect = new MobEffectPacket();
        effect.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        effect.setEvent(MobEffectPacket.Event.ADD);
        // Jump boost II
        effect.setEffectId(8);
        effect.setAmplifier(1);
        effect.setDuration(200);
        this.server.send(effect);
        this.server.send(new Flush());

        this.answerLatencyAfter(MobEffectPacket.class);
        awaitOnLoop(session, () -> player.hasEffect(Effect.JUMP_BOOST));
        StatusEffect jumpBoost = onLoop(session, () -> player.getEffect(Effect.JUMP_BOOST));
        assertNotNull(jumpBoost);
        assertEquals(1, jumpBoost.getAmplifier());
        this.assertNothingFailed();
    }

    @Test
    void readsTheEnchantmentsOfTheBootsTheServerSends() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.readItemsOnTheClient();
        NbtMap depthStrider = NbtMap.builder().putShort("id", (short) 7).putShort("lvl", (short) 3).build();
        ItemData boots = ItemData.builder()
                .definition(LEATHER_BOOTS)
                .count(1)
                .tag(NbtMap.builder().putList("ench", NbtType.COMPOUND, depthStrider).build())
                .build();
        InventoryContentPacket armor = new InventoryContentPacket();
        armor.setContainerId(ContainerId.ARMOR);
        armor.setContents(List.of(ItemData.AIR, ItemData.AIR, ItemData.AIR, boots));
        this.server.send(armor);
        this.server.send(new Flush());

        this.answerLatencyAfter(InventoryContentPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.armorContainer.get(3).isEmpty());
        ItemData read = onLoop(session, () -> player.compensatedInventory.armorContainer.get(3).getData());
        assertEquals(Map.of(Enchantment.DEPTH_STRIDER, 3), CompensatedInventory.getEnchantments(read));
        this.assertNothingFailed();
    }

    @ParameterizedTest(name = "damage {0}")
    @ValueSource(ints = {0, 430, 431})
    void glidesWithTheElytraTheServerGivesUntilItIsBroken(int damage) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.readItemsOnTheClient();
        InventoryContentPacket armor = new InventoryContentPacket();
        armor.setContainerId(ContainerId.ARMOR);
        armor.setContents(List.of(ItemData.AIR, ItemData.builder().definition(ELYTRA).count(1).tag(NbtMap.builder().putInt("Damage", damage).build()).build(), ItemData.AIR, ItemData.AIR));
        this.server.send(armor);
        this.server.send(new Flush());
        this.answerLatencyAfter(InventoryContentPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.armorContainer.get(1).isEmpty());

        // A client in the air starts to glide when its player jumps again with an elytra on.
        PlayerAuthInputPacket input = authInput();
        input.getInputData().add(PlayerAuthInputData.START_GLIDING);
        this.client.session.get().sendPacket(input);
        awaitOnLoop(session, () -> RECORDER.received.contains(PlayerAuthInputPacket.class));
        assertEquals(damage < 431, onLoop(session, () -> player.actorDataFlag.has(EntityFlag.GLIDING)));
        this.assertNothingFailed();
    }

    @Test
    @EveryCheckedVersion
    void placesTheStoneBlockThePlayerHolds() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.readItemsOnTheClient();
        List<ItemData> inventory = new ArrayList<>(Collections.nCopies(36, ItemData.AIR));
        inventory.set(0, stones());
        InventoryContentPacket content = new InventoryContentPacket();
        content.setContainerId(ContainerId.INVENTORY);
        content.setContents(inventory);
        this.server.send(content);

        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        this.sendChunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(session, () -> !player.compensatedInventory.inventoryContainer.get(0).isEmpty());

        // Standing on the floor, so the block the player clicks is within its reach.
        Vector3i feet = Vector3i.from((chunkX << 4) + 3, 1, (chunkZ << 4) + 5);
        for (int tick = 1; tick <= 5; tick++) {
            this.answerLatency();
            PlayerAuthInputPacket input = authInput();
            input.setPosition(Vector3f.from(feet.getX() + 0.5F, feet.getY() + 1.62F, feet.getZ() + 0.5F));
            input.setTick(tick);
            this.client.session.get().sendPacket(input);
            Thread.sleep(50);
        }
        awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= 5);

        // The top face of the floor two blocks east, clicked with the stone in hotbar slot 0.
        Vector3i clicked = feet.add(2, -1, 0);
        InventoryTransactionPacket place = new InventoryTransactionPacket();
        place.setTransactionType(InventoryTransactionType.ITEM_USE);
        place.setActionType(0);
        place.setTriggerType(ItemUseTransaction.TriggerType.PLAYER_INPUT);
        place.setBlockPosition(clicked);
        place.setBlockFace(1);
        place.setHotbarSlot(0);
        place.setItemInHand(stones());
        place.setPlayerPosition(Vector3f.from(feet.getX() + 0.5F, feet.getY() + 1.62F, feet.getZ() + 0.5F));
        place.setClickPosition(Vector3f.from(0.5F, 1, 0.5F));
        place.setBlockDefinition(Definitions.ANY_BLOCK.getDefinition(this.stoneRuntimeId));
        place.setClientInteractPrediction(ItemUseTransaction.PredictedResult.SUCCESS);
        this.client.session.get().sendPacket(place);

        Vector3i placed = clicked.add(0, 1, 0);
        awaitOnLoop(session, () -> RECORDER.received.contains(InventoryTransactionPacket.class));
        assertEquals("minecraft:stone", onLoop(session, () -> player.compensatedWorld.getBlockState(placed, 0).block().toString()));
        this.assertNothingFailed();
    }

    @Test
    void tracksAnEntityTheServerAddsUntilItIsRemoved() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat"));
        this.server.send(addEntity(HORSE_RUNTIME_ID, HORSE_UNIQUE_ID, "minecraft:horse"));
        this.server.send(new Flush());

        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID) != null && player.compensatedWorld.getEntity(HORSE_RUNTIME_ID) != null);
        EntityCache boat = onLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID));
        assertEquals("minecraft:boat", boat.getDefinition().identifier());
        assertEquals(VehicleType.BOAT, boat.getVehicleType());
        // Without size metadata, Boar gives a boat Geyser's size itself.
        assertEquals(1.6F, boat.getDimensions().width());
        assertEquals(0.575F, boat.getDimensions().height());
        EntityCache horse = onLoop(session, () -> player.compensatedWorld.getEntity(HORSE_RUNTIME_ID));
        assertEquals(VehicleType.HORSE, horse.getVehicleType());
        assertEquals(1.3965F, horse.getDimensions().width());
        assertEquals(1.6F, horse.getDimensions().height());

        RemoveEntityPacket remove = new RemoveEntityPacket();
        remove.setUniqueEntityId(BOAT_UNIQUE_ID);
        this.server.send(remove);
        this.server.send(new Flush());
        this.answerLatencyAfter(RemoveEntityPacket.class);
        awaitOnLoop(session, () -> player.compensatedWorld.getTrackedEntity(BOAT_RUNTIME_ID) == null);
        assertNull(onLoop(session, () -> player.compensatedWorld.getTrackedEntity(BOAT_RUNTIME_ID)));
        assertNotNull(onLoop(session, () -> player.compensatedWorld.getTrackedEntity(HORSE_RUNTIME_ID)));
        this.assertNothingFailed();
    }

    // The ridden vehicle is a second entity in the player's registry, with its rotation and jump power, until the server ends the ride. Another ride replaces it.
    @Test
    void keepsTheRiddenVehicleAsItsOwnEntity() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        assertEquals(List.of(player.entityContext), onLoop(session, () -> List.copyOf(player.entityRegistry.getEntities())));
        this.server.send(addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat"));
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(session, () -> player.getVehicleData() != null);
        VehicleData boat = onLoop(session, () -> player.getVehicleData());
        assertEquals(List.of(player.entityContext, boat.entity), onLoop(session, () -> List.copyOf(player.entityRegistry.getEntities())));
        assertSame(boat.actorRotation, onLoop(session, () -> boat.entity.getComponent(ActorRotationComponent.TYPE)));

        this.server.send(addEntity(HORSE_RUNTIME_ID, HORSE_UNIQUE_ID, "minecraft:horse"));
        this.server.send(link(HORSE_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(session, () -> player.getVehicleData() != null && player.getVehicleData() != boat);
        VehicleData horse = onLoop(session, () -> player.getVehicleData());
        assertEquals(List.of(player.entityContext, horse.entity), onLoop(session, () -> List.copyOf(player.entityRegistry.getEntities())));
        assertSame(horse.jumpPendingScale, onLoop(session, () -> horse.entity.getComponent(JumpPendingScaleComponent.TYPE)));
        assertFalse(onLoop(session, horse::isMobJumping));

        this.server.send(link(HORSE_UNIQUE_ID, EntityLinkData.Type.REMOVE));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(session, () -> player.getVehicleData() == null);
        assertEquals(List.of(player.entityContext), onLoop(session, () -> List.copyOf(player.entityRegistry.getEntities())));
        this.assertNothingFailed();
    }

    // BoatTicker's state for a rerun holds its own copy of each field it saves. A change after the extract does not reach the state, and the unpack puts every field back.
    @Test
    void restoresEveryFieldOfTheBoatTickState() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat"));
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(session, () -> player.getVehicleData() != null);
        Class<?> state = Class.forName("ac.boar.anticheat.prediction.vehicle.impl.BoatTicker$BoatTickState");
        Method extract = state.getDeclaredMethod("extract", BoarPlayer.class, EntityCache.class);
        Method unpack = state.getDeclaredMethod("unpack", BoarPlayer.class, EntityCache.class);
        extract.setAccessible(true);
        unpack.setAccessible(true);
        for (int n : new int[] {1, 2}) {
            List<List<Object>> states = onLoop(session, () -> {
                EntityCache cache = player.compensatedWorld.getEntity(BOAT_RUNTIME_ID);
                VehicleData boat = player.getVehicleData();
                setBoatState(boat, cache, n);
                List<Object> saved = boatState(boat, cache);
                Object tickState = extract.invoke(null, player, cache);
                setBoatState(boat, cache, 3 - n);
                List<Object> changed = boatState(boat, cache);
                unpack.invoke(tickState, player, cache);
                return List.of(saved, changed, boatState(boat, cache));
            });
            for (int i = 0; i < states.get(0).size(); i++) {
                assertNotEquals(states.get(0).get(i), states.get(1).get(i), "field " + i + " did not change");
            }
            assertEquals(states.get(0), states.get(2));
        }

        // Without a box, the vehicle has no AABBShapeComponent, and the unpack takes away a box set after the extract.
        List<Boolean> noBox = onLoop(session, () -> {
            EntityCache cache = player.compensatedWorld.getEntity(BOAT_RUNTIME_ID);
            VehicleData boat = player.getVehicleData();
            boat.setBox(null);
            boolean removed = boat.box() == null && !boat.entity.hasComponent(AABBShapeComponent.TYPE);
            Object tickState = extract.invoke(null, player, cache);
            boat.setActorBox(new Box(3, 3, 3, 4.375F, 3.5625F, 4.375F), cache.getDimensions());
            boolean set = boat.box() != null && boat.entity.hasComponent(AABBShapeComponent.TYPE);
            unpack.invoke(tickState, player, cache);
            return List.of(removed, set, boat.box() == null && !boat.entity.hasComponent(AABBShapeComponent.TYPE));
        });
        assertEquals(List.of(true, true, true), noBox);
        this.assertNothingFailed();
    }

    // Gives each field that BoatTicker's state saves a value from n.
    private static void setBoatState(VehicleData boat, EntityCache cache, int n) throws Exception {
        boat.body.setPosition(new Vec3(n * 2, n * 3, n * 4));
        boat.body.setPosition(new Vec3(n * 5, n * 6, n * 7));
        boat.body.setVelocity(new Vec3(n * 0.4F, n * 0.5F, n * 0.6F));
        boat.body.setNativeOriginY(n * 8);
        boat.setActorBox(new Box(n, n, n, n + 1.375F, n + 0.5625F, n + 1.375F), cache.getDimensions());
        boat.actorRotation.yaw = n * 10;
        boat.actorRotation.pitch = n * 2;
        boat.actorRotation.prevYaw = n * 10 + 1;
        boat.actorRotation.prevPitch = n * 2 + 1;
        boat.setOnGround(n % 2 == 1);
        boat.yawVelocity = n * 0.5F;
        BoatPaddleComponent paddles = boat.boatPaddle();
        paddles.tick = n * 3;
        paddles.first.rowStart = n * 5;
        paddles.first.lastRowStart = n * 5 + 1;
        paddles.first.speed = n * 0.25F;
        paddles.second.rowStart = n * 7;
        paddles.second.lastRowStart = n * 7 + 1;
        paddles.second.speed = n * 0.75F;
        boat.slowdown = new Vec3(n * 0.1F, n * 0.2F, n * 0.3F);
        Object depenetration = cache.getDepenetration();
        Field flags = depenetration.getClass().getDeclaredField("flags");
        Field sum = depenetration.getClass().getDeclaredField("lastPenetrationSum");
        flags.setAccessible(true);
        sum.setAccessible(true);
        flags.setInt(depenetration, n);
        sum.setFloat(depenetration, n * 0.5F);
        cache.setBoatTicksUnderWater(n * 9);
    }

    // The values of the fields that setBoatState sets.
    private static List<Object> boatState(VehicleData boat, EntityCache cache) {
        Box box = boat.box();
        BoatPaddleComponent paddles = boat.boatPaddle();
        return List.of(boat.body.position().toString(), boat.body.prevPosition().toString(), boat.body.velocity().toString(), boat.body.nativeOriginY(),
                List.of(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ),
                boat.actorRotation.yaw, boat.actorRotation.pitch, boat.actorRotation.prevYaw, boat.actorRotation.prevPitch, boat.isOnGround(), boat.yawVelocity,
                paddles.tick, List.of(paddles.first.rowStart, paddles.first.lastRowStart, paddles.first.speed),
                List.of(paddles.second.rowStart, paddles.second.lastRowStart, paddles.second.speed),
                List.of(boat.slowdown.x, boat.slowdown.y, boat.slowdown.z), cache.getDepenetration().flags(), cache.getDepenetration().lastPenetrationSum(),
                cache.getBoatTicksUnderWater());
    }

    // A steered horse jumps. Jump held for 8 inputs and let go sets the pending jump power, and the launch uses it up and marks the horse as jumping. A release in the air
    // sets a new power, and the landing clears both, so the horse does not jump again. A release on the ground then launches it again.
    @Test
    void keepsTheHorseJumpStateThroughALaunchAndALanding() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i feet = this.rideAHorse(session, player);
        List<BedrockPacket> toClient = new ArrayList<>();
        long tick = this.launchTheHorse(session, player, feet, toClient);

        tick = this.releaseInTheAir(session, player, feet, tick, toClient);
        // The first input that is not jumping is the landing, and it clears the pending power too.
        String state;
        int falls = 0;
        do {
            state = this.horseStep(session, player, feet, tick++, false, 0, toClient);
        } while (state.endsWith("true") && ++falls < 30);
        assertEquals("0.0 false", state, "landing");
        for (int i = 0; i < 5; i++) {
            assertEquals("0.0 false", this.horseStep(session, player, feet, tick++, false, 0, toClient), "after the landing " + i);
        }

        // Back on the ground, with the jump bar known, a new release launches the horse with the power Boar worked out.
        for (int i = 0; i < 8; i++) {
            this.horseStep(session, player, feet, tick++, true, 0, toClient);
        }
        assertEquals("0.0 true", this.horseStep(session, player, feet, tick++, false, 0, toClient), "launch with a known power");
        this.assertNothingFailed();
    }

    // The horse is in the air with a new pending power when a server teleport puts it on the ground. The ground is then known, but the horse did not land, so it is
    // still jumping, and the client does not launch it again: the pending power stays.
    @Test
    void keepsThePendingPowerOfAJumpingHorseThatTheServerPutsOnTheGround() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i feet = this.rideAHorse(session, player);
        List<BedrockPacket> toClient = new ArrayList<>();
        long tick = this.launchTheHorse(session, player, feet, toClient);
        tick = this.releaseInTheAir(session, player, feet, tick, toClient);
        String pending = onLoop(session, () -> player.getVehicleData().jumpPendingScale.scale + " " + player.getVehicleData().isMobJumping());

        Vec3 position = onLoop(session, () -> player.judged().position().clone());
        float actorOffset = onLoop(session, () -> player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).getYOffset());
        MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
        move.setRuntimeEntityId(HORSE_RUNTIME_ID);
        move.setPosition(Vector3f.from(position.x, position.y + actorOffset, position.z));
        move.setRotation(Vector3f.ZERO);
        move.setTeleported(true);
        move.setOnGround(true);
        this.server.send(move);
        this.server.send(new Flush());
        this.answerLatencyAfter(MoveEntityAbsolutePacket.class);
        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).getHorseGround().state() == HorseGround.State.TRUE);

        assertEquals(pending, this.horseStep(session, player, feet, tick, false, 0, toClient), "no launch while the horse is jumping");
        this.assertNothingFailed();
    }

    // A restart of the ride's simulation (here the ridden horse's actor is replaced by one Boar cannot simulate) starts the ride again like a mount, so the horse is
    // no longer jumping.
    @Test
    void clearsTheHorseJumpOnARestartOfTheRide() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i feet = this.rideAHorse(session, player);
        List<BedrockPacket> toClient = new ArrayList<>();
        long tick = this.launchTheHorse(session, player, feet, toClient);

        AddEntityPacket replacement = this.addEntity(HORSE_RUNTIME_ID, HORSE_UNIQUE_ID, "minecraft:horse");
        replacement.setPosition(Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F));
        this.server.send(replacement);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(session, () -> !player.getVehicleData().isMountedEntity(player.compensatedWorld.getEntity(HORSE_RUNTIME_ID)));
        this.horseStep(session, player, feet, tick++, false, 0, toClient);
        assertTrue(onLoop(session, () -> player.getVehicleData().needsVehicleRestart), "restart requested");
        assertTrue(onLoop(session, () -> player.getVehicleData().isMobJumping()), "still jumping before the restart");

        this.horseStep(session, player, feet, tick, false, 0, toClient);
        assertFalse(onLoop(session, () -> player.getVehicleData().isMobJumping()), "jumping after the restart");
        this.assertNothingFailed();
    }

    // The server gives the steering seat to another seat while the horse is in the air. The client then follows the horse like after a new mount, so the horse is
    // no longer jumping.
    @Test
    void clearsTheHorseJumpWhenThePlayerStopsSteering() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i feet = this.rideAHorse(session, player);
        List<BedrockPacket> toClient = new ArrayList<>();
        this.launchTheHorse(session, player, feet, toClient);

        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(HORSE_RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.CONTROLLING_RIDER_SEAT_INDEX, (byte) 1);
        this.server.send(seat);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityDataPacket.class);
        awaitOnLoop(session, () -> !player.getVehicleData().driver);
        assertFalse(onLoop(session, () -> player.getVehicleData().isMobJumping()));
        this.assertNothingFailed();
    }

    // While Boar waits to start a ride again from its vehicle (here the ridden horse's actor is replaced by one Boar cannot simulate), it holds the rider where it was,
    // and the client may be wherever its vehicle took it. A start out of reach of the held eyes is dropped, but not reported.
    @Test
    void dropsAStartOutOfReachWithNoReportWhileTheRideWaitsForItsVehicle() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.rideAHorse(session, player);
        List<BedrockPacket> toClient = new ArrayList<>();
        long tick = 6;
        for (int i = 0; i < 3; i++) {
            this.horseStep(session, player, feet, tick++, false, 0, toClient);
        }
        AddEntityPacket replacement = this.addEntity(HORSE_RUNTIME_ID, HORSE_UNIQUE_ID, "minecraft:horse");
        replacement.setPosition(Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F));
        this.server.send(replacement);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(session, () -> !player.getVehicleData().isMountedEntity(player.compensatedWorld.getEntity(HORSE_RUNTIME_ID)));
        this.horseStep(session, player, feet, tick++, false, 0, toClient);
        assertTrue(onLoop(session, () -> player.getVehicleData().needsVehicleRestart), "restart requested");

        Vec3 position = onLoop(session, () -> player.judged().position().clone());
        float yOffset = onLoop(session, () -> player.judged().yOffset());
        PlayerAuthInputPacket input = authInput();
        input.setRotation(Vector3f.from(0, -90, -90));
        input.setPosition(Vector3f.from(position.x, position.y + yOffset, position.z));
        input.setDelta(Vector3f.from(0, -0.0784F, 0));
        input.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
        input.getInputData().add(PlayerAuthInputData.PERFORM_BLOCK_ACTIONS);
        PlayerBlockActionData start = new PlayerBlockActionData();
        start.setAction(PlayerActionType.START_BREAK);
        start.setBlockPosition(feet.add(13, 0, 0));
        start.setFace(1);
        input.getPlayerActions().add(start);
        input.setTick(tick);
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> sent.add(this.toServer(input, toClient)));
        assertEquals(List.of(), flags.stream().filter(flag -> flag.startsWith("BlockBreak")).toList());
        assertEquals(List.of(), sent.getFirst().getPlayerActions());
    }

    // Puts the player on a tamed, saddled horse that can jump, on a stone floor, and returns the feet position.
    private Vector3i rideAHorse(Session session, BoarPlayer player) throws Exception {
        return this.rideAHorse(session, player, 0.7F);
    }

    // rideAHorse with this jump strength
    private Vector3i rideAHorse(Session session, BoarPlayer player, float jumpStrength) throws Exception {
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        // The horse's ground is known only when each block its move reads is known, and the move reads the blocks below the floor too.
        LevelChunkPacket chunk = new LevelChunkPacket();
        chunk.setChunkX(feet.getX() >> 4);
        chunk.setChunkZ(feet.getZ() >> 4);
        chunk.setDimension(0);
        chunk.setSubChunksLength(2);
        ByteBuf data = Unpooled.buffer();
        // Sub-chunk version 9, one layer, at sub-chunk Y -1, all air
        data.writeByte(9).writeByte(1).writeByte(-1).writeByte(1);
        VarInts.writeInt(data, this.airRuntimeId);
        data.writeBytes(stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        chunk.setData(data);
        this.server.send(chunk);
        this.server.send(new Flush());
        this.answerLatencyAfter(LevelChunkPacket.class);
        AddEntityPacket horse = this.addEntity(HORSE_RUNTIME_ID, HORSE_UNIQUE_ID, "minecraft:horse");
        horse.setPosition(Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F));
        for (EntityFlag flag : List.of(EntityFlag.TAMED, EntityFlag.SADDLED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP, EntityFlag.HAS_GRAVITY)) {
            horse.getMetadata().setFlag(flag, true);
        }
        horse.getAttributes().add(new AttributeData("minecraft:movement", 0, Float.MAX_VALUE, 0.2F));
        horse.getAttributes().add(new AttributeData("minecraft:horse.jump_strength", 0, 2, jumpStrength));
        this.server.send(horse);
        this.server.send(link(HORSE_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(session, () -> player.getVehicleData() != null);
        return feet;
    }

    // 6 still inputs, then jump held for 8 inputs and let go: the first launch, with a bar Boar does not know yet, so the claim shows it. Returns the next input tick.
    private long launchTheHorse(Session session, BoarPlayer player, Vector3i feet, List<BedrockPacket> toClient) throws Exception {
        long tick = 6;
        for (int i = 0; i < 6; i++) {
            this.horseStep(session, player, feet, tick++, false, 0, toClient);
        }
        for (int i = 0; i < 8; i++) {
            assertEquals("0.0 false", this.horseStep(session, player, feet, tick++, true, 0, toClient), "jump held " + i);
        }
        assertEquals("0.0 true", this.horseStep(session, player, feet, tick++, false, 0.7F, toClient), "launch");
        return tick;
    }

    // Jump held for 8 inputs and let go while the horse is in the air: a new pending power, and the horse is still jumping. Returns the next input tick.
    private long releaseInTheAir(Session session, BoarPlayer player, Vector3i feet, long tick, List<BedrockPacket> toClient) throws Exception {
        for (int i = 0; i < 8; i++) {
            this.horseStep(session, player, feet, tick++, true, 0, toClient);
        }
        String state = this.horseStep(session, player, feet, tick++, false, 0, toClient);
        assertTrue(state.endsWith("true") && !state.startsWith("0.0 "), "release in the air: " + state);
        return tick;
    }

    // One input on the steered horse, with jump held or not, and the ride's pending jump power and jump flag after it. The input claims where Boar puts the horse with no
    // key: Boar's position and velocity, with no fall on the ground and none through the floor, or the launch this high.
    private String horseStep(Session session, BoarPlayer player, Vector3i feet, long tick, boolean jump, float launch, List<BedrockPacket> toClient) throws Exception {
        this.toServer(this.horseInput(session, player, feet, tick, jump, launch), toClient);
        return onLoop(session, () -> player.getVehicleData().jumpPendingScale.scale + " " + player.getVehicleData().isMobJumping());
    }

    // The input horseStep sends
    private PlayerAuthInputPacket horseInput(Session session, BoarPlayer player, Vector3i feet, long tick, boolean jump, float launch) throws Exception {
        Vec3 position = onLoop(session, () -> player.mover().position().clone());
        Vec3 velocity = onLoop(session, () -> player.mover().velocity().clone());
        boolean onGround = onLoop(session, () -> player.getVehicleData().isOnGround());
        float yOffset = onLoop(session, () -> player.getVehicleData().bodyYOffset());
        float y = launch > 0 ? position.y + launch : onGround && velocity.y <= 0 ? position.y : Math.max(feet.getY(), position.y + velocity.y);
        PlayerAuthInputPacket input = authInput();
        input.setRotation(Vector3f.from(0, -90, -90));
        input.setPosition(Vector3f.from(position.x + velocity.x, y + yOffset, position.z + velocity.z));
        input.setDelta(Vector3f.from(velocity.x * 0.546F, onGround ? -0.0784F : (velocity.y - 0.08F) * 0.98F, velocity.z * 0.546F));
        input.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
        if (jump) {
            input.getInputData().add(PlayerAuthInputData.JUMPING);
            input.getInputData().add(PlayerAuthInputData.JUMP_DOWN);
        }
        input.setTick(tick);
        return input;
    }

    // The player jumps a steered horse, with the seat offset to one side. The release sets STANDING, and from the next input the client's rider leans back along the horse's
    // yaw from the horse's own X and Z, and up, by the horse's stand amount; after the landing it settles back on the seat. Boar seats the rider there too, with its box, and
    // forwards the horse with no correction and no flag. When the inputs after the release leave out IN_CLIENT_PREDICTED_IN_VEHICLE and claim that seat, Boar forwards the seat, and
    // treats the horse as one that may still slide until an input with the flag.
    @ParameterizedTest
    @CsvSource({"false,false", "false,true", "true,false", "true,true"})
    void rearsTheRiderOfASteeredHorseThatJumps(boolean mitigationsOff, boolean leavesOutTheHorse) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3f seatOffset = Vector3f.from(0.3F, 2.4F, -0.2F);
        this.sendSeatOffset(seatOffset);
        Vector3i feet = this.rideAHorse(session, player);
        this.answerUntil(session, () -> seatOffset.equals(player.seatOffset));
        float horseOffset = onLoop(session, () -> player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).getYOffset());
        List<BedrockPacket> toClient = new ArrayList<>();
        long first = 6;
        for (int i = 0; i < 14; i++) {
            this.horseStep(session, player, feet, first++, i >= 6, 0, toClient);
        }
        long release = first;
        List<String> expected = new ArrayList<>();
        List<String> seated = new ArrayList<>();
        List<Vector3f> claimed = new ArrayList<>();
        List<Vector3f> forwarded = new ArrayList<>();
        List<Float> leans = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> {
            float stand = 0;
            boolean landed = false;
            int afterLanding = 0;
            for (long tick = release; afterLanding < 8 && tick < release + 40; tick++) {
                Vec3 start = onLoop(session, () -> player.mover().position().clone());
                float yaw = onLoop(session, () -> player.getVehicleData().actorRotation.yaw);
                float before = stand;
                Vec3 seat = rearedSeat(start.up(horseOffset), yaw, seatOffset, before);
                PlayerAuthInputPacket input = leavesOutTheHorse && tick > release ? lookingEast(seat.toVector3f(), tick)
                        : this.horseInput(session, player, feet, tick, false, tick == release ? 0.7F : 0);
                claimed.add(input.getPosition());
                forwarded.add(this.toServer(input, toClient).getPosition());
                landed |= tick > release && !onLoop(session, () -> player.getVehicleData().isMobJumping());
                afterLanding += landed ? 1 : 0;
                // The landing ends STANDING, and so do 20 ticks from the release.
                stand = nextStand(stand, !landed && tick - release < 19);
                leans.add(before);
                expected.add(seat + " box=" + onLoop(session, () -> riderBox(player, seat)));
                seated.add(onLoop(session, () -> player.getVehicleData().riderSeat + " box=" + player.aabbShape.boundingBox));
            }
            return null;
        });
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        assertTrue(leans.stream().anyMatch(lean -> lean > 0.9F) && leans.getLast() == 0, leans.toString());
        assertEquals(expected, seated, trace);
        assertEquals(claimed, forwarded, trace);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        assertEquals(List.of(), flags);
        assertEquals(leavesOutTheHorse, onLoop(session, () -> player.getVehicleData().mountedEntity.getHorseImmobility().slidingPossible()), trace);
        this.horseStep(session, player, feet, release + claimed.size(), false, 0, toClient);
        assertFalse(onLoop(session, () -> player.getVehicleData().mountedEntity.getHorseImmobility().slidingPossible()));
        this.assertNothingFailed();
    }

    // The player steers a horse that Boar knows to stand on the ground, and then its inputs leave out IN_CLIENT_PREDICTED_IN_VEHICLE while they look south, hold W and jump, and let
    // go of jump. The client steers no horse then, so Boar forwards the seat with no correction and no flag, and does not move, turn, rear or launch the horse, also not on the
    // next input with the flag.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void movesNoHorseByInputsThatLeaveItOut(boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3f seatOffset = Vector3f.from(0.3F, 2.4F, -0.2F);
        this.sendSeatOffset(seatOffset);
        Vector3i feet = this.rideAHorse(session, player);
        this.answerUntil(session, () -> seatOffset.equals(player.seatOffset));
        List<BedrockPacket> toClient = new ArrayList<>();
        long first = this.launchTheHorse(session, player, feet, toClient);
        // The horse lands, and the rider settles back on the seat.
        for (int i = 0; i < 40; i++) {
            this.horseStep(session, player, feet, first++, false, 0, toClient);
        }
        toClient.clear();
        Vector3f seat = onLoop(session, () -> player.getVehicleData().riderSeat.toVector3f());
        String horse = this.horseState(session, player);
        long start = first;
        List<Vector3f> forwarded = new ArrayList<>();
        List<String> horses = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> {
            for (int i = 0; i < 16; i++) {
                PlayerAuthInputPacket input = holdingForward(authInput());
                input.setPosition(seat);
                input.setTick(start + i);
                if (i < 8) {
                    input.getInputData().add(PlayerAuthInputData.JUMPING);
                    input.getInputData().add(PlayerAuthInputData.JUMP_DOWN);
                }
                forwarded.add(this.toServer(input, toClient).getPosition());
                horses.add(this.horseState(session, player));
            }
            this.horseStep(session, player, feet, start + 16, false, 0, toClient);
            horses.add(this.horseState(session, player));
            return null;
        });
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        assertEquals(Collections.nCopies(horses.size(), horse), horses, trace);
        assertEquals(Collections.nCopies(forwarded.size(), seat), forwarded, trace);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // Boar does not know the player's jump bar yet when the player holds jump and lets go on inputs that leave out IN_CLIENT_PREDICTED_IN_VEHICLE. The client launches nothing for
    // them, so the horse's jump stays unknown to Boar. A release with the flag after them launches the horse.
    @Test
    void learnsNoHorseJumpFromAReleaseThatLeavesTheHorseOut() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.rideAHorse(session, player);
        List<BedrockPacket> toClient = new ArrayList<>();
        for (long tick = 6; tick < 9; tick++) {
            this.horseStep(session, player, feet, tick, false, 0, toClient);
        }
        assertFalse(onLoop(session, () -> player.getVehicleData().horseJumpKnown));
        for (long tick = 9; tick < 13; tick++) {
            PlayerAuthInputPacket input = lookingEast(onLoop(session, () -> player.getVehicleData().riderSeat.toVector3f()), tick);
            if (tick < 12) {
                input.getInputData().add(PlayerAuthInputData.JUMPING);
                input.getInputData().add(PlayerAuthInputData.JUMP_DOWN);
            }
            this.toServer(input, toClient);
        }
        assertFalse(onLoop(session, () -> player.getVehicleData().horseJumpKnown), onLoop(session, () -> player.getMovementTrace().dump("")));
        for (long tick = 13; tick < 21; tick++) {
            this.horseStep(session, player, feet, tick, true, 0, toClient);
        }
        assertEquals("0.0 true", this.horseStep(session, player, feet, 21, false, 0.7F, toClient));
        this.assertNothingFailed();
    }

    // Where Boar has the ridden horse, its yaw and stand amount, and whether it jumps
    private String horseState(Session session, BoarPlayer player) throws Exception {
        return onLoop(session, () -> player.mover().position() + " yaw=" + player.getVehicleData().actorRotation.yaw + " stand=" + player.getVehicleData().horseStand
                + " jumping=" + player.getVehicleData().isMobJumping());
    }

    // The server makes a horse that the player rides without steering it rear (STANDING), then stand again. The client's rider leans back along the horse's yaw from the
    // horse's X and Z, and up, by the stand amount, then settles back on the seat. Boar holds the rider under that seat and forwards the seat the client sends, with no
    // correction and no flag.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void holdsTheRiderOfAHorseTheServerRearsWhereItLeans(boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3f horseAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        Vector3f seatOffset = Vector3f.from(0.3F, 1.2F, -0.2F);
        this.rideAnUnsaddledHorse(session, player, horseAt, 90, seatOffset);
        List<String> expected = new ArrayList<>();
        List<String> seated = new ArrayList<>();
        List<Vector3f> claimed = new ArrayList<>();
        List<Vector3f> forwarded = new ArrayList<>();
        List<BedrockPacket> toClient = new ArrayList<>();
        List<Float> stands = new ArrayList<>();
        float[] stand = {0};
        long[] tick = {6};
        List<String> flags = this.violationsWhile(player, () -> {
            for (boolean standing : List.of(false, true, false)) {
                this.setHorseStanding(session, player, standing);
                for (int i = 0; i < 8; i++) {
                    float before = stand[0];
                    stand[0] = nextStand(stand[0], standing);
                    Vec3 seat = rearedSeat(new Vec3(horseAt), 90, seatOffset, before);
                    PlayerAuthInputPacket input = authInput();
                    input.setPosition(seat.toVector3f());
                    input.setTick(tick[0]++);
                    claimed.add(input.getPosition());
                    forwarded.add(this.toServer(input, toClient).getPosition());
                    expected.add(this.seatedAt(seat, session, player));
                    seated.add(this.seating(session, player));
                    stands.add(onLoop(session, () -> player.getVehicleData().horseStand));
                }
            }
            return null;
        });
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        // 8 ticks STANDING and 4 without: the client's float order gives this, adding the terms left to right gives 0.060101878F.
        assertEquals(0.06010188F, (float) stands.get(19));
        assertNotEquals(expected.getFirst(), expected.get(12));
        assertEquals(expected.getFirst(), expected.getLast());
        assertEquals(expected, seated, trace);
        assertEquals(claimed, forwarded, trace);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player rides a horse that the server makes rear, with the seat 1.2 over it, and once the horse stands fully it hits a cow on the floor north of it. The client's
    // eyes lean 0.7 back (north) and 0.15 up from the seat, so the cow's box is 2.8 blocks from them, and Reach passes the hit. From the seat it would be 3.5 blocks away.
    @Test
    void passesAHitFromTheSeatOfARearingHorse() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f horseAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        Vector3f seatOffset = Vector3f.from(0, 1.2F, 0);
        this.rideAnUnsaddledHorse(session, player, horseAt, 0, seatOffset);
        this.setHorseStanding(session, player, true);
        List<BedrockPacket> toClient = new ArrayList<>();
        float stand = 0;
        long tick = 6;
        for (; tick < 12; tick++) {
            this.toServer(lookingNorth(rearedSeat(new Vec3(horseAt), 0, seatOffset, stand).toVector3f(), tick), toClient);
            stand = nextStand(stand, true);
        }
        Vector3f seat = rearedSeat(new Vec3(horseAt), 0, seatOffset, stand).toVector3f();
        assertEquals(horseAt.getX(), seat.getX(), 1e-4F);
        assertEquals(horseAt.getY() + 1.35F, seat.getY(), 1e-4F);
        assertEquals(horseAt.getZ() - 0.7F, seat.getZ(), 1e-4F);
        AddEntityPacket cow = this.addEntity(COW_RUNTIME_ID, COW_UNIQUE_ID, "minecraft:cow");
        // The cow's box is 0.9 wide, and Reach grows it by 0.1.
        cow.setPosition(Vector3f.from(seat.getX(), feet.getY(), seat.getZ() - 2.8F - 0.55F));
        this.server.send(cow);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(COW_RUNTIME_ID) != null);
        InventoryTransactionPacket attack = new InventoryTransactionPacket();
        attack.setTransactionType(InventoryTransactionType.ITEM_USE_ON_ENTITY);
        attack.setActionType(1);
        attack.setRuntimeEntityId(COW_RUNTIME_ID);
        attack.setItemInHand(ItemData.AIR);
        attack.setPlayerPosition(seat);
        attack.setClickPosition(Vector3f.ZERO);
        long last = tick;
        List<BedrockPacket> toServer = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(attack);
            this.client.session.get().sendPacket(lookingNorth(seat, last));
            for (BedrockPacket packet; !((packet = this.server.await()) instanceof PlayerAuthInputPacket sent && sent.getTick() == last); ) {
                toServer.add(packet);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(toServer.stream().anyMatch(packet -> packet instanceof InventoryTransactionPacket hit && hit.getTransactionType() == InventoryTransactionType.ITEM_USE_ON_ENTITY), toServer.toString());
        this.assertNothingFailed();
    }

    // The player drives a saddled horse where it stands and hits a cow south of it, the way it faces, at the height of the seat, 2.4 over the horse. The cow's box is 2.8
    // blocks from the seat, and Reach passes the hit. From the horse's feet it would be 3.25 blocks away.
    @Test
    void passesAHitFromTheSeatOfADrivenHorse() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f horseAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        this.rideASaddledHorse(session, player, horseAt);
        this.steersTheHorseWhereItStands(session, player, horseAt, 6, new ArrayList<>());
        Vector3f seat = horseAt.add(0, 2.4F, 0);
        AddEntityPacket cow = this.addEntity(COW_RUNTIME_ID, COW_UNIQUE_ID, "minecraft:cow");
        // The cow's box is 0.9 wide and 1.3 high, and Reach grows it by 0.1.
        cow.setPosition(Vector3f.from(seat.getX(), seat.getY() - 0.65F, seat.getZ() + 2.8F + 0.55F));
        this.server.send(cow);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(COW_RUNTIME_ID) != null);
        InventoryTransactionPacket attack = new InventoryTransactionPacket();
        attack.setTransactionType(InventoryTransactionType.ITEM_USE_ON_ENTITY);
        attack.setActionType(1);
        attack.setRuntimeEntityId(COW_RUNTIME_ID);
        attack.setItemInHand(ItemData.AIR);
        attack.setPlayerPosition(seat);
        attack.setClickPosition(Vector3f.ZERO);
        PlayerAuthInputPacket input = authInput();
        input.setPosition(horseAt);
        input.setDelta(Vector3f.from(0, -0.0784F, 0));
        input.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
        input.setPredictedVehicle(HORSE_UNIQUE_ID);
        input.setTick(10);
        List<BedrockPacket> toServer = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(attack);
            this.client.session.get().sendPacket(input);
            for (BedrockPacket packet; !((packet = this.server.await()) instanceof PlayerAuthInputPacket sent && sent.getTick() == 10); ) {
                toServer.add(packet);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(toServer.stream().anyMatch(packet -> packet instanceof InventoryTransactionPacket hit && hit.getTransactionType() == InventoryTransactionType.ITEM_USE_ON_ENTITY), toServer.toString());
        this.assertNothingFailed();
    }

    // With the alert threshold at 1, the player drives a saddled horse where it stands, then claims it where it stands, or 0.1 east, or claims its own eyes at the seat
    // without the vehicle flag, and twice hits a cow whose box is 4.1 blocks south of the seat. Boar drops both hits. With the horse claimed off Boar's position, Boar may
    // be off too, so Reach does not flag. With the horse claimed on it, or with the player's own position, which Boar does not compare with the horse, the second hit flags.
    @ParameterizedTest
    @ValueSource(strings = {"on", "off", "eyes"})
    void flagsAHitFromADrivenHorseUnlessItsClaimIsOffBoarsPosition(String claimed) throws Exception {
        float alert = Boar.getConfig().alertThreshold();
        try {
            Boar.getConfig().setAlertThreshold(1);
            Session session = this.spawn();
            BoarPlayer player = this.inSurvival(session);
            Vector3f horseAt = this.driveAHorseWhereItStands(session, player);
            Vector3f seat = horseAt.add(0, 2.4F, 0);
            LongFunction<PlayerAuthInputPacket> input = tick -> switch (claimed) {
                case "on" -> horseInputWithNoKeys(horseAt, tick);
                case "off" -> horseInputWithNoKeys(horseAt.add(0.1F, 0, 0), tick);
                default -> {
                    PlayerAuthInputPacket eyes = authInput();
                    eyes.setPosition(seat);
                    eyes.setTick(tick);
                    yield eyes;
                }
            };
            List<BedrockPacket> toClient = new ArrayList<>();
            this.toServer(input.apply(10), toClient);
            String afterClaim = onLoop(session, () -> player.getMovementTrace().dump(""));
            assertEquals(new Vec3(horseAt).toString(), onLoop(session, () -> player.mover().position().toString()), afterClaim);
            AddEntityPacket cow = this.addEntity(COW_RUNTIME_ID, COW_UNIQUE_ID, "minecraft:cow");
            cow.setPosition(Vector3f.from(seat.getX(), seat.getY() - 0.65F, seat.getZ() + 4 + 0.55F));
            this.server.send(cow);
            this.server.send(new Flush());
            this.answerUntil(session, () -> player.compensatedWorld.getEntity(COW_RUNTIME_ID) != null);
            InventoryTransactionPacket attack = new InventoryTransactionPacket();
            attack.setTransactionType(InventoryTransactionType.ITEM_USE_ON_ENTITY);
            attack.setActionType(1);
            attack.setRuntimeEntityId(COW_RUNTIME_ID);
            attack.setItemInHand(ItemData.AIR);
            attack.setPlayerPosition(seat);
            attack.setClickPosition(Vector3f.ZERO);
            List<BedrockPacket> toServer = new ArrayList<>();
            List<String> flags = this.violationsWhile(player, () -> {
                for (long tick = 11; tick < 13; tick++) {
                    long last = tick;
                    this.client.session.get().sendPacket(attack);
                    this.client.session.get().sendPacket(input.apply(tick));
                    for (BedrockPacket packet; !((packet = this.server.await()) instanceof PlayerAuthInputPacket sent && sent.getTick() == last); ) {
                        toServer.add(packet);
                    }
                }
                return null;
            });
            this.toServer(input.apply(13), toClient);
            this.client.received.drainTo(toClient);
            String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
            assertEquals(claimed.equals("off") ? List.of() : List.of("Reach distance=4.1499996"), flags, trace);
            assertTrue(toServer.stream().noneMatch(InventoryTransactionPacket.class::isInstance), toServer.toString());
            assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
            this.assertNothingFailed();
        } finally {
            Boar.getConfig().setAlertThreshold(alert);
        }
    }

    // The player jumps a steered horse, and the server sets the horse's STANDING too while it is in the air. The client clears its own at the landing and the rider settles back
    // on the seat. After a gap in the inputs, which loses what Boar knew of the client's flag, the rider stays on the seat although the server's flag is still set.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void keepsTheRiderOfALandedHorseSeatedAfterAGapWhileTheServerStillHasItStand(boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3f seatOffset = Vector3f.from(0.3F, 2.4F, -0.2F);
        this.sendSeatOffset(seatOffset);
        Vector3i feet = this.rideAHorse(session, player);
        this.answerUntil(session, () -> seatOffset.equals(player.seatOffset));
        float horseOffset = onLoop(session, () -> player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).getYOffset());
        List<BedrockPacket> toClient = new ArrayList<>();
        long next = this.launchTheHorse(session, player, feet, toClient);
        this.horseStep(session, player, feet, next++, false, 0, toClient);
        this.setSaddledHorseFlags(session, player, true, true);
        int afterLanding = 0;
        for (int i = 0; i < 40 && afterLanding < 8; i++) {
            afterLanding += this.horseStep(session, player, feet, next++, false, 0, toClient).endsWith("false") ? 1 : 0;
        }
        assertEquals(8, afterLanding);
        assertEquals(0, (float) onLoop(session, () -> player.getVehicleData().horseStand));
        long first = next + 1;
        List<String> expected = new ArrayList<>();
        List<String> seated = new ArrayList<>();
        List<Vector3f> claimed = new ArrayList<>();
        List<Vector3f> forwarded = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> {
            for (long tick = first; tick < first + 10; tick++) {
                Vec3 start = onLoop(session, () -> player.judged().position().clone());
                float yaw = onLoop(session, () -> player.getVehicleData().actorRotation.yaw);
                PlayerAuthInputPacket input = this.horseInput(session, player, feet, tick, false, 0);
                claimed.add(input.getPosition());
                forwarded.add(this.toServer(input, toClient).getPosition());
                Vec3 seat = rearedSeat(start.up(horseOffset), yaw, seatOffset, 0);
                expected.add(seat + " box=" + onLoop(session, () -> riderBox(player, seat)));
                seated.add(onLoop(session, () -> player.getVehicleData().riderSeat + " box=" + player.aabbShape.boundingBox));
            }
            return null;
        });
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        assertTrue(onLoop(session, () -> player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).hasFlag(EntityFlag.STANDING)));
        assertEquals(expected, seated, trace);
        assertEquals(claimed, forwarded, trace);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The server takes the saddle off a horse the player has just jumped, with its STANDING set or not, moves the horse from then on, and saddles it again. The client keeps
    // counting the jump's ticks on the horse it no longer steers and clears STANDING on the 20th, so the stand amount ramps down from there, and stays down once the client
    // steers the horse again.
    @ParameterizedTest
    @CsvSource({"true,false", "true,true", "false,false"})
    void endsTheStandOfAHorseUnsaddledMidJumpTwentyTicksAfterTheJump(boolean serverStanding, boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.disableMitigations(session, player, mitigationsOff);
        this.sendSeatOffset(Vector3f.from(0.3F, 2.4F, -0.2F));
        Vector3i feet = this.rideAHorse(session, player);
        Vector3f horseAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        float horseOffset = onLoop(session, () -> player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).getYOffset());
        List<BedrockPacket> toClient = new ArrayList<>();
        long release = this.launchTheHorse(session, player, feet, toClient) - 1;
        List<Float> expected = new ArrayList<>();
        List<Float> stands = new ArrayList<>();
        float stand = 0;
        for (long tick = release; tick < release + 40; tick++) {
            if (tick == release + 1) {
                this.horseStep(session, player, feet, tick, false, 0, toClient);
            } else if (tick > release + 1 && tick < release + 30) {
                if (tick == release + 2) {
                    this.setSaddledHorseFlags(session, player, false, serverStanding);
                }
                PlayerAuthInputPacket input = authInput();
                input.setPosition(onLoop(session, () -> player.getVehicleData().riderSeat.toVector3f()));
                input.setTick(tick);
                this.toServer(input, toClient);
            } else if (tick >= release + 30) {
                if (tick == release + 30) {
                    this.setSaddledHorseFlags(session, player, true, null);
                }
                PlayerAuthInputPacket input = authInput();
                input.setPosition(horseAt.add(0, horseOffset, 0));
                input.setDelta(Vector3f.from(0, -0.0784F, 0));
                input.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
                input.setTick(tick);
                this.toServer(input, toClient);
            }
            stand = nextStand(stand, tick - release < 19 && (tick < release + 2 || serverStanding));
            expected.add(stand);
            stands.add(onLoop(session, () -> player.getVehicleData().horseStand));
        }
        assertTrue(expected.contains(1.0F) == serverStanding && expected.getLast() == 0, expected.toString());
        assertEquals(expected, stands, onLoop(session, () -> player.getMovementTrace().dump("")));
        this.assertNothingFailed();
    }

    // The server makes the steered horse stand while it waits on the ground, and the next input comes after a gap, which loses what Boar knew of the client's flag. The client
    // has taken the server's flag as its own, so its rider leans back until the server clears the flag, then settles back on the seat.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void rearsTheRiderOfASteeredHorseTheServerMakesStandAcrossAGap(boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3f seatOffset = Vector3f.from(0.3F, 2.4F, -0.2F);
        this.sendSeatOffset(seatOffset);
        Vector3i feet = this.rideAHorse(session, player);
        this.answerUntil(session, () -> seatOffset.equals(player.seatOffset));
        float horseOffset = onLoop(session, () -> player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).getYOffset());
        List<BedrockPacket> toClient = new ArrayList<>();
        long next = 6;
        for (int i = 0; i < 8; i++) {
            this.horseStep(session, player, feet, next++, false, 0, toClient);
        }
        this.setSaddledHorseFlags(session, player, true, true);
        long first = next + 1;
        List<String> expected = new ArrayList<>();
        List<String> seated = new ArrayList<>();
        List<Vector3f> claimed = new ArrayList<>();
        List<Vector3f> forwarded = new ArrayList<>();
        List<Float> leans = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> {
            float stand = 0;
            for (long tick = first; tick < first + 16; tick++) {
                if (tick == first + 10) {
                    this.setSaddledHorseFlags(session, player, true, false);
                }
                Vec3 start = onLoop(session, () -> player.judged().position().clone());
                float yaw = onLoop(session, () -> player.getVehicleData().actorRotation.yaw);
                PlayerAuthInputPacket input = this.horseInput(session, player, feet, tick, false, 0);
                claimed.add(input.getPosition());
                forwarded.add(this.toServer(input, toClient).getPosition());
                float before = stand;
                stand = nextStand(stand, tick < first + 10);
                leans.add(before);
                Vec3 seat = rearedSeat(start.up(horseOffset), yaw, seatOffset, before);
                expected.add(seat + " box=" + onLoop(session, () -> riderBox(player, seat)));
                seated.add(onLoop(session, () -> player.getVehicleData().riderSeat + " box=" + player.aabbShape.boundingBox));
            }
            return null;
        });
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        assertTrue(leans.stream().anyMatch(lean -> lean > 0.9F) && leans.getLast() == 0, leans.toString());
        assertEquals(expected, seated, trace);
        assertEquals(claimed, forwarded, trace);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A long jump of the steered horse, in which the server clears the horse's STANDING and sets it again. The client keeps counting the jump's ticks through both and clears
    // STANDING on the 20th tick after the jump, long before the landing, so the stand amount ramps down from there.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void endsTheStandTwentyTicksAfterAJumpThatTheServerStopsAndStartsAgain(boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.disableMitigations(session, player, mitigationsOff);
        this.sendSeatOffset(Vector3f.from(0.3F, 2.4F, -0.2F));
        Vector3i feet = this.rideAHorse(session, player, 2.0F);
        List<BedrockPacket> toClient = new ArrayList<>();
        long tick = 6;
        for (int i = 0; i < 14; i++) {
            this.horseStep(session, player, feet, tick++, i >= 6, 0, toClient);
        }
        long release = tick;
        List<Float> expected = new ArrayList<>();
        List<Float> stands = new ArrayList<>();
        float stand = 0;
        long landing = -1;
        for (int afterLanding = 0; afterLanding < 6 && tick < release + 90; tick++) {
            long since = tick - release;
            if (since == 1 || since == 5) {
                this.setSaddledHorseFlags(session, player, true, true);
            } else if (since == 3) {
                this.setSaddledHorseFlags(session, player, true, false);
            }
            String state = this.horseStep(session, player, feet, tick, false, since == 0 ? 2.0F : 0, toClient);
            if (landing < 0 && since > 0 && state.endsWith("false")) {
                landing = since;
            }
            afterLanding += landing >= 0 ? 1 : 0;
            stand = nextStand(stand, landing < 0 && since < 19 && since != 3 && since != 4);
            expected.add(stand);
            stands.add(onLoop(session, () -> player.getVehicleData().horseStand));
        }
        assertTrue(landing > 25 && expected.contains(1.0F) && expected.getLast() == 0, landing + " " + expected);
        assertEquals(expected, stands, onLoop(session, () -> player.getMovementTrace().dump("")));
        this.assertNothingFailed();
    }

    // Has the server send the flags of the tamed horse that can jump, with a saddle or not, and STANDING if given, and waits until Boar has them.
    private void setSaddledHorseFlags(Session session, BoarPlayer player, boolean saddled, Boolean standing) throws Exception {
        SetEntityDataPacket data = new SetEntityDataPacket();
        data.setRuntimeEntityId(HORSE_RUNTIME_ID);
        for (EntityFlag flag : List.of(EntityFlag.TAMED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP, EntityFlag.HAS_GRAVITY)) {
            data.getMetadata().setFlag(flag, true);
        }
        data.getMetadata().setFlag(EntityFlag.SADDLED, saddled);
        if (standing != null) {
            data.getMetadata().setFlag(EntityFlag.STANDING, standing);
        }
        this.server.send(data);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).isTamedAndSaddled() == saddled
                && (standing == null || player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).hasFlag(EntityFlag.STANDING) == standing));
    }

    // Has the server send this seat offset for the player, add a tamed horse with no saddle at this position facing this yaw, and link the player to it as its rider.
    private void rideAnUnsaddledHorse(Session session, BoarPlayer player, Vector3f at, float yaw, Vector3f seatOffset) throws Exception {
        this.sendSeatOffset(seatOffset);
        AddEntityPacket horse = this.addEntity(HORSE_RUNTIME_ID, HORSE_UNIQUE_ID, "minecraft:horse");
        horse.setPosition(at);
        horse.setRotation(Vector2f.from(0, yaw));
        horse.getMetadata().setFlag(EntityFlag.TAMED, true);
        horse.getMetadata().setFlag(EntityFlag.HAS_GRAVITY, true);
        horse.getAttributes().add(new AttributeData("minecraft:movement", 0, Float.MAX_VALUE, 0.2F));
        this.server.send(horse);
        this.server.send(link(HORSE_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && seatOffset.equals(player.seatOffset));
    }

    // Has the server set or clear the STANDING flag of the tamed horse with no saddle, and waits until Boar has it.
    private void setHorseStanding(Session session, BoarPlayer player, boolean standing) throws Exception {
        SetEntityDataPacket data = new SetEntityDataPacket();
        data.setRuntimeEntityId(HORSE_RUNTIME_ID);
        data.getMetadata().setFlag(EntityFlag.TAMED, true);
        data.getMetadata().setFlag(EntityFlag.HAS_GRAVITY, true);
        data.getMetadata().setFlag(EntityFlag.STANDING, standing);
        this.server.send(data);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).hasFlag(EntityFlag.STANDING) == standing);
    }

    // An input of a rider at this seat, which looks and interacts north
    private static PlayerAuthInputPacket lookingNorth(Vector3f seat, long tick) {
        PlayerAuthInputPacket input = authInput();
        input.setRotation(Vector3f.from(0, -180, -180));
        input.setInteractRotation(Vector2f.from(0, -180));
        input.setPosition(seat);
        input.setTick(tick);
        return input;
    }

    // The client's stand amount of a horse after one more tick, STANDING or not (Horse::postNormalTick)
    private static float nextStand(float stand, boolean standing) {
        return standing ? Math.min(1, stand + ((1 - stand) * 0.4F + 0.05F)) : Math.max(0, stand + ((stand * (stand * (stand * 0.8F)) - stand) * 0.6F - 0.05F));
    }

    // Where the client seats the rider of a horse at this position and yaw, with this seat offset and the stand amount from before the horse's last tick: a rearing horse
    // takes the rider's X and Z from the horse, moved back along its yaw, and lifts the seat.
    private static Vec3 rearedSeat(Vec3 horse, float yaw, Vector3f seatOffset, float stand) {
        Vec3 seat = MathUtil.seatPosition(horse, yaw, seatOffset);
        if (stand <= 0) {
            return seat;
        }
        float index = yaw * MathUtil.DEGREE_TO_RAD * 10430.378F;
        float lean = stand * 0.7F;
        return new Vec3(horse.x + MathUtil.sin(index) * lean, seat.y + stand * 0.15F, horse.z - lean * MathUtil.sin(index + 16384));
    }

    @Test
    void ridesTheBoatThePlayerIsLinkedTo() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat"));
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.client.await(SetEntityLinkPacket.class);
        assertEquals(BOAT_RUNTIME_ID, onLoop(session, () -> player.serverVehicle().getRuntimeId()));

        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.REMOVE));
        this.server.send(new Flush());
        this.client.await(SetEntityLinkPacket.class);
        assertNull(onLoop(session, () -> player.serverVehicle()));

        // A link to another entity is not the player's ride.
        long otherBoatUniqueId = -40;
        long otherRiderUniqueId = -41;
        AddEntityPacket boatWithAnotherRider = addEntity(40, otherBoatUniqueId, "minecraft:boat");
        boatWithAnotherRider.getEntityLinks().add(new EntityLinkData(otherBoatUniqueId, otherRiderUniqueId, EntityLinkData.Type.RIDER, false, false));
        this.server.send(boatWithAnotherRider);
        this.server.send(new Flush());
        this.client.await(AddEntityPacket.class);
        assertNull(onLoop(session, () -> player.serverVehicle()));
        this.assertNothingFailed();
    }

    @Test
    void endsTheRideWhenTheServerRemovesTheVehicle() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        // The rider can come with the vehicle's spawn.
        AddEntityPacket boat = addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.getEntityLinks().add(new EntityLinkData(BOAT_UNIQUE_ID, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.RIDER, false, false));
        this.server.send(boat);
        this.server.send(new Flush());
        this.client.await(AddEntityPacket.class);
        assertEquals(BOAT_RUNTIME_ID, onLoop(session, () -> player.serverVehicle().getRuntimeId()));

        RemoveEntityPacket remove = new RemoveEntityPacket();
        remove.setUniqueEntityId(BOAT_UNIQUE_ID);
        this.server.send(remove);
        this.server.send(new Flush());
        this.client.await(RemoveEntityPacket.class);
        assertNull(onLoop(session, () -> player.serverVehicle()));
        this.assertNothingFailed();
    }

    @Test
    void forgetsTheRideOfTheLastServerAtATransfer() throws Exception {
        FakeSpectrumServer next = this.nextServer();
        try {
            Session session = this.spawn();
            BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
            // The old server's link names an entity it never added, so the proxy has nothing of it to remove at the transfer.
            this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
            this.server.send(new Flush());
            this.client.await(SetEntityLinkPacket.class);
            assertEquals(Long.valueOf(BOAT_UNIQUE_ID), onLoop(session, () -> player.serverVehicleId));

            session.transfer(next.address()).get(10, TimeUnit.SECONDS);
            // The next server has a boat with the same unique ID.
            next.send(addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat"));
            next.send(new Flush());
            this.client.await(AddEntityPacket.class);
            assertNotNull(onLoop(session, () -> player.compensatedWorld.getTrackedEntity(BOAT_RUNTIME_ID)));
            assertNull(onLoop(session, () -> player.serverVehicle()));
            this.assertNothingFailed();
        } finally {
            next.close();
        }
    }

    @Test
    void tracksNoEntityForAStaticSeat() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        AddEntityPacket seat = addEntity(50, -50, TestBoar.STATIC_SEAT);
        seat.getEntityLinks().add(new EntityLinkData(-50, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.RIDER, false, false));
        this.server.send(seat);
        this.server.send(new Flush());

        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(session, () -> player.staticSeat != null);
        assertEquals(-50, onLoop(session, () -> player.staticSeat.actor.uniqueId));
        assertNull(onLoop(session, () -> player.compensatedWorld.getTrackedEntity(50)));
        this.assertNothingFailed();
    }

    @Test
    void forgetsTheLastServersEntitiesAtATransfer() throws Exception {
        FakeSpectrumServer next = this.nextServer();
        try {
            Session session = this.spawn();
            BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
            this.server.send(addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat"));
            this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
            this.server.send(new Flush());
            this.client.await(SetEntityLinkPacket.class);
            assertNotNull(onLoop(session, () -> player.serverVehicle()));

            session.transfer(next.address()).get(10, TimeUnit.SECONDS);
            assertNull(onLoop(session, () -> player.serverVehicle()));
            this.answerUntil(session, () -> player.compensatedWorld.getTrackedEntity(BOAT_RUNTIME_ID) == null);
            this.assertNothingFailed();
        } finally {
            next.close();
        }
    }

    // A mob of the next server can have the unique ID of a listed player of the last server. Before protocol 2168 the proxy's own removal of the list at a transfer also clears it.
    @Test
    @EveryCheckedVersion
    void forgetsTheListedPlayersOfTheLastServerAtATransfer() throws Exception {
        FakeSpectrumServer next = this.nextServer();
        try {
            Session session = this.spawn();
            BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
            this.server.send(playerList(added(new UUID(0, 1), skin(64, 64, ImageData.EMPTY, 4096))));
            this.server.send(new Flush());
            this.client.await(PlayerListPacket.class);
            assertTrue(onLoop(session, () -> player.isPlayerEntity(-50)));

            session.transfer(next.address()).get(10, TimeUnit.SECONDS);
            assertEquals(Map.of(), onLoop(session, () -> Map.copyOf(player.listedPlayers)));
            assertFalse(onLoop(session, () -> player.isPlayerEntity(-50)));
            this.assertNothingFailed();
        } finally {
            next.close();
        }
    }

    @Test
    void tracksAnotherPlayerAsAPlayer() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(this.anotherPlayer());
        this.server.send(new Flush());

        this.answerLatencyAfter(AddPlayerPacket.class);
        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(30) != null);
        EntityCache other = onLoop(session, () -> player.compensatedWorld.getEntity(30));
        assertTrue(other.getType().is(EntityTypes.PLAYER));
        assertEquals(1.62001F, other.getYOffset());
        assertEquals(0.6F, other.getDimensions().width());
        assertEquals(1.8F, other.getDimensions().height());
        this.assertNothingFailed();
    }

    // The other player drives the boat that names it in its spawn, or that its own spawn names, so this player gets the back seat. It is on foot again when the boat is removed.
    @ParameterizedTest(name = "link in the boat''s spawn: {0}, the boat spawns first: {1}")
    @CsvSource({"false,true", "true,false", "true,true"})
    void seatsAnotherPlayerInTheBoatItComesWith(boolean inTheBoat, boolean boatFirst) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        AddPlayerPacket add = this.anotherPlayer();
        AddEntityPacket boat = addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        (inTheBoat ? boat.getEntityLinks() : add.getEntityLinks()).add(new EntityLinkData(BOAT_UNIQUE_ID, add.getUniqueEntityId(), EntityLinkData.Type.RIDER, false, false));
        this.server.send(boatFirst ? boat : add);
        this.server.send(boatFirst ? add : boat);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());

        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(session, () -> player.getVehicleData() != null);
        assertFalse(onLoop(session, () -> player.getVehicleData().driver));
        assertTrue(onLoop(session, () -> player.compensatedWorld.getEntity(30).isInVehicle()));

        RemoveEntityPacket remove = new RemoveEntityPacket();
        remove.setUniqueEntityId(BOAT_UNIQUE_ID);
        this.server.send(remove);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() == null);
        assertFalse(onLoop(session, () -> player.compensatedWorld.getEntity(30).isInVehicle()));
        this.assertNothingFailed();
    }

    // Another player rides, also on a static seat, which Boar does not track, and also when the end of its ride on the first boat comes after the start of the one on the second.
    @ParameterizedTest
    @ValueSource(strings = {"a static seat", "a static seat that names it in its spawn", "a boat and then a static seat", "a boat that spawns after the link", "a second boat, and the first is removed", "a second boat, and then leaves the first"})
    void countsAnotherPlayerAsRiding(String how) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        long rider = this.anotherPlayer().getUniqueEntityId(), second = BOAT_UNIQUE_ID - 1, seatId = -SEAT_RUNTIME_ID;
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat"), seat = this.addEntity(SEAT_RUNTIME_ID, seatId, TestBoar.STATIC_SEAT);
        this.server.send(this.anotherPlayer());
        switch (how) {
            case "a static seat" -> {
                this.server.send(seat);
                this.server.send(link(seatId, rider, EntityLinkData.Type.RIDER));
            }
            case "a static seat that names it in its spawn" -> {
                seat.getEntityLinks().add(link(seatId, rider, EntityLinkData.Type.RIDER).getEntityLink());
                this.server.send(seat);
            }
            case "a boat and then a static seat" -> {
                this.server.send(boat);
                this.server.send(seat);
                this.server.send(link(BOAT_UNIQUE_ID, rider, EntityLinkData.Type.RIDER));
                this.server.send(link(BOAT_UNIQUE_ID, rider, EntityLinkData.Type.REMOVE));
                this.server.send(link(seatId, rider, EntityLinkData.Type.RIDER));
            }
            case "a boat that spawns after the link" -> {
                this.server.send(link(BOAT_UNIQUE_ID, rider, EntityLinkData.Type.RIDER));
                this.server.send(boat);
            }
            default -> {
                this.server.send(boat);
                this.server.send(this.addEntity(BOAT_RUNTIME_ID + 1, second, "minecraft:boat"));
                this.server.send(link(BOAT_UNIQUE_ID, rider, EntityLinkData.Type.RIDER));
                this.server.send(link(second, rider, EntityLinkData.Type.RIDER));
                if (how.endsWith("removed")) {
                    RemoveEntityPacket remove = new RemoveEntityPacket();
                    remove.setUniqueEntityId(BOAT_UNIQUE_ID);
                    this.server.send(remove);
                } else {
                    this.server.send(link(BOAT_UNIQUE_ID, rider, EntityLinkData.Type.REMOVE));
                }
            }
        }
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(30) != null && !player.getLatencyUtil().hasInFlight());
        assertTrue(onLoop(session, () -> player.compensatedWorld.getEntity(30).isInVehicle()));
        this.assertNothingFailed();
    }

    // Another player rides a boat, and the server ends the ride.
    @Test
    void countsAnotherPlayerAsOnFootAfterItsRide() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        long rider = this.anotherPlayer().getUniqueEntityId();
        this.server.send(this.anotherPlayer());
        this.server.send(this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat"));
        this.server.send(link(BOAT_UNIQUE_ID, rider, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(30) != null && player.compensatedWorld.getEntity(30).isInVehicle());
        this.server.send(link(BOAT_UNIQUE_ID, rider, EntityLinkData.Type.REMOVE));
        this.server.send(new Flush());
        this.answerUntil(session, () -> !player.compensatedWorld.getEntity(30).isInVehicle());
        this.assertNothingFailed();
    }

    // Another player's spawn seats this player in a boat and names the end of a ride on a second boat, which changes nothing. The next one ends the ride.
    @Test
    void ridesByTheLinksInAnotherPlayersSpawn() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat"));
        this.server.send(addEntity(BOAT_RUNTIME_ID + 1, BOAT_UNIQUE_ID - 1, "minecraft:boat"));
        AddPlayerPacket start = this.anotherPlayer();
        start.getEntityLinks().add(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER).getEntityLink());
        start.getEntityLinks().add(link(BOAT_UNIQUE_ID - 1, EntityLinkData.Type.REMOVE).getEntityLink());
        this.server.send(start);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(30) != null && !player.getLatencyUtil().hasInFlight());
        assertEquals(BOAT_UNIQUE_ID, onLoop(session, () -> player.getVehicleData().vehicleUniqueId));
        assertEquals(BOAT_UNIQUE_ID, onLoop(session, () -> player.serverVehicle().getUniqueId()));

        AddPlayerPacket end = this.anotherPlayer();
        end.getEntityLinks().add(link(BOAT_UNIQUE_ID, EntityLinkData.Type.REMOVE).getEntityLink());
        this.server.send(end);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() == null);
        assertNull(onLoop(session, player::serverVehicle));
        this.assertNothingFailed();
    }

    @Test
    void tracksNoMoreThanItsLimitOfEntities() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        // CompensatedWorld.MAX_ENTITIES
        int limit = 8192;
        for (int i = 0; i <= limit; i++) {
            this.server.send(addEntity(100 + i, -100 - i, "minecraft:pig"));
        }
        this.server.send(new Flush());

        String error = "has more than " + limit + " entities";
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(30);
        while (!this.logged.toString(StandardCharsets.UTF_8).contains(error) && System.nanoTime() < deadline) {
            Thread.sleep(20);
        }
        String log = this.logged.toString(StandardCharsets.UTF_8);
        assertTrue(log.contains(" ERROR ") && log.contains(error), log);
        assertNotNull(onLoop(session, () -> player.compensatedWorld.getTrackedEntity(100 + limit - 1)));
        assertNull(onLoop(session, () -> player.compensatedWorld.getTrackedEntity(100 + limit)));

        // The client has not answered for the removal yet.
        RemoveEntityPacket remove = new RemoveEntityPacket();
        remove.setUniqueEntityId(-100);
        this.server.send(remove);
        this.server.send(addEntity(101 + limit, -101 - limit, "minecraft:pig"));
        this.server.send(addEntity(102 + limit, -102 - limit, "minecraft:pig"));
        this.server.send(new Flush());
        awaitOnLoop(session, () -> player.compensatedWorld.getTrackedEntity(101 + limit) != null);
        assertNotNull(onLoop(session, () -> player.compensatedWorld.getTrackedEntity(100)));
        assertNull(onLoop(session, () -> player.compensatedWorld.getTrackedEntity(102 + limit)));
        assertFalse(this.logged.toString(StandardCharsets.UTF_8).contains("Exception"), log);
    }

    @Test
    void followsTheHotbarSlotTheClientHolds() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.client.session.get().sendPacket(hold(3));
        awaitOnLoop(session, () -> RECORDER.received.contains(MobEquipmentPacket.class));
        assertEquals(3, onLoop(session, () -> player.compensatedInventory.heldItemSlot));

        this.client.session.get().sendPacket(hold(5));
        awaitOnLoop(session, () -> player.compensatedInventory.heldItemSlot == 5);
        assertEquals(5, onLoop(session, () -> player.compensatedInventory.heldItemSlot));
        this.assertNothingFailed();
    }

    @Test
    void sendsTheClientTheItemTheServerLastSentForASlot() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.holdStones(session, player, 2);

        onLoop(session, () -> {
            player.getInventoryAccessor().updateSlot(player.compensatedInventory.heldItemSlot);
            return null;
        });
        InventorySlotPacket slot = this.client.await(InventorySlotPacket.class);
        assertEquals(ContainerId.INVENTORY, slot.getContainerId());
        assertEquals(2, slot.getSlot());
        assertTrue(stones().equals(slot.getItem(), true, true, true), slot.getItem().toString());
        assertNull(this.server.received.poll(500, TimeUnit.MILLISECONDS));
        // Boar never saw it.
        assertFalse(RECORDER.sent.contains(InventorySlotPacket.class));
        this.assertNothingFailed();
    }

    @Test
    void releasesTheHeldItemOnTheServer() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.holdStones(session, player, 2);

        List<BedrockPacket> toServer = this.releaseFromBoar(session, player);
        InventoryTransactionPacket release = toServer.stream().filter(InventoryTransactionPacket.class::isInstance).map(InventoryTransactionPacket.class::cast).findFirst().orElseThrow(() -> new AssertionError(toServer));
        assertEquals(InventoryTransactionType.ITEM_RELEASE, release.getTransactionType());
        assertEquals(0, release.getActionType());
        assertEquals(0, release.getLegacyRequestId());
        assertTrue(release.getActions().isEmpty());
        assertEquals(2, release.getHotbarSlot());
        assertTrue(stones().equals(release.getItemInHand(), true, true, true), release.getItemInHand().toString());
        assertEquals(this.startGame.getPlayerPosition(), release.getHeadPosition());
        assertEquals(1, toServer.stream().filter(InventoryTransactionPacket.class::isInstance).count());
        // Boar's own NetworkStackLatency packets are all the client gets, until it gets nothing for 500 ms.
        List<BedrockPacket> toClient = new ArrayList<>();
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        for (BedrockPacket packet; (packet = this.client.received.poll(500, TimeUnit.MILLISECONDS)) != null; ) {
            assertTrue(System.nanoTime() < deadline, "the client still gets packets after 10 seconds: " + toClient);
            if (!(packet instanceof NetworkStackLatencyPacket)) {
                toClient.add(packet);
            }
        }
        assertTrue(toClient.isEmpty(), toClient.toString());
        this.assertNothingFailed();
    }

    // A golden apple lasts 32 ticks, counted from the tick after the click that starts it. The client's click on its last tick finishes it.
    @Test
    void eatsFoodForItsTimeAndFinishesWithTheClickOfItsLastTick() throws Exception {
        this.server.items = itemsWith(GOLDEN_APPLE);
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        PlayerItemInUse inUse = player.getItemInUse();
        ItemData apples = ItemData.builder().definition(GOLDEN_APPLE).count(5).build();
        this.startUsing(session, player, 2, apples);
        assertEquals("minecraft:golden_apple", onLoop(session, () -> inUse.getStack().getDefinition().getIdentifier()));
        assertEquals(2, onLoop(session, inUse::getSlot));
        assertEquals(32, onLoop(session, inUse::getDuration));

        this.inputs(session, 1, 1);
        assertEquals(32, onLoop(session, inUse::getDuration));
        this.inputs(session, 2, 30);
        assertEquals(2, onLoop(session, inUse::getDuration));
        assertFalse(onLoop(session, inUse::isPastConsumeDuration));
        this.inputs(session, 32, 1);
        assertEquals(1, onLoop(session, inUse::getDuration));
        assertTrue(onLoop(session, inUse::isPastConsumeDuration));
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));

        this.client.session.get().sendPacket(this.clickAir(2, apples));
        awaitOnLoop(session, () -> !player.actorDataFlag.has(EntityFlag.USING_ITEM));
        assertSame(ItemData.AIR, onLoop(session, inUse::getStack));
        this.assertNothingFailed();
    }

    // A potion's use ends when its 32 ticks run out, as Player::normalTick ends it, also when the client's click that finishes it does not come.
    @Test
    void stopsUsingAPotionWhenItsTimeRunsOut() throws Exception {
        this.server.items = itemsWith(POTION);
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.startUsing(session, player, 0, ItemData.builder().definition(POTION).count(1).build());
        assertEquals(32, onLoop(session, () -> player.getItemInUse().getDuration()));

        this.inputs(session, 1, 32);
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        assertEquals(1, onLoop(session, () -> player.getItemInUse().getDuration()));
        this.inputs(session, 33, 1);
        assertFalse(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        assertSame(ItemData.AIR, onLoop(session, () -> player.getItemInUse().getStack()));
        this.assertNothingFailed();
    }

    // A use of an item the server added lasts the ticks its components give it, as the client's Item::getMaxUseDuration gives them, and Player::normalTick ends it when they run out.
    @Test
    void stopsUsingACustomItemWhenItsTimeRunsOut() throws Exception {
        SimpleItemDefinition wand = withUseModifiers("cubecraft:wand", 5001, NbtMap.builder().putFloat("use_duration", 1.6F).build());
        this.server.items = itemsWith(wand);
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.startUsing(session, player, 0, ItemData.builder().definition(wand).count(1).build());
        assertEquals(32, onLoop(session, () -> player.getItemInUse().getDuration()));

        this.inputs(session, 1, 32);
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        assertEquals(1, onLoop(session, () -> player.getItemInUse().getDuration()));
        assertTrue(onLoop(session, () -> player.getItemInUse().isPastConsumeDuration()));
        this.inputs(session, 33, 1);
        assertFalse(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        assertSame(ItemData.AIR, onLoop(session, () -> player.getItemInUse().getStack()));
        this.assertNothingFailed();
    }

    // The client ends the use of an item that is not food by itself and sends no click for it (Player::completeUsingItem). A click on Boar's last tick of the use is the client's next use, which Boar tracks with its slowdown.
    @Test
    void aClickOnTheLastTickOfACustomItemsUseStartsTheNextUse() throws Exception {
        SimpleItemDefinition wand = withUseModifiers("cubecraft:wand", 5001, NbtMap.builder().putFloat("use_duration", 1.6F).putFloat("movement_modifier", 0.5F).build());
        this.server.items = itemsWith(wand);
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        ItemData item = ItemData.builder().definition(wand).count(1).build();
        this.startUsing(session, player, 0, item);
        this.inputs(session, 1, 32);
        assertTrue(onLoop(session, () -> player.getItemInUse().isPastConsumeDuration()));

        long restart = onLoop(session, () -> player.tick);
        this.client.session.get().sendPacket(this.clickAir(0, item));
        awaitOnLoop(session, () -> player.getItemInUse().getTransactionStartTick() == restart);
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        assertEquals(32, onLoop(session, () -> player.getItemInUse().getDuration()));
        this.confirmUse(session, player);
        this.inputs(session, 33, 10);
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        assertTrue(onLoop(session, () -> player.getItemInUse().isSlowdownCertain()));
        assertEquals(0.5F, onLoop(session, () -> player.getItemInUse().getSlowdownFactor()));
        assertEquals(23, onLoop(session, () -> player.getItemInUse().getDuration()));
        this.assertNothingFailed();
    }

    // With the use button held, the client clicks on the last tick of each use and starts the next, while the server's flag stays "using" and the server sends no new metadata.
    // Boar keeps the slowdown of the next use as sure as the first, so an honest chain passes.
    @Test
    void keepsTheSlowdownOfAUseRestartedWhileTheServerSaysUsing() throws Exception {
        SimpleItemDefinition wand = withUseModifiers("cubecraft:wand", 5001, NbtMap.builder().putFloat("use_duration", 0.5F).putFloat("movement_modifier", 0.5F).build());
        this.server.items = itemsWith(wand);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        assertEquals(List.of(), this.walkRestartingUses(session, player, ItemData.builder().definition(wand).count(1).build(), 0));
        assertTrue(onLoop(session, () -> player.getItemInUse().isSlowdownCertain()));
        this.assertNothingFailed();
    }

    // As above, but the client stops slowing itself after the first restart, which Boar catches.
    @Test
    void catchesAWalkUnslowedInAUseRestartedWhileTheServerSaysUsing() throws Exception {
        SimpleItemDefinition wand = withUseModifiers("cubecraft:wand", 5001, NbtMap.builder().putFloat("use_duration", 0.5F).putFloat("movement_modifier", 0.5F).build());
        this.server.items = itemsWith(wand);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        assertNotEquals(List.of(), this.walkRestartingUses(session, player, ItemData.builder().definition(wand).count(1).build(), Integer.MAX_VALUE));
        this.assertNothingFailed();
    }

    // As above, but the client walks unslowed only in the first 3 ticks of each restarted use, as the restart changes nothing on either side, which Boar catches too.
    @Test
    void catchesAWalkUnslowedInTheFirstTicksOfEachRestartedUse() throws Exception {
        SimpleItemDefinition wand = withUseModifiers("cubecraft:wand", 5001, NbtMap.builder().putFloat("use_duration", 0.5F).putFloat("movement_modifier", 0.5F).build());
        this.server.items = itemsWith(wand);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        assertNotEquals(List.of(), this.walkRestartingUses(session, player, ItemData.builder().definition(wand).count(1).build(), 3));
        this.assertNothingFailed();
    }

    // The server's "using" metadata starts the use of the held item on a client that has none, with no click (ItemInUseComponentRemoveSystem::_tickStartOrStopUsingItemSystem).
    // After the use of an item the server added ended, Boar starts the next one from the client's answer to that metadata. The client starts it before its slowdown systems run, so Boar is sure of its slowdown at once.
    @Test
    void startsTheUseOfACustomItemThatTheServersMetadataStarts() throws Exception {
        SimpleItemDefinition wand = withUseModifiers("cubecraft:wand", 5001, NbtMap.builder().putFloat("use_duration", 1.6F).putFloat("movement_modifier", 0.5F).build());
        this.server.items = itemsWith(wand);
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.startUsing(session, player, 0, ItemData.builder().definition(wand).count(1).build());
        this.inputs(session, 1, 33);
        assertFalse(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));

        this.serverSaysUsing();
        this.inputs(session, 34, 1);
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        assertEquals("cubecraft:wand", onLoop(session, () -> player.getItemInUse().getStack().getDefinition().getIdentifier()));
        assertEquals(0.5F, onLoop(session, () -> player.getItemInUse().getSlowdownFactor()));
        assertTrue(onLoop(session, () -> player.getItemInUse().isSlowdownCertain()));
        this.inputs(session, 35, 3);
        assertTrue(onLoop(session, () -> player.getItemInUse().isSlowdownCertain()));
        assertEquals(29, onLoop(session, () -> player.getItemInUse().getDuration()));
        this.assertNothingFailed();
    }

    // The server ends the use its metadata started, with metadata it sends before the client answered the start. The client applies both in order, so Boar ends the use too,
    // though the stop was sent before Boar started the use.
    @Test
    void endsAUseTheServersMetadataStartedWhenTheServerEndsIt() throws Exception {
        SimpleItemDefinition wand = withUseModifiers("cubecraft:wand", 5001, NbtMap.builder().putFloat("use_duration", 1.6F).putFloat("movement_modifier", 0.5F).build());
        this.server.items = itemsWith(wand);
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.startUsing(session, player, 0, ItemData.builder().definition(wand).count(1).build());
        this.inputs(session, 1, 33);
        assertFalse(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));

        SetEntityDataPacket using = new SetEntityDataPacket();
        using.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        using.getMetadata().setFlag(EntityFlag.USING_ITEM, true);
        this.server.send(using);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> start = this.latencyAfter(SetEntityDataPacket.class);
        SetEntityDataPacket stop = new SetEntityDataPacket();
        stop.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        stop.getMetadata().setFlag(EntityFlag.USING_ITEM, false);
        this.server.send(stop);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> end = this.latencyAfter(SetEntityDataPacket.class);

        for (NetworkStackLatencyPacket latency : start) {
            this.answer(latency);
        }
        this.inputs(session, 34, 1);
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        for (NetworkStackLatencyPacket latency : end) {
            this.answer(latency);
        }
        this.inputs(session, 35, 6);
        assertFalse(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        assertFalse(onLoop(session, () -> player.getItemInUse().isSlowdownCertain()));
        assertSame(ItemData.AIR, onLoop(session, () -> player.getItemInUse().getStack()));
        this.assertNothingFailed();
    }

    // The client keeps vanilla behaviour for an item of a vanilla name, also one the server marks data-driven without minecraft:food, so its golden apple is still eaten.
    @Test
    void usesADataDrivenItemOfAVanillaNameAsTheVanillaItem() throws Exception {
        SimpleItemDefinition apple = dataDriven("minecraft:golden_apple", 258, NbtMap.EMPTY);
        this.server.items = itemsWith(apple);
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.startUsing(session, player, 2, ItemData.builder().definition(apple).count(5).build());
        assertEquals(32, onLoop(session, () -> player.getItemInUse().getDuration()));
        this.assertNothingFailed();
    }

    // The client's schema reader takes movement_modifier only from a float tag, so an int leaves the item's slowdown at 1. A float past the schema's 0 to 1 is kept, as the client does not clamp it.
    @Test
    void readsTheSlowdownOfACustomItemOnlyFromAFloat() throws Exception {
        Map<SimpleItemDefinition, Float> factors = new LinkedHashMap<>();
        factors.put(withUseModifiers("cubecraft:int_zero", 5001, NbtMap.builder().putFloat("use_duration", 1.6F).putInt("movement_modifier", 0).build()), 1.0F);
        factors.put(withUseModifiers("cubecraft:int_one", 5002, NbtMap.builder().putFloat("use_duration", 1.6F).putInt("movement_modifier", 1).build()), 1.0F);
        factors.put(withUseModifiers("cubecraft:double", 5003, NbtMap.builder().putFloat("use_duration", 1.6F).putDouble("movement_modifier", 0.2).build()), 1.0F);
        factors.put(withUseModifiers("cubecraft:float_two", 5004, NbtMap.builder().putFloat("use_duration", 1.6F).putFloat("movement_modifier", 2.0F).build()), 2.0F);
        factors.put(withUseModifiers("cubecraft:float_half", 5005, NbtMap.builder().putFloat("use_duration", 1.6F).putFloat("movement_modifier", 0.5F).build()), 0.5F);
        this.server.items = itemsWith(factors.keySet().toArray(ItemDefinition[]::new));
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Map<String, Float> read = new LinkedHashMap<>();
        Map<String, Float> expected = new LinkedHashMap<>();
        for (Map.Entry<SimpleItemDefinition, Float> entry : factors.entrySet()) {
            ItemData item = ItemData.builder().definition(entry.getKey()).count(1).build();
            this.startUsing(session, player, 1, item);
            read.put(entry.getKey().getIdentifier(), onLoop(session, () -> player.getItemInUse().getSlowdownFactor()));
            expected.put(entry.getKey().getIdentifier(), entry.getValue());
            InventoryTransactionPacket release = new InventoryTransactionPacket();
            release.setTransactionType(InventoryTransactionType.ITEM_RELEASE);
            release.setActionType(0);
            release.setHotbarSlot(1);
            release.setItemInHand(item);
            release.setHeadPosition(this.startGame.getPlayerPosition());
            this.client.session.get().sendPacket(release);
            awaitOnLoop(session, () -> !player.actorDataFlag.has(EntityFlag.USING_ITEM));
        }
        assertEquals(expected, read);
        this.assertNothingFailed();
    }

    // A movement_modifier that is not a finite number would make Boar's position NaN and hold every later input, so Boar takes 1 and the player walks on.
    @Test
    void takesASlowdownThatIsNotAFiniteNumberAsNone() throws Exception {
        SimpleItemDefinition nan = withUseModifiers("cubecraft:nan_wand", 5001, NbtMap.builder().putFloat("use_duration", 1.6F).putFloat("movement_modifier", Float.NaN).build());
        SimpleItemDefinition infinite = withUseModifiers("cubecraft:infinite_wand", 5002, NbtMap.builder().putFloat("use_duration", 1.6F).putFloat("movement_modifier", Float.POSITIVE_INFINITY).build());
        this.server.items = itemsWith(nan, infinite);
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        int tick = 1;
        for (SimpleItemDefinition wand : List.of(nan, infinite)) {
            ItemData item = ItemData.builder().definition(wand).count(1).build();
            this.startUsing(session, player, 1, item);
            assertEquals(1.0F, onLoop(session, () -> player.getItemInUse().getSlowdownFactor()), wand.getIdentifier());
            this.serverSaysUsing();
            this.inputs(session, tick, 5);
            tick += 5;
            assertTrue(Float.isFinite(onLoop(session, () -> player.stateVector.position.x)), wand.getIdentifier());
            InventoryTransactionPacket release = new InventoryTransactionPacket();
            release.setTransactionType(InventoryTransactionType.ITEM_RELEASE);
            release.setActionType(0);
            release.setHotbarSlot(1);
            release.setItemInHand(item);
            release.setHeadPosition(this.startGame.getPlayerPosition());
            this.client.session.get().sendPacket(release);
            awaitOnLoop(session, () -> !player.actorDataFlag.has(EntityFlag.USING_ITEM));
        }
        this.assertNothingFailed();
    }

    // The client starts the use of an item the server added only from the OnUse of minecraft:use_modifiers, minecraft:food, minecraft:throwable or minecraft:shooter.
    // A use_duration in item_properties, or a minecraft:use_duration, starts none.
    @Test
    void startsTheUseOfACustomItemOnlyFromAComponentThatUsesIt() throws Exception {
        NbtMap tenTicks = NbtMap.builder().putInt("use_duration", 10).build();
        Map<SimpleItemDefinition, Boolean> uses = new LinkedHashMap<>();
        uses.put(dataDriven("cubecraft:properties", 5001, NbtMap.builder().putCompound("item_properties", tenTicks).build()), false);
        uses.put(dataDriven("cubecraft:use_duration", 5002, NbtMap.builder().putCompound("minecraft:use_duration", NbtMap.builder().putFloat("value", 1).build()).build()), false);
        uses.put(dataDriven("cubecraft:food", 5003, NbtMap.builder().putCompound("item_properties", tenTicks).putCompound("minecraft:food", NbtMap.builder().putByte("can_always_eat", (byte) 1).build()).build()), true);
        uses.put(dataDriven("cubecraft:throwable", 5004, NbtMap.builder().putCompound("minecraft:throwable", NbtMap.builder().putFloat("max_draw_duration", 1).build()).build()), true);
        uses.put(dataDriven("cubecraft:shooter", 5005, NbtMap.builder().putCompound("minecraft:shooter", NbtMap.builder().putFloat("max_draw_duration", 1).build()).build()), true);
        uses.put(withUseModifiers("cubecraft:instant", 5006, NbtMap.builder().putFloat("use_duration", 0).build()), true);
        this.server.items = itemsWith(uses.keySet().toArray(ItemDefinition[]::new));
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Map<String, Boolean> started = new LinkedHashMap<>();
        Map<String, Boolean> expected = new LinkedHashMap<>();
        int tick = 1;
        for (Map.Entry<SimpleItemDefinition, Boolean> entry : uses.entrySet()) {
            ItemData item = ItemData.builder().definition(entry.getKey()).count(1).build();
            this.giveAndAcknowledge(session, player, 1, item);
            this.client.session.get().sendPacket(hold(1));
            awaitOnLoop(session, () -> player.compensatedInventory.heldItemSlot == 1 && entry.getKey().getIdentifier().equals(player.compensatedInventory.inventoryContainer.getHeldItemCache().getData().getDefinition().getIdentifier()));
            this.client.session.get().sendPacket(this.clickAir(1, item));
            this.inputs(session, tick++, 1);
            started.put(entry.getKey().getIdentifier(), onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
            expected.put(entry.getKey().getIdentifier(), entry.getValue());
            InventoryTransactionPacket release = new InventoryTransactionPacket();
            release.setTransactionType(InventoryTransactionType.ITEM_RELEASE);
            release.setActionType(0);
            release.setHotbarSlot(1);
            release.setItemInHand(item);
            release.setHeadPosition(this.startGame.getPlayerPosition());
            this.client.session.get().sendPacket(release);
            awaitOnLoop(session, () -> !player.actorDataFlag.has(EntityFlag.USING_ITEM));
        }
        assertEquals(expected, started);
        this.assertNothingFailed();
    }

    // minecraft:use_modifiers sets the ticks after item_properties, so it wins. Boar keeps a use without an end for ticks it cannot read and for none above 0, as for an item it does not know.
    @Test
    void takesTheTimeOfACustomItemFromItsComponents() throws Exception {
        NbtMap tenTicks = NbtMap.builder().putInt("use_duration", 10).build();
        Map<SimpleItemDefinition, Integer> ticks = new LinkedHashMap<>();
        ticks.put(dataDriven("cubecraft:properties", 5003, NbtMap.builder().putCompound("item_properties", tenTicks).putCompound("minecraft:food", NbtMap.builder().putByte("can_always_eat", (byte) 1).build()).build()), 10);
        ticks.put(dataDriven("cubecraft:both", 5004, NbtMap.builder().putCompound("item_properties", tenTicks).putCompound("minecraft:use_modifiers", NbtMap.builder().putFloat("use_duration", 0.25F).build()).build()), 5);
        ticks.put(withUseModifiers("cubecraft:instant", 5005, NbtMap.builder().putFloat("use_duration", 0).build()), Integer.MAX_VALUE);
        ticks.put(withUseModifiers("cubecraft:negative", 5006, NbtMap.builder().putFloat("use_duration", -1).build()), Integer.MAX_VALUE);
        ticks.put(withUseModifiers("cubecraft:nan", 5007, NbtMap.builder().putFloat("use_duration", Float.NaN).build()), Integer.MAX_VALUE);
        // The client's schema reader takes a float only from a float tag, and Boar has not followed what it does with a double, so the use's time stays unknown.
        ticks.put(dataDriven("cubecraft:double", 5008, NbtMap.builder().putCompound("item_properties", tenTicks).putCompound("minecraft:use_modifiers", NbtMap.builder().putDouble("use_duration", 1.6).build()).build()), Integer.MAX_VALUE);
        // Past an int, the client's conversion and Java's cast both give the largest int.
        ticks.put(withUseModifiers("cubecraft:huge", 5009, NbtMap.builder().putFloat("use_duration", 1e30F).build()), Integer.MAX_VALUE);
        // An item_properties that is not a compound is no component.
        ticks.put(dataDriven("cubecraft:wrong_type", 5010, NbtMap.builder().putInt("item_properties", 10).putCompound("minecraft:use_modifiers", NbtMap.builder().putString("use_duration", "1").build()).build()), Integer.MAX_VALUE);
        this.server.items = itemsWith(ticks.keySet().toArray(ItemDefinition[]::new));
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Map<String, Integer> read = new LinkedHashMap<>();
        Map<String, Integer> expected = new LinkedHashMap<>();
        for (Map.Entry<SimpleItemDefinition, Integer> entry : ticks.entrySet()) {
            ItemData item = ItemData.builder().definition(entry.getKey()).count(1).build();
            this.startUsing(session, player, 1, item);
            read.put(entry.getKey().getIdentifier(), onLoop(session, () -> player.getItemInUse().getDuration()));
            expected.put(entry.getKey().getIdentifier(), entry.getValue());
            InventoryTransactionPacket release = new InventoryTransactionPacket();
            release.setTransactionType(InventoryTransactionType.ITEM_RELEASE);
            release.setActionType(0);
            release.setHotbarSlot(1);
            release.setItemInHand(item);
            release.setHeadPosition(this.startGame.getPlayerPosition());
            this.client.session.get().sendPacket(release);
            awaitOnLoop(session, () -> !player.actorDataFlag.has(EntityFlag.USING_ITEM));
        }
        assertEquals(expected, read);
        this.assertNothingFailed();
    }

    // Boar knows no time for a bow or a shield, so their use lasts until the client lets go.
    @Test
    void usesABowAndAShieldUntilTheClientLetsGo() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        int tick = 1;
        for (ItemData item : List.of(ItemData.builder().definition(BOW).count(1).build(), ItemData.builder().definition(SHIELD).count(1).build())) {
            this.startUsing(session, player, 1, item);
            this.inputs(session, tick, 40);
            tick += 40;
            assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)), item.toString());
            assertEquals(item.getDefinition().getIdentifier(), onLoop(session, () -> player.getItemInUse().getStack().getDefinition().getIdentifier()));

            InventoryTransactionPacket release = new InventoryTransactionPacket();
            release.setTransactionType(InventoryTransactionType.ITEM_RELEASE);
            release.setActionType(0);
            release.setHotbarSlot(1);
            release.setItemInHand(item);
            release.setHeadPosition(this.startGame.getPlayerPosition());
            this.client.session.get().sendPacket(release);
            awaitOnLoop(session, () -> !player.actorDataFlag.has(EntityFlag.USING_ITEM));
            assertSame(ItemData.AIR, onLoop(session, () -> player.getItemInUse().getStack()));
        }
        this.assertNothingFailed();
    }

    // The player draws a bow in slot 1 and has stone in slot 2. The server refuses a release from another slot than the selected one or with another item, and keeps the use
    // (ItemReleaseInventoryTransaction::handle), and it does not select the slot of an attack (ItemUseOnActorInventoryTransaction::handle). So a release from slot 2, a release from slot 1
    // with the stone, and an attack from slot 2 each leave Boar's slot and the use as they were, also after the next tick.
    @Test
    void keepsTheUseAndTheSlotForAReleaseOrAnAttackFromAnotherSlotOrWithAnotherItem() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        ItemData bow = ItemData.builder().definition(BOW).count(1).build();
        this.startUsing(session, player, 1, bow);
        this.serverSets(session, player, 2, stones(), held -> !held.isNull() && held.getCount() == 64);
        int tick = 1;
        for (InventoryTransactionPacket packet : List.of(this.release(2, stones()), this.release(1, stones()), this.attackFrom(2, stones()))) {
            this.client.session.get().sendPacket(packet);
            this.inputs(session, tick++, 1);
            assertEquals(List.of(1, true), onLoop(session, () -> List.of(player.compensatedInventory.heldItemSlot, player.actorDataFlag.has(EntityFlag.USING_ITEM))), packet.toString());
        }

        this.client.session.get().sendPacket(this.release(1, bow));
        awaitOnLoop(session, () -> !player.actorDataFlag.has(EntityFlag.USING_ITEM));
        this.assertNothingFailed();
    }

    // With no rain and out of water, the player clicks the air with a trident of Riptide III. The client starts no use of it there (TridentItem::use), so Boar starts none.
    @Test
    void startsNoUseOfARiptideTridentOnDryLand() throws Exception {
        this.server.items = itemsWith(TRIDENT);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        assertFalse(this.usesAfterAClickOnTheAir(session, player, enchanted(item(TRIDENT, 1, 0), RIPTIDE, 3)));
        this.assertNothingFailed();
    }

    // The server starts the rain, which the client acknowledges. The trident of Riptide III is used in the rain, and one at its maximum damage of 250 is not (TridentItem::use).
    @Test
    void usesARiptideTridentInTheRainOnlyBeforeItBreaks() throws Exception {
        this.server.items = itemsWith(TRIDENT);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.weather(LevelEvent.START_RAINING, 65535);
        ItemData trident = enchanted(item(TRIDENT, 1, 0), RIPTIDE, 3);
        ItemData broken = trident.toBuilder().tag(trident.getTag().toBuilder().putInt("Damage", 250).build()).build();
        assertEquals(List.of(false, true), List.of(this.usesAfterAClickOnTheAir(session, player, broken), this.usesAfterAClickOnTheAir(session, player, trident)));
        this.assertNothingFailed();
    }

    // The player starts to use a trident of Riptide III in the rain, and the rain stops. The client's rain level falls by 0.01 a tick (Weather::tick), under 0.2 after 80 ticks, and the
    // client spins only in water or rain (TridentItem::releaseUsing), so Boar arms no spin for a release 90 ticks later.
    @Test
    void armsNoRiptideSpinAfterTheRainStops() throws Exception {
        assertFalse(this.armsASpinAfterRain(true));
    }

    @Test
    void armsARiptideSpinInTheRain() throws Exception {
        assertTrue(this.armsASpinAfterRain(false));
    }

    // On a stone floor in the rain, the player uses a trident of Riptide III, and the rain stops if it says so. The player stands 90 ticks and releases the trident. Returns
    // whether Boar armed the spin.
    private boolean armsASpinAfterRain(boolean stops) throws Exception {
        this.server.items = itemsWith(TRIDENT);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        this.weather(LevelEvent.START_RAINING, 65535);
        ItemData trident = enchanted(item(TRIDENT, 1, 0), RIPTIDE, 3);
        this.startUsing(session, player, 0, trident);
        if (stops) {
            this.weather(LevelEvent.STOP_RAINING, 0);
        }
        this.inputs(session, eyes(feet), 6, 90);
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        this.client.session.get().sendPacket(this.release(0, trident));
        awaitOnLoop(session, () -> !player.actorDataFlag.has(EntityFlag.USING_ITEM));
        boolean armed = onLoop(session, () -> player.dirtyRiptide);
        this.assertNothingFailed();
        return armed;
    }

    // A player of box height 3.6 stands in the rain under a stone 4 blocks over its feet. The client tests for a roof from its eyes plus its box height (Weather::isPrecipitatingAt), 5.22 blocks
    // over the feet, so the stone is no roof and the use of a trident of Riptide III starts.
    @Test
    void usesARiptideTridentUnderABlockBelowTheTopOfATallPlayer() throws Exception {
        this.server.items = itemsWith(TRIDENT);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standUnderARoof(session, player);
        SetEntityDataPacket tall = new SetEntityDataPacket();
        tall.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        tall.getMetadata().put(EntityDataTypes.HEIGHT, 3.6F);
        this.server.send(tall);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityDataPacket.class);
        awaitOnLoop(session, () -> player.dimensions.height() == 3.6F);
        this.weather(LevelEvent.START_RAINING, 65535);
        assertTrue(this.usesAfterAClickOnTheAir(session, player, enchanted(item(TRIDENT, 1, 0), RIPTIDE, 3)));
        this.assertNothingFailed();
    }

    // The client's box is the synched width and height times SCALE, which it keeps apart (UpdateBoundingBox::baseSetSize). The width 1.2, the height 3.6 and SCALE 2 in one packet give
    // 2.4 by 7.2, SCALE 0.5 alone then gives 0.6 by 1.8, and the width 0.6 alone then gives 0.3 by 1.8, from the height 3.6.
    @Test
    void sizesThePlayersBoxFromTheSynchedSizeAndScaleApart() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        SetEntityDataPacket big = new SetEntityDataPacket();
        big.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        big.getMetadata().put(EntityDataTypes.WIDTH, 1.2F);
        big.getMetadata().put(EntityDataTypes.HEIGHT, 3.6F);
        big.getMetadata().put(EntityDataTypes.SCALE, 2.0F);
        SetEntityDataPacket half = new SetEntityDataPacket();
        half.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        half.getMetadata().put(EntityDataTypes.SCALE, 0.5F);
        SetEntityDataPacket narrow = new SetEntityDataPacket();
        narrow.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        narrow.getMetadata().put(EntityDataTypes.WIDTH, 0.6F);
        List<String> sizes = new ArrayList<>();
        for (SetEntityDataPacket packet : List.of(big, half, narrow)) {
            this.server.send(packet);
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityDataPacket.class);
            this.inputs(session, sizes.size() + 1, 1);
            sizes.add(onLoop(session, () -> String.format(Locale.ROOT, "%.2f x %.2f", player.dimensions.width(), player.dimensions.height())));
        }
        assertEquals(List.of("2.40 x 7.20", "0.60 x 1.80", "0.30 x 1.80"), sizes);
        this.assertNothingFailed();
    }

    // The player rides a boat, and after one input the server sends SCALE 0.5. The client sizes its box also in a vehicle, so Boar's box is 0.3 by 0.9 in the boat, with its feet
    // the player's Y offset under the seat, which is the boat's position with no seat offset.
    @Test
    void sizesThePlayersBoxAtAChangeOfScaleInAVehicle() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        this.server.send(boat);
        SetEntityLinkPacket ride = new SetEntityLinkPacket();
        ride.setEntityLink(new EntityLinkData(BOAT_UNIQUE_ID, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.RIDER, false, false));
        this.server.send(ride);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(session, () -> player.getVehicleData() != null);
        this.inputs(session, 1, 1);
        SetEntityDataPacket half = new SetEntityDataPacket();
        half.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        half.getMetadata().put(EntityDataTypes.SCALE, 0.5F);
        this.server.send(half);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityDataPacket.class);
        awaitOnLoop(session, () -> player.dimensions.height() < 1);
        assertEquals("0.30 x 0.90", onLoop(session, () -> String.format(Locale.ROOT, "%.2f x %.2f", player.dimensions.width(), player.dimensions.height())));
        float boatOffset = onLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID).getYOffset());
        Vec3 seat = new Vec3(boat.getPosition().getX(), (boat.getPosition().getY() - boatOffset) + boatOffset, boat.getPosition().getZ());
        assertEquals(onLoop(session, () -> riderBox(player, seat)), onLoop(session, () -> player.aabbShape.boundingBox.toString()));
        this.assertNothingFailed();
    }

    // The server moves the pig the player rides, which faces yaw 90 with the player's seat to its side and back. After one input the client seats the rider at the pig it shows,
    // the seat turned by the pig's yaw, and builds the rider's box with its feet the player's Y offset under the seat.
    @Test
    void seatsTheRidersBoxOnAPigTheServerMoves() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f seatOffset = Vector3f.from(0.3F, 1.1F, -0.2F);
        Vector3f pigAt = Vector3f.from(feet.getX() + 2.5F, feet.getY(), feet.getZ() + 0.5F);
        this.rideAPig(session, player, pigAt, 90, seatOffset);
        Vec3 seat = MathUtil.seatPosition(new Vec3(pigAt), 90, seatOffset);
        PlayerAuthInputPacket input = authInput();
        input.setRotation(Vector3f.from(0, 90, 90));
        input.setPosition(seat.toVector3f());
        input.setTick(6);
        this.toServer(input, new ArrayList<>());
        String state = onLoop(session, () -> "position=" + player.stateVector.position + " trace=" + player.getMovementTrace().dump(""));
        assertEquals(onLoop(session, () -> riderBox(player, seat)), onLoop(session, () -> player.aabbShape.boundingBox.toString()), state);
        this.assertNothingFailed();
    }

    // The player drives a boat that falls from a block over the floor and faces yaw 30, with the seat 0.2 to its side. The client seats the rider at the boat it shows at the
    // start of each tick, the seat turned by the boat's yaw, so after the second input the rider's box stands under the seat of the boat where the first input left it.
    @Test
    void seatsTheRidersBoxOnTheBoatAtTheStartOfTheTick() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f seatOffset = Vector3f.from(0.2F, 0.6F, 0);
        this.sendSeatOffset(seatOffset);
        Vector3f boatAt = Vector3f.from(feet.getX() + 0.5F, feet.getY() + 1.375F, feet.getZ() + 0.5F);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(boatAt);
        boat.setRotation(Vector2f.from(0, 30));
        this.server.send(boat);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && seatOffset.equals(player.seatOffset));
        List<BedrockPacket> toClient = new ArrayList<>();
        this.toServer(boatInput(boatAt, 6), toClient);
        Vec3 start = onLoop(session, () -> player.judged().position().clone());
        float startYaw = onLoop(session, () -> player.getVehicleData().actorRotation.yaw);
        this.toServer(boatInput(boatAt, 7), toClient);
        assertNotEquals(start.y, onLoop(session, () -> player.judged().position().y));
        Vec3 seat = MathUtil.seatPosition(start.up(VehicleType.BOAT_OFFSET), startYaw, seatOffset);
        String state = onLoop(session, () -> "startYaw=" + startYaw + " trace=" + player.getMovementTrace().dump(""));
        assertEquals(onLoop(session, () -> riderBox(player, seat)), onLoop(session, () -> player.aabbShape.boundingBox.toString()), state);
        this.assertNothingFailed();
    }

    // A stone placed into the rider's box on a pig is refused: Boar writes no block and sends the client the spot. The player stood elsewhere before the ride.
    @Test
    void refusesAStonePlacedIntoTheRidersBox() throws Exception {
        assertEquals(List.of("minecraft:air", true), this.placeBesideAPigRider(Vector3f.from(0.5F, 1, 3.5F), Vector3f.from(0, 2.62F, -1)));
    }

    // The same spot outside the rider's box takes the stone, though the player stood on it before the ride.
    @Test
    void placesAStoneOutsideTheRidersBox() throws Exception {
        assertEquals(List.of("minecraft:stone", false), this.placeBesideAPigRider(Vector3f.from(0.5F, 2, 0.5F), Vector3f.from(0, 2.62F, 0)));
    }

    // The player drives a boat with the seat a block over the boat, and starts a break of dirt 11.6 blocks over the seat, 12.6 over the boat. The client measures from the
    // player's eyes, which are at the seat, so the start is in reach and Boar passes it.
    @Test
    void passesABreakInReachOfTheSeatOfABoatThePlayerDrives() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        List<BedrockPacket> toClient = new ArrayList<>();
        Vector3f boatAt = this.driveABoat(session, player, toClient);
        Vector3i dirt = Vector3i.from(boatAt.getFloorX(), 14, boatAt.getFloorZ());
        this.putBlock(session, player, dirt, this.table().firstIndex("minecraft:dirt"));
        PlayerAuthInputPacket input = boatInput(boatAt, 9);
        input.getInputData().add(PlayerAuthInputData.PERFORM_BLOCK_ACTIONS);
        PlayerBlockActionData start = new PlayerBlockActionData();
        start.setAction(PlayerActionType.START_BREAK);
        start.setBlockPosition(dirt);
        start.setFace(0);
        input.getPlayerActions().add(start);
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> sent.add(this.toServer(input, toClient)));
        assertEquals(List.of(), flags);
        assertEquals(List.of(PlayerActionType.START_BREAK), sent.getFirst().getPlayerActions().stream().map(PlayerBlockActionData::getAction).toList());
        this.assertNothingFailed();
    }

    // As above, a click on stone 11.6 blocks over the seat. Boar measures from the seat and passes the click.
    @Test
    void passesAClickInReachOfTheSeatOfABoatThePlayerDrives() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        List<BedrockPacket> toClient = new ArrayList<>();
        Vector3f boatAt = this.driveABoat(session, player, toClient);
        Vector3i stone = Vector3i.from(boatAt.getFloorX(), 14, boatAt.getFloorZ());
        this.putBlock(session, player, stone, this.stoneRuntimeId);
        List<BedrockPacket> toServer = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(this.place(stone, boatAt, ItemData.AIR));
            this.client.session.get().sendPacket(boatInput(boatAt, 9));
            for (BedrockPacket packet; !((packet = this.server.await()) instanceof PlayerAuthInputPacket sent && sent.getTick() == 9); ) {
                toServer.add(packet);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(toServer.stream().anyMatch(packet -> packet instanceof InventoryTransactionPacket click && click.getTransactionType() == InventoryTransactionType.ITEM_USE), toServer.toString());
        this.assertNothingFailed();
    }

    // The player rides a pig the server moves, with the seat 1.2 over the pig, and hits a cow on the floor whose box is 2.8 blocks east of the seat, as high as the seat.
    // The client measures from the player's eyes, which are at the seat, so Reach passes the hit. From 1.62 over the seat the cow would be 3.1 blocks away.
    @Test
    void passesAHitFromTheSeatOfAPigThePlayerRides() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f pigAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        Vector3f seat = pigAt.add(0, 1.2F, 0);
        this.rideAPig(session, player, pigAt, 0, Vector3f.from(0, 1.2F, 0));
        AddEntityPacket cow = this.addEntity(COW_RUNTIME_ID, COW_UNIQUE_ID, "minecraft:cow");
        // The cow's box is 0.9 wide, and Reach grows it by 0.1.
        cow.setPosition(Vector3f.from(seat.getX() + 2.8F + 0.55F, feet.getY(), seat.getZ()));
        this.server.send(cow);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(COW_RUNTIME_ID) != null);
        List<BedrockPacket> toClient = new ArrayList<>();
        for (long tick = 6; tick < 9; tick++) {
            this.toServer(lookingEast(seat, tick), toClient);
        }
        InventoryTransactionPacket attack = new InventoryTransactionPacket();
        attack.setTransactionType(InventoryTransactionType.ITEM_USE_ON_ENTITY);
        attack.setActionType(1);
        attack.setRuntimeEntityId(COW_RUNTIME_ID);
        attack.setItemInHand(ItemData.AIR);
        attack.setPlayerPosition(seat);
        attack.setClickPosition(Vector3f.ZERO);
        List<BedrockPacket> toServer = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(attack);
            this.client.session.get().sendPacket(lookingEast(seat, 9));
            for (BedrockPacket packet; !((packet = this.server.await()) instanceof PlayerAuthInputPacket sent && sent.getTick() == 9); ) {
                toServer.add(packet);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(toServer.stream().anyMatch(packet -> packet instanceof InventoryTransactionPacket hit && hit.getTransactionType() == InventoryTransactionType.ITEM_USE_ON_ENTITY), toServer.toString());
        this.assertNothingFailed();
    }

    // The player rides a pig the server moves west, away from a cow whose box is 2.85 blocks east of the seat. On the input where the seat moves, the client's eyes go from
    // the old seat to the new one, from where the cow is out of reach, so Reach passes the hit only from the seat of the input before.
    @Test
    void passesAHitInReachOfTheSeatBeforeThePigMoved() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f pigAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        this.rideAPig(session, player, pigAt, 0, Vector3f.from(0, 1.2F, 0));
        List<BedrockPacket> toClient = new ArrayList<>();
        long tick = 6;
        for (; tick < 10; tick++) {
            this.toServer(lookingEast(pigAt.add(0, 1.2F, 0), tick), toClient);
        }
        Vec3 before = onLoop(session, () -> player.getVehicleData().riderSeat.clone());
        AddEntityPacket cow = this.addEntity(COW_RUNTIME_ID, COW_UNIQUE_ID, "minecraft:cow");
        // The cow's box is 0.9 wide, and Reach grows it by 0.1.
        cow.setPosition(Vector3f.from(before.x + 2.85F + 0.55F, feet.getY(), before.z));
        this.server.send(cow);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(COW_RUNTIME_ID) != null);
        float x = pigAt.getX() - 1.5F;
        MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
        move.setRuntimeEntityId(PIG_RUNTIME_ID);
        move.setPosition(Vector3f.from(x, pigAt.getY(), pigAt.getZ()));
        move.setRotation(Vector3f.from(0, 0, 0));
        move.setOnGround(true);
        this.server.send(move);
        this.server.send(new Flush());
        this.answerUntil(session, () -> Math.abs(player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getServerPosition().x - x) < 1e-3);
        Vec3 after = before;
        for (; tick < 20 && after.x == before.x; tick++) {
            this.toServer(lookingEast(before.toVector3f(), tick), toClient);
            after = onLoop(session, () -> player.getVehicleData().riderSeat.clone());
        }
        assertTrue(before.x + 2.85F - after.x > 3.1F, "the seat moved " + (before.x - after.x));
        Vector3f seat = after.toVector3f();
        InventoryTransactionPacket attack = new InventoryTransactionPacket();
        attack.setTransactionType(InventoryTransactionType.ITEM_USE_ON_ENTITY);
        attack.setActionType(1);
        attack.setRuntimeEntityId(COW_RUNTIME_ID);
        attack.setItemInHand(ItemData.AIR);
        attack.setPlayerPosition(seat);
        attack.setClickPosition(Vector3f.ZERO);
        long last = tick;
        List<BedrockPacket> toServer = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(attack);
            this.client.session.get().sendPacket(lookingEast(seat, last));
            for (BedrockPacket packet; !((packet = this.server.await()) instanceof PlayerAuthInputPacket sent && sent.getTick() == last); ) {
                toServer.add(packet);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(toServer.stream().anyMatch(packet -> packet instanceof InventoryTransactionPacket hit && hit.getTransactionType() == InventoryTransactionType.ITEM_USE_ON_ENTITY), toServer.toString());
        this.assertNothingFailed();
    }

    // The rider's previous feet are under the seat it had when the last input began, also when it is seated again after that input. Here the test seats the rider of a pig once more
    // after each of two inputs.
    @Test
    void keepsTheLastSeatOfTheInputBeforeAsTheRidersPreviousSeat() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f pigAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        this.rideAPig(session, player, pigAt, 0, Vector3f.from(0, 1.2F, 0));
        Vec3 first = new Vec3(pigAt).add(3, 0, 0), second = new Vec3(pigAt).add(0, 0, 3);
        this.toServer(lookingEast(pigAt.add(0, 1.2F, 0), 6), new ArrayList<>());
        onLoop(session, () -> {
            PositionPassenger.seat(player, first, 0);
            return null;
        });
        this.toServer(lookingEast(pigAt.add(0, 1.2F, 0), 7), new ArrayList<>());
        onLoop(session, () -> {
            PositionPassenger.seat(player, second, 0);
            return null;
        });
        float offset = onLoop(session, player::getPlayerYOffset);
        assertEquals(first.add(0, 1.2F, 0).down(offset).toString(), onLoop(session, () -> PositionPassenger.prevFeet(player).toString()));
        assertEquals(second.add(0, 1.2F, 0).down(offset).toString(), onLoop(session, () -> PositionPassenger.feet(player).toString()));
        this.assertNothingFailed();
    }

    // The server moves the pig the player rides. Boar keeps the rider as the client does, in the form it has on foot: its feet the player's Y offset under the seat and its
    // native Y at the seat, and forwards the seat the client sent.
    @Test
    void holdsAPigRiderWithItsFeetUnderTheSeat() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f pigAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        Vector3f seat = pigAt.add(0, 1.2F, 0);
        this.rideAPig(session, player, pigAt, 0, Vector3f.from(0, 1.2F, 0));
        PlayerAuthInputPacket sent = this.toServer(lookingEast(seat, 6), new ArrayList<>());
        assertEquals(seat, sent.getPosition());
        assertEquals(this.riderHeldAt(seat.getY(), session, player), this.riderState(session, player));
        this.assertNothingFailed();
    }

    // As above for a passenger of a boat the server moves.
    @Test
    void holdsABoatPassengerWithItsFeetUnderTheSeat() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3f boatAt = this.rideABoatBehindItsDriver(session, player);
        float seatY = this.boatSeatY(session, player, boatAt);
        Vector3f seat = Vector3f.from(boatAt.getX(), seatY, boatAt.getZ());
        PlayerAuthInputPacket sent = this.toServer(lookingEast(seat, 6), new ArrayList<>());
        assertEquals(seat, sent.getPosition());
        assertEquals(this.riderHeldAt(seatY, session, player), this.riderState(session, player));
        this.assertNothingFailed();
    }

    // A boat passenger becomes the driver. Until the client sends the boat's position (IN_CLIENT_PREDICTED_IN_VEHICLE), Boar keeps the rider under the seat and the boat where it is. Each input is forwarded as the client sent it.
    @Test
    void holdsANewBoatDriverUnderTheSeatUntilItsInputHasTheBoat() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3f boatAt = this.rideABoatBehindItsDriver(session, player);
        float seatY = this.boatSeatY(session, player, boatAt);
        Vector3f seat = Vector3f.from(boatAt.getX(), seatY, boatAt.getZ());
        for (long tick = 6; tick < 9; tick++) {
            this.toServer(lookingEast(seat, tick), new ArrayList<>());
        }
        SetEntityDataPacket control = new SetEntityDataPacket();
        control.setRuntimeEntityId(BOAT_RUNTIME_ID);
        control.getMetadata().put(EntityDataTypes.CONTROLLING_RIDER_SEAT_INDEX, (byte) 0);
        this.server.send(control);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData().driver);
        List<String> riderForm = new ArrayList<>();
        List<Vector3f> sent = new ArrayList<>();
        for (long tick = 9; tick < 11; tick++) {
            sent.add(this.toServer(lookingEast(seat, tick), new ArrayList<>()).getPosition());
            riderForm.add(this.riderState(session, player) + " rider y=" + onLoop(session, () -> player.stateVector.position.y + " " + player.nativeOriginY));
        }
        assertEquals(List.of(seat, seat), sent);
        float feetY = seatY - onLoop(session, player::getPlayerYOffset);
        String held = "boarSimulates=true y=" + (boatAt.getY() - VehicleType.BOAT_OFFSET) + " nativeOriginY=" + boatAt.getY() + " rider y=" + feetY + " " + seatY;
        assertEquals(List.of(held, held), riderForm);
        PlayerAuthInputPacket boatFormat = boatInput(boatAt, 11);
        boatFormat.setRotation(Vector3f.from(0, -90, -90));
        boatFormat.setVehicleRotation(Vector2f.ZERO);
        assertEquals(boatAt, this.toServer(boatFormat, new ArrayList<>()).getPosition());
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        assertEquals("boarSimulates=true nativeOriginY=" + boatAt.getY(), onLoop(session, () -> "boarSimulates=" + player.getVehicleData().boarSimulatesRide
                + " nativeOriginY=" + player.judged().nativeOriginY()), trace);
        this.assertNothingFailed();
    }

    // A boat passenger becomes the driver, sends three inputs that leave out the boat, asks to leave, and sends its next input from 0.001 over the floor a block north of the seat,
    // where the client puts a player who leaves on its own before the server answers. Boar ends the ride there. On a boat with the server-only dismount flag the client waits for
    // the server on the seat, and Boar keeps the ride.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void letsANewBoatDriverLeaveOnItsOwnUnlessTheServerDismountsIt(boolean serverDismounts) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3f boatAt = this.rideABoatBehindItsDriver(session, player);
        Vector3f seat = Vector3f.from(boatAt.getX(), this.boatSeatY(session, player, boatAt), boatAt.getZ());
        List<BedrockPacket> toClient = new ArrayList<>();
        for (long tick = 6; tick < 9; tick++) {
            this.toServer(lookingEast(seat, tick), toClient);
        }
        SetEntityDataPacket control = new SetEntityDataPacket();
        control.setRuntimeEntityId(BOAT_RUNTIME_ID);
        control.getMetadata().put(EntityDataTypes.CONTROLLING_RIDER_SEAT_INDEX, (byte) 0);
        control.getMetadata().setFlag(EntityFlag.DOES_SERVER_AUTH_ONLY_DISMOUNT, serverDismounts);
        this.server.send(control);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData().driver);
        for (long tick = 9; tick < 12; tick++) {
            this.toServer(lookingEast(seat, tick), toClient);
        }
        InteractPacket leave = new InteractPacket();
        leave.setAction(InteractPacket.Action.LEAVE_VEHICLE);
        leave.setRuntimeEntityId(BOAT_RUNTIME_ID);
        leave.setMousePosition(Vector3f.ZERO);
        this.client.session.get().sendPacket(leave);
        float standing = boatAt.getFloorY() + onLoop(session, player::getPlayerYOffset);
        Vector3f next = serverDismounts ? seat : Vector3f.from(boatAt.getX(), standing + 0.001F, boatAt.getZ() - 1);
        assertEquals(next, this.toServer(lookingEast(next, 12), toClient).getPosition());
        assertEquals(serverDismounts, onLoop(session, () -> player.getVehicleData() != null), onLoop(session, () -> player.getMovementTrace().dump("")));
        assertFalse(onLoop(session, () -> player.getTeleportUtil().hasPendingCorrection()));
        this.assertNothingFailed();
    }

    // The driver of a boat or a horse with the server-only dismount flag asks to leave, and then sends an input on foot from where a player who leaves on its own would be.
    // Boar keeps the ride and forwards the seat.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void keepsTheRideOfADriverThatLeavesAlthoughTheServerDismountsIt(boolean horse) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        List<BedrockPacket> toClient = new ArrayList<>();
        Vector3f at = horse ? this.driveAHorseWhereItStands(session, player) : this.driveABoat(session, player, toClient);
        long runtimeId = horse ? HORSE_RUNTIME_ID : BOAT_RUNTIME_ID;
        SetEntityDataPacket data = new SetEntityDataPacket();
        data.setRuntimeEntityId(runtimeId);
        if (horse) {
            for (EntityFlag flag : new EntityFlag[]{EntityFlag.TAMED, EntityFlag.SADDLED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP, EntityFlag.HAS_GRAVITY}) {
                data.getMetadata().setFlag(flag, true);
            }
        }
        data.getMetadata().setFlag(EntityFlag.DOES_SERVER_AUTH_ONLY_DISMOUNT, true);
        this.server.send(data);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(runtimeId).hasFlag(EntityFlag.DOES_SERVER_AUTH_ONLY_DISMOUNT));
        InteractPacket leave = new InteractPacket();
        leave.setAction(InteractPacket.Action.LEAVE_VEHICLE);
        leave.setRuntimeEntityId(runtimeId);
        leave.setMousePosition(Vector3f.ZERO);
        this.client.session.get().sendPacket(leave);
        Vector3f exit = Vector3f.from(at.getX(), at.getFloorY() + onLoop(session, player::getPlayerYOffset) + 0.001F, at.getZ() - 1);
        Vector3f seat = at.add(0, horse ? 2.4F : 1, 0);
        assertEquals(seat, this.toServer(lookingEast(exit, 10), toClient).getPosition(), onLoop(session, () -> player.getMovementTrace().dump("")));
        assertTrue(onLoop(session, () -> player.getVehicleData() != null));
        this.assertNothingFailed();
    }

    // A boat passenger becomes the driver, and the server then moves its seat. The client does not seat a rider already in the boat again at the seat change, but only in its
    // next tick, so until the next input Boar holds the rider under the seat of the last input.
    @Test
    void keepsANewBoatDriverAtItsLastSeatWhenTheSeatMovesBeforeItsNextInput() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3f boatAt = this.rideABoatBehindItsDriver(session, player);
        Vec3 seat = new Vec3(boatAt.getX(), this.boatSeatY(session, player, boatAt), boatAt.getZ());
        for (long tick = 6; tick < 9; tick++) {
            this.toServer(lookingEast(seat.toVector3f(), tick), new ArrayList<>());
        }
        SetEntityDataPacket control = new SetEntityDataPacket();
        control.setRuntimeEntityId(BOAT_RUNTIME_ID);
        control.getMetadata().put(EntityDataTypes.CONTROLLING_RIDER_SEAT_INDEX, (byte) 0);
        this.server.send(control);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData().driver);
        Vector3f front = Vector3f.from(0, 1, 0.2F);
        this.sendSeatOffset(front);
        this.server.send(new Flush());
        this.answerUntil(session, () -> front.equals(player.seatOffset));
        assertEquals(this.seatedAt(seat, session, player), this.seating(session, player));
        this.assertNothingFailed();
    }

    // A pig rider's input claims the pig's position (IN_CLIENT_PREDICTED_IN_VEHICLE) two blocks over the seat. The server moves the pig, so Boar does not trust the claim:
    // it keeps the rider under the seat and forwards the seat.
    @Test
    void keepsAPigRiderUnderTheSeatWhenItsInputClaimsThePig() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f pigAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        Vector3f seat = pigAt.add(0, 1.2F, 0);
        this.rideAPig(session, player, pigAt, 0, Vector3f.from(0, 1.2F, 0));
        PlayerAuthInputPacket input = lookingEast(seat.add(0, 2, 0), 6);
        input.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
        input.setPredictedVehicle(PIG_UNIQUE_ID);
        input.setVehicleRotation(Vector2f.ZERO);
        PlayerAuthInputPacket sent = this.toServer(input, new ArrayList<>());
        assertEquals(seat, sent.getPosition());
        assertEquals(this.riderHeldAt(seat.getY(), session, player), this.riderState(session, player));
        this.assertNothingFailed();
    }

    // The player drives a boat, and then three inputs that hold W leave out IN_CLIENT_PREDICTED_IN_VEHICLE and claim the seat a block over the boat, as the client sends its own
    // position. Boar has the player there, so it forwards the seat with no correction and no flag, and does not move the boat, which the client does not drive then. With
    // mitigations on, a claim half a block over the seat gets a correction that puts the boat back.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void judgesABoatDriversInputThatLeavesOutTheBoatAtTheSeat(boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        List<BedrockPacket> toClient = new ArrayList<>();
        Vector3f boatAt = this.driveABoat(session, player, toClient);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3f seat = boatAt.add(0, 1, 0);
        String boat = this.riderState(session, player);
        List<Vector3f> forwarded = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> {
            // Boar checks no offset in the player's first 10 inputs.
            for (long tick = 9; tick < 12; tick++) {
                forwarded.add(this.toServer(boatInput(boatAt, tick), toClient).getPosition());
            }
            String before = onLoop(session, () -> player.mover().position().toString());
            for (long tick = 12; tick < 15; tick++) {
                forwarded.add(this.toServer(holdingForward(lookingEast(seat, tick)), toClient).getPosition());
            }
            assertEquals(before, onLoop(session, () -> player.mover().position().toString()));
            for (long tick = 15; tick < 18; tick++) {
                forwarded.add(this.toServer(boatInput(boatAt, tick), toClient).getPosition());
            }
            return null;
        });
        this.client.received.drainTo(toClient);
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        assertEquals(List.of(boatAt, boatAt, boatAt, seat, seat, seat, boatAt, boatAt, boatAt), forwarded, trace);
        assertEquals(List.of(), flags, trace);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        assertEquals(boat, this.riderState(session, player), trace);
        if (!mitigationsOff) {
            assertEquals(seat, this.toServer(lookingEast(seat.add(0, 0.5F, 0), 18), toClient).getPosition());
            CorrectPlayerMovePredictionPacket correction = this.client.await(CorrectPlayerMovePredictionPacket.class);
            assertEquals("VEHICLE " + boatAt, correction.getPredictionType() + " " + correction.getPosition());
        }
        this.assertNothingFailed();
    }

    // The server adds the player's boat a second time before the player's first input on it, which ends the ride in the client. Boar has no boat to simulate, so it corrects the player, at the seat.
    @Test
    void correctsThePlayerWhoseBoatIsReplacedBeforeTheFirstInput() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f boatAt = Vector3f.from(feet.getX() + 0.5F, feet.getY() + VehicleType.BOAT_OFFSET, feet.getZ() + 0.5F);
        this.sendSeatOffset(Vector3f.from(0, 1, 0));
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(boatAt);
        this.server.send(boat);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(boat);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && !player.getVehicleData().isMountedEntity(player.compensatedWorld.getEntity(BOAT_RUNTIME_ID)));
        List<BedrockPacket> toClient = new ArrayList<>();
        // Boar first checks the offset of the player's 11th input. A 12th toServer would read its correction before the await.
        for (long tick = 6; tick < 12; tick++) {
            PlayerAuthInputPacket off = authInput();
            off.setPosition(eyes(feet).add(0.5F, 0, 0));
            off.setTick(tick);
            this.toServer(off, toClient);
        }
        CorrectPlayerMovePredictionPacket correction = this.client.await(CorrectPlayerMovePredictionPacket.class);
        assertEquals("PLAYER " + boatAt.add(0, 1.001F, 0), correction.getPredictionType() + " " + correction.getPosition());
        this.assertNothingFailed();
    }

    // The server pushes the boat the player drives, and the next input leaves out IN_CLIENT_PREDICTED_IN_VEHICLE, so Boar slides the boat while it holds the player at rest on the
    // seat. Then the server gives the boat to the empty back seat and back. When the player drives again, the boat goes on with the boat's speed, not the player's.
    @Test
    void keepsTheSpeedOfABoatWhoseDriverLeftItOutBeforeTheDriverChanges() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        List<BedrockPacket> toClient = new ArrayList<>();
        Vector3f boatAt = this.driveABoat(session, player, toClient);
        SetEntityMotionPacket motion = new SetEntityMotionPacket();
        motion.setRuntimeEntityId(BOAT_RUNTIME_ID);
        motion.setMotion(Vector3f.from(0.3F, 0, 0));
        this.server.send(motion);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData().mountedEntity.getAcknowledgedMotion() != null);
        this.toServer(lookingEast(boatAt.add(0, 1, 0), 9), toClient);
        Vec3 boat = onLoop(session, () -> player.mover().position().clone());
        Vec3 speed = onLoop(session, () -> player.mover().velocity().clone());
        assertTrue(speed.x > 0.1F, speed.toString());
        for (byte seat : new byte[] {1, 0}) {
            SetEntityDataPacket control = new SetEntityDataPacket();
            control.setRuntimeEntityId(BOAT_RUNTIME_ID);
            control.getMetadata().put(EntityDataTypes.CONTROLLING_RIDER_SEAT_INDEX, seat);
            this.server.send(control);
            this.server.send(new Flush());
            this.answerUntil(session, () -> player.getVehicleData().driver == (seat == 0));
        }
        this.toServer(lookingEast(boat.toVector3f().add(0, 1, 0), 10), toClient);
        this.toServer(boatInput(boat.toVector3f().add(speed.x, 0, 0), 11), toClient);
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        assertEquals(boat.x + speed.x, onLoop(session, () -> player.mover().position().x), 1.0E-4F, trace);
        this.assertNothingFailed();
    }

    // The player drives a boat with the seat a block over it and claims a speed for the boat, and the server unlinks it. For its first input on foot, Boar takes the seat as the
    // place the player was at before, at rest, not the boat its last input claimed.
    @Test
    void takesTheSeatAsTheClaimBeforeTheFirstInputAfterADrivenRide() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3f boatAt = this.driveABoat(session, player, new ArrayList<>());
        PlayerAuthInputPacket moving = boatInput(boatAt, 9);
        moving.setDelta(Vector3f.from(0.05F, 0, 0));
        this.toServer(moving, new ArrayList<>());
        this.unlink(session, player, BOAT_UNIQUE_ID);
        Vector3f seat = boatAt.add(0, 1, 0);
        this.toServer(lookingEast(seat, 10), new ArrayList<>());
        assertEquals(new Vec3(seat).down(onLoop(session, player::getPlayerYOffset)) + " " + Vec3.ZERO, onLoop(session, () -> player.prevClaim.position() + " " + player.prevClaim.delta()));
        this.assertNothingFailed();
    }

    // The seat is the player's Y offset over a saddled horse. The first input of the ride leaves out IN_CLIENT_PREDICTED_IN_VEHICLE and claims the player's own place, 0.03 east of
    // the seat, with a delta east, so its feet are where a client could have mounted the horse. It says nothing of the horse, so Boar starts the horse at rest where it stands.
    @Test
    void startsADrivenHorseAtRestWhenTheFirstInputIsThePlayers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f horseAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        float seatY = onLoop(session, player::getPlayerYOffset);
        this.rideAHorse(session, player, "minecraft:horse", horseAt, 0, seatY, true, 2, EntityFlag.TAMED, EntityFlag.SADDLED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP, EntityFlag.HAS_GRAVITY);
        PlayerAuthInputPacket input = lookingEast(horseAt.add(0.03F, seatY, 0), 8);
        input.setDelta(Vector3f.from(0.05F, -0.0784F, 0));
        this.toServer(input, new ArrayList<>());
        assertEquals(new Vec3(horseAt) + " " + new Vec3(0, -0.0784F, 0), onLoop(session, () -> player.mover().position() + " " + player.mover().velocity()), onLoop(session, () -> player.getMovementTrace().dump("")));
        this.assertNothingFailed();
    }

    // The player mounts a saddled horse that faces west, with the seat behind its middle, and its inputs leave out IN_CLIENT_PREDICTED_IN_VEHICLE. They do not say where the horse faces,
    // so Boar seats the player by the yaw the server sent. A horse without minecraft:movement keeps the yaw of the last input with the flag.
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void seatsTheRiderByTheServersYawWhenTheFirstInputsLeaveOutTheHorse(boolean speed) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f horseAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        Vector3f seatOffset = Vector3f.from(0, 2.4F, -0.2F);
        this.sendSeatOffset(seatOffset);
        AddEntityPacket horse = this.addEntity(HORSE_RUNTIME_ID, HORSE_UNIQUE_ID, "minecraft:horse");
        horse.setPosition(horseAt);
        horse.setRotation(Vector2f.from(0, 90));
        for (EntityFlag flag : List.of(EntityFlag.TAMED, EntityFlag.SADDLED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP, EntityFlag.HAS_GRAVITY)) {
            horse.getMetadata().setFlag(flag, true);
        }
        if (speed) {
            horse.getAttributes().add(new AttributeData("minecraft:movement", 0, Float.MAX_VALUE, 0.2F));
        }
        this.server.send(horse);
        this.server.send(link(HORSE_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && seatOffset.equals(player.seatOffset));
        Vec3 seat = MathUtil.seatPosition(new Vec3(horseAt), 90, seatOffset);
        List<BedrockPacket> toClient = new ArrayList<>();
        for (long tick = 6; tick < 10; tick++) {
            this.toServer(lookingEast(seat.toVector3f(), tick), toClient);
            assertEquals("90.0 " + seat, onLoop(session, () -> player.getVehicleData().actorRotation.yaw + " " + player.getVehicleData().riderSeat), onLoop(session, () -> player.getMovementTrace().dump("")));
        }
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        if (!speed) {
            PlayerAuthInputPacket input = horseInputWithNoKeys(horseAt, 10);
            input.setVehicleRotation(Vector2f.from(0, 30));
            this.toServer(input, toClient);
            this.toServer(lookingEast(MathUtil.seatPosition(new Vec3(horseAt), 30, seatOffset).toVector3f(), 11), toClient);
            assertEquals(30, onLoop(session, () -> player.getVehicleData().actorRotation.yaw));
        }
        this.assertNothingFailed();
    }

    // The player steers a horse with the NO_AI flag, with the seat 0.3 east of the horse, and lets go of a charged jump. Boar then does not know whether the client keeps the horse
    // still. The server sends the horse a motion east, and the next input leaves out IN_CLIENT_PREDICTED_IN_VEHICLE. It says nothing of the horse, so Boar keeps the horse still,
    // though the motion would take it nearer to the seat.
    @Test
    void keepsAHorseThatMayBeImmobileStillWhenTheInputLeavesItOut() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f horseAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        this.rideAHorse(session, player, "minecraft:horse", horseAt, true, 2, EntityFlag.TAMED, EntityFlag.SADDLED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP,
                EntityFlag.HAS_GRAVITY, EntityFlag.NO_AI);
        Vector3f seatOffset = Vector3f.from(0.3F, 2.4F, 0);
        this.sendSeatOffset(seatOffset);
        this.server.send(new Flush());
        this.answerUntil(session, () -> seatOffset.equals(player.seatOffset));
        for (long tick = 8; tick < 14; tick++) {
            PlayerAuthInputPacket input = horseInputWithNoKeys(horseAt, tick);
            if (tick > 9 && tick < 13) {
                input.getInputData().add(PlayerAuthInputData.JUMPING);
                input.getInputData().add(PlayerAuthInputData.JUMP_DOWN);
            }
            this.toServer(input, new ArrayList<>());
        }
        assertTrue(onLoop(session, () -> player.getVehicleData().mountedEntity.getHorseImmobility().slidingPossible()));
        SetEntityMotionPacket motion = new SetEntityMotionPacket();
        motion.setRuntimeEntityId(HORSE_RUNTIME_ID);
        motion.setMotion(Vector3f.from(0.3F, 0, 0));
        this.server.send(motion);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData().mountedEntity.getAcknowledgedMotion() != null);
        this.toServer(lookingEast(horseAt.add(seatOffset), 14), new ArrayList<>());
        assertEquals(new Vec3(horseAt).toString(), onLoop(session, () -> player.mover().position().toString()), onLoop(session, () -> player.getMovementTrace().dump("")));
        this.assertNothingFailed();
    }

    // The server links the player to a pig three blocks away that faces yaw 90, with the seat to its side and back. The client seats the rider in its next tick (Actor::addPassenger),
    // on the pig it shows, so before any input Boar holds the rider under that seat with its box there. The first input keeps the rider there.
    @Test
    void seatsAPigRiderAtTheMount() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f seatOffset = Vector3f.from(0.3F, 1.1F, -0.2F);
        Vector3f pigAt = Vector3f.from(feet.getX() + 3.5F, feet.getY(), feet.getZ() + 2.5F);
        this.rideAPig(session, player, pigAt, 90, seatOffset);
        Vec3 seat = MathUtil.seatPosition(new Vec3(pigAt), 90, seatOffset);
        List<String> seated = new ArrayList<>();
        seated.add(this.seating(session, player));
        PlayerAuthInputPacket input = authInput();
        input.setRotation(Vector3f.from(0, 90, 90));
        input.setPosition(seat.toVector3f());
        input.setTick(6);
        assertEquals(seat.toVector3f(), this.toServer(input, new ArrayList<>()).getPosition());
        seated.add(this.seating(session, player));
        String expected = this.seatedAt(seat, session, player);
        assertEquals(List.of(expected, expected), seated);
        this.assertNothingFailed();
    }

    // As above for a passenger of a boat the server moves.
    @Test
    void seatsABoatPassengerAtTheMount() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3f boatAt = this.rideABoatBehindItsDriver(session, player);
        Vec3 seat = new Vec3(boatAt.getX(), this.boatSeatY(session, player, boatAt), boatAt.getZ());
        assertEquals(this.seatedAt(seat, session, player), this.seating(session, player));
        this.assertNothingFailed();
    }

    // The player mounts a boat it drives. The client seats it in its next tick like any rider, so until its first input Boar holds the rider under the seat. The first input starts the
    // boat's body from the boat, not from the rider, and forwards the boat.
    @Test
    void seatsABoatDriverAtTheMountAndStartsTheBoatAtTheBoat() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f seatOffset = Vector3f.from(0, 1, 0);
        this.sendSeatOffset(seatOffset);
        Vector3f boatAt = Vector3f.from(feet.getX() + 2.5F, feet.getY() + VehicleType.BOAT_OFFSET, feet.getZ() + 0.5F);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(boatAt);
        this.server.send(boat);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && seatOffset.equals(player.seatOffset));
        assertTrue(onLoop(session, () -> player.getVehicleData().driver));
        Vec3 seat = new Vec3(boatAt.getX(), this.boatSeatY(session, player, boatAt), boatAt.getZ());
        assertEquals(this.seatedAt(seat, session, player), this.seating(session, player));
        assertEquals(boatAt, this.toServer(boatInput(boatAt, 6), new ArrayList<>()).getPosition());
        float boatOffset = onLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID).getYOffset());
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        assertTrue(trace.contains("boat: first control start pose position=" + new Vec3(boatAt.getX(), boatAt.getY() - boatOffset, boatAt.getZ()) + " "), trace);
        assertTrue(onLoop(session, () -> player.getVehicleData().boarSimulatesRide), trace);
        this.assertNothingFailed();
    }

    // The player stands six blocks west of a pig, and the server links it to the pig with the seat 1.2 over it. Before the client's first input it hits a cow whose box is
    // 2.8 blocks east of the seat. The client may have seated the rider already, so Reach also measures from the seat and passes the hit.
    @Test
    void passesAHitFromTheSeatRightAfterTheMount() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f pigAt = Vector3f.from(feet.getX() + 6.5F, feet.getY(), feet.getZ() + 0.5F);
        Vector3f seat = pigAt.add(0, 1.2F, 0);
        AddEntityPacket cow = this.addEntity(COW_RUNTIME_ID, COW_UNIQUE_ID, "minecraft:cow");
        // The cow's box is 0.9 wide, and Reach grows it by 0.1.
        cow.setPosition(Vector3f.from(seat.getX() + 2.8F + 0.55F, feet.getY(), seat.getZ()));
        this.server.send(cow);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(COW_RUNTIME_ID) != null);
        this.rideAPig(session, player, pigAt, 0, Vector3f.from(0, 1.2F, 0));
        InventoryTransactionPacket attack = new InventoryTransactionPacket();
        attack.setTransactionType(InventoryTransactionType.ITEM_USE_ON_ENTITY);
        attack.setActionType(1);
        attack.setRuntimeEntityId(COW_RUNTIME_ID);
        attack.setItemInHand(ItemData.AIR);
        attack.setPlayerPosition(seat);
        attack.setClickPosition(Vector3f.ZERO);
        List<BedrockPacket> toServer = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(attack);
            this.client.session.get().sendPacket(lookingEast(seat, 6));
            for (BedrockPacket packet; !((packet = this.server.await()) instanceof PlayerAuthInputPacket sent && sent.getTick() == 6); ) {
                toServer.add(packet);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(toServer.stream().anyMatch(packet -> packet instanceof InventoryTransactionPacket hit && hit.getTransactionType() == InventoryTransactionType.ITEM_USE_ON_ENTITY), toServer.toString());
        this.assertNothingFailed();
    }

    // The player stands nine blocks west of a pig, and the server links it to the pig with the seat 1.2 over it. The client's first input starts a break of dirt 10.8 blocks
    // over the seat, which is more than 12 blocks from where the player stood. The client seats the rider in the tick of that input, so Boar measures from the seat and passes it.
    @Test
    void passesABreakFromTheSeatInTheFirstInputOfTheRide() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f pigAt = Vector3f.from(feet.getX() + 9.5F, feet.getY(), feet.getZ() + 0.5F);
        Vector3f seat = pigAt.add(0, 1.2F, 0);
        Vector3i dirt = Vector3i.from(pigAt.getFloorX(), 13, pigAt.getFloorZ());
        this.putBlock(session, player, dirt, this.table().firstIndex("minecraft:dirt"));
        this.rideAPig(session, player, pigAt, 0, Vector3f.from(0, 1.2F, 0));
        PlayerAuthInputPacket input = lookingEast(seat, 6);
        input.getInputData().add(PlayerAuthInputData.PERFORM_BLOCK_ACTIONS);
        PlayerBlockActionData start = new PlayerBlockActionData();
        start.setAction(PlayerActionType.START_BREAK);
        start.setBlockPosition(dirt);
        start.setFace(0);
        input.getPlayerActions().add(start);
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> sent.add(this.toServer(input, new ArrayList<>())));
        assertEquals(List.of(), flags);
        assertEquals(List.of(PlayerActionType.START_BREAK), sent.getFirst().getPlayerActions().stream().map(PlayerBlockActionData::getAction).toList());
        this.assertNothingFailed();
    }

    // The player rides a pig at the edge of the chunk the server sent, with the seat a block behind it, over a chunk Boar does not have. Then the server links it straight to
    // a saddled horse in the loaded chunk. The client seats the rider on the horse in its next tick, and steers the horse from where it stands, so Boar starts the horse there, not at
    // the rider's feet under the old seat, and forwards the horse.
    @Test
    void startsAHorseLinkedRightAfterAPigRideAtTheHorse() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5, 1, 0);
        Vector3f pigOffset = Vector3f.from(0, 1.2F, -1);
        Vector3f pigAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), (feet.getZ() >> 4 << 4) + 0.8F);
        Vec3 pigSeat = MathUtil.seatPosition(new Vec3(pigAt), 0, pigOffset);
        assertFalse(onLoop(session, () -> player.compensatedWorld.isChunkLoadedAt(pigSeat.x, pigSeat.z)));
        this.rideAPig(session, player, pigAt, 0, pigOffset);
        List<BedrockPacket> toClient = new ArrayList<>();
        for (long tick = 6; tick < 10; tick++) {
            this.toServer(lookingEast(pigSeat.toVector3f(), tick), toClient);
        }
        Vector3f horseAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), (feet.getZ() >> 4 << 4) + 2.5F);
        this.rideASaddledHorse(session, player, horseAt);
        this.steersTheHorseWhereItStands(session, player, horseAt, 10, toClient);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        this.assertNothingFailed();
    }

    // The server links the player to a saddled horse over a chunk Boar does not have, or whose sections the client still asks for, so Boar cannot move it. Boar starts the horse
    // where it stands, not at the rider's feet under the seat it held at the mount, and forwards the horse.
    @ParameterizedTest(name = "without its sections: {0}")
    @ValueSource(booleans = {false, true})
    void startsANewHorseRideOverAMissingChunkAtTheHorse(boolean requested) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5, 1, 0);
        Vector3f horseAt = Vector3f.from(feet.getX() + 3.5F, feet.getY(), (feet.getZ() >> 4 << 4) - 0.5F);
        if (requested) {
            this.server.send(requestedChunk(horseAt.getFloorX() >> 4, horseAt.getFloorZ() >> 4, -1));
            this.server.send(new Flush());
            this.answerLatencyAfter(LevelChunkPacket.class);
        }
        awaitOnLoop(session, () -> player.compensatedWorld.isChunkLoadedAt(horseAt.getX(), horseAt.getZ()) == requested);
        this.rideASaddledHorse(session, player, horseAt);
        this.steersTheHorseWhereItStands(session, player, horseAt, 6, new ArrayList<>());
        this.assertNothingFailed();
    }

    // The server unlinks the player from a pig before the client's first input of the ride, with no teleport. The client keeps the rider where it seated it, on foot and at
    // rest: with the seat 2.4 over the pig it falls onto the floor, and with the seat 1.2 over it its feet start in the floor and its first move lifts them onto it.
    @ParameterizedTest
    @CsvSource({"2.4,false", "2.4,true", "1.2,false", "1.2,true"})
    void startsAPigRiderUnlinkedBeforeItsFirstInputUnderTheSeat(float seatY, boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnTheFloor(session);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3f pigAt = Vector3f.from(feet.getX() + 3.5F, feet.getY(), feet.getZ() + 0.5F);
        Vec3 beforeTheMount = onLoop(session, () -> player.stateVector.position.clone());
        this.rideAPig(session, player, pigAt, 0, Vector3f.from(0, seatY, 0));
        this.unlink(session, player, PIG_UNIQUE_ID);
        this.fallsFromTheSeat(session, player, new Vec3(pigAt.add(0, seatY, 0)), beforeTheMount, feet.getY(), 6);
        this.assertNothingFailed();
    }

    // The server freezes the player (NO_AI) while it rides a pig, and then unlinks it 2.4 over the pig. The client also takes the flags it gets in a ride, so the player hangs where it sat.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void hangsAfterARideInWhichTheServerFrozeIt(boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnTheFloor(session);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3f pigAt = Vector3f.from(feet.getX() + 3.5F, feet.getY(), feet.getZ() + 0.5F);
        Vector3f seat = pigAt.add(0, 2.4F, 0);
        this.rideAPig(session, player, pigAt, 0, Vector3f.from(0, 2.4F, 0));
        this.toServer(lookingEast(seat, 6), new ArrayList<>());
        this.serverFlags(true, false);
        this.unlink(session, player, PIG_UNIQUE_ID);
        List<Vector3f> forwarded = new ArrayList<>();
        List<BedrockPacket> toClient = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> {
            for (long tick = 7; tick < 15; tick++) {
                PlayerAuthInputPacket input = authInput();
                input.setPosition(seat);
                input.setDelta(Vector3f.ZERO);
                input.setTick(tick);
                forwarded.add(this.toServer(input, toClient).getPosition());
            }
            return null;
        });
        assertEquals(Collections.nCopies(8, seat), forwarded, onLoop(session, () -> player.getMovementTrace().dump("")));
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // As above after three inputs of the ride, with the seat 2.621 over the pig, where the seat's Y less the player's Y offset loses a float step.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void startsAPigRiderUnlinkedAfterSomeInputsUnderTheSeat(boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnTheFloor(session);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3f pigAt = Vector3f.from(feet.getX() + 3.5F, feet.getY(), feet.getZ() + 0.5F);
        Vector3f seat = pigAt.add(0, 2.621F, 0);
        float offset = onLoop(session, player::getPlayerYOffset);
        assertNotEquals(seat.getY(), (seat.getY() - offset) + offset);
        this.rideAPig(session, player, pigAt, 0, Vector3f.from(0, 2.621F, 0));
        for (long tick = 6; tick < 9; tick++) {
            this.toServer(lookingEast(seat, tick), new ArrayList<>());
        }
        this.unlink(session, player, PIG_UNIQUE_ID);
        this.fallsFromTheSeat(session, player, new Vec3(seat), feet.getY(), 9);
        this.assertNothingFailed();
    }

    // The player drives a boat with the seat 2 over it, and the server unlinks it with no teleport. The client's rider is never the boat's body, so it starts on foot under
    // the seat, not at the boat.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void startsABoatDriverUnlinkedUnderTheSeat(boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3f boatAt = this.driveABoat(session, player, this.standOnTheFloor(session), Vector3f.from(0, 2, 0), new ArrayList<>());
        this.disableMitigations(session, player, mitigationsOff);
        assertTrue(onLoop(session, () -> player.getVehicleData().boarSimulatesRide));
        this.unlink(session, player, BOAT_UNIQUE_ID);
        this.fallsFromTheSeat(session, player, new Vec3(boatAt.getX(), this.boatSeatY(session, player, boatAt, 2), boatAt.getZ()), 1, 9);
        this.assertNothingFailed();
    }

    // As above with Geyser's seat for a lone player in a boat, 0.88875 over it, which has the rider's feet 0.356 in the floor. The client's first move lifts them out: onto
    // the floor, or onto the boat when the boat collides with the player, as Geyser's boats do.
    @ParameterizedTest
    @CsvSource({"false,false", "false,true", "true,false", "true,true"})
    void liftsTheDriverOfAGeyserBoatOnLandOutOfTheFloor(boolean collidable, boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnTheFloor(session);
        Vector3f seatOffset = Vector3f.from(0, 0.88875F, 0);
        this.sendSeatOffset(seatOffset);
        Vector3f boatAt = Vector3f.from(feet.getX() + 0.5F, feet.getY() + VehicleType.BOAT_OFFSET, feet.getZ() + 0.5F);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(boatAt);
        boat.setRotation(Vector2f.from(0, 30));
        boat.getMetadata().setFlag(EntityFlag.COLLIDABLE, collidable);
        this.server.send(boat);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && seatOffset.equals(player.seatOffset));
        this.disableMitigations(session, player, mitigationsOff);
        for (long tick = 6; tick < 9; tick++) {
            this.toServer(boatInput(boatAt, tick), new ArrayList<>());
        }
        Vec3 seat = new Vec3(boatAt.getX(), this.boatSeatY(session, player, boatAt, seatOffset.getY()), boatAt.getZ());
        float offset = onLoop(session, player::getPlayerYOffset);
        assertTrue(seat.y - offset < feet.getY());
        this.unlink(session, player, BOAT_UNIQUE_ID);
        List<Box> boatBox = onLoop(session, () -> player.compensatedWorld.getEntityCollisions(player.aabbShape.boundingBox));
        assertEquals(collidable ? 1 : 0, boatBox.size());
        float top = collidable ? boatBox.getFirst().maxY : feet.getY();
        this.fallsFromTheSeat(session, player, seat, top, 9);
        this.assertNothingFailed();
    }

    // The player drives a boat that falls from over the floor, with the seat a block over it, and the server unlinks it with no teleport. The client seats the rider on the
    // boat as it was at the start of each tick, so the rider starts under the seat of the last input, not of the one before.
    @Test
    void startsTheDriverOfAFallingBoatUnlinkedUnderItsLastSeat() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnTheFloor(session);
        Vector3f seatOffset = Vector3f.from(0, 1, 0);
        this.sendSeatOffset(seatOffset);
        Vector3f boatAt = Vector3f.from(feet.getX() + 0.5F, feet.getY() + 1.375F, feet.getZ() + 0.5F);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(boatAt);
        boat.setRotation(Vector2f.from(0, 30));
        this.server.send(boat);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && seatOffset.equals(player.seatOffset));
        List<BedrockPacket> toClient = new ArrayList<>();
        this.toServer(boatInput(boatAt, 6), toClient);
        Vec3 before = onLoop(session, () -> player.judged().position().clone());
        this.toServer(boatInput(boatAt, 7), toClient);
        Vec3 start = onLoop(session, () -> player.judged().position().clone());
        float startYaw = onLoop(session, () -> player.getVehicleData().actorRotation.yaw);
        assertNotEquals(before.y, start.y);
        this.toServer(boatInput(boatAt, 8), toClient);
        this.unlink(session, player, BOAT_UNIQUE_ID);
        Vec3 prevFeet = before.up(VehicleType.BOAT_OFFSET + seatOffset.getY()).down(onLoop(session, player::getPlayerYOffset));
        this.fallsFromTheSeat(session, player, MathUtil.seatPosition(start.up(VehicleType.BOAT_OFFSET), startYaw, seatOffset), prevFeet, feet.getY(), 9);
        this.assertNothingFailed();
    }

    // The player drives a boat, and the server ends the ride with a NORMAL-mode move two blocks north and the link removal. Boar applies the move as the dismount
    // teleport from the rider's own position, the seat two blocks over the boat.
    @Test
    void appliesADriversNormalDismountTeleportFromTheSeat() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3f boatAt = this.driveABoat(session, player, this.standOnTheFloor(session), Vector3f.from(0, 2, 0), new ArrayList<>());
        Vec3 from = new Vec3(boatAt.add(0, 2, 0));
        Vector3f target = boatAt.add(0, 1.62F, -2);
        MovePlayerPacket move = new MovePlayerPacket();
        move.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        move.setPosition(target);
        move.setRotation(Vector3f.from(0, 30, 30));
        move.setMode(MovePlayerPacket.Mode.NORMAL);
        this.server.send(move);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.REMOVE));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() == null);
        assertEquals(new Vec3(target).subtract(from).toString(), onLoop(session, () -> player.stateVector.velocity.toString()));
        this.assertNothingFailed();
    }

    // The server removes the boat the player drives, with no link removal and no teleport. The client gives a rider whose vehicle is destroyed its exit search, which puts
    // it on the floor where the boat was, so Boar must not start the player under the seat there.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void letsTheDriverOfARemovedBoatStandWhereTheClientPutsIt(boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3f boatAt = this.driveABoat(session, player, this.standOnTheFloor(session), Vector3f.from(0, 2, 0), new ArrayList<>());
        this.disableMitigations(session, player, mitigationsOff);
        RemoveEntityPacket remove = new RemoveEntityPacket();
        remove.setUniqueEntityId(BOAT_UNIQUE_ID);
        this.server.send(remove);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() == null);
        float offset = onLoop(session, player::getPlayerYOffset);
        List<BedrockPacket> toClient = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> {
            for (long tick = 9; tick < 17; tick++) {
                PlayerAuthInputPacket input = authInput();
                input.setPosition(Vector3f.from(boatAt.getX(), 1 + (tick == 9 ? 0.001F : 0) + offset, boatAt.getZ()));
                input.setDelta(Vector3f.from(0, -0.0784F, 0));
                input.setTick(tick);
                this.toServer(input, toClient);
            }
            return null;
        });
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A server that removes the link with the immediate or the rider-initiated bit makes the client run its exit search, so the client puts its rider 0.001 over the floor where the boat was, or a block north of it with the rider-initiated bit, and not under the seat.
    @ParameterizedTest
    @CsvSource({"true,false,false", "true,false,true", "false,true,false", "false,true,true"})
    void letsTheDriverOfABoatUnlinkedWithAnExitBitStandWhereTheClientPutsIt(boolean immediate, boolean riderInitiated, boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3f boatAt = this.driveABoat(session, player, this.standOnTheFloor(session), Vector3f.from(0, 2, 0), new ArrayList<>());
        // The boat stands still in the client's last two ticks.
        for (long tick = 9; tick < 11; tick++) {
            this.toServer(boatInput(boatAt, tick), new ArrayList<>());
        }
        this.disableMitigations(session, player, mitigationsOff);
        SetEntityLinkPacket remove = new SetEntityLinkPacket();
        remove.setEntityLink(new EntityLinkData(BOAT_UNIQUE_ID, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.REMOVE, immediate, riderInitiated));
        this.server.send(remove);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() == null);
        float offset = onLoop(session, player::getPlayerYOffset);
        List<BedrockPacket> toClient = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> {
            for (long tick = 11; tick < 19; tick++) {
                PlayerAuthInputPacket input = authInput();
                input.setPosition(Vector3f.from(boatAt.getX(), 1 + (tick == 11 ? 0.001F : 0) + offset, boatAt.getZ() - (riderInitiated ? 1 : 0)));
                input.setDelta(Vector3f.from(0, -0.0784F, 0));
                input.setTick(tick);
                this.toServer(input, toClient);
            }
            return null;
        });
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player steers a saddled horse with the seat 2.4 over it, and the server unlinks it with no teleport. As for a boat, the client's rider starts on foot under the
    // seat, not at the horse.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void startsTheRiderOfASteeredHorseUnlinkedUnderTheSeat(boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnTheFloor(session);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3f horseAt = Vector3f.from(feet.getX() + 3.5F, feet.getY(), feet.getZ() + 0.5F);
        this.rideASaddledHorse(session, player, horseAt);
        this.steersTheHorseWhereItStands(session, player, horseAt, 6, new ArrayList<>());
        assertTrue(onLoop(session, () -> player.getVehicleData().boarSimulatesRide));
        this.unlink(session, player, HORSE_UNIQUE_ID);
        this.fallsFromTheSeat(session, player, new Vec3(horseAt.add(0, 2.4F, 0)), feet.getY(), 10);
        this.assertNothingFailed();
    }

    private void disableMitigations(Session session, BoarPlayer player, boolean disable) throws Exception {
        onLoop(session, () -> {
            player.setDisableMitigations(disable);
            return null;
        });
    }

    // As standOnAFloor, with the eyes the player's Y offset over the floor as a client sends them, so Boar has the box on the floor and not in it.
    private Vector3i standOnTheFloor(Session session) throws Exception {
        return this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5, 1.00001F);
    }

    // Has the server unlink the player from this vehicle, with no teleport, and waits until Boar ends the ride.
    private void unlink(Session session, BoarPlayer player, long vehicleUniqueId) throws Exception {
        this.server.send(link(vehicleUniqueId, EntityLinkData.Type.REMOVE));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() == null);
    }

    // Boar holds the player on foot under this seat, which did not move in the ride's last tick, and the client falls from there onto a floor whose top is at this Y.
    private void fallsFromTheSeat(Session session, BoarPlayer player, Vec3 seat, float floorY, long firstTick) throws Exception {
        this.fallsFromTheSeat(session, player, seat, seat.down(onLoop(session, player::getPlayerYOffset)), floorY, firstTick);
    }

    // Boar holds the player on foot under this seat, with these feet from a tick earlier. For eight inputs from this tick the client falls from there, from rest, onto a floor
    // whose top is at this Y; feet that start in the floor are lifted onto it by the first move. Boar must forward each position with no correction and no flag.
    private void fallsFromTheSeat(Session session, BoarPlayer player, Vec3 seat, Vec3 prevFeet, float floorY, long firstTick) throws Exception {
        float offset = onLoop(session, player::getPlayerYOffset);
        Vec3 feet = new Vec3(seat.x, seat.y - offset, seat.z);
        String held = "position=" + feet + " prev=" + prevFeet + " nativeOriginY=" + seat.y + " box=" + onLoop(session, () -> riderBox(player, seat));
        assertEquals(held, onLoop(session, () -> "position=" + player.stateVector.position + " prev=" + player.stateVector.prevPosition + " nativeOriginY="
                + player.nativeOriginY + " box=" + player.aabbShape.boundingBox));
        List<Vector3f> claimed = new ArrayList<>();
        List<Vector3f> forwarded = new ArrayList<>();
        List<BedrockPacket> toClient = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> {
            float y = feet.y;
            float velocity = 0;
            for (long tick = firstTick; tick < firstTick + 8; tick++) {
                y += velocity;
                velocity = (velocity - 0.08F) * 0.98F;
                if (y <= floorY) {
                    y = floorY;
                    velocity = -0.0784F;
                }
                PlayerAuthInputPacket input = authInput();
                input.setPosition(Vector3f.from(seat.x, y + offset, seat.z));
                input.setDelta(Vector3f.from(0, velocity, 0));
                input.setTick(tick);
                claimed.add(input.getPosition());
                forwarded.add(this.toServer(input, toClient).getPosition());
            }
            return null;
        });
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        assertEquals(claimed, forwarded, trace);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        assertEquals(List.of(), flags);
    }

    private void rideASaddledHorse(Session session, BoarPlayer player, Vector3f horseAt) throws Exception {
        this.rideASaddledHorse(session, player, horseAt, 2.4F);
    }

    // As above, with the seat this high over the horse
    private void rideASaddledHorse(Session session, BoarPlayer player, Vector3f horseAt, float seatY) throws Exception {
        this.rideAHorse(session, player, "minecraft:horse", horseAt, 0, seatY, true, 0, EntityFlag.TAMED, EntityFlag.SADDLED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP, EntityFlag.HAS_GRAVITY);
    }

    // Has the server add a horse with these flags and its speed at this position and link the player to it, with the seat 2.4 over the horse.
    private void rideAHorse(Session session, BoarPlayer player, Vector3f horseAt, EntityFlag... flags) throws Exception {
        this.rideAHorse(session, player, "minecraft:horse", horseAt, true, 0, flags);
    }

    // As above, for a horse of this kind, which the client gets this many inputs before the link, while the player stands where the horse is
    private void rideAHorse(Session session, BoarPlayer player, String identifier, Vector3f horseAt, boolean speed, int inputsFirst, EntityFlag... flags) throws Exception {
        this.rideAHorse(session, player, identifier, horseAt, 0, 2.4F, speed, inputsFirst, flags);
    }

    private void rideAHorse(Session session, BoarPlayer player, String identifier, Vector3f horseAt, float yaw, float seatY, boolean speed, int inputsFirst, EntityFlag... flags) throws Exception {
        AddEntityPacket horse = this.addEntity(HORSE_RUNTIME_ID, HORSE_UNIQUE_ID, identifier);
        horse.setPosition(horseAt);
        horse.setRotation(Vector2f.from(0, yaw));
        for (EntityFlag flag : flags) {
            horse.getMetadata().setFlag(flag, true);
        }
        if (speed) {
            horse.getAttributes().add(new AttributeData("minecraft:movement", 0, Float.MAX_VALUE, 0.2F));
        }
        horse.getAttributes().add(new AttributeData("minecraft:horse.jump_strength", 0, 2, 0.7F));
        this.server.send(horse);
        if (inputsFirst > 0) {
            this.server.send(new Flush());
            this.answerUntil(session, () -> player.compensatedWorld.getEntity(HORSE_RUNTIME_ID) != null);
            for (long tick = 6; tick < 6 + inputsFirst; tick++) {
                this.toServer(standingOn(Vector3i.from(horseAt.getFloorX(), horseAt.getFloorY(), horseAt.getFloorZ()), tick), new ArrayList<>());
            }
        }
        Vector3f horseOffset = Vector3f.from(0, seatY, 0);
        this.sendSeatOffset(horseOffset);
        this.server.send(link(HORSE_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && player.getVehicleData().vehicleRuntimeId == HORSE_RUNTIME_ID && horseOffset.equals(player.seatOffset));
    }

    private void rideAHorseThatFacesEast(Session session, BoarPlayer player, Vector3f horseAt, boolean speed, EntityFlag... flags) throws Exception {
        this.rideAHorse(session, player, "minecraft:horse", horseAt, -90, 2.4F, speed, 0, flags);
    }

    // For four inputs from this tick the client steers the horse without moving it. Boar must forward the horse where it stands each time, with no flags.
    private void steersTheHorseWhereItStands(Session session, BoarPlayer player, Vector3f horseAt, long firstTick, List<BedrockPacket> toClient) throws Exception {
        List<Vector3f> forwarded = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> {
            for (long tick = firstTick; tick < firstTick + 4; tick++) {
                forwarded.add(this.toServer(horseInputWithNoKeys(horseAt, tick), toClient).getPosition());
            }
            return null;
        });
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        assertEquals(Collections.nCopies(forwarded.size(), horseAt), forwarded, trace);
        assertEquals(List.of(), flags);
    }

    // With mitigations off, the client drives a horse from stone onto honey, and claims a jump on the second of two inputs that Boar does not check. Boar takes no more of it than a jump from the honey under the horse.
    @Test
    void boundsAnUncheckedJumpOfADrivenHorseByTheBlockUnderTheHorse() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnTheFloor(session);
        Vector3i honey = feet.add(4, -1, 0);
        this.putBlock(session, player, honey, this.table().defaultIndex("minecraft:honey_block"));
        this.answerUntil(session, () -> player.compensatedWorld.getBlockState(honey, 0).is(Blocks.HONEY_BLOCK));
        this.disableMitigations(session, player, true);
        Vector3f horseAt = Vector3f.from(feet.getX() + 3.5F, feet.getY(), feet.getZ() + 0.5F);
        this.rideASaddledHorse(session, player, horseAt);
        this.steersTheHorseWhereItStands(session, player, horseAt, 6, new ArrayList<>());
        List<Float> speeds = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            PlayerAuthInputPacket input = horseInputWithNoKeys(horseAt.add(1, 0, 0), 10 + i);
            if (i == 1) {
                input.setDelta(Vector3f.from(0, PlayerData.JUMP_HEIGHT, 0));
            }
            int unchecked = 3 + i;
            onLoop(session, () -> player.tick = unchecked);
            this.toServer(input, new ArrayList<>());
            speeds.add(onLoop(session, () -> player.judged().velocity().y));
        }
        assertEquals(List.of(-0.0784F, PlayerData.JUMP_HEIGHT * 0.6F), speeds);
    }

    // Four server pushes take a driven horse over 60 blocks east. Boar drops the chunk of the mount and keeps the one under the horse, follows a pig over the horse, which is within 8 blocks of the rider and not of the horse, and sends the blocks around the horse with a correction.
    @Test
    void followsWhatIsAroundAHorseDrivenFarFromTheMount() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        this.readItemsOnTheClient();
        int mountChunk = feet.getX() >> 4, chunkZ = feet.getZ() >> 4;
        Field cleanupDelay = CompensatedWorld.class.getDeclaredField("chunkCleanupDelayTicks");
        cleanupDelay.setAccessible(true);
        onLoop(session, () -> {
            player.compensatedWorld.setViewDistance(0);
            cleanupDelay.setInt(player.compensatedWorld, 0);
            return null;
        });
        for (int chunkX = mountChunk + 1; chunkX < mountChunk + 7; chunkX++) {
            this.sendChunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        }
        this.answerUntil(session, () -> player.compensatedWorld.getChunk(mountChunk + 6, chunkZ) != null);
        Vector3f horseAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        this.rideASaddledHorse(session, player, horseAt);
        List<BedrockPacket> toClient = new ArrayList<>();
        this.steersTheHorseWhereItStands(session, player, horseAt, 6, toClient);
        long tick = 10;
        // The client moves an actor at most 16 blocks in a tick.
        for (int i = 1; i <= 4; i++) {
            this.pushTheHorse(session, player, Vector3f.from(15, 0, 0));
            PlayerAuthInputPacket pushed = horseInputWithNoKeys(horseAt.add(15 * i, 0, 0), tick++);
            pushed.setDelta(Vector3f.from(15 * 0.546F, -0.0784F, 0));
            this.toServer(pushed, toClient);
        }
        for (; tick < 28; tick++) {
            this.toServer(this.horseInput(session, player, feet, tick, false, 0), toClient);
        }
        Vec3 horse = onLoop(session, () -> player.judged().position().clone());
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        assertTrue(horse.x > horseAt.getX() + 60, trace);
        int horseChunk = GenericMath.floor(horse.x) >> 4;
        assertEquals(List.of(true, false), onLoop(session, () -> List.of(player.compensatedWorld.getChunk(mountChunk, chunkZ) == null, player.compensatedWorld.getChunk(horseChunk, chunkZ) == null)), trace);

        Vector3f pigAt = Vector3f.from(horse.x, feet.getY() + 8.3F, horse.z);
        AddEntityPacket pig = this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID, "minecraft:pig");
        pig.setPosition(pigAt);
        this.server.send(pig);
        MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
        move.setRuntimeEntityId(PIG_RUNTIME_ID);
        move.setPosition(pigAt.add(2, 0, 0));
        move.setRotation(Vector3f.ZERO);
        move.setOnGround(true);
        this.server.send(move);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID) != null && player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getServerPosition().toVector3f().equals(pigAt.add(2, 0, 0)));
        for (; tick < 48; tick++) {
            this.toServer(this.horseInput(session, player, feet, tick, false, 0), toClient);
        }
        assertEquals(pigAt.getX() + 2, onLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getFollowerHistory().renderX()), 0.001F);

        this.client.received.drainTo(toClient);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        // Boar sends no blocks of a chunk younger than 200 ticks.
        Field loadedTick = BoarChunk.class.getDeclaredField("loadedTick");
        loadedTick.setAccessible(true);
        onLoop(session, () -> {
            loadedTick.setLong(player.compensatedWorld.getChunk(horseChunk, chunkZ), player.tick - 200);
            return null;
        });
        Vec3 stopped = onLoop(session, () -> player.judged().position().clone());
        toClient.clear();
        this.toServer(horseInputWithNoKeys(Vector3f.from(stopped.x, stopped.y, stopped.z + 1), tick++), toClient);
        this.toServer(this.horseInput(session, player, feet, tick, false, 0), toClient);
        this.client.received.drainTo(toClient);
        assertTrue(toClient.stream().anyMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        Set<Vector3i> sent = toClient.stream().filter(UpdateBlockPacket.class::isInstance).map(packet -> ((UpdateBlockPacket) packet).getBlockPosition()).collect(Collectors.toSet());
        Set<Vector3i> around = new HashSet<>();
        for (int x = (int) Math.floor(stopped.x - 0.05F); x <= (int) Math.ceil(stopped.x + 0.05F); x++) {
            for (int y = feet.getY() - 1; y <= feet.getY() + 1; y++) {
                for (int z = (int) Math.floor(stopped.z - 0.05F); z <= (int) Math.ceil(stopped.z + 0.05F); z++) {
                    around.add(Vector3i.from(x, y, z));
                }
            }
        }
        assertEquals(around, sent);
        this.assertNothingFailed();
    }

    // With mitigations off, a driven horse that the server pushed claims a speed far over the push in an input that Boar does not check. Boar takes the horse's speed and 0.5 more.
    @Test
    void boundsAnUncheckedSpeedOfADrivenHorseByTheSpeedOfTheHorse() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3f horseAt = this.driveAHorseWhereItStands(session, player);
        this.disableMitigations(session, player, true);
        // Boar checks no offset in the player's first 10 inputs.
        this.toServer(horseInputWithNoKeys(horseAt, 10), new ArrayList<>());
        this.pushTheHorse(session, player, Vector3f.from(1, 0, 0));
        PlayerAuthInputPacket pushed = horseInputWithNoKeys(horseAt.add(1, 0, 0), 11);
        pushed.setDelta(Vector3f.from(0.546F, -0.0784F, 0));
        this.toServer(pushed, new ArrayList<>());
        float speed = onLoop(session, () -> player.judged().velocity().x);
        assertEquals(0.546F, speed, 0.001F);
        PlayerAuthInputPacket fast = horseInputWithNoKeys(horseAt.add(4, 0, 0), 12);
        fast.setDelta(Vector3f.from(3, -0.0784F, 0));
        onLoop(session, () -> player.tick = 3);
        this.toServer(fast, new ArrayList<>());
        assertEquals(speed + 0.5F, onLoop(session, () -> player.judged().velocity().x), 0.001F, onLoop(session, () -> player.getMovementTrace().dump("")));
        this.assertNothingFailed();
    }

    // The player wears leather boots and sits higher than the top of a block of powder snow next to the horse. The horse, which stands lower, walks into the snow.
    @Test
    void walksADrivenHorseIntoPowderSnowUnderTheFeetOfItsRider() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        InventoryContentPacket armor = new InventoryContentPacket();
        armor.setContainerId(ContainerId.ARMOR);
        armor.setContents(List.of(ItemData.AIR, ItemData.AIR, ItemData.AIR, ItemData.builder().definition(LEATHER_BOOTS).count(1).build()));
        this.readItemsOnTheClient();
        this.server.send(armor);
        this.server.send(new Flush());
        this.answerUntil(session, () -> !player.compensatedInventory.armorContainer.get(3).isEmpty());
        this.putBlock(session, player, feet.add(2, 0, 0), this.table().defaultIndex("minecraft:powder_snow"));
        Vector3f horseAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        this.rideASaddledHorse(session, player, horseAt, 3);
        List<BedrockPacket> toClient = new ArrayList<>();
        this.steersTheHorseWhereItStands(session, player, horseAt, 6, toClient);
        // The horse's box is 1.4 wide.
        this.pushTheHorse(session, player, Vector3f.from(1, 0, 0));
        PlayerAuthInputPacket input = horseInputWithNoKeys(horseAt.add(1, 0, 0), 10);
        input.setDelta(Vector3f.from(0.546F, -0.0784F, 0));
        Vector3f forwarded = this.toServer(input, toClient).getPosition();
        // The snow leaves the horse 0.9 of the push's 0.546.
        this.toServer(horseInputWithNoKeys(horseAt.add(1.4914F, 0, 0), 11), toClient);
        this.client.received.drainTo(toClient);
        assertEquals(horseAt.add(1, 0, 0), forwarded, onLoop(session, () -> player.getMovementTrace().dump("")));
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        this.assertNothingFailed();
    }

    // The server takes the saddle of a driven horse that has moved, and removes the horse before the next input. The client finds no floor in the cells of the horse, which falls, and puts the player at the middle of the rider's body, anywhere on the horse's last move.
    @Test
    void putsTheDriverOfAnUnsaddledAndRemovedHorseAtItsSeat() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f horseAt = Vector3f.from(feet.getX() + 0.5F, feet.getY() + 8, feet.getZ() + 0.5F);
        this.rideASaddledHorse(session, player, horseAt);
        List<BedrockPacket> toClient = new ArrayList<>();
        Vec3 before = null;
        for (long tick = 6; tick < 12; tick++) {
            before = onLoop(session, () -> player.mover().position().clone());
            this.toServer(this.horseInput(session, player, feet, tick, false, 0), toClient);
        }
        Vec3 horse = onLoop(session, () -> player.mover().position());
        assertTrue(horse.y < horseAt.getY() - 0.25F, horse.toString());
        SetEntityDataPacket unsaddle = new SetEntityDataPacket();
        unsaddle.setRuntimeEntityId(HORSE_RUNTIME_ID);
        unsaddle.getMetadata().setFlag(EntityFlag.SADDLED, false);
        unsaddle.getMetadata().setFlag(EntityFlag.WASD_CONTROLLED, false);
        this.server.send(unsaddle);
        RemoveEntityPacket remove = new RemoveEntityPacket();
        remove.setUniqueEntityId(HORSE_UNIQUE_ID);
        this.server.send(remove);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() == null);
        // The middle of the rider's body is half its height over its feet.
        float eyes = before.y + 2.4F + 0.9F + 0.001F + 0.5F * (horse.y - before.y);
        PlayerAuthInputPacket onFoot = authInput();
        onFoot.setPosition(Vector3f.from(horse.x, eyes, horse.z));
        onFoot.setDelta(Vector3f.from(0, -0.0784F, 0));
        onFoot.setTick(12);
        this.toServer(onFoot, toClient);
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        assertEquals(List.of(horse.x, horse.z), onLoop(session, () -> List.of(player.stateVector.position.x, player.stateVector.position.z)), trace);
        assertEquals(eyes, onLoop(session, () -> player.nativeOriginY), 1.0E-5F, trace);
        this.assertNothingFailed();
    }

    // The server links the driver of a falling horse to a static seat. Until the next input the player's own state stays at its last seat on the horse, at rest.
    @Test
    void leavesADriverAtItsLastSeatWhenAStaticSeatReplacesTheHorse() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f horseAt = Vector3f.from(feet.getX() + 0.5F, feet.getY() + 8, feet.getZ() + 0.5F);
        this.rideASaddledHorse(session, player, horseAt);
        List<BedrockPacket> toClient = new ArrayList<>();
        for (long tick = 6; tick < 12; tick++) {
            this.toServer(this.horseInput(session, player, feet, tick, false, 0), toClient);
        }
        Vec3 riderSeat = onLoop(session, () -> player.getVehicleData().riderSeat);
        assertTrue(riderSeat.y < horseAt.getY() + 2.4F - 0.25F, riderSeat.toString());
        AddEntityPacket seat = this.addEntity(SEAT_RUNTIME_ID, -SEAT_RUNTIME_ID, TestBoar.STATIC_SEAT);
        seat.setPosition(horseAt);
        seat.getEntityLinks().add(new EntityLinkData(-SEAT_RUNTIME_ID, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.RIDER, false, false));
        this.server.send(seat);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.staticSeat != null);
        assertEquals("null " + riderSeat.down(onLoop(session, player::getPlayerYOffset)) + " " + riderSeat.y + " " + Vec3.ZERO,
                onLoop(session, () -> player.getVehicleData() + " " + player.stateVector.position + " " + player.nativeOriginY + " " + player.stateVector.velocity));
        this.assertNothingFailed();
    }

    // The client mounts from the floor, in a jump off it, or pressed against a wall. The horse it steers stands on the floor, the server pushes it to the wall, takes its saddle and gives it back.
    // A rider does not move by itself, so it keeps its own collision from before the mount, and Boar forwards that one and not the horse's.
    @ParameterizedTest
    @ValueSource(strings = {"floor", "jump", "wall"})
    void forwardsARidersCollisionFromBeforeTheMount(String from) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        // The horse is 1.4 wide, so it can go 0.8 blocks east to this wall, which it cannot step on.
        for (int y = 0; y < 2; y++) {
            this.putBlock(session, player, feet.add(2, y, 0), this.stoneRuntimeId);
        }
        List<BedrockPacket> toClient = new ArrayList<>();
        long tick = 6;
        Set<PlayerAuthInputData> beforeTheMount = Set.of(PlayerAuthInputData.VERTICAL_COLLISION);
        if (from.equals("jump")) {
            PlayerAuthInputPacket jump = authInput();
            jump.setPosition(eyes(feet).add(0, 0.42F, 0));
            jump.setDelta(Vector3f.from(0, (0.42F - 0.08F) * 0.98F, 0));
            jump.getInputData().addAll(List.of(PlayerAuthInputData.JUMPING, PlayerAuthInputData.JUMP_DOWN, PlayerAuthInputData.START_JUMPING));
            jump.setTick(tick++);
            beforeTheMount = Set.of();
            assertEquals(beforeTheMount, collisionFlags(this.toServer(jump, toClient)));
        } else if (from.equals("wall")) {
            SetEntityMotionPacket push = new SetEntityMotionPacket();
            push.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
            push.setMotion(Vector3f.from(2, 0, 0));
            this.server.send(push);
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityMotionPacket.class);
            PlayerAuthInputPacket pushed = authInput();
            pushed.setPosition(eyes(feet).add(1.2F, 0, 0));
            pushed.setDelta(Vector3f.from(0, -0.0784F, 0));
            pushed.setTick(tick++);
            beforeTheMount = Set.of(PlayerAuthInputData.HORIZONTAL_COLLISION, PlayerAuthInputData.VERTICAL_COLLISION);
            assertEquals(beforeTheMount, collisionFlags(this.toServer(pushed, toClient)));
        }
        Vector3f horseAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        this.rideASaddledHorse(session, player, horseAt);
        List<Set<PlayerAuthInputData>> collisions = new ArrayList<>();
        for (int n = 0; n < 4; n++) {
            collisions.add(collisionFlags(this.toServer(horseInputWithNoKeys(horseAt, tick++), toClient)));
        }
        this.pushTheHorse(session, player, Vector3f.from(1, -0.0784F, 0));
        collisions.add(collisionFlags(this.toServer(horseInputWithNoKeys(horseAt.add(0.8F, 0, 0), tick++), toClient)));
        this.setSaddledHorseFlags(session, player, false, null);
        for (int n = 0; n < 2; n++) {
            PlayerAuthInputPacket followed = authInput();
            followed.setPosition(horseAt.add(0, 2.4F, 0));
            followed.setTick(tick++);
            collisions.add(collisionFlags(this.toServer(followed, toClient)));
        }
        this.setSaddledHorseFlags(session, player, true, null);
        for (int n = 0; n < 2; n++) {
            collisions.add(collisionFlags(this.toServer(horseInputWithNoKeys(horseAt, tick++), toClient)));
        }
        assertEquals(Collections.nCopies(9, beforeTheMount), collisions, onLoop(session, () -> player.getMovementTrace().dump("")));
        this.assertNothingFailed();
    }

    // The player walks into a wall, rides a pig that stands in a ladder, and gets off it. The player still has the sideways collision from before the mount, but only a collision of the step itself climbs, so its first step on foot does not.
    @Test
    void doesNotClimbOnTheFirstStepOnFootAfterARideWithTheCollisionFromBeforeTheMount() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        for (int y = 0; y < 2; y++) {
            this.putBlock(session, player, feet.add(1, y, 0), this.stoneRuntimeId);
        }
        Vector3i ladder = feet.add(0, 0, 3);
        for (int y = 0; y < 3; y++) {
            this.putBlock(session, player, ladder.add(1, y, 0), this.stoneRuntimeId);
            this.putBlock(session, player, ladder.add(0, y, 0), this.state("minecraft:ladder", "facing_direction", 4));
        }
        List<BedrockPacket> toClient = new ArrayList<>();
        Vector3f atTheWall = eyes(feet).add(0.2F, 0, 0);
        this.teleportsOnto(session, player, atTheWall, 6, toClient);
        for (long tick = 7; tick < 10; tick++) {
            PlayerAuthInputPacket input = authInput();
            input.setRotation(Vector3f.from(0, -90, -90));
            input.setPosition(atTheWall);
            input.setDelta(Vector3f.from(0, -0.0784F, 0));
            input.setMotion(Vector2f.from(0, 1));
            input.setRawMoveVector(Vector2f.from(0, 1));
            input.setAnalogMoveVector(Vector2f.from(0, 1));
            input.getInputData().add(PlayerAuthInputData.UP);
            input.setTick(tick);
            this.toServer(input, toClient);
        }
        Vector3f pig = Vector3f.from(ladder.getX() + 0.5F, ladder.getY() + 1, ladder.getZ() + 0.5F);
        this.rideAPig(session, player, pig, -90, Vector3f.from(0, 1.62F, 0));
        for (long tick = 10; tick < 13; tick++) {
            PlayerAuthInputPacket seated = authInput();
            seated.setPosition(pig.add(0, 1.62F, 0));
            seated.setTick(tick);
            this.toServer(seated, toClient);
        }
        this.unlink(session, player, PIG_UNIQUE_ID);
        Vector3f eyes = onLoop(session, () -> player.stateVector.position.toVector3f().add(0, player.getPlayerYOffset(), 0));
        PlayerAuthInputPacket step = authInput();
        step.setRotation(Vector3f.from(0, -90, -90));
        step.setPosition(eyes);
        step.setDelta(Vector3f.from(0, -0.08F * 0.98F, 0));
        step.setTick(13);
        assertEquals(List.of(), this.violationsWhile(player, () -> this.toServer(step, toClient)));
        assertFalse(onLoop(session, () -> player.getTeleportUtil().hasPendingCorrection()));
    }

    private static Set<PlayerAuthInputData> collisionFlags(PlayerAuthInputPacket input) {
        Set<PlayerAuthInputData> flags = EnumSet.of(PlayerAuthInputData.HORIZONTAL_COLLISION, PlayerAuthInputData.VERTICAL_COLLISION);
        flags.retainAll(input.getInputData());
        return flags;
    }

    // Has the server push the driven horse and the client answer, so the next input's tick starts with this motion.
    private void pushTheHorse(Session session, BoarPlayer player, Vector3f motion) throws Exception {
        SetEntityMotionPacket push = new SetEntityMotionPacket();
        push.setRuntimeEntityId(HORSE_RUNTIME_ID);
        push.setMotion(motion);
        this.server.send(push);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).getAcknowledgedMotion() != null);
    }

    // An input of a client that drives the horse with no keys held and claims this position for it
    private static PlayerAuthInputPacket horseInputWithNoKeys(Vector3f position, long tick) {
        PlayerAuthInputPacket input = authInput();
        input.setPosition(position);
        input.setDelta(Vector3f.from(0, -0.0784F, 0));
        input.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
        input.setPredictedVehicle(HORSE_UNIQUE_ID);
        input.setTick(tick);
        return input;
    }

    // Puts the player on a saddled horse on the floor, and has the client steer it where it stands from tick 6 to 9. Returns the horse's position.
    private Vector3f driveAHorseWhereItStands(Session session, BoarPlayer player) throws Exception {
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f horseAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        this.rideASaddledHorse(session, player, horseAt);
        this.steersTheHorseWhereItStands(session, player, horseAt, 6, new ArrayList<>());
        return horseAt;
    }

    // The client rides a horse or a boat for 27 inputs, most of them east into a stone wall, while the server sends the ride motions, moves it at tick 24 and at tick 29 adds
    // another actor with the ride's runtime ID. The expected file has two lines for each input: the ride's body, the ride and seat Boar tracks, whether Boar held the ride and
    // what it forwarded, then the player's own state and the offset Boar judged the input by. Under them is each correction Boar sent while it handled that input.
    @ParameterizedTest
    @CsvSource({"saddledHorse,false", "saddledHorse,true", "flaglessHorse,false", "flaglessHorse,true", "unsaddledHorse,false", "unsaddledHorse,true", "waterHorse,false",
            "waterHorse,true", "boatDriver,false", "boatDriver,true", "droppedFlagHorse,false", "droppedFlagHorse,true", "alternatingFlagHorse,false",
            "alternatingFlagHorse,true", "newDriverBoat,false", "newDriverBoat,true", "buoyantBoat,false", "buoyantBoat,true", "buoyantBoatWithoutWaves,true",
            "vehicleFormHorse,false", "vehicleFormHorse,true", "saddleTakenHorse,false", "nearMountHorse,false", "noAiHorse,false", "icyHorse,false", "honeyHorse,false",
            "eastChunkHorse,false", "speedlessHorse,false", "unloadedChunkHorse,false", "missingChunksHorse,true", "missingChunksWaterHorse,false",
            "missingChunksBoat,true", "awaitedFloorBoat,false"})
    void drivesARideIntoAWallWhileTheServerMovesAndReplacesIt(String ride, boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        // The missingChunks rides get only their own chunk, so the stone wall does not stop their speed, and the water horse does not hop over its wall of one block.
        boolean oneChunk = ride.equals("unloadedChunkHorse") || ride.startsWith("missingChunks");
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5, 1, oneChunk ? 0 : 1);
        // unloadedChunkHorse stands in the chunk east of the spawn too, which the server never sent, so no block can be put there.
        if (ride.endsWith("ChunkHorse")) {
            feet = feet.add(16, 0, 0);
        }
        if (!ride.equals("unloadedChunkHorse")) {
            for (int y = 0; y < (ride.equals("missingChunksWaterHorse") ? 1 : 4); y++) {
                for (int dz = -1; dz <= 1; dz++) {
                    this.putBlock(session, player, feet.add(3, y, dz), this.stoneRuntimeId);
                }
            }
        }
        int water = this.table().defaultIndex("minecraft:water");
        for (int dz = -1; dz <= 1; dz++) {
            if (ride.equals("waterHorse") || ride.equals("missingChunksWaterHorse")) {
                for (int dx = -1; dx < 3; dx++) {
                    this.putBlock(session, player, feet.add(dx, 0, dz), dx >= 1 ? this.state("minecraft:flowing_water", "liquid_depth", 2) : water);
                }
            } else if (ride.startsWith("buoyantBoat")) {
                // The buoyant boats start under the surface of water that flows towards the wall.
                for (int dx = -2; dx < 3; dx++) {
                    this.putBlock(session, player, feet.add(dx, 0, dz), dx >= 1 ? this.state("minecraft:flowing_water", "liquid_depth", 2) : water);
                    if (dx <= 0) {
                        this.putBlock(session, player, feet.add(dx, 1, dz), water);
                    }
                }
            } else if (ride.equals("icyHorse")) {
                for (int dx = 0; dx < 2; dx++) {
                    this.putBlock(session, player, feet.add(dx, -1, dz), this.table().defaultIndex("minecraft:ice"));
                }
            } else if (ride.equals("honeyHorse")) {
                for (int dx = 0; dx < 2; dx++) {
                    this.putBlock(session, player, feet.add(dx, -1, dz), this.table().defaultIndex("minecraft:honey_block"));
                }
                this.putBlock(session, player, feet.add(2, 0, dz), this.stoneRuntimeId);
            }
        }
        if (ride.equals("awaitedFloorBoat")) {
            // The client still asks for the section under the boat, so the boat rests on that one's top.
            this.server.send(requestedChunk(feet.getX() >> 4, feet.getZ() >> 4, 5));
            this.server.send(new Flush());
            this.answerLatencyAfter(LevelChunkPacket.class);
            feet = feet.add(0, 15, 0);
        }
        this.disableMitigations(session, player, mitigationsOff);
        Vector3f at = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        boolean horse = ride.endsWith("Horse");
        long runtimeId = horse ? HORSE_RUNTIME_ID : BOAT_RUNTIME_ID;
        long uniqueId = horse ? HORSE_UNIQUE_ID : BOAT_UNIQUE_ID;
        switch (ride) {
            case "saddledHorse", "waterHorse", "droppedFlagHorse", "alternatingFlagHorse", "vehicleFormHorse", "saddleTakenHorse", "nearMountHorse", "icyHorse", "honeyHorse",
                 "eastChunkHorse", "unloadedChunkHorse", "missingChunksHorse", "missingChunksWaterHorse" ->
                    this.rideAHorseThatFacesEast(session, player, at, true, EntityFlag.TAMED, EntityFlag.SADDLED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP, EntityFlag.HAS_GRAVITY);
            // Boar cannot tell whether the server drives a horse with no flags. The server drives the unsaddled one.
            case "flaglessHorse" -> this.rideAHorseThatFacesEast(session, player, at, true);
            case "unsaddledHorse" -> this.rideAHorseThatFacesEast(session, player, at, true, EntityFlag.HAS_GRAVITY);
            case "speedlessHorse" -> this.rideAHorseThatFacesEast(session, player, at, false);
            case "noAiHorse" ->
                    this.rideAHorseThatFacesEast(session, player, at, true, EntityFlag.TAMED, EntityFlag.SADDLED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP, EntityFlag.HAS_GRAVITY, EntityFlag.NO_AI);
            case "boatDriver", "missingChunksBoat", "awaitedFloorBoat" -> at = this.driveABoat(session, player, feet, Vector3f.from(0, 1, 0), new ArrayList<>());
            case "newDriverBoat" -> {
                at = this.driveABoat(session, player, feet, Vector3f.from(0, 1, 0), new ArrayList<>());
                // The server gives the boat to the empty back seat and back, so the player becomes its driver again and Boar waits for an input that claims the boat.
                for (byte seat : new byte[] {1, 0}) {
                    SetEntityDataPacket control = new SetEntityDataPacket();
                    control.setRuntimeEntityId(BOAT_RUNTIME_ID);
                    control.getMetadata().put(EntityDataTypes.CONTROLLING_RIDER_SEAT_INDEX, seat);
                    this.server.send(control);
                    this.server.send(new Flush());
                    this.answerUntil(session, () -> player.getVehicleData().driver == (seat == 0));
                }
            }
            case "buoyantBoat" -> at = this.driveABoat(session, player, at.add(0, 0.6F, 0), Vector3f.from(0, 1, 0), "waves", new ArrayList<>());
            case "buoyantBoatWithoutWaves" -> at = this.driveABoat(session, player, at.add(0, 0.6F, 0), Vector3f.from(0, 1, 0), "none", new ArrayList<>());
            default -> throw new IllegalArgumentException("unknown ride " + ride);
        }
        List<String> lines = Collections.synchronizedList(new ArrayList<>());
        BlockingQueue<Long> handled = new LinkedBlockingQueue<>();
        JudgedOffset judged = new JudgedOffset(player);
        onLoop(session, () -> player.getCheckHolder().put(JudgedOffset.class, judged));
        this.insert(new BoarPacketHook() {
            private int line;

            @Override
            public void before(BoarPacketContext context, boolean fromClient) {
                if (fromClient && context.packet() instanceof PlayerAuthInputPacket) {
                    this.line = lines.size();
                    lines.add(null);
                    lines.add(null);
                    judged.offset = null;
                }
            }

            @Override
            public void after(BoarPacketContext context, boolean fromClient) {
                if (fromClient && context.packet() instanceof PlayerAuthInputPacket input) {
                    lines.set(this.line, rideState(player, input, context.cancelled()));
                    lines.set(this.line + 1, playerState(player, input, judged.offset));
                    handled.add(input.getTick());
                } else if (!fromClient && context.packet() instanceof CorrectPlayerMovePredictionPacket correction) {
                    lines.add("correction tick=" + correction.getTick() + " " + correction.getPredictionType() + " position=" + correction.getPosition()
                            + " delta=" + correction.getDelta() + " onGround=" + correction.isOnGround());
                }
            }

            @Override
            public boolean readsOnly() {
                return true;
            }
        });
        List<NetworkStackLatencyPacket> got = new ArrayList<>();
        long sentNs = 0;
        // The first motion comes on the mount tick of nearMountHorse and on the tick after the mount of noAiHorse. icyHorse and honeyHorse get their only motion at tick 20, so they stay on the ice and the honey until then.
        int firstMotion = switch (ride) {
            case "nearMountHorse" -> 9;
            case "noAiHorse" -> 10;
            case "icyHorse", "honeyHorse" -> 20;
            default -> 12;
        };
        for (long tick = 9; tick < 36; tick++) {
            if (tick == 14 && (ride.equals("flaglessHorse") || ride.equals("unsaddledHorse") || ride.equals("speedlessHorse"))) {
                SetEntityDataPacket saddle = new SetEntityDataPacket();
                saddle.setRuntimeEntityId(HORSE_RUNTIME_ID);
                for (EntityFlag flag : List.of(EntityFlag.TAMED, EntityFlag.SADDLED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP, EntityFlag.HAS_GRAVITY)) {
                    saddle.getMetadata().setFlag(flag, true);
                }
                this.server.send(saddle);
                this.server.send(new Flush());
                got.addAll(this.latencyAfter(SetEntityDataPacket.class));
            }
            if (tick == 14 && ride.equals("saddleTakenHorse")) {
                SetEntityDataPacket unsaddle = new SetEntityDataPacket();
                unsaddle.setRuntimeEntityId(HORSE_RUNTIME_ID);
                unsaddle.getMetadata().setFlag(EntityFlag.SADDLED, false);
                unsaddle.getMetadata().setFlag(EntityFlag.WASD_CONTROLLED, false);
                this.server.send(unsaddle);
                this.server.send(new Flush());
                got.addAll(this.latencyAfter(SetEntityDataPacket.class));
            }
            if (tick == firstMotion || tick == 20) {
                SetEntityMotionPacket motion = new SetEntityMotionPacket();
                motion.setRuntimeEntityId(runtimeId);
                motion.setMotion(Vector3f.from(0.3F, 0.2F, 0));
                this.server.send(motion);
                this.server.send(new Flush());
                got.addAll(this.latencyAfter(SetEntityMotionPacket.class));
            }
            // Where Boar seats the rider of a ride the server drives depends on when the inputs come, so saddleTakenHorse gets no move.
            if (tick == 24 && !ride.equals("saddleTakenHorse")) {
                MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
                move.setRuntimeEntityId(runtimeId);
                move.setPosition(at.add(0.5F, 0.2F, 0));
                move.setRotation(Vector3f.from(0, -90, -90));
                move.setTeleported(ride.startsWith("buoyantBoat"));
                this.server.send(move);
                this.server.send(new Flush());
                got.addAll(this.latencyAfter(MoveEntityAbsolutePacket.class));
            }
            if (tick == 29) {
                AddEntityPacket other = this.addEntity(runtimeId, uniqueId + 100, horse ? "minecraft:horse" : "minecraft:boat");
                other.setPosition(at.add(1, 0, 0));
                this.server.send(other);
                this.server.send(new Flush());
                got.addAll(this.latencyAfter(AddEntityPacket.class));
            }
            PlayerAuthInputPacket input = authInput();
            input.setRotation(Vector3f.from(0, -90, -90));
            // The horses claim the seat, 2.4 over the horse. The client mounts nearMountHorse 0.08 east of where the horse stands, and claims noAiHorse at rest where it
            // stands for two inputs.
            boolean nearMount = tick == 9 && ride.equals("nearMountHorse");
            boolean atRest = tick <= 10 && ride.equals("noAiHorse");
            boolean vehicleForm = ride.equals("vehicleFormHorse");
            float east = atRest || vehicleForm ? 0 : Math.min(tick - 9, 12) * 0.15F + (nearMount ? 0.08F : 0);
            input.setPosition(at.add(east, horse && !nearMount && !atRest && !vehicleForm ? 2.4F : 0, 0));
            if (vehicleForm) {
                // The client claims the horse where it stands, with a speed east so small that Boar accepts it and takes the client's velocity.
                input.setDelta(Vector3f.from(5.0E-5F, -0.0784F, 0));
            } else {
                input.setDelta(Vector3f.from(atRest ? 0 : 0.15F, -0.0784F, 0));
                holdingForward(input);
            }
            boolean riderForm = ride.equals("droppedFlagHorse") && tick >= 18 || (ride.equals("alternatingFlagHorse") || ride.equals("newDriverBoat")) && tick % 2 == 1;
            if (!riderForm) {
                input.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
                input.setPredictedVehicle(uniqueId);
                input.setVehicleRotation(Vector2f.from(0, -90));
            }
            input.setTick(tick);
            sentNs = this.answerWithInput(session, player, got, input, sentNs);
            assertEquals(tick, handled.poll(10, TimeUnit.SECONDS), "Boar did not handle the input of tick " + tick + " within 10 seconds");
        }
        // Boar sent its last correction before this packet, so once the client has it the corrections are all recorded.
        this.server.send(new SetTimePacket());
        this.server.send(new Flush());
        this.client.await(SetTimePacket.class);
        List<String> actual = onLoop(session, () -> new ArrayList<>(lines));
        String name = "rides/" + ride + (mitigationsOff ? "-mitigations-off" : "") + ".txt";
        List<String> expected = List.of();
        try (InputStream file = BoarSessionTest.class.getResourceAsStream(name)) {
            if (file != null) {
                expected = new String(file.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
            }
        }
        // On a difference the whole text goes to build/rides. To take an intended change, copy that file over the expected one.
        Path written = Path.of("build").resolve(name).toAbsolutePath();
        if (!actual.equals(expected)) {
            Files.createDirectories(written.getParent());
            Files.writeString(written, String.join("\n", actual) + "\n");
        }
        for (int i = 0; i < Math.min(expected.size(), actual.size()); i++) {
            String line = actual.get(i);
            assertEquals(expected.get(i), line, name + " at " + line.substring(0, line.indexOf(" ", line.indexOf("tick="))) + ", the whole text is in " + written);
        }
        assertEquals(expected.size(), actual.size(), name + ": the line count differs, the whole text is in " + written);
        this.assertNothingFailed();
    }

    // The player drives a saddled donkey without moving it, while the server moves the donkey half a block east. Then the donkey dies and the server takes its saddle. The client
    // stays on for two more inputs and leaves the donkey from where it drove it, and not from where the server has it.
    @Test
    void leavesADyingDonkeyFromWhereTheClientDroveIt() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i floor = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        // Boar keeps the result of a donkey's move only when it knows every block the move reads, down to a block below its step down, and it does not know the blocks under
        // the chunk's floor. So the donkey stands on a pillar two blocks high.
        this.putBlock(session, player, floor, this.stoneRuntimeId);
        this.putBlock(session, player, floor.add(0, 1, 0), this.stoneRuntimeId);
        Vector3i feet = floor.add(0, 2, 0);
        Vector3f at = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        this.rideAHorse(session, player, "minecraft:donkey", at, true, 0, EntityFlag.TAMED, EntityFlag.SADDLED, EntityFlag.WASD_CONTROLLED, EntityFlag.HAS_GRAVITY);
        List<NetworkStackLatencyPacket> got = new ArrayList<>();
        long sentNs = 0;
        long tick = 9;
        for (; tick < 16; tick++) {
            if (tick == 12) {
                MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
                move.setRuntimeEntityId(HORSE_RUNTIME_ID);
                move.setPosition(at.add(0.5F, 0, 0));
                move.setRotation(Vector3f.ZERO);
                move.setOnGround(true);
                this.server.send(move);
                this.server.send(new Flush());
                got.addAll(this.latencyAfter(MoveEntityAbsolutePacket.class));
            }
            PlayerAuthInputPacket input = authInput();
            input.setPosition(at);
            input.setDelta(Vector3f.from(0, -0.0784F, 0));
            input.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
            input.setPredictedVehicle(HORSE_UNIQUE_ID);
            input.setVehicleRotation(Vector2f.ZERO);
            input.setTick(tick);
            sentNs = this.answerWithInput(session, player, got, input, sentNs);
        }
        EntityEventPacket death = new EntityEventPacket();
        death.setRuntimeEntityId(HORSE_RUNTIME_ID);
        death.setType(EntityEventType.DEATH);
        this.server.send(death);
        SetEntityDataPacket unsaddle = new SetEntityDataPacket();
        unsaddle.setRuntimeEntityId(HORSE_RUNTIME_ID);
        unsaddle.getMetadata().setFlag(EntityFlag.SADDLED, false);
        unsaddle.getMetadata().setFlag(EntityFlag.WASD_CONTROLLED, false);
        this.server.send(unsaddle);
        this.server.send(new Flush());
        got.addAll(this.latencyAfter(SetEntityDataPacket.class));
        for (int i = 0; i < 2; i++) {
            sentNs = this.answerWithInput(session, player, got, riderInput(new Vec3(at).add(0, 2.4F, 0), tick++), sentNs);
        }
        PlayerAuthInputPacket leave = authInput();
        leave.setPosition(eyes(feet));
        leave.setDelta(Vector3f.from(0, -0.0784F, 0));
        leave.setTick(tick);
        this.answerWithInput(session, player, got, leave, sentNs);
        BedrockPacket packet;
        do {
            packet = this.server.await();
        } while (!(packet instanceof PlayerAuthInputPacket sent && sent.getTick() == leave.getTick()));
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        assertNull(onLoop(session, player::getVehicleData), trace);
        assertEquals(new Vec3(at.getX(), at.getY() + 0.001F, at.getZ()).toString(), onLoop(session, () -> player.stateVector.position.toString()), trace);
        this.assertNothingFailed();
    }

    // The player drives a saddled horse on the floor without moving it. Either it asks to leave and sends its next input on foot, so the client leaves on its own before
    // the server answers, onto the floor a block north of the seat; or the horse dies while a push moves it east, and the client drives it for two more inputs and leaves it
    // where it is then (measured on a real client). Boar puts the player there, 0.001 over the floor, from where it holds the horse.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void leavesAStillDrivenHorse(boolean dies) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3f at = this.driveAHorseWhereItStands(session, player);
        Vector3i feet = at.toInt();
        assertTrue(onLoop(session, () -> player.getVehicleData().boarSimulatesRide));
        List<BedrockPacket> toClient = new ArrayList<>();
        long tick = 10;
        if (dies) {
            SetEntityMotionPacket push = new SetEntityMotionPacket();
            push.setRuntimeEntityId(HORSE_RUNTIME_ID);
            push.setMotion(Vector3f.from(0.6F, 0, 0));
            this.server.send(push);
            EntityEventPacket death = new EntityEventPacket();
            death.setRuntimeEntityId(HORSE_RUNTIME_ID);
            death.setType(EntityEventType.DEATH);
            this.server.send(death);
            this.server.send(new Flush());
            this.answerLatencyAfter(EntityEventPacket.class);
            for (; tick < 12; tick++) {
                this.toServer(this.horseInput(session, player, feet, tick, false, 0), toClient);
            }
        } else {
            InteractPacket leave = new InteractPacket();
            leave.setAction(InteractPacket.Action.LEAVE_VEHICLE);
            leave.setRuntimeEntityId(HORSE_RUNTIME_ID);
            leave.setMousePosition(Vector3f.ZERO);
            this.client.session.get().sendPacket(leave);
        }
        Vec3 horse = onLoop(session, () -> player.getVehicleData() == null ? new Vec3(player.stateVector.position.x + player.drawnMove.x, at.getY(), at.getZ()) : player.mover().position().clone());
        assertTrue(!dies || horse.x > at.getX() + 0.6F, horse.toString());
        Vec3 exitFeet = new Vec3(horse.x, 1.0009998F, dies ? at.getZ() : at.getZ() - 1);
        PlayerAuthInputPacket onFoot = authInput();
        Vector3f exitEyes = Vector3f.from(exitFeet.x, 1.0009998F + 1.62001F, exitFeet.z);
        onFoot.setPosition(exitEyes);
        onFoot.setDelta(Vector3f.from(0, -0.0784F, 0));
        onFoot.setTick(tick);
        this.toServer(onFoot, toClient);
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        assertNull(onLoop(session, player::getVehicleData), trace);
        assertTrue(dies || trace.contains("the client left it on its own before the server answered"), trace);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        assertEquals(exitFeet.toString(), onLoop(session, () -> player.stateVector.position.toString()), trace);
        assertEquals(exitFeet.y + onLoop(session, player::getPlayerYOffset), onLoop(session, () -> player.nativeOriginY), trace);
        assertEquals(onLoop(session, () -> player.dimensions.getBoxAt(exitFeet).toString()), onLoop(session, () -> player.aabbShape.boundingBox.toString()), trace);
        assertEquals(onLoop(session, () -> new Vec3(exitEyes).down(player.getPlayerYOffset()).toString()), onLoop(session, () -> player.claim.position().toString()), trace);
        this.assertNothingFailed();
    }

    // The player drives a saddled horse, which a push moves east, while the server's own horse stands. The server takes the saddle and names the place of its horse, in front of the new flags or behind them. The client ignores that place, and the horse stops where the client drove it, with the player on it (measured on a real client).
    // Then it goes to the place that the server names next. Not corrected.
    @ParameterizedTest(name = "names its place behind the flags: {0}")
    @ValueSource(booleans = {false, true})
    void stopsAnUnsaddledHorseWhereItsRiderDroveIt(boolean behind) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f at = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        this.rideASaddledHorse(session, player, at);
        List<BedrockPacket> toClient = new ArrayList<>();
        for (long tick = 6; tick < 14; tick++) {
            if (tick == 8) {
                SetEntityMotionPacket push = new SetEntityMotionPacket();
                push.setRuntimeEntityId(HORSE_RUNTIME_ID);
                push.setMotion(Vector3f.from(0.6F, 0, 0));
                this.server.send(push);
                this.server.send(new Flush());
                this.answerLatencyAfter(SetEntityMotionPacket.class);
            }
            this.toServer(this.horseInput(session, player, feet, tick, false, 0), toClient);
        }
        Vec3 horse = onLoop(session, () -> player.mover().position().clone());
        assertTrue(horse.x > at.getX() + 0.5F, horse.toString());
        SetEntityDataPacket unsaddle = new SetEntityDataPacket();
        unsaddle.setRuntimeEntityId(HORSE_RUNTIME_ID);
        unsaddle.getMetadata().setFlag(EntityFlag.SADDLED, false);
        unsaddle.getMetadata().setFlag(EntityFlag.WASD_CONTROLLED, false);
        for (BedrockPacket packet : behind ? List.of(unsaddle, horseMove(at)) : List.of(horseMove(at), unsaddle)) {
            this.server.send(packet);
        }
        this.server.send(new Flush());
        this.answerUntil(session, () -> !player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).isTamedAndSaddled());
        Vec3 seat = horse.add(0, 2.4F, 0);
        for (long tick = 14; tick < 17; tick++) {
            this.toServer(riderInput(seat, tick), toClient);
            assertEquals(seat.toString(), onLoop(session, () -> player.getVehicleData().riderSeat.toString()));
        }
        this.server.send(horseMove(at.add(2, 0, 0)));
        this.server.send(new Flush());
        this.answerLatencyAfter(MoveEntityAbsolutePacket.class);
        FollowerHistory shown = onLoop(session, () -> player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).getFollowerHistory());
        for (long tick = 17; tick < 27; tick++) {
            this.toServer(riderInput(onLoop(session, () -> new Vec3(shown.x(), shown.y() + 2.4F, shown.z())), tick), toClient);
        }
        assertEquals(at.getX() + 2, onLoop(session, () -> player.getVehicleData().riderSeat.x));
        toClient.addAll(this.client.received);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        this.assertNothingFailed();
    }

    private static MoveEntityAbsolutePacket horseMove(Vector3f feet) {
        MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
        move.setRuntimeEntityId(HORSE_RUNTIME_ID);
        move.setPosition(feet);
        move.setRotation(Vector3f.from(0, -90, -90));
        move.setOnGround(true);
        return move;
    }

    // An input of a rider that does not steer, with its origin here
    private static PlayerAuthInputPacket riderInput(Vec3 origin, long tick) {
        PlayerAuthInputPacket input = authInput();
        input.setPosition(origin.toVector3f());
        input.setDelta(Vector3f.ZERO);
        input.setTick(tick);
        return input;
    }

    // The player drives a boat or a saddled horse without moving it, and the server unlinks it with the immediate bit and no teleport, or removes it. Boar ends the ride 0.001 over the vehicle's feet, and puts the player's box there.
    @ParameterizedTest(name = "boat {0}, removed {1}")
    @CsvSource({"false, false", "false, true", "true, false", "true, true"})
    void endsADrivenRideOverTheVehiclesFeet(boolean boat, boolean removed) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vec3 body;
        long unique;
        if (boat) {
            Vector3f boatAt = this.driveABoat(session, player, new ArrayList<>());
            body = new Vec3(boatAt.getX(), boatAt.getY() - VehicleType.BOAT_OFFSET, boatAt.getZ());
            unique = BOAT_UNIQUE_ID;
        } else {
            body = new Vec3(this.driveAHorseWhereItStands(session, player));
            unique = HORSE_UNIQUE_ID;
        }
        assertTrue(onLoop(session, () -> player.getVehicleData().boarSimulatesRide));
        if (removed) {
            RemoveEntityPacket remove = new RemoveEntityPacket();
            remove.setUniqueEntityId(unique);
            this.server.send(remove);
        } else {
            SetEntityLinkPacket unlink = new SetEntityLinkPacket();
            unlink.setEntityLink(new EntityLinkData(unique, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.REMOVE, true, false));
            this.server.send(unlink);
        }
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() == null);
        Vec3 exit = new Vec3(body.x, 1.0009998F, body.z);
        PlayerAuthInputPacket onFoot = authInput();
        onFoot.setPosition(Vector3f.from(exit.x, 1.0009998F + 1.62001F, exit.z));
        onFoot.setDelta(Vector3f.from(0, -0.0784F, 0));
        onFoot.setTick(20);
        List<BedrockPacket> toClient = new ArrayList<>();
        this.toServer(onFoot, toClient);
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        assertEquals(exit.toString(), onLoop(session, () -> player.stateVector.position.toString()), trace);
        assertEquals(onLoop(session, () -> player.dimensions.getBoxAt(exit).toString()), onLoop(session, () -> player.aabbShape.boundingBox.toString()), trace);
        assertEquals(new Vec3(0, -0.0784F, 0).toString(), onLoop(session, () -> player.stateVector.velocity.toString()), trace);
        assertEquals(exit.y + onLoop(session, player::getPlayerYOffset), onLoop(session, () -> player.nativeOriginY), trace);
        this.assertNothingFailed();
    }

    // With the alert threshold at 1 and a drift of 0.05, the player drives a saddled horse where it stands and then claims it 0.9 east, 0.02 up and 0.03 south. Boar moves
    // the horse 0.05 east and 0.03 south toward the claim and keeps its own Y. With stone 2 blocks east, the horse's box at the claim touches the stone and at Boar's
    // position it does not, so Boar keeps its position; the player's box would touch the stone at neither. With stone right over the horse, only the player's box
    // would touch it, so Boar still drifts.
    @ParameterizedTest
    @ValueSource(strings = {"none", "east", "over"})
    void driftsADrivenHorseTowardTheClaimOnlyWhereItsBoxTouchesTheSame(String stone) throws Exception {
        float alert = Boar.getConfig().alertThreshold();
        float drift = Boar.getConfig().positionDriftAmount();
        try {
            Boar.getConfig().setAlertThreshold(1);
            Boar.getConfig().setPositionDriftAmount(0.05F);
            Session session = this.spawn();
            BoarPlayer player = this.inSurvival(session);
            Vector3f horseAt = this.driveAHorseWhereItStands(session, player);
            if (!stone.equals("none")) {
                this.putBlock(session, player, horseAt.toInt().add(stone.equals("east") ? 2 : 0, stone.equals("east") ? 0 : 2, 0), this.stoneRuntimeId);
            }
            Vector3f claim = horseAt.add(0.9F, 0.02F, 0.03F);
            List<BedrockPacket> toClient = new ArrayList<>();
            // Boar checks no offset in the player's first 10 inputs.
            this.toServer(horseInputWithNoKeys(horseAt, 10), toClient);
            Vector3f forwarded = this.toServer(horseInputWithNoKeys(claim, 11), toClient).getPosition();
            String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
            Vec3 expected = stone.equals("east") ? new Vec3(horseAt) : new Vec3(horseAt.getX() + 0.05F, horseAt.getY(), claim.getZ());
            assertEquals(expected.toString(), onLoop(session, () -> player.judged().position().toString()), trace);
            assertEquals(expected.toVector3f(), forwarded, trace);
            this.toServer(horseInputWithNoKeys(claim, 12), toClient);
            this.toServer(horseInputWithNoKeys(claim, 13), toClient);
            this.client.received.drainTo(toClient);
            assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
            this.assertNothingFailed();
        } finally {
            Boar.getConfig().setAlertThreshold(alert);
            Boar.getConfig().setPositionDriftAmount(drift);
        }
    }

    // With the alert threshold at 1 and a drift of 0.05, the player drives a saddled horse where it stands, with stone 2 blocks east, and then twice claims its own seat 0.9 east,
    // 0.02 up and 0.03 south of where Boar has it, without IN_CLIENT_PREDICTED_IN_VEHICLE. Only the horse's box would touch the stone there, so Boar forwards the seat 0.05 east and
    // 0.03 south each time, and does not move the horse.
    @Test
    void driftsTheDriverOfAHorseTowardItsOwnClaimByItsOwnBox() throws Exception {
        float alert = Boar.getConfig().alertThreshold();
        float drift = Boar.getConfig().positionDriftAmount();
        try {
            Boar.getConfig().setAlertThreshold(1);
            Boar.getConfig().setPositionDriftAmount(0.05F);
            Session session = this.spawn();
            BoarPlayer player = this.inSurvival(session);
            Vector3f horseAt = this.driveAHorseWhereItStands(session, player);
            this.putBlock(session, player, horseAt.toInt().add(2, 0, 0), this.stoneRuntimeId);
            Vector3f seat = horseAt.add(0, 2.4F, 0);
            List<BedrockPacket> toClient = new ArrayList<>();
            List<Vector3f> forwarded = new ArrayList<>();
            // Boar checks no offset in the player's first 10 inputs.
            this.toServer(horseInputWithNoKeys(horseAt, 10), toClient);
            for (long tick = 11; tick < 13; tick++) {
                forwarded.add(this.toServer(lookingEast(seat.add(0.9F, 0.02F, 0.03F), tick), toClient).getPosition());
            }
            String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
            assertEquals(Collections.nCopies(2, Vector3f.from(seat.getX() + 0.05F, seat.getY(), seat.getZ() + 0.03F)), forwarded, trace);
            assertEquals(new Vec3(horseAt).toString(), onLoop(session, () -> player.mover().position().toString()), trace);
            this.assertNothingFailed();
        } finally {
            Boar.getConfig().setAlertThreshold(alert);
            Boar.getConfig().setPositionDriftAmount(drift);
        }
    }

    // The player drives a boat on a floor around X 2^17, where a float step of X grows from 1/128 to 1/64, and claims it 1/64 east or west. Boar takes the claim when the
    // step is 1/64 at Boar's position or at the claim, and corrects the boat when it is 1/128 at both. In the last row the step is 1/128 once the Prediction check has taken
    // the claim, so only the check sets the position and the native Y.
    @ParameterizedTest
    @CsvSource({"131071.5, 0.015625, 0, false", "131072.5, 0.015625, 0, true", "131072, -0.015625, 0.001, true"})
    void takesTheClaimOfADrivenBoatOneFloatStepOffAroundXTwoToTheSeventeen(float x, float east, float up, boolean taken) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        int z = this.startGame.getPlayerPosition().getFloorZ();
        onLoop(session, () -> {
            player.setPos(new Vec3(x, 1, z + 0.5F));
            return null;
        });
        for (int chunkX : new int[]{131071 >> 4, 131072 >> 4}) {
            this.sendChunk(chunkX, z >> 4, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
            awaitOnLoop(session, () -> player.compensatedWorld.getChunk(chunkX, z >> 4) != null);
        }
        Vector3f boatAt = Vector3f.from(x, 1 + VehicleType.BOAT_OFFSET, z + 0.5F);
        List<BedrockPacket> toClient = new ArrayList<>();
        this.driveABoat(session, player, boatAt, Vector3f.from(0, 1, 0), null, toClient);
        // Boar checks no offset in the player's first 10 inputs.
        for (long tick = 9; tick < 17; tick++) {
            this.toServer(boatInput(boatAt, tick), toClient);
        }
        Vector3f claim = boatAt.add(east, up, 0);
        Vector3f forwarded = this.toServer(boatInput(claim, 17), toClient).getPosition();
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        Vector3f expected = taken ? claim : boatAt;
        assertEquals(expected.getX(), onLoop(session, () -> player.judged().position().x), trace);
        assertEquals(expected.getY(), onLoop(session, () -> player.judged().nativeOriginY()), trace);
        assertEquals(expected, forwarded, trace);
        this.toServer(boatInput(claim, 18), toClient);
        this.client.received.drainTo(toClient);
        assertEquals(!taken, toClient.stream().anyMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        this.assertNothingFailed();
    }

    // Answers every latency packet Boar waits on, in the order they came, in one batch with this input.
    // The answers go with the input so that Boar's guess of whether an answer came alone is the same in every run.
    private long answerWithInput(Session session, BoarPlayer player, List<NetworkStackLatencyPacket> got, PlayerAuthInputPacket input, long previousNs) throws Exception {
        // A client sends an input every 50 ms, and Boar's Timer check drops inputs that come faster.
        TimeUnit.NANOSECONDS.sleep(previousNs + TimeUnit.MILLISECONDS.toNanos(50) - System.nanoTime());
        Field pending = LatencyUtil.class.getDeclaredField("pending");
        pending.setAccessible(true);
        Map<?, ?> waiting = (Map<?, ?>) pending.get(player.getLatencyUtil());
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (true) {
            for (BedrockPacket packet; (packet = this.client.received.poll()) != null; ) {
                if (packet instanceof NetworkStackLatencyPacket latency && latency.isFromServer()) {
                    got.add(latency);
                }
            }
            Set<Long> ids = got.stream().map(NetworkStackLatencyPacket::getTimestamp).collect(Collectors.toSet());
            if (onLoop(session, () -> ids.containsAll(waiting.keySet()))) {
                break;
            }
            assertTrue(System.nanoTime() < deadline, "the client did not get Boar's latency packets within 10 seconds");
            Thread.sleep(5);
        }
        List<BedrockPacket> batch = new ArrayList<>();
        for (NetworkStackLatencyPacket latency : got) {
            batch.add(answerTo(latency));
        }
        batch.add(input);
        got.clear();
        this.client.session.get().getPeer().sendPacketsImmediately(0, 0, batch.toArray(BedrockPacket[]::new));
        return System.nanoTime();
    }

    // The body this input moves, the ride and seat Boar tracks, and the input as Boar forwards it.
    private static String rideState(BoarPlayer player, PlayerAuthInputPacket input, boolean dropped) {
        VehicleData vehicle = player.getVehicleData();
        MovingBody body = player.mover();
        return "tick=" + input.getTick() + " position=" + body.position() + " velocity=" + body.velocity() + " nativeOriginY=" + body.nativeOriginY()
                + " ride=" + vehicle.position + " seat=" + vehicle.riderSeat + " held=" + vehicle.needsVehicleRestart
                + " boarSimulates=" + vehicle.boarSimulatesRide + " clientSimulates=" + vehicle.clientSimulatesRide
                + " forwarded=" + (dropped ? "none" : input.getPosition() + " " + input.getDelta() + " " + collisionFlags(input)) + " prev=" + body.prevPosition();
    }

    // The player's own state after this input, which the ride's body does not show, and the offset Boar judged the input by, if it judged it.
    private static String playerState(BoarPlayer player, PlayerAuthInputPacket input, Float offset) {
        return "player tick=" + input.getTick() + " box=" + player.aabbShape.boundingBox + " onGround=" + player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)
                + " yOffset=" + player.judged().yOffset() + " offset=" + (offset == null ? "none" : offset);
    }

    @CheckInfo(name = "JudgedOffset")
    private static final class JudgedOffset extends BaseCheck implements OffsetHandlerCheck {
        private Float offset;

        JudgedOffset(BoarPlayer player) {
            super(player);
        }

        @Override
        public void onPredictionComplete(float offset) {
            this.offset = offset;
        }
    }

    // The player stands two blocks from a pig while its follower history ticks. Then the server moves the pig 16 blocks away, and the history stops ticking once the pig it
    // shows is over 8 blocks away, short of the pig. When the server then links the player to the pig, Boar seats the rider on the tracked pig, not on that old pose.
    @Test
    void seatsAPigRiderAtTheTrackedPigWhenItsShownPoseStoppedFarAway() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        AddEntityPacket pig = this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID, "minecraft:pig");
        pig.setPosition(Vector3f.from(feet.getX() + 2.5F, feet.getY(), feet.getZ() + 0.5F));
        this.server.send(pig);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID) != null);
        List<BedrockPacket> toClient = new ArrayList<>();
        long tick = 6;
        for (; tick < 9; tick++) {
            this.toServer(standingOn(feet, tick), toClient);
        }
        Vector3f pigAt = Vector3f.from(feet.getX() + 12.5F, feet.getY(), feet.getZ() + 10.5F);
        MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
        move.setRuntimeEntityId(PIG_RUNTIME_ID);
        move.setPosition(pigAt);
        move.setRotation(Vector3f.ZERO);
        move.setOnGround(true);
        this.server.send(move);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getServerPosition().toVector3f().equals(pigAt));
        for (; tick < 20; tick++) {
            this.toServer(standingOn(feet, tick), toClient);
        }
        String shown = onLoop(session, () -> {
            var history = player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getFollowerHistory();
            return history.renderX() + " " + history.renderZ();
        });
        assertNotEquals(pigAt.getX() + " " + pigAt.getZ(), shown);
        Vector3f seatOffset = Vector3f.from(0, 1.2F, 0);
        this.sendSeatOffset(seatOffset);
        this.server.send(link(PIG_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && seatOffset.equals(player.seatOffset));
        assertEquals(this.seatedAt(MathUtil.seatPosition(new Vec3(pigAt), 0, seatOffset), session, player), this.seating(session, player), "shown pig at " + shown);
        this.assertNothingFailed();
    }

    // Geyser sends the seat offset after the link. The client seats the rider only when it runs the link in its next tick, with that offset, so Boar seats the rider with it too.
    @Test
    void seatsAPigRiderWithASeatOffsetSentAfterTheLink() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f seatOffset = Vector3f.from(0.3F, 1.1F, -0.2F);
        Vector3f pigAt = Vector3f.from(feet.getX() + 3.5F, feet.getY(), feet.getZ() + 2.5F);
        AddEntityPacket pig = this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID, "minecraft:pig");
        pig.setPosition(pigAt);
        pig.setRotation(Vector2f.from(0, 90));
        this.server.send(pig);
        this.server.send(link(PIG_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.sendSeatOffset(seatOffset);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && seatOffset.equals(player.seatOffset));
        assertEquals(this.seatedAt(MathUtil.seatPosition(new Vec3(pigAt), 90, seatOffset), session, player), this.seating(session, player));
        this.assertNothingFailed();
    }

    // As above, but the pig's removal is acked before the link, and the pig comes back under the same IDs before the offset. Boar seats the rider with the offset as at a link.
    @Test
    void seatsALateAttachedPigRiderWithASeatOffsetSentAfterThePigIsBack() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f seatOffset = Vector3f.from(0.3F, 1.1F, -0.2F);
        Vector3f pigAt = Vector3f.from(feet.getX() + 3.5F, feet.getY(), feet.getZ() + 2.5F);
        AddEntityPacket pig = this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID, "minecraft:pig");
        pig.setPosition(pigAt);
        pig.setRotation(Vector2f.from(0, 90));
        this.server.send(pig);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID) != null);
        RemoveEntityPacket remove = new RemoveEntityPacket();
        remove.setUniqueEntityId(PIG_UNIQUE_ID);
        this.server.send(remove);
        this.server.send(link(PIG_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null);
        this.server.send(pig);
        this.sendSeatOffset(seatOffset);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData().mountedEntity != null && seatOffset.equals(player.seatOffset));
        assertEquals(this.seatedAt(MathUtil.seatPosition(new Vec3(pigAt), 90, seatOffset), session, player), this.seating(session, player));
        this.assertNothingFailed();
    }


    // The server links the player to a pig five blocks north of it, with the seat 1.2 over the pig. Before the client's first input it hits a cow whose box is 2.3 blocks east
    // of where it stood and out of reach of the seat. The client runs the link only in its next tick, so it may still stand where it stood, and Reach passes the hit.
    @Test
    void passesAHitFromWhereThePlayerStoodRightAfterTheMount() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f pigAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() - 4.5F);
        this.putACowEastOf(session, player, feet);
        this.rideAPig(session, player, pigAt, 0, Vector3f.from(0, 1.2F, 0));
        this.passesAHitOnTheCowFromWhereThePlayerStood(player, feet, pigAt.add(0, 1.2F, 0));
    }

    // As above, but the server removes the pig and links the player to it before the client acks the removal, so the ride starts with no vehicle, and then the pig comes
    // back under the same IDs. The hit comes right after the pig is back.
    @Test
    void passesAHitFromWhereThePlayerStoodRightAfterALateAttach() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f pigAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() - 4.5F);
        this.putACowEastOf(session, player, feet);
        Vector3f seatOffset = Vector3f.from(0, 1.2F, 0);
        this.sendSeatOffset(seatOffset);
        AddEntityPacket pig = this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID, "minecraft:pig");
        pig.setPosition(pigAt);
        this.server.send(pig);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID) != null && seatOffset.equals(player.seatOffset));
        RemoveEntityPacket remove = new RemoveEntityPacket();
        remove.setUniqueEntityId(PIG_UNIQUE_ID);
        this.server.send(remove);
        this.server.send(link(PIG_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null);
        assertNull(onLoop(session, () -> player.getVehicleData().mountedEntity));
        this.server.send(pig);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData().mountedEntity != null);
        this.passesAHitOnTheCowFromWhereThePlayerStood(player, feet, pigAt.add(seatOffset));
    }

    // Adds a cow whose box is 2.3 blocks east of a player standing on this floor block.
    private void putACowEastOf(Session session, BoarPlayer player, Vector3i feet) throws Exception {
        AddEntityPacket cow = this.addEntity(COW_RUNTIME_ID, COW_UNIQUE_ID, "minecraft:cow");
        // The cow's box is 0.9 wide, and Reach grows it by 0.1.
        cow.setPosition(Vector3f.from(feet.getX() + 0.5F + 2.3F + 0.55F, feet.getY(), feet.getZ() + 0.5F));
        this.server.send(cow);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(COW_RUNTIME_ID) != null);
    }

    // Before the ride's first input, which has the rider at this seat, the client hits the cow from the eyes of the player standing on this floor block. Boar must forward the
    // hit with no flags.
    private void passesAHitOnTheCowFromWhereThePlayerStood(BoarPlayer player, Vector3i feet, Vector3f seat) throws Exception {
        InventoryTransactionPacket attack = new InventoryTransactionPacket();
        attack.setTransactionType(InventoryTransactionType.ITEM_USE_ON_ENTITY);
        attack.setActionType(1);
        attack.setRuntimeEntityId(COW_RUNTIME_ID);
        attack.setItemInHand(ItemData.AIR);
        attack.setPlayerPosition(eyes(feet));
        attack.setClickPosition(Vector3f.ZERO);
        // Looking a little down, from the eyes where the player stood the look meets the cow.
        PlayerAuthInputPacket input = lookingEast(seat, 6);
        input.setRotation(Vector3f.from(15, -90, -90));
        input.setInteractRotation(Vector2f.from(15, -90));
        List<BedrockPacket> toServer = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(attack);
            this.client.session.get().sendPacket(input);
            for (BedrockPacket packet; !((packet = this.server.await()) instanceof PlayerAuthInputPacket sent && sent.getTick() == 6); ) {
                toServer.add(packet);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(toServer.stream().anyMatch(packet -> packet instanceof InventoryTransactionPacket hit && hit.getTransactionType() == InventoryTransactionType.ITEM_USE_ON_ENTITY), toServer.toString());
        this.assertNothingFailed();
    }

    // An on-foot input of a player standing still on this floor block
    private static PlayerAuthInputPacket standingOn(Vector3i feet, long tick) {
        PlayerAuthInputPacket input = authInput();
        input.setPosition(eyes(feet));
        input.setDelta(Vector3f.from(0, -0.0784F, 0));
        input.setTick(tick);
        return input;
    }

    // The rider's seat, the X and Z of the body Boar checks, the box, and riderState.
    private String seating(Session session, BoarPlayer player) throws Exception {
        return onLoop(session, () -> "riderSeat=" + player.getVehicleData().riderSeat + " x=" + player.judged().position().x + " z=" + player.judged().position().z
                + " box=" + player.aabbShape.boundingBox) + " " + this.riderState(session, player);
    }

    // seating of a rider held under this seat.
    private String seatedAt(Vec3 seat, Session session, BoarPlayer player) throws Exception {
        return "riderSeat=" + seat + " x=" + seat.x + " z=" + seat.z + " box=" + onLoop(session, () -> riderBox(player, seat)) + " " + this.riderHeldAt(seat.y, session, player);
    }

    // The server saddles a tamed horse the player rides, so the client steers it from where the horse stands. On the first input that steers it, Boar holds the horse there with
    // its native Y at the horse, and forwards the horse's Y.
    @Test
    void startsAHorseSaddledDuringTheRideAtTheTrackedHorse() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f horseAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        float forwardedY = this.saddleAHorseDuringTheRide(session, player, horseAt, Vector3f.from(0, 2.4F, -0.2F));
        assertEquals(horseAt, onLoop(session, () -> player.judged().position().toVector3f()));
        assertEquals("boarSimulates=true y=" + horseAt.getY() + " nativeOriginY=" + horseAt.getY(), this.riderState(session, player));
        assertEquals(horseAt.getY(), forwardedY);
        this.assertNothingFailed();
    }

    // As above, with the horse at the edge of the chunk the server sent and the seat a block behind it, over a chunk Boar does not have. Boar still starts the horse where it
    // stands, not at the rider's feet.
    @Test
    void startsAHorseSaddledDuringTheRideAtTheTrackedHorseWithTheSeatOverAMissingChunk() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5, 1, 0);
        Vector3f horseAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), (feet.getZ() >> 4 << 4) + 0.8F);
        assertFalse(onLoop(session, () -> player.compensatedWorld.isChunkLoadedAt(horseAt.getX(), horseAt.getZ() - 1)));
        float forwardedY = this.saddleAHorseDuringTheRide(session, player, horseAt, Vector3f.from(0, 2.4F, -1));
        assertEquals(horseAt, onLoop(session, () -> player.judged().position().toVector3f()));
        assertEquals("boarSimulates=true y=" + horseAt.getY() + " nativeOriginY=" + horseAt.getY(), this.riderState(session, player));
        assertEquals(horseAt.getY(), forwardedY);
        this.assertNothingFailed();
    }

    // Puts the player on a tamed horse with no saddle at this position and this seat offset, which the server moves for five inputs, then saddles it. The client's next input
    // steers the horse and claims it where it stands. Returns the Y Boar forwards for that input.
    private float saddleAHorseDuringTheRide(Session session, BoarPlayer player, Vector3f horseAt, Vector3f seatOffset) throws Exception {
        AddEntityPacket horse = this.addEntity(HORSE_RUNTIME_ID, HORSE_UNIQUE_ID, "minecraft:horse");
        horse.setPosition(horseAt);
        for (EntityFlag flag : List.of(EntityFlag.TAMED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP, EntityFlag.HAS_GRAVITY)) {
            horse.getMetadata().setFlag(flag, true);
        }
        horse.getAttributes().add(new AttributeData("minecraft:movement", 0, Float.MAX_VALUE, 0.2F));
        horse.getAttributes().add(new AttributeData("minecraft:horse.jump_strength", 0, 2, 0.7F));
        this.server.send(horse);
        this.sendSeatOffset(seatOffset);
        this.server.send(link(HORSE_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && seatOffset.equals(player.seatOffset));
        List<BedrockPacket> toClient = new ArrayList<>();
        Vec3 seat = MathUtil.seatPosition(new Vec3(horseAt), 0, seatOffset);
        for (long tick = 6; tick < 11; tick++) {
            PlayerAuthInputPacket input = authInput();
            input.setPosition(seat.toVector3f());
            input.setTick(tick);
            this.toServer(input, toClient);
        }
        SetEntityDataPacket saddle = new SetEntityDataPacket();
        saddle.setRuntimeEntityId(HORSE_RUNTIME_ID);
        for (EntityFlag flag : List.of(EntityFlag.TAMED, EntityFlag.SADDLED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP, EntityFlag.HAS_GRAVITY)) {
            saddle.getMetadata().setFlag(flag, true);
        }
        this.server.send(saddle);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).isTamedAndSaddled());
        PlayerAuthInputPacket input = authInput();
        input.setPosition(horseAt);
        input.setDelta(Vector3f.from(0, -0.0784F, 0));
        input.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
        input.setTick(11);
        return this.toServer(input, toClient).getPosition().getY();
    }

    // The server takes the saddle off the horse the player steers, and moves the horse from then on. The horse first keeps the yaw that the player gave it. Boar holds the rider as on foot, its feet the player's Y offset under the seat and its native Y at the seat, and forwards the seat.
    @Test
    void holdsTheRiderUnderTheSeatOfAHorseUnsaddledDuringTheRide() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i feet = this.rideAHorse(session, player);
        Vector3f seatOffset = Vector3f.from(0, 2.4F, -0.2F);
        this.sendSeatOffset(seatOffset);
        this.server.send(new Flush());
        this.answerUntil(session, () -> seatOffset.equals(player.seatOffset));
        List<BedrockPacket> toClient = new ArrayList<>();
        for (long tick = 6; tick < 11; tick++) {
            this.horseStep(session, player, feet, tick, false, 0, toClient);
        }
        SetEntityDataPacket unsaddle = new SetEntityDataPacket();
        unsaddle.setRuntimeEntityId(HORSE_RUNTIME_ID);
        for (EntityFlag flag : List.of(EntityFlag.TAMED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP, EntityFlag.HAS_GRAVITY)) {
            unsaddle.getMetadata().setFlag(flag, true);
        }
        unsaddle.getMetadata().setFlag(EntityFlag.SADDLED, false);
        this.server.send(unsaddle);
        this.server.send(new Flush());
        this.answerUntil(session, () -> !player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).isTamedAndSaddled());
        Vector3f seat = onLoop(session, () -> MathUtil.seatPosition(player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).getServerPosition(), player.getVehicleData().actorRotation.yaw, seatOffset).toVector3f());
        List<Vector3f> sent = new ArrayList<>();
        List<String> held = new ArrayList<>();
        for (long tick = 11; tick < 13; tick++) {
            PlayerAuthInputPacket input = authInput();
            input.setPosition(seat);
            input.setTick(tick);
            sent.add(this.toServer(input, toClient).getPosition());
            held.add(this.riderState(session, player));
        }
        assertEquals(List.of(seat, seat), sent);
        assertEquals(List.of(this.riderHeldAt(seat.getY(), session, player), this.riderHeldAt(seat.getY(), session, player)), held);
        this.assertNothingFailed();
    }

    // A new boat driver whose rider-format input claims a seat half a block too high gets a correction. Boar sends the boat's own position for it.
    @Test
    void correctsANewBoatDriverAtTheBoatWhileItsInputIsRiderFormat() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3f boatAt = this.rideABoatBehindItsDriver(session, player);
        float seatY = this.boatSeatY(session, player, boatAt);
        Vector3f seat = Vector3f.from(boatAt.getX(), seatY, boatAt.getZ());
        List<BedrockPacket> toClient = new ArrayList<>();
        long tick = 6;
        for (int i = 0; i < 8; i++, tick++) {
            this.toServer(lookingEast(seat, tick), toClient);
        }
        SetEntityDataPacket control = new SetEntityDataPacket();
        control.setRuntimeEntityId(BOAT_RUNTIME_ID);
        control.getMetadata().put(EntityDataTypes.CONTROLLING_RIDER_SEAT_INDEX, (byte) 0);
        this.server.send(control);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData().driver);
        this.toServer(lookingEast(seat, tick++), toClient);
        this.toServer(lookingEast(seat, tick++), toClient);
        toClient.clear();
        this.toServer(lookingEast(seat.add(0, 0.5F, 0), tick++), toClient);
        this.toServer(lookingEast(seat, tick), toClient);
        // The correction can reach the client after the last input reaches the server.
        Thread.sleep(300);
        for (BedrockPacket packet; (packet = this.client.received.poll()) != null; ) {
            toClient.add(packet);
        }
        List<String> corrections = toClient.stream().filter(CorrectPlayerMovePredictionPacket.class::isInstance)
                .map(packet -> ((CorrectPlayerMovePredictionPacket) packet).getPredictionType() + " " + ((CorrectPlayerMovePredictionPacket) packet).getPosition()).toList();
        assertEquals(List.of("VEHICLE " + boatAt), corrections, onLoop(session, () -> player.getMovementTrace().dump("")));
        this.assertNothingFailed();
    }

    // The player drives a boat, and its input leaves out IN_CLIENT_PREDICTED_IN_VEHICLE but claims the boat's feet plus the player's Y offset, which reads as the boat's body in
    // the player's form. It says nothing of the boat: Boar forwards the seat, and keeps the boat's body and native Y, with mitigations on and off. With mitigations off, an input
    // without the flag at the boat does not put the boat in the floor either.
    @Test
    void keepsTheBoatWhenItsDriversInputClaimsItInThePlayersForm() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        List<BedrockPacket> toClient = new ArrayList<>();
        Vector3f boatAt = this.driveABoat(session, player, toClient);
        for (long tick = 9; tick < 12; tick++) {
            this.toServer(boatInput(boatAt, tick), toClient);
        }
        float boatFeet = boatAt.getY() - VehicleType.BOAT_OFFSET;
        String boat = "boarSimulates=true y=" + boatFeet + " nativeOriginY=" + boatAt.getY();
        Vector3f eyes = Vector3f.from(boatAt.getX(), boatFeet + onLoop(session, player::getPlayerYOffset), boatAt.getZ());
        assertEquals(boatAt.add(0, 1, 0), this.toServer(lookingEast(eyes, 12), toClient).getPosition());
        assertEquals(boat, this.riderState(session, player));
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        this.toServer(lookingEast(eyes, 13), toClient);
        assertEquals(boat, this.riderState(session, player));
        this.toServer(lookingEast(boatAt, 14), toClient);
        assertEquals(boat, this.riderState(session, player));
        this.assertNothingFailed();
    }

    // The player rides a pig the server moves, and its inputs claim the pig (IN_CLIENT_PREDICTED_IN_VEHICLE), which Boar does not hold for this ride. With mitigations off, it
    // hits a cow whose box is 4 blocks east of the seat three times. Reach flags the hits.
    @Test
    void flagsAHitOutOfReachOfTheSeatOfAPigWhoseRiderClaimsThePig() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f pigAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        Vector3f seat = pigAt.add(0, 1.2F, 0);
        this.rideAPig(session, player, pigAt, 0, Vector3f.from(0, 1.2F, 0));
        AddEntityPacket cow = this.addEntity(COW_RUNTIME_ID, COW_UNIQUE_ID, "minecraft:cow");
        cow.setPosition(Vector3f.from(seat.getX() + 4 + 0.45F, feet.getY(), seat.getZ()));
        this.server.send(cow);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(COW_RUNTIME_ID) != null);
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<BedrockPacket> toClient = new ArrayList<>();
        for (long tick = 6; tick < 10; tick++) {
            this.toServer(claimingThePig(seat, tick), toClient);
        }
        InventoryTransactionPacket attack = new InventoryTransactionPacket();
        attack.setTransactionType(InventoryTransactionType.ITEM_USE_ON_ENTITY);
        attack.setActionType(1);
        attack.setRuntimeEntityId(COW_RUNTIME_ID);
        attack.setItemInHand(ItemData.AIR);
        attack.setPlayerPosition(seat);
        attack.setClickPosition(Vector3f.ZERO);
        List<BedrockPacket> toServer = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> {
            for (long tick = 10; tick < 13; tick++) {
                this.client.session.get().sendPacket(attack);
                this.client.session.get().sendPacket(claimingThePig(seat, tick));
                long last = tick;
                for (BedrockPacket packet; !((packet = this.server.await()) instanceof PlayerAuthInputPacket sent && sent.getTick() == last); ) {
                    toServer.add(packet);
                }
            }
            return null;
        });
        assertTrue(flags.stream().anyMatch(flag -> flag.startsWith("Reach")), flags.toString());
        assertTrue(toServer.stream().anyMatch(packet -> packet instanceof InventoryTransactionPacket hit && hit.getTransactionType() == InventoryTransactionType.ITEM_USE_ON_ENTITY), toServer.toString());
        this.assertNothingFailed();
    }

    // A pig rider's input at this seat that claims the pig (IN_CLIENT_PREDICTED_IN_VEHICLE)
    private static PlayerAuthInputPacket claimingThePig(Vector3f seat, long tick) {
        PlayerAuthInputPacket input = lookingEast(seat, tick);
        input.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
        input.setPredictedVehicle(PIG_UNIQUE_ID);
        input.setVehicleRotation(Vector2f.ZERO);
        return input;
    }

    // Whether Boar simulates the vehicle's body, and the Y and native Y of the body the inputs move.
    private String riderState(Session session, BoarPlayer player) throws Exception {
        return onLoop(session, () -> "boarSimulates=" + player.getVehicleData().boarSimulatesRide + " y=" + player.mover().position().y + " nativeOriginY=" + player.mover().nativeOriginY());
    }

    // riderState of a rider held under a seat at this Y.
    private String riderHeldAt(float seatY, Session session, BoarPlayer player) throws Exception {
        float offset = onLoop(session, player::getPlayerYOffset);
        return "boarSimulates=false y=" + (seatY - offset) + " nativeOriginY=" + seatY;
    }

    // Puts the player on a boat on the floor, in its back seat, with the seat a block over the boat. Returns the boat's position.
    private Vector3f rideABoatBehindItsDriver(Session session, BoarPlayer player) throws Exception {
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        this.sendSeatOffset(Vector3f.from(0, 1, 0));
        Vector3f boatAt = Vector3f.from(feet.getX() + 0.5F, feet.getY() + VehicleType.BOAT_OFFSET, feet.getZ() + 0.5F);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(boatAt);
        boat.getMetadata().put(EntityDataTypes.CONTROLLING_RIDER_SEAT_INDEX, (byte) 1);
        this.server.send(boat);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && player.seatOffset.getY() == 1);
        assertFalse(onLoop(session, () -> player.getVehicleData().driver));
        return boatAt;
    }

    // The seat's Y on this boat, which stands still, as the client works it out: the boat's tracked feet plus its offset, plus the seat offset.
    private float boatSeatY(Session session, BoarPlayer player, Vector3f boatAt) throws Exception {
        return this.boatSeatY(session, player, boatAt, 1);
    }

    // As above, with the seat this high over the boat
    private float boatSeatY(Session session, BoarPlayer player, Vector3f boatAt, float seatOffsetY) throws Exception {
        float boatOffset = onLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID).getYOffset());
        return ((boatAt.getY() - boatOffset) + boatOffset) + seatOffsetY;
    }

    // An input of a rider at this seat, which looks and interacts east
    private static PlayerAuthInputPacket lookingEast(Vector3f seat, long tick) {
        PlayerAuthInputPacket input = authInput();
        input.setRotation(Vector3f.from(0, -90, -90));
        input.setInteractRotation(Vector2f.from(0, -90));
        input.setPosition(seat);
        input.setTick(tick);
        return input;
    }

    // The input with W held
    private static PlayerAuthInputPacket holdingForward(PlayerAuthInputPacket input) {
        input.getInputData().add(PlayerAuthInputData.UP);
        input.setMotion(Vector2f.from(0, 1));
        input.setRawMoveVector(Vector2f.from(0, 1));
        input.setAnalogMoveVector(Vector2f.from(0, 1));
        return input;
    }

    // The player, holding stone, stands at the floor block's corner plus standing, with a stone under the spot. It rides a pig the server moves, a block south of the spot, with
    // this seat offset, and after one input clicks the top of the stone. Returns the block Boar then has on the spot, and whether Boar sends the client the spot.
    private List<Object> placeBesideAPigRider(Vector3f standing, Vector3f seatOffset) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 0);
        Vector3i floor = this.floorEast();
        this.standEast(session, player, 1, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        Vector3i clicked = floor.up();
        Vector3i spot = clicked.up();
        this.putBlock(session, player, clicked, this.stoneRuntimeId);
        onLoop(session, () -> {
            player.setPos(new Vec3(floor.toFloat().add(standing)));
            return null;
        });
        Vector3f pigAt = Vector3f.from(floor.getX() + 0.5F, 1, floor.getZ() + 1.5F);
        this.rideAPig(session, player, pigAt, 0, seatOffset);
        PlayerAuthInputPacket input = authInput();
        input.setPosition(MathUtil.seatPosition(new Vec3(pigAt), 0, seatOffset).toVector3f());
        input.setTick(1);
        this.toServer(input, new ArrayList<>());
        this.client.received.clear();
        this.clickThenClickAir(session, this.place(clicked, this.startGame.getPlayerPosition(), stones()));
        String block = onLoop(session, () -> player.compensatedWorld.getBlockState(spot, 0).block().toString());
        boolean resent = this.blocksTheClientGets().stream().anyMatch(update -> update.getBlockPosition().equals(spot));
        this.assertNothingFailed();
        return List.of(block, resent);
    }

    // Has the server send this seat offset for the player, add a pig at this position facing this yaw, and link the player to it as its rider.
    private void rideAPig(Session session, BoarPlayer player, Vector3f at, float yaw, Vector3f seatOffset) throws Exception {
        this.sendSeatOffset(seatOffset);
        AddEntityPacket pig = this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID, "minecraft:pig");
        pig.setPosition(at);
        pig.setRotation(Vector2f.from(0, yaw));
        this.server.send(pig);
        this.server.send(link(PIG_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && seatOffset.equals(player.seatOffset));
    }

    private void sendSeatOffset(Vector3f offset) throws Exception {
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, offset);
        this.server.send(seat);
    }

    // Puts the player on a boat on the floor, with the seat a block over the boat, and has the client drive it for three inputs without moving it. Returns the boat's position.
    private Vector3f driveABoat(Session session, BoarPlayer player, List<BedrockPacket> toClient) throws Exception {
        return this.driveABoat(session, player, this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5), Vector3f.from(0, 1, 0), toClient);
    }

    // As above, for a player who already stands on the floor at these feet, with this seat offset
    private Vector3f driveABoat(Session session, BoarPlayer player, Vector3i feet, Vector3f seatOffset, List<BedrockPacket> toClient) throws Exception {
        return this.driveABoat(session, player, Vector3f.from(feet.getX() + 0.5F, feet.getY() + VehicleType.BOAT_OFFSET, feet.getZ() + 0.5F), seatOffset, null, toClient);
    }

    // As above, for a boat at this position that floats on water and flowing water with this movement type, or does not float if it is null
    private Vector3f driveABoat(Session session, BoarPlayer player, Vector3f boatAt, Vector3f seatOffset, String buoyancy, List<BedrockPacket> toClient) throws Exception {
        this.sendSeatOffset(seatOffset);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(boatAt);
        boat.setRotation(Vector2f.from(0, 30));
        if (buoyancy != null) {
            boat.getMetadata().put(EntityDataTypes.BUOYANCY_DATA, "{\"base_buoyancy\":1.0,\"apply_gravity\":true,\"movement_type\":\"" + buoyancy
                    + "\",\"liquid_blocks\":[\"minecraft:water\",\"minecraft:flowing_water\"]}");
        }
        this.server.send(boat);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && seatOffset.equals(player.seatOffset));
        for (long tick = 6; tick < 9; tick++) {
            this.toServer(boatInput(boatAt, tick), toClient);
        }
        return boatAt;
    }

    // An input of a client that drives the boat, facing yaw 30, and claims this position for it
    private static PlayerAuthInputPacket boatInput(Vector3f position, long tick) {
        PlayerAuthInputPacket ride = authInput();
        ride.setRotation(Vector3f.from(0, 30, 30));
        ride.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
        ride.setPredictedVehicle(BOAT_UNIQUE_ID);
        ride.setVehicleRotation(Vector2f.from(0, 30));
        ride.setPosition(position);
        ride.setTick(tick);
        return ride;
    }

    // The client leaves its boat in the input that takes the dismount teleport into a column of scaffolding, whose answer comes only with the next input. There it goes down with the touch button for that held, 0.15 in each input. Not flagged.
    @Test
    void goesDownScaffoldingAfterALateDismountTeleport() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3f boatAt = this.driveABoat(session, player, new ArrayList<>());
        Vector3i column = boatAt.toInt().add(2, 0, 0);
        for (int y = 0; y < 3; y++) {
            this.putBlock(session, player, column.up(y), this.table().defaultIndex("minecraft:scaffolding"));
        }
        Vector3f eyes = Vector3f.from(column.getX() + 0.5F, column.getY() + 2.5F + 1.62001F, column.getZ() + 0.5F);
        MovePlayerPacket teleport = new MovePlayerPacket();
        teleport.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        teleport.setPosition(eyes);
        teleport.setRotation(Vector3f.from(0, 30, 30));
        teleport.setMode(MovePlayerPacket.Mode.TELEPORT);
        teleport.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
        this.server.send(teleport);
        this.server.send(new Flush());
        this.client.await(MovePlayerPacket.class);
        List<BedrockPacket> toClient = new ArrayList<>();
        List<String> flags = this.violationsWhile(player, () -> {
            for (int i = 0; i < 6; i++) {
                PlayerAuthInputPacket input = authInput();
                input.setPosition(eyes.sub(0, 0.15F * i, 0));
                input.setDelta(i == 0 ? Vector3f.ZERO : Vector3f.from(0, -0.147F, 0));
                input.setInputMode(InputMode.TOUCH);
                input.getInputData().add(i == 0 ? PlayerAuthInputData.HANDLE_TELEPORT : PlayerAuthInputData.DESCEND_BLOCK);
                input.setTick(9 + i);
                if (i > 0) {
                    this.toServer(input, toClient);
                } else {
                    this.client.session.get().sendPacket(input);
                    awaitOnLoop(session, () -> player.getMovementTrace().dump("").contains("path: vehicle, left it before the dismount teleport arrived, held"));
                    this.answerUntil(session, () -> player.getTeleportUtil().getPendingTeleports() == 0);
                }
            }
            return null;
        });
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        assertTrue(trace.contains("the client handled the dismount teleport on the held input"), trace);
        assertEquals(List.of(), flags, trace);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), trace);
        this.assertNothingFailed();
    }

    // The player drives a boat that rests on scaffolding, without moving it, with its flag for the way down through scaffolding still set. The scaffolding holds the boat's own box, so Boar keeps the boat on top and sends no correction.
    @Test
    void keepsADrivenBoatOnTopOfScaffolding() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3i scaffolding = feet.add(1, 0, 0);
        this.putBlock(session, player, scaffolding, this.table().defaultIndex("minecraft:scaffolding"));
        Vector3f boatAt = Vector3f.from(scaffolding.getX() + 0.5F, scaffolding.getY() + 1 + VehicleType.BOAT_OFFSET, scaffolding.getZ() + 0.5F);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(boatAt);
        this.server.send(boat);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null);
        onLoop(session, () -> {
            player.actorDataFlag.set(EntityFlag.DESCEND_THROUGH_BLOCK, true);
            return null;
        });
        List<BedrockPacket> toClient = new ArrayList<>();
        List<Float> ys = new ArrayList<>();
        for (long tick = 6; tick < 16; tick++) {
            PlayerAuthInputPacket ride = authInput();
            ride.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
            ride.setPredictedVehicle(BOAT_UNIQUE_ID);
            ride.setVehicleRotation(Vector2f.ZERO);
            ride.setPosition(boatAt);
            ride.setTick(tick);
            this.toServer(ride, toClient);
            ys.add(onLoop(session, () -> player.judged().position().y));
        }
        String state = "boat y=" + ys + " trace=" + onLoop(session, () -> player.getMovementTrace().dump(""));
        assertEquals(scaffolding.getY() + 1, onLoop(session, () -> player.judged().position().y), state);
        assertEquals(List.of(), toClient.stream().filter(CorrectPlayerMovePredictionPacket.class::isInstance).toList(), state);
        this.assertNothingFailed();
    }

    // The player drives a boat on scaffolding whose top is at Y 15 and claims it two or five float steps under the top for two inputs, then (two-step row) on the top.
    // With two steps Boar takes each claim and its native Y and sends no correction; with five the boat falls.
    @ParameterizedTest
    @ValueSource(ints = {2, 5})
    void keepsADrivenBoatClaimedIntoScaffoldingOnTopOnlyWithinFourFloatSteps(int steps) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3i scaffolding = Vector3i.from(feet.getX() + 1, 14, feet.getZ());
        this.putBlock(session, player, scaffolding, this.table().defaultIndex("minecraft:scaffolding"));
        float top = scaffolding.getY() + 1;
        Vector3f boatAt = Vector3f.from(scaffolding.getX() + 0.5F, top + VehicleType.BOAT_OFFSET, scaffolding.getZ() + 0.5F);
        Vector3f claim = boatAt.sub(0, steps * Math.ulp(top), 0);
        float claimedY = top - steps * Math.ulp(top);
        assertEquals(claimedY, claim.getY() - VehicleType.BOAT_OFFSET);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(boatAt);
        this.server.send(boat);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null);
        List<BedrockPacket> toClient = new ArrayList<>();
        List<Float> ys = new ArrayList<>();
        List<Float> nativeYs = new ArrayList<>();
        for (long tick = 6; tick < (steps == 2 ? 16 : 8); tick++) {
            PlayerAuthInputPacket ride = authInput();
            ride.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
            ride.setPredictedVehicle(BOAT_UNIQUE_ID);
            ride.setVehicleRotation(Vector2f.ZERO);
            ride.setPosition(tick < 8 ? claim : boatAt);
            ride.setTick(tick);
            this.toServer(ride, toClient);
            ys.add(onLoop(session, () -> player.judged().position().y));
            nativeYs.add(onLoop(session, () -> player.judged().nativeOriginY()));
        }
        String state = "boat y=" + ys + " native y=" + nativeYs + " trace=" + onLoop(session, () -> player.getMovementTrace().dump(""));
        if (steps == 2) {
            List<Float> expected = new ArrayList<>(Collections.nCopies(ys.size(), top));
            expected.set(0, claimedY);
            expected.set(1, claimedY);
            assertEquals(expected, ys, state);
            List<Float> expectedNative = new ArrayList<>(Collections.nCopies(ys.size(), boatAt.getY()));
            expectedNative.set(0, claim.getY());
            expectedNative.set(1, claim.getY());
            assertEquals(expectedNative, nativeYs, state);
            this.client.received.drainTo(toClient);
            assertEquals(List.of(), toClient.stream().filter(CorrectPlayerMovePredictionPacket.class::isInstance).toList(), state);
        } else {
            assertEquals(List.of(claimedY, 14.960795F), ys, state);
        }
        this.assertNothingFailed();
    }

    // The player rides a tamed horse with no saddle, which the server moves, and then the server saddles it, so the client steers it from where the horse stands. Boar starts
    // the horse there, not at the rider's seat, sends no correction, and keeps the rider's box at the seat.
    @Test
    void startsTheHorseAtTheHorseWhenItIsSaddledDuringTheRide() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f horseAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        AddEntityPacket horse = this.addEntity(HORSE_RUNTIME_ID, HORSE_UNIQUE_ID, "minecraft:horse");
        horse.setPosition(horseAt);
        for (EntityFlag flag : List.of(EntityFlag.TAMED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP, EntityFlag.HAS_GRAVITY)) {
            horse.getMetadata().setFlag(flag, true);
        }
        horse.getAttributes().add(new AttributeData("minecraft:movement", 0, Float.MAX_VALUE, 0.2F));
        horse.getAttributes().add(new AttributeData("minecraft:horse.jump_strength", 0, 2, 0.7F));
        this.server.send(horse);
        Vector3f seatOffset = Vector3f.from(0, 2.4F, -0.2F);
        this.sendSeatOffset(seatOffset);
        this.server.send(link(HORSE_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && seatOffset.equals(player.seatOffset));
        List<BedrockPacket> toClient = new ArrayList<>();
        Vec3 seat = MathUtil.seatPosition(new Vec3(horseAt), 0, seatOffset);
        for (long tick = 6; tick < 11; tick++) {
            PlayerAuthInputPacket input = authInput();
            input.setPosition(seat.toVector3f());
            input.setTick(tick);
            this.toServer(input, toClient);
        }
        SetEntityDataPacket saddle = new SetEntityDataPacket();
        saddle.setRuntimeEntityId(HORSE_RUNTIME_ID);
        for (EntityFlag flag : List.of(EntityFlag.TAMED, EntityFlag.SADDLED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP, EntityFlag.HAS_GRAVITY)) {
            saddle.getMetadata().setFlag(flag, true);
        }
        this.server.send(saddle);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).isTamedAndSaddled());
        for (long tick = 11; tick < 21; tick++) {
            PlayerAuthInputPacket input = authInput();
            input.setPosition(horseAt);
            input.setDelta(Vector3f.from(0, -0.0784F, 0));
            input.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
            input.setTick(tick);
            this.toServer(input, toClient);
            String state = "tick=" + tick + " trace=" + onLoop(session, () -> player.getMovementTrace().dump(""));
            assertEquals(horseAt.getY(), onLoop(session, () -> player.judged().position().y), state);
            assertEquals(onLoop(session, () -> riderBox(player, seat)), onLoop(session, () -> player.aabbShape.boundingBox.toString()), state);
        }
        assertEquals(List.of(), toClient.stream().filter(CorrectPlayerMovePredictionPacket.class::isInstance).toList());
        this.assertNothingFailed();
    }

    // The server saddles a tamed horse the player rides three inputs before it sends the horse's speed. Until then Boar holds the horse where it stands, not at the rider's
    // seat, keeps the rider's box at the seat, and sends no correction.
    @Test
    void holdsAHorseSaddledDuringTheRideWhereItStandsUntilItsSpeedComes() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f horseAt = Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F);
        AddEntityPacket horse = this.addEntity(HORSE_RUNTIME_ID, HORSE_UNIQUE_ID, "minecraft:horse");
        horse.setPosition(horseAt);
        for (EntityFlag flag : List.of(EntityFlag.TAMED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP, EntityFlag.HAS_GRAVITY)) {
            horse.getMetadata().setFlag(flag, true);
        }
        horse.getAttributes().add(new AttributeData("minecraft:horse.jump_strength", 0, 2, 0.7F));
        this.server.send(horse);
        Vector3f seatOffset = Vector3f.from(0, 2.4F, -0.2F);
        this.sendSeatOffset(seatOffset);
        this.server.send(link(HORSE_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && seatOffset.equals(player.seatOffset));
        List<BedrockPacket> toClient = new ArrayList<>();
        Vec3 seat = MathUtil.seatPosition(new Vec3(horseAt), 0, seatOffset);
        for (long tick = 6; tick < 11; tick++) {
            PlayerAuthInputPacket input = authInput();
            input.setPosition(seat.toVector3f());
            input.setTick(tick);
            this.toServer(input, toClient);
        }
        SetEntityDataPacket saddle = new SetEntityDataPacket();
        saddle.setRuntimeEntityId(HORSE_RUNTIME_ID);
        for (EntityFlag flag : List.of(EntityFlag.TAMED, EntityFlag.SADDLED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP, EntityFlag.HAS_GRAVITY)) {
            saddle.getMetadata().setFlag(flag, true);
        }
        this.server.send(saddle);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).isTamedAndSaddled());
        for (long tick = 11; tick < 24; tick++) {
            if (tick == 14) {
                UpdateAttributesPacket speed = new UpdateAttributesPacket();
                speed.setRuntimeEntityId(HORSE_RUNTIME_ID);
                speed.getAttributes().add(new AttributeData("minecraft:movement", 0, Float.MAX_VALUE, 0.2F));
                this.server.send(speed);
                this.server.send(new Flush());
                this.answerUntil(session, () -> player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).getAttributes().get("minecraft:movement") != null);
            }
            PlayerAuthInputPacket input = authInput();
            input.setPosition(horseAt);
            input.setDelta(Vector3f.from(0, -0.0784F, 0));
            input.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
            input.setTick(tick);
            this.toServer(input, toClient);
            String state = "tick=" + tick + " trace=" + onLoop(session, () -> player.getMovementTrace().dump(""));
            assertEquals(horseAt.getY(), onLoop(session, () -> player.judged().position().y), state);
            assertEquals(onLoop(session, () -> riderBox(player, seat)), onLoop(session, () -> player.aabbShape.boundingBox.toString()), state);
        }
        assertEquals(List.of(), toClient.stream().filter(CorrectPlayerMovePredictionPacket.class::isInstance).toList());
        this.assertNothingFailed();
    }

    // The rider's box at this seat, as a string: the player's size, with its feet the player's Y offset under the seat
    private static String riderBox(BoarPlayer player, Vec3 seat) {
        return player.dimensions.getBoxAt(seat.x, seat.y - player.getPlayerYOffset(), seat.z).toString();
    }

    // In the rain, the player rides a pig under a stone 4 blocks over the floor, with the seat a block over the pig, and clicks the air with a trident of Riptide III before
    // its first ride input. The client tests for the rain from the seat plus its box height (Actor::isInWaterOrRain), or from where it stood until then, both under the stone,
    // and starts no use (TridentItem::use).
    @Test
    void startsNoUseOfARiptideTridentOnAPigUnderARoofInTheRain() throws Exception {
        assertFalse(this.usesARiptideTridentOnAPigInTheRain(true));
    }

    // As above, with no stone over the pig: the use starts.
    @Test
    void usesARiptideTridentOnAPigInTheOpenRain() throws Exception {
        assertTrue(this.usesARiptideTridentOnAPigInTheRain(false));
    }

    private boolean usesARiptideTridentOnAPigInTheRain(boolean roof) throws Exception {
        this.server.items = itemsWith(TRIDENT);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = roof ? this.standUnderARoof(session, player) : this.standOnAStoneFloor(session);
        this.weather(LevelEvent.START_RAINING, 65535);
        this.rideAPig(session, player, Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F), 0, Vector3f.from(0, 1, 0));
        assertEquals(feet.getY() + 1F, onLoop(session, () -> player.getVehicleData().riderSeat.y));
        boolean uses = this.usesAfterAClickOnTheAir(session, player, enchanted(item(TRIDENT, 1, 0), RIPTIDE, 3));
        this.assertNothingFailed();
        return uses;
    }

    // In the rain, the player drives a boat under a stone 4 blocks over the floor, so Boar simulates the boat in the player's state, and clicks the air with a trident of
    // Riptide III. The client tests from the seat, under the stone, and starts no use; with no stone the use starts. Mitigations do not change it.
    @ParameterizedTest
    @CsvSource({"true, false", "true, true", "false, false", "false, true"})
    void usesARiptideTridentDrivingABoatInTheRainOnlyInTheOpen(boolean roof, boolean mitigationsOff) throws Exception {
        this.server.items = itemsWith(TRIDENT);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3i feet = roof ? this.standUnderARoof(session, player) : this.standOnAStoneFloor(session);
        this.weather(LevelEvent.START_RAINING, 65535);
        this.driveABoat(session, player, feet, Vector3f.from(0, 1, 0), new ArrayList<>());
        assertTrue(onLoop(session, () -> player.getVehicleData().boarSimulatesRide));
        assertEquals(!roof, this.usesAfterAClickOnTheAir(session, player, enchanted(item(TRIDENT, 1, 0), RIPTIDE, 3)));
        this.assertNothingFailed();
    }

    // The player swam before it got in a boat, so Boar's water flag from its last step on foot is still set. With no rain, the player clicks the air with a trident of
    // Riptide III. The client takes the flag from a boat's rider (InWaterSensingSystem::doInWaterSensing), so it starts no use.
    @Test
    void startsNoUseOfARiptideTridentInABoatWithTheWaterFlagOfTheSwimBefore() throws Exception {
        this.server.items = itemsWith(TRIDENT);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.driveABoat(session, player, new ArrayList<>());
        onLoop(session, () -> {
            player.entityContext.addOrRemoveComponent(WasInWaterFlagComponent.TYPE, true);
            return null;
        });
        assertFalse(this.usesAfterAClickOnTheAir(session, player, enchanted(item(TRIDENT, 1, 0), RIPTIDE, 3)));
        this.assertNothingFailed();
    }

    // In the rain, the player stands in the open and the server links it to a pig 3 blocks north, under a stone over the seat. The client clicks the air with a trident of
    // Riptide III before its first ride input. The client runs the link only in its next tick, so it may still stand in the open rain, and Boar starts the use.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void usesARiptideTridentRightAfterTheMountFromTheOpenRain(boolean mitigationsOff) throws Exception {
        this.server.items = itemsWith(TRIDENT);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3i feet = this.standOnTheFloor(session);
        this.putBlock(session, player, Vector3i.from(feet.getX(), feet.getY() + 5, feet.getZ() - 3), this.stoneRuntimeId);
        this.weather(LevelEvent.START_RAINING, 65535);
        this.rideAPig(session, player, Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() - 2.5F), 0, Vector3f.from(0, 2.3F, 0));
        assertTrue(this.usesAfterAClickOnTheAir(session, player, enchanted(item(TRIDENT, 1, 0), RIPTIDE, 3)));
        this.assertNothingFailed();
    }

    // With no rain, the player stands in a water source and the server links it to a pig or a boat on the dry floor 3 blocks north. The client clicks the air with a trident
    // of Riptide III before its first ride input. It may still stand in the water with its water flag, so Boar starts the use.
    @ParameterizedTest
    @CsvSource({"pig, false", "pig, true", "boat, false", "boat, true"})
    void usesARiptideTridentRightAfterTheMountFromTheWater(String vehicle, boolean mitigationsOff) throws Exception {
        this.server.items = itemsWith(TRIDENT);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3i feet = this.standOnTheFloor(session);
        this.putBlock(session, player, feet, this.table().defaultIndex("minecraft:water"));
        Vector3f eyes = Vector3f.from(feet.getX() + 0.5F, feet.getY() + 1.62F, feet.getZ() + 0.5F);
        this.toServer(lookingEast(eyes, 6), new ArrayList<>());
        this.toServer(lookingEast(eyes, 7), new ArrayList<>());
        assertTrue(onLoop(session, () -> player.entityContext.hasComponent(WasInWaterFlagComponent.TYPE)));
        if (vehicle.equals("pig")) {
            this.rideAPig(session, player, Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() - 2.5F), 0, Vector3f.from(0, 2.3F, 0));
        } else {
            Vector3f seatOffset = Vector3f.from(0, 1, 0);
            this.sendSeatOffset(seatOffset);
            AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
            boat.setPosition(Vector3f.from(feet.getX() + 0.5F, feet.getY() + VehicleType.BOAT_OFFSET, feet.getZ() - 2.5F));
            this.server.send(boat);
            this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
            this.server.send(new Flush());
            this.answerUntil(session, () -> player.getVehicleData() != null && seatOffset.equals(player.seatOffset));
        }
        assertTrue(this.usesAfterAClickOnTheAir(session, player, enchanted(item(TRIDENT, 1, 0), RIPTIDE, 3)));
        this.assertNothingFailed();
    }

    // Late attach of a pig or a boat, with the player on foot in a water source or on the dry floor, no rain. The vehicle comes back on the dry floor 3 blocks north.
    // Before the attach the client rides nothing and senses water from its own box; until its first ride input it may still stand there. After it, it sits dry.
    @ParameterizedTest
    @CsvSource({"pig,true,false", "pig,true,true", "pig,false,false", "pig,false,true", "boat,true,false", "boat,true,true", "boat,false,false", "boat,false,true"})
    void takesTheWaterWhereThePlayerStoodUntilTheFirstInputOnALateAttachedVehicle(String vehicle, boolean inWater, boolean mitigationsOff) throws Exception {
        this.server.items = itemsWith(TRIDENT);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3i feet = this.standOnTheFloor(session);
        if (inWater) {
            this.putBlock(session, player, feet, this.table().defaultIndex("minecraft:water"));
        }
        Vector3f eyes = Vector3f.from(feet.getX() + 0.5F, feet.getY() + 1.62F, feet.getZ() + 0.5F);
        this.toServer(lookingEast(eyes, 6), new ArrayList<>());
        this.toServer(lookingEast(eyes, 7), new ArrayList<>());
        boolean boat = vehicle.equals("boat");
        long runtime = boat ? BOAT_RUNTIME_ID : PIG_RUNTIME_ID;
        long unique = boat ? BOAT_UNIQUE_ID : PIG_UNIQUE_ID;
        Vector3f seatOffset = boat ? Vector3f.from(0, 1, 0) : Vector3f.from(0, 2.3F, 0);
        AddEntityPacket add = this.addEntity(runtime, unique, boat ? "minecraft:boat" : "minecraft:pig");
        add.setPosition(Vector3f.from(feet.getX() + 0.5F, feet.getY() + (boat ? VehicleType.BOAT_OFFSET : 0), feet.getZ() - 2.5F));
        if (boat) {
            add.getMetadata().put(EntityDataTypes.CONTROLLING_RIDER_SEAT_INDEX, (byte) 1);
        }
        this.server.send(add);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(runtime) != null);
        RemoveEntityPacket remove = new RemoveEntityPacket();
        remove.setUniqueEntityId(unique);
        this.server.send(remove);
        this.server.send(link(unique, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null);
        if (mitigationsOff) {
            // With mitigations on Boar forwards no input of a ride that has no vehicle yet.
            this.toServer(lookingEast(eyes, 8), new ArrayList<>());
        }
        boolean before = onLoop(session, player::isInWaterOrRain);
        this.server.send(add);
        this.sendSeatOffset(seatOffset);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData().mountedEntity != null && seatOffset.equals(player.seatOffset));
        boolean attached = onLoop(session, player::isInWaterOrRain);
        boolean uses = this.usesAfterAClickOnTheAir(session, player, enchanted(item(TRIDENT, 1, 0), RIPTIDE, 3));
        Vec3 seat = onLoop(session, () -> player.getVehicleData().riderSeat);
        this.toServer(lookingEast(seat.toVector3f(), 9), new ArrayList<>());
        boolean seated = onLoop(session, player::isInWaterOrRain);
        assertEquals(inWater, before, "client on foot before the attach");
        assertEquals(inWater, attached, "client may still stand where it stood");
        assertEquals(inWater, uses, "use in the window");
        assertFalse(seated, "seated on the dry floor");
        this.assertNothingFailed();
    }

    // In the rain, the player stands in the open, and the server removes a pig 3 blocks north and links the player to it before the client acks the removal; the pig then comes
    // back under the same IDs, under a stone over the seat. Until its first ride input the client may still stand in the open rain; after it, it sits under the stone.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void takesTheRainWhereThePlayerStoodUntilTheFirstInputOnALateAttachedPig(boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3i feet = this.standOnTheFloor(session);
        this.putBlock(session, player, Vector3i.from(feet.getX(), feet.getY() + 5, feet.getZ() - 3), this.stoneRuntimeId);
        this.weather(LevelEvent.START_RAINING, 65535);
        Vector3f seatOffset = Vector3f.from(0, 2.3F, 0);
        AddEntityPacket pig = this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID, "minecraft:pig");
        pig.setPosition(Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() - 2.5F));
        this.server.send(pig);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID) != null);
        RemoveEntityPacket remove = new RemoveEntityPacket();
        remove.setUniqueEntityId(PIG_UNIQUE_ID);
        this.server.send(remove);
        this.server.send(link(PIG_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null);
        this.server.send(pig);
        this.sendSeatOffset(seatOffset);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData().mountedEntity != null && seatOffset.equals(player.seatOffset));
        assertTrue(onLoop(session, player::isInWaterOrRain));
        Vec3 seat = onLoop(session, () -> player.getVehicleData().riderSeat);
        this.toServer(lookingEast(seat.toVector3f(), 6), new ArrayList<>());
        assertFalse(onLoop(session, player::isInWaterOrRain));
        this.assertNothingFailed();
    }

    // As usesARiptideTridentRightAfterTheMountFromTheOpenRain, then the client rides 12 inputs under the stone, leaves the pig, stands in the open rain a block north of the
    // seat and releases the trident. On foot, in the rain and after 10 ticks of use, the client spins (TridentItem::releaseUsing), so Boar arms the spin.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void armsTheSpinOfARiptideTridentUsedRightAfterTheMountAndReleasedAfterTheLeave(boolean mitigationsOff) throws Exception {
        this.server.items = itemsWith(TRIDENT);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3i feet = this.standOnTheFloor(session);
        this.putBlock(session, player, Vector3i.from(feet.getX(), feet.getY() + 5, feet.getZ() - 3), this.stoneRuntimeId);
        this.weather(LevelEvent.START_RAINING, 65535);
        this.rideAPig(session, player, Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() - 2.5F), 0, Vector3f.from(0, 2.3F, 0));
        ItemData trident = enchanted(item(TRIDENT, 1, 0), RIPTIDE, 3);
        assertTrue(this.usesAfterAClickOnTheAir(session, player, trident));
        Vec3 seat = onLoop(session, () -> player.getVehicleData().riderSeat);
        for (long tick = 6; tick < 18; tick++) {
            this.toServer(lookingEast(seat.toVector3f(), tick), new ArrayList<>());
        }
        InteractPacket leave = new InteractPacket();
        leave.setAction(InteractPacket.Action.LEAVE_VEHICLE);
        leave.setRuntimeEntityId(PIG_RUNTIME_ID);
        leave.setMousePosition(Vector3f.ZERO);
        this.client.session.get().sendPacket(leave);
        awaitOnLoop(session, () -> player.getVehicleData() != null && player.getVehicleData().pendingLeave);
        this.toServer(lookingEast(eyes(feet.add(0, 0, -4)).add(0, 0.001F, 0), 18), new ArrayList<>());
        this.client.session.get().sendPacket(this.release(0, trident));
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The release.
        }
        assertTrue(onLoop(session, () -> player.dirtyRiptide));
        this.assertNothingFailed();
    }

    // With no rain, the player rides a pig or a boat in a pool 3 blocks deep, with the seat 0.3 over the vehicle, so the rider's box reaches into the water. The client senses
    // the water from the rider's own box (InWaterSensingSystem::doInWaterSensing): the pig's rider is in water, a boat's never is.
    @ParameterizedTest
    @CsvSource({"pig, false", "pig, true", "boat, false", "boat, true"})
    void takesTheRiderAsInWaterOnlyOnAPigInDeepWater(String vehicle, boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3i pool = this.standOnTheFloor(session).add(0, 0, -3);
        this.fillWithWater(session, player, pool, 3);
        if (vehicle.equals("pig")) {
            this.rideAPig(session, player, Vector3f.from(pool.getX() + 0.5F, pool.getY(), pool.getZ() + 0.5F), 0, Vector3f.from(0, 0.3F, 0));
        } else {
            this.rideABoatBehindItsDriver(session, player, Vector3f.from(pool.getX() + 0.5F, pool.getY() + VehicleType.BOAT_OFFSET, pool.getZ() + 0.5F), Vector3f.from(0, 0.3F, 0));
        }
        Vec3 seat = onLoop(session, () -> player.getVehicleData().riderSeat);
        this.toServer(lookingEast(seat.toVector3f(), 6), new ArrayList<>());
        this.toServer(lookingEast(seat.toVector3f(), 7), new ArrayList<>());
        assertEquals(vehicle.equals("pig"), onLoop(session, player::isInWaterOrRain));
        this.assertNothingFailed();
    }

    // As above in a boat, in a pool one block longer to the north, then the client gets off and stands there.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void takesABoatRiderInDeepWaterAsInWaterOnceItGotOff(boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3i pool = this.standOnTheFloor(session).add(0, 0, -3);
        this.fillWithWater(session, player, pool, 3);
        this.fillWithWater(session, player, pool.add(0, 0, -1), 3);
        this.rideABoatBehindItsDriver(session, player, Vector3f.from(pool.getX() + 0.5F, pool.getY() + VehicleType.BOAT_OFFSET, pool.getZ() + 0.5F), Vector3f.from(0, 0.3F, 0));
        Vec3 seat = onLoop(session, () -> player.getVehicleData().riderSeat);
        this.toServer(lookingEast(seat.toVector3f(), 6), new ArrayList<>());
        assertFalse(onLoop(session, player::isInWaterOrRain));
        InteractPacket leave = new InteractPacket();
        leave.setAction(InteractPacket.Action.LEAVE_VEHICLE);
        leave.setRuntimeEntityId(BOAT_RUNTIME_ID);
        leave.setMousePosition(Vector3f.ZERO);
        this.client.session.get().sendPacket(leave);
        this.toServer(lookingEast(eyes(pool.add(0, 0, -1)).add(0, 0.001F, 0), 7), new ArrayList<>());
        assertNull(onLoop(session, player::getVehicleData));
        assertTrue(onLoop(session, player::isInWaterOrRain));
        this.assertNothingFailed();
    }

    // With no rain, the player rides a pig in a pool 3 blocks deep with the seat 0.3 over the pig, so the rider is in water, and the server links it to another pig or a boat
    // on the dry floor. Until its first input on the new vehicle the client may still sit on the first pig in the water; after it, it is dry.
    @ParameterizedTest
    @CsvSource({"pig, false", "pig, true", "boat, false", "boat, true"})
    void takesTheWaterAtTheOldSeatUntilTheFirstInputAfterASwitchFromAPig(String vehicle, boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3i feet = this.standOnTheFloor(session);
        this.rideAPigInDeepWater(session, player, feet.add(0, 0, -3));
        assertTrue(onLoop(session, player::isInWaterOrRain));
        long id = vehicle.equals("pig") ? PIG_RUNTIME_ID + 1 : BOAT_RUNTIME_ID;
        if (vehicle.equals("pig")) {
            AddEntityPacket pig = this.addEntity(PIG_RUNTIME_ID + 1, PIG_UNIQUE_ID + 1, "minecraft:pig");
            pig.setPosition(Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F));
            this.server.send(pig);
            this.server.send(link(PIG_UNIQUE_ID + 1, EntityLinkData.Type.RIDER));
        } else {
            AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
            boat.setPosition(Vector3f.from(feet.getX() + 0.5F, feet.getY() + VehicleType.BOAT_OFFSET, feet.getZ() + 0.5F));
            boat.getMetadata().put(EntityDataTypes.CONTROLLING_RIDER_SEAT_INDEX, (byte) 1);
            this.server.send(boat);
            this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        }
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && player.getVehicleData().vehicleRuntimeId == id);
        assertTrue(onLoop(session, player::isInWaterOrRain));
        Vec3 seat = onLoop(session, () -> player.getVehicleData().riderSeat);
        this.toServer(lookingEast(seat.toVector3f(), 8), new ArrayList<>());
        assertFalse(onLoop(session, player::isInWaterOrRain));
        this.assertNothingFailed();
    }

    // As above with another pig, and the client clicks the air with a trident of Riptide III before its first input on that pig. Still on the first pig in the water, the
    // client starts the use, and so does Boar.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void usesARiptideTridentRightAfterASwitchFromAPigInTheWater(boolean mitigationsOff) throws Exception {
        this.server.items = itemsWith(TRIDENT);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3i feet = this.standOnTheFloor(session);
        this.rideAPigInDeepWater(session, player, feet.add(0, 0, -3));
        AddEntityPacket pig = this.addEntity(PIG_RUNTIME_ID + 1, PIG_UNIQUE_ID + 1, "minecraft:pig");
        pig.setPosition(Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F));
        this.server.send(pig);
        this.server.send(link(PIG_UNIQUE_ID + 1, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && player.getVehicleData().vehicleRuntimeId == PIG_RUNTIME_ID + 1);
        assertTrue(this.usesAfterAClickOnTheAir(session, player, enchanted(item(TRIDENT, 1, 0), RIPTIDE, 3)));
        this.assertNothingFailed();
    }

    // With no rain, the player stands in a water source and mounts a pig on the dry floor 3 blocks north, so Boar's water flag from its last step on foot stays set. After
    // two ride inputs the server links it to another pig on the dry floor. Until its first input on that pig the client sits on the first pig, out of the water.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void takesNoWaterFlagFromBeforeTheFirstRideAtASwitchToAnotherPig(boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.disableMitigations(session, player, mitigationsOff);
        Vector3i feet = this.standOnTheFloor(session);
        this.putBlock(session, player, feet, this.table().defaultIndex("minecraft:water"));
        Vector3f eyes = Vector3f.from(feet.getX() + 0.5F, feet.getY() + 1.62F, feet.getZ() + 0.5F);
        this.toServer(lookingEast(eyes, 6), new ArrayList<>());
        this.toServer(lookingEast(eyes, 7), new ArrayList<>());
        this.rideAPig(session, player, Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() - 2.5F), 0, Vector3f.from(0, 2.3F, 0));
        Vec3 seat = onLoop(session, () -> player.getVehicleData().riderSeat);
        this.toServer(lookingEast(seat.toVector3f(), 8), new ArrayList<>());
        this.toServer(lookingEast(seat.toVector3f(), 9), new ArrayList<>());
        assertTrue(onLoop(session, () -> player.entityContext.hasComponent(WasInWaterFlagComponent.TYPE)));
        assertFalse(onLoop(session, player::isInWaterOrRain));
        AddEntityPacket pig = this.addEntity(PIG_RUNTIME_ID + 1, PIG_UNIQUE_ID + 1, "minecraft:pig");
        pig.setPosition(Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() - 5.5F));
        this.server.send(pig);
        this.server.send(link(PIG_UNIQUE_ID + 1, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && player.getVehicleData().vehicleRuntimeId == PIG_RUNTIME_ID + 1);
        assertFalse(onLoop(session, player::isInWaterOrRain));
        this.assertNothingFailed();
    }

    // Fills this block and the two over it with water, puts the player on a pig there with the seat 0.3 over the pig, and sends two ride inputs
    private void rideAPigInDeepWater(Session session, BoarPlayer player, Vector3i pool) throws Exception {
        this.fillWithWater(session, player, pool, 3);
        this.rideAPig(session, player, Vector3f.from(pool.getX() + 0.5F, pool.getY(), pool.getZ() + 0.5F), 0, Vector3f.from(0, 0.3F, 0));
        Vec3 seat = onLoop(session, () -> player.getVehicleData().riderSeat);
        this.toServer(lookingEast(seat.toVector3f(), 6), new ArrayList<>());
        this.toServer(lookingEast(seat.toVector3f(), 7), new ArrayList<>());
    }

    // Puts water in this block and the blocks over it, this many in all
    private void fillWithWater(Session session, BoarPlayer player, Vector3i bottom, int depth) throws Exception {
        int water = this.table().defaultIndex("minecraft:water");
        for (int y = 0; y < depth; y++) {
            this.putBlock(session, player, bottom.add(0, y, 0), water);
        }
    }

    // Puts the player on a boat at this position, in its back seat, with this seat offset
    private void rideABoatBehindItsDriver(Session session, BoarPlayer player, Vector3f at, Vector3f seatOffset) throws Exception {
        this.sendSeatOffset(seatOffset);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(at);
        boat.getMetadata().put(EntityDataTypes.CONTROLLING_RIDER_SEAT_INDEX, (byte) 1);
        this.server.send(boat);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && seatOffset.equals(player.seatOffset));
    }

    // Stands the player on a stone floor whose chunk also has stone 4 blocks over its feet, and returns its feet.
    private Vector3i standUnderARoof(Session session, BoarPlayer player) throws Exception {
        return this.standUnderARoof(session, player, false);
    }

    // As above, with no stone over the next block east if there is an opening
    private Vector3i standUnderARoof(Session session, BoarPlayer player, boolean opening) throws Exception {
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        // The word of the blocks at the X east of the feet and the feet's Z, and the bit of Y 5 in it
        int openWord = ((feet.getX() + 1) & 15) * 8 + (feet.getZ() & 15) / 2;
        int openBit = 1 << (5 + 16 * (feet.getZ() & 1));
        ByteBuf floorAndRoof = Unpooled.buffer();
        // The stone floor at Y 0, and stone at Y 5
        floorAndRoof.writeByte(9).writeByte(1).writeByte(0).writeByte(1 << 1 | 1);
        for (int word = 0; word < 4096 / 32; word++) {
            int bits = 1 | 1 << 5 | 1 << 16 | 1 << 21;
            floorAndRoof.writeIntLE(opening && word == openWord ? bits & ~openBit : bits);
        }
        VarInts.writeInt(floorAndRoof, 2);
        VarInts.writeInt(floorAndRoof, this.airRuntimeId);
        VarInts.writeInt(floorAndRoof, this.stoneRuntimeId);
        this.sendChunk(feet.getX() >> 4, feet.getZ() >> 4, floorAndRoof);
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (onLoop(session, () -> player.compensatedWorld.getBlockState(feet.add(0, 4, 0), 0).isAir())) {
            assertTrue(System.nanoTime() < deadline, "no roof within 10 seconds");
            this.answerLatency();
            Thread.sleep(20);
        }
        return feet;
    }

    // The StartGame has rain 1. The rain stops, and the client's level falls under 0.2 in 90 ticks. The player goes to the Nether and back, and the weather of the client's new dimension starts
    // from the rain of the StartGame, so the use of a trident of Riptide III starts.
    @Test
    void usesARiptideTridentInTheRainOfTheStartGameAfterAChangeOfDimension() throws Exception {
        this.server.items = itemsWith(TRIDENT);
        this.server.rainLevel = 1.0F;
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.weather(LevelEvent.STOP_RAINING, 0);
        this.inputs(session, 1, 90);
        for (int dimension : List.of(1, 0)) {
            ChangeDimensionPacket change = new ChangeDimensionPacket();
            change.setDimension(dimension);
            change.setPosition(this.startGame.getPlayerPosition());
            this.server.send(change);
            this.server.send(new Flush());
            this.answerLatencyAfter(ChangeDimensionPacket.class);
            awaitOnLoop(session, () -> player.pendingDimensionSwitches == 0);
        }
        assertTrue(this.usesAfterAClickOnTheAir(session, player, enchanted(item(TRIDENT, 1, 0), RIPTIDE, 3)));
        this.assertNothingFailed();
    }

    // The server sends a level event the protocol library does not know (ID 9999) without asking to decode it. It reaches the client as its bytes, and the player stays.
    @Test
    void passesALevelEventItDoesNotKnow() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        ByteBuf event = Unpooled.buffer();
        VarInts.writeUnsignedInt(event, this.codec().getPacketDefinition(LevelEventPacket.class).getId());
        VarInts.writeInt(event, 9999);
        event.writeFloatLE(0).writeFloatLE(0).writeFloatLE(0);
        VarInts.writeInt(event, 0);
        this.server.sendUndecoded(ByteBufUtil.getBytes(event));
        this.server.send(new Flush());
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The client's other packets.
        }
        assertFalse(onLoop(session, player::isClosed));
        TestBoar.assertNoFaults();
        // The test's client cannot decode it either, which shows that it got the bytes.
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (!this.logged.toString(StandardCharsets.UTF_8).contains("type null for id 9999")) {
            assertTrue(System.nanoTime() < deadline, "the client got no level event 9999 within 10 seconds");
            Thread.sleep(20);
        }
    }

    // The server sends a level event with an empty body, a start of rain cut short in its data, and a stop of rain cut short in its position. Each reaches the client as its
    // bytes without Boar seeing it and the player stays, and Boar reads a whole start of rain after them.
    @Test
    @EveryCheckedVersion
    void passesALevelEventItCannotRead() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<byte[]> events = this.takeFromTheClient(LevelEventPacket.class);
        ByteBuf empty = Unpooled.buffer();
        VarInts.writeUnsignedInt(empty, this.codec().getPacketDefinition(LevelEventPacket.class).getId());
        LevelEventPacket start = new LevelEventPacket();
        start.setType(LevelEvent.START_RAINING);
        start.setPosition(Vector3f.ZERO);
        start.setData(65535);
        LevelEventPacket stop = new LevelEventPacket();
        stop.setType(LevelEvent.STOP_RAINING);
        stop.setPosition(Vector3f.ZERO);
        // The header and the event take 3 bytes, so 5 bytes cut the position short.
        List<byte[]> sent = List.of(ByteBufUtil.getBytes(empty), Arrays.copyOf(this.withHeader(start), this.withHeader(start).length - 1), Arrays.copyOf(this.withHeader(stop), 8));
        long seen = RECORDER.sent.stream().filter(LevelEventPacket.class::equals).count();
        for (byte[] event : sent) {
            this.sendUndecodedAndAwait(event);
        }
        assertEquals(seen, RECORDER.sent.stream().filter(LevelEventPacket.class::equals).count());
        assertEquals(3, events.size());
        for (int i = 0; i < sent.size(); i++) {
            assertArrayEquals(sent.get(i), events.get(i), "level event " + i);
        }
        assertFalse(onLoop(session, player::isClosed));
        this.client.session.get().getPeer().getChannel().pipeline().remove("taken " + LevelEventPacket.class.getSimpleName());
        this.weather(LevelEvent.START_RAINING, 65535);
        assertEquals(seen + 1, RECORDER.sent.stream().filter(LevelEventPacket.class::equals).count());
        assertEquals(1f, (float) onLoop(session, () -> player.rainTarget));
        this.assertNothingFailed();
    }

    // The server sends a SetSpawnPosition of a spawn type the protocol library does not know (5), one cut short in the last VarInt, and then a whole one. The first two reach
    // the client as their bytes without Boar seeing them and the player stays, and Boar reads the whole one.
    @Test
    @EveryCheckedVersion
    void passesASetSpawnPositionItCannotDecode() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<byte[]> spawns = this.takeFromTheClient(SetSpawnPositionPacket.class);
        SetSpawnPositionPacket spawn = new SetSpawnPositionPacket();
        spawn.setSpawnType(SetSpawnPositionPacket.Type.PLAYER_SPAWN);
        spawn.setBlockPosition(Vector3i.from(1000, 64, -1000));
        spawn.setDimensionId(0);
        spawn.setSpawnPosition(Vector3i.from(1000, 64, -1000));
        byte[] whole = this.withHeader(spawn);
        // The type of a player spawn is the body's first byte.
        byte[] body = this.encoded(spawn);
        ByteBuf unknown = Unpooled.buffer();
        VarInts.writeUnsignedInt(unknown, this.codec().getPacketDefinition(SetSpawnPositionPacket.class).getId());
        VarInts.writeInt(unknown, 5);
        unknown.writeBytes(body, 1, body.length - 1);
        byte[] unknownType = ByteBufUtil.getBytes(unknown);
        byte[] cutShort = Arrays.copyOf(whole, whole.length - 1);
        long seen = RECORDER.sent.stream().filter(SetSpawnPositionPacket.class::equals).count();
        this.sendUndecodedAndAwait(unknownType);
        this.sendUndecodedAndAwait(cutShort);
        assertEquals(seen, RECORDER.sent.stream().filter(SetSpawnPositionPacket.class::equals).count());
        this.sendUndecodedAndAwait(whole);
        assertEquals(seen + 1, RECORDER.sent.stream().filter(SetSpawnPositionPacket.class::equals).count());
        assertEquals(3, spawns.size());
        assertArrayEquals(unknownType, spawns.get(0));
        assertArrayEquals(cutShort, spawns.get(1));
        assertArrayEquals(whole, spawns.get(2));
        assertFalse(onLoop(session, player::isClosed));
        this.assertNothingFailed();
    }

    // Has the server start or stop the rain with this data, which the client acknowledges before it holds hotbar slot 0.
    private void weather(LevelEvent type, int data) throws Exception {
        LevelEventPacket event = new LevelEventPacket();
        event.setType(type);
        event.setPosition(Vector3f.ZERO);
        event.setData(data);
        this.server.send(event);
        this.server.send(new Flush());
        this.answerLatencyAfter(LevelEventPacket.class);
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The answer.
        }
    }

    // Gives the player this item in hotbar slot 0, which the client holds, and has the client click the air with it. Returns whether Boar has the player use an item after it.
    private boolean usesAfterAClickOnTheAir(Session session, BoarPlayer player, ItemData item) throws Exception {
        this.giveAndAcknowledge(session, player, 0, item);
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The client's other packets.
        }
        this.client.session.get().sendPacket(this.clickAir(0, item));
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The click.
        }
        return onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM));
    }

    // The player holds a stone that the server enchanted with Depth Strider, and clicks the air with it naming armor slot 3, the feet. The client puts on only what can be worn,
    // in the slot of its kind, so Boar's feet slot stays empty, with no Depth Strider, and the stone stays in the hand.
    @Test
    void wearsNothingThatCannotBeWornForAClickOnTheAir() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        NbtMap depthStrider = NbtMap.builder().putShort("id", (short) DEPTH_STRIDER).putShort("lvl", (short) 3).build();
        ItemData stone = stones().toBuilder().count(1).tag(NbtMap.builder().putList("ench", NbtType.COMPOUND, depthStrider).build()).build();
        this.wearByAClickOnTheAir(session, player, stone, 3);
        assertEquals(List.of(true, "minecraft:stone"), onLoop(session, () -> List.of(player.compensatedInventory.armorContainer.get(3).isEmpty(),
                player.compensatedInventory.inventoryContainer.get(0).getData().getDefinition().getIdentifier())));
        this.assertNothingFailed();
    }

    // The player holds leather boots, and clicks the air with them naming armor slot 0, the head. The client puts boots on the feet, armor slot 3, whatever slot it names.
    @Test
    void wearsBootsOnTheFeetForAClickOnTheAirThatNamesAnotherSlot() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.wearByAClickOnTheAir(session, player, ItemData.builder().definition(LEATHER_BOOTS).count(1).build(), 0);
        assertEquals(List.of(true, "minecraft:leather_boots", true), onLoop(session, () -> List.of(player.compensatedInventory.armorContainer.get(0).isEmpty(),
                player.compensatedInventory.armorContainer.get(3).getData().getDefinition().getIdentifier(), player.compensatedInventory.inventoryContainer.get(0).isEmpty())));
        this.assertNothingFailed();
    }

    // The player holds a stack of 2 leather boots, and clicks the air with them naming the feet. HumanoidArmorItem::use swaps the whole stack, so both go on the feet and the hand is empty.
    @Test
    void wearsAStackOfBootsWholeForAClickOnTheAir() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.wearByAClickOnTheAir(session, player, ItemData.builder().definition(LEATHER_BOOTS).count(2).build(), 3);
        assertEquals(List.of(2, true), onLoop(session, () -> List.of(player.compensatedInventory.armorContainer.get(3).getData().getCount(),
                player.compensatedInventory.inventoryContainer.get(0).isEmpty())));
        this.assertNothingFailed();
    }

    // The server adds ruby boots of its own with no minecraft:wearable component, and the player clicks the air with them naming the feet. The client wears no add-on item by its name.
    @Test
    void wearsNoAddOnItemByItsNameForAClickOnTheAir() throws Exception {
        SimpleItemDefinition rubyBoots = new SimpleItemDefinition("x:ruby_boots", 3000, false);
        this.server.items = itemsWith(rubyBoots);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.wearByAClickOnTheAir(session, player, ItemData.builder().definition(rubyBoots).count(1).build(), 3);
        assertEquals(List.of(true, "x:ruby_boots"), onLoop(session, () -> List.of(player.compensatedInventory.armorContainer.get(3).isEmpty(),
                player.compensatedInventory.inventoryContainer.get(0).getData().getDefinition().getIdentifier())));
        this.assertNothingFailed();
    }

    // A creative player clicks the air with jade boots of the server's, whose minecraft:wearable component names the feet. The client puts a copy on and keeps the boots in the hand,
    // as the minecraft:wearable use takes nothing in creative, also from a stack of 1.
    @Test
    void keepsAWearableInTheHandOfACreativePlayer() throws Exception {
        SimpleItemDefinition jadeBoots = wearable("x:jade_boots", 3001, "slot.armor.feet");
        this.server.items = itemsWith(jadeBoots);
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        SetPlayerGameTypePacket creative = new SetPlayerGameTypePacket();
        creative.setGamemode(GameType.CREATIVE.ordinal());
        this.server.send(creative);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetPlayerGameTypePacket.class);
        awaitOnLoop(session, () -> player.actorGameType.gameType == GameType.CREATIVE);
        this.wearByAClickOnTheAir(session, player, ItemData.builder().definition(jadeBoots).count(1).build(), 3);
        assertEquals(List.of(1, 1), onLoop(session, () -> List.of(player.compensatedInventory.armorContainer.get(3).getData().getCount(),
                player.compensatedInventory.inventoryContainer.get(0).getData().getCount())));
        this.assertNothingFailed();
    }

    // A survival player clicks the air with a body armor of the server's, whose minecraft:wearable component names slot.armor.body. The client puts it in armor slot 4.
    @Test
    void wearsAWearableOfTheBodySlot() throws Exception {
        SimpleItemDefinition harness = wearable("x:harness", 3002, "slot.armor.body");
        this.server.items = itemsWith(harness);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.wearByAClickOnTheAir(session, player, ItemData.builder().definition(harness).count(1).build(), 3);
        assertEquals(List.of("x:harness", true), onLoop(session, () -> List.of(player.compensatedInventory.armorContainer.get(4).getData().getDefinition().getIdentifier(),
                player.compensatedInventory.inventoryContainer.get(0).isEmpty())));
        this.assertNothingFailed();
    }

    // A component-based item whose minecraft:wearable component names this slot
    private static SimpleItemDefinition wearable(String name, int runtimeId, String slot) {
        NbtMap components = NbtMap.builder().putCompound("components", NbtMap.builder().putCompound("minecraft:wearable", NbtMap.builder().putString("slot", slot).build()).build()).build();
        return new SimpleItemDefinition(name, runtimeId, ItemVersion.DATA_DRIVEN, true, components);
    }

    // The player wears boots with Curse of Binding, and clicks the air with leather boots. The client keeps the cursed boots on outside creative (HumanoidArmorItem::use).
    @Test
    void keepsBootsWithCurseOfBindingOnForAClickOnTheAir() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        NbtMap binding = NbtMap.builder().putShort("id", (short) 27).putShort("lvl", (short) 1).build();
        ItemData cursed = ItemData.builder().definition(LEATHER_BOOTS).count(1).tag(NbtMap.builder().putList("ench", NbtType.COMPOUND, binding).build()).build();
        this.readItemsOnTheClient();
        InventoryContentPacket armor = new InventoryContentPacket();
        armor.setContainerId(ContainerId.ARMOR);
        armor.setContents(List.of(ItemData.AIR, ItemData.AIR, ItemData.AIR, cursed));
        this.server.send(armor);
        this.server.send(new Flush());
        this.answerLatencyAfter(InventoryContentPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.armorContainer.get(3).isEmpty());
        this.wearByAClickOnTheAir(session, player, ItemData.builder().definition(LEATHER_BOOTS).count(1).build(), 3);
        assertEquals(List.of(true, false), onLoop(session, () -> List.of(player.compensatedInventory.armorContainer.get(3).getData().getTag() != null,
                player.compensatedInventory.inventoryContainer.get(0).isEmpty())));
        this.assertNothingFailed();
    }

    // The player wears boots with Depth Strider, and clicks the air with leather boots in a click that lists no action and no legacy slot. Boar's feet slot then has the leather
    // boots and the hand the Depth Strider boots.
    @Test
    void wearsBootsForAClickOnTheAirWithNoLegacySlot() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        ItemData boots = ItemData.builder().definition(LEATHER_BOOTS).count(1).build();
        List<ItemData> after = this.clickTheAirWithBoots(session, player, depthStriderBoots(), boots, boots);
        assertEquals(List.of(LEATHER_BOOTS.getIdentifier(), LEATHER_BOOTS.getIdentifier()), after.stream().map(item -> item.getDefinition().getIdentifier()).toList());
        assertEquals(List.of(false, true), after.stream().map(item -> item.getTag() != null).toList());
        this.assertNothingFailed();
    }

    // As above, but Boar does not know the item in the hand. The server wears it if it is the leather boots the client claims, so Boar knows neither the feet slot nor the hand,
    // and reads no Depth Strider from them.
    @Test
    void wearsNothingKnownForAClickOnTheAirWithAnItemBoarDoesNotKnow() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        ItemData boots = ItemData.builder().definition(LEATHER_BOOTS).count(1).build();
        List<ItemData> after = this.clickTheAirWithBoots(session, player, depthStriderBoots(), UnknownItem.of(1), boots);
        assertTrue(after.stream().allMatch(UnknownItem::is), after.toString());
        this.assertNothingFailed();
    }

    // As above, but the claimed leather boots are locked in their slot, so the server does not wear them, and Boar keeps the Depth Strider boots on the feet.
    @Test
    void wearsNothingForAClickOnTheAirWithAnItemBoarDoesNotKnowThatIsLocked() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        ItemData locked = ItemData.builder().definition(LEATHER_BOOTS).count(1).tag(NbtMap.builder().putByte("minecraft:item_lock", (byte) 1).build()).build();
        List<ItemData> after = this.clickTheAirWithBoots(session, player, depthStriderBoots(), UnknownItem.of(1), locked);
        assertEquals(List.of(false, true), after.stream().map(UnknownItem::is).toList());
        assertEquals(depthStriderBoots().getTag(), after.getFirst().getTag());
        this.assertNothingFailed();
    }

    // The player wears leather boots and holds boots with Depth Strider, and clicks the air claiming leather boots without the enchantment. The server refuses a click whose
    // item differs in its tags, so Boar keeps the leather boots on the feet and the Depth Strider boots in the hand.
    @Test
    void wearsNothingForAClickOnTheAirWhoseItemHasOtherTags() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        ItemData boots = ItemData.builder().definition(LEATHER_BOOTS).count(1).build();
        List<ItemData> after = this.clickTheAirWithBoots(session, player, boots, depthStriderBoots(), boots);
        assertEquals(List.of(false, true), after.stream().map(item -> item.getTag() != null).toList());
        this.assertNothingFailed();
    }

    // As above, with the claimed boots having Depth Strider but a count of 2.
    @Test
    void wearsNothingForAClickOnTheAirWhoseItemHasAnotherCount() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        ItemData boots = ItemData.builder().definition(LEATHER_BOOTS).count(1).build();
        List<ItemData> after = this.clickTheAirWithBoots(session, player, boots, depthStriderBoots(), depthStriderBoots().toBuilder().count(2).build());
        assertEquals(List.of(false, true), after.stream().map(item -> item.getTag() != null).toList());
        this.assertNothingFailed();
    }

    // As above, with the held Depth Strider boots damaged and the claimed ones not. The server does not compare the damage, so Boar puts the Depth Strider boots on.
    @Test
    void wearsBootsForAClickOnTheAirWhoseItemHasAnotherDamage() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        ItemData boots = ItemData.builder().definition(LEATHER_BOOTS).count(1).build();
        ItemData damaged = depthStriderBoots().toBuilder().tag(depthStriderBoots().getTag().toBuilder().putInt("Damage", 3).build()).build();
        List<ItemData> after = this.clickTheAirWithBoots(session, player, boots, damaged, depthStriderBoots());
        assertEquals(List.of(true, false), after.stream().map(item -> item.getTag() != null).toList());
        this.assertNothingFailed();
    }

    private static ItemData depthStriderBoots() {
        NbtMap depthStrider = NbtMap.builder().putShort("id", (short) DEPTH_STRIDER).putShort("lvl", (short) 3).build();
        return ItemData.builder().definition(LEATHER_BOOTS).count(1).tag(NbtMap.builder().putList("ench", NbtType.COMPOUND, depthStrider).build()).build();
    }

    // The player wears this on its feet and holds this in hotbar slot 0, and the client clicks the air claiming this item, in a click that lists no action and no legacy slot.
    // Returns Boar's feet slot and hand after the click.
    private List<ItemData> clickTheAirWithBoots(Session session, BoarPlayer player, ItemData worn, ItemData held, ItemData claimed) throws Exception {
        this.readItemsOnTheClient();
        InventoryContentPacket armor = new InventoryContentPacket();
        armor.setContainerId(ContainerId.ARMOR);
        armor.setContents(List.of(ItemData.AIR, ItemData.AIR, ItemData.AIR, worn));
        this.server.send(armor);
        this.server.send(new Flush());
        this.answerLatencyAfter(InventoryContentPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.armorContainer.get(3).isEmpty());
        this.giveAndAcknowledge(session, player, 0, UnknownItem.is(held) ? claimed : held);
        if (UnknownItem.is(held)) {
            onLoop(session, () -> {
                player.compensatedInventory.inventoryContainer.set(0, held);
                return null;
            });
        }
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The client's other packets.
        }
        this.client.session.get().sendPacket(this.clickAir(0, claimed));
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The click.
        }
        return onLoop(session, () -> List.of(player.compensatedInventory.armorContainer.get(3).getData(), player.compensatedInventory.inventoryContainer.get(0).getData()));
    }

    // Gives the player this item in hotbar slot 0, which the client holds, and has the client click the air with it, naming this armor slot as the slot it puts the item in.
    private void wearByAClickOnTheAir(Session session, BoarPlayer player, ItemData item, int armorSlot) throws Exception {
        this.giveAndAcknowledge(session, player, 0, item);
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The client's other packets.
        }
        InventoryTransactionPacket click = this.clickAir(0, item);
        click.setLegacyRequestId(-2);
        // 6 is the armor in the client's container names.
        click.getLegacySlots().add(new LegacySetItemSlotData(6, new byte[]{(byte) armorSlot}));
        click.getActions().add(new InventoryActionData(InventorySource.fromContainerWindowId(ContainerId.INVENTORY), 0, item, ItemData.AIR));
        this.client.session.get().sendPacket(click);
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The click.
        }
    }

    // The client's release of the item it uses, from this hotbar slot with this item.
    private InventoryTransactionPacket release(int slot, ItemData inHand) {
        InventoryTransactionPacket release = new InventoryTransactionPacket();
        release.setTransactionType(InventoryTransactionType.ITEM_RELEASE);
        release.setActionType(0);
        release.setHotbarSlot(slot);
        release.setItemInHand(inHand);
        release.setHeadPosition(this.startGame.getPlayerPosition());
        return release;
    }

    // The player draws a bow in slot 1 and has stone in slot 2. The client clicks the air from slot 2 without a MobEquipment of slot 2. The server selects slot 2 only for that click
    // (ItemUseInventoryTransaction::handle), so Boar's slot stays 1, and the use of the bow goes on at the next tick.
    @Test
    void selectsTheSlotOfAClickOnlyForTheClick() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.startUsing(session, player, 1, ItemData.builder().definition(BOW).count(1).build());
        this.serverSets(session, player, 2, stones(), held -> !held.isNull() && held.getCount() == 64);
        this.client.session.get().sendPacket(this.clickAir(2, stones()));
        this.inputs(session, 1, 1);
        assertEquals(List.of(1, true), onLoop(session, () -> List.of(player.compensatedInventory.heldItemSlot, player.actorDataFlag.has(EntityFlag.USING_ITEM))));
        this.assertNothingFailed();
    }

    // The client selects slot 5 and draws the bow there before the tick whose LocalPlayer::normalTick sends the MobEquipment of slot 5, so an input comes between the click and the MobEquipment.
    // The use goes on through both inputs.
    @Test
    void keepsTheUseOfASlotWhoseMobEquipmentComesAfterTheClick() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        ItemData bow = ItemData.builder().definition(BOW).count(1).build();
        this.giveAndAcknowledge(session, player, 5, bow);
        this.client.session.get().sendPacket(this.clickAir(5, bow));
        this.inputs(session, 1, 1);
        this.client.session.get().sendPacket(hold(5));
        this.inputs(session, 2, 1);
        assertEquals(List.of(5, true), onLoop(session, () -> List.of(player.compensatedInventory.heldItemSlot, player.actorDataFlag.has(EntityFlag.USING_ITEM))));
        this.assertNothingFailed();
    }

    // The client clicks the air with a bow from slot 5 and never sends the MobEquipment of slot 5, which an honest client sends from its next tick. The use stops in the third input.
    @Test
    void stopsTheUseOfASlotThatNoMobEquipmentSelects() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        ItemData bow = ItemData.builder().definition(BOW).count(1).build();
        this.giveAndAcknowledge(session, player, 5, bow);
        this.client.session.get().sendPacket(this.clickAir(5, bow));
        List<Boolean> using = new ArrayList<>();
        for (int tick = 1; tick <= 3; tick++) {
            this.inputs(session, tick, 1);
            using.add(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        }
        assertEquals(List.of(true, true, false), using);
        this.assertNothingFailed();
    }

    // The player holds stone in slot 0, clicks the air with a bow from slot 5 and never selects slot 5. The server starts a use with the selected slot's item
    // (ItemInUseComponentRemoveSystem::_tickStartOrStopUsingItemSystem). The START_USING_ITEM of the first input after the click, which comes before an honest client's MobEquipment, reaches
    // the server, and that of the next input does not.
    @Test
    void checksAUseStartAgainstTheSelectedSlotAfterTheFirstInput() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        ItemData bow = ItemData.builder().definition(BOW).count(1).build();
        this.giveAndAcknowledge(session, player, 5, bow);
        this.serverSets(session, player, 0, this.stones(), held -> !held.isNull());
        this.client.session.get().sendPacket(this.clickAir(5, bow));
        List<Boolean> starts = new ArrayList<>();
        for (int tick = 1; tick <= 2; tick++) {
            PlayerAuthInputPacket input = this.forward(tick, 1);
            input.getInputData().add(PlayerAuthInputData.START_USING_ITEM);
            this.client.session.get().sendPacket(input);
            BedrockPacket packet;
            do {
                packet = this.server.await();
            } while (!(packet instanceof PlayerAuthInputPacket received && received.getTick() == tick));
            starts.add(((PlayerAuthInputPacket) packet).getInputData().contains(PlayerAuthInputData.START_USING_ITEM));
        }
        assertEquals(List.of(true, false), starts);
        this.assertNothingFailed();
    }

    // Player::normalTick stops the use when the selected slot is not the one the use started in, also with the same item, at its next tick: a slot that is back by then keeps the use.
    @Test
    void stopsUsingWhenAnotherSlotIsSelectedAtTheNextTick() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        ItemData bow = ItemData.builder().definition(BOW).count(1).build();
        this.startUsing(session, player, 0, bow);
        this.serverSets(session, player, 1, bow, held -> held.getCount() == 1);
        this.inputs(session, 1, 1);

        this.client.session.get().sendPacket(hold(1));
        this.client.session.get().sendPacket(hold(0));
        this.inputs(session, 2, 1);
        assertEquals(0, onLoop(session, () -> player.compensatedInventory.heldItemSlot));
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));

        this.client.session.get().sendPacket(hold(1));
        awaitOnLoop(session, () -> player.compensatedInventory.heldItemSlot == 1);
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        this.inputs(session, 3, 1);
        assertFalse(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        this.assertNothingFailed();
    }

    // ItemStackBase::sameItem fails for another item, also with the same count, and for an empty slot, so Player::normalTick stops the use at the next tick, before its movement.
    // The use is confirmed and older than 5 ticks, so Boar would force the slowdown on a walk the client no longer slows.
    @Test
    void stopsUsingWhenTheServerPutsAnotherItemOrNothingInTheSlot() throws Exception {
        this.server.items = itemsWith(GOLDEN_APPLE, POTION);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        this.startUsing(session, player, 0, ItemData.builder().definition(GOLDEN_APPLE).count(5).build());
        this.confirmUse(session, player);
        this.inputs(session, eyes(feet), 6, 6);
        this.serverSets(session, player, 0, ItemData.builder().definition(POTION).count(5).build(), held -> held.getDefinition().getIdentifier().equals("minecraft:potion"));
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        PlayerAuthInputPacket walk = authInput();
        walk.setRotation(Vector3f.from(0, -90, -90));
        walk.setPosition(eyes(feet));
        walk.getInputData().add(PlayerAuthInputData.UP);
        walk.setMotion(Vector2f.from(0, 1));
        walk.setRawMoveVector(Vector2f.from(0, 1));
        walk.setAnalogMoveVector(Vector2f.from(0, 1));
        walk.setTick(12);
        long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
        this.client.session.get().sendPacket(walk);
        awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() > before);
        assertFalse(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        String dump = onLoop(session, () -> player.getMovementTrace().dump(""));
        String trace = dump.substring(dump.indexOf("--- failing tick ---"));
        assertTrue(trace.contains("path: prediction"), trace);
        assertFalse(trace.contains("item use slowdown"), trace);

        this.startUsing(session, player, 0, ItemData.builder().definition(GOLDEN_APPLE).count(5).build());
        this.inputs(session, eyes(feet), 13, 1);
        this.serverSets(session, player, 0, ItemData.AIR, held -> held.getCount() == 0);
        this.inputs(session, eyes(feet), 14, 1);
        assertFalse(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        this.assertNothingFailed();
    }

    // Boar's held slot is empty while the client clicks with an item, a gap in Boar's inventory. The use of the claimed item lasts until Boar's slot has an item,
    // so the server's "using" asks for no release, which would end the use on the server.
    @Test
    void keepsTheUseOfTheClaimedItemWhileBoarsSlotIsEmpty() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.readItemsOnTheClient();
        this.inputs(session, 1, 1);
        this.client.session.get().sendPacket(this.clickAir(0, ItemData.builder().definition(BOW).count(1).build()));
        awaitOnLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM));
        this.inputs(session, 2, 3);
        this.serverSaysUsing();
        this.inputs(session, 5, 1);
        assertEquals(List.of(), releases(this.toServerUntilInput(5)));
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        assertTrue(onLoop(session, () -> player.getItemInUse().isServerConfirmed()));
        this.assertNothingFailed();
    }

    // Boar never checked a claimed item, so its use has no time and the default slowdown, until Boar's slot has the item: a claimed golden apple outlasts its 32 ticks,
    // and stops at the next tick once Boar's slot has it. A claimed item of factor 1.0 slows by the default until Boar's slot has it.
    @Test
    void takesTheTimeAndTheSlowdownOfAClaimedItemOnlyFromBoarsSlot() throws Exception {
        SimpleItemDefinition wand = withUseModifiers("cubecraft:wand", 5001, NbtMap.builder().putFloat("use_duration", 1.6F).build());
        this.server.items = itemsWith(GOLDEN_APPLE, wand);
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.readItemsOnTheClient();
        this.inputs(session, 1, 1);
        ItemData apples = ItemData.builder().definition(GOLDEN_APPLE).count(5).build();
        this.client.session.get().sendPacket(this.clickAir(0, apples));
        awaitOnLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM));
        this.inputs(session, 2, 40);
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        this.serverSets(session, player, 0, apples, held -> held.getCount() == 5);
        this.inputs(session, 42, 1);
        assertFalse(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));

        ItemData wands = ItemData.builder().definition(wand).count(1).build();
        this.client.session.get().sendPacket(hold(1));
        this.client.session.get().sendPacket(this.clickAir(1, wands));
        awaitOnLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM));
        assertEquals(0.35F, onLoop(session, () -> player.getItemInUse().getSlowdownFactor()));
        this.serverSets(session, player, 1, wands, held -> held.getCount() == 1);
        this.inputs(session, 43, 1);
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        assertEquals(1.0F, onLoop(session, () -> player.getItemInUse().getSlowdownFactor()));
        this.assertNothingFailed();
    }

    // The client turns its sprint back on by itself while it uses an item of factor 1.0: SprintTriggerSystem::doIntentTick blocks it only while the use slows the player.
    @Test
    void sprintsAgainWhileUsingAnItemThatDoesNotSlow() throws Exception {
        SimpleItemDefinition wand = withUseModifiers("cubecraft:wand", 5001, NbtMap.builder().putFloat("use_duration", 1.6F).build());
        this.server.items = itemsWith(wand);
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.inputs(session, 1, 1);
        this.startUsing(session, player, 0, ItemData.builder().definition(wand).count(1).build());
        PlayerAuthInputPacket sprint = this.forward(2, 1);
        sprint.getInputData().add(PlayerAuthInputData.START_SPRINTING);
        long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
        this.client.session.get().sendPacket(sprint);
        awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() > before);

        // "Using", without the sprint
        this.serverSaysUsing();
        awaitOnLoop(session, () -> player.serverClearedSprint);
        this.client.session.get().sendPacket(this.forward(3, 1));
        Thread.sleep(50);
        this.client.session.get().sendPacket(this.forward(4, 1));
        awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= before + 3);
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.SPRINTING)));
        this.assertNothingFailed();
    }

    // The client ends a potion at 0 ticks left and sends nothing. The server's "using" from before that arrives after it: the server ends that use itself, so Boar asks for no release.
    @Test
    void asksForNoReleaseWhenTheServersUseOutlastsATimeOut() throws Exception {
        this.server.items = itemsWith(POTION);
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.startUsing(session, player, 0, ItemData.builder().definition(POTION).count(1).build());
        this.inputs(session, 1, 32);
        SetEntityDataPacket using = new SetEntityDataPacket();
        using.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        using.getMetadata().setFlag(EntityFlag.USING_ITEM, true);
        this.server.send(using);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(SetEntityDataPacket.class);
        this.inputs(session, 33, 1);
        assertFalse(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        this.inputs(session, 34, 1);
        assertEquals(List.of(), releases(this.toServerUntilInput(34)));
        assertFalse(onLoop(session, () -> player.getItemInUse().isServerOnlyUse()));
        this.assertNothingFailed();
    }

    // The player sprints and then uses its bow. The server stopped the sprint the client started, and the client stops using its bow in the tick it sprints again by itself.
    // Boar takes the stop before that input's sprint check.
    @Test
    void sprintsAgainInTheInputWhoseTickStopsTheUse() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.inputs(session, 1, 1);
        PlayerAuthInputPacket sprint = this.forward(2, 1);
        sprint.getInputData().add(PlayerAuthInputData.START_SPRINTING);
        long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
        this.client.session.get().sendPacket(sprint);
        awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() > before);
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.SPRINTING)));
        this.startUsing(session, player, 0, ItemData.builder().definition(BOW).count(1).build());

        // "Using", without the sprint
        this.serverSaysUsing();
        awaitOnLoop(session, () -> player.serverClearedSprint);
        this.client.session.get().sendPacket(this.forward(3, 0.35F * 0.35F));
        Thread.sleep(50);
        this.client.session.get().sendPacket(hold(1));
        this.client.session.get().sendPacket(this.forward(4, 1));
        awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= before + 3);
        assertFalse(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.SPRINTING)));
        this.assertNothingFailed();
    }

    // The client gets no use of stone. So a START_USING_ITEM, which Boar refuses, does not hold back the sprint that the client starts again by itself after the server stopped it.
    @Test
    void sprintsAgainInTheInputOfARefusedUseStart() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.inputs(session, 1, 1);
        PlayerAuthInputPacket sprint = this.forward(2, 1);
        sprint.getInputData().add(PlayerAuthInputData.START_SPRINTING);
        long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
        this.client.session.get().sendPacket(sprint);
        awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() > before);
        this.giveAndAcknowledge(session, player, 0, ItemData.builder().definition(STONE).count(1).build());

        SetEntityDataPacket stop = new SetEntityDataPacket();
        stop.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        stop.getMetadata().setFlag(EntityFlag.SPRINTING, false);
        this.server.send(stop);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityDataPacket.class);
        awaitOnLoop(session, () -> player.serverClearedSprint);
        this.client.session.get().sendPacket(this.forward(3, 1));
        Thread.sleep(50);
        PlayerAuthInputPacket use = this.forward(4, 1);
        use.getInputData().add(PlayerAuthInputData.START_USING_ITEM);
        this.client.session.get().sendPacket(use);
        awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= before + 3);
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.SPRINTING)));
        this.assertNothingFailed();
    }

    // The server gives a survival player 6 food, and then 7. The client starts no sprint with 6 food or less without MayFly (SprintTriggerSystem::doSetRequestTick), so Boar keeps
    // the sprint off and the server does not get the start. With 7 food the start goes through.
    @Test
    void startsNoSprintWithSixFoodOrLess() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.inputs(session, 1, 1);
        assertEquals(List.of(false, true), List.of(this.startsASprint(session, player, 6, 2), this.startsASprint(session, player, 7, 3)));
        this.assertNothingFailed();
    }

    // The server gives a survival player MayFly and 6 food. The client starts a sprint with MayFly whatever its food, and the start goes through.
    @Test
    void startsASprintWithSixFoodAndMayFly() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        AbilityLayer layer = new AbilityLayer();
        layer.setLayerType(AbilityLayer.Type.BASE);
        layer.getAbilitiesSet().add(Ability.MAY_FLY);
        layer.getAbilityValues().add(Ability.MAY_FLY);
        UpdateAbilitiesPacket abilities = new UpdateAbilitiesPacket();
        abilities.setUniqueEntityId(FakeSpectrumServer.UNIQUE_ID);
        abilities.setPlayerPermission(PlayerPermission.MEMBER);
        abilities.setCommandPermission(CommandPermission.ANY);
        abilities.setAbilityLayers(List.of(layer));
        this.server.send(abilities);
        this.server.send(new Flush());
        this.answerLatencyAfter(UpdateAbilitiesPacket.class);
        awaitOnLoop(session, () -> player.abilities.abilities.contains(Ability.MAY_FLY));
        this.inputs(session, 1, 1);
        assertTrue(this.startsASprint(session, player, 6, 2));
        this.assertNothingFailed();
    }

    // Whether the server gets the sprint start of the input with this tick, sent with this food, and Boar takes the sprint.
    private boolean startsASprint(Session session, BoarPlayer player, int food, int tick) throws Exception {
        UpdateAttributesPacket attributes = new UpdateAttributesPacket();
        attributes.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        attributes.getAttributes().add(new AttributeData("minecraft:player.hunger", 0, 20, food, 0, 20, 20, List.of()));
        this.server.send(attributes);
        this.server.send(new Flush());
        this.answerLatencyAfter(UpdateAttributesPacket.class);
        awaitOnLoop(session, () -> player.hunger == food);

        PlayerAuthInputPacket sprint = this.forward(tick, 1);
        sprint.getInputData().add(PlayerAuthInputData.START_SPRINTING);
        this.client.session.get().sendPacket(sprint);
        BedrockPacket packet;
        do {
            packet = this.server.await();
        } while (!(packet instanceof PlayerAuthInputPacket input && input.getTick() == tick));
        boolean starts = ((PlayerAuthInputPacket) packet).getInputData().contains(PlayerAuthInputData.START_SPRINTING);
        assertEquals(starts, onLoop(session, () -> player.actorDataFlag.has(EntityFlag.SPRINTING)), "food " + food);
        return starts;
    }

    // ItemStackBase::sameItem leaves out the count and the damage, so the use goes on, with PlayerItemInUse::updateItemInUse's copy of the new stack.
    @Test
    void keepsUsingWhenTheCountOrTheDamageOfTheItemChanges() throws Exception {
        this.server.items = itemsWith(GOLDEN_APPLE);
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.startUsing(session, player, 0, ItemData.builder().definition(GOLDEN_APPLE).count(5).build());
        this.inputs(session, 1, 1);
        this.serverSets(session, player, 0, ItemData.builder().definition(GOLDEN_APPLE).count(4).build(), held -> held.getCount() == 4);
        this.inputs(session, 2, 1);
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        assertEquals(4, onLoop(session, () -> player.getItemInUse().getStack().getCount()));

        this.startUsing(session, player, 1, ItemData.builder().definition(BOW).count(1).build());
        this.inputs(session, 3, 1);
        ItemData damaged = ItemData.builder().definition(BOW).count(1).tag(NbtMap.builder().putInt("Damage", 5).build()).build();
        this.serverSets(session, player, 1, damaged, held -> held.getTag() != null);
        this.inputs(session, 4, 1);
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
        assertEquals(5, onLoop(session, () -> player.getItemInUse().getStack().getTag().getInt("Damage")));
        this.assertNothingFailed();
    }

    // The server's metadata stops the use, and the client clicks again before its next tick: the new use counts its own 32 ticks.
    @Test
    void countsTheTimeOfAUseThatStartsAgainBeforeTheNextTick() throws Exception {
        this.server.items = itemsWith(GOLDEN_APPLE);
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        ItemData apples = ItemData.builder().definition(GOLDEN_APPLE).count(5).build();
        this.startUsing(session, player, 0, apples);
        this.inputs(session, 1, 10);
        assertEquals(23, onLoop(session, () -> player.getItemInUse().getDuration()));

        SetEntityDataPacket stopped = new SetEntityDataPacket();
        stopped.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        stopped.getMetadata().setFlag(EntityFlag.USING_ITEM, false);
        this.server.send(stopped);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityDataPacket.class);
        awaitOnLoop(session, () -> !player.actorDataFlag.has(EntityFlag.USING_ITEM));
        this.client.session.get().sendPacket(this.clickAir(0, apples));
        awaitOnLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM));
        this.inputs(session, 11, 1);
        assertEquals(32, onLoop(session, () -> player.getItemInUse().getDuration()));
        this.assertNothingFailed();
    }

    // While the client uses a bow, which has no minecraft:use_modifiers, ItemUseSlowdownSystemImpl slows its move input by 0.35 squared.
    @Test
    void walksSlowedByTheDefaultFactorWhileUsingABow() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        assertEquals(List.of(), this.walkWhileUsing(session, player, ItemData.builder().definition(BOW).count(1).build(), 0.35F * 0.35F));
        this.assertNothingFailed();
    }

    // The player has arrows, and the server's metadata says the player uses its bow, but the client answers neither it nor the latency packets after it, and walks with its move
    // vector not slowed. Boar slows the walk, so it fails.
    @Test
    void slowsTheWalkOfAUseWhoseMetadataTheClientDoesNotAnswer() throws Exception {
        assertFalse(this.walkWithoutAnswers(bow(), true, 1, null, null).isEmpty());
    }

    // As above, with the client's move vector slowed by 0.35 squared, which passes.
    @Test
    void walksSlowedWhileUsingABowWhoseMetadataTheClientDoesNotAnswer() throws Exception {
        assertEquals(List.of(), this.walkWithoutAnswers(bow(), true, 0.35F * 0.35F, null, null));
    }

    // As the first, but Boar knows of no arrow, without which the client does not start to draw the bow, so Boar waits for the client's answer and the walk passes.
    @Test
    void passesTheWalkOfABowUseWithNoArrow() throws Exception {
        assertEquals(List.of(), this.walkWithoutAnswers(bow(), false, 1, null, null));
    }

    // As the first, but the server sends flags without "using" after the click, which may stop the use on the client, so the walk passes.
    @Test
    void passesTheWalkOfAUseAfterFlagsWithoutUsing() throws Exception {
        assertEquals(List.of(), this.walkWithoutAnswers(bow(), true, 1, null, flagsWithoutUsing()));
    }

    // As the first, but the server sent flags without "using" before the click, which the client has not answered, so they may reach it after its start and the walk passes.
    @Test
    void passesTheWalkOfAUseAfterUnansweredFlagsWithoutUsing() throws Exception {
        assertEquals(List.of(), this.walkWithoutAnswers(bow(), true, 1, flagsWithoutUsing(), null));
    }

    // As the first, with chorus fruit, which has a cooldown Boar does not know, so the client may not have started and the walk passes.
    @Test
    void passesTheWalkOfAUseOfAnItemWithACooldown() throws Exception {
        assertEquals(List.of(), this.walkWithoutAnswers(ItemData.builder().definition(CHORUS_FRUIT).count(1).build(), true, 1, null, null));
    }

    // The player rides a boat and the server sends flags without "using", which Boar does not apply in a vehicle and the client does not answer. The player is out of the boat,
    // clicks the air with a bow, and the server says it uses the bow. The flags may still reach the client after its start, so Boar waits for the client's answer.
    @Test
    void waitsForTheAnswerToAUseAfterFlagsSentInAVehicle() throws Exception {
        this.server.items = itemsWith(ARROW);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.inputs(session, 1, 3);
        this.giveWithArrows(session, player, bow(), true);
        this.server.send(this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat"));
        SetEntityLinkPacket ride = new SetEntityLinkPacket();
        ride.setEntityLink(new EntityLinkData(BOAT_UNIQUE_ID, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.RIDER, false, false));
        this.server.send(ride);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(session, () -> player.getVehicleData() != null);
        this.sendUnanswered(flagsWithoutUsing());
        onLoop(session, () -> {
            player.setVehicleData(null);
            return null;
        });
        this.client.session.get().sendPacket(hold(0));
        awaitOnLoop(session, () -> player.compensatedInventory.heldItemSlot == 0);
        this.client.session.get().sendPacket(this.clickAir(0, bow()));
        awaitOnLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM));
        this.sendUnanswered(using());
        assertEquals(List.of(true, false), onLoop(session, () -> List.of(player.getItemInUse().isServerSentUsing(), player.getItemInUse().isSlowdownCertain())));
        this.assertNothingFailed();
    }

    // Gives the player this item in hotbar slot 0, and arrows in slot 1 or none.
    private void giveWithArrows(Session session, BoarPlayer player, ItemData item, boolean arrows) throws Exception {
        this.readItemsOnTheClient();
        List<ItemData> inventory = new ArrayList<>(Collections.nCopies(36, ItemData.AIR));
        inventory.set(0, item);
        if (arrows) {
            inventory.set(1, ItemData.builder().definition(ARROW).count(64).build());
        }
        InventoryContentPacket content = new InventoryContentPacket();
        content.setContainerId(ContainerId.INVENTORY);
        content.setContents(inventory);
        this.server.send(content);
        this.server.send(new Flush());
        this.answerLatencyAfter(InventoryContentPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.inventoryContainer.get(0).isEmpty());
    }

    private static ItemData bow() {
        return ItemData.builder().definition(BOW).count(1).build();
    }

    private static SetEntityDataPacket flagsWithoutUsing() {
        SetEntityDataPacket flags = new SetEntityDataPacket();
        flags.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        flags.getMetadata().setFlag(EntityFlag.HAS_GRAVITY, true);
        return flags;
    }

    private static SetEntityDataPacket using() {
        SetEntityDataPacket using = new SetEntityDataPacket();
        using.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        using.getMetadata().setFlag(EntityFlag.USING_ITEM, true);
        return using;
    }

    // The server sends this packet, which the client gets and does not answer.
    private void sendUnanswered(SetEntityDataPacket packet) throws Exception {
        this.server.send(packet);
        this.server.send(new Flush());
        this.client.await(SetEntityDataPacket.class);
    }

    // A component-based item's minecraft:use_modifiers sets the factor with its movement_modifier.
    @Test
    void walksSlowedByTheMovementModifierOfTheItem() throws Exception {
        SimpleItemDefinition wand = withUseModifiers("cubecraft:slow_wand", 5000, NbtMap.builder().putFloat("use_duration", 1.6F).putFloat("movement_modifier", 0.5F).build());
        this.server.items = itemsWith(wand);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        assertEquals(List.of(), this.walkWhileUsing(session, player, ItemData.builder().definition(wand).count(1).build(), 0.5F * 0.5F));
        this.assertNothingFailed();
    }

    // A movement_modifier of 0.8 slows the client to 0.64 of its input, also in the ticks after the use starts.
    @Test
    void walksSlowedByAWeakMovementModifier() throws Exception {
        SimpleItemDefinition wand = withUseModifiers("cubecraft:heavy_wand", 5002, NbtMap.builder().putFloat("use_duration", 1.6F).putFloat("movement_modifier", 0.8F).build());
        this.server.items = itemsWith(wand);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        assertEquals(List.of(), this.walkWhileUsing(session, player, ItemData.builder().definition(wand).count(1).build(), 0.8F * 0.8F));
        this.assertNothingFailed();
    }

    // A component-based item whose minecraft:use_modifiers has no movement_modifier does not slow the client.
    @Test
    void walksUnslowedWithUseModifiersThatHaveNoMovementModifier() throws Exception {
        SimpleItemDefinition wand = withUseModifiers("cubecraft:wand", 5001, NbtMap.builder().putFloat("use_duration", 1.6F).build());
        this.server.items = itemsWith(wand);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        assertEquals(List.of(), this.walkWhileUsing(session, player, ItemData.builder().definition(wand).count(1).build(), 1));
        this.assertNothingFailed();
    }

    // The fake server's items, with these
    private static List<ItemDefinition> itemsWith(ItemDefinition... more) {
        List<ItemDefinition> items = new ArrayList<>(ITEMS);
        items.addAll(List.of(more));
        return items;
    }

    // A data-driven item with these components
    private static SimpleItemDefinition dataDriven(String name, int runtimeId, NbtMap components) {
        return new SimpleItemDefinition(name, runtimeId, ItemVersion.DATA_DRIVEN, true, NbtMap.builder().putCompound("components", components).build());
    }

    // A component-based item with this minecraft:use_modifiers component
    private static SimpleItemDefinition withUseModifiers(String name, int runtimeId, NbtMap modifiers) {
        NbtMap components = NbtMap.builder().putCompound("components", NbtMap.builder().putCompound("minecraft:use_modifiers", modifiers).build()).build();
        return new SimpleItemDefinition(name, runtimeId, ItemVersion.DATA_DRIVEN, true, components);
    }

    // A click on the air with the item in this hotbar slot, as a real client sends it to use the item.
    private InventoryTransactionPacket clickAir(int slot, ItemData inHand) {
        InventoryTransactionPacket click = new InventoryTransactionPacket();
        click.setTransactionType(InventoryTransactionType.ITEM_USE);
        click.setActionType(1);
        click.setTriggerType(ItemUseTransaction.TriggerType.PLAYER_INPUT);
        click.setBlockPosition(Vector3i.ZERO);
        click.setBlockFace(-1);
        click.setHotbarSlot(slot);
        click.setItemInHand(inHand);
        click.setPlayerPosition(this.startGame.getPlayerPosition());
        click.setClickPosition(Vector3f.ZERO);
        click.setBlockDefinition(Definitions.ANY_BLOCK.getDefinition(this.airRuntimeId));
        click.setClientInteractPrediction(ItemUseTransaction.PredictedResult.SUCCESS);
        return click;
    }

    // Gives the player this item in this hotbar slot, which the client then holds and clicks the air with, and waits until Boar has the use.
    private void startUsing(Session session, BoarPlayer player, int slot, ItemData item) throws Exception {
        this.giveAndAcknowledge(session, player, slot, item);
        this.client.session.get().sendPacket(hold(slot));
        awaitOnLoop(session, () -> player.compensatedInventory.heldItemSlot == slot);
        this.client.session.get().sendPacket(this.clickAir(slot, item));
        awaitOnLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM));
    }

    // Has the server say that the player uses an item, which the client acknowledges. Boar forces the slowdown only after that.
    private void confirmUse(Session session, BoarPlayer player) throws Exception {
        this.serverSaysUsing();
        awaitOnLoop(session, () -> player.getItemInUse().isServerConfirmed());
    }

    // Has the server's metadata say that the player uses an item, which the client acknowledges.
    private void serverSaysUsing() throws Exception {
        SetEntityDataPacket using = new SetEntityDataPacket();
        using.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        using.getMetadata().setFlag(EntityFlag.USING_ITEM, true);
        this.server.send(using);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityDataPacket.class);
    }

    // The packets the server gets up to the input of this tick, which it takes too.
    private List<BedrockPacket> toServerUntilInput(long tick) throws Exception {
        List<BedrockPacket> toServer = new ArrayList<>();
        for (BedrockPacket packet; !((packet = this.server.await()) instanceof PlayerAuthInputPacket input && input.getTick() == tick); ) {
            toServer.add(packet);
        }
        return toServer;
    }

    // The ITEM_RELEASE transactions among these packets
    private static List<BedrockPacket> releases(List<BedrockPacket> packets) {
        return packets.stream().filter(packet -> packet instanceof InventoryTransactionPacket transaction && transaction.getTransactionType() == InventoryTransactionType.ITEM_RELEASE).toList();
    }

    // An input at the StartGame position that walks forward with the sprint key held, with the client's move vector slowed by this much.
    private PlayerAuthInputPacket forward(int tick, float slowdown) {
        PlayerAuthInputPacket input = authInput();
        input.setPosition(this.startGame.getPlayerPosition());
        input.getInputData().add(PlayerAuthInputData.UP);
        input.getInputData().add(PlayerAuthInputData.SPRINT_DOWN);
        input.setMotion(Vector2f.from(0, slowdown));
        input.setRawMoveVector(Vector2f.from(0, 1));
        input.setAnalogMoveVector(Vector2f.from(0, 1));
        input.setTick(tick);
        return input;
    }

    // Has the server set this inventory slot, which the client acknowledges, and waits until Boar has the item.
    private void serverSets(Session session, BoarPlayer player, int slot, ItemData item, Predicate<ItemData> applied) throws Exception {
        this.server.send(slot(ContainerId.INVENTORY, slot, item, ItemData.AIR));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> applied.test(player.compensatedInventory.inventoryContainer.getBacking(slot).getData()));
    }

    // Sends this many inputs at the StartGame position from this tick on, and waits until Boar has them.
    private void inputs(Session session, int firstTick, int count) throws Exception {
        this.inputs(session, this.startGame.getPlayerPosition(), firstTick, count);
    }

    // As above, at this position of the eyes
    private void inputs(Session session, Vector3f eyes, int firstTick, int count) throws Exception {
        long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
        for (int tick = firstTick; tick < firstTick + count; tick++) {
            this.answerLatency();
            PlayerAuthInputPacket input = authInput();
            input.setPosition(eyes);
            input.setTick(tick);
            this.client.session.get().sendPacket(input);
            Thread.sleep(50);
        }
        awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= before + count);
    }

    // Stands on a stone floor, uses this item, which the server confirms, and walks east for 30 ticks with the client's move vector slowed by this much. Returns the violations of the walk.
    private List<String> walkWhileUsing(Session session, BoarPlayer player, ItemData item, float slowdown) throws Exception {
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        this.startUsing(session, player, 0, item);
        this.confirmUse(session, player);
        return this.walk(session, player, feet, slowdown, true);
    }

    // Stands on a stone floor, uses this 10-tick item with a movement_modifier of 0.5, which the server confirms once, and walks east for 30 ticks with a click on the last tick
    // of each use. The client's move vector is slowed to 0.25, except in this many ticks from each restart, where it cheats with no slowdown. Returns the violations of the walk.
    private List<String> walkRestartingUses(Session session, BoarPlayer player, ItemData item, int unslowedTicks) throws Exception {
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        this.startUsing(session, player, 0, item);
        this.confirmUse(session, player);
        return this.violationsWhile(player, () -> {
            float x = feet.getX() + 0.5F;
            Vec3 velocity = Vec3.ZERO.clone();
            int restarts = 0;
            int sinceRestart = 0;
            long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
            for (int tick = 6; tick < 36; tick++) {
                if (onLoop(session, () -> player.getItemInUse().isPastConsumeDuration())) {
                    long restart = onLoop(session, () -> player.tick);
                    this.client.session.get().sendPacket(this.clickAir(0, item));
                    awaitOnLoop(session, () -> player.getItemInUse().getTransactionStartTick() == restart);
                    restarts++;
                    sinceRestart = 0;
                }
                float slowdown = restarts > 0 && sinceRestart++ < unslowedTicks ? 1 : 0.25F;
                velocity = velocity.add(MathUtil.getInputVector(new Vec3(0, 0, 0.98F * slowdown), 0.1F, -90));
                x += velocity.x;
                velocity = velocity.multiply(0.546F, 1, 0.546F);
                this.answerLatency();
                PlayerAuthInputPacket input = authInput();
                input.setRotation(Vector3f.from(0, -90, -90));
                input.setPosition(Vector3f.from(x, feet.getY() + 1.62001F, feet.getZ() + 0.5F));
                input.getInputData().add(PlayerAuthInputData.UP);
                input.setMotion(Vector2f.from(0, slowdown));
                input.setRawMoveVector(Vector2f.from(0, 1));
                input.setAnalogMoveVector(Vector2f.from(0, 1));
                input.setDelta(Vector3f.from(velocity.x, -0.0784F, 0));
                input.setTick(tick);
                this.client.session.get().sendPacket(input);
                Thread.sleep(50);
                long sent = before + tick - 5;
                awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= sent);
            }
            assertTrue(restarts >= 2, "restarts " + restarts);
            return null;
        });
    }

    // A player in survival, with arrows in slot 1 or none, stands on a stone floor and clicks the air with this item. The server says it uses the item, and the player walks east
    // for 30 ticks with the client's move vector slowed by this much. The server sends flags without "using" before the click, after it, or neither. The client answers none of
    // the server's packets after the click. Returns the violations of the walk.
    private List<String> walkWithoutAnswers(ItemData item, boolean arrows, float slowdown, SetEntityDataPacket beforeClick, SetEntityDataPacket afterClick) throws Exception {
        this.server.items = itemsWith(ARROW, CHORUS_FRUIT);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        this.giveWithArrows(session, player, item, arrows);
        if (beforeClick != null) {
            this.sendUnanswered(beforeClick);
        }
        this.client.session.get().sendPacket(hold(0));
        awaitOnLoop(session, () -> player.compensatedInventory.heldItemSlot == 0);
        this.client.session.get().sendPacket(this.clickAir(0, item));
        awaitOnLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM));
        if (afterClick != null) {
            this.sendUnanswered(afterClick);
        }
        this.sendUnanswered(using());
        List<String> violations = this.walk(session, player, feet, slowdown, false);
        this.assertNothingFailed();
        return violations;
    }

    // The player walks east from these feet for 30 ticks with the client's move vector slowed by this much, answering the latency packets or not. Returns the violations.
    private List<String> walk(Session session, BoarPlayer player, Vector3i feet, float slowdown, boolean answers) throws Exception {
        return this.violationsWhile(player, () -> {
            float x = feet.getX() + 0.5F;
            Vec3 velocity = Vec3.ZERO.clone();
            long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
            for (int tick = 6; tick < 36; tick++) {
                velocity = velocity.add(MathUtil.getInputVector(new Vec3(0, 0, 0.98F * slowdown), 0.1F, -90));
                x += velocity.x;
                velocity = velocity.multiply(0.546F, 1, 0.546F);
                if (answers) {
                    this.answerLatency();
                }
                PlayerAuthInputPacket input = authInput();
                input.setRotation(Vector3f.from(0, -90, -90));
                input.setPosition(Vector3f.from(x, feet.getY() + 1.62001F, feet.getZ() + 0.5F));
                input.getInputData().add(PlayerAuthInputData.UP);
                input.setMotion(Vector2f.from(0, slowdown));
                input.setRawMoveVector(Vector2f.from(0, 1));
                input.setAnalogMoveVector(Vector2f.from(0, 1));
                input.setDelta(Vector3f.from(velocity.x, -0.0784F, 0));
                input.setTick(tick);
                this.client.session.get().sendPacket(input);
                Thread.sleep(50);
            }
            awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= before + 30);
            assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.USING_ITEM)));
            assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: prediction"));
            return null;
        });
    }

    // A player on a stone floor that faces east sprints for 4 inputs, then stops moving for 3 inputs with the sprint key still held, so Boar stops its sprint. Then it
    // moves forward again for 8 inputs at sprint speed without a new sprint start, which Prediction flags.
    @Test
    void flagsTheSprintSpeedOfAPlayerWhoseSprintBoarStopped() throws Exception {
        List<BedrockPacket> toClient = new ArrayList<>();
        List<Violation> violations = this.movesOnAfterBoarStopsTheSprint(true, toClient);
        assertFalse(violations.isEmpty(), toClient.toString());
        Field correction = Prediction.class.getDeclaredField("correction");
        correction.setAccessible(true);
        for (Violation violation : violations) {
            assertSame(correction.get(violation.player().getCheckHolder().get(Prediction.class)), violation.check(), violation.verbose());
        }
    }

    // As above, but the player moves forward again at walk speed without the sprint key, as a client whose sprint stopped. Boar flags nothing and corrects nothing.
    @Test
    void letsAPlayerWalkAfterBoarStopsItsSprint() throws Exception {
        List<BedrockPacket> toClient = new ArrayList<>();
        List<Violation> violations = this.movesOnAfterBoarStopsTheSprint(false, toClient);
        assertEquals(List.of(), violations);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        this.assertNothingFailed();
    }

    // Sprints east for 4 inputs, stops moving for 3 with the sprint key held, then moves forward for 8 at sprint speed with the key, or at walk speed without it, and
    // returns the violations. Boar stops the sprint at the first input without forward.
    private List<Violation> movesOnAfterBoarStopsTheSprint(boolean sprintSpeed, List<BedrockPacket> toClient) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        List<Boolean> stops = new ArrayList<>();
        List<Violation> violations = this.violationsOf(player, () -> {
            float x = feet.getX() + 0.5F;
            Vec3 velocity = Vec3.ZERO.clone();
            for (int tick = 6; tick < 21; tick++) {
                boolean still = tick >= 10 && tick < 13;
                if (!still) {
                    velocity = velocity.add(MathUtil.getInputVector(new Vec3(0, 0, 0.98F), tick < 10 || sprintSpeed ? 0.13F : 0.1F, -90));
                }
                x += velocity.x;
                velocity = velocity.multiply(0.546F, 1, 0.546F);
                PlayerAuthInputPacket input = heldSprint(Vector3f.from(x, feet.getY() + 1.62001F, feet.getZ() + 0.5F), Vector3f.from(velocity.x, -0.0784F, 0), tick);
                if (tick == 6) {
                    input.getInputData().add(PlayerAuthInputData.START_SPRINTING);
                }
                if (still) {
                    input.getInputData().remove(PlayerAuthInputData.UP);
                    input.setMotion(Vector2f.ZERO);
                    input.setRawMoveVector(Vector2f.ZERO);
                    input.setAnalogMoveVector(Vector2f.ZERO);
                }
                if (tick >= 13 && !sprintSpeed) {
                    input.getInputData().remove(PlayerAuthInputData.SPRINT_DOWN);
                    input.getInputData().remove(PlayerAuthInputData.SPRINTING);
                }
                PlayerAuthInputPacket sent = this.toServer(input, toClient);
                if (still) {
                    stops.add(sent.getInputData().contains(PlayerAuthInputData.STOP_SPRINTING));
                }
            }
            return null;
        });
        assertEquals(List.of(true, false, false), stops);
        return violations;
    }

    // A player on a stone floor that faces east sprints for 4 inputs. Then the server puts it in a boat, where it holds no move key for 4 inputs and sends no stop. The
    // client stops the sprint there (SprintTriggerSystem::doIntentTick 104c98224 has no riding check, and doActionTick 104c9a350 runs for a passenger), and so does Boar.
    // Then the server takes it out of the boat, and it stands for 4 inputs and walks forward for 5. Boar flags nothing and corrects nothing.
    @Test
    void letsAPlayerWalkAfterItsSprintStopsInABoat() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        List<BedrockPacket> toClient = new ArrayList<>();
        List<Boolean> stops = new ArrayList<>();
        List<Violation> violations = this.violationsOf(player, () -> {
            float x = feet.getX() + 0.5F;
            Vec3 velocity = Vec3.ZERO.clone();
            for (int tick = 6; tick < 10; tick++) {
                velocity = velocity.add(MathUtil.getInputVector(new Vec3(0, 0, 0.98F), 0.13F, -90));
                x += velocity.x;
                velocity = velocity.multiply(0.546F, 1, 0.546F);
                PlayerAuthInputPacket input = heldSprint(Vector3f.from(x, feet.getY() + 1.62001F, feet.getZ() + 0.5F), Vector3f.from(velocity.x, -0.0784F, 0), tick);
                if (tick == 6) {
                    input.getInputData().add(PlayerAuthInputData.START_SPRINTING);
                }
                this.toServer(input, toClient);
            }
            // The boat's box is 0.375 blocks below its position, so it rests on the floor.
            Vector3f boatAt = Vector3f.from(feet.getX() + 0.5F, feet.getY() + 0.375F, feet.getZ() + 0.5F);
            AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
            boat.setPosition(boatAt);
            this.server.send(boat);
            // Geyser's seat for a lone player in a boat
            this.sendSeatOffset(Vector3f.from(0, 0.88875F, 0));
            this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityLinkPacket.class);
            awaitOnLoop(session, () -> player.getVehicleData() != null);
            for (int tick = 10; tick < 14; tick++) {
                // The input of a client in a boat claims the boat's position.
                PlayerAuthInputPacket ride = authInput();
                ride.setRotation(Vector3f.from(0, -90, -90));
                ride.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
                ride.getInputData().add(PlayerAuthInputData.SPRINT_DOWN);
                ride.setPredictedVehicle(BOAT_UNIQUE_ID);
                ride.setVehicleRotation(Vector2f.ZERO);
                ride.setPosition(boatAt);
                ride.setTick(tick);
                stops.add(this.toServer(ride, toClient).getInputData().contains(PlayerAuthInputData.STOP_SPRINTING));
            }
            this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.REMOVE));
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityLinkPacket.class);
            // The rider's feet start in the floor under this seat, and the client's first move lifts them onto it.
            for (int tick = 14; tick < 16; tick++) {
                PlayerAuthInputPacket input = authInput();
                input.setRotation(Vector3f.from(0, -90, -90));
                input.setPosition(Vector3f.from(boatAt.getX(), feet.getY() + 1.62001F, boatAt.getZ()));
                input.setDelta(Vector3f.from(0, -0.0784F, 0));
                input.setTick(tick);
                this.toServer(input, toClient);
            }
            for (int tick = 16; tick < 23; tick++) {
                this.toServer(this.following(session, player, tick, tick < 18 ? 0 : 0.1F), toClient);
            }
            return null;
        });
        assertEquals(List.of(true, false, false, false), stops);
        assertEquals(List.of(), violations);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        this.assertNothingFailed();
    }

    // The violations of this player while this runs.
    private List<Violation> violationsOf(BoarPlayer player, Callable<?> run) throws Exception {
        List<Violation> violations = new CopyOnWriteArrayList<>();
        ViolationListener listener = violation -> {
            if (violation.player() == player) {
                violations.add(violation);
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

    // An input of a client that faces east and claims where Boar puts the player: Boar's position and velocity, and the push of forward at this speed, or of no key at
    // speed 0, with these flags.
    private PlayerAuthInputPacket following(Session session, BoarPlayer player, long tick, float speed, PlayerAuthInputData... data) throws Exception {
        Vec3 position = onLoop(session, () -> player.stateVector.position.clone());
        Vec3 velocity = onLoop(session, () -> player.stateVector.velocity.clone());
        boolean onGround = onLoop(session, () -> player.entityContext.hasComponent(OnGroundFlagComponent.TYPE));
        float eyes = onLoop(session, player::getPlayerYOffset);
        Vec3 moved = speed == 0 ? velocity : velocity.add(MathUtil.getInputVector(new Vec3(0, 0, 0.98F), speed, -90));
        float y = onGround && moved.y <= 0 ? position.y : position.y + moved.y;
        float friction = onGround ? 0.546F : 0.91F;
        PlayerAuthInputPacket input = authInput();
        input.setRotation(Vector3f.from(0, -90, -90));
        input.setPosition(Vector3f.from(position.x + moved.x, y + eyes, position.z + moved.z));
        input.setDelta(onGround ? Vector3f.from(moved.x * friction, -0.0784F, moved.z * friction) : Vector3f.from(moved.x * friction, (moved.y - 0.08F) * 0.98F, moved.z * friction));
        Vector2f move = speed == 0 ? Vector2f.ZERO : Vector2f.from(0, 1);
        input.setMotion(move);
        input.setRawMoveVector(move);
        input.setAnalogMoveVector(move);
        if (speed != 0) {
            input.getInputData().add(PlayerAuthInputData.UP);
        }
        input.getInputData().addAll(List.of(data));
        input.setTick(tick);
        return input;
    }

    // A frozen (NO_AI) player on a stone floor holds forward and the sprint key, and starts a sprint, which the server takes and sends back in its flags. The client keeps
    // that sprint while frozen (SprintTriggerSystem::doIntentTick has no immobile check), so the server gets no stop. Then the server clears NO_AI and the player
    // sprints east, which Boar neither flags nor corrects.
    @Test
    void keepsTheSprintOfAFrozenPlayerThatHoldsForward() throws Exception {
        this.sprintsEastAfterAFreeze(true);
    }

    // As above, but the server sends no flags back after the sprint start, and its flags that clear NO_AI leave the sprint out. The server's flags stop the sprint for one tick,
    // and the client turns it back on by itself.
    @Test
    void keepsTheSprintOfAFrozenPlayerWhenTheServerFlagsLeaveItOut() throws Exception {
        this.sprintsEastAfterAFreeze(false);
    }

    // A frozen player starts a sprint and holds forward for 3 more inputs, and the server sends its flags with the sprint after the start or not. Then the server clears NO_AI,
    // with its sprint or without, and the player sprints east for 20 inputs. Boar keeps the sprint, flags nothing and corrects nothing.
    private void sprintsEastAfterAFreeze(boolean serverSprints) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        List<BedrockPacket> toClient = new ArrayList<>();
        this.standsOnTheFloorTop(session, player, feet, 6, toClient);
        this.serverFlags(true, false);
        awaitOnLoop(session, player::isImmobile);
        List<Boolean> stops = new ArrayList<>();
        List<String> violations = this.violationsWhile(player, () -> {
            PlayerAuthInputPacket start = heldSprint(eyesOnTheFloorTop(feet), Vector3f.ZERO, 8);
            start.getInputData().add(PlayerAuthInputData.START_SPRINTING);
            stops.add(this.toServer(start, toClient).getInputData().contains(PlayerAuthInputData.STOP_SPRINTING));
            if (serverSprints) {
                this.serverFlags(true, true);
            }
            for (int tick = 9; tick < 12; tick++) {
                stops.add(this.toServer(heldSprint(eyesOnTheFloorTop(feet), Vector3f.ZERO, tick), toClient).getInputData().contains(PlayerAuthInputData.STOP_SPRINTING));
            }
            this.serverFlags(false, serverSprints && !stops.contains(true));

            float x = feet.getX() + 0.5F;
            Vec3 velocity = Vec3.ZERO.clone();
            for (int tick = 12; tick < 32; tick++) {
                velocity = velocity.add(MathUtil.getInputVector(new Vec3(0, 0, 0.98F), 0.13F, -90));
                x += velocity.x;
                velocity = velocity.multiply(0.546F, 1, 0.546F);
                this.toServer(heldSprint(Vector3f.from(x, feet.getY() + 1.62001F, feet.getZ() + 0.5F), Vector3f.from(velocity.x, -0.0784F, 0), tick), toClient);
            }
            return null;
        });
        assertEquals(List.of(false, false, false, false), stops);
        assertEquals(List.of(), violations);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.SPRINTING)));
        this.assertNothingFailed();
    }

    // A player walks east on a stone floor and the server freezes it (NO_AI) mid-walk. The client stops where it is on the first input after the flags, and stands there
    // while it still holds forward. Then the server frees it and it walks on from rest on the ground. Boar flags nothing and corrects nothing.
    @Test
    void standsStillWhenFrozenMidWalk() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        List<BedrockPacket> toClient = new ArrayList<>();
        this.standsOnTheFloorTop(session, player, feet, 6, toClient);
        List<String> violations = this.violationsWhile(player, () -> {
            for (int tick = 8; tick < 16; tick++) {
                this.toServer(this.following(session, player, tick, 0.1F), toClient);
            }
            this.serverFlags(true, false);
            awaitOnLoop(session, player::isImmobile);
            Vec3 stop = onLoop(session, () -> player.stateVector.position.clone());
            assertEquals(feet.getY(), stop.y, 1.0E-6F);
            float eyes = onLoop(session, player::getPlayerYOffset);
            for (int tick = 16; tick < 22; tick++) {
                this.toServer(heldForwardAt(Vector3f.from(stop.x, stop.y + eyes, stop.z), Vector3f.ZERO, tick), toClient);
                // SetPreviousPositionSystem still runs on a frozen input, so the previous position is where the player stands.
                assertEquals(onLoop(session, () -> player.stateVector.position.toString()), onLoop(session, () -> player.stateVector.prevPosition.toString()), "previous position " + tick);
            }
            this.serverFlags(false, false);
            awaitOnLoop(session, () -> !player.isImmobile());
            float x = stop.x;
            Vec3 velocity = Vec3.ZERO.clone();
            for (int tick = 22; tick < 32; tick++) {
                velocity = velocity.add(MathUtil.getInputVector(new Vec3(0, 0, 0.98F), 0.1F, -90));
                x += velocity.x;
                velocity = velocity.multiply(0.546F, 1, 0.546F);
                this.toServer(heldForwardAt(Vector3f.from(x, stop.y + eyes, stop.z), Vector3f.from(velocity.x, -0.0784F, 0), tick), toClient);
            }
            return null;
        });
        assertEquals(List.of(), violations);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        this.assertNothingFailed();
    }

    // As above, on a floor whose top is at Y 256. There the eyes the client sends round to a float step, so a landing Boar does not predict leaves Boar's feet 0.000015 inside the stone. The first move after the freeze asks for no Y and only lifts the box out of that step, which is no vertical collision: the player keeps the ground. Boar flags nothing and corrects nothing.
    @Test
    void keepsTheGroundAfterAFreezeOnAHighFloor() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<BedrockPacket> toClient = new ArrayList<>();
        Vector3i feet = this.restsOnAHighFloor(session, player, toClient);
        float eyes = feet.getY() + 1.62001F;
        List<String> violations = this.violationsWhile(player, () -> {
            float x = feet.getX() + 0.5F;
            Vec3 velocity = Vec3.ZERO.clone();
            for (int tick = 6; tick < 12; tick++) {
                velocity = velocity.add(MathUtil.getInputVector(new Vec3(0, 0, 0.98F), 0.1F, -90));
                x += velocity.x;
                velocity = velocity.multiply(0.546F, 1, 0.546F);
                this.toServer(heldForwardAt(Vector3f.from(x, eyes, feet.getZ() + 0.5F), Vector3f.from(velocity.x, -0.0784F, 0), tick), toClient);
            }
            float stop = this.hopsUnpredicted(session, player, Vector3f.from(x, eyes, feet.getZ() + 0.5F), 12, toClient);
            this.serverFlags(true, false);
            awaitOnLoop(session, player::isImmobile);
            for (int tick = 14; tick < 18; tick++) {
                this.toServer(heldForwardAt(Vector3f.from(stop, eyes, feet.getZ() + 0.5F), Vector3f.ZERO, tick), toClient);
            }
            this.serverFlags(false, false);
            awaitOnLoop(session, () -> !player.isImmobile());
            x = stop;
            velocity = Vec3.ZERO.clone();
            for (int tick = 18; tick < 28; tick++) {
                velocity = velocity.add(MathUtil.getInputVector(new Vec3(0, 0, 0.98F), 0.1F, -90));
                x += velocity.x;
                velocity = velocity.multiply(0.546F, 1, 0.546F);
                this.toServer(heldForwardAt(Vector3f.from(x, eyes, feet.getZ() + 0.5F), Vector3f.from(velocity.x, -0.0784F, 0), tick), toClient);
            }
            return null;
        });
        assertEquals(List.of(), violations);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        this.assertNothingFailed();
    }

    // The client sends the Y of its own position, which Boar keeps apart from the feet: the eyes at Y 3.9599068 are 2.3399067 at the feet, and the feet plus 1.62
    // are one float step off. Boar forwards the eyes of the teleport exactly, from the client's claim when it takes it and from its own position when it does not.
    @Test
    void forwardsTheClientsOwnYWhereTheFeetLoseAFloatStep() throws Exception {
        this.teleportsWhereTheFeetLoseAFloatStep(0);
    }

    @Test
    void forwardsTheTeleportsOwnYForAClaimItDoesNotTake() throws Exception {
        this.teleportsWhereTheFeetLoseAFloatStep(0.5F);
    }

    // A server teleport to eyes at Y 3.9599068, and the input that handles it, with its Y this far off.
    private void teleportsWhereTheFeetLoseAFloatStep(float claimOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3f eyes = Vector3f.from(this.startGame.getPlayerPosition().getX(), 3.9599068F, this.startGame.getPlayerPosition().getZ());
        assertNotEquals(eyes.getY(), (eyes.getY() - 1.62F) + 1.62F);
        MovePlayerPacket teleport = new MovePlayerPacket();
        teleport.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        teleport.setPosition(eyes);
        teleport.setRotation(Vector3f.from(0, -90, -90));
        teleport.setMode(MovePlayerPacket.Mode.TELEPORT);
        teleport.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
        this.server.send(teleport);
        this.server.send(new Flush());
        this.answerLatencyAfter(MovePlayerPacket.class);
        awaitOnLoop(session, () -> player.getTeleportUtil().getPendingTeleports() == 0);
        PlayerAuthInputPacket handle = authInput();
        handle.setRotation(Vector3f.from(0, -90, -90));
        handle.setPosition(eyes.add(0, claimOff, 0));
        handle.setDelta(Vector3f.ZERO);
        handle.getInputData().add(PlayerAuthInputData.HANDLE_TELEPORT);
        handle.setTick(6);
        assertEquals(eyes, this.toServer(handle, new ArrayList<>()).getPosition());
        this.assertNothingFailed();
    }

    // The player mounts a tamed, saddled horse that Boar cannot simulate (no minecraft:movement), so Boar holds the horse where it stands, and the client steers it a block
    // away. The vehicle correction puts the horse at the Y Boar holds it at, the floor, not 1.62 above it.
    @Test
    void correctsAHeldHorseAtItsOwnY() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        AddEntityPacket horse = this.addEntity(HORSE_RUNTIME_ID, HORSE_UNIQUE_ID, "minecraft:horse");
        horse.setPosition(Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F));
        for (EntityFlag flag : List.of(EntityFlag.TAMED, EntityFlag.SADDLED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP, EntityFlag.HAS_GRAVITY)) {
            horse.getMetadata().setFlag(flag, true);
        }
        this.server.send(horse);
        this.server.send(link(HORSE_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(session, () -> player.getVehicleData() != null);
        float floorY = feet.getY();
        List<BedrockPacket> toClient = new ArrayList<>();
        for (long tick = 6; tick < 20; tick++) {
            PlayerAuthInputPacket input = authInput();
            input.setRotation(Vector3f.from(0, -90, -90));
            input.setPosition(Vector3f.from(feet.getX() + 1.5F, floorY, feet.getZ() + 0.5F));
            input.setDelta(Vector3f.from(0, -0.0784F, 0));
            input.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
            input.setTick(tick);
            this.toServer(input, toClient);
            if (tick == 6) {
                // From its first input Boar holds the horse where it stands, with no move from where the rider stood.
                assertEquals(horse.getPosition(), onLoop(session, () -> player.judged().prevPosition().toVector3f()));
            }
        }
        List<Float> corrections = toClient.stream().filter(CorrectPlayerMovePredictionPacket.class::isInstance).map(packet -> ((CorrectPlayerMovePredictionPacket) packet).getPosition().getY()).toList();
        assertFalse(corrections.isEmpty());
        for (float y : corrections) {
            assertEquals(floorY, y, corrections.toString());
        }
    }

    // A static seat at eyes Y 3.9599068, where the feet lose a float step. Boar forwards the seat's Y exactly.
    @Test
    void forwardsAStaticSeatAtItsOwnY() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        Vector3f origin = Vector3f.from(feet.getX() + 0.5F, 3.9599068F, feet.getZ() + 0.5F);
        AddEntityPacket seat = this.addEntity(50, -50, TestBoar.STATIC_SEAT);
        seat.setPosition(origin);
        seat.getEntityLinks().add(new EntityLinkData(-50, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.RIDER, false, false));
        this.server.send(seat);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(session, () -> player.staticSeat != null);
        List<Float> sent = new ArrayList<>();
        for (long tick = 6; tick < 36; tick++) {
            PlayerAuthInputPacket input = authInput();
            input.setRotation(Vector3f.from(0, -90, -90));
            input.setPosition(origin);
            input.setTick(tick);
            sent.add(this.toServer(input, new ArrayList<>()).getPosition().getY());
        }
        assertEquals(origin.getY(), sent.getLast(), sent.toString());
        this.assertNothingFailed();
    }

    // The client holds the StartGame position as it came. While the player waits in an unloaded column Boar forwards its own position.
    @Test
    void forwardsTheStartGameYExactly() throws Exception {
        this.server.playerY = 3.9599068F;
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3f eyes = this.startGame.getPlayerPosition();
        assertEquals(3.9599068F, eyes.getY());
        String state = onLoop(session, () -> "unloaded=" + player.insideUnloadedChunk + " loading=" + player.inLoadingScreen + " nativeY=" + player.nativePosition().getY());
        List<Float> forwarded = new ArrayList<>();
        for (int tick = 1; tick <= 4; tick++) {
            PlayerAuthInputPacket input = authInput();
            input.setPosition(eyes);
            input.setTick(tick);
            forwarded.add(this.toServer(input, new ArrayList<>()).getPosition().getY());
        }
        assertEquals(List.of(eyes.getY(), eyes.getY(), eyes.getY(), eyes.getY()), forwarded, state);
    }

    // The player rides a boat as a passenger, then the server makes it the driver. The first input still has the player's own position, and Boar forwards the seat's Y exactly: at seat Y 0.08, seat - 0.375 + 0.375 is 0.07999998.
    @Test
    void forwardsTheDriverSwitchSeatExactly() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        SetEntityDataPacket seatOffset = new SetEntityDataPacket();
        seatOffset.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seatOffset.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, -0.17F, 0));
        this.server.send(seatOffset);
        Vector3f boatAt = Vector3f.from(feet.getX() + 0.5F, 0.25F, feet.getZ() + 0.5F);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(boatAt);
        boat.getMetadata().put(EntityDataTypes.CONTROLLING_RIDER_SEAT_INDEX, (byte) 1);
        this.server.send(boat);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null && player.seatOffset.getY() == -0.17F);
        assertFalse(onLoop(session, () -> player.getVehicleData().driver));
        float boatOffset = onLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID).getYOffset());
        float seatY = ((boatAt.getY() - boatOffset) + VehicleType.BOAT_OFFSET) + -0.17F;
        assertNotEquals(seatY, (seatY - VehicleType.BOAT_OFFSET) + VehicleType.BOAT_OFFSET);
        long tick = 6;
        for (; tick < 9; tick++) {
            PlayerAuthInputPacket ride = authInput();
            ride.setRotation(Vector3f.from(0, -90, -90));
            ride.setPosition(Vector3f.from(boatAt.getX(), seatY, boatAt.getZ()));
            ride.setTick(tick);
            this.toServer(ride, new ArrayList<>());
        }
        SetEntityDataPacket control = new SetEntityDataPacket();
        control.setRuntimeEntityId(BOAT_RUNTIME_ID);
        control.getMetadata().put(EntityDataTypes.CONTROLLING_RIDER_SEAT_INDEX, (byte) 0);
        this.server.send(control);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData().driver);
        PlayerAuthInputPacket ride = authInput();
        ride.setRotation(Vector3f.from(0, -90, -90));
        ride.setPosition(Vector3f.from(boatAt.getX(), seatY, boatAt.getZ()));
        ride.setTick(tick);
        float sent = this.toServer(ride, new ArrayList<>()).getPosition().getY();
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        assertTrue(trace.contains("boat: driver switch remote tick"), trace);
        assertEquals(seatY, sent, trace);
    }

    // a server teleport to eyes at Y 3.9599068, and the input that handles it claims X 0.1 off. With the alert threshold at 1 and a drift of 0.05,
    // Boar moves X toward the claim on that tick, which skips travel, and keeps forwarding the teleport's Y exactly.
    @Test
    void keepsTheTeleportsOwnYThroughADrift() throws Exception {
        float alert = Boar.getConfig().alertThreshold();
        float drift = Boar.getConfig().positionDriftAmount();
        try {
            Boar.getConfig().setAlertThreshold(1);
            Boar.getConfig().setPositionDriftAmount(0.05F);
            Session session = this.spawn();
            BoarPlayer player = this.inSurvival(session);
            Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 12);
            Vector3f eyes = Vector3f.from(feet.getX() + 0.5F, 3.9599068F, feet.getZ() + 0.5F);
            MovePlayerPacket teleport = new MovePlayerPacket();
            teleport.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
            teleport.setPosition(eyes);
            teleport.setRotation(Vector3f.from(0, -90, -90));
            teleport.setMode(MovePlayerPacket.Mode.TELEPORT);
            teleport.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
            this.server.send(teleport);
            this.server.send(new Flush());
            this.answerLatencyAfter(MovePlayerPacket.class);
            awaitOnLoop(session, () -> player.getTeleportUtil().getPendingTeleports() == 0);
            PlayerAuthInputPacket handle = authInput();
            handle.setRotation(Vector3f.from(0, -90, -90));
            handle.setPosition(eyes.add(0.1F, 0, 0));
            handle.setDelta(Vector3f.ZERO);
            handle.getInputData().add(PlayerAuthInputData.HANDLE_TELEPORT);
            handle.setTick(13);
            Vector3f sent = this.toServer(handle, new ArrayList<>()).getPosition();
            String state = onLoop(session, () -> "tick=" + player.tick + " pos=" + player.stateVector.position + " nativeY=" + player.nativeOriginY);
            assertTrue(sent.getX() > eyes.getX() + 0.04F && sent.getX() < eyes.getX() + 0.06F, sent + " " + state);
            assertEquals(eyes.getY(), sent.getY(), state);
        } finally {
            Boar.getConfig().setAlertThreshold(alert);
            Boar.getConfig().setPositionDriftAmount(drift);
        }
    }

    // the server removes a tamed, saddled horse without minecraft:movement and links the player to it before the client acks the removal, so the ride starts with no
    // vehicle. Then the horse comes back under the same IDs. Boar seats the rider on it at once, holds the horse where it stands, and forwards the horse at the floor, not
    // 1.62 above it.
    @Test
    void correctsALateHeldHorseAtItsOwnY() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        AddEntityPacket horse = this.addEntity(HORSE_RUNTIME_ID, HORSE_UNIQUE_ID, "minecraft:horse");
        horse.setPosition(Vector3f.from(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F));
        for (EntityFlag flag : List.of(EntityFlag.TAMED, EntityFlag.SADDLED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP, EntityFlag.HAS_GRAVITY)) {
            horse.getMetadata().setFlag(flag, true);
        }
        this.server.send(horse);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(HORSE_RUNTIME_ID) != null);
        RemoveEntityPacket remove = new RemoveEntityPacket();
        remove.setUniqueEntityId(HORSE_UNIQUE_ID);
        this.server.send(remove);
        this.server.send(link(HORSE_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null);
        assertNull(onLoop(session, () -> player.getVehicleData().mountedEntity));
        this.server.send(horse);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData().mountedEntity != null);
        float floorY = feet.getY();
        String state = onLoop(session, () -> "type=" + player.getVehicleData().type + " nativeY=" + player.judged().nativeOriginY() + " feet=" + player.judged().position().y);
        // The seat offset is zero, so the seat is the horse.
        assertEquals(this.seatedAt(new Vec3(horse.getPosition()), session, player), this.seating(session, player), state);
        List<Float> forwarded = new ArrayList<>();
        for (long tick = 6; tick < 20; tick++) {
            PlayerAuthInputPacket input = authInput();
            input.setRotation(Vector3f.from(0, -90, -90));
            input.setPosition(Vector3f.from(feet.getX() + 1.5F, floorY, feet.getZ() + 0.5F));
            input.setDelta(Vector3f.from(0, -0.0784F, 0));
            input.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
            input.setTick(tick);
            forwarded.add(this.toServer(input, new ArrayList<>()).getPosition().getY());
        }
        assertEquals(Collections.nCopies(forwarded.size(), (float) feet.getY()), forwarded, state);
    }

    // A server teleport puts the player on the floor at Y 256. The client builds its box from the position, so its feet are the same float step inside the stone as
    // Boar's (ActorSetPosSystemImpl::_tickActorUpdatePositionAndAABBSystem2). Its first walking move asks for no Y and lifts the box out of the stone, which is a vertical
    // collision, so it leaves the ground and walks its second input in the air. Boar flags nothing and corrects nothing.
    @Test
    void walksInTheAirAfterATeleportOntoAHighFloor() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<BedrockPacket> toClient = new ArrayList<>();
        Vector3i feet = this.restsOnAHighFloor(session, player, toClient);
        Vector3f target = Vector3f.from(feet.getX() + 0.5F, 257.62F, feet.getZ() + 2.5F);
        List<String> violations = this.violationsWhile(player, () -> {
            this.teleportsOnto(session, player, target, 6, toClient);
            this.walksOffTheStoneStep(target, 7, toClient);
            return null;
        });
        assertEquals(List.of(), violations);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        this.assertNothingFailed();
    }

    // As above, but the server freezes the player (NO_AI) right after the teleport. A frozen client does not move, so its box stays where the teleport put it. When the
    // server frees it, its first walking move lifts the box out of the stone as above, and it walks its second input in the air. Boar flags nothing and corrects nothing.
    @Test
    void walksInTheAirAfterAFreezeThatStartsRightAfterATeleport() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<BedrockPacket> toClient = new ArrayList<>();
        Vector3i feet = this.restsOnAHighFloor(session, player, toClient);
        Vector3f target = Vector3f.from(feet.getX() + 0.5F, 257.62F, feet.getZ() + 2.5F);
        List<String> violations = this.violationsWhile(player, () -> {
            this.teleportsOnto(session, player, target, 6, toClient);
            this.serverFlags(true, false);
            awaitOnLoop(session, player::isImmobile);
            for (int tick = 7; tick < 11; tick++) {
                this.toServer(heldForwardAt(target, Vector3f.ZERO, tick), toClient);
            }
            this.serverFlags(false, false);
            awaitOnLoop(session, () -> !player.isImmobile());
            this.walksOffTheStoneStep(target, 11, toClient);
            return null;
        });
        assertEquals(List.of(), violations);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        this.assertNothingFailed();
    }

    // As above, but the freeze starts with an input that Boar does not predict. The frozen client does not move there either, so its box still comes from the teleport, and its walk after the freeze leaves the ground. Boar flags nothing and corrects nothing.
    @Test
    void walksInTheAirAfterAFreezeThatStartsWithAnInputBoarDoesNotPredict() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<BedrockPacket> toClient = new ArrayList<>();
        Vector3i feet = this.restsOnAHighFloor(session, player, toClient);
        Vector3f target = Vector3f.from(feet.getX() + 0.5F, 257.62F, feet.getZ() + 2.5F);
        List<String> violations = this.violationsWhile(player, () -> {
            this.teleportsOnto(session, player, target, 6, toClient);
            this.serverFlags(true, false);
            awaitOnLoop(session, player::isImmobile);
            onLoop(session, () -> {
                player.lostStateInput = true;
                return null;
            });
            for (int tick = 7; tick < 14; tick++) {
                this.toServer(heldForwardAt(target, Vector3f.ZERO, tick), toClient);
            }
            assertTrue(onLoop(session, () -> player.boxFromPosition), "the frozen exempt inputs cleared boxFromPosition");
            this.serverFlags(false, false);
            awaitOnLoop(session, () -> !player.isImmobile());
            this.walksOffTheStoneStep(target, 14, toClient);
            return null;
        });
        assertEquals(List.of(), violations);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        this.assertNothingFailed();
    }

    // After the teleport above, the player walks off the stone step and on along the floor, so its box comes from its own moves. A landing Boar does not predict then leaves Boar's feet one float step inside the floor. The server then freezes it and frees it, and it walks on as in keepsTheGroundAfterAFreezeOnAHighFloor. Boar flags nothing and corrects nothing.
    @Test
    void keepsTheGroundAfterAFreezeThatFollowsAWalkAfterATeleport() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<BedrockPacket> toClient = new ArrayList<>();
        Vector3i feet = this.restsOnAHighFloor(session, player, toClient);
        Vector3f target = Vector3f.from(feet.getX() + 0.5F, 257.62F, feet.getZ() + 2.5F);
        List<String> violations = this.violationsWhile(player, () -> {
            this.teleportsOnto(session, player, target, 6, toClient);
            float x = this.walksOffTheStoneStep(target, 7, toClient);
            assertFalse(onLoop(session, () -> player.boxFromPosition), "the box still comes from the teleport");
            x = this.hopsUnpredicted(session, player, Vector3f.from(x, target.getY(), target.getZ()), 17, toClient);
            this.serverFlags(true, false);
            awaitOnLoop(session, player::isImmobile);
            for (int tick = 19; tick < 23; tick++) {
                this.toServer(heldForwardAt(Vector3f.from(x, target.getY(), target.getZ()), Vector3f.ZERO, tick), toClient);
            }
            this.serverFlags(false, false);
            awaitOnLoop(session, () -> !player.isImmobile());
            Vec3 velocity = Vec3.ZERO.clone();
            for (int tick = 23; tick < 33; tick++) {
                velocity = velocity.add(MathUtil.getInputVector(new Vec3(0, 0, 0.98F), 0.1F, -90));
                x += velocity.x;
                velocity = velocity.multiply(0.546F, 1, 0.546F);
                this.toServer(heldForwardAt(Vector3f.from(x, target.getY(), target.getZ()), Vector3f.from(velocity.x, -0.0784F, 0), tick), toClient);
            }
            return null;
        });
        assertEquals(List.of(), violations);
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        this.assertNothingFailed();
    }

    // A cheat on the floor at Y 256 sinks its claims 0.000046 into the stone while frozen: 1.5 float steps of its eyes' Y, below the acceptance threshold, so Boar takes them.
    // The first move after the freeze lifts the box out of more than one float step, which is a vertical collision, so the player is in the air on its next input. The
    // cheat walks on along the ground, and Boar flags it.
    @Test
    void flagsAFrozenPlayerThatSinksMoreThanOneFloatStep() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<BedrockPacket> toClient = new ArrayList<>();
        Vector3i feet = this.restsOnAHighFloor(session, player, toClient);
        List<String> violations = this.walksOnAfterAFreezeAt(session, player, feet, 257.61996F, 6, toClient);
        assertTrue(violations.stream().anyMatch(violation -> violation.contains(" o: ")), violations.toString());
        this.assertNothingFailed();
    }

    // A cheat of box height 2 stands on the floor at Y 256 under a stone roof at Y 258. While frozen it claims to hover 0.00003 over the floor, below the acceptance
    // threshold, so its box top is that far inside the roof. The first move after the freeze asks for no Y and the roof pushes the box down, which is a vertical
    // collision, so the player is in the air on its next input. The cheat walks on along the ground, and Boar flags it.
    @Test
    void flagsAFrozenPlayerThatARoofPushesDown() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<BedrockPacket> toClient = new ArrayList<>();
        Vector3i feet = this.restsOnAHighFloor(session, player, true, toClient);
        SetEntityDataPacket tall = new SetEntityDataPacket();
        tall.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        tall.getMetadata().put(EntityDataTypes.HEIGHT, 2.0F);
        this.server.send(tall);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityDataPacket.class);
        awaitOnLoop(session, () -> player.dimensions.height() == 2.0F);
        List<String> violations = this.walksOnAfterAFreezeAt(session, player, feet, 257.62003F, 6, toClient);
        assertTrue(violations.stream().anyMatch(violation -> violation.contains(" o: ")), violations.toString());
        this.assertNothingFailed();
    }

    // Freezes the player, sends 4 frozen inputs with these eyes from this tick, frees it, and walks east along the ground with these eyes for 8 inputs. Returns the
    // violations.
    private List<String> walksOnAfterAFreezeAt(Session session, BoarPlayer player, Vector3i feet, float eyes, long tick, List<BedrockPacket> toClient) throws Exception {
        return this.violationsWhile(player, () -> {
            long next = tick;
            this.serverFlags(true, false);
            awaitOnLoop(session, player::isImmobile);
            float x = feet.getX() + 0.5F;
            for (int i = 0; i < 4; i++) {
                this.toServer(heldForwardAt(Vector3f.from(x, eyes, feet.getZ() + 0.5F), Vector3f.ZERO, next++), toClient);
            }
            assertEquals(eyes - onLoop(session, player::getPlayerYOffset), onLoop(session, () -> player.stateVector.position.y), "Boar took the claims");
            this.serverFlags(false, false);
            awaitOnLoop(session, () -> !player.isImmobile());
            Vec3 velocity = Vec3.ZERO.clone();
            for (int i = 0; i < 8; i++) {
                velocity = velocity.add(MathUtil.getInputVector(new Vec3(0, 0, 0.98F), 0.1F, -90));
                x += velocity.x;
                velocity = velocity.multiply(0.546F, 1, 0.546F);
                this.toServer(heldForwardAt(Vector3f.from(x, eyes, feet.getZ() + 0.5F), Vector3f.from(velocity.x, -0.0784F, 0), next++), toClient);
            }
            return null;
        });
    }

    // The floor at Y 256 (floorBelow256) next to the start, and 5 inputs at rest on it with the eyes at the client's offset above the floor top. Returns the feet.
    private Vector3i restsOnAHighFloor(Session session, BoarPlayer player, List<BedrockPacket> toClient) throws Exception {
        return this.restsOnAHighFloor(session, player, false, toClient);
    }

    // As above, with a stone roof whose bottom is at Y 258 if roof is true.
    private Vector3i restsOnAHighFloor(Session session, BoarPlayer player, boolean roof, List<BedrockPacket> toClient) throws Exception {
        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        LevelChunkPacket chunk = new LevelChunkPacket();
        chunk.setChunkX(chunkX);
        chunk.setChunkZ(chunkZ);
        chunk.setDimension(0);
        chunk.setSubChunksLength(roof ? 2 : 1);
        ByteBuf data = floorBelow256(this.airRuntimeId, this.stoneRuntimeId);
        if (roof) {
            // Sub-chunk version 9, one layer, at sub-chunk Y 16, one bit per block: stone at Y 258, bits 2 and 18 of each word
            data.writeByte(9).writeByte(1).writeByte(16);
            data.writeByte(1 << 1 | 1);
            for (int word = 0; word < 4096 / 32; word++) {
                data.writeIntLE(1 << 2 | 1 << 18);
            }
            VarInts.writeInt(data, 2);
            VarInts.writeInt(data, this.airRuntimeId);
            VarInts.writeInt(data, this.stoneRuntimeId);
        }
        chunk.setData(data);
        this.server.send(chunk);
        this.server.send(new Flush());
        Vector3i feet = Vector3i.from((chunkX << 4) + 3, 256, (chunkZ << 4) + 5);
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (!onLoop(session, () -> !player.compensatedWorld.getBlockState(feet.sub(0, 1, 0), 0).isAir())) {
            assertTrue(System.nanoTime() < deadline, "no floor within 10 seconds");
            this.answerLatency();
            Thread.sleep(20);
        }
        for (int tick = 1; tick <= 5; tick++) {
            PlayerAuthInputPacket rest = authInput();
            rest.setRotation(Vector3f.from(0, -90, -90));
            rest.setPosition(Vector3f.from(feet.getX() + 0.5F, feet.getY() + 1.62001F, feet.getZ() + 0.5F));
            rest.setDelta(Vector3f.from(0, -0.0784F, 0));
            rest.setTick(tick);
            this.toServer(rest, toClient);
        }
        return feet;
    }

    // A server teleport to these eyes, on the ground, and the input that handles it at this tick. The feet of eyes 257.62 are 255.99998, one float step inside the stone.
    private void teleportsOnto(Session session, BoarPlayer player, Vector3f eyes, long tick, List<BedrockPacket> toClient) throws Exception {
        MovePlayerPacket teleport = new MovePlayerPacket();
        teleport.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        teleport.setPosition(eyes);
        teleport.setRotation(Vector3f.from(0, -90, -90));
        teleport.setMode(MovePlayerPacket.Mode.TELEPORT);
        teleport.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
        teleport.setOnGround(true);
        this.server.send(teleport);
        this.server.send(new Flush());
        this.answerLatencyAfter(MovePlayerPacket.class);
        awaitOnLoop(session, () -> player.getTeleportUtil().getPendingTeleports() == 0);
        PlayerAuthInputPacket handle = authInput();
        handle.setRotation(Vector3f.from(0, -90, -90));
        handle.setPosition(eyes);
        handle.setDelta(Vector3f.ZERO);
        handle.getInputData().add(PlayerAuthInputData.HANDLE_TELEPORT);
        handle.setTick(tick);
        this.toServer(handle, toClient);
        assertTrue(onLoop(session, () -> player.stateVector.position.y) < 256, "Boar's feet are not inside the stone");
    }

    // The client walks east from rest at these eyes, from this tick, with its box one float step inside the stone. The first move asks for no Y, so the lift out of the
    // stone is a vertical collision and the client leaves the ground: ground speed 0.1 and ground friction for that move, then the second input in the air with air
    // speed 0.02, which falls back onto the floor. Then 8 more inputs on the ground. Returns the last X.
    private float walksOffTheStoneStep(Vector3f eyes, long tick, List<BedrockPacket> toClient) throws Exception {
        float x = eyes.getX();
        Vec3 velocity = MathUtil.getInputVector(new Vec3(0, 0, 0.98F), 0.1F, -90);
        x += velocity.x;
        velocity = velocity.multiply(0.546F, 1, 0.546F);
        this.toServer(heldForwardAt(Vector3f.from(x, eyes.getY(), eyes.getZ()), Vector3f.from(velocity.x, -0.0784F, 0), tick++), toClient);
        velocity = velocity.add(MathUtil.getInputVector(new Vec3(0, 0, 0.98F), 0.02F, -90));
        x += velocity.x;
        velocity = velocity.multiply(0.91F, 1, 0.91F);
        this.toServer(heldForwardAt(Vector3f.from(x, eyes.getY(), eyes.getZ()), Vector3f.from(velocity.x, -0.0784F, 0), tick++), toClient);
        for (int i = 0; i < 8; i++) {
            velocity = velocity.add(MathUtil.getInputVector(new Vec3(0, 0, 0.98F), 0.1F, -90));
            x += velocity.x;
            velocity = velocity.multiply(0.546F, 1, 0.546F);
            this.toServer(heldForwardAt(Vector3f.from(x, eyes.getY(), eyes.getZ()), Vector3f.from(velocity.x, -0.0784F, 0), tick++), toClient);
        }
        return x;
    }

    // Goes on with a walk east along the floor at Y 256, from these eyes, with a hop of 0.1 in two inputs that Boar does not predict, as after a dimension change. Boar takes the feet of the landing from the eyes, one float step inside the floor. Returns the X the hop ends at.
    private float hopsUnpredicted(Session session, BoarPlayer player, Vector3f eyes, long tick, List<BedrockPacket> toClient) throws Exception {
        assertEquals(256, onLoop(session, () -> player.stateVector.position.y));
        float x = eyes.getX();
        for (float y : new float[]{0.1F, 0}) {
            onLoop(session, () -> {
                player.lostStateInput = true;
                return null;
            });
            x += 0.2158F;
            this.toServer(heldForwardAt(Vector3f.from(x, eyes.getY() + y, eyes.getZ()), Vector3f.from(0.1178F, -0.0784F, 0), tick++), toClient);
        }
        assertTrue(onLoop(session, () -> player.stateVector.position.y) < 256, "Boar's feet are not inside the floor");
        return x;
    }

    // A stone floor at Y 255, the top block of the sub-chunk at Y 240, with air above it.
    private static ByteBuf floorBelow256(int air, int stone) {
        ByteBuf data = Unpooled.buffer();
        // Sub-chunk version 9, one layer, at sub-chunk Y 15
        data.writeByte(9).writeByte(1).writeByte(15);
        // One bit per block, with runtime IDs in the palette
        data.writeByte(1 << 1 | 1);
        // Blocks are indexed x << 8 | z << 4 | y, so in each 32-block word the blocks at Y 15 are bits 15 and 31.
        for (int word = 0; word < 4096 / 32; word++) {
            data.writeIntLE(1 << 15 | 1 << 31);
        }
        VarInts.writeInt(data, 2);
        VarInts.writeInt(data, air);
        VarInts.writeInt(data, stone);
        return data;
    }

    // As above, but a cheat walks on while frozen. Boar flags it and corrects it.
    @Test
    void flagsAFrozenPlayerThatWalks() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        List<BedrockPacket> toClient = new ArrayList<>();
        this.standsOnTheFloorTop(session, player, feet, 6, toClient);
        List<String> violations = this.violationsWhile(player, () -> {
            for (int tick = 8; tick < 16; tick++) {
                this.toServer(this.following(session, player, tick, 0.1F), toClient);
            }
            this.serverFlags(true, false);
            awaitOnLoop(session, player::isImmobile);
            for (int tick = 16; tick < 22; tick++) {
                this.toServer(this.following(session, player, tick, 0.1F), toClient);
            }
            return null;
        });
        assertTrue(violations.stream().anyMatch(violation -> violation.contains(" o: ")), violations.toString());
        assertTrue(toClient.stream().anyMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        this.assertNothingFailed();
    }

    // Two inputs at rest with the eyes at the client's offset above the floor top, from this tick. standOnAFloor puts the eyes 1.62 above it, which leaves Boar 0.00001
    // inside the stone. After these Boar stands on the floor top.
    private void standsOnTheFloorTop(Session session, BoarPlayer player, Vector3i feet, long tick, List<BedrockPacket> toClient) throws Exception {
        for (int i = 0; i < 2; i++) {
            PlayerAuthInputPacket input = authInput();
            input.setPosition(eyesOnTheFloorTop(feet));
            input.setDelta(Vector3f.from(0, -0.0784F, 0));
            input.setTick(tick + i);
            this.toServer(input, toClient);
        }
        assertEquals(feet.getY(), onLoop(session, () -> player.stateVector.position.y), 1.0E-6F);
    }

    private static Vector3f eyesOnTheFloorTop(Vector3i feet) {
        return Vector3f.from(feet.getX() + 0.5F, feet.getY() + 1.62001F, feet.getZ() + 0.5F);
    }

    // An input of a client that faces east and holds forward, at these eyes with this delta.
    private static PlayerAuthInputPacket heldForwardAt(Vector3f eyes, Vector3f delta, long tick) {
        PlayerAuthInputPacket input = authInput();
        input.setRotation(Vector3f.from(0, -90, -90));
        input.setPosition(eyes);
        input.setDelta(delta);
        input.getInputData().add(PlayerAuthInputData.UP);
        input.setMotion(Vector2f.from(0, 1));
        input.setRawMoveVector(Vector2f.from(0, 1));
        input.setAnalogMoveVector(Vector2f.from(0, 1));
        input.setTick(tick);
        return input;
    }

    // An input of a sprinting client that faces east and holds forward and the sprint key, at these eyes with this delta.
    private static PlayerAuthInputPacket heldSprint(Vector3f eyes, Vector3f delta, long tick) {
        PlayerAuthInputPacket input = authInput();
        input.setRotation(Vector3f.from(0, -90, -90));
        input.setPosition(eyes);
        input.setDelta(delta);
        input.getInputData().add(PlayerAuthInputData.UP);
        input.getInputData().add(PlayerAuthInputData.SPRINT_DOWN);
        input.getInputData().add(PlayerAuthInputData.SPRINTING);
        input.setMotion(Vector2f.from(0, 1));
        input.setRawMoveVector(Vector2f.from(0, 1));
        input.setAnalogMoveVector(Vector2f.from(0, 1));
        input.setTick(tick);
        return input;
    }

    // Answers the latency packets the client has, keeping what the client got in toClient, sends this input a tick later and returns it as the server gets it.
    private PlayerAuthInputPacket toServer(PlayerAuthInputPacket input, List<BedrockPacket> toClient) throws Exception {
        for (BedrockPacket packet; (packet = this.client.received.poll()) != null; ) {
            toClient.add(packet);
            if (packet instanceof NetworkStackLatencyPacket latency && latency.isFromServer()) {
                this.answer(latency);
            }
        }
        Thread.sleep(50);
        this.client.session.get().sendPacket(input);
        BedrockPacket packet;
        do {
            packet = this.server.await();
        } while (!(packet instanceof PlayerAuthInputPacket sent && sent.getTick() == input.getTick()));
        return (PlayerAuthInputPacket) packet;
    }

    // The server sends the player's flags with NO_AI and the sprint set or not, and the client answers.
    private void serverFlags(boolean immobile, boolean sprinting) throws Exception {
        SetEntityDataPacket flags = new SetEntityDataPacket();
        flags.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        flags.getMetadata().setFlag(EntityFlag.HAS_GRAVITY, true);
        flags.getMetadata().setFlag(EntityFlag.NO_AI, immobile);
        flags.getMetadata().setFlag(EntityFlag.SPRINTING, sprinting);
        this.server.send(flags);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityDataPacket.class);
    }

    // The server opens a trade, whose two ingredients the client keeps in slots 4 and 5 of its UI container, and the client answers. Then the server sets slots 0 to 7 of the trade to stone, and the client answers.
    @Test
    void setsOnlyTheSlotsATradeContainerHolds() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.readItemsOnTheClient();
        UpdateTradePacket trade = new UpdateTradePacket();
        trade.setContainerId(2);
        trade.setContainerType(ContainerType.TRADE);
        trade.setTraderUniqueEntityId(-30);
        trade.setPlayerUniqueEntityId(FakeSpectrumServer.UNIQUE_ID);
        trade.setDisplayName("");
        trade.setOffers(NbtMap.EMPTY);
        this.server.send(trade);
        this.server.send(new Flush());
        this.answerLatencyAfter(UpdateTradePacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.openContainer != null);

        for (int slot = 0; slot < 8; slot++) {
            InventorySlotPacket stone = new InventorySlotPacket();
            stone.setContainerId(2);
            stone.setSlot(slot);
            stone.setItem(stones(64, slot + 1));
            stone.setStorageItem(ItemData.AIR);
            this.server.send(stone);
        }
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.playerUIContainer.get(5).isEmpty());
        assertEquals(List.of(0, 1, 2, 0), onLoop(session, () -> IntStream.range(3, 7).mapToObj(slot -> player.compensatedInventory.playerUIContainer.get(slot).getData().getNetId()).toList()));
        assertNull(onLoop(session, () -> player.compensatedInventory.openContainer.getContents()));
        this.assertNothingFailed();
    }

    // The server opens a trade and sets its first ingredient, slot 0 of the trade, to 10 stone and slot 5 of the UI container, the second ingredient, to 3 stone, and the client answers.
    // With mitigations off, the client takes the 10 stone into inventory slot 2 and the 3 stone into slot 3. Then the server rejects both requests and sends the trade's contents twice, and the client answers:
    // first its three items, 1 and 2 stone and the result, and then only two items, 5 and 6 stone, which the client does not take.
    @Test
    void keepsTheIngredientsOfATradeInTheUIContainer() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        UpdateTradePacket trade = new UpdateTradePacket();
        trade.setContainerId(2);
        trade.setContainerType(ContainerType.TRADE);
        trade.setTraderUniqueEntityId(-30);
        trade.setPlayerUniqueEntityId(FakeSpectrumServer.UNIQUE_ID);
        trade.setDisplayName("");
        trade.setOffers(NbtMap.EMPTY);
        this.server.send(trade);
        this.server.send(slot(2, 0, stones(10, 300), ItemData.AIR));
        this.server.send(slot(ContainerId.UI, 5, stones(3, 301), ItemData.AIR));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.playerUIContainer.get(5).isEmpty());

        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(request(-11, new TakeAction(10, tradeSlot(4, 300), slotData(2, 0))));
            this.client.session.get().sendPacket(request(-13, new TakeAction(3, new ItemStackRequestSlotData(ContainerSlotType.TRADE2_INGREDIENT_2, 5, 301,
                    new FullContainerName(ContainerSlotType.TRADE2_INGREDIENT_2, null)), slotData(3, 0))));
            this.client.session.get().sendPacket(hold(0));
            while (!(this.server.await() instanceof MobEquipmentPacket)) {
                // The requests.
            }
            return null;
        });
        assertEquals(List.of(), violations);
        assertEquals(List.of(10, 3), onLoop(session, () -> List.of(player.compensatedInventory.inventoryContainer.get(2).count(), player.compensatedInventory.inventoryContainer.get(3).count())));

        ItemStackResponsePacket rejected = new ItemStackResponsePacket();
        rejected.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.ERROR, -11, List.of()));
        rejected.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.ERROR, -13, List.of()));
        InventoryContentPacket content = new InventoryContentPacket();
        content.setContainerId(2);
        content.setContents(List.of(stones(1, 400), stones(2, 401), stones(1, 402)));
        InventoryContentPacket partial = new InventoryContentPacket();
        partial.setContainerId(2);
        partial.setContents(List.of(stones(5, 500), stones(6, 501)));
        this.server.send(rejected);
        this.server.send(content);
        this.server.send(partial);
        this.server.send(new Flush());
        this.answerLatencyAfter(InventoryContentPacket.class);
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The answers.
        }
        assertEquals(List.of(400, 401), onLoop(session, () -> IntStream.range(4, 6).mapToObj(slot -> player.compensatedInventory.playerUIContainer.get(slot).getData().getNetId()).toList()));
        this.assertNothingFailed();
    }

    // The player has stone in slot 0. The server opens a structure block editor, a container with no slots, and sends contents for it, and the client answers.
    @Test
    void ignoresTheContentsOfAContainerWithNoSlots() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));
        ContainerOpenPacket open = new ContainerOpenPacket();
        open.setId((byte) 5);
        open.setType(ContainerType.STRUCTURE_EDITOR);
        open.setBlockPosition(this.startGame.getPlayerPosition().toInt());
        open.setUniqueEntityId(-1);
        this.server.send(open);
        InventoryContentPacket content = new InventoryContentPacket();
        content.setContainerId(5);
        content.setContents(List.of(stones(1, 2), stones(1, 3)));
        this.server.send(content);
        this.server.send(new Flush());
        this.answerLatencyAfter(InventoryContentPacket.class);
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The answers.
        }

        assertEquals(List.of("STRUCTURE_EDITOR", "null", "64 1"), onLoop(session, () -> List.of(player.compensatedInventory.openContainer.getType().name(),
                String.valueOf(player.compensatedInventory.openContainer.getContents()),
                player.compensatedInventory.inventoryContainer.get(0).count() + " " + player.compensatedInventory.inventoryContainer.get(0).getData().getNetId())));
        this.assertNothingFailed();
    }

    // The server gives the player a bundle in slot 1 and then sets slots -1, 63 and 64 of the bundle to stone, and the client answers. A bundle holds 64 items.
    @Test
    void setsOnlyTheSlotsABundleHolds() throws Exception {
        this.server.items = withBundle();
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        this.server.send(slot(ContainerId.INVENTORY, 1, bundle(), ItemData.AIR));
        for (int slot : new int[]{-1, 63, 64}) {
            this.server.send(slot(BUNDLE_CONTAINER, slot, stones(1, 200 + slot), bundle()));
        }
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.getBundles().get(BUNDLE_ID) != null
                && !player.compensatedInventory.getBundles().get(BUNDLE_ID).getContents()[63].isEmpty());

        assertEquals(List.of(263), onLoop(session, () -> bundleNetIds(player)));
        this.assertNothingFailed();
    }

    // The player has a bundle with stone in its slots 0 and 63, and a trade is open, whose slots are 4 and 5, with 10 stone in slot 4. The client asks for four moves Boar refuses:
    // from bundle slot 63 to trade slot 0, below the trade's slots; from trade slot 0 to bundle slot 5; from trade slot 4 to bundle slot 64, past the bundle; and from bundle slot 64.
    // Then it moves the stone of bundle slot 63 to inventory slot 2.
    @Test
    void refusesABundleClickOutsideTheBundleOrTheContainer() throws Exception {
        this.server.items = withBundle();
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        this.server.send(slot(ContainerId.INVENTORY, 1, bundle(), ItemData.AIR));
        this.server.send(slot(BUNDLE_CONTAINER, 0, stones(1, 200), bundle()));
        this.server.send(slot(BUNDLE_CONTAINER, 63, stones(1, 263), bundle()));
        UpdateTradePacket trade = new UpdateTradePacket();
        trade.setContainerId(2);
        trade.setContainerType(ContainerType.TRADE);
        trade.setTraderUniqueEntityId(-30);
        trade.setPlayerUniqueEntityId(FakeSpectrumServer.UNIQUE_ID);
        trade.setDisplayName("");
        trade.setOffers(NbtMap.EMPTY);
        this.server.send(trade);
        this.server.send(slot(2, 0, stones(10, 300), ItemData.AIR));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.openContainer != null && !player.compensatedInventory.playerUIContainer.get(4).isEmpty());
        String before = onLoop(session, () -> inventoryState(player));

        this.client.session.get().sendPacket(request(-11, new TakeAction(1, bundleSlot(63, 263), tradeSlot(0, 0))));
        this.client.session.get().sendPacket(request(-13, new PlaceAction(1, tradeSlot(0, 0), bundleSlot(5, 0))));
        this.client.session.get().sendPacket(request(-15, new PlaceAction(1, tradeSlot(4, 300), bundleSlot(64, 0))));
        this.client.session.get().sendPacket(request(-17, new TakeAction(1, bundleSlot(64, 0), slotData(2, 0))));
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The requests.
        }
        assertEquals(before, onLoop(session, () -> inventoryState(player)));

        this.client.session.get().sendPacket(request(-19, new TakeAction(1, bundleSlot(63, 263), slotData(2, 0))));
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The request.
        }
        assertEquals(List.of(200), onLoop(session, () -> bundleNetIds(player)));
        assertEquals(263, onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(2).getData().getNetId()));
        this.assertNothingFailed();
    }

    // The player has its inventory open, a bundle in slot 1 and 64 stone in slot 2. The client puts 1 stone into bundle slot 0 with mitigations on, and 1 more with mitigations off.
    @Test
    void countsTheItemsAPlaceMovesIntoABundle() throws Exception {
        this.server.items = withBundle();
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        this.openTheInventoryWithABundle(session, player);
        this.server.send(slot(ContainerId.INVENTORY, 2, stones(64, 300), ItemData.AIR));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.inventoryContainer.get(2).isEmpty());

        this.client.session.get().sendPacket(request(-11, new PlaceAction(1, slotData(2, 300), bundleSlot(0, 0))));
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The request.
        }
        assertEquals(List.of(1, 1, 63), onLoop(session, () -> bundleCounts(player)));

        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(request(-13, new PlaceAction(1, slotData(2, 300), bundleSlot(0, -11))));
            this.client.session.get().sendPacket(hold(0));
            while (!(this.server.await() instanceof MobEquipmentPacket)) {
                // The request.
            }
            return null;
        });
        assertEquals(List.of(), violations);
        assertEquals(List.of(2, 2, 62), onLoop(session, () -> bundleCounts(player)));
        this.assertNothingFailed();
    }

    // The player has its inventory open and a bundle in slot 1. The server sets bundle slots 0 and 1 to 5 and 3 stone, and then slot 1 to air, and the client answers each.
    // Then the client takes the 5 stone of bundle slot 0 into inventory slot 2, with mitigations off.
    @Test
    void countsTheItemsTheServerPutsInABundle() throws Exception {
        this.server.items = withBundle();
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        this.openTheInventoryWithABundle(session, player);
        this.server.send(slot(BUNDLE_CONTAINER, 0, stones(5, 200), bundle()));
        this.server.send(slot(BUNDLE_CONTAINER, 1, stones(3, 201), bundle()));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.getBundles().get(BUNDLE_ID).getContents()[1].isEmpty());
        assertEquals(8, onLoop(session, () -> bundleCounts(player).getFirst()));

        this.server.send(slot(BUNDLE_CONTAINER, 1, ItemData.AIR, bundle()));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.getBundles().get(BUNDLE_ID).getContents()[1].isEmpty());
        assertEquals(5, onLoop(session, () -> bundleCounts(player).getFirst()));

        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(request(-11, new TakeAction(5, bundleSlot(0, 200), slotData(2, 0))));
            this.client.session.get().sendPacket(hold(0));
            while (!(this.server.await() instanceof MobEquipmentPacket)) {
                // The request.
            }
            return null;
        });
        assertEquals(List.of(), violations);
        assertEquals(List.of(0, 0, 5), onLoop(session, () -> bundleCounts(player)));
        this.assertNothingFailed();
    }

    // The server sends the 5 stone of a bundle before the bundle itself, which goes to inventory slot 1: as all the bundle's slots, as Geyser does, or as one slot. The client takes the 5 stone into inventory slot 2, with mitigations off.
    @ParameterizedTest(name = "only the first slot: {0}")
    @ValueSource(booleans = {false, true})
    void takesTheContentsOfABundleBeforeTheBundle(boolean slot) throws Exception {
        this.server.items = withBundle();
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        InventoryContentPacket contents = new InventoryContentPacket();
        contents.setContainerId(BUNDLE_CONTAINER);
        contents.setContents(List.of(stones(5, 200), ItemData.AIR));
        contents.setContainerNameData(new FullContainerName(ContainerSlotType.DYNAMIC_CONTAINER, BUNDLE_ID));
        contents.setStorageItem(bundle());
        this.server.send(slot ? slot(BUNDLE_CONTAINER, 0, stones(5, 200), bundle()) : contents);
        this.openTheInventoryWithABundle(session, player);
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });

        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(request(-11, new TakeAction(5, bundleSlot(0, 200), slotData(2, 0))));
            this.client.session.get().sendPacket(hold(0));
            while (!(this.server.await() instanceof MobEquipmentPacket)) {
                // The request.
            }
            return null;
        });
        assertEquals(List.of(), violations);
        assertEquals(List.of(0, 0, 5), onLoop(session, () -> bundleCounts(player)));
        this.assertNothingFailed();
    }

    // The server sends the contents of a bundle, but names stone with the bundle's ID as the bundle. Boar holds no bundle for it.
    @Test
    void takesNoStoneForABundle() throws Exception {
        this.server.items = withBundle();
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        this.server.send(slot(BUNDLE_CONTAINER, 0, stones(5, 200), stones(1, 201).toBuilder().tag(NbtMap.builder().putInt("bundle_id", BUNDLE_ID).build()).build()));
        this.server.send(slot(ContainerId.INVENTORY, 2, stones(3, 300), ItemData.AIR));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.inventoryContainer.get(2).isEmpty());
        assertEquals(Map.of(), onLoop(session, () -> Map.copyOf(player.compensatedInventory.getBundles())));
        this.assertNothingFailed();
    }

    // The player crafts a bundle by the multi recipe with network ID 3, and claims an ID the server never named for it. Boar holds only the server's bundle.
    @Test
    void holdsNoBundleOfAClaimedCraft() throws Exception {
        this.server.items = withBundle();
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        this.sendCraftingData(this.craftingData(true, List.of(MultiRecipeData.of(new UUID(0, 3), 3))));
        this.openWith(session, player, ContainerType.INVENTORY, Map.of(28, bundle()));

        ItemData claimed = bundle().toBuilder().usingNetId(false).netId(0).tag(NbtMap.builder().putInt("bundle_id", 99).build()).build();
        assertEquals(List.of(), this.violationsOf(player, request(-21, new CraftRecipeAction(3, 1), new CraftResultsDeprecatedAction(new ItemData[]{claimed}, 1),
                new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 28)), new PlaceAction(1, CREATED_OUTPUT, slotData(2, 0)))));
        assertEquals(Set.of(BUNDLE_ID), onLoop(session, () -> Set.copyOf(player.compensatedInventory.getBundles().keySet())));
        this.assertNothingFailed();
    }

    // The player has its inventory open, a bundle in slot 1 and 64 stone in slot 2. The client puts 1 stone into bundle slot 0, and the server rejects the request, which the client answers.
    @Test
    void takesBackTheItemsARejectedRequestPutInABundle() throws Exception {
        this.server.items = withBundle();
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        this.openTheInventoryWithABundle(session, player);
        this.server.send(slot(ContainerId.INVENTORY, 2, stones(64, 300), ItemData.AIR));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.inventoryContainer.get(2).isEmpty());

        this.client.session.get().sendPacket(request(-11, new PlaceAction(1, slotData(2, 300), bundleSlot(0, 0))));
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The request.
        }
        assertEquals(List.of(1, 1, 63), onLoop(session, () -> bundleCounts(player)));

        ItemStackResponsePacket rejected = new ItemStackResponsePacket();
        rejected.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.ERROR, -11, List.of()));
        this.server.send(rejected);
        this.server.send(new Flush());
        this.answerLatencyAfter(ItemStackResponsePacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());
        assertEquals(List.of(0, 0, 64), onLoop(session, () -> bundleCounts(player)));
        this.assertNothingFailed();
    }

    // The player has its inventory open, 64 stone in slot 0 and a bundle in slot 1 with 5 stone in its slot 0. The client takes the 5 stone into inventory slot 2,
    // and the server accepts the request, naming the bundle by its dynamic container ID and slot 2 with stack network ID 12, and the client answers.
    @Test
    void takesTheResponseForABundleSlotToTheBundle() throws Exception {
        this.server.items = withBundle();
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));
        this.openTheInventoryWithABundle(session, player);
        this.server.send(slot(BUNDLE_CONTAINER, 0, stones(5, 200), bundle()));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.getBundles().get(BUNDLE_ID).getContents()[0].isEmpty());

        this.client.session.get().sendPacket(request(-11, new TakeAction(5, bundleSlot(0, 200), slotData(2, 0))));
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The request.
        }
        ItemStackResponsePacket response = new ItemStackResponsePacket();
        response.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.OK, -11, List.of(
                new ItemStackResponseContainer(ContainerSlotType.DYNAMIC_CONTAINER, List.of(new ItemStackResponseSlot(0, 0, 0, 0, "", 0, "")),
                        new FullContainerName(ContainerSlotType.DYNAMIC_CONTAINER, BUNDLE_ID)),
                new ItemStackResponseContainer(ContainerSlotType.HOTBAR_AND_INVENTORY, List.of(new ItemStackResponseSlot(2, 2, 5, 12, "", 0, "")),
                        new FullContainerName(ContainerSlotType.HOTBAR_AND_INVENTORY, null)))));
        this.server.send(response);
        this.server.send(new Flush());
        this.answerLatencyAfter(ItemStackResponsePacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());

        assertEquals(List.of(0, 0, 5), onLoop(session, () -> bundleCounts(player)));
        assertEquals(List.of(64, 12), onLoop(session, () -> List.of(player.compensatedInventory.inventoryContainer.get(0).count(), player.compensatedInventory.inventoryContainer.get(2).getData().getNetId())));
        this.assertNothingFailed();
    }

    // The player has its inventory open, a bundle in slot 1 with 5 stone in its slot 0, and 3 stone in slot 2. The client takes the 5 stone into slot 2.
    @Test
    void addsTheItemsOfABundleTakeToTheDestination() throws Exception {
        this.server.items = withBundle();
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        this.openTheInventoryWithABundle(session, player);
        this.server.send(slot(BUNDLE_CONTAINER, 0, stones(5, 200), bundle()));
        this.server.send(slot(ContainerId.INVENTORY, 2, stones(3, 300), ItemData.AIR));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.inventoryContainer.get(2).isEmpty() && !player.compensatedInventory.getBundles().get(BUNDLE_ID).getContents()[0].isEmpty());

        this.client.session.get().sendPacket(request(-11, new TakeAction(5, bundleSlot(0, 200), slotData(2, 300))));
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The request.
        }
        assertEquals(List.of(0, 0, 8), onLoop(session, () -> bundleCounts(player)));
        this.assertNothingFailed();
    }

    // Opens the player's inventory with the bundle in slot 1, which the client answers.
    private void openTheInventoryWithABundle(Session session, BoarPlayer player) throws Exception {
        ContainerOpenPacket open = new ContainerOpenPacket();
        open.setId((byte) ContainerId.INVENTORY);
        open.setType(ContainerType.INVENTORY);
        open.setBlockPosition(this.startGame.getPlayerPosition().toInt());
        open.setUniqueEntityId(-1);
        this.server.send(open);
        this.server.send(slot(ContainerId.INVENTORY, 1, bundle(), ItemData.AIR));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.openContainer != null && player.compensatedInventory.getBundles().get(BUNDLE_ID) != null);
    }

    // Boar's count of the items in the bundle, and the counts of bundle slot 0 and inventory slot 2.
    private static List<Integer> bundleCounts(BoarPlayer player) {
        CompensatedInventory inventory = player.compensatedInventory;
        return List.of(inventory.getBundles().get(BUNDLE_ID).count(), inventory.getBundles().get(BUNDLE_ID).getContents()[0].count(), inventory.inventoryContainer.get(2).count());
    }

    // The fake server's items with a bundle.
    private static List<ItemDefinition> withBundle() {
        List<ItemDefinition> items = new ArrayList<>(ITEMS);
        items.add(BUNDLE);
        return items;
    }

    private static ItemData bundle() {
        return ItemData.builder().definition(BUNDLE).count(1).usingNetId(true).netId(50).tag(NbtMap.builder().putInt("bundle_id", BUNDLE_ID).build()).build();
    }

    private static InventorySlotPacket slot(int containerId, int slot, ItemData item, ItemData storageItem) {
        InventorySlotPacket packet = new InventorySlotPacket();
        packet.setContainerId(containerId);
        packet.setSlot(slot);
        packet.setItem(item);
        packet.setStorageItem(storageItem);
        return packet;
    }

    private static ItemStackRequestPacket request(int id, ItemStackRequestAction... actions) {
        ItemStackRequestPacket request = new ItemStackRequestPacket();
        request.getRequests().add(new ItemStackRequest(id, actions, new String[0]));
        return request;
    }

    // A slot of the bundle as the client names it in a request.
    private static ItemStackRequestSlotData bundleSlot(int slot, int netId) {
        return new ItemStackRequestSlotData(ContainerSlotType.DYNAMIC_CONTAINER, slot, netId, new FullContainerName(ContainerSlotType.DYNAMIC_CONTAINER, BUNDLE_ID));
    }

    // A slot of the trade's first ingredient as the client names it in a request.
    private static ItemStackRequestSlotData tradeSlot(int slot, int netId) {
        return new ItemStackRequestSlotData(ContainerSlotType.TRADE2_INGREDIENT_1, slot, netId, new FullContainerName(ContainerSlotType.TRADE2_INGREDIENT_1, null));
    }

    // The net IDs of the stacks in the bundle.
    private static List<Integer> bundleNetIds(BoarPlayer player) {
        return Arrays.stream(player.compensatedInventory.getBundles().get(BUNDLE_ID).getContents()).filter(item -> !item.isEmpty()).map(item -> item.getData().getNetId()).toList();
    }

    // The bundle, the trade's slots of the UI container and inventory slot 2.
    private static String inventoryState(BoarPlayer player) {
        return bundleNetIds(player) + " " + IntStream.range(4, 6).mapToObj(slot -> player.compensatedInventory.playerUIContainer.get(slot).getData().getCount()).toList()
                + " " + player.compensatedInventory.inventoryContainer.get(2).getData();
    }

    // The server sends a shaped recipe that makes a shield of a stone, a shapeless one that makes a bucket of a stone, and a multi, a smithing transform and a smithing trim recipe,
    // in the lists this version's encoder writes, and the client answers.
    // With mitigations on and then off, the player puts a stone in its crafting grid and crafts one of them into its inventory, as the client asks for it.
    @Test
    @EveryCheckedVersion
    void takesTheRecipesOfTheCraftingDataAndAcceptsACraft() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveStoneAndOpenTheInventory(session, player);
        ItemDescriptorWithCount stone = new ItemDescriptorWithCount(new DefaultDescriptor(STONE, 0), 1);
        this.sendCraftingData(this.craftingData(true, List.of(shieldOfAStone(1), bucketOfAStone(2), MultiRecipeData.of(new UUID(0, 3), 3),
                SmithingTransformRecipeData.of("transform", stone, stone, stone, ItemData.builder().definition(SHIELD).count(1).build(), "smithing_table", 4),
                SmithingTrimRecipeData.of("trim", stone, stone, stone, "smithing_table", 5))));
        assertEquals(Set.of(1, 2, 3, 4, 5), onLoop(session, () -> Set.copyOf(player.compensatedInventory.getCraftingData().keySet())));

        this.craft(-21, bucketOfAStone(2), 1);
        assertEquals("minecraft:bucket", onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(1).getData().getDefinition().getIdentifier()));
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.craft(-23, shieldOfAStone(1), 2);
            return null;
        });
        assertEquals(List.of(), violations);
        assertEquals("minecraft:shield", onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(2).getData().getDefinition().getIdentifier()));
        assertEquals(62, onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(0).getData().getCount()));
        this.assertNothingFailed();
    }

    // Three CraftingData packets that the client answers:
    // one that clears the recipes, with the bucket recipe (network ID 2) and a potion mix;
    // one that does not clear them, with the shield recipe (network ID 1), a shield recipe with network ID 2, a bucket recipe with network ID 0, and a potion mix of the same input and reagent as the first but another output;
    // and, after the player crafted the bucket with the old recipe 2 with mitigations on and a shield with them off, one that clears the recipes, with the shield recipe only.
    @Test
    @EveryCheckedVersion
    void addsTheRecipesOfACraftingDataThatDoesNotClearThem() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveStoneAndOpenTheInventory(session, player);
        PotionMixData mix = new PotionMixData(1, 0, 2, 0, 3, 0);
        CraftingDataPacket first = this.craftingData(true, List.of(bucketOfAStone(2)));
        first.getPotionMixData().add(mix);
        this.sendCraftingData(first);
        CraftingDataPacket more = this.craftingData(false, List.of(shieldOfAStone(1), shieldOfAStone(2), bucketOfAStone(0)));
        more.getPotionMixData().add(new PotionMixData(1, 0, 2, 0, 4, 0));
        this.sendCraftingData(more);
        assertEquals(Map.of(1, "minecraft:shield", 2, "minecraft:bucket"), onLoop(session, () -> recipeResults(player)));
        assertEquals(List.of(mix), onLoop(session, () -> List.copyOf(player.compensatedInventory.getPotionMixData())));

        this.craft(-21, bucketOfAStone(2), 1);
        assertEquals("minecraft:bucket", onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(1).getData().getDefinition().getIdentifier()));
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.craft(-23, shieldOfAStone(1), 2);
            return null;
        });
        assertEquals(List.of(), violations);
        assertEquals("minecraft:shield", onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(2).getData().getDefinition().getIdentifier()));

        this.sendCraftingData(this.craftingData(true, List.of(shieldOfAStone(1))));
        assertEquals(Map.of(1, "minecraft:shield"), onLoop(session, () -> recipeResults(player)));
        assertEquals(List.of(mix), onLoop(session, () -> List.copyOf(player.compensatedInventory.getPotionMixData())));
        this.assertNothingFailed();
    }

    // The item each recipe Boar holds makes, by network ID.
    private static Map<Integer, String> recipeResults(BoarPlayer player) {
        Map<Integer, String> results = new HashMap<>();
        player.compensatedInventory.getCraftingData().forEach((netId, recipe) -> results.put(netId, ((CraftingRecipeData) recipe).getResults().getFirst().getDefinition().getIdentifier()));
        return results;
    }

    // Gives the player 64 stone in slot 0 and opens its inventory, which the client answers.
    private void giveStoneAndOpenTheInventory(Session session, BoarPlayer player) throws Exception {
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));
        this.openTheInventory(session, player);
    }

    // Opens the player's inventory, which the client answers.
    private void openTheInventory(Session session, BoarPlayer player) throws Exception {
        ContainerOpenPacket open = new ContainerOpenPacket();
        open.setId((byte) ContainerId.INVENTORY);
        open.setType(ContainerType.INVENTORY);
        open.setBlockPosition(this.startGame.getPlayerPosition().toInt());
        open.setUniqueEntityId(-1);
        this.server.send(open);
        this.server.send(new Flush());
        this.answerLatencyAfter(ContainerOpenPacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.openContainer != null);
    }

    // A shaped recipe with this network ID that makes a shield of a stone
    private static ShapedRecipeData shieldOfAStone(int netId) {
        return ShapedRecipeData.shaped("shield", 1, 1, List.of(new ItemDescriptorWithCount(new DefaultDescriptor(STONE, 0), 1)), List.of(ItemData.builder().definition(SHIELD).count(1).build()),
                new UUID(0, netId), "crafting_table", 0, netId, false, RecipeUnlockingRequirement.INVALID);
    }

    // A shapeless recipe with this network ID that makes a bucket of a stone
    private static ShapelessRecipeData bucketOfAStone(int netId) {
        return ShapelessRecipeData.shapeless("bucket", List.of(new ItemDescriptorWithCount(new DefaultDescriptor(STONE, 0), 1)), List.of(ItemData.builder().definition(BUCKET).count(1).build()),
                new UUID(0, netId), "crafting_table", 0, netId, RecipeUnlockingRequirement.INVALID);
    }

    // A CraftingData with these recipes, in the lists this version's encoder writes.
    private CraftingDataPacket craftingData(boolean cleanRecipes, List<? extends RecipeData> recipes) {
        CraftingDataPacket crafting = new CraftingDataPacket();
        crafting.setCleanRecipes(cleanRecipes);
        for (RecipeData recipe : recipes) {
            if (this.codec().getProtocolVersion() < Bedrock_v2168.CODEC.getProtocolVersion()) {
                crafting.getCraftingData().add(recipe);
                continue;
            }
            switch (recipe) {
                case ShapedRecipeData shaped when shaped.getType() == CraftingDataType.SHAPED_CHEMISTRY -> crafting.getShapedChemistryData().add(shaped);
                case ShapedRecipeData shaped -> crafting.getShapedData().add(shaped);
                case ShapelessRecipeData shapeless when shapeless.getType() == CraftingDataType.SHULKER_BOX -> crafting.getShapelessUserData().add(shapeless);
                case ShapelessRecipeData shapeless -> crafting.getShapelessData().add(shapeless);
                case MultiRecipeData multi -> crafting.getMultiData().add(multi);
                case SmithingTransformRecipeData transform -> crafting.getSmithingTransformData().add(transform);
                case SmithingTrimRecipeData trim -> crafting.getSmithingTrimData().add(trim);
                default -> throw new IllegalArgumentException(recipe.toString());
            }
        }
        return crafting;
    }

    // Sends this CraftingData in a batch that the client answers, and waits until Boar has the answer.
    private void sendCraftingData(CraftingDataPacket crafting) throws Exception {
        this.server.send(crafting);
        this.server.send(new Flush());
        this.answerLatencyAfter(CraftingDataPacket.class);
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The answers.
        }
    }

    // The client's requests to put a stone of inventory slot 0 in the 2x2 crafting grid and to craft this recipe of it into this inventory slot.
    private void craft(int requestId, CraftingRecipeData recipe, int slot) throws Exception {
        ItemStackRequestSlotData grid = new ItemStackRequestSlotData(ContainerSlotType.CRAFTING_INPUT, 28, requestId, new FullContainerName(ContainerSlotType.CRAFTING_INPUT, null));
        ItemStackRequestSlotData output = new ItemStackRequestSlotData(ContainerSlotType.CREATED_OUTPUT, 50, requestId - 1, new FullContainerName(ContainerSlotType.CREATED_OUTPUT, null));
        this.client.session.get().sendPacket(request(requestId, new PlaceAction(1, slotData(0, 1), new ItemStackRequestSlotData(ContainerSlotType.CRAFTING_INPUT, 28, 0, grid.getContainerName()))));
        this.client.session.get().sendPacket(request(requestId - 1, new CraftRecipeAction(recipe.getNetId(), 1), new CraftResultsDeprecatedAction(recipe.getResults().toArray(ItemData[]::new), 1),
                new ConsumeAction(1, grid), new PlaceAction(1, output, slotData(slot, 0))));
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The requests.
        }
    }

    // The player has its inventory open and the bucket recipe, and the server puts a stone in slot 28 of the UI container, the first slot of the 2x2 crafting grid, and the client answers.
    // With mitigations off, the client crafts a bucket of that stone into inventory slot 1.
    @Test
    void craftsWithTheItemTheServerPutsInTheCraftingGrid() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveStoneAndOpenTheInventory(session, player);
        this.sendCraftingData(this.craftingData(true, List.of(bucketOfAStone(2))));
        this.server.send(slot(ContainerId.UI, 28, stones(1, 5), ItemData.AIR));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.playerUIContainer.get(28).isEmpty());

        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            ItemStackRequestSlotData grid = new ItemStackRequestSlotData(ContainerSlotType.CRAFTING_INPUT, 28, 5, new FullContainerName(ContainerSlotType.CRAFTING_INPUT, null));
            ItemStackRequestSlotData output = new ItemStackRequestSlotData(ContainerSlotType.CREATED_OUTPUT, 50, -21, new FullContainerName(ContainerSlotType.CREATED_OUTPUT, null));
            this.client.session.get().sendPacket(request(-21, new CraftRecipeAction(2, 1), new CraftResultsDeprecatedAction(bucketOfAStone(2).getResults().toArray(ItemData[]::new), 1),
                    new ConsumeAction(1, grid), new PlaceAction(1, output, slotData(1, 0))));
            this.client.session.get().sendPacket(hold(0));
            while (!(this.server.await() instanceof MobEquipmentPacket)) {
                // The request.
            }
            return null;
        });
        assertEquals(List.of(), violations);
        assertEquals("minecraft:bucket", onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(1).getData().getDefinition().getIdentifier()));
        assertTrue(onLoop(session, () -> player.compensatedInventory.playerUIContainer.get(28).isEmpty()));
        this.assertNothingFailed();
    }

    // The player has the recipe of a shield of 2 items in a row, an item of a tag and a stone, and a workbench open with a stone in slots 36 and 37 of the UI container, the middle row of the grid.
    // With mitigations off, the client crafts the shield into inventory slot 2.
    @Test
    void craftsAShapedRecipeWithATagAnywhereInTheWorkbench() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        ShapedRecipeData shield = ShapedRecipeData.shaped("tagged_shield", 2, 1, List.of(new ItemDescriptorWithCount(new ItemTagDescriptor("minecraft:stone_crafting_materials"), 1),
                new ItemDescriptorWithCount(new DefaultDescriptor(STONE, 0), 1)), List.of(ItemData.builder().definition(SHIELD).count(1).build()), new UUID(0, 7), "crafting_table", 0, 7, false, RecipeUnlockingRequirement.INVALID);
        this.sendCraftingData(this.craftingData(true, List.of(shield)));
        this.openWith(session, player, ContainerType.WORKBENCH, Map.of(36, this.stones(1, 5), 37, this.stones(1, 6)));

        assertEquals(List.of(), this.violationsOf(player, request(-21, new CraftRecipeAction(7, 1), new CraftResultsDeprecatedAction(shield.getResults().toArray(ItemData[]::new), 1),
                new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 36)), new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 37)), new PlaceAction(1, CREATED_OUTPUT, slotData(2, 0)))));
        assertEquals("minecraft:shield x1", onLoop(session, () -> describe(player.compensatedInventory.inventoryContainer.get(2).getData())));
        this.assertNothingFailed();
    }

    // The player has the recipe of a shield of a stone and a bow in a row, and a workbench open with the stone and the bow in the second row of the grid, slots 35 and 36 of the UI container.
    // With mitigations off, the client crafts the shield into inventory slot 2. Then the server puts the bow and the stone the other way round in the first row, slots 32 and 33,
    // and the client crafts the mirrored shape into inventory slot 3.
    @Test
    void craftsAShiftedAndAMirroredShape() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        ShapedRecipeData shield = ShapedRecipeData.shaped("shield", 2, 1, List.of(ingredient(STONE), ingredient(BOW)), List.of(item(SHIELD, 1, 0)), new UUID(0, 7), "crafting_table", 0, 7, true,
                RecipeUnlockingRequirement.INVALID);
        this.sendCraftingData(this.craftingData(true, List.of(shield)));
        this.openWith(session, player, ContainerType.WORKBENCH, Map.of(35, this.stones(1, 5), 36, item(BOW, 1, 6)));
        assertEquals(List.of(), this.violationsOf(player, request(-21, new CraftRecipeAction(7, 1), new CraftResultsDeprecatedAction(new ItemData[]{item(SHIELD, 1, 0)}, 1),
                new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 35)), new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 36)), new PlaceAction(1, CREATED_OUTPUT, slotData(2, 0)))));

        this.openWith(session, player, ContainerType.WORKBENCH, Map.of(32, item(BOW, 1, 7), 33, this.stones(1, 8)));
        assertEquals(List.of(), this.violationsOf(player, request(-23, new CraftRecipeAction(7, 1), new CraftResultsDeprecatedAction(new ItemData[]{item(SHIELD, 1, 0)}, 1),
                new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 32)), new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 33)), new PlaceAction(1, CREATED_OUTPUT, slotData(3, 0)))));
        assertEquals(List.of("minecraft:shield x1", "minecraft:shield x1"), onLoop(session, () -> List.of(describe(player.compensatedInventory.inventoryContainer.get(2).getData()),
                describe(player.compensatedInventory.inventoryContainer.get(3).getData()))));
        this.assertNothingFailed();
    }

    // The player has the multi recipe with network ID 3 and its inventory open with a stone in the 2x2 grid.
    // With mitigations off, the client crafts the bucket it computes of the stone into inventory slot 2, and claims it with riptide: no input is a bucket, so Boar models an item it does not know.
    @Test
    void craftsAMultiRecipeIntoAnItemBoarDoesNotKnow() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        this.sendCraftingData(this.craftingData(true, List.of(MultiRecipeData.of(new UUID(0, 3), 3))));
        this.openWith(session, player, ContainerType.INVENTORY, Map.of(28, this.stones(1, 5)));

        assertEquals(List.of(), this.violationsOf(player, request(-21, new CraftRecipeAction(3, 1), new CraftResultsDeprecatedAction(new ItemData[]{enchanted(item(BUCKET, 1, 0), RIPTIDE, 3)}, 1),
                new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 28)), new PlaceAction(1, CREATED_OUTPUT, slotData(2, 0)))));
        assertTrue(onLoop(session, () -> UnknownItem.is(player.compensatedInventory.inventoryContainer.get(2).getData())));
        this.assertNothingFailed();
    }

    // The player has the bucket recipe and its inventory open with 3 stone in the 2x2 grid.
    // With mitigations off, the client crafts 3 buckets at once into inventory slot 1, as a shift click does.
    @Test
    void craftsSeveralTimesInOneRequest() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        this.sendCraftingData(this.craftingData(true, List.of(bucketOfAStone(2))));
        this.openWith(session, player, ContainerType.INVENTORY, Map.of(28, this.stones(3, 5)));

        assertEquals(List.of(), this.violationsOf(player, request(-21, new CraftRecipeAction(2, 3), new CraftResultsDeprecatedAction(bucketOfAStone(2).getResults().toArray(ItemData[]::new), 1),
                new ConsumeAction(3, containerSlot(ContainerSlotType.CRAFTING_INPUT, 28)), new PlaceAction(3, CREATED_OUTPUT, slotData(1, 0)))));
        assertEquals("minecraft:bucket x3", onLoop(session, () -> describe(player.compensatedInventory.inventoryContainer.get(1).getData())));
        this.assertNothingFailed();
    }

    // The player has the bucket recipe and its inventory open with 3 stone in the 2x2 grid. With mitigations off, the client first crafts 3 buckets and takes 2 and 2 of them.
    // Then it crafts the 3 buckets again and takes them in 2 takes, one into inventory slot 1 and two into slot 2.
    @Test
    void takesTheCreatedOutputInSeveralTakes() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        this.sendCraftingData(this.craftingData(true, List.of(bucketOfAStone(2))));
        this.openWith(session, player, ContainerType.INVENTORY, Map.of(28, this.stones(3, 5)));

        this.assertForged(session, player, request(-21, new CraftRecipeAction(2, 3), new CraftResultsDeprecatedAction(new ItemData[]{item(BUCKET, 1, 0)}, 1),
                new ConsumeAction(3, containerSlot(ContainerSlotType.CRAFTING_INPUT, 28)), new TakeAction(2, CREATED_OUTPUT, slotData(1, 0)), new TakeAction(2, CREATED_OUTPUT, slotData(2, 0))));
        assertEquals(List.of(), this.violationsOf(player, request(-23, new CraftRecipeAction(2, 3), new CraftResultsDeprecatedAction(new ItemData[]{item(BUCKET, 1, 0)}, 1),
                new ConsumeAction(3, containerSlot(ContainerSlotType.CRAFTING_INPUT, 28)), new TakeAction(1, CREATED_OUTPUT, slotData(1, 0)), new TakeAction(2, CREATED_OUTPUT, slotData(2, 0)))));
        assertEquals(List.of("minecraft:bucket x1", "minecraft:bucket x2"), onLoop(session, () -> List.of(describe(player.compensatedInventory.inventoryContainer.get(1).getData()),
                describe(player.compensatedInventory.inventoryContainer.get(2).getData()))));
        this.assertNothingFailed();
    }

    // The player has a recipe that makes a bucket and a shield of a stone, and its inventory open with the stone in the 2x2 grid.
    // With mitigations off, the client first puts the shield in the created output while the bucket is still there. Then it takes the bucket into inventory slot 1 and the shield into slot 2.
    @Test
    void createsEachOfSeveralResults() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        ShapelessRecipeData two = ShapelessRecipeData.shapeless("two", List.of(ingredient(STONE)), List.of(item(BUCKET, 1, 0), item(SHIELD, 1, 0)), new UUID(0, 4), "crafting_table", 0, 4,
                RecipeUnlockingRequirement.INVALID);
        this.sendCraftingData(this.craftingData(true, List.of(two)));
        this.openWith(session, player, ContainerType.INVENTORY, Map.of(28, this.stones(1, 5)));

        ItemData[] results = {item(BUCKET, 1, 0), item(SHIELD, 1, 0)};
        this.assertForged(session, player, request(-21, new CraftRecipeAction(4, 1), new CraftResultsDeprecatedAction(results, 1), new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 28)),
                new CreateAction(0), new CreateAction(1), new PlaceAction(1, CREATED_OUTPUT, slotData(2, 0))));
        assertEquals(List.of(), this.violationsOf(player, request(-23, new CraftRecipeAction(4, 1), new CraftResultsDeprecatedAction(results, 1), new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 28)),
                new CreateAction(0), new PlaceAction(1, CREATED_OUTPUT, slotData(1, 0)), new CreateAction(1), new PlaceAction(1, CREATED_OUTPUT, slotData(2, 0)))));
        assertEquals(List.of("minecraft:bucket x1", "minecraft:shield x1"), onLoop(session, () -> List.of(describe(player.compensatedInventory.inventoryContainer.get(1).getData()),
                describe(player.compensatedInventory.inventoryContainer.get(2).getData()))));
        this.assertNothingFailed();
    }

    // The player has a recipe that makes a bucket and a shield of a stone, and its inventory open with the stone in the 2x2 grid.
    // With mitigations off, the client puts the bucket in the created output and drops it, as the client does when the inventory is full, and then takes the shield into inventory slot 2.
    @Test
    void createsTheNextResultAfterADrop() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        ShapelessRecipeData two = ShapelessRecipeData.shapeless("two", List.of(ingredient(STONE)), List.of(item(BUCKET, 1, 0), item(SHIELD, 1, 0)), new UUID(0, 4), "crafting_table", 0, 4,
                RecipeUnlockingRequirement.INVALID);
        this.sendCraftingData(this.craftingData(true, List.of(two)));
        this.openWith(session, player, ContainerType.INVENTORY, Map.of(28, this.stones(1, 5)));

        assertEquals(List.of(), this.violationsOf(player, request(-21, new CraftRecipeAction(4, 1), new CraftResultsDeprecatedAction(new ItemData[]{item(BUCKET, 1, 0), item(SHIELD, 1, 0)}, 1),
                new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 28)), new CreateAction(0), new DropAction(1, CREATED_OUTPUT, false), new CreateAction(1),
                new PlaceAction(1, CREATED_OUTPUT, slotData(2, 0)))));
        assertEquals("minecraft:shield x1", onLoop(session, () -> describe(player.compensatedInventory.inventoryContainer.get(2).getData())));
        this.assertNothingFailed();
    }

    // The player has the bucket recipe of the crafting table and a stonecutter recipe that makes 2 buckets of a stone. With mitigations off, the client first crafts the stonecutter recipe
    // in its inventory's grid, then the crafting table's recipe in a stonecutter, and last the stonecutter recipe in the stonecutter, which takes the 2 buckets into inventory slot 2.
    @Test
    void craftsARecipeOnlyWhereItsTagBelongs() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        this.sendCraftingData(this.craftingData(true, List.of(bucketOfAStone(2), ShapelessRecipeData.shapeless("buckets", List.of(ingredient(STONE)), List.of(item(BUCKET, 2, 0)), new UUID(0, 13),
                "stonecutter", 0, 13, RecipeUnlockingRequirement.INVALID))));
        this.openWith(session, player, ContainerType.INVENTORY, Map.of(28, this.stones(1, 5)));
        this.assertForged(session, player, request(-21, new CraftRecipeAction(13, 1), new CraftResultsDeprecatedAction(new ItemData[]{item(BUCKET, 2, 0)}, 1),
                new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 28)), new PlaceAction(2, CREATED_OUTPUT, slotData(2, 0))));

        this.openWith(session, player, ContainerType.STONECUTTER, Map.of(3, this.stones(2, 6)));
        this.assertForged(session, player, request(-23, new CraftRecipeAction(2, 1), new ConsumeAction(1, containerSlot(ContainerSlotType.STONECUTTER_INPUT, 3)), new TakeAction(1, CREATED_OUTPUT, slotData(2, 0))));
        assertEquals(List.of(), this.violationsOf(player, request(-25, new CraftRecipeAction(13, 1), new ConsumeAction(1, containerSlot(ContainerSlotType.STONECUTTER_INPUT, 3)), new TakeAction(2, CREATED_OUTPUT, slotData(2, 0)))));
        assertEquals("minecraft:bucket x2", onLoop(session, () -> describe(player.compensatedInventory.inventoryContainer.get(2).getData())));
        this.assertNothingFailed();
    }

    // The player has the multi recipe with network ID 3 and its inventory open with two tridents of riptide III in the 2x2 grid. With mitigations off, the client crafts a trident of
    // riptide III into inventory slot 2, which keeps the riptide of the tridents. Then the server puts two leather boots in the grid, and the client crafts an elytra into inventory slot 3:
    // no input is an elytra, so Boar models an item it does not know. Last, the client crafts the multi recipe from the recipe book, which the client never does.
    @Test
    void keepsTheEnchantmentsOfAnUnknownResultThatAnInputOfTheSameItemHas() throws Exception {
        this.server.items = itemsWith(TRIDENT);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        this.sendCraftingData(this.craftingData(true, List.of(MultiRecipeData.of(new UUID(0, 3), 3))));
        this.openWith(session, player, ContainerType.INVENTORY, Map.of(28, enchanted(item(TRIDENT, 1, 5), RIPTIDE, 3), 29, enchanted(item(TRIDENT, 1, 6), RIPTIDE, 3)));
        assertEquals(List.of(), this.violationsOf(player, request(-21, new CraftRecipeAction(3, 1), new CraftResultsDeprecatedAction(new ItemData[]{enchanted(item(TRIDENT, 1, 0), RIPTIDE, 3)}, 1),
                new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 28)), new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 29)), new PlaceAction(1, CREATED_OUTPUT, slotData(2, 0)))));
        this.accept(session, player, -21, ContainerSlotType.HOTBAR_AND_INVENTORY, 2, 1, 20);

        this.openWith(session, player, ContainerType.INVENTORY, Map.of(28, item(LEATHER_BOOTS, 1, 7), 29, item(LEATHER_BOOTS, 1, 8)));
        assertEquals(List.of(), this.violationsOf(player, request(-23, new CraftRecipeAction(3, 1), new CraftResultsDeprecatedAction(new ItemData[]{item(ELYTRA, 1, 0)}, 1),
                new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 28)), new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 29)), new PlaceAction(1, CREATED_OUTPUT, slotData(3, 0)))));
        assertEquals(List.of("minecraft:trident x1 [30:3]", true), onLoop(session, () -> List.of(describeWithEnchantments(player.compensatedInventory.inventoryContainer.get(2).getData()),
                UnknownItem.is(player.compensatedInventory.inventoryContainer.get(3).getData()))));

        List<String> violations = this.violationsWhile(player, () -> this.sendAsTheClientWrites(request(-25, new AutoCraftRecipeAction(3, 1, List.of(ingredient(STONE)), 1),
                new CraftResultsDeprecatedAction(new ItemData[]{item(BUCKET, 1, 0)}, 1), new CreateAction(0), new PlaceAction(1, CREATED_OUTPUT, slotData(4, 0))), 3));
        assertTrue(violations.size() == 1 && violations.getFirst().startsWith("Inventory "), violations.toString());
        this.assertNothingFailed();
    }

    // The player has the bucket recipe, 64 stone in inventory slot 5 and its inventory open. The client crafts a bucket from the recipe book, which takes the stone
    // from the inventory, and places the bucket into inventory slot 1 after a CREATE, as CraftingContainerManagerController::autoCraftItem sends it.
    // The server reads the request as the client wrote it, as boarium passes the bytes on.
    @Test
    void craftsFromTheRecipeBook() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        this.sendCraftingData(this.craftingData(true, List.of(bucketOfAStone(77))));
        this.giveAndAcknowledge(session, player, 5, stones(64, 1));
        this.openTheInventory(session, player);

        List<ItemStackRequestPacket> read = new ArrayList<>();
        assertEquals(List.of(), this.violationsWhile(player, () -> {
            read.add(this.sendAsTheClientWrites(request(-21, new AutoCraftRecipeAction(77, 1, List.of(ingredient(STONE)), 1), new ConsumeAction(1, slotData(5, 1)),
                    new CraftResultsDeprecatedAction(new ItemData[]{item(BUCKET, 1, 0)}, 1), new CreateAction(0), new PlaceAction(1, CREATED_OUTPUT, slotData(1, 0))), 77));
            return null;
        }));
        AutoCraftRecipeAction auto = (AutoCraftRecipeAction) read.getFirst().getRequests().getFirst().getActions()[0];
        assertEquals(List.of(77, 1, List.of(ingredient(STONE))), List.of(auto.getRecipeNetworkId(), auto.getTimesCrafted(), auto.getIngredients()));
        assertEquals(List.of("minecraft:stone x63", "minecraft:bucket x1"), onLoop(session, () -> List.of(describe(player.compensatedInventory.inventoryContainer.get(5).getData()),
                describe(player.compensatedInventory.inventoryContainer.get(1).getData()))));
        this.assertNothingFailed();
    }

    // Sends this request with one CRAFT_RECIPE_AUTO of one ingredient for the recipe of this network ID as the client writes it (ItemStackRequestActionCraftRecipeAuto::_write):
    // a byte for the number of ingredients, where the protocol library's writer also writes the length of its list. Returns the request as the server reads it.
    private ItemStackRequestPacket sendAsTheClientWrites(ItemStackRequestPacket request, int recipeNetId) throws Exception {
        ByteBuf library = Unpooled.buffer();
        this.codec().tryEncode(this.client.session.get().getPeer().getCodecHelper(), library, request);
        byte[] bytes = ByteBufUtil.getBytes(library);
        library.release();
        // The recipe's network ID, one requested craft, one craft, one ingredient, and the library's length of one.
        byte[] auto = {(byte) recipeNetId, 1, 1, 1, 1};
        List<Integer> at = new ArrayList<>();
        for (int i = 0; i + auto.length <= bytes.length; i++) {
            if (Arrays.equals(bytes, i, i + auto.length, auto, 0, auto.length)) {
                at.add(i);
            }
        }
        assertEquals(1, at.size(), "the CRAFT_RECIPE_AUTO in " + ByteBufUtil.hexDump(bytes));
        int id = this.codec().getPacketDefinition(ItemStackRequestPacket.class).getId();
        ByteBuf written = Unpooled.buffer();
        VarInts.writeUnsignedInt(written, id);
        written.writeBytes(bytes, 0, at.getFirst() + 4);
        written.writeBytes(bytes, at.getFirst() + 5, bytes.length - at.getFirst() - 5);
        this.client.session.get().getPeer().sendPacket(BedrockPacketWrapper.create(id, 0, 0, null, written));
        this.client.session.get().sendPacket(hold(0));
        ItemStackRequestPacket read = null;
        for (BedrockPacket packet; !((packet = this.server.await()) instanceof MobEquipmentPacket); ) {
            if (packet instanceof ItemStackRequestPacket requests) {
                read = requests;
            }
        }
        return read;
    }

    // The player is in creative with a shield of creative network ID 7 and its inventory open. With mitigations off, the client takes the shield into inventory slot 2 and again into slot 3,
    // as the client takes from a created output that it fills to the item's max stack size.
    @Test
    void takesACreativeItem() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        CreativeContentPacket creative = new CreativeContentPacket();
        creative.getContents().add(new CreativeItemData(item(SHIELD, 1, 0), 7, 0));
        this.server.send(creative);
        SetPlayerGameTypePacket gameType = new SetPlayerGameTypePacket();
        gameType.setGamemode(GameType.CREATIVE.ordinal());
        this.server.send(gameType);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetPlayerGameTypePacket.class);
        awaitOnLoop(session, () -> player.actorGameType.gameType == GameType.CREATIVE && player.compensatedInventory.getCreativeData().containsKey(7));
        this.openWith(session, player, ContainerType.INVENTORY, Map.of(28, this.stones(1, 5)));

        assertEquals(List.of(), this.violationsOf(player, request(-21, new CraftCreativeAction(7, 1), new CraftResultsDeprecatedAction(new ItemData[]{item(SHIELD, 1, 0)}, 1),
                new TakeAction(1, CREATED_OUTPUT, slotData(2, 0)), new TakeAction(1, CREATED_OUTPUT, slotData(3, 0)))));
        assertEquals(List.of("minecraft:shield x1", "minecraft:shield x1"), onLoop(session, () -> List.of(describe(player.compensatedInventory.inventoryContainer.get(2).getData()),
                describe(player.compensatedInventory.inventoryContainer.get(3).getData()))));
        this.assertNothingFailed();
    }

    // The player has a shulker box recipe that makes a red shulker box of a white one and a stone for dye, and a chemistry recipe that makes a bucket of a stone,
    // and its inventory open with a named white shulker box and a stone in the 2x2 grid. With mitigations off, the client crafts the red shulker box, which keeps the white one's data,
    // into inventory slot 2. Then the server puts a stone in the grid and the client crafts the chemistry recipe's bucket into inventory slot 3.
    @Test
    void craftsShulkerBoxAndChemistryRecipes() throws Exception {
        this.server.items = itemsWith(WHITE_SHULKER_BOX, RED_SHULKER_BOX);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        ShapelessRecipeData dye = ShapelessRecipeData.shulkerBox("dye_box", List.of(ingredient(WHITE_SHULKER_BOX), ingredient(STONE)), List.of(item(RED_SHULKER_BOX, 1, 0)), new UUID(0, 5),
                "crafting_table", 0, 5);
        ShapedRecipeData chemistry = ShapedRecipeData.shapedChemistry("chemistry", 1, 1, List.of(ingredient(STONE)), List.of(item(BUCKET, 1, 0)), new UUID(0, 6), "crafting_table", 0, 6, true);
        this.sendCraftingData(this.craftingData(true, List.of(dye, chemistry)));
        NbtMap named = NbtMap.builder().putCompound("display", NbtMap.builder().putString("Name", "box").build()).build();
        this.openWith(session, player, ContainerType.INVENTORY, Map.of(28, item(WHITE_SHULKER_BOX, 1, 5).toBuilder().tag(named).build(), 29, this.stones(1, 6)));

        assertEquals(List.of(), this.violationsOf(player, request(-21, new CraftRecipeAction(5, 1), new CraftResultsDeprecatedAction(new ItemData[]{item(RED_SHULKER_BOX, 1, 0).toBuilder().tag(named).build()}, 1),
                new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 28)), new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 29)), new PlaceAction(1, CREATED_OUTPUT, slotData(2, 0)))));
        assertEquals(named, onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(2).getData().getTag()));

        this.openWith(session, player, ContainerType.INVENTORY, Map.of(30, this.stones(1, 7)));
        assertEquals(List.of(), this.violationsOf(player, request(-23, new CraftRecipeAction(6, 1), new CraftResultsDeprecatedAction(new ItemData[]{item(BUCKET, 1, 0)}, 1),
                new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 30)), new PlaceAction(1, CREATED_OUTPUT, slotData(3, 0)))));
        assertEquals(List.of("minecraft:red_shulker_box x1", "minecraft:bucket x1"), onLoop(session, () -> List.of(describe(player.compensatedInventory.inventoryContainer.get(2).getData()),
                describe(player.compensatedInventory.inventoryContainer.get(3).getData()))));
        this.assertNothingFailed();
    }

    // The player has the bucket recipe and its inventory open with 4 stone in the 2x2 grid. With mitigations off, the client sends 4 forged crafts of one bucket each:
    // one that claims 2 buckets, one that claims a shield, one that takes 2 buckets from the created output, and one that claims the bucket with depth strider.
    @Test
    void flagsACraftThatClaimsAnotherResult() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        this.sendCraftingData(this.craftingData(true, List.of(bucketOfAStone(2))));
        this.openWith(session, player, ContainerType.INVENTORY, Map.of(28, this.stones(4, 5)));

        ItemData[] twoBuckets = {ItemData.builder().definition(BUCKET).count(2).build()};
        ItemData[] shield = {ItemData.builder().definition(SHIELD).count(1).build()};
        ItemData[] bucket = {ItemData.builder().definition(BUCKET).count(1).build()};
        ItemData[] enchantedBucket = {enchanted(item(BUCKET, 1, 0), DEPTH_STRIDER, 3)};
        int requestId = -21;
        for (ItemStackRequestAction[] forged : List.of(
                new ItemStackRequestAction[]{new CraftRecipeAction(2, 1), new CraftResultsDeprecatedAction(twoBuckets, 1), new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 28)), new PlaceAction(1, CREATED_OUTPUT, slotData(1, 0))},
                new ItemStackRequestAction[]{new CraftRecipeAction(2, 1), new CraftResultsDeprecatedAction(shield, 1), new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 28)), new PlaceAction(1, CREATED_OUTPUT, slotData(2, 0))},
                new ItemStackRequestAction[]{new CraftRecipeAction(2, 1), new CraftResultsDeprecatedAction(bucket, 1), new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 28)), new PlaceAction(2, CREATED_OUTPUT, slotData(3, 0))},
                new ItemStackRequestAction[]{new CraftRecipeAction(2, 1), new CraftResultsDeprecatedAction(enchantedBucket, 1), new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 28)), new PlaceAction(1, CREATED_OUTPUT, slotData(4, 0))})) {
            List<String> violations = this.violationsOf(player, request(requestId, forged));
            requestId -= 2;
            assertTrue(violations.size() == 1 && violations.getFirst().startsWith("Inventory "), violations.toString());
        }
        this.assertNothingFailed();
    }

    // The player has an enchanting table open with a bow in its input slot, slot 14 of the UI container, and 3 lapis in slot 15, and the server offers depth strider III.
    // With mitigations off, the client first claims that the enchantment makes a shield, then that it also gives riptide III. Then it enchants the bow as the client does:
    // the enchanted bow goes back to the input slot.
    @Test
    void enchantsTheItemInTheInputSlot() throws Exception {
        this.server.items = itemsWith(LAPIS);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.openWith(session, player, ContainerType.ENCHANTMENT, Map.of(14, item(BOW, 1, 5), 15, item(LAPIS, 3, 6)));
        this.offerEnchantments(session, player, option(1, DEPTH_STRIDER, 3));

        this.assertForged(session, player, enchant(-21, 1, enchanted(item(SHIELD, 1, 0), DEPTH_STRIDER, 3)));
        this.assertForged(session, player, enchant(-23, 1, enchanted(item(BOW, 1, 0), DEPTH_STRIDER, 3, RIPTIDE, 3)));
        assertEquals(List.of(), this.violationsOf(player, enchant(-25, 1, enchanted(item(BOW, 1, 0), DEPTH_STRIDER, 3))));
        assertEquals(List.of("minecraft:bow x1 [7:3]", "minecraft:lapis_lazuli x2 []"), onLoop(session, () -> List.of(describeWithEnchantments(player.compensatedInventory.playerUIContainer.get(14).getData()),
                describeWithEnchantments(player.compensatedInventory.playerUIContainer.get(15).getData()))));
        this.assertNothingFailed();
    }

    // The player has an enchanting table open with a book in its input slot and 3 lapis, and the server offers depth strider III.
    // With mitigations off, the client enchants the book into an enchanted book, which goes back to the input slot.
    @Test
    void enchantsABookIntoAnEnchantedBook() throws Exception {
        this.server.items = itemsWith(BOOK, ENCHANTED_BOOK, LAPIS);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.openWith(session, player, ContainerType.ENCHANTMENT, Map.of(14, item(BOOK, 1, 5), 15, item(LAPIS, 3, 6)));
        this.offerEnchantments(session, player, option(1, DEPTH_STRIDER, 3));

        assertEquals(List.of(), this.violationsOf(player, enchant(-21, 1, enchanted(item(ENCHANTED_BOOK, 1, 0), DEPTH_STRIDER, 3))));
        assertEquals("minecraft:enchanted_book x1 [7:3]", onLoop(session, () -> describeWithEnchantments(player.compensatedInventory.playerUIContainer.get(14).getData())));
        this.assertNothingFailed();
    }

    // The server offers depth strider III as its first option, with network ID 1, and riptide III as its second, with network ID 2, and the player has a bow and one lapis
    // in the enchanting table. With mitigations off, the client first takes the second option with one lapis, then the first. Then the server puts 2 lapis in the lapis slot,
    // and the client takes the first option again, which the client dropped when it enchanted. Last, the server offers both options again with 2 stone in the lapis slot,
    // and the client takes the first option with the stone.
    @Test
    void enchantsWithAnOptionThatIsLeftAndPaidFor() throws Exception {
        this.server.items = itemsWith(LAPIS);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.openWith(session, player, ContainerType.ENCHANTMENT, Map.of(14, item(BOW, 1, 5), 15, item(LAPIS, 1, 6)));
        this.offerEnchantments(session, player, option(1, DEPTH_STRIDER, 3), option(2, RIPTIDE, 3));

        this.assertForged(session, player, enchant(-21, 2, enchanted(item(BOW, 1, 0), RIPTIDE, 3)));
        assertEquals(List.of(), this.violationsOf(player, enchant(-23, 1, enchanted(item(BOW, 1, 0), DEPTH_STRIDER, 3))));
        this.accept(session, player, -23, ContainerSlotType.ENCHANTING_INPUT, 14, 1, 20);
        this.openWith(session, player, ContainerType.ENCHANTMENT, Map.of(15, item(LAPIS, 2, 7)));
        this.assertForged(session, player, enchant(-25, 1, enchanted(item(BOW, 1, 0), DEPTH_STRIDER, 3)));
        this.openWith(session, player, ContainerType.ENCHANTMENT, Map.of(15, this.stones(2, 8)));
        this.offerEnchantments(session, player, option(1, DEPTH_STRIDER, 3), option(2, RIPTIDE, 3));
        this.assertForged(session, player, enchant(-27, 1, enchanted(item(BOW, 1, 0), DEPTH_STRIDER, 3)));
        assertEquals("minecraft:bow x1 [7:3]", onLoop(session, () -> describeWithEnchantments(player.compensatedInventory.playerUIContainer.get(14).getData())));
        this.assertNothingFailed();
    }

    // The server offers these options, and the client answers.
    private void offerEnchantments(Session session, BoarPlayer player, EnchantOptionData... offered) throws Exception {
        PlayerEnchantOptionsPacket options = new PlayerEnchantOptionsPacket();
        options.getOptions().addAll(List.of(offered));
        this.server.send(options);
        this.server.send(new Flush());
        this.answerLatencyAfter(PlayerEnchantOptionsPacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.getEnchantOptions().size() == offered.length);
    }

    // An option of one enchantment of this level, with this network ID
    private static EnchantOptionData option(int netId, int enchantment, int level) {
        return new EnchantOptionData(1, 0, List.of(new EnchantData(enchantment, level)), List.of(), List.of(), "", netId);
    }

    // The request of the client's EnchantingContainerManagerController::enchantResult for the option of this network ID, which claims this result.
    private static ItemStackRequestPacket enchant(int requestId, int netId, ItemData result) {
        return request(requestId, new CraftRecipeAction(netId, 1), new CraftResultsDeprecatedAction(new ItemData[]{result}, 1), new ConsumeAction(1, containerSlot(ContainerSlotType.ENCHANTING_INPUT, 14)),
                new PlaceAction(1, CREATED_OUTPUT, containerSlot(ContainerSlotType.ENCHANTING_INPUT, 14)), new ConsumeAction(1, containerSlot(ContainerSlotType.ENCHANTING_MATERIAL, 15)));
    }

    // The player has a grindstone open with a bow of power II and curse of binding in its input slot, slot 16 of the UI container.
    // With mitigations off, the client first claims that the grindstone makes a shield, then that the bow keeps power II. Then it takes the bow with only the curse into inventory slot 2.
    @Test
    void grindsTheItemInTheInputSlot() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.openWith(session, player, ContainerType.GRINDSTONE, Map.of(16, enchanted(item(BOW, 1, 5), POWER, 2, BINDING, 1)));

        this.assertForged(session, player, grind(-21, enchanted(item(SHIELD, 1, 0), BINDING, 1)));
        this.assertForged(session, player, grind(-23, enchanted(item(BOW, 1, 0), POWER, 2, BINDING, 1)));
        assertEquals(List.of(), this.violationsOf(player, grind(-25, enchanted(item(BOW, 1, 0), BINDING, 1))));
        assertEquals("minecraft:bow x1 [27:1]", onLoop(session, () -> describeWithEnchantments(player.compensatedInventory.inventoryContainer.get(2).getData())));
        assertTrue(onLoop(session, () -> player.compensatedInventory.playerUIContainer.get(16).isEmpty()));
        this.assertNothingFailed();
    }

    // The player has a grindstone open with an enchanted book in its additional slot only, slot 17 of the UI container.
    // With mitigations off, the client first claims that the grindstone makes an enchanted book, then takes the plain book into inventory slot 2.
    @Test
    void grindsAnEnchantedBookIntoABook() throws Exception {
        this.server.items = itemsWith(BOOK, ENCHANTED_BOOK);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.openWith(session, player, ContainerType.GRINDSTONE, Map.of(17, enchanted(item(ENCHANTED_BOOK, 1, 5), DEPTH_STRIDER, 3)));

        ItemStackRequestSlotData additional = containerSlot(ContainerSlotType.GRINDSTONE_ADDITIONAL, 17);
        this.assertForged(session, player, request(-21, new CraftGrindstoneAction(5, 1, 0), new CraftResultsDeprecatedAction(new ItemData[]{item(ENCHANTED_BOOK, 1, 0)}, 1),
                new ConsumeAction(1, additional), new TakeAction(1, CREATED_OUTPUT, slotData(2, 0))));
        assertEquals(List.of(), this.violationsOf(player, request(-23, new CraftGrindstoneAction(5, 1, 0), new CraftResultsDeprecatedAction(new ItemData[]{item(BOOK, 1, 0)}, 1),
                new ConsumeAction(1, additional), new TakeAction(1, CREATED_OUTPUT, slotData(2, 0)))));
        assertEquals("minecraft:book x1 []", onLoop(session, () -> describeWithEnchantments(player.compensatedInventory.inventoryContainer.get(2).getData())));
        this.assertNothingFailed();
    }

    // The player has a grindstone open with a trimmed bow of power II in its additional slot only, slot 17 of the UI container. With mitigations off, the client takes the bow without power
    // into inventory slot 2, as the client looks for a trim only in the input slot. Then the server puts two enchanted books in the grindstone, and the client claims that they make
    // an enchanted book without enchantments.
    @Test
    void grindsATrimmedItemInTheAdditionalSlotButNotTwoBooks() throws Exception {
        this.server.items = itemsWith(BOOK, ENCHANTED_BOOK);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        ItemData powered = enchanted(item(BOW, 1, 5), POWER, 2);
        NbtMap trim = NbtMap.builder().putString("Material", "iron").putString("Pattern", "coast").build();
        this.openWith(session, player, ContainerType.GRINDSTONE, Map.of(17, powered.toBuilder().tag(powered.getTag().toBuilder().putCompound("Trim", trim).build()).build()));

        ItemStackRequestSlotData input = containerSlot(ContainerSlotType.GRINDSTONE_INPUT, 16);
        ItemStackRequestSlotData additional = containerSlot(ContainerSlotType.GRINDSTONE_ADDITIONAL, 17);
        assertEquals(List.of(), this.violationsOf(player, request(-21, new CraftGrindstoneAction(5, 1, 0), new CraftResultsDeprecatedAction(new ItemData[]{item(BOW, 1, 0)}, 1),
                new ConsumeAction(1, additional), new TakeAction(1, CREATED_OUTPUT, slotData(2, 0)))));
        assertEquals("minecraft:bow x1 []", onLoop(session, () -> describeWithEnchantments(player.compensatedInventory.inventoryContainer.get(2).getData())));
        this.accept(session, player, -21, ContainerSlotType.HOTBAR_AND_INVENTORY, 2, 1, 20);

        this.openWith(session, player, ContainerType.GRINDSTONE, Map.of(16, enchanted(item(ENCHANTED_BOOK, 1, 6), DEPTH_STRIDER, 3), 17, enchanted(item(ENCHANTED_BOOK, 1, 7), DEPTH_STRIDER, 3)));
        this.assertForged(session, player, request(-23, new CraftGrindstoneAction(6, 1, 0), new CraftResultsDeprecatedAction(new ItemData[]{item(ENCHANTED_BOOK, 1, 0)}, 1),
                new ConsumeAction(1, input), new ConsumeAction(1, additional), new TakeAction(1, CREATED_OUTPUT, slotData(3, 0))));
        this.assertNothingFailed();
    }

    // The request of the client's GrindstoneContainerManagerController for the bow of stack network ID 5, which claims this result, and the take of the result into inventory slot 2.
    private static ItemStackRequestPacket grind(int requestId, ItemData result) {
        return request(requestId, new CraftGrindstoneAction(5, 1, 0), new CraftResultsDeprecatedAction(new ItemData[]{result}, 1), new ConsumeAction(1, containerSlot(ContainerSlotType.GRINDSTONE_INPUT, 16)),
                new TakeAction(1, CREATED_OUTPUT, slotData(2, 0)));
    }

    // The player has a loom open with 2 banners in its input slot, slot 9 of the UI container, and a stone for dye in slot 10.
    // With mitigations off, the client first claims that the loom makes 2 banners of one craft, then a banner with depth strider. Then it takes the one banner it makes into inventory slot 2.
    @Test
    void weavesAPatternOntoOneBanner() throws Exception {
        this.server.items = itemsWith(BANNER);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.openWith(session, player, ContainerType.LOOM, Map.of(9, item(BANNER, 2, 5), 10, this.stones(1, 6)));

        this.assertForged(session, player, weave(-21, item(BANNER, 2, 0)));
        this.assertForged(session, player, weave(-23, enchanted(item(BANNER, 1, 0), DEPTH_STRIDER, 3)));
        assertEquals(List.of(), this.violationsOf(player, weave(-25, item(BANNER, 1, 0))));
        assertEquals(List.of("minecraft:banner x1", "minecraft:banner x1"), onLoop(session, () -> List.of(describe(player.compensatedInventory.inventoryContainer.get(2).getData()),
                describe(player.compensatedInventory.playerUIContainer.get(9).getData()))));
        this.assertNothingFailed();
    }

    // The request of the client's LoomContainerManagerController for one craft, which claims this result and takes it into inventory slot 2.
    private static ItemStackRequestPacket weave(int requestId, ItemData result) {
        return request(requestId, new CraftLoomAction("bo", 1), new CraftResultsDeprecatedAction(new ItemData[]{result}, 1), new ConsumeAction(1, containerSlot(ContainerSlotType.LOOM_INPUT, 9)),
                new ConsumeAction(1, containerSlot(ContainerSlotType.LOOM_DYE, 10)), new TakeAction(result.getCount(), CREATED_OUTPUT, slotData(2, 0)));
    }

    // The player has the recipe that smiths a bow with an elytra for template and a stone into a shield, and a smithing table open with those items in slots 51 to 53 of the UI container;
    // the bow has depth strider III. With mitigations off, the client first claims that the recipe makes a bucket, then a shield that also has riptide III.
    // Then it takes the shield, which keeps the bow's depth strider, into inventory slot 2.
    @Test
    void smithsATransformRecipe() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        this.sendCraftingData(this.craftingData(true, List.of(SmithingTransformRecipeData.of("shield_of_a_bow", ingredient(ELYTRA), ingredient(BOW), ingredient(STONE), item(SHIELD, 1, 0), "smithing_table", 11))));
        this.openWith(session, player, ContainerType.SMITHING_TABLE, Map.of(51, enchanted(item(BOW, 1, 5), DEPTH_STRIDER, 3), 52, this.stones(1, 6), 53, item(ELYTRA, 1, 7)));

        this.assertForged(session, player, smith(-21, 11, enchanted(item(BUCKET, 1, 0), DEPTH_STRIDER, 3)));
        this.assertForged(session, player, smith(-23, 11, enchanted(item(SHIELD, 1, 0), DEPTH_STRIDER, 3, RIPTIDE, 3)));
        assertEquals(List.of(), this.violationsOf(player, smith(-25, 11, enchanted(item(SHIELD, 1, 0), DEPTH_STRIDER, 3))));
        assertEquals("minecraft:shield x1 [7:3]", onLoop(session, () -> describeWithEnchantments(player.compensatedInventory.inventoryContainer.get(2).getData())));
        this.assertNothingFailed();
    }

    // The player has a trim recipe whose ingredients are tags, TrimData that names the elytra a template of the dune and then the coast pattern and stone an addition of the
    // iron and then the gold material, and a smithing table open with a bow, a stone and an elytra in slots 51 to 53 of the UI container. With mitigations off, the client
    // first claims that the trim makes a shield, then a bow with depth strider. Then it takes the bow, trimmed as the client's registries keep the TrimData, with iron in the
    // coast pattern, into inventory slot 2.
    @Test
    void smithsATrimRecipe() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readyToTrim(session, player, Map.of(51, item(BOW, 1, 5), 52, this.stones(1, 6), 53, item(ELYTRA, 1, 7)));

        this.assertForged(session, player, smith(-21, 12, item(SHIELD, 1, 0)));
        this.assertForged(session, player, smith(-23, 12, enchanted(item(BOW, 1, 0), DEPTH_STRIDER, 3)));
        assertEquals(List.of(), this.violationsOf(player, smith(-25, 12, item(BOW, 1, 0))));
        assertEquals(List.of("minecraft:bow x1 []", COAST_IRON.toString()), onLoop(session, () -> {
            ItemData bow = player.compensatedInventory.inventoryContainer.get(2).getData();
            return List.of(describeWithEnchantments(bow), String.valueOf(bow.getTag().getCompound("Trim")));
        }));
        this.assertNothingFailed();
    }

    // As above, with leather boots with depth strider, and the server accepts the craft. Then the client holds the trimmed boots and clicks the air with them, and Boar
    // wears them.
    @Test
    void wearsTrimmedBoots() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        ItemData boots = enchanted(item(LEATHER_BOOTS, 1, 5), DEPTH_STRIDER, 3);
        this.readyToTrim(session, player, Map.of(51, boots, 52, this.stones(1, 6), 53, item(ELYTRA, 1, 7)));
        assertEquals(List.of(), this.violationsOf(player, smith(-21, 12, boots)));
        this.respond(-21, new ItemStackResponseSlot(2, 2, 1, 9, "", 0, ""));
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());
        ItemData trimmed = boots.toBuilder().usingNetId(false).netId(0).tag(boots.getTag().toBuilder().putCompound("Trim", COAST_IRON).build()).build();
        this.client.session.get().sendPacket(hold(2));
        this.client.session.get().sendPacket(this.clickAir(2, trimmed));
        this.client.session.get().sendPacket(hold(2));
        awaitOnLoop(session, () -> !player.compensatedInventory.armorContainer.get(3).isEmpty());
        assertEquals(List.of("minecraft:leather_boots x1 [7:3]", COAST_IRON.toString()), onLoop(session, () -> {
            ItemData feet = player.compensatedInventory.armorContainer.get(3).getData();
            return List.of(describeWithEnchantments(feet), String.valueOf(feet.getTag().getCompound("Trim")));
        }));
        this.assertNothingFailed();
    }

    // The trim of the coast pattern and the iron material, as the client builds it
    private static final NbtMap COAST_IRON = NbtMap.builder().putString("Material", "iron").putString("Pattern", "coast").build();

    // Sends the trim recipe and TrimData of the test above, and opens a smithing table with these items in these slots of the UI container.
    private void readyToTrim(Session session, BoarPlayer player, Map<Integer, ItemData> uiItems) throws Exception {
        this.readItemsOnTheClient();
        this.sendCraftingData(this.craftingData(true, List.of(SmithingTrimRecipeData.of("trim", new ItemDescriptorWithCount(new ItemTagDescriptor("minecraft:trimmable_armors"), 1),
                new ItemDescriptorWithCount(new ItemTagDescriptor("minecraft:trim_materials"), 1), new ItemDescriptorWithCount(new ItemTagDescriptor("minecraft:trim_templates"), 1), "smithing_table", 12))));
        TrimDataPacket trims = new TrimDataPacket();
        trims.getPatterns().add(new TrimPattern("minecraft:elytra", "dune"));
        trims.getPatterns().add(new TrimPattern("minecraft:elytra", "coast"));
        trims.getMaterials().add(new TrimMaterial("iron", "§i", "minecraft:stone"));
        trims.getMaterials().add(new TrimMaterial("gold", "§p", "minecraft:stone"));
        this.server.send(trims);
        this.server.send(new Flush());
        this.answerLatencyAfter(TrimDataPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.getTrimPatterns().isEmpty());
        this.openWith(session, player, ContainerType.SMITHING_TABLE, uiItems);
    }

    // The request of the client's SmithingTableContainerManagerController::_createCraftItem for this recipe, which claims this result, and the take of the result into inventory slot 2.
    private static ItemStackRequestPacket smith(int requestId, int netId, ItemData result) {
        return request(requestId, new CraftRecipeAction(netId, 1), new CraftResultsDeprecatedAction(new ItemData[]{result}, 1), new ConsumeAction(1, containerSlot(ContainerSlotType.SMITHING_TABLE_TEMPLATE, 53)),
                new ConsumeAction(1, containerSlot(ContainerSlotType.SMITHING_TABLE_INPUT, 51)), new ConsumeAction(1, containerSlot(ContainerSlotType.SMITHING_TABLE_MATERIAL, 52)), new TakeAction(1, CREATED_OUTPUT, slotData(2, 0)));
    }

    // The player has a stonecutter recipe that makes 2 buckets of a stone, and a stonecutter open with 3 stone in its input slot, slot 3 of the UI container.
    // With mitigations off, the client first takes 3 buckets of one craft, then crafts twice and takes the 4 buckets into inventory slot 2. The client sends no results of its own.
    @Test
    void cutsAStoneTwice() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        this.sendCraftingData(this.craftingData(true, List.of(ShapelessRecipeData.shapeless("buckets", List.of(ingredient(STONE)), List.of(item(BUCKET, 2, 0)), new UUID(0, 13), "stonecutter", 0, 13,
                RecipeUnlockingRequirement.INVALID))));
        this.openWith(session, player, ContainerType.STONECUTTER, Map.of(3, this.stones(3, 5)));

        this.assertForged(session, player, request(-21, new CraftRecipeAction(13, 1), new ConsumeAction(1, containerSlot(ContainerSlotType.STONECUTTER_INPUT, 3)), new TakeAction(3, CREATED_OUTPUT, slotData(2, 0))));
        assertEquals(List.of(), this.violationsOf(player, request(-23, new CraftRecipeAction(13, 2), new ConsumeAction(2, containerSlot(ContainerSlotType.STONECUTTER_INPUT, 3)), new TakeAction(4, CREATED_OUTPUT, slotData(2, 0)))));
        assertEquals(List.of("minecraft:bucket x4", "minecraft:stone x1"), onLoop(session, () -> List.of(describe(player.compensatedInventory.inventoryContainer.get(2).getData()),
                describe(player.compensatedInventory.playerUIContainer.get(3).getData()))));
        this.assertNothingFailed();
    }

    // The player trades with an offer of a bucket for 2 stone, with 2 stone in the trade's first slot, slot 4 of the UI container.
    // With mitigations off, the client first claims that the trade makes 2 buckets, then a bucket with depth strider. Then it trades and takes the bucket into inventory slot 2.
    @Test
    void tradesForTheItemOfTheOffer() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.openTheTrade(session, player, offers(offer(9, 0, 10)), Map.of(4, this.stones(2, 5)));

        this.assertForged(session, player, trade(-21, 9, 1, item(BUCKET, 2, 0)));
        this.assertForged(session, player, trade(-23, 9, 1, enchanted(item(BUCKET, 1, 0), DEPTH_STRIDER, 3)));
        assertEquals(List.of(), this.violationsOf(player, trade(-25, 9, 1, item(BUCKET, 1, 0))));
        assertEquals("minecraft:bucket x1 []", onLoop(session, () -> describeWithEnchantments(player.compensatedInventory.inventoryContainer.get(2).getData())));
        this.assertNothingFailed();
    }

    // The player trades with the offer of a bucket for 2 stone, with one that is used up, and with one used 9 of 10 times, with 4 stone in the trade's first slot.
    // With mitigations off, the client first trades 10 times for the 4 stone, then trades with the used up offer, then twice with the offer used 9 times,
    // then 3 times for the 4 stone. Then it trades twice and takes the 2 buckets into inventory slot 2.
    @Test
    void tradesSeveralTimesButNotWithAUsedUpOffer() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.openTheTrade(session, player, offers(offer(9, 0, 10), offer(10, 3, 3), offer(11, 9, 10)), Map.of(4, this.stones(4, 5)));

        this.assertForged(session, player, trade(-21, 9, 10, 4, item(BUCKET, 10, 0)));
        this.assertForged(session, player, trade(-23, 10, 1, 2, item(BUCKET, 1, 0)));
        this.assertForged(session, player, trade(-25, 11, 2, 4, item(BUCKET, 2, 0)));
        this.assertForged(session, player, trade(-27, 9, 3, 4, item(BUCKET, 3, 0)));
        assertEquals(List.of(), this.violationsOf(player, trade(-29, 9, 2, item(BUCKET, 2, 0))));
        assertEquals("minecraft:bucket x2", onLoop(session, () -> describe(player.compensatedInventory.inventoryContainer.get(2).getData())));
        this.assertNothingFailed();
    }

    // The player trades with offer 9, with 2 stone in the trade's first slot, and the server sends a new UpdateTrade with offer 11 only, which the client answers.
    // With mitigations off, the client first trades with offer 9, then with offer 11, and takes the bucket into inventory slot 2.
    @Test
    void tradesWithTheOffersOfANewUpdateTrade() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.openTheTrade(session, player, offers(offer(9, 0, 10)), Map.of(4, this.stones(2, 5)));
        this.openTheTrade(session, player, offers(offer(11, 0, 10)), Map.of(4, this.stones(2, 6)));

        this.assertForged(session, player, trade(-21, 9, 1, item(BUCKET, 1, 0)));
        assertEquals(List.of(), this.violationsOf(player, trade(-23, 11, 1, item(BUCKET, 1, 0))));
        assertEquals("minecraft:bucket x1", onLoop(session, () -> describe(player.compensatedInventory.inventoryContainer.get(2).getData())));
        this.assertNothingFailed();
    }

    // An offer with this network ID of a bucket for 2 stone, used this many times of these.
    private static NbtMap offer(int netId, int uses, int maxUses) {
        return NbtMap.builder().putCompound("buyA", NbtMap.builder().putString("Name", "minecraft:stone").putByte("Count", (byte) 2).putShort("Damage", (short) 0).build())
                .putCompound("sell", NbtMap.builder().putString("Name", "minecraft:bucket").putByte("Count", (byte) 1).putShort("Damage", (short) 0).build())
                .putInt("netId", netId).putInt("uses", uses).putInt("maxUses", maxUses).putInt("tier", 0).build();
    }

    private static NbtMap offers(NbtMap... offers) {
        return NbtMap.builder().putList("Recipes", NbtType.COMPOUND, offers).build();
    }

    // The request of the client's Trade2ContainerManagerController::_createTradeItem for this many trades of this offer, which claims this result and takes it into inventory slot 2.
    private static ItemStackRequestPacket trade(int requestId, int netId, int trades, ItemData result) {
        return trade(requestId, netId, trades, 2 * trades, result);
    }

    // As above, with this many stone taken from the trade's first slot.
    private static ItemStackRequestPacket trade(int requestId, int netId, int trades, int consumed, ItemData result) {
        return request(requestId, new CraftRecipeAction(netId, trades), new CraftResultsDeprecatedAction(new ItemData[]{result}, 1),
                new ConsumeAction(consumed, containerSlot(ContainerSlotType.TRADE2_INGREDIENT_1, 4)), new TakeAction(result.getCount(), CREATED_OUTPUT, slotData(2, 0)));
    }

    // The player has an anvil open with a bow in its input slot, slot 1 of the UI container, and a stone for material in slot 2.
    // With mitigations off, the client first takes 2 bows from the created output with recipe network ID 1, which the client reads only for a map. Then it renames the bow and takes it
    // into inventory slot 2. The client sends no results of its own.
    @Test
    void renamesTheItemInTheAnvil() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.openWith(session, player, ContainerType.ANVIL, Map.of(1, item(BOW, 1, 5), 2, this.stones(1, 6)));

        this.assertForged(session, player, anvil(-21, 1, 2, 2));
        assertEquals(List.of(), this.violationsOf(player, anvil(-23, 0, 1, 2)));
        assertEquals("minecraft:bow x1", onLoop(session, () -> describe(player.compensatedInventory.inventoryContainer.get(2).getData())));
        this.assertNothingFailed();
    }

    // The player has an anvil open with leather boots in its input slot and a book of depth strider III for material.
    // With mitigations off, the client combines them and takes the boots, which Boar models with depth strider III, into inventory slot 2.
    @Test
    void combinesABookOntoTheItemInTheAnvil() throws Exception {
        this.server.items = itemsWith(ENCHANTED_BOOK);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.openWith(session, player, ContainerType.ANVIL, Map.of(1, item(LEATHER_BOOTS, 1, 5), 2, enchanted(item(ENCHANTED_BOOK, 1, 6), DEPTH_STRIDER, 3)));

        assertEquals(List.of(), this.violationsOf(player, anvil(-21, 0, 1, 2)));
        assertEquals("minecraft:leather_boots x1 [7:3]", onLoop(session, () -> describeWithEnchantments(player.compensatedInventory.inventoryContainer.get(2).getData())));
        this.assertNothingFailed();
    }

    // The player has an anvil open five times, each with an item in its input slot and an enchanted item for material: a trident of loyalty III with a book of riptide III,
    // leather leggings of swift sneak III with a book of swift sneak III, a trident of riptide III with a book of riptide III, a trident of loyalty III with leather leggings
    // of swift sneak III, and leather boots with a bow of depth strider III. With mitigations off, the client combines each and takes the result into inventory slots 2 to 6:
    // riptide does not go with loyalty, a level at its highest stays, and only the same item or a book gives its enchantments.
    @Test
    void combinesEnchantmentsAsTheClientDoes() throws Exception {
        this.server.items = itemsWith(TRIDENT, ENCHANTED_BOOK);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        List<List<ItemData>> combines = List.of(List.of(enchanted(item(TRIDENT, 1, 5), LOYALTY, 3), enchanted(item(ENCHANTED_BOOK, 1, 6), RIPTIDE, 3)),
                List.of(enchanted(item(LEATHER_LEGGINGS, 1, 7), SWIFT_SNEAK, 3), enchanted(item(ENCHANTED_BOOK, 1, 8), SWIFT_SNEAK, 3)),
                List.of(enchanted(item(TRIDENT, 1, 9), RIPTIDE, 3), enchanted(item(ENCHANTED_BOOK, 1, 10), RIPTIDE, 3)),
                List.of(enchanted(item(TRIDENT, 1, 11), LOYALTY, 3), enchanted(item(LEATHER_LEGGINGS, 1, 12), SWIFT_SNEAK, 3)),
                List.of(item(LEATHER_BOOTS, 1, 13), enchanted(item(BOW, 1, 14), DEPTH_STRIDER, 3)));
        for (int i = 0; i < combines.size(); i++) {
            this.openWith(session, player, ContainerType.ANVIL, Map.of(1, combines.get(i).get(0), 2, combines.get(i).get(1)));
            assertEquals(List.of(), this.violationsOf(player, anvil(-21 - 2 * i, 0, 1, 2 + i)));
            this.accept(session, player, -21 - 2 * i, ContainerSlotType.HOTBAR_AND_INVENTORY, 2 + i, 1, 20 + i);
        }
        assertEquals(List.of("minecraft:trident x1 [31:3]", "minecraft:leather_leggings x1 [37:3]", "minecraft:trident x1 [30:3]", "minecraft:trident x1 [31:3]", "minecraft:leather_boots x1 []"),
                onLoop(session, () -> IntStream.range(2, 7).mapToObj(slot -> describeWithEnchantments(player.compensatedInventory.inventoryContainer.get(slot).getData())).toList()));
        this.assertNothingFailed();
    }

    // The player has an anvil open four times with Depth Strider boots in its input slot and material slot, slots 1 and 2 of the UI container. With mitigations off, the
    // client combines boots of RepairCost 1 and 3, renames boots Fast, combines boots named Fast and sends no name, and sends no name for boots named Fast alone, taking each
    // result into inventory slots 2 to 5. Boar's boots have what the anvil writes: twice the higher RepairCost plus 1 after a combine, the input's after a rename alone, and
    // the new name or none.
    @Test
    void writesTheRepairCostAndTheNameOfTheAnvil() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        NbtMap fast = NbtMap.builder().putString("Name", "Fast").build();
        NbtMap named = depthStriderBoots().getTag().toBuilder().putCompound("display", fast).putInt("RepairCost", 1).build();
        List<Map<Integer, ItemData>> anvils = List.of(Map.of(1, withRepairCost(depthStriderBoots(), 1), 2, withRepairCost(depthStriderBoots(), 3)), Map.of(1, depthStriderBoots(), 2, ItemData.AIR),
                Map.of(1, depthStriderBoots().toBuilder().tag(named).build(), 2, depthStriderBoots()), Map.of(1, depthStriderBoots().toBuilder().tag(named).build(), 2, ItemData.AIR));
        List<ItemStackRequestPacket> requests = List.of(anvilCraft(-21, true, 2), anvilCraft(-23, false, 3, "Fast"), anvilCraft(-25, true, 4), anvilCraft(-27, false, 5));
        List<NbtMap> results = new ArrayList<>();
        for (int i = 0; i < anvils.size(); i++) {
            this.openWith(session, player, ContainerType.ANVIL, anvils.get(i));
            assertEquals(List.of(), this.violationsOf(player, requests.get(i)));
            int slot = 2 + i;
            results.add(onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(slot).getData().getTag()));
            this.accept(session, player, requests.get(i).getRequests().get(0).getRequestId(), ContainerSlotType.HOTBAR_AND_INVENTORY, slot, 1, 20 + i);
        }
        NbtMap boots = depthStriderBoots().getTag();
        assertEquals(List.of(boots.toBuilder().putInt("RepairCost", 7).build(), boots.toBuilder().putCompound("display", fast).putInt("RepairCost", 0).build(),
                boots.toBuilder().putInt("RepairCost", 3).build(), boots.toBuilder().putInt("RepairCost", 1).build()), results);
        this.assertNothingFailed();
    }

    // The player has an anvil open with Depth Strider boots in its input slot, slot 1 of the UI container, and renames them Fast into inventory slot 2. The server accepts the
    // request and answers with the name Fast! and the filtered name F***, which the client puts on the boots (SparseContainerClient::tryPushSlotPrediction), and Boar does too.
    @Test
    void takesTheServersNameForAnAnvilResult() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.openWith(session, player, ContainerType.ANVIL, Map.of(1, depthStriderBoots()));
        ItemStackRequestPacket request = anvilCraft(-21, false, 2, "Fast");
        assertEquals(List.of(), this.violationsOf(player, request));
        this.respond(-21, new ItemStackResponseSlot(2, 2, 1, 9, "Fast!", 0, "F***"));
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());
        assertEquals(depthStriderBoots().getTag().toBuilder().putCompound("display", NbtMap.builder().putString("Name", "Fast!").putString("FilteredName", "F***").build())
                .putInt("RepairCost", 0).build(), onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(2).getData().getTag()));
        this.assertNothingFailed();
    }

    // The player has 64 stone named Old, filtered O**, in slot 0, 64 stone in slot 2, and its inventory open. The client moves the named stack to slot 1, and the server
    // accepts the request naming slot 1 New with no filtered name, and slot 2 New too. The client puts the name on the stack it predicted in slot 1, without the filtered
    // name, and does not name the stack in slot 2, which the request did not predict; Boar takes only the stack network ID there.
    @Test
    void takesTheResponsesNameOnlyForAPredictedSlot() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        ItemData named = this.stones(64, 1).toBuilder().tag(NbtMap.builder().putCompound("display", NbtMap.builder().putString("Name", "Old").putString("FilteredName", "O**").build()).build()).build();
        this.readItemsOnTheClient();
        List<ItemData> inventory = new ArrayList<>(Collections.nCopies(36, ItemData.AIR));
        inventory.set(0, named);
        inventory.set(2, this.stones(64, 2));
        InventoryContentPacket content = new InventoryContentPacket();
        content.setContainerId(ContainerId.INVENTORY);
        content.setContents(inventory);
        this.server.send(content);
        this.server.send(new Flush());
        this.answerLatencyAfter(InventoryContentPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.inventoryContainer.get(2).isEmpty());
        this.openTheInventory(session, player);
        this.client.session.get().sendPacket(request(-3, new PlaceAction(64, slotData(0, 1), slotData(1, 0))));
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The request.
        }
        this.respond(-3, new ItemStackResponseSlot(1, 1, 64, 3, "New", 0, ""), new ItemStackResponseSlot(2, 2, 64, 4, "New", 0, ""));
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());
        assertEquals(List.of(String.valueOf(NbtMap.builder().putCompound("display", NbtMap.builder().putString("Name", "New").build()).build()), "null", 4),
                onLoop(session, () -> List.of(String.valueOf(player.compensatedInventory.inventoryContainer.get(1).getData().getTag()),
                        String.valueOf(player.compensatedInventory.inventoryContainer.get(2).getData().getTag()), player.compensatedInventory.inventoryContainer.get(2).getData().getNetId())));
        this.assertNothingFailed();
    }

    private static ItemData withRepairCost(ItemData item, int repairCost) {
        return item.toBuilder().tag(item.getTag().toBuilder().putInt("RepairCost", repairCost).build()).build();
    }

    // The player has an anvil open with two pairs of Depth Strider boots, combines them and the server accepts. Then the client clicks the air with the result, claiming it
    // with the RepairCost of 1 the anvil writes, and Boar wears it.
    @Test
    void wearsBootsCombinedInTheAnvil() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        NbtMap combined = depthStriderBoots().getTag().toBuilder().putInt("RepairCost", 1).build();
        assertEquals(combined, this.clickTheAirWithTheAnvilsResult(session, player, Map.of(1, depthStriderBoots(), 2, depthStriderBoots()), anvilCraft(-21, true, 2),
                depthStriderBoots().toBuilder().tag(combined).build()));
        this.assertNothingFailed();
    }

    // The player has an anvil open with Depth Strider boots, renames them Fast and the server accepts. Then the client clicks the air with the result, claiming it with the
    // name and the RepairCost of 0 the anvil writes, and Boar wears it.
    @Test
    void wearsBootsRenamedInTheAnvil() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        NbtMap renamed = depthStriderBoots().getTag().toBuilder().putCompound("display", NbtMap.builder().putString("Name", "Fast").build()).putInt("RepairCost", 0).build();
        assertEquals(renamed, this.clickTheAirWithTheAnvilsResult(session, player, Map.of(1, depthStriderBoots()), anvilCraft(-21, false, 2, "Fast"),
                depthStriderBoots().toBuilder().tag(renamed).build()));
        this.assertNothingFailed();
    }

    // As in the combine above, with the client claiming the boots without the RepairCost the anvil writes. Boar does not wear them.
    @Test
    void wearsNothingForCombinedBootsClaimedWithoutTheirRepairCost() throws Exception {
        this.assertNothingWornAfterTheAnvil(Map.of(1, depthStriderBoots(), 2, depthStriderBoots()), anvilCraft(-21, true, 2), depthStriderBoots().getTag());
    }

    // As above, with the client claiming a RepairCost of 3.
    @Test
    void wearsNothingForCombinedBootsClaimedWithAnotherRepairCost() throws Exception {
        this.assertNothingWornAfterTheAnvil(Map.of(1, depthStriderBoots(), 2, depthStriderBoots()), anvilCraft(-21, true, 2),
                depthStriderBoots().getTag().toBuilder().putInt("RepairCost", 3).build());
    }

    // As in the rename above, with the client claiming the boots without the name and the RepairCost the anvil writes. Boar does not wear them.
    @Test
    void wearsNothingForRenamedBootsClaimedWithoutTheirName() throws Exception {
        this.assertNothingWornAfterTheAnvil(Map.of(1, depthStriderBoots()), anvilCraft(-21, false, 2, "Fast"), depthStriderBoots().getTag());
    }

    // As above, with the client claiming the boots named Slow.
    @Test
    void wearsNothingForRenamedBootsClaimedWithAnotherName() throws Exception {
        this.assertNothingWornAfterTheAnvil(Map.of(1, depthStriderBoots()), anvilCraft(-21, false, 2, "Fast"),
                depthStriderBoots().getTag().toBuilder().putCompound("display", NbtMap.builder().putString("Name", "Slow").build()).putInt("RepairCost", 0).build());
    }

    // As in the rename above, but the server answers with the name Fast! and the filtered name F***, which the client puts on the boots. The client claims them so, and Boar
    // wears them.
    @Test
    void wearsBootsRenamedInTheAnvilWithTheServersName() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        NbtMap renamed = depthStriderBoots().getTag().toBuilder().putCompound("display", NbtMap.builder().putString("Name", "Fast!").putString("FilteredName", "F***").build())
                .putInt("RepairCost", 0).build();
        assertEquals(renamed, this.clickTheAirWithTheAnvilsResult(session, player, Map.of(1, depthStriderBoots()), anvilCraft(-21, false, 2, "Fast"), "Fast!", "F***",
                depthStriderBoots().toBuilder().tag(renamed).build()));
        this.assertNothingFailed();
    }

    // As above, with the client claiming the boots with the name it asked for, not the server's. Boar does not wear them.
    @Test
    void wearsNothingForBootsRenamedInTheAnvilClaimedWithoutTheServersName() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        NbtMap asked = depthStriderBoots().getTag().toBuilder().putCompound("display", NbtMap.builder().putString("Name", "Fast").build()).putInt("RepairCost", 0).build();
        assertNull(this.clickTheAirWithTheAnvilsResult(session, player, Map.of(1, depthStriderBoots()), anvilCraft(-21, false, 2, "Fast"), "Fast!", "F***",
                depthStriderBoots().toBuilder().tag(asked).build()));
        this.assertNothingFailed();
    }

    private void assertNothingWornAfterTheAnvil(Map<Integer, ItemData> uiItems, ItemStackRequestPacket request, NbtMap claimed) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        assertNull(this.clickTheAirWithTheAnvilsResult(session, player, uiItems, request, depthStriderBoots().toBuilder().tag(claimed).build()));
        this.assertNothingFailed();
    }

    // The player has an anvil open with these items in its input and material slots, slots 1 and 2 of the UI container, and the client makes this request, which the server
    // accepts. Then the client clicks the air with the result in hotbar slot 2, claiming this item. Returns the tag of the item Boar wears on the feet, or null for none.
    private NbtMap clickTheAirWithTheAnvilsResult(Session session, BoarPlayer player, Map<Integer, ItemData> uiItems, ItemStackRequestPacket request, ItemData claimed) throws Exception {
        return this.clickTheAirWithTheAnvilsResult(session, player, uiItems, request, "", "", claimed);
    }

    // As above, with the server answering with this name and filtered name, or none when empty.
    private NbtMap clickTheAirWithTheAnvilsResult(Session session, BoarPlayer player, Map<Integer, ItemData> uiItems, ItemStackRequestPacket request, String name, String filteredName,
            ItemData claimed) throws Exception {
        this.openWith(session, player, ContainerType.ANVIL, uiItems);
        assertEquals(List.of(), this.violationsOf(player, request));
        this.respond(request.getRequests().get(0).getRequestId(), new ItemStackResponseSlot(2, 2, 1, 9, name, 0, filteredName));
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());
        this.client.session.get().sendPacket(hold(2));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The client's other packets.
        }
        this.client.session.get().sendPacket(this.clickAir(2, claimed.toBuilder().usingNetId(false).netId(0).build()));
        this.client.session.get().sendPacket(hold(2));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The click.
        }
        return onLoop(session, () -> player.compensatedInventory.armorContainer.get(3).isEmpty() ? null : player.compensatedInventory.armorContainer.get(3).getData().getTag());
    }

    // The request of the client's AnvilContainerManagerController::_createCraftItem, with a material or none, which takes the result into this inventory slot, with this name
    // or none as the request's string (ItemStackRequestScope::addRequestToFilterString).
    private static ItemStackRequestPacket anvilCraft(int requestId, boolean material, int into, String... name) {
        List<ItemStackRequestAction> actions = new ArrayList<>(List.of(new CraftRecipeOptionalAction(0, 0)));
        if (material) {
            actions.add(new ConsumeAction(1, containerSlot(ContainerSlotType.ANVIL_MATERIAL, 2)));
        }
        actions.add(new ConsumeAction(1, containerSlot(ContainerSlotType.ANVIL_INPUT, 1)));
        actions.add(new TakeAction(1, CREATED_OUTPUT, slotData(into, 0)));
        ItemStackRequestPacket request = new ItemStackRequestPacket();
        request.getRequests().add(new ItemStackRequest(requestId, actions.toArray(ItemStackRequestAction[]::new), name));
        return request;
    }

    // The request of the client's AnvilContainerManagerController::_createCraftItem with this recipe network ID, which takes this many items into this inventory slot.
    private static ItemStackRequestPacket anvil(int requestId, int netId, int taken, int into) {
        return request(requestId, new CraftRecipeOptionalAction(netId, 0), new ConsumeAction(1, containerSlot(ContainerSlotType.ANVIL_MATERIAL, 2)), new ConsumeAction(1, containerSlot(ContainerSlotType.ANVIL_INPUT, 1)),
                new TakeAction(taken, CREATED_OUTPUT, slotData(into, 0)));
    }

    // The player has a cartography table open with a stone in its input slot, slot 12 of the UI container.
    // With mitigations off, the client renames it and takes the result, which Boar does not know, into inventory slot 2, and the server accepts the request.
    // Then the client moves the result to inventory slot 3, and Boar moves the item it does not know there.
    @Test
    void takesTheCartographyTablesResult() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.takeTheCartographyTablesResult(session, player, 2);

        assertEquals(List.of(), this.violationsOf(player, request(-23, new PlaceAction(1, slotData(2, 20), slotData(3, 0)))));
        assertEquals(List.of(true, true), onLoop(session, () -> List.of(player.compensatedInventory.inventoryContainer.get(2).isEmpty(),
                UnknownItem.is(player.compensatedInventory.inventoryContainer.get(3).getData()))));
        this.assertNothingFailed();
    }

    // The player has a trident of riptide III in inventory slot 3, and takes the cartography table's result into inventory slot 2 as above.
    // With mitigations off, the client swaps the result with the trident: Boar moves the trident to slot 2 and the item it does not know to slot 3.
    @Test
    void swapsTheTridentWithAnItemBoarDoesNotKnow() throws Exception {
        this.server.items = itemsWith(TRIDENT);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 3, enchanted(item(TRIDENT, 1, 9), RIPTIDE, 3));
        this.takeTheCartographyTablesResult(session, player, 2);

        assertEquals(List.of(), this.violationsOf(player, request(-23, new SwapAction(slotData(2, 20), slotData(3, 9)))));
        assertEquals(List.of("minecraft:trident x1 [30:3]", true), onLoop(session, () -> List.of(describeWithEnchantments(player.compensatedInventory.inventoryContainer.get(2).getData()),
                UnknownItem.is(player.compensatedInventory.inventoryContainer.get(3).getData()))));
        this.assertNothingFailed();
    }

    // Opens a cartography table with a stone in its input slot, and the client takes the result into this inventory slot with stack network ID 20, which the server accepts.
    private void takeTheCartographyTablesResult(Session session, BoarPlayer player, int slot) throws Exception {
        this.openWith(session, player, ContainerType.CARTOGRAPHY, Map.of(12, this.stones(1, 5)));
        assertEquals(List.of(), this.violationsOf(player, request(-21, new CraftRecipeOptionalAction(0, 0), new ConsumeAction(1, containerSlot(ContainerSlotType.CARTOGRAPHY_INPUT, 12)),
                new TakeAction(1, CREATED_OUTPUT, slotData(slot, 0)))));
        this.accept(session, player, -21, ContainerSlotType.HOTBAR_AND_INVENTORY, slot, 1, 20);
    }

    // The player has the bucket recipe and a stonecutter recipe that makes 2 buckets of a stone, and takes the cartography table's result into inventory slot 2.
    // With mitigations off, the client moves the result into the 2x2 grid and crafts a bucket of it into inventory slot 4, and the server accepts both. Then it takes the result
    // of a second cartography craft into slot 2, moves it into a stonecutter and cuts it into 2 buckets into slot 5, which the server accepts: the input chooses the recipe,
    // so Boar models an item it does not know.
    @Test
    void craftsFromAnItemBoarDoesNotKnow() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        this.sendCraftingData(this.craftingData(true, List.of(bucketOfAStone(2), ShapelessRecipeData.shapeless("buckets", List.of(ingredient(STONE)), List.of(item(BUCKET, 2, 0)), new UUID(0, 13),
                "stonecutter", 0, 13, RecipeUnlockingRequirement.INVALID))));
        this.takeTheCartographyTablesResult(session, player, 2);
        this.openWith(session, player, ContainerType.INVENTORY, Map.of());
        this.placeTheItemBoarDoesNotKnow(session, player, -23, 2, ContainerSlotType.CRAFTING_INPUT, 28);
        assertEquals(List.of(), this.violationsOf(player, request(-25, new CraftRecipeAction(2, 1), new CraftResultsDeprecatedAction(new ItemData[]{item(BUCKET, 1, 0)}, 1),
                new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 28)), new PlaceAction(1, CREATED_OUTPUT, slotData(4, 0)))));
        this.accept(session, player, -25, ContainerSlotType.HOTBAR_AND_INVENTORY, 4, 1, 21);

        this.takeTheCartographyTablesResult(session, player, 2);
        this.openWith(session, player, ContainerType.STONECUTTER, Map.of());
        this.placeTheItemBoarDoesNotKnow(session, player, -27, 2, ContainerSlotType.STONECUTTER_INPUT, 3);
        assertEquals(List.of(), this.violationsOf(player, request(-29, new CraftRecipeAction(13, 1), new ConsumeAction(1, containerSlot(ContainerSlotType.STONECUTTER_INPUT, 3)),
                new TakeAction(2, CREATED_OUTPUT, slotData(5, 0)))));
        this.accept(session, player, -29, ContainerSlotType.HOTBAR_AND_INVENTORY, 5, 2, 22);
        assertEquals(List.of("minecraft:bucket x1", true), onLoop(session, () -> List.of(describe(player.compensatedInventory.inventoryContainer.get(4).getData()),
                UnknownItem.is(player.compensatedInventory.inventoryContainer.get(5).getData()))));
        this.assertNothingFailed();
    }

    // The player has the transform recipe that smiths a bow with an elytra for template and a stone into a shield, and the shulker box recipe that makes a red shulker box
    // of a white one and a stone. It takes the cartography table's result into inventory slot 2 and moves it into the addition slot of a smithing table with the bow and the elytra.
    // With mitigations off, the client smiths the shield into slot 2. Then it takes a second cartography result into slot 3, moves it into the 2x2 grid with a stone, and crafts
    // the red shulker box into slot 4. An input of each chooses or fills the result, so Boar models an item it does not know.
    @Test
    void craftsAnItemBoarDoesNotKnowWhenAnInputItDoesNotKnowShapesTheResult() throws Exception {
        this.server.items = itemsWith(WHITE_SHULKER_BOX, RED_SHULKER_BOX);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        this.sendCraftingData(this.craftingData(true, List.of(SmithingTransformRecipeData.of("shield_of_a_bow", ingredient(ELYTRA), ingredient(BOW), ingredient(STONE), item(SHIELD, 1, 0), "smithing_table", 11),
                ShapelessRecipeData.shulkerBox("dye_box", List.of(ingredient(WHITE_SHULKER_BOX), ingredient(STONE)), List.of(item(RED_SHULKER_BOX, 1, 0)), new UUID(0, 5), "crafting_table", 0, 5))));
        this.takeTheCartographyTablesResult(session, player, 2);
        this.openWith(session, player, ContainerType.SMITHING_TABLE, Map.of(51, item(BOW, 1, 5), 53, item(ELYTRA, 1, 7)));
        this.placeTheItemBoarDoesNotKnow(session, player, -23, 2, ContainerSlotType.SMITHING_TABLE_MATERIAL, 52);
        assertEquals(List.of(), this.violationsOf(player, smith(-25, 11, item(SHIELD, 1, 0))));
        this.accept(session, player, -25, ContainerSlotType.HOTBAR_AND_INVENTORY, 2, 1, 21);

        this.takeTheCartographyTablesResult(session, player, 3);
        this.openWith(session, player, ContainerType.INVENTORY, Map.of(29, this.stones(1, 8)));
        this.placeTheItemBoarDoesNotKnow(session, player, -27, 3, ContainerSlotType.CRAFTING_INPUT, 28);
        assertEquals(List.of(), this.violationsOf(player, request(-29, new CraftRecipeAction(5, 1), new CraftResultsDeprecatedAction(new ItemData[]{item(RED_SHULKER_BOX, 1, 0)}, 1),
                new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 28)), new ConsumeAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 29)), new PlaceAction(1, CREATED_OUTPUT, slotData(4, 0)))));
        assertEquals(List.of(true, true), onLoop(session, () -> List.of(UnknownItem.is(player.compensatedInventory.inventoryContainer.get(2).getData()),
                UnknownItem.is(player.compensatedInventory.inventoryContainer.get(4).getData()))));
        this.assertNothingFailed();
    }

    // The client places the item Boar does not know, with stack network ID 20, from this inventory slot into this slot, and the server accepts it and names both slots.
    private void placeTheItemBoarDoesNotKnow(Session session, BoarPlayer player, int requestId, int from, ContainerSlotType container, int slot) throws Exception {
        assertEquals(List.of(), this.violationsOf(player, request(requestId, new PlaceAction(1, slotData(from, 20), containerSlot(container, slot)))));
        ItemStackResponsePacket placed = new ItemStackResponsePacket();
        placed.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.OK, requestId, List.of(
                new ItemStackResponseContainer(ContainerSlotType.HOTBAR_AND_INVENTORY, List.of(new ItemStackResponseSlot(from, from, 0, 0, "", 0, "")), new FullContainerName(ContainerSlotType.HOTBAR_AND_INVENTORY, null)),
                new ItemStackResponseContainer(container, List.of(new ItemStackResponseSlot(slot, slot, 1, 20, "", 0, "")), new FullContainerName(container, null)))));
        this.server.send(placed);
        this.server.send(new Flush());
        this.answerLatencyAfter(ItemStackResponsePacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());
    }

    // The player has a trident in inventory slot 3 and takes the cartography table's result into slot 2. Boar sends the client its copy of slot 2, which it does not know,
    // and then its copy of slot 3: the client gets only the trident.
    @Test
    void sendsTheClientNoItemBoarDoesNotKnow() throws Exception {
        this.server.items = itemsWith(TRIDENT);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 3, item(TRIDENT, 1, 9));
        this.takeTheCartographyTablesResult(session, player, 2);
        this.client.received.clear();

        onLoop(session, () -> {
            player.getInventoryAccessor().updateSlot(2);
            player.getInventoryAccessor().updateSlot(3);
            return null;
        });
        InventorySlotPacket slot = this.client.await(InventorySlotPacket.class);
        assertEquals(List.of(3, "minecraft:trident"), List.of(slot.getSlot(), slot.getItem().getDefinition().getIdentifier()));
        this.assertNothingFailed();
    }

    // The player stands on a stone floor with a hole east of its feet and holds the cartography table's result in hotbar slot 0. With mitigations off, the client places a ladder
    // from that slot into the hole, on the side of the floor block under its feet: a ladder does not move a player as stone does, so Boar places nothing.
    @Test
    void placesNoLadderThatAnItemBoarDoesNotKnowClaims() throws Exception {
        this.server.items = itemsWith(LADDER);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standByAHoleHoldingAnItemBoarDoesNotKnow(session, player);
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });

        List<String> violations = this.violationsWhile(player, () -> {
            for (int tick = 1; tick <= 5; tick++) {
                this.answerLatency();
                PlayerAuthInputPacket input = authInput();
                input.setPosition(eyes(feet));
                input.setDelta(Vector3f.from(0, -0.0784F, 0));
                input.setTick(tick);
                this.client.session.get().sendPacket(input);
                Thread.sleep(50);
            }
            InventoryTransactionPacket place = place(feet.sub(0, 1, 0), eyes(feet), item(LADDER, 1, 20));
            place.setBlockFace(5);
            place.setClickPosition(Vector3f.from(1, 0.5F, 0.5F));
            this.client.session.get().sendPacket(place);
            awaitOnLoop(session, () -> RECORDER.received.contains(InventoryTransactionPacket.class));
            return null;
        });
        assertEquals(List.of(), violations);
        assertTrue(onLoop(session, () -> player.compensatedWorld.getBlockState(feet.add(1, -1, 0), 0).isAir()));
        this.assertNothingFailed();
    }

    // Stands the player on a stone floor with a hole east of its feet, holding in hotbar slot 0 the cartography table's result, and gives its feet.
    private Vector3i standByAHoleHoldingAnItemBoarDoesNotKnow(Session session, BoarPlayer player) throws Exception {
        this.readItemsOnTheClient();
        this.takeTheCartographyTablesResult(session, player, 0);
        ContainerClosePacket close = new ContainerClosePacket();
        close.setId((byte) 1);
        close.setType(ContainerType.CARTOGRAPHY);
        this.client.session.get().sendPacket(close);

        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        Vector3i feet = Vector3i.from((chunkX << 4) + 3, 1, (chunkZ << 4) + 5);
        Vector3i hole = feet.add(1, -1, 0);
        int[] blocks = new int[4096];
        Arrays.fill(blocks, this.airRuntimeId);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                blocks[x << 8 | z << 4] = this.stoneRuntimeId;
            }
        }
        blocks[(hole.getX() & 15) << 8 | (hole.getZ() & 15) << 4] = this.airRuntimeId;
        this.sendChunk(chunkX, chunkZ, subChunk(0, blocks));
        awaitOnLoop(session, () -> !player.compensatedWorld.getBlockState(feet.sub(0, 1, 0), 0).isAir());
        this.client.session.get().sendPacket(hold(0));
        awaitOnLoop(session, () -> player.compensatedInventory.heldItemSlot == 0);
        return feet;
    }

    // The player stands on a stone floor with a hole east of its feet and takes the cartography table's result into hotbar slot 0, which it holds. The client places a stone
    // from that slot into the hole and walks east over it before the server sends the block: Boar places the stone the client names.
    @Test
    void bridgesFromAnItemBoarDoesNotKnow() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standByAHoleHoldingAnItemBoarDoesNotKnow(session, player);
        Vector3i hole = feet.add(1, -1, 0);

        List<String> violations = this.violationsWhile(player, () -> {
            int tick = 1;
            for (; tick <= 5; tick++) {
                this.answerLatency();
                PlayerAuthInputPacket input = authInput();
                input.setPosition(eyes(feet));
                input.setDelta(Vector3f.from(0, -0.0784F, 0));
                input.setTick(tick);
                this.client.session.get().sendPacket(input);
                Thread.sleep(50);
            }

            // A click on the east face of the floor under the player's feet fills the hole.
            InventoryTransactionPacket place = place(feet.sub(0, 1, 0), eyes(feet), stones(1, 20));
            place.setBlockFace(5);
            place.setClickPosition(Vector3f.from(1, 0.5F, 0.5F));
            this.client.session.get().sendPacket(place);
            awaitOnLoop(session, () -> RECORDER.received.contains(InventoryTransactionPacket.class));
            assertEquals(this.stoneRuntimeId, onLoop(session, () -> player.gameContent.blocks().fromIntermediary().applyAsInt(player.compensatedWorld.getBlockState(hole, 0).intermediaryId())));

            // Walks east for 15 ticks, then stops with its whole width over the placed block.
            float x = feet.getX() + 0.5F;
            Vec3 velocity = Vec3.ZERO.clone();
            long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
            int last = tick + 15 + 20;
            for (int walked = 0; tick < last; tick++, walked++) {
                boolean walking = walked < 15;
                if (walking) {
                    velocity = velocity.add(MathUtil.getInputVector(new Vec3(0, 0, 0.3F * 0.98F), 0.1F, -90));
                }
                x += velocity.x;
                velocity = velocity.multiply(0.546F, 1, 0.546F);
                this.answerLatency();
                PlayerAuthInputPacket input = authInput();
                input.setRotation(Vector3f.from(0, -90, -90));
                input.setPosition(Vector3f.from(x, feet.getY() + 1.62001F, feet.getZ() + 0.5F));
                if (walking) {
                    input.getInputData().add(PlayerAuthInputData.UP);
                    input.setMotion(Vector2f.from(0, 0.3F));
                    input.setRawMoveVector(Vector2f.from(0, 0.3F));
                    input.setAnalogMoveVector(Vector2f.from(0, 0.3F));
                }
                input.setDelta(Vector3f.from(velocity.x, -0.0784F, 0));
                input.setTick(tick);
                this.client.session.get().sendPacket(input);
                Thread.sleep(50);
            }
            awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= before + 35);
            assertTrue(x - 0.3F > hole.getX() && x + 0.3F < hole.getX() + 1, "x " + x);
            return null;
        });
        assertEquals(List.of(), violations);
        assertTrue(onLoop(session, () -> player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)));
        this.assertNothingFailed();
    }

    // The server accepts this request, and names only this slot of this container, which holds this many items of this stack network ID. The client answers.
    private void accept(Session session, BoarPlayer player, int requestId, ContainerSlotType container, int slot, int count, int netId) throws Exception {
        ItemStackResponsePacket accepted = new ItemStackResponsePacket();
        accepted.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.OK, requestId, List.of(new ItemStackResponseContainer(container,
                List.of(new ItemStackResponseSlot(slot, slot, count, netId, "", 0, "")), new FullContainerName(container, null)))));
        this.server.send(accepted);
        this.server.send(new Flush());
        this.answerLatencyAfter(ItemStackResponsePacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());
    }

    // The player has a lab table open with 2 stone in its first input slot.
    // With mitigations off, the client first takes a stone from the created output after it combines, then combines as the client does: it destroys the inputs and gets nothing.
    @Test
    void combinesInTheLabTable() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.openWith(session, player, ContainerType.LAB_TABLE, 1, Map.of(0, this.stones(2, 5)));

        ItemStackRequestAction destroy = new DestroyAction(2, containerSlot(ContainerSlotType.LAB_TABLE_INPUT, 0));
        this.assertForged(session, player, request(-21, new LabTableCombineAction(), destroy, new TakeAction(1, CREATED_OUTPUT, slotData(2, 0))));
        assertEquals(List.of(), this.violationsOf(player, request(-23, new LabTableCombineAction(), destroy)));
        assertTrue(onLoop(session, () -> player.compensatedInventory.openContainer.get(0).isEmpty()));
        this.assertNothingFailed();
    }

    // Boar flags this forged request, and the server rejects it, which the client answers.
    private void assertForged(Session session, BoarPlayer player, ItemStackRequestPacket request) throws Exception {
        List<String> violations = this.violationsOf(player, request);
        assertTrue(violations.size() == 1 && violations.getFirst().startsWith("Inventory "), violations.toString());
        ItemStackResponsePacket rejected = new ItemStackResponsePacket();
        rejected.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.ERROR, request.getRequests().getFirst().getRequestId(), List.of()));
        this.server.send(rejected);
        this.server.send(new Flush());
        this.answerLatencyAfter(ItemStackResponsePacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());
    }

    // An item with this stack network ID
    private static ItemData item(ItemDefinition definition, int count, int netId) {
        return ItemData.builder().definition(definition).count(count).usingNetId(netId != 0).netId(netId).build();
    }

    // This item with these enchantments, given as pairs of ID and level
    private static ItemData enchanted(ItemData item, int... enchantments) {
        List<NbtMap> list = new ArrayList<>();
        for (int i = 0; i < enchantments.length; i += 2) {
            list.add(NbtMap.builder().putShort("id", (short) enchantments[i]).putShort("lvl", (short) enchantments[i + 1]).build());
        }
        return item.toBuilder().tag(NbtMap.builder().putList("ench", NbtType.COMPOUND, list).build()).build();
    }

    // The item, its count and its enchantments as ID:level, sorted
    private static String describeWithEnchantments(ItemData item) {
        List<NbtMap> enchantments = item.getTag() == null ? List.of() : item.getTag().getList("ench", NbtType.COMPOUND, List.of());
        return describe(item) + " " + enchantments.stream().map(enchantment -> enchantment.getShort("id") + ":" + enchantment.getShort("lvl")).sorted().toList();
    }

    private static ItemDescriptorWithCount ingredient(ItemDefinition definition) {
        return new ItemDescriptorWithCount(new DefaultDescriptor(definition, 0), 1);
    }

    // The created output as the client names it in a request
    private static final ItemStackRequestSlotData CREATED_OUTPUT = new ItemStackRequestSlotData(ContainerSlotType.CREATED_OUTPUT, 50, 0, new FullContainerName(ContainerSlotType.CREATED_OUTPUT, null));

    // Opens this screen, or the player's inventory, puts these items in these slots of the UI container and turns the player's mitigations off, and the client answers.
    private void openWith(Session session, BoarPlayer player, ContainerType screen, Map<Integer, ItemData> uiItems) throws Exception {
        this.openWith(session, player, screen, ContainerId.UI, uiItems);
    }

    // Opens this screen, or the player's inventory, with ID 1, puts these items in these slots of the container with this ID and turns the player's mitigations off, and the client answers.
    private void openWith(Session session, BoarPlayer player, ContainerType screen, int containerId, Map<Integer, ItemData> items) throws Exception {
        this.readItemsOnTheClient();
        if (screen == ContainerType.INVENTORY) {
            this.openTheInventory(session, player);
        } else {
            ContainerOpenPacket open = new ContainerOpenPacket();
            open.setId((byte) 1);
            open.setType(screen);
            open.setBlockPosition(this.startGame.getPlayerPosition().toInt());
            open.setUniqueEntityId(-1);
            this.server.send(open);
        }
        this.putIn(session, player, screen, containerId, items);
    }

    // Opens a trade with these offers, puts these items in these slots of the UI container and turns the player's mitigations off, and the client answers.
    private void openTheTrade(Session session, BoarPlayer player, NbtMap offers, Map<Integer, ItemData> uiItems) throws Exception {
        this.readItemsOnTheClient();
        UpdateTradePacket trade = new UpdateTradePacket();
        trade.setContainerId(1);
        trade.setContainerType(ContainerType.TRADE);
        trade.setPlayerUniqueEntityId(this.startGame.getUniqueEntityId());
        trade.setDisplayName("");
        trade.setNewTradingUi(true);
        trade.setOffers(offers);
        this.server.send(trade);
        this.putIn(session, player, ContainerType.TRADE, ContainerId.UI, uiItems);
    }

    private void putIn(Session session, BoarPlayer player, ContainerType screen, int containerId, Map<Integer, ItemData> items) throws Exception {
        for (Map.Entry<Integer, ItemData> item : items.entrySet()) {
            this.server.send(slot(containerId, item.getKey(), item.getValue(), ItemData.AIR));
        }
        this.server.send(new Flush());
        if (!items.isEmpty()) {
            this.answerLatencyAfter(InventorySlotPacket.class);
        } else if (screen != ContainerType.INVENTORY) {
            this.answerLatencyAfter(ContainerOpenPacket.class);
        }
        awaitOnLoop(session, () -> player.compensatedInventory.openContainer != null && player.compensatedInventory.openContainer.getType() == screen
                && items.keySet().stream().noneMatch(slot -> (containerId == ContainerId.UI ? player.compensatedInventory.playerUIContainer : player.compensatedInventory.openContainer).get(slot).isEmpty()));
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
    }

    // The violations Boar flags for this request, which the client sends before its MobEquipment of the tick.
    private List<String> violationsOf(BoarPlayer player, ItemStackRequestPacket request) throws Exception {
        return this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(request);
            this.client.session.get().sendPacket(hold(0));
            while (!(this.server.await() instanceof MobEquipmentPacket)) {
                // The request.
            }
            return null;
        });
    }

    private static String describe(ItemData item) {
        return item.getDefinition().getIdentifier() + " x" + item.getCount();
    }

    // The player has its inventory open, and the server puts 5 stone on its cursor, slot 0 of the UI container, and a stone in slot 51, the smithing table's input, and the client answers.
    // With mitigations off, the client drops 2 of the cursor's stone and places the other 3 in inventory slot 3.
    @Test
    void movesTheItemTheServerPutsOnTheCursor() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveStoneAndOpenTheInventory(session, player);
        this.server.send(slot(ContainerId.UI, 0, stones(5, 7), ItemData.AIR));
        this.server.send(slot(ContainerId.UI, 51, stones(1, 8), ItemData.AIR));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.playerUIContainer.get(0).isEmpty());
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The answers.
        }
        assertEquals(8, onLoop(session, () -> player.compensatedInventory.playerUIContainer.get(51).getData().getNetId()));

        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            ItemStackRequestSlotData cursor = new ItemStackRequestSlotData(ContainerSlotType.CURSOR, 0, 7, new FullContainerName(ContainerSlotType.CURSOR, null));
            this.client.session.get().sendPacket(request(-11, new DropAction(2, cursor, false)));
            this.client.session.get().sendPacket(request(-13, new PlaceAction(3, cursor, slotData(3, 0))));
            this.client.session.get().sendPacket(hold(0));
            while (!(this.server.await() instanceof MobEquipmentPacket)) {
                // The requests.
            }
            return null;
        });
        assertEquals(List.of(), violations);
        assertEquals(List.of(0, 3), onLoop(session, () -> List.of(player.compensatedInventory.playerUIContainer.get(0).count(), player.compensatedInventory.inventoryContainer.get(3).count())));
        this.assertNothingFailed();
    }

    // The player has its inventory open, and the server puts 10 stone on its cursor and the client answers. With mitigations off, the client drops 20 from the cursor: Boar flags it, and keeps the 10.
    @Test
    void failsADropOfMoreThanTheCursorHolds() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveStoneAndOpenTheInventory(session, player);
        this.server.send(slot(ContainerId.UI, 0, stones(10, 7), ItemData.AIR));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.playerUIContainer.get(0).isEmpty());
        this.answerUntil(session, () -> !player.compensatedInventory.hasUnansweredWrites());

        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            ItemStackRequestSlotData cursor = new ItemStackRequestSlotData(ContainerSlotType.CURSOR, 0, 7, new FullContainerName(ContainerSlotType.CURSOR, null));
            this.client.session.get().sendPacket(request(-11, new DropAction(20, cursor, false)));
            this.client.session.get().sendPacket(hold(0));
            while (!(this.server.await() instanceof MobEquipmentPacket)) {
                // The request.
            }
            return null;
        });
        assertEquals(1, violations.size(), violations.toString());
        assertTrue(violations.getFirst().contains("DROP: invalid cursor drop"), violations.toString());
        assertEquals(10, onLoop(session, () -> player.compensatedInventory.playerUIContainer.get(0).count()));
        this.assertNothingFailed();
    }

    // The server sends six armor items and the offhand, a shield, and the client answers: the client keeps five armor slots, and its offhand is slot 1 of its hand container.
    // With its inventory open and mitigations off, the client moves the shield from its offhand to inventory slot 3.
    @Test
    void keepsTheArmorAndTheOffhandInContainersOfTheClientsSizes() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveStoneAndOpenTheInventory(session, player);
        InventoryContentPacket armor = new InventoryContentPacket();
        armor.setContainerId(ContainerId.ARMOR);
        armor.setContents(IntStream.range(0, 6).mapToObj(slot -> stones(1, 100 + slot)).toList());
        InventoryContentPacket offhand = new InventoryContentPacket();
        offhand.setContainerId(ContainerId.OFFHAND);
        offhand.setContents(List.of(ItemData.builder().definition(SHIELD).count(1).usingNetId(true).netId(9).build()));
        this.server.send(armor);
        this.server.send(offhand);
        this.server.send(new Flush());
        this.answerLatencyAfter(InventoryContentPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.handContainer.get(CompensatedInventory.OFFHAND_SLOT).isEmpty());
        assertEquals(List.of(100, 101, 102, 103, 104), onLoop(session, () -> Arrays.stream(player.compensatedInventory.armorContainer.getContents()).map(item -> item.getData().getNetId()).toList()));
        assertEquals(2, onLoop(session, () -> player.compensatedInventory.handContainer.getContents().length));

        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            ItemStackRequestSlotData offhandSlot = new ItemStackRequestSlotData(ContainerSlotType.OFFHAND, 1, 9, new FullContainerName(ContainerSlotType.OFFHAND, null));
            this.client.session.get().sendPacket(request(-11, new PlaceAction(1, offhandSlot, slotData(3, 0))));
            this.client.session.get().sendPacket(hold(0));
            while (!(this.server.await() instanceof MobEquipmentPacket)) {
                // The request.
            }
            return null;
        });
        assertEquals(List.of(), violations);
        assertEquals(List.of("minecraft:shield", "minecraft:air"), onLoop(session, () -> List.of(player.compensatedInventory.inventoryContainer.get(3).getData().getDefinition().getIdentifier(),
                player.compensatedInventory.handContainer.get(CompensatedInventory.OFFHAND_SLOT).getData().getDefinition().getIdentifier())));
        this.assertNothingFailed();
    }

    // The player has 64 stone in slot 0 and its inventory open. The client moves the stack to slot 1, and the server accepts the request but leaves 10 stone in slot 0, with stack network ID 9,
    // and puts 54 in slot 1, with stack network ID 8, and the client answers.
    @Test
    void takesTheCountsAndStackNetworkIdsOfAnAcceptedRequest() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveStoneAndOpenTheInventory(session, player);
        this.client.session.get().sendPacket(request(-3, new PlaceAction(64, slotData(0, 1), slotData(1, 0))));
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The request.
        }

        ItemStackResponseContainer changes = new ItemStackResponseContainer(ContainerSlotType.HOTBAR_AND_INVENTORY, List.of(
                new ItemStackResponseSlot(0, 0, 10, 9, "", 0, ""),
                new ItemStackResponseSlot(1, 1, 54, 8, "", 0, "")), new FullContainerName(ContainerSlotType.HOTBAR_AND_INVENTORY, null));
        ItemStackResponsePacket response = new ItemStackResponsePacket();
        response.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.OK, -3, List.of(changes)));
        this.server.send(response);
        this.server.send(new Flush());
        this.answerLatencyAfter(ItemStackResponsePacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());

        assertEquals(List.of("minecraft:stone 10 9", "minecraft:stone 54 8"), onLoop(session, () -> IntStream.range(0, 2).mapToObj(slot -> {
            ItemData item = player.compensatedInventory.inventoryContainer.get(slot).getData();
            return item.getDefinition().getIdentifier() + " " + item.getCount() + " " + item.getNetId();
        }).toList()));
        this.assertNothingFailed();
    }

    // The player has 64 stone in slot 1 and stands on a stone floor with its inventory open. The client moves the stack to slot 0, which it holds, and before the server answers
    // it places a stone from slot 0. Then the server rejects the request, and the client answers. The client's own inventory, which a placement reads, never had the stack in slot 0.
    @Test
    void placesNothingFromAStackARequestOnlyPredicted() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 1, stones(64, 1));
        Vector3i feet = this.standOnAStoneFloor(session);
        this.openTheInventory(session, player);
        this.client.session.get().sendPacket(request(-3, new PlaceAction(64, slotData(1, 1), slotData(0, 0))));
        this.client.session.get().sendPacket(place(feet.add(2, -1, 0), eyes(feet), stones(64, 1)));
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The request and the placement.
        }
        assertEquals(List.of(64, 0), onLoop(session, () -> List.of(player.compensatedInventory.inventoryContainer.get(0).count(), player.compensatedInventory.inventoryContainer.getBacking(0).count())));

        ItemStackResponsePacket rejected = new ItemStackResponsePacket();
        rejected.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.ERROR, -3, List.of()));
        this.server.send(rejected);
        this.server.send(new Flush());
        this.answerLatencyAfter(ItemStackResponsePacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());
        assertEquals(List.of(0, 64), onLoop(session, () -> List.of(player.compensatedInventory.inventoryContainer.get(0).count(), player.compensatedInventory.inventoryContainer.get(1).count())));
        this.assertNothingFailed();
    }

    // With its inventory open and mitigations off, the client names slots it never names in requests: slot 7 of the anvil input, slot 0 of the offhand, slot 4 of the armor,
    // slot 32 of the crafting input, which is in the 3x3 grid that only a workbench has, and the created output in a request that makes no item, alone and after a block mined.
    @Test
    void failsARequestForASlotTheClientNeverNames() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveStoneAndOpenTheInventory(session, player);
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(request(-11, new PlaceAction(1, slotData(0, 1), containerSlot(ContainerSlotType.ANVIL_INPUT, 7))));
            this.client.session.get().sendPacket(request(-13, new PlaceAction(1, slotData(0, 1), containerSlot(ContainerSlotType.OFFHAND, 0))));
            this.client.session.get().sendPacket(request(-15, new PlaceAction(1, slotData(0, 1), containerSlot(ContainerSlotType.ARMOR, 4))));
            this.client.session.get().sendPacket(request(-17, new PlaceAction(1, slotData(0, 1), containerSlot(ContainerSlotType.CRAFTING_INPUT, 32))));
            this.client.session.get().sendPacket(request(-19, new PlaceAction(1, containerSlot(ContainerSlotType.CREATED_OUTPUT, 50), slotData(2, 0))));
            this.client.session.get().sendPacket(request(-21, new MineBlockAction(0, 0, 0), new TakeAction(64, containerSlot(ContainerSlotType.CREATED_OUTPUT, 50), slotData(2, 0))));
            this.client.session.get().sendPacket(hold(0));
            while (!(this.server.await() instanceof MobEquipmentPacket)) {
                // The requests.
            }
            return null;
        });
        assertEquals(6, violations.size(), violations.toString());
        assertTrue(violations.stream().allMatch(violation -> violation.contains("the client never names")), violations.toString());
        this.assertNothingFailed();
    }

    // The server selects hotbar slot 4 with a MobEquipment for the player and the inventory, sent as bytes with 3 more after its end, then slot 6 with one for another entity and slot 7 with one for the offhand.
    // boarium decodes them for Boar, which does not change them, so the client gets the server's bytes. Boar holds slot 4 once the client answers, since the client selects only with the first.
    @Test
    void selectsTheHotbarSlotOfTheServersMobEquipmentOnceTheClientAnswers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<byte[]> equipment = this.takeFromTheClient(MobEquipmentPacket.class);
        byte[] select = withTrailingBytes(this.withHeader(serverEquipment(FakeSpectrumServer.RUNTIME_ID, ContainerId.INVENTORY, 4)));
        this.server.sendUndecoded(select);
        this.server.send(serverEquipment(FakeSpectrumServer.RUNTIME_ID + 1, ContainerId.INVENTORY, 6));
        this.server.send(serverEquipment(FakeSpectrumServer.RUNTIME_ID, ContainerId.OFFHAND, 7));
        this.server.send(new SetTimePacket());
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(SetTimePacket.class);
        assertEquals(3, equipment.size());
        assertArrayEquals(select, equipment.getFirst());
        assertTrue(RECORDER.sent.contains(MobEquipmentPacket.class), RECORDER.sent.toString());
        assertEquals(0, onLoop(session, () -> player.compensatedInventory.heldItemSlot));

        for (NetworkStackLatencyPacket answer : latency) {
            this.answer(answer);
        }
        this.answerUntil(session, () -> player.compensatedInventory.heldItemSlot == 4);
        this.assertNothingFailed();
    }

    // The player holds 64 stone in slot 2. With mitigations off, the client's MobEquipments of slot 2 name the stone, an empty hand and a bow, and only the bow is flagged.
    // With mitigations on, the MobEquipment with the bow reaches the server, and is not flagged.
    @Test
    void flagsAMobEquipmentWithAnotherItemThanTheSlotHolds() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 2);
        this.answerUntil(session, () -> !player.compensatedInventory.hasUnansweredWrites());
        ItemData bow = ItemData.builder().definition(BOW).count(1).build();

        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            for (ItemData item : List.of(stones(), ItemData.AIR, bow)) {
                this.holdAndAwait(2, item);
            }
            return null;
        });
        assertEquals(1, violations.size(), violations.toString());
        assertTrue(violations.getFirst().startsWith("Inventory invalid equipment") && violations.getFirst().contains("minecraft:bow"), violations.toString());

        onLoop(session, () -> {
            player.setDisableMitigations(false);
            return null;
        });
        assertEquals(List.of(), this.violationsWhile(player, () -> {
            this.holdAndAwait(2, bow);
            return null;
        }));
        assertEquals(2, onLoop(session, () -> player.compensatedInventory.heldItemSlot));
        this.assertNothingFailed();
    }

    // The player holds 64 stone in slot 2, and the server puts a bow there, which the client has and has not answered. With mitigations off, the client's MobEquipment of slot 2 with the bow is not flagged.
    // Once the client answers, the client puts a bucket in slot 2 with an action of a click in the air, and its MobEquipment with the bucket is not flagged either. Then the server puts the bow there again,
    // and once the client answers, a MobEquipment with the bucket is flagged.
    @Test
    void takesTheItemOfAServerWriteOrOfTheClientsOwnChangeForAMobEquipment() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 2);
        this.answerUntil(session, () -> !player.compensatedInventory.hasUnansweredWrites());
        ItemData bow = ItemData.builder().definition(BOW).count(1).build();
        ItemData bucket = ItemData.builder().definition(BUCKET).count(1).build();
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });

        this.server.send(slot(ContainerId.INVENTORY, 2, bow, ItemData.AIR));
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(InventorySlotPacket.class);
        assertEquals(List.of(), this.violationsWhile(player, () -> {
            this.holdAndAwait(2, bow);
            return null;
        }));
        for (NetworkStackLatencyPacket answer : latency) {
            this.answer(answer);
        }
        this.answerUntil(session, () -> !player.compensatedInventory.hasUnansweredWrites());

        InventoryTransactionPacket click = this.clickAir(2, bow);
        click.getActions().add(new InventoryActionData(InventorySource.fromContainerWindowId(ContainerId.INVENTORY), 2, bow, bucket));
        assertEquals(List.of(), this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(click);
            this.holdAndAwait(2, bucket);
            return null;
        }));

        this.server.send(slot(ContainerId.INVENTORY, 2, bow, ItemData.AIR));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        this.answerUntil(session, () -> !player.compensatedInventory.hasUnansweredWrites());
        List<String> violations = this.violationsWhile(player, () -> {
            this.holdAndAwait(2, bucket);
            return null;
        });
        assertEquals(1, violations.size(), violations.toString());
        assertTrue(violations.getFirst().startsWith("Inventory invalid equipment"), violations.toString());
        this.assertNothingFailed();
    }

    // The player holds 64 stone in slot 2 and has a chest open, and the server puts a stone in the chest's slot 0, which the client has and has not answered.
    // With mitigations off, the client's MobEquipment of slot 2 with a bow is flagged, since the chest's slot is not one of the hotbar.
    @Test
    void flagsAMobEquipmentWhileOnlyAWriteToAChestIsUnanswered() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 2);
        ContainerOpenPacket open = new ContainerOpenPacket();
        open.setId((byte) 5);
        open.setType(ContainerType.CONTAINER);
        open.setBlockPosition(this.startGame.getPlayerPosition().toInt());
        open.setUniqueEntityId(-1);
        this.server.send(open);
        this.server.send(new Flush());
        this.answerLatencyAfter(ContainerOpenPacket.class);
        this.answerUntil(session, () -> player.compensatedInventory.openContainer != null && !player.compensatedInventory.hasUnansweredWrites());

        this.server.send(slot(5, 0, stones(1, 7), ItemData.AIR));
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(InventorySlotPacket.class);
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.holdAndAwait(2, ItemData.builder().definition(BOW).count(1).build());
            return null;
        });
        assertEquals(1, violations.size(), violations.toString());
        assertTrue(violations.getFirst().startsWith("Inventory invalid equipment"), violations.toString());
        for (NetworkStackLatencyPacket answer : latency) {
            this.answer(answer);
        }
        this.answerUntil(session, () -> !player.compensatedInventory.openContainer.get(0).isEmpty());
        this.assertNothingFailed();
    }

    // The player holds 64 stone in slot 2. Each input carries an item use transaction that breaks the block under the player from slot 2, as a client without server-side block breaking sends it, first with the stone and then with a bow.
    // With mitigations off, only the one with the bow is flagged, and both reach the server. With mitigations on, the player breaks short grass at its feet: the input with the bow reaches the server without its transaction,
    // and Boar sends the client back the block it broke, and the one with the stone, which starts the break in the same input, reaches the server with its transaction.
    @Test
    void checksTheItemUseTransactionOfAnInput() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 2);
        ItemData bow = ItemData.builder().definition(BOW).count(1).build();
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<PlayerAuthInputPacket> received = new ArrayList<>();
        List<String> violations = this.violationsWhile(player, () -> {
            received.add(this.sendInput(this.breakingInput(1, stones())));
            received.add(this.sendInput(this.breakingInput(2, bow)));
            return null;
        });
        assertEquals(1, inventoryViolations(violations).size(), violations.toString());
        assertTrue(inventoryViolations(violations).getFirst().contains("ITEM_USE: held item mismatch"), violations.toString());
        assertTrue(received.stream().allMatch(input -> input.getItemUseTransaction() != null && input.getInputData().contains(PlayerAuthInputData.PERFORM_ITEM_INTERACTION)), received.toString());

        onLoop(session, () -> {
            player.setDisableMitigations(false);
            return null;
        });
        Vector3i feet = this.standEast(session, player, 1, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        this.server.send(this.blockUpdate(feet, this.table().firstIndex("minecraft:short_grass")));
        this.server.send(new Flush());
        this.answerLatencyAfter(UpdateBlockPacket.class);
        awaitOnLoop(session, () -> !player.compensatedWorld.getBlockState(feet, 0).isAir());
        PlayerAuthInputPacket withBow = this.sendInput(this.startedBreakingInput(3, bow, feet));
        this.resentLayerZero(feet);
        PlayerAuthInputPacket withStone = this.sendInput(this.startedBreakingInput(4, stones(), feet));
        assertEquals(3, withBow.getTick());
        assertNull(withBow.getItemUseTransaction());
        assertFalse(withBow.getInputData().contains(PlayerAuthInputData.PERFORM_ITEM_INTERACTION));
        assertEquals(2, withStone.getItemUseTransaction().getHotbarSlot());
        assertTrue(withStone.getInputData().contains(PlayerAuthInputData.PERFORM_ITEM_INTERACTION));
        this.assertNothingFailed();
    }

    // The player holds 64 stone in slot 2 and has no screen open. With mitigations off, inputs carry item stack requests: the client's own for a mined block, one that moves 10 stone from slot 2 to slot 3, and one that then moves 60.
    // Boar predicts the 10 stone in slot 3 and 54 in slot 2, and flags only the move of 60.
    @Test
    void checksTheItemStackRequestOfAnInput() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 2);
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.sendInput(requestInput(1, new ItemStackRequest(-3, new ItemStackRequestAction[]{new MineBlockAction(2, 1, 0)}, new String[0])));
            this.sendInput(requestInput(2, new ItemStackRequest(-5, new ItemStackRequestAction[]{new PlaceAction(10, slotData(2, 0), slotData(3, 0))}, new String[0])));
            this.sendInput(requestInput(3, new ItemStackRequest(-7, new ItemStackRequestAction[]{new PlaceAction(60, slotData(2, 0), slotData(4, 0))}, new String[0])));
            return null;
        });
        assertEquals(1, inventoryViolations(violations).size(), violations.toString());
        assertTrue(inventoryViolations(violations).getFirst().contains("request -7"), violations.toString());
        assertEquals(List.of(54, 10, 0), onLoop(session, () -> IntStream.range(2, 5).mapToObj(slot -> player.compensatedInventory.inventoryContainer.get(slot).count()).toList()));
        this.assertNothingFailed();
    }

    // The player has 64 stone in slot 0, and Boar knows no screen of the client, as before the server's ContainerOpen of the client's inventory. With mitigations off, the client moves 10 stone to slot 1, and then 60 more:
    // Boar predicts the move of 10 and flags the other. With mitigations on, a request for 60 more reaches the server.
    @Test
    void checksARequestWithNoScreenOpenAgainstThePlayersOwnContainers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));
        assertNull(onLoop(session, () -> player.compensatedInventory.openContainer));
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(request(-3, new PlaceAction(10, slotData(0, 1), slotData(1, 0))));
            this.client.session.get().sendPacket(request(-5, new PlaceAction(60, slotData(0, 1), slotData(2, 0))));
            this.client.session.get().sendPacket(hold(0));
            while (!(this.server.await() instanceof MobEquipmentPacket)) {
                // The requests.
            }
            return null;
        });
        assertEquals(1, violations.size(), violations.toString());
        assertTrue(violations.getFirst().startsWith("Inventory invalid item stack request") && violations.getFirst().contains("request -5"), violations.toString());
        assertEquals(List.of(54, 10, 0), onLoop(session, () -> IntStream.range(0, 3).mapToObj(slot -> player.compensatedInventory.inventoryContainer.get(slot).count()).toList()));

        onLoop(session, () -> {
            player.setDisableMitigations(false);
            return null;
        });
        List<BedrockPacket> toServer = new ArrayList<>();
        this.client.session.get().sendPacket(request(-7, new PlaceAction(60, slotData(0, 1), slotData(2, 0))));
        this.client.session.get().sendPacket(hold(0));
        for (BedrockPacket packet; !((packet = this.server.await()) instanceof MobEquipmentPacket); ) {
            toServer.add(packet);
        }
        assertTrue(toServer.stream().anyMatch(packet -> packet instanceof ItemStackRequestPacket sent && sent.getRequests().getFirst().getRequestId() == -7), toServer.toString());
        this.assertNothingFailed();
    }

    // The player holds a bow in slot 2. Inputs carry the break of the block under the player with the bow, as a client without server-side block breaking sends it, with the action of the client's own change of slot 2:
    // first the bow takes damage, then it breaks. With mitigations off, Boar flags neither, and both reach the server with their transaction.
    @Test
    void takesTheToolChangeOfABreakInAnInput() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        ItemData bow = ItemData.builder().definition(BOW).count(1).build();
        ItemData damaged = bow.toBuilder().tag(NbtMap.builder().putInt("Damage", 5).build()).build();
        this.giveAndAcknowledge(session, player, 2, bow);
        this.holdAndAwait(2, bow);
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<PlayerAuthInputPacket> received = new ArrayList<>();
        List<String> violations = this.violationsWhile(player, () -> {
            for (ItemData[] change : List.of(new ItemData[]{bow, damaged}, new ItemData[]{damaged, ItemData.AIR})) {
                PlayerAuthInputPacket input = this.breakingInput(received.size() + 1, change[0]);
                input.getItemUseTransaction().getActions().add(new InventoryActionData(InventorySource.fromContainerWindowId(ContainerId.INVENTORY), 2, change[0], change[1]));
                received.add(this.sendInput(input));
            }
            return null;
        });
        assertEquals(List.of(), inventoryViolations(violations));
        assertTrue(received.stream().allMatch(input -> input.getItemUseTransaction() != null && input.getItemUseTransaction().getActions().size() == 1), received.toString());
        this.assertNothingFailed();
    }

    // The player has 64 stone in slot 0, and Boar knows no screen of the client. With mitigations off, the client moves a stone into slot 0 of a furnace's ingredient, a slot of another screen:
    // Boar skips the request, so it neither flags it nor predicts the move.
    @Test
    void skipsARequestWithNoScreenOpenThatNamesAnotherScreensSlot() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(request(-3, new PlaceAction(1, slotData(0, 1), containerSlot(ContainerSlotType.FURNACE_INGREDIENT, 0))));
            this.client.session.get().sendPacket(hold(0));
            while (!(this.server.await() instanceof MobEquipmentPacket)) {
                // The request.
            }
            return null;
        });
        assertEquals(List.of(), violations);
        assertEquals(List.of(64, List.of()), onLoop(session, () -> List.of(player.compensatedInventory.inventoryContainer.get(0).count(), player.compensatedInventory.pendingRequests.get(-3))));
        this.assertNothingFailed();
    }

    // The player has 64 stone in slot 0 and a workbench open, and the server puts a stone in slot 32 of the UI container, the first slot of the 3x3 grid, which the client answers.
    // With mitigations off, the client closes the workbench as LocalPlayer::deleteContainerManager does after the screen's close: the request that returns the grid's stone to slot 1 first, then the ContainerClose.
    // Boar flags nothing.
    @Test
    void takesTheRequestThatReturnsTheGridOfAWorkbenchBeforeItsClose() throws Exception {
        this.returnTheGridOfAWorkbench(false);
    }

    // As above, but the client returns the grid's stone after the ContainerClose, as when it frees the workbench's model with no close of its screen before (ContainerManagerModel::~ContainerManagerModel).
    @Test
    void takesTheRequestThatReturnsTheGridOfAWorkbenchAfterItsClose() throws Exception {
        this.returnTheGridOfAWorkbench(true);
    }

    private void returnTheGridOfAWorkbench(boolean closeFirst) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));
        ContainerOpenPacket open = new ContainerOpenPacket();
        open.setId((byte) 3);
        open.setType(ContainerType.WORKBENCH);
        open.setBlockPosition(this.startGame.getPlayerPosition().toInt());
        open.setUniqueEntityId(-1);
        this.server.send(open);
        this.server.send(slot(ContainerId.UI, 32, stones(1, 9), ItemData.AIR));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.playerUIContainer.get(32).isEmpty() && player.compensatedInventory.openContainer != null);

        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        ContainerClosePacket close = new ContainerClosePacket();
        close.setId((byte) 3);
        close.setType(ContainerType.WORKBENCH);
        ItemStackRequestPacket returned = request(-11, new PlaceAction(1, containerSlot(ContainerSlotType.CRAFTING_INPUT, 32), slotData(1, 0)));
        List<String> violations = this.violationsWhile(player, () -> {
            for (BedrockPacket packet : closeFirst ? List.of(close, returned) : List.of(returned, close)) {
                this.client.session.get().sendPacket(packet);
            }
            this.client.session.get().sendPacket(hold(0));
            while (!(this.server.await() instanceof MobEquipmentPacket)) {
                // The request and the close.
            }
            return null;
        });
        assertEquals(List.of(), violations);
        assertEquals(List.of(1, true), onLoop(session, () -> List.of(player.compensatedInventory.inventoryContainer.get(1).count(), player.compensatedInventory.openContainer == null)));
        this.assertNothingFailed();
    }

    // The player holds 64 stone in slot 2. An input carries the client's request for a block mined with slot 2, and the server accepts it and names slot 2 with stack network ID 50, which the client answers.
    // With mitigations off, a MobEquipment of slot 2 with a bow is still flagged: Boar checked the whole request, so the answer does not take the slot out of the check.
    @Test
    void keepsTheSlotOfAMinedBlocksAnswerInTheCheck() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 2);
        this.sendInput(requestInput(1, new ItemStackRequest(-3, new ItemStackRequestAction[]{new MineBlockAction(2, 1, 0)}, new String[0])));
        ItemStackResponsePacket response = new ItemStackResponsePacket();
        response.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.OK, -3, List.of(new ItemStackResponseContainer(ContainerSlotType.HOTBAR_AND_INVENTORY,
                List.of(new ItemStackResponseSlot(2, 2, 64, 50, "", 0, "")), new FullContainerName(ContainerSlotType.HOTBAR_AND_INVENTORY, null)))));
        this.server.send(response);
        this.server.send(new Flush());
        this.answerLatencyAfter(ItemStackResponsePacket.class);
        this.answerUntil(session, () -> player.compensatedInventory.inventoryContainer.getBacking(2).getData().getNetId() == 50 && !player.compensatedInventory.hasUnansweredWrites());

        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.holdAndAwait(2, ItemData.builder().definition(BOW).count(1).build());
            return null;
        });
        assertEquals(1, violations.size(), violations.toString());
        assertTrue(violations.getFirst().startsWith("Inventory invalid equipment"), violations.toString());
        this.assertNothingFailed();
    }

    // The player is in creative with a water bucket in slot 0, stands on a stone floor and pours the water on it, and the client keeps the full bucket (BucketItem::_useOn).
    // With mitigations off, its MobEquipment and its attack with the water bucket are not flagged.
    @Test
    void keepsTheFullBucketOfACreativePour() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        SetPlayerGameTypePacket creative = new SetPlayerGameTypePacket();
        creative.setGamemode(GameType.CREATIVE.ordinal());
        this.server.send(creative);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetPlayerGameTypePacket.class);
        awaitOnLoop(session, () -> player.actorGameType.gameType == GameType.CREATIVE);
        ItemData water = ItemData.builder().definition(WATER_BUCKET).count(1).build();
        this.giveAndAcknowledge(session, player, 0, water);
        Vector3i feet = this.standOnAStoneFloor(session);
        this.answerUntil(session, () -> !player.compensatedInventory.hasUnansweredWrites());
        this.client.session.get().sendPacket(place(feet.add(2, -1, 0), eyes(feet), water));
        this.holdAndAwait(0, ItemData.AIR);
        assertEquals("minecraft:water_bucket", onLoop(session, () -> player.compensatedInventory.inventoryContainer.getBacking(0).getData().getDefinition().getIdentifier()));

        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(this.attackFrom(0, water));
            this.holdAndAwait(0, water);
            return null;
        });
        assertEquals(List.of(), inventoryViolations(violations));
        this.assertNothingFailed();
    }

    // The player holds 64 stone in slot 2. With mitigations off, the client clicks the air with an action that says the stone in slot 2 became a bow, which Boar cannot check.
    // Its MobEquipment of slot 2 with a shield is then flagged, and the one with the bow is not.
    @Test
    void takesOnlyTheItemThatATransactionChangedASlotTo() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 2);
        this.answerUntil(session, () -> !player.compensatedInventory.hasUnansweredWrites());
        ItemData bow = ItemData.builder().definition(BOW).count(1).build();
        InventoryTransactionPacket click = this.clickAir(2, stones());
        click.getActions().add(new InventoryActionData(InventorySource.fromContainerWindowId(ContainerId.INVENTORY), 2, stones(), bow));
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(click);
            this.holdAndAwait(2, ItemData.builder().definition(SHIELD).count(1).build());
            this.holdAndAwait(2, bow);
            return null;
        });
        assertEquals(1, violations.size(), violations.toString());
        assertTrue(violations.getFirst().startsWith("Inventory invalid equipment") && violations.getFirst().contains("claimed=minecraft:shield"), violations.toString());
        this.assertNothingFailed();
    }

    // The player holds 64 stone in slot 2, and the server puts a bow in slot 3, which the client has and has not answered. With mitigations off, the client's MobEquipment of slot 2 with a bow is flagged,
    // and its MobEquipment of slot 3 with the bow is not.
    @Test
    void checksTheOtherSlotsWhileAWriteToOneIsUnanswered() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 2);
        this.answerUntil(session, () -> !player.compensatedInventory.hasUnansweredWrites());
        ItemData bow = ItemData.builder().definition(BOW).count(1).build();
        this.server.send(slot(ContainerId.INVENTORY, 3, bow, ItemData.AIR));
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(InventorySlotPacket.class);
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.holdAndAwait(2, bow);
            this.holdAndAwait(3, bow);
            return null;
        });
        assertEquals(1, violations.size(), violations.toString());
        assertTrue(violations.getFirst().contains("hotbarSlot=2"), violations.toString());
        for (NetworkStackLatencyPacket answer : latency) {
            this.answer(answer);
        }
        this.answerUntil(session, () -> !player.compensatedInventory.hasUnansweredWrites());
        this.assertNothingFailed();
    }

    // The player holds 64 stone in slot 2 and has a bow in slot 5, and with no screen open the client swaps them, a request the server has not answered. With mitigations off, its MobEquipment and its attack
    // from slot 2 with the bow are not flagged, and neither are a MobEquipment and an attack from slot 4, which Boar holds empty, with the bow.
    @Test
    void takesAPendingRequestOrAnEmptySlotAsUnknownForAMobEquipmentAndAnAttack() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 2);
        ItemData bow = ItemData.builder().definition(BOW).count(1).build();
        this.server.send(slot(ContainerId.INVENTORY, 5, bow, ItemData.AIR));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        this.answerUntil(session, () -> !player.compensatedInventory.inventoryContainer.get(5).isEmpty() && !player.compensatedInventory.hasUnansweredWrites());
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(request(-3, new SwapAction(slotData(5, 0), slotData(2, 0))));
            this.client.session.get().sendPacket(this.attackFrom(2, bow));
            this.holdAndAwait(2, bow);
            this.client.session.get().sendPacket(this.attackFrom(4, bow));
            this.holdAndAwait(4, bow);
            return null;
        });
        assertEquals(List.of(), inventoryViolations(violations));
        assertTrue(onLoop(session, () -> player.compensatedInventory.inventoryContainer.hasPrediction(2)));
        this.assertNothingFailed();
    }

    // The player has 64 stone in slot 0 and no screen open. With mitigations off, the client drops 100 of them, and then 10: Boar flags the first, which predicts nothing, and predicts 54 left for the second.
    @Test
    void failsADropOfMoreThanTheStackHolds() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(request(-3, new DropAction(100, slotData(0, 1), false)));
            this.holdAndAwait(0, ItemData.AIR);
            return null;
        });
        assertEquals(1, violations.size(), violations.toString());
        assertTrue(violations.getFirst().contains("DROP: count too high"), violations.toString());
        assertEquals(64, onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(0).count()));
        assertEquals(List.of(), this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(request(-5, new DropAction(10, slotData(0, 1), false)));
            this.holdAndAwait(0, ItemData.AIR);
            return null;
        }));
        assertEquals(54, onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(0).count()));
        this.assertNothingFailed();
    }

    // The client's attack from this hotbar slot with this item, on an entity Boar does not know.
    private InventoryTransactionPacket attackFrom(int slot, ItemData inHand) {
        InventoryTransactionPacket attack = new InventoryTransactionPacket();
        attack.setTransactionType(InventoryTransactionType.ITEM_USE_ON_ENTITY);
        attack.setActionType(1);
        attack.setRuntimeEntityId(999);
        attack.setHotbarSlot(slot);
        attack.setItemInHand(inHand);
        attack.setPlayerPosition(this.startGame.getPlayerPosition());
        attack.setClickPosition(Vector3f.ZERO);
        return attack;
    }

    // The server's MobEquipment of this entity that selects this slot of this container, with nothing in the hand.
    private static MobEquipmentPacket serverEquipment(long runtimeId, int containerId, int slot) {
        MobEquipmentPacket equipment = hold(slot);
        equipment.setRuntimeEntityId(runtimeId);
        equipment.setContainerId(containerId);
        return equipment;
    }

    // Has the client say it holds this item in this hotbar slot, and waits until the server has the MobEquipment.
    private void holdAndAwait(int slot, ItemData item) throws Exception {
        MobEquipmentPacket equipment = hold(slot);
        equipment.setItem(item);
        this.client.session.get().sendPacket(equipment);
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The client's other packets.
        }
    }

    // Sends this input, and returns it as the server gets it.
    private PlayerAuthInputPacket sendInput(PlayerAuthInputPacket input) throws Exception {
        this.answerLatency();
        this.client.session.get().sendPacket(input);
        for (BedrockPacket packet; ; ) {
            if ((packet = this.server.await()) instanceof PlayerAuthInputPacket received) {
                Thread.sleep(50);
                return received;
            }
        }
    }

    // An input at the StartGame position with this tick.
    private PlayerAuthInputPacket input(long tick) {
        PlayerAuthInputPacket input = authInput();
        input.setPosition(this.startGame.getPlayerPosition());
        input.setTick(tick);
        return input;
    }

    // An input with this tick that carries a transaction which breaks the block under the player from hotbar slot 2 with this item.
    private PlayerAuthInputPacket breakingInput(long tick, ItemData inHand) {
        ItemUseTransaction use = new ItemUseTransaction();
        use.setActionType(2);
        use.setTriggerType(ItemUseTransaction.TriggerType.PLAYER_INPUT);
        use.setBlockPosition(this.startGame.getPlayerPosition().toInt().sub(0, 2, 0));
        use.setBlockFace(1);
        use.setHotbarSlot(2);
        use.setItemInHand(inHand);
        use.setPlayerPosition(this.startGame.getPlayerPosition());
        use.setClickPosition(Vector3f.ZERO);
        use.setBlockDefinition(Definitions.ANY_BLOCK.getDefinition(this.stoneRuntimeId));
        use.setClientInteractPrediction(ItemUseTransaction.PredictedResult.SUCCESS);
        PlayerAuthInputPacket input = this.input(tick);
        input.setItemUseTransaction(use);
        input.getInputData().add(PlayerAuthInputData.PERFORM_ITEM_INTERACTION);
        return input;
    }

    // An input with this tick of a player standing in this block, which starts to break it and carries the transaction that breaks it from hotbar slot 2 with this item.
    private PlayerAuthInputPacket startedBreakingInput(long tick, ItemData inHand, Vector3i block) {
        PlayerAuthInputPacket input = this.breakingInput(tick, inHand);
        input.setPosition(eyes(block));
        input.getItemUseTransaction().setBlockPosition(block);
        input.getItemUseTransaction().setPlayerPosition(eyes(block));
        input.getInputData().add(PlayerAuthInputData.PERFORM_BLOCK_ACTIONS);
        PlayerBlockActionData start = new PlayerBlockActionData();
        start.setAction(PlayerActionType.START_BREAK);
        start.setBlockPosition(block);
        start.setFace(1);
        input.getPlayerActions().add(start);
        return input;
    }

    // An input with this tick that carries this item stack request.
    private PlayerAuthInputPacket requestInput(long tick, ItemStackRequest request) {
        PlayerAuthInputPacket input = this.input(tick);
        input.setItemStackRequest(request);
        input.getInputData().add(PlayerAuthInputData.PERFORM_ITEM_STACK_REQUEST);
        return input;
    }

    // The violations of the inventory check, without those of the movement checks that inputs at a standing position can have.
    private static List<String> inventoryViolations(List<String> violations) {
        return violations.stream().filter(violation -> violation.startsWith("Inventory ")).toList();
    }

    // The player has 64 stone in slot 0, and the server opens a workbench with the UI container's ID, as CubeTap does, and sets slot 33 of the UI container to a stone, and the client answers.
    // With mitigations off, the client places a stone into slot 32 of the crafting input, the first slot of the 3x3 grid.
    @Test
    void keepsTheWorkbenchOfAScreenOpenedWithTheUIContainersId() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));
        ContainerOpenPacket open = new ContainerOpenPacket();
        open.setId((byte) ContainerId.UI);
        open.setType(ContainerType.WORKBENCH);
        open.setBlockPosition(this.startGame.getPlayerPosition().toInt());
        open.setUniqueEntityId(-1);
        this.server.send(open);
        this.server.send(slot(ContainerId.UI, 33, stones(1, 9), ItemData.AIR));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.playerUIContainer.get(33).isEmpty());
        assertEquals(ContainerType.WORKBENCH, onLoop(session, () -> player.compensatedInventory.openContainer.getType()));

        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(request(-11, new PlaceAction(1, slotData(0, 1), containerSlot(ContainerSlotType.CRAFTING_INPUT, 32))));
            this.client.session.get().sendPacket(hold(0));
            while (!(this.server.await() instanceof MobEquipmentPacket)) {
                // The request.
            }
            return null;
        });
        assertEquals(List.of(), violations);
        assertEquals(List.of(1, 1), onLoop(session, () -> List.of(player.compensatedInventory.playerUIContainer.get(32).count(), player.compensatedInventory.playerUIContainer.get(33).count())));
        this.assertNothingFailed();
    }

    // The server opens an anvil in container 1 and then a chest in container 1, and sends the chest's contents, and the client answers.
    @Test
    void opensANewContainerForEachOpenOfAnId() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        for (ContainerType type : List.of(ContainerType.ANVIL, ContainerType.CONTAINER)) {
            ContainerOpenPacket open = new ContainerOpenPacket();
            open.setId((byte) 1);
            open.setType(type);
            open.setBlockPosition(this.startGame.getPlayerPosition().toInt());
            open.setUniqueEntityId(-1);
            this.server.send(open);
        }
        InventoryContentPacket content = new InventoryContentPacket();
        content.setContainerId(1);
        content.setContents(List.of(stones(5, 7)));
        this.server.send(content);
        this.server.send(new Flush());
        this.answerLatencyAfter(InventoryContentPacket.class);
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The answers.
        }

        assertEquals(List.of("CONTAINER", "7", "true"), onLoop(session, () -> List.of(player.compensatedInventory.openContainer.getType().name(),
                String.valueOf(player.compensatedInventory.openContainer.get(0).getData().getNetId()), String.valueOf(player.compensatedInventory.playerUIContainer.get(1).isEmpty()))));
        this.assertNothingFailed();
    }

    // The player has 64 stone in slot 1 and its inventory open. The client places 10 of them from slot 1 of its hotbar into slot 1 of its inventory, the same slot.
    @Test
    void movesNothingInAMoveIntoTheSameSlot() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 1, stones(64, 1));
        this.openTheInventory(session, player);
        this.client.session.get().sendPacket(request(-3, new PlaceAction(10, containerSlot(ContainerSlotType.HOTBAR, 1), containerSlot(ContainerSlotType.INVENTORY, 1))));
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The request.
        }
        assertEquals(64, onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(1).count()));
        this.assertNothingFailed();
    }

    // The player has 64 stone in slots 0 and 3 and its inventory open. The client moves 1 stone from slot 0 to slot 2, and then 64 times 1 stone from slot 3 to slot 4,
    // and the server answers none of these requests. Boar keeps the predictions of the last 64 requests.
    @Test
    void dropsThePredictionsOfTheOldestOfMoreThan64Requests() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveStoneAndOpenTheInventory(session, player);
        this.server.send(slot(ContainerId.INVENTORY, 3, stones(64, 2), ItemData.AIR));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.inventoryContainer.get(3).isEmpty());

        this.client.session.get().sendPacket(request(-1, new PlaceAction(1, slotData(0, 1), slotData(2, 0))));
        for (int i = 0; i < 64; i++) {
            this.client.session.get().sendPacket(request(-3 - 2 * i, new PlaceAction(1, slotData(3, 2), slotData(4, 0))));
        }
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The requests.
        }
        assertEquals(List.of(64, 64, 0, 0, 64), onLoop(session, () -> List.of(player.compensatedInventory.pendingRequests.size(), player.compensatedInventory.inventoryContainer.get(0).count(),
                player.compensatedInventory.inventoryContainer.get(2).count(), player.compensatedInventory.inventoryContainer.get(3).count(), player.compensatedInventory.inventoryContainer.get(4).count())));
        this.assertNothingFailed();
    }

    // The player has 64 stone in slot 0 and its inventory open. The client moves the stack to slot 1, and the server accepts the request naming only slot 1, and the client answers.
    // The client drops its prediction for slot 0, which the response does not name.
    @Test
    void dropsThePredictionOfASlotTheResponseDoesNotName() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveStoneAndOpenTheInventory(session, player);
        this.client.session.get().sendPacket(request(-3, new PlaceAction(64, slotData(0, 1), slotData(1, 0))));
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The request.
        }

        this.respond(-3, new ItemStackResponseSlot(1, 1, 64, 3, "", 0, ""));
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());
        assertEquals(List.of(64, 64, 3), onLoop(session, () -> List.of(player.compensatedInventory.inventoryContainer.get(0).count(), player.compensatedInventory.inventoryContainer.get(1).count(),
                player.compensatedInventory.inventoryContainer.get(1).getData().getNetId())));
        this.assertNothingFailed();
    }

    // The player has 64 stone in slot 0 and its inventory open. The client moves the stack to slot 1 and then to slot 2, and the server accepts both requests in order, and the client answers each.
    // Once the first is accepted, the server's slot 1 holds the stack, under the second request's prediction.
    @Test
    void takesTheFirstOfTwoRequestsOnASlotUnderTheSecondsPrediction() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveStoneAndOpenTheInventory(session, player);
        this.client.session.get().sendPacket(request(-3, new PlaceAction(64, slotData(0, 1), slotData(1, 0))));
        this.client.session.get().sendPacket(request(-5, new PlaceAction(64, slotData(1, 0), slotData(2, 0))));
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The requests.
        }

        this.respond(-3, new ItemStackResponseSlot(0, 0, 0, 0, "", 0, ""), new ItemStackResponseSlot(1, 1, 64, 5, "", 0, ""));
        awaitOnLoop(session, () -> !player.compensatedInventory.pendingRequests.containsKey(-3));
        assertEquals(List.of(0, 64, 5), onLoop(session, () -> List.of(player.compensatedInventory.inventoryContainer.get(1).count(), player.compensatedInventory.inventoryContainer.getBacking(1).count(),
                player.compensatedInventory.inventoryContainer.getBacking(1).getData().getNetId())));

        this.respond(-5, new ItemStackResponseSlot(1, 1, 0, 0, "", 0, ""), new ItemStackResponseSlot(2, 2, 64, 6, "", 0, ""));
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());
        assertEquals(List.of(0, 0, 64, 6), onLoop(session, () -> List.of(player.compensatedInventory.inventoryContainer.get(0).count(), player.compensatedInventory.inventoryContainer.get(1).count(),
                player.compensatedInventory.inventoryContainer.get(2).count(), player.compensatedInventory.inventoryContainer.get(2).getData().getNetId())));
        this.assertNothingFailed();
    }

    // The player has 64 stone in slot 0 and a workbench open. The client places a stone into slot 32 of the crafting input, the first slot of the 3x3 grid, and closes the workbench,
    // and then the server accepts the request, and the client answers.
    @Test
    void takesTheResponseForTheWorkbenchGridAfterTheClose() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));
        ContainerOpenPacket open = new ContainerOpenPacket();
        open.setId((byte) 2);
        open.setType(ContainerType.WORKBENCH);
        open.setBlockPosition(this.startGame.getPlayerPosition().toInt());
        open.setUniqueEntityId(-1);
        this.server.send(open);
        this.server.send(new Flush());
        this.answerLatencyAfter(ContainerOpenPacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.openContainer != null);

        ContainerClosePacket close = new ContainerClosePacket();
        close.setId((byte) 2);
        close.setType(ContainerType.WORKBENCH);
        this.client.session.get().sendPacket(request(-3, new PlaceAction(1, slotData(0, 1), containerSlot(ContainerSlotType.CRAFTING_INPUT, 32))));
        this.client.session.get().sendPacket(close);
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The request and the close.
        }
        assertNull(onLoop(session, () -> player.compensatedInventory.openContainer));

        ItemStackResponsePacket response = new ItemStackResponsePacket();
        response.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.OK, -3, List.of(
                new ItemStackResponseContainer(ContainerSlotType.CRAFTING_INPUT, List.of(new ItemStackResponseSlot(32, 32, 1, 9, "", 0, "")),
                        new FullContainerName(ContainerSlotType.CRAFTING_INPUT, null)),
                new ItemStackResponseContainer(ContainerSlotType.HOTBAR_AND_INVENTORY, List.of(new ItemStackResponseSlot(0, 0, 63, 1, "", 0, "")),
                        new FullContainerName(ContainerSlotType.HOTBAR_AND_INVENTORY, null)))));
        this.server.send(response);
        this.server.send(new Flush());
        this.answerLatencyAfter(ItemStackResponsePacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());
        assertEquals(List.of(1, 9, 63), onLoop(session, () -> List.of(player.compensatedInventory.playerUIContainer.get(32).count(),
                player.compensatedInventory.playerUIContainer.get(32).getData().getNetId(), player.compensatedInventory.inventoryContainer.get(0).count())));
        this.assertNothingFailed();
    }

    // The player has an elytra in slot 6 and its inventory open. The client puts the elytra on, armor slot 1, and takes it off again in a second request. The server rejects the second
    // request while the first is pending, then accepts the first, and the client answers each. As in the client, the rejection takes the second request's prediction off armor slot 1,
    // and the accept of the first finds no prediction there to take, so the elytra stays in slot 6.
    @Test
    void keepsTheElytraOffWhenALaterRequestOnItsSlotIsRejected() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 6, ItemData.builder().definition(ELYTRA).count(1).usingNetId(true).netId(30).build());
        this.openTheInventory(session, player);
        this.client.session.get().sendPacket(request(-3, new PlaceAction(1, slotData(6, 30), containerSlot(ContainerSlotType.ARMOR, 1))));
        this.client.session.get().sendPacket(request(-5, new PlaceAction(1, containerSlot(ContainerSlotType.ARMOR, 1), slotData(6, 0))));
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The requests.
        }

        ItemStackResponsePacket rejected = new ItemStackResponsePacket();
        rejected.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.ERROR, -5, List.of()));
        this.server.send(rejected);
        this.server.send(new Flush());
        this.answerLatencyAfter(ItemStackResponsePacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.pendingRequests.containsKey(-5));

        ItemStackResponsePacket accepted = new ItemStackResponsePacket();
        accepted.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.OK, -3, List.of(
                new ItemStackResponseContainer(ContainerSlotType.HOTBAR, List.of(new ItemStackResponseSlot(6, 6, 0, 0, "", 0, "")), new FullContainerName(ContainerSlotType.HOTBAR, null)),
                new ItemStackResponseContainer(ContainerSlotType.ARMOR, List.of(new ItemStackResponseSlot(1, 1, 1, 31, "", 0, "")), new FullContainerName(ContainerSlotType.ARMOR, null)))));
        this.server.send(accepted);
        this.server.send(new Flush());
        this.answerLatencyAfter(ItemStackResponsePacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());
        assertEquals(List.of("minecraft:elytra", true, true), onLoop(session, () -> List.of(player.compensatedInventory.inventoryContainer.get(6).getData().getDefinition().getIdentifier(),
                player.compensatedInventory.armorContainer.get(1).isEmpty(), player.compensatedInventory.armorContainer.getBacking(1).isEmpty())));
        this.assertNothingFailed();
    }

    // The player puts on an elytra, and the server's response names another damage than Boar's, as after a repair. The client takes it (SparseContainerClient::tryPushSlotPrediction 1093c1c64), so it can glide with an elytra that is not broken any more, and cannot with one that is broken now.
    @ParameterizedTest(name = "damage {0}, then {1}")
    @CsvSource({"431, 0", "0, 431"})
    void glidesByTheDamageOfTheResponse(int had, int has) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 6, ItemData.builder().definition(ELYTRA).count(1).tag(NbtMap.builder().putInt("Damage", had).build()).usingNetId(true).netId(30).build());
        this.openTheInventory(session, player);
        this.client.session.get().sendPacket(request(-3, new PlaceAction(1, slotData(6, 30), containerSlot(ContainerSlotType.ARMOR, 1))));
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The request.
        }
        ItemStackResponsePacket accepted = new ItemStackResponsePacket();
        accepted.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.OK, -3, List.of(
                new ItemStackResponseContainer(ContainerSlotType.HOTBAR, List.of(new ItemStackResponseSlot(6, 6, 0, 0, "", 0, "")), new FullContainerName(ContainerSlotType.HOTBAR, null)),
                new ItemStackResponseContainer(ContainerSlotType.ARMOR, List.of(new ItemStackResponseSlot(1, 1, 1, 31, "", has, "")), new FullContainerName(ContainerSlotType.ARMOR, null)))));
        this.server.send(accepted);
        this.server.send(new Flush());
        this.answerLatencyAfter(ItemStackResponsePacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());
        assertEquals(List.of(has, has < 431), onLoop(session, () -> List.of(player.compensatedInventory.armorContainer.get(1).getData().getTag().getInt("Damage"), player.canGlide())));
        this.assertNothingFailed();
    }

    // The player has leather boots in slot 5, an elytra in slot 6 and its inventory open. One packet has two requests with the same ID: the first puts the boots on, armor slot 3,
    // and the second swaps the elytra into that slot. The client never sends the ID of a request that waits for its answer, so Boar refuses the second: it predicts nothing for it,
    // and the server does not get it. The server accepts the first, and Boar's armor slot 3 holds the boots.
    @Test
    void refusesARequestWithTheIdOfAnotherInItsPacket() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveBootsAndAnElytraAndOpenTheInventory(session, player);
        ItemStackRequestPacket requests = request(-3, new PlaceAction(1, slotData(5, 40), containerSlot(ContainerSlotType.ARMOR, 3)));
        requests.getRequests().add(new ItemStackRequest(-3, new ItemStackRequestAction[]{new SwapAction(containerSlot(ContainerSlotType.ARMOR, 3), slotData(6, 30))}, new String[0]));
        this.client.session.get().sendPacket(requests);
        BedrockPacket toServer;
        while (!((toServer = this.server.await()) instanceof ItemStackRequestPacket)) {
            // The client's other packets.
        }
        int requestsToServer = ((ItemStackRequestPacket) toServer).getRequests().size();

        this.acceptTheBootsOn(-3);
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());
        assertEquals(List.of("minecraft:leather_boots", "minecraft:elytra", 1), onLoop(session, () -> List.of(player.compensatedInventory.armorContainer.get(3).getData().getDefinition().getIdentifier(),
                player.compensatedInventory.inventoryContainer.get(6).getData().getDefinition().getIdentifier(), requestsToServer)));
        this.assertNothingFailed();
    }

    // As above, but the second request comes in a packet of its own while the first waits for its answer. The server gets only the first packet.
    @Test
    void refusesARequestWithTheIdOfOneThatWaitsForItsAnswer() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveBootsAndAnElytraAndOpenTheInventory(session, player);
        this.client.session.get().sendPacket(request(-3, new PlaceAction(1, slotData(5, 40), containerSlot(ContainerSlotType.ARMOR, 3))));
        this.client.session.get().sendPacket(request(-3, new SwapAction(containerSlot(ContainerSlotType.ARMOR, 3), slotData(6, 30))));
        this.client.session.get().sendPacket(hold(0));
        List<BedrockPacket> toServer = new ArrayList<>();
        for (BedrockPacket packet; !((packet = this.server.await()) instanceof MobEquipmentPacket); ) {
            toServer.add(packet);
        }
        assertEquals(1, toServer.stream().filter(ItemStackRequestPacket.class::isInstance).count());

        this.acceptTheBootsOn(-3);
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());
        assertEquals(List.of("minecraft:leather_boots", "minecraft:elytra"), onLoop(session, () -> List.of(player.compensatedInventory.armorContainer.get(3).getData().getDefinition().getIdentifier(),
                player.compensatedInventory.inventoryContainer.get(6).getData().getDefinition().getIdentifier())));
        this.assertNothingFailed();
    }

    // As above, but 64 requests with other IDs come between the two, after which Boar holds no more the answer of the first. The server gets only the first two packets.
    @Test
    void refusesARequestWithTheIdOfOneThatOtherRequestsPushedOut() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveBootsAndAnElytraAndOpenTheInventory(session, player);
        this.client.session.get().sendPacket(request(-3, new PlaceAction(1, slotData(5, 40), containerSlot(ContainerSlotType.ARMOR, 3))));
        ItemStackRequestPacket others = new ItemStackRequestPacket();
        for (int id = -5; id > -5 - 2 * 64; id -= 2) {
            others.getRequests().add(new ItemStackRequest(id, new ItemStackRequestAction[]{new PlaceAction(1, slotData(7, 0), containerSlot(ContainerSlotType.ARMOR, 0))}, new String[0]));
        }
        this.client.session.get().sendPacket(others);
        this.client.session.get().sendPacket(request(-3, new SwapAction(containerSlot(ContainerSlotType.ARMOR, 3), slotData(6, 30))));
        this.client.session.get().sendPacket(hold(0));
        List<BedrockPacket> toServer = new ArrayList<>();
        for (BedrockPacket packet; !((packet = this.server.await()) instanceof MobEquipmentPacket); ) {
            toServer.add(packet);
        }
        assertEquals(List.of(1, 64), toServer.stream().filter(ItemStackRequestPacket.class::isInstance).map(packet -> ((ItemStackRequestPacket) packet).getRequests().size()).toList());
        this.assertNothingFailed();
    }

    // As above, with the ID the client gives the next request. Boar takes both, and the server gets both.
    @Test
    void takesTwoRequestsOfAPacketWithTheirOwnIds() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveBootsAndAnElytraAndOpenTheInventory(session, player);
        ItemStackRequestPacket requests = request(-3, new PlaceAction(1, slotData(5, 40), containerSlot(ContainerSlotType.ARMOR, 3)));
        requests.getRequests().add(new ItemStackRequest(-5, new ItemStackRequestAction[]{new SwapAction(containerSlot(ContainerSlotType.ARMOR, 3), slotData(6, 30))}, new String[0]));
        this.client.session.get().sendPacket(requests);
        BedrockPacket toServer;
        while (!((toServer = this.server.await()) instanceof ItemStackRequestPacket)) {
            // The client's other packets.
        }
        assertEquals(2, ((ItemStackRequestPacket) toServer).getRequests().size());
        assertEquals(List.of("minecraft:elytra", "minecraft:leather_boots"), onLoop(session, () -> List.of(player.compensatedInventory.armorContainer.get(3).getData().getDefinition().getIdentifier(),
                player.compensatedInventory.inventoryContainer.get(6).getData().getDefinition().getIdentifier())));
        this.assertNothingFailed();
    }

    private void giveBootsAndAnElytraAndOpenTheInventory(Session session, BoarPlayer player) throws Exception {
        this.giveAndAcknowledge(session, player, 5, ItemData.builder().definition(LEATHER_BOOTS).count(1).usingNetId(true).netId(40).build());
        this.server.send(slot(ContainerId.INVENTORY, 6, ItemData.builder().definition(ELYTRA).count(1).usingNetId(true).netId(30).build(), ItemData.AIR));
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> !player.compensatedInventory.inventoryContainer.get(6).isEmpty());
        this.openTheInventory(session, player);
    }

    // The server accepts the request that puts the boots of slot 5 on, and the client answers.
    private void acceptTheBootsOn(int requestId) throws Exception {
        ItemStackResponsePacket accepted = new ItemStackResponsePacket();
        accepted.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.OK, requestId, List.of(
                new ItemStackResponseContainer(ContainerSlotType.HOTBAR, List.of(new ItemStackResponseSlot(5, 5, 0, 0, "", 0, "")), new FullContainerName(ContainerSlotType.HOTBAR, null)),
                new ItemStackResponseContainer(ContainerSlotType.ARMOR, List.of(new ItemStackResponseSlot(3, 3, 1, 42, "", 0, "")), new FullContainerName(ContainerSlotType.ARMOR, null)))));
        this.server.send(accepted);
        this.server.send(new Flush());
        this.answerLatencyAfter(ItemStackResponsePacket.class);
    }

    // The player has an elytra in slot 6 and its inventory open. The client puts the elytra on, armor slot 1, by a request the server has not answered, and then starts to glide.
    // The client's movement sees only the server's armor, so Boar does not let the player glide, and the server does not get the start.
    @Test
    void glidesOnlyWithTheElytraTheServerConfirmed() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 6, ItemData.builder().definition(ELYTRA).count(1).usingNetId(true).netId(30).build());
        this.openTheInventory(session, player);
        this.client.session.get().sendPacket(request(-3, new PlaceAction(1, slotData(6, 30), containerSlot(ContainerSlotType.ARMOR, 1))));
        PlayerAuthInputPacket input = authInput();
        input.getInputData().add(PlayerAuthInputData.START_GLIDING);
        this.client.session.get().sendPacket(input);
        BedrockPacket toServer;
        while (!((toServer = this.server.await()) instanceof PlayerAuthInputPacket)) {
            // The request.
        }
        assertFalse(((PlayerAuthInputPacket) toServer).getInputData().contains(PlayerAuthInputData.START_GLIDING));
        assertEquals(List.of(false, false), onLoop(session, () -> List.of(player.compensatedInventory.armorContainer.get(1).isEmpty(), player.actorDataFlag.has(EntityFlag.GLIDING))));
        this.assertNothingFailed();
    }

    // The server accepts this request with these slots of the player's inventory, and the client answers.
    private void respond(int requestId, ItemStackResponseSlot... slots) throws Exception {
        ItemStackResponsePacket response = new ItemStackResponsePacket();
        response.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.OK, requestId, List.of(new ItemStackResponseContainer(ContainerSlotType.HOTBAR_AND_INVENTORY, List.of(slots),
                new FullContainerName(ContainerSlotType.HOTBAR_AND_INVENTORY, null)))));
        this.server.send(response);
        this.server.send(new Flush());
        this.answerLatencyAfter(ItemStackResponsePacket.class);
    }

    // A slot of this container type in an item stack request, with no stack network ID.
    private static ItemStackRequestSlotData containerSlot(ContainerSlotType type, int slot) {
        return new ItemStackRequestSlotData(type, slot, 0, new FullContainerName(type, null));
    }

    // The server may keep the stack's ID when it changes the count.
    @ParameterizedTest
    @ValueSource(ints = {1, 2})
    void sendsTheClientTheServersNewItemThatBoarHasNotApplied(int netId) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));

        // The client gets the new stack, but does not acknowledge it, so Boar keeps the old one.
        InventorySlotPacket newer = new InventorySlotPacket();
        newer.setContainerId(ContainerId.INVENTORY);
        newer.setSlot(0);
        newer.setItem(stones(10, netId));
        this.server.send(newer);
        this.server.send(new Flush());
        assertEquals(10, this.client.await(InventorySlotPacket.class).getItem().getCount());
        assertEquals(64, onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(0).getData().getCount()));

        InventorySlotPacket resent = this.placeOutOfReach(session, 0, stones(64, 1));
        assertEquals(0, resent.getSlot());
        assertEquals(10, resent.getItem().getCount());
        assertEquals(netId, resent.getItem().getNetId());
        this.assertNothingFailed();
    }

    // Only the client has what an item stack response made of the slot until Boar gets the answer to it.
    @Test
    void sendsTheClientNoItemWhileBoarHasNotAppliedAStackResponse() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));

        ItemStackResponseContainer changes = new ItemStackResponseContainer(ContainerSlotType.HOTBAR_AND_INVENTORY, List.of(new ItemStackResponseSlot(0, 0, 10, 2, "", 0, "")), new FullContainerName(ContainerSlotType.HOTBAR_AND_INVENTORY, null));
        ItemStackResponsePacket response = new ItemStackResponsePacket();
        response.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.OK, -3, List.of(changes)));
        this.server.send(response);
        this.server.send(new Flush());
        this.client.await(ItemStackResponsePacket.class);
        this.client.received.clear();

        this.undoOutOfReach(session, 0, stones(64, 1));
        assertFalse(this.receivedUntilAcknowledgment().contains(InventorySlotPacket.class));
        this.assertNothingFailed();
    }

    @Test
    void sendsTheClientBoarsCountAfterThePlacementsItAccepted() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));
        Vector3i feet = this.standOnAStoneFloor(session);

        for (int placed = 0; placed < 3; placed++) {
            // The top face of the floor two blocks east, then to either side of it.
            this.client.session.get().sendPacket(place(feet.add(2, -1, placed == 2 ? -1 : placed), eyes(feet), stones(64 - placed, 1)));
        }
        awaitOnLoop(session, () -> player.compensatedInventory.inventoryContainer.get(0).getData().getCount() == 61);
        assertEquals(61, onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(0).getData().getCount()));

        InventorySlotPacket resent = this.placeOutOfReach(session, 0, stones(61, 1));
        assertEquals(61, resent.getItem().getCount());
        assertEquals(1, resent.getItem().getNetId());
        this.assertNothingFailed();
    }

    @Test
    void sendsTheClientTheItemAStackResponseMoved() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));

        // The player opens its inventory, as dragonfly shows it, and moves the stack from slot 0 to slot 1.
        ContainerOpenPacket open = new ContainerOpenPacket();
        open.setId((byte) ContainerId.INVENTORY);
        open.setType(ContainerType.INVENTORY);
        open.setBlockPosition(this.startGame.getPlayerPosition().toInt());
        open.setUniqueEntityId(-1);
        this.server.send(open);
        this.server.send(new Flush());
        this.answerLatencyAfter(ContainerOpenPacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.openContainer != null);
        assertNotNull(onLoop(session, () -> player.compensatedInventory.openContainer));
        int requestId = -3;
        PlaceAction move = new PlaceAction(64, slotData(0, 1), slotData(1, 0));
        ItemStackRequestPacket request = new ItemStackRequestPacket();
        request.getRequests().add(new ItemStackRequest(requestId, new ItemStackRequestAction[]{move}, new String[0]));
        this.client.session.get().sendPacket(request);
        this.client.session.get().sendPacket(hold(1));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The request.
        }

        // As dragonfly answers: only the response, naming the request's container, with a new stack network ID for the moved stack.
        ItemStackResponseContainer changes = new ItemStackResponseContainer(ContainerSlotType.HOTBAR_AND_INVENTORY, List.of(
                new ItemStackResponseSlot(0, 0, 0, 0, "", 0, ""),
                new ItemStackResponseSlot(1, 1, 64, 3, "", 0, "")), new FullContainerName(ContainerSlotType.HOTBAR_AND_INVENTORY, null));
        ItemStackResponsePacket response = new ItemStackResponsePacket();
        response.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.OK, requestId, List.of(changes)));
        this.server.send(response);
        this.server.send(new Flush());
        this.answerLatencyAfter(ItemStackResponsePacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.inventoryContainer.get(1).getData().getNetId() == 3);
        assertEquals(64, onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(1).getData().getCount()));
        assertEquals(1, onLoop(session, () -> player.compensatedInventory.heldItemSlot));

        InventorySlotPacket resent = this.placeOutOfReach(session, 1, stones(64, 3));
        assertEquals(1, resent.getSlot());
        assertEquals(64, resent.getItem().getCount());
        assertEquals(3, resent.getItem().getNetId());
        this.assertNothingFailed();
    }

    @Test
    void sendsBoarsUndoWithoutWaitingForAQuietServer() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));

        this.undoOutOfReach(session, 0, stones(64, 1));
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(200);
        List<Class<?>> toClient = new ArrayList<>();
        for (BedrockPacket packet; !toClient.contains(NetworkStackLatencyPacket.class) && (packet = this.client.received.poll(deadline - System.nanoTime(), TimeUnit.NANOSECONDS)) != null; ) {
            // Skips Boar's latency packets from before the placement
            if (!toClient.isEmpty() || packet instanceof UpdateBlockPacket) {
                toClient.add(packet.getClass());
            }
        }
        // Two layers of each of the four blocks and the held slot, then Boar's acknowledgment
        assertEquals(Stream.concat(Collections.nCopies(8, UpdateBlockPacket.class).stream(), Stream.of(InventorySlotPacket.class, NetworkStackLatencyPacket.class)).toList(), toClient);
        this.assertNothingFailed();
    }

    // Boar cannot read a property without values, nor can the client, so with sorted IDs Boar knows none of the client's runtime IDs.
    @Test
    void leavesThePlayerUncheckedWhenItsRuntimeIdsAreUnknown() throws Exception {
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(pipe(), noValues())));
        assertFalse(this.startGame.isBlockNetworkIdsHashed());
        assertNull(Boar.getInstance().getPlayerManager().get(session));
        String log = this.logged.toString(StandardCharsets.UTF_8);
        assertTrue(log.contains("Boar does not check Tester, since it does not know the client's block runtime IDs"), log);
        this.logged.reset();

        this.readItemsOnTheClient();
        SetPlayerGameTypePacket survival = new SetPlayerGameTypePacket();
        survival.setGamemode(GameType.SURVIVAL.ordinal());
        this.server.send(survival);
        this.server.send(new Flush());
        assertEquals(GameType.SURVIVAL.ordinal(), this.client.await(SetPlayerGameTypePacket.class).getGamemode());
        Vector3f eyes = this.startGame.getPlayerPosition();
        this.client.session.get().sendPacket(place(eyes.toInt().add(30, -2, 0), eyes, stones()));
        while (!(this.server.await() instanceof InventoryTransactionPacket)) {
            // The client's other packets.
        }
        // Boar saw no packet of either side, not even the StartGame.
        assertTrue(RECORDER.received.isEmpty(), RECORDER.received.toString());
        assertTrue(RECORDER.sent.isEmpty(), RECORDER.sent.toString());
        this.assertNothingFailed();
    }

    // The client makes a block with a door archetype a vanilla door, whose states Boar does not know, so with sorted IDs Boar knows none of the client's runtime IDs.
    @Test
    void leavesThePlayerUncheckedWhenTheServerAddsAnArchetypeBlock() throws Exception {
        NbtMap archetype = NbtMap.builder().putString("type", "door_block").build();
        BlockPropertyData door = new BlockPropertyData("cubecraft:pipe", pipe().getProperties().toBuilder().putCompound("vanilla_block_data", VANILLA_BLOCK_DATA.toBuilder().putCompound("block_archetype", archetype).build()).build());
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(door)));
        assertFalse(this.startGame.isBlockNetworkIdsHashed());
        assertNull(Boar.getInstance().getPlayerManager().get(session));
        String log = this.logged.toString(StandardCharsets.UTF_8);
        assertTrue(log.contains("cubecraft:pipe: it has the block archetype door_block, whose block class Boar does not know"), log);
        assertTrue(log.contains("Boar does not check Tester, since it does not know the client's block runtime IDs"), log);
        this.logged.reset();
        this.readItemsOnTheClient();
        this.assertNothingFailed();
    }

    // With hashed IDs, Boar keeps the runtime ID of each block it cannot read, so it can send the block back, and reports it.
    @Test
    void checksAPlayerWhoseCustomBlocksItCannotRead() throws Exception {
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), true, List.of(pipe(), noValues())));
        assertTrue(this.startGame.isBlockNetworkIdsHashed());
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        assertNotNull(player);

        this.readItemsOnTheClient();
        BedrockBlockTable table = this.table();
        int unread = 0x5EEDF00E;
        assertTrue(table.indexOfHash(unread) < 0);
        Vector3i floor = this.standOnAFloor(session, table.networkHash(table.firstIndex("minecraft:air")), unread, 1).sub(0, 1, 0);
        this.client.received.clear();
        onLoop(session, () -> {
            player.ghostBlocks.syncBlock(floor);
            return null;
        });
        assertEquals(unread, this.resentLayerZero(floor).getDefinition().getRuntimeId());
        assertTrue(this.expectFault("unknown block runtime ID").serverPacket());
    }

    // The client keeps the last of two blocks with the same name: the pipe's 2 states, which move stone and air by 2.
    @Test
    void checksAPlayerWhoseServerListsABlockTwice() throws Exception {
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(plainBlock("cubecraft:pipe"), pipe())));
        assertFalse(this.startGame.isBlockNetworkIdsHashed());
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        int air = this.airRuntimeId + 2;
        int stone = this.stoneRuntimeId + 2;
        assertEquals(air, player.gameContent.blocks().airId());

        List<String> violations = this.violationsWhile(player, () -> this.standOnAFloor(session, air, stone, 20));
        Vector3i floor = Vector3i.from((this.startGame.getPlayerPosition().getFloorX() & ~15) + 3, 0, (this.startGame.getPlayerPosition().getFloorZ() & ~15) + 5);
        BoarBlockState floorState = onLoop(session, () -> player.compensatedWorld.getBlockState(floor, 0));
        assertEquals("minecraft:stone", floorState.block().toString());
        assertEquals(stone, floorState.definition(player).getRuntimeId());
        assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: prediction"));
        assertTrue(onLoop(session, () -> player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)));
        assertEquals(List.of(), violations);
        this.assertNothingFailed();
    }

    // The client skips the two blocks without vanilla_block_data, which sort before stone, so only the pipe's 2 states move stone and air, and the broken block does not make the IDs unknown.
    @Test
    void checksAPlayerWhoseServerSendsBlocksWithoutVanillaBlockData() throws Exception {
        NbtMap level = NbtMap.builder().putString("name", "level").putList("enum", NbtType.INT, 0, 1, 2).build();
        BlockPropertyData vent = withoutVanillaBlockData(customBlock("cubecraft:vent", level, null, null));
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(withoutVanillaBlockData(noValues()), vent, pipe())));
        assertFalse(this.startGame.isBlockNetworkIdsHashed());
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        int air = this.airRuntimeId + 2;
        int stone = this.stoneRuntimeId + 2;
        assertEquals(air, player.gameContent.blocks().airId());

        List<String> violations = this.violationsWhile(player, () -> this.standOnAFloor(session, air, stone, 20));
        Vector3i floor = Vector3i.from((this.startGame.getPlayerPosition().getFloorX() & ~15) + 3, 0, (this.startGame.getPlayerPosition().getFloorZ() & ~15) + 5);
        BoarBlockState floorState = onLoop(session, () -> player.compensatedWorld.getBlockState(floor, 0));
        assertEquals("minecraft:stone", floorState.block().toString());
        assertEquals(stone, floorState.definition(player).getRuntimeId());
        assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: prediction"));
        assertTrue(onLoop(session, () -> player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)));
        assertEquals(List.of(), violations);
        this.assertNothingFailed();
    }

    // The pipe's placement_direction trait gives it 4 states of minecraft:cardinal_direction, which move stone and air by 4.
    @Test
    void checksAPlayerWhoseServerSendsABlockWithTraits() throws Exception {
        NbtMap direction = NbtMap.builder().putString("name", "minecraft:placement_direction").putCompound("enabled_states", NbtMap.builder().putByte("cardinal_direction", (byte) 1).build()).putFloat("y_rotation_offset", 0).build();
        BlockPropertyData pipe = new BlockPropertyData("cubecraft:pipe", NbtMap.builder().putList("traits", NbtType.COMPOUND, direction).putCompound("vanilla_block_data", VANILLA_BLOCK_DATA).build());
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(pipe)));
        assertFalse(this.startGame.isBlockNetworkIdsHashed());
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        int air = this.airRuntimeId + 4;
        int stone = this.stoneRuntimeId + 4;
        assertEquals(air, player.gameContent.blocks().airId());

        List<String> violations = this.violationsWhile(player, () -> this.standOnAFloor(session, air, stone, 20));
        Vector3i floor = Vector3i.from((this.startGame.getPlayerPosition().getFloorX() & ~15) + 3, 0, (this.startGame.getPlayerPosition().getFloorZ() & ~15) + 5);
        BoarBlockState floorState = onLoop(session, () -> player.compensatedWorld.getBlockState(floor, 0));
        assertEquals("minecraft:stone", floorState.block().toString());
        assertEquals(stone, floorState.definition(player).getRuntimeId());
        assertFalse(BedrockPalette.runtimeIdsUnknown(player.gameContent.blocks()));
        assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: prediction"));
        assertTrue(onLoop(session, () -> player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)));
        assertEquals(List.of(), violations);
        this.assertNothingFailed();
    }

    // Without minecraft:collision_box, a custom block is a full cube to the client, and so to Boar.
    @Test
    @EveryCheckedVersion
    void standsOnACustomBlockFloor() throws Exception {
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(plainBlock("cubecraft:tiles"))));
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        int tiles = this.customRuntimeId(session, player);

        List<String> violations = this.violationsWhile(player, () -> this.standOnAFloor(session, this.airRuntimeId, tiles, 20));
        assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: prediction"));
        assertTrue(onLoop(session, () -> player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)));
        assertEquals(List.of(), violations);
        String log = this.logged.toString(StandardCharsets.UTF_8);
        assertFalse(log.contains("cubecraft:tiles"), log);
        this.assertNothingFailed();
    }

    // A custom block whose collision_box is half a block high holds the player at half a block.
    @Test
    @EveryCheckedVersion
    void standsOnACustomSlab() throws Exception {
        BlockPropertyData shelf = customBlock("cubecraft:shelf", null, collisionBox(0, 0, 0, 16, 8, 16), null);
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(shelf)));
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        int shelfId = this.customRuntimeId(session, player);

        List<String> violations = this.violationsWhile(player, () -> this.standOnAFloor(session, this.airRuntimeId, shelfId, 20, 0.5F));
        assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: prediction"));
        assertTrue(onLoop(session, () -> player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)));
        assertEquals(List.of(), violations);
        String log = this.logged.toString(StandardCharsets.UTF_8);
        assertFalse(log.contains("cubecraft:shelf"), log);
        this.assertNothingFailed();
    }

    // A transfer sends the client no new StartGame, so the player keeps the custom blocks of its first server until it leaves.
    @Test
    void keepsThePaletteOverATransferAndReleasesItAtDisconnect() throws Exception {
        BlockPropertyData shelf = customBlock("cubecraft:transfer_shelf", null, collisionBox(0, 0, 0, 16, 8, 16), null);
        FakeSpectrumServer next = this.nextServer();
        next.blockProperties = List.of(shelf);
        try {
            Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(shelf)));
            BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
            session.transfer(next.address()).get(10, TimeUnit.SECONDS);
            assertSame(player, Boar.getInstance().getPlayerManager().get(session));
            assertFalse(BedrockPalette.released(player.gameContent.blocks()));

            // The next server sends the chunks now, and tearDown closes the first.
            FakeSpectrumServer first = this.server;
            this.server = next;
            next = first;
            int shelfId = this.customRuntimeId(session, player);
            Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, shelfId, 1, 0.5F);
            assertArrayEquals(corners(List.of(new Box(0, 0, 0, 1, 0.5F, 1))), corners(onLoop(session, () -> player.compensatedWorld.getBlockState(feet.sub(0, 1, 0), 0).getCollisionBoxes())));

            this.client.session.get().disconnect();
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
            while (Boar.getInstance().getPlayerManager().containsKey(session) && System.nanoTime() < deadline) {
                Thread.sleep(20);
            }
            assertTrue(BedrockPalette.released(player.gameContent.blocks()));
            this.assertNothingFailed();
        } finally {
            next.close();
        }
    }

    // The client keeps the blocks of its first server. A next server with a custom block the client lacks is reported, and the player stays.
    @Test
    void reportsANextServerWithACustomBlockTheClientLacksWithHashedIds() throws Exception {
        this.reportsANextServerWithACustomBlockTheClientLacks(true, "Boar treats their states that the client lacks as full 1x1x1 blocks");
    }

    @Test
    void reportsANextServerWithACustomBlockTheClientLacksWithSortedIds() throws Exception {
        this.reportsANextServerWithACustomBlockTheClientLacks(false, "the client and Boar read other blocks at their IDs and those after them");
    }

    private void reportsANextServerWithACustomBlockTheClientLacks(boolean hashed, String consequence) throws Exception {
        BlockPropertyData shelf = customBlock("cubecraft:transfer_shelf", null, collisionBox(0, 0, 0, 16, 8, 16), null);
        BlockPropertyData lamp = customBlock("cubecraft:transfer_lamp", null, null, null);
        FakeSpectrumServer next = this.nextServer();
        next.blockProperties = List.of(shelf, lamp);
        next.blockNetworkIdsHashed = hashed;
        try {
            Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), hashed, List.of(shelf)));
            BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
            session.transfer(next.address()).get(10, TimeUnit.SECONDS);
            Fault fault = this.expectFault("blocks of server " + next.address());
            assertSame(player, fault.player());
            assertTrue(fault.serverPacket());
            assertEquals("1 of its blocks have other states than the client's (cubecraft:transfer_lamp), so " + consequence, fault.detail());
            assertSame(player, Boar.getInstance().getPlayerManager().get(session));
            this.assertNothingFailed();
        } finally {
            next.close();
        }
    }

    @Test
    void reportsNothingForANextServerWithTheSameCustomBlocks() throws Exception {
        BlockPropertyData shelf = customBlock("cubecraft:transfer_shelf", null, collisionBox(0, 0, 0, 16, 8, 16), null);
        BlockPropertyData lamp = customBlock("cubecraft:transfer_lamp", null, null, null);
        FakeSpectrumServer next = this.nextServer();
        next.blockProperties = List.of(lamp, shelf);
        try {
            Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(shelf, lamp)));
            session.transfer(next.address()).get(10, TimeUnit.SECONDS);
            this.assertNothingFailed();
        } finally {
            next.close();
        }
    }

    // The client keeps the item list of its first server, so it reads an item that only the next server has as none.
    @Test
    void reportsANextServerWithAnItemTheClientLacks() throws Exception {
        SimpleItemDefinition wand = new SimpleItemDefinition("cubecraft:wand", 2000, true);
        FakeSpectrumServer next = this.nextServer();
        List<ItemDefinition> items = new ArrayList<>(ITEMS);
        items.add(wand);
        next.items = items;
        try {
            Session session = this.spawn();
            BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
            session.transfer(next.address()).get(10, TimeUnit.SECONDS);
            Fault fault = this.expectFault("items of server " + next.address());
            assertEquals("1 of its items are not the client's items at their runtime IDs (cubecraft:wand), so the client reads them as other items or as none", fault.detail());

            // The next server sends the packets now, and tearDown closes the first.
            FakeSpectrumServer first = this.server;
            this.server = next;
            next = first;
            this.giveAndAcknowledge(session, player, 0, ItemData.builder().definition(wand).count(1).build());
            assertEquals("cubecraft:wand", onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(0).getData().getDefinition().getIdentifier()));
            this.assertNothingFailed();
        } finally {
            next.close();
        }
    }

    // A custom block whose collision_box is disabled lets the player walk through it, where a full cube would stop them.
    @Test
    void walksThroughACustomBlockWithoutCollision() throws Exception {
        BlockPropertyData ghost = customBlock("cubecraft:ghost", null, NbtMap.builder().putBoolean("enabled", false).putList("boxes", NbtType.COMPOUND).build(), null);
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(ghost)));
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        int ghostId = this.customRuntimeId(session, player);
        this.walksThroughAWall(session, player, ghostId, -1);
    }

    // A permutation's collision_box applies to the states its condition matches: an open portcullis lets the player through, and a closed one is a full cube.
    @Test
    void walksThroughAnOpenCustomGate() throws Exception {
        NbtMap open = NbtMap.builder().putString("name", "open").putList("enum", NbtType.BYTE, (byte) 0, (byte) 1).build();
        NbtMap opened = NbtMap.builder().putString("condition", "q.block_state('open') == true")
                .putCompound("components", NbtMap.builder().putCompound("minecraft:collision_box", NbtMap.builder().putBoolean("enabled", false).build()).build()).build();
        BlockPropertyData portcullis = customBlock("cubecraft:portcullis", open, null, opened);
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(portcullis)));
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        // The first state is closed and the second open, since open is the only property.
        int closedId = this.customRuntimeId(session, player);
        Vector3i closed = this.walksThroughAWall(session, player, closedId + 1, closedId);
        assertArrayEquals(corners(List.of(new Box(0, 0, 0, 1, 1, 1))), corners(onLoop(session, () -> player.compensatedWorld.getBlockState(closed, 0).getCollisionBoxes())));
        assertTrue(onLoop(session, () -> player.compensatedWorld.getBlockState(closed, 0).isFaceSturdy(player)));
    }

    // An open gate as Geyser 2.12 sends a block of its custom mappings: string properties, molangVersion 1 and a q.block_property condition (BlockMappingsReader_v1).
    @Test
    void walksThroughAnOpenGeyserMappedGate() throws Exception {
        NbtMap open = NbtMap.builder().putString("name", "open").putList("enum", NbtType.STRING, "false", "true").build();
        NbtMap opened = NbtMap.builder().putString("condition", "q.block_property('open') == 'true'")
                .putCompound("components", NbtMap.builder().putCompound("minecraft:collision_box", NbtMap.builder().putBoolean("enabled", false).putList("boxes", NbtType.COMPOUND).build()).build()).build();
        BlockPropertyData built = customBlock("geyser:gate", open, collisionBox(0, 0, 0, 16, 16, 16), opened);
        BlockPropertyData gate = new BlockPropertyData(built.getName(), built.getProperties().toBuilder().putInt("molangVersion", 1).build());
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(gate)));
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        // The first state is "false" and the second "true", in the order of the values.
        int closedId = this.customRuntimeId(session, player);
        Vector3i closed = this.walksThroughAWall(session, player, closedId + 1, closedId);
        assertArrayEquals(corners(List.of(new Box(0, 0, 0, 1, 1, 1))), corners(onLoop(session, () -> player.compensatedWorld.getBlockState(closed, 0).getCollisionBoxes())));
        String log = this.logged.toString(StandardCharsets.UTF_8);
        assertFalse(log.contains("geyser:gate"), log);
    }

    // A slab whose transformation turns it a quarter about Z, as Geyser 2.12 writes it, stands upright in the east half of its block. The player walks east against it with no violations, and a client that walks through it is flagged.
    @Test
    void walksAgainstACustomSlabTurnedUpright() throws Exception {
        NbtMap turned = NbtMap.builder().putInt("RX", 0).putInt("RY", 0).putInt("RZ", 1)
                .putFloat("SX", 1).putFloat("SY", 1).putFloat("SZ", 1).putFloat("TX", 0).putFloat("TY", 0).putFloat("TZ", 0).build();
        BlockPropertyData built = customBlock("cubecraft:shelf", null, collisionBox(0, 0, 0, 16, 8, 16), null);
        BlockPropertyData panel = new BlockPropertyData(built.getName(), built.getProperties().toBuilder()
                .putCompound("components", built.getProperties().getCompound("components").toBuilder().putCompound("minecraft:transformation", turned).build()).build());
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(panel)));
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        int panelId = this.customRuntimeId(session, player);
        Vector3i wall = this.sendAWall(session, player, panelId, -1);
        assertArrayEquals(corners(List.of(new Box(0.5F, 0, 0, 1, 1, 1))), corners(onLoop(session, () -> player.compensatedWorld.getBlockState(wall, 0).getCollisionBoxes())));
        assertFalse(onLoop(session, () -> player.compensatedWorld.getBlockState(wall, 0).isFaceSturdy(player)));

        Walk walk = this.walkEast(session, player, wall, wall.getX() + 0.5F);
        // The player's front stopped at the slab's face, half a block into the wall's block.
        assertEquals(wall.getX() + 0.5F - 0.3F, walk.x(), 1e-6F);
        assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: prediction"));
        assertEquals(List.of(), walk.violations());
        String log = this.logged.toString(StandardCharsets.UTF_8);
        assertFalse(log.contains("cubecraft:shelf"), log);
        this.assertNothingFailed();

        // The same steps again, from where the player stands, by a client that walks through the slab
        Walk lie = this.walkEast(session, player, wall, Float.POSITIVE_INFINITY, walk.x(), 0, walk.nextTick());
        assertTrue(lie.x() - 0.3F > wall.getX() + 1, "x " + lie.x());
        assertNotEquals(List.of(), lie.violations());
    }

    // A cube whose random_offset moves it -0.5 to -0.0625 blocks on X stands a whole block west of its position, since the client rounds the offset down for a collision_box. The player walks east against it with no violations, and a client that walks to the unmoved cube is flagged.
    @Test
    void walksAgainstACustomCubeMovedByItsRandomOffset() throws Exception {
        NbtMap offset = NbtMap.builder().putCompound("x", offsetAxis(-8, -1)).putCompound("y", offsetAxis(0, 0)).putCompound("z", offsetAxis(0, 8)).build();
        BlockPropertyData built = customBlock("cubecraft:reed", null, collisionBox(0, 0, 0, 16, 16, 16), null);
        BlockPropertyData reed = new BlockPropertyData(built.getName(), built.getProperties().toBuilder()
                .putCompound("components", built.getProperties().getCompound("components").toBuilder().putCompound("minecraft:random_offset", offset).build()).build());
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(reed)));
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        int reedId = this.customRuntimeId(session, player);
        Vector3i wall = this.sendAWall(session, player, reedId, -1);
        assertArrayEquals(corners(List.of(new Box(0, 0, 0, 1, 1, 1))), corners(onLoop(session, () -> player.compensatedWorld.getBlockState(wall, 0).getCollisionBoxes())));

        Walk walk = this.walkEast(session, player, wall, wall.getX() - 1);
        assertEquals(wall.getX() - 1 - 0.3F, walk.x(), 1e-6F);
        assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: prediction"));
        assertEquals(List.of(), walk.violations());
        String log = this.logged.toString(StandardCharsets.UTF_8);
        assertFalse(log.contains("cubecraft:reed"), log);
        this.assertNothingFailed();

        // The same steps again, from where the player stands, by a client that walks on to where the cube would be without its offset
        Walk lie = this.walkEast(session, player, wall, wall.getX(), walk.x(), 0, walk.nextTick());
        assertEquals(wall.getX() - 0.3F, lie.x(), 1e-6F);
        assertNotEquals(List.of(), lie.violations());
    }

    // A cube at X 725 whose random_offset moves it -0.5 to 0.5 blocks on X stays in place on Windows, whose seed takes X in 64 bits, and stands a block west on Android, whose seed cuts it to 32 bits.
    @Test
    void walksAgainstAFarRandomOffsetCubeOnWindows() throws Exception {
        List<Walk> walks = this.walkToAFarRandomOffsetCube(7, true, 725, 726);
        assertEquals(List.of(), walks.get(0).violations());
        assertNotEquals(List.of(), walks.get(1).violations());
    }

    @Test
    void flagsAWindowsClientThatStopsAtTheCubeOfAndroid() throws Exception {
        assertNotEquals(List.of(), this.walkToAFarRandomOffsetCube(7, true, 724).get(0).violations());
    }

    @Test
    void walksAgainstAFarRandomOffsetCubeOnAndroid() throws Exception {
        List<Walk> walks = this.walkToAFarRandomOffsetCube(1, false, 724, 725);
        assertEquals(List.of(), walks.get(0).violations());
        assertNotEquals(List.of(), walks.get(1).violations());
    }

    // Spawns a client of this DeviceOS in chunk 45, past X 686 where the two seeds start to differ, and walks east to stop at each of these faces in turn.
    private List<Walk> walkToAFarRandomOffsetCube(int deviceOs, boolean wideSeed, int... faces) throws Exception {
        NbtMap offset = NbtMap.builder().putCompound("x", offsetAxis(-8, 8)).putCompound("y", offsetAxis(0, 0)).putCompound("z", offsetAxis(0, 0)).build();
        BlockPropertyData built = customBlock("cubecraft:reed", null, collisionBox(0, 0, 0, 16, 16, 16), null);
        BlockPropertyData reed = new BlockPropertyData(built.getName(), built.getProperties().toBuilder()
                .putCompound("components", built.getProperties().getCompound("components").toBuilder().putCompound("minecraft:random_offset", offset).build()).build());
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(reed), 45 * 16 + 2.5F), deviceOs);
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        assertEquals(wideSeed, player.getSession().wideRandomOffsetSeed());
        Vector3i wall = this.sendAWall(session, player, this.customRuntimeId(session, player), -1);
        assertEquals(Vector3i.from(725, 1, 8), wall);

        List<Walk> walks = new ArrayList<>();
        for (int face : faces) {
            Walk walk = walks.isEmpty() ? this.walkEast(session, player, wall, face) : this.walkEast(session, player, wall, face, walks.getLast().x(), 0, walks.getLast().nextTick());
            assertEquals(face - 0.3F, walk.x(), 1e-6F);
            walks.add(walk);
        }
        assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: prediction"));
        this.assertNothingFailed();
        return walks;
    }

    // One axis of a minecraft:random_offset as BlockRandomOffsetDescription's schema reads it: any value from min to max, in 1/16 of a block
    private static NbtMap offsetAxis(float min, float max) {
        return NbtMap.builder().putCompound("range", NbtMap.builder().putFloat("min", min).putFloat("max", max).build()).putInt("steps", 0).build();
    }

    // Sends a chunk with a stone floor at Y 0 and a wall of this block across the player's way at local X WALL_X and Y 1 and 2, and walks east through it with no violations.
    // A block of the other ID, unless it is -1, stands away from the way, and its position is returned.
    private Vector3i walksThroughAWall(Session session, BoarPlayer player, int wall, int other) throws Exception {
        Vector3i wallPos = this.sendAWall(session, player, wall, other);
        Walk walk = this.walkEast(session, player, wallPos, Float.POSITIVE_INFINITY);
        // The player's whole width went past the wall, and Boar predicted every step.
        assertTrue(walk.x() - 0.3F > wallPos.getX() + 1, "x " + walk.x());
        assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: prediction"));
        assertTrue(onLoop(session, () -> player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)));
        assertEquals(List.of(), walk.violations());
        this.assertNothingFailed();
        return wallPos.add(12 - WALL_X, 0, 2 - FENCE_Z);
    }

    // Sends a chunk with a stone floor at Y 0 and a wall of this block across the player's way at local X WALL_X and Y 1 and 2, and returns the wall's block on the player's way.
    // A block of the other ID, unless it is -1, stands at local (12, 1, 2), away from the way.
    private Vector3i sendAWall(Session session, BoarPlayer player, int wall, int other) throws Exception {
        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        int[] blocks = new int[4096];
        Arrays.fill(blocks, this.airRuntimeId);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                blocks[x << 8 | z << 4] = this.stoneRuntimeId;
                if (x == WALL_X) {
                    blocks[x << 8 | z << 4 | 1] = wall;
                    blocks[x << 8 | z << 4 | 2] = wall;
                }
            }
        }
        if (other != -1) {
            blocks[12 << 8 | 2 << 4 | 1] = other;
        }
        this.sendChunk(chunkX, chunkZ, subChunk(0, blocks));
        Vector3i wallPos = Vector3i.from((chunkX << 4) + WALL_X, 1, (chunkZ << 4) + FENCE_Z);
        awaitOnLoop(session, () -> !player.compensatedWorld.getBlockState(wallPos, 0).isAir());
        return wallPos;
    }

    private record Walk(float x, int nextTick, List<String> violations) {
    }

    // Stands still for 10 ticks, then walks east for 80, as the client moves on stone, from 2.5 into the chunk on the wall's line.
    private Walk walkEast(Session session, BoarPlayer player, Vector3i wall, float face) throws Exception {
        return this.walkEast(session, player, wall, face, ((wall.getX() >> 4) << 4) + 2.5F, 10, 1);
    }

    // The client stops the player's front at the face, at this X, where it collides: its X velocity becomes 0 and it says HORIZONTAL_COLLISION. Returns where it ended and the violations Boar flagged.
    private Walk walkEast(Session session, BoarPlayer player, Vector3i wall, float face, float x, int still, int firstTick) throws Exception {
        return this.walkEast(session, player, wall.getZ() + 0.5F, face, x, still, firstTick);
    }

    // As above, along this Z
    private Walk walkEast(Session session, BoarPlayer player, float z, float face, float x, int still, int firstTick) throws Exception {
        List<Violation> violations = new CopyOnWriteArrayList<>();
        ViolationListener listener = violation -> {
            if (violation.player() == player) {
                violations.add(violation);
            }
        };
        Boar.getInstance().getViolationRegistry().register(listener);
        try {
            Vec3 velocity = Vec3.ZERO.clone();
            long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
            int ticks = still + 80;
            for (int tick = 1; tick <= ticks; tick++) {
                boolean walking = tick > still;
                boolean collided = false;
                if (walking) {
                    Vec3 input = MathUtil.getInputVector(new Vec3(0, 0, 0.3F * 0.98F), 0.1F, -90);
                    velocity = velocity.add(input);
                    x += velocity.x;
                    z += velocity.z;
                    if (x + 0.3F > face) {
                        x = face - 0.3F;
                        velocity = new Vec3(0, velocity.y, velocity.z);
                        collided = true;
                    }
                    velocity = velocity.multiply(0.546F, 1, 0.546F);
                }
                this.answerLatency();
                PlayerAuthInputPacket input = authInput();
                input.setRotation(Vector3f.from(0, -90, -90));
                input.setPosition(Vector3f.from(x, 1 + 1.62001F, z));
                if (walking) {
                    input.getInputData().add(PlayerAuthInputData.UP);
                    input.setMotion(Vector2f.from(0, 0.3F));
                    input.setRawMoveVector(Vector2f.from(0, 0.3F));
                    input.setAnalogMoveVector(Vector2f.from(0, 0.3F));
                }
                if (collided) {
                    input.getInputData().add(PlayerAuthInputData.HORIZONTAL_COLLISION);
                }
                input.setDelta(Vector3f.from(velocity.x, -0.0784F, velocity.z));
                input.setTick(firstTick + tick - 1);
                this.client.session.get().sendPacket(input);
                Thread.sleep(50);
            }
            awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= before + ticks);
        } finally {
            Boar.getInstance().getViolationRegistry().unregister(listener);
        }
        return new Walk(x, firstTick + still + 80, violations.stream().map(violation -> violation.check().getClass().getSimpleName() + " " + violation.verbose()).toList());
    }

    // The player places an oak fence south of the server's fence and walks east into the gap between them, before the server sends the placed fence.
    // The client joins the two fences at once. The player fits between their posts, so only the bar that joins them stops it.
    @Test
    @EveryCheckedVersion
    void walksIntoTheBarOfAFenceItPlaced() throws Exception {
        SimpleItemDefinition fenceItem = new SimpleItemDefinition("minecraft:oak_fence", 1999, false);
        List<ItemDefinition> items = new ArrayList<>(ITEMS);
        items.add(fenceItem);
        this.server.items = items;
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        int fence = this.table().defaultIndex("minecraft:oak_fence");
        this.giveAndAcknowledge(session, player, 0, ItemData.builder().definition(fenceItem).count(64).blockDefinition(Definitions.ANY_BLOCK.getDefinition(fence)).build());

        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        int[] blocks = new int[4096];
        Arrays.fill(blocks, this.airRuntimeId);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                blocks[x << 8 | z << 4] = this.stoneRuntimeId;
            }
        }
        blocks[WALL_X << 8 | FENCE_Z << 4 | 1] = fence;
        this.sendChunk(chunkX, chunkZ, subChunk(0, blocks));
        Vector3i serverFence = Vector3i.from((chunkX << 4) + WALL_X, 1, (chunkZ << 4) + FENCE_Z);
        awaitOnLoop(session, () -> !player.compensatedWorld.getBlockState(serverFence, 0).isAir());

        float x = (chunkX << 4) + 2.5F;
        float z = serverFence.getZ() + 1;
        Vector3f eyes = Vector3f.from(x, 1 + 1.62001F, z);
        long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
        for (int tick = 1; tick <= 5; tick++) {
            this.answerLatency();
            PlayerAuthInputPacket input = authInput();
            input.setRotation(Vector3f.from(0, -90, -90));
            input.setPosition(eyes);
            input.setDelta(Vector3f.from(0, -0.0784F, 0));
            input.setTick(tick);
            this.client.session.get().sendPacket(input);
            Thread.sleep(50);
        }
        awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= before + 5);
        Vector3i placed = serverFence.add(0, 0, 1);
        this.client.session.get().sendPacket(place(placed.sub(0, 1, 0), eyes, ItemData.builder().definition(fenceItem).count(64).blockDefinition(Definitions.ANY_BLOCK.getDefinition(fence)).build()));
        awaitOnLoop(session, () -> RECORDER.received.contains(InventoryTransactionPacket.class));
        assertEquals("minecraft:oak_fence", onLoop(session, () -> player.compensatedWorld.getBlockState(placed, 0).block().toString()));

        float bar = serverFence.getX() + 0.375F;
        Walk walk = this.walkEast(session, player, z, bar, x, 0, 6);
        assertEquals(bar - 0.3F, walk.x(), 1e-6F);
        assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: prediction"));
        assertEquals(List.of(), walk.violations());
        this.assertNothingFailed();
    }

    // Boar takes the custom block for a full cube, so a click on it places the stone above it.
    @Test
    @EveryCheckedVersion
    void placesABlockOnACustomBlock() throws Exception {
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(plainBlock("cubecraft:lamp"))));
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));
        int lamp = this.customRuntimeId(session, player);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, lamp, 5);

        Vector3i clicked = feet.add(2, -1, 0);
        this.client.session.get().sendPacket(place(clicked, eyes(feet), stones(64, 1)));
        InventoryTransactionPacket placed = null;
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
        for (BedrockPacket packet; placed == null && (packet = this.server.received.poll(deadline - System.nanoTime(), TimeUnit.NANOSECONDS)) != null; ) {
            if (packet instanceof InventoryTransactionPacket transaction && transaction.getTransactionType() == InventoryTransactionType.ITEM_USE) {
                placed = transaction;
            }
        }
        assertNotNull(placed, "the placement did not reach the server");
        assertEquals(clicked, placed.getBlockPosition());
        assertEquals("minecraft:stone", onLoop(session, () -> player.compensatedWorld.getBlockState(clicked.add(0, 1, 0), 0).block().toString()));
        this.assertNothingFailed();
    }

    // A click on a custom block with minecraft:replaceable, like grass, places the stone in its place, as the client does.
    @Test
    void placesABlockIntoACustomGrass() throws Exception {
        NbtMap components = NbtMap.builder()
                .putCompound("minecraft:collision_box", NbtMap.builder().putBoolean("enabled", false).build())
                .putCompound("minecraft:replaceable", NbtMap.EMPTY)
                .build();
        // cubecraft:tall_grass sorts after stone and air by name hash, so it moves neither.
        BlockPropertyData grass = new BlockPropertyData("cubecraft:tall_grass", NbtMap.builder().putCompound("components", components).putCompound("vanilla_block_data", VANILLA_BLOCK_DATA).build());
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(grass)));
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));
        int grassId = this.customRuntimeId(session, player);

        // A stone floor at Y 0 with the grass on it, two blocks east of the player's feet
        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        Vector3i feet = Vector3i.from((chunkX << 4) + 3, 1, (chunkZ << 4) + 5);
        Vector3i clicked = feet.add(2, 0, 0);
        int[] blocks = new int[4096];
        Arrays.fill(blocks, this.airRuntimeId);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                blocks[x << 8 | z << 4] = this.stoneRuntimeId;
            }
        }
        blocks[(clicked.getX() & 15) << 8 | (clicked.getZ() & 15) << 4 | 1] = grassId;
        this.sendChunk(chunkX, chunkZ, subChunk(0, blocks));
        awaitOnLoop(session, () -> player.compensatedWorld.getBlockState(clicked, 0).block().toString().equals("cubecraft:tall_grass"));

        List<String> violations = this.violationsWhile(player, () -> {
            for (int tick = 1; tick <= 5; tick++) {
                this.answerLatency();
                PlayerAuthInputPacket input = authInput();
                input.setPosition(eyes(feet));
                input.setDelta(Vector3f.from(0, -0.0784F, 0));
                input.setTick(tick);
                this.client.session.get().sendPacket(input);
                Thread.sleep(50);
            }
            this.client.session.get().sendPacket(place(clicked, eyes(feet), stones(64, 1)));
            InventoryTransactionPacket placed = null;
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            for (BedrockPacket packet; placed == null && (packet = this.server.received.poll(deadline - System.nanoTime(), TimeUnit.NANOSECONDS)) != null; ) {
                if (packet instanceof InventoryTransactionPacket transaction && transaction.getTransactionType() == InventoryTransactionType.ITEM_USE) {
                    placed = transaction;
                }
            }
            assertNotNull(placed, "the placement did not reach the server");
            return null;
        });
        assertEquals(List.of(), violations);
        assertEquals("minecraft:stone", onLoop(session, () -> player.compensatedWorld.getBlockState(clicked, 0).block().toString()));
        assertTrue(onLoop(session, () -> player.compensatedWorld.getBlockState(clicked.add(0, 1, 0), 0).isAir()));
        this.assertNothingFailed();
    }

    // A transfer from a server whose world default is creative to one whose default is survival, for a player of type DEFAULT. The world reset sends the next
    // server's default, so the client plays in survival there, and so does Boar.
    @Test
    void playsTheNextServersWorldDefaultAfterATransfer() throws Exception {
        this.server.levelGameType = GameType.CREATIVE;
        this.server.playerGameType = GameType.DEFAULT;
        FakeSpectrumServer next = this.nextServer();
        next.levelGameType = GameType.SURVIVAL;
        next.playerGameType = GameType.DEFAULT;
        try {
            Session session = this.spawn();
            BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
            this.answerUntil(session, () -> player.actorGameType.gameType == GameType.CREATIVE);
            session.transfer(next.address()).get(10, TimeUnit.SECONDS);
            this.answerUntil(session, () -> player.actorGameType.gameType == GameType.SURVIVAL);
            this.assertNothingFailed();
        } finally {
            next.close();
        }
    }

    // Each player keeps the break mode of the StartGame its client was sent, which Boar does not change.
    @Test
    void keepsTheBreakModeOfTheClientsStartGame() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        GameContent.BreakMode expected = this.startGame.isServerAuthoritativeBlockBreaking() ? GameContent.BreakMode.SERVER_AUTHORITATIVE : GameContent.BreakMode.LEGACY;
        assertEquals(expected, player.gameContent.breakMode());
        this.assertNothingFailed();
    }

    // A transfer sends the client no StartGame, so the player keeps the break mode of its first server, also when the next server's StartGame has the other one.
    @Test
    void keepsTheBreakModeOfTheFirstServerOverATransfer() throws Exception {
        FakeSpectrumServer next = this.nextServer();
        try {
            Session session = this.spawn();
            BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
            boolean first = this.startGame.isServerAuthoritativeBlockBreaking();
            next.serverAuthoritativeBlockBreaking = !first;
            session.transfer(next.address()).get(10, TimeUnit.SECONDS);
            assertSame(player, Boar.getInstance().getPlayerManager().get(session));
            assertEquals(first ? GameContent.BreakMode.SERVER_AUTHORITATIVE : GameContent.BreakMode.LEGACY, onLoop(session, () -> player.gameContent.breakMode()));
            this.assertNothingFailed();
        } finally {
            next.close();
        }
    }

    // A permutation makes the open state of a block of 2.5 seconds unbreakable. The client's progress on that state stays 0 (PlayerDestroy::getDestroyProgress), so Boar drops a survival
    // player's breaks of it, as it does for bedrock, and still passes the breaks of the closed state.
    @Test
    void dropsTheBreaksOfOnlyTheStateAPermutationMakesUnbreakable() throws Exception {
        NbtMap open = NbtMap.builder().putString("name", "open").putList("enum", NbtType.BYTE, (byte) 0, (byte) 1).build();
        NbtMap unbreakable = NbtMap.builder().putCompound("minecraft:destructible_by_mining", NbtMap.builder().putFloat("value", -1).build()).build();
        // cubecraft:strongbox sorts after stone and air by name hash, so it moves neither.
        BlockPropertyData vault = new BlockPropertyData("cubecraft:strongbox", NbtMap.builder()
                .putList("properties", NbtType.COMPOUND, open)
                .putCompound("components", NbtMap.builder().putCompound("minecraft:destructible_by_mining", NbtMap.builder().putFloat("value", 2.5F).build()).build())
                .putList("permutations", NbtType.COMPOUND, NbtMap.builder().putString("condition", "q.block_state('open')").putCompound("components", unbreakable).build())
                .putCompound("vanilla_block_data", VANILLA_BLOCK_DATA)
                .build());
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(vault)));
        BoarPlayer player = this.inSurvival(session);
        int first = this.customRuntimeId(session, player);
        Vector3i feet = this.standEast(session, player, 1, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        List<Vector3i> spots = List.of(feet.add(1, 0, 0), feet.add(2, 0, 0));
        for (int state = 0; state < 2; state++) {
            this.putBlock(session, player, spots.get(state), first + state);
        }
        List<Boolean> breakable = onLoop(session, () -> spots.stream().map(spot -> BlockUtil.determineCanBreak(player, player.compensatedWorld.getBlockState(spot, 0))).sorted().toList());
        assertEquals(List.of(false, true), breakable);
        this.assertNothingFailed();
    }

    // PlayerDestroy::getDestroyProgress takes the seconds of the first item_specific_speeds entry that names the held item, else the state's, and gives progress only for seconds of 0 or more.
    // Boar passes a survival player's breaks by the same rule, with the item in Boar's own hand, and passes every break of a creative player.
    @Test
    void breaksACustomBlockByTheSecondsOfTheHeldItem() throws Exception {
        SimpleItemDefinition pickaxe = new SimpleItemDefinition("cubecraft:pickaxe", 5001, ItemVersion.DATA_DRIVEN, true, NbtMap.EMPTY);
        SimpleItemDefinition stick = new SimpleItemDefinition("cubecraft:stick", 5002, ItemVersion.DATA_DRIVEN, true, NbtMap.EMPTY);
        this.server.items = itemsWith(pickaxe, stick);
        NbtMap kind = NbtMap.builder().putString("name", "kind").putList("enum", NbtType.INT, 0, 1, 2, 3).build();
        NbtMap pickaxeOnly = NbtMap.builder().putFloat("value", -1).putList("item_specific_speeds", NbtType.COMPOUND,
                NbtMap.builder().putCompound("item", NbtMap.builder().putString("Name", "cubecraft:pickaxe").build()).putFloat("destroy_speed", 1).build()).build();
        List<NbtMap> permutations = new ArrayList<>();
        List<NbtMap> minings = List.of(pickaxeOnly, NbtMap.builder().putFloat("value", Float.NaN).build(), NbtMap.builder().putFloat("value", -2).build());
        for (int k = 0; k < minings.size(); k++) {
            permutations.add(NbtMap.builder().putString("condition", "q.block_state('kind') == " + k).putCompound("components", NbtMap.builder().putCompound("minecraft:destructible_by_mining", minings.get(k)).build()).build());
        }
        // cubecraft:strongbox sorts after stone and air by name hash, so it moves neither.
        BlockPropertyData strongbox = new BlockPropertyData("cubecraft:strongbox", NbtMap.builder()
                .putList("properties", NbtType.COMPOUND, kind)
                .putCompound("components", NbtMap.builder().putCompound("minecraft:destructible_by_mining", NbtMap.builder().putFloat("value", 2.5F).build()).build())
                .putList("permutations", NbtType.COMPOUND, permutations)
                .putCompound("vanilla_block_data", VANILLA_BLOCK_DATA)
                .build());
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(strongbox)));
        BoarPlayer player = this.inSurvival(session);
        int first = this.customRuntimeId(session, player);
        Vector3i feet = this.standEast(session, player, 1, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        List<Vector3i> spots = new ArrayList<>();
        for (int state = 0; state < 4; state++) {
            spots.add(feet.add(1 + state, 0, 0));
            this.putBlock(session, player, spots.get(state), first + state);
        }
        Map<String, List<Boolean>> breakable = new LinkedHashMap<>();
        for (SimpleItemDefinition item : List.of(pickaxe, stick)) {
            this.giveAndAcknowledge(session, player, 0, ItemData.builder().definition(item).count(1).build());
            this.client.session.get().sendPacket(hold(0));
            awaitOnLoop(session, () -> player.compensatedInventory.heldItemSlot == 0 && item.getIdentifier().equals(player.compensatedInventory.inventoryContainer.getHeldItemCache().getData().getDefinition().getIdentifier()));
            breakable.put("survival " + item.getIdentifier(), onLoop(session, () -> spots.stream().map(spot -> BlockUtil.determineCanBreak(player, player.compensatedWorld.getBlockState(spot, 0))).toList()));
        }
        // A slot Boar has lost track of, which a cheat can cause on purpose, may hold any item, so Boar takes the state's own seconds.
        onLoop(session, () -> {
            player.compensatedInventory.inventoryContainer.set(0, UnknownItem.of(1));
            return null;
        });
        breakable.put("survival boar:unknown", onLoop(session, () -> spots.stream().map(spot -> BlockUtil.determineCanBreak(player, player.compensatedWorld.getBlockState(spot, 0))).toList()));
        SetPlayerGameTypePacket creative = new SetPlayerGameTypePacket();
        creative.setGamemode(GameType.CREATIVE.ordinal());
        this.server.send(creative);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetPlayerGameTypePacket.class);
        awaitOnLoop(session, () -> player.actorGameType.gameType == GameType.CREATIVE);
        breakable.put("creative", onLoop(session, () -> spots.stream().map(spot -> BlockUtil.determineCanBreak(player, player.compensatedWorld.getBlockState(spot, 0))).toList()));
        Map<String, List<Boolean>> expected = new LinkedHashMap<>();
        expected.put("survival cubecraft:pickaxe", List.of(true, false, false, true));
        expected.put("survival cubecraft:stick", List.of(false, false, false, true));
        expected.put("survival boar:unknown", List.of(false, false, false, true));
        expected.put("creative", List.of(true, true, true, true));
        assertEquals(expected, breakable);
        this.assertNothingFailed();
    }

    // A custom block whose minecraft:friction value is 0.02 is as slippery as ice to the client, whose friction is 1 minus the value.
    // The player walks east on a floor of it, then lets go and slides, with no violations.
    @Test
    @EveryCheckedVersion
    void walksAndStopsOnACustomIceFloor() throws Exception {
        NbtMap components = NbtMap.builder().putCompound("minecraft:friction", NbtMap.builder().putFloat("value", 0.02F).build()).build();
        BlockPropertyData ice = new BlockPropertyData("cubecraft:tiles", NbtMap.builder().putCompound("components", components).putCompound("vanilla_block_data", VANILLA_BLOCK_DATA).build());
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(ice)));
        BoarPlayer player = this.inSurvival(session);
        int iceId = this.customRuntimeId(session, player);

        float friction = 1 - 0.02F;
        // Where the player is when it lets go, and where it ends
        float[] x = new float[2];
        Vector3i[] feet = new Vector3i[1];
        List<String> violations = this.violationsWhile(player, () -> {
            feet[0] = this.standOnAFloor(session, this.airRuntimeId, iceId, 5);
            // As the client moves on a block of this friction (GroundTravelTypeSystemImpl::_calcGroundFrictionV2): its input times 0.98 at speed 0.1 times (0.546 / (friction * 0.91))^3 a tick, and velocity times friction * 0.91 after each tick.
            float drag = friction * 0.91F;
            float ratio = 0.54600006F / drag;
            float speed = ratio * ratio * ratio * 0.1F;
            x[1] = feet[0].getX() + 0.5F;
            Vec3 velocity = Vec3.ZERO.clone();
            long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
            for (int tick = 6, walked = 0; walked < 60; tick++, walked++) {
                boolean walking = walked < 20;
                if (walking) {
                    velocity = velocity.add(MathUtil.getInputVector(new Vec3(0, 0, 0.3F * 0.98F), speed, -90));
                }
                x[1] += velocity.x;
                velocity = velocity.multiply(drag, 1, drag);
                if (walked == 19) {
                    x[0] = x[1];
                }
                this.answerLatency();
                PlayerAuthInputPacket input = authInput();
                input.setRotation(Vector3f.from(0, -90, -90));
                input.setPosition(Vector3f.from(x[1], feet[0].getY() + 1.62001F, feet[0].getZ() + 0.5F));
                if (walking) {
                    input.getInputData().add(PlayerAuthInputData.UP);
                    input.setMotion(Vector2f.from(0, 0.3F));
                    input.setRawMoveVector(Vector2f.from(0, 0.3F));
                    input.setAnalogMoveVector(Vector2f.from(0, 0.3F));
                }
                input.setDelta(Vector3f.from(velocity.x, -0.0784F, 0));
                input.setTick(tick);
                this.client.session.get().sendPacket(input);
                Thread.sleep(50);
            }
            awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= before + 60);
            return null;
        });
        // On ice the player slides more than 0.4 blocks after it lets go, where on stone it would stop within 0.08.
        assertTrue(x[1] - x[0] > 0.4F, "slid " + (x[1] - x[0]));
        assertEquals(List.of(), violations);
        assertEquals(friction, onLoop(session, () -> player.compensatedWorld.getBlockState(feet[0].sub(0, 1, 0), 0).getFriction()));
        assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: prediction"));
        assertTrue(onLoop(session, () -> player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)));
        this.assertNothingFailed();
    }

    // A server sends the item of its custom block named after the block, with version NONE, as Geyser and dragonfly do. The client places the block's first state, and so does Boar, before the server sends the block.
    @Test
    @EveryCheckedVersion
    void standsOnTheCustomBlockItPlacedBeforeTheServerSendsIt() throws Exception {
        SimpleItemDefinition tilesItem = new SimpleItemDefinition("cubecraft:tiles", -600, ItemVersion.NONE, false, null);
        List<ItemDefinition> items = new ArrayList<>(ITEMS);
        items.add(tilesItem);
        this.server.items = items;
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), false, List.of(plainBlock("cubecraft:tiles"))));
        BoarPlayer player = this.inSurvival(session);
        int tiles = this.customRuntimeId(session, player);
        ItemData tilesStack = ItemData.builder().definition(tilesItem).count(64).blockDefinition(Definitions.ANY_BLOCK.getDefinition(tiles)).usingNetId(true).netId(1).build();
        this.giveAndAcknowledge(session, player, 0, tilesStack);

        // A stone floor at Y 0 with a hole east of the player's feet
        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        Vector3i feet = Vector3i.from((chunkX << 4) + 3, 1, (chunkZ << 4) + 5);
        Vector3i hole = feet.add(1, -1, 0);
        int[] blocks = new int[4096];
        Arrays.fill(blocks, this.airRuntimeId);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                blocks[x << 8 | z << 4] = this.stoneRuntimeId;
            }
        }
        blocks[(hole.getX() & 15) << 8 | (hole.getZ() & 15) << 4] = this.airRuntimeId;
        this.sendChunk(chunkX, chunkZ, subChunk(0, blocks));
        awaitOnLoop(session, () -> !player.compensatedWorld.getBlockState(feet.sub(0, 1, 0), 0).isAir());

        List<String> violations = this.violationsWhile(player, () -> {
            int tick = 1;
            for (; tick <= 5; tick++) {
                this.answerLatency();
                PlayerAuthInputPacket input = authInput();
                input.setPosition(eyes(feet));
                input.setDelta(Vector3f.from(0, -0.0784F, 0));
                input.setTick(tick);
                this.client.session.get().sendPacket(input);
                Thread.sleep(50);
            }

            // A click on the east face of the floor under the player's feet fills the hole.
            InventoryTransactionPacket place = place(feet.sub(0, 1, 0), eyes(feet), tilesStack);
            place.setBlockFace(5);
            place.setClickPosition(Vector3f.from(1, 0.5F, 0.5F));
            this.client.session.get().sendPacket(place);
            awaitOnLoop(session, () -> RECORDER.received.contains(InventoryTransactionPacket.class));
            assertEquals("cubecraft:tiles", onLoop(session, () -> player.compensatedWorld.getBlockState(hole, 0).block().toString()));
            assertEquals(tiles, onLoop(session, () -> player.gameContent.blocks().fromIntermediary().applyAsInt(player.compensatedWorld.getBlockState(hole, 0).intermediaryId())));

            // Walks east for 15 ticks, as the client moves on stone, then stops with its whole width over the placed block. The server never sends the block.
            float x = feet.getX() + 0.5F;
            Vec3 velocity = Vec3.ZERO.clone();
            long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
            int last = tick + 15 + 20;
            for (int walked = 0; tick < last; tick++, walked++) {
                boolean walking = walked < 15;
                if (walking) {
                    velocity = velocity.add(MathUtil.getInputVector(new Vec3(0, 0, 0.3F * 0.98F), 0.1F, -90));
                }
                x += velocity.x;
                velocity = velocity.multiply(0.546F, 1, 0.546F);
                this.answerLatency();
                PlayerAuthInputPacket input = authInput();
                input.setRotation(Vector3f.from(0, -90, -90));
                input.setPosition(Vector3f.from(x, feet.getY() + 1.62001F, feet.getZ() + 0.5F));
                if (walking) {
                    input.getInputData().add(PlayerAuthInputData.UP);
                    input.setMotion(Vector2f.from(0, 0.3F));
                    input.setRawMoveVector(Vector2f.from(0, 0.3F));
                    input.setAnalogMoveVector(Vector2f.from(0, 0.3F));
                }
                input.setDelta(Vector3f.from(velocity.x, -0.0784F, 0));
                input.setTick(tick);
                this.client.session.get().sendPacket(input);
                Thread.sleep(50);
            }
            awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= before + 35);
            assertTrue(x - 0.3F > hole.getX() && x + 0.3F < hole.getX() + 1, "x " + x);
            return null;
        });
        assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: prediction"));
        assertTrue(onLoop(session, () -> player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)));
        assertEquals(List.of(), violations);
        assertEquals("cubecraft:tiles", onLoop(session, () -> player.compensatedWorld.getBlockState(hole, 0).block().toString()));
        this.assertNothingFailed();
    }

    // The server sent the chunk the player is in, and Boar has looked once for chunks out of view. An input claims a position 1000 blocks east, which Boar does not take.
    // The chunk is in view of Boar's position, so Boar keeps it when it looks again.
    @Test
    void keepsTheChunkAroundItsPositionWhenAnInputClaimsAFarOne() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3f start = this.startGame.getPlayerPosition();
        int chunkX = start.getFloorX() >> 4;
        int chunkZ = start.getFloorZ() >> 4;
        this.sendChunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(session, () -> player.compensatedWorld.getChunk(chunkX, chunkZ) != null);
        this.inputs(session, 1, 3);
        onLoop(session, () -> {
            player.compensatedWorld.yeetOutOfRangeChunks();
            return null;
        });
        assertNotNull(onLoop(session, () -> player.compensatedWorld.getChunk(chunkX, chunkZ)));

        this.inputs(session, start.add(1000, 0, 0), 4, 1);
        onLoop(session, () -> {
            player.compensatedWorld.yeetOutOfRangeChunks();
            return null;
        });
        assertNotNull(onLoop(session, () -> player.compensatedWorld.getChunk(chunkX, chunkZ)));
        this.assertNothingFailed();
    }

    // The client ticks no faster than real time, also after its spawn. Of 60 inputs sent at once after the spawn, only those the Timer's balance allows reach the server.
    @Test
    void cancelsInputsFasterThanRealTimeAfterTheSpawn() throws Exception {
        this.spawn();
        assertTrue(this.inputsReachingTheServer(1, 60, 0) < 30);
        this.assertNothingFailed();
    }

    // The join's loading screen gives a credit of 1 second, so 15 inputs sent at once after the spawn all reach the server.
    @Test
    void passesABurstOfInputsAfterTheSpawn() throws Exception {
        this.spawn();
        assertEquals(15, this.inputsReachingTheServer(1, 15, 0));
        this.assertNothingFailed();
    }

    // As above, during the loading screen of a change of dimension, which gives a credit of 1 second, 20 inputs.
    @Test
    void cancelsInputsFasterThanRealTimeInALoadingScreen() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.inputs(session, 1, 5);
        ChangeDimensionPacket change = new ChangeDimensionPacket();
        change.setDimension(1);
        change.setPosition(this.startGame.getPlayerPosition());
        change.setLoadingScreenId(3);
        this.server.send(change);
        this.server.send(new Flush());
        this.answerLatencyAfter(ChangeDimensionPacket.class);
        awaitOnLoop(session, () -> player.inLoadingScreen);
        assertTrue(this.inputsReachingTheServer(6, 60, 0) < 30);
        this.assertNothingFailed();
    }

    // Inputs 50 ms apart after the spawn, at the client's rate, all reach the server.
    @Test
    void passesInputsAtTheClientsRateAfterTheSpawn() throws Exception {
        this.spawn();
        assertEquals(60, this.inputsReachingTheServer(1, 60, 50));
        this.assertNothingFailed();
    }

    // Sends this many inputs at the StartGame position from this tick on, this many milliseconds apart. Returns how many of them reach the server.
    private long inputsReachingTheServer(int firstTick, int count, long apart) throws Exception {
        for (int tick = firstTick; tick < firstTick + count; tick++) {
            PlayerAuthInputPacket input = authInput();
            input.setPosition(this.startGame.getPlayerPosition());
            input.setTick(tick);
            this.client.session.get().sendPacket(input);
            if (apart > 0) {
                Thread.sleep(apart);
            }
        }
        this.client.session.get().sendPacket(hold(0));
        long reached = 0;
        for (BedrockPacket packet; !((packet = this.server.await()) instanceof MobEquipmentPacket); ) {
            if (packet instanceof PlayerAuthInputPacket input && input.getTick() >= firstTick) {
                reached++;
            }
        }
        return reached;
    }

    // With mitigations off, the player stands at the west edge of the only chunk the server sent, and an input claims a position 1000 blocks east, in a chunk the server
    // never sent. That is more than a block past Boar's prediction, so Boar flags it.
    @Test
    void flagsAClaimIntoAnUnloadedChunkWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3f edge = this.standAtTheWestEdgeOfTheChunk(session, player);
        assertEquals(1, this.violationsWhile(player, () -> {
            this.standStill(session, edge.add(1000, 0, 0), 13, 1);
            return null;
        }).size());
        this.assertNothingFailed();
    }

    // As above, but the input claims a position 0.6 blocks west, in the chunk west of the edge that the server never sent, and the next inputs stand still there. A step
    // over the edge is within a block of Boar's prediction, so Boar does not flag it.
    @Test
    void passesAStepIntoAChunkTheServerNeverSentWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3f edge = this.standAtTheWestEdgeOfTheChunk(session, player);
        assertEquals(List.of(), this.violationsWhile(player, () -> {
            this.standStill(session, edge.sub(0.6F, 0, 0), 13, 5);
            return null;
        }));
        this.assertNothingFailed();
    }

    // As above, but after the step over the edge the player moves a block west at each of 10 inputs. The client does not move the player in a column the server never sent,
    // and finds the column by the floored x, so Boar flags each move from a claim there, also the first from 0.1 west of the edge: one flag, and 9 more in the flag's cooldown.
    @Test
    void flagsEachMoveAfterAStepIntoAChunkTheServerNeverSentWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3f edge = this.standAtTheWestEdgeOfTheChunk(session, player);
        this.standStill(session, edge.sub(0.6F, 0, 0), 13, 1);
        List<String> violations = this.violationsWhile(player, () -> {
            for (int move = 1; move <= 10; move++) {
                this.standStill(session, edge.sub(0.6F + move, 0, 0), 13 + move, 1);
            }
            return null;
        });
        assertEquals(1, violations.size(), violations.toString());
        Prediction prediction = (Prediction) player.getCheckHolder().get(Prediction.class);
        Field suppressed = Prediction.class.getDeclaredField("suppressedFails");
        suppressed.setAccessible(true);
        assertEquals(9, onLoop(session, () -> suppressed.getInt(prediction)));
        this.assertNothingFailed();
    }

    // As above, but the server has sent the column and the client does not answer it. A move from right after it can come from a client whose answer is on its way, and one from a second later cannot.
    @Test
    void flagsEachMoveInAChunkTheClientLeavesUnansweredWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3f edge = this.standAtTheWestEdgeOfTheChunk(session, player);
        this.answerLatency();
        this.server.send(chunk((edge.getFloorX() >> 4) - 1, edge.getFloorZ() >> 4, stoneFloor(this.airRuntimeId, this.stoneRuntimeId)));
        this.server.send(new Flush());
        this.client.await(LevelChunkPacket.class);

        assertEquals(List.of(), this.violationsWhile(player, () -> {
            this.walkWest(session, edge.sub(0.6F, 0, 0), 13, 5);
            return null;
        }));
        Thread.sleep(1000);
        List<String> violations = this.violationsWhile(player, () -> {
            this.walkWest(session, edge.sub(5.6F, 0, 0), 18, 5);
            return null;
        });
        assertEquals(1, violations.size(), violations.toString());
        assertEquals(4, this.suppressedFails(session, player));
        this.assertNothingFailed();
    }

    // Inputs a block further west each, from this position of the eyes and this tick on, from a client that answers no latency packet.
    private void walkWest(Session session, Vector3f eyes, int firstTick, int count) throws Exception {
        long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
        for (int move = 0; move < count; move++) {
            PlayerAuthInputPacket input = authInput();
            input.setPosition(eyes.sub(move, 0, 0));
            input.setDelta(Vector3f.from(0, -0.0784F, 0));
            input.setTick(firstTick + move);
            this.client.session.get().sendPacket(input);
            Thread.sleep(50);
        }
        awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= before + count);
    }

    // With mitigations off, the player on a stone floor claims a move of a block east at each of 10 inputs, with a velocity of a block a tick at the end of each. Boar flags the
    // first, and starts the next tick from its own velocity, not the claimed one, so it flags every move: one flag, and 9 more in the flag's cooldown.
    @Test
    void flagsEachFastMoveWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 12);
        List<String> violations = this.violationsWhile(player, () -> {
            long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
            for (int move = 1; move <= 10; move++) {
                this.answerLatency();
                PlayerAuthInputPacket input = authInput();
                input.setPosition(eyes(feet).add(move, 0, 0));
                input.setDelta(Vector3f.from(1, -0.0784F, 0));
                input.setTick(12 + move);
                this.client.session.get().sendPacket(input);
                Thread.sleep(50);
            }
            awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= before + 10);
            return null;
        });
        assertEquals(1, violations.size(), violations.toString());
        Prediction prediction = (Prediction) player.getCheckHolder().get(Prediction.class);
        Field suppressed = Prediction.class.getDeclaredField("suppressedFails");
        suppressed.setAccessible(true);
        assertEquals(9, onLoop(session, () -> suppressed.getInt(prediction)));
        this.assertNothingFailed();
    }

    // With mitigations off, the player on a stone floor moves 0.3 east with a velocity of 0.1638 at one of the player's first 10 inputs, which Boar does not flag, and then 0.1638 east with a velocity of 0.0894. Boar took the claimed velocity at the input it does not flag, so the next move passes.
    @Test
    void passesAMoveAfterAnUncheckedOneWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 12);
        List<String> violations = this.violationsWhile(player, () -> {
            onLoop(session, () -> player.tick = 3);
            this.claimEast(session, feet, 0.3F, 0.1638F, 13);
            onLoop(session, () -> player.tick = 13);
            this.claimEast(session, feet, 0.3F + 0.1638F, 0.0894F, 14);
            return null;
        });
        assertEquals(List.of(), violations);
        this.assertNothingFailed();
    }

    // With mitigations off, Boar takes the player on a stone floor to move half a block east this tick, but the client is slower, as in a cobweb Boar did not see: it moves
    // 0.05 with a velocity of 0.0273, and then 0.0273. Boar flags the first move and takes the slower velocity, so the second passes.
    @Test
    void takesTheVelocityOfAClientSlowerThanBoarAfterAFlagWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 12);
        List<String> violations = this.violationsWhile(player, () -> {
            onLoop(session, () -> player.stateVector.velocity = new Vec3(0.5F, -0.0784F, 0));
            this.claimEast(session, feet, 0.05F, 0.0273F, 13);
            this.claimEast(session, feet, 0.05F + 0.0273F, 0.0149F, 14);
            return null;
        });
        assertEquals(1, violations.size(), violations.toString());
        Prediction prediction = (Prediction) player.getCheckHolder().get(Prediction.class);
        Field suppressed = Prediction.class.getDeclaredField("suppressedFails");
        suppressed.setAccessible(true);
        assertEquals(0, onLoop(session, () -> suppressed.getInt(prediction)));
        this.assertNothingFailed();
    }

    // With Prediction in disabled-checks and mitigations off, the player on a stone floor moves half a block east. Boar has no Prediction check to ask, and takes the claim.
    @Test
    void takesTheClaimWithThePredictionCheckDisabledAndMitigationsOff() throws Exception {
        Boar.getConfig().disabledChecks().add("Prediction");
        try {
            Session session = this.spawn();
            BoarPlayer player = this.inSurvival(session);
            onLoop(session, () -> {
                player.setDisableMitigations(true);
                return null;
            });
            Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 12);
            this.claimEast(session, feet, 0.5F, 0.1F, 13);
            assertEquals(eyes(feet).add(0.5F, 0, 0).getX(), onLoop(session, () -> player.stateVector.position.x));
            this.assertNothingFailed();
        } finally {
            Boar.getConfig().disabledChecks().remove("Prediction");
        }
    }

    // An input of the player standing this far east of these feet on the floor, with this velocity east at the end of the tick
    private void claimEast(Session session, Vector3i feet, float east, float velocity, int tick) throws Exception {
        long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
        this.answerLatency();
        PlayerAuthInputPacket input = authInput();
        input.setPosition(eyes(feet).add(east, 0, 0));
        input.setDelta(Vector3f.from(velocity, -0.0784F, 0));
        input.setTick(tick);
        this.client.session.get().sendPacket(input);
        awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= before + 1);
        Thread.sleep(50);
    }

    // With mitigations off, the player walks east on a stone floor up to the chunk east of it, which the server has not sent. The client takes that chunk as a wall and keeps the player's velocity, for 10 inputs.
    // Then the server sends the chunk, and the player walks on from that velocity for 20 inputs. Boar keeps its velocity too, and flags nothing.
    @Test
    void passesAWalkOnAfterAChunkArrivesLateWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<String> violations = this.violationsWhile(player, () -> this.walkIntoAChunkThatArrivesLate(session, player, true));
        assertEquals(List.of(), violations);
        assertEquals(0, this.suppressedFails(session, player));
        this.assertNothingFailed();
    }

    // As above, with mitigations on. When the chunk arrives, Boar's velocity is the one the client kept.
    @Test
    void keepsTheVelocityWhileTheChunkIsMissingWithMitigationsOn() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<List<Float>> velocities = new ArrayList<>();
        List<String> violations = this.violationsWhile(player, () -> {
            velocities.addAll(this.walkIntoAChunkThatArrivesLate(session, player, false));
            return null;
        });
        for (int axis = 0; axis < 3; axis++) {
            assertEquals(velocities.get(0).get(axis), velocities.get(1).get(axis), 1.0E-6F);
        }
        assertEquals(List.of(), violations);
        this.assertNothingFailed();
    }

    // The walk above, with mitigations off or on. Returns the client's velocity at the end of its last input before the chunk arrives, and Boar's at that time.
    private List<List<Float>> walkIntoAChunkThatArrivesLate(Session session, BoarPlayer player, boolean mitigationsOff) throws Exception {
        Vector3f start = this.standInTheChunk(session, player, 14, mitigationsOff);
        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        float x = start.getX();
        Vec3 velocity = Vec3.ZERO.clone();
        List<List<Float>> atArrival = new ArrayList<>();
        int tick = 13;
        float wall = ((chunkX + 1) << 4) - 0.3F;
        int atTheWall = 0;
        boolean sent = false;
        for (int after = 0; after < 20; ) {
            velocity = velocity.add(MathUtil.getInputVector(new Vec3(0, 0, 0.98F), 0.1F, -90));
            x += velocity.x;
            velocity = velocity.multiply(0.546F, 1, 0.546F);
            // The missing chunk stops the player's box, 0.6 wide.
            if (!sent && x >= wall) {
                x = wall;
                atTheWall++;
            }
            this.walkEast(session, Vector3f.from(x, start.getY(), start.getZ()), velocity.x, tick++);
            if (sent) {
                after++;
            } else if (atTheWall == 10) {
                this.sendChunk(chunkX + 1, chunkZ, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
                this.awaitTheFloorAt(session, player, Vector3i.from((chunkX + 1) << 4, 0, chunkZ << 4));
                atArrival.add(List.of(velocity.x, -0.0784F, 0F));
                atArrival.add(onLoop(session, () -> List.of(player.stateVector.velocity.x, player.stateVector.velocity.y, player.stateVector.velocity.z)));
                sent = true;
            }
        }
        return atArrival;
    }

    // An input of the player walking east at these eyes on the floor, with this velocity east at the end of the tick, after an answer to the latency.
    private void walkEast(Session session, Vector3f eyes, float velocity, int tick) throws Exception {
        long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
        this.answerLatency();
        PlayerAuthInputPacket input = authInput();
        input.setRotation(Vector3f.from(0, -90, -90));
        input.setPosition(eyes);
        input.getInputData().add(PlayerAuthInputData.UP);
        input.setMotion(Vector2f.from(0, 1));
        input.setRawMoveVector(Vector2f.from(0, 1));
        input.setAnalogMoveVector(Vector2f.from(0, 1));
        input.setDelta(Vector3f.from(velocity, -0.0784F, 0));
        input.setTick(tick);
        this.client.session.get().sendPacket(input);
        awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= before + 1);
        Thread.sleep(50);
    }

    // Boar forgets a column the server sent once it is more than 7 chunks past the view from the player, as the client has dropped it too, and keeps a column within
    // that. With a radius of 9 Boar's view is 10 chunks, so it forgets a column 19 chunks away and keeps one 17 away.
    @Test
    void forgetsASentColumnFarFromThePlayer() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        assertEquals(List.of(false, true), onLoop(session, () -> {
            float x = player.stateVector.position.x, z = player.stateVector.position.z;
            player.compensatedWorld.setViewDistance(9);
            int chunkX = (int) Math.floor(x) >> 4, chunkZ = (int) Math.floor(z) >> 4;
            player.compensatedWorld.markSent(player.compensatedWorld.getDimension(), chunkX + 19, chunkZ);
            player.compensatedWorld.markSent(player.compensatedWorld.getDimension(), chunkX + 17, chunkZ);
            player.compensatedWorld.yeetOutOfRangeChunks();
            return List.of(player.compensatedWorld.wasSentAt(x + 19 * 16, z), player.compensatedWorld.wasSentAt(x + 17 * 16, z));
        }));
        this.assertNothingFailed();
    }

    // With mitigations off, the server sends a stone floor in the chunk of the StartGame position, and the player stands on it at the chunk's west edge for 12 ticks.
    // Returns the position of the eyes.
    private Vector3f standAtTheWestEdgeOfTheChunk(Session session, BoarPlayer player) throws Exception {
        return this.standInTheChunk(session, player, 0, true);
    }

    // As above, on the block this far east of the chunk's west edge, with mitigations off or on.
    private Vector3f standInTheChunk(Session session, BoarPlayer player, int east, boolean mitigationsOff) throws Exception {
        onLoop(session, () -> {
            player.setDisableMitigations(mitigationsOff);
            return null;
        });
        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        Vector3i feet = Vector3i.from((chunkX << 4) + east, 1, (chunkZ << 4) + 5);
        this.sendChunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        this.awaitTheFloorAt(session, player, feet.sub(0, 1, 0));
        Vector3f edge = eyes(feet);
        this.standStill(session, edge, 1, 9);
        assertEquals(List.of(), this.violationsWhile(player, () -> {
            this.standStill(session, edge, 10, 3);
            return null;
        }));
        return edge;
    }

    // With mitigations off, the server sends no chunk, so the client does not move the player. Inputs that stand still do not flag, and an input that moves half a block does.
    @Test
    void flagsAMoveInAChunkTheServerNeverSentWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        Vector3f start = this.startGame.getPlayerPosition();
        List<String> still = this.violationsWhile(player, () -> {
            this.inputs(session, start, 1, 15);
            return null;
        });
        assertEquals(List.of(), still);
        List<String> moved = this.violationsWhile(player, () -> {
            this.inputs(session, start.add(0.5F, 0, 0), 16, 1);
            return null;
        });
        assertEquals(1, moved.size(), moved.toString());
        this.assertNothingFailed();
    }

    // With mitigations off, the player stands at the west edge of the only chunk the server sent and steps to 0.1 west of it, where the floored x is in the column the server
    // never sent and the truncated x is not. Then it moves 30 blocks west in one input, and Boar flags it.
    @Test
    void flagsALongMoveFromTheEdgeOfAChunkTheServerNeverSentWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3f edge = this.standAtTheWestEdgeOfTheChunk(session, player);
        this.standStill(session, edge.sub(0.6F, 0, 0), 13, 1);
        List<String> violations = this.violationsWhile(player, () -> {
            this.standStill(session, edge.sub(30.6F, 0, 0), 14, 1);
            return null;
        });
        assertEquals(1, violations.size(), violations.toString());
        this.assertNothingFailed();
    }

    // As above, but from 0.1 west of the edge the player flies along it, 2 blocks south and a block up at each of 15 inputs. Boar flags each: one flag, and 14 more in the
    // flag's cooldown.
    @Test
    void flagsFlyingAlongTheEdgeOfAChunkTheServerNeverSentWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3f edge = this.standAtTheWestEdgeOfTheChunk(session, player);
        this.standStill(session, edge.sub(0.6F, 0, 0), 13, 1);
        List<String> violations = this.violationsWhile(player, () -> {
            for (int move = 1; move <= 15; move++) {
                this.standStill(session, edge.add(-0.6F, move, 2 * move), 13 + move, 1);
            }
            return null;
        });
        assertEquals(1, violations.size(), violations.toString());
        assertEquals(14, this.suppressedFails(session, player));
        this.assertNothingFailed();
    }

    // As above, but from 0.1 west of the edge the player steps back a block east, into the chunk the server sent, and then flies there, a block up and 0.8 south at each of
    // 10 inputs. Boar flags the step, as the client does not move the player west of the edge, and takes the claim, so it predicts the flight from there and flags each input
    // of it in the flag's cooldown.
    @Test
    void flagsFlyingAfterAStepBackFromAChunkTheServerNeverSentWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3f edge = this.standAtTheWestEdgeOfTheChunk(session, player);
        this.standStill(session, edge.sub(0.6F, 0, 0), 13, 1);
        List<String> violations = this.violationsWhile(player, () -> {
            this.standStill(session, edge.add(0.5F, 0, 0), 14, 1);
            for (int move = 1; move <= 10; move++) {
                this.standStill(session, edge.add(0.5F, move, 0.8F * move), 14 + move, 1);
            }
            return null;
        });
        assertEquals(1, violations.size(), violations.toString());
        assertEquals(10, this.suppressedFails(session, player));
        this.assertNothingFailed();
    }

    // With mitigations off and a radius of 15, with the spawn points 100 chunks away, the server sent the column west of the start chunk, and the player went 30 chunks
    // east, where Boar and the client dropped both columns, and came back, and the server sent the start chunk again. The player steps 0.6 west of the edge into the column the client no longer has, which
    // Boar does not flag, and then moves 2 blocks west at each of 5 inputs. Boar flags each move: one flag, and 4 more in the flag's cooldown.
    @Test
    void flagsEachMoveInAColumnDroppedFarAwayWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3f edge = this.standAtTheWestEdgeOfTheChunk(session, player);
        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        onLoop(session, () -> {
            player.compensatedWorld.setViewDistance(15);
            player.compensatedWorld.markSent(player.compensatedWorld.getDimension(), chunkX - 1, chunkZ);
            for (SpawnSource source : List.of(SpawnSource.START_GAME_POSITION, SpawnSource.START_GAME_WORLD_SPAWN)) {
                player.compensatedWorld.markSpawn(source, player.compensatedWorld.getDimension(), (chunkX + 100) << 4, chunkZ << 4);
            }
            Vec3 here = player.stateVector.position;
            player.stateVector.position = here.add(30 * 16, 0, 0);
            player.compensatedWorld.yeetOutOfRangeChunks();
            player.stateVector.position = here;
            return null;
        });
        this.sendChunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        this.awaitTheFloorAt(session, player, Vector3i.from(chunkX << 4, 0, (chunkZ << 4) + 5));
        this.standStill(session, edge, 13, 2);
        List<String> step = this.violationsWhile(player, () -> {
            this.standStill(session, edge.sub(0.6F, 0, 0), 15, 2);
            return null;
        });
        assertEquals(List.of(), step);
        List<String> violations = this.violationsWhile(player, () -> {
            for (int move = 1; move <= 5; move++) {
                this.standStill(session, edge.sub(0.6F + 2 * move, 0, 0), 16 + move, 1);
            }
            return null;
        });
        assertEquals(1, violations.size(), violations.toString());
        assertEquals(4, this.suppressedFails(session, player));
        this.assertNothingFailed();
    }

    // With mitigations off and a radius of 15, the player went 30 chunks east, where Boar and the client dropped the start chunk, and came back, and the server did not send
    // it again. The client still holds it, as it keeps the columns within 7 chunks of its spawn (Player::moveSpawnView), so the player moves there, a tenth of a block east at
    // each of 5 inputs, and Boar flags nothing.
    @Test
    void passesMovesNearTheSpawnAfterGoingFarAwayWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3f edge = this.standAtTheWestEdgeOfTheChunk(session, player);
        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        assertEquals(List.of(false, true), onLoop(session, () -> {
            player.compensatedWorld.setViewDistance(15);
            Vec3 here = player.stateVector.position;
            player.stateVector.position = here.add(30 * 16, 0, 0);
            player.compensatedWorld.yeetOutOfRangeChunks();
            player.stateVector.position = here;
            return List.of(player.compensatedWorld.getChunk(chunkX, chunkZ) != null, player.compensatedWorld.wasSentAt(here.x, here.z));
        }));
        List<String> violations = this.violationsWhile(player, () -> {
            for (int move = 1; move <= 5; move++) {
                this.standStill(session, edge.add(0.1F * move, 0, 0), 12 + move, 1);
            }
            return null;
        });
        assertEquals(List.of(), violations);
        assertEquals(0, this.suppressedFails(session, player));
        this.assertNothingFailed();
    }

    // Waits up to 10 seconds, answering the latency, until Boar has the block below these feet.
    private void awaitTheFloorAt(Session session, BoarPlayer player, Vector3i below) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (!onLoop(session, () -> !player.compensatedWorld.getBlockState(below, 0).isAir())) {
            assertTrue(System.nanoTime() < deadline, "no floor within 10 seconds");
            this.answerLatency();
            Thread.sleep(20);
        }
    }

    // The fails of the Prediction check in the cooldown of its last flag.
    private int suppressedFails(Session session, BoarPlayer player) throws Exception {
        Prediction prediction = (Prediction) player.getCheckHolder().get(Prediction.class);
        Field suppressed = Prediction.class.getDeclaredField("suppressedFails");
        suppressed.setAccessible(true);
        return onLoop(session, () -> suppressed.getInt(prediction));
    }

    // Inputs standing on a floor at this position of the eyes, from this tick on, with the gravity that the floor stops
    private void standStill(Session session, Vector3f eyes, int firstTick, int count) throws Exception {
        long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
        for (int tick = firstTick; tick < firstTick + count; tick++) {
            this.answerLatency();
            PlayerAuthInputPacket input = authInput();
            input.setPosition(eyes);
            input.setDelta(Vector3f.from(0, -0.0784F, 0));
            input.setTick(tick);
            this.client.session.get().sendPacket(input);
            Thread.sleep(50);
        }
        awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= before + count);
    }

    // The player holds stone. The server sent a stone floor 3 chunks east, and the client clicks the top of a block of it whose coordinates add up to 0. The click is out of reach,
    // so Boar places nothing there, and the server does not get it. A click on the air at 0, 0, 0 is not out of reach.
    @Test
    void placesNoBlockOutOfReachWhoseCoordinatesAddUpToZero() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 0);
        Vector3f start = this.startGame.getPlayerPosition();
        int x = ((start.getFloorX() >> 4) + 3) * 16 + 5;
        Vector3i clicked = Vector3i.from(x, 0, -x);
        this.sendChunk(x >> 4, -x >> 4, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(session, () -> player.compensatedWorld.getChunk(x >> 4, -x >> 4) != null);
        assertFalse(onLoop(session, () -> player.compensatedWorld.getBlockState(clicked, 0).isAir()));

        this.client.session.get().sendPacket(this.place(clicked, start, stones()));
        this.client.session.get().sendPacket(this.clickAir(0, stones()));
        this.client.session.get().sendPacket(hold(0));
        List<BedrockPacket> toServer = new ArrayList<>();
        for (BedrockPacket packet; !((packet = this.server.await()) instanceof MobEquipmentPacket); ) {
            toServer.add(packet);
        }
        assertTrue(onLoop(session, () -> player.compensatedWorld.getBlockState(clicked.up(), 0).isAir()));
        assertEquals(List.of(1), toServer.stream().filter(InventoryTransactionPacket.class::isInstance).map(packet -> ((InventoryTransactionPacket) packet).getActionType()).toList());
        this.assertNothingFailed();
    }

    // A click on the top of a stone at 43, 0, -43, whose coordinates add up to 0, far from the player. Boar places nothing there and the server does not get it.
    @Test
    void placesNoBlockAt43And0AndMinus43FromFarAway() throws Exception {
        Vector3i clicked = Vector3i.from(43, 0, -43);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 0);
        assertTrue(onLoop(session, () -> player.stateVector.position.distanceTo(new Vec3(clicked)) > 20));
        this.sendChunk(43 >> 4, -43 >> 4, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(session, () -> player.compensatedWorld.getChunk(43 >> 4, -43 >> 4) != null);

        assertEquals(List.of(1), this.placeAndClickAir(session, clicked));
        assertTrue(onLoop(session, () -> player.compensatedWorld.getBlockState(clicked.up(), 0).isAir()));
        this.assertNothingFailed();
    }

    // The player stands 2 blocks from the stone at 1, 0, -1, whose coordinates add up to 0, and places a block on its top: Boar places it and the server gets the click.
    @Test
    void placesABlockNearTheOriginWhoseCoordinatesAddUpToZero() throws Exception {
        Vector3i clicked = Vector3i.from(1, 0, -1);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 0);
        onLoop(session, () -> {
            player.setPos(new Vec3(3.5F, 1, -0.5F));
            return null;
        });
        this.sendChunk(0, -1, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(session, () -> player.compensatedWorld.getChunk(0, -1) != null);

        assertEquals(List.of(0, 1), this.placeAndClickAir(session, clicked));
        assertEquals("minecraft:stone", onLoop(session, () -> player.compensatedWorld.getBlockState(clicked.up(), 0).block().toString()));
        this.assertNothingFailed();
    }

    // The server measures a click's reach from the player's eyes (ItemUseInventoryTransaction::handle). Feet 12.5 blocks under the clicked stone are 12.5 blocks from it, but the eyes
    // are 10.9 blocks away, so Boar places the block.
    @Test
    void placesABlockInReachOfTheEyesButNotOfTheFeet() throws Exception {
        assertEquals(List.of(List.of(0, 1), List.of("minecraft:stone")), this.placeFromFeetAt(-12.5F));
    }

    // Feet 11 blocks above the clicked stone are 11 blocks from it, but the eyes are 12.6 blocks away, so Boar places nothing and the server does not get the click.
    @Test
    void placesNoBlockInReachOfTheFeetButNotOfTheEyes() throws Exception {
        assertEquals(List.of(List.of(1), List.of("minecraft:air")), this.placeFromFeetAt(11));
    }

    // A cheat holds stone and clicks the air over the floor with a FAILURE prediction and no block in the click's item.
    // The server does not read the prediction, so it would place the stone against the air.
    // Boar drops the click, as it does when the item names its block, and the server gets only the click on the air.
    @Test
    void dropsAFailureClickOnTheAirWithStoneInHandAndNoBlockInTheItem() throws Exception {
        ItemData noBlock = stones().toBuilder().blockDefinition(null).build();
        assertEquals(List.of(1), this.failureClick(stones(), noBlock, Vector3i.from(1, 0, 0)));
    }

    // A FAILURE click on the floor with a shield, which places no block, still reaches the server.
    @Test
    void forwardsAFailureClickWithAnItemThatPlacesNoBlock() throws Exception {
        ItemData shield = ItemData.builder().definition(SHIELD).count(1).build();
        assertEquals(List.of(0, 1), this.failureClick(shield, shield, Vector3i.from(1, -1, 0)));
    }

    // The action types of the transactions the server gets when the player, holding this item and standing on a stone floor 3 chunks east, clicks the top of the block at
    // this offset from its feet with this item in the click and a FAILURE prediction, and then the air.
    private List<Integer> failureClick(ItemData held, ItemData inHand, Vector3i offset) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdItem(session, player, held);
        Vector3i floor = this.floorEast();
        Vector3i feet = this.standEast(session, player, 1, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        assertEquals(floor.up(), feet);
        InventoryTransactionPacket click = this.place(feet.add(offset), this.startGame.getPlayerPosition(), inHand);
        click.setClientInteractPrediction(ItemUseTransaction.PredictedResult.FAILURE);
        List<Integer> toServer = this.clickThenClickAir(session, click);
        this.assertNothingFailed();
        return toServer;
    }

    // BucketItem::_useOn ends a bucket's click with the bucket's own step. Geyser's powder snow bucket is also a block item, whose block step must not place a second time.
    // On short grass the bucket puts powder snow over the grass, and the hand holds the empty bucket.
    @Test
    void putsPowderSnowOnceOverShortGrass() throws Exception {
        assertEquals(List.of("minecraft:short_grass", "minecraft:powder_snow", "minecraft:bucket", 0), this.powderSnowBucketOn(Vector3i.from(1, 1, 0), 1));
    }

    // On the stone floor the bucket puts powder snow on it, and Boar sends the client no block, so the powder snow does not flicker.
    @Test
    void putsPowderSnowOnTheFloorWithNoResync() throws Exception {
        assertEquals(List.of("minecraft:stone", "minecraft:powder_snow", "minecraft:bucket", 0), this.powderSnowBucketOn(Vector3i.from(-1, 0, 0), 1));
    }

    // On the east side of the floor's last stone, next to a chunk the server did not send, Boar writes no powder snow. The hand still holds the empty bucket.
    @Test
    void putsPowderSnowOnceInAChunkThatIsNotLoaded() throws Exception {
        assertEquals(List.of("minecraft:stone", "minecraft:air", "minecraft:bucket", 0), this.powderSnowBucketOn(Vector3i.from(10, 0, 0), 5));
    }

    // The player, with feet on floorEast, clicks this face of the block at this offset from the floor with a powder snow bucket. The floor holds stone at Y 0, and
    // short grass at 1, 1, 0 from it. Returns the clicked block, the block next to that face, the item in the hand and the count of the blocks Boar then sends the client
    // at the spot next to that face.
    private List<Object> powderSnowBucketOn(Vector3i offset, int face) throws Exception {
        this.server.items = itemsWith(POWDER_SNOW_BUCKET);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        ItemData bucket = ItemData.builder().definition(POWDER_SNOW_BUCKET).count(1).build();
        this.holdItem(session, player, bucket);
        Vector3i floor = this.floorEast();
        int[] blocks = new int[4096];
        Arrays.fill(blocks, this.airRuntimeId);
        for (int i = 0; i < 4096; i += 16) {
            blocks[i] = this.stoneRuntimeId;
        }
        blocks[((floor.getX() + 1) & 15) << 8 | (floor.getZ() & 15) << 4 | 1] = this.table().defaultIndex("minecraft:short_grass");
        this.standEast(session, player, 1, subChunk(0, blocks));
        Vector3i clicked = floor.add(offset);
        Vector3i next = face == 5 ? clicked.add(1, 0, 0) : clicked.up();
        if (face == 5) {
            assertFalse(onLoop(session, () -> player.compensatedWorld.isChunkLoaded(next.getX(), next.getZ())));
        }
        awaitOnLoop(session, () -> !player.compensatedWorld.getBlockState(clicked, 0).isAir());

        this.client.received.clear();
        InventoryTransactionPacket click = this.place(clicked, this.startGame.getPlayerPosition(), bucket);
        click.setBlockFace(face);
        this.clickThenClickAir(session, click);
        int resent = 0;
        for (BedrockPacket packet; (packet = this.client.received.poll(500, TimeUnit.MILLISECONDS)) != null; ) {
            if (packet instanceof UpdateBlockPacket update && update.getBlockPosition().equals(next)) {
                resent++;
            }
        }
        final int resends = resent;
        List<Object> after = onLoop(session, () -> List.of(player.compensatedWorld.getBlockState(clicked, 0).block().toString(),
                player.compensatedWorld.getBlockState(next, 0).block().toString(),
                player.compensatedInventory.inventoryContainer.get(0).getData().getDefinition().getIdentifier(), resends));
        this.assertNothingFailed();
        return after;
    }

    // ScaffoldingBlockItem::_useOn grows a column up for a click on the top of a spot with scaffolding under it. The client places nothing, and the server puts the block on
    // the column's top and sends it. Here the player clicks the top of a block the server put on the column, which Boar does not have yet: the click reaches the server,
    // and Boar writes no block of its own.
    @Test
    void forwardsAClickOnTheTopOfAScaffoldingColumnBoarDoesNotHaveYet() throws Exception {
        assertEquals(List.of(List.of(0, 1), "minecraft:air"), this.scaffoldingClick(this.scaffoldingInHand(), List.of(Vector3i.from(1, 1, 0)), Vector3i.from(1, 2, 0), 1, Vector3i.from(1, 3, 0)));
    }

    // Only the scaffolding item grows the column. A click on the air over the column with stone in hand is a click on the air, and Boar drops it.
    @Test
    void dropsAClickOnTheAirOverAScaffoldingColumnWithStoneInHand() throws Exception {
        assertEquals(List.of(List.of(1), "minecraft:air"), this.scaffoldingClick(this.stones(), List.of(Vector3i.from(1, 1, 0)), Vector3i.from(1, 2, 0), 1, Vector3i.from(1, 3, 0)));
    }

    // With no scaffolding under it, a click on the air with scaffolding in hand is still dropped.
    @Test
    void dropsAClickOnTheAirWithScaffoldingInHandAndNoColumnUnderIt() throws Exception {
        assertEquals(List.of(List.of(1), "minecraft:air"), this.scaffoldingClick(this.scaffoldingInHand(), List.of(Vector3i.from(1, 1, 0)), Vector3i.from(-1, 1, 0), 1, Vector3i.from(-1, 2, 0)));
    }

    // A click on the side of a scaffolding with scaffolding behind it places the new scaffolding next to it, as the client does, so Boar has it.
    @Test
    void placesScaffoldingNextToTheSideOfAScaffoldingWithScaffoldingBehindIt() throws Exception {
        assertEquals(List.of(List.of(0, 1), "minecraft:scaffolding"), this.scaffoldingClick(this.scaffoldingInHand(), List.of(Vector3i.from(1, 1, 0), Vector3i.from(2, 1, 0)), Vector3i.from(2, 1, 0), 5, Vector3i.from(3, 1, 0)));
    }

    // A cheat clicks the air beside a lone scaffolding. A Bedrock server would put the scaffolding against the air, so Boar drops the click.
    @Test
    void dropsAClickOnTheAirWithScaffoldingAheadOfIt() throws Exception {
        assertEquals(List.of(List.of(1), "minecraft:air"), this.scaffoldingClick(this.scaffoldingInHand(), List.of(Vector3i.from(2, 1, 0)), null, Vector3i.from(1, 1, 0), 5, Vector3i.from(1, 1, 0)));
    }

    // A click on short grass with scaffolding ahead of the clicked face places the scaffolding in the grass's spot (BlockItem::_calculatePlacePos), so Boar has it there.
    @Test
    void placesScaffoldingInShortGrassWithScaffoldingAheadOfIt() throws Exception {
        assertEquals(List.of(List.of(0, 1), "minecraft:scaffolding"), this.scaffoldingClick(this.scaffoldingInHand(), List.of(Vector3i.from(2, 1, 0)), Vector3i.from(1, 1, 0), Vector3i.from(1, 1, 0), 5, Vector3i.from(1, 1, 0)));
    }

    // A stack of scaffolding
    private ItemData scaffoldingInHand() {
        return ItemData.builder().definition(SCAFFOLDING).count(64).blockDefinition(Definitions.ANY_BLOCK.getDefinition(this.table().defaultIndex("minecraft:scaffolding"))).build();
    }

    // The action types of the transactions the server gets when the player, on floorEast with scaffolding at these offsets from the floor, clicks this face of the block at
    // this offset with this item in hand and then the air, and the block Boar then has at the checked offset.
    private List<Object> scaffoldingClick(ItemData held, List<Vector3i> scaffolds, Vector3i clickedOffset, int face, Vector3i checkedOffset) throws Exception {
        return this.scaffoldingClick(held, scaffolds, null, clickedOffset, face, checkedOffset);
    }

    // As above, with short grass at this offset, or none for null
    private List<Object> scaffoldingClick(ItemData held, List<Vector3i> scaffolds, Vector3i grassOffset, Vector3i clickedOffset, int face, Vector3i checkedOffset) throws Exception {
        this.server.items = itemsWith(SCAFFOLDING);
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        int scaffolding = this.table().defaultIndex("minecraft:scaffolding");
        this.holdItem(session, player, held);
        Vector3i floor = this.floorEast();
        int[] blocks = new int[4096];
        Arrays.fill(blocks, this.airRuntimeId);
        for (int i = 0; i < 4096; i += 16) {
            blocks[i] = this.stoneRuntimeId;
        }
        for (Vector3i offset : scaffolds) {
            Vector3i at = floor.add(offset);
            blocks[(at.getX() & 15) << 8 | (at.getZ() & 15) << 4 | at.getY()] = scaffolding;
        }
        if (grassOffset != null) {
            Vector3i at = floor.add(grassOffset);
            blocks[(at.getX() & 15) << 8 | (at.getZ() & 15) << 4 | at.getY()] = this.table().defaultIndex("minecraft:short_grass");
        }
        this.standEast(session, player, 1, subChunk(0, blocks));
        awaitOnLoop(session, () -> player.compensatedWorld.getBlockState(floor.add(scaffolds.getFirst()), 0).is(Blocks.SCAFFOLDING));

        InventoryTransactionPacket click = this.place(floor.add(clickedOffset), this.startGame.getPlayerPosition(), held);
        click.setBlockFace(face);
        List<Integer> toServer = this.clickThenClickAir(session, click);
        String checked = onLoop(session, () -> player.compensatedWorld.getBlockState(floor.add(checkedOffset), 0).block().toString());
        this.assertNothingFailed();
        return List.of(toServer, checked);
    }

    // A block the player places next to a chunk the server did not send waits in Boar's world, so Boar reads air there. The placement is still unanswered, so a click on
    // its top is no click on the air, and it reaches the server.
    @Test
    void forwardsAClickOnAPlacedBlockBoarHasNotWrittenYet() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 0);
        Vector3i edge = this.floorEast().add(10, 0, 0);
        this.standEast(session, player, 1, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        Vector3i placed = edge.add(1, 0, 0);
        InventoryTransactionPacket side = this.place(edge, this.startGame.getPlayerPosition(), stones());
        side.setBlockFace(5);
        this.client.session.get().sendPacket(side);
        assertEquals(List.of(0, 0, 1), this.clickThenClickAir(session, this.place(placed, this.startGame.getPlayerPosition(), stones())));
        assertTrue(onLoop(session, () -> player.compensatedWorld.getBlockState(placed, 0).isAir() && player.ghostBlocks.isUnansweredPlacement(placed)));
        this.assertNothingFailed();
    }

    // With a ghost block chain of 1 allowed, the player places stone on the floor and the server sends back air there: it refused the placement. Before the client has
    // that air, it clicks the top of its stone. Boar drops the click and writes no block for it. It sends the client the spot over the stone, but not the stone, whose
    // air is on its way.
    @Test
    void dropsAClickOnARefusedPlacement() throws Exception {
        int chain = Boar.getConfig().maxGhostBlockChain();
        Boar.getConfig().setMaxGhostBlockChain(1);
        try {
            Session session = this.spawn();
            BoarPlayer player = this.inSurvival(session);
            this.holdStones(session, player, 0);
            Vector3i floor = this.floorEast();
            this.standEast(session, player, 1, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
            Vector3i first = floor.add(1, 1, 0);
            this.client.session.get().sendPacket(this.place(floor.add(1, 0, 0), this.startGame.getPlayerPosition(), stones()));
            awaitOnLoop(session, () -> player.ghostBlocks.isUnansweredPlacement(first));
            this.server.send(this.blockUpdate(first, this.airRuntimeId));
            this.server.send(new Flush());
            awaitOnLoop(session, () -> player.ghostBlocks.hasPendingServerUpdate(first));
            this.client.received.clear();

            assertEquals(List.of(0, 1), this.clickThenClickAir(session, this.place(first, this.startGame.getPlayerPosition(), stones())));
            assertTrue(onLoop(session, () -> player.compensatedWorld.getBlockState(first.up(), 0).isAir()));
            List<UpdateBlockPacket> resent = this.blocksTheClientGets();
            assertTrue(resent.stream().anyMatch(update -> update.getBlockPosition().equals(first.up())), resent.toString());
            assertTrue(resent.stream().noneMatch(update -> update.getBlockPosition().equals(first) && update.getDefinition().getRuntimeId() == this.stoneRuntimeId), resent.toString());
            this.assertNothingFailed();
        } finally {
            Boar.getConfig().setMaxGhostBlockChain(chain);
        }
    }

    // A click on the top of the air over the floor is dropped, and Boar sends the client the air it clicked and the spot over it.
    @Test
    void resyncsTheSpotsOfADroppedClickOnTheAir() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 0);
        Vector3i clicked = this.floorEast().add(1, 1, 0);
        this.standEast(session, player, 1, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        this.client.received.clear();
        assertEquals(List.of(1), this.clickThenClickAir(session, this.place(clicked, this.startGame.getPlayerPosition(), stones())));
        List<Vector3i> resent = this.blocksTheClientGets().stream().map(UpdateBlockPacket::getBlockPosition).toList();
        assertTrue(resent.containsAll(List.of(clicked, clicked.up())), resent.toString());
        this.assertNothingFailed();
    }

    // A block placed in the player's own spot is refused. The click still reaches the server, Boar writes no block and sends the client the spot.
    @Test
    void resyncsTheSpotOfAPlacementInsideThePlayer() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 0);
        Vector3i floor = this.floorEast();
        this.standEast(session, player, 1, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        this.client.received.clear();
        assertEquals(List.of(0, 1), this.clickThenClickAir(session, this.place(floor, this.startGame.getPlayerPosition(), stones())));
        assertTrue(onLoop(session, () -> player.compensatedWorld.getBlockState(floor.up(), 0).isAir()));
        List<Vector3i> resent = this.blocksTheClientGets().stream().map(UpdateBlockPacket::getBlockPosition).toList();
        assertTrue(resent.contains(floor.up()), resent.toString());
        this.assertNothingFailed();
    }

    // A click on a stone 16 blocks away is out of reach and does not reach the server. Boar sends the client the stone and the spot on its top, where the client may have put a block.
    @Test
    void resyncsTheSpotsOfAClickOutOfReach() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 0);
        Vector3i floor = this.floorEast();
        this.standEast(session, player, 1, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        this.sendChunk((floor.getX() >> 4) + 1, floor.getZ() >> 4, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(session, () -> player.compensatedWorld.getChunk((floor.getX() >> 4) + 1, floor.getZ() >> 4) != null);
        Vector3i clicked = floor.add(16, 0, 0);
        this.client.received.clear();
        assertEquals(List.of(1), this.clickThenClickAir(session, this.place(clicked, this.startGame.getPlayerPosition(), stones())));
        List<Vector3i> resent = this.blocksTheClientGets().stream().map(UpdateBlockPacket::getBlockPosition).toList();
        assertTrue(resent.containsAll(List.of(clicked, clicked.up())), resent.toString());
        this.assertNothingFailed();
    }

    // A break click with a hotbar slot past 8 is refused. The server does not get it and so never sends the block back, so Boar sends the client the clicked block and the spot on its face.
    @Test
    void resyncsTheSpotsOfARefusedBreakClick() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 0);
        Vector3i clicked = this.floorEast().add(1, 0, 0);
        this.standEast(session, player, 1, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        InventoryTransactionPacket click = this.place(clicked, this.startGame.getPlayerPosition(), stones());
        click.setActionType(2);
        click.setHotbarSlot(9);
        this.client.received.clear();
        this.client.session.get().sendPacket(click);
        this.client.session.get().sendPacket(hold(0));
        List<BedrockPacket> toServer = new ArrayList<>();
        for (BedrockPacket packet; !((packet = this.server.await()) instanceof MobEquipmentPacket); ) {
            toServer.add(packet);
        }
        assertTrue(toServer.stream().noneMatch(InventoryTransactionPacket.class::isInstance), toServer.toString());
        List<Vector3i> resent = this.blocksTheClientGets().stream().map(UpdateBlockPacket::getBlockPosition).toList();
        assertTrue(resent.containsAll(List.of(clicked, clicked.up())), resent.toString());
        this.assertNothingFailed();
    }

    // A break of a block 14 blocks above the feet, more than 12 from the eyes, is out of reach. Boar takes it from the input and sends the client that block, which the
    // server never sends back.
    @Test
    void resendsABlockOutOfReachOfABreak() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i feet = this.standEast(session, player, 1, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        Vector3i far = feet.add(0, 14, 0);
        List<Vector3i> resent = this.blocksAfterBreakActions(feet, PlayerActionType.START_BREAK, far);
        assertTrue(resent.contains(far), resent.toString());
        this.assertNothingFailed();
    }

    // A break that moves to another block before the first one breaks. Boar sends the client the first block, which the client may have cracked or broken.
    @Test
    void resendsTheFirstBlockWhenABreakMovesToAnother() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i floor = this.floorEast();
        Vector3i feet = this.standEast(session, player, 1, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        List<Vector3i> resent = this.blocksAfterBreakActions(feet, PlayerActionType.START_BREAK, floor.add(1, 0, 0), PlayerActionType.BLOCK_CONTINUE_DESTROY, floor.add(2, 0, 0));
        assertTrue(resent.contains(floor.add(1, 0, 0)), resent.toString());
        this.assertNothingFailed();
    }

    // Sends an input of a player standing in this block with these block actions, all at the face up, and returns the spots of the blocks the client gets after it.
    private List<Vector3i> blocksAfterBreakActions(Vector3i feet, Object... actionsAndPositions) throws Exception {
        this.readItemsOnTheClient();
        PlayerAuthInputPacket input = authInput();
        input.setPosition(eyes(feet));
        input.setDelta(Vector3f.from(0, -0.0784F, 0));
        input.setTick(1);
        input.getInputData().add(PlayerAuthInputData.PERFORM_BLOCK_ACTIONS);
        for (int i = 0; i < actionsAndPositions.length; i += 2) {
            PlayerBlockActionData action = new PlayerBlockActionData();
            action.setAction((PlayerActionType) actionsAndPositions[i]);
            action.setBlockPosition((Vector3i) actionsAndPositions[i + 1]);
            action.setFace(1);
            input.getPlayerActions().add(action);
        }
        this.client.received.clear();
        this.client.session.get().sendPacket(input);
        return this.blocksTheClientGets().stream().map(UpdateBlockPacket::getBlockPosition).toList();
    }

    // Once the client has the server's answer to a placement, Boar no longer marks the spot as unanswered or as waiting for a server block.
    @Test
    void clearsThePlacementMarksAtTheServersAnswer() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 0);
        Vector3i floor = this.floorEast();
        this.standEast(session, player, 1, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        Vector3i placed = floor.add(1, 1, 0);
        this.client.session.get().sendPacket(this.place(floor.add(1, 0, 0), this.startGame.getPlayerPosition(), stones()));
        awaitOnLoop(session, () -> player.ghostBlocks.isUnansweredPlacement(placed));
        this.server.send(this.blockUpdate(placed, this.stoneRuntimeId));
        this.server.send(new Flush());
        this.answerLatencyAfter(UpdateBlockPacket.class);
        awaitOnLoop(session, () -> !player.ghostBlocks.isUnansweredPlacement(placed) && !player.ghostBlocks.hasPendingServerUpdate(placed));
        this.assertNothingFailed();
    }

    // A placement the server never answers is no longer unanswered after 200 of the player's ticks.
    @Test
    void forgetsAnUnansweredPlacementAfter200Ticks() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 0);
        Vector3i floor = this.floorEast();
        Vector3i feet = this.standEast(session, player, 1, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        Vector3i placed = floor.add(1, 1, 0);
        this.client.session.get().sendPacket(this.place(floor.add(1, 0, 0), this.startGame.getPlayerPosition(), stones()));
        awaitOnLoop(session, () -> player.ghostBlocks.isUnansweredPlacement(placed));
        this.standStill(session, eyes(feet), 1, 205);
        assertFalse(onLoop(session, () -> player.ghostBlocks.isUnansweredPlacement(placed)));
        this.assertNothingFailed();
    }

    // A change of dimension forgets the placements of the old dimension once the client has it.
    @Test
    void forgetsThePlacementsAtAChangeOfDimension() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 0);
        Vector3i floor = this.floorEast();
        this.standEast(session, player, 1, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        Vector3i placed = floor.add(1, 1, 0);
        this.client.session.get().sendPacket(this.place(floor.add(1, 0, 0), this.startGame.getPlayerPosition(), stones()));
        awaitOnLoop(session, () -> player.ghostBlocks.isUnansweredPlacement(placed));
        ChangeDimensionPacket change = new ChangeDimensionPacket();
        change.setDimension(1);
        change.setPosition(this.startGame.getPlayerPosition());
        change.setLoadingScreenId(3);
        this.server.send(change);
        this.server.send(new Flush());
        this.answerLatencyAfter(ChangeDimensionPacket.class);
        awaitOnLoop(session, () -> player.inLoadingScreen);
        assertFalse(onLoop(session, () -> player.ghostBlocks.isUnansweredPlacement(placed)));
        this.assertNothingFailed();
    }

    // The server's block at this spot, on layer 0
    private UpdateBlockPacket blockUpdate(Vector3i position, int runtimeId) {
        UpdateBlockPacket update = new UpdateBlockPacket();
        update.setBlockPosition(position);
        update.setDataLayer(0);
        update.setDefinition(Definitions.ANY_BLOCK.getDefinition(runtimeId));
        update.getFlags().addAll(UpdateBlockPacket.FLAG_ALL_PRIORITY);
        return update;
    }

    // The blocks the client gets in the next half second
    private List<UpdateBlockPacket> blocksTheClientGets() throws Exception {
        List<UpdateBlockPacket> blocks = new ArrayList<>();
        for (BedrockPacket packet; (packet = this.client.received.poll(500, TimeUnit.MILLISECONDS)) != null; ) {
            if (packet instanceof UpdateBlockPacket update) {
                blocks.add(update);
            }
        }
        return blocks;
    }

    // The player stands in a block that slows an entity inside it, and Boar keeps that block's slowdown for the next move (EntityInsideSystem::tickSetEntityInside picks
    // it by the block's name).
    @Test
    void slowsAPlayerInACobweb() throws Exception {
        assertEquals(List.of(0.25F, 0.05F, 0.25F), this.playerSlowdownIn("minecraft:web"));
    }

    @Test
    void slowsAPlayerInASweetBerryBush() throws Exception {
        assertEquals(List.of(0.8F, 0.75F, 0.8F), this.playerSlowdownIn("minecraft:sweet_berry_bush"));
    }

    @Test
    void slowsAPlayerInPowderSnow() throws Exception {
        assertEquals(List.of(0.9F, 1.5F, 0.9F), this.playerSlowdownIn("minecraft:powder_snow"));
    }

    // Boar's slowdown for the next move of a player that stands still for one input on the floor in this block
    private List<Float> playerSlowdownIn(String name) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        this.putBlock(session, player, feet, this.table().defaultIndex(name));
        this.standStill(session, eyes(feet), 6, 1);
        List<Float> slowdown = onLoop(session, () -> {
            Vec3 stuck = player.blockMovementSlowdownMultiplier.stuckSpeedMultiplier;
            return List.of(stuck.x, stuck.y, stuck.z);
        });
        this.assertNothingFailed();
        return slowdown;
    }

    // A horse whose box reaches into a honey block next to it counts the honey, for the honey's slowdown, and sets no slowdown of a cobweb.
    @Test
    void countsTheHoneyAHorseIsIn() throws Exception {
        String trace = this.horseIn("minecraft:honey_block", Vector3i.from(1, 0, 0));
        assertTrue(trace.matches("(?s).*horse: inside honey=[1-9].*"), trace);
        assertFalse(trace.contains("next slowdown=Vec3"), trace);
    }

    // A horse in a bubble column gets the column's push.
    @Test
    void pushesAHorseInABubbleColumn() throws Exception {
        String trace = this.horseIn("minecraft:bubble_column", Vector3i.ZERO);
        assertTrue(trace.contains("horse: bubble column at"), trace);
    }

    // The movement trace of 2 inputs on a horse that stands on the floor, with this block at this offset from its feet
    private String horseIn(String name, Vector3i offset) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i feet = this.rideAHorse(session, player);
        this.putBlock(session, player, feet.add(offset), this.table().defaultIndex(name));
        List<BedrockPacket> toClient = new ArrayList<>();
        this.horseStep(session, player, feet, 6, false, 0, toClient);
        this.horseStep(session, player, feet, 7, false, 0, toClient);
        return onLoop(session, () -> player.getMovementTrace().dump(""));
    }

    // A boat in a lily pad counts it as a lily pad, which halves its velocity and breaks, and not as honey.
    @Test
    void countsTheLilyPadABoatIsIn() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i feet = this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
        this.putBlock(session, player, feet, this.table().defaultIndex("minecraft:waterlily"));
        Vector3f boatAt = Vector3f.from(feet.getX() + 0.5F, feet.getY() + 0.375F, feet.getZ() + 0.5F);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(boatAt);
        this.server.send(boat);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(session, () -> player.getVehicleData() != null);
        List<BedrockPacket> toClient = new ArrayList<>();
        for (int tick = 6; tick < 8; tick++) {
            PlayerAuthInputPacket ride = authInput();
            ride.setRotation(Vector3f.from(0, -90, -90));
            ride.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
            ride.setPredictedVehicle(BOAT_UNIQUE_ID);
            ride.setVehicleRotation(Vector2f.ZERO);
            ride.setPosition(boatAt);
            ride.setTick(tick);
            this.toServer(ride, toClient);
        }
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        assertTrue(trace.matches("(?s).*boat: inside honey=0 .*lily=[1-9].*"), trace);
    }

    // The boat stays under water while the player rides it as a passenger for 3 ticks, becomes its driver, and leaves it before the dismount teleport arrives. The client counts each of these ticks, and so does Boar.
    @Test
    void countsABoatUnderWaterInEachStateOfARide() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i block = this.standEast(session, player, 13, stoneFloor(this.table().defaultIndex("minecraft:water"), this.stoneRuntimeId));
        Vector3f boatAt = Vector3f.from(block.getX() + 0.5F, 13.3F, block.getZ() + 0.5F);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(boatAt);
        boat.getMetadata().put(EntityDataTypes.BUOYANCY_DATA, "{\"base_buoyancy\":1.0,\"apply_gravity\":true,\"movement_type\":\"none\",\"liquid_blocks\":[\"minecraft:water\"]}");
        boat.getMetadata().put(EntityDataTypes.CONTROLLING_RIDER_SEAT_INDEX, (byte) 1);
        this.server.send(boat);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null);
        long tick = 6;
        for (; tick < 9; tick++) {
            this.toServer(passengerInput(boatAt, tick), new ArrayList<>());
        }
        assertEquals(3, onLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID).getBoatTicksUnderWater()));
        SetEntityDataPacket control = new SetEntityDataPacket();
        control.setRuntimeEntityId(BOAT_RUNTIME_ID);
        control.getMetadata().put(EntityDataTypes.CONTROLLING_RIDER_SEAT_INDEX, (byte) 0);
        this.server.send(control);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData().driver);
        this.toServer(passengerInput(boatAt, tick++), new ArrayList<>());
        String trace = onLoop(session, () -> player.getMovementTrace().dump(""));
        assertTrue(trace.contains("boat: driver switch remote tick"), trace);
        assertEquals(4, onLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID).getBoatTicksUnderWater()));
        MovePlayerPacket teleport = new MovePlayerPacket();
        teleport.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        teleport.setMode(MovePlayerPacket.Mode.TELEPORT);
        teleport.setPosition(boatAt);
        teleport.setRotation(Vector3f.ZERO);
        teleport.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
        this.server.send(teleport);
        this.server.send(new Flush());
        this.client.await(MovePlayerPacket.class);
        // The client does not answer the teleport.
        this.client.session.get().sendPacket(passengerInput(boatAt, tick));
        awaitOnLoop(session, () -> player.getMovementTrace().dump("").contains("path: vehicle, left it before the dismount teleport arrived, held"));
        assertEquals(5, onLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID).getBoatTicksUnderWater()));
        this.assertNothingFailed();
    }

    // An input with the player's own position, as a passenger sends it
    private static PlayerAuthInputPacket passengerInput(Vector3f position, long tick) {
        PlayerAuthInputPacket input = authInput();
        input.setRotation(Vector3f.from(0, -90, -90));
        input.setPosition(position);
        input.setTick(tick);
        return input;
    }

    // The boat rests 2.7 blocks under the surface for this many ticks, and with floated it then rises to the surface and sinks back. Then the player gets in and drives it with the right key held. The boat rises, and from its 25th tick under water since it last floated the client leaves out the paddles and the turn, until it floats at the surface (BoatMoveFrictionSystem::boatMoveFriction 105af49d8, BoatMoveControlSystem::boatControl 105b2e180). Boar turns the boat as the client does, and sends no correction.
    @ParameterizedTest(name = "{0} ticks under water before, then floated {1}, out of control {2}")
    @CsvSource({"0,false,false", "10,false,false", "30,false,false", "30,true,false", "10,true,true"})
    void stopsThePaddlesOfABoatAfter25TicksUnderWater(int ticksBefore, boolean floated, boolean outOfControl) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        Vector3i block = this.standEast(session, player, 13, stoneFloor(this.table().defaultIndex("minecraft:water"), this.stoneRuntimeId));
        float x = block.getX() + 0.5F, y = 13.3F, z = block.getZ() + 0.5F;
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(Vector3f.from(x, y, z));
        boat.getMetadata().put(EntityDataTypes.BUOYANCY_DATA, "{\"base_buoyancy\":1.0,\"apply_gravity\":true,\"movement_type\":\"none\",\"liquid_blocks\":[\"minecraft:water\"]}");
        boat.getMetadata().setFlag(EntityFlag.OUT_OF_CONTROL, outOfControl);
        this.server.send(boat);
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID) != null);
        List<BedrockPacket> toClient = new ArrayList<>();
        long tick = 6;
        for (int i = 0; i < ticksBefore; i++) {
            this.waitsOnFoot(session, player, tick++, toClient);
        }
        int underWater = ticksBefore;
        // The client moves a boat to the server's position in 3 ticks: on the way up it floats in the third, and on the way down it is under water in each.
        if (floated) {
            this.moveBoat(session, player, Vector3f.from(x, 15.3F, z));
            for (int i = 0; i < 3; i++) {
                this.waitsOnFoot(session, player, tick++, toClient);
            }
            this.moveBoat(session, player, Vector3f.from(x, y, z));
            for (int i = 0; i < 8; i++) {
                this.waitsOnFoot(session, player, tick++, toClient);
            }
            underWater = outOfControl ? ticksBefore + 2 + 8 : 8;
        }
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(session, () -> player.getVehicleData() != null);
        List<String> client = new ArrayList<>(), boar = new ArrayList<>();
        float dx = 0, dy = 0, dz = 0, yaw = 0, turn = 0;
        int stroke = 0, uncontrolled = 0;
        for (int i = 0; i < 45; i++) {
            underWater = y < 15 ? underWater + 1 : outOfControl ? underWater : 0;
            dx *= 0.9F;
            dz *= 0.9F;
            turn *= 0.9F;
            float paddle = 2.9F;
            if (i - stroke >= 10) {
                paddle = 3;
                stroke = i;
            }
            if (underWater < 25) {
                boolean slow = dx * dx + dz * dz < 0.010000001F;
                float force = paddle * 0.01375F;
                turn = (force * 3 * (slow ? 1.6F : 1) * 10 + turn) * 0.9F;
                yaw += turn;
                float angle = (90 - yaw) * MathUtil.DEGREE_TO_RAD;
                float thrust = slow ? force * 0.9F : force;
                dx = (dx + thrust * (float) Math.sin(angle)) * 0.9F;
                dz = (dz + thrust * (float) Math.cos(angle)) * 0.9F;
            } else {
                uncontrolled++;
            }
            x += dx;
            y += dy;
            z += dz;
            float lift = y < 15 ? 0.135F : (1 - (y - (float) Math.floor(y))) * 0.135F;
            dy = Math.min(lift, (dy - 0.04F) * 0.98F * 0.7F + 0.05F);
            PlayerAuthInputPacket ride = boatInput(Vector3f.from(x, y, z), tick++);
            ride.setVehicleRotation(Vector2f.from(0, yaw));
            ride.setMotion(Vector2f.from(-1, 0));
            ride.setDelta(Vector3f.from(dx, dy, dz));
            ride.getInputData().addAll(List.of(PlayerAuthInputData.RIGHT, PlayerAuthInputData.PADDLE_RIGHT));
            this.toServer(ride, toClient);
            client.add(String.format("%.2f", yaw));
            boar.add(onLoop(session, () -> String.format("%.2f", player.getVehicleData().actorRotation.yaw)));
        }
        assertEquals(client, boar);
        assertTrue(uncontrolled > 0 && uncontrolled < 45, "ticks without control: " + uncontrolled);
        assertEquals(List.of(), toClient.stream().filter(CorrectPlayerMovePredictionPacket.class::isInstance).toList());
        this.assertNothingFailed();
    }

    // One input of a player on foot that Boar does not predict
    private void waitsOnFoot(Session session, BoarPlayer player, long tick, List<BedrockPacket> toClient) throws Exception {
        Vec3 eyes = onLoop(session, () -> {
            player.lostStateInput = true;
            return player.stateVector.position.up(player.getPlayerYOffset());
        });
        this.toServer(heldForwardAt(eyes.toVector3f(), Vector3f.ZERO, tick), toClient);
    }

    // The server moves the boat here.
    private void moveBoat(Session session, BoarPlayer player, Vector3f position) throws Exception {
        MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
        move.setRuntimeEntityId(BOAT_RUNTIME_ID);
        move.setPosition(position);
        move.setRotation(Vector3f.ZERO);
        move.setTeleported(true);
        this.server.send(move);
        this.server.send(new Flush());
        EntityCache boat = onLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID));
        this.answerUntil(session, () -> Math.abs(boat.getAcknowledgedPositionTarget().y + boat.getYOffset() - position.getY()) < 1.0E-3F);
    }

    // Has the server put this block at this spot and waits until Boar has it.
    private void putBlock(Session session, BoarPlayer player, Vector3i position, int runtimeId) throws Exception {
        this.readItemsOnTheClient();
        this.server.send(this.blockUpdate(position, runtimeId));
        this.server.send(new Flush());
        this.answerUntil(session, () -> !player.compensatedWorld.getBlockState(position, 0).isAir());
    }

    // Gives the player this item in hotbar slot 0, which the client then holds.
    private void holdItem(Session session, BoarPlayer player, ItemData item) throws Exception {
        this.giveAndAcknowledge(session, player, 0, item);
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The client's other packets.
        }
    }

    // The block of a stone floor at Y 0, 3 chunks east of the spawn, that the player stands over in standEast.
    private Vector3i floorEast() {
        return Vector3i.from(((this.startGame.getPlayerPosition().getFloorX() >> 4) + 3) * 16 + 5, 0, this.startGame.getPlayerPosition().getFloorZ());
    }

    // Puts the player's feet at this height over the middle of floorEast, has the server send the chunk there with this sub-chunk at Y 0 to 15, and returns the feet's block.
    private Vector3i standEast(Session session, BoarPlayer player, float feetY, ByteBuf subChunk) throws Exception {
        Vector3i floor = this.floorEast();
        onLoop(session, () -> {
            player.setPos(new Vec3(floor.getX() + 0.5F, feetY, floor.getZ() + 0.5F));
            return null;
        });
        this.sendChunk(floor.getX() >> 4, floor.getZ() >> 4, subChunk);
        awaitOnLoop(session, () -> player.compensatedWorld.getChunk(floor.getX() >> 4, floor.getZ() >> 4) != null);
        return Vector3i.from(floor.getX(), (int) Math.floor(feetY), floor.getZ());
    }

    // The server allows a creative player's click getMaxPickRange (12) plus 0.5 blocks from the player's position to the block's corner. A creative player 12.3 blocks
    // from the clicked stone places the block.
    @Test
    void placesABlockOfACreativePlayer12Point3BlocksAway() throws Exception {
        assertEquals(List.of(List.of(0, 1), List.of("minecraft:stone")), this.placeFromFeetAt(10.66F, GameType.CREATIVE));
    }

    // Outside creative Boar still allows 12 blocks, and refuses the same click.
    @Test
    void placesNoBlockOfASurvivalPlayer12Point3BlocksAway() throws Exception {
        assertEquals(List.of(List.of(1), List.of("minecraft:air")), this.placeFromFeetAt(10.66F, GameType.SURVIVAL));
    }

    private List<List<?>> placeFromFeetAt(float feetY) throws Exception {
        return this.placeFromFeetAt(feetY, GameType.SURVIVAL);
    }

    // The action types of the transactions the server gets when the player, in this game mode with feet at this height over the middle of a stone 3 chunks east, clicks the
    // stone's top and then the air, and the block Boar then has on the stone.
    private List<List<?>> placeFromFeetAt(float feetY, GameType gameType) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        if (gameType != GameType.SURVIVAL) {
            SetPlayerGameTypePacket mode = new SetPlayerGameTypePacket();
            mode.setGamemode(gameType.ordinal());
            this.server.send(mode);
            this.server.send(new Flush());
            this.answerLatencyAfter(SetPlayerGameTypePacket.class);
            awaitOnLoop(session, () -> player.actorGameType.gameType == gameType);
        }
        this.holdStones(session, player, 0);
        int x = ((this.startGame.getPlayerPosition().getFloorX() >> 4) + 3) * 16 + 5;
        int z = this.startGame.getPlayerPosition().getFloorZ();
        Vector3i clicked = Vector3i.from(x, 0, z);
        onLoop(session, () -> {
            player.setPos(new Vec3(x + 0.5F, feetY, z + 0.5F));
            return null;
        });
        this.sendChunk(x >> 4, z >> 4, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(session, () -> player.compensatedWorld.getChunk(x >> 4, z >> 4) != null);

        List<Integer> toServer = this.placeAndClickAir(session, clicked);
        List<String> placed = List.of(onLoop(session, () -> player.compensatedWorld.getBlockState(clicked.up(), 0).block().toString()));
        this.assertNothingFailed();
        return List.of(toServer, placed);
    }

    // Clicks the top of this block with the stone in hotbar slot 0, then the air, and returns the action types of the transactions the server gets.
    private List<Integer> placeAndClickAir(Session session, Vector3i clicked) throws Exception {
        return this.clickThenClickAir(session, this.place(clicked, this.startGame.getPlayerPosition(), stones()));
    }

    // Sends this click, then a click on the air with the same item, and returns the action types of the transactions the server gets.
    private List<Integer> clickThenClickAir(Session session, InventoryTransactionPacket click) throws Exception {
        this.client.session.get().sendPacket(click);
        this.client.session.get().sendPacket(this.clickAir(click.getHotbarSlot(), click.getItemInHand()));
        this.client.session.get().sendPacket(hold(0));
        List<Integer> toServer = new ArrayList<>();
        for (BedrockPacket packet; !((packet = this.server.await()) instanceof MobEquipmentPacket); ) {
            if (packet instanceof InventoryTransactionPacket transaction) {
                toServer.add(transaction.getActionType());
            }
        }
        onLoop(session, () -> null);
        return toServer;
    }

    // A spear jab is an ITEM_USE of action 3 at 0, 0, 0 (GameMode::baseUseItemAsAttack), whose reach the server does not check (ItemUseInventoryTransaction::handle). The player stands more than 12
    // blocks from 0, 0, 0, and the jab reaches the server with no violation, with mitigations on and off.
    @Test
    void passesASpearJabFarFromTheOriginWithMitigationsOn() throws Exception {
        assertEquals(List.of(List.of(3), List.of()), this.jab(false));
    }

    @Test
    void passesASpearJabFarFromTheOriginWithMitigationsOff() throws Exception {
        assertEquals(List.of(List.of(3), List.of()), this.jab(true));
    }

    // An action 3 that names a block 100 blocks away is no jab, so Boar checks its reach, and the server does not get it.
    @Test
    void checksTheReachOfAnAction3ThatNamesABlock() throws Exception {
        assertEquals(List.of(), this.jab(false, true).getFirst());
    }

    // The action types of the transactions the server gets for a jab with stone in hand, and the violations of the jab.
    private List<List<?>> jab(boolean mitigationsOff) throws Exception {
        return this.jab(mitigationsOff, false);
    }

    // As above, with the jab naming 0, 0, 0 or else a block 100 blocks east of the player
    private List<List<?>> jab(boolean mitigationsOff, boolean namesABlock) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 0);
        assertTrue(this.startGame.getPlayerPosition().length() > 12);
        onLoop(session, () -> {
            player.setDisableMitigations(mitigationsOff);
            return null;
        });
        InventoryTransactionPacket jab = this.clickAir(0, stones());
        jab.setActionType(3);
        jab.setBlockPosition(namesABlock ? this.startGame.getPlayerPosition().toInt().add(100, 0, 0) : Vector3i.ZERO);
        List<BedrockPacket> toServer = new ArrayList<>();
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(jab);
            this.client.session.get().sendPacket(hold(0));
            for (BedrockPacket packet; !((packet = this.server.await()) instanceof MobEquipmentPacket); ) {
                toServer.add(packet);
            }
            return null;
        });
        this.assertNothingFailed();
        return List.of(toServer.stream().filter(InventoryTransactionPacket.class::isInstance).map(packet -> ((InventoryTransactionPacket) packet).getActionType()).toList(), violations);
    }

    // A hashed runtime ID that is no state of the palette, such as a block of a newer Bedrock version, is a full cube that Boar can send back, and a fault it reports.
    @Test
    void standsOnABlockItDoesNotKnow() throws Exception {
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), true, List.of()));
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        BedrockBlockTable table = this.table();
        int air = table.networkHash(table.firstIndex("minecraft:air"));
        int unknown = 0x5EEDF00D;
        assertTrue(table.indexOfHash(unknown) < 0);

        List<String> violations = this.violationsWhile(player, () -> this.standOnAFloor(session, air, unknown, 20));
        assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: prediction"));
        assertTrue(onLoop(session, () -> player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)));
        assertEquals(List.of(), violations);

        // Boar's undo of the floor sends the client the same block.
        Vector3i floor = Vector3i.from((this.startGame.getPlayerPosition().getFloorX() & ~15) + 3, 0, (this.startGame.getPlayerPosition().getFloorZ() & ~15) + 5);
        this.client.received.clear();
        onLoop(session, () -> {
            player.ghostBlocks.syncBlock(floor);
            return null;
        });
        assertEquals(unknown, this.resentLayerZero(floor).getDefinition().getRuntimeId());
        assertTrue(this.expectFault("unknown block runtime ID").serverPacket());
        this.assertNothingFailed();
    }

    // A custom state with stone's network hash comes before stone in the sorted palette, so it takes stone's ID and stone takes the next.
    @Test
    void standsOnStoneThatACustomStateMoved() throws Exception {
        // A value found by search, whose state has stone's network hash
        BlockPropertyData clash = new BlockPropertyData("cubecraft:pipe", NbtMap.builder().putList("properties", NbtType.COMPOUND, NbtMap.builder().putString("name", "n").putList("enum", NbtType.STRING, "vajo54aake").build()).putCompound("vanilla_block_data", VANILLA_BLOCK_DATA).build());
        BedrockBlockTable table = this.table();
        int stone = table.networkHash(table.firstIndex("minecraft:stone"));
        ByteArrayOutputStream state = new ByteArrayOutputStream();
        try (NBTOutputStream out = NbtUtils.createWriterLE(state)) {
            out.writeTag(NbtMap.builder().putString("name", "cubecraft:pipe").putCompound("states", NbtMap.builder().putString("n", "vajo54aake").build()).build());
        }
        int hash = 0x811c9dc5;
        for (byte b : state.toByteArray()) {
            hash = (hash ^ (b & 0xFF)) * 0x01000193;
        }
        assertEquals(stone, hash);
        assertTrue(table.indexOfHash(stone + 1) < 0);
        Session session = this.spawn(login -> new AddsCustomBlocks(processors.apply(login), true, List.of(clash)));
        assertTrue(this.startGame.isBlockNetworkIdsHashed());
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        int air = table.networkHash(table.firstIndex("minecraft:air"));

        List<String> violations = this.violationsWhile(player, () -> this.standOnAFloor(session, air, stone + 1, 20));
        Vector3i floor = Vector3i.from((this.startGame.getPlayerPosition().getFloorX() & ~15) + 3, 0, (this.startGame.getPlayerPosition().getFloorZ() & ~15) + 5);
        BoarBlockState floorState = onLoop(session, () -> player.compensatedWorld.getBlockState(floor, 0));
        assertEquals("minecraft:stone", floorState.block().toString());
        assertEquals(stone + 1, floorState.definition(player).getRuntimeId());
        assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: prediction"));
        assertTrue(onLoop(session, () -> player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)));
        assertEquals(List.of(), violations);
        this.assertNothingFailed();
    }

    @Test
    void sendsBackABlockItDoesNotKnowAsItIs() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.readItemsOnTheClient();
        Vector3i unknown = this.standEast(session, player, 1, stoneFloor(this.airRuntimeId, this.stoneRuntimeId)).add(0, 4, 0);
        this.client.received.clear();
        for (int runtimeId : new int[]{this.table().paletteSize() + 5, -5}) {
            onLoop(session, () -> {
                player.compensatedWorld.updateBlock(unknown, 0, runtimeId);
                player.ghostBlocks.syncBlock(unknown);
                return null;
            });
            for (int layer = 0; layer <= 1; layer++) {
                UpdateBlockPacket update = this.client.await(UpdateBlockPacket.class);
                assertEquals(unknown, update.getBlockPosition());
                assertEquals(layer, update.getDataLayer());
                assertEquals(layer == 0 ? runtimeId : this.airRuntimeId, update.getDefinition().getRuntimeId());
            }
            // Boar sends no block back while an earlier one is on its way.
            this.answerUntil(session, () -> !player.ghostBlocks.hasPendingServerUpdate(unknown));
        }
        this.assertNothingFailed();
    }

    @Test
    void sendsBoarsUndoWithTheServersOpenBatch() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));

        // A batch the server has begun and not flushed yet, with Boar's undo written in the middle
        SetPlayerGameTypePacket survival = new SetPlayerGameTypePacket();
        survival.setGamemode(GameType.SURVIVAL.ordinal());
        RECORDER.sent.clear();
        this.client.received.clear();
        this.server.send(survival);
        awaitOnLoop(session, () -> RECORDER.sent.contains(SetPlayerGameTypePacket.class));
        this.undoOutOfReach(session, 0, stones(64, 1));
        SetTimePacket time = new SetTimePacket();
        time.setTime(6000);
        this.server.send(time);
        this.assertOnlyLatencyPacketsFor(300);

        this.server.send(new Flush());
        List<Class<?>> received = this.receivedUntilAcknowledgment();
        assertEquals(8, Collections.frequency(received, UpdateBlockPacket.class));
        assertEquals(List.of(SetPlayerGameTypePacket.class, UpdateBlockPacket.class, InventorySlotPacket.class, SetTimePacket.class, NetworkStackLatencyPacket.class), received.stream().distinct().toList());
        this.assertNothingFailed();
    }

    @Test
    void sendsBoarsSlotWithABatchTheServerBeginsBeforeTheFlushRuns() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.giveAndAcknowledge(session, player, 0, stones(64, 1));

        // updateSlot queues the flush, and a server batch begins before it runs.
        this.client.received.clear();
        onLoop(session, () -> {
            player.getInventoryAccessor().updateSlot(0);
            TestBoar.openServerBatch(player);
            return null;
        });
        this.assertOnlyLatencyPacketsFor(300);

        this.server.send(new Flush());
        assertEquals(List.of(InventorySlotPacket.class, NetworkStackLatencyPacket.class), this.receivedUntilAcknowledgment());
        this.assertNothingFailed();
    }

    @Test
    void forgetsTheLastServersItemsAtATransfer() throws Exception {
        FakeSpectrumServer next = this.nextServer();
        try {
            Session session = this.spawn();
            BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
            this.giveAndAcknowledge(session, player, 0, stones(64, 1));
            // A new stack the client does not acknowledge before it leaves the server. Boar still has the one before it, and sends neither.
            InventorySlotPacket newer = new InventorySlotPacket();
            newer.setContainerId(ContainerId.INVENTORY);
            newer.setSlot(0);
            newer.setItem(stones(10, 2));
            this.server.send(newer);
            this.server.send(new Flush());
            this.client.await(InventorySlotPacket.class);

            session.transfer(next.address()).get(10, TimeUnit.SECONDS);
            this.client.received.clear();
            onLoop(session, () -> {
                player.getInventoryAccessor().updateSlot(0);
                return null;
            });
            next.send(new SetTimePacket());
            next.send(new Flush());
            for (BedrockPacket packet; !((packet = this.client.received.poll(10, TimeUnit.SECONDS)) instanceof SetTimePacket); ) {
                assertNotNull(packet);
                assertFalse(packet instanceof InventorySlotPacket, "the last server's item");
            }
            this.assertNothingFailed();
        } finally {
            next.close();
        }
    }

    private Vector3i standOnAStoneFloor(Session session) throws Exception {
        return this.standOnAFloor(session, this.airRuntimeId, this.stoneRuntimeId, 5);
    }

    // Sends the chunk under the StartGame position with a floor of this block at Y 0, and inputs standing on it for this many ticks. Returns the block of the player's feet.
    private Vector3i standOnAFloor(Session session, int air, int floor, int ticks) throws Exception {
        return this.standOnAFloor(session, air, floor, ticks, 1);
    }

    // As above, on a floor whose top is this high above Y 0
    private Vector3i standOnAFloor(Session session, int air, int floor, int ticks, float top) throws Exception {
        return this.standOnAFloor(session, air, floor, ticks, top, 1);
    }

    // As above, with this many chunks on each side of the player's own
    private Vector3i standOnAFloor(Session session, int air, int floor, int ticks, float top, int chunksAround) throws Exception {
        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        for (int x = chunkX - chunksAround; x <= chunkX + chunksAround; x++) {
            for (int z = chunkZ - chunksAround; z <= chunkZ + chunksAround; z++) {
                this.server.send(chunk(x, z, stoneFloor(air, floor)));
            }
        }
        this.server.send(new Flush());
        Vector3i feet = Vector3i.from((chunkX << 4) + 3, 1, (chunkZ << 4) + 5);
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (!onLoop(session, () -> !player.compensatedWorld.getBlockState(feet.sub(0, 1, 0), 0).isAir())) {
            assertTrue(System.nanoTime() < deadline, "no floor within 10 seconds");
            this.answerLatency();
            Thread.sleep(20);
        }
        long before = RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
        for (int tick = 1; tick <= ticks; tick++) {
            this.answerLatency();
            PlayerAuthInputPacket input = authInput();
            input.setPosition(eyes(feet).sub(0, 1 - top, 0));
            // The gravity that the floor stops in the next tick
            input.setDelta(Vector3f.from(0, -0.0784F, 0));
            input.setTick(tick);
            this.client.session.get().sendPacket(input);
            Thread.sleep(50);
        }
        awaitOnLoop(session, () -> RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count() >= before + ticks);
        return feet;
    }

    // The first runtime ID of a custom state in the player's palette
    private int customRuntimeId(Session session, BoarPlayer player) throws Exception {
        return onLoop(session, () -> {
            for (int runtimeId = 0; ; runtimeId++) {
                if (player.gameContent.blocks().toIntermediary().applyAsInt(runtimeId) >= BedrockBlockUnion.get().table().paletteSize()) {
                    return runtimeId;
                }
            }
        });
    }

    // The next layer 0 UpdateBlock the client gets at this position
    private UpdateBlockPacket resentLayerZero(Vector3i position) throws Exception {
        while (true) {
            BedrockPacket packet = this.client.received.poll(10, TimeUnit.SECONDS);
            assertNotNull(packet, "no UpdateBlock at " + position);
            if (packet instanceof UpdateBlockPacket update && update.getBlockPosition().equals(position) && update.getDataLayer() == 0) {
                return update;
            }
        }
    }

    // Places a block far out of reach while holding this slot, which Boar undoes, and returns the slot it sends the client then.
    private InventorySlotPacket placeOutOfReach(Session session, int slot, ItemData inHand) throws Exception {
        this.undoOutOfReach(session, slot, inHand);
        return this.client.await(InventorySlotPacket.class);
    }

    // Places a block far out of reach while holding this slot, and waits until Boar has written the client its undo.
    private void undoOutOfReach(Session session, int slot, ItemData inHand) throws Exception {
        Vector3f eyes = this.startGame.getPlayerPosition();
        InventoryTransactionPacket place = place(eyes.toInt().add(30, -2, 0), eyes, inHand);
        place.setHotbarSlot(slot);
        RECORDER.sent.clear();
        this.client.session.get().sendPacket(place);
        awaitOnLoop(session, () -> RECORDER.sent.contains(UpdateBlockPacket.class));
    }

    // Where the client says its eyes are when it stands in this block
    private static Vector3f eyes(Vector3i feet) {
        return Vector3f.from(feet.getX() + 0.5F, feet.getY() + 1.62F, feet.getZ() + 0.5F);
    }

    // Has the server say the player uses an item the client never started to use, which Boar answers by releasing the item at the client's next input.
    // The release's head position is that of the input before, at the StartGame position.
    // Returns what the server got up to that input.
    private List<BedrockPacket> releaseFromBoar(Session session, BoarPlayer player) throws Exception {
        Vector3f head = this.startGame.getPlayerPosition();
        this.answerLatency();
        PlayerAuthInputPacket first = authInput();
        first.setPosition(head);
        this.client.session.get().sendPacket(first);
        while (!(this.server.await() instanceof PlayerAuthInputPacket)) {
            // The client's latency answers.
        }

        SetEntityDataPacket using = new SetEntityDataPacket();
        using.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        using.getMetadata().setFlag(EntityFlag.USING_ITEM, true);
        this.server.send(using);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityDataPacket.class);
        awaitOnLoop(session, () -> player.getItemInUse().isServerOnlyUse());
        assertTrue(onLoop(session, () -> player.getItemInUse().isServerOnlyUse()));

        PlayerAuthInputPacket second = authInput();
        second.setPosition(head.add(0, 0, 0.1F));
        second.setTick(2);
        this.client.session.get().sendPacket(second);
        List<BedrockPacket> toServer = new ArrayList<>();
        for (BedrockPacket packet; !((packet = this.server.await()) instanceof PlayerAuthInputPacket); ) {
            toServer.add(packet);
        }
        // Boar handled the server's use; since the client is not using an item, it called releaseItem first.
        assertFalse(onLoop(session, () -> player.getItemInUse().isServerOnlyUse()));
        return toServer;
    }

    // A sub-chunk at Y 0 to 15 with a stone floor at Y 0 and a line of oak fences along X at Y 1 and local Z FENCE_Z.
    private ByteBuf fenceLine() {
        int fence = this.table().defaultIndex("minecraft:oak_fence");
        ByteBuf data = Unpooled.buffer();
        data.writeByte(9).writeByte(1).writeByte(0);
        // Two bits per block, so 16 blocks in each word, at index x << 8 | z << 4 | y: one word is one column of Y 0 to 15.
        data.writeByte(2 << 1 | 1);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                data.writeIntLE(z == FENCE_Z ? 1 | 2 << 2 : 1);
            }
        }
        VarInts.writeInt(data, 3);
        VarInts.writeInt(data, this.airRuntimeId);
        VarInts.writeInt(data, this.stoneRuntimeId);
        VarInts.writeInt(data, fence);
        return data;
    }

    // A sub-chunk at this section Y with these runtime IDs, one array for each layer, by block index x << 8 | z << 4 | y.
    private static ByteBuf subChunk(int sectionY, int[]... layers) {
        ByteBuf data = Unpooled.buffer();
        data.writeByte(9).writeByte(layers.length).writeByte(sectionY);
        for (int[] blocks : layers) {
            List<Integer> palette = Arrays.stream(blocks).distinct().boxed().toList();
            // 8 bits per block, so 4 blocks in each word
            data.writeByte(8 << 1 | 1);
            for (int word = 0; word < 4096 / 4; word++) {
                int bits = 0;
                for (int b = 0; b < 4; b++) {
                    bits |= palette.indexOf(blocks[word * 4 + b]) << b * 8;
                }
                data.writeIntLE(bits);
            }
            VarInts.writeInt(data, palette.size());
            palette.forEach(id -> VarInts.writeInt(data, id));
        }
        return data;
    }

    // The palette index, and so the runtime ID without custom blocks, of the state of this block with these values instead
    private int state(String name, Object... values) {
        BedrockBlockTable table = this.table();
        NbtMapBuilder states = table.states(table.firstIndex(name)).toBuilder();
        for (int i = 0; i < values.length; i += 2) {
            states.put((String) values[i], values[i + 1]);
        }
        int index = table.index(name, states.build());
        assertTrue(index >= 0, name + " " + List.of(values));
        return index;
    }

    // Each box's minX, minY, minZ, maxX, maxY, maxZ in a row, since Box does not override equals(Object)
    private static float[] corners(List<Box> boxes) {
        float[] corners = new float[boxes.size() * 6];
        for (int i = 0; i < boxes.size(); i++) {
            Box box = boxes.get(i);
            System.arraycopy(new float[]{box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ}, 0, corners, i * 6, 6);
        }
        return corners;
    }

    // Waits this long, and fails if the client gets any packet but Boar's latency packets.
    private void assertOnlyLatencyPacketsFor(long millis) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(millis);
        List<Class<?>> received = new ArrayList<>();
        for (BedrockPacket packet; (packet = this.client.received.poll(deadline - System.nanoTime(), TimeUnit.NANOSECONDS)) != null; ) {
            received.add(packet.getClass());
        }
        assertTrue(received.stream().allMatch(NetworkStackLatencyPacket.class::equals), received.toString());
    }

    // The packets the client gets up to the next NetworkStackLatency.
    private List<Class<?>> receivedUntilAcknowledgment() throws Exception {
        List<Class<?>> received = new ArrayList<>();
        while (!received.contains(NetworkStackLatencyPacket.class)) {
            BedrockPacket packet = this.client.received.poll(10, TimeUnit.SECONDS);
            assertNotNull(packet, received.toString());
            received.add(packet.getClass());
        }
        return received;
    }

    // A custom block of 1 state. cubecraft:tiles and cubecraft:lamp sort after stone and air by name hash, so they move neither.
    private static BlockPropertyData plainBlock(String name) {
        return new BlockPropertyData(name, NbtMap.builder().putCompound("vanilla_block_data", VANILLA_BLOCK_DATA).build());
    }

    // A custom block with this property, or none, and this base minecraft:collision_box and permutation, each of which may be null
    private static BlockPropertyData customBlock(String name, NbtMap property, NbtMap collisionBox, NbtMap permutation) {
        NbtMapBuilder properties = NbtMap.builder();
        if (property != null) {
            properties.putList("properties", NbtType.COMPOUND, property);
        }
        properties.putCompound("components", collisionBox == null ? NbtMap.EMPTY : NbtMap.builder().putCompound("minecraft:collision_box", collisionBox).build());
        if (permutation != null) {
            properties.putList("permutations", NbtType.COMPOUND, permutation);
        }
        return new BlockPropertyData(name, properties.putCompound("vanilla_block_data", VANILLA_BLOCK_DATA).build());
    }

    // A minecraft:collision_box of one box, with corners in 1/16 of a block, as Geyser 2.12 writes it
    private static NbtMap collisionBox(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
        NbtMap box = NbtMap.builder().putFloat("minX", minX).putFloat("minY", minY).putFloat("minZ", minZ).putFloat("maxX", maxX).putFloat("maxY", maxY).putFloat("maxZ", maxZ).build();
        return NbtMap.builder().putBoolean("enabled", true).putList("boxes", NbtType.COMPOUND, box).build();
    }

    // This block as a server that leaves out vanilla_block_data sends it
    private static BlockPropertyData withoutVanillaBlockData(BlockPropertyData block) {
        NbtMapBuilder properties = block.getProperties().toBuilder();
        properties.remove("vanilla_block_data");
        return new BlockPropertyData(block.getName(), properties.build());
    }

    // A block with a property without values, which the client cannot read
    private static BlockPropertyData noValues() {
        NbtMap open = NbtMap.builder().putString("name", "open").putList("enum", NbtType.BYTE, List.of()).build();
        return new BlockPropertyData("cubecraft:broken", NbtMap.builder().putList("properties", NbtType.COMPOUND, open).putCompound("vanilla_block_data", VANILLA_BLOCK_DATA).build());
    }

    // A custom block of 2 states
    private static BlockPropertyData pipe() {
        NbtMap open = NbtMap.builder().putString("name", "open").putList("enum", NbtType.BYTE, (byte) 0, (byte) 1).build();
        return new BlockPropertyData("cubecraft:pipe", NbtMap.builder().putList("properties", NbtType.COMPOUND, open).putCompound("vanilla_block_data", VANILLA_BLOCK_DATA).build());
    }

    // Boar's processor, with these custom blocks added to the StartGame the client is sent, its hashed IDs set, and the player's X set to spawnX unless it is null
    record AddsCustomBlocks(Processor boar, boolean hashedIds, List<BlockPropertyData> blocks, Float spawnX) implements Processor {
        AddsCustomBlocks(Processor boar, boolean hashedIds, List<BlockPropertyData> blocks) {
            this(boar, hashedIds, blocks, null);
        }

        @Override
        public Set<Integer> clientDecode() {
            return this.boar.clientDecode();
        }

        @Override
        public Set<Integer> serverDecode() {
            return this.boar.serverDecode();
        }

        @Override
        public boolean clientCache() {
            return this.boar.clientCache();
        }

        @Override
        public void startGame(Session session, StartGamePacket startGame) {
            startGame.getBlockProperties().addAll(this.blocks);
            startGame.setBlockNetworkIdsHashed(this.hashedIds);
            if (this.spawnX != null) {
                Vector3f spawn = startGame.getPlayerPosition();
                startGame.setPlayerPosition(Vector3f.from(this.spawnX, spawn.getY(), spawn.getZ()));
            }
            this.boar.startGame(session, startGame);
        }

        @Override
        public void spawned(Session session) {
            this.boar.spawned(session);
        }

        @Override
        public void client(Session session, List<PacketContext> batch) {
            this.boar.client(session, batch);
        }

        @Override
        public void server(Session session, PacketContext packet) {
            this.boar.server(session, packet);
        }

        @Override
        public void preTransfer(Session session, String origin, String target) {
            this.boar.preTransfer(session, origin, target);
        }

        @Override
        public void serverGame(Session session, ServerGameData data) {
            this.boar.serverGame(session, data);
        }

        @Override
        public void flush(Session session) {
            this.boar.flush(session);
        }

        @Override
        public void disconnect(Session session) {
            this.boar.disconnect(session);
        }
    }

    // Sends a TextPacket through Boar's pipeline on the player's event loop, from the client or to it, with these hooks added after the others.
    private static BoarPacketContext throughPipeline(Session session, BoarPlayer player, boolean fromClient, BoarPacketHook... hooks) throws Exception {
        return onLoop(session, () -> {
            for (BoarPacketHook hook : hooks) {
                Boar.getInstance().getPacketHookRegistry().register(hook);
            }
            try {
                BoarPacketContext context = new BoarPacketContext(player, new TextPacket(), fromClient ? BoarPacketContext.Sender.CLIENT : BoarPacketContext.Sender.SERVER);
                if (fromClient) {
                    BoarPipeline.fromClient(context);
                } else {
                    BoarPipeline.fromServer(context);
                }
                return context;
            } finally {
                for (BoarPacketHook hook : hooks) {
                    Boar.getInstance().getPacketHookRegistry().unregister(hook);
                }
            }
        });
    }

    // Throws before and after Boar's work on each packet of one type, from the client or to it.
    private static final class Thrower implements BoarPacketHook {
        final RuntimeException thrown = new IllegalStateException("thrown by the test");
        private final Class<? extends BedrockPacket> type;

        Thrower(Class<? extends BedrockPacket> type) {
            this.type = type;
        }

        @Override
        public boolean readsOnly() {
            return true;
        }

        @Override
        public void before(BoarPacketContext context, boolean fromClient) {
            if (this.type.isInstance(context.packet())) {
                throw this.thrown;
            }
        }

        @Override
        public void after(BoarPacketContext context, boolean fromClient) {
            if (this.type.isInstance(context.packet())) {
                throw this.thrown;
            }
        }
    }

    // A check that throws at each packet to the client.
    @CheckInfo(name = "ThrowsAtEveryPacket")
    private static final class ThrowsAtEveryPacket extends BaseCheck implements PacketCheck {
        private final RuntimeException thrown;

        ThrowsAtEveryPacket(BoarPlayer player, RuntimeException thrown) {
            super(player);
            this.thrown = thrown;
        }

        @Override
        public void onPacketSend(BoarPacketContext context) {
            if (!(context.packet() instanceof NetworkStackLatencyPacket)) {
                throw this.thrown;
            }
        }
    }

    // A check that throws at each SetEntityMotion to the client.
    @CheckInfo(name = "ThrowsAtMotion")
    private static final class ThrowsAtMotion extends BaseCheck implements PacketCheck {
        private final RuntimeException thrown;

        ThrowsAtMotion(BoarPlayer player, RuntimeException thrown) {
            super(player);
            this.thrown = thrown;
        }

        @Override
        public void onPacketSend(BoarPacketContext context) {
            if (context.packet() instanceof SetEntityMotionPacket) {
                throw this.thrown;
            }
        }
    }

    // A check that throws at the server's latency packet of timestamp 777777777.
    @CheckInfo(name = "ThrowsAtLatency")
    private static final class ThrowsAtLatency extends BaseCheck implements PacketCheck {
        private final RuntimeException thrown;

        ThrowsAtLatency(BoarPlayer player, RuntimeException thrown) {
            super(player);
            this.thrown = thrown;
        }

        @Override
        public void onPacketSend(BoarPacketContext context) {
            if (context.packet() instanceof NetworkStackLatencyPacket latency && latency.getTimestamp() == 777_777_777L) {
                throw this.thrown;
            }
        }
    }

    // A check that throws at the first latency packet to the client it sees, once. The server of the test sends none, so it is one of Boar's own keepalives.
    @CheckInfo(name = "ThrowsAtKeepalive")
    private static final class ThrowsAtKeepalive extends BaseCheck implements PacketCheck {
        private final RuntimeException thrown;
        private boolean done;

        ThrowsAtKeepalive(BoarPlayer player, RuntimeException thrown) {
            super(player);
            this.thrown = thrown;
        }

        @Override
        public void onPacketSend(BoarPacketContext context) {
            if (!this.done && context.packet() instanceof NetworkStackLatencyPacket) {
                this.done = true;
                throw this.thrown;
            }
        }
    }

    // An item whose identifier and components cannot be read.
    private record BrokenItem(RuntimeException noIdentifier, RuntimeException noComponents) implements ItemDefinition {
        @Override
        public String getIdentifier() {
            throw this.noIdentifier;
        }

        @Override
        public int getRuntimeId() {
            return 9999;
        }

        @Override
        public boolean isComponentBased() {
            return true;
        }

        @Override
        public NbtMap getComponentData() {
            throw this.noComponents;
        }
    }

    private record ThrowingAck(RuntimeException thrown) implements Acknowledgment {
        @Override
        public void apply(BoarPlayer player) {
            throw this.thrown;
        }
    }

    private record NextAck(AtomicBoolean ran) implements Acknowledgment {
        @Override
        public void apply(BoarPlayer player) {
            this.ran.set(true);
        }
    }

    // Someone who has Boar's alerts on.
    private record Staff(UUID uuid, List<String> messages) implements MessageRecipient, Identifiable {
        @Override
        public String name() {
            return "Staff";
        }

        @Override
        public void sendMessage(String message) {
            this.messages.add(message);
        }
    }
}
