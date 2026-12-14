# Segment 38 review, round 5: remote actors (plan row 4.11)

Rules, spec and client facts: read the briefs of rounds 1-4 in `C:\Users\benji\AppData\Local\Temp\claude\s\812808699971\scratchpad\seg38r1\brief.md` .. `seg38r4\brief.md`. Every rule holds, plus this design rule from round 4: **the shown set must never be wider than the spec band (one tick plus the caps behind the honest view, never ahead of the newest move). Where the client does something Boar cannot bound tightly, the client may fall outside the set; Reach then falls back to Boar's own boxes (base behaviour, never a new flag).** Work in `...\seg38r5\<your name>\`. Only Tester B runs Gradle (one job at a time, `--stop` at the end). Readers: no builds. Code taste: `C:\Users\benji\.claude\skills\synced\34988000-1365-4445-aec2-b99f3b60d0ce_0459ed84-7206-4a2c-869f-f653b56be334\human-code-taste\SKILL.md`.

## The change now
- Boar `...\seg28\Boar` branch `seg38` on a56c3fb4: 05dc8cd7 (period blend, old bug), 608fb299 (pick as the client does when the lookup finds no pair, old bug), e240cb78 (third attack, old bug), f678e14e (the model), e8089ce2 (miss report, old bug; tip).
- boarium `...\seg28\boarium` branch `seg38` on 16b18be: 2bd1735, c2438cb, 5af8f8c, 2b0b913, 15df2a5 (tip).
- Ignore the untracked `Seg30OnTest` file in the boarium worktree.

## Fixed since round 4 (verify; don't re-report unless wrong)
- **Stopped mob keeps a wide trusted set (R2 B1).** The extra target points (held pair, past-last pair) are out of the shown set; each timing follows its last lower entry. A timing keeps its target only where some client can keep it: its lookup, for each possible delay, falls between the two stamps; or the client holds other than two entries; or it holds two with the second off the ground. Otherwise it picks from the reached entry on. `delayRange` now comes from a list of delay ranges, one per restart and count. Width tests: stop (converges in 6-21 ticks, never ahead), band against 804 sampled clients (half with every tick and stamp at one end of its window), steady 0.168/0.355. They fail at 3e18f3ec; the `nokeep` mutant fails the band test (0.645).
- **False client-fact comments (R2 B2)** and the `fromStamp` code fix `min(lower.hiNs, max(queryHiNs, prevFrom.hiNs))`; address 0x1047fff08.
- **R1 BLOCKING 1-4 comments**; the 160-cap quiet window counts the player's own inputs (test `movesPastTheCapLeaveTheMissReportQuietFor40InputsOnly`, fails on the old rule).
- **Unflagged jumps after a pause (R1 M1).** On the ground, only `JUMP_MIN` (2 blocks); off the ground, the speed rule too.
- **Attack spam (R1 M2).** At most a few evicted attacks per input get a full check; `shown()` only for attacks that will be checked.
- **Late guard.** Test `aTrustedSetAfterHeldAnswersReachesNoFurtherBackThanWithPromptAnswers` (15 s hold, 200 ms moves, 5.6 b/s; and 1.2 s hold, 50 ms moves): once trust returns, the set reaches no further behind Boar's newest move than with prompt answers plus a tick and the caps. Removing the whole guard fails it (3.98 against 2.65). A narrower mutant `noguardtrust` (only the "still reaches back" trust condition) is caught by no test.
- **`heldInputs…` test loosened**: accepts a trusted set reaching no further back than Boar's newest move (Boar's own boxes' exposure), the documented under-1 s gap.
- **Heap growth in the ridden case**: the test harness's stderr capture (12,000 decode stack traces), same on base; Boar's lists flat. Base sends about 200 `UpdateBlockPacket` a second while the player rides (old; to the doc list).
- NITs from all three.

## Numbers (implementer; verify)
- Full `:boar:test` 2862, 0 failed; `:proxy:test` only the known failure; corpus 0 diffs against round 3 (2 boat-noise lines against base).
- B's R4 cases 228/228, MISSBOUND on honest 0; tables 597 ran; gap1000 never trusted (f7 = base 7); j200 cases 0-12 flags from Boar's own boxes (base 25).
- Mutants caught: oldcut, nokeep, widemiss, noslip, nogate, noguard. Not caught: noguardtrust.
- Sim widths: pause/burst ≤ 0.334 (j60 0.723), steady 0.168/0.355, stop converges 6-21 ticks.

## Known gaps (recorded; judge whether they hold up)
- Off-ground gate: a mob that hops every 2 s keeps the miss report off (far8+hop2s f4/57; base 2). A knocked-up mob has no miss report for about 2.6 s.
- Fast movers (over 2 blocks between moves) trip the jump guard every move: never trusted (base behaviour).
- Answers held under 1 s: the set lags like Boar's own boxes.
- Downlink-jitter period gap (up to 1.24 at 30-60 ms jitter for mobs moving every 200-400 ms).
- Restart after a pause: the client can be outside the set (up to 1.07); the uncovered picks (two-entry fallback backward pick, past-last pair): the client falls outside, base behaviour.
- Riders, custom hitboxes, SubBBs, players get no miss report; snap byte 0x38; frames below 20 fps; a backtracked hit whose look misses but is inside reach.

## Check most
1. **The keep rule and `delayRange` list (608fb299)**: against R2's `realclient.py` port, does the set hold every client the design rule says it should (steady, pause, burst, stop, restart), and is it never wider than the band? Does the "some client can keep it" test ever keep a target no client keeps (too wide), or drop one a common client keeps (honest falls to base: how often)?
2. **`noguardtrust`**: is the "still reaches back" trust condition dead code now? If so, it should go (simplicity); if not, give the case that needs it.
3. **The attack-spam cap**: can a cheat hide a far hit among evicted attacks that skip the full check (mitigations off: unreported)? Compare with base.
4. Every comment the change writes or touches.
