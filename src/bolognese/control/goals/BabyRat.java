package bolognese.control.goals;

import bolognese.control.*;

public final class BabyRat extends Goal {

    public static final BabyRat BABY_RAT = new BabyRat();

    private NodeDistribution distribution = new NodeDistribution(Rush.RUSH,1);

    public NodeDistribution getSubNodes() {
        distribution = new NodeDistribution(Rush.RUSH,1);
        distribution.putOrGet(AvoidCat.AVOIDCAT.ID, 1);
        return distribution;
    }
}
