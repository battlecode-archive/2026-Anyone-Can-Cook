package alfredo.impl.actions;

import battlecode.common.*;

import alfredo.goals.*;
import alfredo.impl.*;
import alfredo.util.Debugger;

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
        Comms.flushCache();
        Clock.yield();
        if (Globals.RC.getType() == UnitType.RAT_KING) {
            Comms.heartbeat();
        }
        expectedRound = Globals.RC.getRoundNum();

        Globals.resetKingLocations();
        Globals.resetNearbyMapInfos();
        Globals.resetNearbyRobots();
        Globals.resetNearbyCheese();
        Globals.resetEnemyRatKings();
        Comms.readSqueaks();
        return true;
    }
}
