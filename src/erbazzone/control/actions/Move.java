package erbazzone.control.actions;

import erbazzone.util.SymmetryManager;
import battlecode.common.*;

import erbazzone.control.*;
import erbazzone.impl.*;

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

    public static final Move[] MOVES = new Move[] {
            MOVE_N, MOVE_NE, MOVE_E, MOVE_SE, MOVE_S, MOVE_SW, MOVE_W, MOVE_NW, MOVE_C
    };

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

    public final Direction goalDir;

    public static boolean movedCenter = false;

    public Move(Direction dir) {
        goalDir = dir;
    }

    public static boolean canMove() {
        return !movedCenter && Globals.RC.isMovementReady();
    }

    public boolean canRun() {
        return !movedCenter && Globals.RC.canMove(goalDir);
    }

    public boolean runUnchecked() throws GameActionException {
        if (goalDir == Direction.CENTER) {
            movedCenter = true;
            return true;
        }
        if (Globals.RC.getDirection() != goalDir && Turn.get(goalDir).canRun()) {
            Globals.RC.turn(goalDir);
            // TODO: consider run a round of sensing between turning and moving (maybe
            // senses 1-2 extra tiles)
        }

        Globals.RC.move(goalDir);
        Globals.Senses.nearbyMapInfos.reset();
        Globals.Senses.nearbyRobotinfos.reset();
        Globals.nearbyCheese.reset();

        // TODO: skip this call once we are out of rush-mode
        SymmetryManager.checkSym();

        Globals.updateCheeseMineLocations();
        if (Globals.RC.getType() == UnitType.RAT_KING) {
            Comms.updateKingLocation();
        }
        return true;
    }

    @Override
    protected String paramString() {
        return goalDir.toString();
    }
}
