package erbazzone.control.actions;

import battlecode.common.*;

import erbazzone.control.*;
import erbazzone.impl.*;
import erbazzone.util.*;

public final class CarryRat extends Action {

    private static final LocToIntMap carryRatIndices = new LocToIntMap();

    // Shows the round we got the grab so we can determine when we are about to drop our captive
    public static int GRAB_ROUND = -1; 

    public static CarryRat get(MapLocation loc) {
        int id = carryRatIndices.get(loc);
        if (id == -1) {
            CarryRat carryRat = new CarryRat(loc);
            id = carryRatIndices.put(loc, carryRat.ID);
            return carryRat;
        }
        return (CarryRat) Node.Pool.get(id);
    }

    private final MapLocation ratLoc;

    public CarryRat(MapLocation loc) {
        ratLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canCarryRat(ratLoc);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.carryRat(ratLoc);
        Globals.Senses.nearbyRobotinfos.updateRobotInfo(ratLoc); // Sets the loc to null
        GRAB_ROUND = Globals.RC.getRoundNum();
        return true;
    }

    @Override
    protected String paramString() {
        return ratLoc.toString();
    }
}
