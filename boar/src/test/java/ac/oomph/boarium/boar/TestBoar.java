package ac.oomph.boarium.boar;

import ac.boar.anticheat.Boar;
import ac.boar.anticheat.fault.Fault;
import ac.boar.anticheat.fault.FaultListener;
import ac.boar.anticheat.player.BoarPlayer;
import ac.oomph.boarium.client.ClientLogin;
import ac.oomph.boarium.session.Processor;
import ac.oomph.boarium.session.Session;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

// Boar starts once in a JVM, so the test classes share one start.
public final class TestBoar {
    // The identifier of a static seat in the shared Boar's config
    public static final String STATIC_SEAT = "boarium:test_seat";
    private static Function<ClientLogin, Processor> processors;
    // Boar starts only once in a JVM, so a start that failed is the cause of every later one.
    private static Throwable startFailure;
    // The faults Boar reported that no test has taken with expectFault. Boar reports them on each player's event loop.
    private static final List<Fault> FAULTS = new ArrayList<>();
    // A fault that a test causes on purpose needs a place that no other test uses: Boar logs a count line, which expectFault does not take, for a kind that comes again a minute or more after its last line.
    private static final FaultListener COLLECTOR = fault -> {
        synchronized (FAULTS) {
            FAULTS.add(fault);
        }
    };

    private TestBoar() {
    }

    // Marks a server batch as begun for this player, as BoarProcessor does at each packet from the server. Call on the client's event loop.
    public static void openServerBatch(BoarPlayer player) {
        ((BoariumPlayerManager.AckTransport) player.getAckTransport()).serverBatchOpen = true;
    }

    public static Session session(BoarPlayer player) {
        return ((BoariumPlayerManager.BoariumNetworkSession) player.getSession()).session();
    }

    // Whether the console's limit on Boar's flags still keeps a count for this player.
    public static boolean tracksAlertsOf(BoarPlayer player) {
        return ((BoariumPlayerManager) Boar.getInstance().getPlayerManager()).alerts.limiter.tracks(player);
    }

    // Lets Boar warn again about players on a protocol it does not check.
    public static void forgetWarnings() {
        BoariumBoar.WARNED_PROTOCOLS.clear();
    }

    // Writes the counts of the faults that got no line yet.
    public static void flushFaultCounts() {
        Boar.getInstance().getFaultRegistry().flush(true);
    }

    // Drops the faults of the tests before this one.
    public static void forgetFaults() {
        synchronized (FAULTS) {
            FAULTS.clear();
        }
    }

    // Waits for Boar to report a fault in this place, which the test causes on purpose, and takes it, so that assertNoFaults does not fail on it. Fails if there is none within 10 seconds.
    public static Fault expectFault(String place) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (true) {
            synchronized (FAULTS) {
                for (Iterator<Fault> faults = FAULTS.iterator(); faults.hasNext(); ) {
                    Fault fault = faults.next();
                    if (fault.place().equals(place)) {
                        faults.remove();
                        return fault;
                    }
                }
                if (System.nanoTime() >= deadline) {
                    throw new AssertionError("Boar reported no fault in " + place + ", only in " + FAULTS.stream().map(Fault::place).toList());
                }
            }
            Thread.sleep(20);
        }
    }

    // Fails when Boar reported a fault that the test did not take with expectFault.
    public static void assertNoFaults() {
        synchronized (FAULTS) {
            if (!FAULTS.isEmpty()) {
                throw new AssertionError("Boar reported faults the test did not expect, in " + FAULTS.stream().map(Fault::place).toList() + ". The cause is the first one's.", FAULTS.getFirst().cause());
            }
        }
    }

    public static synchronized Function<ClientLogin, Processor> start() throws IOException {
        if (startFailure != null) {
            throw new IllegalStateException("Boar failed to start in an earlier test", startFailure);
        }
        if (processors == null) {
            try {
                Boar.getInstance().getFaultRegistry().register(COLLECTOR);
                Function<ClientLogin, Processor> started = BoariumBoar.start(Files.createTempDirectory(Files.createDirectories(Path.of("build")), "boar"), 1);
                // Moves the collector behind Boar's own listeners, so that a fault is in the log by the time a test takes it.
                Boar.getInstance().getFaultRegistry().register(COLLECTOR);
                Boar.getInstance().getFaultRegistry().unregister(COLLECTOR);
                Boar.getConfig().setStaticSeatIdentifiers(List.of(STATIC_SEAT));
                assertNoFaults();
                processors = started;
            } catch (IOException | RuntimeException | Error e) {
                startFailure = e;
                throw e;
            }
        }
        return processors;
    }
}
