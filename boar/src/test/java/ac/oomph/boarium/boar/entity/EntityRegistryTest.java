package ac.oomph.boarium.boar.entity;

import ac.boar.anticheat.entity.EntityContext;
import ac.boar.anticheat.entity.EntityRegistry;
import ac.boar.anticheat.entity.component.HorizontalCollisionFlagComponent;
import ac.boar.anticheat.entity.component.OnGroundFlagComponent;
import ac.boar.anticheat.entity.component.WasInWaterFlagComponent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntityRegistryTest {
    @Test
    void holdsTheEntitiesInTheOrderOfCreation() {
        EntityRegistry registry = new EntityRegistry();
        EntityContext player = registry.createEntity();
        EntityContext vehicle = registry.createEntity();
        assertEquals(List.of(player, vehicle), registry.getEntities());
        assertSame(registry, player.getRegistry());
        assertThrows(UnsupportedOperationException.class, () -> registry.getEntities().clear());

        registry.destroyEntity(vehicle);
        assertEquals(List.of(player), registry.getEntities());
        assertThrows(IllegalArgumentException.class, () -> registry.destroyEntity(vehicle));
        assertThrows(IllegalArgumentException.class, () -> new EntityRegistry().destroyEntity(player));
        IllegalStateException destroyed = assertThrows(IllegalStateException.class, () -> vehicle.hasComponent(HorizontalCollisionFlagComponent.TYPE));
        assertEquals("The entity was destroyed", destroyed.getMessage());
        assertThrows(IllegalStateException.class, () -> vehicle.tryGetComponent(HorizontalCollisionFlagComponent.TYPE));
        assertThrows(IllegalStateException.class, () -> vehicle.addOrRemoveComponent(OnGroundFlagComponent.TYPE, true));
    }

    @Test
    void addsGetsAndRemovesAComponent() {
        EntityContext entity = new EntityRegistry().createEntity();
        assertNull(entity.tryGetComponent(HorizontalCollisionFlagComponent.TYPE));
        assertFalse(entity.hasComponent(HorizontalCollisionFlagComponent.TYPE));
        assertThrows(IllegalStateException.class, () -> entity.getComponent(HorizontalCollisionFlagComponent.TYPE));

        HorizontalCollisionFlagComponent collision = entity.addComponent(HorizontalCollisionFlagComponent.TYPE, new HorizontalCollisionFlagComponent());
        collision.x = true;
        assertSame(collision, entity.getComponent(HorizontalCollisionFlagComponent.TYPE));
        assertSame(collision, entity.tryGetComponent(HorizontalCollisionFlagComponent.TYPE));
        assertTrue(entity.hasComponent(HorizontalCollisionFlagComponent.TYPE));
        assertThrows(IllegalStateException.class, () -> entity.addComponent(HorizontalCollisionFlagComponent.TYPE, new HorizontalCollisionFlagComponent()));
        assertThrows(NullPointerException.class, () -> new EntityRegistry().createEntity().addComponent(HorizontalCollisionFlagComponent.TYPE, null));

        entity.removeComponent(HorizontalCollisionFlagComponent.TYPE);
        assertNull(entity.tryGetComponent(HorizontalCollisionFlagComponent.TYPE));
        entity.removeComponent(HorizontalCollisionFlagComponent.TYPE);
    }

    @Test
    void addsAndRemovesAFlagComponent() {
        EntityContext entity = new EntityRegistry().createEntity();
        EntityContext other = entity.getRegistry().createEntity();
        entity.addOrRemoveComponent(OnGroundFlagComponent.TYPE, true);
        other.addOrRemoveComponent(OnGroundFlagComponent.TYPE, true);
        assertTrue(entity.hasComponent(OnGroundFlagComponent.TYPE));
        assertFalse(entity.hasComponent(WasInWaterFlagComponent.TYPE));
        assertSame(entity.getComponent(OnGroundFlagComponent.TYPE), other.getComponent(OnGroundFlagComponent.TYPE));

        entity.addOrRemoveComponent(OnGroundFlagComponent.TYPE, true);
        entity.addOrRemoveComponent(OnGroundFlagComponent.TYPE, false);
        assertFalse(entity.hasComponent(OnGroundFlagComponent.TYPE));
        assertTrue(other.hasComponent(OnGroundFlagComponent.TYPE));

        assertThrows(IllegalArgumentException.class, () -> entity.addOrRemoveComponent(HorizontalCollisionFlagComponent.TYPE, true));
        assertThrows(IllegalArgumentException.class, () -> entity.addComponent(OnGroundFlagComponent.TYPE, other.getComponent(OnGroundFlagComponent.TYPE)));
    }
}
