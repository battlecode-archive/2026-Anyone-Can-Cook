package alfredo;

import battlecode.common.*;

import alfredo.goals.GoalRunner;
import alfredo.impl.*;
import alfredo.util.Debugger;

public class RobotPlayer {
    public static void run(RobotController rc) {

        try {
            Globals.init(rc);
        } catch (Exception e) {
            Debugger.error("Failed to init globals");
            Debugger.exception(e);
        }

        GoalRunner.run(new Play());
    }
}
