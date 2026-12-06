package ac.oomph.boarium.boar;

import ac.boar.anticheat.compensated.cache.entity.BoatBuoyancy;
import ac.boar.anticheat.data.block.BoarBlockState;
import ac.boar.anticheat.data.block.BoarBlockStateDelegate;
import ac.boar.anticheat.data.block.VanillaBoarBlockState;
import ac.boar.anticheat.prediction.vehicle.impl.BoatTicker;
import ac.boar.anticheat.util.block.BlockUtil;
import ac.boar.anticheat.validator.inventory.ItemTransactionValidator;
import ac.boar.mappings.block.Block;
import ac.boar.mappings.block.Blocks;
import ac.boar.mappings.block.Properties;
import ac.boar.mappings.block.Property;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataMap;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// The reads that fail in normal play, and that Boar answers with a default and no fault.
@ExtendWith(NoFaults.class)
class QuietReadsTest {
    @BeforeAll
    static void start() throws Exception {
        TestBoar.start();
    }

    // Some platforms throw for a property the block does not have.
    @Test
    void readsNoSlabTypeOfABlockWithoutIt() {
        assertNull(BlockUtil.getSlabType(withoutProperties(Blocks.WATER.find().orElseThrow())));
    }

    @Test
    void readsNoPropertyOfABlockWithoutItForAPlacement() throws Exception {
        Method getOrNull = ItemTransactionValidator.class.getDeclaredMethod("getOrNull", BoarBlockState.class, Property.class);
        getOrNull.setAccessible(true);
        assertNull(getOrNull.invoke(null, withoutProperties(Blocks.WATER.find().orElseThrow()), Properties.WATERLOGGED));
    }

    // A water block configured without a liquid depth, whose definition has no states.
    @Test
    void readsDepthZeroOfAWaterWithoutALevelForABoat() throws Exception {
        Method liquidDepth = BoatTicker.class.getDeclaredMethod("liquidDepth", BoarBlockState.class, BlockDefinition.class);
        liquidDepth.setAccessible(true);
        BlockDefinition definition = () -> 0;
        assertEquals(0, liquidDepth.invoke(null, withoutProperties(Blocks.WATER.find().orElseThrow()), definition));
    }

    // The client clears its liquids for buoyancy data it cannot parse.
    @Test
    void clearsTheLiquidsOfABoatForBuoyancyDataThatIsNotJson() {
        BoatBuoyancy buoyancy = new BoatBuoyancy();
        EntityDataMap valid = new EntityDataMap();
        valid.put(EntityDataTypes.BUOYANCY_DATA, "{\"liquid_blocks\":[\"water\"]}");
        buoyancy.update(valid);
        assertTrue(buoyancy.matches("minecraft:water"));

        EntityDataMap broken = new EntityDataMap();
        broken.put(EntityDataTypes.BUOYANCY_DATA, "{\"liquid_blocks\":");
        buoyancy.update(broken);
        assertFalse(buoyancy.hasLiquids());
    }

    // A state of this block that throws for each property, as some platforms do for a property the block does not have.
    private static BoarBlockState withoutProperties(Block block) {
        BoarBlockStateDelegate delegate = (BoarBlockStateDelegate) Proxy.newProxyInstance(QuietReadsTest.class.getClassLoader(), new Class<?>[]{BoarBlockStateDelegate.class}, (proxy, method, args) -> switch (method.getName()) {
            case "block" -> block;
            case "is" -> args[0] == block;
            case "get" -> throw new IllegalArgumentException("no property " + args[0]);
            default -> throw new UnsupportedOperationException(method.getName());
        });
        return new VanillaBoarBlockState(delegate);
    }
}
