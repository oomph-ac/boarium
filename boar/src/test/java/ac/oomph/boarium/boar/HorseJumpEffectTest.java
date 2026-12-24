package ac.oomph.boarium.boar;

import ac.boar.anticheat.player.data.HorseJumpEffect;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HorseJumpEffectTest {
    // The server gives a horse Jump Boost and, 4 ticks later, one of another level or length. Each packet is acknowledged in the input it was sent in. Boar has the level of the client's horse in each tick.
    @ParameterizedTest(name = "level {0} for {1}, then level {2} for {3}: level {4} for {5} ticks")
    @CsvSource({"5, 20, 2, 100, 5, 20", "2, 20, 5, 10, 5, 14", "2, 20, 2, 10, 2, 20", "2, 20, 2, 40, 2, 44", "2, -1, 2, 5, 2, 60", "2, 20, 2, -1, 2, 60"})
    void keepsTheEffectTheClientKeeps(int level, int duration, int secondLevel, int secondDuration, int kept, int ticks) {
        HorseJumpEffect effect = new HorseJumpEffect();
        effect.trackSpawn();
        effect.update(level - 1, duration, 0, 0);
        for (int i = 0; i < 4; i++) {
            effect.tick();
        }
        effect.update(secondLevel - 1, secondDuration, 4, 4);
        int seen = 4;
        for (effect.tick(); seen < 60 && effect.boost() > 0; effect.tick()) {
            assertEquals(kept * 0.1F, effect.boost());
            seen++;
        }
        assertEquals(ticks, seen);
    }

    // The client had level 5 for 5 ticks from one of the last 3 inputs on, so near its end only the client knows if it still has it and ignores level 1.
    @ParameterizedTest(name = "level 1 for {1}, {0} ticks after level 5: sure {2}")
    @CsvSource({"3, 100, false", "4, 100, false", "4, -1, false", "5, 100, true"})
    void isNotSureOfAnEffectTheClientMayHaveIgnored(int ticks, int duration, boolean known) {
        HorseJumpEffect effect = new HorseJumpEffect();
        effect.trackSpawn();
        effect.update(4, 5, 0, 2);
        for (int i = 0; i < ticks; i++) {
            effect.tick();
        }
        effect.update(0, duration, 2 + ticks, 2 + ticks);
        assertEquals(0.1F, effect.boost());
        assertEquals(known, effect.known());
        for (int i = 0; i < 110; i++) {
            effect.tick();
        }
        assertEquals(known || duration > 0, effect.known());
    }

    // The client of a horse with level 3 for 600 skipped an input, so Boar is not sure that it ignores level 3 for 20. It is not sure either once those 20 are over, and sure again after the 600.
    @Test
    void isNotSureWhileTheFirstEffectMayStillRun() {
        HorseJumpEffect effect = new HorseJumpEffect();
        effect.trackSpawn();
        effect.update(2, 600, 0, 0);
        effect.invalidateClock();
        effect.update(2, 20, 1, 1);
        for (int i = 0; i < 25; i++) {
            effect.tick();
        }
        assertFalse(effect.known());
        assertEquals(0.3F, effect.uncertainActiveBoost());
        for (int i = 0; i < 580; i++) {
            effect.tick();
        }
        assertTrue(effect.known());
        assertEquals(0, effect.boost());
    }
}
