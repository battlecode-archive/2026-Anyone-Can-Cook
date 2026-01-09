package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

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
