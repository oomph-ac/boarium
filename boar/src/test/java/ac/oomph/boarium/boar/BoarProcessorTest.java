package ac.oomph.boarium.boar;

import ac.boar.protocol.BoarPipeline;
import ac.oomph.boarium.protocol.BedrockVersions;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketDefinition;
import org.cloudburstmc.protocol.bedrock.codec.v291.serializer.LevelEventSerializer_v291;
import org.cloudburstmc.protocol.bedrock.codec.v407.serializer.SetSpawnPositionSerializer_v407;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.LevelEvent;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventPacket;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.math.vector.Vector3i;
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
import org.cloudburstmc.protocol.bedrock.packet.SetSpawnPositionPacket;
import org.cloudburstmc.protocol.common.util.VarInts;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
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

    // Every codec reads a SetSpawnPosition with SetSpawnPositionSerializer_v407. boarium decodes one of each type the library knows whole, and passes as its bytes one cut
    // short anywhere and one of a type past the library's enum, which the library cannot decode.
    @Test
    void decodesOnlyAWholeSetSpawnPositionOfAKnownTypeInEveryCodec() {
        for (BedrockVersions.Version version : BedrockVersions.SUPPORTED) {
            BedrockCodec codec = version.codec();
            BoarProcessor processor = new BoarProcessor(null, codec);
            BedrockPacketDefinition<SetSpawnPositionPacket> definition = codec.getPacketDefinition(SetSpawnPositionPacket.class);
            assertInstanceOf(SetSpawnPositionSerializer_v407.class, definition.getSerializer(), version.names().toString());
            for (SetSpawnPositionPacket.Type type : SetSpawnPositionPacket.Type.values()) {
                SetSpawnPositionPacket spawn = new SetSpawnPositionPacket();
                spawn.setSpawnType(type);
                spawn.setBlockPosition(Vector3i.from(-30_000_000, 320, 30_000_000));
                spawn.setDimensionId(2);
                spawn.setSpawnPosition(Vector3i.from(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE));
                ByteBuf body = Unpooled.buffer();
                codec.tryEncode(codec.createHelper(), body, spawn);
                assertTrue(processor.serverDecode(definition.getId(), body.duplicate()), type + " in " + version.names());
                for (int length = 0; length < body.readableBytes(); length++) {
                    assertFalse(processor.serverDecode(definition.getId(), body.slice(0, length)), type + " cut to " + length + " bytes in " + version.names());
                }
            }
            for (int type : new int[]{-1, SetSpawnPositionPacket.Type.values().length, 5, Integer.MAX_VALUE}) {
                ByteBuf body = Unpooled.buffer();
                VarInts.writeInt(body, type);
                for (int field = 0; field < 7; field++) {
                    VarInts.writeInt(body, 0);
                }
                assertFalse(processor.serverDecode(definition.getId(), body), "type " + type + " in " + version.names());
            }
        }
    }

    // Every codec reads a level event with LevelEventSerializer_v291. boarium decodes a whole start or stop of rain, and passes as its bytes one cut short anywhere and any
    // other event.
    @Test
    void decodesOnlyAWholeRainEventInEveryCodec() {
        for (BedrockVersions.Version version : BedrockVersions.SUPPORTED) {
            BedrockCodec codec = version.codec();
            BoarProcessor processor = new BoarProcessor(null, codec);
            BedrockPacketDefinition<LevelEventPacket> definition = codec.getPacketDefinition(LevelEventPacket.class);
            assertInstanceOf(LevelEventSerializer_v291.class, definition.getSerializer(), version.names().toString());
            for (LevelEvent type : new LevelEvent[]{LevelEvent.START_RAINING, LevelEvent.STOP_RAINING, LevelEvent.START_THUNDERSTORM}) {
                LevelEventPacket event = new LevelEventPacket();
                event.setType(type);
                event.setPosition(Vector3f.from(-1.5, 320, 30_000_000));
                event.setData(Integer.MIN_VALUE);
                ByteBuf body = Unpooled.buffer();
                codec.tryEncode(codec.createHelper(), body, event);
                boolean rain = type != LevelEvent.START_THUNDERSTORM;
                assertEquals(rain, processor.serverDecode(definition.getId(), body.duplicate()), type + " in " + version.names());
                for (int length = 0; length < body.readableBytes(); length++) {
                    assertFalse(processor.serverDecode(definition.getId(), body.slice(0, length)), type + " cut to " + length + " bytes in " + version.names());
                }
            }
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
