# Usage: mutate.py <Boar root> <mutant>: one mutant of seg38 now (d63f8016), after reviewer B's round-3 list.
import sys
root, m = sys.argv[1], sys.argv[2]
J = root + "/common/src/main/java/ac/boar/anticheat/"
def sub(path, old, new, count=1):
    p = J + path
    s = open(p, encoding="utf-8").read()
    assert s.count(old) == count, (path, old, s.count(old))
    open(p, "w", encoding="utf-8").write(s.replace(old, new))
PMC = "entity/component/PredictedMovementComponent.java"
if m == "none":
    pass
elif m == "nocap":
    sub(PMC, "JITTER_CAP_NS = 25_000_000L;", "JITTER_CAP_NS = 500_000_000L;")
elif m == "nohold":
    sub(PMC, "HELD_ANSWER_NS = 1_000_000_000L;", "HELD_ANSWER_NS = Long.MAX_VALUE;")
elif m == "nofallback":
    sub("compensated/cache/entity/EntityCache.java", "final PositionSet trusted = movement.untrustedReason(this.player.tick) == null ? shown : null;", "final PositionSet trusted = shown;")
elif m == "noshown":
    sub("check/impl/reach/Reach.java", "final List<Box> shownBoxes = shown == null || shown.trusted() == null ? null : attack.entity.shownBoxes(shown.trusted());", "final List<Box> shownBoxes = null;")
elif m == "wideband":
    sub(PMC, "(answerTick + 1) * TICK_NS + JITTER_CAP_NS", "(answerTick + 2) * TICK_NS + JITTER_CAP_NS", 2)
elif m == "nobatch":
    sub(PMC, "} else if (sentNs - this.batchFirstSentNs > BATCH_SPAN_NS) {", "} else if (false) {")
elif m == "noslip":
    sub("player/BoarPlayer.java", "final boolean clockSlipped = this.inputClock.slipped(this.inputArrivalNs, this.tick);", "final boolean clockSlipped = false;")
elif m == "nocaughtup":
    sub(PMC, "if (this.late.released(this.envelope.shownSet())) {", "if (this.late.released(this.envelope.shownSet()) && false) {")
elif m == "norecent":
    sub(PMC, "        for (final Recent move : this.recent) {\n            if (!move.onGround()) {", "        for (final Recent move : java.util.List.<Recent>of()) {\n            if (!move.onGround()) {")
elif m == "nomiss":
    sub("check/impl/reach/Reach.java", "if (result == ReachUtil.Result.MISS && shown != null && shown.moves() != null) {", "if (false) {")
elif m == "widemiss":
    sub("util/math/ReachUtil.java", "closestSquared(box, eye)", "closestSquared(box.expand(1.4F), eye)")
    sub("util/math/ReachUtil.java", "moves.distanceAtLeast(eye, tolerance, BOX_EXPANSION)", "moves.distanceAtLeast(eye, tolerance, 1.5F)")
elif m == "nodistrust":
    sub(PMC, "public void distrust() {\n        this.untrustedTicks = Math.max(this.untrustedTicks, HISTORY_TICKS);\n    }", "public void distrust() {\n    }")
elif m == "noguardtrust":
    sub(PMC, "if (this.untrustedTicks > 0 || this.holding || this.late.reachedBehind(this.envelope.shownSet())) {", "if (this.untrustedTicks > 0 || this.holding) {")
elif m == "nojump":
    sub(PMC, "if (teleport || dx * dx + dy * dy + dz * dz > jump * jump) {", "if (teleport) {")
elif m == "nogate":
    sub("prediction/vehicle/FollowerEnvelope.java", "if (entry.move && !entry.onGround && !entry.first) {", "if (false) {")
    sub(PMC, "            if (!move.onGround()) {\n                return null;", "            if (false) {\n                return null;")
elif m == "nolateagain":
    sub(PMC, "if (this.late.ticks > 0 && answerWaitNs > this.leastAnswerWaitNs + BATCH_SPAN_NS) {", "if (false) {")
elif m == "oldcut":
    sub(PMC, "tick - this.recentCutTick <= RECENT_TICKS", "this.recent.peekLast().tick() - this.recentCutTick <= RECENT_TICKS")
elif m == "nokeep":
    sub("prediction/vehicle/FollowerEnvelope.java", "if (keeps(prevIndex, upperIndex, early, late, lookups)) {", "if (true) {")
elif m == "noguard":
    import shutil
    shutil.copy(r"C:/Users/benji/AppData/Local/Temp/claude/s/812808699971/scratchpad/seg38/r5/PMC.noguard.java", J + PMC)
else:
    sys.exit("unknown mutant " + m)
print("mutant", m, "applied")
