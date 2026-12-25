package ac.oomph.boarium.boar;

import ac.boar.anticheat.ack.types.UpdateAttributesAck;
import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.anticheat.prediction.engine.impl.GroundAndAirPredictionEngine;
import ac.boar.anticheat.util.math.Vec3;
import ac.boar.api.anticheat.model.NetworkSession;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.cloudburstmc.protocol.bedrock.codec.v944.Bedrock_v944;
import org.cloudburstmc.protocol.bedrock.codec.v975.Bedrock_v975;
import org.cloudburstmc.protocol.bedrock.data.AttributeData;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;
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
        BoarPlayer player = new BoarPlayer(new Offline(Bedrock_v2225.CODEC.getProtocolVersion()), null, null, null, false);
        player.stateVector.velocity = new Vec3(1.1920929E-7F, 0, 0.5F);
        new GroundAndAirPredictionEngine(player, Vec3.ZERO, null).finalizeMovement(null);
        assertEquals(0, player.stateVector.velocity.x);
        assertEquals(0.5F * 0.6F * 0.91F, player.stateVector.velocity.z);
    }

    // The friction and air drag modifiers came with 1.26.20, so an older client does not take them.
    @Test
    void takesTheModifiersOnlyFrom12620() {
        for (int protocol : new int[] {Bedrock_v944.CODEC.getProtocolVersion(), Bedrock_v975.CODEC.getProtocolVersion()}) {
            BoarPlayer player = new BoarPlayer(new Offline(protocol), null, null, null, false);
            new UpdateAttributesAck(List.of(new AttributeData("minecraft:friction_modifier", 0, 256, 2, 1), new AttributeData("minecraft:air_drag_modifier", 0, 256, 3, 1))).apply(player);
            player.stateVector.velocity = new Vec3(0, 0, 0.5F);
            new GroundAndAirPredictionEngine(player, Vec3.ZERO, null).finalizeMovement(null);
            boolean old = protocol == Bedrock_v944.CODEC.getProtocolVersion();
            assertEquals(old ? 0.5F * 0.6F * 0.91F : 0.5F * (1 - 0.4F * 2) * (1 - 0.09F * 3), player.stateVector.velocity.z, 1.0E-7);
            assertEquals(-0.08F * (old ? 0.98F : 1 - 0.02F * 3), player.stateVector.velocity.y, 1.0E-7);
        }
    }

    private record Offline(@Override int protocolVersion) implements NetworkSession {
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
    }
}
