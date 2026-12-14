# usage: run.sh <overlay dir or none> <class> <methods...>
S=/c/Users/benji/AppData/Local/Temp/claude/s/812808699971/scratchpad/seg38/r5/jv
O=$1; shift
CP=""
[ "$O" != none ] && CP="$(cygpath -w $O);"; [ -n "$PRE" ] && CP="$(cygpath -w $PRE);$CP"
CP="$CP$(cygpath -w $S/test)"
while read p; do case "$p" in C:*) CP="$CP;$p";; *) CP="$CP;$(cygpath -w "$p")";; esac; done < $S/cplist.txt
java "-Dcase=$CASE" -cp "$CP" "$@"
