import sys, os
S=sys.argv[1]
src=open('C:/Users/benji/Desktop/work/boarium-work/seg28/Boar/common/src/main/java/ac/boar/anticheat/prediction/vehicle/FollowerEnvelope.java',encoding='utf-8').read()
M={
 'nowalk':("            if (heldIndex >= 0 && heldIndex < size - 1) {","            if (false) {"),
 'noahead':("true, false, two && clamped, pair && clamped, false);","true, false, two && clamped, false, false);"),
 'nobehind':("final boolean walksBehind = latest != null && latest.pastLast() && earliest != null && !earliest.pastLast();","final boolean walksBehind = false;"),
 'noside':("            if (earliest.pastLast() || latest.pastLast()) {","            if (false) {"),
 'nodrop':("        return pick.lower() == from && pick.upper() == reached ? reached : null;","        return null;"),
 'noadv':("        } else if (latest != null && latest.twoHeld()) {","        } else if (false) {"),
}
for k,(a,b) in M.items():
    assert src.count(a)==1,k
    os.makedirs(f"{S}/mut/{k}/src",exist_ok=True)
    open(f"{S}/mut/{k}/src/FollowerEnvelope.java",'w',encoding='utf-8').write(src.replace(a,b))
print(' '.join(M))
