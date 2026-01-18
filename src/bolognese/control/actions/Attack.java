package bolognese.control.actions;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;
import bolognese.util.*;

public final class Attack extends Action {

    private static final LocIntToIntMap attackIndices = new LocIntToIntMap();

    public static Attack get(MapLocation loc, int cheese) {
        int id = attackIndices.get(loc, cheese);
        if (id == -1) {
            Attack attack = new Attack(loc, cheese);
            id = attackIndices.put(loc, cheese, attack.ID);
            return attack;
        }
        return (Attack) Node.Pool.get(id);
    }

    private final MapLocation goalLoc;
    private final int cheeseAmt;

    public Attack(MapLocation loc, int cheese) {
        goalLoc = loc;
        cheeseAmt = cheese;
    }

    public boolean canRun() {
        return Globals.RC.canAttack(goalLoc, cheeseAmt);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.attack(goalLoc, cheeseAmt);
        Globals.Senses.nearbyRobotinfos.updateRobotInfo(goalLoc);
        return true;
    }

    @Override
    protected String paramString() {
        return new StringBuilder().append(goalLoc).append(", ").append(cheeseAmt).toString();
    }
}
