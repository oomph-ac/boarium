package ac.oomph.boarium.session;

import ac.boar.anticheat.prediction.vehicle.PositionSet;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertTrue;

// Reviewer B, segment 38 round 3: PositionSet.cover holds every point of random sets (vertices and random points), and how much bigger it is than the
// set's own bounding box, slice by slice. Also the cost of one cover.
class RevB38CoverTest {
    static final Path OUT = Path.of("C:/Users/benji/AppData/Local/Temp/claude/s/812808699971/scratchpad/seg38r5/B/out/cover.txt");

    @SuppressWarnings("unchecked")
    static List<float[]> pieces(PositionSet s) throws Exception {
        Field f = PositionSet.class.getDeclaredField("pieces");
        f.setAccessible(true);
        return (List<float[]>) f.get(s);
    }

    static PositionSet random(Random r) {
        int paths = 1 + r.nextInt(5);
        PositionSet set = null;
        float bx = 100 + r.nextFloat() * 1000, by = 64 + r.nextFloat() * 10, bz = -500 + r.nextFloat() * 1000;
        for (int p = 0; p < paths; p++) {
            List<float[]> pts = new ArrayList<>();
            int n = 2 + r.nextInt(4);
            float x = bx + (r.nextFloat() - 0.5F) * 3, y = by + (r.nextFloat() - 0.5F), z = bz + (r.nextFloat() - 0.5F) * 3;
            for (int i = 0; i < n; i++) {
                pts.add(new float[]{x, y, z});
                x += (r.nextFloat() - 0.5F) * (r.nextBoolean() ? 2.5F : 0.05F);
                y += (r.nextFloat() - 0.5F) * (r.nextInt(4) == 0 ? 1F : 0F);
                z += (r.nextFloat() - 0.5F) * (r.nextBoolean() ? 2.5F : 0.0001F);
            }
            PositionSet path = PositionSet.path(pts);
            if (set == null) {
                set = path;
            } else if (r.nextBoolean()) {
                set = set.hull(path);
            } else {
                set.mixInPlace(path, r.nextFloat());
            }
        }
        return set;
    }

    @Test
    void coverHoldsEveryPoint() throws Exception {
        Random r = new Random(38);
        int sets = 0, points = 0, outside = 0, vertexChecks = 0;
        float worst = 0, worstVolumeRatio = 0, sumRatio = 0;
        long coverNs = 0;
        for (int k = 0; k < 4000; k++) {
            PositionSet s = random(r);
            List<float[]> pieces = pieces(s);
            float cx = s.centerX(), cy = s.centerY(), cz = s.centerZ();
            long t0 = System.nanoTime();
            List<float[]> cover = s.cover(0.125F, 16);
            coverNs += System.nanoTime() - t0;
            sets++;
            int n = pieces.size();
            int samples = n <= 12 ? (1 << n) : 4096;
            for (int i = 0; i < samples + 2000; i++) {
                double x = cx, y = cy, z = cz;
                for (int j = 0; j < n; j++) {
                    double t = i < samples ? (((i >> j) & 1) == 0 ? -1 : 1) : (r.nextInt(3) == 0 ? (r.nextBoolean() ? -1 : 1) : r.nextDouble() * 2 - 1);
                    float[] p = pieces.get(j);
                    x += t * p[0];
                    y += t * p[1];
                    z += t * p[2];
                }
                if (i < samples) {
                    vertexChecks++;
                }
                points++;
                float best = Float.MAX_VALUE;
                for (float[] b : cover) {
                    float dx = (float) Math.max(0, Math.max(b[0] - x, x - b[3])), dy = (float) Math.max(0, Math.max(b[1] - y, y - b[4])),
                            dz = (float) Math.max(0, Math.max(b[2] - z, z - b[5]));
                    best = Math.min(best, Math.max(dx, Math.max(dy, dz)));
                }
                if (best > 0) {
                    outside++;
                    worst = Math.max(worst, best);
                }
            }
            // volume of the cover against the set's own box
            double vol = 0;
            for (float[] b : cover) {
                vol += Math.max(1e-4, b[3] - b[0]) * Math.max(1e-4, b[4] - b[1]) * Math.max(1e-4, b[5] - b[2]);
            }
            double own = Math.max(1e-4, s.maxX() - s.minX()) * Math.max(1e-4, s.maxY() - s.minY()) * Math.max(1e-4, s.maxZ() - s.minZ());
            float ratio = (float) (vol / own);
            sumRatio += ratio;
            worstVolumeRatio = Math.max(worstVolumeRatio, ratio);
        }
        String line = String.format(Locale.ROOT, "cover sets=%d points=%d vertexChecks=%d outside=%d worstOutside=%.3g coverVolume/ownBox mean=%.3f max=%.3f coverNs=%d%n",
                sets, points, vertexChecks, outside, worst, sumRatio / sets, worstVolumeRatio, coverNs / sets);
        Files.writeString(OUT, line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        assertTrue(outside == 0, line);
    }
}
