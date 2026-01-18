package carbonara.control.actions;

import battlecode.common.*;

import carbonara.control.*;
import carbonara.impl.*;
import carbonara.util.*;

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

    public final MapLocation target;
    private final int cheeseAmt;

    public Attack(MapLocation loc, int cheese) {
        target = loc;
        cheeseAmt = cheese;
    }

    public boolean canRun() {
        return Globals.RC.canAttack(target, cheeseAmt);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.attack(target, cheeseAmt);
        Globals.Senses.nearbyRobotinfos.updateRobotInfo(target);
        return true;
    }

    @Override
    protected String paramString() {
        return new StringBuilder().append(target).append(", ").append(cheeseAmt).toString();
    }
}
