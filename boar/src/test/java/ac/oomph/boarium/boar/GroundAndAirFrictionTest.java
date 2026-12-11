package ac.oomph.boarium.boar;

import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.anticheat.prediction.engine.impl.GroundAndAirPredictionEngine;
import ac.boar.anticheat.util.math.Vec3;
import ac.boar.api.anticheat.model.NetworkSession;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(NoFaults.class)
class GroundAndAirFrictionTest {
    @BeforeAll
    static void start() throws Exception {
        TestBoar.start();
    }

    // MobMovementFriction::tickNormalFriction<Ground/Air> (105b713bc, 105b738f4) zeroes a horizontal velocity of at most FLT_EPSILON (1.1920929E-7), and multiplies a larger one by the friction, here the ground's 0.6 times 0.91.
    @Test
    void zeroesAHorizontalVelocityOfAtMostFltEpsilon() {
        BoarPlayer player = new BoarPlayer(new Offline(), null, null, null, null, null, null, Map.of(), false);
        player.stateVector.velocity = new Vec3(1.1920929E-7F, 0, 0.5F);
        new GroundAndAirPredictionEngine(player, Vec3.ZERO, 1).finalizeMovement();
        assertEquals(0, player.stateVector.velocity.x);
        assertEquals(0.5F * 0.6F * 0.91F, player.stateVector.velocity.z);
    }

    private record Offline() implements NetworkSession {
        @Override
        public String name() {
            return "Tester";
        }

        @Override
        public UUID uuid() {
            return new UUID(0, 0);
        }

        @Override
        public void sendMessage(String message) {
        }

        @Override
        public boolean hasPermission(String permission) {
            return false;
        }

        @Override
        public boolean isClosed() {
            return false;
        }

        @Override
        public void disconnect(String reason) {
        }

        @Override
        public boolean requiresPingMagnitude() {
            return false;
        }

        @Override
        public int protocolVersion() {
            return 0;
        }
    }
}
