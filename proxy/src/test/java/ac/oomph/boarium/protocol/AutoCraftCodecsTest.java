package ac.oomph.boarium.protocol;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v1001.Bedrock_v1001;
import org.cloudburstmc.protocol.bedrock.codec.v924.Bedrock_v924;
import org.cloudburstmc.protocol.bedrock.codec.v944.Bedrock_v944;
import org.cloudburstmc.protocol.bedrock.codec.v975.Bedrock_v975;
import org.cloudburstmc.protocol.bedrock.data.ClientPlayMode;
import org.cloudburstmc.protocol.bedrock.data.InputInteractionModel;
import org.cloudburstmc.protocol.bedrock.data.InputMode;
import org.cloudburstmc.protocol.bedrock.data.PacketRecipient;
import org.cloudburstmc.protocol.bedrock.data.PlayerAuthInputData;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.FullContainerName;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.DefaultDescriptor;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.ItemDescriptorWithCount;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.AutoCraftRecipeAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ConsumeAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftResultsDeprecatedAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CreateAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.PlaceAction;
import org.cloudburstmc.protocol.bedrock.packet.PlayerAuthInputPacket;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AutoCraftCodecsTest {
    private static final SimpleItemDefinition STONE = new SimpleItemDefinition("minecraft:stone", 1, false);
    private static final SimpleItemDefinition BUCKET = new SimpleItemDefinition("minecraft:bucket", 392, false);
    // The recipe's network ID, the crafts asked for and the crafts of the CRAFT_RECIPE_AUTO, each of which fits in one byte.
    private static final int RECIPE = 77;
    private static final int REQUESTED = 3;
    private static final int CRAFTS = 2;

    static List<Named<BedrockCodec>> libraryCodecs() {
        return List.of(Named.of("26.0", Bedrock_v924.CODEC), Named.of("26.10", Bedrock_v944.CODEC), Named.of("26.20", Bedrock_v975.CODEC), Named.of("26.30", Bedrock_v1001.CODEC));
    }

    // A request in an input that carries a CRAFT_RECIPE_AUTO, in the bytes the client writes for one (ItemStackRequestActionCraftRecipeAuto::_write). Only a cheat puts one there,
    // but boarium writes each input again, so it must write the bytes it read.
    @ParameterizedTest
    @MethodSource("libraryCodecs")
    void writesTheAutoCraftInAnInputAsTheClientDoes(BedrockCodec library) {
        BedrockCodec codec = BedrockVersions.codec(library.getProtocolVersion());
        ItemStackRequestSlotData stone = new ItemStackRequestSlotData(ContainerSlotType.HOTBAR_AND_INVENTORY, 5, 1, new FullContainerName(ContainerSlotType.HOTBAR_AND_INVENTORY, null));
        ItemStackRequestSlotData created = new ItemStackRequestSlotData(ContainerSlotType.CREATED_OUTPUT, 50, 0, new FullContainerName(ContainerSlotType.CREATED_OUTPUT, null));
        ItemStackRequestSlotData bucket = new ItemStackRequestSlotData(ContainerSlotType.HOTBAR_AND_INVENTORY, 1, 0, new FullContainerName(ContainerSlotType.HOTBAR_AND_INVENTORY, null));
        List<ItemDescriptorWithCount> ingredients = List.of(new ItemDescriptorWithCount(new DefaultDescriptor(STONE, 0), 1), new ItemDescriptorWithCount(new DefaultDescriptor(BUCKET, 0), 1));
        PlayerAuthInputPacket input = input(new ItemStackRequest(-21, new ItemStackRequestAction[]{new AutoCraftRecipeAction(RECIPE, CRAFTS, ingredients, REQUESTED),
                new ConsumeAction(1, stone), new CraftResultsDeprecatedAction(new ItemData[]{ItemData.builder().definition(BUCKET).count(1).build()}, 1), new CreateAction(0),
                new PlaceAction(1, created, bucket)}, new String[0]));
        byte[] client = asTheClientWrites(library, input, ingredients.size());

        PlayerAuthInputPacket read = (PlayerAuthInputPacket) codec.tryDecode(helper(codec), Unpooled.wrappedBuffer(client), codec.getPacketDefinition(PlayerAuthInputPacket.class).getId(), PacketRecipient.SERVER);
        AutoCraftRecipeAction auto = (AutoCraftRecipeAction) read.getItemStackRequest().getActions()[0];
        assertEquals(List.of(RECIPE, REQUESTED, CRAFTS, List.of("minecraft:stone", "minecraft:bucket")), List.of(auto.getRecipeNetworkId(), auto.getNumberOfRequestedCrafts(), auto.getTimesCrafted(),
                auto.getIngredients().stream().map(ingredient -> ((DefaultDescriptor) ingredient.getDescriptor()).getItemId().getIdentifier()).toList()));
        ByteBuf written = Unpooled.buffer();
        codec.tryEncode(helper(codec), written, read);
        assertEquals(ByteBufUtil.hexDump(client), ByteBufUtil.hexDump(written));
    }

    // The input in the bytes of the client (ItemStackRequestActionCraftRecipeAuto::_write): the recipe's network ID, the crafts asked for, the crafts, a byte for the number of ingredients
    // and the ingredients. The protocol library's writer also writes the length of the list after the byte, which this takes out.
    private static byte[] asTheClientWrites(BedrockCodec library, PlayerAuthInputPacket input, int ingredients) {
        ByteBuf buffer = Unpooled.buffer();
        library.tryEncode(helper(library), buffer, input);
        byte[] bytes = ByteBufUtil.getBytes(buffer);
        byte[] auto = {(byte) RECIPE, (byte) REQUESTED, (byte) CRAFTS, (byte) ingredients, (byte) ingredients};
        List<Integer> at = new ArrayList<>();
        for (int i = 0; i + auto.length <= bytes.length; i++) {
            if (Arrays.equals(bytes, i, i + auto.length, auto, 0, auto.length)) {
                at.add(i);
            }
        }
        assertEquals(1, at.size(), "the CRAFT_RECIPE_AUTO in " + ByteBufUtil.hexDump(bytes));
        byte[] client = new byte[bytes.length - 1];
        System.arraycopy(bytes, 0, client, 0, at.getFirst() + 4);
        System.arraycopy(bytes, at.getFirst() + 5, client, at.getFirst() + 4, bytes.length - at.getFirst() - 5);
        return client;
    }

    private static BedrockCodecHelper helper(BedrockCodec codec) {
        BedrockCodecHelper helper = codec.createHelper();
        helper.setItemDefinitions(Definitions.items(List.of(STONE, BUCKET)));
        helper.setBlockDefinitions(Definitions.ANY_BLOCK);
        return helper;
    }

    private static PlayerAuthInputPacket input(ItemStackRequest request) {
        PlayerAuthInputPacket input = new PlayerAuthInputPacket();
        input.setRotation(Vector3f.ZERO);
        input.setPosition(Vector3f.from(0, 64, 0));
        input.setMotion(Vector2f.ZERO);
        input.setInputMode(InputMode.MOUSE);
        input.setPlayMode(ClientPlayMode.NORMAL);
        input.setInputInteractionModel(InputInteractionModel.CROSSHAIR);
        input.setDelta(Vector3f.ZERO);
        input.setInteractRotation(Vector2f.ZERO);
        input.setAnalogMoveVector(Vector2f.ZERO);
        input.setVehicleRotation(Vector2f.ZERO);
        input.setCameraOrientation(Vector3f.ZERO);
        input.setRawMoveVector(Vector2f.ZERO);
        input.setTick(1);
        input.setItemStackRequest(request);
        input.getInputData().add(PlayerAuthInputData.PERFORM_ITEM_STACK_REQUEST);
        return input;
    }
}
