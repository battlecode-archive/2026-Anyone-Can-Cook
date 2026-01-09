package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class RemoveCatTrap extends Action {
    private final MapLocation trapLoc;

    public RemoveCatTrap(MapLocation loc) {
        trapLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canRemoveCatTrap(trapLoc);
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.removeCatTrap(trapLoc);
        Globals.updateMapInfo(trapLoc);
        return true;
    }
}
