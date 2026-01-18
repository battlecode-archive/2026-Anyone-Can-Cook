package erbazzone.control.actions;

import battlecode.common.*;

import erbazzone.control.*;
import erbazzone.impl.*;
import erbazzone.util.Debugger;

public final class BecomeRatKing extends Action {

    public static final BecomeRatKing BECOME_RAT_KING = new BecomeRatKing();

    public boolean canRun() {
        return Globals.RC.canBecomeRatKing();
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.becomeRatKing();
        Debugger.info("Became a rat king");
        Globals.initRatKing();
        // Vision radius increases when we become a rat king
        Globals.Senses.nearbyMapInfos.reset();
        Globals.Senses.nearbyRobotinfos.reset();

        Globals.updateCheeseMineLocations();
        return true;
    }

}
