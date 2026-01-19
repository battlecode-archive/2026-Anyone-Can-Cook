package erbazzone.control.actions;

import battlecode.common.*;

import erbazzone.control.*;
import erbazzone.impl.*;

public final class ThrowRat extends Action {

    public static final ThrowRat THROW_RAT = new ThrowRat();

    public boolean canRun() {
        return Globals.RC.canThrowRat();
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.throwRat();

        // This is one of two times a different robot can move during our turn (dropping
        // is other).
        //
        // There is definitely a robot 2 tiles away, maybe a robot one tile away. We
        // update the thrown robot by ID. If we have a robot adjacent to us, it is the
        // thrown robot, and we need to also update the robot 2 away (it took damage
        // from throw)
        //
        // Since we are adding a new robot, it is cheaper to just reset. Leaving this
        // note in case we switch to a different underlying data structure
        //
        // TODO: Based on underlying structure this analysis may now be different
        Globals.Senses.nearbyRobotinfos.reset();
        CarryRat.GRAB_ROUND=-1;
        return true;
    }
}
