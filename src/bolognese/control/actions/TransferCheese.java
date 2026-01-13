package bolognese.control.actions;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;

public final class TransferCheese extends Action {
    private final MapLocation goalLoc;
    private final int cheeseAmt;

    public TransferCheese(MapLocation loc, int cheese) {
        goalLoc = loc;
        cheeseAmt = cheese;
    }

    public boolean canRun() {
        return Globals.RC.canTransferCheese(goalLoc, cheeseAmt);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.transferCheese(goalLoc, cheeseAmt);
        return true;
    }
}
