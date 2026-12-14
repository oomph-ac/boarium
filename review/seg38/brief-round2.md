# Segment 38 review, round 2: remote actors (plan row 4.11)

Read the round-1 brief first for the rules, the spec and the client facts: `C:\Users\benji\AppData\Local\Temp\claude\s\812808699971\scratchpad\seg38r1\brief.md`. Every rule there holds. Work in `...\scratchpad\seg38r2\<your name>\`.

## The change now
- Boar `...\seg28\Boar` branch `seg38` (a56c3fb4..f7d37474, 12 files +471/-111):
  - d187411c FollowerEnvelope: restart the period blend only where the client can (old bug)
  - 8f43a914 FollowerEnvelope: a lookup past the last entry settles once (old bug)
  - 7a77cb6e Reach: report a hit whose look misses every box from out of reach (old bug)
  - 6b702cb4 Reach: check an attack that a third one in the same tick pushes out (old bug)
  - f7d37474 Model every remote actor as the client does, and let Reach use it
- boarium `...\seg28\boarium` branch `seg38` (16b18be..b72e471): one test commit per Boar commit (2bd1735, 949c8e3, c465a8c, 99c8fdb, b72e471).
- Ignore the untracked file `Seg30OnTest` with odd characters in the boarium worktree (a stray from a shell variable; not part of the change).

## Fixed since round 1 (verify each, for every caller and both modes; don't re-report unless wrong)
- **R1 B1, B B1 (band width).** PredictedMovementComponent now runs on a clock of the player's own inputs, one tick each. A move whose answer came after input j reached the client between tick j and j+1. One cap of 25 ms on each side, for the client's frame. The separate stamp and now-upper caps, `LatencyUtil.nowUpperBoundNs` and the no-reply state are gone. The period comes from send times only, and the 50 ms floor is gone. Reach no longer accepts the render (frame-interpolated) set: the implementer read that the attack pick tests the tick AABB (`HitDetectSystem::_evaluateType` 10301adf8 uses alpha only for the camera; `getHitResults` 10a7c4fc8 reads actor+0x210). The attack is sent before the tick's remote-actor movement (`startFrame` 1021dc2b8 before `_clientUpdate` 1021dc2fc; `onBeforeSimTick` 101f840a4), so Reach uses the snapshot at the attack. `printsTheWidestBacktrack`: 50 ms moves 0.215/0.280/0.417 blocks (walk/sprint/knockback, 50 ms); 200 ms moves 0.357/0.465/0.671 (83 ms).
- **B B2 (held answers widen the band).** If the oldest unanswered latency packet has waited over 1 s at an input, the component distrusts its sets, so Reach uses today's two boxes until 20 ticks after the hold ends. Test `holdsBackHitsOnWhereTheCowIsShownBehindHeldAnswers`. B's base 0/150 for hold15000 was a timeout; base passes 160/160 without it.
- **R1 #2 (old bug, a miss is never reported).** 7a77cb6e: when every box misses and the look-free closest distance is over the tolerance, it reports that distance. Test c465a8c (8 blocks, both modes). The implementer says the miss distance covers the shown boxes: with mitigations off, `back1500+shownOver3.4` flags 45/47.
- **R1 MINOR 3 (attack spam, old bug).** 6b702cb4 checks the evicted attack.
- **R1 MINOR 2 (vehicle teleport distrust).** Vehicles also get a PredictedMovementComponent, and Reach reads only that. Trust comes back once the shown set no longer reaches back along the jump by more than 0.1 blocks, with 20 ticks as the limit. The implementer confirmed B's claim: in `handleServerData` 1052a27d8 an actor with the component goes to `addHistory` whatever the teleport bit, so the client glides across a teleport.
- **R1 MINOR 6 (the cap narrowed vehicle checks).** FollowerHistory (boat takeover, BoatTopRetry, horse mount) keeps its old windows unchanged.
- **R2 MINOR 1 and 2 (old bugs: the period smoother, and the lookup past the last entry).** d187411c and 8f43a914, each with a test that fails before it.
- **R2 MINOR 5 (the second client gate).** Both client switches are named where Boar assumes them on.
- **Cost (R1, R2).** Entries no lookup can pick are dropped. The tick is skipped when nothing can move. Reach snapshots at the attack and builds boxes only at the check. B's cost test: 75 µs per tick for 100 mobs (was 139).
- **The fallback mutant.** New test `takesOnlyTheMobsOwnBoxesRightAfterATeleport`; the implementer says it fails with the fallback removed (7 of 10 forwarded).
- **Comments.** All round-1 comment items were said to be applied: the +0x334 text, the ServerEntityPackets vehicle/non-vehicle comment, the stale lines, and the NITs.

## Earlier ratings
- R1: BLOCKING #1 band, BLOCKING #2 miss not reported; MINOR 1-7; NITs.
- R2: BLOCKING 2 comments; MINOR 1-7; NITs.
- B: BLOCKING B1 band, B2 held answers; MINOR M1-M3; NIT N1.

## Check most
1. **Hits that are still too old.** B's harness (v2225, mitigations on; base / round-1 tip / now): sprint+back400 1/100/62; back500 9/35/25; gap200+sprint+back700 1/47/15; hold500+back1100 20/-/39; unevenInputs+back500 8/32/19; heldInputs+back500 7/17/24; teleporting+back700 4/16/12. The band is said to be at most 1 tick behind the honest view, yet 62 of 100 hits aimed 400 ms back at a sprinting mob still pass. Find out why. Is it honest (the client really shows the mob there: the 1/3 lerp lag, box width, pick radius), a gap in Boar's model, or a test that is wrong? If it can be fixed without flagging or holding honest players more than base, give the fix and prove it.
2. **The input-tick clock.** Can a cheat move the band with its inputs or answers: answers out of order, a missing answer, many inputs between answers, inputs held then burst, a skipped tick, or a Timer-refused input? Check that the clock cannot be pushed back further than the hold the 1 s fallback allows.
3. **Teleport trust.** Can a cheat use the glide window (trust comes back once the shown set no longer reaches back by more than 0.1 blocks) to hit along the jump?
4. **Honest never worse than base.** No new flag in either mode, and no more holds than base with mitigations on, in every case of round 1, including 60 ms jitter past the cap and 60 fps frames.
5. **Every comment the change writes or touches**, checked against human-code-taste.

## Known gaps (recorded; judge whether they hold up)
- Honest hits held during a teleport glide (104/120 passed with mitigations on, base 82/120); with mitigations off nothing is flagged.
- Held answers under 1 s shift the band back by the hold (lag compensation; row 28): hold500+back1100 39 against base 20.
- Riding targets are skipped by Reach (old). Custom hitboxes and SubBBs are not modelled (old).
- A near backtrack whose look misses every box but is within reach is held with mitigations on, and passes unreported with mitigations off.

## Gradle
Only Tester B runs Gradle this round, one job at a time, `./gradlew --stop` at the end. Readers do no builds. The implementer's copy of B's harness is at `...\scratchpad\seg38\revB\` (tables in `out\table-r4.txt`). B reuses `...\seg38r1\B\` (copy into its seg38r2 folder).
