package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class RemoveCatTrap extends Action {
    private final MapLocation cheeseLoc;

    public RemoveCatTrap(MapLocation loc) {
        cheeseLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canRemoveCatTrap(cheeseLoc);
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.removeCatTrap(cheeseLoc);
        return true;
    }
}
