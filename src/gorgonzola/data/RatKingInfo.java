package gorgonzola.data;

import battlecode.common.*;

import gorgonzola.*;

public class RatKingInfo {

    private MapLocation loc1;
    private MapLocation loc2;
    private MapLocation loc3;
    private MapLocation loc4;
    private MapLocation loc5;

    private int id1;
    private int id2;
    private int id3;
    private int id4;
    private int id5;

    public int size = 0;

    public void reset() {
        size = 0;
    }

    public int getId(MapLocation loc) {
        switch (size) {
            case 5:
                if (loc.equals(loc5)) {
                    return id5;
                }
            case 4:
                if (loc.equals(loc4)) {
                    return id4;
                }
            case 3:
                if (loc.equals(loc3)) {
                    return id3;
                }
            case 2:
                if (loc.equals(loc2)) {
                    return id2;
                }
            case 1:
                if (loc.equals(loc1)) {
                    return id1;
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

    public boolean isEmpty() {
        return size == 0;
    }

    // NOTE: Don't update IDs, for ally kings we store their IDs as their index in
    // the array
    public void updateFromSenses() throws GameActionException {
        RobotInfo robot;
        switch (size) {
            case 5:
                if (Globals.RC.canSenseRobotAtLocation(loc5)) {
                    robot = Globals.RC.senseRobotAtLocation(loc5);
                    loc5 = robot.getLocation();
                }
            case 4:
                if (Globals.RC.canSenseRobotAtLocation(loc4)) {
                    robot = Globals.RC.senseRobotAtLocation(loc4);
                    loc4 = robot.getLocation();
                }
            case 3:
                if (Globals.RC.canSenseRobotAtLocation(loc3)) {
                    robot = Globals.RC.senseRobotAtLocation(loc3);
                    loc3 = robot.getLocation();
                }
            case 2:
                if (Globals.RC.canSenseRobotAtLocation(loc2)) {
                    robot = Globals.RC.senseRobotAtLocation(loc2);
                    loc2 = robot.getLocation();
                }
            case 1:
                if (Globals.RC.canSenseRobotAtLocation(loc1)) {
                    robot = Globals.RC.senseRobotAtLocation(loc1);
                    loc1 = robot.getLocation();
                }
            default:
                return;
        }
    }

    public void removeNotSensed() {
        switch (size) {
            case 5:
                if (Globals.RC.canSenseLocation(loc5) && !Globals.RC.canSenseRobotAtLocation(loc5)) {
                    remove(id5);
                }
            case 4:
                if (Globals.RC.canSenseLocation(loc4) && !Globals.RC.canSenseRobotAtLocation(loc4)) {
                    remove(id4);
                }
            case 3:
                if (Globals.RC.canSenseLocation(loc3) && !Globals.RC.canSenseRobotAtLocation(loc3)) {
                    remove(id3);
                }
            case 2:
                if (Globals.RC.canSenseLocation(loc2) && !Globals.RC.canSenseRobotAtLocation(loc2)) {
                    remove(id2);
                }
            case 1:
                if (Globals.RC.canSenseLocation(loc1) && !Globals.RC.canSenseRobotAtLocation(loc1)) {
                    remove(id1);
                }
            default:
                break;
        }
    }

    public void remove(int id) {
        MapLocation lastLoc = null;
        int lastID = -1;

        // Get the last entry
        switch (size) {
            case 5:
                lastLoc = loc5;
                lastID = id5;
                break;
            case 4:
                lastLoc = loc4;
                lastID = id4;
                break;
            case 3:
                lastLoc = loc3;
                lastID = id3;
                break;
            case 2:
                lastLoc = loc2;
                lastID = id2;
                break;
            case 1:
                lastLoc = loc1;
                lastID = id1;
                break;
            case 0:
                return; // We are empty, nothing to remove
        }

        // If the last entry isn't the one removed,
        // Swap with the entry of the location
        if (id != lastID) {
            switch (size) {
                case 5:
                    if (id == id5) {
                        // No need to update, size decrement will handle it
                        break;
                    }
                case 4:
                    if (id == id4) {
                        loc4 = lastLoc;
                        id4 = lastID;
                        break;
                    }
                case 3:
                    if (id == id3) {
                        loc3 = lastLoc;
                        id3 = lastID;
                        break;
                    }
                case 2:
                    if (id == id2) {
                        loc2 = lastLoc;
                        id2 = lastID;
                        break;
                    }
                case 1:
                    if (id == id1) {
                        loc1 = lastLoc;
                        id1 = lastID;
                        break;
                    }
                default:
                    return; // We didn't find the entry we are trying to remove
            }
        }

        // Decrement the size
        --size;
    }

    public void remove(MapLocation loc) {
        MapLocation lastLoc = null;
        int lastID = -1;

        // Get the last entry
        switch (size) {
            case 5:
                lastLoc = loc5;
                lastID = id5;
                break;
            case 4:
                lastLoc = loc4;
                lastID = id4;
                break;
            case 3:
                lastLoc = loc3;
                lastID = id3;
                break;
            case 2:
                lastLoc = loc2;
                lastID = id2;
                break;
            case 1:
                lastLoc = loc1;
                lastID = id1;
                break;
            case 0:
                return; // We are empty, nothing to remove
        }

        // If the last entry isn't the one removed,
        // Swap with the entry of the location
        if (!loc.equals(lastLoc)) {
            switch (size) {
                case 5:
                    if (loc.equals(loc5)) {
                        // No need to update, size decrement will handle it
                        break;
                    }
                case 4:
                    if (loc.equals(loc4)) {
                        loc4 = lastLoc;
                        id4 = lastID;
                        break;
                    }
                case 3:
                    if (loc.equals(loc3)) {
                        loc3 = lastLoc;
                        id3 = lastID;
                        break;
                    }
                case 2:
                    if (loc.equals(loc2)) {
                        loc2 = lastLoc;
                        id2 = lastID;
                        break;
                    }
                case 1:
                    if (loc.equals(loc1)) {
                        loc1 = lastLoc;
                        id1 = lastID;
                        break;
                    }
                default:
                    return; // We didn't find the entry we are trying to remove
            }
        }

        // Decrement the size
        --size;
    }

    public void update(int id, MapLocation loc) {
        // Look for an existing entry
        switch (size) {
            case 5:
                if (id5 == id) {
                    loc5 = loc;
                    return;
                }
            case 4:
                if (id4 == id) {
                    loc4 = loc;
                    return;
                }
            case 3:
                if (id3 == id) {
                    loc3 = loc;
                    return;
                }
            case 2:
                if (id2 == id) {
                    loc2 = loc;
                    return;
                }
            case 1:
                if (id1 == id) {
                    loc1 = loc;
                    return;
                }
            case 0:
                break;
        }

        // We didn't find an existing ID with that entry, so we can now add onw
        size++;
        switch (size) {
            case 6:
                throw new RuntimeException("More than 5 kings");
            case 5:
                id5 = id;
                loc5 = loc;
                return;
            case 4:
                id4 = id;
                loc4 = loc;
                return;
            case 3:
                id3 = id;
                loc3 = loc;
                return;
            case 2:
                id2 = id;
                loc2 = loc;
                return;
            case 1:
                id1 = id;
                loc1 = loc;
                return;
        }
    }
}
