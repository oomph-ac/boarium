package ac.oomph.boarium.boar;

import ac.boar.anticheat.packets.input.AuthInputPackets;
import ac.boar.anticheat.prediction.TickSystems;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// The tick of one input runs the steps of the table in MOVEMENT_TICK_SYSTEMS.md, in its order, and the retries run again only the steps it marks R.
class InputTickSystemsTest {
    @Test
    void runsTheStepsOfTheTableInItsOrder() throws Exception {
        TickSystems<?> systems = systems();
        assertEquals(List.of(
                "Boar: ItemInUse.preTick",
                "Player::normalTick, the sleep",
                "Boar: the input of the packet",
                "CurrentSwimAmountSystem",
                "ClientInputUpdateSystem, SneakingSystem",
                "SprintTriggerSystem",
                "SneakTriggerSystem",
                "SwimTriggerSystem",
                "GlideTriggerSystem",
                "Boar: crawl",
                "FlyTriggerSystem",
                "SpinAttackSystem",
                "StopGlidingIntentSystem",
                "Boar: START_USING_ITEM",
                "Boar: the sprint after the server stopped it",
                "UpdateHorizontalPoseSystem, VanillaOffsetSystem",
                "SprintTriggerSystem, the stop",
                "Boar: the claim of the packet",
                "Boar: ack debug",
                "InitialTickFilterSystem::ValidChunkFilter",
                "Boar: MovementTrace.begin",
                "Boar: Reach.validatePending",
                "Boar: BoarPlayer.tick",
                "VehicleManagementSystems",
                "Boar: follower histories, then DolphinBoostSystem",
                "Boar: path of the input",
                "Boar: start velocity",
                "ActorNormalTickSystems",
                "EntityInsideSystem",
                "MoveTowardsClosestSpaceSystem",
                "BlockClimberSystem",
                "BlockPosNotificationSystem",
                "Boar: prediction result",
                "Boar: SpinHitRetry",
                "Boar: DolphinBoost.retry",
                "Boar: CollisionRetry",
                "Boar: BoatTopRetry",
                "Boar: EarlyVelocityRetry",
                "LocalPlayer::aiStep, the stop of a flight that landed",
                "Boar: Prediction.onPredictedInput",
                "Boar: chunks after the move",
                "TickMovementEffectsSystem",
                "Boar: MovementJudge.judge",
                "TickMobEffectsSystem"), systems.names());
        assertEquals(List.of("Boar: start velocity", "ActorNormalTickSystems", "EntityInsideSystem", "MoveTowardsClosestSpaceSystem", "BlockClimberSystem", "BlockPosNotificationSystem", "Boar: prediction result"), systems.names(TickSystems.Category.RERUN_BY_RETRY));
    }

    private static TickSystems<?> systems() throws ReflectiveOperationException {
        Field field = AuthInputPackets.class.getDeclaredField("systems");
        field.setAccessible(true);
        return (TickSystems<?>) field.get(new AuthInputPackets());
    }
}
