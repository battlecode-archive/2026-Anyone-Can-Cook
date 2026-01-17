package bolognese.control.actions;

import alfredo.util.SymmetryManager;
import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;
import bolognese.util.Debugger;

public final class Turn extends Action {

    public static final Turn TURN_N = new Turn(Direction.NORTH);
    public static final Turn TURN_NE = new Turn(Direction.NORTHEAST);
    public static final Turn TURN_E = new Turn(Direction.EAST);
    public static final Turn TURN_SE = new Turn(Direction.SOUTHEAST);
    public static final Turn TURN_S = new Turn(Direction.SOUTH);
    public static final Turn TURN_SW = new Turn(Direction.SOUTHWEST);
    public static final Turn TURN_W = new Turn(Direction.WEST);
    public static final Turn TURN_NW = new Turn(Direction.NORTHWEST);
    public static final Turn TURN_C = new Turn(Direction.CENTER);

    public static Turn get(Direction dir) {
        return switch (dir) {
            case NORTH -> TURN_N;
            case NORTHEAST -> TURN_NE;
            case EAST -> TURN_E;
            case SOUTHEAST -> TURN_SE;
            case SOUTH -> TURN_S;
            case SOUTHWEST -> TURN_SW;
            case WEST -> TURN_W;
            case NORTHWEST -> TURN_NW;
            case CENTER -> TURN_C;
        };
    }

    private final Direction turnDir;

    public static boolean turnedFacingDir = false;

    public Turn(Direction dir) {
        turnDir = dir;
    }

    public static boolean canTurn() {
        return !turnedFacingDir && Globals.RC.canTurn();
    }

    public boolean canRun() {
        return !turnedFacingDir && Globals.RC.canTurn(turnDir);
    }

    public boolean runUnchecked() throws GameActionException {
        // Its a no-op if we are already facing the direction, save recalculating
        // globals
        Debugger.appendDebugString("attempting to turn "+turnDir +" vs current dir "+Globals.RC.getDirection());
        if (Globals.RC.getDirection() == turnDir) {
            turnedFacingDir = true;
            return true;
        }
        Debugger.appendDebugString("hits the turn command");
        Globals.RC.turn(turnDir);
        Globals.Senses.nearbyMapInfos.reset();
        Globals.Senses.nearbyRobotinfos.reset();
        Globals.nearbyCheese.reset();

        // TODO: skip this call once we are out of rush-mode
        SymmetryManager.getSym();

        Globals.updateCheeseMineLocations();
        return true;
    }

    @Override
    protected String paramString() {
        return turnDir.toString();
    }
}
