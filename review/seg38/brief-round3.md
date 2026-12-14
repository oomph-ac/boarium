# Segment 38 review, round 3: remote actors (plan row 4.11)

Rules, spec and client facts: read `C:\Users\benji\AppData\Local\Temp\claude\s\812808699971\scratchpad\seg38r1\brief.md` and `...\seg38r2\brief.md`. Every rule holds. Work in `...\seg38r3\<your name>\`. Only Tester B runs Gradle this round (one job at a time, `--stop` at the end). Readers: no builds. Load `anthropic-skills:human-code-taste` if you can; if it is not installed, read `C:\Users\benji\.claude\skills\synced\34988000-1365-4445-aec2-b99f3b60d0ce_0459ed84-7206-4a2c-869f-f653b56be334\human-code-taste\SKILL.md` and apply it.

## The change now (history rewritten)
- Boar `...\seg28\Boar` branch `seg38`, on a56c3fb4:
  - d187411c FollowerEnvelope: restart the period blend only where the client can (old bug)
  - a8c77f9b FollowerEnvelope: a lookup past the last entry settles once (old bug; now also the on-ground stop)
  - 76beb29c Reach: check an attack that a third one in the same tick pushes out (old bug)
  - 829d46d6 Model every remote actor as the client does, and let Reach use it
  - a1cf033d Reach: report a hit whose look misses every box from out of reach (old bug; moved after the model so it can use the shown set)
- boarium `...\seg28\boarium` branch `seg38`, on 16b18be: 2bd1735, 3e561be, 75e73f4, 2e21c69, 9da335b (one test commit per Boar commit, same order).
- Ignore the untracked file `Seg30OnTest` with odd characters in the boarium worktree.

## Fixed since round 2 (verify each, every caller, both modes; don't re-report unless wrong)
- **Batched answers and held inputs (R1 B1, B BLOCKING).** A move's stamp window is the tick its answer came after; a batch rule (moves released after one input but sent more than 2 ticks + 2 caps apart distrust the set), a clock-slip rule (B's fix-player: an input more than 150 ms later than the earliest arrival for its tick), and `caughtUp` plus 10 ticks of distrust after a long hold. Tests: `answersSentTogether…`, `skippedInputs…`, `aLongHoldOfAnswersLeavesTheSetUntrustedUntilItCatchesUp`.
- **Miss report flags honest hits (R1 B2, R2 B1).** A look that misses every box is measured against Boar's two boxes, every place the set allows (trusted or not), and a box around the moves of the last 40 inputs, widened by 0.1. Implementer: no honest flag in the 200 ms jitter and teleport configs is a miss report.
- **Comments (R2 B2).** `HISTORY_TICKS` rename, the PMC clock comment, the FollowerEnvelope lines, the "never smaller" header.
- **Obstruction (R1 M1).** Every in-reach hit on the mob's own two boxes, then the nearest hit on each shown box; the first unblocked wins. Test `passesAHitOnTheCowsOwnBoxWhileItsShownSetIsBehindAWall`.
- **Distrust ending before the blend decays (R1 M2).** The `caughtUp` rule.
- **On-ground stop (R2 M1).** In a8c77f9b. The implementer tried a "keep the target" handling, found it let `far+0.5` cheats pass 31/100, and removed it. The case it covered (bursts of moves where the client keeps its target) is a recorded gap: the client is outside the set by up to 0.149 blocks.
- **Downlink jitter (R2 M2).** `delayHi` not widened. Recorded in `canLoseTheClientWithDownlinkJitter`: run with 30 ms jitter outside by up to 0.54 blocks; walk with 200 ms jitter by 0.048. The 40-input moves box holds the client for the miss report in every jitter config.
- **25 ms frames (R2 M3).** `holdsTheClientWithFramesOf25Ms`.
- **Horse distrust after control ends (R1).** `keepsNoShownSetOfAHorseForAWhileAfterThePlayerGetsOff`.
- **Cover over-approximation (R1, R2).** An exact box per slice, from the linear program's dual, in `PositionSet` (about 71 lines).
- **NITs** from both readers.

## The implementer's numbers (verify)
- Full `:boar:test` 2838, 0 failed. `:proxy:test` only the known failure.
- Widest backtrack, unchanged: 50 ms moves 0.215 / 0.28 / 0.417 blocks (walk/sprint/knockback); 200 ms moves 0.357 / 0.465 / 0.671.
- Harness (base / round-2 tip / now), table at `C:\Users\benji\AppData\Local\Temp\claude\s\812808699971\scratchpad\seg38\revB2\out\table-r3.txt`:
  - Honest, mitigations on: at or above base everywhere; a few below the round-2 tip (sprintCircle+gap100+lat300+j200: 42 / 100 / 88-92).
  - Honest, mitigations off: flags only with 200 ms jitter, fewer than base (lat0+j200 f25 / f0 / f5; sprintCircle j200 f18 / f0 / f5; j200 sprintRadial f7 / f0 / f1). Said to be looks that run on into Boar's own box past reach (base behaviour).
  - Cheats: far+0.5 0 / 0 / 0; justSpawned+far+0.5 back to 0/39; answerEvery10+sprint 1 / 100 / 1; burst950+hold900 43 / 65 / 50; timerBurst 0 / 8 / 12; inputEvery2 15 / 18 / 14; hold950+back1300 66 / 120 / 118.

## Earlier ratings
- Round 2: R1 BLOCKING B1 held inputs, B2 miss report; MINOR M1 obstruction, M2 distrust end; NITs. R2 BLOCKING B1 miss report, B2 comments; MINOR M1 on-ground, M2 downlink jitter, M3 frames; NITs. B BLOCKING batched answers; MINOR holds under 1 s, inputEvery2, teleport honest flags (old fallback).

## Known gaps (recorded; judge whether they hold up)
- Answers held just under 1 s shift the band back (hold950+back1300 118 against base 66). Boar cannot tell it from an honest 950 ms round trip. Row 28.
- Downlink jitter puts an honest client outside the set (up to 0.54 blocks): those hits fall back to base (held with mitigations on; flagged with them off only where base would).
- Bursts of moves where the client keeps its target: client outside the set by up to 0.149 blocks.
- A client that sends answers ahead of inputs held for 2 s is outside the miss bound by 0.4 blocks (an honest client can't: one ordered channel).
- Snap byte `tickNextPosition` this[0x38]; frames below 20 fps; riders, custom hitboxes, SubBBs (old); a backtracked hit whose look misses but is inside reach.

## Check most
1. **The miss report (a1cf033d) never flags an honest player**, in both modes, in every case of rounds 1-2, with R2's `miss_flag.py` and teleport cases, and with downlink jitter. And it still reports far cheats (8 blocks, back1000/1500 with shownOver3.4).
2. **The new trust rules** (batch, clock slip, `caughtUp`, horse): can a cheat dodge them, or can an honest client trip them (lag spikes, 200 ms jitter, packet bursts after a stall, dimension change, respawn)? Tripping only drops to base, but say how often.
3. **The per-slice cover (PositionSet, LP dual)**: is it correct (never smaller than the true set, so honest hits stay in), and what does it cost per attack?
4. **The 200 ms jitter off-mode flags (f5, f1)**: are they really base behaviour (the look hits Boar's own box past reach), or does the change add any? Trace them.
5. Every comment the change writes or touches.
