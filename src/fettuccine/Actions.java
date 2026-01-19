package fettuccine;

import battlecode.common.*;

public class Actions {

    public static void attack(MapLocation loc, int cheese) throws GameActionException {
        Globals.RC.attack(loc, cheese);
    }

    public static void becomeRatKing() throws GameActionException {
        Globals.RC.becomeRatKing();
    }

    public static void buildRat(MapLocation loc) throws GameActionException {
        Globals.RC.buildRat(loc);
    }

    public static void carryRat(MapLocation loc) throws GameActionException {
        Globals.RC.carryRat(loc);
    }

    public static void disintegrate() {
        Globals.RC.disintegrate();
    }

    public static void dropRat(Direction dir) throws GameActionException {
        Globals.RC.dropRat(dir);
    }

    public static void endTurn() {
        Clock.yield();
    }

    public static void move(Direction dir) throws GameActionException {
        Globals.RC.move(dir);
    }

    public static void pickUpCheese(MapLocation loc) throws GameActionException {
        Globals.RC.pickUpCheese(loc);
    }

    public static void placeCatTrap(MapLocation loc) throws GameActionException {
        Globals.RC.placeCatTrap(loc);
    }

    public static void placeRatTrap(MapLocation loc) throws GameActionException {
        Globals.RC.placeRatTrap(loc);
    }

    public static void placeDirt(MapLocation loc) throws GameActionException {
        Globals.RC.placeDirt(loc);
    }

    public static void removeCatTrap(MapLocation loc) throws GameActionException {
        Globals.RC.removeCatTrap(loc);
    }

    public static void removeRatTrap(MapLocation loc) throws GameActionException {
        Globals.RC.removeRatTrap(loc);
    }

    public static void removeDirt(MapLocation loc) throws GameActionException {
        Globals.RC.removeDirt(loc);
    }

    public static void resign() {
        Globals.RC.resign();
    }

    public static void throwRat() throws GameActionException {
        Globals.RC.throwRat();
    }

    public static void transferCheese(MapLocation loc, int amount) throws GameActionException {
        Globals.RC.transferCheese(loc, amount);
    }

    public static void turn(Direction dir) throws GameActionException {
        Globals.RC.turn(dir);
    }
}
