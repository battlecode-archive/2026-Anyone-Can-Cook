package bolognese.control.goals;

import battlecode.common.GameActionException;
import bolognese.control.*;
import bolognese.impl.Globals;

public final class BabyRat extends Goal {

    public static final BabyRat BABY_RAT = new BabyRat();

    private NodeDistribution distribution = new NodeDistribution(new Node[] { Rush.RUSH, AvoidCat.AVOIDCAT },
            new int[] { 1, 1 });

    public NodeDistribution getSubNodes() throws GameActionException {
        if (Globals.enemyBabyRats.size() > 0) {
            return FightBabyRat.FIGHT_BABY_RAT.getSubNodes();
        }
        return distribution;
    }
}
