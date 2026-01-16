package bolognese.control.actions;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;
import bolognese.util.Debugger;

public final class EndTurn extends Action {

    public static final EndTurn END_TURN = new EndTurn();

    public static int expectedRound;

    public boolean canRun() {
        return true;
    }

    public boolean runUnchecked() throws GameActionException {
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
        Globals.kingLocations.reset();
        Globals.Senses.nearbyMapInfos.reset();
        Globals.Senses.nearbyRobotinfos.reset();
        Globals.nearbyCheese.reset();
        Globals.enemyRatKings.reset();
        Globals.enemyCats.reset();

        Comms.readSqueaks();
        return true;
    }
}
