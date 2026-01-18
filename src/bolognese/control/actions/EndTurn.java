package bolognese.control.actions;

import battlecode.common.*;

import bolognese.control.*;
import bolognese.impl.*;
import bolognese.util.Debugger;

public final class EndTurn extends Action {

    public static final EndTurn END_TURN = new EndTurn();

    public int expectedRound;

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
        if (Globals.RC.isBeingCarried()) {
            Comms.squeakBeingCarried(1, 1);
        }
        if (Globals.RC.getCarrying() != null) {
            Comms.squeakCarrying(1, 1);
        }
        Clock.yield();
        expectedRound = Globals.RC.getRoundNum();
        boolean isBeingCarried = Globals.RC.isBeingCarried();
        Move.movedCenter = false;
        Turn.turnedFacingDir = false;
        if (Globals.RC.getType() == UnitType.RAT_KING) {
            Comms.heartbeat();
        }
        Comms.updateSpawnedAfterMe();
        Globals.kingLocations.reset();
        Globals.Senses.nearbyMapInfos.reset();
        Globals.Senses.nearbyRobotinfos.reset();
        Comms.readSqueaks();
        Globals.nearbyCheese.reset();

        return true;
    }
}
