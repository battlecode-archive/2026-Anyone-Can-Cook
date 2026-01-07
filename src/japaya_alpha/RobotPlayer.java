package japaya_alpha;

import battlecode.common.*;

import japaya_alpha.goals.GoalRunner;
import japaya_alpha.impl.*;

public class RobotPlayer {
    public static void run(RobotController rc) {
        
        Globals.init(rc);

        GoalRunner.run(new Play());
    }
}
