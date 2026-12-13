package ac.oomph.boarium.session;

import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.anticheat.util.math.Vec3;
import ac.oomph.boarium.server.packet.Flush;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.InventoryTransactionType;
import org.cloudburstmc.protocol.bedrock.packet.AddEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventoryTransactionPacket;
import org.cloudburstmc.protocol.bedrock.packet.NetworkStackLatencyPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerAuthInputPacket;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// A player who stands still on a stone floor attacks a mob the server added.
class BoarRemoteActorReachTest extends BoarSessionBase {
    private static final float EYES = 1.62001F;
    private static final long MOB_RUNTIME_ID = 30;

    // A mob the server adds.
    private record Mob(String identifier, float halfWidth, float height) {}

    private static final Mob COW = new Mob("minecraft:cow", 0.45F, 1.3F);

    private Session session;
    private BoarPlayer player;
    private Vec3 feet;
    private long tick = 1;
    private Mob mob = COW;
    // The player's attacks that Reach let through to the server.
    private int attacksToServer;

    // With mitigations off, the player attacks a cow 4 blocks away three times before one input. Reach checks all three. The first fail only fills Reach's buffer, so the second and third flag.
    @Test
    void checksEachOfThreeAttacksBeforeAnInputWithMitigationsOff() throws Exception {
        this.stand();
        this.mitigationsOff();
        final float cowX = this.feet.x + 4 + this.mob.halfWidth();
        AddEntityPacket add = this.addEntity(MOB_RUNTIME_ID, -MOB_RUNTIME_ID, this.mob.identifier());
        add.setPosition(Vector3f.from(cowX, this.feet.y, this.feet.z));
        this.server.send(add);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID) != null);
        for (int i = 0; i < 3; i++) {
            this.answerOthers();
            Thread.sleep(50);
            this.input(cowX);
        }
        List<String> reach = this.reachWhile(() -> {
            for (int i = 0; i < 3; i++) {
                this.client.session.get().sendPacket(attack());
            }
            this.answerOthers();
            Thread.sleep(50);
            this.input(cowX);
            this.answerOthers();
            Thread.sleep(50);
            this.input(cowX);
            return null;
        });
        assertEquals(2, reach.size(), reach.toString());
        this.assertNothingFailed();
    }

    private void mitigationsOff() throws Exception {
        onLoop(this.session, () -> {
            this.player.setDisableMitigations(true);
            return null;
        });
    }

    // The player's attack on the mob with an empty hand.
    private static InventoryTransactionPacket attack() {
        InventoryTransactionPacket attack = new InventoryTransactionPacket();
        attack.setTransactionType(InventoryTransactionType.ITEM_USE_ON_ENTITY);
        attack.setActionType(1);
        attack.setRuntimeEntityId(MOB_RUNTIME_ID);
        attack.setHotbarSlot(0);
        attack.setItemInHand(ItemData.AIR);
        attack.setPlayerPosition(Vector3f.ZERO);
        attack.setClickPosition(Vector3f.ZERO);
        return attack;
    }

    // The Reach flags of the player while this runs.
    private List<String> reachWhile(Callable<?> run) throws Exception {
        return this.violationsWhile(this.player, run).stream().filter(flag -> flag.startsWith("Reach")).toList();
    }

    // Spawns the player in survival on a stone floor and stands it there for enough inputs that Boar checks its movement.
    private void stand() throws Exception {
        this.session = this.spawn();
        this.player = this.inSurvival(this.session);
        Vector3i floor = Vector3i.from(((this.startGame.getPlayerPosition().getFloorX() >> 4) + 3) * 16 + 5, 0, this.startGame.getPlayerPosition().getFloorZ());
        onLoop(this.session, () -> {
            this.player.setPos(new Vec3(floor.getX() + 0.5F, 1, floor.getZ() + 0.5F));
            return null;
        });
        this.sendChunk(floor.getX() >> 4, floor.getZ() >> 4, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getChunk(floor.getX() >> 4, floor.getZ() >> 4) != null);
        this.feet = new Vec3(floor.getX() + 0.5F, 1, floor.getZ() + 0.5F);
        for (int i = 0; i < 12; i++) {
            this.answerOthers();
            Thread.sleep(50);
            this.input(this.feet.x + 20);
        }
    }

    // The next input of the player standing on the floor and facing east, looking at the mob at this X, once the server has it.
    private void input(float aimX) throws Exception {
        float pitch = (float) Math.toDegrees(Math.atan2(EYES - this.mob.height() / 2, Math.max(0.01F, aimX - this.mob.halfWidth() - this.feet.x)));
        PlayerAuthInputPacket input = authInput();
        input.setRotation(Vector3f.from(pitch, -90, -90));
        input.setInteractRotation(Vector2f.from(pitch, -90));
        input.setPosition(Vector3f.from(this.feet.x, this.feet.y + EYES, this.feet.z));
        input.setDelta(Vector3f.from(0, -0.0784F, 0));
        input.setMotion(Vector2f.ZERO);
        input.setTick(this.tick++);
        this.client.session.get().sendPacket(input);
        while (true) {
            BedrockPacket packet = this.server.received.poll(10, TimeUnit.SECONDS);
            assertTrue(packet != null, "the server got no input " + input.getTick());
            if (packet instanceof InventoryTransactionPacket attack && attack.getTransactionType() == InventoryTransactionType.ITEM_USE_ON_ENTITY) {
                this.attacksToServer++;
            }
            if (packet instanceof PlayerAuthInputPacket got && got.getTick() == input.getTick()) {
                return;
            }
        }
    }

    // Answers each latency packet the client got.
    private void answerOthers() throws Exception {
        for (BedrockPacket packet; (packet = this.client.received.poll()) != null; ) {
            if (packet instanceof NetworkStackLatencyPacket latency && latency.isFromServer()) {
                this.answer(latency);
            }
        }
    }
}
