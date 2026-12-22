package ac.oomph.boarium.session;

import ac.boar.anticheat.Boar;
import ac.boar.anticheat.check.impl.timer.Timer;
import ac.boar.anticheat.entity.component.ActorHeadInWaterFlagComponent;
import ac.boar.anticheat.entity.component.OnGroundFlagComponent;
import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.anticheat.player.data.VehicleType;
import ac.boar.anticheat.util.math.Vec3;
import ac.oomph.boarium.boar.blocks.BedrockBlockUnion;
import ac.oomph.boarium.client.ClientLogin;
import ac.oomph.boarium.protocol.Definitions;
import ac.oomph.boarium.server.packet.Flush;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.data.BlockPropertyData;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.bedrock.data.PlayerActionType;
import org.cloudburstmc.protocol.bedrock.data.PlayerAuthInputData;
import org.cloudburstmc.protocol.bedrock.data.PlayerBlockActionData;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityLinkData;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemVersion;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.PlaceAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.ItemUseTransaction;
import org.cloudburstmc.protocol.bedrock.packet.AddEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.ChangeDimensionPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventoryTransactionPacket;
import org.cloudburstmc.protocol.bedrock.packet.ItemStackRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.MobEffectPacket;
import org.cloudburstmc.protocol.bedrock.packet.MobEquipmentPacket;
import org.cloudburstmc.protocol.bedrock.packet.MovePlayerPacket;
import org.cloudburstmc.protocol.bedrock.packet.NetworkStackLatencyPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerAuthInputPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetDefaultGameTypePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityMotionPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetPlayerGameTypePacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Block breaking. The player stands on a stone floor 3 chunks east of the spawn and breaks the blocks next to its feet.
class BoarBlockBreakTest extends BoarSessionBase {
    static final SimpleItemDefinition DIAMOND_PICKAXE = new SimpleItemDefinition("minecraft:diamond_pickaxe", 9101, false);
    static final SimpleItemDefinition DIAMOND_SHOVEL = new SimpleItemDefinition("minecraft:diamond_shovel", 9102, false);
    static final SimpleItemDefinition DIAMOND_SWORD = new SimpleItemDefinition("minecraft:diamond_sword", 9104, false);
    static final SimpleItemDefinition GOLDEN_PICKAXE = new SimpleItemDefinition("minecraft:golden_pickaxe", 9103, false);
    static final SimpleItemDefinition TORCH = new SimpleItemDefinition("minecraft:torch", 9105, false);
    private static final int HASTE = 3, MINING_FATIGUE = 4;

    private Session session;
    private BoarPlayer player;
    private Vector3i feet;
    private long tick = 1;

    // ---- honest breaks ----

    // Short grass has a hardness of 0, so the client breaks it in the tick of the click.
    @Test
    void breaksABlockOfNoHardnessInTheStartTick() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i grass = this.put(this.feet.add(1, 0, 0), "minecraft:short_grass");
        List<String> flags = this.breakFlagsWhile(() -> this.send(this.input(PlayerActionType.START_BREAK, grass, PlayerActionType.BLOCK_PREDICT_DESTROY, grass)));
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(grass));
        this.assertNothingFailed();
    }

    // Dirt by hand: a hardness of 0.5 and no tool needed, so 1 / (0.5 x 30) of a break each tick after the start, and the client completes in its 15th tick after it.
    @Test
    void breaksDirtByHandInFifteenTicks() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> this.breakIn(dirt, 15));
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // A diamond pickaxe on stone: 8 / (1.5 x 30) each tick, so 6 ticks.
    @Test
    void breaksStoneWithADiamondPickaxeInSixTicks() throws Exception {
        this.stand(GameType.SURVIVAL, DIAMOND_PICKAXE);
        this.hold(ItemData.builder().definition(DIAMOND_PICKAXE).count(1).build());
        Vector3i stone = this.put(this.feet.add(1, 0, 0), "minecraft:stone");
        assertEquals(List.of(), this.breakFlagsWhile(() -> this.breakIn(stone, 6)));
        assertEquals("minecraft:air", this.blockAt(stone));
        this.assertNothingFailed();
    }

    // In creative the client breaks any block in the tick it starts.
    @Test
    void breaksObsidianAtOnceInCreative() throws Exception {
        this.stand(GameType.CREATIVE);
        Vector3i obsidian = this.put(this.feet.add(1, 0, 0), "minecraft:obsidian");
        assertEquals(List.of(), this.breakFlagsWhile(() -> this.send(this.input(PlayerActionType.START_BREAK, obsidian, PlayerActionType.BLOCK_PREDICT_DESTROY, obsidian))));
        assertEquals("minecraft:air", this.blockAt(obsidian));
        this.assertNothingFailed();
    }

    // The server sets the player's game type to DEFAULT in a world whose default is creative. The client then plays in creative (Player::getPlayerGameType 0x10946559c),
    // so it breaks obsidian at once.
    @Test
    void breaksObsidianAtOnceWithTheDefaultGameTypeOfACreativeWorld() throws Exception {
        this.stand(GameType.SURVIVAL);
        SetDefaultGameTypePacket world = new SetDefaultGameTypePacket();
        world.setGamemode(GameType.CREATIVE.ordinal());
        this.server.send(world);
        SetPlayerGameTypePacket mode = new SetPlayerGameTypePacket();
        mode.setGamemode(GameType.DEFAULT.ordinal());
        this.server.send(mode);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetPlayerGameTypePacket.class);
        this.idle(2);
        Vector3i obsidian = this.put(this.feet.add(1, 0, 0), "minecraft:obsidian");
        List<String> flags = this.breakFlagsWhile(() -> this.send(this.input(PlayerActionType.START_BREAK, obsidian, PlayerActionType.BLOCK_PREDICT_DESTROY, obsidian)));
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(obsidian));
        this.assertNothingFailed();
    }

    // ---- cheats ----

    // Obsidian needs a diamond pickaxe; by hand it takes 50 x 100 ticks. With mitigations off, a start and a completion in one input are reported and still reach the server,
    // and Boar's world keeps the block until the server answers.
    @Test
    void reportsObsidianBrokenAtOnceWithMitigationsOff() throws Exception {
        this.stand(GameType.SURVIVAL);
        onLoop(this.session, () -> {
            this.player.setDisableMitigations(true);
            return null;
        });
        Vector3i obsidian = this.put(this.feet.add(1, 0, 0), "minecraft:obsidian");
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> sent.add(this.send(this.input(PlayerActionType.START_BREAK, obsidian, PlayerActionType.BLOCK_PREDICT_DESTROY, obsidian))));
        assertEquals(1, flags.size(), flags.toString());
        assertEquals(List.of(PlayerActionType.START_BREAK, PlayerActionType.BLOCK_PREDICT_DESTROY), actions(sent.getFirst()));
        // The server gets the break, so Boar's world loses the block until the server answers.
        assertEquals("minecraft:air", this.blockAt(obsidian));
        this.assertNothingFailed();
    }

    // Dirt completed in the 13th tick, two ticks before the client can.
    @Test
    void reportsDirtBrokenTwoTicksEarly() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> this.breakIn(dirt, 13));
        assertEquals(1, flags.size(), flags.toString());
        assertEquals("minecraft:dirt", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // A release (ABORT_BREAK) sets the progress back to 0, as GameMode::stopDestroyBlock does.
    @Test
    void reportsABreakCompletedRightAfterARelease() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            this.idle(14);
            this.send(this.input(PlayerActionType.ABORT_BREAK, dirt, PlayerActionType.START_BREAK, dirt));
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt));
        });
        assertEquals(1, flags.size(), flags.toString());
        this.assertNothingFailed();
    }

    // A move of the break to another block sets the progress back to 0.
    @Test
    void reportsABreakCompletedRightAfterAMoveToAnotherBlock() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, first));
            this.idle(14);
            this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, second));
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, second, PlayerActionType.BLOCK_PREDICT_DESTROY, second));
        });
        assertEquals(1, flags.size(), flags.toString());
        this.assertNothingFailed();
    }

    // With Mining Fatigue I the client still breaks short grass in the tick of the click: GameMode::startDestroyBlock (0x109352568) asks getDestroyProgress for a full
    // step, and that gives one for a hardness of 0 whatever the effects.
    @Test
    void breaksABlockOfNoHardnessInTheStartTickWithMiningFatigue() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.effect(MINING_FATIGUE, 0, true);
        Vector3i grass = this.put(this.feet.add(1, 0, 0), "minecraft:short_grass");
        List<String> flags = this.breakFlagsWhile(() -> this.send(this.input(PlayerActionType.START_BREAK, grass, PlayerActionType.BLOCK_PREDICT_DESTROY, grass)));
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(grass));
        this.assertNothingFailed();
    }

    // The client has Haste II once it gets the effect, before Boar gets its answer: dirt by hand at 1.4 / (0.5 x 30) x 1.2^2 each tick, so 8 ticks.
    @Test
    void breaksDirtWithAHasteTheClientDidNotAcknowledgeYet() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        this.effect(HASTE, 1, false);
        assertEquals(List.of(), this.breakFlagsWhile(() -> this.breakIn(dirt, 8)));
        this.assertNothingFailed();
    }

    // The client mines with the pickaxe a request of its put in the hand, before the server answers the request.
    @Test
    void breaksStoneWithAPickaxeTheClientMovedIntoTheHand() throws Exception {
        this.stand(GameType.SURVIVAL, DIAMOND_PICKAXE);
        this.giveAndAcknowledge(this.session, this.player, 9, ItemData.builder().definition(DIAMOND_PICKAXE).count(1).netId(300).build());
        Vector3i stone = this.put(this.feet.add(1, 0, 0), "minecraft:stone");
        ItemStackRequestPacket request = new ItemStackRequestPacket();
        request.getRequests().add(new ItemStackRequest(-11, new ItemStackRequestAction[]{new PlaceAction(1, slotData(9, 300), slotData(0, 0))}, new String[0]));
        this.client.session.get().sendPacket(request);
        awaitOnLoop(this.session, () -> this.player.compensatedInventory.inventoryContainer.hasPrediction(0));
        assertEquals(List.of(), this.breakFlagsWhile(() -> this.breakIn(stone, 6)));
        this.assertNothingFailed();
    }

    // The client reads the water at the head where the head is before the tick's movement. Boar's head-in-water flag is from an input earlier: here the water at the
    // head drops to depth 7 after the start, below the head, and the shovel breaks the snow in the step after it, at 8 / (0.1 x 30).
    @Test
    void breaksSnowAtFullSpeedOnceTheWaterIsBelowTheHead() throws Exception {
        this.stand(GameType.SURVIVAL, DIAMOND_SHOVEL);
        this.hold(ItemData.builder().definition(DIAMOND_SHOVEL).count(1).build());
        this.put(this.feet, "minecraft:water");
        this.put(this.feet.up(), "minecraft:water");
        Vector3i snow = this.put(this.feet.add(1, 0, 0), "minecraft:snow_layer");
        this.idle(2);
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, snow));
            this.put(this.feet.up(), this.waterOfDepth(7));
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, snow, PlayerActionType.BLOCK_PREDICT_DESTROY, snow));
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player gets in a boat with its head in water, and drives it where the water is one block deep. Its head is at the seat, over the water, so the shovel breaks the
    // snow at a rider's speed, 8 / (0.1 x 30) / 5 of it in each tick after the start, and the second tick completes it.
    @Test
    void breaksSnowFromTheSeatOfABoatInShallowWater() throws Exception {
        this.stand(GameType.SURVIVAL, DIAMOND_SHOVEL);
        this.hold(ItemData.builder().definition(DIAMOND_SHOVEL).count(1).build());
        this.put(this.feet, "minecraft:water");
        this.put(this.feet.up(), "minecraft:water");
        Vector3i snow = this.put(this.feet.add(1, 0, 0), "minecraft:snow_layer");
        this.idle(2);
        assertTrue(onLoop(this.session, () -> this.player.entityContext.hasComponent(ActorHeadInWaterFlagComponent.TYPE)));
        Vector3f boatAt = Vector3f.from(this.feet.getX() + 0.5F, this.feet.getY() + VehicleType.BOAT_OFFSET, this.feet.getZ() + 0.5F);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(boatAt);
        this.server.send(boat);
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, 1, 0));
        this.server.send(seat);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerUntil(this.session, () -> this.player.getVehicleData() != null);
        this.put(this.feet.up(), "minecraft:air");
        for (int i = 0; i < 3; i++) {
            this.send(this.drive(boatAt, this.input()));
        }
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.drive(boatAt, this.input(PlayerActionType.START_BREAK, snow)));
            this.send(this.drive(boatAt, this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, snow)));
            return this.send(this.drive(boatAt, this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, snow, PlayerActionType.BLOCK_PREDICT_DESTROY, snow)));
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(snow));
        this.assertNothingFailed();
    }

    // A lag spike: the inputs of 800 ms reach Boar at once after it. Each is a tick of the client's, so the dirt completes on time.
    @Test
    void breaksDirtByHandInABurstAfterALagSpike() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            Thread.sleep(800);
            for (int i = 0; i < 14; i++) {
                this.sendNow(this.input());
            }
            PlayerAuthInputPacket last = this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt);
            this.sendNow(last);
            return this.awaitInput(last.getTick());
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // Timer cancels 5 of the inputs of an honest dirt break, as it can on a connection with jitter. Each is still a tick of the client's.
    @Test
    void breaksDirtByHandWhileTimerCancelsSomeInputs() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            for (int i = 1; i < 15; i++) {
                if (i % 3 == 0 || i == 13) {
                    this.sendCancelled(this.input());
                } else {
                    this.send(this.input());
                }
            }
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt));
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // On a connection with large jitter the start reaches Boar late, and the 4 inputs after it right behind it, which Timer cancels. Their ticks count up to the
    // jitter, so the dirt completed in the 15th tick after the start is not early.
    @Test
    void breaksDirtWhoseStartCameLateBeforeInputsThatTimerCancels() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        Thread.sleep(800);
        for (int i = 0; i < 15; i++) {
            this.sendNow(this.input());
        }
        this.send(this.input());
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            this.sendCancelledNow(4);
            this.idle(10);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt));
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // A cheat sends 20 inputs at once after the start, which Timer cancels. They count only up to the wall time since the start, so the dirt completed after them is early.
    @Test
    void reportsDirtCompletedAfterABurstOfInputsThatTimerCancels() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            for (int i = 0; i < 20; i++) {
                this.sendNow(this.input());
            }
            // Timer cancels the next input too, while the balance of the burst is over its limit.
            Thread.sleep(100);
            this.sendNow(this.input());
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt));
        });
        assertEquals(1, flags.size(), flags.toString());
        this.assertNothingFailed();
    }

    // A cheat makes the connection's jitter large, with a pause and then the inputs of it at once, and sends inputs for Timer to cancel right after a start. Those count
    // only up to the wall time since the start, whatever the jitter, so the dirt completed after them is early.
    @Test
    void reportsDirtCompletedAfterCancelledInputsWhateverTheJitter() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        Thread.sleep(800);
        for (int i = 0; i < 15; i++) {
            this.sendNow(this.input());
        }
        this.send(this.input());
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            this.sendCancelledNow(12);
            // 4 inputs, so that the test fails when Boar takes 400 ms of jitter or more.
            this.idle(4);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt));
        });
        assertEquals(1, flags.size(), flags.toString());
        this.assertNothingFailed();
    }

    // Timer cancels the input that moves the break to another block, bunched with the input before it. The client still made the move, so it breaks the dirt there
    // 15 ticks after it.
    @Test
    void breaksDirtAfterAMoveInAnInputThatTimerCancels() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, first));
            this.idle(5);
            long accepted = onLoop(this.session, () -> this.player.acceptedInputCount);
            this.sendCancelledNow(this.input());
            this.sendCancelledNow(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, second));
            assertEquals(accepted, (long) onLoop(this.session, () -> this.player.acceptedInputCount));
            this.idle(14);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, second, PlayerActionType.BLOCK_PREDICT_DESTROY, second));
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(second));
        this.assertNothingFailed();
    }

    // The player stands on a pillar 12 blocks above the floor and breaks the dirt on the floor under it. The eyes are 12.62 from the dirt, out of reach, so its start
    // and both actions of its completion are reported.
    @Test
    void reportsDirtBrokenOutOfRangeOfTheEyes() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet, "minecraft:dirt");
        this.put(this.feet.add(0, 11, 0), "minecraft:stone");
        Vector3i top = this.feet.add(0, 12, 0);
        onLoop(this.session, () -> {
            this.player.setPos(new Vec3(top.getX() + 0.5F, top.getY(), top.getZ() + 0.5F));
            return null;
        });
        this.feet = top;
        this.idle(3);
        List<String> flags = this.breakFlagsWhile(() -> this.breakIn(dirt, 15));
        assertEquals(3, flags.size(), flags.toString());
        assertTrue(flags.stream().allMatch(flag -> flag.contains("out of reach")), flags.toString());
        this.assertNothingFailed();
    }

    // A cheat holds a break while it walks out of reach and back, with no message. Its ticks out of reach of the eyes add nothing, so the completion 15 ticks after
    // the start is reported.
    @Test
    void reportsDirtHeldOutOfReachForSomeOfItsTicks() throws Exception {
        this.stand(GameType.SURVIVAL);
        int base = this.feet.getX() & ~15;
        Vector3i near = Vector3i.from(base + 13, this.feet.getY(), this.feet.getZ());
        Vector3i far = Vector3i.from(base + 1, this.feet.getY(), this.feet.getZ());
        Vector3i dirt = this.put(Vector3i.from(base + 14, this.feet.getY(), this.feet.getZ()), "minecraft:dirt");
        this.standAt(near);
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            this.idle(2);
            this.standAt(far);
            this.idle(2);
            this.standAt(near);
            this.idle(4);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.get(0).contains("too early"), flags.toString());
        assertEquals("minecraft:dirt", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // ---- round 13: faces, reach, late blocks, loading screens ----

    // A cheat starts a break of obsidian, and completes it in the next input with a face out of range. The client takes the face of each action from its hit, so both
    // actions of the completion are reported, and Boar keeps no break of them.
    @Test
    void reportsACompletionWithABadFace() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i obsidian = this.put(this.feet.add(1, 0, 0), "minecraft:obsidian");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, obsidian));
            PlayerAuthInputPacket completion = this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, obsidian, PlayerActionType.BLOCK_PREDICT_DESTROY, obsidian);
            completion.getPlayerActions().forEach(action -> action.setFace(7));
            return this.send(completion);
        });
        assertEquals(2, flags.size(), flags.toString());
        assertTrue(flags.stream().allMatch(flag -> flag.contains("with a bad face: face=7")), flags.toString());
        assertEquals("minecraft:obsidian", this.blockAt(obsidian));
        this.assertNothingFailed();
    }

    // The server teleports the player 20 blocks away, and in the tick of the teleport the client clicks the dirt next to where it was, which it picked before the
    // teleport. The dirt is in range of the eyes at the end of the input before, so the start is not reported.
    @Test
    void takesAClickInTheTickOfATeleportAtABlockPickedBeforeIt() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(-1, 0, 0), "minecraft:dirt");
        Vector3i far = this.feet.add(20, 0, 0);
        this.sendFloor(far.add(0, -1, 0));
        List<String> flags = this.breakFlagsWhile(() -> {
            this.teleportTo(far);
            PlayerAuthInputPacket click = this.input(PlayerActionType.START_BREAK, dirt);
            click.getInputData().add(PlayerAuthInputData.HANDLE_TELEPORT);
            return this.send(click);
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A cheat clicks dirt 11 blocks behind the eyes in the tick of a teleport 20 blocks away, which a client may have picked before the teleport, and completes it in the
    // next input. The teleport moved the client's camera, both ends of it, so no client picks the dirt for that input: both actions of the completion are reported.
    @Test
    void reportsACompletionInTheInputAfterATeleportAtABlockPickedBeforeIt() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i behind = this.feet.add(-11, 0, 0);
        this.sendFloor(behind.add(0, -1, 0));
        Vector3i dirt = this.put(behind, "minecraft:dirt");
        Vector3i far = this.feet.add(20, 0, 0);
        this.sendFloor(far.add(0, -1, 0));
        List<String> flags = this.breakFlagsWhile(() -> {
            this.teleportTo(far);
            PlayerAuthInputPacket click = this.input(PlayerActionType.START_BREAK, dirt);
            click.getInputData().add(PlayerAuthInputData.HANDLE_TELEPORT);
            this.send(click);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt));
        });
        assertEquals(2, flags.size(), flags.toString());
        assertTrue(flags.get(0).contains("BLOCK_CONTINUE_DESTROY out of reach"), flags.toString());
        assertTrue(flags.get(1).contains("BLOCK_PREDICT_DESTROY out of reach"), flags.toString());
    }

    // A cheat moves its break to a block 14 blocks above the feet, out of reach of the eyes, with BLOCK_CONTINUE_DESTROY. No client picks a block that far, so the move
    // is reported.
    @Test
    void reportsAMoveOutOfReach() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        Vector3i high = this.put(this.feet.add(0, 14, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            this.idle(2);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, high));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("BLOCK_CONTINUE_DESTROY out of reach"), flags.toString());
        this.assertNothingFailed();
    }

    // The client answered two block updates 6 inputs late, and a cheat then starts a break on air and holds back its answer to the dirt the server puts there 10 inputs
    // later for 8 more inputs. The client answers a block update before its next input whatever its lag, so the completion right after the answer is reported.
    @Test
    void reportsDirtCompletedRightAfterAHeldBackAnswerWithLateAnswersBefore() throws Exception {
        this.stand(GameType.SURVIVAL);
        for (Vector3i other : List.of(this.feet.add(0, 0, 2), this.feet.add(0, 0, -2))) {
            List<NetworkStackLatencyPacket> latencies = this.sendBlock(other, "minecraft:stone");
            this.idle(6);
            this.answerBlock(other, "minecraft:stone", latencies);
        }
        Vector3i spot = this.feet.add(1, 0, 0);
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, spot));
            this.idle(10);
            List<NetworkStackLatencyPacket> latencies = this.sendBlock(spot, "minecraft:dirt");
            this.idle(8);
            this.answerBlock(spot, "minecraft:dirt", latencies);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, spot, PlayerActionType.BLOCK_PREDICT_DESTROY, spot));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("too early"), flags.toString());
        this.assertNothingFailed();
    }

    // A cheat starts a break at dirt in a chunk Boar does not have yet, idles 20 inputs, and completes it in the input after the chunk came. Boar takes a chunk at the
    // client's answer, as a block update, so the client had the dirt for the late inputs before at most, and the completion is reported.
    @Test
    void reportsDirtCompletedRightAfterItsChunkCame() throws Exception {
        this.stand(GameType.SURVIVAL);
        int dirtId = this.table().firstIndex("minecraft:dirt");
        Vector3i dirt = Vector3i.from(((this.feet.getX() >> 4) + 1) * 16, 0, this.feet.getZ());
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            this.idle(20);
            this.sendChunk(dirt.getX() >> 4, dirt.getZ() >> 4, stoneFloor(this.airRuntimeId, dirtId));
            awaitOnLoop(this.session, () -> this.player.compensatedWorld.getChunk(dirt.getX() >> 4, dirt.getZ() >> 4) != null);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("too early"), flags.toString());
        this.assertNothingFailed();
    }

    // A cheat never ends the loading screens of two dimension changes, held 4 blocks above the floor, and breaks dirt by hand in the ticks of a break on the ground.
    // Boar has the chunk under the player and no block right under it, so the player is off the ground, where the dirt takes 5 times as long, and the completion is
    // reported.
    @Test
    void reportsDirtBrokenInTheAirInALoadingScreen() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i floor = this.feet.add(0, -1, 0);
        this.twoDimensionChangesTo(this.feet.add(0, 4, 0));
        this.sendFloor(floor);
        this.idle(5);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> this.breakIn(dirt, 15));
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("too early"), flags.toString());
    }

    // The player is held next to the floor's chunk, over one Boar does not have, in the loading screens of two dimension changes, and breaks dirt in the floor's chunk
    // by hand. Boar does not know the client's ground flag there, so early in the screen the dirt counts on the ground, and its completion in 15 ticks is not reported.
    @Test
    void breaksDirtOverAChunkBoarDoesNotHaveInALoadingScreen() throws Exception {
        assertEquals(List.of(), this.breakDirtOverAMissingChunk(0));
    }

    // The same 45 inputs after the screen began, past the inputs in which Boar takes the ground there, so Boar's own flag of the player, off the ground, counts, and the
    // completion is reported.
    @Test
    void reportsDirtBrokenOverAChunkBoarDoesNotHaveLongInALoadingScreen() throws Exception {
        List<String> flags = this.breakDirtOverAMissingChunk(45);
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("too early"), flags.toString());
    }

    // Holds the player next to the floor's chunk in the loading screens of two dimension changes, and breaks dirt by hand there in 15 ticks after these inputs.
    // Returns the flags of the break.
    private List<String> breakDirtOverAMissingChunk(int inputs) throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i floor = this.feet.add(0, -1, 0);
        int edge = floor.getX() & ~15;
        this.twoDimensionChangesTo(Vector3i.from(edge - 1, this.feet.getY(), this.feet.getZ()));
        this.sendFloor(floor);
        this.idle(inputs);
        Vector3i dirt = this.put(Vector3i.from(edge, this.feet.getY(), this.feet.getZ()), "minecraft:dirt");
        return this.breakFlagsWhile(() -> this.breakIn(dirt, 15));
    }

    // A cheat starts a break where Boar has air, and holds back its answer to the dirt the client got there. It answers the Mining Fatigue the server sent before the
    // dirt after the first input, so each tick of air after that counts at its rate with Mining Fatigue, and a completion 50 ticks after the answer to the dirt, at the
    // rate with Mining Fatigue, is reported.
    @Test
    void timesTheTicksOfAirOfADroppedBreakAtTheRateOfTheirOwnEffects() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i spot = this.feet.add(1, 0, 0);
        List<String> flags = this.breakFlagsWhile(() -> {
            MobEffectPacket fatigue = new MobEffectPacket();
            fatigue.setRuntimeEntityId(this.player.runtimeEntityId);
            fatigue.setEvent(MobEffectPacket.Event.ADD);
            fatigue.setEffectId(MINING_FATIGUE);
            fatigue.setAmplifier(0);
            fatigue.setDuration(600);
            this.server.send(fatigue);
            this.server.send(new Flush());
            List<NetworkStackLatencyPacket> fatigueLatencies = this.latencyAfter(MobEffectPacket.class);
            List<NetworkStackLatencyPacket> latencies = this.sendBlock(spot, "minecraft:dirt");
            this.send(this.input(PlayerActionType.START_BREAK, spot));
            this.idle(1);
            for (NetworkStackLatencyPacket latency : fatigueLatencies) {
                this.answer(latency);
            }
            awaitOnLoop(this.session, () -> !this.player.mobEffects.activeEffects.isEmpty());
            this.idle(6);
            this.answerBlock(spot, "minecraft:dirt", latencies);
            this.idle(49);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, spot, PlayerActionType.BLOCK_PREDICT_DESTROY, spot));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("too early"), flags.toString());
        this.assertNothingFailed();
    }

    // A cheat starts a break on air, the server puts dirt there 10 inputs later, and the cheat completes it 9 ticks after that. The client had the dirt for the 2 late
    // inputs before Boar got it at most, so the break counts the 2 ticks of air after the start, those 2 and the 9 ticks since: a tick short even with the tolerance.
    @Test
    void reportsDirtCompletedATickEarlyAfterItCameLongAfterAStartOnAir() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i spot = this.feet.add(1, 0, 0);
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, spot));
            this.idle(10);
            this.put(spot, "minecraft:dirt");
            this.idle(8);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, spot, PlayerActionType.BLOCK_PREDICT_DESTROY, spot));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("too early"), flags.toString());
        this.assertNothingFailed();
    }

    // A click in the delay after a break, on a custom block the stick cannot mine, and the player takes the pickaxe 3 inputs later, before the delay ends. The client's
    // first step after the delay covers each tick since the click at the pickaxe's rate, so it completes the block 6 ticks after the click, which is not reported.
    @Test
    void breaksACustomBlockClickedInTheDelayWithAnItemThatCannotMineIt() throws Exception {
        SimpleItemDefinition pickaxe = new SimpleItemDefinition("cubecraft:pickaxe", 5001, ItemVersion.DATA_DRIVEN, true, NbtMap.builder().putCompound("components", NbtMap.EMPTY).build());
        SimpleItemDefinition stick = new SimpleItemDefinition("cubecraft:stick", 5002, ItemVersion.DATA_DRIVEN, true, NbtMap.builder().putCompound("components", NbtMap.EMPTY).build());
        NbtMap pickaxeOnly = NbtMap.builder().putFloat("value", -1).putList("item_specific_speeds", NbtType.COMPOUND,
                NbtMap.builder().putCompound("item", NbtMap.builder().putString("Name", "cubecraft:pickaxe").build()).putFloat("destroy_speed", 0.2F).build()).build();
        BlockPropertyData strongbox = new BlockPropertyData("cubecraft:strongbox", NbtMap.builder()
                .putCompound("components", NbtMap.builder().putCompound("minecraft:destructible_by_mining", pickaxeOnly).build())
                .putCompound("vanilla_block_data", NbtMap.builder().putInt("block_id", 0).build())
                .build());
        this.stand(GameType.SURVIVAL, login -> new BoarSessionTest.AddsCustomBlocks(processors.apply(login), false, List.of(strongbox)), pickaxe, stick);
        this.hold(ItemData.builder().definition(stick).count(1).build());
        Vector3i box = this.putFirstCustomBlock(this.feet.add(1, 0, 0));
        Vector3i grass = this.put(this.feet.add(-1, 0, 0), "minecraft:short_grass");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, grass, PlayerActionType.BLOCK_PREDICT_DESTROY, grass));
            this.send(this.input(PlayerActionType.START_BREAK, box));
            this.idle(2);
            this.hold(ItemData.builder().definition(pickaxe).count(1).build());
            this.idle(3);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, box, PlayerActionType.BLOCK_PREDICT_DESTROY, box));
        });
        assertEquals(List.of(), flags);
        assertTrue(onLoop(this.session, () -> this.player.compensatedWorld.getBlockState(box, 0).isAir()));
        this.assertNothingFailed();
    }

    // The client gets sandstone just before it clicks it with a sword in the delay after a break, and takes a diamond pickaxe as the delay ends. Its first step after the
    // delay covers each tick since the click at the pickaxe's rate, so it completes the sandstone in that tick. Boar got the sandstone a tick after the click and dropped
    // the start, and the break covers its ticks at the pickaxe's rate while the client may still wait, so the completion is not reported.
    @Test
    void breaksSandstoneClickedInTheDelayBeforeBoarHadItOnceThePlayerTakesAPickaxe() throws Exception {
        this.stand(GameType.SURVIVAL, DIAMOND_PICKAXE, DIAMOND_SWORD);
        this.hold(ItemData.builder().definition(DIAMOND_SWORD).count(1).build());
        Vector3i grass = this.put(this.feet.add(-1, 0, 0), "minecraft:short_grass");
        Vector3i spot = this.feet.add(1, 0, 0);
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, grass, PlayerActionType.BLOCK_PREDICT_DESTROY, grass));
            List<NetworkStackLatencyPacket> latencies = this.sendBlock(spot, "minecraft:sandstone");
            this.send(this.input(PlayerActionType.START_BREAK, spot));
            this.answerBlock(spot, "minecraft:sandstone", latencies);
            this.idle(3);
            this.hold(ItemData.builder().definition(DIAMOND_PICKAXE).count(1).build());
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, spot, PlayerActionType.BLOCK_PREDICT_DESTROY, spot));
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(spot));
        this.assertNothingFailed();
    }

    // ---- round 14: the ground probe, reach after the move, faces in creative ----

    // A cheat never ends the loading screens of two dimension changes, held about 4 blocks above the floor with its box 0.05 into a column of two stone blocks beside it,
    // its feet 0.05 below the top of the lower one, and breaks dirt by hand in the ticks of a break on the ground. Only a block under the feet that the box is not
    // already in is the ground, so the player is off the ground, and the completion is reported.
    @Test
    void reportsDirtBrokenInTheAirBesideABlockInALoadingScreen() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i floor = this.feet.add(0, -1, 0);
        Vector3i hover = this.feet.add(0, 4, 0);
        for (int dimension : List.of(1, 0)) {
            ChangeDimensionPacket change = new ChangeDimensionPacket();
            change.setDimension(dimension);
            change.setPosition(Vector3f.from(hover.getX() + 0.75F, hover.getY() - 0.05F + 1.62F, hover.getZ() + 0.5F));
            change.setLoadingScreenId(4 + dimension);
            this.server.send(change);
            this.server.send(new Flush());
            this.answerLatencyAfter(ChangeDimensionPacket.class);
            awaitOnLoop(this.session, () -> this.player.pendingDimensionSwitches == 0);
        }
        this.feet = hover;
        this.sendFloor(floor);
        this.put(hover.add(1, 0, 0), "minecraft:stone");
        this.put(hover.add(1, -1, 0), "minecraft:stone");
        this.idle(5);
        Vector3i dirt = this.put(hover.add(0, 0, 1), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> this.breakIn(dirt, 15));
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("too early"), flags.toString());
    }

    // The server launches the player 8 blocks toward dirt 14 blocks away, and in the input of that tick the client clicks the dirt: out of reach of the eyes before the
    // move, but 5.5 blocks from them after it, where the client may have picked it. Boar drops the click, but does not report it.
    @Test
    void dropsAClickInReachOnlyAfterTheMoveOfItsTickWithNoReport() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i home = this.feet;
        this.sendFloor(home.add(-16, -1, 0));
        Vector3i dirt = this.put(home.add(-14, 0, 0), "minecraft:dirt");
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> {
            SetEntityMotionPacket motion = new SetEntityMotionPacket();
            motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
            motion.setMotion(Vector3f.from(-8F, 0, 0));
            this.server.send(motion);
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityMotionPacket.class);
            PlayerAuthInputPacket click = this.input(PlayerActionType.START_BREAK, dirt);
            click.setPosition(Vector3f.from(home.getX() + 0.5F - 8F, home.getY() + 1.62F, home.getZ() + 0.5F));
            click.setDelta(Vector3f.from(-8F * 0.91F * 0.6F, -0.0784F, 0));
            return sent.add(this.send(click));
        });
        assertEquals(List.of(), flags);
        assertEquals(List.of(), actions(sent.getFirst()));
    }

    // The server launches the player 8 blocks away from dirt 6 blocks behind it, and in the next input the client clicks the dirt, which it picked in a frame whose camera
    // was still near where the launch started. The dirt is in range of the eyes at the start of the last input, so the start is kept and not reported.
    @Test
    void takesAClickInTheInputAfterALaunchAtABlockPickedBeforeIt() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i home = this.feet;
        Vector3i behind = home.add(-6, 0, 0);
        this.sendFloor(behind.add(0, -1, 0));
        Vector3i dirt = this.put(behind, "minecraft:dirt");
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> {
            SetEntityMotionPacket motion = new SetEntityMotionPacket();
            motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
            motion.setMotion(Vector3f.from(8F, 0, 0));
            this.server.send(motion);
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityMotionPacket.class);
            PlayerAuthInputPacket launched = this.input();
            launched.setPosition(Vector3f.from(home.getX() + 0.5F + 8F, home.getY() + 1.62F, home.getZ() + 0.5F));
            launched.setDelta(Vector3f.from(8F * 0.91F * 0.6F, -0.0784F, 0));
            this.send(launched);
            PlayerAuthInputPacket click = this.input(PlayerActionType.START_BREAK, dirt);
            click.setPosition(launched.getPosition());
            return sent.add(this.send(click));
        });
        assertEquals(List.of(), flags);
        assertEquals(List.of(PlayerActionType.START_BREAK), actions(sent.getFirst()));
    }

    // The client takes the face of each action from its hit in creative too, so a start with a face out of range is reported there.
    @Test
    void reportsAStartWithABadFaceInCreative() throws Exception {
        this.stand(GameType.CREATIVE);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            PlayerAuthInputPacket start = this.input(PlayerActionType.START_BREAK, dirt);
            start.getPlayerActions().getFirst().setFace(7);
            return this.send(start);
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("with a bad face: face=7"), flags.toString());
        this.assertNothingFailed();
    }

    // ---- a block that comes back ----

    // The client keeps mining the spot of a block it broke while it holds the button, from the tick of the break on (GameMode::continueDestroyBlock keeps the
    // position). The server sends the dirt back, and the client breaks it again 15 ticks after the first break, with no start.
    @Test
    void breaksABlockThatCameBackWithoutAStart() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(dirt, 15);
            this.put(dirt, "minecraft:dirt");
            this.idle(14);
            return sent.add(this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt)));
        });
        assertEquals(List.of(), flags);
        assertEquals(List.of(PlayerActionType.BLOCK_CONTINUE_DESTROY, PlayerActionType.BLOCK_PREDICT_DESTROY), actions(sent.getFirst()));
        assertEquals("minecraft:air", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // The same without server authoritative block breaking, where the second break is only a destroy transaction.
    @Test
    void breaksABlockThatCameBackWithADestroyTransaction() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            this.idle(14);
            this.send(this.destroyInput(dirt));
            this.put(dirt, "minecraft:dirt");
            this.idle(14);
            return sent.add(this.send(this.destroyInput(dirt)));
        });
        assertEquals(List.of(), flags);
        assertTrue(sent.getFirst().getInputData().contains(PlayerAuthInputData.PERFORM_ITEM_INTERACTION));
        assertEquals("minecraft:air", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // The second break counts its ticks from the first: 5 ticks after it is early.
    @Test
    void reportsABlockThatCameBackBrokenTooSoon() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(dirt, 15);
            this.put(dirt, "minecraft:dirt");
            this.idle(4);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt));
        });
        assertEquals(1, flags.size(), flags.toString());
        this.assertNothingFailed();
    }

    // A click on the spot of the last break, on a block that came back, starts the break again from the click. A diamond shovel breaks dirt in 2 ticks.
    @Test
    void breaksABlockThatCameBackClickedInTwoTicks() throws Exception {
        this.stand(GameType.SURVIVAL, DIAMOND_SHOVEL);
        this.hold(ItemData.builder().definition(DIAMOND_SHOVEL).count(1).build());
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(dirt, 2);
            this.idle(3);
            this.put(dirt, "minecraft:dirt");
            return this.breakIn(dirt, 2);
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // A click on the dirt it breaks, 12 ticks into the break: the client keeps the progress but sets the time of the last step to the time of the click, so the click
    // tick adds nothing. The dirt completed in the next input is 2 ticks early.
    @Test
    void reportsDirtClickedAgainDuringItsBreakAndCompletedEarly() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            this.idle(12);
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertEquals("minecraft:dirt", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // ---- the start and the completion of an input ----

    // One input with two breaks of short grass, which has a hardness of 0. The client breaks one block in a tick, so the second break is a nuker's: it is reported,
    // the server gets the first break and the start of the second, Boar's world loses the first block only, and the client gets the second block back.
    @Test
    void reportsAndDropsTheSecondCompletedBreakOfAnInput() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:short_grass");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:short_grass");
        this.client.received.clear();
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> sent.add(this.send(this.input(PlayerActionType.START_BREAK, first, PlayerActionType.BLOCK_PREDICT_DESTROY, first,
                PlayerActionType.START_BREAK, second, PlayerActionType.BLOCK_PREDICT_DESTROY, second))));
        assertEquals(1, flags.size(), flags.toString());
        assertEquals(List.of(PlayerActionType.START_BREAK, PlayerActionType.BLOCK_PREDICT_DESTROY, PlayerActionType.START_BREAK), actions(sent.getFirst()));
        assertEquals("minecraft:air", this.blockAt(first));
        assertEquals("minecraft:short_grass", this.blockAt(second));
        assertTrue(this.blocksTheClientGets().contains(second));
        this.assertNothingFailed();
    }

    // Without server authoritative block breaking the client breaks a block with a destroy transaction, here in the input that starts the break. Boar's world loses the block.
    @Test
    void breaksTheBlockOfADestroyTransaction() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i grass = this.put(this.feet.add(1, 0, 0), "minecraft:short_grass");
        PlayerAuthInputPacket sent = this.send(this.destroyInput(grass, PlayerActionType.START_BREAK, grass));
        assertTrue(sent.getInputData().contains(PlayerAuthInputData.PERFORM_ITEM_INTERACTION));
        assertEquals("minecraft:air", this.blockAt(grass));
        this.assertNothingFailed();
    }

    // A destroy transaction of a block whose break never started is reported. It does not reach the server, and the client gets the block back.
    @Test
    void reportsAndDropsADestroyTransactionWithoutAStart() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i grass = this.put(this.feet.add(1, 0, 0), "minecraft:short_grass");
        this.client.received.clear();
        List<PlayerAuthInputPacket> got = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> got.add(this.send(this.destroyInput(grass))));
        PlayerAuthInputPacket sent = got.getFirst();
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("no break"), flags.toString());
        assertEquals(null, sent.getItemUseTransaction());
        assertTrue(this.blocksTheClientGets().contains(grass));
        assertEquals("minecraft:short_grass", this.blockAt(grass));
        this.assertNothingFailed();
    }

    // A lone BLOCK_PREDICT_DESTROY of obsidian, with no break before it, is reported and does not reach the server.
    @Test
    void reportsAndDropsALoneCompletion() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i obsidian = this.put(this.feet.add(1, 0, 0), "minecraft:obsidian");
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> sent.add(this.send(this.input(PlayerActionType.BLOCK_PREDICT_DESTROY, obsidian))));
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("no break"), flags.toString());
        assertEquals(List.of(), actions(sent.getFirst()));
        assertEquals("minecraft:obsidian", this.blockAt(obsidian));
        this.assertNothingFailed();
    }

    // The same after 30 inputs without actions
    @Test
    void reportsAndDropsALoneCompletionAfterIdleInputs() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i obsidian = this.put(this.feet.add(1, 0, 0), "minecraft:obsidian");
        this.idle(30);
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> sent.add(this.send(this.input(PlayerActionType.BLOCK_PREDICT_DESTROY, obsidian))));
        assertEquals(1, flags.size(), flags.toString());
        assertEquals(List.of(), actions(sent.getFirst()));
        assertEquals("minecraft:obsidian", this.blockAt(obsidian));
        this.assertNothingFailed();
    }

    // No client starts a break more than 12 blocks from its eyes. The player stands on a pillar 12 blocks above the floor when it starts the dirt 6 blocks from the
    // pillar's foot, which is reported, and Boar keeps no break of it: the destroy transaction that comes from the floor 15 ticks later is refused. It is not reported
    // as one with no break, as the client may have gone on with the break Boar dropped.
    @Test
    void reportsAStartOutOfReachAndKeepsNoBreakOfIt() throws Exception {
        this.server.serverAuthoritativeBlockBreaking = false;
        this.stand(GameType.SURVIVAL);
        Vector3i floor = this.feet;
        Vector3i dirt = this.put(floor.add(6, 0, 0), "minecraft:dirt");
        this.put(floor.add(0, 11, 0), "minecraft:stone");
        this.standAt(floor.add(0, 12, 0));
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            this.standAt(floor);
            this.idle(11);
            return this.send(this.destroyInput(dirt));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("START_BREAK out of reach"), flags.toString());
        assertEquals("minecraft:dirt", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // As above, but the client starts other dirt in reach before the destroy transaction of the first dirt comes. Its break is at the other dirt now, so the lone
    // destroy transaction at the first is reported as one with no break.
    @Test
    void reportsACompletionWithNoBreakAtABlockDroppedOutOfReachAfterAStartElsewhere() throws Exception {
        this.server.serverAuthoritativeBlockBreaking = false;
        this.stand(GameType.SURVIVAL);
        Vector3i floor = this.feet;
        Vector3i dirt = this.put(floor.add(6, 0, 0), "minecraft:dirt");
        Vector3i other = this.put(floor.add(-1, 0, 0), "minecraft:dirt");
        this.put(floor.add(0, 11, 0), "minecraft:stone");
        this.standAt(floor.add(0, 12, 0));
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            this.standAt(floor);
            this.send(this.input(PlayerActionType.START_BREAK, other));
            this.idle(10);
            return this.send(this.destroyInput(dirt));
        });
        assertEquals(2, flags.size(), flags.toString());
        assertTrue(flags.get(0).contains("START_BREAK out of reach"), flags.toString());
        assertTrue(flags.get(1).contains("destroy transaction with no break of the block"), flags.toString());
        assertEquals("minecraft:dirt", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // Timer cancels the input that completes the dirt. The server never gets it, so Boar's world keeps the dirt.
    @Test
    void keepsTheBlockOfACompletionInAnInputThatTimerCancels() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            this.idle(14);
            this.sendCancelledNow(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt));
            return null;
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:dirt", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // ---- refusals ----

    // With mitigations on, Boar keeps a break completed too early from the server and sends the client the block back.
    @Test
    void refusesObsidianBrokenAtOnceWithAnEmptyHand() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i obsidian = this.put(this.feet.add(1, 0, 0), "minecraft:obsidian");
        this.client.received.clear();
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> sent.add(this.send(this.input(PlayerActionType.START_BREAK, obsidian, PlayerActionType.BLOCK_PREDICT_DESTROY, obsidian))));
        assertEquals(1, flags.size(), flags.toString());
        assertEquals(List.of(PlayerActionType.START_BREAK), actions(sent.getFirst()));
        assertTrue(this.blocksTheClientGets().contains(obsidian));
        assertEquals("minecraft:obsidian", this.blockAt(obsidian));
        this.assertNothingFailed();
    }

    @Test
    void refusesADestroyTransactionOfObsidianAtOnce() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i obsidian = this.put(this.feet.add(1, 0, 0), "minecraft:obsidian");
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> sent.add(this.send(this.destroyInput(obsidian, PlayerActionType.START_BREAK, obsidian))));
        assertEquals(1, flags.size(), flags.toString());
        assertEquals(null, sent.getFirst().getItemUseTransaction());
        assertEquals("minecraft:obsidian", this.blockAt(obsidian));
        this.assertNothingFailed();
    }

    // ---- the delay between breaks ----

    // While it holds the button, the client waits 250 ms after a break before it goes on to the next block. Dirt, then the dirt next to it in the next input.
    @Test
    void refusesTheNextBreakRightAfterABreak() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:dirt");
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(first, 15);
            return sent.add(this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, second)));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("delay"), flags.toString());
        assertEquals(List.of(), actions(sent.getFirst()));
        this.assertNothingFailed();
    }

    // The 3 inputs after a break and the move in the 4th reach Boar at once, and Timer cancels 2 of them. The delay counts each input, also those Timer cancels, and
    // takes the move in the 4th input, for a client tick that runs early.
    @Test
    void takesAMoveInTheFourthInputWhenTimerCancelsTwoInputsBeforeIt() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:dirt");
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(first, 15);
            this.sendCancelledNow(this.input());
            this.sendCancelledNow(this.input());
            this.timerCredit();
            this.sendNowAndWait(this.input());
            PlayerAuthInputPacket move = this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, second);
            this.sendNowAndWait(move);
            return sent.add(this.awaitInput(move.getTick()));
        });
        assertEquals(List.of(), flags);
        assertEquals(List.of(PlayerActionType.BLOCK_CONTINUE_DESTROY), actions(sent.getFirst()));
        this.assertNothingFailed();
    }

    // The dirt comes back right after the break, and the player is on the ground in the first 2 inputs of the delay, then off it. The client makes no step in the
    // delay, and its first step after it covers each tick since the break at the rate off the ground, so the dirt completed 5 inputs after the break is early.
    @Test
    void reportsABlockThatCameBackCompletedWithTheRateOfTheDelay() throws Exception {
        this.stand(GameType.SURVIVAL, DIAMOND_SHOVEL);
        this.hold(ItemData.builder().definition(DIAMOND_SHOVEL).count(1).build());
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(dirt, 2);
            this.put(dirt, "minecraft:dirt");
            this.timerCredit();
            this.sendNowAndWait(this.input());
            this.sendNowAndWait(this.input());
            for (int i = 0; i < 2; i++) {
                this.offTheGround();
                this.sendNowAndWait(this.input());
            }
            this.offTheGround();
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt));
        });
        assertEquals(1, flags.size(), flags.toString());
        this.assertNothingFailed();
    }

    // With mitigations off, a lone BLOCK_PREDICT_DESTROY, the same after idle inputs and a lone destroy transaction are reported and reach the server, and Boar's world
    // loses their blocks.
    @Test
    void reportsLoneCompletionsWithMitigationsOff() throws Exception {
        this.stand(GameType.SURVIVAL);
        onLoop(this.session, () -> {
            this.player.setDisableMitigations(true);
            return null;
        });
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:obsidian");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:obsidian");
        Vector3i third = this.put(this.feet.add(0, 0, 1), "minecraft:obsidian");
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> {
            sent.add(this.send(this.input(PlayerActionType.BLOCK_PREDICT_DESTROY, first)));
            this.idle(30);
            sent.add(this.send(this.input(PlayerActionType.BLOCK_PREDICT_DESTROY, second)));
            return sent.add(this.send(this.destroyInput(third)));
        });
        assertEquals(3, flags.size(), flags.toString());
        assertTrue(flags.stream().allMatch(flag -> flag.contains("no break")), flags.toString());
        assertEquals(List.of(PlayerActionType.BLOCK_PREDICT_DESTROY), actions(sent.get(0)));
        assertEquals(List.of(PlayerActionType.BLOCK_PREDICT_DESTROY), actions(sent.get(1)));
        assertTrue(sent.get(2).getItemUseTransaction() != null);
        for (Vector3i block : List.of(first, second, third)) {
            assertEquals("minecraft:air", this.blockAt(block));
        }
        this.assertNothingFailed();
    }

    // A frame hitch: the client's timer drops all but 0.1 s of a long frame (Timer::advanceTime 0x108c41c1c), so it can move on to the next block 250 ms after a break
    // with one tick between. On a connection with large jitter the input of that tick can reach Boar right after the break, which the jitter as tolerance allows.
    @Test
    void takesTheNextBlockRightAfterABreakAfterAFrameHitchWithLargeJitter() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:dirt");
        Thread.sleep(800);
        for (int i = 0; i < 15; i++) {
            this.sendNow(this.input());
        }
        this.send(this.input());
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(first, 15);
            return sent.add(this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, second)));
        });
        assertEquals(List.of(), flags);
        assertEquals(List.of(PlayerActionType.BLOCK_CONTINUE_DESTROY), actions(sent.getFirst()));
        this.assertNothingFailed();
    }

    // After a long stall Timer cancels the inputs of an honest client, also one that moves on to the next block. The server never gets it, so Boar takes the move
    // without a report.
    @Test
    void takesAMoveInTheDelayInAnInputThatTimerCancels() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(first, 15);
            this.sendCancelledNow(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, second));
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A click right after a break, off the ground. The client makes no step while it waits, and returns before it sets the time of the last step
    // (GameMode::continueDestroyBlock), so its first step after the delay covers each tick since the click at the rate of that tick. On the ground by then, it breaks
    // sandstone with a diamond pickaxe, which takes 3 ticks on the ground, in the 4th tick after the click.
    @Test
    void breaksABlockClickedInTheDelayAtTheRateAfterIt() throws Exception {
        this.stand(GameType.SURVIVAL, DIAMOND_PICKAXE);
        this.hold(ItemData.builder().definition(DIAMOND_PICKAXE).count(1).build());
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:sandstone");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:sandstone");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(first, 3);
            this.offTheGround();
            this.send(this.input(PlayerActionType.START_BREAK, second));
            for (int i = 0; i < 3; i++) {
                this.offTheGround();
                this.send(this.input());
            }
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, second, PlayerActionType.BLOCK_PREDICT_DESTROY, second));
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(second));
        this.assertNothingFailed();
    }

    // A move waits for the end of the delay, so the client makes each step after it at the rate of its own tick. A cheat sends the inputs of the delay at once, moves
    // off the ground, and completes the sandstone on landing 4 ticks later, within 350 ms of the break. Off the ground a diamond pickaxe is 5 times slower.
    @Test
    void reportsABlockReachedByAMoveAndCompletedOnLanding() throws Exception {
        this.stand(GameType.SURVIVAL, DIAMOND_PICKAXE);
        this.hold(ItemData.builder().definition(DIAMOND_PICKAXE).count(1).build());
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:sandstone");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:sandstone");
        // Timer's credit for the inputs sent at once
        Thread.sleep(800);
        this.send(this.input());
        List<Long> accepted = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(first, 3);
            accepted.add(onLoop(this.session, () -> this.player.acceptedInputCount));
            for (int i = 0; i < 3; i++) {
                this.sendNowAndWait(this.input());
            }
            this.offTheGround();
            this.sendNowAndWait(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, second));
            for (int i = 0; i < 3; i++) {
                this.offTheGround();
                this.sendNowAndWait(this.input());
            }
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, second, PlayerActionType.BLOCK_PREDICT_DESTROY, second));
        });
        // Timer took all 8 inputs after the break.
        assertEquals(accepted.getFirst() + 8, (long) onLoop(this.session, () -> this.player.acceptedInputCount));
        assertEquals(1, flags.size(), flags.toString());
        assertEquals("minecraft:sandstone", this.blockAt(second));
        this.assertNothingFailed();
    }

    @Test
    void reportsTheNextBreakRightAfterABreakWithMitigationsOff() throws Exception {
        this.stand(GameType.SURVIVAL);
        onLoop(this.session, () -> {
            this.player.setDisableMitigations(true);
            return null;
        });
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:dirt");
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(first, 15);
            return sent.add(this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, second)));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertEquals(List.of(PlayerActionType.BLOCK_CONTINUE_DESTROY), actions(sent.getFirst()));
        this.assertNothingFailed();
    }

    // The next block 5 inputs later, 250 ms at 50 ms an input.
    @Test
    void takesTheNextBreakAfterTheDelay() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(first, 15);
            this.idle(4);
            this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, second));
            this.idle(14);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, second, PlayerActionType.BLOCK_PREDICT_DESTROY, second));
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(second));
        this.assertNothingFailed();
    }

    // A lag spike: the 5 inputs of the delay reach Boar in one burst. The client's ticks still count.
    @Test
    void takesTheNextBreakAfterTheDelayInABurst() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:dirt");
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(first, 15);
            List<PlayerAuthInputPacket> burst = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                burst.add(this.input());
            }
            burst.add(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, second));
            Thread.sleep(50);
            burst.forEach(this.client.session.get()::sendPacket);
            return sent.add(this.awaitInput(burst.getLast().getTick()));
        });
        assertEquals(List.of(), flags);
        assertEquals(List.of(PlayerActionType.BLOCK_CONTINUE_DESTROY), actions(sent.getFirst()));
        this.assertNothingFailed();
    }

    // A late client tick: the client stalls 300 ms after the break, then goes on to the next block in its next tick.
    @Test
    void takesTheNextBreakAfterALateTick() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:dirt");
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(first, 15);
            Thread.sleep(300);
            return sent.add(this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, second)));
        });
        assertEquals(List.of(), flags);
        assertEquals(List.of(PlayerActionType.BLOCK_CONTINUE_DESTROY), actions(sent.getFirst()));
        this.assertNothingFailed();
    }

    // A release (ABORT_BREAK) ends the delay, and a new click starts the next break at once.
    @Test
    void takesAClickRightAfterARelease() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:short_grass");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(first, 15);
            this.send(this.input(PlayerActionType.ABORT_BREAK, first));
            return this.send(this.input(PlayerActionType.START_BREAK, second, PlayerActionType.BLOCK_PREDICT_DESTROY, second));
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(second));
        this.assertNothingFailed();
    }

    // Short grass held: the client moves to the next grass, breaks it at a full step in the tick after, sets no delay, and moves to the next grass in the tick after that.
    @Test
    void takesInstantBreaksInARowWhileHeld() throws Exception {
        this.stand(GameType.SURVIVAL);
        List<Vector3i> blocks = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            blocks.add(this.put(this.feet.add(i + 1, 0, 0), "minecraft:short_grass"));
        }
        List<String> flags = this.breakFlagsWhile(() -> {
            for (Vector3i grass : blocks) {
                this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, grass));
                this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, grass, PlayerActionType.BLOCK_PREDICT_DESTROY, grass));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // In legacy mode a move to another block is an ABORT_BREAK at the old block and a START_BREAK at the new one in one input, and it keeps the delay.
    @Test
    void refusesALegacyMoveRightAfterABreak() throws Exception {
        this.server.serverAuthoritativeBlockBreaking = false;
        this.stand(GameType.SURVIVAL);
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:dirt");
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, first));
            this.idle(14);
            this.send(this.destroyInput(first));
            return sent.add(this.send(this.input(PlayerActionType.ABORT_BREAK, first, PlayerActionType.START_BREAK, second)));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("delay"), flags.toString());
        assertEquals(List.of(PlayerActionType.ABORT_BREAK), actions(sent.getFirst()));
        this.assertNothingFailed();
    }

    // A server authoritative client moves with BLOCK_CONTINUE_DESTROY, so an ABORT_BREAK and a START_BREAK in one input right after a break are a release and a press,
    // which the client may make in one tick.
    @Test
    void takesAReleaseAndAPressInOneInputRightAfterABreak() throws Exception {
        this.server.serverAuthoritativeBlockBreaking = true;
        this.stand(GameType.SURVIVAL);
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:dirt");
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(first, 15);
            return sent.add(this.send(this.input(PlayerActionType.ABORT_BREAK, first, PlayerActionType.START_BREAK, second)));
        });
        assertEquals(List.of(), flags);
        assertEquals(List.of(PlayerActionType.ABORT_BREAK, PlayerActionType.START_BREAK), actions(sent.getFirst()));
        this.assertNothingFailed();
    }

    // The dirt comes back right after the break while the button is held, and Boar sees the player off the ground in the 4 ticks of the delay, then on it. The client
    // makes no step in the delay, and its first step after it covers each tick since the break on the ground, so it breaks the dirt again 15 ticks after the first break.
    @Test
    void breaksABlockThatCameBackOnTheGroundAfterTheDelay() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(dirt, 15);
            this.put(dirt, "minecraft:dirt");
            for (int i = 0; i < 4; i++) {
                onLoop(this.session, () -> {
                    this.player.entityContext.addOrRemoveComponent(OnGroundFlagComponent.TYPE, false);
                    return null;
                });
                this.send(this.input());
            }
            this.idle(10);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt));
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // The client ends a break whose block is gone once the delay is over: its ray hits nothing or another block. A cheat that sends no ABORT_BREAK keeps the spot of
    // the dirt it broke, and the dirt placed there 20 inputs later is a new break that has made no progress.
    @Test
    void refusesABlockPlacedOnTheSpotOfAnOldBreakAtOnce() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(dirt, 15);
            this.idle(20);
            this.put(dirt, "minecraft:dirt");
            return sent.add(this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt)));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertEquals(List.of(PlayerActionType.BLOCK_CONTINUE_DESTROY), actions(sent.getFirst()));
        this.assertNothingFailed();
    }

    // A click does not end the delay: GameMode::startDestroyBlock leaves its end as it is. A move to a third block right after the click is refused.
    @Test
    void refusesAMoveRightAfterAClickInTheDelay() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:dirt");
        Vector3i third = this.put(this.feet.add(0, 0, 1), "minecraft:dirt");
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(first, 15);
            this.sendNow(this.input(PlayerActionType.START_BREAK, second));
            return sent.add(this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, third)));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("delay"), flags.toString());
        assertEquals(List.of(), actions(sent.getFirst()));
        this.assertNothingFailed();
    }

    // With mitigations off the second completed break of an input reaches the server, so Boar's world loses its block too until the server answers.
    @Test
    void takesTheBlockOfTheSecondBreakOfAnInputWithMitigationsOff() throws Exception {
        this.stand(GameType.SURVIVAL);
        onLoop(this.session, () -> {
            this.player.setDisableMitigations(true);
            return null;
        });
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:short_grass");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:short_grass");
        List<String> flags = this.breakFlagsWhile(() -> this.send(this.input(PlayerActionType.START_BREAK, first, PlayerActionType.BLOCK_PREDICT_DESTROY, first,
                PlayerActionType.START_BREAK, second, PlayerActionType.BLOCK_PREDICT_DESTROY, second)));
        assertEquals(1, flags.size(), flags.toString());
        assertEquals("minecraft:air", this.blockAt(first));
        assertEquals("minecraft:air", this.blockAt(second));
        this.assertNothingFailed();
    }

    // ---- breaks the server refuses ----

    // The server sends back each block the player breaks, and the client does not get those blocks yet. Once the client shows as many such gaps as the ghost block chain
    // limit, Boar keeps the next break from the server.
    @Test
    void refusesABreakOverTheLimitOfRefusedBreaks() throws Exception {
        this.breakPastTheLimitOfRefusedBreaks(false, false);
    }

    // Boar's own update is not the server's answer, so the refusal after it still counts.
    @Test
    void countsARefusedBreakThatBoarResyncedFirst() throws Exception {
        this.breakPastTheLimitOfRefusedBreaks(true, false);
    }

    // The client answers the latency after Boar's resync but not the one after the server's refusal, so it still shows the gap.
    @Test
    void countsARefusedBreakWhileTheClientHasOnlyBoarsResync() throws Exception {
        this.breakPastTheLimitOfRefusedBreaks(true, true);
    }

    // The player breaks one block more than the limit of refused breaks. Boar may resync the first block before the server sends it back, and the client may answer that.
    private void breakPastTheLimitOfRefusedBreaks(boolean resyncFirst, boolean answerResync) throws Exception {
        this.stand(GameType.SURVIVAL);
        int limit = Boar.getConfig().maxGhostBlockChain();
        List<Vector3i> blocks = new ArrayList<>();
        for (int i = 0; i <= limit; i++) {
            // Along x at the feet, then over the head.
            Vector3i offset = i < 10 ? Vector3i.from(i < 5 ? i - 5 : i - 4, 0, 0) : Vector3i.from(0, 2 + i - 10, 0);
            blocks.add(this.put(this.feet.add(offset), "minecraft:short_grass"));
        }
        int grass = this.table().firstIndex("minecraft:short_grass");
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        for (Vector3i block : blocks) {
            sent.add(this.send(this.input(PlayerActionType.START_BREAK, block, PlayerActionType.BLOCK_PREDICT_DESTROY, block)));
            List<NetworkStackLatencyPacket> resync = List.of();
            if (resyncFirst && block == blocks.getFirst()) {
                onLoop(this.session, () -> {
                    this.player.ghostBlocks.syncBlock(block);
                    return null;
                });
                resync = this.latencyAfter(UpdateBlockPacket.class);
            }
            UpdateBlockPacket back = new UpdateBlockPacket();
            back.setBlockPosition(block);
            back.setDataLayer(0);
            back.setDefinition(Definitions.ANY_BLOCK.getDefinition(grass));
            back.getFlags().addAll(UpdateBlockPacket.FLAG_ALL_PRIORITY);
            this.server.send(back);
            this.server.send(new Flush());
            this.client.await(UpdateBlockPacket.class);
            if (answerResync) {
                for (NetworkStackLatencyPacket latency : resync) {
                    this.answer(latency);
                }
            }
        }
        for (int i = 0; i < limit; i++) {
            assertEquals(List.of(PlayerActionType.START_BREAK, PlayerActionType.BLOCK_PREDICT_DESTROY), actions(sent.get(i)), "break " + i);
        }
        assertEquals(List.of(PlayerActionType.START_BREAK), actions(sent.getLast()));
        this.assertNothingFailed();
    }

    // The server allows the break of the stone with no update, the player places stone back there, and the server sends that stone. That is no refusal, so at a limit
    // of 1 the next break reaches the server.
    @Test
    void takesTheNextBreakAfterThePlayerPutsTheBrokenBlockBack() throws Exception {
        this.placeOnABrokenBlockAtALimitOfOne(false);
    }

    // The player places a torch where it broke the stone, before the server sends the stone back. Until it gets the stone the client shows a torch it can walk
    // through, so the refusal counts and at a limit of 1 the next break is kept from the server.
    @Test
    void countsARefusedBreakUnderATorchPlacedBeforeTheRefusal() throws Exception {
        this.placeOnABrokenBlockAtALimitOfOne(true);
    }

    // The player breaks the stone east of the feet and places stone or a torch there. The server sends back the stone, and the client does not answer. Then the
    // player breaks the grass west of the feet.
    private void placeOnABrokenBlockAtALimitOfOne(boolean torch) throws Exception {
        int old = Boar.getConfig().maxGhostBlockChain();
        Boar.getConfig().setMaxGhostBlockChain(1);
        try {
            this.stand(GameType.CREATIVE, TORCH);
            Vector3i spot = this.put(this.feet.add(1, 0, 0), this.stoneRuntimeId);
            Vector3i grass = this.put(this.feet.add(-1, 0, 0), "minecraft:short_grass");
            int torchId = this.table().firstIndex("minecraft:torch");
            ItemData inHand;
            if (torch) {
                inHand = ItemData.builder().definition(TORCH).count(64).blockDefinition(Definitions.ANY_BLOCK.getDefinition(torchId)).build();
                this.hold(inHand);
            } else {
                inHand = this.stones();
                this.holdStones(this.session, this.player, 0);
            }
            PlayerAuthInputPacket first = this.send(this.input(PlayerActionType.START_BREAK, spot, PlayerActionType.BLOCK_PREDICT_DESTROY, spot));
            awaitOnLoop(this.session, () -> this.player.compensatedWorld.getRawBlockAt(spot.getX(), spot.getY(), spot.getZ(), 0) == this.airRuntimeId);
            Vector3f eyes = Vector3f.from(this.feet.getX() + 0.5F, this.feet.getY() + 1.62F, this.feet.getZ() + 0.5F);
            this.client.session.get().sendPacket(this.place(spot.add(0, -1, 0), eyes, inHand));
            awaitOnLoop(this.session, () -> this.player.ghostBlocks.isUnansweredPlacement(spot));
            this.sendBack(spot, this.stoneRuntimeId);
            PlayerAuthInputPacket last = this.send(this.input(PlayerActionType.START_BREAK, grass, PlayerActionType.BLOCK_PREDICT_DESTROY, grass));
            assertEquals(List.of(PlayerActionType.START_BREAK, PlayerActionType.BLOCK_PREDICT_DESTROY), actions(first));
            assertEquals(torch ? List.of(PlayerActionType.START_BREAK) : List.of(PlayerActionType.START_BREAK, PlayerActionType.BLOCK_PREDICT_DESTROY), actions(last));
            this.assertNothingFailed();
        } finally {
            Boar.getConfig().setMaxGhostBlockChain(old);
        }
    }

    // The server sends this block here, which the client gets but does not answer yet.
    private void sendBack(Vector3i position, int runtimeId) throws Exception {
        UpdateBlockPacket update = new UpdateBlockPacket();
        update.setBlockPosition(position);
        update.setDataLayer(0);
        update.setDefinition(Definitions.ANY_BLOCK.getDefinition(runtimeId));
        update.getFlags().addAll(UpdateBlockPacket.FLAG_ALL_PRIORITY);
        this.server.send(update);
        this.server.send(new Flush());
        while (true) {
            UpdateBlockPacket got = this.client.await(UpdateBlockPacket.class);
            if (got.getBlockPosition().equals(position) && got.getDataLayer() == 0 && got.getDefinition().getRuntimeId() == runtimeId) {
                return;
            }
        }
    }

    // Without server authoritative block breaking a nuker sends a destroy transaction for each block it started in the input. The client breaks one block in a tick,
    // so the second is reported and does not reach the server. The first may be the click of the next tick, whose start comes in the next input, so it reaches the
    // server and is reported when that input does not bring the start.
    @Test
    void reportsTheSecondDestroyTransactionOfAnInput() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:short_grass");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:short_grass");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, first, PlayerActionType.START_BREAK, second));
            this.client.session.get().sendPacket(this.destroyTransaction(first));
            this.client.session.get().sendPacket(this.destroyTransaction(second));
            return this.send(this.input());
        });
        assertEquals(2, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("after another completion"), flags.toString());
        assertTrue(flags.get(1).contains("no break"), flags.toString());
        assertEquals("minecraft:air", this.blockAt(first));
        assertEquals("minecraft:short_grass", this.blockAt(second));
        this.assertNothingFailed();
    }

    // A client without server authoritative block breaking puts the START_BREAK of a click in the input of its tick, then breaks the grass at once, and sends the
    // destroy transaction on its own when the input already has a transaction (ClientGameModeMessenger::sendTryDestroyBlock 0x1041df888). The transaction comes
    // before the input of its start, and the break reaches the server with no report.
    @Test
    void breaksGrassWhoseDestroyTransactionCameBeforeTheInputOfItsStart() throws Exception {
        this.server.serverAuthoritativeBlockBreaking = false;
        this.stand(GameType.SURVIVAL);
        Vector3i grass = this.put(this.feet.add(1, 0, 0), "minecraft:short_grass");
        this.client.received.clear();
        List<String> flags = this.breakFlagsWhile(() -> {
            this.client.session.get().sendPacket(this.destroyTransaction(grass));
            return this.send(this.input(PlayerActionType.START_BREAK, grass));
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(grass));
        assertFalse(this.blocksTheClientGets().contains(grass));
        this.assertNothingFailed();
    }

    // The same, but the next input brings no start: the transaction reached the server and is reported then.
    @Test
    void reportsADestroyTransactionBeforeAnInputWithoutItsStart() throws Exception {
        this.server.serverAuthoritativeBlockBreaking = false;
        this.stand(GameType.SURVIVAL);
        Vector3i grass = this.put(this.feet.add(1, 0, 0), "minecraft:short_grass");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.client.session.get().sendPacket(this.destroyTransaction(grass));
            return this.send(this.input());
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("no break"), flags.toString());
        assertEquals("minecraft:air", this.blockAt(grass));
        this.assertNothingFailed();
    }

    // Stone does not break at the click, so a destroy transaction of stone with no break before its input is reported and does not reach the server.
    @Test
    void reportsAndDropsADestroyTransactionOfStoneBeforeItsInput() throws Exception {
        this.server.serverAuthoritativeBlockBreaking = false;
        this.stand(GameType.SURVIVAL);
        Vector3i stone = this.put(this.feet.add(1, 0, 0), "minecraft:stone");
        this.client.received.clear();
        List<String> flags = this.breakFlagsWhile(() -> {
            this.client.session.get().sendPacket(this.destroyTransaction(stone));
            return this.send(this.input(PlayerActionType.START_BREAK, stone));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("no break"), flags.toString());
        assertEquals("minecraft:stone", this.blockAt(stone));
        assertTrue(this.blocksTheClientGets().contains(stone));
        this.assertNothingFailed();
    }

    // A diamond shovel breaks dirt in 2 ticks after the click. The destroy transaction of the second tick comes before that tick's input, so before Boar counts the
    // tick's step, and it is not reported.
    @Test
    void breaksDirtWithAShovelByADestroyTransactionBeforeTheInputOfItsTick() throws Exception {
        this.server.serverAuthoritativeBlockBreaking = false;
        this.stand(GameType.SURVIVAL, DIAMOND_SHOVEL);
        ItemData shovel = ItemData.builder().definition(DIAMOND_SHOVEL).count(1).build();
        this.hold(shovel);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            this.send(this.input());
            this.client.session.get().sendPacket(this.destroyTransaction(dirt, shovel));
            return this.send(this.input());
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // The same transaction a tick earlier, in the first tick after the click, is reported.
    @Test
    void reportsADestroyTransactionOfDirtWithAShovelOneTickEarly() throws Exception {
        this.server.serverAuthoritativeBlockBreaking = false;
        this.stand(GameType.SURVIVAL, DIAMOND_SHOVEL);
        ItemData shovel = ItemData.builder().definition(DIAMOND_SHOVEL).count(1).build();
        this.hold(shovel);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            this.client.session.get().sendPacket(this.destroyTransaction(dirt, shovel));
            return this.send(this.input());
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("too early"), flags.toString());
        assertEquals("minecraft:dirt", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // No client sends a face out of range. A start with one is reported, and Boar keeps no break of it, so the destroy transaction 15 ticks later is reported too.
    @Test
    void reportsAStartWithABadFaceAndKeepsNoBreakOfIt() throws Exception {
        this.server.serverAuthoritativeBlockBreaking = false;
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        PlayerAuthInputPacket start = this.input(PlayerActionType.START_BREAK, dirt);
        start.getPlayerActions().getFirst().setFace(6);
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(start);
            this.idle(14);
            return this.send(this.destroyInput(dirt));
        });
        assertEquals(2, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("bad face"), flags.toString());
        assertTrue(flags.getLast().contains("no break"), flags.toString());
        assertEquals("minecraft:dirt", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // The client starts a break of a block its item cannot mine, and its steps there add nothing until the player holds an item that can: a custom block that only
    // a custom pickaxe mines, in 0.2 seconds, so 6 ticks. Boar drops the start, but the client completes the block in the 6th tick after the player takes the pickaxe,
    // with no report.
    @Test
    void breaksABlockClickedWithAnItemThatCannotMineItOnceThePlayerHoldsOneThatCan() throws Exception {
        SimpleItemDefinition pickaxe = new SimpleItemDefinition("cubecraft:pickaxe", 5001, ItemVersion.DATA_DRIVEN, true, NbtMap.builder().putCompound("components", NbtMap.EMPTY).build());
        SimpleItemDefinition stick = new SimpleItemDefinition("cubecraft:stick", 5002, ItemVersion.DATA_DRIVEN, true, NbtMap.builder().putCompound("components", NbtMap.EMPTY).build());
        NbtMap pickaxeOnly = NbtMap.builder().putFloat("value", -1).putList("item_specific_speeds", NbtType.COMPOUND,
                NbtMap.builder().putCompound("item", NbtMap.builder().putString("Name", "cubecraft:pickaxe").build()).putFloat("destroy_speed", 0.2F).build()).build();
        // cubecraft:strongbox sorts after stone and air by name hash, so it moves neither.
        BlockPropertyData strongbox = new BlockPropertyData("cubecraft:strongbox", NbtMap.builder()
                .putCompound("components", NbtMap.builder().putCompound("minecraft:destructible_by_mining", pickaxeOnly).build())
                .putCompound("vanilla_block_data", NbtMap.builder().putInt("block_id", 0).build())
                .build());
        this.stand(GameType.SURVIVAL, login -> new BoarSessionTest.AddsCustomBlocks(processors.apply(login), false, List.of(strongbox)), pickaxe, stick);
        this.hold(ItemData.builder().definition(stick).count(1).build());
        Vector3i box = this.putFirstCustomBlock(this.feet.add(1, 0, 0));
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> {
            sent.add(this.send(this.input(PlayerActionType.START_BREAK, box)));
            this.idle(5);
            this.hold(ItemData.builder().definition(pickaxe).count(1).build());
            this.idle(5);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, box, PlayerActionType.BLOCK_PREDICT_DESTROY, box));
        });
        assertEquals(List.of(), flags);
        assertEquals(List.of(), actions(sent.getFirst()));
        assertTrue(onLoop(this.session, () -> this.player.compensatedWorld.getBlockState(box, 0).isAir()));
        this.assertNothingFailed();
    }

    // In creative a held break moves to the next block with no message, and in legacy mode the client sends nothing before it breaks that block but the destroy
    // transaction. Each block the held button breaks after the first click is taken with no report.
    @Test
    void breaksTheBlocksOfAHeldBreakInCreativeInLegacyMode() throws Exception {
        this.server.serverAuthoritativeBlockBreaking = false;
        this.stand(GameType.CREATIVE);
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:stone");
        Vector3i second = this.put(this.feet.add(2, 0, 0), "minecraft:stone");
        Vector3i third = this.put(this.feet.add(3, 0, 0), "minecraft:stone");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.destroyInput(first, PlayerActionType.START_BREAK, first));
            this.idle(5);
            this.send(this.destroyInput(second));
            this.idle(5);
            return this.send(this.destroyInput(third));
        });
        assertEquals(List.of(), flags);
        assertEquals(List.of("minecraft:air", "minecraft:air", "minecraft:air"), List.of(this.blockAt(first), this.blockAt(second), this.blockAt(third)));
        this.assertNothingFailed();
    }

    // The client gets the dirt before Boar does, which still has air there when the start comes, and gets the dirt in the next input. Boar times the break from the
    // start it dropped, so the completion 15 ticks after it is not reported.
    @Test
    void breaksDirtThatBoarGotAfterItsStart() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.feet.add(1, 0, 0);
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            this.idle(1);
            this.put(dirt, "minecraft:dirt");
            this.idle(13);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt));
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // A cheat starts a break where Boar has air, the server then puts obsidian there, and the cheat completes it in the next input. Timed from the dropped start,
    // the completion is too early, and with mitigations off it is reported.
    @Test
    void reportsObsidianCompletedRightAfterItCameWhereAStartWasDropped() throws Exception {
        this.stand(GameType.SURVIVAL);
        onLoop(this.session, () -> {
            this.player.setDisableMitigations(true);
            return null;
        });
        Vector3i spot = this.feet.add(1, 0, 0);
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, spot));
            this.put(spot, "minecraft:obsidian");
            return this.send(this.input(PlayerActionType.BLOCK_PREDICT_DESTROY, spot));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("too early"), flags.toString());
        this.assertNothingFailed();
    }

    // A cheat starts a break where Boar has air, waits 40 inputs, and completes the dirt the server then puts there in the next input, in legacy mode with the destroy
    // transaction alone. No block was on its way to the client there, so only the first ticks after the dropped start count, and the completion is too early.
    @Test
    void reportsDirtCompletedRightAfterItCameLongAfterAStartOnAir() throws Exception {
        this.server.serverAuthoritativeBlockBreaking = false;
        this.stand(GameType.SURVIVAL);
        Vector3i spot = this.feet.add(1, 0, 0);
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, spot));
            this.idle(40);
            this.put(spot, "minecraft:dirt");
            return this.send(this.destroyInput(spot));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("too early"), flags.toString());
        assertEquals("minecraft:dirt", this.blockAt(spot));
        this.assertNothingFailed();
    }

    // The same with server authoritative block breaking
    @Test
    void reportsDirtContinuedRightAfterItCameLongAfterAStartOnAir() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i spot = this.feet.add(1, 0, 0);
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, spot));
            this.idle(40);
            this.put(spot, "minecraft:dirt");
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, spot, PlayerActionType.BLOCK_PREDICT_DESTROY, spot));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("too early"), flags.toString());
        assertEquals("minecraft:dirt", this.blockAt(spot));
        this.assertNothingFailed();
    }

    // The client gets the dirt and starts its break, and Boar gets the dirt 2 inputs later with the client's answer. Each tick since the dropped start counts, and the
    // completion 15 ticks after the start is not reported.
    @Test
    void breaksDirtTheClientHadBeforeBoar() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i spot = this.feet.add(1, 0, 0);
        List<String> flags = this.breakFlagsWhile(() -> {
            List<NetworkStackLatencyPacket> latencies = this.sendBlock(spot, "minecraft:dirt");
            this.send(this.input(PlayerActionType.START_BREAK, spot));
            this.idle(2);
            this.answerBlock(spot, "minecraft:dirt", latencies);
            this.idle(12);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, spot, PlayerActionType.BLOCK_PREDICT_DESTROY, spot));
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(spot));
        this.assertNothingFailed();
    }

    // The server moves the player to another dimension and back during a break, and the client, with its loading screen still up, holds the break on the same dirt
    // once its world is back. Boar does not know the client's ground flag in the loading screen, so those ticks count on the ground, and the completion is not reported.
    @Test
    void breaksDirtHeldThroughTwoDimensionChanges() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i spot = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        Vector3i floor = this.feet.add(0, -1, 0);
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, spot));
            this.idle(3);
            for (int dimension : List.of(1, 0)) {
                ChangeDimensionPacket change = new ChangeDimensionPacket();
                change.setDimension(dimension);
                change.setPosition(this.startGame.getPlayerPosition());
                this.server.send(change);
                this.server.send(new Flush());
                this.answerLatencyAfter(ChangeDimensionPacket.class);
                awaitOnLoop(this.session, () -> this.player.pendingDimensionSwitches == 0);
                this.idle(3);
            }
            this.sendChunk(floor.getX() >> 4, floor.getZ() >> 4, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
            awaitOnLoop(this.session, () -> this.player.compensatedWorld.getChunk(floor.getX() >> 4, floor.getZ() >> 4) != null);
            onLoop(this.session, () -> {
                this.player.setPos(new Vec3(floor.getX() + 0.5F, 1, floor.getZ() + 0.5F));
                return null;
            });
            this.put(spot, "minecraft:dirt");
            this.idle(15);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, spot, PlayerActionType.BLOCK_PREDICT_DESTROY, spot));
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(spot));
        this.assertNothingFailed();
    }

    // A cheat starts a break where Boar has air, and holds back its answer to the dirt the server puts there 10 inputs later for 20 more inputs. The client answers
    // before its next input, so the dirt was its own for the late inputs before Boar got it at most, and the completion right after is too early.
    @Test
    void reportsDirtCompletedRightAfterAHeldBackAnswer() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i spot = this.feet.add(1, 0, 0);
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, spot));
            this.idle(10);
            List<NetworkStackLatencyPacket> latencies = this.sendBlock(spot, "minecraft:dirt");
            this.idle(20);
            this.answerBlock(spot, "minecraft:dirt", latencies);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, spot, PlayerActionType.BLOCK_PREDICT_DESTROY, spot));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("too early"), flags.toString());
        assertEquals("minecraft:dirt", this.blockAt(spot));
        this.assertNothingFailed();
    }

    // Boar measures reach from the eyes at the end of the last input to the closest point of the block. The client moved fast toward the grass in its tick and
    // breaks it at once, 11.4 blocks from those eyes, and 12.1 from the feet to the corner of the grass, which is not reported.
    @Test
    void breaksGrassAtTheEdgeOfReachAfterAFastMoveTowardIt() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.standAt(Vector3i.from((this.feet.getX() & ~15) + 1, this.feet.getY(), (this.feet.getZ() & ~15) + 1));
        Vector3i grass = this.put(this.feet.add(11, 0, 5), "minecraft:short_grass");
        List<String> flags = this.breakFlagsWhile(() -> this.send(this.input(PlayerActionType.START_BREAK, grass, PlayerActionType.BLOCK_PREDICT_DESTROY, grass)));
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(grass));
        this.assertNothingFailed();
    }

    // The player holds a sword for the first 10 ticks of a break Boar dropped, and then a diamond pickaxe, which breaks stone in 6 ticks. Each tick counts at the
    // rate of its own item, so a completion 3 ticks after the swap is too early.
    @Test
    void timesEachTickOfADroppedBreakAtTheRateOfItsOwnItem() throws Exception {
        this.stand(GameType.SURVIVAL, DIAMOND_PICKAXE, DIAMOND_SWORD);
        this.hold(ItemData.builder().definition(DIAMOND_SWORD).count(1).build());
        Vector3i spot = this.feet.add(1, 0, 0);
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, spot));
            this.put(spot, "minecraft:stone");
            this.idle(10);
            this.hold(ItemData.builder().definition(DIAMOND_PICKAXE).count(1).build());
            this.idle(1);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, spot, PlayerActionType.BLOCK_PREDICT_DESTROY, spot));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("too early"), flags.toString());
        assertEquals("minecraft:stone", this.blockAt(spot));
        this.assertNothingFailed();
    }

    // With server authoritative block breaking the client sends no destroy transaction on its own, so one before the input of a torch's start is reported and
    // refused.
    @Test
    void refusesADestroyTransactionBeforeItsInputWithServerAuthoritativeBreaking() throws Exception {
        this.server.serverAuthoritativeBlockBreaking = true;
        this.stand(GameType.SURVIVAL);
        Vector3i torch = this.put(this.feet.add(1, 0, 0), "minecraft:torch");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.client.session.get().sendPacket(this.destroyTransaction(torch));
            return this.send(this.input(PlayerActionType.START_BREAK, torch));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("server authoritative"), flags.toString());
        assertEquals("minecraft:torch", this.blockAt(torch));
        this.assertNothingFailed();
    }

    // The client may hold a break it moved in creative only until its first survival step, a few ticks after creative. Obsidian completed at once 20 inputs later is
    // reported.
    @Test
    void reportsObsidianCompletedAtOnceLongAfterCreative() throws Exception {
        this.stand(GameType.CREATIVE);
        Vector3i stone = this.put(this.feet.add(1, 0, 0), "minecraft:stone");
        Vector3i obsidian = this.put(this.feet.add(-1, 0, 0), "minecraft:obsidian");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, stone, PlayerActionType.BLOCK_PREDICT_DESTROY, stone));
            this.idle(1);
            this.gameType(GameType.SURVIVAL);
            this.idle(20);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, obsidian, PlayerActionType.BLOCK_PREDICT_DESTROY, obsidian));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("too early"), flags.toString());
        assertEquals("minecraft:obsidian", this.blockAt(obsidian));
        this.assertNothingFailed();
    }

    // In creative the client moved its held break onto the dirt with no message. Back in survival its first step covers every tick since its last one, so it
    // completes the dirt at once, which is taken with no report.
    @Test
    void takesTheFirstCompletionAfterCreativeWithNoReport() throws Exception {
        this.stand(GameType.CREATIVE);
        Vector3i stone = this.put(this.feet.add(1, 0, 0), "minecraft:stone");
        Vector3i dirt = this.put(this.feet.add(-1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, stone, PlayerActionType.BLOCK_PREDICT_DESTROY, stone));
            this.idle(1);
            this.gameType(GameType.SURVIVAL);
            this.idle(4);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt));
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // A destroy transaction of dirt with no break is reported also at the edge of reach, 11.4 blocks from the eyes and 12.1 from the feet to the corner of the dirt.
    // The transaction check takes one farther away.
    @Test
    void reportsADestroyTransactionWithNoBreakAtTheEdgeOfReach() throws Exception {
        this.server.serverAuthoritativeBlockBreaking = false;
        this.stand(GameType.SURVIVAL);
        this.standAt(Vector3i.from((this.feet.getX() & ~15) + 1, this.feet.getY(), (this.feet.getZ() & ~15) + 1));
        Vector3i dirt = this.put(this.feet.add(11, 0, 5), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> this.send(this.destroyInput(dirt)));
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("no break"), flags.toString());
        assertEquals("minecraft:dirt", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // No client completes a block more than 12 blocks from its eyes, so a BLOCK_PREDICT_DESTROY of dirt that far is reported.
    @Test
    void reportsACompletionOutOfReach() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.standOutOfReach(), "minecraft:dirt");
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.breakFlagsWhile(() -> sent.add(this.send(this.input(PlayerActionType.BLOCK_PREDICT_DESTROY, dirt))));
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("out of reach"), flags.toString());
        assertEquals(List.of(), actions(sent.getFirst()));
        this.assertNothingFailed();
    }

    // A golden pickaxe breaks stone in 4 ticks. The stone comes back, and a click on it in the 3rd tick after the break sets the time of the last step
    // (GameMode::startDestroyBlock), so the client's first step after the delay covers each tick since the click, and the client completes the stone in the 4th tick
    // after it. A completion 2 ticks earlier is reported.
    @Test
    void reportsStoneClickedInTheDelayAndCompletedFromTheBreak() throws Exception {
        this.stand(GameType.SURVIVAL, GOLDEN_PICKAXE);
        this.hold(ItemData.builder().definition(GOLDEN_PICKAXE).count(1).build());
        Vector3i stone = this.put(this.feet.add(1, 0, 0), "minecraft:stone");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(stone, 4);
            this.idle(2);
            this.put(stone, "minecraft:stone");
            this.send(this.input(PlayerActionType.START_BREAK, stone));
            this.idle(1);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, stone, PlayerActionType.BLOCK_PREDICT_DESTROY, stone));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("too early"), flags.toString());
        this.assertNothingFailed();
    }

    // The same with redstone ore, which a diamond pickaxe breaks in 12 ticks. Its attack fails on a click at a progress of 0 (RedStoneOreBlock::attack), so the client
    // keeps the time of its last step, the break, and completes the ore in the 12th tick after the break, which is not reported.
    @Test
    void breaksRedstoneOreClickedInTheDelayFromTheBreak() throws Exception {
        this.stand(GameType.SURVIVAL, DIAMOND_PICKAXE);
        this.hold(ItemData.builder().definition(DIAMOND_PICKAXE).count(1).build());
        Vector3i ore = this.put(this.feet.add(1, 0, 0), "minecraft:redstone_ore");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(ore, 12);
            this.idle(2);
            this.put(ore, "minecraft:redstone_ore");
            this.send(this.input(PlayerActionType.START_BREAK, ore));
            this.idle(8);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, ore, PlayerActionType.BLOCK_PREDICT_DESTROY, ore));
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(ore));
        this.assertNothingFailed();
    }

    // The dirt is air in Boar's world for 3 inputs of its break and then back, while the client still had it and went on with the break. Boar ends the break, but
    // times the dirt from its start, so the completion 15 ticks after the start is not reported.
    @Test
    void breaksDirtThatWasAirInBoarsWorldDuringItsBreak() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            this.idle(1);
            this.put(dirt, "minecraft:air");
            this.idle(3);
            this.put(dirt, "minecraft:dirt");
            this.idle(10);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt));
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // As above with the dirt air in Boar's world for 6 inputs. The first ticks after Boar ended the break count, and those right before it got the dirt back, so
    // the completion 15 ticks after the start is not reported.
    @Test
    void breaksDirtThatWasAirInBoarsWorldForSixInputsOfItsBreak() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i dirt = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.send(this.input(PlayerActionType.START_BREAK, dirt));
            this.idle(1);
            this.put(dirt, "minecraft:air");
            this.idle(6);
            this.put(dirt, "minecraft:dirt");
            this.idle(7);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, dirt, PlayerActionType.BLOCK_PREDICT_DESTROY, dirt));
        });
        assertEquals(List.of(), flags);
        assertEquals("minecraft:air", this.blockAt(dirt));
        this.assertNothingFailed();
    }

    // A move right after a break is refused, but the client may still go on with that break: its completion 15 ticks after the move is reported only for the move.
    @Test
    void timesABlockOfARefusedMoveFromTheMove() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:dirt");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:dirt");
        List<String> flags = this.breakFlagsWhile(() -> {
            this.breakIn(first, 15);
            this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, second));
            this.idle(14);
            return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, second, PlayerActionType.BLOCK_PREDICT_DESTROY, second));
        });
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(flags.getFirst().contains("delay"), flags.toString());
        assertEquals("minecraft:air", this.blockAt(second));
        this.assertNothingFailed();
    }

    // ---- setup ----

    // The server sets the player's game type, which the client acknowledges.
    private void gameType(GameType type) throws Exception {
        SetPlayerGameTypePacket mode = new SetPlayerGameTypePacket();
        mode.setGamemode(type.ordinal());
        this.server.send(mode);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetPlayerGameTypePacket.class);
        awaitOnLoop(this.session, () -> this.player.actorGameType.gameType == type);
    }

    // Puts the player 2 blocks into its chunk on Z and returns the spot 10 blocks east and 8 south of its feet, more than 12 blocks from its eyes
    private Vector3i standOutOfReach() throws Exception {
        this.standAt(Vector3i.from(this.feet.getX(), this.feet.getY(), (this.feet.getZ() & ~15) + 2));
        return this.feet.add(10, 0, 8);
    }

    // Spawns the player in this game mode, on a stone floor, with the server's items and these.
    private void stand(GameType gameType, ItemDefinition... items) throws Exception {
        this.stand(gameType, processors, items);
    }

    // As above, through these processors
    private void stand(GameType gameType, Function<ClientLogin, Processor> processors, ItemDefinition... items) throws Exception {
        List<ItemDefinition> all = new ArrayList<>(ITEMS);
        all.addAll(List.of(items));
        this.server.items = all;
        this.session = this.spawn(processors);
        this.player = this.inSurvival(this.session);
        this.readItemsOnTheClient();
        if (gameType != GameType.SURVIVAL) {
            SetPlayerGameTypePacket mode = new SetPlayerGameTypePacket();
            mode.setGamemode(gameType.ordinal());
            this.server.send(mode);
            this.server.send(new Flush());
            this.answerLatencyAfter(SetPlayerGameTypePacket.class);
            awaitOnLoop(this.session, () -> this.player.actorGameType.gameType == gameType);
        }
        Vector3i floor = Vector3i.from(((this.startGame.getPlayerPosition().getFloorX() >> 4) + 3) * 16 + 5, 0, this.startGame.getPlayerPosition().getFloorZ());
        onLoop(this.session, () -> {
            this.player.setPos(new Vec3(floor.getX() + 0.5F, 1, floor.getZ() + 0.5F));
            return null;
        });
        this.sendChunk(floor.getX() >> 4, floor.getZ() >> 4, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getChunk(floor.getX() >> 4, floor.getZ() >> 4) != null);
        this.feet = floor.add(0, 1, 0);
        // Boar puts the player on the ground with its first inputs there.
        this.idle(3);
    }

    // Boar puts the player here, and its inputs come from here.
    private void standAt(Vector3i feet) throws Exception {
        onLoop(this.session, () -> {
            this.player.setPos(new Vec3(feet.getX() + 0.5F, feet.getY(), feet.getZ() + 0.5F));
            return null;
        });
        this.feet = feet;
        this.idle(3);
    }

    // The server moves the player to another dimension and back, to these feet, and the client never ends the loading screen of either.
    private void twoDimensionChangesTo(Vector3i feet) throws Exception {
        for (int dimension : List.of(1, 0)) {
            ChangeDimensionPacket change = new ChangeDimensionPacket();
            change.setDimension(dimension);
            change.setPosition(Vector3f.from(feet.getX() + 0.5F, feet.getY() + 1.62F, feet.getZ() + 0.5F));
            change.setLoadingScreenId(4 + dimension);
            this.server.send(change);
            this.server.send(new Flush());
            this.answerLatencyAfter(ChangeDimensionPacket.class);
            awaitOnLoop(this.session, () -> this.player.pendingDimensionSwitches == 0);
        }
        this.feet = feet;
    }

    // The server teleports the player here, the client answers, and Boar takes the teleport. The next input is the client's first after it.
    private void teleportTo(Vector3i feet) throws Exception {
        MovePlayerPacket teleport = new MovePlayerPacket();
        teleport.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        teleport.setPosition(Vector3f.from(feet.getX() + 0.5F, feet.getY() + 1.62F, feet.getZ() + 0.5F));
        teleport.setRotation(Vector3f.ZERO);
        teleport.setMode(MovePlayerPacket.Mode.TELEPORT);
        teleport.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
        teleport.setOnGround(true);
        this.server.send(teleport);
        this.server.send(new Flush());
        this.answerLatencyAfter(MovePlayerPacket.class);
        awaitOnLoop(this.session, () -> this.player.getTeleportUtil().getPendingTeleports() == 0);
        this.feet = feet;
    }

    // The server sends the chunk of the stone floor with this block of it.
    private void sendFloor(Vector3i floor) throws Exception {
        this.sendChunk(floor.getX() >> 4, floor.getZ() >> 4, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getChunk(floor.getX() >> 4, floor.getZ() >> 4) != null);
    }

    // The server puts this block here, which the client gets but does not answer yet. Returns the latencies to answer.
    private List<NetworkStackLatencyPacket> sendBlock(Vector3i position, String block) throws Exception {
        UpdateBlockPacket update = new UpdateBlockPacket();
        update.setBlockPosition(position);
        update.setDataLayer(0);
        update.setDefinition(Definitions.ANY_BLOCK.getDefinition(this.table().firstIndex(block)));
        update.getFlags().addAll(UpdateBlockPacket.FLAG_ALL_PRIORITY);
        this.server.send(update);
        this.server.send(new Flush());
        return this.latencyAfter(UpdateBlockPacket.class);
    }

    // The client answers these latencies, after which Boar's world has this block here.
    private void answerBlock(Vector3i position, String block, List<NetworkStackLatencyPacket> latencies) throws Exception {
        for (NetworkStackLatencyPacket latency : latencies) {
            this.answer(latency);
        }
        int id = this.table().firstIndex(block);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getRawBlockAt(position.getX(), position.getY(), position.getZ(), 0) == id);
    }

    // The server puts this block here, which the client gets.
    private Vector3i put(Vector3i position, String block) throws Exception {
        return this.put(position, this.table().firstIndex(block));
    }

    private Vector3i put(Vector3i position, int id) throws Exception {
        UpdateBlockPacket update = new UpdateBlockPacket();
        update.setBlockPosition(position);
        update.setDataLayer(0);
        update.setDefinition(Definitions.ANY_BLOCK.getDefinition(id));
        update.getFlags().addAll(UpdateBlockPacket.FLAG_ALL_PRIORITY);
        this.server.send(update);
        this.server.send(new Flush());
        this.answerLatencyAfter(UpdateBlockPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getRawBlockAt(position.getX(), position.getY(), position.getZ(), 0) == id);
        return position;
    }

    // The server puts the first state of the first custom block here, which the client gets.
    private Vector3i putFirstCustomBlock(Vector3i position) throws Exception {
        int runtimeId = onLoop(this.session, () -> {
            for (int id = 0; ; id++) {
                if (this.player.gameContent.blocks().toIntermediary().applyAsInt(id) >= BedrockBlockUnion.get().table().paletteSize()) {
                    return id;
                }
            }
        });
        UpdateBlockPacket update = new UpdateBlockPacket();
        update.setBlockPosition(position);
        update.setDataLayer(0);
        update.setDefinition(Definitions.ANY_BLOCK.getDefinition(runtimeId));
        update.getFlags().addAll(UpdateBlockPacket.FLAG_ALL_PRIORITY);
        this.server.send(update);
        this.server.send(new Flush());
        this.answerLatencyAfter(UpdateBlockPacket.class);
        awaitOnLoop(this.session, () -> !this.player.compensatedWorld.getBlockState(position, 0).isAir());
        return position;
    }

    private int waterOfDepth(int depth) {
        for (int id = this.table().firstIndex("minecraft:water"); ; id++) {
            if (this.table().states(id).getInt("liquid_depth") == depth) {
                return id;
            }
        }
    }

    // The server gives the player this effect, which the client acknowledges or not.
    private void effect(int id, int amplifier, boolean acknowledged) throws Exception {
        MobEffectPacket effect = new MobEffectPacket();
        effect.setRuntimeEntityId(this.player.runtimeEntityId);
        effect.setEvent(MobEffectPacket.Event.ADD);
        effect.setEffectId(id);
        effect.setAmplifier(amplifier);
        effect.setDuration(600);
        this.server.send(effect);
        this.server.send(new Flush());
        if (acknowledged) {
            this.answerLatencyAfter(MobEffectPacket.class);
            awaitOnLoop(this.session, () -> !this.player.mobEffects.activeEffects.isEmpty());
        } else {
            this.latencyAfter(MobEffectPacket.class);
        }
    }

    // The server gives the player this item in hotbar slot 0, which the client then holds.
    private void hold(ItemData item) throws Exception {
        this.giveAndAcknowledge(this.session, this.player, 0, item);
        MobEquipmentPacket equipment = hold(0);
        equipment.setItem(item);
        this.client.session.get().sendPacket(equipment);
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The client's other packets.
        }
    }

    // A start, inputs without actions, and the completion in the tick-th input after the start.
    private PlayerAuthInputPacket breakIn(Vector3i block, int ticks) throws Exception {
        this.send(this.input(PlayerActionType.START_BREAK, block));
        this.idle(ticks - 1);
        return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, block, PlayerActionType.BLOCK_PREDICT_DESTROY, block));
    }

    // Sends this input at once, without waiting for the server.
    private void sendNow(PlayerAuthInputPacket input) throws Exception {
        this.client.session.get().sendPacket(input);
    }

    // Sends this input 50 ms after the last, with Timer's balance just over its limit, so Timer cancels it and the server never gets it.
    private void sendCancelled(PlayerAuthInputPacket input) throws Exception {
        this.overTimerLimit();
        Thread.sleep(50);
        this.sendNow(input);
    }

    // As above, but at once, and once Boar has taken the input
    private void sendCancelledNow(PlayerAuthInputPacket input) throws Exception {
        this.overTimerLimit();
        this.sendNowAndWait(input);
    }

    // Sends this many inputs at once, so that hardly any time passes between them, with Timer's balance at one second, so Timer cancels them all. Returns once Boar has taken them, with the balance back at 0.
    private void sendCancelledNow(int inputs) throws Exception {
        long before = onLoop(this.session, () -> this.player.tick);
        this.timerBalance(1_000_000_000L);
        for (int i = 0; i < inputs; i++) {
            this.sendNow(this.input());
        }
        awaitOnLoop(this.session, () -> this.player.tick >= before + inputs);
        this.timerBalance(0);
    }

    // Sends this input at once, and returns once Boar has taken it
    private void sendNowAndWait(PlayerAuthInputPacket input) throws Exception {
        long before = onLoop(this.session, () -> this.player.tick);
        this.sendNow(input);
        awaitOnLoop(this.session, () -> this.player.tick > before);
    }

    // Boar sees the player off the ground in its next input.
    private void offTheGround() throws Exception {
        onLoop(this.session, () -> {
            this.player.entityContext.addOrRemoveComponent(OnGroundFlagComponent.TYPE, false);
            return null;
        });
    }

    private void overTimerLimit() throws Exception {
        this.timerBalance(63_000_001L);
    }

    // Gives Timer a second of credit, for inputs sent at once that it must take
    private void timerCredit() throws Exception {
        this.timerBalance(-1_000_000_000L);
    }

    private void timerBalance(long ns) throws Exception {
        onLoop(this.session, () -> {
            setLong(this.player.getCheckHolder().get(Timer.class), "balance", ns);
            return null;
        });
    }

    // A destroy transaction of this block on its own, with an empty hand, as a client without server authoritative block breaking sends it outside its input
    private InventoryTransactionPacket destroyTransaction(Vector3i block) {
        return this.destroyTransaction(block, ItemData.AIR);
    }

    // As above, with this item in the hand
    private InventoryTransactionPacket destroyTransaction(Vector3i block, ItemData inHand) {
        InventoryTransactionPacket destroy = this.place(block, Vector3f.from(this.feet.getX() + 0.5F, this.feet.getY() + 1.62F, this.feet.getZ() + 0.5F), inHand);
        destroy.setActionType(2);
        destroy.setBlockDefinition(Definitions.ANY_BLOCK.getDefinition(this.airRuntimeId));
        return destroy;
    }

    private void idle(int inputs) throws Exception {
        for (int i = 0; i < inputs; i++) {
            this.send(this.input());
        }
    }

    // The next input of a player standing still, with these block actions, all on the face up.
    private PlayerAuthInputPacket input(Object... actionsAndPositions) {
        PlayerAuthInputPacket input = authInput();
        input.setPosition(Vector3f.from(this.feet.getX() + 0.5F, this.feet.getY() + 1.62F, this.feet.getZ() + 0.5F));
        input.setDelta(Vector3f.from(0, -0.0784F, 0));
        input.setTick(this.tick++);
        if (actionsAndPositions.length > 0) {
            input.getInputData().add(PlayerAuthInputData.PERFORM_BLOCK_ACTIONS);
        }
        for (int i = 0; i < actionsAndPositions.length; i += 2) {
            PlayerBlockActionData action = new PlayerBlockActionData();
            action.setAction((PlayerActionType) actionsAndPositions[i]);
            action.setBlockPosition((Vector3i) actionsAndPositions[i + 1]);
            action.setFace(1);
            input.getPlayerActions().add(action);
        }
        return input;
    }

    // This input from a client that drives the boat here without moving it
    private PlayerAuthInputPacket drive(Vector3f boatAt, PlayerAuthInputPacket input) {
        input.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
        input.setPredictedVehicle(BOAT_UNIQUE_ID);
        input.setVehicleRotation(Vector2f.ZERO);
        input.setPosition(boatAt);
        input.setDelta(Vector3f.ZERO);
        return input;
    }

    // An input whose destroy transaction breaks this block with an empty hand, as a client without server authoritative block breaking sends it
    PlayerAuthInputPacket destroyInput(Vector3i block, Object... actionsAndPositions) {
        PlayerAuthInputPacket input = this.input(actionsAndPositions);
        ItemUseTransaction use = new ItemUseTransaction();
        use.setActionType(2);
        use.setTriggerType(ItemUseTransaction.TriggerType.PLAYER_INPUT);
        use.setBlockPosition(block);
        use.setBlockFace(1);
        use.setHotbarSlot(0);
        use.setItemInHand(ItemData.AIR);
        use.setPlayerPosition(input.getPosition());
        use.setClickPosition(Vector3f.ZERO);
        use.setBlockDefinition(Definitions.ANY_BLOCK.getDefinition(this.airRuntimeId));
        use.setClientInteractPrediction(ItemUseTransaction.PredictedResult.SUCCESS);
        input.setItemUseTransaction(use);
        input.getInputData().add(PlayerAuthInputData.PERFORM_ITEM_INTERACTION);
        return input;
    }

    // Sends this input 50 ms after the last, as a client ticks, and returns it as the server gets it.
    private PlayerAuthInputPacket send(PlayerAuthInputPacket input) throws Exception {
        Thread.sleep(50);
        this.client.session.get().sendPacket(input);
        return this.awaitInput(input.getTick());
    }

    // The input with this tick as the server gets it
    private PlayerAuthInputPacket awaitInput(long tick) throws Exception {
        while (true) {
            BedrockPacket packet = this.server.received.poll(10, TimeUnit.SECONDS);
            assertTrue(packet != null, "the server got no input " + tick);
            if (packet instanceof PlayerAuthInputPacket sent && sent.getTick() == tick) {
                return sent;
            }
        }
    }

    // The flags of the break check while this runs
    private List<String> breakFlagsWhile(Callable<?> run) throws Exception {
        return this.violationsWhile(this.player, run).stream().filter(flag -> flag.startsWith("BlockBreak")).toList();
    }

    // The spots of the blocks the client gets in the next half second
    private List<Vector3i> blocksTheClientGets() throws Exception {
        List<Vector3i> blocks = new ArrayList<>();
        for (BedrockPacket packet; (packet = this.client.received.poll(500, TimeUnit.MILLISECONDS)) != null; ) {
            if (packet instanceof UpdateBlockPacket update) {
                blocks.add(update.getBlockPosition());
            }
        }
        return blocks;
    }

    private String blockAt(Vector3i position) throws Exception {
        return onLoop(this.session, () -> this.table().name(this.player.compensatedWorld.getRawBlockAt(position.getX(), position.getY(), position.getZ(), 0)));
    }

    private static List<PlayerActionType> actions(PlayerAuthInputPacket input) {
        return input.getPlayerActions().stream().map(PlayerBlockActionData::getAction).toList();
    }
}
