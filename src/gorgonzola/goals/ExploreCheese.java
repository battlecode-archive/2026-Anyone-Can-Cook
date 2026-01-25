package gorgonzola.goals;

import battlecode.common.*;
import gorgonzola.*;
import gorgonzola.util.FastMath;

public class ExploreCheese {
    public static MapLocation exploreLoc = null;
    public static int exploreRoundStart = 0;

    public static void evaluate(int weight) throws GameActionException {
        // Reset explore loc if we make it to the location, or we hit 60 rounds without
        // reaching the location (to prevent locking up)
        if (exploreLoc == null || Globals.RC.getRoundNum() - exploreRoundStart > 60
                || Globals.RC.getLocation().distanceSquaredTo(exploreLoc) < 5) {
            exploreLoc = new MapLocation(FastMath.nextIntBounded(Globals.RC.getMapWidth()),
                    FastMath.nextIntBounded(Globals.RC.getMapHeight()));
            exploreRoundStart = Globals.RC.getRoundNum();
        }
        // Look for visible cheese
        if (Actions.canMove()) {
            boolean cheeseFound = false;
            MapInfo[] mapInfos = Globals.nearbyMapInfos.get();
            for (int i = mapInfos.length; --i >= 0;) {
                MapInfo info = mapInfos[i];
                int cheese = info.getCheeseAmount();
                if (cheese > 0) {
                    Actions.pushAction((char) weight, Actions.ID.BUGNAV_MOVE, info.getMapLocation());
                    return;
                }
            }
            Actions.pushAction((char) weight, Actions.ID.BUGNAV_MOVE, exploreLoc);
        }
        Globals.RC.setIndicatorString("[EXPLORE CHEESE] Moving to random location " + exploreLoc);
    }

    public static MapLocation getTarget() throws GameActionException {
        if (FastMath.rand256() <= 25) {
            MapLocation loc = Globals.mines.get().getUnclaimed();
            if (loc != null) {
                return loc;
            }
        }
        return new MapLocation(FastMath.nextIntBounded(Globals.RC.getMapWidth()),
                FastMath.nextIntBounded(Globals.RC.getMapHeight()));
    }
}
