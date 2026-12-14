package ac.oomph.boarium.session;

import ac.boar.anticheat.compensated.cache.entity.EntityCache;
import ac.boar.anticheat.entity.component.PredictedMovementComponent;
import ac.boar.anticheat.prediction.vehicle.FollowerEnvelope;
import ac.oomph.boarium.server.packet.Flush;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.cloudburstmc.protocol.bedrock.packet.AddEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityAbsolutePacket;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Locale;
import java.util.Random;

// Reviewer B, segment 38 round 3: what Boar keeps for mobs that walk more than 16 blocks from the player, where PredictedMovementComponent is not ticked.
// 20 mobs 20 to 40 blocks away move every 50 ms for 30 s. Then one comes close, and its first ticks are timed.
class RevB38FarTest extends RevB38Base {
    @Override BedrockCodec codec() { return Bedrock_v2225.CODEC; }
    @Override boolean off() { return false; }

    static int size(Object owner, Class<?> type, String field) throws Exception {
        Field f = type.getDeclaredField(field);
        f.setAccessible(true);
        return ((Collection<?>) f.get(owner)).size();
    }

    @Test
    void farMobs() throws Exception {
        this.rnd = new Random(5);
        this.stand(false);
        int n = 20;
        float[][] mobs = new float[n][3];
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n, r = 20 + this.rnd.nextDouble() * 20;
            mobs[i] = new float[]{(float) (this.feet.x + r * Math.cos(a)), this.feet.y, (float) (this.feet.z + r * Math.sin(a))};
            AddEntityPacket add = this.addEntity(100 + i, -(100 + i), "minecraft:cow");
            add.setPosition(Vector3f.from(mobs[i][0], mobs[i][1], mobs[i][2]));
            this.server.send(add);
        }
        this.server.send(new Flush());
        Handler none = d -> {};
        long next = System.nanoTime();
        StringBuilder sizes = new StringBuilder();
        for (int k = 0; k < 600; k++) {
            next += 50 * MS;
            for (int i = 0; i < n; i++) {
                // a small circle in place, far away
                mobs[i][0] += 0.1F * (float) Math.cos(k * 0.1 + i);
                mobs[i][2] += 0.1F * (float) Math.sin(k * 0.1 + i);
                MoveEntityAbsolutePacket m = new MoveEntityAbsolutePacket();
                m.setRuntimeEntityId(100 + i);
                m.setPosition(Vector3f.from(mobs[i][0], mobs[i][1], mobs[i][2]));
                m.setRotation(Vector3f.ZERO);
                m.setOnGround(true);
                this.server.send(m);
            }
            this.server.send(new Flush());
            this.sendUp(System.nanoTime(), this.input(0, -90));
            while (System.nanoTime() < next) {
                this.pump(none);
                Thread.sleep(1);
            }
            if (k == 199 || k == 399 || k == 599) {
                String s = onLoop(this.session, () -> {
                    EntityCache e = this.player.compensatedWorld.getEntity(100);
                    PredictedMovementComponent c = e.getPredictedMovement();
                    return "after " + this.player.tick + " inputs: recent=" + size(c, PredictedMovementComponent.class, "recent") + " periods="
                            + size(c.envelope(), FollowerEnvelope.class, "periods");
                });
                sizes.append(s).append("; ");
            }
        }
        // mob 0 comes within 3 blocks; time the inputs that tick it first
        float[] near = {this.feet.x + 3, this.feet.y, this.feet.z};
        MoveEntityAbsolutePacket m = new MoveEntityAbsolutePacket();
        m.setRuntimeEntityId(100);
        m.setPosition(Vector3f.from(near[0], near[1], near[2]));
        m.setRotation(Vector3f.ZERO);
        m.setOnGround(true);
        m.setTeleported(true);
        this.server.send(m);
        this.server.send(new Flush());
        for (int k = 0; k < 10; k++) {
            this.sendUp(System.nanoTime(), this.input(0, -90));
            long until = System.nanoTime() + 50 * MS;
            while (System.nanoTime() < until) {
                this.pump(none);
                Thread.sleep(1);
            }
        }
        String after = onLoop(this.session, () -> {
            EntityCache e = this.player.compensatedWorld.getEntity(100);
            PredictedMovementComponent c = e.getPredictedMovement();
            long t0 = System.nanoTime();
            this.player.tick++;
            this.player.tickFollowerHistories();
            long one = System.nanoTime() - t0;
            return "near: recent=" + size(c, PredictedMovementComponent.class, "recent") + " periods=" + size(c.envelope(), FollowerEnvelope.class, "periods")
                    + " oneTickNs=" + one;
        });
        this.record(String.format(Locale.ROOT, "far mobs=%d %s%s", n, sizes, after));
        this.unlisten();
    }
}
