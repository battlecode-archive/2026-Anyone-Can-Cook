package erbazzone.control.actions;

import erbazzone.util.SymmetryManager;
import battlecode.common.*;

import erbazzone.control.*;
import erbazzone.impl.*;

public class Strafe extends Action {
    public static final Strafe STRAFE_N_N = new Strafe(Direction.NORTH, Direction.NORTH);
    public static final Strafe STRAFE_N_NE = new Strafe(Direction.NORTH, Direction.NORTHEAST);
    public static final Strafe STRAFE_N_E = new Strafe(Direction.NORTH, Direction.EAST);
    public static final Strafe STRAFE_N_SE = new Strafe(Direction.NORTH, Direction.SOUTHEAST);
    public static final Strafe STRAFE_N_S = new Strafe(Direction.NORTH, Direction.SOUTH);
    public static final Strafe STRAFE_N_SW = new Strafe(Direction.NORTH, Direction.SOUTHWEST);
    public static final Strafe STRAFE_N_W = new Strafe(Direction.NORTH, Direction.WEST);
    public static final Strafe STRAFE_N_NW = new Strafe(Direction.NORTH, Direction.NORTHWEST);
    public static final Strafe STRAFE_NE_N = new Strafe(Direction.NORTHEAST, Direction.NORTH);
    public static final Strafe STRAFE_NE_NE = new Strafe(Direction.NORTHEAST, Direction.NORTHEAST);
    public static final Strafe STRAFE_NE_E = new Strafe(Direction.NORTHEAST, Direction.EAST);
    public static final Strafe STRAFE_NE_SE = new Strafe(Direction.NORTHEAST, Direction.SOUTHEAST);
    public static final Strafe STRAFE_NE_S = new Strafe(Direction.NORTHEAST, Direction.SOUTH);
    public static final Strafe STRAFE_NE_SW = new Strafe(Direction.NORTHEAST, Direction.SOUTHWEST);
    public static final Strafe STRAFE_NE_W = new Strafe(Direction.NORTHEAST, Direction.WEST);
    public static final Strafe STRAFE_NE_NW = new Strafe(Direction.NORTHEAST, Direction.NORTHWEST);
    public static final Strafe STRAFE_E_N = new Strafe(Direction.EAST, Direction.NORTH);
    public static final Strafe STRAFE_E_NE = new Strafe(Direction.EAST, Direction.NORTHEAST);
    public static final Strafe STRAFE_E_E = new Strafe(Direction.EAST, Direction.EAST);
    public static final Strafe STRAFE_E_SE = new Strafe(Direction.EAST, Direction.SOUTHEAST);
    public static final Strafe STRAFE_E_S = new Strafe(Direction.EAST, Direction.SOUTH);
    public static final Strafe STRAFE_E_SW = new Strafe(Direction.EAST, Direction.SOUTHWEST);
    public static final Strafe STRAFE_E_W = new Strafe(Direction.EAST, Direction.WEST);
    public static final Strafe STRAFE_E_NW = new Strafe(Direction.EAST, Direction.NORTHWEST);
    public static final Strafe STRAFE_SE_N = new Strafe(Direction.SOUTHEAST, Direction.NORTH);
    public static final Strafe STRAFE_SE_NE = new Strafe(Direction.SOUTHEAST, Direction.NORTHEAST);
    public static final Strafe STRAFE_SE_E = new Strafe(Direction.SOUTHEAST, Direction.EAST);
    public static final Strafe STRAFE_SE_SE = new Strafe(Direction.SOUTHEAST, Direction.SOUTHEAST);
    public static final Strafe STRAFE_SE_S = new Strafe(Direction.SOUTHEAST, Direction.SOUTH);
    public static final Strafe STRAFE_SE_SW = new Strafe(Direction.SOUTHEAST, Direction.SOUTHWEST);
    public static final Strafe STRAFE_SE_W = new Strafe(Direction.SOUTHEAST, Direction.WEST);
    public static final Strafe STRAFE_SE_NW = new Strafe(Direction.SOUTHEAST, Direction.NORTHWEST);
    public static final Strafe STRAFE_S_N = new Strafe(Direction.SOUTH, Direction.NORTH);
    public static final Strafe STRAFE_S_NE = new Strafe(Direction.SOUTH, Direction.NORTHEAST);
    public static final Strafe STRAFE_S_E = new Strafe(Direction.SOUTH, Direction.EAST);
    public static final Strafe STRAFE_S_SE = new Strafe(Direction.SOUTH, Direction.SOUTHEAST);
    public static final Strafe STRAFE_S_S = new Strafe(Direction.SOUTH, Direction.SOUTH);
    public static final Strafe STRAFE_S_SW = new Strafe(Direction.SOUTH, Direction.SOUTHWEST);
    public static final Strafe STRAFE_S_W = new Strafe(Direction.SOUTH, Direction.WEST);
    public static final Strafe STRAFE_S_NW = new Strafe(Direction.SOUTH, Direction.NORTHWEST);
    public static final Strafe STRAFE_SW_N = new Strafe(Direction.SOUTHWEST, Direction.NORTH);
    public static final Strafe STRAFE_SW_NE = new Strafe(Direction.SOUTHWEST, Direction.NORTHEAST);
    public static final Strafe STRAFE_SW_E = new Strafe(Direction.SOUTHWEST, Direction.EAST);
    public static final Strafe STRAFE_SW_SE = new Strafe(Direction.SOUTHWEST, Direction.SOUTHEAST);
    public static final Strafe STRAFE_SW_S = new Strafe(Direction.SOUTHWEST, Direction.SOUTH);
    public static final Strafe STRAFE_SW_SW = new Strafe(Direction.SOUTHWEST, Direction.SOUTHWEST);
    public static final Strafe STRAFE_SW_W = new Strafe(Direction.SOUTHWEST, Direction.WEST);
    public static final Strafe STRAFE_SW_NW = new Strafe(Direction.SOUTHWEST, Direction.NORTHWEST);
    public static final Strafe STRAFE_W_N = new Strafe(Direction.WEST, Direction.NORTH);
    public static final Strafe STRAFE_W_NE = new Strafe(Direction.WEST, Direction.NORTHEAST);
    public static final Strafe STRAFE_W_E = new Strafe(Direction.WEST, Direction.EAST);
    public static final Strafe STRAFE_W_SE = new Strafe(Direction.WEST, Direction.SOUTHEAST);
    public static final Strafe STRAFE_W_S = new Strafe(Direction.WEST, Direction.SOUTH);
    public static final Strafe STRAFE_W_SW = new Strafe(Direction.WEST, Direction.SOUTHWEST);
    public static final Strafe STRAFE_W_W = new Strafe(Direction.WEST, Direction.WEST);
    public static final Strafe STRAFE_W_NW = new Strafe(Direction.WEST, Direction.NORTHWEST);
    public static final Strafe STRAFE_NW_N = new Strafe(Direction.NORTHWEST, Direction.NORTH);
    public static final Strafe STRAFE_NW_NE = new Strafe(Direction.NORTHWEST, Direction.NORTHEAST);
    public static final Strafe STRAFE_NW_E = new Strafe(Direction.NORTHWEST, Direction.EAST);
    public static final Strafe STRAFE_NW_SE = new Strafe(Direction.NORTHWEST, Direction.SOUTHEAST);
    public static final Strafe STRAFE_NW_S = new Strafe(Direction.NORTHWEST, Direction.SOUTH);
    public static final Strafe STRAFE_NW_SW = new Strafe(Direction.NORTHWEST, Direction.SOUTHWEST);
    public static final Strafe STRAFE_NW_W = new Strafe(Direction.NORTHWEST, Direction.WEST);
    public static final Strafe STRAFE_NW_NW = new Strafe(Direction.NORTHWEST, Direction.NORTHWEST);

    /*
     * // Fuck this I'm not doing this
     * public static final Strafe[] STRAFES = new Strafe[] {
     * STRAFE_N_N, STRAFE_N_NE, STRAFE_N_E, STRAFE_N_SE, STRAFE_N_S, STRAFE_N_SW,
     * STRAFE_N_W, STRAFE_N_NW,
     * STRAFE_NE_N, STRAFE_NE_NE, STRAFE_NE_E, STRAFE_NE_SE, STRAFE_NE_S,
     * STRAFE_NE_SW, STRAFE_NE_W, STRAFE_NE_NW,
     * STRAFE_E_N, STRAFE_E_NE, STRAFE_E_E, STRAFE_E_SE, STRAFE_E_S, STRAFE_E_SW,
     * STRAFE_E_W, STRAFE_E_NW,
     * STRAFE_SE_N, STRAFE_SE_NE, STRAFE_SE_E, STRAFE_SE_SE, STRAFE_SE_S,
     * STRAFE_SE_SW, STRAFE_SE_W, STRAFE_SE_NW,
     * STRAFE_N_N, STRAFE_N_NE, STRAFE_N_E, STRAFE_N_SE, STRAFE_N_S, STRAFE_N_SW,
     * STRAFE_N_W, STRAFE_N_NW,
     * STRAFE_N_N, STRAFE_N_NE, STRAFE_N_E, STRAFE_N_SE, STRAFE_N_S, STRAFE_N_SW,
     * STRAFE_N_W, STRAFE_N_NW,
     * STRAFE_N_N, STRAFE_N_NE, STRAFE_N_E, STRAFE_N_SE, STRAFE_N_S, STRAFE_N_SW,
     * STRAFE_N_W, STRAFE_N_NW,
     * STRAFE_N_N, STRAFE_N_NE, STRAFE_N_E, STRAFE_N_SE, STRAFE_N_S, STRAFE_N_SW,
     * STRAFE_N_W, STRAFE_N_NW,
     * };
     */

    public static Strafe get(Direction moveDir, Direction turnDir) {
        return switch (moveDir) {
            case NORTH:
                yield switch (turnDir) {
                    case NORTH -> STRAFE_N_N;
                    case NORTHEAST -> STRAFE_N_NE;
                    case EAST -> STRAFE_N_E;
                    case SOUTHEAST -> STRAFE_N_SE;
                    case SOUTH -> STRAFE_N_S;
                    case SOUTHWEST -> STRAFE_N_SW;
                    case WEST -> STRAFE_N_W;
                    case NORTHWEST -> STRAFE_N_NW;
                    case CENTER -> null;
                }
                break;
            case NORTHEAST:
                yield switch (turnDir) {
                    case NORTH -> STRAFE_NE_N;
                    case NORTHEAST -> STRAFE_NE_NE;
                    case EAST -> STRAFE_NE_E;
                    case SOUTHEAST -> STRAFE_NE_SE;
                    case SOUTH -> STRAFE_NE_S;
                    case SOUTHWEST -> STRAFE_NE_SW;
                    case WEST -> STRAFE_NE_W;
                    case NORTHWEST -> STRAFE_NE_NW;
                    case CENTER -> null;
                }
                break;
            case EAST:
                yield switch (turnDir) {
                    case NORTH -> STRAFE_E_N;
                    case NORTHEAST -> STRAFE_E_NE;
                    case EAST -> STRAFE_E_E;
                    case SOUTHEAST -> STRAFE_E_SE;
                    case SOUTH -> STRAFE_E_S;
                    case SOUTHWEST -> STRAFE_E_SW;
                    case WEST -> STRAFE_E_W;
                    case NORTHWEST -> STRAFE_E_NW;
                    case CENTER -> null;
                }
                break;
            case SOUTHEAST:
                yield switch (turnDir) {
                    case NORTH -> STRAFE_SE_N;
                    case NORTHEAST -> STRAFE_SE_NE;
                    case EAST -> STRAFE_SE_E;
                    case SOUTHEAST -> STRAFE_SE_SE;
                    case SOUTH -> STRAFE_SE_S;
                    case SOUTHWEST -> STRAFE_SE_SW;
                    case WEST -> STRAFE_SE_W;
                    case NORTHWEST -> STRAFE_SE_NW;
                    case CENTER -> null;
                }
                break;
            case SOUTH:
                yield switch (turnDir) {
                    case NORTH -> STRAFE_S_N;
                    case NORTHEAST -> STRAFE_S_NE;
                    case EAST -> STRAFE_S_E;
                    case SOUTHEAST -> STRAFE_S_SE;
                    case SOUTH -> STRAFE_S_S;
                    case SOUTHWEST -> STRAFE_S_SW;
                    case WEST -> STRAFE_S_W;
                    case NORTHWEST -> STRAFE_S_NW;
                    case CENTER -> null;
                }
                break;
            case SOUTHWEST:
                yield switch (turnDir) {
                    case NORTH -> STRAFE_SW_N;
                    case NORTHEAST -> STRAFE_SW_NE;
                    case EAST -> STRAFE_SW_E;
                    case SOUTHEAST -> STRAFE_SW_SE;
                    case SOUTH -> STRAFE_SW_S;
                    case SOUTHWEST -> STRAFE_SW_SW;
                    case WEST -> STRAFE_SW_W;
                    case NORTHWEST -> STRAFE_SW_NW;
                    case CENTER -> null;
                }
                break;
            case WEST:
                yield switch (turnDir) {
                    case NORTH -> STRAFE_W_N;
                    case NORTHEAST -> STRAFE_W_NE;
                    case EAST -> STRAFE_W_E;
                    case SOUTHEAST -> STRAFE_W_SE;
                    case SOUTH -> STRAFE_W_S;
                    case SOUTHWEST -> STRAFE_W_SW;
                    case WEST -> STRAFE_W_W;
                    case NORTHWEST -> STRAFE_W_NW;
                    case CENTER -> null;
                }
                break;
            case NORTHWEST:
                yield switch (turnDir) {
                    case NORTH -> STRAFE_NW_N;
                    case NORTHEAST -> STRAFE_NW_NE;
                    case EAST -> STRAFE_NW_E;
                    case SOUTHEAST -> STRAFE_NW_SE;
                    case SOUTH -> STRAFE_NW_S;
                    case SOUTHWEST -> STRAFE_NW_SW;
                    case WEST -> STRAFE_NW_W;
                    case NORTHWEST -> STRAFE_NW_NW;
                    case CENTER -> null;
                }
                break;
            case CENTER -> null;
        };
    }

    public final Direction moveDir;
    public final Direction turnDir;

    public Move(Direction dir1, Direction dir2) {
        moveDir = dir1;
        turnDir = dir2;
    }

    @Override
    public boolean canRun() {
        return !Move.canMove && Globals.RC.canMove(moveDir) && (moveDir == turnDir || Globals.RC.canTurn(turnDir));
    }

    @Override
    public boolean runUnchecked() throws GameActionException {
        boolean turnBefore = false;
        // If we are already facing our moveDir, we can move first and then turn
        if (Globals.RC.getDirection() != moveDir && Turn.get(turnDir).canRun()) {
            Globals.RC.turn(turnDir);
            turnBefore = true;
        }

        Globals.RC.move(moveDir);

        if(!turnBefore && Turn.get(turnDir).canRun()){
            Globals.RC.turn(turnDir);
        }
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

}
