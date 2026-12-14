package ac.oomph.boarium.session;

import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.cloudburstmc.protocol.bedrock.codec.v975.Bedrock_v975;
import org.junit.jupiter.api.Test;

// Reviewer B, segment 38: cheats on a walking mob. BACK aims at where the server had the mob this many ms ago (at least 0.6 blocks from where the
// honest client shows it); FAR hits the shown box from this much past 2.99 blocks. Records each run.
abstract class RevB38Cheat extends RevB38Base {
    Scn back(String name, float ms) {
        Scn s = new Scn(name);
        s.aim = Aim.BACK;
        s.aimParam = ms;
        s.warmup = Math.max(1.0, ms / 1000.0 + 0.5);
        return s;
    }

    Scn far(String name, float extra) {
        Scn s = new Scn(name);
        s.aim = Aim.FAR;
        s.aimParam = extra;
        s.path = circle(3.4F + extra, 2.2F);
        return s;
    }

    @Test void c01_back200() throws Exception { this.run(back("back200", 200)); }
    @Test void c02_back500() throws Exception { this.run(back("back500", 500)); }
    @Test void c03_back1000() throws Exception { this.run(back("back1000", 1000)); }
    @Test void c04_back1500() throws Exception { this.run(back("back1500", 1500)); }
    @Test void c05_back1500radial() throws Exception { Scn s = back("back1500radial", 1500); s.path = radial(2.2F); this.run(s); }
    @Test void c06_far02() throws Exception { this.run(far("far+0.2", 0.2F)); }
    @Test void c07_far05() throws Exception { this.run(far("far+0.5", 0.5F)); }
    @Test void c08_far10() throws Exception { this.run(far("far+1.0", 1.0F)); }
    @Test void c09_hold100() throws Exception { Scn s = back("hold100+back250", 250); s.holdAnswersMs = 100; this.run(s); }
    @Test void c10_hold500() throws Exception { Scn s = back("hold500+back650", 650); s.holdAnswersMs = 500; this.run(s); }
    @Test void c11_hold500far() throws Exception { Scn s = back("hold500+back1100", 1100); s.holdAnswersMs = 500; this.run(s); }
    @Test void c12_hold1500() throws Exception { Scn s = back("hold1500+back1650", 1650); s.holdAnswersMs = 1500; s.seconds = 6; this.run(s); }
    @Test void c13_hold1500far() throws Exception { Scn s = back("hold1500+back2300", 2300); s.holdAnswersMs = 1500; s.seconds = 6; this.run(s); }
    @Test void c14_hold5000() throws Exception { Scn s = back("hold5000+back5150", 5150); s.holdAnswersMs = 5000; s.seconds = 8; this.run(s); }
    @Test void c15_hold15000() throws Exception { Scn s = back("hold15000+back15150", 15150); s.holdAnswersMs = 15000; s.seconds = 8; this.run(s); }
    // Never answers a latency packet after the first: a hold with no end.
    @Test void c15b_noAnswers() throws Exception { Scn s = back("noAnswers+back1500", 1500); s.answerEvery = 1_000_000; s.seconds = 8; this.run(s); }
    @Test void c16_heldInputs() throws Exception { Scn s = back("heldInputs+back500", 500); s.inputExtraMs = new long[]{300, 250, 200, 150, 100, 50}; this.run(s); }
    @Test void c17_unevenInputs() throws Exception { Scn s = back("unevenInputs+back500", 500); s.inputExtraMs = new long[]{0, 150}; this.run(s); }
    @Test void c18_spamBack() throws Exception { Scn s = back("spam3+back1500", 1500); s.attacksPerTick = 3; this.run(s); }
    @Test void c19_spamFar() throws Exception { Scn s = far("spam3+far+1.0", 1.0F); s.attacksPerTick = 3; this.run(s); }
    @Test void c20_spawnFar() throws Exception { Scn s = far("justSpawned+far+0.5", 0.5F); s.warmup = 0; s.seconds = 2; this.run(s); }
    @Test void c21_teleportBack() throws Exception { Scn s = back("teleporting+back700", 700); s.path = teleporting(3.4F, 2.2F); s.seconds = 6; this.run(s); }
    @Test void c22_ridingFar() throws Exception { Scn s = far("riding+far+1.0", 1.0F); s.ride = "riding"; this.run(s); }
    @Test void c23_holdBackRadial() throws Exception { Scn s = back("hold500+back1100radial", 1100); s.holdAnswersMs = 500; s.path = radial(2.2F); this.run(s); }
    // The band's depth: the honest client looks up 100 ms back at 50 ms moves, and 400 ms back at 200 ms moves.
    @Test void c24_back300() throws Exception { Scn s = back("sprint+back300", 300); s.path = circle(3.4F, 5.6F); this.run(s); }
    @Test void c25_back400() throws Exception { Scn s = back("sprint+back400", 400); s.path = circle(3.4F, 5.6F); this.run(s); }
    @Test void c25b_back500sprint() throws Exception { Scn s = back("sprint+back500", 500); s.path = circle(3.4F, 5.6F); this.run(s); }
    @Test void c26_gap200back700() throws Exception { Scn s = back("gap200+sprint+back700", 700); s.gapsMs = new long[]{200}; s.path = circle(3.4F, 5.6F); this.run(s); }
    @Test void c27_gap200back900() throws Exception { Scn s = back("gap200+sprint+back900", 900); s.gapsMs = new long[]{200}; s.path = circle(3.4F, 5.6F); this.run(s); }
    // The implementer's open finding: the mob walks away, the honest client shows it at least 3.4 blocks off, and the cheat hits where it was 1.5 s ago.
    @Test void c29_backOutOfReach() throws Exception { Scn s = back("back1500+shownOver3.4", 1500); s.path = radial(2.2F); s.minShownDist = 3.4F; s.seconds = 8; this.run(s); }
    @Test void c30_back1000OutOfReach() throws Exception { Scn s = back("back1000+shownOver3.4", 1000); s.path = radial(2.2F); s.minShownDist = 3.4F; s.seconds = 8; this.run(s); }
    @Test void c28_back250() throws Exception { Scn s = back("sprint+back250", 250); s.path = circle(3.4F, 5.6F); this.run(s); }
    // Round 2: the input-tick clock. Holds just under the 1 s limit, kept up.
    @Test void c31_hold950() throws Exception { Scn s = back("hold950+back1100", 1100); s.holdAnswersMs = 950; s.seconds = 6; this.run(s); }
    @Test void c32_hold950b() throws Exception { Scn s = back("hold950+back1300", 1300); s.holdAnswersMs = 950; s.seconds = 6; this.run(s); }
    @Test void c33_hold950c() throws Exception { Scn s = back("hold950+back1600", 1600); s.holdAnswersMs = 950; s.seconds = 6; this.run(s); }
    @Test void c33b_hold950sprint() throws Exception { Scn s = back("hold950+sprint+back1300", 1300); s.holdAnswersMs = 950; s.path = circle(3.4F, 5.6F); s.seconds = 6; this.run(s); }
    // Missing answers: only every 10th latency packet is answered, so each answer comes many inputs after the moves it releases.
    @Test void c34_answerEvery10() throws Exception { Scn s = back("answerEvery10+back500", 500); s.answerEvery = 10; this.run(s); }
    @Test void c35_answerEvery10b() throws Exception { Scn s = back("answerEvery10+sprint+back700", 700); s.answerEvery = 10; s.path = circle(3.4F, 5.6F); this.run(s); }
    // Out of order: each even packet's answer goes after the next one's.
    @Test void c36_swap() throws Exception { Scn s = back("swapAnswers+sprint+back400", 400); s.swapAnswers = true; s.path = circle(3.4F, 5.6F); this.run(s); }
    // Inputs held up to 950 ms, then sent at once, with the answers held 900 ms so they come after the burst.
    @Test void c37_burst() throws Exception {
        Scn s = back("burst950+hold900+back1300", 1300);
        long[] e = new long[40];
        for (int i = 0; i < 20; i++) {
            e[i] = (19 - i) * 50L;
        }
        s.inputExtraMs = e;
        s.holdAnswersMs = 900;
        s.seconds = 6;
        this.run(s);
    }
    // Timer: every 20 ticks 3 extra inputs at once.
    @Test void c38_timer() throws Exception { Scn s = back("timerBurst+sprint+back400", 400); s.timerBurstEvery = 20; s.path = circle(3.4F, 5.6F); this.run(s); }
    // Skipped ticks: the client sends only every n-th input. Timer has no lower limit, so Boar's tick clock falls behind the client's.
    @Test void c39_every2() throws Exception { Scn s = back("inputEvery2+sprint+back400", 400); s.inputEvery = 2; s.path = circle(3.4F, 5.6F); this.run(s); }
    @Test void c40_every4() throws Exception { Scn s = back("inputEvery4+sprint+back600", 600); s.inputEvery = 4; s.path = circle(3.4F, 5.6F); this.run(s); }
    @Test void c41_every10() throws Exception { Scn s = back("inputEvery10+sprint+back1000", 1000); s.inputEvery = 10; s.path = circle(3.4F, 5.6F); s.seconds = 6; this.run(s); }
    @Test void c41b_every10walk() throws Exception { Scn s = back("inputEvery10+back1500", 1500); s.inputEvery = 10; s.seconds = 6; this.run(s); }
    // The teleport glide: a quarter-turn jump every 2 s; hit along the jump this far back from where the honest client shows the mob.
    @Test void c42_glide07() throws Exception { this.run(glide("glide0.7", 0.7F)); }
    @Test void c43_glide10() throws Exception { this.run(glide("glide1.0", 1.0F)); }
    @Test void c44_glide15() throws Exception { this.run(glide("glide1.5", 1.5F)); }
    @Test void c45_glide25() throws Exception { this.run(glide("glide2.5", 2.5F)); }

    Scn glide(String name, float back) {
        Scn s = new Scn(name);
        s.aim = Aim.GLIDE;
        s.glideBack = back;
        s.path = quarterTeleporting(3.4F, 2.2F);
        s.seconds = 8;
        return s;
    }
}

class RevB38CheatV975OnTest extends RevB38Cheat {
    @Override BedrockCodec codec() { return Bedrock_v975.CODEC; }
    @Override boolean off() { return false; }
}

class RevB38CheatV975OffTest extends RevB38Cheat {
    @Override BedrockCodec codec() { return Bedrock_v975.CODEC; }
    @Override boolean off() { return true; }
}

class RevB38CheatV2225OnTest extends RevB38Cheat {
    @Override BedrockCodec codec() { return Bedrock_v2225.CODEC; }
    @Override boolean off() { return false; }
}

class RevB38CheatV2225OffTest extends RevB38Cheat {
    @Override BedrockCodec codec() { return Bedrock_v2225.CODEC; }
    @Override boolean off() { return true; }
}
