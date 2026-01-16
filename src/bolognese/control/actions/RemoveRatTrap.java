package bolognese.control.actions;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;
import bolognese.util.*;

public final class RemoveRatTrap extends Action {

    private static final LocToIntMap removeRatTrapIndices = new LocToIntMap();

    public static RemoveRatTrap get(MapLocation loc) {
        int id = removeRatTrapIndices.get(loc);
        if (id == -1) {
            RemoveRatTrap removeRatTrap = new RemoveRatTrap(loc);
            id = removeRatTrapIndices.put(loc, removeRatTrap.ID);
            return removeRatTrap;
        }
        return (RemoveRatTrap) Node.Pool.get(id);
    }

    private final MapLocation trapLoc;

    public RemoveRatTrap(MapLocation loc) {
        trapLoc = loc;
    }

    public boolean canRun() {
        return Globals.RC.canRemoveRatTrap(trapLoc);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.removeRatTrap(trapLoc);
        Globals.Senses.nearbyMapInfos.updateMapInfo(trapLoc);
        return true;
    }

    @Override
    protected String paramString() {
        return trapLoc.toString();
    }
}
