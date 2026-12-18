package ac.oomph.boarium.boar;

import ac.boar.anticheat.Boar;
import ac.boar.anticheat.fault.Fault;
import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.protocol.BoarPacketContext;
import ac.boar.protocol.BoarPipeline;
import ac.oomph.boarium.boar.blocks.BedrockPalette;
import ac.oomph.boarium.client.ClientDisconnect;
import ac.oomph.boarium.server.ServerGameData;
import ac.oomph.boarium.session.PacketContext;
import ac.oomph.boarium.session.Processor;
import ac.oomph.boarium.session.Session;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketDefinition;
import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetSpawnPositionPacket;
import org.cloudburstmc.protocol.bedrock.packet.StartGamePacket;
import org.cloudburstmc.protocol.common.util.VarInts;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Hands each player's packets to Boar, the way CubeCraft's Boar platform does on CubeTap.
 * Boar changes packets in place, so every packet it reports as modified is encoded again.
 */
final class BoarProcessor implements Processor {
    // Routed in Boar, but not decoded here. A player list holds the skin of each player in it, so it is large, and a list the protocol library cannot decode would disconnect the player.
    static final Set<Class<? extends BedrockPacket>> NOT_DECODED = Set.of(PlayerListPacket.class);

    private static final int MAX_NAMED_SERVERS = 64;
    // The servers whose faults name them, so that each gets a full log line; at most MAX_NAMED_SERVERS, since the fault listeners keep every place for good
    private static final Set<String> NAMED_SERVERS = ConcurrentHashMap.newKeySet();

    private final BoariumPlayerManager players;
    private final Set<Integer> clientDecode;
    private final Set<Integer> serverDecode;
    private final int levelEventId;
    private final int setSpawnPositionId;

    BoarProcessor(BoariumPlayerManager players, BedrockCodec codec) {
        this.players = players;
        this.clientDecode = ids(codec, BoarPipeline.fromClientTypes());
        this.serverDecode = ids(codec, BoarPipeline.fromServerTypes());
        this.levelEventId = codec.getPacketDefinition(LevelEventPacket.class).getId();
        this.setSpawnPositionId = codec.getPacketDefinition(SetSpawnPositionPacket.class).getId();
    }

    // Skips a type this codec does not have.
    private static Set<Integer> ids(BedrockCodec codec, Set<Class<? extends BedrockPacket>> packets) {
        return packets.stream().filter(type -> !NOT_DECODED.contains(type)).map(codec::getPacketDefinition).filter(Objects::nonNull).map(BedrockPacketDefinition::getId).collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public Set<Integer> clientDecode() {
        return this.clientDecode;
    }

    @Override
    public Set<Integer> serverDecode() {
        return this.serverDecode;
    }

    // Boar reads only the start and the stop of rain (events 3001 and 3003) of a level event, and the protocol library cannot decode an event it does not know.
    // The library also takes a spawn type it does not know as an index past its enum, and a cut-short SetSpawnPosition or level event as a read past its end; such a packet
    // passes as its bytes instead of disconnecting the player.
    @Override
    public boolean serverDecode(int id, ByteBuf body) {
        if (id == this.setSpawnPositionId) {
            return decodesAsASpawnPosition(body);
        }
        if (id == this.levelEventId) {
            return decodesAsRain(body);
        }
        return true;
    }

    // The fields of SetSpawnPositionSerializer_v407, which every supported codec uses: the type, the block position (3 VarInts), the dimension, and the player's position (3 VarInts).
    static boolean decodesAsASpawnPosition(ByteBuf body) {
        return readsWhole(body, in -> {
            int type = VarInts.readInt(in);
            for (int field = 0; field < 7; field++) {
                VarInts.readInt(in);
            }
            return type >= 0 && type < SetSpawnPositionPacket.Type.values().length;
        });
    }

    // The fields of LevelEventSerializer_v291, which every supported codec uses: the event, the position (3 floats), and the data.
    static boolean decodesAsRain(ByteBuf body) {
        return readsWhole(body, in -> {
            int event = VarInts.readInt(in);
            if (event != 3001 && event != 3003) {
                return false;
            }
            in.skipBytes(3 * Float.BYTES);
            VarInts.readInt(in);
            return true;
        });
    }

    // Whether the body holds every field this read takes, and the read accepts it; a read past the end or a VarInt too long throws, and refuses the packet.
    private static boolean readsWhole(ByteBuf body, Predicate<ByteBuf> read) {
        try {
            return read.test(body);
        } catch (RuntimeException e) {
            return false;
        }
    }

    // Boar reads chunks only when they come whole.
    @Override
    public boolean clientCache() {
        return false;
    }

    @Override
    public void startGame(Session session, StartGamePacket startGame) {
        // A client that has left had its disconnect call already, so nothing would remove its player.
        if (ClientDisconnect.ended(session.client().session()).isDone()) {
            return;
        }
        BoarPlayer player;
        try {
            player = this.players.add(session, startGame);
        } catch (Throwable e) {
            BoarPlayer added = this.players.get(session);
            Boar.getInstance().getFaultRegistry().dispatch(Fault.of(added, "player add", added == null ? "player " + session.client().identity().displayName() : null, e));
            return;
        }
        // The session sends the client its StartGame whatever Boar decides.
        if (player != null) {
            run(player, startGame, BoarPacketContext.Sender.SERVER, false);
        }
    }

    // Boar skips its movement checks while the player is in a loading screen, and the client's end of the join screen may never reach it, so it ends at spawn.
    @Override
    public void spawned(Session session) {
        BoarPlayer player = this.players.get(session);
        if (player != null && player.inLoadingScreen && player.currentLoadingScreen == null) {
            player.inLoadingScreen = false;
            player.sinceLoadingScreen = 0;
        }
    }

    @Override
    public void client(Session session, List<PacketContext> batch) {
        BoarPlayer player = this.players.get(session);
        if (player == null) {
            return;
        }
        for (PacketContext context : batch) {
            this.handle(player, context, BoarPacketContext.Sender.CLIENT);
        }
    }

    @Override
    public void server(Session session, PacketContext packet) {
        BoarPlayer player = this.players.get(session);
        if (player != null) {
            ((BoariumPlayerManager.AckTransport) player.getAckTransport()).serverBatchOpen = true;
            // Boar asks for an entity's definition while it handles the entity's AddEntity, so the tracker sees each packet before Boar.
            if (packet.packet() != null) {
                ((EntityTracker) player.getEntityAccessor()).observe(packet.packet(), player.uniqueEntityId);
                ((InventoryTracker) player.getInventoryAccessor()).observe(packet.packet());
            }
            this.handle(player, packet, BoarPacketContext.Sender.SERVER);
        }
    }

    // A server can be left mid-batch, with no Flush to come. Its entities, the player's ride, its items, its listed players, and Boar's timeout and fault counts for the player end with it.
    @Override
    public void preTransfer(Session session, String origin, String target) {
        this.flush(session);
        BoarPlayer player = this.players.get(session);
        if (player != null) {
            ((EntityTracker) player.getEntityAccessor()).clear();
            ((InventoryTracker) player.getInventoryAccessor()).clear();
            player.listedPlayers.clear();
            player.serverChanged();
        }
    }

    // The client keeps the blocks and items of its first server, so a server with other content sends some that the client does not have.
    @Override
    public void serverGame(Session session, ServerGameData data) {
        BoarPlayer player = this.players.get(session);
        if (player == null) {
            return;
        }
        compare(player, "blocks of", session.serverAddress(), () -> BedrockPalette.blockDifference(player.gameContent.blocks(), data.startGame()));
        compare(player, "items of", session.serverAddress(), () -> BedrockItems.itemDifference(session.itemDefinitions(), data.items()));
    }

    // A comparison that throws is a fault too, so that it does not end the session.
    private static void compare(BoarPlayer player, String what, String server, Supplier<String> difference) {
        try {
            String text = difference.get();
            if (text == null) {
                return;
            }
            boolean named = NAMED_SERVERS.contains(server) || NAMED_SERVERS.size() < MAX_NAMED_SERVERS && NAMED_SERVERS.add(server);
            player.fault(named ? what + " server " + server : what + " a server", named ? text : server + ": " + text, null, Fault.Action.NONE, true);
        } catch (RuntimeException e) {
            player.fault(what + " a server", server, e, Fault.Action.NONE, true);
        }
    }

    // A removal during the move was ignored, so Boar's timeout, its removal and the fault counts start again from the arrival.
    @Override
    public void postTransfer(Session session, String origin, String target) {
        BoarPlayer player = this.players.get(session);
        if (player != null) {
            player.serverChanged();
        }
    }

    @Override
    public void flush(Session session) {
        BoarPlayer player = this.players.get(session);
        if (player != null) {
            ((BoariumPlayerManager.AckTransport) player.getAckTransport()).serverBatchOpen = false;
        }
    }

    private void handle(BoarPlayer player, PacketContext context, BoarPacketContext.Sender sender) {
        if (context.packet() == null) {
            return;
        }
        BoarPacketContext boar = run(player, context.packet(), sender, context.droppable());
        if (boar.cancelled()) {
            context.cancel();
        } else if (boar.modified()) {
            context.setModified();
        }
    }

    @Override
    public void disconnect(Session session) {
        BoarPlayer player = this.players.remove(session);
        if (player != null) {
            this.players.alerts.forget(player);
            if (player.future != null) {
                player.future.cancel(false);
            }
            BedrockPalette.release(player.gameContent.blocks());
        }
    }

    /**
     * @return false when Boar cancelled the packet
     */
    static boolean passes(BoarPlayer player, BedrockPacket packet, BoarPacketContext.Sender sender) {
        return !run(player, packet, sender, true).cancelled();
    }

    /**
     * Shows Boar a packet from this sender, and runs the tasks Boar left for after it.
     * A task that throws is reported as a fault and skipped.
     *
     * @param droppable false when the packet goes on whatever Boar decides
     */
    private static BoarPacketContext run(BoarPlayer player, BedrockPacket packet, BoarPacketContext.Sender sender, boolean droppable) {
        BoarPacketContext context = new BoarPacketContext(player, packet, sender);
        if (!droppable) {
            context.setUndroppable();
        }
        boolean received = sender == BoarPacketContext.Sender.CLIENT;
        if (received) {
            BoarPipeline.fromClient(context);
        } else {
            BoarPipeline.fromServer(context);
        }
        if (context.cancelled()) {
            return context;
        }
        for (Runnable task : context.postTasks()) {
            try {
                task.run();
            } catch (Throwable e) {
                player.fault("task after " + packet.getClass().getSimpleName() + (received ? " from the client" : " to the client"), null, e, Fault.Action.NONE, !received);
            }
        }
        return context;
    }
}
