package bolognese.control.goals;

import bolognese.control.*;

public final class BabyRat extends Goal {

    public static final BabyRat BABY_RAT = new BabyRat();

    private NodeDistribution distribution = new NodeDistribution(ExploreRandom.EXPLORE, 1);

    public NodeDistribution getSubNodes() {
        return distribution;
    }
}
