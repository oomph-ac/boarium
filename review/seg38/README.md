# Segment 38 review tools (remote actors, plan row 4.11)

This branch holds only the review material for segment 38, so it survives a reset of the work machine. The code is on the branch `seg38` of oomph-ac/Boar and oomph-ac/boarium. The handoff is in the plan doc (the Claude Doc "Boar refactor proposal", section "Progress status").

- `brief-round1.md` to `brief-round5.md`: what each review round was told to check, with the rules and the client facts.
- `reader-R1/`: the security reader's scripts by round.
- `reader-R2/`: the client-model reader's Python port of Boar and of the client's `tickNextPosition`, by round.
- `tester-B/`: the outside tester's harness (copy the `.java` files into `boarium/boar/src/test/java/ac/oomph/boarium/session/`), its tools and its round-5 results.
- `implementer/`: the newest copy of the harness with the flag source tag, the R2 port used to check changes, the javac harness, the chain scripts and the final tables.

The scripts use absolute paths of the old work machine. Change the paths in `implementer/scripts/env.sh` first.
