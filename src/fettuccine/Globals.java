package fettuccine;

import battlecode.common.*;

import fettuccine.data.*;
import fettuccine.util.*;

public final class Globals {

    public static RobotController RC;

    public static BugNav BUG_NAV;

    public static LazyLoaded<MapInfo[]> nearbyMapInfos = new SimpleLazyLoaded<MapInfo[]>() {
        protected void reload() {
            data = RC.senseNearbyMapInfos();
        }
    };

    public static LazyLoaded<RobotInfo[]> nearbyRobotInfos = new SimpleLazyLoaded<RobotInfo[]>() {
        protected void reload() {
            data = RC.senseNearbyRobots();
        }
    };

    public static LazyLoaded<RatKingInfo> enemyRatKings = new FlagBasedLazyLoaded<RatKingInfo>(new RatKingInfo()) {
        protected void reloadImpl() throws GameActionException {
            RobotInfo[] nearbyRobots = nearbyRobotInfos.get();
            Team opponent = Globals.RC.getTeam().opponent();
            // TODO: Unroll this loop
            for (int i = nearbyRobots.length; --i >= 0;) {
                RobotInfo robot = nearbyRobots[i];
                if (robot.getTeam().equals(opponent) && robot.getType().isRatKingType()) {
                    data.update(robot.getID(), robot.getLocation());
                }
            }
            data.removeNotSensed();
        }
    };

    // NOTE: This does not use actual IDs, it instead uses index in the comm array
    public static LazyLoaded<RatKingInfo> allyRatKings = new FlagBasedLazyLoaded<RatKingInfo>(new RatKingInfo()) {
        protected void reloadImpl() throws GameActionException {
            ArrayComms.updateAllyKingLocations(data);
        }
    };

    public static void init(RobotController rc) throws GameActionException {
        RC = rc;

        BUG_NAV = new BugNav();

        SymmetryManager.setBase(RC.getLocation());

        switch (RC.getType()) {
            case RAT_KING:
                ratKingInit();
                break;
            case BABY_RAT:
                babyRatInit();
                break;
            default:
                throw new RuntimeException("We are somehow a cat");
        }
    }

    public static void ratKingInit() throws GameActionException {
        ArrayComms.registerKing();
    }

    public static void babyRatInit() {

    }

}
