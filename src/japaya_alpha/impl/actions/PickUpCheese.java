package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;
import japaya_alpha.util.*;

public final class PickUpCheese extends Action {
    private final MapLocation cheeseLoc;

    public PickUpCheese(MapLocation loc) {
        cheeseLoc = loc;
    }

    public static void pickUpAllInRange() throws GameActionException {
        FastIterableLocSet cheeseLocSet = Globals.getNearbyCheese().getAllInRange(Globals.RC.getLocation(),
                GameConstants.CHEESE_PICK_UP_RADIUS_SQUARED);
        MapLocation[] cheeseLocs = cheeseLocSet.getIterable();
        for (int i = cheeseLocSet.size; --i >= 0;) {
            new PickUpCheese(cheeseLocs[i]).run();
        }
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
