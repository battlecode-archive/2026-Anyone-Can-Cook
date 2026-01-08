package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class EndTurn extends Action {
    public boolean canRun() {
        return true;
    }

    protected boolean runImpl() throws GameActionException {
        Clock.yield();

        Globals.totalKings = Comms.getTotalNumKings();
        Globals.deadKings = Comms.getNumDeadKings();
        Globals.resetKingLocations();
        if (Globals.RC.getType() == UnitType.RAT_KING) {
            Comms.updateKingLocation();
        }
        return true;
    }
}
