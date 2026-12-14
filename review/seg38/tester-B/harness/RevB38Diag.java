package ac.oomph.boarium.session;

import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.junit.jupiter.api.Test;

// Reviewer B, segment 38 round 2: per-tick and per-attack traces of the cheats that still pass.
class RevB38DiagTest extends RevB38Base {
    @Override BedrockCodec codec() { return Bedrock_v2225.CODEC; }
    @Override boolean off() { return false; }

    Scn back(String name, float ms) {
        Scn s = new Scn(name);
        s.aim = Aim.BACK;
        s.aimParam = ms;
        s.warmup = Math.max(1.0, ms / 1000.0 + 0.5);
        s.trace = true;
        return s;
    }

    @Test void sprintBack400() throws Exception { Scn s = back("sprint+back400", 400); s.path = circle(3.4F, 5.6F); this.run(s); }
    @Test void hold500back1100() throws Exception { Scn s = back("hold500+back1100", 1100); s.holdAnswersMs = 500; this.run(s); }
    @Test void every4() throws Exception { Scn s = back("inputEvery4+sprint+back600", 600); s.inputEvery = 4; s.path = circle(3.4F, 5.6F); this.run(s); }
    @Test void every10() throws Exception { Scn s = back("inputEvery10+sprint+back1000", 1000); s.inputEvery = 10; s.path = circle(3.4F, 5.6F); s.seconds = 6; this.run(s); }
    @Test void quarterHonest() throws Exception { Scn s = new Scn("quarterTeleporting"); s.aim = Aim.PREV; s.path = quarterTeleporting(3.4F, 2.2F); s.seconds = 8; s.trace = true; this.run(s); }
    @Test void sprintBack500() throws Exception { Scn s = back("sprint+back500", 500); s.path = circle(3.4F, 5.6F); this.run(s); }
    @Test void answerEvery10() throws Exception { Scn s = back("answerEvery10+sprint+back700", 700); s.answerEvery = 10; s.path = circle(3.4F, 5.6F); this.run(s); }
    @Test void glide10() throws Exception { Scn s = new Scn("glide1.0"); s.aim = Aim.GLIDE; s.glideBack = 1.0F; s.path = quarterTeleporting(3.4F, 2.2F); s.seconds = 8; s.trace = true; this.run(s); }
}
