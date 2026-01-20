package fettuccine.data;

import battlecode.common.*;

import fettuccine.*;

// NOTE: This is very similar to rat king info, except if we go over 5, we replace the farthest

public class CheeseMineInfo {

    private MapLocation loc1;
    private MapLocation loc2;
    private MapLocation loc3;
    private MapLocation loc4;
    private MapLocation loc5;

    private int round1;
    private int round2;
    private int round3;
    private int round4;
    private int round5;

    public int size = 0;

    public int getLastUpdate(MapLocation loc) {
        switch (size) {
            case 5:
                if (loc.equals(loc5)) {
                    return round5;
                }
            case 4:
                if (loc.equals(loc4)) {
                    return round4;
                }
            case 3:
                if (loc.equals(loc3)) {
                    return round3;
                }
            case 2:
                if (loc.equals(loc2)) {
                    return round2;
                }
            case 1:
                if (loc.equals(loc1)) {
                    return round1;
                }
            default:
                return -1;
        }
    }

    public MapLocation getClosest(MapLocation source) {
        int closestDist = Integer.MAX_VALUE;
        MapLocation closestLoc = null;
        int dist = 0;
        switch (size) {
            case 5:
                if ((dist = source.distanceSquaredTo(loc5)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc5;
                }
            case 4:
                if ((dist = source.distanceSquaredTo(loc4)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc4;
                }
            case 3:
                if ((dist = source.distanceSquaredTo(loc3)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc3;
                }
            case 2:
                if ((dist = source.distanceSquaredTo(loc2)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc2;
                }
            case 1:
                if ((dist = source.distanceSquaredTo(loc1)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc1;
                }
            default:
                return closestLoc;
        }
    }

    public MapLocation getClosestExcluding(MapLocation source, MapLocation excluding) {
        int closestDist = Integer.MAX_VALUE;
        MapLocation closestLoc = null;
        int dist = 0;
        switch (size) {
            case 5:
                if (!excluding.equals(loc5) && (dist = source.distanceSquaredTo(loc5)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc5;
                }
            case 4:
                if (!excluding.equals(loc4) && (dist = source.distanceSquaredTo(loc4)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc4;
                }
            case 3:
                if (!excluding.equals(loc3) && (dist = source.distanceSquaredTo(loc3)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc3;
                }
            case 2:
                if (!excluding.equals(loc2) && (dist = source.distanceSquaredTo(loc2)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc2;
                }
            case 1:
                if (!excluding.equals(loc1) && (dist = source.distanceSquaredTo(loc1)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc1;
                }
            default:
                return closestLoc;
        }
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void update(MapLocation loc) {
        // Look for an existing entry
        switch (size) {
            case 5:
                if (loc5 == loc) {
                    round5 = Globals.RC.getRoundNum();
                    return;
                }
            case 4:
                if (loc4 == loc) {
                    round4 = Globals.RC.getRoundNum();
                    return;
                }
            case 3:
                if (loc3 == loc) {
                    round3 = Globals.RC.getRoundNum();
                    return;
                }
            case 2:
                if (loc2 == loc) {
                    round2 = Globals.RC.getRoundNum();
                    return;
                }
            case 1:
                if (loc1 == loc) {
                    round1 = Globals.RC.getRoundNum();
                    return;
                }
            case 0:
                break;
        }

        // If we are full, replace the least recently updated cat
        if (size == 5) {
            int oldestMineNum = 5;
            int oldestRound = round5;
            if (round4 < oldestRound) {
                oldestMineNum = 4;
                oldestRound = round4;
            }
            if (round3 < oldestRound) {
                oldestMineNum = 3;
                oldestRound = round3;
            }
            if (round2 < oldestRound) {
                oldestMineNum = 2;
                oldestRound = round2;
            }
            if (round1 < oldestRound) {
                oldestMineNum = 1;
                oldestRound = round1;
            }

            switch (oldestMineNum) {
                case 5:
                    loc5 = loc;
                    round5 = Globals.RC.getRoundNum();
                    return;
                case 4:
                    loc4 = loc;
                    round4 = Globals.RC.getRoundNum();
                    return;
                case 3:
                    loc3 = loc;
                    round3 = Globals.RC.getRoundNum();
                    return;
                case 2:
                    loc2 = loc;
                    round2 = Globals.RC.getRoundNum();
                    return;
                case 1:
                    loc1 = loc;
                    round1 = Globals.RC.getRoundNum();
                    return;
                default:
                    throw new RuntimeException("Unreachable");
            }
        }

        // We didn't find an existing ID with that entry, so we can now add one
        size++;
        switch (size) {
            case 6:
                throw new RuntimeException("Unreachable");
            case 5:
                loc5 = loc;
                round5 = Globals.RC.getRoundNum();
                return;
            case 4:
                loc4 = loc;
                round4 = Globals.RC.getRoundNum();
                return;
            case 3:
                loc3 = loc;
                round3 = Globals.RC.getRoundNum();
                return;
            case 2:
                loc2 = loc;
                round2 = Globals.RC.getRoundNum();
                return;
            case 1:
                loc1 = loc;
                round1 = Globals.RC.getRoundNum();
                return;
        }
    }
}
