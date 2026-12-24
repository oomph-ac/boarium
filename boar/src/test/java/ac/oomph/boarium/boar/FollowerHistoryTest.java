package ac.oomph.boarium.boar;

import ac.boar.anticheat.prediction.vehicle.FollowerHistory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FollowerHistoryTest {
    private static final long TICK_NS = 50_000_000L;

    // A mount that stands still gets a move to its own place, once soon after its spawn and once much later. The client takes steps towards the move from the second tick after it to the 19th (measured on a real client).
    @Test
    void takesStepsTowardsAMoveUpToTheNineteenthTick() {
        FollowerHistory history = new FollowerHistory(0, 1, 2, 3, 0, 0, new FollowerHistory.ArrivalClock());
        history.addMove(0, 0, 0, 1, 2, 3, 0, 0, true, true);
        long tick = 0;
        for (int still : new int[]{100, 200}) {
            for (int i = 0; i < still; i++) {
                history.tick(++tick * TICK_NS, tick * TICK_NS, tick);
            }
            long moved = tick * TICK_NS + 1;
            history.addMove(moved, moved, moved, 1, 2, 3, 0, 0, true, false);
            for (int i = 1; i <= 25; i++) {
                history.tick(++tick * TICK_NS, tick * TICK_NS, tick);
                assertEquals(i >= 2 && i <= 19, history.stepped(), "tick " + i + " after the move");
            }
        }
    }

    // The server pushes a mob that stood at 2.5 for long, and moves it to 2.9 some inputs later (0: behind the push in the same batch, "front": in front of it). The client draws a mob as it was up to 800 ms ago, so a move behind the push waits.
    // places: where the mob is in each input, from the first one in which it moves, as measured on a real client.
    @ParameterizedTest(name = "move {0}")
    @CsvSource({"front, 3, 2.6333 2.7222 2.7815 2.8210 2.8473", "0, 20, 2.6333 2.7667 2.9000 2.9000", "1, 19, 2.6333 2.7667 2.9000 2.9000", "2, 19, 2.6333 2.7222 2.8111 2.9000",
            "3, 19, 2.6333 2.7222 2.7815 2.8407 2.9000", "4, 19, 2.6333 2.7222 2.7815 2.8210 2.8605 2.9000", "5, 19, 2.6333 2.7222 2.7815 2.8210 2.8473 2.8737 2.9000",
            "8, 19, 2.6333 2.7222 2.7815 2.8210 2.8473 2.8649 2.8766 2.8844", "16, 19, 2.6333 2.7222 2.7815 2.8210 2.8473 2.8649 2.8766 2.8844", "17, 20, 2.6333 2.7222 2.7815",
            "18, 21, 2.6333 2.7222 2.7815", "20, 23, 2.6333 2.7222 2.7815", "24, 27, 2.6333 2.7222 2.7815"})
    void aPushHoldsALaterMoveBack(String move, int firstGlide, String places) {
        FollowerHistory history = new FollowerHistory(0, 2.5F, 0, 0, 0, 0, new FollowerHistory.ArrivalClock());
        history.addMove(0, 0, 0, 2.5F, 0, 0, 0, 0, true, true);
        long tick = 0;
        while (tick < 100) {
            history.tick(++tick * TICK_NS, tick * TICK_NS, tick);
        }
        boolean inFront = move.equals("front");
        int moveInput = inFront ? 0 : Integer.parseInt(move);
        String[] glide = places.split(" ");
        for (int input = 0; input < firstGlide + glide.length; input++) {
            if (input > 0) {
                assertEquals(input < firstGlide ? 2.5F : Float.parseFloat(glide[input - firstGlide]), history.renderX(), 6.0E-5F, "input " + input);
            }
            long now = tick * TICK_NS + TICK_NS / 2;
            if (input == moveInput && inFront) {
                history.addMove(now, now, now, 2.9F, 0, 0, 0, 0, true, false);
            }
            if (input == 0) {
                history.addMotion(now, now, now, false);
            }
            if (input == moveInput && !inFront) {
                history.addMove(now, now, now, 2.9F, 0, 0, 0, 0, true, false);
            }
            history.tick(++tick * TICK_NS, tick * TICK_NS, tick);
        }
    }
}
