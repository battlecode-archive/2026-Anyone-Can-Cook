package fettuccine;

import battlecode.common.*;

import fettuccine.goals.*;

public class RobotPlayer {
    public static void run(RobotController rc) throws GameActionException {

        Globals.init(rc);

        // FIXME: Wrap this in an exception catcher
        while (true) {
            // Set the action weights
            Play.evaluate(Character.MAX_VALUE - 1);

            // Execute the best action and update our state
            Actions.executeChoice();
        }
    }
}
