package erbazzone;

import battlecode.common.*;

import erbazzone.control.GoalRunner;
import erbazzone.impl.*;
import erbazzone.util.Debugger;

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
