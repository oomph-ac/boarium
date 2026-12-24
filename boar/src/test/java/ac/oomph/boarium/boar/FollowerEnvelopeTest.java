package ac.oomph.boarium.boar;

import ac.boar.anticheat.prediction.vehicle.FollowerEnvelope;
import ac.boar.anticheat.prediction.vehicle.PositionSet;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.LongFunction;
import java.util.stream.LongStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FollowerEnvelopeTest {
    private static final long MS = 1_000_000L;
    private static final float SLACK = 1.0E-3F;

    // The server sends these moves of a vehicle on this path, the client gets each at once and answers 1 ms later, and both tick every 50 ms
    // with the client's "now" known to 5 ms. Fails when the client shows the vehicle outside the envelope's set at a tick up to checkUntilMs.
    private static void assertHoldsTheClient(final long[] sendsMs, final LongFunction<float[]> path, final long checkFromMs, final long checkUntilMs) {
        assertHoldsTheClient(sendsMs, path, false, checkFromMs, checkUntilMs);
    }

    private static void assertHoldsTheClient(final long[] sendsMs, final LongFunction<float[]> path, final boolean onGround, final long checkFromMs,
            final long checkUntilMs) {
        final float excess = worstExcess(sendsMs, path, onGround, checkFromMs, checkUntilMs);
        assertTrue(excess <= 0, "the client is " + excess + " blocks outside the set");
    }

    // The most the client is outside the envelope's set at a tick from checkFromMs to checkUntilMs.
    private static float worstExcess(final long[] sendsMs, final LongFunction<float[]> path, final boolean onGround, final long checkFromMs,
            final long checkUntilMs) {
        float worst = Float.NEGATIVE_INFINITY;
        final float[] spawn = path.apply(0);
        final FollowerEnvelope envelope = new FollowerEnvelope(0, spawn[0], spawn[1], spawn[2], 0, false);
        final ClientPredictedMovement client = new ClientPredictedMovement(spawn);
        int next = 0;
        for (long t = 10; t <= checkUntilMs; t += 50) {
            while (next < sendsMs.length && sendsMs[next] < t) {
                final float[] move = path.apply(sendsMs[next]);
                envelope.addMove(sendsMs[next] * MS, sendsMs[next] * MS, (sendsMs[next] + 1) * MS, move[0], move[1], move[2], 0, onGround);
                client.add(sendsMs[next] * MS, move, onGround);
                next++;
            }
            client.tick(t * MS);
            envelope.tick((t - 5) * MS, (t + 5) * MS);
            if (t >= checkFromMs) {
                final float[] shown = client.position();
                worst = Math.max(worst, envelope.shownSet().excess(shown[0], shown[1], shown[2], SLACK));
            }
        }
        return worst;
    }

    private static long[] sends(final long... sendsMs) {
        return sendsMs;
    }

    private static long[] every50Ms(final long[] start, final long fromMs, final long untilMs) {
        final List<Long> sends = new ArrayList<>();
        for (final long send : start) {
            sends.add(send);
        }
        for (long t = fromMs; t <= untilMs; t += 50) {
            sends.add(t);
        }
        return sends.stream().mapToLong(Long::longValue).toArray();
    }

    // Moves 400 ms apart, then 50 ms apart. The client restarts its blend of the time between moves only when that time changes
    // (PredictedMovementSystem::_updateRuntimeData 104bad5bc), so at 910 ms it still blends down from 400 ms and looks up 334 ms back.
    @Test
    void followsTheClientsBlendWhenTheTimeBetweenMovesDropsAndStays() {
        assertHoldsTheClient(every50Ms(sends(0, 400, 800), 850, 1500), t -> new float[]{0.005F * t, 64, 0}, 410, 1500);
    }

    // The moves stop. With no entry after the lower one, the client picks the first two entries it holds, and nothing once it holds one
    // (tickNextPosition 1048000c8), so it reaches the last entry a few ticks later and stays there.
    @Test
    void settlesOnTheLastEntryAsFastAsTheClient() {
        assertHoldsTheClient(every50Ms(sends(), 0, 1000), t -> new float[]{0.02F * Math.min(t, 1000), 64, 0}, 160, 1600);
    }

    // The same on the ground. The target is then the upper entry itself, and each pick reaches it and drops the lower entry, so the client holds only the
    // last entry soon after its lookup passes it, and picks nothing more.
    @Test
    void settlesOnTheLastEntryOnTheGroundAsFastAsTheClient() {
        assertHoldsTheClient(every50Ms(sends(), 0, 1000), t -> new float[]{0.02F * Math.min(t, 1000), 64, 0}, true, 160, 1600);
    }

    // Moves 200 ms apart stop for 550 ms and start again. The client settled on the entries it holds, and the first new move makes it pick the first two
    // of them, behind where it rested, and the set holds it there.
    @Test
    void holdsTheClientWhenMovesStartAgainAfterAPause() {
        final long[] sendsMs = LongStream.concat(LongStream.rangeClosed(0, 5).map(i -> 200 * i), LongStream.rangeClosed(0, 7).map(i -> 1550 + 200 * i)).toArray();
        assertHoldsTheClient(sendsMs, t -> new float[]{0.0043F * (t <= 1000 ? t : t - 550), 64, 0}, 160, 3200);
    }

    // A known gap. A hovering actor, moves 100 ms apart, then 300 ms later a jump of 10 blocks. The longer time between moves takes the lookup back to the
    // stamp of the entry the client dropped, so it picks the two entries it holds as a pair with a step below 0, and shows the actor behind the last one,
    // away from the jump and outside the set, here by about a block.
    @Test
    void canLoseTheClientWhenItPicksTheTwoEntriesItHoldsBackwards() {
        final long[] sendsMs = LongStream.concat(LongStream.rangeClosed(0, 10).map(i -> 100 * i), LongStream.of(1300)).toArray();
        final float excess = worstExcess(sendsMs, t -> new float[]{0.0002F * Math.min(t, 1000) + (t >= 1300 ? 10 : 0), 70, 0}, false, 160, 2500);
        assertTrue(excess > 0 && excess < 1.25F, "the client is " + excess + " blocks outside the set");
    }

    // On the ground, moves 50 ms apart, then 300 ms apart. The client reaches each entry and drops the one before. When the next move comes, the longer time
    // between moves takes its lookup back to the stamp of the entry it dropped, so it finds no lower entry and keeps its target.
    @Test
    void holdsTheClientOnTheGroundWhenTheLookupFallsBackAfterAGap() {
        final long[] sendsMs = LongStream.concat(LongStream.of(every50Ms(sends(), 0, 1000)), LongStream.of(1300, 1600, 1900, 2200)).toArray();
        assertHoldsTheClient(sendsMs, t -> new float[]{0.02F * Math.min(t, 2200), 64, 0}, true, 160, 2800);
    }

    // Moves in bursts of 4, 1 ms apart, every 400 ms, 100 ms of the path apart, in the air and on the ground. Past the last entry the client takes the
    // first entry it holds and the next one every tick (tickNextPosition 10480016c), so it walks on one entry a tick through each burst.
    @Test
    void holdsTheClientAsItWalksThroughBurstsOf4() {
        final long[] sendsMs = LongStream.range(0, 40).map(i -> i / 4 * 400 + i % 4).toArray();
        final LongFunction<float[]> path = t -> new float[]{0.0043F * (t / 400 * 400 + t % 400 * 100), 70, 0};
        assertHoldsTheClient(sendsMs, path, false, 160, 4200);
        assertHoldsTheClient(sendsMs, path, true, 160, 4200);
    }

    // A path that turns back stays within its points: the mob goes 1 block along x and comes back, while it walks along z.
    @Test
    void aPathThatTurnsBackStaysWithinItsPoints() {
        final PositionSet set = PositionSet.path(List.of(new float[]{0, 64, 0}, new float[]{1, 64, 1}, new float[]{0, 64, 2}));
        assertTrue(set.minX() >= -SLACK && set.maxX() <= 1 + SLACK && set.minZ() >= -SLACK && set.maxZ() <= 2 + SLACK, set.toString());
        assertTrue(set.excess(0.5F, 64, 1, SLACK) <= 0 && set.excess(0, 64, 2, SLACK) <= 0, set.toString());
    }

    // A vehicle's envelope, with each move's stamp known to 100 ms and the client's now to 100 ms: while moves keep coming 50 ms apart, the set stays about
    // as long as the walk of those windows, and does not keep the side target of every tick past the last entry.
    @Test
    void theSetOfAVehicleThatKeepsMovingStaysShort() {
        final FollowerEnvelope envelope = new FollowerEnvelope(0, 0, 64, 0, 0, false);
        long sent = 10 * MS;
        for (long now = 50 * MS; now < 8000 * MS; now += 50 * MS) {
            while (sent <= now - 100 * MS) {
                envelope.addMove(sent, sent, sent + 100 * MS, 0.215F * sent / (50 * MS), 64, 0, 0, true);
                sent += 50 * MS;
            }
            envelope.tick(now - 100 * MS, now);
            final PositionSet set = envelope.shownSet();
            assertTrue(now < 2000 * MS || set.maxX() - set.minX() <= 2, now / MS + " ms: " + set);
        }
    }

    // The same with a motion entry after each move, as SetActorMotion and MotionPredictionHints add one (LegacyClientNetworkHandler::handle 0x1030d826c,
    // 0x1030d870c), so two entries a tick.
    @Test
    void theSetOfAVehicleWithAMotionAfterEachMoveStaysShort() {
        final FollowerEnvelope envelope = new FollowerEnvelope(0, 0, 64, 0, 0, false);
        long sent = 10 * MS;
        for (long now = 50 * MS; now < 8000 * MS; now += 50 * MS) {
            while (sent <= now - 100 * MS) {
                envelope.addMove(sent, sent, sent + 100 * MS, 0.215F * sent / (50 * MS), 64, 0, 0, true);
                envelope.addMotion(sent, sent, sent + 100 * MS, true);
                sent += 50 * MS;
            }
            envelope.tick(now - 100 * MS, now);
            final PositionSet set = envelope.shownSet();
            assertTrue(now < 2000 * MS || set.maxX() - set.minX() <= 3, now / MS + " ms: " + set);
        }
    }

    // A vehicle at 8 blocks a second, moves 50 ms apart and a motion entry with every 8th, with answers held 500 ms, so each stamp and the client's now are
    // known to 500 ms: the set stays near the walk of those windows and does not take in all 64 entries kept (22.8 blocks).
    @Test
    void theSetOfAVehicleWithMotionsStaysShortWithAnswersHeld500Ms() {
        final FollowerEnvelope envelope = new FollowerEnvelope(0, 0, 64, 0, 0, false);
        long sent = 10 * MS;
        int moves = 0;
        float longest = 0;
        for (long now = 50 * MS; now <= 40000 * MS; now += 50 * MS) {
            while (sent + 500 * MS <= now) {
                envelope.addMove(sent, sent, sent + 500 * MS, 0.4F * sent / (50 * MS), 64, 0, 0, true);
                if (moves++ % 8 == 0) {
                    envelope.addMotion(sent, sent, sent + 500 * MS, true);
                }
                sent += 50 * MS;
            }
            envelope.tick(now - 500 * MS, now);
            final PositionSet set = envelope.shownSet();
            if (now > 2000 * MS) {
                longest = Math.max(longest, set.maxX() - set.minX());
            }
        }
        assertTrue(longest <= 14, "longest " + longest);
    }

    // A vehicle at 8 blocks a second, a move and a motion every 50 ms, answers held 1.6 s: the set reaches back over the whole path kept, and checks do not trust it while it does.
    @Test
    void theSetIsNotTrustedWhileItReachesBackOverEveryEntryKept() {
        final FollowerEnvelope envelope = new FollowerEnvelope(0, 0, 64, 0, 0, false);
        long sent = 10 * MS;
        float longestTrusted = 0, longest = 0;
        for (long now = 50 * MS; now <= 40000 * MS; now += 50 * MS) {
            while (sent + 1600 * MS <= now) {
                envelope.addMove(sent, sent, sent + 1600 * MS, 0.4F * sent / (50 * MS), 64, 0, 0, true);
                envelope.addMotion(sent, sent, sent + 1600 * MS, true);
                sent += 50 * MS;
            }
            envelope.tick(now - 1600 * MS, now);
            final PositionSet set = envelope.shownSet();
            longest = Math.max(longest, set.maxX() - set.minX());
            if (envelope.trusted()) {
                longestTrusted = Math.max(longestTrusted, set.maxX() - set.minX());
            }
        }
        assertTrue(longest > 100, "longest " + longest);
        assertTrue(longestTrusted <= 8, "longest trusted " + longestTrusted);
    }

    // The same vehicle with answers held 1.6 s until 20 s, then answered in 50 ms: the set stays wide for a while after the release, and checks do not trust it then.
    @Test
    void theSetIsNotTrustedWhileItIsStillWideAfterHeldAnswersCome() {
        final FollowerEnvelope envelope = new FollowerEnvelope(0, 0, 64, 0, 0, false);
        long sent = 10 * MS, lastReply = 0, lower = Long.MIN_VALUE;
        float longestTrusted = 0, longestAfter = 0;
        for (long now = 50 * MS; now <= 40000 * MS; now += 50 * MS) {
            while (true) {
                final long reply = Math.max(lastReply, sent + (sent < 20000 * MS ? 1600 : 50) * MS);
                if (reply > now) {
                    break;
                }
                envelope.addMove(sent, sent, reply, 0.4F * sent / (50 * MS), 64, 0, 0, true);
                envelope.addMotion(sent, sent, reply, true);
                lower = sent;
                lastReply = reply;
                sent += 50 * MS;
            }
            envelope.tick(lower, now);
            final PositionSet set = envelope.shownSet();
            if (now > 21600 * MS) {
                longestAfter = Math.max(longestAfter, set.maxX() - set.minX());
            }
            if (envelope.trusted()) {
                longestTrusted = Math.max(longestTrusted, set.maxX() - set.minX());
            }
        }
        assertTrue(longestAfter > 100, "longest after the release " + longestAfter);
        assertTrue(longestTrusted <= 8, "longest trusted " + longestTrusted);
    }

    // A boat the player drove until 5 s, at rest after it, latency answers in 200 ms: the set after the exit is the pose the client had, and checks trust it.
    @Test
    void theSetOfABoatJustLeftIsTrusted() {
        final FollowerEnvelope envelope = new FollowerEnvelope(0, 0, 64, 0, 0, false);
        int untrusted = 0;
        for (long now = 50 * MS; now <= 8000 * MS; now += 50 * MS) {
            final long lower = now >= 250 * MS ? (now - 200 * MS) / (50 * MS) * 50 * MS : Long.MIN_VALUE;
            if (now < 5000 * MS) {
                envelope.reset(lower == Long.MIN_VALUE ? now : lower, now, 0, 64, 0, 0);
                continue;
            }
            if (now == 5000 * MS) {
                envelope.resumeRemoteTick(lower, now, new float[]{0, 64, 0, 0}, new float[]{0, 64, 0, 0}, false, null, 0);
            } else {
                envelope.tick(lower, now);
            }
            if (!envelope.trusted()) {
                untrusted++;
            }
        }
        assertEquals(0, untrusted);
    }

    // A horse through Geyser at 8 blocks a second, a move every 150 ms, answers held 9 s from its spawn: the set reaches back to the spawn place, and checks do not trust it while it does.
    @Test
    void aNewHistoryWithHeldAnswersIsNotTrustedWhileItReachesBackToItsStart() {
        final FollowerEnvelope envelope = new FollowerEnvelope(0, 0, 64, 0, 0, false);
        long sent = 10 * MS;
        float longestTrusted = 0, longest = 0;
        for (long now = 50 * MS; now <= 20000 * MS; now += 50 * MS) {
            while (sent + 9000 * MS <= now) {
                envelope.addMove(sent, sent, sent + 9000 * MS, 0.4F * sent / (50 * MS), 64, 0, 0, true);
                sent += 150 * MS;
            }
            envelope.tick(now - 9000 * MS >= 10 * MS ? (now - 9010 * MS) / (50 * MS) * 50 * MS + 10 * MS : Long.MIN_VALUE, now);
            final PositionSet set = envelope.shownSet();
            longest = Math.max(longest, set.maxX() - set.minX());
            if (envelope.trusted()) {
                longestTrusted = Math.max(longestTrusted, set.maxX() - set.minX());
            }
        }
        assertTrue(longest > 50, "longest " + longest);
        assertTrue(longestTrusted <= 16, "longest trusted " + longestTrusted);
    }

    // The same horse with answers in 100, 400, 800 or 1200 ms and a move every 50, 150 or 500 ms: the set is trusted once its first moves came.
    @Test
    void aNewHistoryWithPromptAnswersStaysTrusted() {
        for (final long rtt : new long[]{100, 400, 800, 1200}) {
            for (final long every : new long[]{50, 150, 500}) {
                final FollowerEnvelope envelope = new FollowerEnvelope(0, 0, 64, 0, 0, false);
                long sent = 10 * MS;
                int untrusted = 0;
                for (long now = 50 * MS; now <= 20000 * MS; now += 50 * MS) {
                    while (sent + rtt * MS <= now) {
                        envelope.addMove(sent, sent, sent + rtt * MS, 0.4F * sent / (50 * MS), 64, 0, 0, true);
                        sent += every * MS;
                    }
                    envelope.tick(now - rtt * MS >= 10 * MS ? (now - (rtt + 10) * MS) / (50 * MS) * 50 * MS + 10 * MS : Long.MIN_VALUE, now);
                    if (now >= (2 * rtt + 300) * MS && !envelope.trusted()) {
                        untrusted++;
                    }
                }
                assertEquals(0, untrusted, "rtt " + rtt + ", a move every " + every + " ms");
            }
        }
    }

    // A boat the player left at rest in a quiet world, answers in 800 ms: Boar sends a latency packet only when none waits, so the newest answered one is up to two round trips old. Checks trust the set.
    @Test
    void theSetOfABoatLeftInAQuietWorldIsTrusted() {
        final FollowerEnvelope envelope = new FollowerEnvelope(0, 0, 64, 0, 0, false);
        long waiting = -1, answered = Long.MIN_VALUE;
        int untrusted = 0;
        for (long now = 50 * MS; now <= 15000 * MS; now += 50 * MS) {
            if (waiting >= 0 && waiting + 800 * MS <= now) {
                answered = waiting;
                waiting = -1;
            }
            if (waiting < 0) {
                waiting = now;
            }
            if (now < 5000 * MS) {
                envelope.reset(answered == Long.MIN_VALUE ? now : answered, now, 0, 64, 0, 0);
                continue;
            }
            if (now == 5000 * MS) {
                envelope.resumeRemoteTick(answered, now, new float[]{0, 64, 0, 0}, new float[]{0, 64, 0, 0}, false, null, 0);
            } else {
                envelope.tick(answered, now);
            }
            if (!envelope.trusted()) {
                untrusted++;
            }
        }
        assertEquals(0, untrusted);
    }

    // A vehicle at 8 blocks a second with prompt answers, a move and a motion every 50 ms: the set is trusted from the tick its second move comes. On the tick its first move and motion come, a lookup before both is not trusted.
    @Test
    void theSetOfAVehicleWithPromptAnswersStaysTrusted() {
        final FollowerEnvelope envelope = new FollowerEnvelope(0, 0, 64, 0, 0, false);
        long sent = 10 * MS;
        int untrusted = 0;
        for (long now = 50 * MS; now <= 40000 * MS; now += 50 * MS) {
            while (sent + 100 * MS <= now) {
                envelope.addMove(sent, sent, sent + 100 * MS, 0.4F * sent / (50 * MS), 64, 0, 0, true);
                envelope.addMotion(sent, sent, sent + 100 * MS, true);
                sent += 50 * MS;
            }
            envelope.tick(now - 100 * MS, now);
            if (now >= 200 * MS && !envelope.trusted()) {
                untrusted++;
            }
        }
        assertEquals(0, untrusted);
    }
}
