package bolognese.control.actions;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;
import bolognese.util.*;

public final class RemoveDirt extends Action {

    private static final LocToIntMap removeDirtIndices = new LocToIntMap();

    public static RemoveDirt get(MapLocation loc) {
        int id = removeDirtIndices.get(loc);
        if (id == -1) {
            id = removeDirtIndices.put(loc, Node.Pool.put(new RemoveDirt(loc)));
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
        Globals.updateMapInfo(dirtLoc);
        return true;
    }
}
