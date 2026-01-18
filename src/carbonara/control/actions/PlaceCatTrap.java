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
            PlaceCatTrap placeCatTrap = new PlaceCatTrap(loc);
            id = placeCatTrapIndices.put(loc, placeCatTrap.ID);
            return placeCatTrap;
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
        Globals.Senses.nearbyMapInfos.updateMapInfo(trapLoc);
        return true;
    }

    @Override
    protected String paramString() {
        return trapLoc.toString();
    }
}
