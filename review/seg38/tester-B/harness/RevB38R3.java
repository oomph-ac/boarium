package ac.oomph.boarium.session;

import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.cloudburstmc.protocol.bedrock.codec.v975.Bedrock_v975;
import org.junit.jupiter.api.Test;

// Reviewer B, segment 38 round 3: teleports off the 3.4 radius, one-way jitter, stalls and freezes (honest), and attacks on the new trust rules.
abstract class RevB38R3 extends RevB38Base {
    // Walks a circle of 2.8; every 3 s it is teleported 10 blocks out along its angle for 1 s, then back.
    static MobPath push10() {
        MobPath c = circle(2.8F, 2.2F);
        return t -> {
            float[] p = c.at(t);
            if (t % 3.0 >= 1.5 && t % 3.0 < 2.5) {
                float k = 10F / 2.8F;
                p[0] *= k;
                p[2] *= k;
            }
            return p;
        };
    }

    // An enderman in front of the player at x, jumping sideways between z = -side and z = +side every period seconds, and drifting a little.
    static MobPath sideways(float x, float side, double period) {
        return t -> {
            float z = ((long) Math.floor(t / period)) % 2 == 0 ? -side : side;
            return new float[]{x + 0.3F * (float) Math.sin(t), 0, z + 0.3F * (float) Math.cos(t * 1.3), 1};
        };
    }

    Scn honest(String name) {
        Scn s = new Scn(name);
        s.aim = Aim.PREV;
        return s;
    }

    Scn back(String name, float ms) {
        Scn s = new Scn(name);
        s.aim = Aim.BACK;
        s.aimParam = ms;
        s.warmup = Math.max(1.0, ms / 1000.0 + 0.5);
        return s;
    }

    // ---- honest: teleports off the radius ----
    @Test void t01_push10() throws Exception { Scn s = honest("push10"); s.path = push10(); s.seconds = 8; this.run(s); }
    @Test void t02_ender6() throws Exception { Scn s = honest("ender6"); s.path = sideways(2.4F, 3F, 1.5); s.halfWidth = 0.3F; s.height = 2.9F; s.mob = "minecraft:enderman"; s.seconds = 8; this.run(s); }
    @Test void t03_ender6near() throws Exception { Scn s = honest("ender6near"); s.path = sideways(1.6F, 3F, 1.5); s.halfWidth = 0.3F; s.height = 2.9F; s.mob = "minecraft:enderman"; s.seconds = 8; this.run(s); }
    @Test void t04_ender4() throws Exception { Scn s = honest("ender4noFlag"); s.path = sideways(2.4F, 2F, 1.0); s.halfWidth = 0.3F; s.height = 2.9F; s.mob = "minecraft:enderman"; s.seconds = 8; this.run(s); }
    @Test void t05_ender6delta() throws Exception { Scn s = honest("ender6delta"); s.delta = true; s.path = sideways(2.4F, 3F, 1.5); s.halfWidth = 0.3F; s.height = 2.9F; s.mob = "minecraft:enderman"; s.seconds = 8; this.run(s); }
    @Test void t06_ender6gap200() throws Exception { Scn s = honest("ender6+gap200"); s.gapsMs = new long[]{200}; s.path = sideways(2.4F, 3F, 1.5); s.halfWidth = 0.3F; s.height = 2.9F; s.mob = "minecraft:enderman"; s.seconds = 8; this.run(s); }
    @Test void t07_push10dj200() throws Exception { Scn s = honest("push10+dj200"); s.path = push10(); s.downJitterMs = 200; s.seconds = 8; this.run(s); }
    @Test void t08_ender6dj200() throws Exception { Scn s = honest("ender6+dj200"); s.downJitterMs = 200; s.path = sideways(2.4F, 3F, 1.5); s.halfWidth = 0.3F; s.height = 2.9F; s.mob = "minecraft:enderman"; s.seconds = 8; this.run(s); }
    @Test void t09_ender6shown() throws Exception { Scn s = honest("ender6shownAfterTick"); s.aim = Aim.SHOWN; s.path = sideways(2.4F, 3F, 1.5); s.halfWidth = 0.3F; s.height = 2.9F; s.mob = "minecraft:enderman"; s.seconds = 8; this.run(s); }

    // ---- honest: one-way jitter ----
    @Test void j01_dj30() throws Exception { Scn s = honest("walk+dj30"); s.downJitterMs = 30; this.run(s); }
    @Test void j02_dj100() throws Exception { Scn s = honest("walk+dj100"); s.downJitterMs = 100; this.run(s); }
    @Test void j03_dj200() throws Exception { Scn s = honest("walk+dj200"); s.downJitterMs = 200; this.run(s); }
    @Test void j04_dj200sprint() throws Exception { Scn s = honest("sprintCircle+dj200"); s.downJitterMs = 200; s.path = circle(3.4F, 5.6F); this.run(s); }
    @Test void j05_dj200radial() throws Exception { Scn s = honest("sprintRadial+dj200"); s.downJitterMs = 200; s.path = radial(5.6F); this.run(s); }
    @Test void j06_dj30sprint() throws Exception { Scn s = honest("sprintRadial+dj30"); s.downJitterMs = 30; s.path = radial(5.6F); this.run(s); }
    @Test void j07_dj200gap200() throws Exception { Scn s = honest("sprintCircle+gap200+dj200"); s.downJitterMs = 200; s.gapsMs = new long[]{200}; s.path = circle(3.4F, 5.6F); this.run(s); }
    @Test void j08_uj200() throws Exception { Scn s = honest("walk+uj200"); s.upJitterMs = 200; this.run(s); }
    @Test void j09_uj200sprint() throws Exception { Scn s = honest("sprintCircle+uj200"); s.upJitterMs = 200; s.path = circle(3.4F, 5.6F); this.run(s); }
    @Test void j10_dj200shown() throws Exception { Scn s = honest("sprintRadial+dj200shown"); s.aim = Aim.SHOWN; s.downJitterMs = 200; s.path = radial(5.6F); this.run(s); }
    // Where the implementer measured the client outside the set (30 ms down jitter, moves 200 ms apart): the look can run on into a shown box past reach.
    @Test void j12_gap200dj30radial() throws Exception { Scn s = honest("sprintRadial+gap200+dj30"); s.downJitterMs = 30; s.gapsMs = new long[]{200}; s.path = radial(5.6F); this.run(s); }
    @Test void j13_gap200dj30circle() throws Exception { Scn s = honest("sprintCircle+gap200+dj30"); s.downJitterMs = 30; s.gapsMs = new long[]{200}; s.path = circle(3.4F, 5.6F); this.run(s); }
    @Test void j14_gap200dj60radialShown() throws Exception { Scn s = honest("sprintRadial+gap200+dj60shown"); s.aim = Aim.SHOWN; s.downJitterMs = 60; s.gapsMs = new long[]{200}; s.path = radial(5.6F); this.run(s); }
    @Test void j15_gap200dj30walkRadial() throws Exception { Scn s = honest("walkRadial+gap200+dj30"); s.downJitterMs = 30; s.gapsMs = new long[]{200}; s.path = radial(2.2F); this.run(s); }
    @Test void j11_dj100lat300() throws Exception { Scn s = honest("sprintRadial+lat300+dj100"); s.downMs = 150; s.upMs = 150; s.downJitterMs = 100; s.path = radial(5.6F); this.run(s); }

    // ---- honest: stalls, bursts after a stall, freezes, the mob added again ----
    @Test void s01_downStall400() throws Exception { Scn s = honest("downStall400"); s.downStallEveryMs = 2000; s.downStallMs = 400; s.seconds = 8; this.run(s); }
    @Test void s02_downStall400sprint() throws Exception { Scn s = honest("downStall400sprint"); s.downStallEveryMs = 2000; s.downStallMs = 400; s.path = circle(3.4F, 5.6F); s.seconds = 8; this.run(s); }
    @Test void s03_upStall400() throws Exception { Scn s = honest("upStall400"); s.upStallEveryMs = 2000; s.upStallMs = 400; s.seconds = 8; this.run(s); }
    @Test void s04_bothStall400() throws Exception { Scn s = honest("bothStall400"); s.downStallEveryMs = 2000; s.downStallMs = 400; s.upStallEveryMs = 2000; s.upStallMs = 400; s.seconds = 8; this.run(s); }
    @Test void s05_bothStall1200() throws Exception { Scn s = honest("bothStall1200"); s.downStallEveryMs = 3000; s.downStallMs = 1200; s.upStallEveryMs = 3000; s.upStallMs = 1200; s.seconds = 9; this.run(s); }
    @Test void s06_downStall150() throws Exception { Scn s = honest("downStall150sprint"); s.downStallEveryMs = 1000; s.downStallMs = 150; s.path = circle(3.4F, 5.6F); s.seconds = 8; this.run(s); }
    @Test void s07_freezeCatchUp() throws Exception { Scn s = honest("freeze1000catchUp"); s.freezeAtMs = 2500; s.freezeMs = 1000; s.freezeCatchUp = true; s.seconds = 6; this.run(s); }
    @Test void s08_freezeSkip() throws Exception { Scn s = honest("freeze1000skip"); s.freezeAtMs = 2500; s.freezeMs = 1000; s.seconds = 6; this.run(s); }
    @Test void s09_dimension() throws Exception { Scn s = honest("freeze1500+remob"); s.freezeAtMs = 2500; s.freezeMs = 1500; s.remobAfterFreeze = true; s.seconds = 7; this.run(s); }
    @Test void s10_respawnMob() throws Exception { Scn s = honest("remobNoFreeze"); s.freezeAtMs = 2500; s.freezeMs = 0; s.remobAfterFreeze = true; s.seconds = 6; this.run(s); }
    @Test void s11_freezeGap200() throws Exception { Scn s = honest("freeze1000skip+gap400"); s.freezeAtMs = 2500; s.freezeMs = 1000; s.gapsMs = new long[]{400}; s.path = circle(3.4F, 5.6F); s.seconds = 7; this.run(s); }
    @Test void s12_freezeCatchUpSprint() throws Exception { Scn s = honest("freeze600catchUpSprint"); s.freezeAtMs = 2500; s.freezeMs = 600; s.freezeCatchUp = true; s.path = circle(3.4F, 5.6F); s.seconds = 6; this.run(s); }

    // ---- cheats on the trust rules ----
    // Answers held 1.2 s, then released at 3 (or 2) a tick: each release spans 100 ms of moves, under the batch span.
    @Test void k01_drip3() throws Exception { Scn s = back("hold1200drip3+sprint+back1300", 1300); s.holdAnswersMs = 1200; s.releaseAtMs = 3000; s.dripPerTick = 3; s.path = circle(3.4F, 5.6F); s.seconds = 6; this.run(s); }
    @Test void k02_drip2() throws Exception { Scn s = back("hold1200drip2+sprint+back1000", 1000); s.holdAnswersMs = 1200; s.releaseAtMs = 3000; s.dripPerTick = 2; s.path = circle(3.4F, 5.6F); s.seconds = 6; this.run(s); }
    @Test void k03_drip2walk() throws Exception { Scn s = back("hold950drip2+back1100", 1100); s.holdAnswersMs = 950; s.releaseAtMs = 3000; s.dripPerTick = 2; s.seconds = 6; this.run(s); }
    @Test void k04_burstRelease() throws Exception { Scn s = back("hold1200burst+sprint+back1300", 1300); s.holdAnswersMs = 1200; s.releaseAtMs = 3000; s.dripPerTick = 0; s.path = circle(3.4F, 5.6F); s.seconds = 6; this.run(s); }
    // The guard's direction is from where the hold ended back to where it began: a pacing mob is back at its start when the hold ends.
    @Test void k05_loop() throws Exception { Scn s = back("hold1580burst+pacing+back800", 800); s.holdAnswersMs = 1580; s.releaseAtMs = 3000; s.dripPerTick = 0; s.path = radial(4.3F); s.seconds = 6; this.run(s); }
    @Test void k06_loopDrip() throws Exception { Scn s = back("hold950drip3+pacing+back900", 900); s.holdAnswersMs = 950; s.releaseAtMs = 3000; s.dripPerTick = 3; s.path = radial(4.3F); s.seconds = 6; this.run(s); }
    // Uplink stalls 140 ms every 600 ms: under the slip limit; answers and inputs bunch.
    @Test void k07_stallUnderSlip() throws Exception { Scn s = back("upStall140+sprint+back400", 400); s.upStallEveryMs = 600; s.upStallMs = 140; s.path = circle(3.4F, 5.6F); this.run(s); }
    // Inputs late by a ramp under the slip limit, answers held 140 ms.
    @Test void k08_rampUnderSlip() throws Exception {
        Scn s = back("ramp140+hold140+sprint+back500", 500);
        s.inputExtraMs = new long[]{0, 10, 20, 30, 40, 50, 60, 70, 80, 90, 100, 110, 120, 130, 140};
        s.holdAnswersMs = 140;
        s.path = circle(3.4F, 5.6F);
        this.run(s);
    }
    // 8-block hits and far hits on a mob that jumps sideways (the miss bound).
    @Test void k09_far8() throws Exception { Scn s = new Scn("far8"); s.aim = Aim.FAR; s.aimParam = 5.0F; s.path = circle(8.3F, 2.2F); this.run(s); }
    @Test void k10_far8radial() throws Exception { Scn s = new Scn("far8+ender6"); s.aim = Aim.FAR; s.aimParam = 5.0F; s.path = sideways(8.1F, 3F, 1.5); this.run(s); }
    @Test void k11_far1ender() throws Exception { Scn s = new Scn("far+1.0+ender6"); s.aim = Aim.FAR; s.aimParam = 1.0F; s.path = sideways(3.8F, 3F, 1.5); s.seconds = 8; this.run(s); }
    @Test void k12_back1500ender() throws Exception { Scn s = back("back1500+ender6", 1500); s.path = sideways(2.4F, 3F, 1.5); s.seconds = 8; this.run(s); }
    @Test void k13_c29() throws Exception { Scn s = back("back1500+shownOver3.4", 1500); s.path = radial(2.2F); s.minShownDist = 3.4F; s.seconds = 8; this.run(s); }
    @Test void k14_c30() throws Exception { Scn s = back("back1000+shownOver3.4", 1000); s.path = radial(2.2F); s.minShownDist = 3.4F; s.seconds = 8; this.run(s); }
}

class RevB38R3V975OnTest extends RevB38R3 {
    @Override BedrockCodec codec() { return Bedrock_v975.CODEC; }
    @Override boolean off() { return false; }
}

class RevB38R3V975OffTest extends RevB38R3 {
    @Override BedrockCodec codec() { return Bedrock_v975.CODEC; }
    @Override boolean off() { return true; }
}

class RevB38R3V2225OnTest extends RevB38R3 {
    @Override BedrockCodec codec() { return Bedrock_v2225.CODEC; }
    @Override boolean off() { return false; }
}

class RevB38R3V2225OffTest extends RevB38R3 {
    @Override BedrockCodec codec() { return Bedrock_v2225.CODEC; }
    @Override boolean off() { return true; }
}
