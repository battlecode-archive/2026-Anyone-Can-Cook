package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class DropRat extends Action {
    private final Direction dropDir;

    public DropRat(Direction dir) {
        dropDir = dir;
    }

    public boolean canRun() {
        return Globals.RC.canDropRat(dropDir);
    }

    protected boolean runImpl() throws GameActionException {
        int carrying = Globals.RC.getCarrying().getID();
        Globals.RC.dropRat(dropDir);
        // This is one of two times a different robot can move during our turn (throwing
        // is other).
        //
        // Therefore, we need to update by ID instead of location
        Globals.updateRobotInfo(carrying);
        return true;
    }
}
