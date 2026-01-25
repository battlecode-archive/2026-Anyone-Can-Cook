package gorgonzola.goals;

import gorgonzola.Globals;
import gorgonzola.util.FastMath;
import gorgonzola.Actions;
import battlecode.common.*;

public class Attack {
    public static final int MAX_EXTRA_DAMAGE = 6;
    private static int grabRound = 0;

    public static boolean canAttack() throws GameActionException {
        MapLocation myLoc = Globals.RC.getLocation();
        Direction myDir = Globals.RC.getDirection();
        MapLocation attackLoc1 = myLoc.add(myDir);
        MapLocation attackLoc2 = myLoc.add(myDir.rotateLeft());
        MapLocation attackLoc3 = myLoc.add(myDir.rotateRight());
        if (Globals.RC.getCarrying() == null) {
            // Returns true if there's an enemy in attack range
            // Just manually check the three MapLocations
            return (Globals.RC.isActionReady() && (Globals.RC.canAttack(attackLoc1) || Globals.RC.canAttack(attackLoc2)
                    || Globals.RC.canAttack(attackLoc3)));
        } else {
            // If we are carrying a rat, only throw it if we see a wall or enemy it would
            // hit
            Direction facingDir = Globals.RC.getDirection();
            MapLocation throwLoc = Globals.RC.getLocation().add(facingDir).add(facingDir);
            if (Globals.RC.onTheMap(throwLoc)) {
                RobotInfo r = Globals.RC.senseRobotAtLocation(throwLoc);
                if ((!Globals.RC.senseMapInfo(throwLoc).isPassable()
                        || (r != null && r.getTeam() != Globals.RC.getTeam()))
                        && Globals.RC.canThrowRat()) {
                    return true;
                }

                // If we are about to drop a rat, throw it instead
                if (Globals.RC.getRoundNum() - grabRound >= GameConstants.MAX_CARRY_DURATION
                        && Globals.RC.canThrowRat() && (r != null && r.getTeam() != Globals.RC.getTeam())) {
                    return true;
                }
            }
            // Remember, we can still attack if we are carrying an enemy lol
            if (Globals.RC.isActionReady() && (Globals.RC.canAttack(attackLoc1) || Globals.RC.canAttack(attackLoc2)
                    || Globals.RC.canAttack(attackLoc3))) {
                return true;
            }

            // Place a trap when we are cheby 2 away from an enemy
            MapLocation nearestEnemy = Globals.nearbyEnemies.get().getNearest();
            if (nearestEnemy != null && FastMath.chebyshevDistance(nearestEnemy, myLoc) <= 3) {
                MapLocation trapLocation = myLoc.add(myLoc.directionTo(nearestEnemy));
                if (Globals.RC.canPlaceRatTrap(trapLocation)) {
                    Actions.pushAction(Character.MAX_VALUE, Actions.ID.PLACE_RAT_TRAP, trapLocation);
                }
            }
            return false;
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

            if (Globals.RC.canCarryRat(attackLoc1)
                    && Globals.RC.senseRobotAtLocation(attackLoc1).getTeam() != Globals.RC.getTeam()) {
                grabLoc = attackLoc1;
                highestHp = Globals.RC.senseRobotAtLocation(grabLoc).getHealth();
            }
            if (Globals.RC.canCarryRat(attackLoc2)
                    && Globals.RC.senseRobotAtLocation(attackLoc2).getTeam() != Globals.RC.getTeam()
                    && Globals.RC.senseRobotAtLocation(attackLoc2).getHealth() > highestHp) {
                grabLoc = attackLoc2;
                highestHp = Globals.RC.senseRobotAtLocation(grabLoc).getHealth();
            }
            if (Globals.RC.canCarryRat(attackLoc3)
                    && Globals.RC.senseRobotAtLocation(attackLoc3).getTeam() != Globals.RC.getTeam()
                    && Globals.RC.senseRobotAtLocation(attackLoc3).getHealth() > highestHp) {
                grabLoc = attackLoc3;
                highestHp = Globals.RC.senseRobotAtLocation(grabLoc).getHealth();
            }

            // If we found a grab target, pull the trigger
            if (grabLoc != null) {
                grabRound = Globals.RC.getRoundNum();
                Actions.pushAction((char) weight, Actions.ID.CARRY_RAT, grabLoc);
                return;
            }

            // Otherwise, bite an enemy
            bite(weight);

        } else {
            // canAttack == true, so just throw if possible lol
            if (Globals.RC.canThrowRat()) {
                Actions.pushAction((char) weight, Actions.ID.THROW_RAT);
                return;
            }
            // Otherwise, bite an enemy
            bite(weight);
        }
    }

    private static void bite(int weight) throws GameActionException {
        MapLocation myLoc = Globals.RC.getLocation();
        Direction myDir = Globals.RC.getDirection();
        MapLocation attackLoc1 = myLoc.add(myDir);
        MapLocation attackLoc2 = myLoc.add(myDir.rotateLeft());
        MapLocation attackLoc3 = myLoc.add(myDir.rotateRight());
        // Priority #1 one-tap an enemy
        // Priority #2 get an enemy below our health (for grab purposes)
        // Priority #3 get an enemy within kill range for throwing (32) or kill range
        // for traps (50)
        // Priority #4 get an enemy within a clean number of bites to kill (clean
        // multiples of 10-16)
        MapLocation bestTarget = null;
        int bestHp = -1;
        if (Globals.RC.canAttack(attackLoc1)) {
            bestTarget = attackLoc1;
            bestHp = Globals.RC.senseRobotAtLocation(attackLoc1).getHealth();
            if (bestHp <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE) {
                int extraDamageNeeded = Math.max(0, bestHp - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                if (cheeseToOneTap <= Globals.RC.getAllCheese()) {
                    Globals.RC.setIndicatorString("Biting (one shot) with cheese " + cheeseToOneTap);
                    Actions.pushAction((char) weight, Actions.ID.ATTACK, attackLoc1, cheeseToOneTap);
                    return;
                }
            }
        }
        if (Globals.RC.canAttack(attackLoc2)) {
            int hp = Globals.RC.senseRobotAtLocation(attackLoc2).getHealth();
            if (hp <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE) {
                int extraDamageNeeded = Math.max(0, hp - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                if (cheeseToOneTap <= Globals.RC.getAllCheese()) {
                    Globals.RC.setIndicatorString("Biting (one shot) with cheese " + cheeseToOneTap);
                    Actions.pushAction((char) weight, Actions.ID.ATTACK, attackLoc2, cheeseToOneTap);
                    return;
                }
            }
            if (bestHp < 0 || (hp > bestHp
                    && hp - GameConstants.RAT_BITE_DAMAGE - MAX_EXTRA_DAMAGE <= Globals.RC.getHealth())) {
                bestTarget = attackLoc2;
                bestHp = hp;
            }
        }
        if (Globals.RC.canAttack(attackLoc3)) {
            int hp = Globals.RC.senseRobotAtLocation(attackLoc3).getHealth();
            if (hp <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE) {
                int extraDamageNeeded = Math.max(0, hp - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                if (cheeseToOneTap <= Globals.RC.getAllCheese()) {
                    Globals.RC.setIndicatorString("Biting (one shot) with cheese " + cheeseToOneTap);
                    Actions.pushAction((char) weight, Actions.ID.ATTACK, attackLoc3, cheeseToOneTap);
                    return;
                }
            }
            if (bestHp < 0 || (hp > bestHp
                    && hp - GameConstants.RAT_BITE_DAMAGE - MAX_EXTRA_DAMAGE <= Globals.RC.getHealth())) {
                bestTarget = attackLoc3;
                bestHp = hp;
            }
        }

        // We have our best target and its hp now.
        // Figure out how much damage we want to deal
        int damage = 10;
        if (bestHp >= Globals.RC.getHealth()
                && bestHp - Globals.RC.getHealth() < GameConstants.RAT_BITE_DAMAGE +
                        MAX_EXTRA_DAMAGE) {
            damage = Math.max(bestHp - Globals.RC.getHealth(), GameConstants.RAT_BITE_DAMAGE);
        }
        // Ignore priorities 3 and 4 for now
        int cheese = Math.min((damage - GameConstants.RAT_BITE_DAMAGE) * (damage - GameConstants.RAT_BITE_DAMAGE),
                Globals.RC.getAllCheese());
        // Globals.RC.setIndicatorString("Biting (no one shot) with cheese "+cheese);
        Actions.pushAction((char) weight, Actions.ID.ATTACK, bestTarget, cheese);
    }
}
