package ac.oomph.boarium.boar;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoariumBoarTest {

    @Test
    void writesAndReadsTheDefaultConfig(@TempDir Path dir) throws Exception {
        Path folder = dir.resolve("boar");

        assertEquals(15000, BoariumBoar.readConfig(folder).maxLatencyWait());
        assertTrue(Files.exists(folder.resolve("config.yml")));
    }

    @Test
    void readsTheConfigThere(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve("config.yml"), "max-latency-wait: 7000\n");

        assertEquals(7000, BoariumBoar.readConfig(dir).maxLatencyWait());
    }

    // boarium always has Boar act, so Boar's own key to only log is not followed.
    @Test
    void warnsThatItDoesNotFollowDisableMitigationsTrue(@TempDir Path dir) throws Exception {
        Path config = dir.resolve("config.yml");
        Files.writeString(config, "disable-mitigations: true\n");
        String log = logOf(() -> BoariumBoar.readConfig(dir));
        assertTrue(log.contains(" WARN ") && log.contains("boarium does not follow disable-mitigations: true in " + config + ": Boar acts on what it finds"), log);
    }

    @Test
    void warnsOfNothingForTheDefaultConfig(@TempDir Path dir) throws Exception {
        Path folder = dir.resolve("boar");
        BoariumBoar.readConfig(folder);
        assertTrue(Files.readString(folder.resolve("config.yml")).contains("disable-mitigations: false"));
        String log = logOf(() -> BoariumBoar.readConfig(folder));
        assertFalse(log.contains("disable-mitigations"), log);
    }

    private interface Read {
        void run() throws Exception;
    }

    // What this logs, which goes to standard error.
    private static String logOf(Read read) throws Exception {
        PrintStream stderr = System.err;
        ByteArrayOutputStream logged = new ByteArrayOutputStream();
        System.setErr(new PrintStream(logged, true, StandardCharsets.UTF_8));
        try {
            read.run();
        } finally {
            System.setErr(stderr);
        }
        return logged.toString(StandardCharsets.UTF_8);
    }

    @Test
    void turnsAwayAConfigItCannotRead(@TempDir Path dir) throws Exception {
        Path config = dir.resolve("config.yml");
        Files.writeString(config, "disabled-checks: [oops\n");
        assertTrue(assertThrows(IOException.class, () -> BoariumBoar.readConfig(dir)).getMessage().startsWith("cannot read Boar's config " + config + ": "));

        Files.writeString(config, "max-latency-wait: soon\n");
        assertThrows(IOException.class, () -> BoariumBoar.readConfig(dir));
    }

    @Test
    void turnsAwayAFileForTheFolder(@TempDir Path dir) throws Exception {
        Path folder = Files.writeString(dir.resolve("boar"), "");

        assertEquals("Boar's data folder " + folder + " is a file", assertThrows(IOException.class, () -> BoariumBoar.readConfig(folder)).getMessage());
    }

    // Checked before Boar starts, which it can only do once in a JVM.
    @Test
    void turnsAwayANegativeAlertLimit(@TempDir Path dir) {
        assertEquals("alertLimit must be 0 or more, got -1", assertThrows(IllegalArgumentException.class, () -> BoariumBoar.start(dir, -1)).getMessage());
    }
}
