
package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class RemoveRatTrap extends Action {
    private final MapLocation trapLoc;

    public RemoveRatTrap(MapLocation loc) {
        trapLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canRemoveRatTrap(trapLoc);
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.removeRatTrap(trapLoc);
        Globals.updateMapInfo(trapLoc);
        return true;
    }
}
