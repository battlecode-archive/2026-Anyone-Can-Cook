package fettuccine;

import battlecode.common.*;

import fettuccine.goals.*;

public class RobotPlayer {
    public static void run(RobotController rc) throws GameActionException {

        Globals.init(rc);

        SmartPath.evaluate(0, new MapLocation(0, 0));

        // FIXME: Wrap this in an exception catcher
        while (true) {
            // Set the action weights
            //
            // We pick 1000 so we can safely stack repeated choices of the same action
            // without fear of char overflow
            Play.evaluate(1000);

            // Execute the best action and update our state
            Actions.executeChoice();
        }
    }
}
