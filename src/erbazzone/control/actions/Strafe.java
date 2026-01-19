package erbazzone.control.actions;

import erbazzone.util.DirDirToIntMap;
import erbazzone.util.SymmetryManager;
import battlecode.common.*;
import ditalini.util.Debugger;
import erbazzone.control.*;
import erbazzone.impl.*;

public class Strafe extends Action {

    private static final DirDirToIntMap strafeIndices = new DirDirToIntMap();

    public static Strafe get(Direction move, Direction turn) {
        int id = strafeIndices.get(move, turn);
        if (id == -1) {
            Strafe strafe = new Strafe(move, turn);
            id = strafeIndices.put(move, turn, strafe.ID);
            return strafe;
        }
        return (Strafe) Node.Pool.get(id);
    }

    public final Direction moveDir;
    public final Direction turnDir;

    public Strafe(Direction dir1, Direction dir2) {
        moveDir = dir1;
        turnDir = dir2;
    }

    @Override
    public boolean canRun() {
        return Move.canMove() && Globals.RC.canMove(moveDir) && (moveDir == turnDir || Globals.RC.canTurn(turnDir));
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

        if (!turnBefore && Turn.get(turnDir).canRun()) {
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
