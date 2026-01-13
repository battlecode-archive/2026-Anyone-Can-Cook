package bolognese.impl.goals;

import battlecode.common.*;

import bolognese.goals.*;
import bolognese.impl.*;
import bolognese.util.*;
import bolognese.impl.actions.*;

public final class RatKing extends Goal {

    private double[] weights = { 0, 0 };
    private Node[] subNodes = { new EndTurn(), new SpawnRat() };

    private static final int END_TURN_INDEX = 0;
    private static final int SPAWN_RATS_INDEX = 1;

    public Distribution<Node> getSubNodes() {
        System.out.println("Ready: " + Globals.RC.isActionReady() + " | Cheese: " + Globals.RC.getGlobalCheese()
                + " | Cost: " + Globals.RC.getCurrentRatCost());
        if (Globals.RC.isActionReady() && Globals.RC.getGlobalCheese() > Globals.RC.getCurrentRatCost()) {
            System.out.println("Can spawn rat");
            weights[END_TURN_INDEX] = 0;
            weights[SPAWN_RATS_INDEX] = 1;
        } else {
            System.out.println("Cannot spawn rat");
            weights[END_TURN_INDEX] = 1;
            weights[SPAWN_RATS_INDEX] = 0;
        }
        return new Distribution<>(subNodes, weights);
    }
}
