package carbonara.control.goals;

import battlecode.common.GameActionException;
import carbonara.control.*;
import carbonara.impl.*;

public final class Play extends Goal {

    public static final Play PLAY = new Play();

    public NodeDistribution getSubNodes() throws GameActionException {
        return switch (Globals.RC.getType()) {
            case RAT_KING -> RatKing.RAT_KING.getSubNodes();
            default -> BabyRat.BABY_RAT.getSubNodes();
        };
    }
}
