package bolognese.control.goals;

import bolognese.control.*;
import bolognese.impl.*;

public final class RatKing extends Goal {

    public static final RatKing RAT_KING = new RatKing();

    private NodeDistribution distribution = new NodeDistribution(new Node[] { SpawnRat.SPAWN_RAT },
            new double[] { 1 });

    public NodeDistribution getSubNodes() {
        if (Globals.RC.getRoundNum() > 1) {
            if (Globals.RC.getRoundNum() > 2) {
                Globals.RC.resign();
            }
            return NodeDistribution.EMPTY;
        }
        return distribution;
    }
}
