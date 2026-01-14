package bolognese.control.actions;

import alfredo.util.SymmetryManager;
import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;
import bolognese.util.Debugger;

public final class Move extends Action {

    public static final Move MOVE_N = new Move(Direction.NORTH);
    public static final Move MOVE_NE = new Move(Direction.NORTHEAST);
    public static final Move MOVE_E = new Move(Direction.EAST);
    public static final Move MOVE_SE = new Move(Direction.SOUTHEAST);
    public static final Move MOVE_S = new Move(Direction.SOUTH);
    public static final Move MOVE_SW = new Move(Direction.SOUTHWEST);
    public static final Move MOVE_W = new Move(Direction.WEST);
    public static final Move MOVE_NW = new Move(Direction.NORTHWEST);
    public static final Move MOVE_C = new Move(Direction.CENTER);

    public static Move get(Direction dir) {
        return switch (dir) {
            case NORTH -> MOVE_N;
            case NORTHEAST -> MOVE_NE;
            case EAST -> MOVE_E;
            case SOUTHEAST -> MOVE_SE;
            case SOUTH -> MOVE_S;
            case SOUTHWEST -> MOVE_SW;
            case WEST -> MOVE_W;
            case NORTHWEST -> MOVE_NW;
            case CENTER -> MOVE_C;
        };
    }

    private final Direction goalDir;

    public Move(Direction dir) {
        goalDir = dir;
    }

    public boolean canRun() {
        // TODO: Take this out eventually, just for debugging
        if (goalDir.equals(Direction.CENTER)) {
            Debugger.error("Tried to move to the center");
        }
        return !goalDir.equals(Direction.CENTER) && Globals.RC.canMove(goalDir);
    }

    public boolean runUnchecked() throws GameActionException {
        if (Globals.RC.getDirection() != goalDir) {
            Globals.RC.turn(goalDir);
            //TODO: consider run a round of sensing between turning and moving (maybe senses 1-2 extra tiles)
        }
        if(goalDir==Direction.CENTER){
            return true;
        }
        Globals.RC.moveForward();
        Globals.resetNearbyMapInfos();
        Globals.resetNearbyCheese();
        Globals.resetEnemyRatKings();
        Globals.resetNearbyRobots();
        Globals.resetCats();

        // TODO: skip this call once we are out of rush-mode
        SymmetryManager.checkSym();

        Globals.updateCheeseMineLocations();
        if (Globals.RC.getType() == UnitType.RAT_KING) {
            Comms.updateKingLocation();
        }
        return true;
    }
}
