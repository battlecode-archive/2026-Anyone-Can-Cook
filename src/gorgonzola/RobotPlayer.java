package gorgonzola;

import battlecode.common.*;

import gorgonzola.goals.*;

public class RobotPlayer {
    public static void run(RobotController rc) throws GameActionException {

        Globals.init(rc);

        // FIXME: Wrap this in an exception catcher
        while (true) {
            try {
                while (true) {
                    // Set the action weights
                    //
                    // We pick 1000 so we can safely stack repeated choices of the same action
                    // without fear of char overflow
                    Play.evaluate(1000);

                    // Execute the best action and update our state
                    Actions.executeChoice();
                }
            } catch (Exception e) {
                e.printStackTrace();
                try {
                    Actions.endTurn();
                    Actions.actionWeights.setLength(0);
                    Actions.actionWeights.append(Actions.starterValues);
                    Actions.maxWeight = 0;
                } catch (Exception e2) {
                    e.printStackTrace();
                    rc.disintegrate();
                }
            }
        }
    }
}
