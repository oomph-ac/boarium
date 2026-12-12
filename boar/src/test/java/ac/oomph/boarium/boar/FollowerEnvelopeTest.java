package ac.oomph.boarium.boar;

import ac.boar.anticheat.prediction.vehicle.FollowerEnvelope;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.LongFunction;

import static org.junit.jupiter.api.Assertions.assertTrue;

class FollowerEnvelopeTest {
    private static final long MS = 1_000_000L;
    private static final float SLACK = 1.0E-3F;

    // The server sends these moves of a vehicle on this path, the client gets each at once and answers 1 ms later, and both tick every 50 ms
    // with the client's "now" known to 5 ms. Fails when the client shows the vehicle outside the envelope's set at a tick up to checkUntilMs.
    private static void assertHoldsTheClient(final long[] sendsMs, final LongFunction<float[]> path, final long checkFromMs, final long checkUntilMs) {
        final float[] spawn = path.apply(0);
        final FollowerEnvelope envelope = new FollowerEnvelope(0, spawn[0], spawn[1], spawn[2], 0);
        final ClientPredictedMovement client = new ClientPredictedMovement(spawn);
        int next = 0;
        for (long t = 10; t <= checkUntilMs; t += 50) {
            while (next < sendsMs.length && sendsMs[next] < t) {
                final float[] move = path.apply(sendsMs[next]);
                envelope.addMove(sendsMs[next] * MS, (sendsMs[next] + 1) * MS, move[0], move[1], move[2], 0, false);
                client.add(sendsMs[next] * MS, move, false);
                next++;
            }
            client.tick(t * MS);
            envelope.tick((t - 5) * MS, (t + 5) * MS);
            if (t >= checkFromMs) {
                final float[] shown = client.position();
                final float excess = envelope.shownSet().excess(shown[0], shown[1], shown[2], SLACK);
                assertTrue(excess <= 0, "at " + t + " ms the client is " + excess + " blocks outside " + envelope.shownSet());
            }
        }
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
}
