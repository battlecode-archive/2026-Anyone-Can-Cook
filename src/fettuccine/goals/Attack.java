package fettuccine.goals;

import fettuccine.Globals;
import fettuccine.Actions;
import fettuccine.util.FastMath;
import battlecode.common.*;

public class Attack {
    public static final int MAX_CHEESE_FOR_ATTACK = 36;
    private static int grabRound = 0;

    public static boolean canAttack() throws GameActionException {
        if (Globals.RC.getCarrying() == null) {
            // Returns true if there's an enemy in attack range
            // Just manually check the three MapLocations
            MapLocation myLoc = Globals.RC.getLocation();
            Direction myDir = Globals.RC.getDirection();
            MapLocation attackLoc1 = myLoc.add(myDir);
            MapLocation attackLoc2 = myLoc.add(myDir.rotateLeft());
            MapLocation attackLoc3 = myLoc.add(myDir.rotateRight());
            return (Globals.RC.canAttack(attackLoc1) || Globals.RC.canAttack(attackLoc2)
                    || Globals.RC.canAttack(attackLoc3));
        } else {
            // If we are carrying a rat, only throw it if we see a wall or enemy it would
            // hit
            Direction facingDir = Globals.RC.getDirection();
            MapLocation throwLoc = Globals.RC.getLocation().add(facingDir).add(facingDir);
            if ((!Globals.RC.senseMapInfo(throwLoc).isPassable()
                    || Globals.RC.senseRobotAtLocation(throwLoc).getTeam() != Globals.RC.getTeam())
                    && Globals.RC.canThrowRat()) {
                return true;
            }

            // If we are about to drop a rat, throw it instead
            return (Globals.RC.getRoundNum() - grabRound >= GameConstants.MAX_CARRY_DURATION
                    && Globals.RC.canThrowRat());
        }
    }

    // Note: evaluate only runs if canAttack == true
    public static void evaluate(int weight) throws GameActionException {
        if (Globals.RC.getCarrying() == null) {
            MapLocation myLoc = Globals.RC.getLocation();
            Direction myDir = Globals.RC.getDirection();
            MapLocation attackLoc1 = myLoc.add(myDir);
            MapLocation attackLoc2 = myLoc.add(myDir.rotateLeft());
            MapLocation attackLoc3 = myLoc.add(myDir.rotateRight());
            // Grabbing > Biting
            // Pick the location with the highest weight that we can grab
            MapLocation grabLoc = null;
            int highestHp = 0;
            if (Globals.RC.canCarryRat(attackLoc1)) {
                grabLoc = attackLoc1;
                highestHp = Globals.RC.senseRobotAtLocation(grabLoc).getHealth();
            }
            if (Globals.RC.canCarryRat(attackLoc2)
                    && Globals.RC.senseRobotAtLocation(attackLoc2).getHealth() > highestHp) {
                grabLoc = attackLoc2;
                highestHp = Globals.RC.senseRobotAtLocation(grabLoc).getHealth();
            }
            if (Globals.RC.canCarryRat(attackLoc3)
                    && Globals.RC.senseRobotAtLocation(attackLoc3).getHealth() > highestHp) {
                grabLoc = attackLoc3;
                highestHp = Globals.RC.senseRobotAtLocation(grabLoc).getHealth();
            }

            // If we found a grab target, pull the trigger
            if (grabLoc != null) {
                Globals.RC.carryRat(grabLoc);
                grabRound = Globals.RC.getRoundNum();
            }
        } else {
            // canAttack == true, so just throw it lol
            Globals.RC.throwRat();
        }
    }
}
