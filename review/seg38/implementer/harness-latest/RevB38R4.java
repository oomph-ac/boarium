package ac.oomph.boarium.session;

import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.cloudburstmc.protocol.bedrock.codec.v975.Bedrock_v975;
import org.junit.jupiter.api.Test;

// Reviewer B, segment 38 round 4: the miss report's off-ground gate (honest mobs off the ground, ghosts, first moves; far cheats on hopping mobs),
// and the jump guard (fast honest actors; glides split over moves).
abstract class RevB38R4 extends RevB38Base {
    // A circle at this height, bobbing 0.3 up and down, never on the ground.
    static MobPath hover(float radius, float speed) {
        MobPath c = circle(radius, speed);
        return t -> {
            float[] p = c.at(t);
            p[1] = 0.8F + 0.3F * (float) Math.sin(2 * Math.PI * t / 1.3);
            p[3] = 0;
            return p;
        };
    }

    // A circle; every 2 s a jump to 1.5 blocks, a 0.7 s hover there, and the fall; on the ground the rest.
    static MobPath jumpHover(float radius, float speed) {
        MobPath c = circle(radius, speed);
        return t -> {
            float[] p = c.at(t);
            double u = t % 2.0;
            double y = u < 0.3 ? 1.5 * u / 0.3 : u < 1.0 ? 1.5 : u < 1.3 ? 1.5 * (1.3 - u) / 0.3 : 0;
            p[1] = (float) y;
            p[3] = u < 1.3 ? 0 : 1;
            return p;
        };
    }

    // A circle; once every 2 s a hop of 1 block, 0.4 s off the ground.
    static MobPath hop2s(float radius, float speed) {
        MobPath c = circle(radius, speed);
        return t -> {
            float[] p = c.at(t);
            double u = (t % 2.0) / 0.4;
            if (u < 1) {
                p[1] = (float) (4 * u * (1 - u));
                p[3] = 0;
            }
            return p;
        };
    }

    // Moves 200 ms apart on a slow circle of 2.6 (at 0.8 up, or on the ground); every 3.45 s a 650 ms pause, then a teleport this far straight out,
    // 5 moves there, and back. Gaps: ghostGaps().
    static MobPath ghost(float out, boolean ground) {
        MobPath c = circle(2.6F, 1.0F);
        return t -> {
            float[] p = c.at(t);
            double phase = (t * 1000.0) % 3450.0;
            if (phase >= 2300 && phase < 3400) {
                float k = (2.6F + out) / 2.6F;
                p[0] *= k;
                p[2] *= k;
            }
            p[1] = ground ? 0 : 0.8F;
            p[3] = ground ? 1 : 0;
            return p;
        };
    }

    static long[] ghostGaps() {
        return new long[]{200, 200, 200, 200, 200, 200, 200, 200, 200, 650, 200, 200, 200, 200, 200};
    }

    // Walks a circle of 2.6; every 2 s it is launched straight out at v blocks a tick, slowing by 20% a tick, up and off the ground for 0.4 s,
    // then walks back over 1.5 s.
    static MobPath launched(float v) {
        return t -> {
            double a = 2.2 * t / 2.6;
            double u = t % 2.0;
            double rate = 20 * Math.log(1.25), outMax = v * 20 / rate;
            double out = t < 2.0 ? 0 : u < 0.5 ? v * 20 / rate * (1 - Math.exp(-rate * u)) : outMax * (1 - Math.exp(-rate * 0.5)) * Math.max(0, 1 - (u - 0.5) / 1.5);
            double r = 2.6 + out;
            boolean air = t >= 2.0 && u < 0.4;
            return new float[]{(float) (r * Math.cos(a)), air ? (float) (0.6 * Math.sin(Math.PI * u / 0.4)) : 0, (float) (r * Math.sin(a)), air ? 0 : 1};
        };
    }

    // Straight back and forth past the player at this speed (blocks a tick), 2 blocks to the side, 12 blocks each way. air: never on the ground.
    static MobPath pacing(float v, boolean air) {
        return t -> {
            double span = 24, d = (v * 20 * t) % (2 * span);
            double z = d < span ? -12 + d : 12 - (d - span);
            return new float[]{2.0F, air ? 1.0F : 0, (float) z, air ? 0 : 1};
        };
    }

    // A line 6.3 blocks from the player at 45 degrees to the axes, walked back and forth 8 blocks each way.
    static MobPath diagonal(float distance, float speed, boolean hop) {
        return t -> {
            double span = 16, d = (speed * t) % (2 * span);
            double s = d < span ? -8 + d : 8 - (d - span);
            double r = Math.sqrt(0.5);
            float x = (float) (distance * r + s * r), z = (float) (-distance * r + s * r);
            float[] p = {x, 0, z, 1};
            double u = (t % 2.0) / 0.4;
            if (hop && u < 1) {
                p[1] = (float) (4 * u * (1 - u));
                p[3] = 0;
            }
            return p;
        };
    }

    // quarterTeleporting with each quarter jump spread over this many moves (50 ms apart).
    static MobPath quarterSplit(float radius, float speed, int pieces) {
        return t -> {
            double jumps = Math.floor(t / 2.0);
            double frac = jumps < 1 ? 0 : Math.min(1.0, (t % 2.0) / (pieces * 0.05) + 1e-6);
            double a = speed * t / radius + Math.PI / 2 * (jumps < 1 ? 0 : jumps - 1 + frac);
            return new float[]{(float) (radius * Math.cos(a)), 0, (float) (radius * Math.sin(a)), 1};
        };
    }

    Scn honest(String name) {
        Scn s = new Scn(name);
        s.aim = Aim.PREV;
        return s;
    }

    Scn far(String name, float over, float band) {
        Scn s = new Scn(name);
        s.aim = Aim.FAR;
        s.aimParam = over;
        s.farBand = band;
        return s;
    }

    Scn probe(String name, MobPath path, long gap, String mob) {
        Scn s = honest(name);
        s.path = path;
        s.gapsMs = new long[]{gap};
        s.mob = mob;
        s.probe = true;
        s.seconds = 8;
        return s;
    }

    // ---- 2. honest, off the ground: never a MISSBOUND flag ----
    @Test void m01_hover() throws Exception { Scn s = honest("hover"); s.path = hover(3.4F, 2.2F); this.run(s); }
    @Test void m02_hoverGap200() throws Exception { Scn s = honest("hover+gap200"); s.path = hover(3.4F, 2.2F); s.gapsMs = new long[]{200}; this.run(s); }
    @Test void m03_jumpHover() throws Exception { Scn s = honest("jumpHover"); s.path = jumpHover(3.4F, 2.2F); s.seconds = 8; this.run(s); }
    @Test void m04_jumpHoverGap200() throws Exception { Scn s = honest("jumpHover+gap200"); s.path = jumpHover(3.4F, 2.2F); s.gapsMs = new long[]{200}; s.seconds = 8; this.run(s); }
    @Test void m05_hopShown() throws Exception { Scn s = honest("hop2s+shown"); s.aim = Aim.SHOWN; s.path = hop2s(3.4F, 2.2F); s.seconds = 8; this.run(s); }
    @Test void m06_knockedGap200() throws Exception { Scn s = honest("knocked+gap200"); s.path = knocked(2.6F, 2.2F); s.gapsMs = new long[]{200}; s.motionAt = new double[]{1.0, 3.0, 5.0}; this.run(s); }
    @Test void m07_knockedDj100() throws Exception { Scn s = honest("knocked+dj100"); s.path = knocked(2.6F, 2.2F); s.downJitterMs = 100; s.motionAt = new double[]{1.0, 3.0, 5.0}; this.run(s); }
    @Test void m08_launched() throws Exception { Scn s = honest("launched1.2"); s.path = launched(1.2F); s.seconds = 8; this.run(s); }
    // ghosts: a pause, then a teleport out of reach
    @Test void m09_ghost10() throws Exception { Scn s = honest("ghost10hover"); s.path = ghost(10F, false); s.gapsMs = ghostGaps(); s.seconds = 10; this.run(s); }
    @Test void m10_ghost14() throws Exception { Scn s = honest("ghost14hover"); s.path = ghost(14F, false); s.gapsMs = ghostGaps(); s.seconds = 10; this.run(s); }
    @Test void m11_ghost14shown() throws Exception { Scn s = honest("ghost14hover+shown"); s.aim = Aim.SHOWN; s.path = ghost(14F, false); s.gapsMs = ghostGaps(); s.seconds = 10; this.run(s); }
    @Test void m12_ghost10ground() throws Exception { Scn s = honest("ghost10ground"); s.path = ghost(10F, true); s.gapsMs = ghostGaps(); s.seconds = 10; this.run(s); }
    @Test void m13_ghost14ground() throws Exception { Scn s = honest("ghost14ground"); s.path = ghost(14F, true); s.gapsMs = ghostGaps(); s.seconds = 10; this.run(s); }
    @Test void m14_ghost14groundDj100() throws Exception { Scn s = honest("ghost14ground+dj100"); s.path = ghost(14F, true); s.gapsMs = ghostGaps(); s.downJitterMs = 100; s.seconds = 10; this.run(s); }
    @Test void m15_ghost14hoverDj100() throws Exception { Scn s = honest("ghost14hover+dj100"); s.path = ghost(14F, false); s.gapsMs = ghostGaps(); s.downJitterMs = 100; s.seconds = 10; this.run(s); }
    @Test void m16_ghost14groundLat300j200() throws Exception { Scn s = honest("ghost14ground+lat300+j200"); s.path = ghost(14F, true); s.gapsMs = ghostGaps(); s.downMs = 150; s.upMs = 150; s.jitterMs = 200; s.seconds = 10; this.run(s); }
    @Test void m25_ghost14groundTrace() throws Exception { Scn s = honest("ghost14groundTrace"); s.path = ghost(14F, true); s.gapsMs = ghostGaps(); s.seconds = 8; s.trace = true; this.run(s); }
    @Test void m26_ghost14hoverTrace() throws Exception { Scn s = honest("ghost14hoverTrace"); s.path = ghost(14F, false); s.gapsMs = ghostGaps(); s.seconds = 8; s.trace = true; this.run(s); }
    // downlink jitter on and off the ground
    @Test void m17_jumpingDj200() throws Exception { Scn s = honest("jumping+dj200"); s.path = jumping(3.4F, 2.2F); s.downJitterMs = 200; this.run(s); }
    @Test void m18_hopDj200() throws Exception { Scn s = honest("hop2s+dj200"); s.path = hop2s(3.4F, 2.2F); s.downJitterMs = 200; s.seconds = 8; this.run(s); }
    @Test void m19_sprintRadialDj200gap200() throws Exception { Scn s = honest("sprintRadial+gap200+dj200"); s.path = radial(5.6F); s.gapsMs = new long[]{200}; s.downJitterMs = 200; this.run(s); }
    // the first move after the spawn
    @Test void m20_spawnFar() throws Exception {
        // AddActor at 2.6, the first move 10 blocks further out, the walk goes on there; hits while the client still shows the spawn.
        Scn s = honest("spawnThenFar10");
        MobPath c = circle(2.6F, 1.0F);
        s.path = t -> { float[] p = c.at(t); if (t > 0.01) { p[0] *= 12.6F / 2.6F; p[2] *= 12.6F / 2.6F; } return p; };
        s.warmup = 0;
        s.seconds = 3;
        this.run(s);
    }
    @Test void m21_spawnHoverFar() throws Exception {
        Scn s = honest("spawnHoverThenFar10");
        MobPath c = hover(2.6F, 1.0F);
        s.path = t -> { float[] p = c.at(t); if (t > 0.01) { p[0] *= 12.6F / 2.6F; p[2] *= 12.6F / 2.6F; } return p; };
        s.warmup = 0;
        s.seconds = 3;
        this.run(s);
    }
    @Test void m22_spawnGap200() throws Exception { Scn s = honest("justSpawned+gap200"); s.gapsMs = new long[]{200}; s.warmup = 0; s.seconds = 3; this.run(s); }
    @Test void m23_spawnSprintRadial() throws Exception { Scn s = honest("justSpawned+sprintRadial"); s.path = radial(5.6F); s.warmup = 0; s.seconds = 3; this.run(s); }
    @Test void m24_spawnFarIn() throws Exception {
        // AddActor 10 blocks out, then the walk at 2.6: the client glides in from the spawn.
        Scn s = honest("spawnFar10ThenNear");
        MobPath c = circle(2.6F, 1.0F);
        s.path = t -> { float[] p = c.at(t); if (t < 0.01) { p[0] *= 12.6F / 2.6F; p[2] *= 12.6F / 2.6F; } return p; };
        s.warmup = 0;
        s.seconds = 3;
        this.run(s);
    }

    // ---- 2. cheats the miss report must flag ----
    @Test void c01_far8hop() throws Exception { Scn s = far("far8+hop2s", 5.0F, 0.25F); s.path = hop2s(8.3F, 2.2F); s.seconds = 8; this.run(s); }
    @Test void c02_far8hover() throws Exception { Scn s = far("far8+hover", 5.0F, 0.25F); s.path = hover(8.3F, 2.2F); this.run(s); }
    @Test void c03_diag6() throws Exception { Scn s = far("diag6", 3.0F, 1.0F); s.path = diagonal(6.3F, 2.2F, false); s.seconds = 8; this.run(s); }
    @Test void c04_diag6hop() throws Exception { Scn s = far("diag6+hop2s", 3.0F, 1.0F); s.path = diagonal(6.3F, 2.2F, true); s.seconds = 8; this.run(s); }
    @Test void c05_far8gap10() throws Exception { Scn s = far("far8+gap10", 5.0F, 0.25F); s.path = circle(8.3F, 2.2F); s.gapsMs = new long[]{10}; this.run(s); }
    @Test void c06_far8gap20() throws Exception { Scn s = far("far8+gap20", 5.0F, 0.25F); s.path = circle(8.3F, 2.2F); s.gapsMs = new long[]{20}; this.run(s); }
    @Test void c07_far5hop() throws Exception { Scn s = far("far+2.0+hop2s", 2.0F, 0.25F); s.path = hop2s(5.2F, 2.2F); s.seconds = 8; this.run(s); }
    @Test void c08_far8jumping() throws Exception { Scn s = far("far8+jumping", 5.0F, 0.25F); s.path = jumping(8.3F, 2.2F); this.run(s); }
    // Answers held 8.5 s from 1 s, then all at once (about 170 moves past the cap of 160), with far8 hits throughout; once, and again every 8.6 s.
    @Test void c09_far8hold() throws Exception { Scn s = far("far8+hold8500once", 5.0F, 0.25F); s.path = circle(8.3F, 2.2F); s.holdAnswersMs = 8500; s.releaseAtMs = 9500; s.seconds = 13; s.listFlags = true; this.run(s); }
    @Test void c10_far8holdCycles() throws Exception { Scn s = far("far8+hold8500every8600", 5.0F, 0.25F); s.path = circle(8.3F, 2.2F); s.holdAnswersMs = 8500; s.releaseAtMs = 9500; s.holdEveryMs = 8600; s.seconds = 26; s.listFlags = true; this.run(s); }
    @Test void c11_far8hold3500gap20() throws Exception { Scn s = far("far8+gap20+hold3500every3600", 5.0F, 0.25F); s.path = circle(8.3F, 2.2F); s.gapsMs = new long[]{20}; s.holdAnswersMs = 3500; s.releaseAtMs = 4500; s.holdEveryMs = 3600; s.seconds = 16; s.listFlags = true; this.run(s); }

    // ---- 3. the jump guard: fast honest actors (trips counted). All cows, so the honest aim needs no y offset: only the speed matters. ----
    @Test void g01_knock50() throws Exception { this.run(probe("launched1.2+gap50", launched(1.2F), 50, "minecraft:cow")); }
    @Test void g02_knock100() throws Exception { this.run(probe("launched1.2+gap100", launched(1.2F), 100, "minecraft:cow")); }
    @Test void g03_knock200() throws Exception { this.run(probe("launched1.2+gap200", launched(1.2F), 200, "minecraft:cow")); }
    @Test void g04_knock05gap200() throws Exception { this.run(probe("launched0.5+gap200", launched(0.5F), 200, "minecraft:cow")); }
    @Test void g05_riptide50() throws Exception { this.run(probe("riptide3.0+gap50", launched(3.0F), 50, "minecraft:cow")); }
    @Test void g06_minecart50() throws Exception { Scn s = probe("minecart0.4+gap50", pacing(0.4F, false), 50, "minecraft:cow"); this.run(s); }
    @Test void g07_minecart200() throws Exception { Scn s = probe("minecart0.4+gap200", pacing(0.4F, false), 200, "minecraft:cow"); this.run(s); }
    @Test void g08_pearl50() throws Exception { Scn s = probe("pearl1.5+gap50", pacing(1.5F, true), 50, "minecraft:cow"); this.run(s); }
    @Test void g09_pearl100() throws Exception { Scn s = probe("pearl1.5+gap100", pacing(1.5F, true), 100, "minecraft:cow"); this.run(s); }
    @Test void g10_knockDelta50() throws Exception { Scn s = probe("knocked+motion", knocked(2.6F, 2.2F), 50, "minecraft:cow"); s.motionAt = new double[]{1.0, 3.0, 5.0}; this.run(s); }
    @Test void g11_knockJitterSend() throws Exception { Scn s = probe("launched1.2+gaps50/100", launched(1.2F), 50, "minecraft:cow"); s.gapsMs = new long[]{50, 50, 100, 50, 150}; this.run(s); }
    // ---- 3. cheat glides, with and without the flag, and split over moves ----
    Scn glide(String name, float back, boolean flag) {
        Scn s = new Scn(name);
        s.aim = Aim.GLIDE;
        s.glideBack = back;
        s.path = quarterTeleporting(3.4F, 2.2F);
        s.seconds = 8;
        s.noTeleportFlag = !flag;
        s.probe = true;
        return s;
    }
    @Test void k01_glideFlag() throws Exception { this.run(glide("glide1.0flag", 1.0F, true)); }
    @Test void k02_glideNoFlag() throws Exception { this.run(glide("glide1.0noFlag", 1.0F, false)); }
    @Test void k03_glideSplit2() throws Exception { Scn s = glide("glide1.0split2noFlag", 1.0F, false); s.path = quarterSplit(3.4F, 2.2F, 2); s.jumpDetect = 1.5F; this.run(s); }
    @Test void k04_glideSplit3() throws Exception { Scn s = glide("glide1.0split3noFlag", 1.0F, false); s.path = quarterSplit(3.4F, 2.2F, 3); s.jumpDetect = 1.5F; this.run(s); }
    @Test void k05_glideGap200() throws Exception { Scn s = glide("glide1.0gap200noFlag", 1.0F, false); s.gapsMs = new long[]{200}; this.run(s); }
    @Test void k06_glideSplit2flag() throws Exception { Scn s = glide("glide1.0split2flag", 1.0F, true); s.path = quarterSplit(3.4F, 2.2F, 2); s.jumpDetect = 1.5F; this.run(s); }
    @Test void k07_honestSplit3() throws Exception { Scn s = probe("quarterSplit3honest", quarterSplit(3.4F, 2.2F, 3), 50, "minecraft:cow"); this.run(s); }
}

class RevB38R4V975OnTest extends RevB38R4 {
    @Override BedrockCodec codec() { return Bedrock_v975.CODEC; }
    @Override boolean off() { return false; }
}

class RevB38R4V975OffTest extends RevB38R4 {
    @Override BedrockCodec codec() { return Bedrock_v975.CODEC; }
    @Override boolean off() { return true; }
}

class RevB38R4V2225OnTest extends RevB38R4 {
    @Override BedrockCodec codec() { return Bedrock_v2225.CODEC; }
    @Override boolean off() { return false; }
}

class RevB38R4V2225OffTest extends RevB38R4 {
    @Override BedrockCodec codec() { return Bedrock_v2225.CODEC; }
    @Override boolean off() { return true; }
}
