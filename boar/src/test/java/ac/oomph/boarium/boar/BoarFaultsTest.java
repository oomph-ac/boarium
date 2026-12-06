package ac.oomph.boarium.boar;

import ac.boar.anticheat.Boar;
import ac.boar.anticheat.alert.AlertManager;
import ac.boar.anticheat.fault.Fault;
import ac.boar.anticheat.fault.FaultListener;
import ac.boar.api.anticheat.model.Identifiable;
import ac.boar.api.anticheat.model.MessageRecipient;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(NoFaults.class)
class BoarFaultsTest {
    @BeforeAll
    static void start() throws Exception {
        TestBoar.start();
    }

    @Test
    void countsThrowsFromOneLineTogetherAndThrowsFromTwoLinesApart() {
        List<Throwable> oneLine = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            oneLine.add(new IllegalStateException("throw " + i));
        }
        Throwable otherLine = new IllegalStateException("throw 0");
        String kind = Fault.of(null, "the kind test", "a detail", oneLine.get(0)).kind();
        assertEquals("the kind test: java.lang.IllegalStateException at " + BoarFaultsTest.class.getName() + ".countsThrowsFromOneLineTogetherAndThrowsFromTwoLinesApart(BoarFaultsTest.java:" + oneLine.get(0).getStackTrace()[0].getLineNumber() + ")", kind);
        assertEquals(kind, Fault.of(null, "the kind test", "another detail", oneLine.get(1)).kind());
        assertNotEquals(kind, Fault.of(null, "the kind test", "a detail", otherLine).kind());
        assertNotEquals(kind, Fault.of(null, "another place", "a detail", oneLine.get(0)).kind());
    }

    @Test
    void takesTheFrameOfAKindFromOutsideTheJdkAndNetty() {
        Throwable inTheJdk = assertThrows(NullPointerException.class, () -> Objects.requireNonNull(null));
        assertTrue(inTheJdk.getStackTrace()[0].getClassName().startsWith("java."));
        String kind = Fault.of(null, "the kind test", null, inTheJdk).kind();
        assertTrue(kind.startsWith("the kind test: java.lang.NullPointerException at " + BoarFaultsTest.class.getName() + "."), kind);

        Throwable inNetty = new IllegalStateException();
        StackTraceElement boars = new StackTraceElement("ac.boar.Decoder", "read", "Decoder.java", 7);
        inNetty.setStackTrace(new StackTraceElement[]{new StackTraceElement("io.netty.buffer.AbstractByteBuf", "checkIndex", "AbstractByteBuf.java", 1), new StackTraceElement("sun.misc.Unsafe", "get", "Unsafe.java", 2),
                new StackTraceElement("jdk.internal.util.Preconditions", "check", "Preconditions.java", 3), boars, new StackTraceElement("ac.boar.Caller", "call", "Caller.java", 9)});
        assertEquals("the kind test: java.lang.IllegalStateException at " + boars, Fault.of(null, "the kind test", null, inNetty).kind());

        // With only netty's frames, or none, the kind has no frame.
        inNetty.setStackTrace(new StackTraceElement[]{new StackTraceElement("io.netty.buffer.AbstractByteBuf", "checkIndex", "AbstractByteBuf.java", 1)});
        assertEquals("the kind test: java.lang.IllegalStateException", Fault.of(null, "the kind test", null, inNetty).kind());
        inNetty.setStackTrace(new StackTraceElement[0]);
        assertEquals("the kind test: java.lang.IllegalStateException", Fault.of(null, "the kind test", null, inNetty).kind());
        assertEquals("the kind test", Fault.of(null, "the kind test", null, null).kind());
        assertEquals(-1, Fault.of(null, "the kind test", null, null).tick());
    }

    @Test
    void logsAFaultThatNoTestListenerTakes() throws Exception {
        Throwable cause = new IllegalStateException("thrown by the test");
        String n = System.lineSeparator();
        PrintStream stderr = System.err;
        ByteArrayOutputStream logged = new ByteArrayOutputStream();
        System.setErr(new PrintStream(logged, true, StandardCharsets.UTF_8));
        try {
            Boar.getInstance().getFaultRegistry().dispatch(Fault.of(null, "the default listener test", "its detail", cause));
        } finally {
            System.setErr(stderr);
        }
        String log = logged.toString(StandardCharsets.UTF_8);
        assertEquals(1, log.split(" ERROR Boar - Error in the default listener test: its detail \\(Boar went on\\)" + n + "java.lang.IllegalStateException: thrown by the test" + n + "\tat ", -1).length - 1, log);
        assertSame(cause, TestBoar.expectFault("the default listener test").cause());
    }

    @Test
    void failsATestWithAFaultItDidNotExpect() {
        NoFaults check = new NoFaults();
        Throwable cause = new IllegalStateException("thrown by the test");
        check.beforeEach(null);
        assertDoesNotThrow(() -> check.afterEach(null));

        Boar.getInstance().getFaultRegistry().dispatch(Fault.of(null, "the check test", null, cause));
        assertSame(cause, assertThrows(AssertionError.class, () -> check.afterEach(null)).getCause());

        // The next test starts without the fault.
        check.beforeEach(null);
        assertDoesNotThrow(() -> check.afterEach(null));
    }

    @Test
    void writesTheHeldCountsWhenBoariumStops() throws Exception {
        PrintStream stderr = System.err;
        ByteArrayOutputStream logged = new ByteArrayOutputStream();
        System.setErr(new PrintStream(logged, true, StandardCharsets.UTF_8));
        try {
            for (int i = 0; i < 3; i++) {
                Boar.getInstance().getFaultRegistry().dispatch(Fault.of(null, "the stop test", null, new IllegalStateException("thrown by the test")));
            }
            BoariumBoar.stop();
        } finally {
            System.setErr(stderr);
        }
        String log = logged.toString(StandardCharsets.UTF_8);
        assertTrue(log.contains(" ERROR Boar - Error in the stop test: java.lang.IllegalStateException at "), log);
        assertTrue(log.contains(", 2 more" + System.lineSeparator()), log);
        for (int i = 0; i < 3; i++) {
            TestBoar.expectFault("the stop test");
        }
    }

    // Boar's own thread asks each fault listener for its counts, so that the counts of a burst that stopped are written.
    @Test
    void asksTheListenersForTheirCountsOnItsOwn() throws Exception {
        CountDownLatch asked = new CountDownLatch(1);
        FaultListener listener = new FaultListener() {
            @Override
            public void onFault(Fault fault) {
            }

            @Override
            public void flush(boolean all) {
                if (!all) {
                    asked.countDown();
                }
            }
        };
        Boar.getInstance().getFaultRegistry().register(listener);
        try {
            assertTrue(asked.await(15, TimeUnit.SECONDS));
        } finally {
            Boar.getInstance().getFaultRegistry().unregister(listener);
        }
    }

    @Test
    void alertsTheOtherStaffWhenOneThrowsAndLogsItOnce() {
        AlertManager alerts = Boar.getInstance().getAlertManager();
        List<String> messages = new ArrayList<>();
        List<MessageRecipient> staff = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            staff.add(new Staff(UUID.randomUUID(), messages, i == 1));
        }
        PrintStream stderr = System.err;
        ByteArrayOutputStream logged = new ByteArrayOutputStream();
        System.setErr(new PrintStream(logged, true, StandardCharsets.UTF_8));
        staff.forEach(alerts::addAlert);
        try {
            assertDoesNotThrow(() -> alerts.alert("the alert test"));
            assertDoesNotThrow(() -> alerts.alert("the alert test"));
            assertEquals(6, messages.size(), messages.toString());
            assertDoesNotThrow(() -> alerts.alertToPlayers(staff, "the alert test"));
            assertEquals(9, messages.size(), messages.toString());
        } finally {
            staff.forEach(alerts::removeAlert);
            System.setErr(stderr);
        }
        String log = logged.toString(StandardCharsets.UTF_8);
        assertEquals(1, log.split(" ERROR Boar - alert recipient ", -1).length - 1, log);
        assertTrue(log.contains(" ERROR Boar - alert recipient " + Staff.class.getName() + " threw" + System.lineSeparator() + "java.lang.IllegalStateException: thrown by the test"), log);
    }

    // Someone who has Boar's alerts on, and may throw at each one.
    private record Staff(UUID uuid, List<String> messages, boolean throwing) implements MessageRecipient, Identifiable {
        @Override
        public String name() {
            return "Staff";
        }

        @Override
        public void sendMessage(String message) {
            if (this.throwing) {
                throw new IllegalStateException("thrown by the test");
            }
            this.messages.add(message);
        }
    }
}
