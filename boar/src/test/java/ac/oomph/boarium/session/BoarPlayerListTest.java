package ac.oomph.boarium.session;

import ac.boar.anticheat.Boar;
import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.protocol.BoarPacketContext;
import ac.boar.protocol.BoarPipeline;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

// The players Boar keeps from the server's player lists.
class BoarPlayerListTest extends BoarSessionBase {

    // Player lists as the library decodes them: before protocol 2168 the action is on the packet, from 2168 it is on each entry and the packet has none.
    @Test
    void keepsTheListedPlayersOfAPlayerListWithTheActionOnThePacketOrOnEachEntry() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        UUID a = new UUID(0, 1);
        UUID b = new UUID(0, 2);
        UUID c = new UUID(0, 3);

        toClient(session, player, playerList(PlayerListPacket.Action.ADD, listed(null, a, 71)));
        assertEquals(Map.of(a, 71L), onLoop(session, () -> Map.copyOf(player.listedPlayers)));
        toClient(session, player, playerList(PlayerListPacket.Action.REMOVE, listed(null, a, 0)));
        assertEquals(Map.of(), onLoop(session, () -> Map.copyOf(player.listedPlayers)));
        toClient(session, player, playerList(null, listed(PlayerListPacket.Action.ADD, a, 71), listed(PlayerListPacket.Action.ADD, b, 72)));
        assertEquals(Map.of(a, 71L, b, 72L), onLoop(session, () -> Map.copyOf(player.listedPlayers)));
        toClient(session, player, playerList(null, listed(PlayerListPacket.Action.REMOVE, a, 0), listed(PlayerListPacket.Action.ADD, c, 73)));
        assertEquals(Map.of(b, 72L, c, 73L), onLoop(session, () -> Map.copyOf(player.listedPlayers)));
        this.assertNothingFailed();
    }

    private static PlayerListPacket playerList(PlayerListPacket.Action action, PlayerListPacket.Entry... entries) {
        PlayerListPacket list = new PlayerListPacket();
        list.setAction(action);
        list.getEntries().addAll(List.of(entries));
        return list;
    }

    private static PlayerListPacket.Entry listed(PlayerListPacket.Action action, UUID uuid, long entityId) {
        PlayerListPacket.Entry entry = new PlayerListPacket.Entry(uuid);
        entry.setAction(action);
        entry.setEntityId(entityId);
        return entry;
    }

    // Gives this packet to Boar's pipeline as one to the client, on the player's event loop.
    private static void toClient(Session session, BoarPlayer player, PlayerListPacket packet) throws Exception {
        onLoop(session, () -> {
            BoarPipeline.fromServer(new BoarPacketContext(player, packet, BoarPacketContext.Sender.SERVER));
            return null;
        });
    }
}
