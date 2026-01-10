package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class ThrowRat extends Action {
    public boolean canRun() {
        return Globals.RC.canThrowRat();
    }

    protected boolean runImpl() throws GameActionException {
        int carrying = Globals.RC.getCarrying().getID();
        Globals.RC.throwRat();

        // This is one of two times a different robot can move during our turn (dropping
        // is other).
        //
        // There is definitely a robot 2 tiles away, maybe a robot one tile away. We
        // update the thrown robot by ID. If we have a robot adjacent to us, it is the
        // thrown robot, and we need to also update the robot 2 away (it took damage
        // from throw)
        Globals.updateRobotInfo(carrying);
        Direction dir = Globals.RC.getDirection();
        MapLocation loc = Globals.RC.adjacentLocation(dir);
        if (Globals.RC.canSenseRobotAtLocation(loc)) {
            Globals.updateRobotInfo(loc.add(dir));
        }
        return true;
    }
}
