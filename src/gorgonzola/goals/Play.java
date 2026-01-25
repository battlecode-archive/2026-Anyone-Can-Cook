package gorgonzola.goals;

import battlecode.common.GameActionException;

import gorgonzola.*;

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
