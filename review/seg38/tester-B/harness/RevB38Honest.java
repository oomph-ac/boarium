package ac.oomph.boarium.session;

import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.cloudburstmc.protocol.bedrock.codec.v975.Bedrock_v975;
import org.junit.jupiter.api.Test;

// Reviewer B, segment 38: an honest client hits the mob where it shows it, at most 2.99 blocks from its eyes. Records each run.
abstract class RevB38Honest extends RevB38Base {
    // The honest hit picks the box the client showed after its last tick, and goes out before this tick's input.
    Scn walk(String name) {
        Scn s = new Scn(name);
        s.aim = Aim.PREV;
        return s;
    }

    @Test void h01_walkCircle() throws Exception { this.run(walk("walkCircle")); }
    @Test void h02_walkRadial() throws Exception { Scn s = walk("walkRadial"); s.path = radial(2.2F); this.run(s); }
    @Test void h03_sprintCircle() throws Exception { Scn s = walk("sprintCircle"); s.path = circle(3.4F, 5.6F); this.run(s); }
    @Test void h04_sprintRadial() throws Exception { Scn s = walk("sprintRadial"); s.path = radial(5.6F); this.run(s); }
    @Test void h05_jumping() throws Exception { Scn s = walk("jumping"); s.path = jumping(3.4F, 2.2F); this.run(s); }
    @Test void h06_knocked() throws Exception { Scn s = walk("knocked"); s.path = knocked(2.6F, 2.2F); s.motionAt = new double[]{1.0, 3.0, 5.0}; this.run(s); }
    @Test void h07_gap10() throws Exception { Scn s = walk("gap10"); s.gapsMs = new long[]{10}; this.run(s); }
    @Test void h08_gap20() throws Exception { Scn s = walk("gap20"); s.gapsMs = new long[]{20}; this.run(s); }
    @Test void h09_gap40() throws Exception { Scn s = walk("gap40"); s.gapsMs = new long[]{40}; this.run(s); }
    @Test void h10_gap100() throws Exception { Scn s = walk("gap100"); s.gapsMs = new long[]{100}; this.run(s); }
    @Test void h11_gap200() throws Exception { Scn s = walk("gap200"); s.gapsMs = new long[]{200}; this.run(s); }
    @Test void h12_burst3() throws Exception { Scn s = walk("burst3x0+150"); s.gapsMs = new long[]{0, 0, 150}; this.run(s); }
    @Test void h13_burst5() throws Exception { Scn s = walk("burst5x5+180"); s.gapsMs = new long[]{5, 5, 5, 5, 180}; s.path = circle(3.4F, 5.6F); this.run(s); }
    @Test void h14_gap500() throws Exception { Scn s = walk("gap500"); s.gapsMs = new long[]{500}; this.run(s); }
    @Test void h15_gap1000() throws Exception { Scn s = walk("gap1000"); s.gapsMs = new long[]{1000}; s.seconds = 7; this.run(s); }
    @Test void h16_justSpawned() throws Exception { Scn s = walk("justSpawned"); s.warmup = 0; s.seconds = 3; this.run(s); }
    @Test void h17_teleporting() throws Exception { Scn s = walk("teleporting"); s.path = teleporting(3.4F, 2.2F); s.seconds = 6; this.run(s); }
    @Test void h18_unloadedChunk() throws Exception { Scn s = walk("unloadedChunk"); s.onlyOwnChunk = true; this.run(s); }
    @Test void h19_riding() throws Exception { Scn s = walk("ridingPig"); s.ride = "riding"; this.run(s); }
    @Test void h20_ridden() throws Exception { Scn s = walk("riddenPig"); s.ride = "ridden"; s.mob = "minecraft:pig"; s.height = 0.9F; this.run(s); }
    @Test void h21_player() throws Exception { Scn s = walk("otherPlayer"); s.player = true; s.halfWidth = 0.3F; s.height = 1.8F; this.run(s); }
    @Test void h22_lat100() throws Exception { Scn s = walk("lat100"); s.downMs = 50; s.upMs = 50; this.run(s); }
    @Test void h23_lat300() throws Exception { Scn s = walk("lat300"); s.downMs = 150; s.upMs = 150; this.run(s); }
    @Test void h24_lat0j200() throws Exception { Scn s = walk("lat0+j200"); s.jitterMs = 200; this.run(s); }
    @Test void h25_lat100j200() throws Exception { Scn s = walk("lat100+j200"); s.downMs = 50; s.upMs = 50; s.jitterMs = 200; this.run(s); }
    @Test void h26_lat300j200() throws Exception { Scn s = walk("lat300+j200"); s.downMs = 150; s.upMs = 150; s.jitterMs = 200; this.run(s); }
    @Test void h27_lat300j200sprint() throws Exception { Scn s = walk("lat300+j200sprintRadial"); s.downMs = 150; s.upMs = 150; s.jitterMs = 200; s.path = radial(5.6F); this.run(s); }
    @Test void h28_lat0j100() throws Exception { Scn s = walk("lat0+j100"); s.jitterMs = 100; s.path = radial(5.6F); this.run(s); }
    @Test void h29_pickFirst() throws Exception { Scn s = walk("pickFirstCircle"); s.stepFirst = false; this.run(s); }
    @Test void h30_pickFirstSprint() throws Exception { Scn s = walk("pickFirstSprintRadial"); s.stepFirst = false; s.path = radial(5.6F); this.run(s); }
    @Test void h31_render() throws Exception { Scn s = walk("renderCircle"); s.aim = Aim.RENDER; this.run(s); }
    @Test void h32_renderSprint() throws Exception { Scn s = walk("renderSprintRadial"); s.aim = Aim.RENDER; s.path = radial(5.6F); this.run(s); }
    @Test void h33_delta() throws Exception { Scn s = walk("deltaMoves"); s.delta = true; this.run(s); }
    @Test void h34_airborne() throws Exception {
        Scn s = walk("notOnGround");
        MobPath c = circle(3.4F, 2.2F);
        s.path = t -> { float[] p = c.at(t); p[3] = 0; return p; };
        this.run(s);
    }
    @Test void h36_shownCircle() throws Exception { Scn s = walk("shownAfterTickCircle"); s.aim = Aim.SHOWN; this.run(s); }
    @Test void h37_shownSprintRadial() throws Exception { Scn s = walk("shownAfterTickSprintRadial"); s.aim = Aim.SHOWN; s.path = radial(5.6F); this.run(s); }
    @Test void h38_shownSprintCircle() throws Exception { Scn s = walk("shownAfterTickSprintCircle"); s.aim = Aim.SHOWN; s.path = circle(3.4F, 5.6F); this.run(s); }
    @Test void h39_j60sprint() throws Exception { Scn s = walk("lat0+j60sprintCircle"); s.jitterMs = 60; s.path = circle(3.4F, 5.6F); this.run(s); }
    @Test void h40_lat100j60sprint() throws Exception { Scn s = walk("lat100+j60sprintRadial"); s.downMs = 50; s.upMs = 50; s.jitterMs = 60; s.path = radial(5.6F); this.run(s); }
    @Test void h41_quarterTeleport() throws Exception { Scn s = walk("quarterTeleporting"); s.path = quarterTeleporting(3.4F, 2.2F); s.seconds = 8; this.run(s); }
    @Test void h42_quarterTeleportSprint() throws Exception { Scn s = walk("quarterTeleportingSprint"); s.path = quarterTeleporting(3.4F, 5.6F); s.seconds = 8; this.run(s); }
    @Test void h35_sprintGap100lat300j200() throws Exception { Scn s = walk("sprintCircle+gap100+lat300+j200"); s.path = circle(3.4F, 5.6F); s.gapsMs = new long[]{100}; s.downMs = 150; s.upMs = 150; s.jitterMs = 200; this.run(s); }
}

class RevB38HonestV975OnTest extends RevB38Honest {
    @Override BedrockCodec codec() { return Bedrock_v975.CODEC; }
    @Override boolean off() { return false; }
}

class RevB38HonestV975OffTest extends RevB38Honest {
    @Override BedrockCodec codec() { return Bedrock_v975.CODEC; }
    @Override boolean off() { return true; }
}

class RevB38HonestV2225OnTest extends RevB38Honest {
    @Override BedrockCodec codec() { return Bedrock_v2225.CODEC; }
    @Override boolean off() { return false; }
}

class RevB38HonestV2225OffTest extends RevB38Honest {
    @Override BedrockCodec codec() { return Bedrock_v2225.CODEC; }
    @Override boolean off() { return true; }
}
