package bolognese;

import battlecode.common.*;

import bolognese.control.GoalRunner;
import bolognese.impl.*;
import bolognese.util.Debugger;

public class RobotPlayer {
    public static void run(RobotController rc) throws GameActionException {

        if (rc.getType().isBabyRatType()) {
            while (true) {
                Clock.yield();
            }
        }

        try {
            Globals.init(rc);
        } catch (Exception e) {
            Debugger.error("Failed to init globals");
            Debugger.exception(e);
        }

        GoalRunner.run();
    }
}
