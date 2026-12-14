package ac.oomph.boarium.boar;
import ac.boar.anticheat.prediction.vehicle.FollowerEnvelope;
import java.util.function.LongFunction;
import java.util.stream.LongStream;
public class Dbg {
    public static void main(String[] a) {
        final long MS = 1_000_000L;
        final boolean onGround = a.length > 0 && a[0].equals("g");
        final long[] sendsMs = LongStream.range(0, 40).map(i -> i / 4 * 400 + i % 4).toArray();
        final LongFunction<float[]> path = t -> new float[]{0.0043F * (t / 400 * 400 + t % 400 * 100), 70, 0};
        final float[] spawn = path.apply(0);
        final FollowerEnvelope envelope = new FollowerEnvelope(0, spawn[0], spawn[1], spawn[2], 0, false);
        final ClientPredictedMovement client = new ClientPredictedMovement(spawn);
        int next = 0;
        for (long t = 10; t <= 4200; t += 50) {
            StringBuilder added = new StringBuilder();
            while (next < sendsMs.length && sendsMs[next] < t) {
                final float[] move = path.apply(sendsMs[next]);
                envelope.addMove(sendsMs[next] * MS, sendsMs[next] * MS, (sendsMs[next] + 1) * MS, move[0], move[1], move[2], 0, onGround);
                client.add(sendsMs[next] * MS, move, onGround);
                added.append(" +").append(sendsMs[next]).append("@").append(move[0]);
                next++;
            }
            client.tick(t * MS);
            envelope.tick((t - 5) * MS, (t + 5) * MS);
            final float[] shown = client.position();
            float ex = envelope.shownSet().excess(shown[0], shown[1], shown[2], 1e-3F);
            if (ex > 0 || t < 700) System.out.println("t=" + t + " client=" + shown[0] + " set=[" + envelope.shownSet().minX() + "," + envelope.shownSet().maxX() + "] ex=" + ex + added);
        }
    }
}
