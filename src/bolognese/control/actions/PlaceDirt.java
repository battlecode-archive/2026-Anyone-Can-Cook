package bolognese.control.actions;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;
import bolognese.util.*;

public final class PlaceDirt extends Action {

    private static final LocToIntMap placeDirtIndices = new LocToIntMap();

    public static PlaceDirt get(MapLocation loc) {
        int id = placeDirtIndices.get(loc);
        if (id == -1) {
            id = placeDirtIndices.put(loc, Node.Pool.put(new PlaceDirt(loc)));
        }
        return (PlaceDirt) Node.Pool.get(id);
    }

    private static final LocToIntMap removeCatTrapIndices = new LocToIntMap();

    public static RemoveCatTrap getRemoveCatTrap(MapLocation loc) {
        int id = removeCatTrapIndices.get(loc);
        if (id == -1) {
            id = removeCatTrapIndices.put(loc, Node.Pool.put(new RemoveCatTrap(loc)));
        }
        return (RemoveCatTrap) Node.Pool.get(id);
    }

    private final MapLocation dirtLoc;

    public PlaceDirt(MapLocation loc) {
        dirtLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canPlaceDirt(dirtLoc);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.placeDirt(dirtLoc);
        Globals.updateMapInfo(dirtLoc);
        return true;
    }
}
