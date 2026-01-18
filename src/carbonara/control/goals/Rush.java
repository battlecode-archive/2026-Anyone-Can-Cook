package bolognese.control.goals;

import bolognese.util.Debugger;
import bolognese.util.SymmetryManager;
import bolognese.control.*;
import bolognese.impl.Globals;
import battlecode.common.*;

public class Rush extends Goal {

    public static final Rush RUSH = new Rush();

    @Override
    public NodeDistribution getSubNodes() throws GameActionException {
        if (Globals.enemyRatKings.getSpatialStorage().isEmpty() && SymmetryManager.bestTarget != null) {
            return new NodeDistribution(ExploreRush.EXPLORE, 1);
        }
        if (Globals.enemyRatKings.getSpatialStorage().isEmpty() && SymmetryManager.bestTarget == null) {
            // Explore random if we don't have a symmetry target
            return new NodeDistribution(ExploreRandom.EXPLORE, 1);
        }
        return new NodeDistribution(FightRatKing.FIGHT_RAT_KING, 1);
    }

}
