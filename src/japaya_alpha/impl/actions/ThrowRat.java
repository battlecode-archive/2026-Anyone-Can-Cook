package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class ThrowRat extends Action {
    public boolean canRun() {
        return Globals.RC.canThrowRat();
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.throwRat();
        return true;
    }
}
