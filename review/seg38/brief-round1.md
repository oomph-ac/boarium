# Segment 38 review, round 1: remote actors (plan row 4.11)

Boar is a Minecraft: Bedrock movement and inventory anti-cheat (Java 21) that runs inside the proxy boarium. The refactor mirrors the client's names and systems.

## The user's rules (judge against these)
- Match vanilla, but never where it compromises security. Never copy a vanilla trust in a client claim: compute or bound it. Never loosen a check on a claim.
- Never flag an honest client. Where Boar can't know, take the side that never flags honest players, and keep it bounded.
- Mitigations-off mode (CubeCraft's Sentinel uses it) reports and does not correct. A cheat that passes unreported in off mode is a hole.

## The spec (plan doc, local copy `C:\Users\benji\Desktop\work\boarium-work\docs\boar-refactor-proposal.md`)
- The remote-actor section, about lines 880-916, and row 4.11 (about line 940).
- The High security rule for 4.11 (about line 217): "The client's history of other entities, 100 to 800 ms in the past. The envelope of FollowerEnvelope gets wider when the client answers latency packets late or sends its inputs unevenly, so Reach accepts hits on old positions (backtrack). Rule: Compute the delay from the server's own send times for the actor, and accept one band around it with a fixed jitter cap of 1 to 2 ticks. When the history is not trusted, use today's check with the previous and current boxes; never skip the check. Read the default of EnablePredictedMovementComponent before 4.11." A broken sentence of this rule is BLOCKING.
- Row 28 (search "Open: the latency wait"): the latency-wait hole (a client that holds its latency answers keeps a lenient state up to 15 s) is recorded and out of scope here, but judge whether this change makes backtrack through held answers worse.

## The change
- Boar worktree `C:\Users\benji\Desktop\work\boarium-work\seg28\Boar`, branch `seg38`, commits on `a56c3fb4`:
  - d357ab3f Cap FollowerEnvelope's time windows at 100 ms after Boar's sends
  - a6d1c578 Model every remote actor as the client does, and let Reach use it
- boarium worktree `...\seg28\boarium`, branch `seg38`, on `16b18be`:
  - 3d0b0f2 Test that late answers and held inputs cannot widen FollowerEnvelope
  - 8e2d195 Test the remote actor model against the client, and Reach on a walking mob
- Main files: `entity/component/PredictedMovementComponent.java`, `prediction/vehicle/FollowerEnvelope.java`, `FollowerHistory.java`, `PositionSet.java`, `check/impl/reach/Reach.java`, `compensated/cache/entity/EntityCache.java`, `packets/server/ServerEntityPackets.java`, `ack/types/FollowerMoveAck.java`, `FollowerMotionAck.java`, `util/LatencyUtil.java`, `player/BoarPlayer.java`; tests `BoarRemoteActorReachTest.java`, `FollowerEnvelopeTest`, `LatencyUtilTest`, `PredictedMovementTest`.

## The implementer's client facts (arm64, /minecraft-edu-arm64) - verify, don't trust
- Every non-player actor gets PredictedMovementComponent (VanillaEntityInitializerClient::initDefault 100944154); players keep the 3-step lerp.
- The feature is on by default: toggle 0x7a registered true (flighting::ConfigurationToggles::_registerToggles 104052f48), read by FlightReader::getEnablePredictedMovementComponent 10407afa0 / isPredictedMovementComponentEnabled 1052a3438.
- SpatialActorNetworkData::handleServerData 1052a27d8: nothing for an actor the local player controls; a history entry for an actor with the component; else teleport when the flag is set and the move >= 0.5 blocks or the chunk is unloaded, else a 3-step lerp.
- Entries stamped with the packet's receive time (LegacyClientNetworkHandler::handle 1030d5cc0, HistoryCache::addHistory 1047fef70).
- tickNextPosition 1047ff9f0: delay = 100 ms x clamp(smoothed move period / 50 ms, 1, 8). If byte +0x334 is set, a 50 ms base and the raw gap between the last two entries (which actors set it is unknown). The target is the newer entry itself when it is on the ground. The shown position moves 1/3 a tick (Actor::lerpTo). The constructor (1047ff6ac) sets the base to 2 ticks.
- The hit test uses the target's shown box after the tick grown by the pick radius (HitDetectSystem::evaluate 10301acd4, HitDetectionAnon::getHitResults 10a7c4fc8).

## The implementer's claims - judge them
- Both FollowerEnvelope windows now end at most 100 ms after Boar's own send time (of the move, or of the oldest latency packet unanswered at that input). With answers 500 ms late the old set grew 0.70 -> 2.51 blocks; now it does not grow.
- Every actor that is not a player or a vehicle keeps a history and is ticked within 16 blocks.
- Reach ALSO accepts boxes along the shown set (small boxes laid along it), keeping today's two boxes, "so never stricter than before". The implementer says this loosens Reach: it accepts every hit inside the set the client can show, computed by Boar (about 2 blocks long at 200 ms moves, 5 blocks a second). Judge whether that is the spec's "one band around the delay with a fixed jitter cap of 1 to 2 ticks", or wider.
- Untrusted history (no latency reply yet; < 2 moves since spawn or teleport; within 21 ticks of a teleport; within 10 ticks after skipped ticks; actor not ticked): the shown boxes are left out.
- Honest: edge-of-reach hits on a walking cow/pig now reach the server (before: 5 of 5 dropped). Cheats: far hits flagged both modes; a backtrack to 1.5 s ago held back.
- Not fixed, flagged as a possible old bug: when a hit's look misses every accepted box, Reach cancels it (mitigations on) but never reports it; with mitigations off such a hit, a backtrack included, passes unreported.
- Known gaps: network jitter above 100 ms toward the client is outside the band; late answers still move the band back in time (not wider); the attack is checked against the previous tick's sets; riding targets skipped by Reach; the unloaded-chunk snap is not modelled for actors without the component; +0x334 actors unknown, so the shortest delay is 50 ms for every actor.
- Harness: 541 outputs each; only Seg32RideOffTest.r2 differs (a 1.9e-9 piece now an exact point).

## Rules for every reviewer
- Read only. Never edit repo files, never touch git state in the worktrees or the main checkouts. Copy into your own folder under `C:\Users\benji\AppData\Local\Temp\claude\s\812808699971\scratchpad\seg38r1\<your name>\` (`git -C <tree> archive seg38 | tar -x -C <dir>`), with your own Gradle cache.
- MEMORY: the machine has run low on memory. Only Tester B runs Gradle this round. Readers: no builds. B: one Gradle job at a time, `./gradlew --stop` at the end.
- Never touch the QA network, game clients, Sentinel/CubeCraft (read-only), outside services, or processes you didn't start.
- Ghidra is shared: READ tools only. Try `mcp__ghidra__*` (load with ToolSearch) or `mcp__claude_ai_Oomph_Ghidra__*`. Binary `/minecraft-edu-arm64`. Cite arm64 addresses.
- Builds (B only, Git Bash): `export JAVA_HOME="C:/Users/benji/.jdks/temurin-21.0.10"`, pass `-Porg.gradle.java.installations.paths=C:/Users/benji/.jdks/temurin-21.0.10 --console=plain`. boarium builds against `../Boar`. Known failure: `BoariumConfigTest.readsTheNetherNetHttpsFilesRelativeToTheConfigFolder`. No CPU-load runs.
- Load the skill `anthropic-skills:human-code-taste` and check every comment the change writes or touches. A comment that breaks it is BLOCKING, with the fix.
- Back every claim with code read this run and a reproduction where practical. Prove each fix you suggest in both mitigation modes, or mark it untested. The brief is not a verdict.
- Report: a ranked list (BLOCKING, MINOR, NIT) with file:line, a concrete failure scenario, a reproduction or the code, and a fix. Say plainly whether any BLOCKING remains. Short, small words.
