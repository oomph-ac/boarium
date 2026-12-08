package ac.oomph.boarium.boar.entity;

import ac.boar.anticheat.entity.EntityContext;
import ac.boar.anticheat.entity.EntityRegistry;
import ac.boar.anticheat.entity.EntitySystems;
import ac.boar.anticheat.entity.SystemInfo;
import ac.boar.anticheat.entity.component.HorizontalCollisionFlagComponent;
import ac.boar.anticheat.entity.component.OnGroundFlagComponent;
import ac.boar.anticheat.entity.component.VerticalCollisionFlagComponent;
import ac.boar.anticheat.entity.component.WasInLavaFlagComponent;
import ac.boar.anticheat.entity.component.WasInWaterFlagComponent;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class EntitySystemsTest {
    private static List<EntityContext> tick(EntityRegistry registry, SystemInfo info) {
        List<EntityContext> ran = new ArrayList<>();
        EntitySystems systems = new EntitySystems();
        systems.registerTickingSystem(info, (r, entity) -> ran.add(entity));
        systems.tick(registry);
        return ran;
    }

    @Test
    void runsTheSystemsInTheOrderOfRegistrationOnEachEntity() {
        EntityRegistry registry = new EntityRegistry();
        EntityContext player = registry.createEntity();
        EntityContext vehicle = registry.createEntity();
        Map<EntityContext, String> names = Map.of(player, "player", vehicle, "vehicle");

        List<String> ran = new ArrayList<>();
        EntitySystems systems = new EntitySystems();
        for (String name : List.of("SetPreviousPositionSystem", "MobJumpSystem", "ActorMoveSystem")) {
            systems.registerTickingSystem(new SystemInfo(name, List.of(), List.of(), List.of(), List.of()), (r, entity) -> {
                assertSame(registry, r);
                ran.add(name + " " + names.get(entity));
            });
        }
        systems.tick(registry);

        assertEquals(List.of("SetPreviousPositionSystem player", "SetPreviousPositionSystem vehicle", "MobJumpSystem player", "MobJumpSystem vehicle",
                "ActorMoveSystem player", "ActorMoveSystem vehicle"), ran);
    }

    @Test
    void runsASystemOnlyOnTheEntitiesThatHaveEachIncludedComponent() {
        EntityRegistry registry = new EntityRegistry();
        EntityContext both = registry.createEntity();
        both.addOrRemoveComponent(OnGroundFlagComponent.TYPE, true);
        both.addComponent(HorizontalCollisionFlagComponent.TYPE, new HorizontalCollisionFlagComponent());
        EntityContext noFlag = registry.createEntity();
        noFlag.addComponent(HorizontalCollisionFlagComponent.TYPE, new HorizontalCollisionFlagComponent());
        EntityContext noData = registry.createEntity();
        noData.addOrRemoveComponent(OnGroundFlagComponent.TYPE, true);

        SystemInfo info = new SystemInfo("FinalizeMoveSystem", List.of(OnGroundFlagComponent.TYPE, HorizontalCollisionFlagComponent.TYPE), List.of(), List.of(),
                List.of(HorizontalCollisionFlagComponent.TYPE));
        assertEquals(List.of(both), tick(registry, info));

        noFlag.addOrRemoveComponent(OnGroundFlagComponent.TYPE, true);
        both.removeComponent(HorizontalCollisionFlagComponent.TYPE);
        assertEquals(List.of(noFlag), tick(registry, info));
    }

    @Test
    void skipsTheEntitiesThatHaveAnExcludedComponent() {
        EntityRegistry registry = new EntityRegistry();
        EntityContext dry = registry.createEntity();
        dry.addOrRemoveComponent(OnGroundFlagComponent.TYPE, true);
        EntityContext wet = registry.createEntity();
        wet.addOrRemoveComponent(OnGroundFlagComponent.TYPE, true);
        wet.addOrRemoveComponent(WasInWaterFlagComponent.TYPE, true);

        SystemInfo info = new SystemInfo("GroundTravelSystem", List.of(OnGroundFlagComponent.TYPE), List.of(WasInWaterFlagComponent.TYPE), List.of(), List.of());
        assertEquals(List.of(dry), tick(registry, info));

        wet.addOrRemoveComponent(WasInWaterFlagComponent.TYPE, false);
        assertEquals(List.of(dry, wet), tick(registry, info));
    }

    @Test
    void runsOnAnEntityThatLacksAComponentTheSystemReads() {
        EntityRegistry registry = new EntityRegistry();
        EntityContext entity = registry.createEntity();
        entity.addOrRemoveComponent(OnGroundFlagComponent.TYPE, true);

        SystemInfo info = new SystemInfo("GroundTravelSystem", List.of(OnGroundFlagComponent.TYPE), List.of(), List.of(WasInLavaFlagComponent.TYPE, HorizontalCollisionFlagComponent.TYPE),
                List.of(VerticalCollisionFlagComponent.TYPE));
        assertEquals(List.of(entity), tick(registry, info));
    }
}
