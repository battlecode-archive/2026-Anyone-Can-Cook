package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class RemoveDirt extends Action {
    private final MapLocation cheeseLoc;

    public RemoveDirt(MapLocation loc) {
        cheeseLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canRemoveDirt(cheeseLoc);
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.removeDirt(cheeseLoc);
        return true;
    }
}
