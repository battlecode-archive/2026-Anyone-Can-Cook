package bolognese;

import battlecode.common.*;

import bolognese.goals.GoalRunner;
import bolognese.impl.*;
import bolognese.util.Debugger;

public class RobotPlayer {
    public static void run(RobotController rc) throws GameActionException {

        if (rc.getType().isBabyRatType()) {
            System.out.println("I'm a baby!");
            rc.resign();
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
