# Usage: PREP=... pair3.sh <Boar commit> <boarium commit> <name> <test filters...>: runs the tests of the boarium commit against the Boar commit in the scratch copy "old".
S=/c/Users/benji/AppData/Local/Temp/claude/s/812808699971/scratchpad/seg38
B=$1; T=$2; N=$3; shift 3
TESTS=""; for f in "$@"; do TESTS="$TESTS --tests $f"; done
cd $S/old/Boar && git fetch -q /c/Users/benji/Desktop/work/boarium-work/seg28/Boar seg38 && git checkout -q -f --detach $B && git clean -q -fd -e build -e .gradle
cd $S/old/boarium && git fetch -q /c/Users/benji/Desktop/work/boarium-work/seg28/boarium seg38 && git checkout -q -f --detach $T && git clean -q -fd -e build -e .gradle
[ -n "$PREP" ] && eval "$PREP"
export JAVA_HOME="C:/Users/benji/.jdks/temurin-21.0.10"
rm -rf boar/build/test-results/test
timeout 1500 ./gradlew :boar:test $TESTS --continue -Porg.gradle.java.installations.paths=C:/Users/benji/.jdks/temurin-21.0.10 --console=plain > $S/logs/pair3-$N.log 2>&1
echo "== $N: Boar $B + boarium $T exit=$?"; grep -m3 "error:" $S/logs/pair3-$N.log
python $S/harness/failures.py boar/build/test-results/test
