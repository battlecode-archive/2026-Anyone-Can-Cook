package carbonara.control.actions;

import battlecode.common.*;

import carbonara.control.*;
import carbonara.impl.*;
import carbonara.util.Debugger;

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
        Move.movedCenter = false;
        Turn.turnedFacingDir = false;
        if (Globals.RC.getType() == UnitType.RAT_KING) {
            Comms.heartbeat();
            // Kins should always try picking up cheese
            MapLocation loc = Globals.RC.getLocation();
            Direction[] dirs = Direction.allDirections();
            for (int i = dirs.length; --i >= 0;) {
                MapLocation cheeseLoc = loc.add(dirs[i]);
                if (Globals.RC.canPickUpCheese(cheeseLoc)) {
                    Globals.RC.pickUpCheese(cheeseLoc);
                }
            }
        }
        expectedRound = Globals.RC.getRoundNum();
        Globals.kingLocations.reset();
        Globals.Senses.nearbyMapInfos.reset();
        Globals.Senses.nearbyRobotinfos.reset();
        Comms.readSqueaks();
        Globals.nearbyCheese.reset();

        return true;
    }
}
