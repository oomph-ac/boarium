package ac.oomph.boarium.session;

import ac.boar.anticheat.Boar;
import ac.boar.anticheat.fault.Fault;
import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.protocol.BoarHandlerAdaptor;
import ac.boar.protocol.CloudburstConnection;
import io.netty.buffer.AbstractByteBufAllocator;
import io.netty.buffer.ByteBuf;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.util.ReferenceCountUtil;
import org.cloudburstmc.protocol.bedrock.BedrockPeer;
import org.cloudburstmc.protocol.bedrock.BedrockServerSession;
import org.cloudburstmc.protocol.bedrock.netty.BedrockPacketWrapper;
import org.cloudburstmc.protocol.bedrock.netty.codec.packet.BedrockPacketCodec;
import org.cloudburstmc.protocol.bedrock.netty.codec.packet.BedrockPacketCodec_v3;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.DisconnectPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.TextPacket;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;

// Boar's own packets on a Cloudburst session, as on Geyser: CloudburstConnection marks each one, and BoarHandlerAdaptor gives the pipeline the sender BOAR for a marked packet and SERVER for any other.
// Each channel here is a session of its own, with the Boar player of a boarium session, on that player's event loop.
class CloudburstConnectionTest extends BoarSessionBase {
    // No entity has this runtime ID, so Boar's route only zeroes the tick of a server packet and keeps no state of it.
    private static final long NO_ENTITY = 999_999;

    // Two own packets queued with a server packet between them, as two corrections and a server teleport in one tick. Then one sent at once.
    @Test
    void marksEachOwnPacketAndNoServerPacket() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        CloudburstChannel channel = onLoop(session, () -> new CloudburstChannel(player, session));
        List<SetEntityDataPacket> packets = List.of(metadata(), metadata(), metadata(), metadata());
        onLoop(session, () -> {
            channel.connection.sendPacket(packets.get(0));
            channel.session.sendPacket(packets.get(1));
            channel.connection.sendPacket(packets.get(2));
            return null;
        });
        assertEquals(List.of(42L, 0L, 42L), channel.flush(session));
        onLoop(session, () -> {
            channel.connection.sendPacketImmediately(packets.get(3));
            return null;
        });
        assertEquals(List.of(42L), channel.flush(session));
        this.assertNothingFailed();
    }

    // Only the newest MAX_MARKED marks are kept: with one more of Boar's packets waiting for the flush, the oldest is taken as the server's.
    @Test
    void keepsOnlyTheNewestMarks() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        CloudburstChannel channel = onLoop(session, () -> new CloudburstChannel(player, session));
        onLoop(session, () -> {
            for (int i = 0; i <= CloudburstConnection.MAX_MARKED; i++) {
                channel.connection.sendPacket(metadata());
            }
            return null;
        });
        List<Long> ticks = channel.flush(session);
        assertEquals(CloudburstConnection.MAX_MARKED + 1, ticks.size());
        assertEquals(0L, ticks.getFirst());
        assertEquals(List.of(42L), ticks.subList(1, ticks.size()).stream().distinct().toList());
        this.assertNothingFailed();
    }

    // A packet Boar drops, one it cannot encode, and one with a task that throws. No write fails, since a failed one is an error of the whole channel, and the packet with the task goes out.
    @Test
    void dropsAPacketWithoutAnErrorOfTheChannel() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        SetEntityDataPacket dropped = metadata();
        SetEntityDataPacket sent = metadata();
        RuntimeException thrown = new IllegalStateException("thrown by the test");
        this.insert(everyPacket(context -> {
            if (context.packet() == dropped) {
                context.cancel("cancelled by the test");
            } else if (context.packet() == sent) {
                context.postTasks().add(() -> {
                    throw thrown;
                });
            }
        }));
        CloudburstChannel channel = onLoop(session, () -> new CloudburstChannel(player, session));
        onLoop(session, () -> {
            channel.session.sendPacket(dropped);
            channel.session.sendPacket(new TextPacket());
            channel.session.sendPacket(sent);
            return null;
        });
        assertEquals(List.of(0L), channel.flush(session));
        onLoop(session, () -> {
            channel.channel.checkException();
            return null;
        });
        assertEquals(Fault.Action.STATE_LOST, this.expectFault("encode of TextPacket to the client").action());
        assertSame(thrown, this.expectFault("task after SetEntityDataPacket to the client").cause());
        this.assertNothingFailed();
    }

    // The machine has no memory left for the bytes of a packet. Boar does not catch that, and the packet is released.
    @Test
    void releasesAPacketThereIsNoMemoryFor() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        CloudburstChannel channel = onLoop(session, () -> new CloudburstChannel(player, session));
        BedrockPacketWrapper wrapper = BedrockPacketWrapper.create(0, 0, 0, metadata(), null);
        OutOfMemoryError thrown = new OutOfMemoryError("thrown by the test");
        channel.channel.config().setAllocator(new AbstractByteBufAllocator() {
            @Override
            protected ByteBuf newHeapBuffer(int initialCapacity, int maxCapacity) {
                throw thrown;
            }

            @Override
            protected ByteBuf newDirectBuffer(int initialCapacity, int maxCapacity) {
                throw thrown;
            }

            @Override
            public boolean isDirectBufferPooled() {
                return false;
            }
        });
        assertSame(thrown, onLoop(session, () -> channel.channel.write(wrapper).cause()));
        assertEquals(0, wrapper.refCnt());
        this.assertNothingFailed();
    }

    // Once the player has left, the packet that kicks it still goes out, and no other.
    @Test
    void sendsTheKickOfAPlayerThatLeft() throws Exception {
        Session session = this.spawn();
        BoarPlayer player = Boar.getInstance().getPlayerManager().get(session);
        CloudburstChannel channel = onLoop(session, () -> new CloudburstChannel(player, session));
        this.client.session.get().disconnect();
        awaitOnLoop(session, player::isClosed);
        onLoop(session, () -> {
            channel.session.sendPacket(metadata());
            channel.session.disconnect("kicked by the test");
            return null;
        });
        List<BedrockPacket> sent = channel.packets(session);
        assertEquals(1, sent.size(), sent.toString());
        assertEquals("kicked by the test", assertInstanceOf(DisconnectPacket.class, sent.getFirst()).getKickMessage().toString());
        // The test's recorder encodes each packet with the codec of the client, which is gone.
        this.expectFault("hook Recorder before DisconnectPacket to the client");
        this.assertNothingFailed();
    }

    // Metadata at tick 42, which Boar zeroes only when the server sent it.
    private static SetEntityDataPacket metadata() {
        SetEntityDataPacket metadata = new SetEntityDataPacket();
        metadata.setRuntimeEntityId(NO_ENTITY);
        metadata.setTick(42);
        return metadata;
    }

    // A Cloudburst session on an embedded channel, with Boar's handler after the packet codec, as Boar's player manager adds it on Geyser.
    private static final class CloudburstChannel {
        final EmbeddedChannel channel = new EmbeddedChannel();
        final BedrockServerSession session;
        final CloudburstConnection connection;

        CloudburstChannel(BoarPlayer player, Session boarium) {
            BedrockPacketCodec codec = new BedrockPacketCodec_v3();
            codec.setCodec(boarium.codec());
            BedrockPeer peer = new BedrockPeer(this.channel, BedrockServerSession::new);
            this.channel.pipeline().addLast(BedrockPacketCodec.NAME, codec).addLast(BedrockPeer.NAME, peer);
            this.session = new BedrockServerSession(peer, 0);
            this.connection = new CloudburstConnection(this.session);
            this.channel.pipeline().addAfter(BedrockPacketCodec.NAME, BoarHandlerAdaptor.NAME, new BoarHandlerAdaptor(player, codec, this.connection));
        }

        // Runs the session's flush, which waits a few milliseconds, and gives the tick of each packet that left the channel, in order.
        List<Long> flush(Session boarium) throws Exception {
            return this.packets(boarium).stream().map(packet -> ((SetEntityDataPacket) packet).getTick()).toList();
        }

        List<BedrockPacket> packets(Session boarium) throws Exception {
            Thread.sleep(100);
            return onLoop(boarium, () -> {
                this.channel.runPendingTasks();
                List<BedrockPacket> packets = new ArrayList<>();
                for (Object out; (out = this.channel.readOutbound()) != null; ) {
                    packets.add(((BedrockPacketWrapper) out).getPacket());
                    ReferenceCountUtil.release(out);
                }
                return packets;
            });
        }
    }
}
