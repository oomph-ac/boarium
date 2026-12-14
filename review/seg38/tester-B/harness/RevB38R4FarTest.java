package ac.oomph.boarium.session;

import ac.boar.anticheat.compensated.cache.entity.EntityCache;
import ac.oomph.boarium.server.packet.Flush;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityLinkData;
import org.cloudburstmc.protocol.bedrock.packet.AddEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityAbsolutePacket;
import org.cloudburstmc.protocol.bedrock.packet.RemoveEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityLinkPacket;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;

// Reviewer B, segment 38 round 4: every list Boar keeps per actor, sampled every 10 s over 60 s: 100 far mobs, far vehicles, a vehicle the player rides
// and far ones mobs ride, mobs removed and added again, and mobs that walk back and forth across the 16-block tick line.
class RevB38R4FarTest extends RevB38Base {
    @Override BedrockCodec codec() { return Bedrock_v2225.CODEC; }
    @Override boolean off() { return false; }

    // The largest size of every collection reachable from Boar's objects of one actor (its EntityCache and what it holds), by field path.
    static void sizes(Object o, String path, Map<String, Integer> max, Set<Object> seen, int depth) throws IllegalAccessException {
        if (o == null || depth > 4 || !seen.add(o)) {
            return;
        }
        for (Class<?> c = o.getClass(); c != null && c.getName().startsWith("ac.boar"); c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) {
                    continue;
                }
                f.setAccessible(true);
                Object v = f.get(o);
                String p = path + "." + f.getName();
                if (v instanceof Collection<?> col) {
                    max.merge(p, col.size(), Math::max);
                    if (col.size() > 0 && col.size() < 200) {
                        for (Object item : col) {
                            if (item != null && item.getClass().getName().startsWith("ac.boar")) {
                                sizes(item, p + "[]", max, seen, depth + 1);
                            }
                        }
                    }
                } else if (v instanceof Map<?, ?> map) {
                    max.merge(p, map.size(), Math::max);
                } else if (v != null && v.getClass().getName().startsWith("ac.boar") && !(v instanceof ac.boar.anticheat.player.BoarPlayer)) {
                    sizes(v, p, max, seen, depth + 1);
                }
            }
        }
    }

    String sample(String label) throws Exception {
        return onLoop(this.session, () -> {
            Map<String, Integer> max = new TreeMap<>();
            int n = 0;
            for (EntityCache e : this.player.compensatedWorld.getEntities().values()) {
                n++;
                sizes(e, "E", max, Collections.newSetFromMap(new IdentityHashMap<>()), 0);
            }
            StringBuilder b = new StringBuilder(label + " entities=" + n);
            for (Map.Entry<String, Integer> m : max.entrySet()) {
                if (m.getValue() > 2) {
                    b.append(' ').append(m.getKey()).append('=').append(m.getValue());
                }
            }
            return b.toString();
        });
    }

    long usedMb() {
        System.gc();
        Runtime rt = Runtime.getRuntime();
        return (rt.totalMemory() - rt.freeMemory()) >> 20;
    }

    MoveEntityAbsolutePacket move(long id, float[] p, boolean onGround) {
        MoveEntityAbsolutePacket m = new MoveEntityAbsolutePacket();
        m.setRuntimeEntityId(id);
        m.setPosition(Vector3f.from(p[0], p[1], p[2]));
        m.setRotation(Vector3f.ZERO);
        m.setOnGround(onGround);
        return m;
    }

    AddEntityPacket add(long id, String type, float[] p) {
        AddEntityPacket add = this.addEntity(id, -id, type);
        add.setPosition(Vector3f.from(p[0], p[1], p[2]));
        return add;
    }

    interface Mover {
        // Sends this tick's packets for step k (0-based, 50 ms apart).
        void step(int k) throws Exception;
    }

    // Runs 60 s of 50 ms steps, sampling every 10 s.
    void runFor(String name, Mover mover) throws Exception {
        Handler none = d -> {};
        long next = System.nanoTime();
        StringBuilder out = new StringBuilder();
        long startMb = this.usedMb();
        for (int k = 0; k < 1200; k++) {
            next += 50 * MS;
            mover.step(k);
            this.server.send(new Flush());
            this.sendUp(System.nanoTime(), this.input(0, -90));
            while (System.nanoTime() < next) {
                this.pump(none);
                Thread.sleep(1);
            }
            if ((k + 1) % 200 == 0) {
                out.append(System.lineSeparator()).append("  ").append(this.sample("t=" + (k + 1) / 20 + "s tick=" + this.player.tick)).append(" heapMb=")
                        .append(this.usedMb()).append(" violations=").append(this.violations.size()).append(" chars=")
                        .append(this.violations.stream().mapToLong(String::length).sum());
            }
        }
        this.record(name + " startHeapMb=" + startMb + out);
        this.unlisten();
    }

    float[] ring(int i, int n, double r) {
        double a = 2 * Math.PI * i / n;
        return new float[]{(float) (this.feet.x + r * Math.cos(a)), this.feet.y, (float) (this.feet.z + r * Math.sin(a))};
    }

    @Test
    void f01_far100() throws Exception {
        this.rnd = new Random(5);
        this.stand(false);
        int n = 100;
        float[][] mobs = new float[n][];
        for (int i = 0; i < n; i++) {
            mobs[i] = this.ring(i, n, 20 + this.rnd.nextDouble() * 20);
            this.server.send(this.add(100 + i, "minecraft:cow", mobs[i]));
        }
        this.runFor("far100cows", k -> {
            for (int i = 0; i < n; i++) {
                mobs[i][0] += 0.1F * (float) Math.cos(k * 0.1 + i);
                mobs[i][2] += 0.1F * (float) Math.sin(k * 0.1 + i);
                // every 7th mob hops now and then, so off-ground moves are in the lists too
                boolean air = i % 7 == 0 && k % 40 < 8;
                this.server.send(this.move(100 + i, new float[]{mobs[i][0], mobs[i][1] + (air ? 0.5F : 0), mobs[i][2]}, !air));
            }
        });
    }

    @Test
    void f02_farVehicles() throws Exception {
        this.rnd = new Random(6);
        this.stand(false);
        String[] types = {"minecraft:boat", "minecraft:minecart", "minecraft:horse", "minecraft:pig", "minecraft:strider", "minecraft:camel",
                "minecraft:donkey", "minecraft:chest_boat"};
        int n = 24;
        float[][] v = new float[n][];
        for (int i = 0; i < n; i++) {
            v[i] = this.ring(i, n, 20 + this.rnd.nextDouble() * 20);
            this.server.send(this.add(200 + i, types[i % types.length], v[i]));
        }
        this.runFor("far24vehicles", k -> {
            for (int i = 0; i < n; i++) {
                v[i][0] += 0.2F * (float) Math.cos(k * 0.05 + i);
                v[i][2] += 0.2F * (float) Math.sin(k * 0.05 + i);
                this.server.send(this.move(200 + i, v[i], i % 3 != 0));
            }
        });
    }

    @Test
    void f03_ridden() throws Exception {
        this.rnd = new Random(7);
        this.stand(false);
        // the player rides a horse the server moves around the player's spot
        float[] horse = {this.feet.x + 0.5F, this.feet.y, this.feet.z};
        this.server.send(this.add(300, "minecraft:horse", horse));
        this.server.send(link(-300, EntityLinkData.Type.RIDER));
        // 10 far pigs, each ridden by a zombie
        int n = 10;
        float[][] pigs = new float[n][];
        for (int i = 0; i < n; i++) {
            pigs[i] = this.ring(i, n, 25 + this.rnd.nextDouble() * 10);
            this.server.send(this.add(310 + i, "minecraft:pig", pigs[i]));
            this.server.send(this.add(330 + i, "minecraft:zombie", pigs[i]));
            SetEntityLinkPacket link = new SetEntityLinkPacket();
            link.setEntityLink(new EntityLinkData(-(310 + i), -(330 + i), EntityLinkData.Type.RIDER, true, false));
            this.server.send(link);
        }
        this.runFor("riddenHorse+10farRiddenPigs", k -> {
            horse[0] = this.feet.x + 0.5F * (float) Math.cos(k * 0.05);
            horse[2] = this.feet.z + 0.5F * (float) Math.sin(k * 0.05);
            this.server.send(this.move(300, horse, true));
            for (int i = 0; i < n; i++) {
                pigs[i][0] += 0.15F * (float) Math.cos(k * 0.05 + i);
                pigs[i][2] += 0.15F * (float) Math.sin(k * 0.05 + i);
                this.server.send(this.move(310 + i, pigs[i], true));
                this.server.send(this.move(330 + i, new float[]{pigs[i][0], pigs[i][1] + 0.9F, pigs[i][2]}, false));
            }
            if (k == 20) {
                String riding = onLoop(this.session, () -> String.valueOf(this.player.getVehicleData() == null ? "none" : this.player.getVehicleData().vehicleRuntimeId));
                this.record("riddenHorse vehicle at 1 s: " + riding);
            }
        });
    }

    // The player rides a horse alone: to tell where the heap growth of f03 comes from.
    @Test
    void f06_riddenAlone() throws Exception {
        this.rnd = new Random(7);
        this.stand(false);
        float[] horse = {this.feet.x + 0.5F, this.feet.y, this.feet.z};
        this.server.send(this.add(300, "minecraft:horse", horse));
        this.server.send(link(-300, EntityLinkData.Type.RIDER));
        this.runFor("riddenHorseAlone", k -> {
            horse[0] = this.feet.x + 0.5F * (float) Math.cos(k * 0.05);
            horse[2] = this.feet.z + 0.5F * (float) Math.sin(k * 0.05);
            this.server.send(this.move(300, horse, true));
        });
    }

    // Ten far pigs ridden by zombies, no ride of the player.
    @Test
    void f07_farRiddenPigs() throws Exception {
        this.rnd = new Random(7);
        this.stand(false);
        int n = 10;
        float[][] pigs = new float[n][];
        for (int i = 0; i < n; i++) {
            pigs[i] = this.ring(i, n, 25 + this.rnd.nextDouble() * 10);
            this.server.send(this.add(310 + i, "minecraft:pig", pigs[i]));
            this.server.send(this.add(330 + i, "minecraft:zombie", pigs[i]));
            SetEntityLinkPacket link = new SetEntityLinkPacket();
            link.setEntityLink(new EntityLinkData(-(310 + i), -(330 + i), EntityLinkData.Type.RIDER, true, false));
            this.server.send(link);
        }
        this.runFor("10farRiddenPigs", k -> {
            for (int i = 0; i < n; i++) {
                pigs[i][0] += 0.15F * (float) Math.cos(k * 0.05 + i);
                pigs[i][2] += 0.15F * (float) Math.sin(k * 0.05 + i);
                this.server.send(this.move(310 + i, pigs[i], true));
                this.server.send(this.move(330 + i, new float[]{pigs[i][0], pigs[i][1] + 0.9F, pigs[i][2]}, false));
            }
        });
    }

    @Test
    void f04_remob() throws Exception {
        this.rnd = new Random(8);
        this.stand(false);
        int n = 20;
        float[][] mobs = new float[n][];
        long[] ids = new long[n];
        for (int i = 0; i < n; i++) {
            mobs[i] = this.ring(i, n, i < 10 ? 6 + i : 20 + i);
            ids[i] = 400 + i;
            this.server.send(this.add(ids[i], "minecraft:cow", mobs[i]));
        }
        long[] nextId = {1000};
        this.runFor("remob20 (10 near, 10 far; half same id, half new id; every 1 s)", k -> {
            for (int i = 0; i < n; i++) {
                if (k % 20 == i % 20 && k > 0) {
                    RemoveEntityPacket remove = new RemoveEntityPacket();
                    remove.setUniqueEntityId(-ids[i]);
                    this.server.send(remove);
                    if (i % 2 == 1) {
                        ids[i] = nextId[0]++;
                    }
                    this.server.send(this.add(ids[i], "minecraft:cow", mobs[i]));
                }
                mobs[i][0] += 0.1F * (float) Math.cos(k * 0.1 + i);
                mobs[i][2] += 0.1F * (float) Math.sin(k * 0.1 + i);
                this.server.send(this.move(ids[i], mobs[i], true));
            }
        });
    }

    @Test
    void f05_cross16() throws Exception {
        this.rnd = new Random(9);
        this.stand(false);
        int n = 10;
        this.runFor("cross16 (10 mobs, 10 to 22 blocks, 4 s a round, hop 1 in 4 rounds)", k -> {
            for (int i = 0; i < n; i++) {
                double t = k * 0.05;
                double r = 16 + 6 * Math.sin(2 * Math.PI * t / 4.0 + i);
                float[] p = this.ring(i, n, r);
                boolean air = ((int) (t / 4.0) + i) % 4 == 0 && (t % 4.0) < 0.5;
                p[1] += air ? 0.6F : 0;
                if (k == 0) {
                    this.server.send(this.add(500 + i, "minecraft:cow", p));
                }
                this.server.send(this.move(500 + i, p, !air));
            }
        });
    }
}
