package bolognese.control.goals;

import bolognese.control.*;

public final class RatKing extends Goal {

    public static final RatKing RAT_KING = new RatKing();

    private NodeDistribution distribution = new NodeDistribution(SpawnRat.SPAWN_RAT, 1);

    public NodeDistribution getSubNodes() {
        return distribution;
    }
}
