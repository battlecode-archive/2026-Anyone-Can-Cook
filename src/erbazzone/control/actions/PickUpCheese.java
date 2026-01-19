package erbazzone.control.actions;

import battlecode.common.*;

import erbazzone.control.*;
import erbazzone.impl.*;
import erbazzone.util.*;

public final class PickUpCheese extends Action {

    private static final LocToIntMap pickUpCheeseIndices = new LocToIntMap();

    public static PickUpCheese get(MapLocation loc) {
        int id = pickUpCheeseIndices.get(loc);
        if (id == -1) {
            PickUpCheese pickUpCheese = new PickUpCheese(loc);
            id = pickUpCheeseIndices.put(loc, pickUpCheese.ID);
            return pickUpCheese;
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
        Globals.nearbyCheese.get().remove(cheeseLoc);

        Globals.Senses.nearbyMapInfos.updateMapInfo(cheeseLoc);
        return true;
    }

    @Override
    protected String paramString() {
        return cheeseLoc.toString();
    }
}
