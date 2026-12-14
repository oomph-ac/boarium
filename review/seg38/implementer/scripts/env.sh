export JAVA_HOME="C:/Users/benji/.jdks/temurin-21.0.10"
export PATH="$JAVA_HOME/bin:$PATH"
G="-Porg.gradle.java.installations.paths=C:/Users/benji/.jdks/temurin-21.0.10 --console=plain"
S=/c/Users/benji/AppData/Local/Temp/claude/s/812808699971/scratchpad/seg38
# The test filters of a full run: segments 30 to 34's harness, the table dump, reviewer B's segment 34 scenarios, and segment 35's own.
F=("*Seg30OnTest*" "*Seg30OffTest*" "*Seg30RetryTest*" "*Seg31ImmobileTest*" "*Seg31StopTest*" "*Seg32*Test*" "*Seg33*Test*" "*Seg34ContentTest*" "*Seg34TableDumpTest*" "*Seg34Rev*Test.r1_*" "*Seg34Rev*Test.r3_*" "*Seg34Rev*Test.r4_*" "*Seg34Rev*Test.r5_*" "*Seg34Rev*Test.r6_*" "*Seg34Rev*Test.r2_*" "*Seg35*Test*")
