package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class Attack extends Action {
    private final MapLocation goalLoc;
    private final int cheeseAmt;

    public Attack(MapLocation loc, int cheese) {
        goalLoc = loc;
        cheeseAmt = cheese;
    }

    public boolean canRun() {
        return Globals.RC.canAttack(goalLoc, cheeseAmt);
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.attack(goalLoc, cheeseAmt);
        Globals.updateRobotInfo(goalLoc);
        return true;
    }
}
