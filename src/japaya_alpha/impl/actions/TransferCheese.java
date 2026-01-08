package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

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

    protected boolean runImpl() throws GameActionException {
        Globals.RC.transferCheese(goalLoc, cheeseAmt);
        return true;
    }
}
