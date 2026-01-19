package erbazzone.control.actions;

import battlecode.common.*;

import erbazzone.control.*;
import erbazzone.impl.*;
import erbazzone.util.*;

public final class RemoveDirt extends Action {

    private static final LocToIntMap removeDirtIndices = new LocToIntMap();

    public static RemoveDirt get(MapLocation loc) {
        int id = removeDirtIndices.get(loc);
        if (id == -1) {
            RemoveDirt removeDirt = new RemoveDirt(loc);
            id = removeDirtIndices.put(loc, removeDirt.ID);
            return removeDirt;
        }
        return (RemoveDirt) Node.Pool.get(id);
    }

    private final MapLocation dirtLoc;

    public RemoveDirt(MapLocation loc) {
        dirtLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canRemoveDirt(dirtLoc);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.removeDirt(dirtLoc);
        Globals.Senses.nearbyMapInfos.updateMapInfo(dirtLoc);
        return true;
    }

    @Override
    protected String paramString() {
        return dirtLoc.toString();
    }
}
