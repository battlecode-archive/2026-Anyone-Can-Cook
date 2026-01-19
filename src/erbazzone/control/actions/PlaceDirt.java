package erbazzone.control.actions;

import battlecode.common.*;
import erbazzone.control.*;
import erbazzone.impl.*;
import erbazzone.util.*;

public final class PlaceDirt extends Action {

    private static final LocToIntMap placeDirtIndices = new LocToIntMap();

    public static PlaceDirt get(MapLocation loc) {
        int id = placeDirtIndices.get(loc);
        if (id == -1) {
            PlaceDirt placeDirt = new PlaceDirt(loc);
            id = placeDirtIndices.put(loc, placeDirt.ID);
            return placeDirt;
        }
        return (PlaceDirt) Node.Pool.get(id);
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
        Globals.Senses.nearbyMapInfos.updateMapInfo(dirtLoc);
        return true;
    }

    @Override
    protected String paramString() {
        return dirtLoc.toString();
    }
}
