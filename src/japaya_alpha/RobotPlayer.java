package japaya_alpha;

import battlecode.common.*;

import japaya_alpha.goals.GoalRunner;
import japaya_alpha.impl.*;
import japaya_alpha.impl.actions.*;

public class RobotPlayer {
    public static void run(RobotController rc) {

        try {
            Globals.init(rc);
        } catch (GameActionException e) {
            System.out.println("GameActionException");
            e.printStackTrace();
            new Crash("Failed to initialize globals").runNoThrow();
        } catch (Exception e) {
            System.out.println("Exception");
            e.printStackTrace();
            new Crash("Failed to initialize globals").runNoThrow();
        }

        GoalRunner.run(new Play());
    }
}
