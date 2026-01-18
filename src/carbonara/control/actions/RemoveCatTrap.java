package carbonara.control.actions;

import battlecode.common.*;

import carbonara.control.*;
import carbonara.impl.*;
import carbonara.util.*;

public final class RemoveCatTrap extends Action {

    private static final LocToIntMap removeCatTrapIndices = new LocToIntMap();

    public static RemoveCatTrap get(MapLocation loc) {
        int id = removeCatTrapIndices.get(loc);
        if (id == -1) {
            RemoveCatTrap removeCatTrap = new RemoveCatTrap(loc);
            id = removeCatTrapIndices.put(loc, removeCatTrap.ID);
            return removeCatTrap;
        }
        return (RemoveCatTrap) Node.Pool.get(id);
    }

    private final MapLocation trapLoc;

    public RemoveCatTrap(MapLocation loc) {
        trapLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canRemoveCatTrap(trapLoc);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.removeCatTrap(trapLoc);
        Globals.Senses.nearbyMapInfos.updateMapInfo(trapLoc);
        return true;
    }

    @Override
    protected String paramString() {
        return trapLoc.toString();
    }
}
