import sys, os
S=sys.argv[1]
src=open('C:/Users/benji/Desktop/work/boarium-work/seg28/Boar/common/src/main/java/ac/boar/anticheat/prediction/vehicle/FollowerEnvelope.java',encoding='utf-8').read()
loop_old="            if (pick != null && pick.twoHeld() && (this.latestFrom == null || this.latestFrom.sequence < pick.upper().sequence)) {"
V={
 # c: advance only from keeping picks, of either timing
 'c': [(loop_old, "            if (pick != null && pick.keeps() && pick.twoHeld() && (this.latestFrom == null || this.latestFrom.sequence < pick.upper().sequence)) {")],
 # d: advance only from the latest timing's keeping pick
 'd': [(loop_old, "            if (pick == latest && pick != null && pick.keeps() && pick.twoHeld() && (this.latestFrom == null || this.latestFrom.sequence < pick.upper().sequence)) {")],
 # e: no advance at all, ahead from any pair
 'e': [(loop_old, "            if (false) {")],
}
for k, reps in V.items():
    s=src
    for a,b in reps:
        assert s.count(a)==1,(k,a); s=s.replace(a,b)
    os.makedirs(f"{S}/var/{k}/src",exist_ok=True)
    open(f"{S}/var/{k}/src/FollowerEnvelope.java",'w',encoding='utf-8').write(s)
print(' '.join(V))
