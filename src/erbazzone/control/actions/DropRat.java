package erbazzone.control.actions;

import battlecode.common.*;

import erbazzone.control.*;
import erbazzone.impl.*;

public final class DropRat extends Action {

    public static final DropRat DROP_RAT_N = new DropRat(Direction.NORTH);
    public static final DropRat DROP_RAT_NE = new DropRat(Direction.NORTHEAST);
    public static final DropRat DROP_RAT_E = new DropRat(Direction.EAST);
    public static final DropRat DROP_RAT_SE = new DropRat(Direction.SOUTHEAST);
    public static final DropRat DROP_RAT_S = new DropRat(Direction.SOUTH);
    public static final DropRat DROP_RAT_SW = new DropRat(Direction.SOUTHWEST);
    public static final DropRat DROP_RAT_W = new DropRat(Direction.WEST);
    public static final DropRat DROP_RAT_NW = new DropRat(Direction.NORTHWEST);
    public static final DropRat DROP_RAT_C = new DropRat(Direction.CENTER);

    public static DropRat get(Direction dir) {
        return switch (dir) {
            case NORTH -> DROP_RAT_N;
            case NORTHEAST -> DROP_RAT_NE;
            case EAST -> DROP_RAT_E;
            case SOUTHEAST -> DROP_RAT_SE;
            case SOUTH -> DROP_RAT_S;
            case SOUTHWEST -> DROP_RAT_SW;
            case WEST -> DROP_RAT_W;
            case NORTHWEST -> DROP_RAT_NW;
            case CENTER -> DROP_RAT_C;
        };
    }

    private final Direction dropDir;

    public DropRat(Direction dir) {
        dropDir = dir;
    }

    public boolean canRun() {
        return Globals.RC.canDropRat(dropDir);
    }

    public boolean runUnchecked() throws GameActionException {
        Globals.RC.dropRat(dropDir);
        // This is one of two times a different robot can move during our turn (throwing
        // is other).
        //
        // Carried robots are not included in nearby robots, so we need to add one more
        Globals.Senses.nearbyRobotinfos.reset();
        CarryRat.GRAB_ROUND=-1;
        return true;
    }

    @Override
    protected String paramString() {
        return dropDir.toString();
    }
}
