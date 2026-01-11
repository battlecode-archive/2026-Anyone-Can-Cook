package japaya_alpha.impl.macros;

import battlecode.common.*;
import japaya_alpha.goalplans.Macro;
import japaya_alpha.impl.Globals;

public class MoveToEnemyKingLocationMacro extends Macro {

    public MoveToEnemyKingLocationMacro() {
        super("movement");
    }

    @Override
    public void runImpl() throws GameActionException {
        Globals.BUG_NAV.moveTo(Globals.getEnemyRatKings().getClosest(Globals.RC.getLocation()));
    }

    @Override
    public void updateCost() {
        if (Globals.getEnemyRatKings().isEmpty()) {
            this.cost.values[0] = Integer.MAX_VALUE;
        } else {
            this.cost.values[0] = Globals.FASTMATH.chebyshevDistance(Globals.RC.getLocation(),
                    Globals.getEnemyRatKings().getClosest(Globals.RC.getLocation()));
        }
    }

    @Override
    public void updateRisk() {
        // No risk? Maybe if there are walls
    }

    @Override
    public String toString() {
        return "Macro{" + "MoveToEnemyKingLocationMacro" + Globals.getEnemyRatKings().getClosest(Globals.RC.getLocation()) +
                "cost=" + cost.values[0] + cost.values[1] +
                ", risk=" + risk.values[0] + risk.values[1] +
                ", tags=" + tags +
                '}';
    }
}
