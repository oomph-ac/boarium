package ac.oomph.boarium.boar;

import ac.boar.anticheat.util.MathUtil;
import ac.boar.anticheat.util.math.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class MathUtilTest {
    // DefaultMoveSystems::horizontalMovement (105144790) moves the player only for an input whose squared length is at least 1e-4, so a stick pushed 0.0099 moves nothing, and one pushed 0.011 moves.
    @Test
    void movesNothingForAnInputShorterThanAHundredth() {
        assertEquals(Vec3.ZERO.toString(), MathUtil.getInputVector(new Vec3(0, 0, 0.0099F), 0.1F, 0).toString());
        assertNotEquals(Vec3.ZERO.toString(), MathUtil.getInputVector(new Vec3(0, 0, 0.011F), 0.1F, 0).toString());
    }
}
