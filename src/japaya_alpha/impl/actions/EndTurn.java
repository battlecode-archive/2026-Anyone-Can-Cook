package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class EndTurn extends Action {
    public boolean canRun() {
        return true;
    }

    protected boolean runImpl() throws GameActionException {
        if (Globals.RC.getType() == UnitType.RAT_KING) {
            Comms.flushCache();
            Clock.yield();
            Comms.heartbeat();
        } else {
            Clock.yield();
        }

        Globals.resetKingLocations();
        Globals.resetNearbyMapInfos();
        Globals.resetNearbyRobots();
        Globals.resetNearbyCheese();
        Globals.resetEnemyRatKings();
        return true;
    }
}
