package ac.oomph.boarium.session;

import ac.boar.anticheat.Boar;
import ac.boar.anticheat.compensated.cache.entity.EntityCache;
import ac.boar.anticheat.entity.component.PredictedMovementComponent;
import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.anticheat.prediction.vehicle.FollowerEnvelope;
import ac.boar.anticheat.prediction.vehicle.PositionSet;
import ac.boar.anticheat.util.math.Box;
import ac.boar.anticheat.util.math.Vec3;
import ac.oomph.boarium.boar.ClientPredictedMovement;
import ac.oomph.boarium.server.packet.Flush;
import io.netty.buffer.ByteBuf;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityLinkData;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.InventoryTransactionType;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.bedrock.packet.AddEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.AddPlayerPacket;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventoryTransactionPacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityAbsolutePacket;
import org.cloudburstmc.protocol.bedrock.packet.NetworkStackLatencyPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerAuthInputPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityLinkPacket;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// The server walks a mob away from a player who stands still, one block every 200 ms. The client shows the mob as the decomp does (ClientPredictedMovement):
// with a move every 200 ms it looks up 400 ms back (PredictedMovementComponent::tickNextPosition 1047ff9f0), so it shows the mob well behind where the server has it.
class BoarRemoteActorReachTest extends BoarSessionBase {
    private static final float EYES = 1.62001F;
    private static final long MOB_RUNTIME_ID = 30;
    private static final long FAR_RUNTIME_ID = 100;
    private static final long PLAYER_RUNTIME_ID = 31;

    // A mob the server moves. A pig can be ridden, so Boar also keeps a vehicle's history of it. A cow cannot.
    private record Mob(String identifier, float halfWidth, float height) {}

    private static final Mob PIG = new Mob("minecraft:pig", 0.45F, 0.9F), COW = new Mob("minecraft:cow", 0.45F, 1.3F),
            HORSE = new Mob("minecraft:horse", 0.69825F, 1.6F);

    private Session session;
    private BoarPlayer player;
    private Vec3 feet;
    private long tick = 1;
    // Stone blocks above the floor, by their offset from the block the player stands on. The Z offset is towards the side() of the chunk.
    private int[][] walls = {};
    // When the client's last tick began.
    private long tickNs;
    private Mob mob = COW;
    // The player's attacks that Reach let through to the server.
    private int attacksToServer;
    // How long the client holds each latency answer, and the answers it holds: {when it sends it, the packet}.
    private long holdNs;
    private final ArrayDeque<Object[]> heldAnswers = new ArrayDeque<>();

    // How far each move of the walk takes the mob, in blocks.
    private float step = 1;
    // Whether the server's moves put the mob on the ground. Reach reports a look that misses only while every move it bounds the client by is on the ground.
    private boolean onGround;
    // How late each input leaves after the client's tick, at least and at most, in ms.
    private long[] inputLateMs = {0, 0};
    // The most each move reaches the client later than it left the server, in ms. Its latency answer waits as long.
    private long downJitterMs;
    private final Random random = new Random(1);

    // Where the player looks and hits: where the client shows the mob, where the server had it 1.5 seconds ago, where a client the hold behind would show it,
    // or where Boar has it from the client's answers.
    private enum Aim { SHOWN, PAST, LATE, SERVER }

    // The player hits the mob where the client shows it, at most 2.6 blocks from its eyes, while the server has it more than 1.2 blocks farther.
    // Reach lets each hit through to the server and flags none.
    @Test
    void passesHitsOnACowWhereTheClientShowsIt() throws Exception {
        this.assertPassesHitsWhereTheClientShowsIt(COW);
    }

    @Test
    void passesHitsOnAPigWhereTheClientShowsIt() throws Exception {
        this.assertPassesHitsWhereTheClientShowsIt(PIG);
    }

    private void assertPassesHitsWhereTheClientShowsIt(Mob mob) throws Exception {
        this.mob = mob;
        this.stand();
        int[] attacks = new int[1];
        List<String> reach = this.reachWhile(() -> attacks[0] = this.walkTheMob(Aim.SHOWN, (shown, server, aimed) -> shown <= 2.6F && server >= shown + 1.2F));
        assertTrue(attacks[0] >= 3, attacks[0] + " attacks");
        assertEquals(attacks[0], this.attacksToServer);
        assertTrue(reach.isEmpty(), reach.toString());
        this.assertNothingFailed();
    }

    // A backtrack: the player looks at and hits the cow where it was 1.5 seconds ago, within 2.6 blocks, while the client shows it more than 3.3 blocks away.
    // The look misses every box the client could show, so Reach holds each hit back from the server.
    @Test
    void holdsBackHitsOnWhereTheCowWas1Point5SecondsAgo() throws Exception {
        this.stand();
        int[] attacks = new int[1];
        this.walkTheMob(Aim.PAST, (shown, server, aimed) -> {
            boolean attack = aimed <= 2.6F && shown >= 3.3F;
            attacks[0] += attack ? 1 : 0;
            return attack;
        });
        assertTrue(attacks[0] >= 3, attacks[0] + " attacks");
        assertEquals(0, this.attacksToServer);
        this.assertNothingFailed();
    }

    // Each input leaves up to 40 ms after the client's tick, which the shown set does not count: it takes the order of inputs and answers. The cow walks half
    // a block a move, and the player hits it where the client shows it, 2 to 2.9 blocks away, while Boar has it 3 blocks away or more. Reach lets each hit
    // through to the server and flags none.
    @Test
    void passesHitsAtTheEdgeOfReachWithInputsUpTo40MsLate() throws Exception {
        this.stand();
        this.step = 0.5F;
        this.inputLateMs = new long[]{0, 40};
        int[] attacks = new int[1];
        List<String> reach = this.reachWhile(() -> attacks[0] = this.walkTheMob(Aim.SHOWN, (shown, server, aimed) -> shown >= 2.0F && shown <= 2.9F
                && server >= 3.0F));
        assertTrue(attacks[0] >= 3, attacks[0] + " attacks");
        assertEquals(attacks[0], this.attacksToServer);
        assertTrue(reach.isEmpty(), reach.toString());
        this.assertNothingFailed();
    }

    // The client answers each move 60 ms after it got it, as after a frame longer than the cap, so it can show the cow outside the shown set. The player hits
    // the cow within reach of where Boar has it, which today's check takes. Reach still lets each hit through and flags none, with mitigations on and off.
    @Test
    void passesHitsOnTheCowsOwnBoxWithAnswers60MsLate() throws Exception {
        this.stand();
        this.assertPassesHitsOnTheCowsOwnBoxWithLateAnswers();
    }

    @Test
    void passesHitsOnTheCowsOwnBoxWithAnswers60MsLateAndMitigationsOff() throws Exception {
        this.stand();
        this.mitigationsOff();
        this.assertPassesHitsOnTheCowsOwnBoxWithLateAnswers();
    }

    private void assertPassesHitsOnTheCowsOwnBoxWithLateAnswers() throws Exception {
        this.step = 0.25F;
        this.holdNs = TimeUnit.MILLISECONDS.toNanos(60);
        int[] attacks = new int[1];
        List<String> reach = this.reachWhile(() -> attacks[0] = this.walkTheMob(Aim.SERVER, (shown, server, aimed) -> server <= 2.6F));
        assertTrue(attacks[0] >= 3, attacks[0] + " attacks");
        assertEquals(attacks[0], this.attacksToServer);
        assertTrue(reach.isEmpty(), reach.toString());
        this.assertNothingFailed();
    }

    // A backtrack through held answers: the client holds each latency answer 1.2 seconds, and the player hits the cow where a client 1.2 seconds behind
    // would show it, within 2.6 blocks, while Boar has the cow, from the answers, at least 1.5 blocks farther. An answer held past 1 second is not taken
    // as latency, so Reach takes only the cow's own boxes and holds each hit back from the server.
    @Test
    void holdsBackHitsOnWhereTheCowIsShownBehindHeldAnswers() throws Exception {
        this.stand();
        this.holdNs = TimeUnit.MILLISECONDS.toNanos(1200);
        int[] attacks = new int[1];
        this.walkTheMob(Aim.LATE, (shown, server, aimed) -> {
            boolean attack = aimed <= 2.6F && server >= aimed + 1.5F;
            attacks[0] += attack ? 1 : 0;
            return attack;
        });
        assertTrue(attacks[0] >= 3, attacks[0] + " attacks");
        assertEquals(0, this.attacksToServer);
        this.assertNothingFailed();
    }

    // Moves 200 ms apart reach the client up to 30 ms late, each by its own amount, so the client's time between moves is not Boar's. The player hits the
    // cow where the client shows it, within 2.6 blocks. Reach flags none of the hits, with mitigations on and off.
    @Test
    void flagsNoHitWhereTheClientShowsTheCowWithDownlinkJitter() throws Exception {
        this.stand();
        this.assertNoFlagWithDownlinkJitter();
    }

    @Test
    void flagsNoHitWhereTheClientShowsTheCowWithDownlinkJitterAndMitigationsOff() throws Exception {
        this.stand();
        this.mitigationsOff();
        this.assertNoFlagWithDownlinkJitter();
    }

    private void assertNoFlagWithDownlinkJitter() throws Exception {
        this.downJitterMs = 30;
        int[] attacks = new int[1];
        List<String> reach = this.reachWhile(() -> attacks[0] = this.walkTheMob(Aim.SHOWN, (shown, server, aimed) -> shown <= 2.6F));
        assertTrue(attacks[0] >= 3, attacks[0] + " attacks");
        assertTrue(reach.isEmpty(), reach.toString());
        this.assertNothingFailed();
    }

    // Reviewer B's case: a cow on the ground walks out and back along a line beside the player, 1.12 blocks every 200 ms, and each move reaches the
    // client up to 200 ms late. The client can then show the cow behind the shown set. The player looks all the while at one place on the cow's way,
    // within reach. Whenever that look misses the cow's own boxes and passes on to the set's boxes past reach, the player hits the cow there. Reach
    // flags none of the hits, with mitigations on and off: the look is within reach of the cow's moves.
    @Test
    void flagsNoHitWhoseLookPassesOnToTheShownSetPastReach() throws Exception {
        this.stand();
        this.assertNoFlagPastTheSet();
    }

    @Test
    void flagsNoHitWhoseLookPassesOnToTheShownSetPastReachWithMitigationsOff() throws Exception {
        this.stand();
        this.mitigationsOff();
        this.assertNoFlagPastTheSet();
    }

    private void assertNoFlagPastTheSet() throws Exception {
        final float x = this.feet.x + 2.5F;
        final int way = side((int) Math.floor(this.feet.z));
        AddEntityPacket add = this.addEntity(MOB_RUNTIME_ID, -MOB_RUNTIME_ID, this.mob.identifier());
        add.setPosition(Vector3f.from(x, this.feet.y, this.feet.z));
        this.server.send(add);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID) != null);
        // The near side of the cow's box 2 blocks along its way, just under its top: 2.89 blocks from the eyes.
        final Vec3 aim = new Vec3(x - this.mob.halfWidth(), this.feet.y + this.mob.height() - 0.05F, this.feet.z + way * 2);
        final Vec3 eye = new Vec3(this.feet.x, this.feet.y + EYES, this.feet.z);
        final Vec3 end = eye.add(aim.subtract(eye).normalize().multiply(7));
        int[] attacks = new int[1];
        List<String> reach = this.reachWhile(() -> {
            long lastArrival = 0;
            for (int i = 0; i < 160; i++) {
                if (i % 4 == 0) {
                    final int k = i / 4 % 10;
                    MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
                    move.setRuntimeEntityId(MOB_RUNTIME_ID);
                    move.setPosition(Vector3f.from(x, this.feet.y, this.feet.z + way * 1.12F * (k <= 5 ? k : 10 - k)));
                    move.setRotation(Vector3f.ZERO);
                    move.setOnGround(true);
                    this.server.send(move);
                    this.server.send(new Flush());
                    List<NetworkStackLatencyPacket> latencies = this.latencyAfter(MoveEntityAbsolutePacket.class);
                    long now = System.nanoTime();
                    lastArrival = Math.max(lastArrival, now + TimeUnit.MILLISECONDS.toNanos(this.random.nextLong(201)));
                    long hold = this.holdNs;
                    this.holdNs += lastArrival - now;
                    this.answerOrHold(latencies, now);
                    this.holdNs = hold;
                }
                this.answerOthers();
                this.nextTick();
                if (i >= 20 && onLoop(this.session, () -> this.passesOnPastTheSet(eye, end))) {
                    this.client.session.get().sendPacket(attack());
                    attacks[0]++;
                }
                this.inputLookingAt(aim);
            }
            this.answerOthers();
            this.nextTick();
            this.inputLookingAt(aim);
            return null;
        });
        assertTrue(attacks[0] >= 2, attacks[0] + " attacks");
        assertTrue(reach.isEmpty(), reach.toString());
        assertEquals(this.player.disableMitigations() ? attacks[0] : 0, this.attacksToServer);
        this.assertNothingFailed();
    }

    // Whether the look from eye to end misses the cow's own boxes, by 0.3 more than Reach grows them, and its first hit on the boxes of the set Boar
    // trusts is past reach.
    private boolean passesOnPastTheSet(Vec3 eye, Vec3 end) {
        final EntityCache entity = this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID);
        final PositionSet trusted = trusted(entity);
        if (trusted == null) {
            return false;
        }
        for (Box own : List.of(entity.getCurrent().getBoundingBox(), entity.getCurrent().calculateBoundingBox(entity.getCurrent().getPrevPos()))) {
            if (own.expand(0.4F).clip(eye, end).isPresent()) {
                return false;
            }
        }
        float nearest = Float.MAX_VALUE;
        for (Box box : entity.shownBoxes(trusted)) {
            Optional<Vec3> hit = box.expand(0.1F).clip(eye, end);
            if (hit.isPresent()) {
                nearest = Math.min(nearest, (float) Math.sqrt(hit.get().squaredDistanceTo(eye)));
            }
        }
        return nearest != Float.MAX_VALUE && nearest > Boar.getConfig().toleranceReach() + 0.1F;
    }

    // The player hits the cow where the client shows it, from 3.3 to 4.5 blocks away. Reach flags it with mitigations on and off.
    @Test
    void flagsHitsBeyondWhereTheClientShowsTheCow() throws Exception {
        this.stand();
        this.assertFlagsFarHits();
    }

    @Test
    void flagsHitsBeyondWhereTheClientShowsTheCowWithMitigationsOff() throws Exception {
        this.stand();
        this.mitigationsOff();
        this.assertFlagsFarHits();
    }

    private void assertFlagsFarHits() throws Exception {
        int[] attacks = new int[1];
        List<String> reach = this.reachWhile(() -> attacks[0] = this.walkTheMob(Aim.SHOWN, (shown, server, aimed) -> shown >= 3.3F && shown <= 4.5F));
        assertTrue(attacks[0] >= 3, attacks[0] + " attacks");
        assertFalse(reach.isEmpty());
        this.assertNothingFailed();
    }

    // The player hits the cow where the client shows it, 8 or more blocks away, past the end of the look Reach traces. Reach flags it with mitigations on and off.
    @Test
    void flagsHitsFrom8BlocksAway() throws Exception {
        this.stand();
        this.assertFlagsHitsFrom8BlocksAway();
    }

    @Test
    void flagsHitsFrom8BlocksAwayWithMitigationsOff() throws Exception {
        this.stand();
        this.mitigationsOff();
        this.assertFlagsHitsFrom8BlocksAway();
    }

    private void assertFlagsHitsFrom8BlocksAway() throws Exception {
        this.onGround = true;
        int[] attacks = new int[1];
        List<String> reach = this.reachWhile(() -> attacks[0] = this.walkTheMob(Aim.SHOWN, (shown, server, aimed) -> shown >= 8));
        assertTrue(attacks[0] >= 3, attacks[0] + " attacks");
        assertFalse(reach.isEmpty());
        this.assertNothingFailed();
    }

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
            this.nextTick();
            this.input(cowX);
        }
        List<String> reach = this.reachWhile(() -> {
            for (int i = 0; i < 3; i++) {
                this.client.session.get().sendPacket(attack());
            }
            this.answerOthers();
            this.nextTick();
            this.input(cowX);
            this.answerOthers();
            this.nextTick();
            this.input(cowX);
            return null;
        });
        assertEquals(2, reach.size(), reach.toString());
        this.assertNothingFailed();
    }

    // The server teleports a pig, which can be ridden, 6 blocks on, and moves it no more. The client blends across the teleport from its moves before,
    // so Boar keeps no shown set of it.
    @Test
    void keepsNoShownSetOfAPigForAWhileAfterATeleport() throws Exception {
        this.mob = PIG;
        this.keepsNoShownSetForAWhileAfterAJump(true);
    }

    // The same jump of a cow without the teleport flag: the client glides across it all the same.
    @Test
    void keepsNoShownSetOfACowForAWhileAfterAJumpWithoutTheTeleportFlag() throws Exception {
        this.keepsNoShownSetForAWhileAfterAJump(false);
    }

    private void keepsNoShownSetForAWhileAfterAJump(final boolean teleport) throws Exception {
        this.stand();
        final float startX = this.feet.x + 3;
        AddEntityPacket add = this.addEntity(MOB_RUNTIME_ID, -MOB_RUNTIME_ID, this.mob.identifier());
        add.setPosition(Vector3f.from(startX, this.feet.y, this.feet.z));
        this.server.send(add);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID) != null);
        boolean shownBefore = false;
        for (int i = 0; i < 16; i++) {
            if (i % 4 == 0) {
                this.move(startX + 0.2F * (i / 4 + 1), false);
            }
            this.answerOthers();
            this.nextTick();
            this.input(startX);
            shownBefore |= onLoop(this.session, () -> trusted(this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID)) != null);
        }
        assertTrue(shownBefore);
        this.move(startX + 6, teleport);
        for (int i = 0; i < 15; i++) {
            this.answerOthers();
            this.nextTick();
            this.input(startX);
            assertTrue(onLoop(this.session, () -> trusted(this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID)) == null), "input " + i);
        }
        this.assertNothingFailed();
    }

    // The client sends only every 2nd input, with its tick count going on by 2, so Boar's ticks fall 50 ms behind the client's clock with each input.
    // Boar takes that as a clock slip and does not trust the cow's shown set.
    @Test
    void keepsNoShownSetWhileTheClientSendsEvery2ndInput() throws Exception {
        this.stand();
        final float startX = this.feet.x + 3;
        AddEntityPacket add = this.addEntity(MOB_RUNTIME_ID, -MOB_RUNTIME_ID, this.mob.identifier());
        add.setPosition(Vector3f.from(startX, this.feet.y, this.feet.z));
        this.server.send(add);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID) != null);
        for (int i = 0; i < 16; i++) {
            if (i % 4 == 0) {
                this.move(startX + 0.2F * (i / 4 + 1), false);
            }
            this.answerOthers();
            this.nextTick();
            this.input(startX);
        }
        int untrusted = 0;
        for (int i = 0; i < 30; i++) {
            this.move(startX + 0.8F + 0.4F * (i + 1), false);
            this.answerOthers();
            this.nextTick();
            this.nextTick();
            this.tick++;
            this.input(startX);
            if (i >= 6 && onLoop(this.session, () -> trusted(this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID)) == null)) {
                untrusted++;
            }
        }
        assertEquals(24, untrusted);
    }

    // The server teleports a cow from 1.5 to 11.5 blocks in front of the player. The client glides across from its last move, and the player hits the cow
    // where the client shows it on the way, within reach. Boar does not trust the cow's shown set then, so Reach takes only the cow's own boxes, far
    // away, and holds the hits back. It flags none.
    @Test
    void holdsBackButDoesNotFlagHitsAlongATeleportsGlide() throws Exception {
        this.stand();
        assertEquals(List.of(), this.hitAlongATeleportsGlide());
        assertEquals(0, this.attacksToServer);
        this.assertNothingFailed();
    }

    @Test
    void doesNotFlagHitsAlongATeleportsGlideWithMitigationsOff() throws Exception {
        this.stand();
        this.mitigationsOff();
        assertEquals(List.of(), this.hitAlongATeleportsGlide());
        this.assertNothingFailed();
    }

    // Adds the cow 1.5 blocks in front of the player and moves it a little every 400 ms, then teleports it 10 blocks on. Before each input the player attacks
    // the cow while the client shows it within reach on the way. Returns the Reach flags while the cow glides.
    private List<String> hitAlongATeleportsGlide() throws Exception {
        final float startX = this.feet.x + 1.5F;
        AddEntityPacket add = this.addEntity(MOB_RUNTIME_ID, -MOB_RUNTIME_ID, this.mob.identifier());
        add.setPosition(Vector3f.from(startX, this.feet.y, this.feet.z));
        this.server.send(add);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        long arrived = System.nanoTime();
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID) != null);
        ClientPredictedMovement client = new ClientPredictedMovement(new float[]{startX, this.feet.y, this.feet.z});
        client.add(arrived, new float[]{startX, this.feet.y, this.feet.z}, false);
        for (int i = 0; i < 40; i++) {
            if (i % 8 == 0) {
                float x = startX + 0.05F * (i / 8 + 1);
                this.move(x, false);
                client.add(System.nanoTime(), new float[]{x, this.feet.y, this.feet.z}, false);
            }
            this.answerOthers();
            this.nextTick();
            client.tick(System.nanoTime());
            this.input(client.position()[0]);
        }
        final int[] attacks = {0};
        List<String> reach = this.reachWhile(() -> {
            float to = this.feet.x + 11.5F;
            this.move(to, true);
            client.add(System.nanoTime(), new float[]{to, this.feet.y, this.feet.z}, false);
            for (int i = 0; i < 30; i++) {
                this.answerOthers();
                this.nextTick();
                long now = System.nanoTime();
                float shownX = client.position()[0];
                if (shownX > startX + 0.3F && this.distance(shownX) <= 2.9F) {
                    this.client.session.get().sendPacket(attack());
                    attacks[0]++;
                }
                client.tick(now);
                this.input(shownX);
            }
            this.answerOthers();
            this.nextTick();
            this.input(this.feet.x + 20);
            return null;
        });
        assertTrue(attacks[0] >= 2, attacks[0] + " attacks");
        return reach;
    }

    // The server teleports a cow from 5.5 to 14.5 blocks in front of the player, out of reach all the way, and the player keeps hitting it as if it were
    // 3 blocks away. Boar does not trust the cow's shown set while the client glides across, but every place the client can show it is out of reach, so
    // Reach flags the hits and holds them back.
    @Test
    void flagsHitsOnACowTeleportedOutOfReach() throws Exception {
        this.stand();
        this.onGround = true;
        final float startX = this.feet.x + 5.5F;
        AddEntityPacket add = this.addEntity(MOB_RUNTIME_ID, -MOB_RUNTIME_ID, this.mob.identifier());
        add.setPosition(Vector3f.from(startX, this.feet.y, this.feet.z));
        this.server.send(add);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID) != null);
        for (int i = 0; i < 16; i++) {
            if (i % 4 == 0) {
                this.move(startX + 0.05F * (i / 4 + 1), false);
            }
            this.answerOthers();
            this.nextTick();
            this.input(startX);
        }
        final float nearX = this.feet.x + 3 + this.mob.halfWidth();
        List<String> reach = this.reachWhile(() -> {
            this.move(this.feet.x + 14.5F, true);
            for (int i = 0; i < 12; i++) {
                this.answerOthers();
                this.nextTick();
                this.client.session.get().sendPacket(attack());
                this.input(nearX);
            }
            this.answerOthers();
            this.nextTick();
            this.input(nearX);
            return null;
        });
        assertFalse(reach.isEmpty());
        assertEquals(0, this.attacksToServer);
        this.assertNothingFailed();
    }

    // A cow walks on the ground along a line that passes 6 blocks from the player, a quarter block a tick. With mitigations off the player hits it each tick
    // with a look straight up, which misses every box. The box around the cow's moves of the last 2 seconds comes within reach, but the moves stay 6 blocks
    // away, so Reach reports the hits.
    @Test
    void reportsHitsWithNoLookOnACowPassing6BlocksAway() throws Exception {
        this.stand();
        this.mitigationsOff();
        this.onGround = true;
        final float half = (float) Math.sqrt(0.5);
        // Along the line (1, 1) / sqrt 2, 6 blocks out along (1, -1) / sqrt 2.
        final float[] along = {-6};
        final Callable<Void> moveOn = () -> {
            this.moveTo(this.feet.x + (6 + along[0]) * half, this.feet.z + (along[0] - 6) * half, false);
            along[0] += 0.25F;
            return null;
        };
        AddEntityPacket add = this.addEntity(MOB_RUNTIME_ID, -MOB_RUNTIME_ID, this.mob.identifier());
        add.setPosition(Vector3f.from(this.feet.x, this.feet.y, this.feet.z - 6 * 2 * half));
        this.server.send(add);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID) != null);
        List<String> reach = this.reachWhile(() -> {
            for (int i = 0; i < 48; i++) {
                moveOn.call();
                this.answerOthers();
                this.nextTick();
                if (i >= 40) {
                    this.client.session.get().sendPacket(attack());
                }
                this.inputWithLook(-89, 0);
            }
            this.answerOthers();
            this.nextTick();
            this.inputWithLook(-89, 0);
            return null;
        });
        assertFalse(reach.isEmpty());
        this.assertNothingFailed();
    }

    // A cow 20 blocks away, past where Boar ticks its moves. With mitigations off the player hits it with a look straight up. Reach reports the hits from
    // the cow's moves.
    @Test
    void reportsHitsWithNoLookOnACow20BlocksAway() throws Exception {
        this.stand();
        this.mitigationsOff();
        this.onGround = true;
        AddEntityPacket add = this.addEntity(MOB_RUNTIME_ID, -MOB_RUNTIME_ID, this.mob.identifier());
        add.setPosition(Vector3f.from(this.feet.x + 20, this.feet.y, this.feet.z));
        this.server.send(add);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID) != null);
        List<String> reach = this.reachWhile(() -> {
            for (int i = 0; i < 12; i++) {
                if (i < 4) {
                    this.move(this.feet.x + 20 + 0.1F * (i + 1), false);
                }
                this.answerOthers();
                this.nextTick();
                if (i >= 8) {
                    this.client.session.get().sendPacket(attack());
                }
                this.inputWithLook(-89, 0);
            }
            this.answerOthers();
            this.nextTick();
            this.inputWithLook(-89, 0);
            return null;
        });
        assertFalse(reach.isEmpty());
        this.assertNothingFailed();
    }

    // A cow on the ground stands with its box 3.6 blocks from the player's eyes, half a block past reach. The player hits it with a look straight up, which
    // misses every box. Reach reports the hits, with mitigations on and off: no place the client can show the cow comes within reach.
    @Test
    void reportsHitsWithNoLookOnACowHalfABlockPastReach() throws Exception {
        this.stand();
        this.assertReportsHitsHalfABlockPastReach();
    }

    @Test
    void reportsHitsWithNoLookOnACowHalfABlockPastReachWithMitigationsOff() throws Exception {
        this.stand();
        this.mitigationsOff();
        this.assertReportsHitsHalfABlockPastReach();
    }

    private void assertReportsHitsHalfABlockPastReach() throws Exception {
        this.onGround = true;
        final float x = this.feet.x + 3.6F + this.mob.halfWidth();
        AddEntityPacket add = this.addEntity(MOB_RUNTIME_ID, -MOB_RUNTIME_ID, this.mob.identifier());
        add.setPosition(Vector3f.from(x, this.feet.y, this.feet.z));
        this.server.send(add);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID) != null);
        List<String> reach = this.reachWhile(() -> {
            for (int i = 0; i < 40; i++) {
                if (i % 4 == 0 && i < 16) {
                    this.move(x, false);
                }
                this.answerOthers();
                this.nextTick();
                if (i >= 30) {
                    this.client.session.get().sendPacket(attack());
                }
                this.inputWithLook(-89, 0);
            }
            this.answerOthers();
            this.nextTick();
            this.inputWithLook(-89, 0);
            return null;
        });
        assertFalse(reach.isEmpty());
        assertEquals(this.player.disableMitigations() ? 10 : 0, this.attacksToServer);
        this.assertNothingFailed();
    }

    // A cow on the ground stands 8 blocks from the player, and another player 2 blocks away. In each of 10 inputs the player hits the other player 4 times,
    // then the cow once, all with a look straight up. Reach reports the hits on the cow, with mitigations on and off: past the first 4 attacks of an input it
    // still has the cow's moves.
    @Test
    void reportsHitsWithNoLookOnACow8BlocksAwayAfter4Attacks() throws Exception {
        this.stand();
        this.assertReportsHitsAfter4Attacks();
    }

    @Test
    void reportsHitsWithNoLookOnACow8BlocksAwayAfter4AttacksWithMitigationsOff() throws Exception {
        this.stand();
        this.mitigationsOff();
        this.assertReportsHitsAfter4Attacks();
    }

    private void assertReportsHitsAfter4Attacks() throws Exception {
        this.onGround = true;
        final float x = this.feet.x + 8 + this.mob.halfWidth();
        AddPlayerPacket other = new AddPlayerPacket();
        other.setUuid(UUID.randomUUID());
        other.setUsername("Other");
        other.setPlatformChatId("");
        other.setDeviceId("");
        other.setGameType(GameType.SURVIVAL);
        other.setUniqueEntityId(-PLAYER_RUNTIME_ID);
        other.setRuntimeEntityId(PLAYER_RUNTIME_ID);
        other.setPosition(Vector3f.from(this.feet.x, this.feet.y + EYES, this.feet.z + 2));
        other.setMotion(Vector3f.ZERO);
        other.setRotation(Vector3f.ZERO);
        other.setHand(ItemData.AIR);
        this.server.send(other);
        AddEntityPacket add = this.addEntity(MOB_RUNTIME_ID, -MOB_RUNTIME_ID, this.mob.identifier());
        add.setPosition(Vector3f.from(x, this.feet.y, this.feet.z));
        this.server.send(add);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID) != null
                && this.player.compensatedWorld.getEntity(PLAYER_RUNTIME_ID) != null);
        List<String> reach = this.reachWhile(() -> {
            for (int i = 0; i < 40; i++) {
                if (i % 4 == 0 && i < 16) {
                    this.move(x, false);
                }
                this.answerOthers();
                this.nextTick();
                if (i >= 30) {
                    for (int j = 0; j < 4; j++) {
                        this.client.session.get().sendPacket(attack(PLAYER_RUNTIME_ID));
                    }
                    this.client.session.get().sendPacket(attack());
                }
                this.inputWithLook(-89, 0);
            }
            this.answerOthers();
            this.nextTick();
            this.inputWithLook(-89, 0);
            return null;
        });
        assertFalse(reach.isEmpty());
        assertEquals(this.player.disableMitigations() ? 50 : 0, this.attacksToServer);
        this.assertNothingFailed();
    }

    // Reviewer R2's case: a cow that hovers, off the ground, moves 200 ms apart for 3 seconds, a little at a time, and 450 ms after its last move the server
    // teleports it 14 blocks further from the player. The client then holds two moves, picks them with a step below 0, and shows the cow about a block
    // behind its last place (tickNextPosition 0x1047fff08), nearer the player than any of its moves. The player hits it there, within reach. Reach reports
    // none of the hits, with mitigations on and off. At 14 blocks the cow is past where Boar ticks its moves, so Reach has only the moves.
    @Test
    void flagsNoHitOnAHoveringCowShownBehindItsMovesAfterATeleport() throws Exception {
        this.stand();
        this.assertNoFlagOnTheGhost();
    }

    @Test
    void flagsNoHitOnAHoveringCowShownBehindItsMovesAfterATeleportWithMitigationsOff() throws Exception {
        this.stand();
        this.mitigationsOff();
        this.assertNoFlagOnTheGhost();
    }

    private void assertNoFlagOnTheGhost() throws Exception {
        // The moves of the last 2 seconds start 3.4 blocks from the eyes, with the 0.1 Reach grows boxes by.
        final float startX = this.feet.x + 3.26F + this.mob.halfWidth();
        AddEntityPacket add = this.addEntity(MOB_RUNTIME_ID, -MOB_RUNTIME_ID, this.mob.identifier());
        add.setPosition(Vector3f.from(startX, this.feet.y, this.feet.z));
        this.server.send(add);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        long arrived = System.nanoTime();
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID) != null);
        ClientPredictedMovement client = new ClientPredictedMovement(new float[]{startX, this.feet.y, this.feet.z});
        client.add(arrived, new float[]{startX, this.feet.y, this.feet.z}, false);
        // The moves sent: {when, x}.
        List<float[]> sent = new ArrayList<>();
        sent.add(new float[]{0, startX});
        int[] attacks = new int[1];
        List<String> reach = this.reachWhile(() -> {
            float lastX = startX;
            boolean jumped = false;
            for (int i = 0; i < 100; i++) {
                final boolean jump = i == 65;
                if (i % 4 == 0 && i < 60 || jump) {
                    final float x = jump ? lastX + 14 : startX + 0.04F * (i / 4 + 1);
                    MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
                    move.setRuntimeEntityId(MOB_RUNTIME_ID);
                    move.setPosition(Vector3f.from(x, this.feet.y, this.feet.z));
                    move.setRotation(Vector3f.ZERO);
                    move.setOnGround(false);
                    move.setTeleported(jump);
                    this.server.send(move);
                    this.server.send(new Flush());
                    List<NetworkStackLatencyPacket> latencies = this.latencyAfter(MoveEntityAbsolutePacket.class);
                    long now = System.nanoTime();
                    this.answerOrHold(latencies, now);
                    client.add(now, new float[]{x, this.feet.y, this.feet.z}, false);
                    sent.add(new float[]{i, x});
                    lastX = jump ? lastX : x;
                    jumped |= jump;
                }
                this.answerOthers();
                this.nextTick();
                long now = System.nanoTime();
                float shownX = client.position()[0];
                // The nearest of the moves of the last 2 seconds.
                float nearest = Float.MAX_VALUE;
                for (float[] move : sent) {
                    if (move[0] >= i - 40) {
                        nearest = Math.min(nearest, move[1]);
                    }
                }
                if (jumped && shownX < nearest - 0.5F && this.distance(shownX) <= 2.9F) {
                    this.client.session.get().sendPacket(attack());
                    attacks[0]++;
                }
                client.tick(now);
                this.input(shownX);
            }
            this.answerOthers();
            this.nextTick();
            this.input(this.feet.x + 20);
            return null;
        });
        assertTrue(attacks[0] >= 1, attacks[0] + " attacks");
        assertTrue(reach.isEmpty(), reach.toString());
    }

    // A known gap: a hovering cow moves 200 ms apart, stops for 600 ms and moves on. The client can then step back to the entries it holds, outside the
    // shown set. The player hits the cow where the client shows it, within 2.4 blocks, while Boar has it within 2.6 blocks. Reach then has the cow's own
    // boxes, as before the set: it passes every hit and flags none, with mitigations on and off.
    @Test
    void passesHitsOnAHoveringCowThatStopsAndMovesOn() throws Exception {
        this.stand();
        this.assertPassesHitsOnACowThatStopsAndMovesOn();
    }

    @Test
    void passesHitsOnAHoveringCowThatStopsAndMovesOnWithMitigationsOff() throws Exception {
        this.stand();
        this.mitigationsOff();
        this.assertPassesHitsOnACowThatStopsAndMovesOn();
    }

    private void assertPassesHitsOnACowThatStopsAndMovesOn() throws Exception {
        final float startX = this.feet.x + 1.0F + this.mob.halfWidth();
        AddEntityPacket add = this.addEntity(MOB_RUNTIME_ID, -MOB_RUNTIME_ID, this.mob.identifier());
        add.setPosition(Vector3f.from(startX, this.feet.y, this.feet.z));
        this.server.send(add);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        long arrived = System.nanoTime();
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID) != null);
        ClientPredictedMovement client = new ClientPredictedMovement(new float[]{startX, this.feet.y, this.feet.z});
        client.add(arrived, new float[]{startX, this.feet.y, this.feet.z}, false);
        int[] attacks = new int[1];
        List<String> reach = this.reachWhile(() -> {
            float serverX = startX;
            int moves = 0;
            for (int i = 0; i < 80; i++) {
                if (i % 4 == 0 && (i < 24 || i >= 36 && i < 72)) {
                    moves++;
                    serverX = startX + 0.12F * moves;
                    MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
                    move.setRuntimeEntityId(MOB_RUNTIME_ID);
                    move.setPosition(Vector3f.from(serverX, this.feet.y, this.feet.z));
                    move.setRotation(Vector3f.ZERO);
                    move.setOnGround(false);
                    this.server.send(move);
                    this.server.send(new Flush());
                    List<NetworkStackLatencyPacket> latencies = this.latencyAfter(MoveEntityAbsolutePacket.class);
                    long now = System.nanoTime();
                    this.answerOrHold(latencies, now);
                    client.add(now, new float[]{serverX, this.feet.y, this.feet.z}, false);
                }
                this.answerOthers();
                this.nextTick();
                long now = System.nanoTime();
                float shownX = client.position()[0];
                if (i >= 8 && i % 2 == 0 && this.distance(shownX) <= 2.4F && this.distance(serverX) <= 2.6F) {
                    this.client.session.get().sendPacket(attack());
                    attacks[0]++;
                }
                client.tick(now);
                this.input(shownX);
            }
            this.answerOthers();
            this.nextTick();
            this.input(this.feet.x + 20);
            return null;
        });
        assertTrue(attacks[0] >= 3, attacks[0] + " attacks");
        assertEquals(attacks[0], this.attacksToServer);
        assertTrue(reach.isEmpty(), reach.toString());
        this.assertNothingFailed();
    }

    // 20 cows 20 to 40 blocks away, past where Boar ticks their moves, each move every input for 600 inputs. What Boar keeps for each stays bounded.
    @Test
    void keepsABoundedHistoryForCowsFarAway() throws Exception {
        this.stand();
        this.onGround = true;
        final int count = 20;
        final float[][] cows = new float[count][];
        final Random random = new Random(5);
        for (int i = 0; i < count; i++) {
            final double angle = 2 * Math.PI * i / count, distance = 20 + random.nextDouble() * 20;
            cows[i] = new float[]{(float) (this.feet.x + distance * Math.cos(angle)), (float) (this.feet.z + distance * Math.sin(angle))};
            AddEntityPacket add = this.addEntity(FAR_RUNTIME_ID + i, -(FAR_RUNTIME_ID + i), this.mob.identifier());
            add.setPosition(Vector3f.from(cows[i][0], this.feet.y, cows[i][1]));
            this.server.send(add);
        }
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(FAR_RUNTIME_ID + count - 1) != null);
        for (int k = 0; k < 600; k++) {
            for (int i = 0; i < count; i++) {
                cows[i][0] += 0.1F * (float) Math.cos(k * 0.1 + i);
                cows[i][1] += 0.1F * (float) Math.sin(k * 0.1 + i);
                MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
                move.setRuntimeEntityId(FAR_RUNTIME_ID + i);
                move.setPosition(Vector3f.from(cows[i][0], this.feet.y, cows[i][1]));
                move.setRotation(Vector3f.ZERO);
                move.setOnGround(true);
                this.server.send(move);
            }
            this.server.send(new Flush());
            this.answerOthers();
            this.nextTick();
            this.input(this.feet.x + 1);
        }
        this.answerOthers();
        this.nextTick();
        this.input(this.feet.x + 1);
        final int[] sizes = onLoop(this.session, () -> {
            final PredictedMovementComponent movement = this.player.compensatedWorld.getEntity(FAR_RUNTIME_ID).getPredictedMovement();
            return new int[]{size(movement, PredictedMovementComponent.class, "recent"), size(movement.envelope(), FollowerEnvelope.class, "periods")};
        });
        assertTrue(sizes[0] <= 60 && sizes[1] <= 10, "recent " + sizes[0] + ", periods " + sizes[1]);
        this.assertNothingFailed();
    }

    private static int size(final Object owner, final Class<?> type, final String name) throws ReflectiveOperationException {
        final Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return ((Collection<?>) field.get(owner)).size();
    }

    // The cow steps out from behind a wall corner, 2.3 blocks in one move. Right after, Boar's set of where the client shows it is still behind the corner,
    // nearer than the cow's own box, which is in the open. The player turns from the corner to the cow's own box and hits it there. Reach tests the
    // blocks in the way of the cow's own boxes, as it did before the set, so it lets the hit through.
    @Test
    void passesAHitOnTheCowsOwnBoxWhileItsShownSetIsBehindAWall() throws Exception {
        // The wall is one block east of the player and one block to the side, two blocks high. The cow comes out from behind it.
        this.walls = new int[][]{{1, 1, 1}, {1, 2, 1}};
        this.stand();
        final int side = side((int) Math.floor(this.feet.z));
        final float behindX = this.feet.x + 2.0F, behindZ = this.feet.z + side * 1.6F;
        final float outX = this.feet.x + 2.8F, outZ = this.feet.z - side * 0.6F;
        AddEntityPacket add = this.addEntity(MOB_RUNTIME_ID, -MOB_RUNTIME_ID, this.mob.identifier());
        add.setPosition(Vector3f.from(behindX, this.feet.y, behindZ));
        this.server.send(add);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID) != null);
        for (int i = 0; i < 40; i++) {
            if (i % 8 == 0) {
                this.moveTo(behindX, behindZ, false);
            }
            this.answerOthers();
            this.nextTick();
            this.input(behindX, behindZ);
        }
        // The nearest points of the boxes Reach takes, Boar's box of the cow expanded by 0.1, behind the corner and in the open, at eye height.
        final float r = onLoop(this.session, () -> this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID).getDimensions().width()) / 2 + 0.1F;
        final float eyes = this.feet.y + EYES;
        final Vec3 corner = new Vec3(behindX - r, eyes, behindZ - side * r), open = new Vec3(outX - r, eyes, outZ + side * r);
        this.moveTo(outX, outZ, false);
        List<String> flags = this.reachWhile(() -> {
            for (int i = 0; i < 4; i++) {
                this.answerOthers();
                this.nextTick();
                this.inputLookingAt(corner);
            }
            assertTrue(onLoop(this.session, () -> trusted(this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID)) != null), "no shown set");
            this.client.session.get().sendPacket(attack());
            this.inputLookingAt(open);
            this.answerOthers();
            this.nextTick();
            this.inputLookingAt(open);
            return null;
        });
        assertEquals(List.of(), flags);
        assertEquals(1, this.attacksToServer);
        this.assertNothingFailed();
    }

    // The player rides a horse the server moved, then gets off. The client showed the horse where it moved it itself, not at the server's moves, so Boar
    // does not trust the horse's shown set for a while after.
    @Test
    void keepsNoShownSetOfAHorseForAWhileAfterThePlayerGetsOff() throws Exception {
        this.mob = HORSE;
        this.stand();
        final float startX = this.feet.x + 3;
        AddEntityPacket add = this.addEntity(MOB_RUNTIME_ID, -MOB_RUNTIME_ID, this.mob.identifier());
        add.setPosition(Vector3f.from(startX, this.feet.y, this.feet.z));
        this.server.send(add);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID) != null);
        boolean shownBefore = false;
        for (int i = 0; i < 16; i++) {
            if (i % 4 == 0) {
                this.move(startX + 0.2F * (i / 4 + 1), false);
            }
            this.answerOthers();
            this.nextTick();
            this.input(startX);
            shownBefore |= onLoop(this.session, () -> trusted(this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID)) != null);
        }
        assertTrue(shownBefore);
        this.server.send(link(-MOB_RUNTIME_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(this.session, () -> this.player.getVehicleData() != null);
        for (int i = 0; i < 4; i++) {
            this.answerOthers();
            this.nextTick();
            this.input(startX);
        }
        this.server.send(link(-MOB_RUNTIME_ID, EntityLinkData.Type.REMOVE));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(this.session, () -> this.player.getVehicleData() == null);
        for (int i = 0; i < 10; i++) {
            this.answerOthers();
            this.nextTick();
            this.input(startX);
            assertTrue(onLoop(this.session, () -> trusted(this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID)) == null), "input " + i);
        }
    }

    // The server moves the cow away from the player, 1.2 blocks a tick, and back slowly, three times. The player hits the cow at the near end of where the
    // client could have had it a tick before, within reach, while every place the client can have it now is out of reach. The client's pick tests the box
    // its last tick gave the cow, not where it is drawn between ticks, so Reach holds each hit back.
    @Test
    void holdsBackHitsOnWhereTheClientCouldHaveHadTheCowATickBefore() throws Exception {
        this.stand();
        final float startX = this.feet.x + 1 + this.mob.halfWidth();
        AddEntityPacket add = this.addEntity(MOB_RUNTIME_ID, -MOB_RUNTIME_ID, this.mob.identifier());
        add.setPosition(Vector3f.from(startX, this.feet.y, this.feet.z));
        this.server.send(add);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID) != null);
        List<Float> walk = new ArrayList<>();
        for (int round = 0; round < 3; round++) {
            for (int i = 1; i <= 8; i++) {
                walk.add(1.2F * i);
            }
            for (int i = 1; i <= 24; i++) {
                walk.add(9.6F - 0.4F * i);
            }
        }
        int attacks = 0;
        for (float away : walk) {
            MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
            move.setRuntimeEntityId(MOB_RUNTIME_ID);
            move.setPosition(Vector3f.from(startX + away, this.feet.y, this.feet.z));
            move.setRotation(Vector3f.ZERO);
            this.server.send(move);
            this.server.send(new Flush());
            this.answerLatencyAfter(MoveEntityAbsolutePacket.class);
            this.answerOthers();
            this.nextTick();
            float[] near = onLoop(this.session, () -> {
                EntityCache entity = this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID);
                PredictedMovementComponent movement = entity.getPredictedMovement();
                return trusted(entity) == null ? null : new float[]{movement.envelope().renderSet().minX(), movement.envelope().shownSet().minX()};
            });
            final float gap = this.feet.x + this.mob.halfWidth() + 0.1F;
            boolean attack = near != null && near[0] - gap <= 2.85F && near[1] - gap >= 2.95F;
            if (attack) {
                this.client.session.get().sendPacket(attack());
                attacks++;
            }
            this.input(attack ? near[0] : startX + away);
        }
        assertTrue(attacks >= 1, attacks + " attacks");
        assertEquals(0, this.attacksToServer);
        this.assertNothingFailed();
    }

    // The server moves the mob here, and the client answers.
    private void move(float x, boolean teleport) throws Exception {
        this.moveTo(x, this.feet.z, teleport);
    }

    private void moveTo(float x, float z, boolean teleport) throws Exception {
        MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
        move.setRuntimeEntityId(MOB_RUNTIME_ID);
        move.setPosition(Vector3f.from(x, this.feet.y, z));
        move.setRotation(Vector3f.ZERO);
        move.setTeleported(teleport);
        move.setOnGround(this.onGround);
        this.server.send(move);
        this.server.send(new Flush());
        this.answerLatencyAfter(MoveEntityAbsolutePacket.class);
    }

    private void mitigationsOff() throws Exception {
        onLoop(this.session, () -> {
            this.player.setDisableMitigations(true);
            return null;
        });
    }

    private interface When {
        // Each distance is from the player's eyes to the mob's box: where the client shows it, where Boar has it from the client's answers, and where the player aims.
        boolean attack(float shown, float server, float aimed);
    }

    // Adds the mob 1.5 blocks in front of the player and walks it away in 12 moves of the step, 200 ms apart, with an input every 50 ms.
    // Before an input the player attacks the mob when the client's view of it fits. Returns the number of attacks.
    private int walkTheMob(Aim aim, When when) throws Exception {
        final float startX = this.feet.x + 1.5F;
        AddEntityPacket add = this.addEntity(MOB_RUNTIME_ID, -MOB_RUNTIME_ID, this.mob.identifier());
        add.setPosition(Vector3f.from(startX, this.feet.y, this.feet.z));
        this.server.send(add);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        long arrived = System.nanoTime();
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(MOB_RUNTIME_ID) != null);
        ClientPredictedMovement client = new ClientPredictedMovement(new float[]{startX, this.feet.y, this.feet.z});
        client.add(arrived, new float[]{startX, this.feet.y, this.feet.z}, false);
        ClientPredictedMovement late = new ClientPredictedMovement(new float[]{startX, this.feet.y, this.feet.z}, TimeUnit.NANOSECONDS.toMillis(this.holdNs));
        late.add(arrived, new float[]{startX, this.feet.y, this.feet.z}, false);

        List<long[]> sent = new ArrayList<>();
        sent.add(new long[]{arrived, 0});
        // The moves on their way to the client: {when it gets them, the move}.
        ArrayDeque<long[]> coming = new ArrayDeque<>();
        long lastArrival = arrived;
        int attacks = 0;
        for (int i = 0; i < 56; i++) {
            if (i % 4 == 0 && i / 4 < 12) {
                int moves = i / 4 + 1;
                MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
                move.setRuntimeEntityId(MOB_RUNTIME_ID);
                move.setPosition(Vector3f.from(startX + moves * this.step, this.feet.y, this.feet.z));
                move.setRotation(Vector3f.ZERO);
                move.setOnGround(this.onGround);
                this.server.send(move);
                this.server.send(new Flush());
                List<NetworkStackLatencyPacket> latencies = this.latencyAfter(MoveEntityAbsolutePacket.class);
                long now = System.nanoTime();
                lastArrival = Math.max(lastArrival, now + (this.downJitterMs == 0 ? 0 : TimeUnit.MILLISECONDS.toNanos(this.random.nextLong(this.downJitterMs + 1))));
                long hold = this.holdNs;
                this.holdNs += lastArrival - now;
                this.answerOrHold(latencies, now);
                this.holdNs = hold;
                coming.add(new long[]{lastArrival, moves});
                sent.add(new long[]{now, moves});
            }
            this.answerOthers();
            this.nextTick();
            long now = System.nanoTime();
            while (!coming.isEmpty() && coming.peek()[0] <= now) {
                long[] move = coming.poll();
                client.add(move[0], new float[]{startX + move[1] * this.step, this.feet.y, this.feet.z}, this.onGround);
                late.add(move[0], new float[]{startX + move[1] * this.step, this.feet.y, this.feet.z}, this.onGround);
            }
            float shownX = client.position()[0];
            float serverX = startX, pastX = startX;
            for (long[] move : sent) {
                if (move[0] <= now - this.holdNs) {
                    serverX = startX + move[1] * this.step;
                }
                if (move[0] <= now - TimeUnit.MILLISECONDS.toNanos(1500)) {
                    pastX = startX + move[1] * this.step;
                }
            }
            // The player looks at the mob where it hits it, and attacks before the client's tick moves the mob on.
            float aimX = switch (aim) {
                case SHOWN -> shownX;
                case PAST -> pastX;
                case LATE -> late.position()[0];
                case SERVER -> serverX;
            };
            if (i >= 8 && when.attack(this.distance(shownX), this.distance(serverX), this.distance(aimX))) {
                this.client.session.get().sendPacket(attack());
                attacks++;
            }
            client.tick(now);
            late.tick(now);
            long lateMs = this.inputLateMs[0] + this.random.nextLong(this.inputLateMs[1] - this.inputLateMs[0] + 1);
            if (lateMs > 0) {
                Thread.sleep(lateMs);
            }
            this.input(aimX);
        }
        // Reach checks the last attack on the next input.
        this.answerOthers();
        this.nextTick();
        this.input(this.feet.x + 20);
        return attacks;
    }

    // From the player's eyes to the box of the mob at this X on the player's line.
    private float distance(float mobX) {
        float dx = Math.max(0, mobX - this.mob.halfWidth() - this.feet.x);
        float dy = Math.max(0, this.feet.y + EYES - (this.feet.y + this.mob.height()));
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    // The set Boar trusts for hits on this actor, or null.
    private static PositionSet trusted(EntityCache entity) {
        EntityCache.Shown shown = entity.shown();
        return shown == null ? null : shown.trusted();
    }

    // The way along Z that stays in the chunk of the block at this Z.
    private static int side(int z) {
        return (z & 15) >= 1 ? -1 : 1;
    }

    // The client's next tick, 50 ms after the last by the clock. A client keeps its ticks to the clock, and catches up after a short stall.
    private void nextTick() throws InterruptedException {
        long now = System.nanoTime();
        this.tickNs = this.tickNs == 0 || now - this.tickNs > TimeUnit.MILLISECONDS.toNanos(250) ? now + TimeUnit.MILLISECONDS.toNanos(50)
                : this.tickNs + TimeUnit.MILLISECONDS.toNanos(50);
        if (this.tickNs > now) {
            TimeUnit.NANOSECONDS.sleep(this.tickNs - now);
        }
    }

    // The floor chunk, stone at Y 0, with the walls.
    private ByteBuf floorAndWalls(Vector3i floor) {
        ByteBuf data = stoneFloor(this.airRuntimeId, this.stoneRuntimeId);
        for (int[] wall : this.walls) {
            // Blocks are indexed x << 8 | z << 4 | y, 32 to a word, after the 4 bytes of header.
            int index = ((floor.getX() + wall[0]) & 15) << 8 | ((floor.getZ() + side(floor.getZ()) * wall[2]) & 15) << 4 | wall[1];
            int at = 4 + (index >> 5) * 4;
            data.setIntLE(at, data.getIntLE(at) | 1 << (index & 31));
        }
        return data;
    }

    // The player's attack on the mob with an empty hand.
    private static InventoryTransactionPacket attack() {
        return attack(MOB_RUNTIME_ID);
    }

    private static InventoryTransactionPacket attack(long runtimeId) {
        InventoryTransactionPacket attack = new InventoryTransactionPacket();
        attack.setTransactionType(InventoryTransactionType.ITEM_USE_ON_ENTITY);
        attack.setActionType(1);
        attack.setRuntimeEntityId(runtimeId);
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
        this.sendChunk(floor.getX() >> 4, floor.getZ() >> 4, this.floorAndWalls(floor));
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getChunk(floor.getX() >> 4, floor.getZ() >> 4) != null);
        this.feet = new Vec3(floor.getX() + 0.5F, 1, floor.getZ() + 0.5F);
        for (int i = 0; i < 12; i++) {
            this.answerOthers();
            this.nextTick();
            this.input(this.feet.x + 20);
        }
    }

    // The next input of the player standing on the floor and facing east, looking at the mob at this X, once the server has it.
    private void input(float aimX) throws Exception {
        this.input(aimX, this.feet.z);
    }

    // The next input, looking at the mob at this X and Z.
    private void input(float aimX, float aimZ) throws Exception {
        float dx = aimX - this.feet.x, dz = aimZ - this.feet.z;
        float pitch = (float) Math.toDegrees(Math.atan2(EYES - this.mob.height() / 2, Math.max(0.01F, (float) Math.sqrt(dx * dx + dz * dz) - this.mob.halfWidth())));
        this.inputWithLook(pitch, (float) -Math.toDegrees(Math.atan2(dx, dz)));
    }

    // The next input, looking straight at this point.
    private void inputLookingAt(Vec3 point) throws Exception {
        float dx = point.x - this.feet.x, dy = point.y - (this.feet.y + EYES), dz = point.z - this.feet.z;
        this.inputWithLook((float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz))), (float) -Math.toDegrees(Math.atan2(dx, dz)));
    }

    private void inputWithLook(float pitch, float yaw) throws Exception {
        PlayerAuthInputPacket input = authInput();
        input.setRotation(Vector3f.from(pitch, yaw, yaw));
        input.setInteractRotation(Vector2f.from(pitch, yaw));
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

    // Answers each latency packet the client got, after the hold.
    private void answerOthers() throws Exception {
        final List<NetworkStackLatencyPacket> latencies = new ArrayList<>();
        for (BedrockPacket packet; (packet = this.client.received.poll()) != null; ) {
            if (packet instanceof NetworkStackLatencyPacket latency && latency.isFromServer()) {
                latencies.add(latency);
            }
        }
        this.answerOrHold(latencies, System.nanoTime());
    }

    // Answers these latency packets, got now, and the held ones that are due, in order.
    private void answerOrHold(List<NetworkStackLatencyPacket> latencies, long now) throws Exception {
        for (NetworkStackLatencyPacket latency : latencies) {
            this.heldAnswers.add(new Object[]{now + this.holdNs, latency});
        }
        while (!this.heldAnswers.isEmpty() && (long) this.heldAnswers.peek()[0] <= now) {
            this.answer((NetworkStackLatencyPacket) this.heldAnswers.poll()[1]);
        }
    }
}
