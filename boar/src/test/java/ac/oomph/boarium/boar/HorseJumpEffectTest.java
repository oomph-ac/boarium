package ac.oomph.boarium.boar;

import ac.boar.anticheat.player.data.HorseJumpEffect;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
