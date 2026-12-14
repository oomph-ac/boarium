package ac.oomph.boarium.session;

import ac.boar.anticheat.check.impl.reach.Reach;
import ac.boar.anticheat.compensated.cache.entity.EntityCache;
import ac.boar.anticheat.prediction.vehicle.PositionSet;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

// Reviewer B, segment 38 round 5 (tip only): Boar's shown set at each attack, as Reach takes it, against the honest client's view and the newest move.
// Along the path direction u: ahead = how far the set reaches past the newest move; behindView = how far it reaches back past the client's view;
// behindNewest = past the newest move; len; perp = its width across u; out = how far the client's view is outside the set.
class RevB38R5WidthTest extends RevB38Base {
    @Override BedrockCodec codec() { return Bedrock_v2225.CODEC; }
    @Override boolean off() { return false; }

    // idx -> {set (trusted, else the whole set, else null), trusted, wire {x, y, z}, why}
    final Map<Integer, Object[]> boar = new ConcurrentHashMap<>();
    final Map<Integer, float[]> client = new ConcurrentHashMap<>();
    float speed;

    @Override
    void beforeRun(Scn s) {
        Reach.HARNESS_ATTACK = (packet, e) -> {
            if (e.getRuntimeId() != MOB) {
                return;
            }
            EntityCache.Shown sh = e.shown();
            PositionSet set = sh == null ? null : sh.trusted() != null ? sh.trusted() : sh.all();
            String why = e.getPredictedMovement() == null ? "none" : String.valueOf(e.getPredictedMovement().untrustedReason(this.player.tick));
            this.boar.put((int) packet.getClickPosition().getX(), new Object[]{set == null ? null : set.copy(), sh != null && sh.trusted() != null,
                    new float[]{e.getWireX(), e.getWireY(), e.getWireZ()}, why});
        };
    }

    @Override
    void onAttackSent(Scn s, float[] info) {
        this.client.put((int) info[0], info.clone());
    }

    @Override
    String afterRun(Scn s) {
        Reach.HARNESS_ATTACK = null;
        float ux = s.ux, uz = s.uz, wx = -uz, wz = ux;
        StringBuilder rows = new StringBuilder("idx t stoppedMs trusted why len behindView ahead behindNewest perp out viewLag viewU ticksBehind\n");
        // The view along u at each attack (one a tick), to say how many ticks back this client's own view was at the set's back edge.
        TreeMap<Integer, Float> views = new TreeMap<>();
        for (Map.Entry<Integer, float[]> v : this.client.entrySet()) {
            views.put(v.getKey(), v.getValue()[2] * ux + v.getValue()[4] * uz);
        }
        int maxTicksTrusted = 0, maxTicksAll = 0;
        // [trusted moving, trusted stopped, all moving, all stopped] x {n, max behindView, max ahead, max behindNewest, max len, max perp, max out, outCount}
        float[][] m = new float[4][8];
        for (float[] row : m) {
            Arrays.fill(row, 1, 8, -Float.MAX_VALUE);
            row[7] = 0;
        }
        float convergeTrusted = -1, convergeAll = -1;
        int missing = 0;
        for (int idx : new TreeSet<>(this.client.keySet())) {
            float[] c = this.client.get(idx);
            Object[] b = this.boar.get(idx);
            if (b == null) {
                missing++;
                continue;
            }
            PositionSet set = (PositionSet) b[0];
            boolean trusted = (Boolean) b[1];
            float[] wire = (float[]) b[2];
            if (set == null) {
                rows.append(String.format(Locale.ROOT, "%d %.0f %.0f %s %s -%n", idx, c[1], c[7], trusted, b[3]));
                continue;
            }
            float viewU = c[2] * ux + c[4] * uz, wireU = wire[0] * ux + wire[2] * uz;
            float front = set.support(ux, 0, uz), back = set.support(-ux, 0, -uz);
            float behindView = viewU + back, ahead = front - wireU, behindNewest = wireU + back, len = front + back;
            float perp = set.support(wx, 0, wz) + set.support(-wx, 0, -wz);
            float out = set.excess(c[2], c[3], c[4], 1e-3F);
            boolean stopped = c[7] >= 0;
            // Ticks back along this client's own views until one is at or behind the set's back edge (99: none in the last 20).
            float edge = -back;
            int ticks = 99;
            for (int k = 0; k <= 20 && views.containsKey(idx - k); k++) {
                if (views.get(idx - k) <= edge + 1e-3F) {
                    ticks = k;
                    break;
                }
            }
            if (trusted) {
                maxTicksTrusted = Math.max(maxTicksTrusted, ticks);
            }
            maxTicksAll = Math.max(maxTicksAll, ticks);
            rows.append(String.format(Locale.ROOT, "%d %.0f %.0f %s %s %.3f %.3f %.3f %.3f %.3f %.3f %.3f %.3f %d%n", idx, c[1], c[7], trusted, b[3], len, behindView, ahead,
                    behindNewest, perp, out, wireU - viewU, viewU, ticks));
            for (int k : trusted ? new int[]{stopped ? 1 : 0, stopped ? 3 : 2} : new int[]{stopped ? 3 : 2}) {
                float[] row = m[k];
                row[0]++;
                row[1] = Math.max(row[1], behindView);
                row[2] = Math.max(row[2], ahead);
                row[3] = Math.max(row[3], behindNewest);
                row[4] = Math.max(row[4], len);
                row[5] = Math.max(row[5], perp);
                row[6] = Math.max(row[6], out);
                row[7] += out > 0.01F ? 1 : 0;
            }
            if (stopped && len > 0.01F) {
                if (trusted) {
                    convergeTrusted = Math.max(convergeTrusted, c[7]);
                }
                convergeAll = Math.max(convergeAll, c[7]);
            }
        }
        try {
            Files.writeString(OUT.getParent().resolve("width-" + s.name + ".txt"), rows);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        String[] names = {"trustedMoving", "trustedStopped", "allMoving", "allStopped"};
        StringBuilder out = new StringBuilder(String.format(Locale.ROOT, " speed=%.1f missing=%d convergeMsTrusted=%.0f convergeMsAll=%.0f ticksBehindTrusted=%d ticksBehindAll=%d", this.speed,
                missing, convergeTrusted, convergeAll, maxTicksTrusted, maxTicksAll));
        for (int k = 0; k < 4; k++) {
            float[] r = m[k];
            if (r[0] == 0) {
                out.append(' ').append(names[k]).append("{n=0}");
                continue;
            }
            out.append(String.format(Locale.ROOT, " %s{n=%.0f behindView=%.3f ahead=%.3f behindNewest=%.3f len=%.3f perp=%.3f out=%.3f outN=%.0f}", names[k], r[0], r[1], r[2],
                    r[3], r[4], r[5], r[6], r[7]));
        }
        return out.toString();
    }

    Scn width(String name, RevB38Base.MobPath path, float speed, long... gaps) {
        Scn s = new Scn(name);
        s.aim = Aim.PREV;
        s.alwaysAttack = true;
        s.skipSame = true;
        s.path = path;
        s.gapsMs = gaps;
        this.speed = speed;
        return s;
    }

    // Walks 7 blocks along x (2.2 a second, from 1.2 s), then stands 10 s.
    Scn walkStop(String name, long gap) {
        Scn s = width(name, RevB38R5.walkStop(-5F, 2F, 1.6F, 2.2F, 1.2), 2.2F, gap);
        s.seconds = 13.5;
        return s;
    }

    Scn pause(String name, long pauseMs) {
        Scn s = width(name, RevB38R5.pauses(-6F, 1.6F, 2.2F, 1.2, 0.6, pauseMs / 1000.0, 3.6), 2.2F, 50);
        s.seconds = 3.6 + 6 * pauseMs / 1000.0 + 2.5;
        return s;
    }

    @Test void w01() throws Exception { this.run(walkStop("walkStop+gap50", 50)); }
    @Test void w02() throws Exception { this.run(walkStop("walkStop+gap200", 200)); }
    @Test void w03() throws Exception { this.run(walkStop("walkStop+gap400", 400)); }
    @Test void w04() throws Exception { this.run(pause("pause250", 250)); }
    @Test void w05() throws Exception { this.run(pause("pause500", 500)); }
    @Test void w06() throws Exception { this.run(pause("pause1000", 1000)); }
    @Test void w07() throws Exception { Scn s = width("burst3x0+150", RevB38R5.walkStop(-5F, 2F, 1.6F, 2.2F, 1.2), 2.2F, 0, 0, 150); s.seconds = 6; this.run(s); }
    @Test void w08() throws Exception { Scn s = width("burst5x5+180sprint", RevB38R5.walkStop(-6F, 4F, 1.6F, 5.6F, 1.2), 5.6F, 5, 5, 5, 5, 180); s.seconds = 5; this.run(s); }
    @Test void w09() throws Exception { Scn s = width("sprintStop+gap50", RevB38R5.walkStop(-6F, 4F, 1.6F, 5.6F, 1.2), 5.6F, 50); s.seconds = 5; this.run(s); }
    @Test void w10() throws Exception { Scn s = width("sprintStop+gap200", RevB38R5.walkStop(-6F, 4F, 1.6F, 5.6F, 1.2), 5.6F, 200); s.seconds = 5; this.run(s); }
    @Test void w11() throws Exception {
        Scn s = width("knock", RevB38R5.knock(-6F, 1.6F, 2.2F, 1.2, 4.6, 2.0, 3.5), 2.2F, 50);
        s.motionAt = new double[]{2.0, 3.5};
        s.seconds = 6;
        this.run(s);
    }
    @Test void w12() throws Exception { Scn s = walkStop("walkStop+gap200+lat100+j60", 200); s.downMs = 50; s.upMs = 50; s.jitterMs = 60; this.run(s); }
    @Test void w13() throws Exception { Scn s = pause("pause500+lat100+j60", 500); s.downMs = 50; s.upMs = 50; s.jitterMs = 60; this.run(s); }
    @Test void w14() throws Exception { Scn s = walkStop("walkStop+gap50+lat300+j200", 50); s.downMs = 150; s.upMs = 150; s.jitterMs = 200; this.run(s); }
}
