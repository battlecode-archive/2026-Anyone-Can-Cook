package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class Turn extends Action {
    private final Direction turnDir;

    public Turn(Direction dir) {
        turnDir = dir;
    }

    public boolean canRun() { return Globals.RC.canTurn(); }
    protected void runImpl() throws GameActionException { 
        Globals.RC.turn(turnDir);
    }
}

