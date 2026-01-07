package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class BecomeRatKing extends Action {
    public boolean canRun() { return Globals.RC.canBecomeRatKing(); }
    protected void runImpl() throws GameActionException { 
        Globals.RC.becomeRatKing();
    }
}
