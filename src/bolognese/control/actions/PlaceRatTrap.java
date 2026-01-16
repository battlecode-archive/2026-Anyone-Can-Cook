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
            PlaceRatTrap placeRatTrap = new PlaceRatTrap(loc);
            id = placeRatTrapIndices.put(loc, placeRatTrap.ID);
            return placeRatTrap;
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
        Globals.Senses.nearbyMapInfos.updateMapInfo(trapLoc);
        return true;
    }

    @Override
    protected String paramString() {
        return trapLoc.toString();
    }
}
