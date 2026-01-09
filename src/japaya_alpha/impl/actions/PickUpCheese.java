package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class PickUpCheese extends Action {
    private final MapLocation cheeseLoc;

    public PickUpCheese(MapLocation loc) {
        cheeseLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canPickUpCheese(cheeseLoc);
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.pickUpCheese(cheeseLoc);
        Globals.getNearbyCheese().remove(cheeseLoc);

        Globals.updateMapInfo(cheeseLoc);
        return true;
    }
}
