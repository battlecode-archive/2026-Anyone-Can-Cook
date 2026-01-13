package bolognese.control.goals;

import bolognese.control.*;

public final class RatKing extends Goal {

    public static final RatKing RAT_KING = new RatKing();

    private Distribution<Node> distribution = new Distribution<>(new Node[] { SpawnRat.SPAWN_RAT },
            new double[] { 1 });

    public Distribution<Node> getSubNodes() {
        return distribution;
    }
}
