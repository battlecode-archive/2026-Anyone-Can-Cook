package fettuccine.goals;

import battlecode.common.*;

import fettuccine.*;

public class RatKing {
    public static void evaluate(int weight) throws GameActionException {
        if (Globals.getCurrentNumRats() < 16 || Globals.nearbyEnemies.get().getNum() != 0) {
            SpawnRat.evaluate(weight);
        }
    }
}
