# Numbers for the miss report's ground gate, the 160 cap and the jump rule, from PredictedMovementComponent at a47c68f4.
import math
RECENT, CAP = 40, 160
# 1) Knockback: a mob hit on the ground leaves it with vy 0.4 (Bedrock Mob::knockback, as Java); air: vy = (vy - 0.08) * 0.98. Ticks in the air:
vy, y, n = 0.4, 0.0, 0
while True:
    y += vy; vy = (vy - 0.08) * 0.98; n += 1
    if y <= 0: break
print(f"knockback: {n} ticks off the ground; the gate opens {n + RECENT + 1} ticks ({(n + RECENT + 1) / 20:.2f} s) after the hit")
print("  a mob hit again within that time (hurt cooldown 10 ticks) never gives a miss report after the first hit of a fight")
# 2) The cap: the gate stays shut while recent.peekLast().tick - recentCutTick <= 40, so it reopens only with a move answered 41+ inputs after the cut.
print(f"cap: {CAP} moves answered within {RECENT} inputs = {CAP / RECENT:.0f} moves of one actor per input; at one move a tick the server never reaches it")
print("  after a cut, an actor that stops moving keeps the gate shut until its next move, not for 40 inputs")
# 3) Jump rule: jump if d > max(2.0, 0.6 * floor(gap_ms / 50)). Moves every g ticks at a steady speed v b/tick trip when v*g > max(2, 0.6*g).
print("speed (b/tick) x server move gap (ticks): T = every move trips the rule")
speeds = [("walk 0.1", 0.1), ("sprint mob 0.3", 0.3), ("knockback 0.5", 0.5), ("horse 0.7", 0.7), ("KB II hit ~1.0", 1.0), ("boat ice 2.0", 2.0),
          ("ice boat/blue 3.0", 3.0), ("fall 3.9", 3.9)]
print("                    " + " ".join(f"g={g:<2}" for g in (1, 2, 3, 4, 6, 10)))
for lab, v in speeds:
    print(f"{lab:<20}" + " ".join(f"{'T' if v * g > max(2.0, 0.6 * g) else '.':<4}" for g in (1, 2, 3, 4, 6, 10)))
# 4) Unflagged jump after a pause: the client's target is the on-ground entry itself, so it glides the whole jump with its 3-step lerp, whatever the gap.
for d in (6, 10, 14, 30):
    print(f"jump of {d} blocks: missed by the rule after a pause of {math.floor(d / 0.6) * 50 + 50} ms or more; the client's first lerp step alone is {d / 3:.1f} blocks")
# 5) Memory per actor at the caps: entries 64 (FollowerHistory.MAX_ENTRIES; ~64 B each with header), recent 160 (~32 B records + 16 B deque slot),
#    periods 8 (~40 B), position sets (12 pieces x float[3] ~ 32 B, 3 sets + copies).
entry, rec, per = 64 + 8, 32 + 8, 40
far = 64 * entry + 41 * rec + 8 * per + 3 * 12 * 32
cap = 64 * entry + CAP * rec + 8 * per + 3 * 12 * 32
print(f"memory: about {far / 1024:.1f} KB for a far actor moving every tick, {cap / 1024:.1f} KB at every cap; 200 actors: {200 * far / 1e6:.1f} MB / {200 * cap / 1e6:.1f} MB per player")
