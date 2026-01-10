package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;
import japaya_alpha.util.Debugger;

public final class BecomeRatKing extends Action {
    public boolean canRun() {
        return Globals.RC.canBecomeRatKing();
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.becomeRatKing();
        Debugger.info("Became a rat king");
        Globals.initRatKing();
        // Vision radius increases when we become a rat king
        Globals.resetNearbyMapInfos();
        Globals.resetNearbyRobots();
        Globals.resetEnemyRatKings();

        Globals.updateCheeseMineLocations();
        return true;
    }
}
