# Usage: brun6.sh <copy dir holding Boar/ and boarium/> <kind: tip|base> <log name> <test filters...>: reviewer B's round-5 run.sh on my copies, with my
# copy of B's harness (r6/Bh) writing to r6/Bout.
. /c/Users/benji/AppData/Local/Temp/claude/s/812808699971/scratchpad/seg38/env.sh
R=$S/r6; C=$1; K=$2; O=$3; shift 3
TESTS=""; for f in "$@"; do TESTS="$TESTS --tests $f"; done
T=$C/boarium/boar/src/test/java/ac/oomph/boarium/session
rm -f $T/RevB38*.java
cp $R/Bh/RevB38Client.java $R/Bh/RevB38Base.java $R/Bh/RevB38Honest.java $R/Bh/RevB38Cheat.java $R/Bh/RevB38R3.java $R/Bh/RevB38R3b.java $R/Bh/RevB38R4.java $R/Bh/RevB38R5.java $T/
case $K in tip) cp $R/Bh/RevB38R5WidthTest.java $R/Bh/RevB38CoverTest.java $R/Bh/RevB38R6FarDiagTest.java $T/;; tipT) cp $R/Bh/RevB38R5WidthTest.java $R/Bh/RevB38CoverTest.java $T/;; esac
: > $R/Bout/results.txt
cd $C/boarium; rm -rf boar/build/test-results/test
start=$(date +%s)
timeout 10800 ./gradlew :boar:test $TESTS --continue $G > $S/logs/b6-$O.log 2>&1
echo "$O exit=$? secs=$(( $(date +%s) - start ))"
python $S/harness/failures.py boar/build/test-results/test | grep -v "'0', '0')$"
grep -m8 "error:" $S/logs/b6-$O.log
cp $R/Bout/results.txt $R/Bout/$O.txt
./gradlew --stop > /dev/null 2>&1
