package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class SetIndicatorDot extends Action {
    private final MapLocation dotLoc;
    final int red, green, blue;

    public SetIndicatorDot(MapLocation loc, int r, int g, int b) {
        dotLoc = loc;
        red = r;
        green = g;
        blue = b;
    }

    public boolean canRun() {
        return Globals.RC.onTheMap(dotLoc);
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.setIndicatorDot(dotLoc, red, green, blue);
        return true;
    }
}
