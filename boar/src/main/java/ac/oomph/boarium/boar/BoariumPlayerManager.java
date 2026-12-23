package ac.oomph.boarium.boar;

import ac.boar.anticheat.Boar;
import ac.boar.anticheat.ack.BatchAcknowledgmentTransport;
import ac.boar.anticheat.ack.BoarAcknowledgmentTransport;
import ac.boar.anticheat.data.vanilla.Attribute;
import ac.boar.anticheat.data.vanilla.AttributeInstance;
import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.anticheat.player.accessor.InventoryAccessor;
import ac.boar.api.anticheat.model.NetworkSession;
import ac.boar.protocol.BoarBatchAcknowledger;
import ac.boar.protocol.BoarConnection;
import ac.boar.protocol.BoarPacketContext;
import ac.oomph.boarium.boar.blocks.BedrockPalette;
import ac.oomph.boarium.client.ClientDisconnect;
import ac.oomph.boarium.session.Session;
import io.netty.channel.Channel;
import io.netty.util.ReferenceCountUtil;
import org.cloudburstmc.protocol.bedrock.data.BuildPlatform;
import org.cloudburstmc.protocol.bedrock.netty.codec.packet.BedrockPacketCodec;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.TextPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket;
import org.jose4j.json.JsonUtil;
import org.jose4j.lang.JoseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.RejectedExecutionException;

/**
 * Boar's players, one for each boarium session that reached its StartGame.
 */
final class BoariumPlayerManager extends BedrockPlayerManager<Session> {
    private static final Logger LOG = LoggerFactory.getLogger(BoariumPlayerManager.class);

    final ConsoleAlerts alerts;

    BoariumPlayerManager(int alertLimit) {
        this.alerts = new ConsoleAlerts(alertLimit);
    }

    @Override
    public BoarPlayer add(Session session) {
        BoarPlayer player = super.add(session);
        ((InventoryTracker) player.getInventoryAccessor()).player = player;
        return player;
    }

    @Override
    protected NetworkSession createNetworkSession(Session session) {
        return new BoariumNetworkSession(session, deviceOs(session.client().clientData()));
    }

    @Override
    protected BoarConnection getConnection(Session session) {
        return new Connection(this, session);
    }

    @Override
    protected InventoryAccessor createInventoryAccessor(Session session) {
        return new InventoryTracker(session);
    }

    @Override
    protected Map<String, AttributeInstance> createDefaultAttributes() {
        // A player's base movement speed.
        return Map.of(Attribute.MOVEMENT.getIdentifier(), new AttributeInstance(0.1F));
    }

    @Override
    protected BoarAcknowledgmentTransport createAckTransport(BoarPlayer player) {
        return new AckTransport(player);
    }

    // Boar sees the player's packets through the session's processor, so only Boar's acknowledgments go in the pipeline, at the end of each batch the client is sent.
    @Override
    protected void installHandlers(BoarPlayer player, Channel channel) {
        channel.pipeline().addAfter(BedrockPacketCodec.NAME, BoarBatchAcknowledger.NAME, new BoarBatchAcknowledger(player));
        Session session = ((BoariumNetworkSession) player.getSession()).session();
        // A packet Boar replays must not reach Boar again, and the session's own sends skip the processor.
        player.setPacketInjector(session::sendToServer);
    }

    // On boarium Boar acts on what it finds, whatever disable-mitigations in Boar's own config says.
    @Override
    protected boolean shouldDisableMitigations(Session session) {
        return false;
    }

    // The client data's DeviceOS, or 0 (unknown) when it has none or it does not fit in an int.
    static int deviceOs(byte[] clientData) {
        try {
            return JsonUtil.parseJson(new String(clientData, StandardCharsets.UTF_8)).get("DeviceOS") instanceof Number os && os.doubleValue() == os.intValue() ? os.intValue() : 0;
        } catch (JoseException e) {
            return 0;
        }
    }

    record BoariumNetworkSession(Session session, int deviceOs) implements NetworkSession {
        @Override
        public String name() {
            return this.session.client().identity().displayName();
        }

        @Override
        public UUID uuid() {
            return this.session.client().identity().uuid();
        }

        @Override
        public void sendMessage(String message) {
            TextPacket text = new TextPacket();
            text.setType(TextPacket.Type.RAW);
            text.setSourceName("");
            text.setMessage(message);
            text.setXuid("");
            text.setPlatformChatId("");
            text.setFilteredMessage("");
            this.session.sendToClient(text, true);
        }

        @Override
        public boolean hasPermission(String permission) {
            return false;
        }

        @Override
        public boolean isClosed() {
            return ClientDisconnect.ended(this.session.client().session()).isDone();
        }

        @Override
        public void disconnect(String reason) {
            ClientDisconnect.disconnect(this.session.client().session(), reason);
        }

        // A PlayStation answers Boar's NetworkStackLatency with the timestamp times a thousand, not a million.
        @Override
        public boolean requiresPingMagnitude() {
            return this.deviceOs == BuildPlatform.SONY.getId();
        }

        // Windows seeds random offsets from 64-bit X; Xbox is untested and assumed to match it, as in Boar.
        @Override
        public boolean wideRandomOffsetSeed() {
            return this.deviceOs == BuildPlatform.UWP.getId() || this.deviceOs == BuildPlatform.WIN32.getId() || this.deviceOs == BuildPlatform.XBOX.getId();
        }

        // The proxy takes Boar's removal of a player as the loss of its server.
        @Override
        public void disconnectFromServer(String reason) {
            LOG.info("Boar takes {} off its server: {}", this.name(), ConsoleAlerts.plain(reason));
            this.session.leaveServer(reason);
        }

        @Override
        public int protocolVersion() {
            return this.session.codec().getProtocolVersion();
        }
    }

    // Boar's own packets to the client go through Boar first, as the server's do, since it keeps track of the NetworkStackLatency packets it sends.
    private record Connection(BoariumPlayerManager players, Session session) implements BoarConnection {
        @Override
        public void sendPacket(BedrockPacket packet) {
            this.send(packet, false);
        }

        @Override
        public void sendPacketImmediately(BedrockPacket packet) {
            this.send(packet, true);
        }

        private void send(BedrockPacket packet, boolean immediately) {
            if (!this.getChannel().eventLoop().inEventLoop()) {
                try {
                    this.getChannel().eventLoop().execute(() -> this.send(packet, immediately));
                } catch (RejectedExecutionException e) {
                    ReferenceCountUtil.release(packet);
                }
                return;
            }
            BoarPlayer player = this.players.get(this.session);
            // Boar has no runtime ID for a block of UNKNOWN_ID, so the client keeps the block it has there.
            boolean unknownBlock = packet instanceof UpdateBlockPacket update && BedrockPalette.isUnknown(update.getDefinition());
            if (player != null && !unknownBlock && BoarProcessor.passes(player, packet, BoarPacketContext.Sender.BOAR)) {
                this.session.sendToClient(packet, immediately);
                if (!immediately) {
                    ((AckTransport) player.getAckTransport()).flushLater();
                }
            } else {
                ReferenceCountUtil.release(packet);
            }
        }

        @Override
        public Channel getChannel() {
            return this.session.client().session().getPeer().getChannel();
        }
    }

    // Boar's acknowledgments, and the flushes of its own packets to the client. Neither flushes a half-written server batch, which only the server's Flush or a transfer ends.
    static final class AckTransport extends BatchAcknowledgmentTransport {
        // Only used on the client's event loop.
        boolean serverBatchOpen;
        private boolean flushQueued;

        AckTransport(BoarPlayer player) {
            super(player);
        }

        @Override
        public void keepalive() {
            if (!this.serverBatchOpen) {
                super.keepalive();
            }
        }

        // Flushes Boar's own packets to the client once the task that wrote them is done. They would otherwise wait for the server's next Flush, since Boar skips its keepalive while an acknowledgment is pending.
        void flushLater() {
            if (this.serverBatchOpen || this.flushQueued) {
                return;
            }
            Channel channel = this.player.getConnection().getChannel();
            try {
                channel.eventLoop().execute(() -> {
                    this.flushQueued = false;
                    if (!this.serverBatchOpen) {
                        channel.flush();
                    }
                });
                this.flushQueued = true;
            } catch (RejectedExecutionException e) {
                // The client has left.
            }
        }
    }
}
