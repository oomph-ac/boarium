. /c/Users/benji/AppData/Local/Temp/claude/s/812808699971/scratchpad/seg38/env.sh
R=$S/r6; W=/c/Users/benji/Desktop/work/boarium-work/seg28; O=$R/out; mkdir -p $O
BT=8f279ab0; MT=aea779c
U="--tests ac.oomph.boarium.session.BoarRemoteActorReachTest --tests ac.oomph.boarium.boar.PredictedMovementTest --tests ac.oomph.boarium.boar.FollowerEnvelopeTest --tests ac.oomph.boarium.boar.LatencyUtilTest"
# copies at the new tips
cd $S/mutsrc && git fetch -q $W/Boar seg38 && git checkout -q -f --detach $BT
cd $S/after/Boar && git fetch -q $W/Boar seg38 && git checkout -q -f --detach $BT && git clean -q -fd -e build -e .gradle
cd $S/after/boarium && git fetch -q $W/boarium seg38 && git checkout -q -f --detach $MT && git clean -q -fd -e build -e .gradle
mkdir -p $R/tipB; rm -rf $R/tipB/Boar $R/tipB/boarium; cp -r $S/r5/tipB/Boar $S/r5/tipB/boarium $R/tipB/
rm -rf $R/tipB/Boar/common $R/tipB/boarium/boar/src $R/tipB/boarium/proxy/src
git -C $W/Boar archive $BT | tar -x -C $R/tipB/Boar; git -C $W/boarium archive $MT | tar -x -C $R/tipB/boarium
python $R/Btools/patchreach.py $R/tipB/Boar/common/src/main/java/ac/boar/anticheat/check/impl/reach/Reach.java tip > $O/patch.status
# 1. build
cd $W/Boar; start=$(date +%s); timeout 2400 ./gradlew build :geyser:compileJava $G > $S/logs/r15-build.log 2>&1; echo "build exit=$? secs=$(( $(date +%s) - start ))" > $O/build.status
./gradlew --stop > /dev/null 2>&1
# 2. changed classes
cd $W/boarium; rm -rf boar/build/test-results/test
start=$(date +%s); timeout 2400 ./gradlew :boar:test $U --continue $G > $S/logs/r15-classes.log 2>&1; echo "classes exit=$? secs=$(( $(date +%s) - start ))" > $O/classes.status
python $S/harness/failures.py boar/build/test-results/test >> $O/classes.status
./gradlew --stop > /dev/null 2>&1
# 2b. pairings: each test against the Boar it must fail on, and the new test with the model commit
bash $S/pair4.sh e8089ce2 $MT r15-spam "*BoarRemoteActorReachTest.reportsHitsWithNoLookOnACow8BlocksAwayAfter4Attacks*" > $O/pair-spam.status 2>&1
bash $S/pair4.sh e8089ce2 $MT r15-band "*PredictedMovementTest.theSetReachesNoFurtherThanATickAndTheCapsBehindTheClients" > $O/pair-band.status 2>&1
PREP="git -C $W/Boar show a749e6a9:common/src/main/java/ac/boar/anticheat/util/math/ReachUtil.java > $S/old/Boar/common/src/main/java/ac/boar/anticheat/util/math/ReachUtil.java" bash $S/pair4.sh $BT $MT r15-shown-old "*BoarRemoteActorReachTest.flagsNoHitWhoseLook*" > $O/pair-shown-old.status 2>&1
bash $S/pair4.sh bb0e8785 77972f7 r15-shown-model "*BoarRemoteActorReachTest.flagsNoHitWhoseLook*" > $O/pair-shown-model.status 2>&1
cd $S/old/boarium && ./gradlew --stop > /dev/null 2>&1
# 2c. mutant
rm -rf $S/mut/boarium/boar/src/test; cp -r $W/boarium/boar/src/test $S/mut/boarium/boar/src/test
: > $O/mut.status
for m in none noguardtrust; do
  rm -rf $S/mut/Boar; cp -r $S/mutsrc $S/mut/Boar
  python $S/revB3/mutate.py $S/mut/Boar $m >> $O/mut.status
  cd $S/mut/boarium; rm -rf boar/build/test-results/test
  timeout 2400 ./gradlew :boar:test --tests ac.oomph.boarium.boar.PredictedMovementTest --continue $G > $S/logs/r15-mut-$m.log 2>&1; echo "mut-$m exit=$?" >> $O/mut.status
  python $S/harness/failures.py boar/build/test-results/test | grep -v "'0', '0')$" >> $O/mut.status
done
./gradlew --stop > /dev/null 2>&1
# 3. reviewer B's chains on the new tip
bash $R/brun6.sh $R/tipB tip tipR6 "*RevB38R5WidthTest*" "*RevB38R5V2225*" "*RevB38R6FarDiag*" > $O/tipR6.status 2>&1
bash $R/brun6.sh $R/tipB tipT tipT6 "*RevB38CoverTest*" "*RevB38HonestV*" "*RevB38CheatV*" "*RevB38R3V*" "*RevB38R3bV*" > $O/tipT6.status 2>&1
# 4. full suite, 5. proxy alone
cd $W/boarium; rm -rf boar/build/test-results/test
start=$(date +%s); timeout 3600 ./gradlew :boar:test --continue $G > $S/logs/r15-full.log 2>&1; echo "full exit=$? secs=$(( $(date +%s) - start ))" > $O/full.status
python $S/harness/failures.py boar/build/test-results/test | grep -v "'0', '0')$" >> $O/full.status
python - boar/build/test-results/test >> $O/full.status <<'PY'
import glob,sys
import xml.etree.ElementTree as ET
t=f=s=0
for p in glob.glob(sys.argv[1]+'/*.xml'):
    r=ET.parse(p).getroot(); t+=int(r.get('tests')); f+=int(r.get('failures'))+int(r.get('errors')); s+=int(r.get('skipped'))
print('tests',t,'failed',f,'skipped',s)
PY
./gradlew --stop > /dev/null 2>&1
rm -rf proxy/build/test-results/test
start=$(date +%s); timeout 900 ./gradlew :proxy:test --continue $G > $S/logs/r15-proxy.log 2>&1; echo "proxy exit=$? secs=$(( $(date +%s) - start ))" > $O/proxy.status
python $S/harness/failures.py proxy/build/test-results/test | grep -v "'0', '0')$" >> $O/proxy.status
./gradlew --stop > /dev/null 2>&1
# 6. corpus
bash $S/run.sh after tip38r7 > $O/corpus.status 2>&1
cd $S/after/boarium && ./gradlew --stop > /dev/null 2>&1
echo ALLDONE >> $O/corpus.status
