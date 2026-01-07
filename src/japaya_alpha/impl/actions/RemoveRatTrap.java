
package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class RemoveRatTrap extends Action {
    private final MapLocation cheeseLoc;

    public RemoveRatTrap(MapLocation loc) {
        cheeseLoc = loc;
    }

    public boolean canRun() { return Globals.RC.canRemoveRatTrap(cheeseLoc); }
    protected void runImpl() throws GameActionException { 
        Globals.RC.removeRatTrap(cheeseLoc);
    }
}

