package ac.oomph.boarium.session;

import ac.oomph.boarium.server.ServerGameData;
import org.cloudburstmc.protocol.bedrock.packet.StartGamePacket;

import io.netty.buffer.ByteBuf;

import java.util.List;
import java.util.Set;

/**
 * Sees and changes a player's traffic, as spectrum-internal's Processor does. Each method runs on the client's event loop, and does nothing by default.
 * Packets a processor sends itself, through {@link Session#sendToClient} and {@link Session#sendToServer}, do not come back to it.
 */
public interface Processor {
    Processor NONE = new Processor() {
    };

    /**
     * The IDs of the client packets to decode before {@link #client}, as spectrum-internal's client_decode; other client packets pass as their bytes.
     */
    default Set<Integer> clientDecode() {
        return Set.of();
    }

    /**
     * The IDs of the server packets to decode before {@link #server}. Packets the server marks for decoding are always decoded.
     */
    default Set<Integer> serverDecode() {
        return Set.of();
    }

    /**
     * Whether to decode this server packet of a type in {@link #serverDecode}, read from its body after the packet ID; a packet it skips passes as its bytes.
     */
    default boolean serverDecode(int id, ByteBuf body) {
        return true;
    }

    /**
     * Whether servers may send the player's chunks through the client's blob cache when the client supports it, which leaves only hashes of their blocks in the chunk packets.
     */
    default boolean clientCache() {
        return true;
    }

    /**
     * Called once, before the client is sent the StartGame of the first server, which the processor can change.
     */
    default void startGame(Session session, StartGamePacket startGame) {
    }

    /**
     * Called once the client has spawned in the first server's world: when it sends SetLocalPlayerAsInitialized, which the proxy handles itself, and before the server is told.
     */
    default void spawned(Session session) {
    }

    /**
     * Called with each batch the client sends, before it goes on to the server.
     */
    default void client(Session session, List<PacketContext> batch) {
    }

    /**
     * Called with each packet the server sends, and each the proxy sends the client around a transfer, before it goes on to the client. The proxy's own packets cannot be cancelled.
     */
    default void server(Session session, PacketContext packet) {
    }

    /**
     * Called before the client's packets are flushed: at the server's Flush, at spawn, and around a transfer.
     */
    default void flush(Session session) {
    }

    /**
     * Called when a transfer starts; {@code origin} is null when the player has no server.
     */
    default void preTransfer(Session session, String origin, String target) {
    }

    /**
     * Called once the player has spawned on the transfer's target, before {@link #postTransfer}, with the target's StartGame and item list, which the client is not sent: it keeps those of its first server.
     */
    default void serverGame(Session session, ServerGameData data) {
    }

    /**
     * Called once the player has spawned on the transfer's target; {@code origin} is null when the player had no server.
     */
    default void postTransfer(Session session, String origin, String target) {
    }

    /**
     * Called when a transfer fails while the client is still there; {@code origin} is null when the player had no server.
     */
    default void transferFailure(Session session, String origin, String target) {
    }

    /**
     * Called once the client has been disconnected or its connection closed.
     */
    default void disconnect(Session session) {
    }
}
