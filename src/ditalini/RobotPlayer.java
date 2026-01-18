package ditalini;

import battlecode.common.*;

import ditalini.control.GoalRunner;
import ditalini.impl.*;
import ditalini.util.Debugger;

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
