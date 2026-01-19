package ditalini.control.actions;

import battlecode.common.*;

import ditalini.control.*;
import ditalini.impl.*;
import ditalini.util.Debugger;
import ditalini.util.SymmetryManager;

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
        }
        expectedRound = Globals.RC.getRoundNum();
        Globals.kingLocations.reset();
        Globals.Senses.nearbyMapInfos.reset();
        Globals.Senses.nearbyRobotinfos.reset();
        Comms.readSqueaks();
        Globals.nearbyCheese.reset();

        removeDirt();

        return true;
    }

    private void removeDirt() {
        if (!Globals.RC.isActionReady()) {
            return;
        }
        MapLocation myLoc = Globals.RC.getLocation();
        MapLocation nextLoc = myLoc.add(Globals.RC.getDirection());
        if (!Globals.RC.canRemoveDirt(nextLoc))
            return;

        try {
            int count = 0;
            if (Globals.RC.canSenseLocation(nextLoc.add(Direction.NORTH))
                    && Globals.RC.senseMapInfo(nextLoc.add(Direction.NORTH)).isPassable())
                ++count;
            if (Globals.RC.canSenseLocation(nextLoc.add(Direction.SOUTH))
                    && Globals.RC.senseMapInfo(nextLoc.add(Direction.SOUTH)).isPassable())
                ++count;
            if (Globals.RC.canSenseLocation(nextLoc.add(Direction.EAST))
                    && Globals.RC.senseMapInfo(nextLoc.add(Direction.EAST)).isPassable())
                ++count;
            if (Globals.RC.canSenseLocation(nextLoc.add(Direction.WEST))
                    && Globals.RC.senseMapInfo(nextLoc.add(Direction.WEST)).isPassable())
                ++count;

            if ((count >= 2)) {
                Globals.RC.removeDirt(nextLoc);
            }
        } catch (Exception e) {
        }
    }
}
