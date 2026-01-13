package bolognese.control.actions;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;
import bolognese.util.*;

public final class PickUpCheese extends Action {

    private static final LocToIntMap pickUpCheeseIndices = new LocToIntMap();

    public static PickUpCheese get(MapLocation loc) {
        int id = pickUpCheeseIndices.get(loc);
        if (id == -1) {
            id = pickUpCheeseIndices.put(loc, Node.Pool.put(new PickUpCheese(loc)));
        }
        return (PickUpCheese) Node.Pool.get(id);
    }

    private final MapLocation cheeseLoc;

    public PickUpCheese(MapLocation loc) {
        cheeseLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canPickUpCheese(cheeseLoc);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.pickUpCheese(cheeseLoc);
        Globals.getNearbyCheese().remove(cheeseLoc);

        Globals.updateMapInfo(cheeseLoc);
        return true;
    }
}
