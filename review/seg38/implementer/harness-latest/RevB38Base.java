package ac.oomph.boarium.session;

import ac.boar.anticheat.Boar;
import ac.boar.anticheat.compensated.cache.entity.EntityCache;
import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.anticheat.util.math.Box;
import ac.boar.anticheat.util.math.Vec3;
import ac.boar.anticheat.violation.ViolationListener;
import ac.oomph.boarium.server.packet.Flush;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityLinkData;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.InventoryTransactionType;
import org.cloudburstmc.protocol.bedrock.packet.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

// Reviewer B, segment 38: a client with latency and jitter on both links, which shows a remote mob as the decompiled client does (RevB38Client),
// and hits it as an honest player or as a cheat. Real time: Boar stamps its sends with System.nanoTime.
abstract class RevB38Base extends BoarSessionBase {
    static final float EYES = 1.62001F;
    static final float EDGE = 2.99F;
    static final long MS = 1_000_000L;
    static final long MOB = 30, VEHICLE = 31;
    static final Path OUT = Path.of("C:/Users/benji/AppData/Local/Temp/claude/s/812808699971/scratchpad/seg38/r6/Bout/results.txt");

    // SHOWN: the box after this tick. PREV: the box after the last tick (the pick of the frames before this tick). RENDER: between the two.
    // AHEAD (round 5): while the server holds the mob still, a hit on the part of its box moved aheadDist along its last motion that the true box does not hold.
    enum Aim { SHOWN, PREV, RENDER, BACK, FAR, GLIDE, AHEAD }

    interface MobPath {
        // {dx, dy, dz, onGround (1 or 0)} from the player's feet, at t seconds after the spawn
        float[] at(double t);
    }

    static final class Scn {
        String name;
        MobPath path = circle(3.4F, 2.2F);
        long[] gapsMs = {50};
        boolean delta, motionEach;
        double seconds = 5, warmup = 1.0;
        long downMs, upMs, jitterMs, holdAnswersMs;
        long[] inputExtraMs = {0};
        Aim aim = Aim.SHOWN;
        float aimParam;
        int attacksPerTick = 1;
        boolean stepFirst = true;
        String mob = "minecraft:cow";
        float halfWidth = 0.45F, height = 1.3F;
        boolean onlyOwnChunk, player, trace;
        // BACK: hit only while the honest client shows the mob at least this far
        float minShownDist;
        String ride;
        // knockback: a SetEntityMotion at each of these times (s)
        double[] motionAt = {};
        long seed = 1;
        // Round 2 attacks on the input-tick clock: send only every n-th input; answer only every n-th latency packet; answer each even packet
        // after the odd one behind it; every n ticks send 4 inputs at once (Timer refuses the extra ones with mitigations on).
        int inputEvery = 1, answerEvery = 1, timerBurstEvery;
        boolean swapAnswers;
        // GLIDE: aim this far back along the last teleport's jump from where the honest client shows the mob, within 2 s of the jump.
        float glideBack;
        // Round 3: jitter on one link only; stalls (every stallEveryMs, packets that would arrive in the first stallMs wait to its end) on one link.
        long downJitterMs, upJitterMs, downStallEveryMs, downStallMs, upStallEveryMs, upStallMs;
        // A client freeze (loading screen, hitch): from freezeAtMs for freezeMs it neither ticks nor handles packets. Then it either runs the missed
        // ticks at once (catchUp) or skips their numbers. remobAfterFreeze: the server removes the mob and adds it again at the freeze (dimension, respawn).
        long freezeAtMs, freezeMs;
        boolean freezeCatchUp, remobAfterFreeze;
        // Cheat: answers held holdAnswersMs until releaseAtMs, then released dripPerTick a tick (0: all at once) until caught up.
        long releaseAtMs;
        // Round 4: the hold starts again every holdEveryMs (0: once); listFlags: every Reach flag's time and source in the line.
        long holdEveryMs;
        boolean listFlags;
        int dripPerTick;
        // The server moves the mob across a jump without the teleport flag (the client glides across either way).
        boolean noTeleportFlag;
        // Round 4: FAR hits within farBand under EDGE + aimParam; probe: count the jump guard's trips and the reasons Boar gives each tick.
        float farBand = 0.25F;
        // A move longer than this (|dx| + |dz|) is a jump; pieces of one jump sent within 150 ms of each other count as one, from the first piece's start.
        float jumpDetect = 4.5F;
        boolean probe;
        // Round 5: skipSame: the server sends no move while the mob stands. alwaysAttack: an honest attack each tick wherever the mob is (set width runs).
        boolean skipSame, alwaysAttack;
        float aheadDist;
        // Attack spam: spamN attacks an input, one of them (its place turns each input) at a second mob spamFar blocks away; the look at that mob or at the near one.
        int spamN;
        float spamFar;
        boolean spamLookFar;
        // Horizontal unit direction of the path, for the width records.
        float ux = 1, uz = 0;

        Scn(String name) {
            this.name = name;
        }
    }

    static MobPath circle(float radius, float speed) {
        return t -> {
            double a = speed * t / radius;
            return new float[]{(float) (radius * Math.cos(a)), 0, (float) (radius * Math.sin(a)), 1};
        };
    }

    // Walks straight away from the player to 5 blocks and back to 1.6, at this speed.
    static MobPath radial(float speed) {
        return t -> {
            double span = 5.0 - 1.6, phase = (speed * t) % (2 * span);
            double r = phase < span ? 1.6 + phase : 1.6 + 2 * span - phase;
            return new float[]{(float) r, 0, 0, 1};
        };
    }

    // A circle with a jump every 0.6 s (1.25 blocks high), on the ground only at the start of each jump.
    static MobPath jumping(float radius, float speed) {
        MobPath c = circle(radius, speed);
        return t -> {
            float[] p = c.at(t);
            double u = (t % 0.6) / 0.6;
            p[1] = (float) (5.0 * u * (1 - u));
            p[3] = u < 0.08 ? 1 : 0;
            return p;
        };
    }

    // A circle; every 2 s the mob is knocked 2 blocks outward and up, flies for 0.5 s, then walks back.
    static MobPath knocked(float radius, float speed) {
        return t -> {
            double a = speed * t / radius;
            double u = t % 2.0;
            double out = u < 0.5 ? 2.0 * (1 - Math.pow(0.002, u)) : 2.0 * Math.max(0, 1 - (u - 0.5) / 1.0) * (1 - Math.pow(0.002, 0.5));
            double up = u < 0.5 ? 0.9 * Math.sin(Math.PI * u / 0.5) : 0;
            double r = radius + out;
            return new float[]{(float) (r * Math.cos(a)), (float) up, (float) (r * Math.sin(a)), u < 0.5 ? 0 : 1};
        };
    }

    // A circle; every 2 s the mob is teleported half way round.
    static MobPath teleporting(float radius, float speed) {
        return t -> {
            double a = speed * t / radius + Math.PI * Math.floor(t / 2.0);
            return new float[]{(float) (radius * Math.cos(a)), 0, (float) (radius * Math.sin(a)), 1};
        };
    }

    // A circle; every 2 s the mob is teleported a quarter of the way round, so the jump does not pass through the player.
    static MobPath quarterTeleporting(float radius, float speed) {
        return t -> {
            double a = speed * t / radius + Math.PI / 2 * Math.floor(t / 2.0);
            return new float[]{(float) (radius * Math.cos(a)), 0, (float) (radius * Math.sin(a)), 1};
        };
    }

    static final long FARMOB = 32;

    // Round 5 hooks: before the run (the mob is not added yet), at each attack sent ({index, t ms, view x, y, z, newest sent x, z, ms since the mob stopped or -1, trust}),
    // and the extra text of the result line.
    void beforeRun(Scn s) {}

    void onAttackSent(Scn s, float[] info) {}

    String afterRun(Scn s) { return ""; }

    Session session;
    BoarPlayer player;
    Vec3 feet;
    long inputTick = 1;
    final List<String> violations = new CopyOnWriteArrayList<>();
    ViolationListener listener;

    abstract boolean off();

    long runStart;

    // The shown set Boar trusts for hits: shown().trusted() after round 2, shownSet() before.
    static Object trustedShownSet(EntityCache e) throws ReflectiveOperationException {
        try {
            Object shown = e.getClass().getMethod("shown").invoke(e);
            return shown == null ? null : shown.getClass().getMethod("trusted").invoke(shown);
        } catch (NoSuchMethodException ex) {
            return e.getClass().getMethod("shownSet").invoke(e);
        }
    }

    // 0 when Boar trusts the mob's shown sets at this moment, 1 when it falls back to today's two boxes, 2 on code without shown sets.
    float trust() {
        try {
            return onLoop(this.session, () -> {
                EntityCache e = this.player.compensatedWorld.getEntity(MOB);
                if (e == null) {
                    return 1F;
                }
                try {
                    return trustedShownSet(e) == null ? 1F : 0F;
                } catch (NoSuchMethodException ex) {
                    return 2F;
                }
            });
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    String tag() {
        return this.codec().getProtocolVersion() + (this.off() ? " off" : " on");
    }

    void record(String line) {
        try {
            Files.writeString(OUT, this.getClass().getSimpleName() + " " + this.tag() + " " + line + System.lineSeparator(), StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Round 4: the jump guard's and the late guard's ticks left, read each tick; a rise is a new trip. Also why Boar does not trust the set.
    void probeGuard(Result r) {
        try {
            int[] got = onLoop(this.session, () -> {
                EntityCache e = this.player.compensatedWorld.getEntity(MOB);
                if (e == null) {
                    return new int[]{-1, -1, -1};
                }
                Object pm;
                try {
                    pm = e.getClass().getMethod("getPredictedMovement").invoke(e);
                } catch (NoSuchMethodException ex) {
                    return new int[]{-1, -1, -2};
                }
                if (pm == null) {
                    return new int[]{-1, -1, -1};
                }
                int[] out = new int[3];
                String[] names = {"teleport", "late"};
                for (int i = 0; i < 2; i++) {
                    java.lang.reflect.Field f = pm.getClass().getDeclaredField(names[i]);
                    f.setAccessible(true);
                    Object guard = f.get(pm);
                    java.lang.reflect.Field t = guard.getClass().getDeclaredField("ticks");
                    t.setAccessible(true);
                    out[i] = t.getInt(guard);
                }
                Object why = pm.getClass().getMethod("untrustedReason", long.class).invoke(pm, this.player.tick);
                r.reasons.merge(why == null ? "trusted" : why.toString(), 1, Integer::sum);
                return out;
            });
            if (got[0] > r.lastGuard) {
                r.guardTrips++;
            }
            if (got[1] > r.lastLate) {
                r.lateTrips++;
            }
            r.lastGuard = got[0];
            r.lastLate = got[1];
        } catch (Exception ex) {
            r.reasons.merge("err", 1, Integer::sum);
        }
    }

    // ---- the stand ----

    void stand(boolean onlyOwnChunk) throws Exception {
        this.session = this.spawn();
        this.player = this.inSurvival(this.session);
        if (this.off()) {
            onLoop(this.session, () -> {
                this.player.setDisableMitigations(true);
                return null;
            });
        }
        // In the own-chunk stand the player stands 1 block from the chunk's west edge, so the mob walks through chunks the client never got.
        int localX = onlyOwnChunk ? 1 : 8;
        Vector3i floor = Vector3i.from(((this.startGame.getPlayerPosition().getFloorX() >> 4) + 3) * 16 + localX, 0,
                ((this.startGame.getPlayerPosition().getFloorZ() >> 4) * 16) + 8);
        onLoop(this.session, () -> {
            this.player.setPos(new Vec3(floor.getX() + 0.5F, 1, floor.getZ() + 0.5F));
            return null;
        });
        int cx = floor.getX() >> 4, cz = floor.getZ() >> 4;
        int r = onlyOwnChunk ? 0 : 1;
        for (int x = cx - r; x <= cx + r; x++) {
            for (int z = cz - r; z <= cz + r; z++) {
                this.sendChunk(x, z, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
            }
        }
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getChunk(cx + r, cz + r) != null);
        this.feet = new Vec3(floor.getX() + 0.5F, 1, floor.getZ() + 0.5F);
        for (int i = 0; i < 12; i++) {
            this.answerLatency();
            Thread.sleep(50);
            this.syncInput(0, 0);
        }
        this.listener = violation -> {
            if (violation.player() == this.player) {
                this.violations.add(violation.check().getClass().getSimpleName() + " " + violation.verbose().lines().findFirst().orElse("")
                        + " @" + (this.runStart == 0 ? -1 : (System.nanoTime() - this.runStart) / MS));
            }
        };
        Boar.getInstance().getViolationRegistry().register(this.listener);
    }

    void unlisten() {
        if (this.listener != null) {
            Boar.getInstance().getViolationRegistry().unregister(this.listener);
        }
    }

    PlayerAuthInputPacket input(float pitch, float yaw) {
        PlayerAuthInputPacket input = authInput();
        input.setRotation(Vector3f.from(pitch, yaw, yaw));
        input.setInteractRotation(Vector2f.from(pitch, yaw));
        input.setPosition(Vector3f.from(this.feet.x, this.feet.y + EYES, this.feet.z));
        input.setDelta(Vector3f.from(0, -0.0784F, 0));
        input.setMotion(Vector2f.ZERO);
        input.setTick(this.inputTick++);
        return input;
    }

    void syncInput(float pitch, float yaw) throws Exception {
        PlayerAuthInputPacket input = this.input(pitch, yaw);
        this.client.session.get().sendPacket(input);
        while (true) {
            BedrockPacket packet = this.server.received.poll(10, java.util.concurrent.TimeUnit.SECONDS);
            assertTrueish(packet != null, "no input " + input.getTick());
            if (packet instanceof PlayerAuthInputPacket got && got.getTick() == input.getTick()) {
                return;
            }
        }
    }

    static void assertTrueish(boolean b, String m) {
        if (!b) {
            throw new AssertionError(m);
        }
    }

    static InventoryTransactionPacket attack(long target, int index) {
        InventoryTransactionPacket attack = new InventoryTransactionPacket();
        attack.setTransactionType(InventoryTransactionType.ITEM_USE_ON_ENTITY);
        attack.setActionType(1);
        attack.setRuntimeEntityId(target);
        attack.setHotbarSlot(0);
        attack.setItemInHand(ItemData.AIR);
        attack.setPlayerPosition(Vector3f.ZERO);
        attack.setClickPosition(Vector3f.from(index, 0, 0));
        return attack;
    }

    // ---- the network ----

    record Down(long arrival, long handle, BedrockPacket packet) {}

    record Up(long deliver, BedrockPacket packet) {}

    Random rnd;
    long downNs, upNs, jitterNs, holdNs;
    final ArrayDeque<Down> down = new ArrayDeque<>();
    final ArrayDeque<Up> up = new ArrayDeque<>();
    long lastArrival, lastHandle, lastDeliver;
    final Set<Integer> passed = new HashSet<>();
    int inputsAtServer;

    int latencySeen;
    final ArrayDeque<BedrockPacket> dripQueue = new ArrayDeque<>();
    Scn scn;

    long jitter() {
        return this.jitterNs == 0 ? 0 : (long) (this.rnd.nextDouble() * this.jitterNs);
    }

    long oneWay(long ms) {
        return ms == 0 ? 0 : (long) (this.rnd.nextDouble() * ms * MS);
    }

    // The end of the stall window t falls in, or t.
    long stalled(long t, long everyMs, long stallMs) {
        if (everyMs == 0) {
            return t;
        }
        long rel = t - this.runStart, every = everyMs * MS;
        if (this.runStart == 0 || rel < 0) {
            return t;
        }
        long into = rel % every;
        return into < stallMs * MS ? t - into + stallMs * MS : t;
    }

    // True while the client holds its answers, rel ns after the run's start.
    boolean inHold(long rel) {
        long from = (this.scn.releaseAtMs - this.scn.holdAnswersMs) * MS;
        if (this.scn.releaseAtMs <= 0 || rel < from) {
            return false;
        }
        return this.scn.holdEveryMs == 0 ? rel < this.scn.releaseAtMs * MS : (rel - from) % (this.scn.holdEveryMs * MS) < this.scn.holdAnswersMs * MS;
    }

    boolean frozen(long t) {
        return this.scn != null && this.scn.freezeMs > 0 && this.runStart != 0 && t - this.runStart >= this.scn.freezeAtMs * MS
                && t - this.runStart < (this.scn.freezeAtMs + this.scn.freezeMs) * MS;
    }

    long freezeEnd() {
        return this.runStart + (this.scn.freezeAtMs + this.scn.freezeMs) * MS;
    }

    // The client sends this packet at sendNs. A packet the client sends later (a held answer or input) does not hold the ones it sends before:
    // it joins the ordered link only at its send time.
    void sendUp(long sendNs, BedrockPacket packet) {
        this.scheduled.add(new long[]{sendNs, this.scheduledSeq++});
        this.scheduledPackets.put(this.scheduledSeq - 1, packet);
    }

    final PriorityQueue<long[]> scheduled = new PriorityQueue<>((x, y) -> x[0] != y[0] ? Long.compare(x[0], y[0]) : Long.compare(x[1], y[1]));
    final Map<Long, BedrockPacket> scheduledPackets = new HashMap<>();
    long scheduledSeq;

    private void link(long sendNs, BedrockPacket packet) {
        long deliver = Math.max(this.lastDeliver, sendNs + this.upNs + this.jitter() + (this.scn == null ? 0 : this.oneWay(this.scn.upJitterMs)));
        if (this.scn != null) {
            deliver = this.stalled(deliver, this.scn.upStallEveryMs, this.scn.upStallMs);
        }
        this.lastDeliver = deliver;
        this.up.add(new Up(deliver, packet));
    }

    interface Handler {
        void handle(Down d);
    }

    void pump(Handler handler) throws Exception {
        long now = System.nanoTime();
        for (BedrockPacket p; (p = this.client.received.poll()) != null; ) {
            long a = Math.max(this.lastArrival, now + this.downNs + this.jitter() + (this.scn == null ? 0 : this.oneWay(this.scn.downJitterMs)));
            if (this.scn != null) {
                a = this.stalled(a, this.scn.downStallEveryMs, this.scn.downStallMs);
            }
            long h = Math.max(this.lastHandle, a + (long) (this.rnd.nextDouble() * 16 * MS));
            if (this.frozen(h)) {
                h = this.freezeEnd() + (long) (this.rnd.nextDouble() * MS);
            }
            this.lastArrival = a;
            this.lastHandle = h;
            this.down.add(new Down(a, h, p));
        }
        while (!this.down.isEmpty() && this.down.peek().handle() <= now) {
            Down d = this.down.poll();
            if (d.packet() instanceof NetworkStackLatencyPacket latency && latency.isFromServer()) {
                NetworkStackLatencyPacket answer = new NetworkStackLatencyPacket();
                answer.setTimestamp(latency.getTimestamp() * 1_000_000);
                int n = this.latencySeen++;
                if (this.scn != null && n % this.scn.answerEvery != 0) {
                    continue;
                }
                long extra = this.scn != null && this.scn.swapAnswers && n % 2 == 0 ? 120 * MS : 0;
                if (this.scn != null && this.scn.releaseAtMs > 0) {
                    // held from the start of the run until releaseAtMs, then released at dripPerTick a tick
                    long rel = this.runStart == 0 ? 0 : d.handle() - this.runStart;
                    if (this.runStart != 0 && this.inHold(rel)) {
                        this.dripQueue.add(answer);
                        continue;
                    }
                    if (!this.dripQueue.isEmpty()) {
                        this.dripQueue.add(answer);
                        continue;
                    }
                    this.sendUp(d.handle() + extra, answer);
                    continue;
                }
                this.sendUp(d.handle() + this.holdNs + extra, answer);
            } else {
                handler.handle(d);
            }
        }
        this.deliverUp(now);
        for (BedrockPacket p; (p = this.server.received.poll()) != null; ) {
            if (p instanceof InventoryTransactionPacket t && t.getTransactionType() == InventoryTransactionType.ITEM_USE_ON_ENTITY) {
                this.passed.add((int) t.getClickPosition().getX());
            } else if (p instanceof PlayerAuthInputPacket) {
                this.inputsAtServer++;
            }
        }
    }

    // Sends in order what is due. A packet held for its answer delay can hold later ones: the link is ordered.
    void deliverUp(long now) throws Exception {
        while (!this.scheduled.isEmpty() && this.scheduled.peek()[0] <= now) {
            long[] next = this.scheduled.poll();
            this.link(next[0], this.scheduledPackets.remove(next[1]));
        }
        while (!this.up.isEmpty() && this.up.peek().deliver() <= now) {
            this.client.session.get().sendPacket(this.up.poll().packet());
        }
    }

    // ---- geometry ----

    float[] eye() {
        return new float[]{this.feet.x, this.feet.y + EYES, this.feet.z};
    }

    // The closest point of the mob's box at this feet position to the eye, and its distance: {x, y, z, distance}.
    float[] closest(float mx, float my, float mz, float hw, float h) {
        float[] e = this.eye();
        float cx = Math.clamp(e[0], mx - hw, mx + hw), cy = Math.clamp(e[1], my, my + h), cz = Math.clamp(e[2], mz - hw, mz + hw);
        float dx = cx - e[0], dy = cy - e[1], dz = cz - e[2];
        return new float[]{cx, cy, cz, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)};
    }

    // Pitch and yaw from the eye to this point, as ReachUtil reads them.
    float[] look(float[] point) {
        float[] e = this.eye();
        float dx = point[0] - e[0], dy = point[1] - e[1], dz = point[2] - e[2];
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        float pitch = (float) -Math.toDegrees(Math.asin(dy / len));
        float yaw = (float) -Math.toDegrees(Math.atan2(dx, dz));
        return new float[]{pitch, yaw};
    }

    // ---- the run ----

    static final class Result {
        int attacks, passed, ticks;
        float maxDist, maxPassedDist, maxPassedAge = -1;
        long maxClientDelay;
        List<String> reach = new ArrayList<>(), other = new ArrayList<>();
        int untrustedAtAttack;
        int guardTrips, lateTrips, lastGuard, lastLate;
        Map<String, Integer> reasons = new TreeMap<>();
    }

    Result run(Scn s) throws Exception {
        this.rnd = new Random(s.seed);
        this.downNs = s.downMs * MS;
        this.upNs = s.upMs * MS;
        this.jitterNs = s.jitterMs * MS;
        this.holdNs = s.holdAnswersMs * MS;
        this.scn = s;
        this.stand(s.onlyOwnChunk);
        try {
            return this.runStood(s);
        } finally {
            this.unlisten();
        }
    }

    // Round 5: when the server's mob stopped (0 while it moves), its last horizontal direction, the far mob's last place, and the far hits by index.
    long stoppedNs;
    float[] lastDir, farSent;
    int spamRound;
    final Map<Integer, Integer> farAttacks = new HashMap<>();

    // The far mob: a circle round the player whose box is spamFar blocks from the eye, a quarter turn from the near mob's start.
    float[] farAt(Scn s, double t) {
        double rad = s.spamFar + s.halfWidth, a = Math.PI / 2 + 2.2 * t / rad;
        return new float[]{(float) (rad * Math.cos(a)), 0, (float) (rad * Math.sin(a)), 1};
    }

    // Server sends of the mob: {send time ns, x, y, z}
    final List<float[]> sentPositions = new ArrayList<>();
    final List<Long> sentTimes = new ArrayList<>();

    private Result runStood(Scn s) throws Exception {
        Result r = new Result();
        long target = MOB;
        this.beforeRun(s);
        RevB38Client[] model = new RevB38Client[1];
        // players and riders: the plain 3-step lerp to the newest move
        float[] lerp = new float[7];
        long start = System.nanoTime();
        this.runStart = start;
        float[] p0 = s.path.at(0);
        float fx = this.feet.x, fy = this.feet.y, fz = this.feet.z;
        if (s.player) {
            AddPlayerPacket add = new AddPlayerPacket();
            add.setUuid(UUID.randomUUID());
            add.setUsername("Other");
            add.setPlatformChatId("");
            add.setDeviceId("");
            add.setGameType(GameType.SURVIVAL);
            add.setUniqueEntityId(-MOB);
            add.setRuntimeEntityId(MOB);
            add.setPosition(Vector3f.from(fx + p0[0], fy + p0[1] + EYES, fz + p0[2]));
            add.setMotion(Vector3f.ZERO);
            add.setRotation(Vector3f.ZERO);
            add.setHand(ItemData.AIR);
            this.server.send(add);
        } else {
            if (s.ride != null) {
                AddEntityPacket v = this.addEntity(VEHICLE, -VEHICLE, s.ride.equals("riding") ? "minecraft:pig" : "minecraft:zombie");
                v.setPosition(Vector3f.from(fx + p0[0], fy + p0[1], fz + p0[2]));
                this.server.send(v);
            }
            AddEntityPacket add = this.addEntity(MOB, -MOB, s.mob);
            add.setPosition(Vector3f.from(fx + p0[0], fy + p0[1], fz + p0[2]));
            // The server sends the mob's size, as BDS and Geyser do. Without it Boar takes 0.6 by 1.8 for any mob it has no size for.
            add.getMetadata().put(org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes.WIDTH, s.halfWidth * 2);
            add.getMetadata().put(org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes.HEIGHT, s.height);
            this.server.send(add);
            if (s.ride != null) {
                SetEntityLinkPacket link = new SetEntityLinkPacket();
                link.setEntityLink(s.ride.equals("riding") ? new EntityLinkData(-VEHICLE, -MOB, EntityLinkData.Type.RIDER, true, false)
                        : new EntityLinkData(-MOB, -VEHICLE, EntityLinkData.Type.RIDER, true, false));
                this.server.send(link);
            }
            if (s.spamN > 0) {
                float[] q = this.farAt(s, 0);
                AddEntityPacket far = this.addEntity(FARMOB, -FARMOB, "minecraft:cow");
                far.setPosition(Vector3f.from(fx + q[0], fy, fz + q[2]));
                far.getMetadata().put(org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes.WIDTH, s.halfWidth * 2);
                far.getMetadata().put(org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes.HEIGHT, s.height);
                this.server.send(far);
            }
        }
        this.server.send(new Flush());
        this.sentTimes.add(System.nanoTime());
        this.sentPositions.add(new float[]{fx + p0[0], fy + p0[1], fz + p0[2]});

        Handler handler = d -> {
            BedrockPacket p = d.packet();
            if (s.player || s.ride != null && s.ride.equals("riding")) {
                Vector3f pos = null;
                if (p instanceof AddPlayerPacket a) {
                    pos = a.getPosition().sub(0, EYES, 0);
                    lerp[0] = lerp[3] = pos.getX();
                    lerp[1] = lerp[4] = pos.getY();
                    lerp[2] = lerp[5] = pos.getZ();
                    lerp[6] = 0;
                    model[0] = new RevB38Client(d.handle(), pos.getX(), pos.getY(), pos.getZ(), true);
                    return;
                } else if (p instanceof MovePlayerPacket m && m.getRuntimeEntityId() == MOB) {
                    pos = m.getPosition().sub(0, EYES, 0);
                } else if (p instanceof AddEntityPacket a && a.getRuntimeEntityId() == (s.player ? MOB : VEHICLE)) {
                    pos = a.getPosition();
                    lerp[0] = lerp[3] = pos.getX();
                    lerp[1] = lerp[4] = pos.getY();
                    lerp[2] = lerp[5] = pos.getZ();
                    model[0] = new RevB38Client(d.handle(), pos.getX(), pos.getY(), pos.getZ(), true);
                    return;
                } else if (p instanceof MoveEntityAbsolutePacket m && m.getRuntimeEntityId() == VEHICLE) {
                    pos = m.getPosition();
                }
                if (pos != null && model[0] != null) {
                    lerp[3] = pos.getX();
                    lerp[4] = pos.getY();
                    lerp[5] = pos.getZ();
                    lerp[6] = 3;
                }
                return;
            }
            if (p instanceof AddEntityPacket a && a.getRuntimeEntityId() == MOB) {
                model[0] = new RevB38Client(d.handle(), a.getPosition().getX(), a.getPosition().getY(), a.getPosition().getZ(), s.stepFirst);
                model[0].addActor(d.arrival(), a.getPosition().getX(), a.getPosition().getY(), a.getPosition().getZ());
            } else if (model[0] != null && p instanceof MoveEntityAbsolutePacket m && m.getRuntimeEntityId() == MOB) {
                model[0].addMove(d.arrival(), m.getPosition().getX(), m.getPosition().getY(), m.getPosition().getZ(), m.isOnGround());
            } else if (model[0] != null && p instanceof MoveEntityDeltaPacket m && m.getRuntimeEntityId() == MOB) {
                model[0].addMove(d.arrival(), m.getX(), m.getY(), m.getZ(), m.getFlags().contains(MoveEntityDeltaPacket.Flag.ON_GROUND));
            } else if (model[0] != null && p instanceof SetEntityMotionPacket m && m.getRuntimeEntityId() == MOB) {
                model[0].addMotion(d.arrival());
            }
        };

        long tickNs = 50 * MS;
        long nextTick = System.nanoTime() + tickNs;
        long nextSend = start + s.gapsMs[0] * MS;
        int gapIndex = 1;
        long end = start + (long) ((s.warmup + s.seconds) * 1e9);
        int attackIndex = 0;
        int inputCount = 0;
        float[] prevLook = {0, 0};
        Map<Integer, float[]> attackInfo = new HashMap<>();
        StringBuilder trace = new StringBuilder();
        int motionIndex = 0;
        float[] lastSent = this.sentPositions.getFirst();
        // The last teleport: when we sent it, and where the mob jumped from and to.
        long teleportNs = Long.MIN_VALUE;
        float[] jumpFrom = null, jumpTo = null;
        List<String> attackLines = new ArrayList<>();
        boolean remobbed = false, wasFrozen = false;
        while (true) {
            long now = System.nanoTime();
            if (now >= end) {
                break;
            }
            if (s.remobAfterFreeze && !remobbed && now - start >= s.freezeAtMs * MS) {
                remobbed = true;
                RemoveEntityPacket remove = new RemoveEntityPacket();
                remove.setUniqueEntityId(-MOB);
                this.server.send(remove);
                float[] p = s.path.at((now - start) / 1e9);
                AddEntityPacket add = this.addEntity(MOB, -MOB, s.mob);
                add.setPosition(Vector3f.from(fx + p[0], fy + p[1], fz + p[2]));
                add.getMetadata().put(org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes.WIDTH, s.halfWidth * 2);
                add.getMetadata().put(org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes.HEIGHT, s.height);
                this.server.send(add);
                this.server.send(new Flush());
                lastSent = new float[]{fx + p[0], fy + p[1], fz + p[2]};
                this.sentTimes.add(System.nanoTime());
                this.sentPositions.add(lastSent);
            }
            // the server
            while (now >= nextSend) {
                double t = (nextSend - start) / 1e9;
                float[] p = s.path.at(t);
                float x = fx + p[0], y = fy + p[1], z = fz + p[2];
                if (s.spamN > 0) {
                    float[] q = this.farAt(s, t);
                    MoveEntityAbsolutePacket fm = new MoveEntityAbsolutePacket();
                    fm.setRuntimeEntityId(FARMOB);
                    fm.setPosition(Vector3f.from(fx + q[0], fy, fz + q[2]));
                    fm.setRotation(Vector3f.ZERO);
                    fm.setOnGround(true);
                    this.server.send(fm);
                    this.farSent = new float[]{fx + q[0], fy, fz + q[2]};
                }
                if (x == lastSent[0] && y == lastSent[1] && z == lastSent[2]) {
                    if (this.stoppedNs == 0) {
                        this.stoppedNs = nextSend;
                    }
                    if (s.skipSame) {
                        this.server.send(new Flush());
                        nextSend += s.gapsMs[gapIndex % s.gapsMs.length] * MS;
                        gapIndex++;
                        continue;
                    }
                } else {
                    float mdx = x - lastSent[0], mdz = z - lastSent[2], ml = (float) Math.sqrt(mdx * mdx + mdz * mdz);
                    if (ml > 1e-4F) {
                        this.lastDir = new float[]{mdx / ml, mdz / ml};
                    }
                    this.stoppedNs = 0;
                }
                boolean teleport = Math.abs(x - lastSent[0]) + Math.abs(z - lastSent[2]) > s.jumpDetect;
                if (teleport) {
                    if (jumpFrom == null || System.nanoTime() - teleportNs > 150 * MS) {
                        jumpFrom = lastSent;
                    }
                    teleportNs = System.nanoTime();
                    jumpTo = new float[]{x, y, z};
                }
                if (motionIndex < s.motionAt.length && t >= s.motionAt[motionIndex]) {
                    motionIndex++;
                    SetEntityMotionPacket motion = new SetEntityMotionPacket();
                    motion.setRuntimeEntityId(MOB);
                    motion.setMotion(Vector3f.from(0.5F, 0.4F, 0));
                    this.server.send(motion);
                }
                boolean jumpFlag = teleport && !s.noTeleportFlag;
                if (s.player) {
                    MovePlayerPacket m = new MovePlayerPacket();
                    m.setRuntimeEntityId(MOB);
                    m.setPosition(Vector3f.from(x, y + EYES, z));
                    m.setRotation(Vector3f.ZERO);
                    m.setMode(jumpFlag ? MovePlayerPacket.Mode.TELEPORT : MovePlayerPacket.Mode.NORMAL);
                    if (jumpFlag) {
                        m.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
                    }
                    m.setOnGround(p[3] == 1);
                    this.server.send(m);
                } else if (s.delta) {
                    MoveEntityDeltaPacket m = new MoveEntityDeltaPacket();
                    m.setRuntimeEntityId(MOB);
                    m.getFlags().add(MoveEntityDeltaPacket.Flag.HAS_X);
                    m.getFlags().add(MoveEntityDeltaPacket.Flag.HAS_Y);
                    m.getFlags().add(MoveEntityDeltaPacket.Flag.HAS_Z);
                    if (p[3] == 1) {
                        m.getFlags().add(MoveEntityDeltaPacket.Flag.ON_GROUND);
                    }
                    if (jumpFlag) {
                        m.getFlags().add(MoveEntityDeltaPacket.Flag.TELEPORTING);
                    }
                    m.setX(x);
                    m.setY(y);
                    m.setZ(z);
                    this.server.send(m);
                } else {
                    MoveEntityAbsolutePacket m = new MoveEntityAbsolutePacket();
                    m.setRuntimeEntityId(s.ride != null && s.ride.equals("riding") ? VEHICLE : MOB);
                    m.setPosition(Vector3f.from(x, y, z));
                    m.setRotation(Vector3f.ZERO);
                    m.setOnGround(p[3] == 1);
                    m.setTeleported(jumpFlag);
                    this.server.send(m);
                }
                this.server.send(new Flush());
                lastSent = new float[]{x, y, z};
                this.sentTimes.add(System.nanoTime());
                this.sentPositions.add(lastSent);
                nextSend += s.gapsMs[gapIndex % s.gapsMs.length] * MS;
                gapIndex++;
            }
            this.pump(handler);
            if (this.frozen(now)) {
                wasFrozen = true;
                Thread.sleep(1);
                continue;
            }
            if (wasFrozen) {
                wasFrozen = false;
                if (!s.freezeCatchUp) {
                    // the client skips the ticks it missed: their numbers too
                    while (nextTick + tickNs <= now) {
                        nextTick += tickNs;
                        this.inputTick++;
                        inputCount++;
                    }
                }
            }
            if (now >= nextTick) {
                nextTick += tickNs;
                r.ticks++;
                if (s.probe) {
                    this.probeGuard(r);
                }
                if (s.releaseAtMs > 0 && now - start >= (s.releaseAtMs - s.holdAnswersMs) * MS && !this.inHold(now - start)) {
                    for (int k = 0; (s.dripPerTick == 0 || k < s.dripPerTick) && !this.dripQueue.isEmpty(); k++) {
                        this.sendUp(now, this.dripQueue.poll());
                    }
                }
                // the client's tick
                float sx = Float.NaN, sy = 0, sz = 0, rx = 0, ry = 0, rz = 0;
                if (model[0] != null) {
                    if (s.player || s.ride != null && s.ride.equals("riding")) {
                        lerp[0] = lerp[0];
                        rx = lerp[0];
                        ry = lerp[1];
                        rz = lerp[2];
                        if (lerp[6] > 0) {
                            float w = 1.0F / lerp[6];
                            for (int i = 0; i < 3; i++) {
                                lerp[i] = lerp[6] == 1 ? lerp[i + 3] : lerp[i] + (lerp[i + 3] - lerp[i]) * w;
                            }
                            lerp[6]--;
                        }
                        sx = lerp[0];
                        sy = lerp[1] + (s.ride != null ? 0.9F : 0);
                        sz = lerp[2];
                        ry += s.ride != null ? 0.9F : 0;
                    } else {
                        model[0].tick(now);
                        r.maxClientDelay = Math.max(r.maxClientDelay, model[0].lastDelayMs);
                        sx = model[0].x;
                        sy = model[0].y;
                        sz = model[0].z;
                        rx = model[0].rx;
                        ry = model[0].ry;
                        rz = model[0].rz;
                    }
                }
                if (s.trace && model[0] != null) {
                    final float fsx = sx, fsz = sz, frx = rx, frz = rz;
                    final long tms = (now - start) / MS;
                    final int nextIndex = attackIndex;
                    trace.append(onLoop(this.session, () -> {
                        EntityCache e = this.player.compensatedWorld.getEntity(MOB);
                        StringBuilder b = new StringBuilder(String.format(Locale.ROOT, "t=%d tick=%d client shown=(%.3f,%.3f) render=(%.3f,%.3f) delay=%d items=%d",
                                tms, this.player.tick, fsx - fx, fsz - fz, frx - fx, frz - fz, model[0].lastDelayMs, model[0].items.size()));
                        if (e != null) {
                            b.append(String.format(Locale.ROOT, " boar cur=(%.3f,%.3f) prev=(%.3f,%.3f)", e.getCurrent().getPos().x - fx, e.getCurrent().getPos().z - fz,
                                    e.getCurrent().getPrevPos().x - fx, e.getCurrent().getPrevPos().z - fz));
                            List<Box> boxes;
                            try {
                                Object set = trustedShownSet(e);
                                @SuppressWarnings("unchecked") List<Box> got = set == null ? null
                                        : (List<Box>) e.getClass().getMethod("shownBoxes", set.getClass()).invoke(e, set);
                                boxes = got;
                            } catch (ReflectiveOperationException ex) {
                                boxes = null;
                            }
                            if (boxes == null) {
                                b.append(" shown=null");
                            } else {
                                float x0 = Float.MAX_VALUE, x1 = -Float.MAX_VALUE, z0 = Float.MAX_VALUE, z1 = -Float.MAX_VALUE;
                                for (Box bx : boxes) {
                                    x0 = Math.min(x0, bx.minX); x1 = Math.max(x1, bx.maxX); z0 = Math.min(z0, bx.minZ); z1 = Math.max(z1, bx.maxZ);
                                }
                                b.append(String.format(Locale.ROOT, " shown=%d x=[%.3f,%.3f] z=[%.3f,%.3f]", boxes.size(), x0 + s.halfWidth - fx, x1 - s.halfWidth - fx,
                                        z0 + s.halfWidth - fz, z1 - s.halfWidth - fz));
                            }
                        }
                        return b.append(" nextAttack=").append(nextIndex).append(System.lineSeparator()).toString();
                    }));
                }
                float[] aimLook = prevLook;
                // A client that skips inputs attacks only on the ticks it sends one, so Reach's limit of two pending attacks does not hold any back.
                boolean attacking = (now - start) / 1e9 >= s.warmup && !Float.isNaN(sx) && inputCount % s.inputEvery == 0;
                if (attacking) {
                    float ax = sx, ay = sy, az = sz;
                    float hw = s.halfWidth, h = s.height;
                    float age = -1;
                    boolean qualifies;
                    if (s.aim == Aim.PREV) {
                        ax = rx;
                        ay = ry;
                        az = rz;
                    } else if (s.aim == Aim.RENDER) {
                        float f = this.rnd.nextFloat();
                        ax = rx + (sx - rx) * f;
                        ay = ry + (sy - ry) * f;
                        az = rz + (sz - rz) * f;
                    } else if (s.aim == Aim.GLIDE) {
                        // Along the jump, glideBack blocks back from the honest view toward where the mob was, but not past the jump's start.
                        if (jumpFrom != null && now - teleportNs < 2000 * MS) {
                            float jx = jumpFrom[0] - jumpTo[0], jz = jumpFrom[2] - jumpTo[2];
                            float len = (float) Math.sqrt(jx * jx + jz * jz);
                            float along = (rx - jumpTo[0]) * jx / len + (rz - jumpTo[2]) * jz / len;
                            float at = Math.min(len, Math.max(0, along) + s.glideBack);
                            ax = jumpTo[0] + jx / len * at;
                            ay = jumpTo[1];
                            az = jumpTo[2] + jz / len * at;
                            age = (now - teleportNs) / (float) MS;
                        } else {
                            ax = Float.NaN;
                            ay = az = 0;
                        }
                    } else if (s.aim == Aim.BACK) {
                        long want = now - (long) (s.aimParam * MS);
                        int idx = -1;
                        for (int i = 0; i < this.sentTimes.size(); i++) {
                            if (this.sentTimes.get(i) <= want) {
                                idx = i;
                            }
                        }
                        if (idx < 0) {
                            idx = 0;
                        }
                        float[] bp = this.sentPositions.get(idx);
                        ax = bp[0];
                        ay = bp[1];
                        az = bp[2];
                        age = (now - this.sentTimes.get(idx)) / (float) MS;
                    }
                    float[] c = Float.isNaN(ax) ? new float[]{0, 0, 0, Float.MAX_VALUE} : this.closest(ax, ay, az, hw, h);
                    if (s.aim == Aim.AHEAD) {
                        // The part of the box moved aheadDist along the last motion (along x) that the true box does not hold: its middle along x.
                        if (this.stoppedNs != 0 && this.lastDir != null && Math.abs(this.lastDir[0]) > 0.99F) {
                            float[] k = this.closest(lastSent[0], lastSent[1], lastSent[2], hw, h);
                            k[0] = lastSent[0] + Math.signum(this.lastDir[0]) * (hw + s.aheadDist / 2);
                            float[] e = this.eye();
                            k[3] = (float) Math.sqrt((k[0] - e[0]) * (k[0] - e[0]) + (k[1] - e[1]) * (k[1] - e[1]) + (k[2] - e[2]) * (k[2] - e[2]));
                            c = k;
                            age = (now - this.stoppedNs) / (float) MS;
                        } else {
                            c = new float[]{0, 0, 0, Float.MAX_VALUE};
                        }
                    }
                    // The honest client hits the box its last tick gave the mob (HitDetectionAnon::getHitResults 10a7c4fc8 reads actor+0x210), and sends the
                    // attack before this tick moves remote actors (MinecraftGame::startFrame 1021dc2b8 runs before _clientUpdate 1021dc2fc). So rx is its view.
                    float shownDist = this.closest(rx, ry, rz, hw, h)[3];
                    if (s.aim == Aim.FAR) {
                        qualifies = c[3] > EDGE + s.aimParam - s.farBand && c[3] <= EDGE + s.aimParam;
                    } else if (s.aim == Aim.BACK) {
                        // a hit on a place the honest client does not show: at least 0.6 blocks from the shown box's centre
                        float ddx = ax - rx, ddz = az - rz;
                        qualifies = c[3] <= EDGE && Math.sqrt(ddx * ddx + ddz * ddz) >= 0.6F && shownDist >= s.minShownDist;
                    } else if (s.aim == Aim.GLIDE) {
                        float ddx = ax - rx, ddz = az - rz;
                        qualifies = !Float.isNaN(ax) && c[3] <= EDGE && Math.sqrt(ddx * ddx + ddz * ddz) >= 0.6F;
                    } else {
                        qualifies = c[3] <= EDGE || s.alwaysAttack;
                    }
                    if (qualifies && s.spamN > 0) {
                        float[] fc = this.closest(this.farSent[0], this.farSent[1], this.farSent[2], hw, h);
                        aimLook = this.look(s.spamLookFar ? fc : c);
                        int j = this.spamRound++ % s.spamN;
                        for (int k = 0; k < s.spamN; k++) {
                            attackInfo.put(attackIndex, new float[]{k == j ? fc[3] : c[3], k == j ? 1 : 0, k, (now - start) / (float) MS, 1});
                            if (k == j) {
                                this.farAttacks.put(attackIndex, k);
                            }
                            this.sendUp(now, attack(k == j ? FARMOB : target, attackIndex++));
                        }
                        qualifies = false;
                    }
                    if (qualifies) {
                        aimLook = this.look(c);
                        for (int k = 0; k < s.attacksPerTick; k++) {
                            this.onAttackSent(s, new float[]{attackIndex, (now - start) / (float) MS, rx, ry, rz, lastSent[0], lastSent[2],
                                    this.stoppedNs == 0 ? -1 : (now - this.stoppedNs) / (float) MS, sx, sy, sz, c[0], c[1], c[2], c[3], prevLook[0], prevLook[1]});
                            attackInfo.put(attackIndex, new float[]{c[3], age, shownDist, (now - start) / (float) MS, this.trust()});
                            if (s.trace) {
                                // The send age of the place nearest the honest view, so age - viewAge is how far behind the view the aim is.
                                float viewAge = -1, bestD = Float.MAX_VALUE;
                                for (int i = this.sentTimes.size() - 1; i >= 0 && now - this.sentTimes.get(i) < 2000 * MS; i--) {
                                    float[] q = this.sentPositions.get(i);
                                    float dq = (q[0] - rx) * (q[0] - rx) + (q[2] - rz) * (q[2] - rz);
                                    if (dq < bestD) {
                                        bestD = dq;
                                        viewAge = (now - this.sentTimes.get(i)) / (float) MS;
                                    }
                                }
                                float gap = (float) Math.sqrt((ax - rx) * (ax - rx) + (az - rz) * (az - rz));
                                attackLines.add(String.format(Locale.ROOT, "attack %d t=%.0f tick=%d age=%.0f viewAge=%.0f behind=%.0f aim=(%.3f,%.3f) view=(%.3f,%.3f) gap=%.3f closest=%.3f trust=%.0f",
                                        attackIndex, (now - start) / (float) MS, inputCount, age, viewAge, age - viewAge, ax - fx, az - fz, rx - fx, rz - fz, gap, c[3], attackInfo.get(attackIndex)[4]));
                            }
                            this.sendUp(now, attack(target, attackIndex++));
                        }
                    }
                }
                long extra = s.inputExtraMs[inputCount % s.inputExtraMs.length] * MS;
                boolean sendInput = inputCount % s.inputEvery == 0;
                inputCount++;
                if (sendInput) {
                    this.sendUp(now + extra, this.input(aimLook[0], aimLook[1]));
                } else {
                    this.inputTick++;
                }
                if (s.timerBurstEvery > 0 && inputCount % s.timerBurstEvery == 0) {
                    for (int k = 0; k < 3; k++) {
                        this.sendUp(now + extra, this.input(aimLook[0], aimLook[1]));
                    }
                }
                prevLook = aimLook;
                this.deliverUp(System.nanoTime());
            }
            Thread.sleep(1);
        }
        // drain: the last attacks are checked at the next inputs
        long drainEnd = System.nanoTime() + this.upNs + this.holdNs + this.jitterNs + 2000 * MS;
        while (System.nanoTime() < drainEnd) {
            long now = System.nanoTime();
            this.pump(handler);
            if (now >= nextTick) {
                nextTick += tickNs;
                this.sendUp(now, this.input(prevLook[0], prevLook[1]));
            }
            Thread.sleep(1);
        }
        r.attacks = attackIndex;
        StringBuilder heldList = new StringBuilder();
        int[] heldByTrust = new int[3];
        int untrusted = 0;
        for (int i = 0; i < attackIndex; i++) {
            if (attackInfo.get(i)[4] == 1) {
                untrusted++;
            }
        }
        for (int i = 0; i < attackIndex; i++) {
            float[] hi = attackInfo.get(i);
            if (!this.passed.contains(i)) {
                heldByTrust[(int) hi[4]]++;
                if (heldList.length() < 300) {
                    heldList.append(String.format(Locale.ROOT, "%.0f%s ", hi[3], hi[4] == 1 ? "u" : hi[4] == 2 ? "b" : "t"));
                }
            }
        }
        for (int i = 0; i < attackIndex; i++) {
            float[] info = attackInfo.get(i);
            r.maxDist = Math.max(r.maxDist, info[0]);
            if (this.passed.contains(i)) {
                r.passed++;
                r.maxPassedDist = Math.max(r.maxPassedDist, info[0]);
                r.maxPassedAge = Math.max(r.maxPassedAge, info[1]);
            }
        }
        for (String v : this.violations) {
            (v.startsWith("Reach") ? r.reach : r.other).add(v);
        }
        Map<String, Integer> srcs = new TreeMap<>();
        for (String v : r.reach) {
            java.util.regex.Matcher mm = java.util.regex.Pattern.compile("src=([A-Z]+)").matcher(v);
            srcs.merge(mm.find() ? mm.group(1) : "none", 1, Integer::sum);
        }
        String line = String.format(Locale.ROOT, "%s attacks=%d passed=%d held=%d reachFlags=%d maxDist=%.3f maxPassedDist=%.3f maxPassedAgeMs=%.0f clientDelayMax=%d ticks=%d inputsAtServer=%d reach=%s other=%s heldTrusted=%d heldUntrusted=%d untrustedAtAttack=%d heldAt=[%s]",
                s.name, r.attacks, r.passed, r.attacks - r.passed, r.reach.size(), r.maxDist, r.maxPassedDist, r.maxPassedAge, r.maxClientDelay, r.ticks,
                this.inputsAtServer, r.reach.stream().limit(8).toList(), r.other.stream().limit(3).toList(), heldByTrust[0], heldByTrust[1], untrusted, heldList.toString().trim()) + " srcs=" + srcs.toString().replace(" ", "")
 + (s.listFlags ? " flagAt=" + r.reach.stream().map(v -> (v.contains("src=") ? v.replaceAll(".*src=([A-Z]).*@(-?\\d+)$", "$2$1") : v.replaceAll(".*@", ""))).toList().toString().replace(" ", "") : "")
                + (s.probe ? " trips=" + r.guardTrips + " lateTrips=" + r.lateTrips + " reasons=" + r.reasons.toString().replace(" ", "") : "");
        if (s.spamN > 0) {
            // Far hits by place in the input: reported (a Reach flag with its index) / sent; passed on to the server.
            int[] sent = new int[s.spamN], reported = new int[s.spamN], fwd = new int[s.spamN];
            Set<Integer> flagged = new HashSet<>();
            for (String v : r.reach) {
                java.util.regex.Matcher mm = java.util.regex.Pattern.compile("idx=(\\d+)").matcher(v);
                if (mm.find()) {
                    flagged.add(Integer.parseInt(mm.group(1)));
                }
            }
            for (Map.Entry<Integer, Integer> f : this.farAttacks.entrySet()) {
                sent[f.getValue()]++;
                if (flagged.contains(f.getKey())) {
                    reported[f.getValue()]++;
                }
                if (this.passed.contains(f.getKey())) {
                    fwd[f.getValue()]++;
                }
            }
            StringBuilder b = new StringBuilder(" far=[");
            for (int k = 0; k < s.spamN; k++) {
                b.append(k).append(':').append(reported[k]).append('/').append(sent[k]).append('p').append(fwd[k]).append(k == s.spamN - 1 ? "]" : ",");
            }
            long nearFlags = r.reach.stream().filter(v -> {
                java.util.regex.Matcher mm = java.util.regex.Pattern.compile("idx=(\\d+)").matcher(v);
                return mm.find() && !this.farAttacks.containsKey(Integer.parseInt(mm.group(1)));
            }).count();
            line += b + " nearFlags=" + nearFlags;
        }
        if (s.aim == Aim.AHEAD) {
            // Each attack: ms since the stop, p (passed on) or h (held), F when a Reach flag names it.
            Set<Integer> flagged = new HashSet<>();
            for (String v : r.reach) {
                java.util.regex.Matcher mm = java.util.regex.Pattern.compile("idx=(\\d+)").matcher(v);
                if (mm.find()) {
                    flagged.add(Integer.parseInt(mm.group(1)));
                }
            }
            int unflagged = 0, early = 0, earlyPassed = 0, earlyUnflagged = 0;
            for (int i = 0; i < attackIndex; i++) {
                boolean f = flagged.contains(i);
                if (!f) {
                    unflagged++;
                }
                if (attackInfo.get(i)[1] < 1000) {
                    early++;
                    earlyPassed += this.passed.contains(i) ? 1 : 0;
                    earlyUnflagged += f ? 0 : 1;
                }
            }
            line += " unflagged=" + unflagged + " first1s=" + early + " first1sPassed=" + earlyPassed + " first1sUnflagged=" + earlyUnflagged;
        }
        line += this.afterRun(s);
        this.record(line);
        if (s.trace) {
            StringBuilder held = new StringBuilder("held:");
            for (int i = 0; i < attackIndex; i++) {
                if (!this.passed.contains(i)) {
                    held.append(' ').append(i);
                }
            }
            StringBuilder attacks = new StringBuilder();
            for (String a : attackLines) {
                int i = Integer.parseInt(a.split(" ")[1]);
                attacks.append(a).append(this.passed.contains(i) ? " PASSED" : " held").append(System.lineSeparator());
            }
            Files.writeString(OUT.getParent().resolve("trace-" + this.tag().replace(' ', '-') + "-" + s.name + ".txt"), held + System.lineSeparator() + attacks + trace);
        }
        return r;
    }
}
