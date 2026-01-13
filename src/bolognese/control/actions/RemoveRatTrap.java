
package bolognese.control.actions;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;

public final class RemoveRatTrap extends Action {
    private final MapLocation trapLoc;

    public RemoveRatTrap(MapLocation loc) {
        trapLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canRemoveRatTrap(trapLoc);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.removeRatTrap(trapLoc);
        Globals.updateMapInfo(trapLoc);
        return true;
    }
}
