package bolognese.control.actions;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;
import bolognese.util.*;

public final class PlaceRatTrap extends Action {

    private static final LocToIntMap placeRatTrapIndices = new LocToIntMap();

    public static PlaceRatTrap get(MapLocation loc) {
        int id = placeRatTrapIndices.get(loc);
        if (id == -1) {
            id = placeRatTrapIndices.put(loc, Node.Pool.put(new PlaceRatTrap(loc)));
        }
        return (PlaceRatTrap) Node.Pool.get(id);
    }

    private final MapLocation trapLoc;

    public PlaceRatTrap(MapLocation loc) {
        trapLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canPlaceRatTrap(trapLoc);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.placeRatTrap(trapLoc);
        Globals.updateMapInfo(trapLoc);
        return true;
    }
}
