package carbonara;

import battlecode.common.*;

import carbonara.control.GoalRunner;
import carbonara.impl.*;
import carbonara.util.Debugger;

public class RobotPlayer {
    public static void run(RobotController rc) throws GameActionException {

        try {
            Globals.init(rc);
        } catch (Exception e) {
            Debugger.error("Failed to init globals");
            Debugger.exception(e);
        }

        GoalRunner.run();
    }
}
