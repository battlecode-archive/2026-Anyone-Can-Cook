package bolognese.impl.goals;

import bolognese.goals.*;

public final class RatKing extends Goal {

    private Distribution<Node> distribution = new Distribution<>(new Node[] { new SpawnRat() }, new double[] { 1 });

    public Distribution<Node> getSubNodes() {
        return distribution;
    }
}
