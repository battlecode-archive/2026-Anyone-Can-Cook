package bolognese.control.goals;

import bolognese.control.*;
import bolognese.control.actions.EndTurn;

public final class BabyRat extends Goal {

    public static final BabyRat BABY_RAT = new BabyRat();

    private Distribution<Node> distribution = new Distribution<>(new Node[] { EndTurn.END_TURN },
            new double[] { 1 });

    public Distribution<Node> getSubNodes() {
        return distribution;
    }
}
