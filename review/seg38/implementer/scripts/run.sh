# Usage: run.sh <copy: old|tip> <out name> [test filters...]: copies the harness into $S/<copy>/boarium, runs it, writes out/<out name>.
. /c/Users/benji/AppData/Local/Temp/claude/s/812808699971/scratchpad/seg38/env.sh
C=$1; O=$2; shift 2; [ $# -eq 0 ] && set -- "${F[@]}"
TESTS=""; for f in "$@"; do TESTS="$TESTS --tests $f"; done
T=$S/$C/boarium/boar/src/test/java/ac/oomph/boarium/session
cp $S/harness/Seg3*Test.java $S/harness/rev/Seg34Rev*Test.java $T/
[ -f $S/harness/s35/Seg35ContentTest.java ] && cp $S/harness/s35/Seg35*.java $T/
cp $S/harness/s36/Seg36*.java $T/
sed "s/VERSION = \"new\"/VERSION = \"$O\"/" $S/harness/tip/Seg30Probe.java > $T/Seg30Probe.java
cp $S/harness/new/Seg33Probe.java $T/Seg33Probe.java
cp $S/harness/new34/Seg34Probe.java $T/Seg34Probe.java
cp $S/harness/rev/new/RevProbe.java $T/RevProbe.java
[ -d $S/harness/s35/$C ] && cp $S/harness/s35/$C/*.java $T/
python $S/harness/rev/patch_fake.py $S/$C/boarium/proxy/src/test/java/ac/oomph/boarium/session/FakeSpectrumServer.java
rm -rf $S/out/$O
cd $S/$C/boarium; rm -rf boar/build/test-results/test
start=$(date +%s)
timeout 3000 ./gradlew :boar:test $TESTS --continue $G > $S/logs/run-$O.log 2>&1
echo "$O exit=$? secs=$(( $(date +%s) - start ))"
python $S/harness/failures.py boar/build/test-results/test
grep -m8 "error:" $S/logs/run-$O.log
ls $S/out/$O 2>/dev/null | wc -l
