package ac.oomph.boarium.boar;

import ac.boar.anticheat.fault.FaultLimiter;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class FaultLimiterTest {
    private static final long SECOND = TimeUnit.SECONDS.toNanos(1);

    private long now;

    @Test
    void passesTheFirstFaultOfAKindThenOneCountAMinute() {
        FaultLimiter limiter = new FaultLimiter(() -> this.now);
        assertEquals(new FaultLimiter.Held(0, 0), limiter.pass("tick", "Steve"));
        for (int i = 0; i < 4; i++) {
            this.now += SECOND;
            assertNull(limiter.pass("tick", i % 2 == 0 ? "Steve" : "Alex"));
        }
        this.now = 59 * SECOND;
        assertNull(limiter.pass("tick", null));
        // 1 minute after the first fault
        this.now = 60 * SECOND;
        assertEquals(new FaultLimiter.Held(6, 2), limiter.pass("tick", "Steve"));

        // The count starts again.
        this.now = 119 * SECOND;
        assertNull(limiter.pass("tick", "Sam"));
        this.now = 300 * SECOND;
        assertEquals(new FaultLimiter.Held(2, 1), limiter.pass("tick", "Sam"));
    }

    @Test
    void limitsEachKindOnItsOwn() {
        FaultLimiter limiter = new FaultLimiter(() -> this.now);
        assertEquals(new FaultLimiter.Held(0, 0), limiter.pass("tick", "Steve"));
        assertNull(limiter.pass("tick", "Steve"));
        this.now = 30 * SECOND;
        assertEquals(new FaultLimiter.Held(0, 0), limiter.pass("chunk decode", "Steve"));
        this.now = 60 * SECOND;
        assertEquals(new FaultLimiter.Held(2, 2), limiter.pass("tick", "Alex"));
        assertNull(limiter.pass("chunk decode", "Alex"));
        this.now = 90 * SECOND;
        assertEquals(new FaultLimiter.Held(2, 1), limiter.pass("chunk decode", null));
    }

    @Test
    void countsTheFaultsOfSeveralThreads() throws InterruptedException {
        FaultLimiter limiter = new FaultLimiter(() -> this.now);
        AtomicInteger passed = new AtomicInteger();
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            String player = "Player " + i;
            threads.add(new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    if (limiter.pass("tick", player) != null) {
                        passed.incrementAndGet();
                    }
                }
            }));
        }
        for (Thread thread : threads) {
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        assertEquals(1, passed.get());
        this.now = 60 * SECOND;
        assertEquals(new FaultLimiter.Held(8000, 8), limiter.pass("tick", null));
    }

    @Test
    void writesTheCountAndItsPlayers() {
        assertEquals("3 more for 2 players", new FaultLimiter.Held(3, 2).text());
        assertEquals("1 more for 1 player", new FaultLimiter.Held(1, 1).text());
        assertEquals("4 more", new FaultLimiter.Held(4, 0).text());
    }

    @Test
    void givesTheCountsOfABurstThatEnded() {
        FaultLimiter limiter = new FaultLimiter(() -> this.now);
        assertEquals(new FaultLimiter.Held(0, 0), limiter.pass("tick", "Steve"));
        for (int i = 0; i < 5; i++) {
            this.now += SECOND;
            assertNull(limiter.pass("tick", i % 2 == 0 ? "Steve" : "Alex"));
        }
        assertEquals(Map.of(), limiter.held(false));
        this.now = 60 * SECOND;
        assertEquals(Map.of("tick", new FaultLimiter.Held(5, 2)), limiter.held(false));
        assertEquals(Map.of(), limiter.held(true));
        // The minute starts again at that count.
        this.now = 61 * SECOND;
        assertNull(limiter.pass("tick", "Sam"));
        assertEquals(Map.of(), limiter.held(false));
        assertEquals(Map.of("tick", new FaultLimiter.Held(1, 1)), limiter.held(true));
    }
}
