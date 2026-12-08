package ac.oomph.boarium.boar;

import ac.boar.protocol.BoarPipeline;
import ac.oomph.boarium.protocol.BedrockVersions;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketDefinition;
import org.cloudburstmc.protocol.bedrock.packet.AddEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.AddPlayerPacket;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventoryContentPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventorySlotPacket;
import org.cloudburstmc.protocol.bedrock.packet.ItemStackResponsePacket;
import org.cloudburstmc.protocol.bedrock.packet.MobEquipmentPacket;
import org.cloudburstmc.protocol.bedrock.packet.MovementEffectPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket;
import org.cloudburstmc.protocol.bedrock.packet.RemoveEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityLinkPacket;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoarProcessorTest {

    // Every codec has each packet type that has a route in Boar, and boarium decodes exactly those, but for the ones it leaves out.
    @Test
    void decodesThePacketTypesThatHaveARouteButTheOnesItLeavesOutInEveryCodec() {
        for (BedrockVersions.Version version : BedrockVersions.SUPPORTED) {
            BedrockCodec codec = version.codec();
            BoarProcessor processor = new BoarProcessor(null, codec);
            assertEquals(ids(codec, decoded(BoarPipeline.fromClientTypes())), processor.clientDecode(), version.names().toString());
            assertEquals(ids(codec, decoded(BoarPipeline.fromServerTypes())), processor.serverDecode(), version.names().toString());
        }
    }

    @Test
    void decodesNoPlayerList() {
        assertEquals(Set.of(PlayerListPacket.class), BoarProcessor.NOT_DECODED);
        for (BedrockVersions.Version version : BedrockVersions.SUPPORTED) {
            BedrockCodec codec = version.codec();
            assertFalse(new BoarProcessor(null, codec).serverDecode().contains(codec.getPacketDefinition(PlayerListPacket.class).getId()), version.names().toString());
        }
    }

    // boarium's entity and inventory trackers read these before Boar.
    @Test
    void decodesThePacketTypesBoariumsTrackersRead() {
        for (BedrockVersions.Version version : BedrockVersions.SUPPORTED) {
            BedrockCodec codec = version.codec();
            Set<Integer> decoded = new BoarProcessor(null, codec).serverDecode();
            for (Class<? extends BedrockPacket> type : List.of(AddEntityPacket.class, AddPlayerPacket.class, RemoveEntityPacket.class, SetEntityLinkPacket.class, InventoryContentPacket.class,
                    InventorySlotPacket.class, ItemStackResponsePacket.class)) {
                assertTrue(decoded.contains(codec.getPacketDefinition(type).getId()), type.getSimpleName() + " in " + version.names());
            }
        }
    }

    // Boar follows the hotbar slot that the server's MobEquipment selects for the player.
    @Test
    void decodesTheServersMobEquipment() {
        for (BedrockVersions.Version version : BedrockVersions.SUPPORTED) {
            BedrockCodec codec = version.codec();
            assertTrue(new BoarProcessor(null, codec).serverDecode().contains(codec.getPacketDefinition(MobEquipmentPacket.class).getId()), version.names().toString());
        }
    }

    @Test
    void decodesTheOtherTypesOfACodecWithoutOneThatHasARoute() {
        BedrockCodec full = BedrockVersions.LATEST;
        BedrockCodec codec = full.toBuilder().deregisterPacket(MovementEffectPacket.class).build();
        Set<Integer> decoded = new BoarProcessor(null, codec).serverDecode();
        assertFalse(decoded.contains(full.getPacketDefinition(MovementEffectPacket.class).getId()));
        Set<Class<? extends BedrockPacket>> types = new HashSet<>(decoded(BoarPipeline.fromServerTypes()));
        types.remove(MovementEffectPacket.class);
        assertEquals(ids(codec, types), decoded);
    }

    private static Set<Class<? extends BedrockPacket>> decoded(Set<Class<? extends BedrockPacket>> routed) {
        return routed.stream().filter(type -> !BoarProcessor.NOT_DECODED.contains(type)).collect(Collectors.toSet());
    }

    private static Set<Integer> ids(BedrockCodec codec, Set<Class<? extends BedrockPacket>> types) {
        return types.stream().map(type -> {
            BedrockPacketDefinition<? extends BedrockPacket> definition = codec.getPacketDefinition(type);
            assertNotNull(definition, type.getSimpleName() + " in protocol " + codec.getProtocolVersion());
            return definition.getId();
        }).collect(Collectors.toSet());
    }
}
