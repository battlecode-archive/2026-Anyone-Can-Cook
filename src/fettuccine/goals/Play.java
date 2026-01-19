package fettuccine.goals;

import fettuccine.*;

public class Play {
    public static void evaluate(int weight) {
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
