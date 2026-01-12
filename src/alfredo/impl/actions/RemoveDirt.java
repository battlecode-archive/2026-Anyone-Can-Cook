package alfredo.impl.actions;

import battlecode.common.*;

import alfredo.goals.*;
import alfredo.impl.*;

public final class RemoveDirt extends Action {
    private final MapLocation dirtLoc;

    public RemoveDirt(MapLocation loc) {
        dirtLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canRemoveDirt(dirtLoc);
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.removeDirt(dirtLoc);
        Globals.updateMapInfo(dirtLoc);
        return true;
    }
}
