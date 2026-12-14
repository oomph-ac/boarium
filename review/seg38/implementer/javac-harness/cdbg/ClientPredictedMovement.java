package ac.oomph.boarium.boar;

import java.util.ArrayList;
import java.util.List;

// The honest client: PredictedMovementComponent::tickNextPosition (1047ff9f0) with its defaults from the constructor (1047ff6ac): a base delay of 2 ticks and the
// smoothed time between moves (PredictedMovementSystem::_updateRuntimeData 104bad5bc), then Actor::lerpTo with 3 steps. Each entry is stamped with the time its packet arrived,
// and the target is the upper entry itself when that is on the ground. Left out: the motion entry the client adds with AddActor, and the flag that keeps a
// motion entry before any move from being a lower entry.
public final class ClientPredictedMovement {
    public static int DEBUG_ID = -1, created;
    private final int id = created++;

    private static final long MS = 1_000_000L;

    private record Entry(long sequence, long stamp, float x, float y, float z, boolean onGround) {}

    private final List<Entry> entries = new ArrayList<>();
    // A delay this much longer than the client's, for a client that shows the actor further in the past than it may.
    private final long extraDelayMs;
    private long sequence;
    private Entry cachedLower;
    private long lastMoveTime = Long.MIN_VALUE;
    private long periodOld, periodTarget;
    private int counter = 3;
    private float x, y, z, targetX, targetY, targetZ;
    private int steps;

    public ClientPredictedMovement(final float[] spawn) {
        this(spawn, 0);
    }

    public ClientPredictedMovement(final float[] spawn, final long extraDelayMs) {
        this.extraDelayMs = extraDelayMs;
        this.x = spawn[0];
        this.y = spawn[1];
        this.z = spawn[2];
    }

    // The first entry has no time before it. After that, a new time between entries restarts the 3-step blend from the value it was blending to.
    public void add(final long arrivedNs, final float[] position, final boolean onGround) {
        this.add(arrivedNs, Long.MIN_VALUE, position, onGround);
    }

    // The same, with the time between moves taken from when the server sent them (sentNs), as Boar takes it, and not from the stamps.
    public void add(final long arrivedNs, final long sentNs, final float[] position, final boolean onGround) {
        final long stamp = this.entries.isEmpty() ? arrivedNs : Math.max(arrivedNs, this.entries.getLast().stamp);
        this.entries.add(new Entry(this.sequence++, stamp, position[0], position[1], position[2], onGround));
        final long time = sentNs == Long.MIN_VALUE ? stamp : sentNs;
        if (this.lastMoveTime != Long.MIN_VALUE) {
            final long period = (time - this.lastMoveTime) / MS;
            if (period != this.periodTarget) {
                this.periodOld = this.periodTarget;
                this.periodTarget = period;
                this.counter = 0;
            }
        }
        this.lastMoveTime = time;
    }

    public void tick(final long nowNs) {
        this.tick0(nowNs);
        if (this.id == DEBUG_ID) { StringBuilder b = new StringBuilder(); for (Entry e : this.entries) b.append(" (").append(e.sequence).append(",").append(e.stamp/MS).append(",").append(e.x).append(")"); System.out.println("  CL now=" + nowNs/MS + " x=" + this.x + " t=" + this.targetX + " st=" + this.steps + " cl=" + (this.cachedLower == null ? null : this.cachedLower.sequence) + " per=" + this.periodOld + "->" + this.periodTarget + "/" + this.counter + " held=" + b); }
    }

    private void tick0(final long nowNs) {
        if (this.steps > 0) {
            final float w = 1.0F / this.steps;
            this.x = this.steps == 1 ? this.targetX : this.x + (this.targetX - this.x) * w;
            this.y = this.steps == 1 ? this.targetY : this.y + (this.targetY - this.y) * w;
            this.z = this.steps == 1 ? this.targetZ : this.z + (this.targetZ - this.z) * w;
            this.steps--;
        }
        this.counter = Math.min(this.counter + 1, 3);
        final long period = this.counter < 3 ? this.periodOld + (long) ((this.counter / 3.0F) * (float) (this.periodTarget - this.periodOld)) : this.periodTarget;
        final float factor = period == 0 ? 0 : Math.min(8.0F, period / 50.0F);
        final long delay = Math.max(100, (long) (factor * 100)) + this.extraDelayMs;
        long lookup = nowNs - delay * MS;
        if (this.cachedLower != null) {
            lookup = Math.max(lookup, this.cachedLower.stamp);
        }
        Entry lower = null;
        for (final Entry entry : this.entries) {
            if (entry.stamp <= lookup) {
                lower = entry;
            }
        }
        // The last lower entry can have been dropped. The client still holds it and picks it while its stamp is before the lookup.
        if (lower == null && this.cachedLower != null && this.cachedLower.stamp < lookup) {
            lower = this.cachedLower;
        }
        // With no lower entry, and the last one not before the lookup, the two entries it holds are picked as a pair even when both are after the lookup.
        if (lower == null && (this.cachedLower == null || this.cachedLower.stamp >= lookup) && this.entries.size() == 2) {
            lower = this.entries.getFirst();
        }
        if (lower == null) {
            return;
        }
        Entry upper = null;
        for (final Entry entry : this.entries) {
            if (entry.sequence <= lower.sequence) {
                continue;
            }
            upper = entry;
            if (entry.stamp >= lookup) {
                break;
            }
        }
        // No entry after the lower one: the client picks the first two entries it holds, or nothing (tickNextPosition 1048000c8, 1048007a8).
        if (upper == null) {
            if (this.entries.size() < 2) {
                return;
            }
            lower = this.entries.getFirst();
            upper = this.entries.get(1);
        }
        final long d = (upper.stamp - lower.stamp) / MS, n = (lookup - lower.stamp) / MS;
        final float alpha = !upper.onGround && d >= 1 && n <= d ? (float) n / d : 1.0F;
        this.targetX = lower.x + (upper.x - lower.x) * alpha;
        this.targetY = lower.y + (upper.y - lower.y) * alpha;
        this.targetZ = lower.z + (upper.z - lower.z) * alpha;
        this.steps = 3;
        this.cachedLower = lower;
        // A pick that reaches its upper entry drops the lower entry too.
        final long cutoff = lower.sequence + (alpha + 1.1920929E-7F >= 1.0F ? 1 : 0);
        this.entries.removeIf(entry -> entry.sequence < cutoff);
    }

    public float[] position() {
        return new float[]{this.x, this.y, this.z};
    }
}
