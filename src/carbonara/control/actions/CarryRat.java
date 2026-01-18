package carbonara.control.actions;

import battlecode.common.*;

import carbonara.control.*;
import carbonara.impl.*;
import carbonara.util.*;

public final class CarryRat extends Action {

    private static final LocToIntMap carryRatIndices = new LocToIntMap();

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
        return true;
    }

    @Override
    protected String paramString() {
        return ratLoc.toString();
    }
}
