# Segment 38 review, round 4: remote actors (plan row 4.11)

Rules, spec and client facts: read `C:\Users\benji\AppData\Local\Temp\claude\s\812808699971\scratchpad\seg38r1\brief.md`, then `...\seg38r2\brief.md` and `...\seg38r3\brief.md`. Every rule holds. Work in `...\seg38r4\<your name>\`. Only Tester B runs Gradle this round (one job at a time, `--stop` at the end). Readers: no builds. Code taste: read `C:\Users\benji\.claude\skills\synced\34988000-1365-4445-aec2-b99f3b60d0ce_0459ed84-7206-4a2c-869f-f653b56be334\human-code-taste\SKILL.md` and apply it.

## The change now (history rewritten again)
- Boar `...\seg28\Boar` branch `seg38` on a56c3fb4 (13 files, +913/-151):
  - 05dc8cd7 FollowerEnvelope: restart the period blend only where the client can (old bug)
  - 2cb8075f FollowerEnvelope: pick as the client does when the lookup finds no pair (old bug: on-ground stop, two-entry fallback, no entry after the lower one)
  - 24d5e270 Reach: check an attack that a third one in the same tick pushes out (old bug)
  - a47c68f4 Model every remote actor as the client does, and let Reach use it
  - 3e18f3ec Reach: report a hit whose look misses every place the client can show (old bug)
- boarium `...\seg28\boarium` branch `seg38` on 16b18be: 2bd1735, 0e12156, 7d0f929, 900a17b, a9ad3ed (5 files, +2013).
- Ignore the untracked file `Seg30OnTest` with odd characters in the boarium worktree.

## Fixed since round 3 (verify; don't re-report unless wrong)
- **Memory without limit (B B1).** `recent` pruned in `addMove` by answer tick, hard cap 160 (past it the miss report goes quiet for 40 inputs); `periods` capped at 8, the oldest two merged into one covering range (also vehicles). Test `keepsABoundedHistoryForCowsFarAway`.
- **Miss report on an off-ground mob (R2 B1).** The backward pick of the two-entry fallback and the past-last pair are modelled as extra target points, added only when a lookup this tick can really be before that entry's stamp. The miss report fires only while every held move and every move of the last 40 inputs is on the ground (the actor's first move, always off the ground in AddActor, does not count); otherwise base behaviour (cancel, no report). Ghost test: a hovering cow, moves 200 ms apart, 450 ms pause, a 14-block teleport (at 10 blocks the shown set already covers the ghost); flags under a mutant without the gate, passes at the tip.
- **The pick rework.** After compiling round 3, each timing jumped to the held pair even when its lookup was only "before" because of Boar's extreme stamps, so the set ran a move ahead. Now each timing follows its last lower entry as in round 2, plus the extra points above. Widest backtrack back to 0.215 / 0.357 blocks.
- **Miss bound (R1 M1).** `MoveHull`: the actor's box anywhere in the convex hull of the recent moves; distance by Frank-Wolfe steps where only a separating plane counts (never over the true distance). Test `reportsHitsWithNoLookOnACowPassing6BlocksAway`, and `…HalfABlockPastReach` in both modes (catches widemiss).
- **Unticked targets (R1 M2).** `Shown(null, null, moves)`. Test `reportsHitsWithNoLookOnACow20BlocksAway`.
- **Clock slip on rarely moving mobs (R1 M3).** Distrust `max(SETTLE_TICKS, ceil(delayHi/50) + 1 + LERP_STEPS)`. The slip rule lives in `PredictedMovementComponent.InputClock`, used by BoarPlayer and the test (R2 M2). Tests `keepsNoShownSetWhileTheClientSendsEvery2ndInput` (catches noslip), `heldInputsAndAnswersDoNotLetATrustedSetReachBack` (catches noguard).
- **Unflagged teleports (B M1).** Any move over 2 blocks and faster than 0.6 block a tick since the move before is a teleport. Test `keepsNoShownSetOfACowForAWhileAfterAJumpWithoutTheTeleportFlag`.
- **Comments** (R1 B1-B3, R2 NITs, B NITs), `caughtUp` renamed `released`.

## Numbers (implementer; verify)
- Full `:boar:test` 2854, 0 failed. `:proxy:test` only the known failure. Corpus: only the boat float-noise line in Seg32RideOff r2.
- Mutants caught by unit/session tests: noshown, nofallback, nocap, wideband, nohold, nobatch, nocaughtup, nodistrust, norecent, nomiss, nojump, widemiss, noslip, noguard, no-off-ground-gate.
- Honest: every off-mode flag tagged BASE (0-6 a case against base 8-25); on mode never holds more than base. Cheats near round 3; far8 MISSBOUND 28/29.
- Cost (now / base): 100 mobs `tickFollowerHistories` 20.3 µs / 1.05 µs; `calculateReach` hit 7.8 µs / 0.65, miss 3.0 / 0.97.
- Tables: `C:\Users\benji\AppData\Local\Temp\claude\s\812808699971\scratchpad\seg38\revB3\out\table-honestR3.txt`, `table-cheat.txt`.

## Earlier ratings
- Round 3: R1 BLOCKING 3 comments; MINOR M1 miss box loose, M2 unticked targets, M3 slip on rare movers, M4 trip rates; NITs. R2 BLOCKING B1 off-ground ghost; MINOR M1 on-ground stop, M2 copied slip rule; NITs. B BLOCKING B1 memory; MINOR M1 unflagged teleport, M2 honest base flags, M3 SHOWNBOX; NITs.

## Known gaps (recorded; judge whether they hold up)
- No miss report while the actor has an off-ground move in its recent history (base behaviour there).
- Held answers under 1 s shift the band back (row 28): hold950+back1300 about 119 against base 60.
- Honest clients fall back to base under heavy jitter, stalls and freezes (B's rates); trips of the slip and batch rules under heavy jitter (R1 M4).
- Riders, custom hitboxes, SubBBs, players get no miss report; snap byte 0x38; frames below 20 fps; a backtracked hit whose look misses but is inside reach.

## Check most
1. **The pick rework (2cb8075f and the model commit).** Does the shown set hold every place the decomp client shows (R2's `realclient.py` port), including the two-entry fallback with alpha below 0 and the past-last pair, without growing past the spec's band (one tick + caps)?
2. **The miss report's gates and bound.** Never flags an honest client (on-ground gate, first move, `MoveHull` distance, the 160 cap going quiet); still reports far cheats. Can a cheat make the gate go quiet (a mob that jumps once every 2 s keeps the report off)? Say what that costs against base.
3. **The memory caps.** Bounded in every path (far, unticked, vehicles, ridden, removed and re-added actors); does merging `periods` ever make the set smaller than the client's?
4. **The jump guard.** Honest mobs that move over 2 blocks fast (knockback, riptide, a pushed minecart, ender pearl): how often does it trip? Only drops to base, but say how often.
5. Every comment the change writes or touches.
