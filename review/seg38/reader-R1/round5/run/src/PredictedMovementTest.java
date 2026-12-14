

import ac.boar.anticheat.entity.component.PredictedMovementComponent;
import ac.boar.anticheat.prediction.vehicle.FollowerEnvelope;
import ac.boar.anticheat.prediction.vehicle.PositionSet;
import ac.boar.anticheat.util.math.MoveHull;
import ac.boar.anticheat.util.math.Vec3;


import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.function.LongFunction;
import java.util.function.Predicate;






// A server moves a mob, a client shows it as the decomp does, and Boar keeps the mob's PredictedMovementComponent from its own send times and the client's answers.
// Every place the client shows the mob must be inside Boar's shown set, and a place the client cannot show must be outside it.
class PredictedMovementTest extends A {
    private static final long MS = 1_000_000L;
    private static final long TICK = 50 * MS;

    // A walk of 0.1 blocks a tick along x.
    private static final LongFunction<float[]> WALK = t -> new float[]{0.1F * t / TICK, 64, 0};
    // A player's walk (4.3 blocks a second) and sprint (5.6 blocks a second) along x.
    private static final float WALK_SPEED = 0.215F, SPRINT_SPEED = 0.28F;
    private static final LongFunction<float[]> FULL_WALK = t -> new float[]{WALK_SPEED * t / TICK, 64, 0};
    private static final LongFunction<float[]> SPRINT = t -> new float[]{SPRINT_SPEED * t / TICK, 64, 0};
    // A run of 0.3 blocks a tick that turns every second, with a jump every 1.5 seconds.
    private static final LongFunction<float[]> RUN = t -> {
        final double s = (double) t / TICK;
        final double phase = s % 30 / 30;
        final float y = (float) (64 + Math.max(0, 1.25 * Math.sin(Math.PI * phase * 3)) * (phase < 1.0 / 3 ? 1 : 0));
        return new float[]{(float) (0.3 * s), y, (float) (2 * Math.sin(s / 20))};
    };
    // Knocked back at 1 block a tick, slowing by 0.6 a tick, every 2 seconds.
    private static final LongFunction<float[]> KNOCKBACK = t -> {
        final double s = (double) t / TICK;
        final double since = s % 40;
        return new float[]{(float) (Math.floor(s / 40) * 2.5 + (1 - Math.pow(0.6, since)) / 0.4), 64, 0};
    };

    // How the network and the client behave. Times in milliseconds.
    // answerEvery: the client sends its answers only with every nth one. inputsAlone: inputs and answers leave on their own, so held inputs do not hold back
    // the answers behind them, nor held answers the inputs.
    // holdFromMs and holdForMs: the client holds every answer from then for that long, once. inputEvery: the client sends only every nth input, so
    // Boar counts fewer ticks than the client runs.
    private record Net(long downMs, long downJitterMs, long upMs, long upJitterMs, double frameMs, long[] sendGapsMs, int movesPerSend, long ackHoldMs,
                       long inputHoldMs, int answerEvery, boolean inputsAlone, long holdFromMs, long holdForMs, int inputEvery) {
        static Net of(final long rttMs, final long jitterMs) {
            return new Net(rttMs / 2, jitterMs, rttMs / 2, jitterMs, 1000.0 / 60, new long[]{50}, 1, 0, 0, 1, false, 0, 0, 1);
        }

        Net inputEvery(final int n) {
            return new Net(this.downMs, this.downJitterMs, this.upMs, this.upJitterMs, this.frameMs, this.sendGapsMs, this.movesPerSend, this.ackHoldMs,
                    this.inputHoldMs, this.answerEvery, this.inputsAlone, this.holdFromMs, this.holdForMs, n);
        }

        Net answerEvery(final int n) {
            return new Net(this.downMs, this.downJitterMs, this.upMs, this.upJitterMs, this.frameMs, this.sendGapsMs, this.movesPerSend, this.ackHoldMs,
                    this.inputHoldMs, n, this.inputsAlone, this.holdFromMs, this.holdForMs, this.inputEvery);
        }

        Net holdInputsAlone(final long ms) {
            return new Net(this.downMs, this.downJitterMs, this.upMs, this.upJitterMs, this.frameMs, this.sendGapsMs, this.movesPerSend, this.ackHoldMs,
                    ms, this.answerEvery, true, this.holdFromMs, this.holdForMs, this.inputEvery);
        }

        Net sentApart() {
            return this.holdInputsAlone(this.inputHoldMs);
        }

        Net holdAnswersOnce(final long fromMs, final long forMs) {
            return new Net(this.downMs, this.downJitterMs, this.upMs, this.upJitterMs, this.frameMs, this.sendGapsMs, this.movesPerSend, this.ackHoldMs,
                    this.inputHoldMs, this.answerEvery, this.inputsAlone, fromMs, forMs, this.inputEvery);
        }

        Net gaps(final long... sendGapsMs) {
            return new Net(this.downMs, this.downJitterMs, this.upMs, this.upJitterMs, this.frameMs, sendGapsMs, this.movesPerSend, this.ackHoldMs, this.inputHoldMs,
                    this.answerEvery, this.inputsAlone, this.holdFromMs, this.holdForMs, this.inputEvery);
        }

        Net bursts(final int movesPerSend) {
            return new Net(this.downMs, this.downJitterMs, this.upMs, this.upJitterMs, this.frameMs, this.sendGapsMs, movesPerSend, this.ackHoldMs, this.inputHoldMs,
                    this.answerEvery, this.inputsAlone, this.holdFromMs, this.holdForMs, this.inputEvery);
        }

        Net holdAnswers(final long ms) {
            return new Net(this.downMs, this.downJitterMs, this.upMs, this.upJitterMs, this.frameMs, this.sendGapsMs, this.movesPerSend, ms, this.inputHoldMs,
                    this.answerEvery, this.inputsAlone, this.holdFromMs, this.holdForMs, this.inputEvery);
        }

        Net frames(final double ms) {
            return new Net(this.downMs, this.downJitterMs, this.upMs, this.upJitterMs, ms, this.sendGapsMs, this.movesPerSend, this.ackHoldMs, this.inputHoldMs,
                    this.answerEvery, this.inputsAlone, this.holdFromMs, this.holdForMs, this.inputEvery);
        }

        Net upJitter(final long ms) {
            return new Net(this.downMs, this.downJitterMs, this.upMs, ms, this.frameMs, this.sendGapsMs, this.movesPerSend, this.ackHoldMs, this.inputHoldMs,
                    this.answerEvery, this.inputsAlone, this.holdFromMs, this.holdForMs, this.inputEvery);
        }

        Net holdInputs(final long ms) {
            return new Net(this.downMs, this.downJitterMs, this.upMs, this.upJitterMs, this.frameMs, this.sendGapsMs, this.movesPerSend, this.ackHoldMs, ms,
                    this.answerEvery, this.inputsAlone, this.holdFromMs, this.holdForMs, this.inputEvery);
        }
    }

    // What one run saw at each input: the client's position after its tick and before it, and Boar's component after its tick for that input.
    // late: where the client showed the mob 2 ticks before, which a backtrack shows now. boarTick: the input by Boar's count. newest: the newest move Boar
    // had, and newestTick the input its answer came after.
    private record Sample(long tick, float[] client, float[] clientBefore, float[] late, PositionSet shown, PositionSet render, String untrusted,
                          List<float[]> cover, Predicate<float[]> missOutside, long boarTick, float[] newest, long newestTick, boolean mut) {}

    // What Boar saw, in order: a move ({when it was sent, the input its answer came after} and its place), or an input (its tick).
    private record Seen(long[] move, float[] place, long tick) {}

    private record Batch(long sentNs, List<float[]> moves) {}

    private record Upstream(long arrivedNs, int batch, long tick) {}

    // Runs the server, the network, the client and Boar for this many seconds, and returns one sample for each input that reached Boar.
    private static List<Sample> run(final LongFunction<float[]> path, final Net net, final long seed, final int seconds) {
        return run(path, net, seed, seconds, new ArrayList<>());
    }

    // The same, and what Boar saw goes in seen. A path that gives null has no move then: the server sends none.
    private static List<Sample> run(final LongFunction<float[]> path, final Net net, final long seed, final int seconds, final List<Seen> seen) {
        final Random random = new Random(seed);
        final long end = seconds * 1000L * MS;
        // The server's sends, each with the mob's moves and then a latency packet, and a latency packet of Boar's own every tick between them.
        final List<Batch> batches = new ArrayList<>();
        long sent = 10 * MS;
        long marker = 35 * MS;
        int gap = 0;
        while (sent < end) {
            final List<float[]> moves = new ArrayList<>();
            for (int i = net.movesPerSend - 1; i >= 0; i--) {
                final float[] move = path.apply(sent - i * TICK);
                if (move != null) {
                    moves.add(move);
                }
            }
            batches.add(new Batch(sent, moves));
            final long nextSent = sent + net.sendGapsMs[gap++ % net.sendGapsMs.length] * MS * net.movesPerSend;
            for (; marker < Math.min(nextSent, end); marker += TICK) {
                if (marker > sent) {
                    batches.add(new Batch(marker, List.of()));
                }
            }
            sent = nextSent;
        }
        // Each batch reaches the client in order.
        final long[] received = new long[batches.size()];
        long last = 0;
        for (int i = 0; i < batches.size(); i++) {
            last = Math.max(last, batches.get(i).sentNs + (net.downMs + (net.downJitterMs == 0 ? 0 : random.nextLong(net.downJitterMs + 1))) * MS);
            received[i] = last;
        }

        // The client: frames, the ticks due in each frame, then the packets that arrived before the frame. It sends an input per tick, then an answer per batch.
        final long createdNs = received[0];
        final ClientPredictedMovement client = new ClientPredictedMovement(batches.getFirst().moves.getFirst());
        final List<Upstream> upstream = new ArrayList<>();
        final List<float[]> clientAfterTick = new ArrayList<>();
        final double phase = random.nextDouble() * net.frameMs;
        long nextTickNs = createdNs + 30 * MS;
        long tick = 0;
        int handled = 0;
        long upLast = 0, answerLast = 0;
        long holdUntil = 0;
        final List<Upstream> heldAnswers = new ArrayList<>();
        for (long frame = 0; ; frame++) {
            final long frameNs = (long) ((phase + frame * net.frameMs) * MS);
            if (frameNs > end) {
                break;
            }
            if (frameNs < createdNs) {
                continue;
            }
            while (nextTickNs <= frameNs && tick < 100_000) {
                client.tick(frameNs);
                clientAfterTick.add(client.position());
                long upNs = frameNs + (net.upMs + (net.upJitterMs == 0 ? 0 : random.nextLong(net.upJitterMs + 1))) * MS;
                if (net.inputHoldMs > 0 && random.nextInt(4) == 0) {
                    holdUntil = Math.max(holdUntil, frameNs + random.nextLong(net.inputHoldMs + 1) * MS);
                }
                upNs = Math.max(upNs, holdUntil);
                upLast = Math.max(upLast, upNs);
                if (tick % net.inputEvery == 0) {
                    upstream.add(new Upstream(upLast, -1, tick));
                }
                if (!net.inputsAlone) {
                    answerLast = Math.max(answerLast, upLast);
                }
                tick++;
                nextTickNs += TICK;
            }
            while (handled < batches.size() && received[handled] <= frameNs) {
                for (final float[] move : batches.get(handled).moves) {
                    client.add(received[handled], move, onGround(move));
                }
                long upNs = frameNs + (net.upMs + (net.upJitterMs == 0 ? 0 : random.nextLong(net.upJitterMs + 1))) * MS + net.ackHoldMs * MS;
                if (net.holdForMs > 0 && frameNs >= net.holdFromMs * MS && frameNs < (net.holdFromMs + net.holdForMs) * MS) {
                    upNs = Math.max(upNs, (net.holdFromMs + net.holdForMs) * MS);
                }
                answerLast = Math.max(answerLast, upNs);
                if (!net.inputsAlone) {
                    upLast = Math.max(upLast, answerLast);
                    answerLast = upLast;
                }
                heldAnswers.add(new Upstream(answerLast, handled, -1));
                if (heldAnswers.size() >= net.answerEvery) {
                    for (final Upstream held : heldAnswers) {
                        upstream.add(new Upstream(answerLast, held.batch, -1));
                    }
                    heldAnswers.clear();
                }
                handled++;
            }
        }

        // Inputs held alone come later than the answers sent after them.
        upstream.sort(java.util.Comparator.comparingLong(Upstream::arrivedNs));
        // Boar: an answer applies its batch's moves, with when Boar sent them and the input the answer came after. An input ticks the component.
        PredictedMovementComponent component = null;
        final PredictedMovementComponent.InputClock clock = new PredictedMovementComponent.InputClock();
        final ArrayDeque<Integer> pending = new ArrayDeque<>();
        // The last input Boar got, by Boar's count: the next answer comes after it.
        long lastInput = -1;
        float[] newest = null;
        long newestTick = -1;
        int nextBatch = 0;
        final List<Sample> samples = new ArrayList<>();
        for (final Upstream message : upstream) {
            while (nextBatch < batches.size() && batches.get(nextBatch).sentNs <= message.arrivedNs) {
                pending.add(nextBatch++);
            }
            if (message.batch >= 0) {
                final Batch batch = batches.get(message.batch);
                assertEquals(message.batch, pending.poll());
                for (final float[] move : batch.moves) {
                    if (component == null) {
                        component = new PredictedMovementComponent(batch.sentNs, move[0], move[1], move[2], 0);
                    }
                    component.addMove(batch.sentNs, lastInput, move[0], move[1], move[2], 0, onGround(move), false);
                    newest = move;
                    newestTick = lastInput;
                    seen.add(new Seen(new long[]{batch.sentNs, lastInput}, move, -1));
                }
                continue;
            }
            final long boarTick = ++lastInput;
            final boolean slipped = clock.slipped(message.arrivedNs, boarTick);
            if (component == null) {
                continue;
            }
            seen.add(new Seen(null, null, boarTick));
            component.tick(pending.isEmpty() ? 0 : message.arrivedNs - batches.get(pending.peek()).sentNs, boarTick, slipped);
            final FollowerEnvelope envelope = component.envelope();
            samples.add(new Sample(message.tick, clientAfterTick.get((int) message.tick), message.tick == 0 ? null : clientAfterTick.get((int) message.tick - 1),
                    clientAfterTick.get((int) Math.max(0, message.tick - 2)), envelope.shownSet().copy(), envelope.renderSet().copy(), component.untrustedReason(boarTick),
                    envelope.shownSet().cover(0.125F, 16), missOutside(component, boarTick), boarTick, newest, newestTick, mutantTrusts(component, boarTick)));
        }
        return samples;
    }

    private static final float SLACK = 1.0E-3F;

    // The paths are on the ground at Y 64.
    private static boolean onGround(final float[] move) {
        return move[1] <= 64.0F;
    }

    // The most the client's position after a tick and before it is outside Boar's shown and render sets, over the trusted samples after the first 2 seconds.
    private static float worstExcess(final List<Sample> samples) {
        float worst = Float.NEGATIVE_INFINITY;
        int trusted = 0;
        for (final Sample sample : samples) {
            if (sample.tick < 40 || sample.untrusted != null) {
                continue;
            }
            trusted++;
            worst = Math.max(worst, sample.shown.excess(sample.client[0], sample.client[1], sample.client[2], SLACK));
            worst = Math.max(worst, sample.render.excess(sample.clientBefore[0], sample.clientBefore[1], sample.clientBefore[2], SLACK));
        }
        assertTrue(trusted > samples.size() / 2, trusted + " of " + samples.size() + " samples trusted");
        return worst;
    }

    private static void assertShowsTheClient(final LongFunction<float[]> path, final Net net) {
        for (long seed = 1; seed <= 5; seed++) {
            final float worst = worstExcess(run(path, net, seed, 12));
            assertTrue(worst <= 0, "seed " + seed + ": the client is " + worst + " blocks outside Boar's set");
        }
    }

    // Boar takes the client's times from the order of its answers and inputs, so jitter either way does not count. The cap of 25 ms covers the client's frame
    // at 60 frames a second.

    void holdsAWalkingMobAt0And100And300MsWithJitterUpToTheCap() {
        for (final long rtt : new long[]{0, 100, 300}) {
            for (final long jitter : new long[]{0, 15, 30}) {
                assertShowsTheClient(WALK, Net.of(rtt, jitter));
            }
        }
    }


    void holdsARunningJumpingMob() {
        for (final long rtt : new long[]{0, 100, 300}) {
            assertShowsTheClient(RUN, Net.of(rtt, 30));
        }
    }


    void holdsAKnockedBackMob() {
        for (final long rtt : new long[]{0, 100, 300}) {
            assertShowsTheClient(KNOCKBACK, Net.of(rtt, 30));
        }
    }


    void holdsTheClientWhenItsInputsAreHeld() {
        assertShowsTheClient(RUN, Net.of(100, 20).holdInputs(200));
    }

    // Frames as long as the cap.

    void holdsTheClientWithFramesOf25Ms() {
        assertShowsTheClient(RUN, Net.of(100, 20).frames(25));
    }

    // Downlink jitter: 30 ms each way with moves 200 ms apart, and 200 ms down with a walk. The client's own time between moves has the jitter in it and
    // Boar's does not, so the client can show the mob outside the set, here by up to half a block. Reach then has the mob's own boxes, as before the set.

    void canLoseTheClientWithDownlinkJitter() {
        final float run = worstOfSeeds(RUN, Net.of(100, 30).gaps(200)), walk = worstOfSeeds(WALK, Net.of(100, 200).upJitter(100));
        System.out.println("worst outside the set with downlink jitter: run " + run + ", walk " + walk);
        assertTrue(run > 0 && run < 0.6F, "run " + run);
        assertTrue(walk < 0.1F, "walk " + walk);
    }


    void holdsAMobTheServerMovesEvery10And20And40MsAndInBursts() {
        assertShowsTheClient(RUN, Net.of(100, 20).gaps(10));
        assertShowsTheClient(RUN, Net.of(100, 20).gaps(20));
        assertShowsTheClient(RUN, Net.of(100, 20).gaps(40));
        assertShowsTheClient(RUN, Net.of(100, 20).gaps(10, 90, 50, 10, 140));
    }

    // Moves in bursts of 3. A pick that reaches its upper entry drops the lower one, and when a longer time between moves takes the client's lookup back
    // before the stamp of the entry it reached, it picks the two entries it still holds, or nothing (tickNextPosition 1047ff9f0).

    void holdsTheClientWhenMovesComeInBursts() {
        assertShowsTheClient(RUN, Net.of(100, 20).bursts(3));
    }

    // Frames of 60 ms are past the cap, and the client can show the mob outside the set. Reach then has only the mob's own boxes, as before the set.

    void canLoseTheClientWithFramesPastTheCap() {
        assertTrue(worstOfSeeds(RUN, Net.of(100, 0).frames(60)) > 0);
    }

    private static float worstOfSeeds(final LongFunction<float[]> path, final Net net) {
        float worst = Float.NEGATIVE_INFINITY;
        for (long seed = 1; seed <= 5; seed++) {
            worst = Math.max(worst, worstExcess(run(path, net, seed, 12)));
        }
        return worst;
    }

    // Where Reach can report a miss from, past the shown set: certainly outside the hull of the moves the client can blend between. Nowhere while a move is
    // off the ground.
    private static Predicate<float[]> missOutside(final PredictedMovementComponent component, final long tick) {
        final List<float[]> moves = component.groundMoves(tick);
        return moves == null ? p -> false : p -> new MoveHull(moves, 0, 0, 0).distanceAtLeast(new Vec3(p[0], p[1], p[2]), SLACK, 0) > SLACK;
    }

    private static void assertNoMissReport(final LongFunction<float[]> path, final Net net) {
        for (long seed = 1; seed <= 5; seed++) {
            for (final Sample sample : run(path, net, seed, 12)) {
                if (sample.tick >= 40 && sample.shown.excess(sample.client[0], sample.client[1], sample.client[2], SLACK) > 0) {
                    assertFalse(sample.missOutside.test(sample.client), net + " seed " + seed + " tick " + sample.tick + ": " + Arrays.toString(sample.client));
                }
            }
        }
    }

    // 170 moves held and then answered together after one input, more than the cap keeps: they give no miss report for RECENT_TICKS (40) of the player's
    // inputs after that one, and then they do again, though no move comes after them, as while the next answers are held.

    void movesPastTheCapLeaveTheMissReportQuietFor40InputsOnly() {
        final PredictedMovementComponent component = new PredictedMovementComponent(0, 0, 64, 0, 0);
        for (int i = 1; i <= 170; i++) {
            component.addMove(i * TICK, 100, 0.1F * i, 64, 0, 0, true, false);
        }
        for (long tick = 101; tick <= 200; tick++) {
            component.tick(0, tick, false);
            assertEquals(tick <= 140, component.groundMoves(tick) == null, "input " + tick);
        }
    }

    // With downlink jitter up to 200 ms the client can show the mob well outside the set, trusted or not, but not outside the hull of the moves it can blend
    // between, which bounds where Reach reports a miss from.

    void theRecentMovesHoldTheClientUnderDownlinkJitter() {
        for (final Net net : new Net[]{Net.of(100, 100).gaps(200), Net.of(100, 200).gaps(200), Net.of(300, 200).gaps(200), Net.of(100, 200).upJitter(100),
                Net.of(100, 100).bursts(3)}) {
            for (final LongFunction<float[]> path : List.of(RUN, SPRINT, KNOCKBACK)) {
                assertNoMissReport(path, net);
            }
        }
    }

    // A hovering mob, moves 100 ms apart, then 300 ms later a jump of 10 blocks, and again. The client can pick the two entries it holds with a step below 0
    // and show the mob behind both, away from the jump (tickNextPosition 1047fff08). Reach must not report a miss from there.

    void reportsNoMissOnAHoveringMobThatJumps() {
        final LongFunction<float[]> hover = t -> new float[]{0.0002F * t / MS + 10 * ((t / MS - 10) / 1300), 70, 0};
        final long[] gaps = {100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 300};
        for (final Net net : new Net[]{Net.of(0, 0).gaps(gaps), Net.of(100, 0).gaps(gaps), Net.of(100, 30).gaps(gaps), Net.of(100, 200).gaps(gaps)}) {
            assertNoMissReport(hover, net);
        }
    }

    // Where the client showed the mob 2 ticks before, with moves 50 or 200 ms apart, is outside the set.

    void leavesOutWhereTheClientShowedTheMob2TicksBefore() {
        for (final Net net : new Net[]{Net.of(100, 0), Net.of(100, 0).gaps(200), Net.of(300, 0)}) {
            for (final LongFunction<float[]> path : List.of(FULL_WALK, SPRINT)) {
                for (final Sample sample : run(path, net, 7, 12)) {
                    if (sample.tick < 40 || sample.untrusted != null) {
                        continue;
                    }
                    assertTrue(sample.shown.excess(sample.late[0], sample.late[1], sample.late[2], SLACK) > 0, "tick " + sample.tick + ": " + sample.shown);
                }
            }
        }
    }

    // The widest backtrack the set lets through: how far behind the honest client's view its back end reaches, in blocks and in ms of the path.

    void printsTheWidestBacktrack() {
        for (final long gapMs : new long[]{50, 200}) {
            for (final Object[] path : new Object[][]{{"walk", FULL_WALK, WALK_SPEED}, {"sprint", SPRINT, SPRINT_SPEED}, {"knockback", KNOCKBACK, 0F}}) {
                float widest = 0;
                for (long seed = 1; seed <= 3; seed++) {
                    @SuppressWarnings("unchecked") final LongFunction<float[]> walk = (LongFunction<float[]>) path[1];
                    for (final Sample sample : run(walk, Net.of(100, 0).gaps(gapMs), seed, 12)) {
                        if (sample.tick >= 40 && sample.untrusted == null) {
                            widest = Math.max(widest, sample.client[0] - sample.shown.minX());
                        }
                    }
                }
                final float speed = (float) path[2];
                System.out.println("widest backtrack, moves " + gapMs + " ms apart, " + path[0] + ": " + widest + " blocks"
                        + (speed > 0 ? ", " + Math.round(widest / speed * 50) + " ms" : ""));
            }
        }
    }

    // A late answer moves the set back by the hold without making it longer, and uneven inputs make it reach no further behind the client.

    void lateAnswersAndUnevenInputsDoNotWidenTheSet() {
        final List<Sample> prompt = run(WALK, Net.of(100, 0), 3, 12);
        final float lateAnswers = longest(run(WALK, Net.of(100, 0).holdAnswers(500), 3, 12));
        final float unevenInputs = backtrack(run(WALK, Net.of(100, 0).holdInputs(300), 3, 12));
        assertTrue(lateAnswers <= longest(prompt) + 0.05F, "answers 500 ms late: " + lateAnswers + " against " + longest(prompt));
        assertTrue(unevenInputs <= backtrack(prompt) + 0.05F, "uneven inputs: " + unevenInputs + " against " + backtrack(prompt));
        // At 0.1 blocks a tick the set stays well under a block long.
        assertTrue(longest(prompt) < 1.0F, "prompt: " + longest(prompt));
    }

    // A client that sends its answers only with every 10th, or holds its inputs up to 2 seconds and sends its answers at once, has every move it answers
    // after one input stamped in that input's tick. The set must not reach further back from that.

    void answersSentTogetherDoNotLetTheSetReachBack() {
        final float prompt = backtrack(run(WALK, Net.of(100, 0), 3, 12));
        for (final Net net : new Net[]{Net.of(100, 0).answerEvery(10), Net.of(100, 0).holdInputsAlone(2000)}) {
            final float together = backtrack(run(WALK, net, 3, 12));
            assertTrue(together <= prompt + 0.05F, net + ": " + together + " against " + prompt);
        }
    }

    // A client that sends only every 2nd or 4th input runs its ticks faster than Boar counts them, so it shows the mob further back than Boar's clock says.
    // Boar does not trust the set while its clock slips.

    void skippedInputsDoNotWidenTheSet() {
        final float prompt = backtrack(run(SPRINT, Net.of(100, 0), 3, 12));
        for (final int every : new int[]{2, 4}) {
            final float skipped = backtrack(run(SPRINT, Net.of(100, 0).inputEvery(every), 3, 12));
            assertTrue(skipped <= prompt + 0.05F, "every " + every + ": " + skipped + " against " + prompt);
        }
    }

    // The same with moves 400 ms apart: the client looks up 800 ms back, so a move from before a slip can be picked for 20 ticks after it.

    void skippedInputsDoNotWidenTheSetOfAMobThatMovesRarely() {
        final float prompt = backtrack(run(SPRINT, Net.of(100, 0).gaps(400), 3, 12));
        for (final int every : new int[]{2, 4}) {
            final float skipped = backtrack(run(SPRINT, Net.of(100, 0).gaps(400).inputEvery(every), 3, 12));
            assertTrue(skipped <= prompt + 0.05F, "every " + every + ": " + skipped + " against " + prompt);
        }
    }

    // After answers held 15 seconds while the inputs keep coming, with moves 200 ms apart, the set is not trusted while it still reaches back to the moves
    // from before the answers came. Before Boar takes the answers as held, in the first second, the set lags as Boar's own boxes do.

    void aLongHoldOfAnswersLeavesTheSetUntrustedUntilItCatchesUp() {
        final float prompt = backtrack(run(SPRINT, Net.of(100, 0).gaps(200), 3, 30), 400);
        final float held = backtrack(run(SPRINT, Net.of(100, 0).gaps(200).sentApart().holdAnswersOnce(5000, 15000), 3, 30), 400);
        assertTrue(held <= prompt + 0.05F, "held: " + held + " against " + prompt);
    }

    // Answers held 15 s with moves 200 ms apart (reviewer R1's case: a mob running 5.6 blocks a second along an 84-block path) and 1.2 s with moves
    // 50 ms apart, with the inputs sent apart and with them: once the set is trusted again it reaches no further behind Boar's newest move than with
    // prompt answers, but for a tick and the caps (100 ms of the run). Without the late guard the set is trusted again while it still reaches back
    // towards where the hold began.

    void aTrustedSetAfterHeldAnswersReachesNoFurtherBackThanWithPromptAnswers() {
        final Object[][] holds = {{200L, 5000L, 15000L, 30}, {50L, 3000L, 1200L, 12}};
        for (final Object[] hold : holds) {
            final long gap = (Long) hold[0], fromMs = (Long) hold[1], forMs = (Long) hold[2];
            final int seconds = (Integer) hold[3];
            float prompt = 0;
            for (final Sample sample : run(SPRINT, Net.of(100, 0).gaps(gap), 1, seconds)) {
                if (sample.tick >= 40 && sample.untrusted == null) {
                    prompt = Math.max(prompt, sample.newest[0] - sample.shown.minX());
                }
            }
            for (final boolean apart : new boolean[]{true, false}) {
                for (long seed = 1; seed <= 3; seed++) {
                    final Net net = apart ? Net.of(100, 0).gaps(gap).sentApart().holdAnswersOnce(fromMs, forMs) : Net.of(100, 0).gaps(gap).holdAnswersOnce(fromMs, forMs);
                    int trusted = 0;
                    for (final Sample sample : run(SPRINT, net, seed, seconds)) {
                        if (sample.tick * 50 < fromMs + forMs || sample.untrusted != null) {
                            continue;
                        }
                        trusted++;
                        final float back = sample.newest[0] - sample.shown.minX();
                        assertTrue(back <= prompt + 2 * SPRINT_SPEED + SLACK, forMs + " ms, apart " + apart + ", seed " + seed + ", tick " + sample.tick + ": " + back
                                + " against " + prompt);
                    }
                    assertTrue(trusted > 0, forMs + " ms, apart " + apart + ", seed " + seed + ": never trusted again");
                }
            }
        }
    }

    // Inputs held up to 950 ms at a time and sent alone, and the answers held 900 ms once: the inputs then come in bursts, and moves sent far apart are
    // answered after one input. The set is not trusted while it still reaches back to where those moves began, so a trusted set reaches no further
    // behind the client than with prompt answers, but where it reaches no further back than Boar's newest move: while answers wait less than a second
    // the client can show the mob past every move Boar has, the same exposure Boar's own boxes have.

    void heldInputsAndAnswersDoNotLetATrustedSetReachBack() {
        final float prompt = backtrack(run(SPRINT, Net.of(100, 0), 3, 12));
        for (long seed = 1; seed <= 3; seed++) {
            for (final Sample sample : run(SPRINT, Net.of(100, 0).holdInputsAlone(950).holdAnswersOnce(3000, 900), seed, 12)) {
                if (sample.tick < 40 || sample.untrusted != null || sample.shown.minX() >= sample.newest[0] - SLACK) {
                    continue;
                }
                final float back = sample.client[0] - sample.shown.minX();
                assertTrue(back <= prompt + 0.05F, "seed " + seed + " tick " + sample.tick + ": " + back + " against " + prompt);
            }
        }
    }

    // A walk at WALK_SPEED along x at this height that stops at stopMs for pauseMs, with no moves in between, and then goes on.
    private static LongFunction<float[]> stroll(final long stopMs, final long pauseMs, final float y) {
        return t -> {
            final long ms = t / MS;
            if (ms > stopMs && ms < stopMs + pauseMs) {
                return null;
            }
            return new float[]{WALK_SPEED * (ms <= stopMs ? ms : ms - pauseMs) / 50, y, 0};
        };
    }

    // The same path with no moves after stopMs.
    private static LongFunction<float[]> stopping(final LongFunction<float[]> path, final long stopMs) {
        return t -> t / MS <= stopMs ? path.apply(t) : null;
    }

    // Clients Boar cannot tell from the one that ran, by where each shows the mob after its tick for each input. Client tick k runs at k ticks plus 0 to
    // 16 ms, and a move answered after input j reached the client at most a frame (16 ms) before tick j and before tick j + 1. The first four take every
    // stamp as late or as early as that allows, with ticks on time and late; the next count are random, and the last count take each tick and each stamp
    // at one end or the other at random. Their time between moves is the time between sends.
    private static List<java.util.Map<Long, float[]>> sampledClients(final List<Seen> seen, final int count, final long seed) {
        final Random random = new Random(seed);
        final List<java.util.Map<Long, float[]>> clients = new ArrayList<>();
        for (int c = 0; c < 2 * count + 4; c++) {
            final int mode = c;
            final boolean ends = c >= count + 4;
            final java.util.Map<Long, Long> nowNs = new java.util.HashMap<>();
            final java.util.function.LongUnaryOperator now = k -> nowNs.computeIfAbsent(k, key -> key * TICK + (mode == 0 || mode == 1 ? 0
                    : ends ? (random.nextBoolean() ? 16 * MS : 0) : (long) (random.nextDouble() * 16 * MS)));
            final java.util.Map<Long, float[]> shown = new java.util.HashMap<>();
            ClientPredictedMovement client = null;
            long last = Long.MIN_VALUE;
            for (final Seen event : seen) {
                if (event.move == null) {
                    if (client != null) {
                        client.tick(now.applyAsLong(event.tick));
                        shown.put(event.tick, client.position());
                    }
                    continue;
                }
                final long j = event.move[1], lo = now.applyAsLong(j) - 16 * MS, hi = now.applyAsLong(j + 1) - MS;
                long stamp = switch (mode) {
                    case 0, 2 -> hi;
                    case 1, 3 -> lo;
                    default -> ends ? (random.nextBoolean() ? hi : lo) : lo + (long) (random.nextDouble() * (hi - lo));
                };
                stamp = Math.max(stamp, last);
                last = stamp;
                if (client == null) {
                    client = new ClientPredictedMovement(event.place);
                }
                client.add(stamp, event.move[0], event.place, onGround(event.place));
            }
            clients.add(shown);
        }
        return clients;
    }

    // The trusted set reaches at most a tick and the caps (100 ms of the walk) behind the furthest-back of 804 clients Boar cannot tell apart, and never
    // ahead of the newest move: with pauses of 250 to 900 ms, on the ground and in the air, and with moves sent in bursts. With steady moves 50 and 200 ms
    // apart it reaches no further behind the client than before.

    void theSetReachesNoFurtherThanATickAndTheCapsBehindTheClients() {
        final List<Object[]> cases = new ArrayList<>();
        for (final long gap : new long[]{50, 100, 200}) {
            for (final long pause : new long[]{250, 450, 900}) {
                for (final float y : new float[]{64, 70}) {
                    cases.add(new Object[]{"stroll " + gap + " " + pause + " " + y, stroll(1500, pause, y), Net.of(100, 0).gaps(gap)});
                }
            }
        }
        for (final long gap : new long[]{50, 100}) {
            for (final int burst : new int[]{2, 3, 4}) {
                cases.add(new Object[]{"burst " + gap + " x" + burst, FULL_WALK, Net.of(100, 0).gaps(gap).bursts(burst)});
            }
        }
        for (final Object[] test : cases) {
            for (long seed = 1; seed <= 3; seed++) {
                final List<Seen> seen = new ArrayList<>();
                @SuppressWarnings("unchecked") final LongFunction<float[]> path = (LongFunction<float[]>) test[1];
                final List<Sample> samples = run(path, (Net) test[2], seed, 6, seen);
                final List<java.util.Map<Long, float[]>> clients = sampledClients(seen, 400, seed);
                for (final Sample sample : samples) {
                    if (sample.boarTick < 40 || sample.untrusted != null) {
                        continue;
                    }
                    float back = Float.MAX_VALUE;
                    for (final java.util.Map<Long, float[]> client : clients) {
                        back = Math.min(back, client.get(sample.boarTick)[0]);
                    }
                    final String at = test[0] + " seed " + seed + " input " + sample.boarTick + ": " + sample.shown;
                    assertTrue(back - sample.shown.minX() <= 2 * WALK_SPEED + SLACK, at + " reaches " + (back - sample.shown.minX()) + " behind");
                    assertTrue(sample.shown.maxX() <= sample.newest[0] + SLACK, at + " is ahead of the newest move " + sample.newest[0]);
                }
            }
        }
        float walk50 = 0, walk200 = 0;
        for (long seed = 1; seed <= 3; seed++) {
            walk50 = Math.max(walk50, backtrack(run(FULL_WALK, Net.of(100, 0).gaps(50), seed, 12)));
            walk200 = Math.max(walk200, backtrack(run(FULL_WALK, Net.of(100, 0).gaps(200), seed, 12)));
        }
        assertTrue(walk50 <= 0.22F && walk200 <= 0.36F, "steady walk: " + walk50 + " and " + walk200);
    }

    // A mob walks and stops for good, with moves 50 to 400 ms apart, on the ground and in the air. From the input its last move was answered after,
    // HISTORY_TICKS (20) inputs later the set is the mob's last place, and it is never ahead of it.

    void theSetOfAMobThatStopsShrinksToItsLastPlace() {
        for (final long gap : new long[]{50, 200, 400}) {
            for (final LongFunction<float[]> path : List.of(FULL_WALK, SPRINT, (LongFunction<float[]>) t -> new float[]{SPRINT_SPEED * t / TICK, 70, 0})) {
                for (long seed = 1; seed <= 3; seed++) {
                    final List<Sample> samples = run(stopping(path, 1500), Net.of(100, 0).gaps(gap), seed, 6);
                    final Sample end = samples.getLast();
                    final float[] last = end.newest;
                    for (final Sample sample : samples) {
                        if (sample.newest != last) {
                            continue;
                        }
                        final String at = "moves " + gap + " ms apart, y " + last[1] + ", seed " + seed + ", input " + sample.boarTick + ": " + sample.shown;
                        assertTrue(sample.shown.maxX() <= last[0] + SLACK, at);
                        if (sample.boarTick >= end.newestTick + 1 + 20) {
                            assertTrue(sample.shown.minX() >= last[0] - SLACK && sample.shown.maxY() <= last[1] + SLACK && sample.shown.minY() >= last[1] - SLACK
                                    && sample.shown.maxZ() <= last[2] + SLACK && sample.shown.minZ() >= last[2] - SLACK, at);
                        }
                    }
                }
            }
        }
    }

    // A cow walks on the ground, stands 1.2 s, and moves 14 blocks without the teleport flag. On the ground the client's target is the move itself, so it
    // glides the whole jump whatever the time since the move before. Boar does not trust the set while it reaches back along the jump.

    void trustsNoSetAlongAJumpOnTheGroundAfterAPause() {
        final PredictedMovementComponent component = new PredictedMovementComponent(0, 0, 64, 0, 0);
        long tick = 0;
        for (int i = 0; i < 10; i++) {
            component.addMove(i * TICK, tick, 0.2F * i, 64, 0, 0, true, false);
            component.tick(0, ++tick, false);
        }
        for (int i = 0; i < 24; i++) {
            component.tick(0, ++tick, false);
        }
        component.addMove(33 * TICK, tick, 1.8F + 14, 64, 0, 0, true, false);
        for (int i = 0; i < 30; i++) {
            component.tick(0, ++tick, false);
            if (component.envelope().shownSet().minX() < 1.8F + 14 - 0.1F) {
                assertTrue(component.untrustedReason(tick) != null, "input " + tick + ": " + component.envelope().shownSet());
            }
        }
    }

    // How far the set reaches behind the client's position.
    private static float backtrack(final List<Sample> samples) {
        return backtrack(samples, 40);
    }

    private static float backtrack(final List<Sample> samples, final long fromTick) {
        float backtrack = 0;
        for (final Sample sample : samples) {
            if (sample.tick >= fromTick && sample.untrusted == null) {
                backtrack = Math.max(backtrack, sample.client[0] - sample.shown.minX());
            }
        }
        return backtrack;
    }

    private static float longest(final List<Sample> samples) {
        float longest = 0;
        for (final Sample sample : samples) {
            if (sample.tick >= 40 && sample.untrusted == null) {
                longest = Math.max(longest, sample.shown.maxX() - sample.shown.minX());
            }
        }
        return longest;
    }

    // The cover is at most 16 boxes, and they hold the client's position.

    void theCoverHoldsTheClient() {
        for (final Sample sample : run(RUN, Net.of(100, 30), 11, 12)) {
            if (sample.tick < 40 || sample.untrusted != null) {
                continue;
            }
            assertTrue(sample.cover.size() <= 16);
            boolean inside = false;
            for (final float[] box : sample.cover) {
                inside |= sample.client[0] >= box[0] - SLACK && sample.client[0] <= box[3] + SLACK && sample.client[1] >= box[1] - SLACK
                        && sample.client[1] <= box[4] + SLACK && sample.client[2] >= box[2] - SLACK && sample.client[2] <= box[5] + SLACK;
            }
            assertTrue(inside, "tick " + sample.tick);
        }
    }

    // A just-spawned mob has only its spawn move, and a teleport starts the count again. The client blends across a teleport as across any move, so Boar
    // does not trust the sets while they still reach back along the jump, and trusts them again once they do not.

    void trustsTheSetOnlyAfterTwoMovesAndOnceItLeavesATeleportsJump() {
        final PredictedMovementComponent component = new PredictedMovementComponent(0, 0, 64, 0, 0);
        component.addMove(0, 0, 0, 64, 0, 0, false, false);
        component.tick(0, 1, false);
        assertEquals("few-moves", component.untrustedReason(1));
        component.addMove(50 * MS, 1, 0.1F, 64, 0, 0, false, false);
        component.tick(0, 2, false);
        assertNull(component.untrustedReason(2));
        assertEquals("unticked", component.untrustedReason(3));

        component.addMove(100 * MS, 2, 2, 64, 0, 0, false, true);
        component.tick(0, 3, false);
        assertEquals("few-moves", component.untrustedReason(3));
        long tick = 3;
        int trustedFrom = -1;
        for (int i = 1; i <= 19; i++) {
            component.addMove((100 + 50 * i) * MS, tick, 2 + 0.1F * i, 64, 0, 0, false, false);
            component.tick(0, ++tick, false);
            final float back = component.envelope().shownSet().minX();
            final String reason = component.untrustedReason(tick);
            if (reason == null) {
                trustedFrom = trustedFrom < 0 ? i : trustedFrom;
                assertTrue(back >= 1.9F, "move " + i + " reaches back to " + back);
            } else {
                assertEquals("teleport", reason, "move " + i);
                assertEquals(-1, trustedFrom, "move " + i);
            }
        }
        assertTrue(trustedFrom > 1 && trustedFrom < 19, "trusted from move " + trustedFrom);

        // Boar skipped a tick: the set is a box around everything since, until the old set has faded.
        component.tick(0, tick + 2, false);
        assertEquals("settling", component.untrustedReason(tick + 2));
    }

    // R1 round 5: would the set be trusted without late.reachedBehind (noguardtrust)?
    static java.lang.reflect.Field fUntrusted, fHolding, fLate;
    static {
        try {
            fUntrusted = PredictedMovementComponent.class.getDeclaredField("untrustedTicks"); fUntrusted.setAccessible(true);
            fHolding = PredictedMovementComponent.class.getDeclaredField("holding"); fHolding.setAccessible(true);
        } catch (Exception e) { throw new RuntimeException(e); }
    }
    static PredictedMovementComponent lastComponent;
    static boolean mutantTrusts(PredictedMovementComponent c, long tick) {
        try {
            String r = c.untrustedReason(tick);
            if (!"settling".equals(r)) return r == null;
            return fUntrusted.getInt(c) == 0 && !fHolding.getBoolean(c);
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    static void jumpBand(float y, long pauseMs, float jump, long gap) {
        final LongFunction<float[]> path = t -> {
            final long ms = t / MS;
            if (ms > 3000 && ms < 3000 + pauseMs) return null;
            final float x = 0.1F * Math.min(ms, 3000) / 50 + (ms >= 3000 + pauseMs ? jump + 0.1F * (ms - 3000 - pauseMs) / 50 : 0);
            return new float[]{x, y, 0};
        };
        float worstBack = 0, worstRatio = 0, ahead = 0; long at = -1;
        for (long seed = 1; seed <= 3; seed++) {
            final List<Seen> seen = new ArrayList<>();
            final List<Sample> samples = run(path, Net.of(100, 0).gaps(gap), seed, (int) ((3000 + pauseMs) / 1000 + 4), seen);
            final List<java.util.Map<Long, float[]>> clients = sampledClients(seen, 200, seed);
            for (Sample s : samples) {
                if (s.boarTick < 40 || s.untrusted != null) continue;
                float back = Float.MAX_VALUE, step = 0;
                for (java.util.Map<Long, float[]> c : clients) {
                    float[] now = c.get(s.boarTick), before = c.get(s.boarTick - 2);
                    back = Math.min(back, now[0]);
                    if (before != null) step = Math.max(step, now[0] - before[0]);
                }
                float b = back - s.shown.minX();
                if (b - Math.max(step, 2 * 0.1F) > worstRatio) { worstRatio = b - Math.max(step, 2 * 0.1F); at = s.boarTick; worstBack = b; }
                ahead = Math.max(ahead, s.shown.maxX() - s.newest[0]);
            }
        }
        System.out.printf("y=%.0f pause %d jump %.0f gap %d: worst reach behind furthest-back client past 2 ticks of its motion %.3f (back %.3f, input %d), ahead %.3f%n", y, pauseMs, jump, gap, worstRatio, worstBack, at, ahead);
    }

    static void jumpAfterPause(float y, long pauseMs, float jump, long gap) {
        final LongFunction<float[]> path = t -> {
            final long ms = t / MS;
            if (ms > 3000 && ms < 3000 + pauseMs) return null;
            final float x = 0.1F * Math.min(ms, 3000) / 50 + (ms >= 3000 + pauseMs ? jump + 0.1F * (ms - 3000 - pauseMs) / 50 : 0);
            return new float[]{x, y, 0};
        };
        float widest = 0, worstOut = 0; long at = -1; int trusted = 0;
        for (long seed = 1; seed <= 3; seed++) {
            for (Sample s : run(path, Net.of(100, 0).gaps(gap), seed, (int) ((3000 + pauseMs) / 1000 + 4))) {
                if (s.tick * 50 < 3000 + pauseMs - 200 || s.untrusted != null) continue;
                if (s.tick * 50 > 3000 + pauseMs + 2000) continue;
                trusted++;
                float w = s.shown.maxX() - s.shown.minX();
                if (w > widest) { widest = w; at = s.tick; }
                worstOut = Math.max(worstOut, s.shown.excess(s.client[0], s.client[1], s.client[2], SLACK));
            }
        }
        System.out.printf("y=%.0f pause %d jump %.1f gap %d: widest trusted set in the 2 s after the jump %.3f (tick %d), trusted samples %d, client outside %.3f%n", y, pauseMs, jump, gap, widest, at, trusted, worstOut);
    }

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("band")) {
            for (float y : new float[]{64, 70}) for (long pause : new long[]{500, 2000, 5000}) for (float jump : new float[]{4, 10, 30}) for (long gap : new long[]{50, 200}) jumpBand(y, pause, jump, gap);
            return;
        }
        if (args.length > 0 && args[0].equals("jump")) {
            for (float y : new float[]{64, 70}) for (long pause : new long[]{500, 2000, 5000}) for (float jump : new float[]{1.5F, 4, 10, 30}) for (long gap : new long[]{50, 200}) jumpAfterPause(y, pause, jump, gap);
            return;
        }
        final LongFunction<float[]> PATH = args.length > 0 && args[0].equals("walk") ? FULL_WALK : args.length > 0 && args[0].equals("slow") ? WALK : SPRINT;
        final float SPEED = PATH == SPRINT ? SPRINT_SPEED : PATH == FULL_WALK ? WALK_SPEED : 0.1F;
        long[] gaps = args.length > 1 ? java.util.Arrays.stream(args[1].split(",")).mapToLong(Long::parseLong).toArray() : new long[]{50, 100, 200, 300, 400, 600, 1000};
        long[][] holds = {{3000, 1200}, {3000, 2000}, {5000, 5000}, {5000, 15000}};
        for (long gap : gaps) {
            float prompt = 0;
            int promptExtra = 0, promptN = 0;
            for (long seed = 1; seed <= 3; seed++) {
                for (Sample s : run(PATH, Net.of(100, 0).gaps(gap), seed, 30)) {
                    if (s.tick >= 40 && s.untrusted == null) prompt = Math.max(prompt, s.newest[0] - s.shown.minX());
                    if (s.tick >= 40) { promptN++; if (s.untrusted != null && s.mut) promptExtra++; }
                }
            }
            System.out.printf("gap %d: prompt back %.3f; prompt samples where only the reach-back rule distrusts %d/%d%n", gap, prompt, promptExtra, promptN);
            for (long[] h : holds) {
                for (boolean apart : new boolean[]{true, false}) {
                    float worstTip = 0, worstMut = 0; int extra = 0; long firstMutTick = -1, firstTipTick = -1;
                    for (long seed = 1; seed <= 3; seed++) {
                        Net net = apart ? Net.of(100, 0).gaps(gap).sentApart().holdAnswersOnce(h[0], h[1]) : Net.of(100, 0).gaps(gap).holdAnswersOnce(h[0], h[1]);
                        int secs = (int) ((h[0] + h[1]) / 1000 + 8);
                        for (Sample s : run(PATH, net, seed, secs)) {
                            if (s.tick * 50 < h[0] + h[1]) continue;
                            float back = s.newest[0] - s.shown.minX();
                            if (s.untrusted == null) { worstTip = Math.max(worstTip, back); if (firstTipTick < 0 && seed == 1) firstTipTick = s.tick; }
                            if (s.untrusted == null || s.mut) { worstMut = Math.max(worstMut, back); if (firstMutTick < 0 && seed == 1 && (s.untrusted == null || s.mut)) firstMutTick = s.tick; }
                            if (s.untrusted != null && s.mut) extra++;
                        }
                    }
                    System.out.printf("  hold %d+%d apart=%b: tip worst back %.3f (first trusted tick %d), noguardtrust worst back %.3f (first %d), extra trusted samples %d, limit %.3f%n",
                            h[0], h[1], apart, worstTip, firstTipTick, worstMut, firstMutTick, extra, prompt + 2 * SPEED);
                }
            }
        }
        System.out.println("failures " + failures);
    }
}
