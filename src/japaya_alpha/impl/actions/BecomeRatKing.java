package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class BecomeRatKing extends Action {
    public boolean canRun() {
        return Globals.RC.canBecomeRatKing();
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.becomeRatKing();
        Globals.initRatKing();
        return true;
    }
}
