package fettuccine;

import battlecode.common.*;

import fettuccine.data.*;

public final class Globals {

    public static RobotController RC;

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
    }
}
