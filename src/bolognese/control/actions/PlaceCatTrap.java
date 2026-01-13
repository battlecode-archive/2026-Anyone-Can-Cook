package bolognese.control.actions;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;
import bolognese.util.*;

public final class PlaceCatTrap extends Action {

    private static final LocToIntMap placeCatTrapIndices = new LocToIntMap();

    public static PlaceCatTrap get(MapLocation loc) {
        int id = placeCatTrapIndices.get(loc);
        if (id == -1) {
            id = placeCatTrapIndices.put(loc, Node.Pool.put(new PlaceCatTrap(loc)));
        }
        return (PlaceCatTrap) Node.Pool.get(id);
    }

    private final MapLocation trapLoc;

    public PlaceCatTrap(MapLocation loc) {
        trapLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canPlaceCatTrap(trapLoc);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.placeCatTrap(trapLoc);
        Globals.updateMapInfo(trapLoc);
        return true;
    }
}
