package ac.oomph.boarium.protocol;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v1001.BedrockCodecHelper_v1001;
import org.cloudburstmc.protocol.bedrock.codec.v1001.Bedrock_v1001;
import org.cloudburstmc.protocol.bedrock.codec.v924.BedrockCodecHelper_v924;
import org.cloudburstmc.protocol.bedrock.codec.v924.Bedrock_v924;
import org.cloudburstmc.protocol.bedrock.codec.v944.BedrockCodecHelper_v944;
import org.cloudburstmc.protocol.bedrock.codec.v944.Bedrock_v944;
import org.cloudburstmc.protocol.bedrock.codec.v975.BedrockCodecHelper_v975;
import org.cloudburstmc.protocol.bedrock.codec.v975.Bedrock_v975;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.ItemDescriptorWithCount;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.AutoCraftRecipeAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestActionType;
import org.cloudburstmc.protocol.common.util.VarInts;

/**
 * The codecs of the versions whose helper (BedrockCodecHelper_v712) writes the ingredients of a CRAFT_RECIPE_AUTO with their count twice, a byte and then the length of a list,
 * where its reader and the client (ItemStackRequestActionCraftRecipeAuto::_write) have the byte alone. boarium writes again each packet it changes, such as the input that can carry a request,
 * so here the byte is the only count.
 */
final class AutoCraftCodecs {
    static final BedrockCodec V924 = V924Codec.CODEC_924;
    static final BedrockCodec V944 = V944Codec.CODEC_944;
    static final BedrockCodec V975 = V975Codec.CODEC_975;
    static final BedrockCodec V1001 = V1001Codec.CODEC_1001;

    private AutoCraftCodecs() {
    }

    private static void write(BedrockCodecHelper helper, ByteBuf buffer, AutoCraftRecipeAction action) {
        VarInts.writeUnsignedInt(buffer, action.getRecipeNetworkId());
        buffer.writeByte(action.getNumberOfRequestedCrafts());
        buffer.writeByte(action.getTimesCrafted());
        buffer.writeByte(action.getIngredients().size());
        for (ItemDescriptorWithCount ingredient : action.getIngredients()) {
            helper.writeIngredient(buffer, ingredient);
        }
    }

    // Each codec class holds the type maps its helper is made with.
    private static final class V924Codec extends Bedrock_v924 {
        static final BedrockCodec CODEC_924 = CODEC.toBuilder().helper(() -> new BedrockCodecHelper_v924(ENTITY_DATA, GAME_RULE_TYPES, ITEM_STACK_REQUEST_TYPES, CONTAINER_SLOT_TYPES, PLAYER_ABILITIES, TEXT_PROCESSING_ORIGINS) {
            @Override
            protected void writeRequestActionData(ByteBuf buffer, ItemStackRequestAction action) {
                if (action.getType() == ItemStackRequestActionType.CRAFT_RECIPE_AUTO) {
                    write(this, buffer, (AutoCraftRecipeAction) action);
                } else {
                    super.writeRequestActionData(buffer, action);
                }
            }
        }).build();
    }

    private static final class V944Codec extends Bedrock_v944 {
        static final BedrockCodec CODEC_944 = CODEC.toBuilder().helper(() -> new BedrockCodecHelper_v944(ENTITY_DATA, GAME_RULE_TYPES, ITEM_STACK_REQUEST_TYPES, CONTAINER_SLOT_TYPES, PLAYER_ABILITIES, TEXT_PROCESSING_ORIGINS) {
            @Override
            protected void writeRequestActionData(ByteBuf buffer, ItemStackRequestAction action) {
                if (action.getType() == ItemStackRequestActionType.CRAFT_RECIPE_AUTO) {
                    write(this, buffer, (AutoCraftRecipeAction) action);
                } else {
                    super.writeRequestActionData(buffer, action);
                }
            }
        }).build();
    }

    private static final class V975Codec extends Bedrock_v975 {
        static final BedrockCodec CODEC_975 = CODEC.toBuilder().helper(() -> new BedrockCodecHelper_v975(ENTITY_DATA, GAME_RULE_TYPES, ITEM_STACK_REQUEST_TYPES, CONTAINER_SLOT_TYPES, PLAYER_ABILITIES, TEXT_PROCESSING_ORIGINS) {
            @Override
            protected void writeRequestActionData(ByteBuf buffer, ItemStackRequestAction action) {
                if (action.getType() == ItemStackRequestActionType.CRAFT_RECIPE_AUTO) {
                    write(this, buffer, (AutoCraftRecipeAction) action);
                } else {
                    super.writeRequestActionData(buffer, action);
                }
            }
        }).build();
    }

    private static final class V1001Codec extends Bedrock_v1001 {
        static final BedrockCodec CODEC_1001 = CODEC.toBuilder().helper(() -> new BedrockCodecHelper_v1001(ENTITY_DATA, GAME_RULE_TYPES, ITEM_STACK_REQUEST_TYPES, CONTAINER_SLOT_TYPES, PLAYER_ABILITIES, TEXT_PROCESSING_ORIGINS) {
            @Override
            protected void writeRequestActionData(ByteBuf buffer, ItemStackRequestAction action) {
                if (action.getType() == ItemStackRequestActionType.CRAFT_RECIPE_AUTO) {
                    write(this, buffer, (AutoCraftRecipeAction) action);
                } else {
                    super.writeRequestActionData(buffer, action);
                }
            }
        }).build();
    }
}
