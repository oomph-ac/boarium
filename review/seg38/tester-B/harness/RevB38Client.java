package ac.oomph.boarium.session;

import java.util.ArrayList;
import java.util.List;

// Reviewer B, segment 38: the honest client's view of a remote mob, written from the decompiled Education arm64 client (not from Boar).
// - HistoryCache::addHistory 1047fef70 (move), 1047fe1b8 (AddActor: a move and a motion item), 1047ff1cc (SetActorMotion: a motion item).
//   Stamp = the packet's receive time, or the newest stamp when that is not later. Each item takes the next global sequence number.
// - MotionHistoryItem::MotionHistoryItem 1047fdd5c: a motion item sits at the newest move's position and is a valid start only after a move.
// - PredictedMovementSystem::_updateRuntimeData 104bad5bc: the move period (series 2), the motion period (series 3), the raw gap (series 1).
// - PredictedMovementComponent::tickNextPosition 1047ff9f0: the three smoothers, delay = max(base, min(8, period/50) * base), base = 2 ticks
//   (constructor 1047ff6ac), lookup = max(now - delay, last lower's stamp), lower/upper pick with the fallbacks, alpha, Actor::lerpTo(target, 3),
//   then the purge of every item before the lower one (and the lower one too when alpha reached 1).
// - The movement interpolator (104b6ae00): pos += (target - pos) * (1 / steps), the last step lands on the target.
final class RevB38Client {
    static final long MS = 1_000_000L;
    private static int sequenceGenerator;

    static final class Item {
        long stamp;
        int seq;
        boolean backward, move, validStart, onGround;
        float x, y, z;
    }

    // One of the three smoothers in the runtime data: value = old + trunc(count/3 * (target - old)), restarted when the target changes.
    static final class Smooth {
        long old, target, value, raw;
        int counter;

        void set(long v) {
            this.raw = v;
            if (v != this.target) {
                this.old = this.target;
                this.target = v;
                this.counter = 0;
            }
        }

        void tick() {
            this.counter++;
            if (this.counter < 3) {
                this.value = this.old + (long) (((float) this.counter / 3.0) * (float) (this.target - this.old));
            } else {
                this.counter = 3;
                this.value = this.target;
            }
        }
    }

    final List<Item> items = new ArrayList<>();
    final Smooth gap = new Smooth(), movePeriod = new Smooth(), motionPeriod = new Smooth();
    long lastMoveStamp, lastMotionStamp;
    Item latestMove, cachedLower, cachedUpper;
    int purgeSeq;
    long baseTicks = 2;
    boolean rawGap;
    // The actor: position, render position (before this tick), lerp target and steps
    float x, y, z, rx, ry, rz, tx, ty, tz;
    int steps;
    // The last lookup and delay, for the report
    long lastLookup, lastDelayMs;
    final boolean stepFirst;

    RevB38Client(long createdNs, float x, float y, float z, boolean stepFirst) {
        this.lastMoveStamp = createdNs;
        this.lastMotionStamp = createdNs;
        this.x = this.rx = x;
        this.y = this.ry = y;
        this.z = this.rz = z;
        this.stepFirst = stepFirst;
    }

    private Item newItem(long arrival) {
        Item item = new Item();
        long stamp = arrival;
        if (!this.items.isEmpty()) {
            long last = this.items.getLast().stamp;
            item.backward = arrival < last;
            if (arrival - last == 0 || arrival < last) {
                stamp = last;
            }
        }
        item.stamp = stamp;
        item.seq = ++sequenceGenerator;
        return item;
    }

    void addMove(long arrival, float x, float y, float z, boolean onGround) {
        Item item = this.newItem(arrival);
        item.move = true;
        item.validStart = true;
        item.onGround = onGround;
        item.x = x;
        item.y = y;
        item.z = z;
        this.items.add(item);
        this.latestMove = item;
        this.updateRuntimeData();
    }

    // AddActor: a move item and a motion item, then one runtime update (PredictedMovementSystem::tryAddPredictionMoveData 104bad86c).
    void addActor(long arrival, float x, float y, float z) {
        Item move = this.newItem(arrival);
        move.move = true;
        move.validStart = true;
        move.x = x;
        move.y = y;
        move.z = z;
        this.items.add(move);
        this.latestMove = move;
        this.addMotionItem(arrival, false);
        this.updateRuntimeData();
    }

    void addMotion(long arrival) {
        this.addMotionItem(arrival, false);
        this.updateRuntimeData();
    }

    private void addMotionItem(long arrival, boolean onGround) {
        Item item = this.newItem(arrival);
        item.move = false;
        item.onGround = onGround;
        item.validStart = this.latestMove != null;
        if (this.latestMove != null) {
            item.x = this.latestMove.x;
            item.y = this.latestMove.y;
            item.z = this.latestMove.z;
        }
        this.items.add(item);
    }

    private void updateRuntimeData() {
        if (this.items.size() < 2) {
            return;
        }
        Item latest = this.items.getLast(), previous = this.items.get(this.items.size() - 2);
        if (latest.backward || previous.backward) {
            return;
        }
        if (!latest.move) {
            this.motionPeriod.set((latest.stamp - this.lastMotionStamp) / MS);
            this.lastMotionStamp = latest.stamp;
        } else {
            this.movePeriod.set((latest.stamp - this.lastMoveStamp) / MS);
            this.lastMoveStamp = latest.stamp;
        }
        this.gap.set((latest.stamp - previous.stamp) / MS);
    }

    private static boolean before(Item a, Item b) {
        return a.stamp == b.stamp ? a.seq < b.seq : a.stamp < b.stamp;
    }

    // One client tick at the client's time now.
    void tick(long now) {
        this.rx = this.x;
        this.ry = this.y;
        this.rz = this.z;
        if (this.stepFirst) {
            this.interpolate();
            this.tickNextPosition(now);
        } else {
            this.tickNextPosition(now);
            this.interpolate();
        }
    }

    private void interpolate() {
        if (this.steps > 0) {
            if (this.steps == 1) {
                this.x = this.tx;
                this.y = this.ty;
                this.z = this.tz;
            } else {
                float w = 1.0F / this.steps;
                this.x = this.x + (this.tx - this.x) * w;
                this.y = this.y + (this.ty - this.y) * w;
                this.z = this.z + (this.tz - this.z) * w;
            }
            this.steps--;
        }
    }

    private void tickNextPosition(long now) {
        this.gap.tick();
        this.movePeriod.tick();
        this.motionPeriod.tick();
        long base = (long) ((float) this.baseTicks * 50.0F);
        long v = this.rawGap ? this.gap.raw : this.movePeriod.value;
        float factor;
        if (v == 0) {
            factor = 0;
        } else {
            double f = (float) v / 50.0;
            factor = f <= 8.0 ? (float) f : 8.0F;
        }
        long delay = Math.max(base, (long) (factor * (float) base));
        long lookupRaw = now - delay * MS;
        long lookup = lookupRaw;
        if (this.cachedLower != null && this.cachedLower.stamp > lookupRaw) {
            lookup = this.cachedLower.stamp;
        }
        this.lastLookup = lookup;
        this.lastDelayMs = delay;

        Item lower = null;
        for (Item item : this.items) {
            if (!item.validStart) {
                continue;
            }
            if (lookup < item.stamp) {
                break;
            }
            lower = item;
        }
        if (lower == null) {
            if (this.cachedLower != null && this.cachedLower.stamp < lookup) {
                lower = this.cachedLower;
            } else if (this.items.size() == 2 && this.items.getFirst().validStart) {
                lower = this.items.getFirst();
            }
        }
        if (lower == null) {
            this.purge();
            return;
        }
        Item upper = null;
        for (Item item : this.items) {
            if (before(lower, item)) {
                upper = item;
                if (lookup <= item.stamp) {
                    break;
                }
            }
        }
        if (upper == null) {
            if (this.cachedUpper != null && !this.items.isEmpty()) {
                int i = 0;
                while (i < this.items.size() && before(this.items.get(i), this.cachedUpper) && !this.items.get(i).validStart) {
                    i++;
                }
                if (i < this.items.size()) {
                    lower = this.items.get(i);
                    if (i + 1 < this.items.size()) {
                        upper = this.items.get(i + 1);
                    }
                }
            }
            if (upper == null && !this.items.isEmpty()) {
                int i = 0;
                while (i < this.items.size() && before(this.items.get(i), lower)) {
                    i++;
                }
                if (i + 1 < this.items.size()) {
                    upper = this.items.get(i + 1);
                }
            }
            if (upper == null && this.cachedLower == null && this.cachedUpper == null && this.items.size() > 1 && this.items.getFirst().validStart) {
                lower = this.items.get(0);
                upper = this.items.get(1);
            }
        }
        if (upper == null) {
            this.purge();
            return;
        }
        float alpha = 1.0F;
        if (!upper.onGround) {
            long diff = upper.stamp - lower.stamp;
            long d = diff / MS, n = (lookup - lower.stamp) / MS;
            if (Long.compareUnsigned(diff + 999999L, 0x1e847eL) > 0 && n <= d) {
                alpha = (float) n / (float) d;
            }
        }
        if (upper.onGround) {
            this.tx = lower.x + (upper.x - lower.x);
            this.ty = lower.y + (upper.y - lower.y);
            this.tz = lower.z + (upper.z - lower.z);
        } else {
            this.tx = lower.x + (upper.x - lower.x) * alpha;
            this.ty = lower.y + (upper.y - lower.y) * alpha;
            this.tz = lower.z + (upper.z - lower.z) * alpha;
        }
        this.steps = 3;
        this.purgeSeq = lower.seq + (alpha + 1.1920929E-7F >= 1.0F ? 1 : 0);
        this.cachedLower = lower;
        this.cachedUpper = upper;
        this.purge();
    }

    private void purge() {
        if (this.cachedLower == null) {
            return;
        }
        while (!this.items.isEmpty() && this.items.getFirst().seq < this.purgeSeq) {
            this.items.removeFirst();
        }
    }
}
