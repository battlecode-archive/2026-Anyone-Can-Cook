package fettuccine.goals;

import fettuccine.*;

public class RatKing {
    public static void evaluate(int weight) {
        if (Globals.getCurrentNumRats() < 16) {
            SpawnRat.evaluate(weight);
        }
    }
}
