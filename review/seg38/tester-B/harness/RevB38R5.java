package ac.oomph.boarium.session;

import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.junit.jupiter.api.Test;

// Reviewer B, segment 38 round 5: hits just past where a mob stopped (both modes), and far hits among many attacks of one input.
abstract class RevB38R5 extends RevB38Base {
    // Walks along x at this z from x0 to x1 at speed v from t0, then stands.
    static MobPath walkStop(float x0, float x1, float z, float v, double t0) {
        double len = Math.abs(x1 - x0), dir = Math.signum(x1 - x0);
        return t -> {
            double d = Math.min(len, Math.max(0, (t - t0) * v));
            return new float[]{(float) (x0 + dir * d), 0, z, 1};
        };
    }

    // Paces along x at this z between x0 and x1 at speed v from t0: walk, stand standS, walk back, stand standS, and so on.
    static MobPath pacing(float x0, float x1, float z, float v, double t0, double standS) {
        double len = Math.abs(x1 - x0), walk = len / v, leg = walk + standS;
        return t -> {
            double u = Math.max(0, t - t0);
            long n = (long) Math.floor(u / leg);
            double in = u - n * leg, d = Math.min(len, in * v);
            double x = n % 2 == 0 ? x0 + Math.signum(x1 - x0) * d : x1 - Math.signum(x1 - x0) * d;
            return new float[]{(float) x, 0, z, 1};
        };
    }

    // Walks along x from x0 at speed v from t0: walkS walking, then pauseS standing, again and again, until it has walked totalWalkS; then it stands.
    static MobPath pauses(float x0, float z, float v, double t0, double walkS, double pauseS, double totalWalkS) {
        return t -> {
            double u = Math.max(0, t - t0), cycle = walkS + pauseS;
            long n = (long) Math.floor(u / cycle);
            double walked = Math.min(totalWalkS, n * walkS + Math.min(walkS, u - n * cycle));
            return new float[]{(float) (x0 + v * walked), 0, z, 1};
        };
    }

    // Walks along x from x0 at speed v from t0 until tEnd; at each knock time it is pushed 1.5 blocks further along x over 0.5 s, up to 0.9 high,
    // off the ground.
    static MobPath knock(float x0, float z, float v, double t0, double tEnd, double... knocks) {
        return t -> {
            double x = x0 + v * Math.max(0, Math.min(t, tEnd) - t0), y = 0;
            boolean ground = true;
            for (double k : knocks) {
                if (t >= k) {
                    double u = Math.min(0.5, t - k);
                    x += 1.5 * (1 - Math.pow(0.002, u)) / (1 - Math.pow(0.002, 0.5));
                    if (t - k < 0.5) {
                        y = 0.9 * Math.sin(Math.PI * (t - k) / 0.5);
                        ground = false;
                    }
                }
            }
            return new float[]{(float) x, (float) y, z, ground ? 1 : 0};
        };
    }

    // ---- hits just past where the mob stopped ----
    Scn ahead(String name, long gapMs, float d) {
        Scn s = new Scn(name);
        s.aim = Aim.AHEAD;
        s.aheadDist = d;
        s.gapsMs = new long[]{gapMs};
        s.skipSame = true;
        s.path = pacing(-1.6F, 1.6F, 1.6F, 2.2F, 1.0, 1.5);
        s.seconds = 10;
        return s;
    }

    @Test void a01() throws Exception { this.run(ahead("ahead0.3+gap50", 50, 0.3F)); }
    @Test void a02() throws Exception { this.run(ahead("ahead0.6+gap50", 50, 0.6F)); }
    @Test void a03() throws Exception { this.run(ahead("ahead1.0+gap50", 50, 1.0F)); }
    @Test void a04() throws Exception { this.run(ahead("ahead0.3+gap200", 200, 0.3F)); }
    @Test void a05() throws Exception { this.run(ahead("ahead0.6+gap200", 200, 0.6F)); }
    @Test void a06() throws Exception { this.run(ahead("ahead1.0+gap200", 200, 1.0F)); }
    @Test void a07() throws Exception { this.run(ahead("ahead0.3+gap400", 400, 0.3F)); }
    @Test void a08() throws Exception { this.run(ahead("ahead0.6+gap400", 400, 0.6F)); }
    @Test void a09() throws Exception { this.run(ahead("ahead1.0+gap400", 400, 1.0F)); }

    // ---- far hits among many attacks of one input ----
    Scn spam(int n, float far, boolean lookFar) {
        Scn s = new Scn("spam" + n + "+far" + far + (lookFar ? "+lookFar" : "+lookNear"));
        s.aim = Aim.PREV;
        s.path = circle(2.4F, 2.2F);
        s.spamN = n;
        s.spamFar = far;
        s.spamLookFar = lookFar;
        s.seconds = 4;
        return s;
    }

    @Test void s01() throws Exception { this.run(spam(3, 8F, true)); }
    @Test void s02() throws Exception { this.run(spam(5, 8F, true)); }
    @Test void s03() throws Exception { this.run(spam(10, 8F, true)); }
    @Test void s04() throws Exception { this.run(spam(3, 4.5F, true)); }
    @Test void s05() throws Exception { this.run(spam(5, 4.5F, true)); }
    @Test void s06() throws Exception { this.run(spam(10, 4.5F, true)); }
    @Test void s07() throws Exception { this.run(spam(3, 8F, false)); }
    @Test void s08() throws Exception { this.run(spam(5, 8F, false)); }
    @Test void s09() throws Exception { this.run(spam(10, 8F, false)); }
    @Test void s10() throws Exception { this.run(spam(3, 4.5F, false)); }
    @Test void s11() throws Exception { this.run(spam(5, 4.5F, false)); }
    @Test void s12() throws Exception { this.run(spam(10, 4.5F, false)); }
}

class RevB38R5V2225OnTest extends RevB38R5 {
    @Override BedrockCodec codec() { return Bedrock_v2225.CODEC; }
    @Override boolean off() { return false; }
}

class RevB38R5V2225OffTest extends RevB38R5 {
    @Override BedrockCodec codec() { return Bedrock_v2225.CODEC; }
    @Override boolean off() { return true; }
}
