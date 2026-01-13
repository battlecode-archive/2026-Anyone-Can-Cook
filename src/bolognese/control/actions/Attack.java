package bolognese.control.actions;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;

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

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.attack(goalLoc, cheeseAmt);
        Globals.updateRobotInfo(goalLoc);
        return true;
    }
}
