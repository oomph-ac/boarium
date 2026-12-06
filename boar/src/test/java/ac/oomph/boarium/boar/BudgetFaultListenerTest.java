package ac.oomph.boarium.boar;

import ac.boar.anticheat.Boar;
import ac.boar.anticheat.fault.BudgetFaultListener;
import ac.boar.anticheat.fault.Fault;
import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.api.anticheat.model.Identifiable;
import ac.boar.api.anticheat.model.MessageRecipient;
import ac.boar.api.anticheat.model.NetworkSession;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Boar's own config holds 20 faults within a second, 3 seconds for the faults of packets to the client, 4 for a lost state change, and 5 players within a minute for a shared fault.
@ExtendWith(NoFaults.class)
class BudgetFaultListenerTest {
    private static final long MILLISECOND = TimeUnit.MILLISECONDS.toNanos(1);

    private final AtomicLong now = new AtomicLong();
    private final BudgetFaultListener listener = new BudgetFaultListener(this.now::get);

    @BeforeAll
    static void start() throws Exception {
        TestBoar.start();
    }

    @Test
    void keepsAPlayerAtNineteenFaultsWithinASecondAndRemovesItAtTwenty() {
        Player player = player(false);
        for (int i = 0; i < 19; i++) {
            this.now.set(i * 50 * MILLISECOND);
            this.listener.onFault(Fault.of(player.boar(), "the budget test", null, null));
        }
        assertEquals(List.of(), player.removals());

        this.now.set(999 * MILLISECOND);
        this.listener.onFault(Fault.of(player.boar(), "the budget test", null, null));
        assertEquals(1, player.removals().size());
        assertTrue(player.removals().getFirst().endsWith(" Something went wrong. Please join again."), player.removals().getFirst());
    }

    // As for a player moved to another server.
    @Test
    void startsTheCountAgainForAPlayerItForgets() {
        Player player = player(false);
        for (int i = 0; i < 19; i++) {
            this.listener.onFault(Fault.of(player.boar(), "the budget test", null, null));
        }
        this.listener.forget(player.boar());
        this.listener.onFault(Fault.of(player.boar(), "the budget test", null, null));
        assertEquals(List.of(), player.removals());
    }

    // The first fault is a second old at the twentieth.
    @Test
    void keepsAPlayerWhoseTwentiethFaultComesASecondAfterTheFirst() {
        Player player = player(false);
        for (int i = 0; i < 20; i++) {
            this.now.set(i * 1000L / 19 * MILLISECOND);
            this.listener.onFault(Fault.of(player.boar(), "the budget test", null, null));
        }
        assertEquals(List.of(), player.removals());
    }

    // 20 faults a second, which would remove the player at once for faults of its own.
    @Test
    void removesForFaultsOfPacketsToTheClientOnlyOnceTheirRateHeldForThreeSeconds() {
        Player player = player(false);
        for (int i = 0; i < 60; i++) {
            this.now.set(i * 50 * MILLISECOND);
            this.listener.onFault(serverFault(player, Fault.Action.DROPPED));
        }
        assertEquals(List.of(), player.removals());

        this.now.set(3000 * MILLISECOND);
        this.listener.onFault(serverFault(player, Fault.Action.DROPPED));
        assertEquals(1, player.removals().size());
    }

    // A pause longer than the window ends the rate, so the three seconds begin again.
    @Test
    void beginsTheThreeSecondsAgainAfterAPause() {
        Player player = player(false);
        for (int i = 0; i < 40; i++) {
            this.now.set(i * 50 * MILLISECOND);
            this.listener.onFault(serverFault(player, Fault.Action.DROPPED));
        }
        for (int i = 0; i < 40; i++) {
            this.now.set(4000 * MILLISECOND + i * 50 * MILLISECOND);
            this.listener.onFault(serverFault(player, Fault.Action.DROPPED));
        }
        assertEquals(List.of(), player.removals());
    }

    // 10 faults a second, which is half the rate, unless each counts as 4.
    @Test
    void countsALostStateChangeAsFourFaults() {
        Player lost = player(false);
        Player dropped = player(false);
        for (int i = 0; i <= 30; i++) {
            this.now.set(i * 100 * MILLISECOND);
            this.listener.onFault(serverFault(lost, Fault.Action.STATE_LOST));
            this.listener.onFault(serverFault(dropped, Fault.Action.DROPPED));
        }
        assertEquals(1, lost.removals().size());
        assertEquals(List.of(), dropped.removals());
    }

    @Test
    void neverRemovesAPlayerWithMitigationsOff() {
        Player player = player(true);
        for (int i = 0; i < 100; i++) {
            this.listener.onFault(Fault.of(player.boar(), "the budget test", null, null));
            this.listener.onFault(serverFault(player, Fault.Action.STATE_LOST));
        }
        assertEquals(List.of(), player.removals());
    }

    // Each of 5 players gets 30 faults of one kind in a second, taking turns.
    @Test
    void alertsTheStaffOnceOfAFaultFivePlayersGetAndRemovesNoneOfThem() throws Exception {
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            players.add(player(false));
        }
        List<String> alerts = new CopyOnWriteArrayList<>();
        Staff staff = new Staff(UUID.randomUUID(), alerts);
        Boar.getInstance().getAlertManager().addAlert(staff);
        try {
            for (int i = 0; i < 30; i++) {
                this.now.set(i * 30 * MILLISECOND);
                for (Player player : players) {
                    this.listener.onFault(Fault.of(player.boar(), "the shared test", null, null, Fault.Action.DROPPED, false));
                }
            }
        } finally {
            Boar.getInstance().getAlertManager().removeAlert(staff);
        }
        for (Player player : players) {
            assertEquals(List.of(), player.removals());
        }
        assertEquals(List.of("Boar > Error in the shared test, for 5 players (Boar dropped the packet)"), alerts.stream().map(alert -> alert.replaceAll("§.", "")).toList());
        assertEquals(Fault.Action.DROPPED, TestBoar.expectFault("the shared test, for 5 players").action());
    }

    // A shared kind ends once its players got it longer ago than the window, and the budget counts it again.
    @Test
    void countsAKindAgainOnceItIsNoLongerShared() throws Exception {
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            players.add(player(false));
        }
        for (Player player : players) {
            this.listener.onFault(Fault.of(player.boar(), "the shared test that ends", null, null));
        }
        TestBoar.expectFault("the shared test that ends, for 5 players");

        Player first = players.getFirst();
        for (int i = 0; i < 20; i++) {
            this.now.set(TimeUnit.MINUTES.toNanos(1) + i * MILLISECOND);
            this.listener.onFault(Fault.of(first.boar(), "the shared test that ends", null, null));
        }
        assertEquals(1, first.removals().size());
    }

    // Four of the five players have mitigations off, as most on Sentinel: they count toward the shared fault, so the one with mitigations on is not removed.
    @Test
    void countsPlayersWithMitigationsOffTowardASharedFault() throws Exception {
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            players.add(player(i > 0));
        }
        for (int i = 0; i < 30; i++) {
            this.now.set(i * 30 * MILLISECOND);
            for (Player player : players) {
                this.listener.onFault(Fault.of(player.boar(), "the shared test with mitigations off", null, null));
            }
        }
        assertEquals(List.of(), players.getFirst().removals());
        TestBoar.expectFault("the shared test with mitigations off, for 5 players");
    }

    @Test
    void removesNobodyWhenTheCountIsZero() {
        int count = Boar.getConfig().faultRemovalCount();
        Boar.getConfig().setFaultRemovalCount(0);
        try {
            Player player = player(false);
            for (int i = 0; i < 100; i++) {
                this.listener.onFault(Fault.of(player.boar(), "the budget test", null, null));
            }
            assertEquals(List.of(), player.removals());
        } finally {
            Boar.getConfig().setFaultRemovalCount(count);
        }
    }

    private static Fault serverFault(Player player, Fault.Action action) {
        return Fault.of(player.boar(), "the server budget test", null, null, action, true);
    }

    // A player of Boar with no connection, which records each time Boar sends it off the server.
    private static Player player(boolean mitigationsOff) {
        List<String> removals = new CopyOnWriteArrayList<>();
        BoarPlayer boar = new BoarPlayer(new Session(UUID.randomUUID(), removals), null, null, null, null, null, null, Map.of(), mitigationsOff);
        return new Player(boar, removals);
    }

    private record Player(BoarPlayer boar, List<String> removals) {
    }

    private record Session(UUID uuid, List<String> removals) implements NetworkSession {
        @Override
        public String name() {
            return "Budget";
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
            throw new AssertionError("Boar removes a player for faults only from its server");
        }

        @Override
        public void disconnectFromServer(String reason) {
            this.removals.add(reason);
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

    private record Staff(UUID uuid, List<String> messages) implements MessageRecipient, Identifiable {
        @Override
        public String name() {
            return "Staff";
        }

        @Override
        public void sendMessage(String message) {
            this.messages.add(message);
        }
    }
}
