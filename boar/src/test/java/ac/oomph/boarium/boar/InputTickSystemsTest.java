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
                "ActorLinkSystem",
                "Boar: ItemInUse.preTick",
                "Player::normalTick, the sleep",
                "Boar: the input of the packet",
                "CurrentSwimAmountSystem",
                "ClientInputUpdateSystem",
                "SpinAttackSystem",
                "Boar: START_USING_ITEM",
                "SprintTriggerSystem",
                "Boar: the sprint after the server stopped it",
                "SprintTriggerSystem, the stop",
                "FlyTriggerSystem",
                "GlideTriggerSystem",
                "StopGlidingIntentSystem",
                "SneakTriggerSystem",
                "UpdateHorizontalPoseSystem, VanillaOffsetSystem",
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
                "LiquidBlocksFetch, InWaterSensingSystem",
                "UnderWaterSensingSystem",
                "Boar: the end of a swim out of the water",
                "SpinAttackSystem, the launch and the end",
                "ClientInputUpdateSystem, the move vector",
                "ItemUseSlowdownApplySystem",
                "VerticalFlySpeedControlSystem",
                "WaterSinkInputSystem",
                "ScaffoldingActionSystem",
                "MobJumpSystem",
                "UpdateOnewayCollisionsSystem",
                "SwimControlSystem",
                "ActorTravelSystems",
                "ActorMoveSystem",
                "MobMovementClimb to MobMovementFriction",
                "MobMovementClimbOutOfLiquid",
                "GeyserBoostSystem",
                "Boar: the drawn place of an exit",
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
        assertEquals(List.of("Boar: start velocity", "LiquidBlocksFetch, InWaterSensingSystem", "UnderWaterSensingSystem", "Boar: the end of a swim out of the water", "SpinAttackSystem, the launch and the end", "ClientInputUpdateSystem, the move vector", "ItemUseSlowdownApplySystem", "VerticalFlySpeedControlSystem", "WaterSinkInputSystem", "ScaffoldingActionSystem", "MobJumpSystem", "UpdateOnewayCollisionsSystem", "SwimControlSystem", "ActorTravelSystems", "ActorMoveSystem", "MobMovementClimb to MobMovementFriction", "MobMovementClimbOutOfLiquid", "GeyserBoostSystem", "Boar: the drawn place of an exit", "EntityInsideSystem", "MoveTowardsClosestSpaceSystem", "BlockClimberSystem", "BlockPosNotificationSystem", "Boar: prediction result"), systems.names(TickSystems.Category.RERUN_BY_RETRY));
    }

    private static TickSystems<?> systems() throws ReflectiveOperationException {
        Field field = AuthInputPackets.class.getDeclaredField("systems");
        field.setAccessible(true);
        return (TickSystems<?>) field.get(new AuthInputPackets());
    }
}
