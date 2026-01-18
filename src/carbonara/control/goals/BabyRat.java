package carbonara.control.goals;

import battlecode.common.GameActionException;
import carbonara.control.*;
import carbonara.impl.Globals;

public final class BabyRat extends Goal {

    public static final BabyRat BABY_RAT = new BabyRat();

    private NodeDistribution distribution = new NodeDistribution(new Node[] { Rush.RUSH, AvoidCat.AVOIDCAT },
            new int[] { 1, 1 });

    public NodeDistribution getSubNodes() throws GameActionException {
        // Fight enemies that we see
        if (Globals.enemyBabyRats.size() > 0) {
            return FightBabyRat.FIGHT_BABY_RAT.getSubNodes();
        }

        // Abandon the rush if we find a cheese mine
        if (Globals.cheeseMineLocations.size > 0) {
            distribution.nodes[0] = Economy.ECONOMY;
        }
        return distribution;
    }
}
