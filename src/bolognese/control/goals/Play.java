package bolognese.control.goals;

import bolognese.control.*;
import bolognese.impl.*;

public final class Play extends Goal {

    public static final Play PLAY = new Play();

    private final Node[] robotTypes = new Node[] { BabyRat.BABY_RAT, RatKing.RAT_KING };

    private final double[] babyWeights = new double[] { 1, 0 };
    private final double[] kingWeights = new double[] { 0, 1 };

    public NodeDistribution getSubNodes() {
        return new NodeDistribution(robotTypes,
                switch (Globals.RC.getType()) {
                    case RAT_KING -> kingWeights;
                    default -> babyWeights;
                });
    }
}
