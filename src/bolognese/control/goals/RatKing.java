package bolognese.control.goals;

import bolognese.control.*;

public final class RatKing extends Goal {

    public static final RatKing RAT_KING = new RatKing();

    public NodeDistribution getSubNodes() {
        return SpawnRat.SPAWN_RAT.getSubNodes();
    }
}
