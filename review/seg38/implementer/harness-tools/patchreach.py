# Usage: patchreach.py <Reach.java> <tip|base>: the harness copy only. Tags each Reach flag with its source and the attack's index (click x),
# and (tip) calls a static hook at each attack with the packet and the target, before Boar holds it.
import sys
p, kind = sys.argv[1], sys.argv[2]
s = open(p, newline='').read()
nl = '\r\n' if '\r\n' in s else '\n'
s = s.replace('\r\n', '\n')
def rep(a, b):
    global s
    assert s.count(a) == 1, (a, s.count(a))
    s = s.replace(a, b)
if kind == 'tip':
    rep("    private final List<PendingAttack> pending = new ArrayList<>();\n",
        "    private final List<PendingAttack> pending = new ArrayList<>();\n    // HARNESS (copy only)\n    public static volatile java.util.function.BiConsumer<InventoryTransactionPacket, EntityCache> HARNESS_ATTACK;\n")
    rep("        this.cancel(context);\n        ReferenceCountUtil.retain(packet);\n",
        "        this.cancel(context);\n        ReferenceCountUtil.retain(packet);\n        if (HARNESS_ATTACK != null) {\n            HARNESS_ATTACK.accept(packet, entity);\n        }\n")
    rep("        ReachUtil.Result result = ReachUtil.calculateReach(player, attack.attackerPositions, attack.entity, attack.entityPositionsAtAttack, shownBoxes, tolerance);\n",
        "        ReachUtil.Result result = ReachUtil.calculateReach(player, attack.attackerPositions, attack.entity, attack.entityPositionsAtAttack, shownBoxes, tolerance);\n        final ReachUtil.Result first = result;\n")
    rep('            this.fail("distance=" + reach);\n',
        '            final float baseDistance = ReachUtil.calculateReach(player, attack.attackerPositions, attack.entity, attack.entityPositionsAtAttack, null, tolerance).distance();\n'
        '            final String source = first == ReachUtil.Result.MISS ? "MISSBOUND" : baseDistance > tolerance && baseDistance != Float.MAX_VALUE ? "BASE" : "SHOWNBOX";\n'
        '            this.fail("distance=" + reach + " src=" + source + " base=" + (baseDistance == Float.MAX_VALUE ? "miss" : baseDistance) + " trusted=" + (shownBoxes != null)\n'
        '                    + " why=" + (attack.entity.getPredictedMovement() == null ? "none" : attack.entity.getPredictedMovement().untrustedReason(player.tick)) + " idx=" + (int) attack.packet.getClickPosition().getX() + " shown=" + (shown != null));\n')
else:
    rep('                    this.fail("distance=" + reach);\n', '                    this.fail("distance=" + reach + " idx=" + (int) attack.packet.getClickPosition().getX());\n')
open(p, 'w', newline='').write(s.replace('\n', nl))
print('patched', kind, p)
