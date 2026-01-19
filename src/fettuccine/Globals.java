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
        protected void reload() {
            RobotInfo[] nearbyRobots = nearbyRobotInfos.get();
            Team opponent = Globals.RC.getTeam().opponent();
            // TODO: Unroll this loop
            for (int i = nearbyRobots.length; --i >= 0;) {
                RobotInfo robot = nearbyRobots[i];
                if (robot.getTeam().equals(opponent) && robot.getType().isRatKingType()) {
                    data.update(robot.getID(), robot.getLocation());
                }
            }
        }
    };
    public static LazyLoaded<RatKingInfo> allyRatKings = new FlagBasedLazyLoaded<RatKingInfo>() {
        protected void reload() {
            // TODO
        }
    };

    public static void init(RobotController rc) {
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
        }
    }

    public static void ratKingInit() {

    }

    public static void babyRatInit() {

    }

}
