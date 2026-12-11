package ac.oomph.boarium.session;

import ac.boar.anticheat.Boar;
import ac.boar.anticheat.player.BoarPlayer;
import ac.oomph.boarium.protocol.Definitions;
import ac.oomph.boarium.server.packet.Flush;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.BlockSyncType;
import org.cloudburstmc.protocol.bedrock.packet.NetworkStackLatencyPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockSyncedPacket;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

// The server's block updates in Boar's world.
class BoarBlockUpdateTest extends BoarSessionBase {

    // The server sets a block with UpdateBlockSyncedPacket, as where a falling block lands or a piston moves a block. Boar counts it as on its way to the client until
    // the client answers the latency after it, and then its world has the block.
    @Test
    void takesTheBlockOfAnUpdateBlockSynced() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        this.readItemsOnTheClient();
        // A spot above the stone floor of a chunk Boar has
        Vector3i position = Vector3i.from(this.startGame.getPlayerPosition().getFloorX(), 2, this.startGame.getPlayerPosition().getFloorZ());
        this.sendChunk(position.getX() >> 4, position.getZ() >> 4, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(session, () -> player.compensatedWorld.getChunk(position.getX() >> 4, position.getZ() >> 4) != null);
        UpdateBlockSyncedPacket block = new UpdateBlockSyncedPacket();
        block.setBlockPosition(position);
        block.setDefinition(Definitions.ANY_BLOCK.getDefinition(this.stoneRuntimeId));
        block.setDataLayer(0);
        block.getFlags().addAll(UpdateBlockPacket.FLAG_ALL_PRIORITY);
        block.setRuntimeEntityId(0);
        block.setEntityBlockSyncType(BlockSyncType.NONE);

        this.server.send(block);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latencies = this.latencyAfter(UpdateBlockSyncedPacket.class);
        assertTrue(onLoop(session, () -> player.ghostBlocks.hasPendingServerUpdate(position)));
        for (NetworkStackLatencyPacket latency : latencies) {
            this.answer(latency);
        }
        awaitOnLoop(session, () -> player.compensatedWorld.getRawBlockAt(position.getX(), position.getY(), position.getZ(), 0) == this.stoneRuntimeId);
        this.assertNothingFailed();
    }
}
