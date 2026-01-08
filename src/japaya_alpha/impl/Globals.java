package japaya_alpha.impl;

import battlecode.common.*;

import japaya_alpha.impl.actions.*;
import japaya_alpha.util.FastSpatialStorage;

// This class must be initialized with all members before anything else is run. 
// All members should be up to date at all times, or exceptions should be noted
public final class Globals {

    // Stateless Goals / Actions
    public static Disintegrate disintegrate = new Disintegrate();
    public static EndTurn endTurn = new EndTurn();

    // Useful global constant objects
    public static RobotController RC;
    public static int ID;

    public static java.util.Random RANDOM;

    public static int MAP_WIDTH;
    public static int MAP_HEIGHT;

    // Useful action-maintained objects

    public static double confidence = 0.5; // A double that represents how confident we are that our known gamestate accurately reflects the complete gamestate

    public static int totalKings; // NOTE: Includes dead kings

    public static int deadKings; // This may be an underestimate if not noticed yet

    private static FastSpatialStorage kingLocations; // Lazy loaded on request

    public static void resetKingLocations() {
        kingLocations = null;
    }

    public static FastSpatialStorage getKingLocations() throws GameActionException {
        if (kingLocations == null) {
            kingLocations = Comms.getKings();
        }
        return kingLocations;
    }

    public static void init(RobotController rc) throws GameActionException {
        RC = rc;
        ID = RC.getID();

        RANDOM = new java.util.Random();
        RANDOM.setSeed(ID);

        MAP_WIDTH = RC.getMapWidth();
        MAP_HEIGHT = RC.getMapHeight();

        totalKings = Comms.getTotalNumKings();
        deadKings = Comms.getNumDeadKings();

        switch (RC.getType()) {
            case RAT_KING:
                initRatKing();
            case BABY_RAT:
                initBabyRat();
            default:
                // We shouldn't be a cat?
        }
    }

    // Rat king only globals

    public static int RAT_KING_INDEX;

    public static void initRatKing() throws GameActionException {
        RAT_KING_INDEX = Comms.getKingIndex();
    }

    // Baby rat only globals

    public static void initBabyRat() {

    }
}
