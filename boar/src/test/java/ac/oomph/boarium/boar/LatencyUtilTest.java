package ac.oomph.boarium.boar;

import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.anticheat.util.LatencyUtil;
import ac.boar.api.anticheat.model.NetworkSession;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(NoFaults.class)
class LatencyUtilTest {
    private static final long MS = 1_000_000L;

    @BeforeAll
    static void start() throws Exception {
        TestBoar.start();
    }

    // How long the oldest latency packet without an answer had waited when the input came: none, then one sent 1.2 s before, then none again once answered.
    @Test
    void measuresHowLongTheOldestUnansweredLatencyPacketWaitedAtTheInput() {
        BoarPlayer player = new BoarPlayer(new Offline(), null, null, null, null, null, null, Map.of(), false);
        LatencyUtil latency = player.getLatencyUtil();
        player.inputArrivalNs = System.nanoTime();
        latency.observeInputArrival(player.inputArrivalNs);
        assertEquals(0, latency.answerWaitNs());

        latency.queue(1, true);
        long sent = System.nanoTime();
        player.inputArrivalNs = sent + 1200 * MS;
        latency.observeInputArrival(player.inputArrivalNs);
        assertTrue(latency.answerWaitNs() >= 1190 * MS && latency.answerWaitNs() <= 1250 * MS, latency.answerWaitNs() / MS + " ms");

        latency.onResponse(1);
        player.inputArrivalNs = System.nanoTime();
        latency.observeInputArrival(player.inputArrivalNs);
        assertEquals(0, latency.answerWaitNs());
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
