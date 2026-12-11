package ac.oomph.boarium.session;

import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.anticheat.util.math.Vec3;
import ac.oomph.boarium.protocol.Definitions;
import ac.oomph.boarium.server.packet.Flush;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.bedrock.data.PlayerActionType;
import org.cloudburstmc.protocol.bedrock.data.PlayerAuthInputData;
import org.cloudburstmc.protocol.bedrock.data.PlayerBlockActionData;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.ItemUseTransaction;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.MobEquipmentPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerAuthInputPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetPlayerGameTypePacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Block breaking. The player stands on a stone floor 3 chunks east of the spawn and breaks the blocks next to its feet.
class BoarBlockBreakTest extends BoarSessionBase {
    static final SimpleItemDefinition DIAMOND_PICKAXE = new SimpleItemDefinition("minecraft:diamond_pickaxe", 9101, false);

    private Session session;
    private BoarPlayer player;
    private Vector3i feet;
    private long tick = 1;

    // One input with two breaks of short grass, which has a hardness of 0. The client breaks one block in a tick: the server gets the first break and the start of the second,
    // Boar's world loses the first block only, and the client gets the second block back.
    @Test
    void dropsTheSecondCompletedBreakOfAnInput() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i first = this.put(this.feet.add(1, 0, 0), "minecraft:short_grass");
        Vector3i second = this.put(this.feet.add(-1, 0, 0), "minecraft:short_grass");
        this.client.received.clear();
        PlayerAuthInputPacket sent = this.send(this.input(PlayerActionType.START_BREAK, first, PlayerActionType.BLOCK_PREDICT_DESTROY, first,
                PlayerActionType.START_BREAK, second, PlayerActionType.BLOCK_PREDICT_DESTROY, second));
        assertEquals(List.of(PlayerActionType.START_BREAK, PlayerActionType.BLOCK_PREDICT_DESTROY, PlayerActionType.START_BREAK), actions(sent));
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

    // A destroy transaction of a block whose break never started does not reach the server, and the client gets the block back.
    @Test
    void dropsADestroyTransactionWithoutAStart() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vector3i grass = this.put(this.feet.add(1, 0, 0), "minecraft:short_grass");
        this.client.received.clear();
        PlayerAuthInputPacket sent = this.send(this.destroyInput(grass));
        assertEquals(null, sent.getItemUseTransaction());
        assertTrue(this.blocksTheClientGets().contains(grass));
        assertEquals("minecraft:short_grass", this.blockAt(grass));
        this.assertNothingFailed();
    }

    // ---- setup ----

    // Spawns the player in this game mode, on a stone floor, with the server's items and these.
    private void stand(GameType gameType, ItemDefinition... items) throws Exception {
        List<ItemDefinition> all = new ArrayList<>(ITEMS);
        all.addAll(List.of(items));
        this.server.items = all;
        this.session = this.spawn();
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
    }

    // The server puts this block here, which the client gets.
    private Vector3i put(Vector3i position, String block) throws Exception {
        int id = this.table().firstIndex(block);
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

    // The server gives the player this item in hotbar slot 0, which the client then holds.
    private void hold(ItemData item) throws Exception {
        this.giveAndAcknowledge(this.session, this.player, 0, item);
        this.client.session.get().sendPacket(hold(0));
        while (!(this.server.await() instanceof MobEquipmentPacket)) {
            // The client's other packets.
        }
    }

    // A start, inputs without actions, and the completion in the tick-th input from the start.
    private PlayerAuthInputPacket breakIn(Vector3i block, int ticks) throws Exception {
        this.send(this.input(PlayerActionType.START_BREAK, block));
        this.idle(ticks - 2);
        return this.send(this.input(PlayerActionType.BLOCK_CONTINUE_DESTROY, block, PlayerActionType.BLOCK_PREDICT_DESTROY, block));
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
        while (true) {
            BedrockPacket packet = this.server.received.poll(10, TimeUnit.SECONDS);
            assertTrue(packet != null, "the server got no input " + input.getTick());
            if (packet instanceof PlayerAuthInputPacket sent && sent.getTick() == input.getTick()) {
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
