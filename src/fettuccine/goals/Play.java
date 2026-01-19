package fettuccine.goals;

import battlecode.common.Clock;
import battlecode.common.GameActionException;

import fettuccine.*;

public class Play {
    public static void evaluate(int weight) throws GameActionException {
        switch (Globals.RC.getType()) {
            case RAT_KING:
                RatKing.evaluate(weight);
                return;
            case BABY_RAT:
                BabyRat.evaluate(weight);
                return;
            default:
                throw new RuntimeException("Somehow we are a cat");
        }
    }
}
