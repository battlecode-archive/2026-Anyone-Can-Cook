package gorgonzola.data;

import battlecode.common.*;

import gorgonzola.*;

// NOTE: This is very similar to rat king info, except if we go over 5, we replace the farthest

public class CheeseMineInfo {

    public MapLocation loc1;
    public MapLocation loc2;
    public MapLocation loc3;
    public MapLocation loc4;
    public MapLocation loc5;
    public MapLocation loc6;
    public MapLocation loc7;
    public MapLocation loc8;
    public MapLocation loc9;
    public MapLocation loc10;

    private int round1;
    private int round2;
    private int round3;
    private int round4;
    private int round5;
    private int round6;
    private int round7;
    private int round8;
    private int round9;
    private int round10;

    public boolean claimed1 = false;
    public boolean claimed2 = false;
    public boolean claimed3 = false;
    public boolean claimed4 = false;
    public boolean claimed5 = false;
    public boolean claimed6 = false;
    public boolean claimed7 = false;
    public boolean claimed8 = false;
    public boolean claimed9 = false;
    public boolean claimed10 = false;

    public int size = 0;

    public int getLastUpdate(MapLocation loc) {
        switch (size) {
            case 10:
                if (loc.isWithinDistanceSquared(loc10, 2)) {
                    return round10;
                }
            case 9:
                if (loc.isWithinDistanceSquared(loc9, 2)) {
                    return round9;
                }
            case 8:
                if (loc.isWithinDistanceSquared(loc8, 2)) {
                    return round8;
                }
            case 7:
                if (loc.isWithinDistanceSquared(loc7, 2)) {
                    return round7;
                }
            case 6:
                if (loc.isWithinDistanceSquared(loc6, 2)) {
                    return round6;
                }
            case 5:
                if (loc.isWithinDistanceSquared(loc5, 2)) {
                    return round5;
                }
            case 4:
                if (loc.isWithinDistanceSquared(loc4, 2)) {
                    return round4;
                }
            case 3:
                if (loc.isWithinDistanceSquared(loc3, 2)) {
                    return round3;
                }
            case 2:
                if (loc.isWithinDistanceSquared(loc2, 2)) {
                    return round2;
                }
            case 1:
                if (loc.isWithinDistanceSquared(loc1, 2)) {
                    return round1;
                }
            default:
                return -1;
        }
    }

    public MapLocation getUnclaimed() {
        switch (size) {
            case 10:
                if (!claimed10) {
                    return loc10;
                }
            case 9:
                if (!claimed9) {
                    return loc9;
                }
            case 8:
                if (!claimed8) {
                    return loc8;
                }
            case 7:
                if (!claimed7) {
                    return loc7;
                }
            case 6:
                if (!claimed6) {
                    return loc6;
                }
            case 5:
                if (!claimed5) {
                    return loc5;
                }
            case 4:
                if (!claimed4) {
                    return loc4;
                }
            case 3:
                if (!claimed3) {
                    return loc3;
                }
            case 2:
                if (!claimed2) {
                    return loc2;
                }
            case 1:
                if (!claimed1) {
                    return loc1;
                }
            default:
                return null;
        }
    }

    public void resetClaimed() {
        switch (size) {
            case 10:
                claimed10 = false;
            case 9:
                claimed9 = false;
            case 8:
                claimed8 = false;
            case 7:
                claimed7 = false;
            case 6:
                claimed6 = false;
            case 5:
                claimed5 = false;
            case 4:
                claimed4 = false;
            case 3:
                claimed3 = false;
            case 2:
                claimed2 = false;
            case 1:
                claimed1 = false;
            default:
                return;
        }
    }

    public void markClaimed(MapLocation loc) {
        switch (size) {
            case 10:
                if (loc.isWithinDistanceSquared(loc10, 2)) {
                    claimed10 = true;
                    return;
                }
            case 9:
                if (loc.isWithinDistanceSquared(loc9, 2)) {
                    claimed9 = true;
                    return;
                }
            case 8:
                if (loc.isWithinDistanceSquared(loc8, 2)) {
                    claimed8 = true;
                    return;
                }
            case 7:
                if (loc.isWithinDistanceSquared(loc7, 2)) {
                    claimed7 = true;
                    return;
                }
            case 6:
                if (loc.isWithinDistanceSquared(loc6, 2)) {
                    claimed6 = true;
                    return;
                }
            case 5:
                if (loc.isWithinDistanceSquared(loc5, 2)) {
                    claimed5 = true;
                    return;
                }
            case 4:
                if (loc.isWithinDistanceSquared(loc4, 2)) {
                    claimed4 = true;
                    return;
                }
            case 3:
                if (loc.isWithinDistanceSquared(loc3, 2)) {
                    claimed3 = true;
                    return;
                }
            case 2:
                if (loc.isWithinDistanceSquared(loc2, 2)) {
                    claimed2 = true;
                    return;
                }
            case 1:
                if (loc.isWithinDistanceSquared(loc1, 2)) {
                    claimed1 = true;
                    return;
                }
            default:
                return;
        }
    }

    public MapLocation getClosest(MapLocation source) {
        int closestDist = Integer.MAX_VALUE;
        MapLocation closestLoc = null;
        int dist = 0;
        switch (size) {
            case 10:
                if ((dist = source.distanceSquaredTo(loc10)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc10;
                }
            case 9:
                if ((dist = source.distanceSquaredTo(loc9)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc9;
                }
            case 8:
                if ((dist = source.distanceSquaredTo(loc8)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc8;
                }
            case 7:
                if ((dist = source.distanceSquaredTo(loc7)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc7;
                }
            case 6:
                if ((dist = source.distanceSquaredTo(loc6)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc6;
                }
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
            case 10:
                if (!excluding.equals(loc10) && (dist = source.distanceSquaredTo(loc10)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc10;
                }
            case 9:
                if (!excluding.equals(loc9) && (dist = source.distanceSquaredTo(loc9)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc9;
                }
            case 8:
                if (!excluding.equals(loc8) && (dist = source.distanceSquaredTo(loc8)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc8;
                }
            case 7:
                if (!excluding.equals(loc7) && (dist = source.distanceSquaredTo(loc7)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc7;
                }
            case 6:
                if (!excluding.equals(loc6) && (dist = source.distanceSquaredTo(loc6)) < closestDist) {
                    closestDist = dist;
                    closestLoc = loc6;
                }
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

    // We may have read a slighly off value from the comms array, so we need to
    // update it
    public void update(MapLocation loc, boolean updateRoundInComms) throws GameActionException {
        // Look for an existing entry
        switch (size) {
            case 10:
                if (loc.isWithinDistanceSquared(loc10, 2)) {
                    round10 = Globals.RC.getRoundNum();
                    loc10 = loc;
                    return;
                }
            case 9:
                if (loc.isWithinDistanceSquared(loc9, 2)) {
                    round9 = Globals.RC.getRoundNum();
                    loc9 = loc;
                    return;
                }
            case 8:
                if (loc.isWithinDistanceSquared(loc8, 2)) {
                    round8 = Globals.RC.getRoundNum();
                    loc8 = loc;
                    return;
                }
            case 7:
                if (loc.isWithinDistanceSquared(loc7, 2)) {
                    round7 = Globals.RC.getRoundNum();
                    loc7 = loc;
                    return;
                }
            case 6:
                if (loc.isWithinDistanceSquared(loc6, 2)) {
                    round6 = Globals.RC.getRoundNum();
                    loc6 = loc;
                    return;
                }
            case 5:
                if (loc.isWithinDistanceSquared(loc5, 2)) {
                    round5 = Globals.RC.getRoundNum();
                    loc5 = loc;
                    return;
                }
            case 4:
                if (loc.isWithinDistanceSquared(loc4, 2)) {
                    round4 = Globals.RC.getRoundNum();
                    loc4 = loc;
                    return;
                }
            case 3:
                if (loc.isWithinDistanceSquared(loc3, 2)) {
                    round3 = Globals.RC.getRoundNum();
                    loc3 = loc;
                    return;
                }
            case 2:
                if (loc.isWithinDistanceSquared(loc2, 2)) {
                    round2 = Globals.RC.getRoundNum();
                    loc2 = loc;
                    return;
                }
            case 1:
                if (loc.isWithinDistanceSquared(loc1, 2)) {
                    round1 = Globals.RC.getRoundNum();
                    loc1 = loc;
                    return;
                }
            case 0:
                break;
        }

        // If we are full, replace the least recently updated mine
        if (size == 10) {
            int oldestMineNum = 10;
            int oldestRound = round10;
            if (round9 < oldestRound) {
                oldestMineNum = 9;
                oldestRound = round9;
            }
            if (round8 < oldestRound) {
                oldestMineNum = 8;
                oldestRound = round8;
            }
            if (round7 < oldestRound) {
                oldestMineNum = 7;
                oldestRound = round7;
            }
            if (round6 < oldestRound) {
                oldestMineNum = 6;
                oldestRound = round6;
            }
            if (round5 < oldestRound) {
                oldestMineNum = 5;
                oldestRound = round5;
            }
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
                case 10:
                    loc10 = loc;
                    round10 = Globals.RC.getRoundNum();
                    claimed10 = false;
                    return;
                case 9:
                    loc9 = loc;
                    round9 = Globals.RC.getRoundNum();
                    claimed9 = false;
                    return;
                case 8:
                    loc8 = loc;
                    round8 = Globals.RC.getRoundNum();
                    claimed8 = false;
                    return;
                case 7:
                    loc7 = loc;
                    round7 = Globals.RC.getRoundNum();
                    claimed7 = false;
                    return;
                case 6:
                    loc6 = loc;
                    round6 = Globals.RC.getRoundNum();
                    claimed6 = false;
                    return;
                case 5:
                    loc5 = loc;
                    round5 = Globals.RC.getRoundNum();
                    claimed5 = false;
                    return;
                case 4:
                    loc4 = loc;
                    round4 = Globals.RC.getRoundNum();
                    claimed4 = false;
                    return;
                case 3:
                    loc3 = loc;
                    round3 = Globals.RC.getRoundNum();
                    claimed3 = false;
                    return;
                case 2:
                    loc2 = loc;
                    round2 = Globals.RC.getRoundNum();
                    claimed2 = false;
                    return;
                case 1:
                    loc1 = loc;
                    round1 = Globals.RC.getRoundNum();
                    claimed1 = false;
                    return;
                default:
                    throw new RuntimeException("Unreachable");
            }
        }

        // We didn't find an existing ID with that entry, so we can now add one
        size++;
        switch (size) {
            case 11:
                throw new RuntimeException("Unreachable");
            case 10:
                loc10 = loc;
                round10 = Globals.RC.getRoundNum();
                return;
            case 9:
                loc9 = loc;
                round9 = Globals.RC.getRoundNum();
                return;
            case 8:
                loc8 = loc;
                round8 = Globals.RC.getRoundNum();
                return;
            case 7:
                loc7 = loc;
                round7 = Globals.RC.getRoundNum();
                return;
            case 6:
                loc6 = loc;
                round6 = Globals.RC.getRoundNum();
                return;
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

    // When we update from comms, we don't overwrite an existing location
    public void updateFromComms(MapLocation loc) throws GameActionException {
        // Look for an existing entry
        switch (size) {
            case 10:
                if (loc.isWithinDistanceSquared(loc10, 2)) {
                    claimed10 = false;
                    return;
                }
            case 9:
                if (loc.isWithinDistanceSquared(loc9, 2)) {
                    claimed9 = false;
                    return;
                }
            case 8:
                if (loc.isWithinDistanceSquared(loc8, 2)) {
                    claimed8 = false;
                    return;
                }
            case 7:
                if (loc.isWithinDistanceSquared(loc7, 2)) {
                    claimed7 = false;
                    return;
                }
            case 6:
                if (loc.isWithinDistanceSquared(loc6, 2)) {
                    claimed6 = false;
                    return;
                }
            case 5:
                if (loc.isWithinDistanceSquared(loc5, 2)) {
                    claimed5 = false;
                    return;
                }
            case 4:
                if (loc.isWithinDistanceSquared(loc4, 2)) {
                    claimed4 = false;
                    return;
                }
            case 3:
                if (loc.isWithinDistanceSquared(loc3, 2)) {
                    claimed3 = false;
                    return;
                }
            case 2:
                if (loc.isWithinDistanceSquared(loc2, 2)) {
                    claimed2 = false;
                    return;
                }
            case 1:
                if (loc.isWithinDistanceSquared(loc1, 2)) {
                    claimed1 = false;
                    return;
                }
            case 0:
                break;
        }

        // Don't let comm array mines overwrite sensed ones
        if (size == 10) {
            return;
        }

        // We didn't find an existing ID with that entry, so we can now add one
        size++;
        switch (size) {
            case 11:
                throw new RuntimeException("Unreachable");
            case 10:
                loc10 = loc;
                round10 = Globals.RC.getRoundNum();
                claimed10 = false;
                return;
            case 9:
                loc9 = loc;
                round9 = Globals.RC.getRoundNum();
                claimed9 = false;
                return;
            case 8:
                loc8 = loc;
                round8 = Globals.RC.getRoundNum();
                claimed8 = false;
                return;
            case 7:
                loc7 = loc;
                round7 = Globals.RC.getRoundNum();
                claimed7 = false;
                return;
            case 6:
                loc6 = loc;
                round6 = Globals.RC.getRoundNum();
                claimed6 = false;
                return;
            case 5:
                loc5 = loc;
                round5 = Globals.RC.getRoundNum();
                claimed5 = false;
                return;
            case 4:
                loc4 = loc;
                round4 = Globals.RC.getRoundNum();
                claimed4 = false;
                return;
            case 3:
                loc3 = loc;
                round3 = Globals.RC.getRoundNum();
                claimed3 = false;
                return;
            case 2:
                loc2 = loc;
                round2 = Globals.RC.getRoundNum();
                claimed2 = false;
                return;
            case 1:
                loc1 = loc;
                round1 = Globals.RC.getRoundNum();
                claimed1 = false;
                return;
        }
    }
}
