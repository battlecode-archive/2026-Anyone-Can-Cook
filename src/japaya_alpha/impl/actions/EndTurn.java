package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;
import japaya_alpha.util.Debugger;

public final class EndTurn extends Action {

    public static int expectedRound;

    public boolean canRun() {
        return true;
    }

    protected boolean runImpl() throws GameActionException {
        if (expectedRound != Globals.RC.getRoundNum()) {
            Debugger.error("Bytecode Overflow");
        } else if (Clock.getBytecodesLeft() < 5000) {
            Debugger.warn("Close to bytecode limit: " + Clock.getBytecodeNum() + "/"
                    + (Clock.getBytecodeNum() + Clock.getBytecodesLeft()));
        }
        if (Globals.RC.getType() == UnitType.RAT_KING) {
            Comms.flushCache();
            Clock.yield();
            Comms.heartbeat();
        } else {
            Clock.yield();
        }
        expectedRound = Globals.RC.getRoundNum();

        Globals.resetKingLocations();
        Globals.resetNearbyMapInfos();
        Globals.resetNearbyRobots();
        Globals.resetNearbyCheese();
        Globals.resetEnemyRatKings();
        return true;
    }
}
