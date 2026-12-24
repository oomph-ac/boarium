package ac.oomph.boarium.session;

import ac.boar.anticheat.Boar;
import ac.boar.anticheat.check.api.BaseCheck;
import ac.boar.anticheat.check.api.impl.PacketCheck;
import ac.boar.anticheat.compensated.cache.container.impl.TradeContainerCache;
import ac.boar.anticheat.compensated.cache.entity.EntityCache;
import ac.boar.anticheat.data.effect.Effect;
import ac.boar.anticheat.data.vanilla.StatusEffect;
import ac.boar.anticheat.entity.component.ActorHeadInWaterFlagComponent;
import ac.boar.anticheat.entity.component.HorizontalCollisionFlagComponent;
import ac.boar.anticheat.entity.component.OnGroundFlagComponent;
import ac.boar.anticheat.entity.component.VerticalCollisionFlagComponent;
import ac.boar.anticheat.entity.component.WasInWaterFlagComponent;
import ac.boar.anticheat.fault.Fault;
import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.anticheat.validator.inventory.ItemTransactionValidator;
import ac.boar.anticheat.player.data.StaticSeatTracker;
import ac.boar.anticheat.player.data.VehicleData;
import ac.boar.anticheat.player.data.VehicleType;
import ac.boar.anticheat.prediction.vehicle.FollowerHistory;
import ac.boar.anticheat.util.Dimension;
import ac.boar.anticheat.util.MathUtil;
import ac.boar.anticheat.util.geyser.BoarChunk;
import ac.boar.anticheat.util.math.Direction;
import ac.boar.anticheat.util.math.Vec3;
import ac.boar.anticheat.validator.blockbreak.BlockBreak;
import ac.boar.api.anticheat.annotations.CheckInfo;
import ac.boar.protocol.BoarPacketContext;
import ac.boar.protocol.BoarPacketHook;
import ac.boar.protocol.BoarPipeline;
import ac.oomph.boarium.boar.TestBoar;
import ac.oomph.boarium.protocol.Definitions;
import ac.oomph.boarium.server.packet.Flush;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.codec.v1001.Bedrock_v1001;
import org.cloudburstmc.protocol.bedrock.data.Ability;
import org.cloudburstmc.protocol.bedrock.data.AbilityLayer;
import org.cloudburstmc.protocol.bedrock.data.AttributeData;
import org.cloudburstmc.protocol.bedrock.data.BlockChangeEntry;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.bedrock.data.HeightMapDataType;
import org.cloudburstmc.protocol.bedrock.data.InputMode;
import org.cloudburstmc.protocol.bedrock.data.MovementEffectType;
import org.cloudburstmc.protocol.bedrock.data.PlayerActionType;
import org.cloudburstmc.protocol.bedrock.data.PlayerAuthInputData;
import org.cloudburstmc.protocol.bedrock.data.PlayerBlockActionData;
import org.cloudburstmc.protocol.bedrock.data.PlayerPermission;
import org.cloudburstmc.protocol.bedrock.data.ServerboundLoadingScreenPacketType;
import org.cloudburstmc.protocol.bedrock.data.SubChunkData;
import org.cloudburstmc.protocol.bedrock.data.SubChunkRequestResult;
import org.cloudburstmc.protocol.bedrock.data.attribute.AttributeModifierData;
import org.cloudburstmc.protocol.bedrock.data.attribute.AttributeOperation;
import org.cloudburstmc.protocol.bedrock.data.command.CommandPermission;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityEventType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityLinkData;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerId;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.CreativeItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.FullContainerName;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.PotionMixData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.SwapAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.PlaceAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponse;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseContainer;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseSlot;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseStatus;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.InventoryActionData;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.InventorySource;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.InventoryTransactionType;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.ItemUseTransaction;
import org.cloudburstmc.protocol.bedrock.packet.AddEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.BlockEntityDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.ChangeDimensionPacket;
import org.cloudburstmc.protocol.bedrock.packet.ChunkRadiusUpdatedPacket;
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
import org.cloudburstmc.protocol.bedrock.packet.MobEffectPacket;
import org.cloudburstmc.protocol.bedrock.packet.MobEquipmentPacket;
import org.cloudburstmc.protocol.bedrock.packet.MotionPredictionHintsPacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityAbsolutePacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityDeltaPacket;
import org.cloudburstmc.protocol.bedrock.packet.MovePlayerPacket;
import org.cloudburstmc.protocol.bedrock.packet.MovementEffectPacket;
import org.cloudburstmc.protocol.bedrock.packet.NetworkStackLatencyPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerAuthInputPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerHotbarPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket;
import org.cloudburstmc.protocol.bedrock.packet.RemoveEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.RespawnPacket;
import org.cloudburstmc.protocol.bedrock.packet.ServerboundLoadingScreenPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityLinkPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityMotionPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetHealthPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetPlayerGameTypePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetSpawnPositionPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetTimePacket;
import org.cloudburstmc.protocol.bedrock.packet.StartGamePacket;
import org.cloudburstmc.protocol.bedrock.packet.SubChunkPacket;
import org.cloudburstmc.protocol.bedrock.packet.TextPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateAbilitiesPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateAttributesPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdatePlayerGameTypePacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateSubChunkBlocksPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateTradePacket;
import org.cloudburstmc.protocol.common.util.VarInts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToLongFunction;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// The order in which Boar handles one packet, the cancels between its steps, and when the server's packets change Boar's model.
class BoarPacketOrderTest extends BoarSessionBase {
    private static final long PIG_RUNTIME_ID = 30;
    private static final long PIG_UNIQUE_ID = -30;
    private static final ItemData BOW = ItemData.builder().definition(new SimpleItemDefinition("minecraft:bow", 331, false)).count(1).build();
    // A packet Boar passes at once, after the packets a test checks.
    private static final MobEquipmentPacket MARKER = hold(0);

    @Test
    void ticksNeitherThePlayerNorPlacementsNorFlyingForAnInputACheckCancelled() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        PlayerAuthInputPacket input = authInput();
        // Bad Packet A cancels it.
        input.setPosition(Vector3f.from(Float.NaN, 64, 0));
        assertEquals(new InputRun(false, false, false, false, false, false, true), this.runKicked(session, player, input));
        this.assertNothingFailed();
    }

    @Test
    void ticksNeitherThePlayerNorPlacementsNorFlyingForAnInputWithANegativeTick() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        PlayerAuthInputPacket input = authInput();
        input.setTick(-5);
        assertEquals(new InputRun(false, false, false, false, false, false, true), this.runKicked(session, player, input));
        this.assertNothingFailed();
    }

    @Test
    void countsThePlayersTickButNotPlacementsOrFlyingForAnInputTimerRefuses() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        passTimersLimit(session, player);
        PlayerAuthInputPacket refused = authInput();
        refused.setTick(4);
        InputRun[] run = new InputRun[1];
        List<String> violations = this.violationsWhile(player, () -> run[0] = this.run(session, player, refused));
        assertEquals(new InputRun(false, true, false, false, false, false, true), run[0]);
        assertTimerRefusedOneInput(violations);
        this.assertNothingFailed();
    }

    // Bad Packet A cancels an input whose position is not a number also with mitigations off.
    @Test
    void ticksNeitherThePlayerNorPlacementsNorFlyingForAnInputACheckCancelledWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        mitigationsOff(session, player);
        PlayerAuthInputPacket input = authInput();
        input.setPosition(Vector3f.from(Float.NaN, 64, 0));
        assertEquals(new InputRun(false, false, false, false, false, false, true), this.run(session, player, input));
        this.assertNothingFailed();
    }

    // The client sends 5 inputs faster than time allows, which Timer refuses, and then inputs Timer lets through. Boar forgets the placement, which has 2 ticks left, at the second input it lets through.
    @Test
    void countsThePlacementTimersOnlyForInputsTimerLetsThrough() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i placed = onLoop(session, () -> placementWithTicksLeft(player, 2));
        passTimersLimit(session, player);
        List<Long> passed = new ArrayList<>();
        List<String> violations = this.violationsWhile(player, () -> passed.addAll(this.sendInputsAndMarker(1, 5)));
        assertEquals(List.of(), passed);
        assertEquals(5, violations.size(), violations.toString());
        assertTrue(violations.stream().allMatch(violation -> violation.startsWith("Timer balance=")), violations.toString());
        assertTrue(onLoop(session, () -> player.ghostBlocks.isUnansweredPlacement(placed)));

        creditTimer(session, player);
        assertEquals(List.of(6L), this.sendInputsAndMarker(6, 6));
        assertTrue(onLoop(session, () -> player.ghostBlocks.isUnansweredPlacement(placed)));
        assertEquals(List.of(7L), this.sendInputsAndMarker(7, 7));
        assertFalse(onLoop(session, () -> player.ghostBlocks.isUnansweredPlacement(placed)));
        this.assertNothingFailed();
    }

    // As above with mitigations off: Timer flags the 2 inputs that come faster than time allows but refuses neither, so each counts the placement timers down.
    @Test
    void countsThePlacementTimersForInputsTimerFlagsWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i placed = onLoop(session, () -> placementWithTicksLeft(player, 2));
        passTimersLimit(session, player);
        mitigationsOff(session, player);
        List<Long> passed = new ArrayList<>();
        List<String> violations = this.violationsWhile(player, () -> passed.addAll(this.sendInputsAndMarker(1, 2)));
        assertEquals(List.of(1L, 2L), passed);
        assertEquals(2, violations.size(), violations.toString());
        assertTrue(violations.stream().allMatch(violation -> violation.startsWith("Timer balance=")), violations.toString());
        assertFalse(onLoop(session, () -> player.ghostBlocks.isUnansweredPlacement(placed)));
        this.assertNothingFailed();
    }

    // Sends inputs with these ticks at once, then the marker, and returns the ticks of the inputs the server got before the marker.
    private List<Long> sendInputsAndMarker(long first, long last) throws Exception {
        for (long tick = first; tick <= last; tick++) {
            PlayerAuthInputPacket input = authInput();
            input.setTick(tick);
            this.client.session.get().sendPacket(input);
        }
        this.client.session.get().sendPacket(MARKER);
        return this.toServerUntil(MobEquipmentPacket.class).stream().filter(PlayerAuthInputPacket.class::isInstance).map(packet -> ((PlayerAuthInputPacket) packet).getTick()).toList();
    }

    @Test
    void passesButSkipsThePostPredictionForAnInputThatLeftAVehicleBeforeItsDismountTeleport() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.driveABoat(session, player);
        // The client does not answer the teleport.
        this.server.send(this.teleport(0));
        this.server.send(new Flush());
        this.client.await(MovePlayerPacket.class);

        StatusEffect effect = new StatusEffect(0, 40);
        onLoop(session, () -> player.mobEffects.activeEffects.put(Effect.LEVITATION, effect));
        // Without IN_CLIENT_PREDICTED_IN_VEHICLE: the client left the boat.
        assertEquals(new InputRun(true, true, true, false, true, true, true), this.run(session, player, authInput()));
        assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: vehicle, left it before the dismount teleport arrived, held"));
        assertEquals(39, effect.getDuration());
        this.assertNothingFailed();
    }

    // The validator refuses a transaction without actions, and Boar cancels the client's answers to its own latency packets.
    @Test
    void runsTheChecksOnAPacketAnEarlierStepCancelled() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Seen seen = onLoop(session, () -> {
            Seen check = new Seen(player);
            player.getCheckHolder().put(Seen.class, check);
            return check;
        });
        InventoryTransactionPacket noActions = new InventoryTransactionPacket();
        noActions.setTransactionType(InventoryTransactionType.NORMAL);
        this.client.session.get().sendPacket(noActions);
        this.server.send(new SetTimePacket());
        this.server.send(new Flush());
        this.answerLatencyAfter(SetTimePacket.class);
        this.client.session.get().sendPacket(authInput());

        List<BedrockPacket> toServer = this.toServerUntil(PlayerAuthInputPacket.class);
        assertTrue(toServer.stream().noneMatch(packet -> packet instanceof InventoryTransactionPacket || packet instanceof NetworkStackLatencyPacket), toServer.toString());
        assertTrue(seen.packets.contains("InventoryTransactionPacket cancelled"), seen.packets.toString());
        assertTrue(seen.packets.contains("NetworkStackLatencyPacket cancelled"), seen.packets.toString());
        this.assertNothingFailed();
    }

    // The hook runs before Boar's work, and cancels each transaction and MobEquipment. Boar would let both through, but no step takes a cancel back, and the inventory step does not run for a cancelled packet, so the held slot stays.
    @Test
    void dropsAValidTransactionThatAHookCancelledAndKeepsTheHeldSlotOfACancelledMobEquipment() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        BoarPacketHook canceller = new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void before(BoarPacketContext context, boolean fromClient) {
                if (fromClient && (context.packet() instanceof InventoryTransactionPacket || context.packet() instanceof MobEquipmentPacket)) {
                    context.cancel("cancelled by the test");
                }
            }
        };
        this.insert(canceller);
        InventoryTransactionPacket release = new InventoryTransactionPacket();
        release.setTransactionType(InventoryTransactionType.ITEM_RELEASE);
        release.setActionType(0);
        release.setHotbarSlot(0);
        release.setItemInHand(ItemData.AIR);
        release.setHeadPosition(this.startGame.getPlayerPosition());
        this.client.session.get().sendPacket(release);
        this.client.session.get().sendPacket(hold(1));
        this.client.session.get().sendPacket(authInput());

        List<BedrockPacket> toServer = this.toServerUntil(PlayerAuthInputPacket.class);
        assertTrue(toServer.stream().noneMatch(InventoryTransactionPacket.class::isInstance), toServer.toString());
        assertTrue(toServer.stream().noneMatch(MobEquipmentPacket.class::isInstance), toServer.toString());
        assertEquals(0, onLoop(session, () -> player.compensatedInventory.heldItemSlot));
        this.assertNothingFailed();
    }

    @Test
    void holdsAnAttackUntilTheNextInputAndSendsItToTheServerBeforeThatInput() throws Exception {
        Session session = this.spawn();
        this.addPig(session, 1.5F);
        this.client.session.get().sendPacket(this.attack());
        // A packet Boar passes at once, after the attack.
        this.client.session.get().sendPacket(hold(0));
        assertTrue(this.toServerUntil(MobEquipmentPacket.class).stream().noneMatch(InventoryTransactionPacket.class::isInstance));

        this.client.session.get().sendPacket(authInput());
        List<BedrockPacket> toServer = this.toServerUntil(PlayerAuthInputPacket.class);
        assertEquals(1, toServer.size(), toServer.toString());
        assertEquals(InventoryTransactionType.ITEM_USE_ON_ENTITY, ((InventoryTransactionPacket) toServer.getFirst()).getTransactionType());
        this.assertNothingFailed();
    }

    // The player holds 64 stone in slot 2 and has a bow in slot 5. With mitigations off, the client attacks the pig from slot 2 with the stone, from slot 2 with an empty hand, from slot 2 with a bow, and from slot 5 with the stone:
    // the last two are flagged. With mitigations on, an attack from slot 9 reaches the server at none of the next two inputs, and then the attacks from slot 5 with the stone and with the bow reach it.
    @Test
    void flagsAnAttackWithAnotherItemThanItsSlotHolds() throws Exception {
        Session session = this.spawn();
        this.addPig(session, 1.5F);
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.holdStones(session, player, 2);
        this.giveBow(session, player, 5);
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(this.attack(1, 2, this.stones(64, 1)));
            this.client.session.get().sendPacket(this.attack(2, 2, ItemData.AIR));
            this.client.session.get().sendPacket(this.attack(3, 2, BOW));
            this.client.session.get().sendPacket(this.attack(4, 5, this.stones(64, 1)));
            this.client.session.get().sendPacket(hold(5));
            this.toServerUntil(MobEquipmentPacket.class);
            return null;
        }).stream().filter(violation -> violation.startsWith("Inventory ")).toList();
        assertEquals(2, violations.size(), violations.toString());
        assertTrue(violations.stream().allMatch(violation -> violation.contains("held item mismatch")), violations.toString());
        assertTrue(violations.get(0).contains("claimed=minecraft:bow") && violations.get(1).contains("predicted=minecraft:bow"), violations.toString());
        this.client.session.get().sendPacket(authInput());
        this.toServerUntil(PlayerAuthInputPacket.class);

        onLoop(session, () -> {
            player.setDisableMitigations(false);
            return null;
        });
        this.client.session.get().sendPacket(this.attack(5, 9, BOW));
        for (int tick = 2; tick <= 3; tick++) {
            Thread.sleep(50);
            PlayerAuthInputPacket input = authInput();
            input.setTick(tick);
            this.client.session.get().sendPacket(input);
            assertEquals(List.of(), attacks(this.toServerUntil(PlayerAuthInputPacket.class)));
        }
        this.client.session.get().sendPacket(this.attack(6, 5, this.stones(64, 1)));
        this.client.session.get().sendPacket(this.attack(7, 5, BOW));
        Thread.sleep(50);
        PlayerAuthInputPacket next = authInput();
        next.setTick(4);
        this.client.session.get().sendPacket(next);
        assertEquals(List.of(6, 7), attacks(this.toServerUntil(PlayerAuthInputPacket.class)));
        this.assertNothingFailed();
    }

    // The player holds 64 stone in slot 2 and has a bow in slot 5. The client switches to slot 5 and attacks the pig with the bow before its MobEquipment of slot 5, as when both come between two ticks.
    // With mitigations off, Boar flags nothing, and with mitigations on the attack reaches the server. The attack's slot serves only to compare its item: the server does not select it
    // (ItemUseOnActorInventoryTransaction::handle), so only the MobEquipment moves Boar's slot.
    @Test
    void comparesTheItemOfAnAttackSentBeforeTheMobEquipmentOfItsSlot() throws Exception {
        Session session = this.spawn();
        this.addPig(session, 1.5F);
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.holdStones(session, player, 2);
        this.giveBow(session, player, 5);
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(this.attack(1, 5, BOW));
            this.client.session.get().sendPacket(hold(5));
            this.toServerUntil(MobEquipmentPacket.class);
            return null;
        }).stream().filter(violation -> violation.startsWith("Inventory ")).toList();
        assertEquals(List.of(), violations);
        assertEquals(5, onLoop(session, () -> player.compensatedInventory.heldItemSlot));
        this.client.session.get().sendPacket(authInput());
        this.toServerUntil(PlayerAuthInputPacket.class);

        onLoop(session, () -> {
            player.setDisableMitigations(false);
            return null;
        });
        this.client.session.get().sendPacket(hold(2));
        this.toServerUntil(MobEquipmentPacket.class);
        this.client.session.get().sendPacket(this.attack(2, 5, BOW));
        Thread.sleep(50);
        PlayerAuthInputPacket next = authInput();
        next.setTick(2);
        this.client.session.get().sendPacket(next);
        assertEquals(List.of(2), attacks(this.toServerUntil(PlayerAuthInputPacket.class)));
        assertEquals(2, onLoop(session, () -> player.compensatedInventory.heldItemSlot));
        this.assertNothingFailed();
    }

    // The player holds 64 stone in slot 2. The client swaps a bow from a chest that Boar does not know into slot 2, a request Boar skips, and the server accepts it and names only slot 2, with a count of 1 and stack network ID 41,
    // which the client answers. With mitigations off, the client's attack from slot 2 with the bow is not flagged, and with mitigations on it reaches the server.
    @Test
    void passesAnAttackWithTheItemThatASkippedRequestPutInItsSlot() throws Exception {
        Session session = this.spawn();
        this.addPig(session, 1.5F);
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.holdStones(session, player, 2);
        ItemStackRequestSlotData chest = new ItemStackRequestSlotData(ContainerSlotType.LEVEL_ENTITY, 0, 40, new FullContainerName(ContainerSlotType.LEVEL_ENTITY, null));
        ItemStackRequestPacket swap = new ItemStackRequestPacket();
        swap.getRequests().add(new ItemStackRequest(-3, new ItemStackRequestAction[]{new SwapAction(chest, slotData(2, 0))}, new String[0]));
        this.client.session.get().sendPacket(swap);
        this.toServerUntil(ItemStackRequestPacket.class);
        ItemStackResponsePacket response = new ItemStackResponsePacket();
        response.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.OK, -3, List.of(new ItemStackResponseContainer(ContainerSlotType.HOTBAR_AND_INVENTORY,
                List.of(new ItemStackResponseSlot(2, 2, 1, 41, "", 0, "")), new FullContainerName(ContainerSlotType.HOTBAR_AND_INVENTORY, null)))));
        this.server.send(response);
        this.server.send(new Flush());
        this.answerLatencyAfter(ItemStackResponsePacket.class);
        this.answerUntil(session, () -> player.compensatedInventory.inventoryContainer.getBacking(2).getData().getNetId() == 41 && !player.compensatedInventory.hasUnansweredWrites());

        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(this.attack(1, 2, BOW));
            this.client.session.get().sendPacket(hold(2));
            this.toServerUntil(MobEquipmentPacket.class);
            return null;
        }).stream().filter(violation -> violation.startsWith("Inventory ")).toList();
        assertEquals(List.of(), violations);
        this.client.session.get().sendPacket(authInput());
        this.toServerUntil(PlayerAuthInputPacket.class);

        onLoop(session, () -> {
            player.setDisableMitigations(false);
            return null;
        });
        this.client.session.get().sendPacket(this.attack(2, 2, BOW));
        Thread.sleep(50);
        PlayerAuthInputPacket next = authInput();
        next.setTick(2);
        this.client.session.get().sendPacket(next);
        assertEquals(List.of(2), attacks(this.toServerUntil(PlayerAuthInputPacket.class)));
        this.assertNothingFailed();
    }

    // The player holds 64 stone in slot 2. With mitigations off, the client attacks from slot 2 with a bow, with an action that says slot 2 went from 64 stone to 63, and then says in a MobEquipment that it holds the bow there;
    // then it attacks with the bow with an action that says the stone in slot 2 became the bow, and says it holds the bow again. The second MobEquipment with the bow is not flagged: an action marks its slot only when the item's type changes,
    // and only after the transaction's own check.
    @Test
    void flagsAnAttackWhoseActionsNameItsOwnSlot() throws Exception {
        Session session = this.spawn();
        this.addPig(session, 1.5F);
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.holdStones(session, player, 2);
        this.answerUntil(session, () -> !player.compensatedInventory.hasUnansweredWrites());
        InventoryTransactionPacket sameType = this.attack(1, 2, BOW);
        sameType.getActions().add(new InventoryActionData(InventorySource.fromContainerWindowId(ContainerId.INVENTORY), 2, this.stones(64, 1), this.stones(63, 1)));
        InventoryTransactionPacket otherType = this.attack(2, 2, BOW);
        otherType.getActions().add(new InventoryActionData(InventorySource.fromContainerWindowId(ContainerId.INVENTORY), 2, this.stones(64, 1), BOW));
        MobEquipmentPacket holdBow = hold(2);
        holdBow.setItem(BOW);
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
        List<String> violations = this.violationsWhile(player, () -> {
            for (BedrockPacket packet : List.of(sameType, holdBow, otherType, holdBow)) {
                this.client.session.get().sendPacket(packet);
            }
            this.client.session.get().sendPacket(hold(2));
            for (int equipment = 0; equipment < 3; equipment++) {
                this.toServerUntil(MobEquipmentPacket.class);
            }
            return null;
        }).stream().filter(violation -> violation.startsWith("Inventory ")).toList();
        assertEquals(3, violations.size(), violations.toString());
        assertTrue(violations.get(0).startsWith("Inventory invalid attack") && violations.get(1).startsWith("Inventory invalid equipment") && violations.get(2).startsWith("Inventory invalid attack"), violations.toString());
        this.assertNothingFailed();
    }

    // The player has 64 stone in slot 0 and drives a boat whose link the server removed. The client's input still drives the boat and carries a request that moves 10 stone to slot 1.
    // Boar cancels the input after its tick, and drops the request's predictions with it.
    @Test
    void dropsThePredictionsOfTheRequestOfAnInputCancelledAfterTheTick() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, this.stones(64, 1));
        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        this.sendChunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(session, () -> player.compensatedWorld.getChunk(chunkX, chunkZ) != null);
        this.driveABoat(session, player);
        onLoop(session, () -> {
            player.tick = 100;
            player.sinceLoadingScreen = 10;
            return null;
        });
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.REMOVE));
        this.server.send(new Flush());
        this.client.await(SetEntityLinkPacket.class);

        PlayerAuthInputPacket driving = authInput();
        driving.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
        driving.setPredictedVehicle(BOAT_UNIQUE_ID);
        driving.setPosition(this.startGame.getPlayerPosition().add(5, 0, 0));
        driving.setItemStackRequest(new ItemStackRequest(-9, new ItemStackRequestAction[]{new PlaceAction(10, slotData(0, 1), slotData(1, 0))}, new String[0]));
        driving.getInputData().add(PlayerAuthInputData.PERFORM_ITEM_STACK_REQUEST);
        this.client.session.get().sendPacket(driving);
        this.client.session.get().sendPacket(MARKER);
        List<BedrockPacket> toServer = this.toServerUntil(MobEquipmentPacket.class);
        assertTrue(toServer.stream().noneMatch(PlayerAuthInputPacket.class::isInstance), toServer.toString());
        assertEquals(List.of(false, false, 64), onLoop(session, () -> List.of(player.compensatedInventory.pendingRequests.containsKey(-9), player.compensatedInventory.inventoryContainer.hasPrediction(1),
                player.compensatedInventory.inventoryContainer.get(0).count())));
        this.assertNothingFailed();
    }

    // The player has 64 stone in slot 0. An input that carries a request that moves 10 stone to slot 1 moves without a raw move vector, so its tick throws after Boar has handled the request.
    // Boar drops the input and the request's predictions with it.
    @Test
    void dropsThePredictionsOfTheRequestOfAnInputDroppedForALaterThrow() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, this.stones(64, 1));
        PlayerAuthInputPacket input = authInput();
        input.setPosition(this.startGame.getPlayerPosition());
        input.setMotion(Vector2f.from(1, 0));
        input.setRawMoveVector(null);
        input.setItemStackRequest(new ItemStackRequest(-9, new ItemStackRequestAction[]{new PlaceAction(10, slotData(0, 1), slotData(1, 0))}, new String[0]));
        input.getInputData().add(PlayerAuthInputData.PERFORM_ITEM_STACK_REQUEST);

        assertTrue(fromClient(session, player, input).cancelled());
        assertInstanceOf(NullPointerException.class, this.expectFault("step tick on PlayerAuthInputPacket from the client").cause());
        assertEquals(List.of(false, false), onLoop(session, () -> List.of(player.compensatedInventory.pendingRequests.containsKey(-9), player.compensatedInventory.inventoryContainer.hasPrediction(1))));
        this.assertNothingFailed();
    }

    // The player has 64 stone in slot 0, and its request -3 moves 10 stone to slot 1, which Boar predicts. A check throws at an input that carries a request with the same ID, before the input's tick.
    // Boar drops the input, and keeps the predictions of request -3, since it did not handle the input's request.
    @Test
    void keepsThePredictionsOfAnotherRequestForAnInputCancelledBeforeItsTick() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, this.stones(64, 1));
        ItemStackRequestPacket request = new ItemStackRequestPacket();
        request.getRequests().add(new ItemStackRequest(-3, new ItemStackRequestAction[]{new PlaceAction(10, slotData(0, 1), slotData(1, 0))}, new String[0]));
        this.client.session.get().sendPacket(request);
        this.toServerUntil(ItemStackRequestPacket.class);
        assertTrue(onLoop(session, () -> player.compensatedInventory.pendingRequests.containsKey(-3)));

        RuntimeException thrown = new IllegalStateException("thrown by the test");
        probeAt(session, player, true, packet -> packet instanceof PlayerAuthInputPacket input && input.getTick() == 3, () -> {
        }, thrown);
        PlayerAuthInputPacket input = authInput();
        input.setTick(3);
        input.setItemStackRequest(new ItemStackRequest(-3, new ItemStackRequestAction[]{new PlaceAction(1, slotData(0, 1), slotData(2, 0))}, new String[0]));
        input.getInputData().add(PlayerAuthInputData.PERFORM_ITEM_STACK_REQUEST);
        assertTrue(fromClient(session, player, input).cancelled());
        assertSame(thrown, this.expectFault("step checks on PlayerAuthInputPacket from the client").cause());
        assertEquals(List.of(true, 10), onLoop(session, () -> List.of(player.compensatedInventory.pendingRequests.containsKey(-3), player.compensatedInventory.inventoryContainer.get(1).count())));
        this.assertNothingFailed();
    }

    // An input carries an item use transaction with no block position, so its check throws. With mitigations on, Boar reports it, removes the transaction, sends the client the slot again and lets the input go on.
    // With mitigations off, the input keeps the transaction.
    @Test
    void removesAnItemUseTransactionWhoseCheckThrowsFromTheInput() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        PlayerAuthInputPacket input = this.throwingInput(1);
        BoarPacketContext context = fromClient(session, player, input);
        assertFalse(context.cancelled());
        assertNull(input.getItemUseTransaction());
        assertFalse(input.getInputData().contains(PlayerAuthInputData.PERFORM_ITEM_INTERACTION));
        Fault fault = this.expectFault("item use transaction in PlayerAuthInputPacket");
        assertInstanceOf(NullPointerException.class, fault.cause());
        assertTrue(fault.detail().endsWith(", removed from the input"), fault.detail());
        assertEquals(0, this.client.await(InventorySlotPacket.class).getSlot());

        mitigationsOff(session, player);
        PlayerAuthInputPacket kept = this.throwingInput(2);
        assertFalse(fromClient(session, player, kept).cancelled());
        assertNotNull(kept.getItemUseTransaction());
        assertTrue(kept.getInputData().contains(PlayerAuthInputData.PERFORM_ITEM_INTERACTION));
        assertFalse(this.expectFault("item use transaction in PlayerAuthInputPacket").detail().contains("removed"));
        this.assertNothingFailed();
    }

    // The player holds 64 stone in slot 2. With mitigations off, a transaction that breaks a block from slot 2, with an action that has no source and one that says the stone became a bow, has no block position,
    // so its check throws. The fault names the check's exception, and the client's MobEquipment of slot 2 with the bow is then not flagged: the action marks its slot also when the check throws.
    @Test
    void marksTheSlotOfATransactionWhoseCheckThrows() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 2);
        this.answerUntil(session, () -> !player.compensatedInventory.hasUnansweredWrites());
        mitigationsOff(session, player);
        InventoryTransactionPacket broken = new InventoryTransactionPacket();
        broken.setTransactionType(InventoryTransactionType.ITEM_USE);
        broken.setActionType(2);
        broken.setHotbarSlot(2);
        broken.setItemInHand(this.stones());
        broken.getActions().add(new InventoryActionData(null, 2, this.stones(), this.stones()));
        broken.getActions().add(new InventoryActionData(InventorySource.fromContainerWindowId(ContainerId.INVENTORY), 2, this.stones(), BOW));
        assertFalse(fromClient(session, player, broken).cancelled());
        Throwable cause = this.expectFault("step inventory on InventoryTransactionPacket from the client").cause();
        assertInstanceOf(NullPointerException.class, cause);
        assertEquals(ItemTransactionValidator.class.getName(), cause.getStackTrace()[0].getClassName(), Arrays.toString(cause.getStackTrace()));

        MobEquipmentPacket holdBow = hold(2);
        holdBow.setItem(BOW);
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(holdBow);
            this.toServerUntil(MobEquipmentPacket.class);
            return null;
        }).stream().filter(violation -> violation.startsWith("Inventory ")).toList();
        assertEquals(List.of(), violations);
        this.assertNothingFailed();
    }

    // The player holds 64 stone in slot 2. With mitigations on, the server puts a bow in slot 2 and a check throws at that InventorySlot, so Boar drops it and its acknowledgment.
    // With mitigations off, the client's MobEquipment of slot 2 with a shield is then flagged: the dropped write no longer counts as unanswered.
    @Test
    void countsDownTheWriteOfADroppedInventorySlot() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 2);
        this.answerUntil(session, () -> !player.compensatedInventory.hasUnansweredWrites());
        RuntimeException thrown = new IllegalStateException("thrown by the test");
        probeAt(session, player, false, InventorySlotPacket.class::isInstance, () -> {
        }, thrown);
        InventorySlotPacket give = new InventorySlotPacket();
        give.setContainerId(ContainerId.INVENTORY);
        give.setSlot(2);
        give.setItem(BOW);
        give.setStorageItem(ItemData.AIR);
        this.server.send(give);
        this.server.send(new Flush());
        assertSame(thrown, this.expectFault("step checks on InventorySlotPacket to the client").cause());
        this.answerUntil(session, () -> !player.compensatedInventory.hasUnansweredWrites());

        mitigationsOff(session, player);
        MobEquipmentPacket holdShield = hold(2);
        holdShield.setItem(ItemData.builder().definition(new SimpleItemDefinition("minecraft:shield", 387, false)).count(1).build());
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(holdShield);
            this.toServerUntil(MobEquipmentPacket.class);
            return null;
        }).stream().filter(violation -> violation.startsWith("Inventory ")).toList();
        assertEquals(1, violations.size(), violations.toString());
        this.assertNothingFailed();
    }

    // An input at the StartGame position with this tick that carries a break from slot 0 with an empty hand and no block position.
    private PlayerAuthInputPacket throwingInput(long tick) {
        ItemUseTransaction use = new ItemUseTransaction();
        use.setActionType(2);
        use.setTriggerType(ItemUseTransaction.TriggerType.PLAYER_INPUT);
        use.setBlockFace(1);
        use.setHotbarSlot(0);
        use.setItemInHand(ItemData.AIR);
        use.setPlayerPosition(this.startGame.getPlayerPosition());
        use.setClickPosition(Vector3f.ZERO);
        PlayerAuthInputPacket input = authInput();
        input.setPosition(this.startGame.getPlayerPosition());
        input.setTick(tick);
        input.setItemUseTransaction(use);
        input.getInputData().add(PlayerAuthInputData.PERFORM_ITEM_INTERACTION);
        return input;
    }

    // Has the server put a bow in this inventory slot, and waits until Boar has the client's answer to each inventory packet.
    private void giveBow(Session session, BoarPlayer player, int slot) throws Exception {
        InventorySlotPacket give = new InventorySlotPacket();
        give.setContainerId(ContainerId.INVENTORY);
        give.setSlot(slot);
        give.setItem(BOW);
        give.setStorageItem(ItemData.AIR);
        this.server.send(give);
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        this.answerUntil(session, () -> !player.compensatedInventory.inventoryContainer.get(slot).isEmpty() && !player.compensatedInventory.hasUnansweredWrites());
    }

    // The hook runs before Boar's work, so the inventory step does not run for the attack and the checks step does.
    @Test
    void sendsTheServerAHeldAttackThatAHookBeforeReachCancelled() throws Exception {
        Session session = this.spawn();
        this.addPig(session, 1.5F);
        BoarPacketHook canceller = new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void before(BoarPacketContext context, boolean fromClient) {
                if (fromClient && context.packet() instanceof InventoryTransactionPacket) {
                    context.cancel("cancelled by the test");
                }
            }
        };
        this.insert(canceller);
        this.client.session.get().sendPacket(this.attack());
        this.client.session.get().sendPacket(authInput());
        List<BedrockPacket> toServer = this.toServerUntil(PlayerAuthInputPacket.class);
        assertTrue(toServer.stream().anyMatch(packet -> packet instanceof InventoryTransactionPacket transaction && transaction.getTransactionType() == InventoryTransactionType.ITEM_USE_ON_ENTITY), toServer.toString());
        this.assertNothingFailed();
    }

    // The hook runs after Boar's work and reads whether the attack is cancelled.
    @Test
    void runsAHookAfterTheWholeRouteSoItFindsTheAttackReachHeld() throws Exception {
        Session session = this.spawn();
        this.addPig(session, 1.5F);
        List<Boolean> cancelledBefore = new CopyOnWriteArrayList<>();
        this.insert(new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void after(BoarPacketContext context, boolean fromClient) {
                if (fromClient && context.packet() instanceof InventoryTransactionPacket) {
                    cancelledBefore.add(context.cancelled());
                }
            }
        });
        this.client.session.get().sendPacket(this.attack());
        this.client.session.get().sendPacket(authInput());
        List<BedrockPacket> toServer = this.toServerUntil(PlayerAuthInputPacket.class);
        assertEquals(List.of(true), cancelledBefore);
        assertTrue(toServer.stream().anyMatch(packet -> packet instanceof InventoryTransactionPacket transaction && transaction.getTransactionType() == InventoryTransactionType.ITEM_USE_ON_ENTITY), toServer.toString());
        this.assertNothingFailed();
    }

    // A packet given to the wrong side of the pipeline, or with no sender, is refused before any step runs.
    @Test
    void refusesAPacketFromTheWrongSender() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        onLoop(session, () -> {
            assertThrows(IllegalArgumentException.class, () -> BoarPipeline.fromClient(new BoarPacketContext(player, new TextPacket(), BoarPacketContext.Sender.SERVER)));
            assertThrows(IllegalArgumentException.class, () -> BoarPipeline.fromClient(new BoarPacketContext(player, new TextPacket(), BoarPacketContext.Sender.BOAR)));
            assertThrows(IllegalArgumentException.class, () -> BoarPipeline.fromServer(new BoarPacketContext(player, new TextPacket(), BoarPacketContext.Sender.CLIENT)));
            assertThrows(NullPointerException.class, () -> new BoarPacketContext(player, new TextPacket(), null));
            return null;
        });
        this.assertNothingFailed();
    }

    // Boar sends metadata with each of two corrections in a row.
    @Test
    void keepsTheTickOfItsOwnMetadataAndAppliesOnlyTheServers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        onLoop(session, () -> {
            player.getConnection().sendPacket(onFire());
            player.getConnection().sendPacket(onFire());
            return null;
        });
        assertEquals(List.of(42L, 42L), this.ticksUntilLatency(SetEntityDataPacket.class, SetEntityDataPacket::getTick));
        this.client.session.get().sendPacket(authInput());
        this.toServerUntil(PlayerAuthInputPacket.class);
        assertFalse(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.ON_FIRE)));
        assertEquals(Map.of(), onLoop(session, () -> player.lastServerFlags));

        this.server.send(onFire());
        this.server.send(new Flush());
        assertEquals(0, this.answerLatencyAfter(SetEntityDataPacket.class).getTick());
        awaitOnLoop(session, () -> player.actorDataFlag.has(EntityFlag.ON_FIRE));
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.ON_FIRE)));
        this.assertNothingFailed();
    }

    // Boar sends the movement speed with each of two corrections in a row. Its own attribute stays the server's.
    @Test
    void keepsTheTickOfItsOwnAttributesAndDoesNotApplyThem() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        onLoop(session, () -> {
            player.getConnection().sendPacket(speed(0.15F));
            player.getConnection().sendPacket(speed(0.2F));
            return null;
        });
        assertEquals(List.of(42L, 42L), this.ticksUntilLatency(UpdateAttributesPacket.class, UpdateAttributesPacket::getTick));
        this.answerTheBatchesSoFar();
        assertEquals(0.1F, onLoop(session, () -> player.attributes.attributes.get("minecraft:movement").getValue()));

        this.server.send(speed(0.3F));
        this.server.send(new Flush());
        assertEquals(Integer.MIN_VALUE, this.answerLatencyAfter(UpdateAttributesPacket.class).getTick());
        awaitOnLoop(session, () -> player.attributes.attributes.get("minecraft:movement").getValue() == 0.3F);
        assertEquals(0.3F, onLoop(session, () -> player.attributes.attributes.get("minecraft:movement").getValue()));
        this.assertNothingFailed();
    }

    // The player drives a boat. The server gives the player a movement speed of 0.3 and a hunger of 5, and the client answers during the ride. Then the server ends the ride, and the client answers.
    @Test
    void appliesThePlayersAttributesDuringARide() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.driveABoat(session, player);
        VehicleData ride = onLoop(session, () -> player.getVehicleData());
        String before = onLoop(session, () -> ride.type + " " + ride.driver + " " + ride.vehicleRuntimeId + " " + ride.mountedEntity + " " + player.judged().position());
        UpdateAttributesPacket attributes = speed(0.3F);
        attributes.getAttributes().add(new AttributeData("minecraft:player.hunger", 0, 20, 5, 0, 20, 20, List.of()));
        this.server.send(attributes);
        this.server.send(new Flush());
        this.answerLatencyAfter(UpdateAttributesPacket.class);
        this.answerTheBatchesSoFar();
        assertEquals(List.of(0.3F, 5.0F), onLoop(session, () -> List.of(player.attributes.attributes.get("minecraft:movement").getValue(), player.hunger)));
        assertSame(ride, onLoop(session, () -> player.getVehicleData()));
        assertEquals(before, onLoop(session, () -> ride.type + " " + ride.driver + " " + ride.vehicleRuntimeId + " " + ride.mountedEntity + " " + player.judged().position()));

        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.REMOVE));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(session, () -> player.getVehicleData() == null);
        assertEquals(0.3F, onLoop(session, player::getSpeed));
        this.assertNothingFailed();
    }

    // Boar takes a latency packet whose fromServer is false for its own, also when the server sends it, and keeps the client's answer from the server.
    @Test
    void passesTheServerOnlyTheAnswersToTheLatencyPacketsItMarkedFromTheServer() throws Exception {
        this.spawn();
        NetworkStackLatencyPacket marked = new NetworkStackLatencyPacket();
        marked.setTimestamp(424242);
        marked.setFromServer(true);
        NetworkStackLatencyPacket unmarked = new NetworkStackLatencyPacket();
        unmarked.setTimestamp(434343);
        unmarked.setFromServer(false);
        this.server.send(marked);
        this.server.send(unmarked);
        this.server.send(new Flush());
        // The client gets the unmarked one marked.
        List<NetworkStackLatencyPacket> latency = new ArrayList<>();
        while (latency.stream().noneMatch(packet -> packet.getTimestamp() == 434343)) {
            BedrockPacket packet = this.client.received.poll(10, TimeUnit.SECONDS);
            assertNotNull(packet, latency.toString());
            if (packet instanceof NetworkStackLatencyPacket latencyPacket && latencyPacket.isFromServer()) {
                latency.add(latencyPacket);
            }
        }
        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        this.client.session.get().sendPacket(authInput());

        List<Long> answered = this.toServerUntil(PlayerAuthInputPacket.class).stream().filter(NetworkStackLatencyPacket.class::isInstance).map(packet -> ((NetworkStackLatencyPacket) packet).getTimestamp()).toList();
        assertEquals(List.of(424242L * 1_000_000), answered);
        this.assertNothingFailed();
    }

    @Test
    void checksTheClientsPositionAndSendsTheServerBoarsPosition() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Seen seen = onLoop(session, () -> {
            Seen check = new Seen(player);
            player.getCheckHolder().put(Seen.class, check);
            return check;
        });
        PlayerAuthInputPacket input = authInput();
        Vector3f claimed = this.startGame.getPlayerPosition().add(5, 0, 0);
        input.setPosition(claimed);
        this.client.session.get().sendPacket(input);

        BedrockPacket sent;
        while (!((sent = this.server.await()) instanceof PlayerAuthInputPacket)) {
            // The client's other packets.
        }
        assertEquals(List.of(claimed), seen.positions);
        assertEquals(onLoop(session, () -> player.stateVector.position.add(0, player.getPlayerYOffset(), 0).toVector3f()), ((PlayerAuthInputPacket) sent).getPosition());
        assertNotEquals(claimed, ((PlayerAuthInputPacket) sent).getPosition());
        this.assertNothingFailed();
    }

    @Test
    void appliesAServerBatchOnlyOnceTheClientAnswersIt() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.readItemsOnTheClient();
        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        Vector3i floor = Vector3i.from(chunkX << 4, 0, chunkZ << 4);
        this.sendChunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(session, () -> !player.compensatedWorld.getBlockState(floor, 0).isAir());

        SetPlayerGameTypePacket survival = new SetPlayerGameTypePacket();
        survival.setGamemode(GameType.SURVIVAL.ordinal());
        this.server.send(survival);
        MobEffectPacket jumpBoost = new MobEffectPacket();
        jumpBoost.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        jumpBoost.setEvent(MobEffectPacket.Event.ADD);
        jumpBoost.setEffectId(8);
        jumpBoost.setAmplifier(1);
        jumpBoost.setDuration(200);
        this.server.send(jumpBoost);
        SetEntityMotionPacket motion = new SetEntityMotionPacket();
        motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        motion.setMotion(Vector3f.from(0, 0.42, 0));
        this.server.send(motion);
        this.server.send(onFire());
        UpdateBlockPacket block = new UpdateBlockPacket();
        block.setBlockPosition(floor.add(0, 1, 0));
        block.setDefinition(Definitions.ANY_BLOCK.getDefinition(this.stoneRuntimeId));
        block.setDataLayer(0);
        this.server.send(block);
        this.server.send(this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID, "minecraft:pig"));
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(AddEntityPacket.class);

        assertEquals("CREATIVE false false false true false", onLoop(session, () -> model(player, floor)));
        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID) != null);
        assertEquals("SURVIVAL true true true false true", onLoop(session, () -> model(player, floor)));
        this.assertNothingFailed();
    }

    // Bad Packet A, the slot test of MobEquipment, Reach on a legacy attack and Boar's latency step cancel with mitigations off too. Nobody is kicked.
    @Test
    void keepsSomeCancelsButKicksNobodyWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        mitigationsOff(session, player);
        this.server.send(new SetTimePacket());
        this.server.send(new Flush());
        PlayerAuthInputPacket notANumber = authInput();
        notANumber.setPosition(Vector3f.from(Float.NaN, 64, 0));
        InteractPacket damage = new InteractPacket();
        damage.setAction(InteractPacket.Action.DAMAGE);
        damage.setRuntimeEntityId(PIG_RUNTIME_ID);
        PlayerAuthInputPacket next = authInput();
        next.setTick(2);
        List<BedrockPacket> toServer = new ArrayList<>();
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(notANumber);
            this.client.session.get().sendPacket(damage);
            this.client.session.get().sendPacket(hold(9));
            this.answerLatencyAfter(SetTimePacket.class);
            this.client.session.get().sendPacket(next);
            toServer.addAll(this.toServerBeforeInput(2));
            return null;
        });
        assertTrue(toServer.stream().noneMatch(packet -> packet instanceof PlayerAuthInputPacket || packet instanceof InteractPacket || packet instanceof MobEquipmentPacket || packet instanceof NetworkStackLatencyPacket), toServer.toString());
        assertEquals(List.of("BadPacketA pos=(NaN, 64.0, 0.0), rot=(0.0, 0.0, 0.0), delta=(0.0, 0.0, 0.0)"), violations);
        this.assertNothingFailed();
    }

    @Test
    void flagsButPassesAnInputWithANegativeTickWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        mitigationsOff(session, player);
        PlayerAuthInputPacket input = authInput();
        input.setTick(-5);
        InputRun[] run = new InputRun[1];
        List<String> violations = this.violationsWhile(player, () -> run[0] = this.run(session, player, input));
        assertEquals(new InputRun(true, false, false, false, true, true, true), run[0]);
        assertEquals(List.of("BadPacketA impossible tick=-5"), violations);
        // Not kicked: the next input reaches the server.
        this.client.session.get().sendPacket(authInput());
        this.toServerBeforeInput(1);
        this.assertNothingFailed();
    }

    @Test
    void flagsButRunsAnInputTimerRefusesWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        passTimersLimit(session, player);
        mitigationsOff(session, player);
        PlayerAuthInputPacket refused = authInput();
        refused.setTick(4);
        InputRun[] run = new InputRun[1];
        List<String> violations = this.violationsWhile(player, () -> run[0] = this.run(session, player, refused));
        assertEquals(new InputRun(true, true, true, true, true, true, true), run[0]);
        assertTimerRefusedOneInput(violations);
        this.assertNothingFailed();
    }

    // The pig is past Reach's limit. Reach holds each attack until the next input in both modes.
    @Test
    void sendsTheServerAnAttackReachRefusesOnlyWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.addPig(session, 8);
        this.client.session.get().sendPacket(this.attack());
        this.client.session.get().sendPacket(authInput());
        assertTrue(this.toServerBeforeInput(1).stream().noneMatch(InventoryTransactionPacket.class::isInstance));

        mitigationsOff(session, player);
        this.client.session.get().sendPacket(this.attack());
        this.client.session.get().sendPacket(hold(0));
        assertTrue(this.toServerUntil(MobEquipmentPacket.class).stream().noneMatch(InventoryTransactionPacket.class::isInstance));
        PlayerAuthInputPacket next = authInput();
        next.setTick(2);
        this.client.session.get().sendPacket(next);
        List<BedrockPacket> toServer = this.toServerBeforeInput(2);
        assertEquals(1, toServer.size(), toServer.toString());
        assertEquals(InventoryTransactionType.ITEM_USE_ON_ENTITY, ((InventoryTransactionPacket) toServer.getFirst()).getTransactionType());
        this.assertNothingFailed();
    }

    // A click far out of reach, and a request that moves a whole stack out of an empty slot, first with mitigations on and then off.
    @Test
    void cancelsAndUndoesAnInvalidClickWithMitigationsOnAndPassesAndFlagsItAndAnInvalidRequestWithThemOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.readItemsOnTheClient();
        this.openInventory(session, player);
        Vector3f eyes = this.startGame.getPlayerPosition();
        ItemStackRequestPacket request = new ItemStackRequestPacket();
        request.getRequests().add(new ItemStackRequest(-5, new ItemStackRequestAction[]{new PlaceAction(64, slotData(5, 77), slotData(1, 0))}, new String[0]));

        List<BedrockPacket> toServer = new ArrayList<>();
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(this.place(eyes.toInt().add(30, -2, 0), eyes, ItemData.AIR));
            this.client.session.get().sendPacket(request);
            this.client.session.get().sendPacket(authInput());
            toServer.addAll(this.toServerBeforeInput(1));
            return null;
        });
        assertTrue(toServer.stream().noneMatch(InventoryTransactionPacket.class::isInstance), toServer.toString());
        assertTrue(toServer.stream().anyMatch(packet -> packet instanceof ItemStackRequestPacket sent && sent.getRequests().size() == 1), toServer.toString());
        assertEquals(List.of(), violations);
        List<BedrockPacket> toClient = this.toClientUntilAFence();
        assertTrue(toClient.stream().anyMatch(UpdateBlockPacket.class::isInstance), toClient.toString());

        mitigationsOff(session, player);
        toServer.clear();
        violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(this.place(eyes.toInt().add(30, -2, 0), eyes, ItemData.AIR));
            this.client.session.get().sendPacket(request);
            PlayerAuthInputPacket next = authInput();
            next.setTick(2);
            this.client.session.get().sendPacket(next);
            toServer.addAll(this.toServerBeforeInput(2));
            return null;
        });
        assertTrue(toServer.stream().anyMatch(packet -> packet instanceof InventoryTransactionPacket transaction && transaction.getTransactionType() == InventoryTransactionType.ITEM_USE), toServer.toString());
        assertTrue(toServer.stream().anyMatch(packet -> packet instanceof ItemStackRequestPacket sent && sent.getRequests().size() == 1), toServer.toString());
        assertEquals(2, violations.size(), violations.toString());
        assertTrue(violations.get(0).startsWith("Inventory invalid transaction: ITEM_USE: invalid block position"), violations.toString());
        assertTrue(violations.get(1).startsWith("Inventory invalid item stack request: "), violations.toString());
        toClient = this.toClientUntilAFence();
        assertTrue(toClient.stream().noneMatch(packet -> packet instanceof UpdateBlockPacket || packet instanceof InventorySlotPacket), toClient.toString());
        this.assertNothingFailed();
    }

    // Slot 0 holds 64 stone, and Boar refuses a click or a drop that claims a bow from it. Boar sends again each slot the actions name, and for the click on a block also that block and the one next to it, with the blocks over and under both.
    // With mitigations off the transaction goes on and Boar sends nothing.
    @ParameterizedTest(name = "{0}, mitigations off {1}")
    @CsvSource({"block,false", "air,false", "bucket,false", "jab,false", "drop,false", "block,true"})
    void sendsTheBlocksAndTheItemAgainAfterARefusedTransaction(String use, boolean mitigationsOff) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 0);
        if (mitigationsOff) {
            mitigationsOff(session, player);
        }
        Vector3f eyes = this.startGame.getPlayerPosition();
        Vector3i clicked = eyes.toInt().add(1, -2, 0);
        InventoryActionData taken = new InventoryActionData(InventorySource.fromContainerWindowId(ContainerId.INVENTORY), 0, BOW, ItemData.AIR);
        InventoryTransactionPacket refused;
        if (use.equals("drop")) {
            InventoryActionData world = new InventoryActionData(InventorySource.fromWorldInteraction(InventorySource.Flag.DROP_ITEM), 0, ItemData.AIR, BOW);
            refused = new InventoryTransactionPacket();
            refused.setTransactionType(InventoryTransactionType.NORMAL);
            refused.getActions().addAll(this.codec().getProtocolVersion() >= Bedrock_v1001.CODEC.getProtocolVersion() ? List.of(taken, world) : List.of(world, taken));
        } else {
            refused = this.place(use.equals("block") ? clicked : Vector3i.ZERO, eyes, BOW);
            refused.setActionType(use.equals("block") ? 0 : use.equals("jab") ? 3 : 1);
            refused.getActions().add(taken);
            if (use.equals("bucket")) {
                refused.getActions().add(new InventoryActionData(InventorySource.fromContainerWindowId(ContainerId.INVENTORY), 1, ItemData.AIR, BOW));
            }
        }
        this.client.received.clear();
        this.client.session.get().sendPacket(refused);
        this.client.session.get().sendPacket(authInput());
        List<BedrockPacket> toServer = this.toServerBeforeInput(1);
        assertEquals(mitigationsOff, toServer.stream().anyMatch(InventoryTransactionPacket.class::isInstance), toServer.toString());

        List<BedrockPacket> toClient = this.toClientUntilAFence();
        List<String> blocks = toClient.stream().filter(UpdateBlockPacket.class::isInstance).map(UpdateBlockPacket.class::cast).map(block -> block.getBlockPosition().sub(clicked).getY() + " layer " + block.getDataLayer()).toList();
        assertEquals(use.equals("block") && !mitigationsOff ? List.of("1 layer 0", "1 layer 1", "2 layer 0", "2 layer 1", "0 layer 0", "0 layer 1", "-1 layer 0", "-1 layer 1") : List.of(), blocks);
        List<String> slots = toClient.stream().filter(InventorySlotPacket.class::isInstance).map(InventorySlotPacket.class::cast).map(slot -> slot.getSlot() + " has " + slot.getItem().getCount() + " " + slot.getItem().getDefinition().getIdentifier()).toList();
        assertEquals(mitigationsOff ? List.of() : use.equals("bucket") ? List.of("0 has 64 minecraft:stone", "1 has 0 minecraft:air") : List.of("0 has 64 minecraft:stone"), slots);
        this.assertNothingFailed();
    }

    // The hook runs before Boar's work and cancels each transaction. Boar would find this one invalid, but the inventory step does not run for a cancelled packet.
    @Test
    void dropsWithoutAFlagAnInvalidTransactionThatAHookCancelledWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        mitigationsOff(session, player);
        BoarPacketHook canceller = new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void before(BoarPacketContext context, boolean fromClient) {
                if (fromClient && context.packet() instanceof InventoryTransactionPacket) {
                    context.cancel("cancelled by the test");
                }
            }
        };
        this.insert(canceller);
        InventoryTransactionPacket noActions = new InventoryTransactionPacket();
        noActions.setTransactionType(InventoryTransactionType.NORMAL);
        List<BedrockPacket> toServer = new ArrayList<>();
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(noActions);
            this.client.session.get().sendPacket(authInput());
            toServer.addAll(this.toServerBeforeInput(1));
            return null;
        });
        assertTrue(toServer.stream().noneMatch(InventoryTransactionPacket.class::isInstance), toServer.toString());
        assertEquals(List.of(), violations);
        this.assertNothingFailed();
    }

    // The same input with mitigations on, then off: a move, a delta and a collision that Boar did not predict, a sprint and a glide the player cannot start, the end of a spin attack it never did, and a use of the stone it holds.
    @Test
    void sendsTheServerTheClientsPositionDeltaAndInputsOnlyWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.giveAndAcknowledge(session, player, 0, this.stones(64, 1));
        Vector3f claimed = this.startGame.getPlayerPosition().add(5, 0, 0);
        Vector3f delta = Vector3f.from(0.25F, 0, 0);
        Set<PlayerAuthInputData> flags = Set.of(PlayerAuthInputData.HORIZONTAL_COLLISION, PlayerAuthInputData.START_SPRINTING, PlayerAuthInputData.START_GLIDING,
                PlayerAuthInputData.STOP_SPIN_ATTACK, PlayerAuthInputData.START_USING_ITEM);

        PlayerAuthInputPacket on = this.sendAndForward(claimed, delta, flags, 1);
        assertEquals(onLoop(session, () -> player.stateVector.position.add(0, player.getPlayerYOffset(), 0).toVector3f()), on.getPosition());
        assertEquals(Vector3f.ZERO, on.getDelta());
        assertTrue(on.getInputData().stream().noneMatch(flags::contains), on.getInputData().toString());

        mitigationsOff(session, player);
        PlayerAuthInputPacket off = this.sendAndForward(claimed, delta, flags, 2);
        assertEquals(claimed, off.getPosition());
        assertEquals(delta, off.getDelta());
        assertTrue(off.getInputData().containsAll(flags), off.getInputData().toString());
        this.assertNothingFailed();
    }

    // An immobile (NO_AI) player: the glide it cannot start, the end of a spin attack it never did and the use of the stone it holds are taken out, as for a player who can move.
    // The sprint start stays: the client starts it from the keys it holds while immobile.
    @Test
    void takesTheRefusedFlagsOutOfTheInputOfAnImmobilePlayer() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.giveAndAcknowledge(session, player, 0, this.stones(64, 1));
        this.freeze(session, player);

        Set<PlayerAuthInputData> flags = Set.of(PlayerAuthInputData.START_SPRINTING, PlayerAuthInputData.START_GLIDING, PlayerAuthInputData.STOP_SPIN_ATTACK,
                PlayerAuthInputData.START_USING_ITEM);
        PlayerAuthInputPacket input = sprintingForward(1);
        input.setPosition(this.startGame.getPlayerPosition());
        input.getInputData().addAll(flags);
        PlayerAuthInputPacket sent = this.forward(input);
        Set<PlayerAuthInputData> kept = EnumSet.noneOf(PlayerAuthInputData.class);
        kept.addAll(sent.getInputData());
        kept.retainAll(flags);
        assertEquals(Set.of(PlayerAuthInputData.START_SPRINTING), kept);
        this.assertNothingFailed();
    }

    // An immobile survival player holds forward and starts a sprint with 6 food, and then with 20. The client starts no sprint with 6 food or less without MayFly
    // (SprintTriggerSystem::doSetRequestTick), so the server does not get the first start, and gets the second.
    @Test
    void refusesTheSprintStartOfAnImmobilePlayerWithSixFood() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.freeze(session, player);
        List<Boolean> starts = new ArrayList<>();
        for (int food : new int[]{6, 20}) {
            UpdateAttributesPacket attributes = new UpdateAttributesPacket();
            attributes.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
            attributes.getAttributes().add(new AttributeData("minecraft:player.hunger", 0, 20, food, 0, 20, 20, List.of()));
            this.server.send(attributes);
            this.server.send(new Flush());
            this.answerLatencyAfter(UpdateAttributesPacket.class);
            awaitOnLoop(session, () -> player.hunger == food);
            PlayerAuthInputPacket input = sprintingForward(starts.size() + 1);
            input.setPosition(this.startGame.getPlayerPosition());
            starts.add(this.forward(input).getInputData().contains(PlayerAuthInputData.START_SPRINTING));
        }
        assertEquals(List.of(false, true), starts);
        this.assertNothingFailed();
    }

    // A frozen player with full food starts a sprint with no forward key. The client starts a sprint only with at least 0.7071 forward (SprintTriggerSystem::doIntentTick),
    // so the server does not get the start and Boar keeps the sprint off.
    @Test
    void refusesTheSprintStartOfAnImmobilePlayerWithoutForward() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.freeze(session, player);
        PlayerAuthInputPacket start = standing(1);
        start.getInputData().add(PlayerAuthInputData.START_SPRINTING);
        assertFalse(this.forward(start).getInputData().contains(PlayerAuthInputData.START_SPRINTING));
        assertFalse(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.SPRINTING)));
        this.assertNothingFailed();
    }

    // A frozen player starts a sprint and then lets go of forward. The client stops that sprint (SprintTriggerSystem::doIntentTick), so Boar stops it and tells the server.
    @Test
    void stopsTheSprintOfAFrozenPlayerThatLetsGoOfForward() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.freeze(session, player);
        this.forward(sprintingForward(1));
        assertTrue(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.SPRINTING)));
        assertTrue(this.forward(standing(2)).getInputData().contains(PlayerAuthInputData.STOP_SPRINTING));
        assertFalse(onLoop(session, () -> player.actorDataFlag.has(EntityFlag.SPRINTING)));
        this.assertNothingFailed();
    }

    // The server sets the NO_AI flag, and the client answers.
    private void freeze(Session session, BoarPlayer player) throws Exception {
        SetEntityDataPacket immobile = new SetEntityDataPacket();
        immobile.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        immobile.getMetadata().setFlag(EntityFlag.NO_AI, true);
        this.server.send(immobile);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityDataPacket.class);
        awaitOnLoop(session, player::isImmobile);
    }

    // Sends an input with this position, delta and these flags, and returns it as the server gets it.
    private PlayerAuthInputPacket sendAndForward(Vector3f position, Vector3f delta, Set<PlayerAuthInputData> flags, long tick) throws Exception {
        PlayerAuthInputPacket input = authInput();
        input.setPosition(position);
        input.setDelta(delta);
        input.getInputData().addAll(flags);
        input.setTick(tick);
        return this.forward(input);
    }

    private PlayerAuthInputPacket sendAndForward(Vector3f position, long tick) throws Exception {
        PlayerAuthInputPacket input = authInput();
        input.setPosition(position);
        input.setTick(tick);
        return this.forward(input);
    }

    // Sends this input and returns it as the server gets it.
    private PlayerAuthInputPacket forward(PlayerAuthInputPacket input) throws Exception {
        this.client.session.get().sendPacket(input);
        while (true) {
            if (this.server.await() instanceof PlayerAuthInputPacket sent && sent.getTick() == input.getTick()) {
                return sent;
            }
        }
    }

    // Whether the player is in creative, has jump boost, a velocity from the server and the fire flag, whether the block above the floor is air, and whether Boar has the pig.
    private static String model(BoarPlayer player, Vector3i floor) {
        return player.actorGameType.gameType + " " + player.hasEffect(Effect.JUMP_BOOST) + " " + (player.certainVelocity != null) + " " + player.actorDataFlag.has(EntityFlag.ON_FIRE)
                + " " + player.compensatedWorld.getBlockState(floor.add(0, 1, 0), 0).isAir() + " " + (player.compensatedWorld.getEntity(PIG_RUNTIME_ID) != null);
    }

    @ParameterizedTest(name = "after a change of dimension: {0}")
    @ValueSource(booleans = {false, true})
    void holdsAChunkUntilTheClientAnswers(boolean afterAChangeOfDimension) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        LevelChunkPacket chunk = chunk(100, 100, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        if (afterAChangeOfDimension) {
            ChangeDimensionPacket nether = new ChangeDimensionPacket();
            nether.setDimension(1);
            nether.setPosition(this.startGame.getPlayerPosition());
            this.server.send(nether);
            chunk.setDimension(1);
        }
        this.server.send(chunk);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(LevelChunkPacket.class);

        assertNull(onLoop(session, () -> player.compensatedWorld.getChunk(100, 100)));
        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.compensatedWorld.getChunk(100, 100) != null);
        assertNotNull(onLoop(session, () -> player.compensatedWorld.getChunk(100, 100)));
        this.assertNothingFailed();
    }

    // The server puts stone on a chunk's floor and sends the whole chunk, with air there, in one batch, to a client that has the chunk already or not. The later packet counts.
    @ParameterizedTest(name = "the block first: {0}, a new chunk: {1}")
    @CsvSource({"false,false", "true,false", "false,true", "true,true"})
    void appliesAChunkAndABlockInItInSendOrder(boolean blockFirst, boolean newChunk) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.readItemsOnTheClient();
        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        if (!newChunk) {
            this.sendChunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        }
        Vector3i onTheFloor = Vector3i.from(chunkX << 4, 1, chunkZ << 4);
        UpdateBlockPacket block = new UpdateBlockPacket();
        block.setBlockPosition(onTheFloor);
        block.setDataLayer(0);
        block.setDefinition(Definitions.ANY_BLOCK.getDefinition(this.stoneRuntimeId));
        LevelChunkPacket chunk = chunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        this.server.send(blockFirst ? block : chunk);
        this.server.send(blockFirst ? chunk : block);
        this.answerTheBatchesSoFar();
        assertEquals(blockFirst, onLoop(session, () -> player.compensatedWorld.getBlockState(onTheFloor, 0).isAir()));
        this.assertNothingFailed();
    }

    // The server sends the player's chunk all air, and then again with a stone floor. Before the client answers that, it clicks the floor with another item than the slot holds.
    // Boar still has the air then, so it sends the blocks of the refused click only once the client has answered. If the client has to ask for the sections of the chunk, it sends none, since the section brings them.
    @ParameterizedTest(name = "the client asks for the sections: {0}")
    @ValueSource(booleans = {false, true})
    void sendsABlockAgainOnlyOnceTheClientHasTheChunkOnItsWay(boolean requested) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.holdStones(session, player, 0);
        Vector3f eyes = this.startGame.getPlayerPosition();
        int chunkX = eyes.getFloorX() >> 4, chunkZ = eyes.getFloorZ() >> 4;
        Vector3i floor = Vector3i.from(chunkX << 4, 0, chunkZ << 4);
        this.sendChunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.airRuntimeId));
        this.server.send(requested ? requestedChunk(chunkX, chunkZ, -1) : chunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.stoneRuntimeId)));
        this.server.send(new Flush());
        List<BedrockPacket> unanswered = new ArrayList<>(this.latencyAfter(LevelChunkPacket.class));

        this.client.session.get().sendPacket(this.place(floor, eyes, BOW));
        this.client.session.get().sendPacket(MARKER);
        this.toServerUntil(MobEquipmentPacket.class);
        unanswered.addAll(this.toClientUntilAFence());
        assertTrue(unanswered.stream().noneMatch(UpdateBlockPacket.class::isInstance), unanswered.toString());

        for (BedrockPacket packet : unanswered) {
            if (packet instanceof NetworkStackLatencyPacket latency && latency.isFromServer()) {
                this.answer(latency);
            }
        }
        this.client.session.get().sendPacket(MARKER);
        this.toServerUntil(MobEquipmentPacket.class);
        List<Integer> sent = this.toClientUntilAFence().stream().filter(UpdateBlockPacket.class::isInstance).map(UpdateBlockPacket.class::cast).filter(block -> block.getBlockPosition().equals(floor) && block.getDataLayer() == 0).map(block -> block.getDefinition().getRuntimeId()).toList();
        assertEquals(requested ? List.of() : List.of(this.stoneRuntimeId), sent);
        this.assertNothingFailed();
    }

    // A hook reads the player's game type before Boar's work on each input. The client answers the batch between two inputs.
    @Test
    void appliesTwoRecordsOfOneKindInSendOrderBetweenTwoInputs() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<GameType> atInput = new CopyOnWriteArrayList<>();
        BoarPacketHook reader = new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void before(BoarPacketContext context, boolean fromClient) {
                if (fromClient && context.packet() instanceof PlayerAuthInputPacket) {
                    atInput.add(context.player().actorGameType.gameType);
                }
            }
        };
        this.insert(reader);
        SetPlayerGameTypePacket creative = new SetPlayerGameTypePacket();
        creative.setGamemode(GameType.CREATIVE.ordinal());
        SetPlayerGameTypePacket adventure = new SetPlayerGameTypePacket();
        adventure.setGamemode(GameType.ADVENTURE.ordinal());
        this.server.send(creative);
        this.server.send(adventure);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(SetPlayerGameTypePacket.class);

        long inputs = inputsSeen();
        this.client.session.get().sendPacket(authInput());
        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        PlayerAuthInputPacket next = authInput();
        next.setTick(2);
        this.client.session.get().sendPacket(next);
        awaitOnLoop(session, () -> inputsSeen() == inputs + 2);
        assertEquals(2, atInput.size(), atInput.toString());
        assertFalse(atInput.getFirst() == GameType.CREATIVE || atInput.getFirst() == GameType.ADVENTURE, atInput.toString());
        assertEquals(GameType.ADVENTURE, atInput.get(1));
        this.assertNothingFailed();
    }

    // The boat's spawn carries its motion and its rider, whose acknowledgments find the boat only after its own.
    @Test
    void appliesTheMotionAndRiderThatComeWithAnEntitysSpawn() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setMotion(Vector3f.from(0.25F, 0, 0));
        boat.getEntityLinks().add(new EntityLinkData(BOAT_UNIQUE_ID, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.RIDER, false, false));
        this.server.send(boat);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID) != null);

        EntityCache acknowledged = onLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID));
        assertEquals(Vector3f.from(0.25F, 0, 0), onLoop(session, () -> acknowledged.getAcknowledgedMotion().toVector3f()));
        assertTrue(onLoop(session, () -> acknowledged.isControlledBy(player.uniqueEntityId)));
        this.assertNothingFailed();
    }

    // The link's acknowledgment of the boat's riders comes before the one that starts the player's ride.
    @ParameterizedTest(name = "link in the boat''s spawn: {0}")
    @ValueSource(booleans = {false, true})
    void ridesABoatItIsLinkedToAsItsDriverFromTheMount(boolean inTheSpawn) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        SetEntityLinkPacket ride = link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER);
        if (inTheSpawn) {
            boat.getEntityLinks().add(ride.getEntityLink());
        }
        this.server.send(boat);
        if (!inTheSpawn) {
            this.server.send(ride);
        }
        this.server.send(new Flush());
        Class<? extends BedrockPacket> last = inTheSpawn ? AddEntityPacket.class : SetEntityLinkPacket.class;
        this.answerLatencyAfter(last);
        awaitOnLoop(session, () -> player.getVehicleData() != null);

        assertEquals(VehicleType.BOAT, onLoop(session, () -> player.getVehicleData().type));
        assertTrue(onLoop(session, () -> player.getVehicleData().driver));
        // A driver that a later rider acknowledgment made would wait for the boat's own input format.
        assertFalse(onLoop(session, () -> player.getVehicleData().awaitingBoatFormatInput));
        this.assertNothingFailed();
    }

    // The server ends the ride with a teleport before the client answered the mount. The teleport's acknowledgment runs in the ride and the end of the ride drops it, as it is not the ride's dismount teleport.
    // The player stays where the mount seated it, its feet under the boat's seat (the seat offset is zero).
    @Test
    void dropsATeleportThatEndsARideTheClientHadNotAnsweredYet() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        this.server.send(boat);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = new ArrayList<>(this.latencyAfter(SetEntityLinkPacket.class));
        this.server.send(this.teleport(0));
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.REMOVE));
        this.server.send(new Flush());
        latency.addAll(this.latencyAfter(SetEntityLinkPacket.class));
        assertEquals(1, onLoop(session, () -> player.getTeleportUtil().getPendingTeleports()));

        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.getTeleportUtil().getPendingTeleports() == 0);
        assertNull(onLoop(session, () -> player.getVehicleData()));
        float boatOffset = onLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID).getYOffset());
        // The same float steps as the tracked boat's Y plus its offset.
        float seatY = (boat.getPosition().getY() - boatOffset) + boatOffset;
        Vector3f feet = Vector3f.from(boat.getPosition().getX(), seatY - onLoop(session, player::getPlayerYOffset), boat.getPosition().getZ());
        assertEquals(feet, onLoop(session, () -> player.stateVector.position.toVector3f()));
        assertFalse(onLoop(session, () -> player.getTeleportUtil().isTeleporting()));
        this.assertNothingFailed();
    }

    @Test
    void storesTheTickOfTheServersMovePlayerAsZero() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(this.teleport(55));
        this.server.send(new Flush());
        assertEquals(0, this.client.await(MovePlayerPacket.class).getTick());
        assertEquals(0, onLoop(session, () -> player.getTeleportUtil().getLastTeleportSince(Long.MIN_VALUE).getMovePlayerContext().tick()));
        this.assertNothingFailed();
    }

    // The server takes the link of the boat the player drives away. The server's side of the ride ends at once and Boar keeps the client's until the client answers, so an input in between runs the whole tick of the ride before the last step cancels it.
    @Test
    void cancelsAnInputOfARideTheServerEndedBeforeTheClientAnsweredOnlyWithMitigationsOn() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.driveABoat(session, player);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.REMOVE));
        this.server.send(new Flush());
        this.client.await(SetEntityLinkPacket.class);
        assertNull(onLoop(session, () -> player.serverVehicle()));

        assertEquals(new InputRun(false, true, true, true, true, true, true), this.run(session, player, authInput()));
        assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: vehicle"));
        assertNotNull(onLoop(session, () -> player.getVehicleData()));
        assertFalse(onLoop(session, () -> player.getTeleportUtil().hasPendingCorrection()));
        List<BedrockPacket> toClient = this.toClientUntilAFence();
        assertTrue(toClient.stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());

        mitigationsOff(session, player);
        PlayerAuthInputPacket next = authInput();
        next.setTick(2);
        assertEquals(new InputRun(true, true, true, true, true, true, true), this.run(session, player, next));
        this.assertNothingFailed();
    }

    @Test
    void dropsAHeldAttackWhenTimerRefusesTheNextInputOnlyWithMitigationsOn() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.addPig(session, 1.5F);
        this.client.session.get().sendPacket(this.attack(1));
        this.client.session.get().sendPacket(MARKER);
        assertEquals(List.of(), attacks(this.toServerUntil(MobEquipmentPacket.class)));
        passTimersLimit(session, player);
        List<BedrockPacket> toServer = new ArrayList<>();
        List<String> violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(authInput());
            this.client.session.get().sendPacket(MARKER);
            toServer.addAll(this.toServerUntil(MobEquipmentPacket.class));
            return null;
        });
        assertTrue(toServer.stream().noneMatch(packet -> packet instanceof InventoryTransactionPacket || packet instanceof PlayerAuthInputPacket), toServer.toString());
        assertTimerRefusedOneInput(violations);

        mitigationsOff(session, player);
        this.client.session.get().sendPacket(this.attack(2));
        passTimersLimit(session, player);
        PlayerAuthInputPacket next = authInput();
        next.setTick(2);
        toServer.clear();
        violations = this.violationsWhile(player, () -> {
            this.client.session.get().sendPacket(next);
            toServer.addAll(this.toServerBeforeInput(2));
            return null;
        });
        assertEquals(List.of(2), attacks(toServer));
        assertTimerRefusedOneInput(violations);
        this.assertNothingFailed();
    }

    // Reach holds two attacks at most.
    @Test
    void dropsTheOldestOfThreeHeldAttacksWithMitigationsOnAndSendsItAtOnceWithThemOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.addPig(session, 1.5F);
        for (int tag = 1; tag <= 3; tag++) {
            this.client.session.get().sendPacket(this.attack(tag));
        }
        this.client.session.get().sendPacket(MARKER);
        assertEquals(List.of(), attacks(this.toServerUntil(MobEquipmentPacket.class)));
        this.client.session.get().sendPacket(authInput());
        assertEquals(List.of(2, 3), attacks(this.toServerBeforeInput(1)));

        mitigationsOff(session, player);
        for (int tag = 4; tag <= 6; tag++) {
            this.client.session.get().sendPacket(this.attack(tag));
        }
        this.client.session.get().sendPacket(MARKER);
        assertEquals(List.of(4), attacks(this.toServerUntil(MobEquipmentPacket.class)));
        PlayerAuthInputPacket next = authInput();
        next.setTick(2);
        this.client.session.get().sendPacket(next);
        assertEquals(List.of(5, 6), attacks(this.toServerBeforeInput(2)));
        this.assertNothingFailed();
    }

    // With mitigations off, so that Bad Packet A cancels the input without a kick.
    @Test
    void keepsAHeldAttackOverAnInputBadPacketACancelled() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.addPig(session, 1.5F);
        mitigationsOff(session, player);
        this.client.session.get().sendPacket(this.attack(1));
        PlayerAuthInputPacket notANumber = authInput();
        notANumber.setPosition(Vector3f.from(Float.NaN, 64, 0));
        this.client.session.get().sendPacket(notANumber);
        this.client.session.get().sendPacket(MARKER);
        List<BedrockPacket> toServer = this.toServerUntil(MobEquipmentPacket.class);
        assertTrue(toServer.stream().noneMatch(packet -> packet instanceof InventoryTransactionPacket || packet instanceof PlayerAuthInputPacket), toServer.toString());
        PlayerAuthInputPacket next = authInput();
        next.setTick(2);
        this.client.session.get().sendPacket(next);
        assertEquals(List.of(1), attacks(this.toServerBeforeInput(2)));
        this.assertNothingFailed();
    }

    // The hook runs before Boar's work and cancels each of these packets, so their inventory and vehicle steps do not run.
    @Test
    void neitherPredictsARequestNorTakesACloseOrALeaveThatAHookCancelled() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.giveAndAcknowledge(session, player, 0, this.stones(64, 1));
        this.driveABoat(session, player);
        this.openInventory(session, player);
        BoarPacketHook canceller = new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void before(BoarPacketContext context, boolean fromClient) {
                if (fromClient && (context.packet() instanceof ItemStackRequestPacket || context.packet() instanceof ContainerClosePacket || context.packet() instanceof InteractPacket)) {
                    context.cancel("cancelled by the test");
                }
            }
        };
        this.insert(canceller);
        ItemStackRequestPacket move = new ItemStackRequestPacket();
        move.getRequests().add(new ItemStackRequest(-3, new ItemStackRequestAction[]{new PlaceAction(64, slotData(0, 1), slotData(1, 0))}, new String[0]));
        InteractPacket leave = new InteractPacket();
        leave.setAction(InteractPacket.Action.LEAVE_VEHICLE);
        leave.setRuntimeEntityId(BOAT_RUNTIME_ID);
        leave.setMousePosition(Vector3f.ZERO);
        ContainerClosePacket close = new ContainerClosePacket();
        close.setId((byte) ContainerId.INVENTORY);
        close.setType(ContainerType.INVENTORY);
        this.client.session.get().sendPacket(move);
        this.client.session.get().sendPacket(leave);
        this.client.session.get().sendPacket(close);
        this.client.session.get().sendPacket(MARKER);
        List<BedrockPacket> toServer = this.toServerUntil(MobEquipmentPacket.class);
        assertTrue(toServer.stream().noneMatch(packet -> packet instanceof ItemStackRequestPacket || packet instanceof InteractPacket || packet instanceof ContainerClosePacket), toServer.toString());
        assertEquals(64, onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(0).getData().getCount()));
        assertTrue(onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(1).isEmpty()));
        assertFalse(onLoop(session, () -> player.getVehicleData().pendingLeave));
        assertNotNull(onLoop(session, () -> player.compensatedInventory.openContainer));
        this.assertNothingFailed();
    }

    // A hook cancels the MobEquipment of slot 1 before Boar's work. The inventory step does not run for it, and the checks step does.
    @Test
    void skipsAStepButRunsAnAlwaysStepForAPacketThatIsAlreadyCancelled() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Seen seen = this.seen(session, player);
        this.insert(cancelsSlot(1));

        assertTrue(fromClient(session, player, hold(1)).cancelled());
        assertEquals(0, onLoop(session, () -> player.compensatedInventory.heldItemSlot));
        assertEquals(List.of("MobEquipmentPacket cancelled"), seen.packets);
        assertFalse(fromClient(session, player, hold(2)).cancelled());
        assertEquals(2, onLoop(session, () -> player.compensatedInventory.heldItemSlot));
        this.assertNothingFailed();
    }

    // The inventory step cancels a MobEquipment of a slot past the hotbar, and a hook reads the cancel after Boar's work.
    @Test
    void showsAHookAfterBoarsWorkTheStepAndTheReasonOfACancel() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<String> seenAfter = new CopyOnWriteArrayList<>();
        this.insert(new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void after(BoarPacketContext context, boolean fromClient) {
                if (fromClient) {
                    seenAfter.add(context.cancelled() + " step=" + context.cancelStep() + " reason=" + context.cancelReason());
                }
            }
        });

        assertTrue(fromClient(session, player, hold(9)).cancelled());
        assertEquals(List.of("true step=inventory reason=hotbar slot out of range"), seenAfter);
        this.assertNothingFailed();
    }

    // Reach cancels each legacy attack.
    @Test
    void keepsTheStepAndTheReasonOfACancel() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        BoarPacketContext equipment = fromClient(session, player, hold(9));
        assertEquals("inventory", equipment.cancelStep());
        assertEquals("hotbar slot out of range", equipment.cancelReason());

        InteractPacket damage = new InteractPacket();
        damage.setAction(InteractPacket.Action.DAMAGE);
        damage.setRuntimeEntityId(PIG_RUNTIME_ID);
        BoarPacketContext attack = fromClient(session, player, damage);
        assertEquals("checks", attack.cancelStep());
        assertEquals("Reach", attack.cancelReason());
        assertNull(fromClient(session, player, hold(1)).cancelStep());
        this.assertNothingFailed();
    }

    // A request without actions makes the inventory step throw.
    @Test
    void reportsAStepThatThrowsWithItsNameAndDropsThePacketAndRunsTheAlwaysStepsAfterIt() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Seen seen = this.seen(session, player);
        ItemStackRequestPacket request = new ItemStackRequestPacket();
        request.getRequests().add(new ItemStackRequest(-7, null, new String[0]));

        BoarPacketContext context = fromClient(session, player, request);
        assertTrue(context.cancelled());
        assertEquals("inventory", context.cancelStep());
        Fault fault = this.expectFault("step inventory on ItemStackRequestPacket from the client");
        assertSame(player, fault.player());
        assertInstanceOf(NullPointerException.class, fault.cause());
        assertEquals(Fault.Action.DROPPED, fault.action());
        assertFalse(fault.serverPacket());
        assertEquals(List.of("ItemStackRequestPacket cancelled"), seen.packets);
        this.assertNothingFailed();
    }

    // The packet checks get the TextPacket, which has no route, between the hook's two calls.
    @Test
    void givesAPacketTypeWithNoRouteToTheChecksBetweenTheHooks() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Seen seen = this.seen(session, player);
        this.insert(new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void before(BoarPacketContext context, boolean fromClient) {
                if (fromClient) {
                    seen.packets.add("hook before");
                }
            }

            @Override
            public void after(BoarPacketContext context, boolean fromClient) {
                if (fromClient) {
                    seen.packets.add("hook after");
                }
            }
        });

        fromClient(session, player, new TextPacket());
        assertEquals(List.of("hook before", "TextPacket", "hook after"), seen.packets);
        this.assertNothingFailed();
    }

    // With debug mode on, the client answers a latency packet of Boar's own, and sends a MobEquipment for a slot past the hotbar, which the inventory step refuses.
    @Test
    void writesADebugLineForARefusedPacketButNotForAnAnswerToBoarsOwnLatencyPacket() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        long id = 987_654_321L;
        NetworkStackLatencyPacket answer = new NetworkStackLatencyPacket();
        answer.setTimestamp(id * 1_000_000);
        int start = this.logged.toString(StandardCharsets.UTF_8).length();
        List<BoarPacketContext> contexts = onLoop(session, () -> {
            player.getAckTransport().onPingSent(id, true);
            Boar.getConfig().setDebugMode(true);
            try {
                return List.of(fromClientOnLoop(player, answer), fromClientOnLoop(player, hold(9)));
            } finally {
                Boar.getConfig().setDebugMode(false);
            }
        });

        assertTrue(contexts.get(0).cancelled());
        assertTrue(contexts.get(1).cancelled());
        String log = this.logged.toString(StandardCharsets.UTF_8).substring(start);
        List<String> lines = log.lines().filter(line -> line.contains("[packet-debug]")).toList();
        assertEquals(1, lines.size(), log);
        assertTrue(lines.getFirst().endsWith("Tester: [packet-debug] cancelled MobEquipmentPacket from the client step=inventory reason=hotbar slot out of range"), lines.getFirst());
        this.assertNothingFailed();
    }

    // A hook cancels each loading screen packet before Boar's work. The client ends loading screen 8 while Boar has it in loading screen 7, and then ends 7.
    @Test
    void endsTheLoadingScreenBeforeTheChecksAlsoWhenAHookCancelledTheEnd() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        StateSeen seen = this.stateSeen(session, player);
        this.insert(new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void before(BoarPacketContext context, boolean fromClient) {
                if (fromClient && context.packet() instanceof ServerboundLoadingScreenPacket) {
                    context.cancel("cancelled by the test");
                }
            }
        });
        onLoop(session, () -> {
            player.inLoadingScreen = true;
            player.currentLoadingScreen = 7;
            return null;
        });

        assertTrue(fromClient(session, player, endLoadingScreen(8)).cancelled());
        assertTrue(fromClient(session, player, endLoadingScreen(7)).cancelled());
        assertEquals(List.of("ServerboundLoadingScreenPacket inLoadingScreen=true", "ServerboundLoadingScreenPacket inLoadingScreen=false"), seen.seen);
        this.assertNothingFailed();
    }

    // A hook cancels each of the client's latency answers before Boar's work. The client answers one at a time, up to the answer that applies the batch with the game type.
    @Test
    void appliesABatchBeforeTheChecksAlsoWhenAHookCancelledItsAnswer() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        StateSeen seen = this.stateSeen(session, player);
        this.insert(new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void before(BoarPacketContext context, boolean fromClient) {
                if (fromClient && context.packet() instanceof NetworkStackLatencyPacket) {
                    context.cancel("cancelled by the test");
                }
            }
        });
        SetPlayerGameTypePacket creative = new SetPlayerGameTypePacket();
        creative.setGamemode(GameType.CREATIVE.ordinal());
        this.server.send(creative);
        this.server.send(new Flush());
        for (NetworkStackLatencyPacket latency : this.latencyAfter(SetPlayerGameTypePacket.class)) {
            int answers = seen.seen.size();
            this.answer(latency);
            awaitOnLoop(session, () -> seen.seen.size() > answers);
            if (onLoop(session, () -> player.actorGameType.gameType) == GameType.CREATIVE) {
                break;
            }
        }

        assertEquals(GameType.CREATIVE, onLoop(session, () -> player.actorGameType.gameType));
        assertEquals("NetworkStackLatencyPacket gameType=CREATIVE", seen.seen.getLast(), seen.seen.toString());
        this.assertNothingFailed();
    }

    // The checks see an input before its tick counts the player's tick and before its end clears the riptide flag.
    @Test
    void runsTheChecksBeforeTheTickAndTheEndOfAnInput() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        StateSeen seen = this.stateSeen(session, player);
        long before = onLoop(session, () -> {
            player.dirtyRiptide = true;
            return player.tick;
        });

        this.forward(authInput());
        assertEquals(List.of("PlayerAuthInputPacket tick=" + before + " dirtyRiptide=true"), seen.seen);
        assertNotEquals(before, onLoop(session, () -> player.tick));
        assertFalse(onLoop(session, () -> player.dirtyRiptide));
        this.assertNothingFailed();
    }

    // With mitigations off, so that Bad Packet A cancels the input without a kick. The ride has a claim of the last input, which holds for one input only.
    @Test
    void clearsTheRideClaimOfTheLastInputAlsoForAnInputACheckCancelled() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.driveABoat(session, player);
        mitigationsOff(session, player);
        Field claim = VehicleData.class.getDeclaredField("lastMatchedClaim");
        claim.setAccessible(true);
        Constructor<?> position = claim.getType().getDeclaredConstructor(long.class, long.class, float.class, float.class, float.class);
        position.setAccessible(true);
        onLoop(session, () -> {
            claim.set(player.getVehicleData(), position.newInstance(player.tick, player.simulationFrame, 0F, 0F, 0F));
            return null;
        });
        PlayerAuthInputPacket notANumber = authInput();
        notANumber.setPosition(Vector3f.from(Float.NaN, 64, 0));

        this.client.session.get().sendPacket(notANumber);
        this.client.session.get().sendPacket(MARKER);
        List<BedrockPacket> toServer = this.toServerUntil(MobEquipmentPacket.class);
        assertTrue(toServer.stream().noneMatch(PlayerAuthInputPacket.class::isInstance), toServer.toString());
        assertNull(onLoop(session, () -> claim.get(player.getVehicleData())));
        this.assertNothingFailed();
    }

    // The ride has a claim of the last input, which holds for one input only. The tick calls the block breaking before its ride work, and the probe in its place reads the claim then.
    @Test
    void clearsTheRideClaimOfTheLastInputBeforeTheTick() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.driveABoat(session, player);
        Field claim = VehicleData.class.getDeclaredField("lastMatchedClaim");
        claim.setAccessible(true);
        Constructor<?> position = claim.getType().getDeclaredConstructor(long.class, long.class, float.class, float.class, float.class);
        position.setAccessible(true);
        ClaimProbe probe = onLoop(session, () -> {
            claim.set(player.getVehicleData(), position.newInstance(player.tick, player.simulationFrame, 0F, 0F, 0F));
            ClaimProbe validator = new ClaimProbe(player, claim);
            player.blockBreak = validator;
            return validator;
        });

        this.client.session.get().sendPacket(authInput());
        this.client.session.get().sendPacket(MARKER);
        this.toServerUntil(MobEquipmentPacket.class);
        assertEquals(List.of(false), probe.claimAtTick);
        this.assertNothingFailed();
    }

    // The server's teleport of the player at tick 55. The checks see it after the rewind step set its tick to 0 and before the teleport step queued it.
    @Test
    void runsTheChecksOfAMovePlayerAfterTheRewindAndBeforeTheTeleport() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        SentSeen seen = onLoop(session, () -> {
            SentSeen check = new SentSeen(player);
            player.getCheckHolder().put(SentSeen.class, check);
            return check;
        });
        int before = onLoop(session, () -> player.getTeleportUtil().getPendingTeleports());

        toClient(session, player, this.teleport(55));
        assertEquals(List.of("MovePlayerPacket tick=0 pendingTeleports=" + before), seen.seen);
        assertEquals(before + 1, onLoop(session, () -> player.getTeleportUtil().getPendingTeleports()));
        this.assertNothingFailed();
    }

    // A check throws at each MovePlayer to the client, before the teleport step. The move of another player is dropped. The teleport of the player itself goes on, as the client
    // would lose it, and the teleport step after the check still queues it.
    @Test
    void reportsAStepThatThrowsOnAPacketToTheClientAndDropsThePacket() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        ThrowsAtSend check = onLoop(session, () -> {
            ThrowsAtSend added = new ThrowsAtSend(player);
            player.getCheckHolder().put(ThrowsAtSend.class, added);
            return added;
        });
        int before = onLoop(session, () -> player.getTeleportUtil().getPendingTeleports());
        MovePlayerPacket other = this.teleport(0);
        other.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID + 100);

        assertTrue(toClient(session, player, other).cancelled());
        Fault fault = this.expectFault("step checks on MovePlayerPacket to the client");
        assertSame(check.thrown, fault.cause());
        assertEquals(Fault.Action.DROPPED, fault.action());
        assertTrue(fault.serverPacket());
        assertEquals(before, onLoop(session, () -> player.getTeleportUtil().getPendingTeleports()));

        assertFalse(toClient(session, player, this.teleport(0)).cancelled());
        assertEquals(Fault.Action.STATE_LOST, this.expectFault("step checks on MovePlayerPacket to the client").action());
        assertEquals(before + 1, onLoop(session, () -> player.getTeleportUtil().getPendingTeleports()));
        this.assertNothingFailed();
    }

    // With debug mode on. A hook cancels the server's motion of the player before Boar's work, and reads the cancel after it.
    @Test
    void runsTheStepsOfAPacketToTheClientThatAHookCancelledAndKeepsTheCancel() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<Boolean> seenAfter = new CopyOnWriteArrayList<>();
        this.insert(new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void before(BoarPacketContext context, boolean fromClient) {
                if (!fromClient && context.packet() instanceof SetEntityMotionPacket) {
                    context.cancel("cancelled by the test");
                }
            }

            @Override
            public void after(BoarPacketContext context, boolean fromClient) {
                if (!fromClient && context.packet() instanceof SetEntityMotionPacket) {
                    seenAfter.add(context.cancelled());
                }
            }
        });
        SetEntityMotionPacket motion = new SetEntityMotionPacket();
        motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        motion.setMotion(Vector3f.from(0, 0.42, 0));
        motion.setTick(55);
        SentStateSeen seen = this.sentStateSeen(session, player);
        int start = this.logged.toString(StandardCharsets.UTF_8).length();

        BoarPacketContext context = onLoop(session, () -> {
            Boar.getConfig().setDebugMode(true);
            try {
                return toClientOnLoop(player, motion);
            } finally {
                Boar.getConfig().setDebugMode(false);
            }
        });
        assertTrue(context.cancelled());
        assertEquals(List.of(true), seenAfter);
        assertEquals(Integer.MIN_VALUE, motion.getTick());
        assertEquals(List.of("SetEntityMotionPacket tick=" + Integer.MIN_VALUE), seen.seen);
        String log = this.logged.toString(StandardCharsets.UTF_8).substring(start);
        assertTrue(log.lines().anyMatch(line -> line.contains("Tester: [packet-debug] cancelled SetEntityMotionPacket to the client step=hook " + BoarPacketOrderTest.class.getName() + "$")), log);
        this.assertNothingFailed();
    }

    // The packet checks get the TextPacket, which has no route to the client, between the hook's two calls.
    @Test
    void givesAPacketTypeWithNoRouteToTheClientToTheChecksBetweenTheHooks() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        SentSeen seen = onLoop(session, () -> {
            SentSeen check = new SentSeen(player);
            player.getCheckHolder().put(SentSeen.class, check);
            return check;
        });
        this.insert(new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void before(BoarPacketContext context, boolean fromClient) {
                if (!fromClient && context.packet() instanceof TextPacket) {
                    seen.seen.add("hook before");
                }
            }

            @Override
            public void after(BoarPacketContext context, boolean fromClient) {
                if (!fromClient && context.packet() instanceof TextPacket) {
                    seen.seen.add("hook after");
                }
            }
        });

        toClient(session, player, new TextPacket());
        assertEquals(List.of("hook before", "TextPacket", "hook after"), seen.seen);
        this.assertNothingFailed();
    }

    // The server's effect, metadata, movement speed, glide boost and motion of the player, each at tick 55, and the speed with an addition and a base multiplier.
    @Test
    void runsTheChecksOfAPacketToTheClientAfterTheStepsThatChangeIt() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        SentStateSeen seen = this.sentStateSeen(session, player);
        MobEffectPacket jumpBoost = new MobEffectPacket();
        jumpBoost.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        jumpBoost.setEvent(MobEffectPacket.Event.ADD);
        jumpBoost.setEffectId(8);
        jumpBoost.setAmplifier(1);
        jumpBoost.setDuration(200);
        jumpBoost.setTick(55);
        SetEntityDataPacket metadata = onFire();
        metadata.setTick(55);
        SetEntityMotionPacket motion = new SetEntityMotionPacket();
        motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        motion.setMotion(Vector3f.from(0, 0.42, 0));
        motion.setTick(55);

        for (BedrockPacket packet : List.of(jumpBoost, metadata, speedWithModifiers(), glideBoost(), motion)) {
            toClient(session, player, packet);
        }
        assertEquals(List.of("MobEffectPacket tick=" + Integer.MIN_VALUE, "SetEntityDataPacket tick=0", "UpdateAttributesPacket modifiers=[multiplier]", "MovementEffectPacket tick=" + Integer.MIN_VALUE,
                "SetEntityMotionPacket tick=" + Integer.MIN_VALUE), seen.seen);
        this.assertNothingFailed();
    }

    // A check cancels the server's teleport of the player.
    @Test
    void queuesTheTeleportOfAMovePlayerThatACheckCancelled() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        onLoop(session, () -> player.getCheckHolder().put(CancelsAtSend.class, new CancelsAtSend(player)));
        int before = onLoop(session, () -> player.getTeleportUtil().getPendingTeleports());

        BoarPacketContext context = toClient(session, player, this.teleport(0));
        assertTrue(context.cancelled());
        assertEquals("checks", context.cancelStep());
        assertEquals("CancelsAtSend", context.cancelReason());
        assertEquals(before + 1, onLoop(session, () -> player.getTeleportUtil().getPendingTeleports()));
        this.assertNothingFailed();
    }

    // The server spawns a static seat, and then moves it with no rotation, at which the seat step throws.
    @Test
    void reportsTheFirstStepThatThrowsOnAPacketToTheClientAndDropsThePacketAndRunsTheStepsAfterIt() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(this.addEntity(SEAT_RUNTIME_ID, -SEAT_RUNTIME_ID, TestBoar.STATIC_SEAT));
        this.server.send(new Flush());
        this.client.await(AddEntityPacket.class);
        SentStateSeen seen = this.sentStateSeen(session, player);
        MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
        move.setRuntimeEntityId(SEAT_RUNTIME_ID);
        move.setPosition(this.startGame.getPlayerPosition().add(3, 0, 0));

        assertTrue(toClient(session, player, move).cancelled());
        assertInstanceOf(NullPointerException.class, this.expectFault("step seat on MoveEntityAbsolutePacket to the client").cause());
        assertEquals(List.of("MoveEntityAbsolutePacket"), seen.seen);
        this.assertNothingFailed();
    }

    @Test
    void releasesTheStaticSeatOnAMoveEntityDelta() throws Exception {
        this.releasesTheStaticSeat(MoveEntityDeltaPacket.class, origin -> {
            MoveEntityDeltaPacket delta = new MoveEntityDeltaPacket();
            delta.setRuntimeEntityId(SEAT_RUNTIME_ID);
            delta.getFlags().add(MoveEntityDeltaPacket.Flag.HAS_X);
            delta.setX(origin.getX() + 1);
            return delta;
        });
    }

    @Test
    void releasesTheStaticSeatOnAMoveEntityAbsolute() throws Exception {
        this.releasesTheStaticSeat(MoveEntityAbsolutePacket.class, origin -> {
            MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
            move.setRuntimeEntityId(SEAT_RUNTIME_ID);
            move.setPosition(origin.add(1, 0, 0));
            move.setRotation(Vector3f.ZERO);
            return move;
        });
    }

    @Test
    void releasesTheStaticSeatOnASetEntityMotion() throws Exception {
        this.releasesTheStaticSeat(SetEntityMotionPacket.class, origin -> {
            SetEntityMotionPacket motion = new SetEntityMotionPacket();
            motion.setRuntimeEntityId(SEAT_RUNTIME_ID);
            motion.setMotion(Vector3f.from(0.2F, 0, 0));
            return motion;
        });
    }

    @Test
    void releasesTheStaticSeatOnAMovePlayer() throws Exception {
        this.releasesTheStaticSeat(MovePlayerPacket.class, origin -> {
            MovePlayerPacket move = new MovePlayerPacket();
            move.setRuntimeEntityId(SEAT_RUNTIME_ID);
            move.setPosition(origin.add(1, 0, 0));
            move.setRotation(Vector3f.ZERO);
            move.setMode(MovePlayerPacket.Mode.NORMAL);
            return move;
        });
    }

    // The player sits on a static seat, which the server then moves with a packet of this type. Once the client has the move, Boar no longer holds the player on the seat.
    private void releasesTheStaticSeat(Class<? extends BedrockPacket> type, Function<Vector3f, BedrockPacket> moveFrom) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        AddEntityPacket seat = this.addEntity(SEAT_RUNTIME_ID, -SEAT_RUNTIME_ID, TestBoar.STATIC_SEAT);
        seat.getEntityLinks().add(new EntityLinkData(-SEAT_RUNTIME_ID, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.RIDER, false, false));
        this.server.send(seat);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(session, () -> player.staticSeat != null);

        this.server.send(moveFrom.apply(seat.getPosition()));
        this.server.send(new Flush());
        this.answerLatencyAfter(type);
        awaitOnLoop(session, () -> player.staticSeat == null);
        assertNull(onLoop(session, () -> player.staticSeat));
        this.assertNothingFailed();
    }

    // The server moves the pig with a MoveEntityAbsolute. Once the client has it, Boar has the pig where the server put it.
    @Test
    void movesAnEntityOnAMoveEntityAbsolute() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID, "minecraft:pig"));
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID) != null);

        Vector3f target = this.startGame.getPlayerPosition().add(5, 1, 5);
        MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
        move.setRuntimeEntityId(PIG_RUNTIME_ID);
        move.setPosition(target);
        move.setRotation(Vector3f.ZERO);
        move.setTeleported(true);
        this.server.send(move);
        this.server.send(new Flush());
        this.answerLatencyAfter(MoveEntityAbsolutePacket.class);
        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getServerPosition().getX() == target.getX()
                && player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getServerPosition().getZ() == target.getZ());
        this.assertNothingFailed();
    }

    // Boar's rewind history size of 37 is not the one in the fake server's StartGame.
    @Test
    void takesThePlayerFromItsStartGameAndSendsTheClientBoarsRewindHistory() throws Exception {
        int rewindHistory = Boar.getConfig().rewindHistory();
        Boar.getConfig().setRewindHistory(37);
        try {
            Session session = this.spawn();
            BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
            assertEquals(this.startGame.getRuntimeEntityId(), onLoop(session, () -> player.runtimeEntityId));
            assertEquals(37, this.startGame.getRewindHistorySize());
        } finally {
            Boar.getConfig().setRewindHistory(rewindHistory);
        }
        this.assertNothingFailed();
    }

    // The player rides the server's pig, which is hurt, which the client answers, and then dies. Once the client answers the death's batch, Boar lets the pig's death end the ride.
    @Test
    void appliesTheDeathOfAnEntityOnceTheClientAnswers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.addPig(session, 1.5F);
        this.server.send(link(PIG_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(entityEvent(EntityEventType.HURT));
        this.server.send(new Flush());
        this.answerLatencyAfter(EntityEventPacket.class);
        // Boar has the answer once the client's next packet reaches the server.
        this.client.session.get().sendPacket(MARKER);
        this.toServerUntil(MobEquipmentPacket.class);
        assertNotNull(onLoop(session, () -> player.getVehicleData()));

        this.server.send(entityEvent(EntityEventType.DEATH));
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(EntityEventPacket.class);
        assertFalse(onLoop(session, () -> player.getVehicleData().followerDeathAuthorized));
        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.getVehicleData().followerDeathAuthorized);
        this.assertNothingFailed();
    }

    // The server sends a MotionPredictionHints for the boat as bytes, which boarium decodes for Boar. The client answers the next batch.
    @Test
    void appliesTheMotionHintOfAnEntityThatKeepsAMovementHistory() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat"));
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID) != null);
        MotionPredictionHintsPacket hint = new MotionPredictionHintsPacket();
        hint.setRuntimeEntityId(BOAT_RUNTIME_ID);
        hint.setMotion(Vector3f.ZERO);
        hint.setOnGround(true);

        this.server.sendUndecoded(hint);
        this.server.send(new SetTimePacket());
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(SetTimePacket.class);
        assertEquals(List.of(true, false), onLoop(session, () -> historyEntries(player, BOAT_RUNTIME_ID)));
        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> List.of(true, false, false).equals(historyEntries(player, BOAT_RUNTIME_ID)));
        this.assertNothingFailed();
    }

    // Adventure, which the player is not in at spawn. Later in the same batch, so that Boar would end with survival if it took either, the server puts another entity in survival, and sends survival with the player's runtime ID where the packet has a unique ID.
    // The client first answers the batches of the spawn, whose StartGame has a game type too.
    @Test
    void appliesTheGameTypeOfAnUpdatePlayerGameTypeOfThePlayerOnly() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(new SetTimePacket());
        this.server.send(new Flush());
        this.answerLatencyAfter(SetTimePacket.class);
        this.client.session.get().sendPacket(MARKER);
        this.toServerUntil(MobEquipmentPacket.class);
        this.server.send(gameType(FakeSpectrumServer.UNIQUE_ID, GameType.ADVENTURE));
        this.server.send(gameType(PIG_UNIQUE_ID, GameType.SURVIVAL));
        this.server.send(gameType(FakeSpectrumServer.RUNTIME_ID, GameType.SURVIVAL));
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(UpdatePlayerGameTypePacket.class);
        assertNotEquals(GameType.ADVENTURE, onLoop(session, () -> player.actorGameType.gameType));

        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.actorGameType.gameType == GameType.ADVENTURE);
        this.assertNothingFailed();
    }

    // The server gives the player MAY_FLY. Later in the same batch, so that Boar would end with another ability if it took either, it gives another entity FLYING, and gives INSTABUILD with the player's runtime ID where the packet has a unique ID.
    @Test
    void appliesTheAbilitiesOfThePlayerOnly() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(abilities(FakeSpectrumServer.UNIQUE_ID, Ability.MAY_FLY));
        this.server.send(abilities(PIG_UNIQUE_ID, Ability.FLYING));
        this.server.send(abilities(FakeSpectrumServer.RUNTIME_ID, Ability.INSTABUILD));
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(UpdateAbilitiesPacket.class);
        assertFalse(onLoop(session, () -> player.abilities.abilities.contains(Ability.MAY_FLY)));

        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.abilities.abilities.contains(Ability.MAY_FLY));
        assertFalse(onLoop(session, () -> player.abilities.abilities.contains(Ability.FLYING) || player.abilities.abilities.contains(Ability.INSTABUILD)));
        this.assertNothingFailed();
    }

    // Six abilities packets of the player, each in a batch the client answers:
    // the commands layer, first in the packet, sets MAY_FLY off and the base layer sets it on;
    // the base layer sets it off and the spectator layer on;
    // the base layer sets only BUILD;
    // the base layer sets MAY_FLY off;
    // the base layer has MAY_FLY among its values but does not set it;
    // a base layer sets MAY_FLY on, and a second base layer after it sets only BUILD.
    @Test
    void takesEachAbilityFromTheHighestLayerThatSetsIt() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.answerTheBatchesSoFar();
        List<Boolean> mayFly = new ArrayList<>();
        for (List<AbilityLayer> layers : List.of(
                List.of(layer(AbilityLayer.Type.COMMANDS, Set.of(Ability.MAY_FLY), Set.of()), layer(AbilityLayer.Type.BASE, Set.of(Ability.MAY_FLY), Set.of(Ability.MAY_FLY))),
                List.of(layer(AbilityLayer.Type.BASE, Set.of(Ability.MAY_FLY), Set.of()), layer(AbilityLayer.Type.SPECTATOR, Set.of(Ability.MAY_FLY), Set.of(Ability.MAY_FLY))),
                List.of(layer(AbilityLayer.Type.BASE, Set.of(Ability.BUILD), Set.of(Ability.BUILD))),
                List.of(layer(AbilityLayer.Type.BASE, Set.of(Ability.MAY_FLY), Set.of())),
                List.of(layer(AbilityLayer.Type.BASE, Set.of(), Set.of(Ability.MAY_FLY))),
                List.of(layer(AbilityLayer.Type.BASE, Set.of(Ability.MAY_FLY), Set.of(Ability.MAY_FLY)), layer(AbilityLayer.Type.BASE, Set.of(Ability.BUILD), Set.of(Ability.BUILD))))) {
            this.sendAbilities(layers);
            mayFly.add(onLoop(session, () -> player.abilities.abilities.contains(Ability.MAY_FLY)));
        }
        assertEquals(List.of(false, true, true, false, false, false), mayFly);
        assertTrue(onLoop(session, () -> player.abilities.abilities.contains(Ability.BUILD)));
        this.assertNothingFailed();
    }

    // The server lets the player fly and makes it fly, and the client answers. The player stops flying on its own. Then the server sends abilities without a layer that sets FLYING, and the client answers.
    @Test
    void keepsAPlayerWhoStoppedFlyingOnTheGroundWhenNoLayerSetsFlying() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.answerTheBatchesSoFar();
        this.sendAbilities(List.of(layer(AbilityLayer.Type.BASE, Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY, Ability.FLYING))));
        assertTrue(onLoop(session, () -> player.abilities.isFlying()));

        PlayerAuthInputPacket stop = authInput();
        stop.getInputData().add(PlayerAuthInputData.STOP_FLYING);
        this.client.session.get().sendPacket(stop);
        this.client.session.get().sendPacket(MARKER);
        this.toServerUntil(MobEquipmentPacket.class);
        assertFalse(onLoop(session, () -> player.abilities.isFlying()));

        this.sendAbilities(List.of(layer(AbilityLayer.Type.BASE, Set.of(Ability.BUILD), Set.of(Ability.BUILD))));
        assertEquals(List.of(true, false, false), onLoop(session, () -> List.of(player.abilities.abilities.contains(Ability.MAY_FLY), player.abilities.abilities.contains(Ability.FLYING), player.abilities.isFlying())));
        this.assertNothingFailed();
    }

    // The server makes the player fly without the ability to fly on its own, and the client answers. Then the server sends abilities that only set BUILD off, and the client answers.
    @Test
    void keepsAPlayerInFlightWhenNoLayerSetsFlyingOrMayFly() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.answerTheBatchesSoFar();
        this.sendAbilities(List.of(layer(AbilityLayer.Type.BASE, Set.of(Ability.MAY_FLY, Ability.FLYING, Ability.BUILD), Set.of(Ability.FLYING, Ability.BUILD))));
        assertEquals(List.of(false, true, true, true), onLoop(session, () -> List.of(player.abilities.abilities.contains(Ability.MAY_FLY), player.abilities.abilities.contains(Ability.FLYING), player.abilities.abilities.contains(Ability.BUILD), player.abilities.isFlying())));

        this.sendAbilities(List.of(layer(AbilityLayer.Type.BASE, Set.of(Ability.BUILD), Set.of())));
        assertEquals(List.of(false, true, false, true), onLoop(session, () -> List.of(player.abilities.abilities.contains(Ability.MAY_FLY), player.abilities.abilities.contains(Ability.FLYING), player.abilities.abilities.contains(Ability.BUILD), player.abilities.isFlying())));
        this.assertNothingFailed();
    }

    // The player's abilities with these layers, in a batch the client answers.
    private void sendAbilities(List<AbilityLayer> layers) throws Exception {
        UpdateAbilitiesPacket abilities = abilities(FakeSpectrumServer.UNIQUE_ID, Ability.BUILD);
        abilities.setAbilityLayers(layers);
        this.server.send(abilities);
        this.server.send(new Flush());
        this.answerTheBatchesSoFar();
    }

    // A layer of this type that sets these abilities and has these values.
    private static AbilityLayer layer(AbilityLayer.Type type, Set<Ability> set, Set<Ability> values) {
        AbilityLayer layer = new AbilityLayer();
        layer.setLayerType(type);
        layer.getAbilitiesSet().addAll(set);
        layer.getAbilityValues().addAll(values);
        return layer;
    }

    // The server moves the pig with a MoveEntityAbsolute. Boar moves the pig's interpolation target there once the client answers.
    @Test
    void movesTheInterpolationTargetOfAnEntityOnceTheClientAnswers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID, "minecraft:pig"));
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID) != null);
        Vector3f target = this.startGame.getPlayerPosition().add(5, 1, 5);
        MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
        move.setRuntimeEntityId(PIG_RUNTIME_ID);
        move.setPosition(target);
        move.setRotation(Vector3f.ZERO);
        move.setTeleported(true);
        this.server.send(move);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(MoveEntityAbsolutePacket.class);
        assertFalse(onLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getAcknowledgedPositionTarget().x == target.getX()));

        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getAcknowledgedPositionTarget().x == target.getX());
        this.assertNothingFailed();
    }

    // The server sets the fire flag of the pig.
    @Test
    void appliesTheMetadataOfAnEntityOnceTheClientAnswers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID, "minecraft:pig"));
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID) != null);
        SetEntityDataPacket metadata = new SetEntityDataPacket();
        metadata.setRuntimeEntityId(PIG_RUNTIME_ID);
        metadata.getMetadata().setFlag(EntityFlag.ON_FIRE, true);
        this.server.send(metadata);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(SetEntityDataPacket.class);
        assertFalse(onLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID).hasFlag(EntityFlag.ON_FIRE)));

        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID).hasFlag(EntityFlag.ON_FIRE));
        this.assertNothingFailed();
    }

    // The server sets the movement speed of the pig.
    @Test
    void appliesTheAttributesOfAnEntityOnceTheClientAnswers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID, "minecraft:pig"));
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID) != null);
        UpdateAttributesPacket attributes = new UpdateAttributesPacket();
        attributes.setRuntimeEntityId(PIG_RUNTIME_ID);
        attributes.setAttributes(new ArrayList<>(List.of(new AttributeData("minecraft:movement", 0, Float.MAX_VALUE, 0.3F, 0, Float.MAX_VALUE, 0.3F, List.of()))));
        this.server.send(attributes);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(UpdateAttributesPacket.class);
        assertFalse(onLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getAttribute("minecraft:movement", 0) == 0.3F));

        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getAttribute("minecraft:movement", 0) == 0.3F);
        this.assertNothingFailed();
    }

    // The server's glide boost of 20 ticks, which Boar counts as 10 of the player's ticks.
    @Test
    void appliesAGlideBoostOnceTheClientAnswers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(glideBoost());
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(MovementEffectPacket.class);
        assertEquals(0, onLoop(session, () -> player.movementEffects.glideBoostTicks));

        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.movementEffects.glideBoostTicks == 10);
        this.assertNothingFailed();
    }

    // The server's geyser boost of 20 ticks, one that never ends, and one of 0 ticks, which still counts in the next tick
    @Test
    void appliesAGeyserBoostOnceTheClientAnswers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        for (int duration : new int[] {20, -1, 0}) {
            MovementEffectPacket boost = glideBoost();
            boost.setEffectType(MovementEffectType.GEYSER_BOOST);
            boost.setDuration(duration);
            this.server.send(boost);
            this.server.send(new Flush());
            this.answerLatencyAfter(MovementEffectPacket.class);
            int ticks = duration == -1 ? Integer.MAX_VALUE : Math.max(1, duration);
            awaitOnLoop(session, () -> player.movementEffects.geyserBoostTicks == ticks);
        }
        assertEquals(0, onLoop(session, () -> player.movementEffects.glideBoostTicks));
        this.assertNothingFailed();
    }

    // The server sets the player's health to 0, by its attribute or by a SetHealthPacket.
    @ParameterizedTest(name = "by the attribute: {0}")
    @ValueSource(booleans = {true, false})
    void takesThePlayerAsDeadOnceTheClientAnswersItsHealth(boolean attribute) throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        BedrockPacket health;
        if (attribute) {
            UpdateAttributesPacket attributes = new UpdateAttributesPacket();
            attributes.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
            attributes.setAttributes(List.of(new AttributeData("minecraft:health", 0, 20, 0, 20)));
            health = attributes;
        } else {
            health = new SetHealthPacket();
        }
        this.server.send(health);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(health.getClass());
        assertFalse(onLoop(session, player::isDead));

        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, player::isDead);
        this.assertNothingFailed();
    }

    // The player's metadata with where the player sits on a vehicle.
    @Test
    void appliesTheSeatOffsetOfThePlayerOnceTheClientAnswers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3f offset = Vector3f.from(0, 0.4F, 0);
        SetEntityDataPacket metadata = new SetEntityDataPacket();
        metadata.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        metadata.getMetadata().put(EntityDataTypes.SEAT_OFFSET, offset);
        this.server.send(metadata);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(SetEntityDataPacket.class);
        assertEquals(Vector3f.ZERO, onLoop(session, () -> player.seatOffset));

        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> offset.equals(player.seatOffset));
        this.assertNothingFailed();
    }

    @Test
    void queuesTheTeleportOfTheServersRespawnOfThePlayer() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        int before = onLoop(session, () -> player.getTeleportUtil().getPendingTeleports());
        Vector3f spawnPoint = this.startGame.getPlayerPosition().add(7, 0, 0);
        this.server.send(respawn(FakeSpectrumServer.RUNTIME_ID, RespawnPacket.State.SERVER_READY, spawnPoint));
        this.server.send(new Flush());
        this.client.await(RespawnPacket.class);

        assertEquals(before + 1, onLoop(session, () -> player.getTeleportUtil().getPendingTeleports()));
        assertEquals(spawnPoint, onLoop(session, () -> player.getTeleportUtil().getLastTeleportSince(Long.MIN_VALUE).getPosition().toVector3f()));
        this.assertNothingFailed();
    }

    // The vanilla server's respawn of the player has runtime ID 0. A respawn of another entity, and the player's own CLIENT_READY, queue no teleport.
    @Test
    void queuesATeleportOnlyForARespawnOfThePlayerThatIsNotClientReady() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        int before = onLoop(session, () -> player.getTeleportUtil().getPendingTeleports());
        Vector3f spawnPoint = this.startGame.getPlayerPosition().add(7, 0, 0);
        Vector3f elsewhere = this.startGame.getPlayerPosition().add(-7, 0, 0);

        toClient(session, player, respawn(0, RespawnPacket.State.SERVER_READY, spawnPoint));
        toClient(session, player, respawn(PIG_RUNTIME_ID, RespawnPacket.State.SERVER_READY, elsewhere));
        toClient(session, player, respawn(FakeSpectrumServer.RUNTIME_ID, RespawnPacket.State.CLIENT_READY, elsewhere));
        assertEquals(before + 1, onLoop(session, () -> player.getTeleportUtil().getPendingTeleports()));
        assertEquals(spawnPoint, onLoop(session, () -> player.getTeleportUtil().getLastTeleportSince(Long.MIN_VALUE).getPosition().toVector3f()));
        this.assertNothingFailed();
    }

    // The checks see a ChangeDimension and a Respawn of the player before the steps that queue their teleports.
    @Test
    void runsTheChecksOfAChangeDimensionAndARespawnBeforeTheirTeleports() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        SentStateSeen seen = this.sentStateSeen(session, player);
        int before = onLoop(session, () -> player.getTeleportUtil().getPendingTeleports());

        toClient(session, player, this.nether());
        toClient(session, player, respawn(FakeSpectrumServer.RUNTIME_ID, RespawnPacket.State.SERVER_READY, this.startGame.getPlayerPosition()));
        assertEquals(List.of("ChangeDimensionPacket pendingTeleports=" + before, "RespawnPacket pendingTeleports=" + (before + 1)), seen.seen);
        this.assertNothingFailed();
    }

    // The boat comes with motion and the player as its rider. The client answers the batch.
    // Boar takes the motion, the rider and the boat's first move only for a boat it shows, and adds the motion to the boat's movement history only after a move.
    @Test
    void appliesTheRecordsOfAnEntitysSpawnInTheirOrder() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setMotion(Vector3f.from(0.25F, 0, 0));
        boat.getEntityLinks().add(new EntityLinkData(BOAT_UNIQUE_ID, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.RIDER, false, false));
        this.server.send(boat);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(AddEntityPacket.class);
        assertNull(onLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID)));

        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID) != null);
        EntityCache shown = onLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID));
        assertEquals(Vector3f.from(0.25F, 0, 0), onLoop(session, () -> shown.getAcknowledgedMotion().toVector3f()));
        assertTrue(onLoop(session, () -> shown.hasFirstPlayerPassenger(player.uniqueEntityId)));
        assertEquals(List.of(true, false), onLoop(session, () -> historyEntries(player, BOAT_RUNTIME_ID)));
        this.assertNothingFailed();
    }

    // The server links the player to the boat as its rider, and then removes the link. The client answers each batch.
    // Boar adds the player to the boat's riders before it starts the ride, so the ride starts with the player as driver and no switch of driver.
    // It takes the player off the boat's riders before it ends the ride, so the ride it ends has lost its driver.
    @Test
    void appliesTheRecordsOfALinkInTheirOrder() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat"));
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID) != null);

        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(SetEntityLinkPacket.class);
        assertNull(onLoop(session, () -> player.getVehicleData()));
        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.getVehicleData() != null);
        VehicleData ride = onLoop(session, () -> player.getVehicleData());
        assertEquals(List.of(true, false), onLoop(session, () -> List.of(ride.driver, ride.awaitingBoatFormatInput)));

        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.REMOVE));
        this.server.send(new Flush());
        latency = this.latencyAfter(SetEntityLinkPacket.class);
        assertSame(ride, onLoop(session, () -> player.getVehicleData()));
        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.getVehicleData() == null);
        assertFalse(onLoop(session, () -> ride.driver));
        this.assertNothingFailed();
    }

    // The player sits on a static seat, and Boar has the sub-chunks where the player stands. The client answers the batch of the server's ChangeDimension.
    // Boar applies the teleport to the ChangeDimension's position before it switches the dimension, so it finds that position loaded.
    @Test
    void appliesTheRecordsOfAChangeDimensionInTheirOrder() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        AddEntityPacket seat = this.addEntity(SEAT_RUNTIME_ID, -SEAT_RUNTIME_ID, TestBoar.STATIC_SEAT);
        seat.getEntityLinks().add(new EntityLinkData(-SEAT_RUNTIME_ID, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.RIDER, false, false));
        this.server.send(seat);
        this.server.send(this.allAirAroundThePlayer());
        this.server.send(new Flush());
        this.answerLatencyAfter(SubChunkPacket.class);
        awaitOnLoop(session, () -> player.staticSeat != null);
        Vector3f position = this.startGame.getPlayerPosition();
        assertTrue(onLoop(session, () -> player.compensatedWorld.isLoadedAt(new Vec3(position))));

        this.server.send(this.nether());
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(ChangeDimensionPacket.class);
        assertNotNull(onLoop(session, () -> player.staticSeat));
        assertEquals(Dimension.OVERWORLD, onLoop(session, () -> player.compensatedWorld.getDimension()));
        assertTrue(onLoop(session, () -> player.insideUnloadedChunk));
        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.compensatedWorld.getDimension().equals(Dimension.THE_NETHER));
        assertNull(onLoop(session, () -> player.staticSeat));
        assertFalse(onLoop(session, () -> player.insideUnloadedChunk));
        this.assertNothingFailed();
    }

    // The player drives a boat, and the server teleports the player 5 blocks up and then removes the boat. The client answers both.
    @Test
    void endsTheRideAtTheTeleportWhenTheServerRemovesTheRiddenBoat() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.driveABoat(session, player);
        RemoveEntityPacket remove = new RemoveEntityPacket();
        remove.setUniqueEntityId(BOAT_UNIQUE_ID);
        this.server.send(this.teleport(0));
        this.server.send(remove);
        this.server.send(new Flush());
        this.answerLatencyAfter(RemoveEntityPacket.class);

        awaitOnLoop(session, () -> player.getVehicleData() == null);
        assertEquals(this.startGame.getPlayerPosition().add(0, 5, 0), onLoop(session, () -> player.stateVector.position.add(0, player.getPlayerYOffset(), 0).toVector3f()));
        this.assertNothingFailed();
    }

    // The player drives a boat, and the server teleports the player and then removes the pig. The client answers both.
    @Test
    void keepsTheRideWhenTheServerRemovesAnotherEntity() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID, "minecraft:pig"));
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        this.driveABoat(session, player);
        RemoveEntityPacket remove = new RemoveEntityPacket();
        remove.setUniqueEntityId(PIG_UNIQUE_ID);
        this.server.send(this.teleport(0));
        this.server.send(remove);
        this.server.send(new Flush());
        this.answerLatencyAfter(RemoveEntityPacket.class);

        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID) == null);
        assertNotNull(onLoop(session, () -> player.getVehicleData()));
        this.assertNothingFailed();
    }

    // boarium does not read a PlayerList from the server, so the test gives one to Boar's pipeline.
    @Test
    void keepsTheEntityIdOfEachListedPlayer() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        UUID other = UUID.randomUUID();
        PlayerListPacket.Entry entry = new PlayerListPacket.Entry(other);
        entry.setEntityId(77);
        PlayerListPacket list = new PlayerListPacket();
        list.setAction(PlayerListPacket.Action.ADD);
        list.getEntries().add(entry);

        toClient(session, player, list);
        assertEquals(77L, onLoop(session, () -> player.listedPlayers.get(other)));
        this.assertNothingFailed();
    }

    // The spawn set the radius to 12, so a chunk 8 chunks from the player is in view until the client has the radius of 5.
    @Test
    void appliesTheChunkRadiusOnceTheClientAnswers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.answerTheBatchesSoFar();
        Vector3i position = this.startGame.getPlayerPosition().toInt();
        ChunkRadiusUpdatedPacket radius = new ChunkRadiusUpdatedPacket();
        radius.setRadius(5);
        this.server.send(radius);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(ChunkRadiusUpdatedPacket.class);
        assertFalse(onLoop(session, () -> player.compensatedWorld.isOutOfRadius(position.getX() + 8 * 16, position.getZ())));

        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.compensatedWorld.isOutOfRadius(position.getX() + 8 * 16, position.getZ()));
        this.assertNothingFailed();
    }

    // The server sends an all-air sub-chunk where the player stands, then changes the dimension and sends the sub-chunk of the new one.
    @Test
    void appliesASubChunkOnceTheClientAnswers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i position = this.startGame.getPlayerPosition().toInt();
        // The section of the player's position, in the dimension Boar has at the time of the call.
        BooleanSupplier knownWherePlayerStands = () -> {
            BoarChunk chunk = player.compensatedWorld.getChunk(position.getX() >> 4, position.getZ() >> 4);
            return chunk != null && chunk.isSectionKnown((position.getY() - player.compensatedWorld.getMinY()) >> 4);
        };
        this.server.send(this.allAirSubChunk(0));
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(SubChunkPacket.class);
        assertFalse(onLoop(session, knownWherePlayerStands::getAsBoolean));
        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, knownWherePlayerStands);

        this.server.send(this.nether());
        this.server.send(this.allAirSubChunk(1));
        this.server.send(new Flush());
        latency = this.latencyAfter(SubChunkPacket.class);
        assertEquals(Dimension.OVERWORLD, onLoop(session, () -> player.compensatedWorld.getDimension()));
        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.compensatedWorld.getDimension().equals(Dimension.THE_NETHER) && knownWherePlayerStands.getAsBoolean());
        this.assertNothingFailed();
    }

    // The sub-chunk where the player stands is all air, and the server puts stone in both layers at the player's position.
    @Test
    void appliesTheBlocksOfAnUpdateSubChunkBlocksOnceTheClientAnswers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.readItemsOnTheClient();
        this.server.send(this.allAirSubChunk(0));
        this.answerTheBatchesSoFar();
        Vector3i position = this.startGame.getPlayerPosition().toInt();
        Supplier<List<Integer>> layers = () -> List.of(player.compensatedWorld.getRawBlockAt(position.getX(), position.getY(), position.getZ(), 0),
                player.compensatedWorld.getRawBlockAt(position.getX(), position.getY(), position.getZ(), 1));
        UpdateSubChunkBlocksPacket blocks = new UpdateSubChunkBlocksPacket();
        blocks.setPosition(Vector3i.from(position.getX() >> 4, position.getY() >> 4, position.getZ() >> 4));
        blocks.getStandardBlocks().add(new BlockChangeEntry(position, Definitions.ANY_BLOCK.getDefinition(this.stoneRuntimeId), 3, -1, BlockChangeEntry.MessageType.NONE));
        blocks.getExtraBlocks().add(new BlockChangeEntry(position, Definitions.ANY_BLOCK.getDefinition(this.stoneRuntimeId), 3, -1, BlockChangeEntry.MessageType.NONE));
        this.server.send(blocks);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(UpdateSubChunkBlocksPacket.class);
        assertEquals(List.of(this.airRuntimeId, this.airRuntimeId), onLoop(session, layers::get));

        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> List.of(this.stoneRuntimeId, this.stoneRuntimeId).equals(layers.get()));
        this.assertNothingFailed();
    }

    // A block entity needs a chunk, so the sub-chunk where the player stands is all air.
    @Test
    void appliesABlockEntityOnceTheClientAnswers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(this.allAirSubChunk(0));
        this.answerTheBatchesSoFar();
        Vector3i position = this.startGame.getPlayerPosition().toInt();
        BlockEntityDataPacket blockEntity = new BlockEntityDataPacket();
        blockEntity.setBlockPosition(position);
        blockEntity.setData(NbtMap.EMPTY);
        this.server.send(blockEntity);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(BlockEntityDataPacket.class);
        assertNull(onLoop(session, () -> player.compensatedWorld.getBlockEntity(position.getX(), position.getY(), position.getZ())));

        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.compensatedWorld.getBlockEntity(position.getX(), position.getY(), position.getZ()) != null);
        this.assertNothingFailed();
    }

    // A creative item and a potion mix.
    @Test
    void appliesTheCreativeContentAndTheCraftingDataOnceTheClientAnswers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.readItemsOnTheClient();
        this.answerTheBatchesSoFar();
        CreativeContentPacket creative = new CreativeContentPacket();
        creative.getContents().add(new CreativeItemData(this.stones(), 7, 0));
        CraftingDataPacket crafting = new CraftingDataPacket();
        crafting.getPotionMixData().add(new PotionMixData(1, 0, 2, 0, 3, 0));
        this.server.send(creative);
        this.server.send(crafting);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(CraftingDataPacket.class);
        assertEquals(List.of(false, false), onLoop(session, () -> List.of(player.compensatedInventory.getCreativeData().containsKey(7),
                !player.compensatedInventory.getPotionMixData().isEmpty())));

        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.compensatedInventory.getCreativeData().containsKey(7) && !player.compensatedInventory.getPotionMixData().isEmpty());
        this.assertNothingFailed();
    }

    // A trade of the player in container 2 whose container type is not a trade, which the client answers.
    // Then a trade in container 3 whose player ID is not the player's, which the client opens for its own player all the same.
    @Test
    void appliesATradeWhateverItsContainerTypeAndPlayerId() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.answerTheBatchesSoFar();
        this.server.send(trade(2, FakeSpectrumServer.UNIQUE_ID, ContainerType.CONTAINER));
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(UpdateTradePacket.class);
        assertNull(onLoop(session, () -> player.compensatedInventory.openContainer));
        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.compensatedInventory.openContainer instanceof TradeContainerCache);
        assertEquals(List.of((byte) 2, ContainerType.TRADE), onLoop(session, () -> List.of(player.compensatedInventory.openContainer.getId(), player.compensatedInventory.openContainer.getType())));
        // A trade's first slot is slot 4 of the UI container, whatever the container type of the packet.
        this.readItemsOnTheClient();
        InventorySlotPacket ingredient = new InventorySlotPacket();
        ingredient.setContainerId(2);
        ingredient.setSlot(0);
        ingredient.setItem(this.stones(5, 7));
        ingredient.setStorageItem(ItemData.AIR);
        this.server.send(ingredient);
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.playerUIContainer.get(4).getData().getNetId() == 7);

        this.server.send(trade(3, PIG_UNIQUE_ID, ContainerType.TRADE));
        this.server.send(new Flush());
        latency = this.latencyAfter(UpdateTradePacket.class);
        assertEquals((byte) 2, onLoop(session, () -> player.compensatedInventory.openContainer.getId()));
        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.compensatedInventory.openContainer.getId() == 3);
        assertInstanceOf(TradeContainerCache.class, onLoop(session, () -> player.compensatedInventory.openContainer));
        this.assertNothingFailed();
    }

    // The player holds slot 2. In one batch the server selects slot 5 of the inventory. Later in the batch, so that Boar would end with another slot if it took either, it selects slot 3 of the offhand and sets slot 4 of the inventory without selecting it.
    @Test
    void takesOnlyASelectedSlotOfTheInventoryFromAPlayerHotbar() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.answerTheBatchesSoFar();
        this.client.session.get().sendPacket(hold(2));
        this.toServerUntil(MobEquipmentPacket.class);
        this.server.send(hotbar(ContainerId.INVENTORY, 5, true));
        this.server.send(hotbar(ContainerId.OFFHAND, 3, true));
        this.server.send(hotbar(ContainerId.INVENTORY, 4, false));
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(PlayerHotbarPacket.class);
        assertEquals(2, onLoop(session, () -> player.compensatedInventory.heldItemSlot));

        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.compensatedInventory.heldItemSlot == 5);
        this.assertNothingFailed();
    }

    @Test
    void appliesAnInventorySlotOnceTheClientAnswers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.readItemsOnTheClient();
        InventorySlotPacket slot = new InventorySlotPacket();
        slot.setContainerId(ContainerId.INVENTORY);
        slot.setSlot(2);
        slot.setItem(this.stones(64, 1));
        slot.setStorageItem(ItemData.AIR);
        this.server.send(slot);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(InventorySlotPacket.class);
        assertTrue(onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(2).isEmpty()));

        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> !player.compensatedInventory.inventoryContainer.get(2).isEmpty());
        this.assertNothingFailed();
    }

    // A LevelChunk with a stone floor, and a SubChunk with a sub-chunk Boar reads and one it cannot read, which the test gives to Boar's pipeline. Boar keeps no reference to their buffers.
    @Test
    void keepsTheReferenceCountOfTheChunkBuffers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Vector3i position = this.startGame.getPlayerPosition().toInt();
        ByteBuf chunkData = stoneFloor(this.airRuntimeId, this.stoneRuntimeId);
        LevelChunkPacket chunk = chunk(position.getX() >> 4, position.getZ() >> 4, chunkData);
        // Boar's chunk cache keeps sections by their bytes, so this one differs from the chunk's to be decoded.
        ByteBuf sectionData = stoneFloor(this.stoneRuntimeId, this.airRuntimeId);
        // No sub-chunk has version 7.
        ByteBuf unreadable = Unpooled.wrappedBuffer(new byte[]{7});
        SubChunkPacket subChunks = new SubChunkPacket();
        subChunks.setDimension(0);
        subChunks.setCenterPosition(Vector3i.from(position.getX() >> 4, 0, position.getZ() >> 4));
        subChunks.setSubChunks(new ArrayList<>(List.of(subChunk(Vector3i.from(0, 1, 0), sectionData), subChunk(Vector3i.from(0, 2, 0), unreadable))));

        toClient(session, player, chunk);
        toClient(session, player, subChunks);
        this.expectFault("sub-chunk decode");
        assertEquals(List.of(1, 1, 1), List.of(chunkData.refCnt(), sectionData.refCnt(), unreadable.refCnt()));
        this.assertNothingFailed();
    }

    // The server sets slot 2 of the inventory to stone and then sends the whole inventory empty, in one batch, which the client answers.
    @Test
    void appliesTheInventoryRecordsOfABatchInSendOrder() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.readItemsOnTheClient();
        InventorySlotPacket slot = new InventorySlotPacket();
        slot.setContainerId(ContainerId.INVENTORY);
        slot.setSlot(2);
        slot.setItem(this.stones(64, 1));
        slot.setStorageItem(ItemData.AIR);
        InventoryContentPacket content = new InventoryContentPacket();
        content.setContainerId(ContainerId.INVENTORY);
        content.setContents(new ArrayList<>(Collections.nCopies(36, ItemData.AIR)));
        this.server.send(slot);
        this.server.send(content);
        this.server.send(new Flush());
        this.answerLatencyAfter(InventoryContentPacket.class);
        // Boar has the answers once the client's next packet reaches the server.
        this.client.session.get().sendPacket(MARKER);
        this.toServerUntil(MobEquipmentPacket.class);

        assertTrue(onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(2).isEmpty()));
        this.assertNothingFailed();
    }

    // A SUCCESS entry of a SubChunk at this offset, with this data.
    private static SubChunkData subChunk(Vector3i offset, ByteBuf data) {
        SubChunkData entry = new SubChunkData();
        entry.setPosition(offset);
        entry.setResult(SubChunkRequestResult.SUCCESS);
        entry.setData(data);
        entry.setHeightMapType(HeightMapDataType.NO_DATA);
        entry.setRenderHeightMapType(HeightMapDataType.NO_DATA);
        return entry;
    }

    // A stone floor at chunk 5,5, and a latency packet that Boar takes for its own, which the test gives to Boar's pipeline.
    @Test
    void runsTheChecksOfAChunkAndOfALatencyPacketAfterBoarsWork() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        WorldSeen seen = onLoop(session, () -> {
            WorldSeen check = new WorldSeen(player);
            player.getCheckHolder().put(WorldSeen.class, check);
            return check;
        });
        LevelChunkPacket chunk = chunk(5, 5, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        NetworkStackLatencyPacket own = new NetworkStackLatencyPacket();
        own.setTimestamp(WorldSeen.OWN_LATENCY);
        own.setFromServer(false);

        toClient(session, player, chunk);
        toClient(session, player, own);
        assertEquals(List.of("LevelChunkPacket sent=true", "NetworkStackLatencyPacket fromServer=true"), seen.seen);
        chunk.release();
        this.assertNothingFailed();
    }

    // The client moves the stack of slot 0 to slot 1 in its open inventory, and the server rejects the request.
    @Test
    void putsBackTheStackOfARequestTheServerRejectsOnceTheClientAnswers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, this.stones(64, 1));
        this.openInventory(session, player);
        ItemStackRequestPacket move = new ItemStackRequestPacket();
        move.getRequests().add(new ItemStackRequest(-3, new ItemStackRequestAction[]{new PlaceAction(64, slotData(0, 1), slotData(1, 0))}, new String[0]));
        this.client.session.get().sendPacket(move);
        this.client.session.get().sendPacket(MARKER);
        this.toServerUntil(MobEquipmentPacket.class);
        assertTrue(onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(0).isEmpty()));
        assertEquals(64, onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(1).getData().getCount()));

        ItemStackResponsePacket rejected = new ItemStackResponsePacket();
        rejected.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.ERROR, -3, List.of()));
        this.server.send(rejected);
        this.server.send(new Flush());
        this.answerLatencyAfter(ItemStackResponsePacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());
        assertEquals(64, onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(0).getData().getCount()));
        assertTrue(onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(1).isEmpty()));
        this.assertNothingFailed();
    }

    // The client moves the stack of slot 0 to slot 1 in its open inventory, the server sets slot 1 to 5 stone, which the client answers, and then the server rejects the request.
    @Test
    void keepsTheServersItemForASlotOfARequestTheServerRejects() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, this.stones(64, 1));
        this.openInventory(session, player);
        ItemStackRequestPacket move = new ItemStackRequestPacket();
        move.getRequests().add(new ItemStackRequest(-3, new ItemStackRequestAction[]{new PlaceAction(64, slotData(0, 1), slotData(1, 0))}, new String[0]));
        this.client.session.get().sendPacket(move);
        this.client.session.get().sendPacket(MARKER);
        this.toServerUntil(MobEquipmentPacket.class);

        InventorySlotPacket slot = new InventorySlotPacket();
        slot.setContainerId(ContainerId.INVENTORY);
        slot.setSlot(1);
        slot.setItem(this.stones(5, 7));
        slot.setStorageItem(ItemData.AIR);
        this.server.send(slot);
        this.server.send(new Flush());
        this.answerLatencyAfter(InventorySlotPacket.class);
        this.client.session.get().sendPacket(MARKER);
        this.toServerUntil(MobEquipmentPacket.class);
        assertEquals(64, onLoop(session, () -> player.compensatedInventory.inventoryContainer.get(1).getData().getCount()));

        ItemStackResponsePacket rejected = new ItemStackResponsePacket();
        rejected.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.ERROR, -3, List.of()));
        this.server.send(rejected);
        this.server.send(new Flush());
        this.answerLatencyAfter(ItemStackResponsePacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());
        assertEquals(List.of(64, 5, 7), onLoop(session, () -> List.of(player.compensatedInventory.inventoryContainer.get(0).getData().getCount(),
                player.compensatedInventory.inventoryContainer.get(1).getData().getCount(), player.compensatedInventory.inventoryContainer.get(1).getData().getNetId())));
        this.assertNothingFailed();
    }

    // The client moves the stack of slot 0 to slot 1 in its open inventory and closes the inventory, and then the server accepts the request, which the client answers.
    // The client keeps a screen's predictions until the server answers its close, which comes after the answers to the screen's requests.
    @Test
    void takesTheResponseToARequestOfAClosedInventory() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, this.stones(64, 1));
        this.openInventory(session, player);
        ItemStackRequestPacket move = new ItemStackRequestPacket();
        move.getRequests().add(new ItemStackRequest(-3, new ItemStackRequestAction[]{new PlaceAction(64, slotData(0, 1), slotData(1, 0))}, new String[0]));
        ContainerClosePacket close = new ContainerClosePacket();
        close.setId((byte) ContainerId.INVENTORY);
        close.setType(ContainerType.INVENTORY);
        this.client.session.get().sendPacket(move);
        this.client.session.get().sendPacket(close);
        this.client.session.get().sendPacket(MARKER);
        this.toServerUntil(MobEquipmentPacket.class);
        assertNull(onLoop(session, () -> player.compensatedInventory.openContainer));

        ItemStackResponseContainer changes = new ItemStackResponseContainer(ContainerSlotType.HOTBAR_AND_INVENTORY, List.of(
                new ItemStackResponseSlot(0, 0, 0, 0, "", 0, ""),
                new ItemStackResponseSlot(1, 1, 64, 3, "", 0, "")), new FullContainerName(ContainerSlotType.HOTBAR_AND_INVENTORY, null));
        ItemStackResponsePacket accepted = new ItemStackResponsePacket();
        accepted.getEntries().add(new ItemStackResponse(ItemStackResponseStatus.OK, -3, List.of(changes)));
        this.server.send(accepted);
        this.server.send(new Flush());
        this.answerLatencyAfter(ItemStackResponsePacket.class);
        awaitOnLoop(session, () -> player.compensatedInventory.pendingRequests.isEmpty());
        assertEquals(List.of(true, 64, 3), onLoop(session, () -> List.of(player.compensatedInventory.inventoryContainer.get(0).isEmpty(),
                player.compensatedInventory.inventoryContainer.get(1).getData().getCount(), player.compensatedInventory.inventoryContainer.get(1).getData().getNetId())));
        this.assertNothingFailed();
    }

    // A check cancels the client's request to move the stack of slot 0 to slot 1 in its open inventory, so the server never answers it.
    @Test
    void dropsThePredictionsOfARequestACheckCancelled() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, this.stones(64, 1));
        this.openInventory(session, player);
        onLoop(session, () -> player.getCheckHolder().put(CancelsRequests.class, new CancelsRequests(player)));
        ItemStackRequestPacket move = new ItemStackRequestPacket();
        move.getRequests().add(new ItemStackRequest(-3, new ItemStackRequestAction[]{new PlaceAction(64, slotData(0, 1), slotData(1, 0))}, new String[0]));
        this.client.session.get().sendPacket(move);
        this.client.session.get().sendPacket(MARKER);
        List<BedrockPacket> toServer = this.toServerUntil(MobEquipmentPacket.class);
        assertTrue(toServer.stream().noneMatch(ItemStackRequestPacket.class::isInstance), toServer.toString());
        assertEquals(List.of(64, true, true), onLoop(session, () -> List.of(player.compensatedInventory.inventoryContainer.get(0).getData().getCount(),
                player.compensatedInventory.inventoryContainer.get(1).isEmpty(), player.compensatedInventory.pendingRequests.isEmpty())));
        this.assertNothingFailed();
    }

    // The client answers the batches sent so far, and Boar has the answers once the client's next packet reaches the server.
    private void answerTheBatchesSoFar() throws Exception {
        this.server.send(new SetTimePacket());
        this.server.send(new Flush());
        this.answerLatencyAfter(SetTimePacket.class);
        this.client.session.get().sendPacket(MARKER);
        this.toServerUntil(MobEquipmentPacket.class);
    }

    // The sub-chunk where the player stands, in this dimension, as all air.
    private SubChunkPacket allAirSubChunk(int dimension) {
        Vector3i position = this.startGame.getPlayerPosition().toInt();
        SubChunkPacket subChunk = new SubChunkPacket();
        subChunk.setDimension(dimension);
        subChunk.setCenterPosition(Vector3i.from(position.getX() >> 4, position.getY() >> 4, position.getZ() >> 4));
        subChunk.setSubChunks(new ArrayList<>(List.of(allAir(Vector3i.ZERO))));
        return subChunk;
    }

    // The overworld sub-chunk where the player stands and the one below it, as all air.
    private SubChunkPacket allAirAroundThePlayer() {
        SubChunkPacket subChunk = this.allAirSubChunk(0);
        subChunk.getSubChunks().add(allAir(Vector3i.from(0, -1, 0)));
        return subChunk;
    }

    private static SubChunkData allAir(Vector3i position) {
        SubChunkData data = new SubChunkData();
        data.setPosition(position);
        data.setResult(SubChunkRequestResult.SUCCESS_ALL_AIR);
        data.setData(Unpooled.EMPTY_BUFFER);
        data.setHeightMapType(HeightMapDataType.NO_DATA);
        data.setRenderHeightMapType(HeightMapDataType.NO_DATA);
        return data;
    }

    private static UpdateTradePacket trade(int containerId, long playerUniqueId, ContainerType type) {
        UpdateTradePacket trade = new UpdateTradePacket();
        trade.setContainerId(containerId);
        trade.setContainerType(type);
        trade.setTraderUniqueEntityId(PIG_UNIQUE_ID);
        trade.setPlayerUniqueEntityId(playerUniqueId);
        trade.setDisplayName("");
        trade.setOffers(NbtMap.EMPTY);
        return trade;
    }

    private static PlayerHotbarPacket hotbar(int containerId, int slot, boolean select) {
        PlayerHotbarPacket hotbar = new PlayerHotbarPacket();
        hotbar.setContainerId(containerId);
        hotbar.setSelectedHotbarSlot(slot);
        hotbar.setSelectHotbarSlot(select);
        return hotbar;
    }

    // An event of this type for the pig.
    private static EntityEventPacket entityEvent(EntityEventType type) {
        EntityEventPacket event = new EntityEventPacket();
        event.setRuntimeEntityId(PIG_RUNTIME_ID);
        event.setType(type);
        return event;
    }

    // The game type of the entity with this unique ID.
    private static UpdatePlayerGameTypePacket gameType(long uniqueId, GameType type) {
        UpdatePlayerGameTypePacket gameType = new UpdatePlayerGameTypePacket();
        gameType.setEntityId(uniqueId);
        gameType.setGameType(type);
        return gameType;
    }

    // The abilities of the entity with this unique ID, with one ability in its base layer.
    private static UpdateAbilitiesPacket abilities(long uniqueId, Ability ability) {
        AbilityLayer layer = new AbilityLayer();
        layer.setLayerType(AbilityLayer.Type.BASE);
        layer.getAbilitiesSet().add(ability);
        layer.getAbilityValues().add(ability);
        UpdateAbilitiesPacket abilities = new UpdateAbilitiesPacket();
        abilities.setUniqueEntityId(uniqueId);
        abilities.setPlayerPermission(PlayerPermission.MEMBER);
        abilities.setCommandPermission(CommandPermission.ANY);
        abilities.setAbilityLayers(List.of(layer));
        return abilities;
    }

    private static RespawnPacket respawn(long runtimeId, RespawnPacket.State state, Vector3f position) {
        RespawnPacket respawn = new RespawnPacket();
        respawn.setRuntimeEntityId(runtimeId);
        respawn.setState(state);
        respawn.setPosition(position);
        return respawn;
    }

    // A change to the nether at the player's spawn point.
    private ChangeDimensionPacket nether() {
        ChangeDimensionPacket nether = new ChangeDimensionPacket();
        nether.setDimension(1);
        nether.setPosition(this.startGame.getPlayerPosition());
        return nether;
    }

    // The entries of the movement history Boar keeps for the entity it shows with this runtime ID, in order: true for a move, false for a motion. Empty without a history.
    private static List<Boolean> historyEntries(BoarPlayer player, long runtimeId) {
        EntityCache entity = player.compensatedWorld.getEntity(runtimeId);
        if (entity == null || entity.getFollowerHistory() == null) {
            return List.of();
        }
        try {
            Field entries = FollowerHistory.class.getDeclaredField("entries");
            entries.setAccessible(true);
            List<Boolean> moves = new ArrayList<>();
            for (Object entry : (List<?>) entries.get(entity.getFollowerHistory())) {
                Field move = entry.getClass().getDeclaredField("move");
                move.setAccessible(true);
                moves.add(move.getBoolean(entry));
            }
            return moves;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    // Puts a SentStateSeen check in the player's checks.
    private SentStateSeen sentStateSeen(Session session, BoarPlayer player) throws Exception {
        return onLoop(session, () -> {
            SentStateSeen check = new SentStateSeen(player);
            player.getCheckHolder().put(SentStateSeen.class, check);
            return check;
        });
    }

    // The server's glide boost of the player at tick 55.
    private static MovementEffectPacket glideBoost() {
        MovementEffectPacket boost = new MovementEffectPacket();
        boost.setEntityRuntimeId(FakeSpectrumServer.RUNTIME_ID);
        boost.setEffectType(MovementEffectType.GLIDE_BOOST);
        boost.setDuration(20);
        boost.setTick(55);
        return boost;
    }

    // The player's movement speed with an addition and a base multiplier.
    private static UpdateAttributesPacket speedWithModifiers() {
        AttributeModifierData addition = new AttributeModifierData("addition", "addition", 0.05F, AttributeOperation.ADDITION, 0, false);
        AttributeModifierData multiplier = new AttributeModifierData("multiplier", "multiplier", 0.3F, AttributeOperation.MULTIPLY_BASE, 0, false);
        UpdateAttributesPacket attributes = new UpdateAttributesPacket();
        attributes.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        attributes.setAttributes(new ArrayList<>(List.of(new AttributeData("minecraft:movement", 0, Float.MAX_VALUE, 0.1F, 0, Float.MAX_VALUE, 0.1F, List.of(addition, multiplier)))));
        return attributes;
    }

    // A movement effect the server gives the player at tick 55, which the client gets with the tick Boar sets.
    @ParameterizedTest
    @EnumSource(value = MovementEffectType.class, names = "INVALID", mode = EnumSource.Mode.EXCLUDE)
    void sendsTheClientItsMovementEffectWithTheTickBoarSets(MovementEffectType type) throws Exception {
        this.spawn();
        MovementEffectPacket effect = glideBoost();
        effect.setEffectType(type);
        this.server.send(effect);
        this.server.send(new Flush());
        assertEquals(Integer.MIN_VALUE, this.client.await(MovementEffectPacket.class).getTick());
        this.assertNothingFailed();
    }

    // The server's movement speed of the player with an addition and a base multiplier. Boar adds the addition to the base and keeps the multiplier.
    @Test
    void sendsTheClientItsMovementSpeedWithTheAdditionInTheBase() throws Exception {
        this.spawn();
        this.server.send(speedWithModifiers());
        this.server.send(new Flush());
        AttributeData sent = this.client.await(UpdateAttributesPacket.class).getAttributes().getFirst();
        assertEquals(0.1F + 0.05F, sent.getDefaultValue());
        assertEquals(List.of("multiplier"), sent.getModifiers().stream().map(AttributeModifierData::getId).toList());
        this.assertNothingFailed();
    }

    // The client's end of this loading screen.
    private static ServerboundLoadingScreenPacket endLoadingScreen(int id) {
        ServerboundLoadingScreenPacket end = new ServerboundLoadingScreenPacket();
        end.setType(ServerboundLoadingScreenPacketType.END_LOADING_SCREEN);
        end.setLoadingScreenId(id);
        return end;
    }

    // Puts a StateSeen check in the player's checks.
    private StateSeen stateSeen(Session session, BoarPlayer player) throws Exception {
        return onLoop(session, () -> {
            StateSeen check = new StateSeen(player);
            player.getCheckHolder().put(StateSeen.class, check);
            return check;
        });
    }

    // One hook cancels the MobEquipment of slot 1 before Boar's work, and one sees each cancel after it. The inventory step cancels the MobEquipment of slot 9.
    @Test
    void takesTheCancelOfAHookBeforeTheRouteAndShowsEachCancelToAHookAfterIt() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        List<String> seenAfter = new CopyOnWriteArrayList<>();
        this.insert(cancelsSlot(1));
        this.insert(new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void after(BoarPacketContext context, boolean fromClient) {
                if (fromClient && context.packet() instanceof MobEquipmentPacket equipment) {
                    seenAfter.add(equipment.getHotbarSlot() + (context.cancelled() ? " cancelled" : ""));
                }
            }
        });

        BoarPacketContext byHook = fromClient(session, player, hold(1));
        assertTrue(byHook.cancelled());
        assertTrue(byHook.cancelStep().startsWith("hook " + BoarPacketOrderTest.class.getName() + "$"), byHook.cancelStep());
        assertTrue(fromClient(session, player, hold(9)).cancelled());
        assertFalse(fromClient(session, player, hold(2)).cancelled());
        assertEquals(List.of("1 cancelled", "9 cancelled", "2"), seenAfter);
        this.assertNothingFailed();
    }

    // The hook tries to cancel the client's MobEquipment of slot 3 and to consume the server's SetTime after Boar's work, when Boar has let both through.
    @Test
    void reportsAHookThatCancelsAfterBoarsWorkAndLetsThePacketThrough() throws Exception {
        this.spawn();
        this.insert(new CancelsAfter());
        this.client.session.get().sendPacket(hold(3));
        this.server.send(new SetTimePacket());
        this.server.send(new Flush());

        BedrockPacket sent;
        do {
            sent = this.server.await();
        } while (!(sent instanceof MobEquipmentPacket equipment && equipment.getHotbarSlot() == 3));
        this.client.await(SetTimePacket.class);
        for (String place : List.of("hook CancelsAfter after MobEquipmentPacket from the client", "hook CancelsAfter after SetTimePacket to the client")) {
            assertInstanceOf(IllegalStateException.class, this.expectFault(place).cause());
        }
        this.assertNothingFailed();
    }

    // The hook cancels the client's MobEquipment of slot 2 before Boar's work and then throws. The inventory step does not run for it, and the checks step does.
    @Test
    void keepsTheCancelOfAHookThatThrowsAfterItAndRunsTheAlwaysSteps() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Seen seen = this.seen(session, player);
        CancelsThenThrows hook = new CancelsThenThrows();
        this.insert(hook);

        BoarPacketContext context = fromClient(session, player, hold(2));
        assertSame(hook.thrown, this.expectFault("hook CancelsThenThrows before MobEquipmentPacket from the client").cause());
        assertTrue(context.cancelled());
        assertEquals("hook CancelsThenThrows", context.cancelStep());
        assertEquals(List.of("MobEquipmentPacket cancelled"), seen.packets);
        assertEquals(0, onLoop(session, () -> player.compensatedInventory.heldItemSlot));
        this.assertNothingFailed();
    }

    @Test
    void reportsACheckThatThrowsOnAPacketTypeWithNoRoute() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        ThrowsAtText check = onLoop(session, () -> {
            ThrowsAtText added = new ThrowsAtText(player);
            player.getCheckHolder().put(ThrowsAtText.class, added);
            return added;
        });

        assertTrue(fromClient(session, player, new TextPacket()).cancelled());
        assertSame(check.thrown, this.expectFault("step checks on TextPacket from the client").cause());
        this.assertNothingFailed();
    }

    @Test
    void dropsAPacketThatACheckCancelledBeforeItThrew() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        CancelsAndThrows check = onLoop(session, () -> {
            CancelsAndThrows added = new CancelsAndThrows(player);
            player.getCheckHolder().put(CancelsAndThrows.class, added);
            return added;
        });

        BoarPacketContext context = fromClient(session, player, hold(1));
        assertSame(check.thrown, this.expectFault("step checks on MobEquipmentPacket from the client").cause());
        assertTrue(context.cancelled());
        assertEquals("checks", context.cancelStep());
        assertEquals("CancelsAndThrows", context.cancelReason());
        this.assertNothingFailed();
    }

    // The recorder, the only hook, is out of the pipeline while the packet goes through it, as in production. The inventory step cancels the MobEquipment of slot 9.
    @Test
    void runsTheRouteOfAPacketWithNoHookInThePipeline() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Seen seen = this.seen(session, player);
        BoarPacketContext context = onLoop(session, () -> {
            Boar.getInstance().getPacketHookRegistry().unregister(RECORDER);
            try {
                BoarPacketContext withoutHooks = new BoarPacketContext(player, hold(9), BoarPacketContext.Sender.CLIENT);
                BoarPipeline.fromClient(withoutHooks);
                return withoutHooks;
            } finally {
                Boar.getInstance().getPacketHookRegistry().register(RECORDER);
            }
        });
        assertTrue(context.cancelled());
        assertEquals("inventory", context.cancelStep());
        assertEquals(List.of("MobEquipmentPacket cancelled"), seen.packets);
        this.assertNothingFailed();
    }

    // A placement against a block that is air in Boar's world is valid, but Boar keeps it from the server with mitigations on.
    @Test
    void dropsAValidClickOnAirOnlyWithMitigationsOn() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        this.giveAndAcknowledge(session, player, 0, this.stones(64, 1));
        Vector3f eyes = this.startGame.getPlayerPosition();
        BoarPacketContext on = fromClient(session, player, this.place(eyes.toInt().add(1, -2, 0), eyes, this.stones(64, 1)));
        assertTrue(on.cancelled());
        assertEquals("valid, but not for the server", on.cancelReason());

        mitigationsOff(session, player);
        assertFalse(fromClient(session, player, this.place(eyes.toInt().add(1, -2, 0), eyes, this.stones(64, 1))).cancelled());
        this.assertNothingFailed();
    }

    // Only the player's own MobEquipment of the inventory container moves the held slot, or is cancelled for a slot past the hotbar.
    @Test
    void takesTheHeldSlotOnlyFromThePlayersOwnInventoryMobEquipment() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        assertFalse(fromClient(session, player, equip(3, PIG_RUNTIME_ID, ContainerId.INVENTORY)).cancelled());
        assertFalse(fromClient(session, player, equip(9, PIG_RUNTIME_ID, ContainerId.INVENTORY)).cancelled());
        assertFalse(fromClient(session, player, equip(4, FakeSpectrumServer.RUNTIME_ID, ContainerId.OFFHAND)).cancelled());
        assertFalse(fromClient(session, player, equip(9, FakeSpectrumServer.RUNTIME_ID, ContainerId.OFFHAND)).cancelled());
        assertEquals(0, onLoop(session, () -> player.compensatedInventory.heldItemSlot));
        this.assertNothingFailed();
    }

    // A close of id -1 closes whatever container is open.
    @Test
    void closesTheOpenContainerOnACloseOfIdMinusOne() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.openInventory(session, player);
        ContainerClosePacket close = new ContainerClosePacket();
        close.setId((byte) -1);
        close.setType(ContainerType.INVENTORY);
        fromClient(session, player, close);
        assertNull(onLoop(session, () -> player.compensatedInventory.openContainer));
        this.assertNothingFailed();
    }

    // The checks see each of these packets after its inventory or vehicle step changed Boar's state.
    @Test
    void runsTheChecksAfterTheInventoryAndVehicleSteps() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.giveAndAcknowledge(session, player, 0, this.stones(64, 1));
        this.driveABoat(session, player);
        this.openInventory(session, player);
        StateSeen seen = this.stateSeen(session, player);
        ItemStackRequestPacket move = new ItemStackRequestPacket();
        move.getRequests().add(new ItemStackRequest(-3, new ItemStackRequestAction[]{new PlaceAction(64, slotData(0, 1), slotData(1, 0))}, new String[0]));
        InteractPacket leave = new InteractPacket();
        leave.setAction(InteractPacket.Action.LEAVE_VEHICLE);
        leave.setRuntimeEntityId(BOAT_RUNTIME_ID);
        leave.setMousePosition(Vector3f.ZERO);
        ContainerClosePacket close = new ContainerClosePacket();
        close.setId((byte) ContainerId.INVENTORY);
        close.setType(ContainerType.INVENTORY);

        for (BedrockPacket packet : List.of(move, hold(2), leave, close)) {
            fromClient(session, player, packet);
        }
        assertEquals(List.of("ItemStackRequestPacket slot1=64", "MobEquipmentPacket held=2", "InteractPacket pendingLeave=true", "ContainerClosePacket open=false"), seen.seen);
        this.assertNothingFailed();
    }

    // The client's MobEquipment of this slot, entity and container.
    private static MobEquipmentPacket equip(int slot, long runtimeId, int container) {
        MobEquipmentPacket equipment = hold(slot);
        equipment.setRuntimeEntityId(runtimeId);
        equipment.setContainerId(container);
        return equipment;
    }

    // The context of a TextPacket, which has no route, is cancelled before it goes into the pipeline.
    @Test
    void runsTheChecksAndKeepsACancelOfTheContextForAPacketTypeWithNoRoute() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        Seen seen = this.seen(session, player);
        BoarPacketContext context = onLoop(session, () -> {
            BoarPacketContext cancelled = new BoarPacketContext(player, new TextPacket(), BoarPacketContext.Sender.CLIENT);
            cancelled.cancel("cancelled by the test");
            BoarPipeline.fromClient(cancelled);
            return cancelled;
        });
        assertTrue(context.cancelled());
        assertNull(context.cancelStep());
        assertEquals("cancelled by the test", context.cancelReason());
        assertEquals(List.of("TextPacket cancelled"), seen.packets);
        this.assertNothingFailed();
    }

    // A hook cancels a TextPacket to the client, which has no route, before Boar's work.
    @Test
    void runsTheChecksOfAPacketTypeWithNoRouteToTheClientThatAHookCancelled() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        SentSeen seen = onLoop(session, () -> {
            SentSeen check = new SentSeen(player);
            player.getCheckHolder().put(SentSeen.class, check);
            return check;
        });
        this.insert(new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void before(BoarPacketContext context, boolean fromClient) {
                if (!fromClient && context.packet() instanceof TextPacket) {
                    context.cancel("cancelled by the test");
                }
            }
        });

        assertTrue(toClient(session, player, new TextPacket()).cancelled());
        assertEquals(List.of("TextPacket"), seen.seen);
        this.assertNothingFailed();
    }

    // Cancels each MobEquipment of this hotbar slot from the client, before Boar's work.
    private static BoarPacketHook cancelsSlot(int slot) {
        return new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void before(BoarPacketContext context, boolean fromClient) {
                if (fromClient && context.packet() instanceof MobEquipmentPacket equipment && equipment.getHotbarSlot() == slot) {
                    context.cancel("cancelled by the test");
                }
            }
        };
    }

    // A check throws at the input of tick 3, in the first step of the input's route.
    @Test
    void dropsAnInputWhoseStepThrowsAndRunsOnlyTheAlwaysStepsAfterItWithMitigationsOn() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        RuntimeException thrown = new IllegalStateException("thrown by the test");
        probeAt(session, player, true, packet -> packet instanceof PlayerAuthInputPacket input && input.getTick() == 3, () -> {
        }, thrown);
        PlayerAuthInputPacket input = authInput();
        input.setTick(3);

        assertEquals(new InputRun(false, false, false, false, false, false, true), this.run(session, player, input));
        Fault fault = this.expectFault("step checks on PlayerAuthInputPacket from the client");
        assertSame(thrown, fault.cause());
        assertEquals(Fault.Action.DROPPED, fault.action());
        assertFalse(fault.serverPacket());
        this.assertNothingFailed();
    }

    // The input of tick 3 runs as the one of tick 2, though a check throws at it.
    @Test
    void passesAnInputWhoseStepThrowsAndRunsEachStepAfterItWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        mitigationsOff(session, player);
        this.run(session, player, authInput());
        PlayerAuthInputPacket second = authInput();
        second.setTick(2);
        InputRun expected = this.run(session, player, second);
        assertTrue(expected.toServer());
        RuntimeException thrown = new IllegalStateException("thrown by the test");
        probeAt(session, player, true, packet -> packet instanceof PlayerAuthInputPacket input && input.getTick() == 3, () -> {
        }, thrown);
        PlayerAuthInputPacket third = authInput();
        third.setTick(3);

        assertEquals(expected, this.run(session, player, third));
        Fault fault = this.expectFault("step checks on PlayerAuthInputPacket from the client");
        assertSame(thrown, fault.cause());
        assertEquals(Fault.Action.NONE, fault.action());
        this.assertNothingFailed();
    }

    // The velocity step queues the record of the knockback before the checks step throws. The knockback of the player itself goes on also with mitigations on, as the client would lose it.
    @Test
    void passesAKnockbackWhoseStepThrowsAndAppliesItsRecordWithMitigationsOn() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        RuntimeException thrown = new IllegalStateException("thrown by the test");
        probeAt(session, player, false, SetEntityMotionPacket.class::isInstance, () -> {
        }, thrown);
        this.server.send(knockback());
        this.server.send(adventure());
        this.server.send(new Flush());

        List<BedrockPacket> toClient = this.toClientUntilLatencyAfter(SetPlayerGameTypePacket.class);
        assertTrue(toClient.stream().anyMatch(SetEntityMotionPacket.class::isInstance), toClient.toString());
        this.answerEach(toClient);
        awaitOnLoop(session, () -> player.actorGameType.gameType == GameType.ADVENTURE);
        assertEquals(0.42F, onLoop(session, () -> player.certainVelocity.getVelocity().y), 1e-6F);
        Fault fault = this.expectFault("step checks on SetEntityMotionPacket to the client");
        assertSame(thrown, fault.cause());
        assertEquals(Fault.Action.STATE_LOST, fault.action());
        assertTrue(fault.serverPacket());
        this.assertNothingFailed();
    }

    @Test
    void passesAKnockbackWhoseStepThrowsAndAppliesItsRecordWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        mitigationsOff(session, player);
        probeAt(session, player, false, SetEntityMotionPacket.class::isInstance, () -> {
        }, new IllegalStateException("thrown by the test"));
        this.server.send(knockback());
        this.server.send(adventure());
        this.server.send(new Flush());

        List<BedrockPacket> toClient = this.toClientUntilLatencyAfter(SetPlayerGameTypePacket.class);
        assertTrue(toClient.stream().anyMatch(SetEntityMotionPacket.class::isInstance), toClient.toString());
        this.answerEach(toClient);
        awaitOnLoop(session, () -> player.actorGameType.gameType == GameType.ADVENTURE);
        assertEquals(0.42F, onLoop(session, () -> player.certainVelocity.getVelocity().y), 1e-6F);
        assertEquals(Fault.Action.NONE, this.expectFault("step checks on SetEntityMotionPacket to the client").action());
        this.assertNothingFailed();
    }

    // The checks step throws before the teleport step, which still queues the teleport's record. The teleport of the player itself goes on also with mitigations on, as the client
    // would lose it, so Boar waits for the client to take it.
    @Test
    void passesATeleportWhoseStepThrowsWithMitigationsOn() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        probeAt(session, player, false, MovePlayerPacket.class::isInstance, () -> {
        }, new IllegalStateException("thrown by the test"));
        this.server.send(this.teleport(0));
        this.server.send(adventure());
        this.server.send(new Flush());

        List<BedrockPacket> toClient = this.toClientUntilLatencyAfter(SetPlayerGameTypePacket.class);
        assertTrue(toClient.stream().anyMatch(MovePlayerPacket.class::isInstance), toClient.toString());
        assertTrue(onLoop(session, () -> player.getTeleportUtil().isTeleporting()));
        this.answerEach(toClient);
        awaitOnLoop(session, () -> player.actorGameType.gameType == GameType.ADVENTURE);
        assertEquals(Fault.Action.STATE_LOST, this.expectFault("step checks on MovePlayerPacket to the client").action());
        this.assertNothingFailed();
    }

    // A check flushes the client's channel in the middle of the knockback's route, after the velocity step queued its record, so the latency packet of that flush carries the record, before the knockback itself.
    @Test
    void sendsARecordWithTheLatencyPacketOfAFlushInTheMiddleOfItsRoute() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        probeAt(session, player, false, SetEntityMotionPacket.class::isInstance, () -> player.getConnection().getChannel().flush(), null);
        this.server.send(knockback());
        this.server.send(new Flush());

        List<BedrockPacket> beforeKnockback = new ArrayList<>();
        for (BedrockPacket packet; !((packet = this.client.received.poll(10, TimeUnit.SECONDS)) instanceof SetEntityMotionPacket); ) {
            assertNotNull(packet, beforeKnockback.toString());
            beforeKnockback.add(packet);
        }
        assertInstanceOf(NetworkStackLatencyPacket.class, beforeKnockback.getLast());
        this.answerEach(beforeKnockback);
        awaitOnLoop(session, () -> player.certainVelocity != null && player.certainVelocity.getVelocity().y == 0.42F);
        this.assertNothingFailed();
    }

    // A check sends Boar's own game type during the route of another entity's motion and then throws. Boar's game type reaches the client, so its record applies.
    @Test
    void appliesTheRecordOfBoarsOwnPacketThatWentOutDuringTheRouteOfADroppedPacket() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        probeAt(session, player, false, SetEntityMotionPacket.class::isInstance, () -> player.getConnection().sendPacket(adventure()), new IllegalStateException("thrown by the test"));
        SetEntityMotionPacket other = knockback();
        other.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID + 100);
        this.server.send(other);
        this.server.send(new Flush());

        List<BedrockPacket> toClient = this.toClientUntilLatencyAfter(SetPlayerGameTypePacket.class);
        assertTrue(toClient.stream().noneMatch(SetEntityMotionPacket.class::isInstance), toClient.toString());
        this.answerEach(toClient);
        awaitOnLoop(session, () -> player.actorGameType.gameType == GameType.ADVENTURE);
        assertEquals(Fault.Action.DROPPED, this.expectFault("step checks on SetEntityMotionPacket to the client").action());
        this.assertNothingFailed();
    }

    // The client cannot do without its StartGame, so a step that throws at it lets it go on and the player joins.
    @Test
    void passesTheStartGameWhenAStepThrowsAtIt() throws Exception {
        Boar.getInstance().getCheckRegistry().register(ThrowsAtStartGame.class, ThrowsAtStartGame::new);
        Session session;
        try {
            session = this.spawn();
        } finally {
            Boar.getInstance().getCheckRegistry().unregister(ThrowsAtStartGame.class);
        }
        assertFalse(onLoop(session, () -> Boar.getInstance().getPlayerManager().get(session).isClosed()));
        Fault fault = this.expectFault("step checks on StartGamePacket to the client");
        assertInstanceOf(IllegalStateException.class, fault.cause());
        assertEquals(Fault.Action.STATE_LOST, fault.action());
        assertTrue(fault.serverPacket());
        this.assertNothingFailed();
    }

    // The checks step throws at the server's teleport of the player, and the teleport step after it still queues the teleport. The teleport goes on to the client, so Boar is teleporting.
    @Test
    void keepsTheTeleportOfAMovePlayerWhoseStepThrows() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.onAStoneFloorPastTheExemptInputs(session);
        probeAt(session, player, false, MovePlayerPacket.class::isInstance, () -> {
        }, new IllegalStateException("thrown by the test"));

        assertFalse(toClient(session, player, this.teleport(0)).cancelled());
        assertEquals(Fault.Action.STATE_LOST, this.expectFault("step checks on MovePlayerPacket to the client").action());
        assertTrue(onLoop(session, () -> player.getTeleportUtil().isTeleporting()));
        this.assertNothingFailed();
    }

    // The client cannot do without the server's change of dimension, which ends in a loading screen, so the checks step that throws at it lets it go on, and the dimension step after it counts the change.
    @Test
    void passesAChangeDimensionWhenAStepThrowsAtIt() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        probeAt(session, player, false, ChangeDimensionPacket.class::isInstance, () -> {
        }, new IllegalStateException("thrown by the test"));

        assertFalse(toClient(session, player, this.nether()).cancelled());
        assertEquals(Fault.Action.STATE_LOST, this.expectFault("step checks on ChangeDimensionPacket to the client").action());
        assertEquals(1, onLoop(session, () -> player.pendingDimensionSwitches));
        this.assertNothingFailed();
    }

    // A packet to the client with no route keeps no state of Boar's, so dropping it for a check that throws would protect nothing.
    @Test
    void passesAPacketWithNoRouteToTheClientWhenACheckThrowsAtIt() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        probeAt(session, player, false, TextPacket.class::isInstance, () -> {
        }, new IllegalStateException("thrown by the test"));

        assertFalse(toClient(session, player, new TextPacket()).cancelled());
        assertEquals(Fault.Action.NONE, this.expectFault("step checks on TextPacket to the client").action());
        this.assertNothingFailed();
    }

    // Boar's spawn views only make it more lenient, so dropping a SetSpawnPosition for a check that throws would protect nothing.
    @Test
    void passesASetSpawnPositionWhenACheckThrowsAtIt() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        probeAt(session, player, false, SetSpawnPositionPacket.class::isInstance, () -> {
        }, new IllegalStateException("thrown by the test"));
        SetSpawnPositionPacket spawn = new SetSpawnPositionPacket();
        spawn.setSpawnType(SetSpawnPositionPacket.Type.PLAYER_SPAWN);
        spawn.setBlockPosition(Vector3i.from(1000, 64, -1000));
        spawn.setSpawnPosition(Vector3i.from(1000, 64, -1000));

        assertFalse(toClient(session, player, spawn).cancelled());
        assertEquals(Fault.Action.NONE, this.expectFault("step checks on SetSpawnPositionPacket to the client").action());
        this.assertNothingFailed();
    }

    // The checks step throws at the server's spawn of a pig, which the entities step added hidden before.
    @Test
    void forgetsTheEntityOfADroppedAddEntity() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        probeAt(session, player, false, AddEntityPacket.class::isInstance, () -> {
        }, new IllegalStateException("thrown by the test"));

        // From the server, since boarium's tracker gives Boar the entity's definition.
        this.server.send(this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID, "minecraft:pig"));
        assertTrue(this.toClientUntilAFence().stream().noneMatch(AddEntityPacket.class::isInstance));
        assertEquals(Fault.Action.DROPPED, this.expectFault("step checks on AddEntityPacket to the client").action());
        assertNull(onLoop(session, () -> player.compensatedWorld.getTrackedEntity(PIG_RUNTIME_ID)));
        assertNull(onLoop(session, () -> player.compensatedWorld.getTrackedEntityByUniqueId(PIG_UNIQUE_ID)));
        this.assertNothingFailed();
    }

    // The checks step throws at the server's block update, after the world step counted the update as on its way to the client, which keeps Boar from resending the block.
    @Test
    void forgetsTheBlockUpdateOfADroppedUpdateBlock() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        probeAt(session, player, false, UpdateBlockPacket.class::isInstance, () -> {
        }, new IllegalStateException("thrown by the test"));
        Vector3i position = this.startGame.getPlayerPosition().toInt().add(0, 3, 0);
        UpdateBlockPacket block = new UpdateBlockPacket();
        block.setBlockPosition(position);
        block.setDefinition(Definitions.ANY_BLOCK.getDefinition(this.stoneRuntimeId));
        block.setDataLayer(0);

        assertTrue(toClient(session, player, block).cancelled());
        assertEquals(Fault.Action.DROPPED, this.expectFault("step checks on UpdateBlockPacket to the client").action());
        assertFalse(onLoop(session, () -> player.ghostBlocks.hasPendingServerUpdate(position)));
        this.assertNothingFailed();
    }

    // The checks step throws at the server's move of a pig, after the entities step took its new position, from which a later delta move fills the fields it leaves out.
    @Test
    void forgetsThePositionOfADroppedMoveEntity() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID, "minecraft:pig"));
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID) != null);
        Vec3 before = onLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getServerPosition().clone());
        List<Float> wireBefore = onLoop(session, () -> wire(player.compensatedWorld.getEntity(PIG_RUNTIME_ID)));
        probeAt(session, player, false, MoveEntityAbsolutePacket.class::isInstance, () -> {
        }, new IllegalStateException("thrown by the test"));
        MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
        move.setRuntimeEntityId(PIG_RUNTIME_ID);
        move.setPosition(this.startGame.getPlayerPosition().add(5, 1, 5));
        move.setRotation(Vector3f.ZERO);

        assertTrue(toClient(session, player, move).cancelled());
        assertEquals(Fault.Action.DROPPED, this.expectFault("step checks on MoveEntityAbsolutePacket to the client").action());
        Vec3 after = onLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getServerPosition().clone());
        assertEquals(List.of(before.x, before.y, before.z), List.of(after.x, after.y, after.z));
        assertEquals(wireBefore, onLoop(session, () -> wire(player.compensatedWorld.getEntity(PIG_RUNTIME_ID))));

        // A move that sends only Y takes X and Z from before the dropped move.
        MoveEntityDeltaPacket up = new MoveEntityDeltaPacket();
        up.setRuntimeEntityId(PIG_RUNTIME_ID);
        up.getFlags().add(MoveEntityDeltaPacket.Flag.HAS_Y);
        up.setY(before.y + 10);
        assertFalse(toClient(session, player, up).cancelled());
        Vec3 moved = onLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getServerPosition().clone());
        assertEquals(List.of(before.x, before.z), List.of(moved.x, moved.z));
        this.assertNothingFailed();
    }

    // A check flushes the client's channel in the middle of the route of a pig's move, so the move's record goes out, and then throws. The client never gets the move, so the record
    // must not apply.
    @Test
    void neverAppliesTheRecordAFlushSentOfAPacketDroppedAfterIt() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.server.send(this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID, "minecraft:pig"));
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID) != null);
        Vec3 before = onLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getAcknowledgedPositionTarget().clone());
        probeAt(session, player, false, MoveEntityAbsolutePacket.class::isInstance, () -> player.getConnection().getChannel().flush(), new IllegalStateException("thrown by the test"));
        MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
        move.setRuntimeEntityId(PIG_RUNTIME_ID);
        move.setPosition(this.startGame.getPlayerPosition().add(5, 1, 5));
        move.setRotation(Vector3f.ZERO);
        this.server.send(move);
        this.server.send(adventure());
        this.server.send(new Flush());

        List<BedrockPacket> toClient = this.toClientUntilLatencyAfter(SetPlayerGameTypePacket.class);
        assertTrue(toClient.stream().noneMatch(MoveEntityAbsolutePacket.class::isInstance), toClient.toString());
        this.answerEach(toClient);
        awaitOnLoop(session, () -> player.actorGameType.gameType == GameType.ADVENTURE);
        Vec3 after = onLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getAcknowledgedPositionTarget().clone());
        assertEquals(List.of(before.x, before.y, before.z), List.of(after.x, after.y, after.z));
        assertEquals(Fault.Action.DROPPED, this.expectFault("step checks on MoveEntityAbsolutePacket to the client").action());
        this.assertNothingFailed();
    }

    // On a stone floor, the server sends the chunk again all air and the checks step throws at it: the client never gets it, so Boar keeps the floor.
    @Test
    void keepsTheChunkTheClientHasWhenItDropsANewOne() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        Vector3i floor = Vector3i.from(chunkX << 4, 0, chunkZ << 4);
        this.sendChunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(session, () -> !player.compensatedWorld.getBlockState(floor, 0).isAir());
        probeAt(session, player, false, LevelChunkPacket.class::isInstance, () -> {
        }, new IllegalStateException("thrown by the test"));
        this.toClientUntilAFence();

        this.server.send(chunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.airRuntimeId)));
        assertTrue(this.toClientUntilAFence().stream().noneMatch(LevelChunkPacket.class::isInstance));
        this.answerTheBatchesSoFar();
        assertEquals(Fault.Action.DROPPED, this.expectFault("step checks on LevelChunkPacket to the client").action());
        assertFalse(onLoop(session, () -> player.compensatedWorld.getBlockState(floor, 0).isAir()));
        this.assertNothingFailed();
    }

    // Two pigs with one runtime ID, the second of which the checks step throws at: the first, which the client has not answered yet, stays Boar's entity of the ID.
    @Test
    void keepsTheEntityThatADroppedAddEntityReplaced() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        probeAt(session, player, false, packet -> packet instanceof AddEntityPacket add && add.getUniqueEntityId() == PIG_UNIQUE_ID - 1, () -> {
        }, new IllegalStateException("thrown by the test"));
        this.server.send(this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID, "minecraft:pig"));
        this.server.send(this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID - 1, "minecraft:pig"));
        this.toClientUntilAFence();
        assertEquals(Fault.Action.DROPPED, this.expectFault("step checks on AddEntityPacket to the client").action());

        assertEquals(PIG_UNIQUE_ID, onLoop(session, () -> player.compensatedWorld.getTrackedEntity(PIG_RUNTIME_ID).getUniqueId()));
        assertSame(onLoop(session, () -> player.compensatedWorld.getTrackedEntity(PIG_RUNTIME_ID)), onLoop(session, () -> player.compensatedWorld.getTrackedEntityByUniqueId(PIG_UNIQUE_ID)));
        assertNull(onLoop(session, () -> player.compensatedWorld.getTrackedEntityByUniqueId(PIG_UNIQUE_ID - 1)));
        this.assertNothingFailed();
    }

    // The checks step throws at the server's spawn of a static seat, which the client then never gets, so Boar keeps no seat as sent.
    @Test
    void forgetsTheStaticSeatOfADroppedSpawn() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        probeAt(session, player, false, AddEntityPacket.class::isInstance, () -> {
        }, new IllegalStateException("thrown by the test"));
        AddEntityPacket seat = this.addEntity(SEAT_RUNTIME_ID, -SEAT_RUNTIME_ID, TestBoar.STATIC_SEAT);
        seat.setPosition(this.startGame.getPlayerPosition());

        assertTrue(toClient(session, player, seat).cancelled());
        assertEquals(Fault.Action.DROPPED, this.expectFault("step checks on AddEntityPacket to the client").action());
        Field sent = StaticSeatTracker.class.getDeclaredField("sentUnique");
        sent.setAccessible(true);
        assertEquals(Map.of(), onLoop(session, () -> sent.get(player.staticSeatTracker)));
        this.assertNothingFailed();
    }

    // The server removes a static seat and the checks step throws at it, so the client keeps the seat, and Boar takes the player's link to it later.
    @Test
    void keepsTheStaticSeatOfADroppedRemoval() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        AddEntityPacket seat = this.addEntity(SEAT_RUNTIME_ID, -SEAT_RUNTIME_ID, TestBoar.STATIC_SEAT);
        seat.setPosition(this.startGame.getPlayerPosition());
        this.server.send(seat);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        probeAt(session, player, false, RemoveEntityPacket.class::isInstance, () -> {
        }, new IllegalStateException("thrown by the test"));
        RemoveEntityPacket remove = new RemoveEntityPacket();
        remove.setUniqueEntityId(-SEAT_RUNTIME_ID);
        this.server.send(remove);
        this.server.send(link(-SEAT_RUNTIME_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());

        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(session, () -> player.staticSeat != null);
        assertEquals(Fault.Action.DROPPED, this.expectFault("step checks on RemoveEntityPacket to the client").action());
        this.assertNothingFailed();
    }

    // boarium sends its own teleport of a transfer whatever Boar decides, so the checks step that throws at it does not drop it.
    @Test
    void passesTheProxysOwnTeleportOfATransferWhenAStepThrowsAtIt() throws Exception {
        FakeSpectrumServer next = this.nextServer();
        try {
            Session session = this.spawn();
            BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
            probeAt(session, player, false, MovePlayerPacket.class::isInstance, () -> {
            }, new IllegalStateException("thrown by the test"));
            session.transfer(next.address()).get(10, TimeUnit.SECONDS);

            assertEquals(Fault.Action.STATE_LOST, this.expectFault("step checks on MovePlayerPacket to the client").action());
            this.assertNothingFailed();
        } finally {
            next.close();
        }
    }

    // Puts a Seen check in the player's checks.
    private Seen seen(Session session, BoarPlayer player) throws Exception {
        return onLoop(session, () -> {
            Seen check = new Seen(player);
            player.getCheckHolder().put(Seen.class, check);
            return check;
        });
    }

    // The packets the client gets up to the first latency packet after a packet of this type, with that latency packet.
    private List<BedrockPacket> toClientUntilLatencyAfter(Class<? extends BedrockPacket> type) throws Exception {
        List<BedrockPacket> toClient = new ArrayList<>();
        boolean after = false;
        while (true) {
            BedrockPacket packet = this.client.received.poll(10, TimeUnit.SECONDS);
            assertNotNull(packet, toClient.toString());
            toClient.add(packet);
            if (after && packet instanceof NetworkStackLatencyPacket latency && latency.isFromServer()) {
                return toClient;
            }
            after |= type.isInstance(packet);
        }
    }

    // Answers the latency packets among these.
    private void answerEach(List<BedrockPacket> packets) throws Exception {
        for (BedrockPacket packet : packets) {
            if (packet instanceof NetworkStackLatencyPacket latency && latency.isFromServer()) {
                this.answer(latency);
            }
        }
    }

    // The position and rotation the server last sent for this entity.
    private static List<Float> wire(EntityCache entity) {
        return List.of(entity.getWireX(), entity.getWireY(), entity.getWireZ(), entity.getWirePitch(), entity.getWireYaw(), entity.getWireHeadYaw());
    }

    // Puts a ProbeAt check in the player's checks.
    private static void probeAt(Session session, BoarPlayer player, boolean fromClient, Predicate<BedrockPacket> at, Runnable first, RuntimeException thrown) throws Exception {
        onLoop(session, () -> player.getCheckHolder().put(ProbeAt.class, new ProbeAt(player, fromClient, at, first, thrown)));
    }

    // The server's knockback of the player, straight up.
    private static SetEntityMotionPacket knockback() {
        SetEntityMotionPacket motion = new SetEntityMotionPacket();
        motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        motion.setMotion(Vector3f.from(0, 0.42, 0));
        return motion;
    }

    private static SetPlayerGameTypePacket adventure() {
        SetPlayerGameTypePacket adventure = new SetPlayerGameTypePacket();
        adventure.setGamemode(GameType.ADVENTURE.ordinal());
        return adventure;
    }

    // Gives this packet to Boar's pipeline as one from the client, on the player's event loop, and does not send it on.
    private static BoarPacketContext fromClient(Session session, BoarPlayer player, BedrockPacket packet) throws Exception {
        return onLoop(session, () -> fromClientOnLoop(player, packet));
    }

    // Gives this packet to Boar's pipeline as one from the client, for a caller on the player's event loop, and does not send it on.
    private static BoarPacketContext fromClientOnLoop(BoarPlayer player, BedrockPacket packet) {
        BoarPacketContext context = new BoarPacketContext(player, packet, BoarPacketContext.Sender.CLIENT);
        BoarPipeline.fromClient(context);
        return context;
    }

    // Gives this packet to Boar's pipeline as one to the client, on the player's event loop, and does not send it on.
    private static BoarPacketContext toClient(Session session, BoarPlayer player, BedrockPacket packet) throws Exception {
        return onLoop(session, () -> toClientOnLoop(player, packet));
    }

    // Gives this packet to Boar's pipeline as one to the client, for a caller on the player's event loop, and does not send it on.
    private static BoarPacketContext toClientOnLoop(BoarPlayer player, BedrockPacket packet) {
        BoarPacketContext context = new BoarPacketContext(player, packet, BoarPacketContext.Sender.SERVER);
        BoarPipeline.fromServer(context);
        return context;
    }

    // A break far out of reach, a CONTINUE_BREAK, which Boar never passes, and a drop. Then the far break alone.
    @Test
    void filtersTheBlockActionsOfAnInputOnlyWithMitigationsOn() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.readItemsOnTheClient();
        Vector3i far = this.startGame.getPlayerPosition().toInt().add(30, -2, 0);
        Vector3i near = this.startGame.getPlayerPosition().toInt().add(1, -2, 0);
        Object[] actions = {PlayerActionType.START_BREAK, far, PlayerActionType.CONTINUE_BREAK, near, PlayerActionType.DROP_ITEM, near};

        PlayerAuthInputPacket filtered = this.forward(blockActions(1, actions));
        assertEquals(List.of(PlayerActionType.DROP_ITEM), filtered.getPlayerActions().stream().map(PlayerBlockActionData::getAction).toList());
        assertTrue(filtered.getInputData().contains(PlayerAuthInputData.PERFORM_BLOCK_ACTIONS));
        PlayerAuthInputPacket emptied = this.forward(blockActions(2, PlayerActionType.START_BREAK, far));
        assertEquals(List.of(), emptied.getPlayerActions());
        assertFalse(emptied.getInputData().contains(PlayerAuthInputData.PERFORM_BLOCK_ACTIONS));

        mitigationsOff(session, player);
        PlayerAuthInputPacket kept = this.forward(blockActions(3, actions));
        assertEquals(List.of(PlayerActionType.START_BREAK, PlayerActionType.CONTINUE_BREAK, PlayerActionType.DROP_ITEM), kept.getPlayerActions().stream().map(PlayerBlockActionData::getAction).toList());
        assertTrue(kept.getInputData().contains(PlayerAuthInputData.PERFORM_BLOCK_ACTIONS));
        this.assertNothingFailed();
    }

    // The break check measures every break, also one at 43, 0, -43, whose coordinates add up to 0, far from the player.
    @Test
    void filtersABreakFarAwayWhoseCoordinatesAddUpToZero() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.readItemsOnTheClient();
        Vector3i far = Vector3i.from(43, 0, -43);
        assertTrue(onLoop(session, () -> player.stateVector.position.distanceTo(new Vec3(far)) > 20));

        PlayerAuthInputPacket emptied = this.forward(blockActions(1, PlayerActionType.START_BREAK, far));
        assertEquals(List.of(), emptied.getPlayerActions());
        assertFalse(emptied.getInputData().contains(PlayerAuthInputData.PERFORM_BLOCK_ACTIONS));
        this.assertNothingFailed();
    }

    @Test
    void flagsButNeitherKicksNorCancelsAPitchPastStraightDownWithMitigationsOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        mitigationsOff(session, player);
        PlayerAuthInputPacket down = authInput();
        down.setRotation(Vector3f.from(100, 0, 0));
        List<String> violations = this.violationsWhile(player, () -> this.forward(down));
        assertEquals(List.of("BadPacketB claimedPitch=100.0, wrappedPitch=90.0"), violations);
        // Not kicked: the next input reaches the server.
        PlayerAuthInputPacket next = authInput();
        next.setTick(2);
        this.forward(next);
        this.assertNothingFailed();
    }

    @Test
    void dropsTheAttackOfATouchClientFacingAwayOnlyWithMitigationsOn() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.addPig(session, 1.5F);
        this.forward(facingAway(1));
        this.client.session.get().sendPacket(this.attack(1));
        this.client.session.get().sendPacket(facingAway(2));
        assertEquals(List.of(), attacks(this.toServerBeforeInput(2)));

        mitigationsOff(session, player);
        this.client.session.get().sendPacket(this.attack(2));
        this.client.session.get().sendPacket(facingAway(3));
        assertEquals(List.of(2), attacks(this.toServerBeforeInput(3)));
        this.assertNothingFailed();
    }

    // The player starts to sprint forward and then lets go of the keys without a STOP_SPRINTING.
    @Test
    void addsAStopSprintingTheClientDidNotSendOnlyWithMitigationsOn() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.forward(sprintingForward(1));
        assertTrue(this.forward(standing(2)).getInputData().contains(PlayerAuthInputData.STOP_SPRINTING));

        mitigationsOff(session, player);
        this.forward(sprintingForward(3));
        assertFalse(this.forward(standing(4)).getInputData().contains(PlayerAuthInputData.STOP_SPRINTING));
        this.assertNothingFailed();
    }

    private static PlayerAuthInputPacket sprintingForward(long tick) {
        PlayerAuthInputPacket input = authInput();
        input.getInputData().add(PlayerAuthInputData.UP);
        input.getInputData().add(PlayerAuthInputData.START_SPRINTING);
        input.setMotion(Vector2f.from(0, 1));
        input.setRawMoveVector(Vector2f.from(0, 1));
        input.setAnalogMoveVector(Vector2f.from(0, 1));
        input.setTick(tick);
        return input;
    }

    private static PlayerAuthInputPacket standing(long tick) {
        PlayerAuthInputPacket input = authInput();
        input.setTick(tick);
        return input;
    }

    // The same player with mitigations off and then on, on a stone floor, past the inputs Boar exempts: a move of 5 blocks, which Boar's prediction flags, and a kick.
    @Test
    void neitherSetsBackNorKicksWithMitigationsOffAndDoesBothWithThemOn() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.onAStoneFloorPastTheExemptInputs(session);
        Vector3f start = this.startGame.getPlayerPosition();

        mitigationsOff(session, player);
        // The setup's inputs hover with no velocity, which Boar flags with mitigations off as with them on, and it reports no flag within its cooldown after the last one.
        onLoop(session, () -> player.tick += 1000);
        PlayerAuthInputPacket[] sent = new PlayerAuthInputPacket[1];
        List<String> off = this.violationsWhile(player, () -> sent[0] = this.sendAndForward(start.add(5, 0, 0), 10));
        assertTrue(off.stream().anyMatch(violation -> violation.startsWith("BaseCheck o: ")), off.toString());
        assertEquals(start.add(5, 0, 0), sent[0].getPosition());
        onLoop(session, () -> {
            player.kick("test kick");
            return null;
        });
        List<BedrockPacket> toClient = this.toClientUntilAFence();
        assertTrue(toClient.stream().noneMatch(packet -> packet instanceof CorrectPlayerMovePredictionPacket || packet instanceof DisconnectPacket), toClient.toString());

        onLoop(session, () -> {
            player.setDisableMitigations(false);
            // Boar does not report a flag within its cooldown after the last one.
            player.tick += 1000;
            // The test's inputs claim no velocity, and Boar kept its own fall, as the claim of none is above it.
            player.stateVector.velocity = Vec3.ZERO.clone();
            return null;
        });
        // Boar took the client's position, where the player now stands.
        this.sendAndForward(onLoop(session, () -> player.stateVector.position.add(0, player.getPlayerYOffset(), 0).toVector3f()), 11);
        List<String> on = this.violationsWhile(player, () -> sent[0] = this.sendAndForward(start.add(10, 0, 0), 12));
        assertTrue(on.stream().anyMatch(violation -> violation.startsWith("BaseCheck o: ")), on.toString());
        assertNotEquals(start.add(10, 0, 0), sent[0].getPosition());
        toClient = this.toClientUntilAFence();
        assertTrue(toClient.stream().anyMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        onLoop(session, () -> {
            player.kick("test kick");
            return null;
        });
        assertTrue(this.client.await(DisconnectPacket.class).getKickMessage().endsWith("test kick"));
        this.assertNothingFailed();
    }

    // A set-back also sends the client the blocks at the player's feet, once the chunk there is older than the 200 ticks Boar waits for after a chunk loads.
    @Test
    void sendsTheBlocksAtTheFeetWithASetBack() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.onAStoneFloorPastTheExemptInputs(session);
        onLoop(session, () -> {
            player.tick += 1000;
            return null;
        });
        this.toClientUntilAFence();
        List<String> violations = this.violationsWhile(player, () -> this.sendAndForward(this.startGame.getPlayerPosition().add(5, 0, 0), 4));
        assertTrue(violations.stream().anyMatch(violation -> violation.startsWith("BaseCheck o: ")), violations.toString());
        Vector3i feet = onLoop(session, () -> player.stateVector.position.toVector3i());
        List<BedrockPacket> toClient = this.toClientUntilAFence();
        assertTrue(toClient.stream().anyMatch(CorrectPlayerMovePredictionPacket.class::isInstance), toClient.toString());
        assertTrue(toClient.stream().anyMatch(packet -> packet instanceof UpdateBlockPacket update && update.getBlockPosition().equals(feet)), toClient.toString());
        this.assertNothingFailed();
    }

    // The player sits on a static seat and the client claims a place half a block next to it, with mitigations on and then off.
    @Test
    void holdsThePlayerOnItsStaticSeatOnlyWithMitigationsOn() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.onAStoneFloorPastTheExemptInputs(session);
        Vector3f seat = onLoop(session, () -> player.stateVector.position.add(0, player.getPlayerYOffset(), 0).toVector3f());
        AddEntityPacket seatActor = this.addEntity(50, -50, TestBoar.STATIC_SEAT);
        seatActor.setPosition(seat);
        seatActor.getEntityLinks().add(new EntityLinkData(-50, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.RIDER, false, false));
        this.server.send(seatActor);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(session, () -> player.staticSeat != null);
        Vector3f beside = seat.add(0.5F, 0, 0);

        assertClose(seat, this.sendAndForward(beside, 10).getPosition());
        assertClose(seat, onLoop(session, () -> player.stateVector.position.add(0, player.getPlayerYOffset(), 0).toVector3f()));
        mitigationsOff(session, player);
        assertClose(beside, this.sendAndForward(beside, 11).getPosition());
        assertClose(beside, onLoop(session, () -> player.stateVector.position.add(0, player.getPlayerYOffset(), 0).toVector3f()));
        this.assertNothingFailed();
    }

    private static void assertClose(Vector3f expected, Vector3f actual) {
        assertTrue(expected.distance(actual) < 1e-4F, "expected " + expected + ", got " + actual);
    }

    // A collision retry that Boar refuses leaves the player as the first run left it: the same tick ends the same with the retry off and on. The client's last position is nearer a wall than Boar's and reaches into water, so the retry from there hits the wall and touches the water, and the first run does neither. The client claims no horizontal collision, so Boar refuses the retry.
    @Test
    void leavesThePlayerAsTheFirstRunLeftItWhenItRefusesACollisionRetry() throws Exception {
        String firstRun = this.walkAtAWall(false);
        this.tearDown();
        this.setUp();
        String refusedRetry = this.walkAtAWall(true);
        assertEquals(firstRun, refusedRetry);
    }

    // The player falls beside a wall, and the client's last position is nearer the wall than Boar's, so in this tick the client hits the wall and Boar's own run does not.
    // The client claims that collision and the fall from Boar's start velocity. Boar runs the tick again from the client's position, keeps that run and ends where the client is.
    @Test
    void keepsACollisionRetryThatFindsTheCollisionTheClientClaims() throws Exception {
        float maxOffset = Boar.getConfig().retryMaxOffset();
        boolean debug = Boar.getConfig().debugMode();
        float alertThreshold = Boar.getConfig().alertThreshold();
        float driftAmount = Boar.getConfig().positionDriftAmount();
        Boar.getConfig().setRetryMaxOffset(0.5F);
        Boar.getConfig().setDebugMode(true);
        try {
            Session session = this.spawn();
            BoarPlayer player = this.inSurvival(session);
            this.readItemsOnTheClient();
            int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
            int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
            this.sendChunk(chunkX, chunkZ, this.wallAndWater());
            awaitOnLoop(session, () -> player.compensatedWorld.getChunk(chunkX, chunkZ) != null);
            // In the air, away from the water: the player's box ends 0.35 blocks before the wall at X 12, whose top is at Y 3.
            Vec3 feet = new Vec3((chunkX << 4) + 11.35F, 2, (chunkZ << 4) + 4.5F);
            float yOffset = this.settleAt(session, player, feet);
            // Below the alert threshold and with no drift, Boar keeps its own position. The box of a client 0.34 blocks further on X ends 0.01 blocks from the wall.
            Boar.getConfig().setAlertThreshold(1);
            Boar.getConfig().setPositionDriftAmount(0);
            this.forward(inTheAir(feet.add(0.34F, yOffset, 0), Vector2f.ZERO, false, 4));
            Boar.getConfig().setAlertThreshold(alertThreshold);
            Boar.getConfig().setPositionDriftAmount(driftAmount);

            // Forward, which is +X at yaw -90: the client's box stops at the wall, and it falls by Boar's start velocity.
            float fall = onLoop(session, () -> player.stateVector.velocity.y);
            Vec3 claimed = new Vec3(feet.x + 0.35F, feet.y + fall, feet.z);
            int logStart = this.logged.size();
            this.forward(inTheAir(claimed.add(0, yOffset, 0), Vector2f.from(0, 1), true, 5));
            String log;
            synchronized (this.logged) {
                log = this.logged.toString(StandardCharsets.UTF_8).substring(logStart);
            }
            assertTrue(log.contains("collision retry passed") && log.contains("first=Outcome[collidedX=false") && log.contains("retry=Outcome[collidedX=true"), log);
            Vec3 position = onLoop(session, () -> player.stateVector.position.clone());
            assertTrue(position.distanceTo(claimed) < 1e-4F, "expected " + claimed + ", got " + position);
        } finally {
            Boar.getConfig().setRetryMaxOffset(maxOffset);
            Boar.getConfig().setDebugMode(debug);
            Boar.getConfig().setAlertThreshold(alertThreshold);
            Boar.getConfig().setPositionDriftAmount(driftAmount);
        }
        this.assertNothingFailed();
    }

    // An input at yaw -90 that claims these eyes in the air, with a horizontal collision or not, and this move vector.
    private static PlayerAuthInputPacket inTheAir(Vec3 eyes, Vector2f move, boolean horizontal, long tick) {
        PlayerAuthInputPacket input = claimAt(eyes, move, tick);
        input.getInputData().remove(PlayerAuthInputData.VERTICAL_COLLISION);
        if (horizontal) {
            input.getInputData().add(PlayerAuthInputData.HORIZONTAL_COLLISION);
        }
        return input;
    }

    // Walks the player one tick at a wall, from behind where the client was, and returns the state that MovementSnapshotComponent restores.
    private String walkAtAWall(boolean retry) throws Exception {
        float maxOffset = Boar.getConfig().retryMaxOffset();
        boolean debug = Boar.getConfig().debugMode();
        float alertThreshold = Boar.getConfig().alertThreshold();
        float driftAmount = Boar.getConfig().positionDriftAmount();
        Boar.getConfig().setRetryMaxOffset(retry ? 0.5F : 0);
        Boar.getConfig().setDebugMode(true);
        try {
            Session session = this.spawn();
            BoarPlayer player = this.inSurvival(session);
            this.readItemsOnTheClient();
            int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
            int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
            this.sendChunk(chunkX, chunkZ, this.wallAndWater());
            awaitOnLoop(session, () -> player.compensatedWorld.getChunk(chunkX, chunkZ) != null);
            // The player's box ends 0.35 blocks before the wall at X 12, and 0.1 blocks before the water at Z 9.
            Vec3 feet = new Vec3((chunkX << 4) + 11.35F, 1, (chunkZ << 4) + 8.6F);
            float yOffset = this.settleAt(session, player, feet);
            // Below the alert threshold and with no drift, Boar keeps its own position and sends no correction. The box of a client 0.34 blocks further on X ends 0.01 blocks from the wall, less than the first step from standing, and 0.45 blocks further on Z its eyes are in the water.
            Boar.getConfig().setAlertThreshold(1);
            Boar.getConfig().setPositionDriftAmount(0);
            this.forward(claimAt(feet.add(0.34F, yOffset, 0.45F), Vector2f.ZERO, 4));
            Boar.getConfig().setAlertThreshold(alertThreshold);
            Boar.getConfig().setPositionDriftAmount(driftAmount);

            int logStart = this.logged.size();
            // Forward, which is +X at yaw -90, to the wall.
            this.forward(claimAt(feet.add(0.35F, yOffset, 0.45F), Vector2f.from(0, 1), 5));
            String log;
            synchronized (this.logged) {
                log = this.logged.toString(StandardCharsets.UTF_8).substring(logStart);
            }
            if (retry) {
                assertTrue(log.contains("collision retry failed reason=client-flags-differ") && log.contains("first=Outcome[collidedX=false") && log.contains("retry=Outcome[collidedX=true"), log);
            } else {
                assertFalse(log.contains("collision retry"), log);
            }
            return onLoop(session, () -> restoredState(player));
        } finally {
            Boar.getConfig().setRetryMaxOffset(maxOffset);
            Boar.getConfig().setDebugMode(debug);
            Boar.getConfig().setAlertThreshold(alertThreshold);
            Boar.getConfig().setPositionDriftAmount(driftAmount);
        }
    }

    // Puts the player at these feet past the inputs Boar exempts, at tick 100, and settles it there with inputs 1 to 3 with mitigations off. Returns its eye height.
    private float settleAt(Session session, BoarPlayer player, Vec3 feet) throws Exception {
        onLoop(session, () -> {
            player.sinceLoadingScreen = 10;
            player.tick = 100;
            player.setDisableMitigations(true);
            player.setPos(feet.clone());
            player.stateVector.velocity = Vec3.ZERO.clone();
            return null;
        });
        creditTimer(session, player);
        float yOffset = onLoop(session, player::getPlayerYOffset);
        for (long tick = 1; tick <= 3; tick++) {
            this.forward(claimAt(feet.add(0, yOffset, 0), Vector2f.ZERO, tick));
        }
        onLoop(session, () -> {
            player.setDisableMitigations(false);
            return null;
        });
        return yOffset;
    }

    // An input at yaw -90 that claims these eyes on the ground, with no horizontal collision, and this move vector.
    private static PlayerAuthInputPacket claimAt(Vec3 eyes, Vector2f move, long tick) {
        PlayerAuthInputPacket input = authInput();
        input.setRotation(Vector3f.from(0, -90, -90));
        input.setPosition(eyes.toVector3f());
        input.setMotion(move);
        input.setRawMoveVector(move);
        input.setAnalogMoveVector(move);
        if (move.getY() > 0) {
            input.getInputData().add(PlayerAuthInputData.UP);
        }
        input.getInputData().add(PlayerAuthInputData.VERTICAL_COLLISION);
        input.setTick(tick);
        return input;
    }

    // A sub-chunk at Y 0 to 15 with stone at Y 0, a wall of stone at X 12 at Y 1 and 2, water at X 11 Z 9 at Y 1 and 2, and air elsewhere.
    private ByteBuf wallAndWater() {
        ByteBuf data = Unpooled.buffer();
        data.writeByte(9).writeByte(1).writeByte(0);
        // Four bits per block, eight blocks to a word. Blocks are indexed x << 8 | z << 4 | y.
        data.writeByte(4 << 1 | 1);
        for (int word = 0; word < 4096 / 8; word++) {
            int value = 0;
            for (int i = 0; i < 8; i++) {
                int block = word * 8 + i;
                int x = block >> 8, z = (block >> 4) & 15, y = block & 15;
                int paletteIndex = y == 0 || x == 12 && y <= 2 ? 1 : x == 11 && z == 9 && y <= 2 ? 2 : 0;
                value |= paletteIndex << (i * 4);
            }
            data.writeIntLE(value);
        }
        VarInts.writeInt(data, 3);
        VarInts.writeInt(data, this.airRuntimeId);
        VarInts.writeInt(data, this.stoneRuntimeId);
        VarInts.writeInt(data, this.table().firstIndex("minecraft:water"));
        return data;
    }

    // Each value that MovementSnapshotComponent extracts and restores.
    private static String restoredState(BoarPlayer player) {
        HorizontalCollisionFlagComponent horizontal = player.entityContext.tryGetComponent(HorizontalCollisionFlagComponent.TYPE);
        return String.join("\n",
                "position=" + vec(player.stateVector.position) + " prevPosition=" + vec(player.stateVector.prevPosition) + " box=" + player.aabbShape.boundingBox + " nativeOriginY=" + player.nativeOriginY,
                "velocity=" + vec(player.stateVector.velocity) + " lastTickFinalVelocity=" + vec(player.lastTickFinalVelocity) + " certainVelocity=" + (player.certainVelocity == null ? null : vec(player.certainVelocity.getVelocity()))
                        + " best=" + player.bestPossibility.getType() + " " + vec(player.bestPossibility.getVelocity()),
                "beforeCollision=" + vec(player.beforeCollision) + " afterCollision=" + vec(player.afterCollision) + " edgeBackedOff=" + player.edgeBackedOffX + "," + player.edgeBackedOffZ,
                "onGround=" + player.entityContext.hasComponent(OnGroundFlagComponent.TYPE) + " horizontal=" + (horizontal == null ? "none" : horizontal.x + "," + horizontal.z)
                        + " vertical=" + player.entityContext.hasComponent(VerticalCollisionFlagComponent.TYPE),
                "depenetration=" + player.depenetration.flags() + " " + player.depenetration.lastPenetrationSum() + " " + player.depenetration.oneWayBoxes() + " " + vec(player.depenetration.maxPushOut(null)),
                "stuckSpeedMultiplier=" + vec(player.blockMovementSlowdownMultiplier.stuckSpeedMultiplier),
                "touchingWater=" + player.entityContext.hasComponent(WasInWaterFlagComponent.TYPE) + " headInWater=" + player.entityContext.hasComponent(ActorHeadInWaterFlagComponent.TYPE)
                        + " fluid=" + player.selectedFluid + " " + player.fluidHeight,
                "inBlockState=" + (player.inBlockState == null ? null : player.inBlockState.block()) + " onPos=" + player.cachedOnPos,
                "prevUsingItem=" + player.prevUsingItemFlag + " lastItemUseStateChange=" + player.lastItemUseStateChangeTick,
                "riptide=" + player.dirtyRiptide + "," + player.thisTickSpinAttack + "," + player.spinAttackTicks + "," + player.riptideItem,
                "flags=" + player.actorDataFlag.cloneFlags());
    }

    private static String vec(Vec3 vec) {
        return vec.x + "," + vec.y + "," + vec.z;
    }

    // The player takes over a boat that the server moved 1.2 blocks along X. Boar starts the first control at the last move, and the client claims the boat 0.6 blocks back on that path, which the client may still have shown. Boar runs the tick again from there and keeps that run.
    @Test
    void keepsATakeoverRunFromAnEarlierPointOfTheBoatsPath() throws Exception {
        TakeoverEnd end = this.takeABoatOver(0.6F);
        assertTrue(end.log().contains("boat takeover uncertainty: accepted"), end.log());
        assertEquals(List.of(end.claim().x, end.claim().y, end.claim().z), List.of(end.position().x, end.position().y, end.position().z));
    }

    // The same takeover, with the client's boat where Boar starts it. The last try, from the center of the path, misses the claim, and Boar puts back its own run.
    @Test
    void putsBackItsOwnRunWhenNoTakeoverRunReachesTheClaim() throws Exception {
        TakeoverEnd end = this.takeABoatOver(0);
        assertTrue(end.log().contains("boat takeover uncertainty: center-candidate") && end.log().contains("boat takeover uncertainty: declined-replay"), end.log());
        assertEquals(List.of(end.claim().x, end.claim().y, end.claim().z), List.of(end.position().x, end.position().y, end.position().z));
        assertEquals(List.of(0.0F, -0.0392F, 0.0F, 90.0F), List.of(end.velocity().x, end.velocity().y, end.velocity().z, end.yaw()));
    }

    // Takeovers whose claimed yaw is not the boat's. Boar may run the tick again turned to the client's yaw or shifted along the path, each time from the same start. It ends at the claim if it keeps the last run, else back at that start.
    @ParameterizedTest
    @CsvSource({"0.6, 60", "0.6, 120", "0.3, 80", "1.2, 100", "0, 45", "-0.4, 135"})
    void runsATurnedTakeoverAgainFromTheSameStart(float back, float yaw) throws Exception {
        TakeoverEnd end = this.takeABoatOver(back, yaw);
        String prefix = ": boat takeover uncertainty: ";
        List<String> decisions = end.log().lines().filter(line -> line.contains(prefix)).map(line -> line.substring(line.indexOf(prefix) + prefix.length())).toList();
        List<MatchResult> starts = Pattern.compile(": \\[movement-debug] boat: first control start pose position=(Vec3\\(.*?\\)) .* yaw=(\\S+) angularVelocity=").matcher(end.log()).results().toList();
        assertEquals(1, starts.size(), end.log());
        MatchResult start = starts.getFirst();
        float startYaw = Float.parseFloat(start.group(2));
        assertFalse(decisions.isEmpty(), end.log());
        // In the air with no input, the boat does not turn, and its velocity after the tick depends neither on where it starts nor on its yaw. So every run from the same start ends with the velocity Boar keeps, at the start yaw plus its own yaw shift.
        float velocityError = end.velocity().distanceTo(end.claimDelta());
        decisions.stream().filter(line -> line.startsWith("accepted ") || line.startsWith("declined-replay ")).forEach(line -> {
            Matcher run = Pattern.compile(" velocityError=(\\S+) yawShift=(\\S+) yawError=(\\S+) ").matcher(line);
            assertTrue(run.find(), line);
            assertEquals(velocityError, Float.parseFloat(run.group(1)), 1.0E-6F, end.log());
            assertEquals(Math.abs(MathUtil.wrapDegrees(yaw - (startYaw + Float.parseFloat(run.group(2))))), Float.parseFloat(run.group(3)), 1.0E-3F, end.log());
        });
        String last = decisions.getLast();
        if (last.startsWith("accepted ")) {
            Matcher shift = Pattern.compile(" yawShift=(\\S+) ").matcher(last);
            assertTrue(shift.find(), last);
            assertEquals(end.claim().toString(), end.position().toString(), end.log());
            assertEquals(startYaw + Float.parseFloat(shift.group(1)), end.yaw(), 1.0E-3F, end.log());
        } else {
            assertEquals(start.group(1), end.position().toString(), end.log());
            assertEquals(startYaw, end.yaw(), 1.0E-3F, end.log());
        }
    }

    private record TakeoverEnd(String log, Vec3 claim, Vec3 claimDelta, Vec3 position, Vec3 velocity, float yaw) {
    }

    // The server moves a boat in the air 1.2 blocks along X in two moves and turns it to yaw 90. The player stands on a stone floor and sends inputs 50 ms apart without answering latency, so the path stays in the set of places the client may show. The server then makes the player the boat's driver, and the client claims the boat this far back on the path on the first control input.
    private TakeoverEnd takeABoatOver(float back) throws Exception {
        return this.takeABoatOver(back, 90);
    }

    // As above, at this yaw.
    private TakeoverEnd takeABoatOver(float back, float yaw) throws Exception {
        boolean debug = Boar.getConfig().debugMode();
        Boar.getConfig().setDebugMode(true);
        try {
            Session session = this.spawn();
            BoarPlayer player = this.inSurvival(session);
            this.readItemsOnTheClient();
            int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
            int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
            this.sendChunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
            awaitOnLoop(session, () -> player.compensatedWorld.getChunk(chunkX, chunkZ) != null);
            Vec3 feet = new Vec3((chunkX << 4) + 8.5F, 1, (chunkZ << 4) + 8.5F);
            float yOffset = this.settleAt(session, player, feet);
            long tick = 4;

            Vector3f boatAt = Vector3f.from(feet.x + 1.5F, 3, feet.z);
            AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
            boat.setPosition(boatAt);
            this.server.send(boat);
            this.server.send(new Flush());
            this.answerLatencyAfter(AddEntityPacket.class);
            awaitOnLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID) != null);
            // Yaws of 45 and 90 degrees are whole steps of the wire's byte angles.
            for (int i = 1; i <= 2; i++) {
                MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
                move.setRuntimeEntityId(BOAT_RUNTIME_ID);
                move.setPosition(boatAt.add(i * 0.6F, 0, 0));
                move.setRotation(Vector3f.from(0, i * 45, i * 45));
                this.server.send(move);
                this.server.send(new Flush());
                this.answerLatencyAfter(MoveEntityAbsolutePacket.class);
                this.forward(claimAt(feet.add(0, yOffset, 0), Vector2f.ZERO, tick++));
            }
            for (int i = 0; i < 6; i++) {
                Thread.sleep(50);
                this.forward(claimAt(feet.add(0, yOffset, 0), Vector2f.ZERO, tick++));
            }
            this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityLinkPacket.class);
            awaitOnLoop(session, () -> player.getVehicleData() != null);

            int logStart = this.logged.size();
            // The boat's position in the input is where the server put the boat.
            Vector3f claimed = boatAt.add(1.2F - back, 0, 0);
            PlayerAuthInputPacket drive = authInput();
            drive.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
            drive.setPredictedVehicle(BOAT_UNIQUE_ID);
            drive.setVehicleRotation(Vector2f.from(0, yaw));
            drive.setPosition(claimed);
            drive.setTick(tick);
            this.forward(drive);
            String log;
            synchronized (this.logged) {
                log = this.logged.toString(StandardCharsets.UTF_8).substring(logStart);
            }
            return onLoop(session, () -> new TakeoverEnd(log, player.claim.position().clone(), player.claim.delta().clone(), player.judged().position().clone(), player.judged().velocity().clone(), player.getVehicleData().actorRotation.yaw));
        } finally {
            Boar.getConfig().setDebugMode(debug);
        }
    }

    // The player slides over the top of a boat it drove, and the server lowers the boat by 0.05 blocks. The client still shows the boat at its old height and stays on the old top. Boar runs the tick again with the boat's top there (BoatTopRetry) and keeps that run.
    @Test
    void keepsABoatTopRetryOnTheTopTheClientStillShows() throws Exception {
        BoatTopEnd end = this.standOnALoweredBoat(true);
        assertTrue(end.retries().stream().anyMatch(line -> line.contains("kept=true") && shift(line) > 0.001F), end.retries().toString());
        assertTrue(end.retries().stream().noneMatch(line -> line.contains("kept=false") && shift(line) > 0.001F), end.retries().toString());
        assertEquals(Collections.nCopies(end.ys().size(), end.claimedY()), end.ys());
    }

    // The same, with a claim that has no speed. No run with the boat moved ends at the claim, so Boar puts back its own run and lowers the player with its own top.
    @Test
    void putsBackItsOwnRunWhenNoBoatTopRetryReachesTheClaim() throws Exception {
        BoatTopEnd end = this.standOnALoweredBoat(false);
        assertTrue(end.retries().stream().anyMatch(line -> shift(line) > 0.001F), end.retries().toString());
        assertTrue(end.retries().stream().noneMatch(line -> line.contains("kept=true")), end.retries().toString());
        assertTrue(end.ys().getLast() < end.claimedY() - 0.04F, end.ys().toString());
    }

    private record BoatTopEnd(List<String> retries, List<Float> ys, float claimedY) {
    }

    private static float shift(String retry) {
        Matcher shift = Pattern.compile("shift=(\\S+)").matcher(retry);
        return shift.find() ? Float.parseFloat(shift.group(1)) : 0;
    }

    // The player drives a boat that rests on a stone floor and leaves it. The server teleports the player onto the boat's top, pushes it along X, and then lowers the boat by 0.05 blocks. The client sends inputs 50 ms apart without answering latency, so the old height stays in the set of heights the client may show. Each input claims that the player slid on over the old top, with the speed left after the ground's friction, or with no speed. Returns Boar's boat top retries and the player's height after each of those inputs.
    private BoatTopEnd standOnALoweredBoat(boolean withSpeed) throws Exception {
        boolean debug = Boar.getConfig().debugMode();
        float alertThreshold = Boar.getConfig().alertThreshold();
        Boar.getConfig().setDebugMode(true);
        try {
            Session session = this.spawn();
            BoarPlayer player = this.inSurvival(session);
            this.readItemsOnTheClient();
            int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
            int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
            this.sendChunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
            awaitOnLoop(session, () -> player.compensatedWorld.getChunk(chunkX, chunkZ) != null);
            Vec3 feet = new Vec3((chunkX << 4) + 8.5F, 1, (chunkZ << 4) + 8.5F);
            float yOffset = this.settleAt(session, player, feet);
            long tick = 4;

            // The boat's box is 0.375 blocks below its position, so it rests on the floor, and its top is at 1.575.
            Vector3f boatAt = Vector3f.from(feet.x + 1.5F, 1.375F, feet.z);
            AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
            boat.setPosition(boatAt);
            boat.getMetadata().setFlag(EntityFlag.COLLIDABLE, true);
            this.server.send(boat);
            this.server.send(new Flush());
            this.answerLatencyAfter(AddEntityPacket.class);
            awaitOnLoop(session, () -> player.compensatedWorld.getEntity(BOAT_RUNTIME_ID) != null);
            this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityLinkPacket.class);
            awaitOnLoop(session, () -> player.getVehicleData() != null);
            for (int i = 0; i < 3; i++) {
                PlayerAuthInputPacket drive = authInput();
                drive.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
                drive.setPredictedVehicle(BOAT_UNIQUE_ID);
                drive.setVehicleRotation(Vector2f.ZERO);
                drive.setPosition(boatAt);
                drive.setTick(tick++);
                this.forward(drive);
            }
            this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.REMOVE));
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityLinkPacket.class);
            Vec3 top = new Vec3(boatAt.getX(), 1.575F + yOffset, boatAt.getZ());
            this.forward(claimAt(top, Vector2f.ZERO, tick++));
            MovePlayerPacket onTop = new MovePlayerPacket();
            onTop.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
            onTop.setPosition(top.toVector3f());
            onTop.setRotation(Vector3f.ZERO);
            onTop.setMode(MovePlayerPacket.Mode.TELEPORT);
            onTop.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
            this.server.send(onTop);
            this.server.send(new Flush());
            this.answerLatencyAfter(MovePlayerPacket.class);
            PlayerAuthInputPacket handle = claimAt(top, Vector2f.ZERO, tick++);
            handle.getInputData().add(PlayerAuthInputData.HANDLE_TELEPORT);
            this.forward(handle);
            // Below the alert threshold Boar sends no correction, so it keeps its own run when it puts it back.
            Boar.getConfig().setAlertThreshold(1);
            for (int i = 0; i < 3; i++) {
                creditTimer(session, player);
                this.forward(claimAt(top, Vector2f.ZERO, tick++));
            }
            SetEntityMotionPacket push = new SetEntityMotionPacket();
            push.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
            push.setMotion(Vector3f.from(0.25F, 0, 0));
            this.server.send(push);
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityMotionPacket.class);
            creditTimer(session, player);
            this.forward(claimAt(top, Vector2f.ZERO, tick++));

            MoveEntityAbsolutePacket down = new MoveEntityAbsolutePacket();
            down.setRuntimeEntityId(BOAT_RUNTIME_ID);
            down.setPosition(boatAt.sub(0, 0.05F, 0));
            down.setRotation(Vector3f.ZERO);
            this.server.send(down);
            this.server.send(new Flush());
            this.answerLatencyAfter(MoveEntityAbsolutePacket.class);
            List<String> retries = new ArrayList<>();
            List<Float> ys = new ArrayList<>();
            // The client shows a move up to 800 ms late, the later the further apart the server's moves came, so Boar's own boat is surely down only after a second.
            for (int i = 0; i < (withSpeed ? 8 : 24); i++) {
                Thread.sleep(50);
                creditTimer(session, player);
                // Boar retries the boat's top only while the last 40 inputs came about evenly, which a slow machine may not give it.
                onLoop(session, () -> {
                    long now = System.nanoTime();
                    for (int ago = 39; ago >= 0; ago--) {
                        player.followerArrivalClock.observe(now - TimeUnit.MILLISECONDS.toNanos(50L * ago), player.tick - ago);
                    }
                    return null;
                });
                int logStart = this.logged.size();
                // With no input, the tick moves the player by its speed, and the ground's friction (0.6 times 0.91) then slows it.
                Vec3[] state = onLoop(session, () -> new Vec3[]{player.stateVector.position.clone(), player.stateVector.velocity.clone()});
                PlayerAuthInputPacket slide = claimAt(new Vec3(state[0].x + state[1].x, top.y, state[0].z + state[1].z), Vector2f.ZERO, tick++);
                slide.setDelta(withSpeed ? Vector3f.from(state[1].x * 0.546F, -0.0784F, state[1].z * 0.546F) : Vector3f.ZERO);
                this.forward(slide);
                String log;
                synchronized (this.logged) {
                    log = this.logged.toString(StandardCharsets.UTF_8).substring(logStart);
                }
                for (String line : log.split("\\R")) {
                    if (line.contains("boat top retry")) {
                        retries.add(line.substring(line.indexOf("boat top retry")));
                    }
                }
                ys.add(onLoop(session, () -> player.stateVector.position.y));
            }
            return new BoatTopEnd(retries, ys, onLoop(session, () -> player.claim.position().y));
        } finally {
            Boar.getConfig().setDebugMode(debug);
            Boar.getConfig().setAlertThreshold(alertThreshold);
        }
    }

    // Has the server put the player in survival on a stone floor, and settles it there with three inputs with mitigations off, so that a flag of those inputs sets nothing back.
    private BoarPlayer onAStoneFloorPastTheExemptInputs(Session session) throws Exception {
        BoarPlayer player = this.inSurvival(session);
        this.readItemsOnTheClient();
        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        this.sendChunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(session, () -> player.compensatedWorld.getChunk(chunkX, chunkZ) != null);
        onLoop(session, () -> {
            // Past the inputs Boar exempts after a loading screen
            player.sinceLoadingScreen = 10;
            // Boar's prediction flags nothing before tick 10.
            player.tick = 100;
            player.setDisableMitigations(true);
            return null;
        });
        creditTimer(session, player);
        for (int tick = 1; tick <= 3; tick++) {
            this.sendAndForward(onLoop(session, () -> player.stateVector.position.add(0, player.getPlayerYOffset(), 0).toVector3f()), tick);
        }
        onLoop(session, () -> {
            player.setDisableMitigations(false);
            return null;
        });
        return player;
    }

    // Each server packet that Boar makes a record for reaches the client before the latency packet that applies the record.
    @Test
    void passesEachServerPacketItRecordsToTheClientBeforeItsLatencyPacket() throws Exception {
        this.spawn();
        SetPlayerGameTypePacket creative = new SetPlayerGameTypePacket();
        creative.setGamemode(GameType.CREATIVE.ordinal());
        MobEffectPacket jumpBoost = new MobEffectPacket();
        jumpBoost.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        jumpBoost.setEvent(MobEffectPacket.Event.ADD);
        jumpBoost.setEffectId(8);
        jumpBoost.setAmplifier(1);
        jumpBoost.setDuration(200);
        SetEntityMotionPacket motion = new SetEntityMotionPacket();
        motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        motion.setMotion(Vector3f.from(0, 0.42, 0));
        List<BedrockPacket> batch = List.of(creative, jumpBoost, motion, onFire(), speed(0.2F), this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID, "minecraft:pig"));
        for (BedrockPacket packet : batch) {
            this.server.send(packet);
        }
        this.server.send(new Flush());

        // From the batch's first packet up to the next latency packet.
        List<Class<?>> beforeLatency = new ArrayList<>();
        while (true) {
            BedrockPacket packet = this.client.received.poll(10, TimeUnit.SECONDS);
            assertNotNull(packet, beforeLatency.toString());
            if (packet instanceof NetworkStackLatencyPacket latency) {
                if (latency.isFromServer() && !beforeLatency.isEmpty()) {
                    break;
                }
            } else if (!beforeLatency.isEmpty() || packet instanceof SetPlayerGameTypePacket) {
                beforeLatency.add(packet.getClass());
            }
        }
        assertEquals(batch.stream().map(Object::getClass).toList(), beforeLatency);
        this.assertNothingFailed();
    }

    @Test
    void sendsTheServerAPendingTeleportsDestinationWithMitigationsOnAndTheClientsPositionWithThemOff() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        // The client does not answer the teleport.
        this.server.send(this.teleport(0));
        this.server.send(new Flush());
        this.client.await(MovePlayerPacket.class);
        Vector3f claimed = this.startGame.getPlayerPosition().add(3, 0, 0);

        assertEquals(this.startGame.getPlayerPosition().add(0, 5, 0), this.sendAndForward(claimed, 1).getPosition());
        mitigationsOff(session, player);
        assertEquals(claimed, this.sendAndForward(claimed, 2).getPosition());
        assertEquals(1, onLoop(session, () -> player.getTeleportUtil().getPendingTeleports()));
        this.assertNothingFailed();
    }

    // Boar exempts the first input after the spawn and takes the client's position for it, on a floor Boar has.
    @Test
    void sendsTheServerThePositionTheInputsOwnTickGaveBoar() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        this.sendChunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(session, () -> player.compensatedWorld.getChunk(chunkX, chunkZ) != null);
        Vector3f claimed = this.startGame.getPlayerPosition().add(3, 0, 0);

        Vector3f sent = this.sendAndForward(claimed, 1).getPosition();
        assertTrue(onLoop(session, () -> player.getMovementTrace().dump("")).contains("path: exempted"));
        assertEquals(claimed.getX(), sent.getX(), 1e-4F);
        assertEquals(claimed.getY(), sent.getY(), 1e-4F);
        assertEquals(claimed.getZ(), sent.getZ(), 1e-4F);
        this.assertNothingFailed();
    }

    // A hook cancels the server's game type before Boar's work, so the client never gets it.
    @Test
    void appliesTheRecordOfAServerPacketAHookCancelledOnceTheClientAnswers() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        BoarPacketHook canceller = new BoarPacketHook() {
            @Override
            public boolean readsOnly() {
                return true;
            }

            @Override
            public void before(BoarPacketContext context, boolean fromClient) {
                if (!fromClient && context.packet() instanceof SetPlayerGameTypePacket) {
                    context.cancel("cancelled by the test");
                }
            }
        };
        this.insert(canceller);
        SetPlayerGameTypePacket adventure = new SetPlayerGameTypePacket();
        adventure.setGamemode(GameType.ADVENTURE.ordinal());
        this.server.send(adventure);
        this.server.send(new SetTimePacket());
        this.server.send(new Flush());
        List<BedrockPacket> toClient = new ArrayList<>();
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(SetTimePacket.class, toClient::add);
        assertTrue(this.toClientUntilAFence().stream().noneMatch(SetPlayerGameTypePacket.class::isInstance));
        assertNotEquals(GameType.ADVENTURE, onLoop(session, () -> player.actorGameType.gameType));

        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> player.actorGameType.gameType == GameType.ADVENTURE);
        this.assertNothingFailed();
    }

    // As in the test above, the server takes the link away and the client sends an input before it answers, here with the boat 5 blocks from where Boar has it, on a floor Boar has, in survival and past the first ticks after the spawn and its loading screen, where Boar flags a move.
    @Test
    void sendsAndAppliesTheSetBackOfAnInputOfARideItCancelledAfterTheTick() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = this.inSurvival(session);
        int chunkX = this.startGame.getPlayerPosition().getFloorX() >> 4;
        int chunkZ = this.startGame.getPlayerPosition().getFloorZ() >> 4;
        this.sendChunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(session, () -> player.compensatedWorld.getChunk(chunkX, chunkZ) != null);
        this.driveABoat(session, player);
        onLoop(session, () -> {
            player.tick = 100;
            player.sinceLoadingScreen = 10;
            return null;
        });
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.REMOVE));
        this.server.send(new Flush());
        this.client.await(SetEntityLinkPacket.class);

        PlayerAuthInputPacket driving = authInput();
        driving.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
        driving.setPredictedVehicle(BOAT_UNIQUE_ID);
        driving.setPosition(this.startGame.getPlayerPosition().add(5, 0, 0));
        this.client.session.get().sendPacket(driving);
        this.client.session.get().sendPacket(MARKER);
        List<BedrockPacket> toServer = this.toServerUntil(MobEquipmentPacket.class);
        assertTrue(toServer.stream().noneMatch(PlayerAuthInputPacket.class::isInstance), toServer.toString());
        assertTrue(onLoop(session, () -> player.getTeleportUtil().hasPendingCorrection()));
        List<BedrockPacket> toClient = new ArrayList<>();
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(CorrectPlayerMovePredictionPacket.class, toClient::add);
        assertEquals(1, toClient.size());

        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(session, () -> !player.getTeleportUtil().hasPendingCorrection());
        this.assertNothingFailed();
    }

    @Test
    void sendsTheClientTheServersMobEffectAndMotionKeptByCorrections() throws Exception {
        this.spawn();
        MobEffectPacket jumpBoost = new MobEffectPacket();
        jumpBoost.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        jumpBoost.setEvent(MobEffectPacket.Event.ADD);
        jumpBoost.setEffectId(8);
        jumpBoost.setAmplifier(1);
        jumpBoost.setDuration(200);
        jumpBoost.setTick(55);
        SetEntityMotionPacket motion = new SetEntityMotionPacket();
        motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        motion.setMotion(Vector3f.from(0, 0.42, 0));
        motion.setTick(55);
        this.server.send(jumpBoost);
        this.server.send(motion);
        this.server.send(new Flush());
        assertEquals(Integer.MIN_VALUE, this.client.await(MobEffectPacket.class).getTick());
        assertEquals(Integer.MIN_VALUE, this.client.await(SetEntityMotionPacket.class).getTick());
        this.assertNothingFailed();
    }

    // The client has a history of the boat the player drives, and of no other entity.
    @Test
    void sendsTheClientTheMotionAndSpeedOfItsVehicleKeptByCorrections() throws Exception {
        this.spawn();
        this.server.send(this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat"));
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(motionOf(BOAT_RUNTIME_ID));
        this.server.send(motionOf(BOAT_RUNTIME_ID + 1));
        UpdateAttributesPacket speed = speedWithModifiers();
        speed.setRuntimeEntityId(BOAT_RUNTIME_ID);
        speed.setTick(55);
        this.server.send(speed);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.REMOVE));
        this.server.send(motionOf(BOAT_RUNTIME_ID));
        this.server.send(new Flush());
        assertEquals(Integer.MIN_VALUE, this.client.await(SetEntityMotionPacket.class).getTick());
        assertEquals(0, this.client.await(SetEntityMotionPacket.class).getTick());
        assertEquals(Integer.MIN_VALUE, this.client.await(UpdateAttributesPacket.class).getTick());
        assertEquals(0, this.client.await(SetEntityMotionPacket.class).getTick());
        this.assertNothingFailed();
    }

    private static SetEntityMotionPacket motionOf(long runtimeId) {
        SetEntityMotionPacket motion = new SetEntityMotionPacket();
        motion.setRuntimeEntityId(runtimeId);
        motion.setMotion(Vector3f.from(0, 0.42, 0));
        motion.setTick(55);
        return motion;
    }

    // The server sends as bytes, not marked for decoding, a packet of each type whose route writes to it, except StartGame, which comes only at login. The client gets each with Boar's change.
    @Test
    void sendsTheClientBoarsChangesToTheServersPacketsThatCameAsBytes() throws Exception {
        this.spawn();
        MobEffectPacket jumpBoost = new MobEffectPacket();
        jumpBoost.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        jumpBoost.setEvent(MobEffectPacket.Event.ADD);
        jumpBoost.setEffectId(8);
        jumpBoost.setAmplifier(1);
        jumpBoost.setDuration(200);
        jumpBoost.setTick(55);
        SetEntityMotionPacket motion = new SetEntityMotionPacket();
        motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        motion.setMotion(Vector3f.from(0, 0.42, 0));
        motion.setTick(55);
        UpdateAttributesPacket speed = speedWithModifiers();
        speed.setTick(55);
        NetworkStackLatencyPacket boarsOwn = new NetworkStackLatencyPacket();
        boarsOwn.setTimestamp(434343);
        boarsOwn.setFromServer(false);
        for (BedrockPacket packet : List.of(jumpBoost, motion, this.teleport(55), onFire(), speed, glideBoost(), boarsOwn)) {
            this.server.sendUndecoded(packet);
        }
        this.server.send(new Flush());
        assertEquals(Integer.MIN_VALUE, this.client.await(MobEffectPacket.class).getTick());
        assertEquals(Integer.MIN_VALUE, this.client.await(SetEntityMotionPacket.class).getTick());
        assertEquals(0, this.client.await(MovePlayerPacket.class).getTick());
        assertEquals(0, this.client.await(SetEntityDataPacket.class).getTick());
        UpdateAttributesPacket attributes = this.client.await(UpdateAttributesPacket.class);
        assertEquals(Integer.MIN_VALUE, attributes.getTick());
        assertEquals(0.1F + 0.05F, attributes.getAttributes().getFirst().getDefaultValue());
        assertEquals(Integer.MIN_VALUE, this.client.await(MovementEffectPacket.class).getTick());
        NetworkStackLatencyPacket latency = this.client.await(NetworkStackLatencyPacket.class);
        while (latency.getTimestamp() != 434343) {
            latency = this.client.await(NetworkStackLatencyPacket.class);
        }
        assertTrue(latency.isFromServer());
        this.assertNothingFailed();
    }

    // What one input ran in Boar: whether the server got it, whether Boar counted the player's tick and the accepted input, whether the post-prediction step ran, which counts the glide boost down, whether the block placement timers counted down and the flying state moved on, and whether the riptide, spin attack and inventory action flags were cleared.
    private record InputRun(boolean toServer, boolean playerTicked, boolean accepted, boolean postPrediction, boolean placementsTicked, boolean flyingTicked, boolean flagsCleared) {
    }

    // Puts Timer's balance a second past its limit, which Timer keeps private, so that it refuses the next input however long that input takes to come, and the inputs after it that come within about a second.
    private static void passTimersLimit(Session session, BoarPlayer player) throws Exception {
        onLoop(session, () -> {
            setTimer(player, TimeUnit.SECONDS.toNanos(1));
            return null;
        });
    }

    private static void assertTimerRefusedOneInput(List<String> violations) {
        assertEquals(1, violations.size(), violations.toString());
        assertTrue(violations.getFirst().startsWith("Timer balance="), violations.toString());
    }

    private InputRun run(Session session, BoarPlayer player, PlayerAuthInputPacket input) throws Exception {
        return this.run(session, player, input, false);
    }

    // For an input that gets the player kicked: no packet can follow it to the server, so this waits for the kick and then a fixed time.
    private InputRun runKicked(Session session, BoarPlayer player, PlayerAuthInputPacket input) throws Exception {
        return this.run(session, player, input, true);
    }

    private InputRun run(Session session, BoarPlayer player, PlayerAuthInputPacket input, boolean kicked) throws Exception {
        long[] before = new long[2];
        Vector3i placed = onLoop(session, () -> {
            before[0] = player.tick;
            before[1] = player.acceptedInputCount;
            player.movementEffects.glideBoostTicks = 10;
            player.abilities.setBase(Ability.FLYING, false);
            player.abilities.tickFlying();
            player.abilities.setBase(Ability.FLYING, true);
            player.dirtyRiptide = true;
            player.thisTickSpinAttack = true;
            player.doingInventoryAction = true;
            return placementWithTicksLeft(player, 1);
        });
        this.client.session.get().sendPacket(input);
        List<BedrockPacket> toServer;
        if (kicked) {
            this.client.await(DisconnectPacket.class);
            toServer = new ArrayList<>();
            for (BedrockPacket packet; (packet = this.server.received.poll(500, TimeUnit.MILLISECONDS)) != null; ) {
                toServer.add(packet);
            }
        } else {
            this.client.session.get().sendPacket(MARKER);
            toServer = this.toServerUntil(MobEquipmentPacket.class);
            // Boar can send a packet later than the ones after it, as Reach does with an attack it held.
            if (toServer.stream().noneMatch(packet -> packet instanceof PlayerAuthInputPacket sent && sent.getTick() == input.getTick())) {
                for (BedrockPacket packet; (packet = this.server.received.poll(500, TimeUnit.MILLISECONDS)) != null; ) {
                    toServer.add(packet);
                }
            }
        }
        boolean got = toServer.stream().anyMatch(packet -> packet instanceof PlayerAuthInputPacket sent && sent.getTick() == input.getTick());
        return onLoop(session, () -> new InputRun(got, player.tick != before[0], player.acceptedInputCount != before[1], player.movementEffects.glideBoostTicks != 10,
                !player.ghostBlocks.isUnansweredPlacement(placed), player.abilities.isWasFlying(), !player.dirtyRiptide && !player.thisTickSpinAttack && !player.doingInventoryAction));
    }

    // A placement the server never answers, this many ticks before Boar forgets it. Boar's lifetime of a placement is measured with another placement first.
    private static Vector3i placementWithTicksLeft(BoarPlayer player, int ticksLeft) {
        Vector3i measured = Vector3i.from(0, 300, 0);
        Vector3i placed = Vector3i.from(1, 300, 0);
        player.ghostBlocks.onClientPlace(measured, measured.down(), Direction.UP, 0, -1);
        int lifetime = 0;
        while (player.ghostBlocks.isUnansweredPlacement(measured)) {
            player.ghostBlocks.tick();
            lifetime++;
        }
        player.ghostBlocks.onClientPlace(placed, placed.down(), Direction.UP, 0, -1);
        for (int tick = ticksLeft; tick < lifetime; tick++) {
            player.ghostBlocks.tick();
        }
        return placed;
    }

    private static void mitigationsOff(Session session, BoarPlayer player) throws Exception {
        onLoop(session, () -> {
            player.setDisableMitigations(true);
            return null;
        });
    }

    // The packets the server gets before the input with this tick, which it takes too.
    private List<BedrockPacket> toServerBeforeInput(long tick) throws Exception {
        List<BedrockPacket> before = new ArrayList<>();
        for (BedrockPacket packet; !((packet = this.server.await()) instanceof PlayerAuthInputPacket input && input.getTick() == tick); ) {
            before.add(packet);
        }
        return before;
    }

    // The inputs Boar has seen.
    private static long inputsSeen() {
        return RECORDER.received.stream().filter(PlayerAuthInputPacket.class::equals).count();
    }

    // The packets the server gets before the next one of this type, which it takes too.
    private List<BedrockPacket> toServerUntil(Class<? extends BedrockPacket> type) throws Exception {
        List<BedrockPacket> before = new ArrayList<>();
        for (BedrockPacket packet; !type.isInstance(packet = this.server.await()); ) {
            before.add(packet);
        }
        return before;
    }

    // Puts the player in a boat it drives, which the client has answered.
    private void driveABoat(Session session, BoarPlayer player) throws Exception {
        this.server.send(this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat"));
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(session, () -> player.getVehicleData() != null);
        assertTrue(onLoop(session, () -> player.getVehicleData().driver));
    }

    // Opens the player's inventory, as dragonfly shows it, which the client has answered. Boar checks a request only while a container is open.
    private void openInventory(Session session, BoarPlayer player) throws Exception {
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

    // The tags of the attacks among these packets, in order.
    private static List<Integer> attacks(List<BedrockPacket> packets) {
        return packets.stream().filter(packet -> packet instanceof InventoryTransactionPacket transaction && transaction.getTransactionType() == InventoryTransactionType.ITEM_USE_ON_ENTITY)
                .map(packet -> (int) ((InventoryTransactionPacket) packet).getClickPosition().getX()).toList();
    }

    // An input of a touch client whose body faces 120 degrees away from where it interacts, which is the pig in front.
    private static PlayerAuthInputPacket facingAway(long tick) {
        PlayerAuthInputPacket input = authInput();
        input.setInputMode(InputMode.TOUCH);
        input.setRotation(Vector3f.from(0, 120, 0));
        input.setInteractRotation(Vector2f.ZERO);
        input.setTick(tick);
        return input;
    }

    // An input with these block actions, all at the face up.
    private static PlayerAuthInputPacket blockActions(long tick, Object... actionsAndPositions) {
        PlayerAuthInputPacket input = authInput();
        input.getInputData().add(PlayerAuthInputData.PERFORM_BLOCK_ACTIONS);
        for (int i = 0; i < actionsAndPositions.length; i += 2) {
            PlayerBlockActionData action = new PlayerBlockActionData();
            action.setAction((PlayerActionType) actionsAndPositions[i]);
            action.setBlockPosition((Vector3i) actionsAndPositions[i + 1]);
            action.setFace(1);
            input.getPlayerActions().add(action);
        }
        input.setTick(tick);
        return input;
    }

    // Adds a pig this far in front of the player, who is in survival, since Reach does not check a player in creative.
    private void addPig(Session session, float ahead) throws Exception {
        BoarPlayer player = this.inSurvival(session);
        AddEntityPacket pig = this.addEntity(PIG_RUNTIME_ID, PIG_UNIQUE_ID, "minecraft:pig");
        pig.setPosition(this.startGame.getPlayerPosition().add(0, -0.5F, ahead));
        this.server.send(pig);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(session, () -> player.compensatedWorld.getEntity(PIG_RUNTIME_ID) != null);
    }

    private InventoryTransactionPacket attack() {
        return this.attack(0);
    }

    // The client's attack on the pig with an empty hand, with this number as the X of its click position to tell it apart.
    private InventoryTransactionPacket attack(int tag) {
        return this.attack(tag, 0, ItemData.AIR);
    }

    // As above, from this hotbar slot with this item.
    private InventoryTransactionPacket attack(int tag, int slot, ItemData inHand) {
        InventoryTransactionPacket attack = new InventoryTransactionPacket();
        attack.setTransactionType(InventoryTransactionType.ITEM_USE_ON_ENTITY);
        attack.setActionType(1);
        attack.setRuntimeEntityId(PIG_RUNTIME_ID);
        attack.setHotbarSlot(slot);
        attack.setItemInHand(inHand);
        attack.setPlayerPosition(this.startGame.getPlayerPosition());
        attack.setClickPosition(Vector3f.from(tag, 0, 0));
        return attack;
    }

    // A server teleport of the player 5 blocks up.
    private MovePlayerPacket teleport(long tick) {
        MovePlayerPacket move = new MovePlayerPacket();
        move.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        move.setPosition(this.startGame.getPlayerPosition().add(0, 5, 0));
        move.setRotation(Vector3f.ZERO);
        move.setMode(MovePlayerPacket.Mode.TELEPORT);
        move.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
        move.setTick(tick);
        return move;
    }

    // The player's metadata with the fire flag, at tick 42.
    private static SetEntityDataPacket onFire() {
        SetEntityDataPacket metadata = new SetEntityDataPacket();
        metadata.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        metadata.getMetadata().setFlag(EntityFlag.ON_FIRE, true);
        metadata.setTick(42);
        return metadata;
    }

    // Answers each NetworkStackLatency the client is sent, up to the first after a packet of this type, and gives the tick of each packet of the type before it.
    private <T extends BedrockPacket> List<Long> ticksUntilLatency(Class<T> type, ToLongFunction<T> tick) throws Exception {
        List<Long> ticks = new ArrayList<>();
        for (NetworkStackLatencyPacket latency : this.latencyAfter(type, packet -> ticks.add(tick.applyAsLong(type.cast(packet))))) {
            this.answer(latency);
        }
        return ticks;
    }

    // The player's movement speed, at tick 42.
    private static UpdateAttributesPacket speed(float value) {
        UpdateAttributesPacket attributes = new UpdateAttributesPacket();
        attributes.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        attributes.setAttributes(new ArrayList<>(List.of(new AttributeData("minecraft:movement", 0, Float.MAX_VALUE, value, 0, Float.MAX_VALUE, value, List.of()))));
        attributes.setTick(42);
        return attributes;
    }

    // A check that keeps, for each packet it sees, the part of Boar's state that the step before the checks changes.
    @CheckInfo(name = "StateSeen")
    private static final class StateSeen extends BaseCheck implements PacketCheck {
        final List<String> seen = new CopyOnWriteArrayList<>();

        StateSeen(BoarPlayer player) {
            super(player);
        }

        @Override
        public void onPacketReceived(BoarPacketContext context) {
            String name = context.packet().getClass().getSimpleName();
            switch (context.packet()) {
                case ItemStackRequestPacket ignored -> this.seen.add(name + " slot1=" + this.player.compensatedInventory.inventoryContainer.get(1).count());
                case MobEquipmentPacket ignored -> this.seen.add(name + " held=" + this.player.compensatedInventory.heldItemSlot);
                case InteractPacket ignored -> this.seen.add(name + " pendingLeave=" + this.player.getVehicleData().pendingLeave);
                case ContainerClosePacket ignored -> this.seen.add(name + " open=" + (this.player.compensatedInventory.openContainer != null));
                case ServerboundLoadingScreenPacket ignored -> this.seen.add(name + " inLoadingScreen=" + this.player.inLoadingScreen);
                case NetworkStackLatencyPacket ignored -> this.seen.add(name + " gameType=" + this.player.actorGameType.gameType);
                case PlayerAuthInputPacket ignored -> this.seen.add(name + " tick=" + this.player.tick + " dirtyRiptide=" + this.player.dirtyRiptide);
                default -> {
                }
            }
        }
    }

    // Boar's block breaking, which also keeps, at each call of the tick, whether the ride still has a claim of the last input.
    @CheckInfo(name = "Block Break")
    private static final class ClaimProbe extends BlockBreak {
        final List<Boolean> claimAtTick = new CopyOnWriteArrayList<>();
        private final Field claim;

        ClaimProbe(BoarPlayer player, Field claim) {
            super(player);
            this.claim = claim;
        }

        @Override
        public void handle(PlayerAuthInputPacket packet) {
            try {
                this.claimAtTick.add(this.player.getVehicleData() != null && this.claim.get(this.player.getVehicleData()) != null);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
            super.handle(packet);
        }
    }

    // A check that keeps what it sees of each MovePlayer and TextPacket to the client: the type, and for a MovePlayer its tick and Boar's count of pending teleports then.
    @CheckInfo(name = "SentSeen")
    private static final class SentSeen extends BaseCheck implements PacketCheck {
        final List<String> seen = new CopyOnWriteArrayList<>();

        SentSeen(BoarPlayer player) {
            super(player);
        }

        @Override
        public void onPacketSend(BoarPacketContext context) {
            if (context.packet() instanceof MovePlayerPacket move) {
                this.seen.add("MovePlayerPacket tick=" + move.getTick() + " pendingTeleports=" + this.player.getTeleportUtil().getPendingTeleports());
            } else if (context.packet() instanceof TextPacket) {
                this.seen.add("TextPacket");
            }
        }
    }

    // A check that keeps, for each packet to the client of these types, the part of the packet or of Boar's state that a step of its route changes, or only the type.
    @CheckInfo(name = "SentStateSeen")
    private static final class SentStateSeen extends BaseCheck implements PacketCheck {
        final List<String> seen = new CopyOnWriteArrayList<>();

        SentStateSeen(BoarPlayer player) {
            super(player);
        }

        @Override
        public void onPacketSend(BoarPacketContext context) {
            switch (context.packet()) {
                case SetEntityMotionPacket motion -> this.seen.add("SetEntityMotionPacket tick=" + motion.getTick());
                case MobEffectPacket effect -> this.seen.add("MobEffectPacket tick=" + effect.getTick());
                case SetEntityDataPacket metadata -> this.seen.add("SetEntityDataPacket tick=" + metadata.getTick());
                case UpdateAttributesPacket attributes -> this.seen.add("UpdateAttributesPacket modifiers="
                        + attributes.getAttributes().getFirst().getModifiers().stream().map(AttributeModifierData::getId).toList());
                case MovementEffectPacket boost -> this.seen.add("MovementEffectPacket tick=" + boost.getTick());
                case MoveEntityAbsolutePacket ignored -> this.seen.add("MoveEntityAbsolutePacket");
                case ChangeDimensionPacket ignored -> this.seen.add("ChangeDimensionPacket pendingTeleports=" + this.player.getTeleportUtil().getPendingTeleports());
                case RespawnPacket ignored -> this.seen.add("RespawnPacket pendingTeleports=" + this.player.getTeleportUtil().getPendingTeleports());
                default -> {
                }
            }
        }
    }

    // A check that keeps, for each LevelChunk to the client, whether Boar has marked the chunk as sent then, and for the test's latency packet, whether it is marked as the server's.
    @CheckInfo(name = "WorldSeen")
    private static final class WorldSeen extends BaseCheck implements PacketCheck {
        static final long OWN_LATENCY = 123;
        final List<String> seen = new CopyOnWriteArrayList<>();

        WorldSeen(BoarPlayer player) {
            super(player);
        }

        @Override
        public void onPacketSend(BoarPacketContext context) {
            switch (context.packet()) {
                case LevelChunkPacket chunk -> this.seen.add("LevelChunkPacket sent=" + this.player.compensatedWorld.wasSentAt(chunk.getChunkX() << 4, chunk.getChunkZ() << 4));
                case NetworkStackLatencyPacket latency when latency.getTimestamp() == OWN_LATENCY -> this.seen.add("NetworkStackLatencyPacket fromServer=" + latency.isFromServer());
                default -> {
                }
            }
        }
    }

    // A check that cancels each ItemStackRequest from the client.
    @CheckInfo(name = "CancelsRequests")
    private static final class CancelsRequests extends BaseCheck implements PacketCheck {
        CancelsRequests(BoarPlayer player) {
            super(player);
        }

        @Override
        public void onPacketReceived(BoarPacketContext context) {
            if (context.packet() instanceof ItemStackRequestPacket) {
                this.cancel(context);
            }
        }
    }

    // A check that cancels each MovePlayer to the client.
    @CheckInfo(name = "CancelsAtSend")
    private static final class CancelsAtSend extends BaseCheck implements PacketCheck {
        CancelsAtSend(BoarPlayer player) {
            super(player);
        }

        @Override
        public void onPacketSend(BoarPacketContext context) {
            if (context.packet() instanceof MovePlayerPacket) {
                this.cancel(context);
            }
        }
    }

    // A check that throws at each MovePlayer to the client.
    @CheckInfo(name = "ThrowsAtSend")
    private static final class ThrowsAtSend extends BaseCheck implements PacketCheck {
        final RuntimeException thrown = new IllegalStateException("thrown by the test");

        ThrowsAtSend(BoarPlayer player) {
            super(player);
        }

        @Override
        public void onPacketSend(BoarPacketContext context) {
            if (context.packet() instanceof MovePlayerPacket) {
                throw this.thrown;
            }
        }
    }

    // A check that cancels each MobEquipment from the client and then throws.
    @CheckInfo(name = "CancelsAndThrows")
    private static final class CancelsAndThrows extends BaseCheck implements PacketCheck {
        final RuntimeException thrown = new IllegalStateException("thrown by the test");

        CancelsAndThrows(BoarPlayer player) {
            super(player);
        }

        @Override
        public void onPacketReceived(BoarPacketContext context) {
            if (context.packet() instanceof MobEquipmentPacket) {
                this.cancel(context);
                throw this.thrown;
            }
        }
    }

    // A check that keeps what it sees of the client's packets: each packet's type and whether a hook or a step before it cancelled it, and the position of each input.
    @CheckInfo(name = "Seen")
    private static final class Seen extends BaseCheck implements PacketCheck {
        final List<String> packets = new CopyOnWriteArrayList<>();
        final List<Vector3f> positions = new CopyOnWriteArrayList<>();

        Seen(BoarPlayer player) {
            super(player);
        }

        @Override
        public void onPacketReceived(BoarPacketContext context) {
            this.packets.add(context.packet().getClass().getSimpleName() + (context.cancelled() ? " cancelled" : ""));
            if (context.packet() instanceof PlayerAuthInputPacket input) {
                this.positions.add(input.getPosition());
            }
        }
    }

    // A check that throws at each TextPacket from the client.
    @CheckInfo(name = "ThrowsAtText")
    private static final class ThrowsAtText extends BaseCheck implements PacketCheck {
        final RuntimeException thrown = new IllegalStateException("thrown by the test");

        ThrowsAtText(BoarPlayer player) {
            super(player);
        }

        @Override
        public void onPacketReceived(BoarPacketContext context) {
            if (context.packet() instanceof TextPacket) {
                throw this.thrown;
            }
        }
    }

    // Cancels the client's MobEquipment of slot 3 and consumes the server's SetTime, after Boar's work.
    private static final class CancelsAfter implements BoarPacketHook {
        @Override
        public boolean readsOnly() {
            return true;
        }

        @Override
        public void after(BoarPacketContext context, boolean fromClient) {
            if (fromClient && context.packet() instanceof MobEquipmentPacket equipment && equipment.getHotbarSlot() == 3) {
                context.cancel("cancelled by the test");
            } else if (!fromClient && context.packet() instanceof SetTimePacket) {
                context.consume("consumed by the test");
            }
        }
    }

    // Cancels the client's MobEquipment of slot 2 before Boar's work, and then throws.
    private static final class CancelsThenThrows implements BoarPacketHook {
        final RuntimeException thrown = new IllegalStateException("thrown by the test");

        @Override
        public boolean readsOnly() {
            return true;
        }

        @Override
        public void before(BoarPacketContext context, boolean fromClient) {
            if (fromClient && context.packet() instanceof MobEquipmentPacket equipment && equipment.getHotbarSlot() == 2) {
                context.cancel("cancelled by the test");
                throw this.thrown;
            }
        }
    }

    // A check that runs first and then throws, unless thrown is null, at each packet from the client, or to it, that at takes.
    // Each test makes its own exception, so that its faults are of a kind of their own.
    @CheckInfo(name = "ProbeAt")
    private static final class ProbeAt extends BaseCheck implements PacketCheck {
        private final boolean fromClient;
        private final Predicate<BedrockPacket> at;
        private final Runnable first;
        private final RuntimeException thrown;

        ProbeAt(BoarPlayer player, boolean fromClient, Predicate<BedrockPacket> at, Runnable first, RuntimeException thrown) {
            super(player);
            this.fromClient = fromClient;
            this.at = at;
            this.first = first;
            this.thrown = thrown;
        }

        @Override
        public void onPacketReceived(BoarPacketContext context) {
            if (this.fromClient) {
                this.probe(context.packet());
            }
        }

        @Override
        public void onPacketSend(BoarPacketContext context) {
            if (!this.fromClient) {
                this.probe(context.packet());
            }
        }

        private void probe(BedrockPacket packet) {
            if (this.at.test(packet)) {
                this.first.run();
                if (this.thrown != null) {
                    throw this.thrown;
                }
            }
        }
    }

    // A check that throws at the StartGame, which each player Boar adds while it is registered has from the start.
    @CheckInfo(name = "ThrowsAtStartGame")
    private static final class ThrowsAtStartGame extends BaseCheck implements PacketCheck {
        ThrowsAtStartGame(BoarPlayer player) {
            super(player);
        }

        @Override
        public void onPacketSend(BoarPacketContext context) {
            if (context.packet() instanceof StartGamePacket) {
                throw new IllegalStateException("thrown by the test");
            }
        }
    }
}
