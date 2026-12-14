package ac.oomph.boarium.session;

import ac.boar.anticheat.check.impl.reach.Reach;
import ac.boar.anticheat.compensated.cache.entity.EntityCache;
import ac.boar.anticheat.prediction.vehicle.PositionSet;
import ac.boar.anticheat.util.MathUtil;
import ac.boar.anticheat.util.math.Box;
import ac.boar.anticheat.util.math.Vec3;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

// Implementer's diagnostic, round 6 (tip only): why far+0.2 passes more hits than base. For each attack, the ray to the aim point against Boar's own two
// boxes, the cover boxes of the trusted set (as Reach takes them), the same set cut into 0.005-block slices, and the client's boxes from its view
// before this tick to its view after it (one tick of its motion). All boxes grown by 0.1 as ReachUtil does.
class RevB38R6FarDiagTest extends RevB38Base {
    @Override BedrockCodec codec() { return Bedrock_v2225.CODEC; }
    @Override boolean off() { return false; }

    static final float TOL = 2.91F, GROW = 0.1F;
    final Map<Integer, Object[]> boar = new ConcurrentHashMap<>();
    final Map<Integer, float[]> client = new ConcurrentHashMap<>();
    float hw = 0.45F, h = 1.3F;
    // Over passes Boar's own boxes do not explain: the most the band is nearer than the client's box after this tick, the set than the band, the cover than the set.
    float gainBand, gainSet, gainSlices;

    static List<Box> boxes(EntityCache e, PositionSet set, float size, int count) {
        List<Box> out = new ArrayList<>();
        float half = e.getDimensions().width() / 2.0F;
        for (float[] b : set.cover(size, count)) {
            out.add(new Box(b[0] - half, b[1] - e.getYOffset(), b[2] - half, b[3] + half, b[4] - e.getYOffset() + e.getDimensions().height(), b[5] + half));
        }
        return out;
    }

    @Override
    void beforeRun(Scn s) {
        this.hw = s.halfWidth;
        this.h = s.height;
        Reach.HARNESS_ATTACK = (packet, e) -> {
            if (e.getRuntimeId() != MOB) {
                return;
            }
            EntityCache.Shown sh = e.shown();
            PositionSet set = sh == null ? null : sh.trusted();
            List<Box> own = List.of(e.getCurrent().calculateBoundingBox(e.getCurrent().getPos()), e.getCurrent().getBoundingBox());
            this.boar.put((int) packet.getClickPosition().getX(), new Object[]{set == null ? null : e.shownBoxes(set), set == null ? null : boxes(e, set, 0.005F, 4000), own,
                    set == null ? null : set.copy()});
        };
    }

    @Override
    void onAttackSent(Scn s, float[] info) {
        this.client.put((int) info[0], info.clone());
    }

    float fromPitch, fromYaw, toPitch, toYaw;

    // ReachUtil's hit on one box: the box's closest point when the look swept past it between the two inputs, else the ray at the clamped look.
    Vec3 hit(Box box, Vec3 eye) {
        float x = Math.clamp(eye.x, box.minX, box.maxX) - eye.x, y = Math.clamp(eye.y, box.minY, box.maxY) - eye.y, z = Math.clamp(eye.z, box.minZ, box.maxZ) - eye.z;
        float closestSq = x * x + y * y + z * z;
        if (closestSq == 0) {
            return eye;
        }
        float toYawW = this.fromYaw + MathUtil.wrapDegrees(this.toYaw - this.fromYaw), middleYaw = (this.fromYaw + toYawW) / 2;
        float closestPitch = (float) -Math.toDegrees(Math.asin(y / Math.sqrt(closestSq)));
        float closestYaw = middleYaw + MathUtil.wrapDegrees((float) -Math.toDegrees(Math.atan2(x, z)) - middleYaw);
        float pitch = Math.clamp(closestPitch, Math.min(this.fromPitch, this.toPitch), Math.max(this.fromPitch, this.toPitch));
        float yaw = Math.clamp(closestYaw, Math.min(this.fromYaw, toYawW), Math.max(this.fromYaw, toYawW));
        if (pitch == closestPitch && yaw == closestYaw) {
            return eye.add(x, y, z);
        }
        return box.clip(eye, eye.add(MathUtil.getRotationVector(pitch, yaw).multiply(7))).orElse(null);
    }

    float ray(Vec3 eye, Vec3 end, Collection<Box> boxes) {
        float best = Float.MAX_VALUE;
        if (boxes == null) {
            return best;
        }
        for (Box b : boxes) {
            Vec3 hit = this.hit(b.expand(GROW), eye);
            if (hit != null) {
                best = Math.min(best, (float) Math.sqrt(hit.squaredDistanceTo(eye)));
            }
        }
        return best;
    }

    Box at(float x, float y, float z) {
        return new Box(x - this.hw, y, z - this.hw, x + this.hw, y + this.h, z + this.hw);
    }

    static String f(float v) {
        return v == Float.MAX_VALUE ? "-" : String.format(Locale.ROOT, "%.3f", v);
    }

    @Override
    String afterRun(Scn s) {
        Reach.HARNESS_ATTACK = null;
        float[] e = this.eye();
        Vec3 eye = new Vec3(e[0], e[1], e[2]);
        StringBuilder rows = new StringBuilder("idx passed aim dOwn dCover dFine dBand dSx class\n");
        // by class: {count, max aim distance}
        Map<String, float[]> by = new TreeMap<>();
        for (int idx : new TreeSet<>(this.client.keySet())) {
            float[] c = this.client.get(idx);
            Object[] b = this.boar.get(idx);
            if (b == null || c.length < 17) {
                continue;
            }
            float[] aim = {c[11], c[12], c[13]};
            float[] look = this.look(aim);
            this.fromPitch = c[15];
            this.fromYaw = c[16];
            this.toPitch = look[0];
            this.toYaw = look[1];
            float dx = aim[0] - e[0], dy = aim[1] - e[1], dz = aim[2] - e[2], len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            Vec3 end = new Vec3(e[0] + dx / len * 7, e[1] + dy / len * 7, e[2] + dz / len * 7);
            @SuppressWarnings("unchecked") List<Box> cover = (List<Box>) b[0], fine = (List<Box>) b[1], own = (List<Box>) b[2];
            List<Box> band = new ArrayList<>();
            for (int k = 0; k <= 20; k++) {
                float t = k / 20F;
                band.add(this.at(c[2] + (c[8] - c[2]) * t, c[3] + (c[9] - c[3]) * t, c[4] + (c[10] - c[4]) * t));
            }
            float dOwn = this.ray(eye, end, own), dCover = this.ray(eye, end, cover), dFine = this.ray(eye, end, fine), dBand = this.ray(eye, end, band),
                    dSx = this.ray(eye, end, List.of(this.at(c[8], c[9], c[10])));
            boolean passed = this.passed.contains(idx);
            String cls = dOwn <= TOL ? "own" : dBand <= TOL && dCover <= TOL ? "band" : dFine <= TOL ? "setPastBand" : dCover <= TOL ? "coverSlices" : "none";
            rows.append(String.format(Locale.ROOT, "%d %s %.3f %s %s %s %s %s %s%n", idx, passed, c[14], f(dOwn), f(dCover), f(dFine), f(dBand), f(dSx), cls));
            float[] m = by.computeIfAbsent(cls + (passed ? "+" : "-"), k -> new float[]{0, 0, Float.MAX_VALUE});
            m[0]++;
            m[1] = Math.max(m[1], c[14]);
            m[2] = Math.min(m[2], c[14]);
            if (passed && dOwn > TOL) {
                this.gainSet = Math.max(this.gainSet, Math.min(dBand, 7F) - dFine);
                this.gainSlices = Math.max(this.gainSlices, Math.min(dFine, 7F) - dCover);
                this.gainBand = Math.max(this.gainBand, Math.min(dSx, 7F) - dBand);
            }
        }
        try {
            Files.writeString(OUT.getParent().resolve("fardiag-" + s.name + ".txt"), rows);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
        StringBuilder out = new StringBuilder(String.format(Locale.ROOT, " diag gainBand=%.3f gainSetPastBand=%.3f gainSlices=%.3f", this.gainBand, this.gainSet, this.gainSlices));
        by.forEach((k, v) -> out.append(String.format(Locale.ROOT, " %s{n=%.0f aim=%.3f..%.3f}", k, v[0], v[2], v[1])));
        return out.toString();
    }

    Scn far(String name, float extra, double seconds) {
        Scn s = new Scn(name);
        s.aim = Aim.FAR;
        s.aimParam = extra;
        s.path = circle(3.4F + extra, 2.2F);
        s.seconds = seconds;
        return s;
    }

    @Test void d01() throws Exception { this.run(far("far+0.2", 0.2F, 5)); }
    @Test void d02() throws Exception { this.run(far("far+0.2long", 0.2F, 20)); }
}
