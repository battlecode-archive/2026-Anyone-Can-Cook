package fettuccine;

import battlecode.common.*;

import fettuccine.data.*;
import fettuccine.util.*;

public final class Globals {

    public static RobotController RC;

    public static BugNav BUG_NAV;

    public static LazyLoaded<MapInfo[]> nearbyMapInfos = new LazyLoaded<MapInfo[]>() {
        protected MapInfo[] reload() {
            return RC.senseNearbyMapInfos();
        }
    };

    public static LazyLoaded<MapInfo[]> nearbyRobotInfos = new LazyLoaded<MapInfo[]>() {
        protected MapInfo[] reload() {
            return RC.senseNearbyMapInfos();
        }
    };

    public static void init(RobotController rc) {
        RC = rc;

        BUG_NAV = new BugNav();

        SymmetryManager.setBase(RC.getLocation());
    }
}
