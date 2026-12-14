package ac.oomph.boarium.session;

import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.cloudburstmc.protocol.bedrock.codec.v975.Bedrock_v975;
import org.junit.jupiter.api.Test;

// Reviewer B, segment 38 round 3: jumps the server sends without the teleport flag. The client glides across them as across a teleport.
abstract class RevB38R3b extends RevB38Base {
    Scn glide(String name, float back, boolean flag) {
        Scn s = new Scn(name);
        s.aim = Aim.GLIDE;
        s.glideBack = back;
        s.path = quarterTeleporting(3.4F, 2.2F);
        s.seconds = 8;
        s.noTeleportFlag = !flag;
        return s;
    }

    @Test void g01_honestNoFlag() throws Exception { Scn s = new Scn("quarterJumpNoFlag"); s.aim = Aim.PREV; s.path = quarterTeleporting(3.4F, 2.2F); s.seconds = 8; s.noTeleportFlag = true; this.run(s); }
    @Test void g02_honestNoFlagShown() throws Exception { Scn s = new Scn("quarterJumpNoFlagShown"); s.aim = Aim.SHOWN; s.path = quarterTeleporting(3.4F, 2.2F); s.seconds = 8; s.noTeleportFlag = true; this.run(s); }
    @Test void g03_glide07() throws Exception { this.run(glide("glide0.7noFlag", 0.7F, false)); }
    @Test void g04_glide10() throws Exception { this.run(glide("glide1.0noFlag", 1.0F, false)); }
    @Test void g05_glide15() throws Exception { this.run(glide("glide1.5noFlag", 1.5F, false)); }
    @Test void g06_glide25() throws Exception { this.run(glide("glide2.5noFlag", 2.5F, false)); }
    @Test void g07_glide07flag() throws Exception { this.run(glide("glide0.7", 0.7F, true)); }
    @Test void g08_glide10flag() throws Exception { this.run(glide("glide1.0", 1.0F, true)); }
}

class RevB38R3bV975OnTest extends RevB38R3b {
    @Override BedrockCodec codec() { return Bedrock_v975.CODEC; }
    @Override boolean off() { return false; }
}

class RevB38R3bV975OffTest extends RevB38R3b {
    @Override BedrockCodec codec() { return Bedrock_v975.CODEC; }
    @Override boolean off() { return true; }
}

class RevB38R3bV2225OnTest extends RevB38R3b {
    @Override BedrockCodec codec() { return Bedrock_v2225.CODEC; }
    @Override boolean off() { return false; }
}

class RevB38R3bV2225OffTest extends RevB38R3b {
    @Override BedrockCodec codec() { return Bedrock_v2225.CODEC; }
    @Override boolean off() { return true; }
}
