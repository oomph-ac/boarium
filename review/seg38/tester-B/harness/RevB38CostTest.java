package ac.oomph.boarium.session;

import ac.boar.anticheat.compensated.cache.entity.EntityCache;
import ac.boar.anticheat.util.Pair;
import ac.boar.anticheat.util.math.Box;
import ac.boar.anticheat.util.math.ReachUtil;
import ac.boar.anticheat.util.math.Vec3;
import ac.oomph.boarium.server.packet.Flush;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.cloudburstmc.protocol.bedrock.packet.AddEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityAbsolutePacket;
import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

// Reviewer B, segment 38: Boar's cost per input with 0, 20 and 100 mobs walking within 16 blocks. All of a session's work runs on its one event loop thread.
// (a) that thread's CPU per input over 200 inputs, all work included (the mob moves too); (b) tickFollowerHistories alone, and a hit's
// shownBoxes + calculateReach, timed on the loop.
class RevB38CostTest extends RevB38Base {
    @Override BedrockCodec codec() { return Bedrock_v2225.CODEC; }
    @Override boolean off() { return false; }

    @Test void cost0() throws Exception { this.cost(0); }
    @Test void cost20() throws Exception { this.cost(20); }
    @Test void cost100() throws Exception { this.cost(100); }

    // tickFollowerHistories timed on each real input while the mobs move (only on the instrumented copy, which counts it in BoarPlayer).
    static void resetLiveCost() {
        try {
            Class<?> c = ac.boar.anticheat.player.BoarPlayer.class;
            c.getField("costNs").setLong(null, 0);
            c.getField("costCount").setLong(null, 0);
        } catch (ReflectiveOperationException e) {
            // not instrumented
        }
    }

    static String liveCost() {
        try {
            Class<?> c = ac.boar.anticheat.player.BoarPlayer.class;
            long ns = c.getField("costNs").getLong(null), count = c.getField("costCount").getLong(null);
            return "liveTickFollowerHistories=" + (count == 0 ? -1 : ns / count) + "ns over " + count;
        } catch (ReflectiveOperationException e) {
            return "liveTickFollowerHistories=n/a";
        }
    }

    void cost(int n) throws Exception {
        this.rnd = new Random(n);
        this.stand(false);
        long threadId = onLoop(this.session, () -> Thread.currentThread().threadId());
        ThreadMXBean mx = ManagementFactory.getThreadMXBean();
        float[][] mobs = new float[n][3];
        for (int i = 0; i < n; i++) {
            double a = this.rnd.nextDouble() * 2 * Math.PI, r = 3 + this.rnd.nextDouble() * 12;
            mobs[i] = new float[]{(float) (this.feet.x + r * Math.cos(a)), this.feet.y, (float) (this.feet.z + r * Math.sin(a))};
            AddEntityPacket add = this.addEntity(100 + i, -(100 + i), "minecraft:cow");
            add.setPosition(Vector3f.from(mobs[i][0], mobs[i][1], mobs[i][2]));
            add.getMetadata().put(org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes.WIDTH, 0.9F);
            add.getMetadata().put(org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes.HEIGHT, 1.3F);
            this.server.send(add);
        }
        this.server.send(new Flush());
        Handler none = d -> {};
        long next = System.nanoTime();
        long cpu0 = 0, wall0 = 0;
        int inputs = 0, measured = 0;
        for (int k = 0; k < 60 + 200; k++) {
            next += 50 * MS;
            for (int i = 0; i < n; i++) {
                mobs[i][0] += 0.11F * (float) Math.cos(k * 0.05 + i);
                mobs[i][2] += 0.11F * (float) Math.sin(k * 0.05 + i);
                MoveEntityAbsolutePacket m = new MoveEntityAbsolutePacket();
                m.setRuntimeEntityId(100 + i);
                m.setPosition(Vector3f.from(mobs[i][0], mobs[i][1], mobs[i][2]));
                m.setRotation(Vector3f.ZERO);
                m.setOnGround(true);
                this.server.send(m);
            }
            this.server.send(new Flush());
            if (k == 60) {
                onLoop(this.session, () -> {
                    resetLiveCost();
                    return null;
                });
                cpu0 = mx.getThreadCpuTime(threadId);
                wall0 = System.nanoTime();
            }
            this.sendUp(System.nanoTime(), this.input(0, -90));
            while (System.nanoTime() < next) {
                this.pump(none);
                Thread.sleep(1);
            }
            if (k >= 60) {
                measured++;
            }
        }
        long cpu = mx.getThreadCpuTime(threadId) - cpu0;
        String live = onLoop(this.session, RevB38CostTest::liveCost);
        // (b): tickFollowerHistories alone, 400 times with the tick moved on each time, then shownBoxes and calculateReach on the nearest mob.
        String micro = onLoop(this.session, () -> {
            long t0 = System.nanoTime();
            for (int i = 0; i < 400; i++) {
                this.player.tick++;
                this.player.tickFollowerHistories();
            }
            long tick = (System.nanoTime() - t0) / 400;
            EntityCache nearest = null;
            float best = Float.MAX_VALUE;
            int trusted = 0, boxCount = 0;
            for (EntityCache e : this.player.compensatedWorld.getEntities().values()) {
                EntityCache.Shown sh = e.shown();
                if (sh != null && sh.trusted() != null) {
                    trusted++;
                    boxCount += e.shownBoxes(sh.trusted()).size();
                }
                float d = e.getCurrent().getPos().squaredDistanceTo(this.player.stateVector.position);
                if (d < best && e.getRuntimeId() >= 100) {
                    best = d;
                    nearest = e;
                }
            }
            long shownNs = -1, hitNs = -1, missNs = -1;
            int nb = -1, nm = -1;
            float hitD = -1, missD = -1;
            if (nearest != null) {
                EntityCache e = nearest;
                // What Reach does per attack: shown() at the attack, then the boxes at the check.
                long t1 = System.nanoTime();
                List<Box> shownBoxes = null, missBoxes = null;
                EntityCache.Shown last = null;
                for (int i = 0; i < 1000; i++) {
                    EntityCache.Shown sh = e.shown();
                    last = sh;
                    shownBoxes = sh == null || sh.trusted() == null ? null : e.shownBoxes(sh.trusted());
                    missBoxes = null;
                    if (sh != null && sh.moves() != null) {
                        missBoxes = shownBoxes != null ? shownBoxes : sh.all() == null ? List.of() : e.shownBoxes(sh.all());
                    }
                }
                final EntityCache.Shown shownAtAttack = last;
                shownNs = (System.nanoTime() - t1) / 1000;
                nb = shownBoxes == null ? -1 : shownBoxes.size();
                nm = missBoxes == null ? -1 : missBoxes.size();
                Pair<Vec3, Vec3> me = new Pair<>(this.player.stateVector.position, this.player.stateVector.position);
                Pair<Vec3, Vec3> it = new Pair<>(e.getCurrent().getPrevPos(), e.getCurrent().getPos());
                Vec3 p = e.getCurrent().getPos();
                Vec3 eye = this.player.stateVector.position;
                float dx = p.x - eye.x, dy = p.y + 0.6F - (eye.y + 1.62F), dz = p.z - eye.z;
                float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
                org.cloudburstmc.math.vector.Vector2f at = org.cloudburstmc.math.vector.Vector2f.from((float) -Math.toDegrees(Math.asin(dy / len)),
                        (float) -Math.toDegrees(Math.atan2(dx, dz)));
                org.cloudburstmc.math.vector.Vector2f away = org.cloudburstmc.math.vector.Vector2f.from(-80F, at.getY() + 180F);
                org.cloudburstmc.math.vector.Vector2f keepPrev = this.player.prevInteractRotation, keep = this.player.interactRotation;
                this.player.prevInteractRotation = at;
                this.player.interactRotation = at;
                long t2 = System.nanoTime();
                for (int i = 0; i < 1000; i++) {
                    hitD = reachLikeReach(this.player, me, e, it, shownBoxes, missBoxes, shownAtAttack);
                }
                hitNs = (System.nanoTime() - t2) / 1000;
                this.player.prevInteractRotation = away;
                this.player.interactRotation = away;
                long t3 = System.nanoTime();
                for (int i = 0; i < 1000; i++) {
                    missD = reachLikeReach(this.player, me, e, it, shownBoxes, missBoxes, shownAtAttack);
                }
                missNs = (System.nanoTime() - t3) / 1000;
                this.player.prevInteractRotation = keepPrev;
                this.player.interactRotation = keep;
            }
            return "tickFollowerHistories=" + tick + "ns trustedSets=" + trusted + " totalTrustedBoxes=" + boxCount + " shownAndBoxes=" + shownNs + "ns(" + nb
                    + " shown, " + nm + " miss boxes) calculateReachHit=" + hitNs + "ns(d=" + hitD + ") calculateReachMiss=" + missNs + "ns(d=" + missD + ")";
        });
        this.record(String.format(Locale.ROOT, "cost mobs=%d inputs=%d loopCpuPerInput=%dus wall=%dms %s other=%s", n, measured, cpu / measured / 1000,
                (System.nanoTime() - wall0) / MS, live + " " + micro, this.violations.stream().limit(3).toList()));
        this.unlisten();
    }
    // As Reach.check: the shown boxes, then on a full miss the miss report.
    static float reachLikeReach(ac.boar.anticheat.player.BoarPlayer player, Pair<Vec3, Vec3> me, EntityCache e, Pair<Vec3, Vec3> it, List<Box> shownBoxes,
            List<Box> setBoxes, EntityCache.Shown shown) {
        ReachUtil.Result r = ReachUtil.calculateReach(player, me, e, it, shownBoxes, 2.91F);
        if (r == ReachUtil.Result.MISS && shown != null && shown.moves() != null) {
            r = ReachUtil.missDistance(player, me, e, it, setBoxes, shown.moves(), 2.91F);
        }
        return r.distance();
    }
}
