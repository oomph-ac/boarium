package ac.oomph.boarium.boar;

import ac.boar.anticheat.data.Fluid;
import ac.boar.anticheat.data.block.BoarBlockState;
import ac.boar.anticheat.data.input.PredictionData;
import ac.boar.anticheat.entity.component.ActorHeadInWaterFlagComponent;
import ac.boar.anticheat.entity.component.DepenetrationComponent;
import ac.boar.anticheat.entity.component.HorizontalCollisionFlagComponent;
import ac.boar.anticheat.entity.component.OnGroundFlagComponent;
import ac.boar.anticheat.entity.component.VerticalCollisionFlagComponent;
import ac.boar.anticheat.entity.component.WasInWaterFlagComponent;
import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.anticheat.prediction.MovementSnapshotComponent;
import ac.boar.anticheat.prediction.engine.data.Vector;
import ac.boar.anticheat.prediction.engine.data.VectorType;
import ac.boar.anticheat.util.math.Box;
import ac.boar.anticheat.util.math.Vec3;
import ac.boar.api.anticheat.model.NetworkSession;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.reflect.Proxy;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

// MovementSnapshotComponent.unpack puts back every value that extract took, and a second unpack from the same snapshot does it again.
@ExtendWith(NoFaults.class)
class MovementSnapshotComponentTest {
    private static final Box BOX = new Box(1, 2, 3, 1.6F, 3.8F, 3.6F);
    private static final Box ONE_WAY_BOX = new Box(0, 0, 0, 1, 0.5F, 1);
    private static final Vector CERTAIN = new Vector(VectorType.VELOCITY, new Vec3(0.1F, 0.2F, 0.3F));
    private static final Vector BEST = new Vector(VectorType.NORMAL, new Vec3(0.4F, 0.5F, 0.6F));
    private static final PredictionData RESULT = new PredictionData(new Vec3(1, 1, 1), new Vec3(2, 2, 2), new Vec3(3, 3, 3));
    private static final BoarBlockState IN_BLOCK = blockState();
    private static final Vector3i ON_POS = Vector3i.from(4, 63, 5);
    private static final ItemData TRIDENT = ItemData.builder().definition(new SimpleItemDefinition("minecraft:trident", 548, false)).count(1).build();

    @BeforeAll
    static void start() throws Exception {
        TestBoar.start();
    }

    @Test
    void restoresEveryCapturedValueTwice() {
        restoresTwice(true, false);
        restoresTwice(false, true);
    }

    // With this horizontal collision captured, and the other axis colliding before each restore.
    private static void restoresTwice(boolean collidedX, boolean collidedZ) {
        BoarPlayer player = new BoarPlayer(new Offline(), null, null, null, null, null, null, Map.of(), false);
        setCaptured(player, collidedX, collidedZ);
        MovementSnapshotComponent state = MovementSnapshotComponent.extract(player);

        change(player, !collidedX, !collidedZ);
        state.unpack(player);
        assertCaptured(player, collidedX, collidedZ);

        // The unpacked vectors are changed in place this time, so an unpack that handed out the snapshot's objects would lose the values.
        change(player, !collidedX, !collidedZ);
        state.unpack(player);
        assertCaptured(player, collidedX, collidedZ);
    }

    private static void setCaptured(BoarPlayer player, boolean collidedX, boolean collidedZ) {
        player.stateVector.position = new Vec3(10, 64, 20);
        player.stateVector.prevPosition = new Vec3(9.5F, 64, 19.5F);
        player.aabbShape.boundingBox = BOX;
        player.nativeOriginY = 65.62F;
        player.boxFromPosition = true;

        player.stateVector.velocity = new Vec3(0.1F, -0.08F, 0.2F);
        player.lastTickFinalVelocity = new Vec3(0.3F, -0.1F, 0.4F);
        player.certainVelocity = CERTAIN;
        player.bestPossibility = BEST;
        player.predictionResult = RESULT;
        player.beforeCollision = new Vec3(0.5F, 0.6F, 0.7F);
        player.afterCollision = new Vec3(0.5F, 0, 0.7F);
        player.edgeBackedOffX = true;
        player.edgeBackedOffZ = false;

        player.entityContext.addOrRemoveComponent(OnGroundFlagComponent.TYPE, true);
        player.setHorizontalCollision(collidedX, collidedZ);
        player.entityContext.addOrRemoveComponent(VerticalCollisionFlagComponent.TYPE, true);
        player.depenetration.copyFrom(new DepenetrationComponent(new Vec3(0.5F, 2, 0.25F)));
        player.depenetration.completeMove(0.3F, false);
        player.depenetration.addOneWayBox(ONE_WAY_BOX);
        player.blockMovementSlowdownMultiplier.stuckSpeedMultiplier = new Vec3(0.25F, 0.05F, 0.25F);

        player.entityContext.addOrRemoveComponent(WasInWaterFlagComponent.TYPE, true);
        player.entityContext.addOrRemoveComponent(ActorHeadInWaterFlagComponent.TYPE, false);
        player.selectedFluid = Fluid.WATER;
        player.fluidHeight.clear();
        player.fluidHeight.put(Fluid.WATER, 0.4F);

        player.inBlockState = IN_BLOCK;
        player.cachedOnPos = ON_POS;
        player.scaffoldDescend = true;

        player.ticksSinceCanSlowdown = 3;
        player.prevUsingItemFlag = true;
        player.lastItemUseStateChangeTick = 120;

        player.dirtyRiptide = true;
        player.dirtySpinStop = false;
        player.thisTickSpinAttack = true;
        player.autoSpinAttackTicks = 15;
        player.riptideItem = TRIDENT;

        player.actorDataFlag.restoreFlags(EnumSet.of(EntityFlag.SPRINTING, EntityFlag.SWIMMING));
    }

    // Changes every value: the vectors in place, the flags by adding or removing the component, the rest by a new value.
    private static void change(BoarPlayer player, boolean collidedX, boolean collidedZ) {
        set(player.stateVector.position, -1, -2, -3);
        set(player.stateVector.prevPosition, -4, -5, -6);
        player.aabbShape.boundingBox = new Box(0, 0, 0, 0.6F, 1.8F, 0.6F);
        player.nativeOriginY = 0;
        player.boxFromPosition = false;

        set(player.stateVector.velocity, 7, 8, 9);
        set(player.lastTickFinalVelocity, 7, 8, 9);
        player.certainVelocity = null;
        player.bestPossibility = Vector.NONE;
        player.predictionResult = new PredictionData(Vec3.ZERO, Vec3.ZERO, Vec3.ZERO);
        set(player.beforeCollision, 7, 8, 9);
        set(player.afterCollision, 7, 8, 9);
        player.edgeBackedOffX = false;
        player.edgeBackedOffZ = true;

        player.entityContext.addOrRemoveComponent(OnGroundFlagComponent.TYPE, false);
        player.setHorizontalCollision(collidedX, collidedZ);
        player.entityContext.addOrRemoveComponent(VerticalCollisionFlagComponent.TYPE, false);
        player.depenetration.copyFrom(new DepenetrationComponent(new Vec3(4, 4, 4)));
        player.depenetration.completeMove(0.6F, true);
        player.depenetration.addOneWayBox(new Box(5, 5, 5, 6, 6, 6));
        set(player.blockMovementSlowdownMultiplier.stuckSpeedMultiplier, 1, 1, 1);

        player.entityContext.addOrRemoveComponent(WasInWaterFlagComponent.TYPE, false);
        player.entityContext.addOrRemoveComponent(ActorHeadInWaterFlagComponent.TYPE, true);
        player.selectedFluid = Fluid.LAVA;
        player.fluidHeight.put(Fluid.WATER, 0.1F);
        player.fluidHeight.put(Fluid.LAVA, 0.7F);

        player.inBlockState = null;
        player.cachedOnPos = null;
        player.scaffoldDescend = false;

        player.ticksSinceCanSlowdown = 0;
        player.prevUsingItemFlag = false;
        player.lastItemUseStateChangeTick = 999;

        player.dirtyRiptide = false;
        player.dirtySpinStop = true;
        player.thisTickSpinAttack = false;
        player.autoSpinAttackTicks = 0;
        player.riptideItem = ItemData.AIR;

        player.actorDataFlag.set(EntityFlag.SPRINTING, false);
        player.actorDataFlag.set(EntityFlag.GLIDING, true);
    }

    private static void assertCaptured(BoarPlayer player, boolean collidedX, boolean collidedZ) {
        assertVec(player.stateVector.position, 10, 64, 20);
        assertVec(player.stateVector.prevPosition, 9.5F, 64, 19.5F);
        assertBox(BOX, player.aabbShape.boundingBox);
        assertEquals(65.62F, player.nativeOriginY);
        assertTrue(player.boxFromPosition);

        assertVec(player.stateVector.velocity, 0.1F, -0.08F, 0.2F);
        assertVec(player.lastTickFinalVelocity, 0.3F, -0.1F, 0.4F);
        assertSame(CERTAIN, player.certainVelocity);
        assertSame(BEST, player.bestPossibility);
        assertSame(RESULT, player.predictionResult);
        assertVec(player.beforeCollision, 0.5F, 0.6F, 0.7F);
        assertVec(player.afterCollision, 0.5F, 0, 0.7F);
        assertTrue(player.edgeBackedOffX);
        assertFalse(player.edgeBackedOffZ);

        assertTrue(player.entityContext.hasComponent(OnGroundFlagComponent.TYPE));
        HorizontalCollisionFlagComponent horizontal = player.entityContext.tryGetComponent(HorizontalCollisionFlagComponent.TYPE);
        assertTrue(horizontal != null && horizontal.x == collidedX && horizontal.z == collidedZ);
        assertTrue(player.entityContext.hasComponent(VerticalCollisionFlagComponent.TYPE));
        assertEquals(0x2, player.depenetration.flags());
        assertEquals(0.3F, player.depenetration.lastPenetrationSum());
        assertEquals(1, player.depenetration.oneWayBoxes().size());
        assertBox(ONE_WAY_BOX, player.depenetration.oneWayBoxes().get(0));
        // With a one-way box there is no base allowance, so the push-out limit is the intrinsic one.
        assertVec(player.depenetration.maxPushOut(null), 0.5F, 2, 0.25F);
        assertVec(player.blockMovementSlowdownMultiplier.stuckSpeedMultiplier, 0.25F, 0.05F, 0.25F);

        assertTrue(player.entityContext.hasComponent(WasInWaterFlagComponent.TYPE));
        assertFalse(player.entityContext.hasComponent(ActorHeadInWaterFlagComponent.TYPE));
        assertEquals(Fluid.WATER, player.selectedFluid);
        assertEquals(Map.of(Fluid.WATER, 0.4F), player.fluidHeight);

        assertSame(IN_BLOCK, player.inBlockState);
        assertEquals(ON_POS, player.cachedOnPos);
        assertTrue(player.scaffoldDescend);

        assertEquals(3, player.ticksSinceCanSlowdown);
        assertTrue(player.prevUsingItemFlag);
        assertEquals(120, player.lastItemUseStateChangeTick);

        assertTrue(player.dirtyRiptide);
        assertFalse(player.dirtySpinStop);
        assertTrue(player.thisTickSpinAttack);
        assertEquals(15, player.autoSpinAttackTicks);
        assertSame(TRIDENT, player.riptideItem);

        assertEquals(EnumSet.of(EntityFlag.SPRINTING, EntityFlag.SWIMMING), player.actorDataFlag.cloneFlags());
    }

    private static void set(Vec3 vec, float x, float y, float z) {
        vec.x = x;
        vec.y = y;
        vec.z = z;
    }

    private static void assertVec(Vec3 actual, float x, float y, float z) {
        assertArrayEquals(new float[]{x, y, z}, new float[]{actual.x, actual.y, actual.z});
    }

    private static void assertBox(Box expected, Box actual) {
        assertEquals(List.of(expected.minX, expected.minY, expected.minZ, expected.maxX, expected.maxY, expected.maxZ),
                List.of(actual.minX, actual.minY, actual.minZ, actual.maxX, actual.maxY, actual.maxZ));
    }

    // Only its identity matters here.
    private static BoarBlockState blockState() {
        return (BoarBlockState) Proxy.newProxyInstance(BoarBlockState.class.getClassLoader(), new Class<?>[]{BoarBlockState.class}, (proxy, method, args) -> switch (method.getName()) {
            case "equals" -> proxy == args[0];
            case "hashCode" -> System.identityHashCode(proxy);
            case "toString" -> "test block state";
            default -> throw new UnsupportedOperationException(method.getName());
        });
    }

    private record Offline() implements NetworkSession {
        @Override
        public String name() {
            return "Tester";
        }

        @Override
        public UUID uuid() {
            return new UUID(0, 0);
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
}
