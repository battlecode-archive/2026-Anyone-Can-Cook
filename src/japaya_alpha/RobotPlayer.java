package japaya_alpha;

import battlecode.common.*;

import japaya_alpha.goals.GoalRunner;
import japaya_alpha.impl.*;
import japaya_alpha.util.Debugger;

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
