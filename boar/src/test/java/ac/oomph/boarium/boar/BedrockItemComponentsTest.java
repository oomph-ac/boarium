package ac.oomph.boarium.boar;

import ac.boar.anticheat.content.GameContent;
import ac.boar.anticheat.content.ItemComponents;
import ac.oomph.boarium.boar.blocks.BedrockBlockTable;
import ac.oomph.boarium.protocol.Definitions;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemVersion;
import org.cloudburstmc.protocol.bedrock.packet.StartGamePacket;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class BedrockItemComponentsTest {
    private static final int PROTOCOL = BedrockBlockTable.get().protocol();

    private static ItemDefinition item(String name, ItemVersion version, NbtMap components) {
        return new SimpleItemDefinition(name, 5000, version, true, NbtMap.builder().putCompound("components", components).build());
    }

    private static ItemComponents read(NbtMap components) {
        return BedrockItemComponents.read(item("cubecraft:wand", ItemVersion.DATA_DRIVEN, components));
    }

    @Test
    void readsItemProperties() {
        NbtMap properties = NbtMap.builder()
                .putBoolean("allow_off_hand", true)
                .putBoolean("can_destroy_in_creative", true)
                .putInt("max_stack_size", 16)
                .putFloat("mining_speed", 1.5F)
                .putInt("use_duration", 12)
                .build();
        ItemComponents components = read(NbtMap.builder().putCompound("item_properties", properties).build());
        assertEquals(new ItemComponents.Properties(true, true, 16, 1.5F, 12), components.properties());
        assertEquals(12, components.maxUseDuration());
        assertNull(components.useModifiers());
        assertNull(components.digger());
    }

    // The client reads each field only from its own tag type, else false or 0, and keeps the low byte of max_stack_size.
    @Test
    void readsTheClientsValueOfAFieldOfAnotherType() {
        NbtMap properties = NbtMap.builder()
                .putInt("allow_off_hand", 1)
                .putString("can_destroy_in_creative", "true")
                .putInt("max_stack_size", 257)
                .putDouble("mining_speed", 1.5)
                .putFloat("use_duration", 12)
                .build();
        assertEquals(new ItemComponents.Properties(false, false, 1, 0, 0), read(NbtMap.builder().putCompound("item_properties", properties).build()).properties());
        assertEquals(new ItemComponents.Properties(false, false, 0, 0, 0), read(NbtMap.builder().putCompound("item_properties", NbtMap.EMPTY).build()).properties());
        assertEquals(new ItemComponents.Properties(false, false, 255, 0, 0), read(NbtMap.builder().putCompound("item_properties", NbtMap.builder().putInt("max_stack_size", -1).build()).build()).properties());
        // A component that is not a compound is no component.
        assertEquals(ItemComponents.NONE, read(NbtMap.builder().putInt("item_properties", 3).putString("minecraft:use_modifiers", "x").putList("minecraft:digger", NbtType.INT, 1).build()));
    }

    // use_modifiers sets the ticks to its seconds times 20, after item_properties.
    @Test
    void readsUseModifiers() {
        NbtMap both = NbtMap.builder()
                .putCompound("item_properties", NbtMap.builder().putInt("use_duration", 12).build())
                .putCompound("minecraft:use_modifiers", NbtMap.builder().putFloat("use_duration", 1.6F).putFloat("movement_modifier", 0.5F).build())
                .build();
        ItemComponents components = read(both);
        assertEquals(new ItemComponents.UseModifiers(1.6F, 0.5F), components.useModifiers());
        assertEquals(32, components.maxUseDuration());
        // Values Boar cannot read as the client does leave the ticks unknown.
        NbtMap doubles = NbtMap.builder().putCompound("minecraft:use_modifiers", NbtMap.builder().putDouble("use_duration", 1.6).putDouble("movement_modifier", 0.5).build()).build();
        assertEquals(new ItemComponents.UseModifiers(null, null), read(doubles).useModifiers());
        assertEquals(0, read(doubles).maxUseDuration());
        // 0.33 seconds are 6.6 ticks, which the client cuts to 6.
        assertEquals(6, read(NbtMap.builder().putCompound("minecraft:use_modifiers", NbtMap.builder().putFloat("use_duration", 0.33F).build()).build()).maxUseDuration());
        assertEquals(0, read(NbtMap.builder().putCompound("minecraft:use_modifiers", NbtMap.builder().putFloat("use_duration", Float.NaN).build()).build()).maxUseDuration());
        assertEquals(-20, read(NbtMap.builder().putCompound("minecraft:use_modifiers", NbtMap.builder().putFloat("use_duration", -1).build()).build()).maxUseDuration());
        assertEquals(Integer.MAX_VALUE, read(NbtMap.builder().putCompound("minecraft:use_modifiers", NbtMap.builder().putFloat("use_duration", Float.POSITIVE_INFINITY).build()).build()).maxUseDuration());
        assertEquals(Integer.MIN_VALUE, read(NbtMap.builder().putCompound("minecraft:use_modifiers", NbtMap.builder().putFloat("use_duration", -1e30F).build()).build()).maxUseDuration());
    }

    @Test
    void readsDigger() {
        NbtMap stone = NbtMap.builder().putString("block", "minecraft:stone").putInt("speed", 6).build();
        NbtMap tagged = NbtMap.builder().putCompound("block", NbtMap.builder().putString("tags", "q.any_tag('stone')").build()).putInt("speed", 4).build();
        NbtMap floatSpeed = NbtMap.builder().putString("block", "minecraft:dirt").putFloat("speed", 2).build();
        NbtMap noBlock = NbtMap.builder().putInt("speed", 2).build();
        NbtMap digger = NbtMap.builder().putBoolean("use_efficiency", true).putList("destroy_speeds", NbtType.COMPOUND, stone, tagged, floatSpeed, noBlock).build();
        ItemComponents components = read(NbtMap.builder().putCompound("minecraft:digger", digger).build());
        assertEquals(new ItemComponents.Digger(true, List.of(
                new ItemComponents.DestroySpeed("minecraft:stone", 6),
                new ItemComponents.DestroySpeed(NbtMap.builder().putString("tags", "q.any_tag('stone')").build(), 4))), components.digger());
        assertEquals(new ItemComponents.Digger(false, List.of()), read(NbtMap.builder().putCompound("minecraft:digger", NbtMap.builder().putList("destroy_speeds", NbtType.STRING, "minecraft:stone").build()).build()).digger());

        List<NbtMap> many = new ArrayList<>();
        for (int i = 0; i < BedrockItemComponents.MAX_DESTROY_SPEEDS + 10; i++) {
            many.add(stone);
        }
        NbtMap long_ = NbtMap.builder().putCompound("minecraft:digger", NbtMap.builder().putList("destroy_speeds", NbtType.COMPOUND, many).build()).build();
        assertEquals(BedrockItemComponents.MAX_DESTROY_SPEEDS, read(long_).digger().destroySpeeds().size());
    }

    // ItemRegistry::initClient makes a ComponentItem only of a data-driven item.
    @Test
    void readsOnlyADataDrivenItem() {
        NbtMap properties = NbtMap.builder().putCompound("item_properties", NbtMap.builder().putInt("use_duration", 12).build()).build();
        assertNull(BedrockItemComponents.read(item("cubecraft:wand", ItemVersion.LEGACY, properties)));
        assertNull(BedrockItemComponents.read(item("cubecraft:wand", ItemVersion.NONE, properties)));
        assertNull(BedrockItemComponents.read(new SimpleItemDefinition("cubecraft:wand", 5000, ItemVersion.DATA_DRIVEN, true, null)));
        assertNull(BedrockItemComponents.read(new SimpleItemDefinition("cubecraft:wand", 5000, ItemVersion.DATA_DRIVEN, true, NbtMap.builder().putString("components", "x").build())));
        assertNull(BedrockItemComponents.read(null));
    }

    // The content has the items of the server's own, and none of a vanilla name.
    @Test
    void theContentHasTheServersOwnItems() {
        NbtMap properties = NbtMap.builder().putCompound("item_properties", NbtMap.builder().putInt("use_duration", 12).build()).build();
        List<ItemDefinition> items = List.of(item("cubecraft:wand", ItemVersion.DATA_DRIVEN, properties), new SimpleItemDefinition("minecraft:apple", 5001, ItemVersion.DATA_DRIVEN, true, NbtMap.builder().putCompound("components", properties).build()));
        GameContent content = BedrockContentProvider.INSTANCE.gameContent(new BedrockContentProvider.GameStart(PROTOCOL, new StartGamePacket(), Definitions.items(items)));
        try {
            assertEquals(12, content.items().components("cubecraft:wand").maxUseDuration());
            assertNull(content.items().components("minecraft:apple"));
            assertNull(content.items().components("cubecraft:missing"));
            assertNull(content.items().components(null));
        } finally {
            ac.oomph.boarium.boar.blocks.BedrockPalette.release(content.blocks());
        }
        GameContent without = BedrockContentProvider.INSTANCE.gameContent(new BedrockContentProvider.GameStart(PROTOCOL, new StartGamePacket()));
        try {
            assertSame(GameContent.CustomItems.NONE, without.items());
        } finally {
            ac.oomph.boarium.boar.blocks.BedrockPalette.release(without.blocks());
        }
    }

    // Boar reads no more items than it makes of the server's own.
    @Test
    void readsAtMostItsLimitOfItems() {
        NbtMap properties = NbtMap.builder().putCompound("item_properties", NbtMap.builder().putInt("use_duration", 12).build()).build();
        List<ItemDefinition> items = new ArrayList<>();
        for (int i = 0; i <= BedrockItemComponents.MAX_ITEMS; i++) {
            items.add(new SimpleItemDefinition("cubecraft:item_" + i, 5000 + i, ItemVersion.DATA_DRIVEN, true, NbtMap.builder().putCompound("components", properties).build()));
        }
        GameContent.CustomItems content = BedrockItemComponents.of(PROTOCOL, Definitions.items(items));
        for (int i = 0; i < BedrockItemComponents.MAX_ITEMS; i++) {
            assertEquals(12, content.components("cubecraft:item_" + i).maxUseDuration());
        }
        assertNull(content.components("cubecraft:item_" + BedrockItemComponents.MAX_ITEMS));
        // An item read before stays.
        assertEquals(12, content.components("cubecraft:item_0").maxUseDuration());
    }
}
