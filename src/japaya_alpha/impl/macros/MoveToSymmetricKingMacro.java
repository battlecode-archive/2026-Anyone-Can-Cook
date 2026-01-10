package japaya_alpha.impl.macros;

import battlecode.common.*;
import japaya_alpha.goalplans.Macro;
import japaya_alpha.util.SymmetryManager;
import japaya_alpha.impl.Globals;

public class MoveToSymmetricKingMacro extends Macro {

    public MoveToSymmetricKingMacro() {
        super("movement");
        // Add our king rat as the base
        try {
            MapLocation baseKingRat = Globals.getKingLocations().getClosest(Globals.RC.getLocation());
            if (baseKingRat.distanceSquaredTo(Globals.RC.getLocation()) <= GameConstants.BUILD_ROBOT_RADIUS_SQUARED+16) {
                SymmetryManager.setBase(baseKingRat);
                SymmetryManager.checkSym();
                SymmetryManager.getBestExpectedTarget();
                return;
            }
        } catch (GameActionException e) {
            System.out.println("Failed to initialize SymmetryManager: "+e);
        }
    }

    @Override
    public void runImpl() throws GameActionException {
        // We want to move to SymmetryManager.bestTarget
        Globals.BUG_NAV.moveTo(SymmetryManager.bestTarget);

        // Post-move updates
        SymmetryManager.checkSym();
        SymmetryManager.getBestExpectedTarget();
    }

    @Override
    public void updateCost() {
        if (SymmetryManager.bestTarget == null) {
            this.cost.values[0] = Integer.MAX_VALUE;
        } else {
            this.cost.values[0] = (int) Math.round(SymmetryManager.lowestExpectedPath);
            // no cheese cost
        }
    }

    @Override
    public void updateRisk() {
        // Risk can stay at 0 since SymmetryManager already takes into account risk

        // If we really wanted to give a value for risk, we would count visible walls
    }

    @Override
    public String toString() {
        return "Macro{" + "MoveToSymmetricKingMacro" + SymmetryManager.bestTarget +
                "cost=" + cost.values[0] + cost.values[1] +
                ", risk=" + risk.values[0] + risk.values[1] +
                ", tags=" + tags +
                '}';
    }
}
