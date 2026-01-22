package fettuccine;

import battlecode.common.*;

import fettuccine.data.*;
import fettuccine.util.*;

public final class Globals {

    public static RobotController RC;

    public static BugNav BUG_NAV;

    public static MapLocation MAP_CENTER;

    public static int getCurrentNumRats() {
        return (RC.getCurrentRatCost() - GameConstants.BUILD_ROBOT_BASE_COST)
                * GameConstants.NUM_ROBOTS_FOR_COST_INCREASE
                / GameConstants.BUILD_ROBOT_COST_INCREASE;
    }

    public static LazyLoaded<MapData> walls = new FlagBasedLazyLoaded<MapData>() {
        protected void reloadImpl() throws GameActionException {
            nearbyMapInfos.get();
        }
    };

    public static LazyLoaded<MapData> dirt = new FlagBasedLazyLoaded<MapData>() {
        protected void reloadImpl() throws GameActionException {
            nearbyMapInfos.get();
        }
    };

    public static LazyLoaded<MapData> explored = new FlagBasedLazyLoaded<MapData>() {
        protected void reloadImpl() throws GameActionException {
            nearbyMapInfos.get();
        }
    };

    public static LazyLoaded<MapInfo[]> nearbyMapInfos = new SimpleLazyLoaded<MapInfo[]>() {
        protected void reload() throws GameActionException {
            data = RC.senseNearbyMapInfos();
            switch (data.length) {
                case 81:
                    updateFromMapInfo(data[80]);
                case 80:
                    updateFromMapInfo(data[79]);
                case 79:
                    updateFromMapInfo(data[78]);
                case 78:
                    updateFromMapInfo(data[77]);
                case 77:
                    updateFromMapInfo(data[76]);
                case 76:
                    updateFromMapInfo(data[75]);
                case 75:
                    updateFromMapInfo(data[74]);
                case 74:
                    updateFromMapInfo(data[73]);
                case 73:
                    updateFromMapInfo(data[72]);
                case 72:
                    updateFromMapInfo(data[71]);
                case 71:
                    updateFromMapInfo(data[70]);
                case 70:
                    updateFromMapInfo(data[69]);
                case 69:
                    updateFromMapInfo(data[68]);
                case 68:
                    updateFromMapInfo(data[67]);
                case 67:
                    updateFromMapInfo(data[66]);
                case 66:
                    updateFromMapInfo(data[65]);
                case 65:
                    updateFromMapInfo(data[64]);
                case 64:
                    updateFromMapInfo(data[63]);
                case 63:
                    updateFromMapInfo(data[62]);
                case 62:
                    updateFromMapInfo(data[61]);
                case 61:
                    updateFromMapInfo(data[60]);
                case 60:
                    updateFromMapInfo(data[59]);
                case 59:
                    updateFromMapInfo(data[58]);
                case 58:
                    updateFromMapInfo(data[57]);
                case 57:
                    updateFromMapInfo(data[56]);
                case 56:
                    updateFromMapInfo(data[55]);
                case 55:
                    updateFromMapInfo(data[54]);
                case 54:
                    updateFromMapInfo(data[53]);
                case 53:
                    updateFromMapInfo(data[52]);
                case 52:
                    updateFromMapInfo(data[51]);
                case 51:
                    updateFromMapInfo(data[50]);
                case 50:
                    updateFromMapInfo(data[49]);
                case 49:
                    updateFromMapInfo(data[48]);
                case 48:
                    updateFromMapInfo(data[47]);
                case 47:
                    updateFromMapInfo(data[46]);
                case 46:
                    updateFromMapInfo(data[45]);
                case 45:
                    updateFromMapInfo(data[44]);
                case 44:
                    updateFromMapInfo(data[43]);
                case 43:
                    updateFromMapInfo(data[42]);
                case 42:
                    updateFromMapInfo(data[41]);
                case 41:
                    updateFromMapInfo(data[40]);
                case 40:
                    updateFromMapInfo(data[39]);
                case 39:
                    updateFromMapInfo(data[38]);
                case 38:
                    updateFromMapInfo(data[37]);
                case 37:
                    updateFromMapInfo(data[36]);
                case 36:
                    updateFromMapInfo(data[35]);
                case 35:
                    updateFromMapInfo(data[34]);
                case 34:
                    updateFromMapInfo(data[33]);
                case 33:
                    updateFromMapInfo(data[32]);
                case 32:
                    updateFromMapInfo(data[31]);
                case 31:
                    updateFromMapInfo(data[30]);
                case 30:
                    updateFromMapInfo(data[29]);
                case 29:
                    updateFromMapInfo(data[28]);
                case 28:
                    updateFromMapInfo(data[27]);
                case 27:
                    updateFromMapInfo(data[26]);
                case 26:
                    updateFromMapInfo(data[25]);
                case 25:
                    updateFromMapInfo(data[24]);
                case 24:
                    updateFromMapInfo(data[23]);
                case 23:
                    updateFromMapInfo(data[22]);
                case 22:
                    updateFromMapInfo(data[21]);
                case 21:
                    updateFromMapInfo(data[20]);
                case 20:
                    updateFromMapInfo(data[19]);
                case 19:
                    updateFromMapInfo(data[18]);
                case 18:
                    updateFromMapInfo(data[17]);
                case 17:
                    updateFromMapInfo(data[16]);
                case 16:
                    updateFromMapInfo(data[15]);
                case 15:
                    updateFromMapInfo(data[14]);
                case 14:
                    updateFromMapInfo(data[13]);
                case 13:
                    updateFromMapInfo(data[12]);
                case 12:
                    updateFromMapInfo(data[11]);
                case 11:
                    updateFromMapInfo(data[10]);
                case 10:
                    updateFromMapInfo(data[9]);
                case 9:
                    updateFromMapInfo(data[8]);
                case 8:
                    updateFromMapInfo(data[7]);
                case 7:
                    updateFromMapInfo(data[6]);
                case 6:
                    updateFromMapInfo(data[5]);
                case 5:
                    updateFromMapInfo(data[4]);
                case 4:
                    updateFromMapInfo(data[3]);
                case 3:
                    updateFromMapInfo(data[2]);
                case 2:
                    updateFromMapInfo(data[1]);
                case 1:
                    updateFromMapInfo(data[0]);
                case 0:
                    break;
                default:
                    throw new RuntimeException("Should be unreachable");
            }
        }

        private void updateFromMapInfo(MapInfo info) throws GameActionException {
            MapLocation loc = info.getMapLocation();
            explored.getNoReload().set(loc);
            if (info.isDirt()) {
                dirt.getNoReload().set(loc);
            } else {
                dirt.getNoReload().unset(loc);
                if (info.isWall()) {
                    walls.getNoReload().set(loc);
                    SqueakComms.squeakWall(loc);
                } else if (info.hasCheeseMine()) {
                    mines.getNoReload().update(loc);
                    SqueakComms.squeakMine(info.getMapLocation());
                }
            }
        }
    };

    public static LazyLoaded<RobotInfo[]> nearbyRobotInfos = new SimpleLazyLoaded<RobotInfo[]>() {
        protected void reload() {
            data = RC.senseNearbyRobots();
            switch (data.length) {
                case 81:
                    updateFromRobotInfo(data[80]);
                case 80:
                    updateFromRobotInfo(data[79]);
                case 79:
                    updateFromRobotInfo(data[78]);
                case 78:
                    updateFromRobotInfo(data[77]);
                case 77:
                    updateFromRobotInfo(data[76]);
                case 76:
                    updateFromRobotInfo(data[75]);
                case 75:
                    updateFromRobotInfo(data[74]);
                case 74:
                    updateFromRobotInfo(data[73]);
                case 73:
                    updateFromRobotInfo(data[72]);
                case 72:
                    updateFromRobotInfo(data[71]);
                case 71:
                    updateFromRobotInfo(data[70]);
                case 70:
                    updateFromRobotInfo(data[69]);
                case 69:
                    updateFromRobotInfo(data[68]);
                case 68:
                    updateFromRobotInfo(data[67]);
                case 67:
                    updateFromRobotInfo(data[66]);
                case 66:
                    updateFromRobotInfo(data[65]);
                case 65:
                    updateFromRobotInfo(data[64]);
                case 64:
                    updateFromRobotInfo(data[63]);
                case 63:
                    updateFromRobotInfo(data[62]);
                case 62:
                    updateFromRobotInfo(data[61]);
                case 61:
                    updateFromRobotInfo(data[60]);
                case 60:
                    updateFromRobotInfo(data[59]);
                case 59:
                    updateFromRobotInfo(data[58]);
                case 58:
                    updateFromRobotInfo(data[57]);
                case 57:
                    updateFromRobotInfo(data[56]);
                case 56:
                    updateFromRobotInfo(data[55]);
                case 55:
                    updateFromRobotInfo(data[54]);
                case 54:
                    updateFromRobotInfo(data[53]);
                case 53:
                    updateFromRobotInfo(data[52]);
                case 52:
                    updateFromRobotInfo(data[51]);
                case 51:
                    updateFromRobotInfo(data[50]);
                case 50:
                    updateFromRobotInfo(data[49]);
                case 49:
                    updateFromRobotInfo(data[48]);
                case 48:
                    updateFromRobotInfo(data[47]);
                case 47:
                    updateFromRobotInfo(data[46]);
                case 46:
                    updateFromRobotInfo(data[45]);
                case 45:
                    updateFromRobotInfo(data[44]);
                case 44:
                    updateFromRobotInfo(data[43]);
                case 43:
                    updateFromRobotInfo(data[42]);
                case 42:
                    updateFromRobotInfo(data[41]);
                case 41:
                    updateFromRobotInfo(data[40]);
                case 40:
                    updateFromRobotInfo(data[39]);
                case 39:
                    updateFromRobotInfo(data[38]);
                case 38:
                    updateFromRobotInfo(data[37]);
                case 37:
                    updateFromRobotInfo(data[36]);
                case 36:
                    updateFromRobotInfo(data[35]);
                case 35:
                    updateFromRobotInfo(data[34]);
                case 34:
                    updateFromRobotInfo(data[33]);
                case 33:
                    updateFromRobotInfo(data[32]);
                case 32:
                    updateFromRobotInfo(data[31]);
                case 31:
                    updateFromRobotInfo(data[30]);
                case 30:
                    updateFromRobotInfo(data[29]);
                case 29:
                    updateFromRobotInfo(data[28]);
                case 28:
                    updateFromRobotInfo(data[27]);
                case 27:
                    updateFromRobotInfo(data[26]);
                case 26:
                    updateFromRobotInfo(data[25]);
                case 25:
                    updateFromRobotInfo(data[24]);
                case 24:
                    updateFromRobotInfo(data[23]);
                case 23:
                    updateFromRobotInfo(data[22]);
                case 22:
                    updateFromRobotInfo(data[21]);
                case 21:
                    updateFromRobotInfo(data[20]);
                case 20:
                    updateFromRobotInfo(data[19]);
                case 19:
                    updateFromRobotInfo(data[18]);
                case 18:
                    updateFromRobotInfo(data[17]);
                case 17:
                    updateFromRobotInfo(data[16]);
                case 16:
                    updateFromRobotInfo(data[15]);
                case 15:
                    updateFromRobotInfo(data[14]);
                case 14:
                    updateFromRobotInfo(data[13]);
                case 13:
                    updateFromRobotInfo(data[12]);
                case 12:
                    updateFromRobotInfo(data[11]);
                case 11:
                    updateFromRobotInfo(data[10]);
                case 10:
                    updateFromRobotInfo(data[9]);
                case 9:
                    updateFromRobotInfo(data[8]);
                case 8:
                    updateFromRobotInfo(data[7]);
                case 7:
                    updateFromRobotInfo(data[6]);
                case 6:
                    updateFromRobotInfo(data[5]);
                case 5:
                    updateFromRobotInfo(data[4]);
                case 4:
                    updateFromRobotInfo(data[3]);
                case 3:
                    updateFromRobotInfo(data[2]);
                case 2:
                    updateFromRobotInfo(data[1]);
                case 1:
                    updateFromRobotInfo(data[0]);
                case 0:
                    break;
                default:
                    throw new RuntimeException("Should be unreachable");
            }
        }

        private void updateFromRobotInfo(RobotInfo info) {
            MapLocation loc = info.getLocation();
            int id = info.getID();
            boolean ally = Globals.RC.getTeam().equals(info.getTeam());
            switch (info.getType()) {
                case CAT:
                    cats.getNoReload().update(id, loc);
                    SqueakComms.squeakCat(id, loc);
                    return;
                case RAT_KING:
                    if (!ally) {
                        enemyRatKings.getNoReload().update(id, loc);
                        SqueakComms.squeakEnemyRatKing(id, loc);
                    }
                    return;
                case BABY_RAT:
                    if (ally) {
                        nearbyAllies.getNoReload().add(loc);
                    } else {
                        nearbyEnemies.getNoReload().add(loc);
                        SqueakComms.squeakEnemy(loc);
                    }
                    return;
            }
        }
    };

    public static LazyLoaded<CheeseMineInfo> mines = new FlagBasedLazyLoaded<CheeseMineInfo>(new CheeseMineInfo()) {
        protected void reloadImpl() throws GameActionException {
            nearbyMapInfos.get();
        }
    };

    public static LazyLoaded<CatInfo> cats = new FlagBasedLazyLoaded<CatInfo>(new CatInfo()) {
        protected void reloadImpl() throws GameActionException {
            nearbyRobotInfos.get();
        }
    };

    public static LazyLoaded<RatKingInfo> enemyRatKings = new FlagBasedLazyLoaded<RatKingInfo>(new RatKingInfo()) {
        protected void reloadImpl() throws GameActionException {
            nearbyRobotInfos.get();
            data.removeNotSensed();
        }
    };

    // NOTE: This does not use actual IDs, it instead uses index in the comm array
    public static LazyLoaded<RatKingInfo> allyRatKings = new FlagBasedLazyLoaded<RatKingInfo>(new RatKingInfo()) {
        protected void reloadImpl() throws GameActionException {
            ArrayComms.readAllyKingLocations(data);
            data.updateFromSenses(); // Comms arrays may be off, if we can see a unit, update its position
        }
    };

    public static LazyLoaded<NearbyEnemyInfo> nearbyEnemies = new FlagBasedLazyLoaded<NearbyEnemyInfo>(
            new NearbyEnemyInfo()) {
        protected void reloadImpl() throws GameActionException {
            nearbyRobotInfos.get();
        }
    };

    public static LazyLoaded<NearbyEnemyInfo> nearbyAllies = new FlagBasedLazyLoaded<NearbyEnemyInfo>(
            new NearbyEnemyInfo()) {
        protected void reloadImpl() throws GameActionException {
            nearbyRobotInfos.get();
        }
    };

    public static IntSet runsBeforeUs = new IntSet();

    public static void init(RobotController rc) throws GameActionException {
        RC = rc;
        MapData.init();
        dirt.set(new MapData());
        walls.set(new MapData());
        explored.set(new MapData());
        // Walls and explored get special handling, the grids might not perfectly align
        // on the edge of the map, so we create an artifical wall there
        int xOverhang;
        if ((xOverhang = Globals.RC.getMapWidth() % 8) != 0) {
            long[] wallData = walls.getNoReload().data;
            long[] exploreData = explored.getNoReload().data;
            long mask = 0x0101010101010101L << xOverhang;
            for (int i = MapData.NUM_CHUNKS + MapData.WIDTH_CHUNKS - 1; (i -= MapData.WIDTH_CHUNKS) >= 0;) {
                wallData[i] |= mask;
                exploreData[i] |= mask;
            }
        }
        int yOverhang;
        if ((yOverhang = Globals.RC.getMapHeight() % 8) != 0) {
            long[] wallData = walls.getNoReload().data;
            long[] exploreData = explored.getNoReload().data;
            long mask = 0xFFL << (yOverhang * 8);
            for (int i = MapData.NUM_CHUNKS - MapData.WIDTH_CHUNKS; i < MapData.NUM_CHUNKS; i++) {
                wallData[i] |= mask;
                exploreData[i] |= mask;
            }
        }

        BUG_NAV = new BugNav();

        MAP_CENTER = new MapLocation(Globals.RC.getMapWidth() / 2, Globals.RC.getMapHeight() / 2);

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
