package fettuccine.goals;

import battlecode.common.*;
import ditalini.util.SymmetryManager;
import fettuccine.*;

public class Rush {

    private static int numCheeseMines = 0;

    public static void evaluate(int weight, MapLocation target) throws GameActionException {
        // First check if we have found multiple cheese mines
        int newNumCheeseMines = Globals.mines.get().size;
        if(newNumCheeseMines>numCheeseMines){
            // Logic for sending a messenger rat home

        }

        // Then check for a good choke point
        if(SymmetryManager.getSym()!=0 /*&& we find a lot of walls */){
            // Logic for sending a messenger rat home
        }
        

        // If we moved, check if we need to update our target
        BugNavGoal.evaluate(weight, target);
    }
}
