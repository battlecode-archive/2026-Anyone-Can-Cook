package bolognese.control.goals;

import bolognese.control.*;
import bolognese.impl.*;

public final class Play extends Goal {

    public static final Play PLAY = new Play();

    private static final Node[] robotTypes = new Node[] { BabyRat.BABY_RAT, RatKing.RAT_KING };

    private static final double[] babyWeights = new double[] { 1, 0 };
    private static final double[] kingWeights = new double[] { 0, 1 };

    public Distribution<Node> getSubNodes() {
        return new Distribution<Node>(robotTypes,
                switch (Globals.RC.getType()) {
                    case RAT_KING -> kingWeights;
                    default -> babyWeights;
                });
    }
}
