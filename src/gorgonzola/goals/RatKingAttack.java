package gorgonzola.goals;

import gorgonzola.Globals;
import gorgonzola.Actions;
import battlecode.common.*;

public class RatKingAttack {
    public static final int MAX_EXTRA_DAMAGE = 6;

    // Note: evaluate only runs if canAttack == true
    public static void evaluate(int weight) throws GameActionException {
        if (!Globals.RC.isActionReady() || Globals.nearbyEnemies.get().getNumInCheby2(Direction.CENTER) == 0) {
            return;
        }

        MapLocation myLoc = Globals.RC.getLocation();
        MapLocation attackLoc1 = myLoc.translate(-2, -2);
        MapLocation attackLoc2 = myLoc.translate(-2, -1);
        MapLocation attackLoc3 = myLoc.translate(-2, 0);
        MapLocation attackLoc4 = myLoc.translate(-2, 1);
        MapLocation attackLoc5 = myLoc.translate(-2, 2);

        MapLocation attackLoc6 = myLoc.translate(-1, -2);
        MapLocation attackLoc7 = myLoc.translate(-1, 2);

        MapLocation attackLoc8 = myLoc.translate(0, -2);
        MapLocation attackLoc9 = myLoc.translate(0, 2);

        MapLocation attackLoc10 = myLoc.translate(1, -2);
        MapLocation attackLoc11 = myLoc.translate(1, 2);

        MapLocation attackLoc12 = myLoc.translate(2, -2);
        MapLocation attackLoc13 = myLoc.translate(2, -1);
        MapLocation attackLoc14 = myLoc.translate(2, 0);
        MapLocation attackLoc15 = myLoc.translate(2, 1);
        MapLocation attackLoc16 = myLoc.translate(2, 2);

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
                Globals.RC.setIndicatorString("Biting (one shot) with cheese " + cheeseToOneTap);
                if (Globals.RC.canAttack(attackLoc1, cheeseToOneTap))
                    Actions.pushAction((char) weight, Actions.ID.ATTACK, attackLoc1, cheeseToOneTap);
                return;
            }
        }
        if (Globals.RC.canAttack(attackLoc2)) {
            int hp = Globals.RC.senseRobotAtLocation(attackLoc2).getHealth();
            if (hp <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE) {
                int extraDamageNeeded = Math.max(0, hp - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                Globals.RC.setIndicatorString("Biting (one shot) with cheese " + cheeseToOneTap);
                if (Globals.RC.canAttack(attackLoc2, cheeseToOneTap))
                    Actions.pushAction((char) weight, Actions.ID.ATTACK, attackLoc2, cheeseToOneTap);
                return;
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
                Globals.RC.setIndicatorString("Biting (one shot) with cheese " + cheeseToOneTap);
                if (Globals.RC.canAttack(attackLoc3, cheeseToOneTap))
                    Actions.pushAction((char) weight, Actions.ID.ATTACK, attackLoc3, cheeseToOneTap);
                return;
            }
            if (bestHp < 0 || (hp > bestHp
                    && hp - GameConstants.RAT_BITE_DAMAGE - MAX_EXTRA_DAMAGE <= Globals.RC.getHealth())) {
                bestTarget = attackLoc3;
                bestHp = hp;
            }
        }
        if (Globals.RC.canAttack(attackLoc4)) {
            int hp = Globals.RC.senseRobotAtLocation(attackLoc4).getHealth();
            if (hp <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE) {
                int extraDamageNeeded = Math.max(0, hp - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                Globals.RC.setIndicatorString("Biting (one shot) with cheese " + cheeseToOneTap);
                if (Globals.RC.canAttack(attackLoc4, cheeseToOneTap))
                    Actions.pushAction((char) weight, Actions.ID.ATTACK, attackLoc4, cheeseToOneTap);
                return;
            }
            if (bestHp < 0 || (hp > bestHp
                    && hp - GameConstants.RAT_BITE_DAMAGE - MAX_EXTRA_DAMAGE <= Globals.RC.getHealth())) {
                bestTarget = attackLoc4;
                bestHp = hp;
            }
        }
        if (Globals.RC.canAttack(attackLoc5)) {
            int hp = Globals.RC.senseRobotAtLocation(attackLoc5).getHealth();
            if (hp <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE) {
                int extraDamageNeeded = Math.max(0, hp - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                Globals.RC.setIndicatorString("Biting (one shot) with cheese " + cheeseToOneTap);
                if (Globals.RC.canAttack(attackLoc5, cheeseToOneTap))
                    Actions.pushAction((char) weight, Actions.ID.ATTACK, attackLoc5, cheeseToOneTap);
                return;
            }
            if (bestHp < 0 || (hp > bestHp
                    && hp - GameConstants.RAT_BITE_DAMAGE - MAX_EXTRA_DAMAGE <= Globals.RC.getHealth())) {
                bestTarget = attackLoc5;
                bestHp = hp;
            }
        }
        if (Globals.RC.canAttack(attackLoc6)) {
            int hp = Globals.RC.senseRobotAtLocation(attackLoc6).getHealth();
            if (hp <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE) {
                int extraDamageNeeded = Math.max(0, hp - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                Globals.RC.setIndicatorString("Biting (one shot) with cheese " + cheeseToOneTap);
                if (Globals.RC.canAttack(attackLoc6, cheeseToOneTap))
                    Actions.pushAction((char) weight, Actions.ID.ATTACK, attackLoc6, cheeseToOneTap);
                return;
            }
            if (bestHp < 0 || (hp > bestHp
                    && hp - GameConstants.RAT_BITE_DAMAGE - MAX_EXTRA_DAMAGE <= Globals.RC.getHealth())) {
                bestTarget = attackLoc6;
                bestHp = hp;
            }
        }
        if (Globals.RC.canAttack(attackLoc7)) {
            int hp = Globals.RC.senseRobotAtLocation(attackLoc7).getHealth();
            if (hp <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE) {
                int extraDamageNeeded = Math.max(0, hp - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                Globals.RC.setIndicatorString("Biting (one shot) with cheese " + cheeseToOneTap);
                if (Globals.RC.canAttack(attackLoc7, cheeseToOneTap))
                    Actions.pushAction((char) weight, Actions.ID.ATTACK, attackLoc7, cheeseToOneTap);
                return;
            }
            if (bestHp < 0 || (hp > bestHp
                    && hp - GameConstants.RAT_BITE_DAMAGE - MAX_EXTRA_DAMAGE <= Globals.RC.getHealth())) {
                bestTarget = attackLoc7;
                bestHp = hp;
            }
        }
        if (Globals.RC.canAttack(attackLoc8)) {
            int hp = Globals.RC.senseRobotAtLocation(attackLoc8).getHealth();
            if (hp <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE) {
                int extraDamageNeeded = Math.max(0, hp - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                Globals.RC.setIndicatorString("Biting (one shot) with cheese " + cheeseToOneTap);
                if (Globals.RC.canAttack(attackLoc8, cheeseToOneTap))
                    Actions.pushAction((char) weight, Actions.ID.ATTACK, attackLoc8, cheeseToOneTap);
                return;
            }
            if (bestHp < 0 || (hp > bestHp
                    && hp - GameConstants.RAT_BITE_DAMAGE - MAX_EXTRA_DAMAGE <= Globals.RC.getHealth())) {
                bestTarget = attackLoc8;
                bestHp = hp;
            }
        }
        if (Globals.RC.canAttack(attackLoc9)) {
            int hp = Globals.RC.senseRobotAtLocation(attackLoc9).getHealth();
            if (hp <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE) {
                int extraDamageNeeded = Math.max(0, hp - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                Globals.RC.setIndicatorString("Biting (one shot) with cheese " + cheeseToOneTap);
                if (Globals.RC.canAttack(attackLoc9, cheeseToOneTap))
                    Actions.pushAction((char) weight, Actions.ID.ATTACK, attackLoc9, cheeseToOneTap);
                return;
            }
            if (bestHp < 0 || (hp > bestHp
                    && hp - GameConstants.RAT_BITE_DAMAGE - MAX_EXTRA_DAMAGE <= Globals.RC.getHealth())) {
                bestTarget = attackLoc9;
                bestHp = hp;
            }
        }
        if (Globals.RC.canAttack(attackLoc10)) {
            int hp = Globals.RC.senseRobotAtLocation(attackLoc10).getHealth();
            if (hp <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE) {
                int extraDamageNeeded = Math.max(0, hp - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                Globals.RC.setIndicatorString("Biting (one shot) with cheese " + cheeseToOneTap);
                if (Globals.RC.canAttack(attackLoc10, cheeseToOneTap))
                    Actions.pushAction((char) weight, Actions.ID.ATTACK, attackLoc10, cheeseToOneTap);
                return;
            }
            if (bestHp < 0 || (hp > bestHp
                    && hp - GameConstants.RAT_BITE_DAMAGE - MAX_EXTRA_DAMAGE <= Globals.RC.getHealth())) {
                bestTarget = attackLoc10;
                bestHp = hp;
            }
        }
        if (Globals.RC.canAttack(attackLoc11)) {
            int hp = Globals.RC.senseRobotAtLocation(attackLoc11).getHealth();
            if (hp <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE) {
                int extraDamageNeeded = Math.max(0, hp - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                Globals.RC.setIndicatorString("Biting (one shot) with cheese " + cheeseToOneTap);
                if (Globals.RC.canAttack(attackLoc11, cheeseToOneTap))
                    Actions.pushAction((char) weight, Actions.ID.ATTACK, attackLoc11, cheeseToOneTap);
                return;
            }
            if (bestHp < 0 || (hp > bestHp
                    && hp - GameConstants.RAT_BITE_DAMAGE - MAX_EXTRA_DAMAGE <= Globals.RC.getHealth())) {
                bestTarget = attackLoc11;
                bestHp = hp;
            }
        }
        if (Globals.RC.canAttack(attackLoc12)) {
            int hp = Globals.RC.senseRobotAtLocation(attackLoc12).getHealth();
            if (hp <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE) {
                int extraDamageNeeded = Math.max(0, hp - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                Globals.RC.setIndicatorString("Biting (one shot) with cheese " + cheeseToOneTap);
                if (Globals.RC.canAttack(attackLoc12, cheeseToOneTap))
                    Actions.pushAction((char) weight, Actions.ID.ATTACK, attackLoc12, cheeseToOneTap);
                return;
            }
            if (bestHp < 0 || (hp > bestHp
                    && hp - GameConstants.RAT_BITE_DAMAGE - MAX_EXTRA_DAMAGE <= Globals.RC.getHealth())) {
                bestTarget = attackLoc12;
                bestHp = hp;
            }
        }
        if (Globals.RC.canAttack(attackLoc13)) {
            int hp = Globals.RC.senseRobotAtLocation(attackLoc13).getHealth();
            if (hp <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE) {
                int extraDamageNeeded = Math.max(0, hp - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                Globals.RC.setIndicatorString("Biting (one shot) with cheese " + cheeseToOneTap);
                if (Globals.RC.canAttack(attackLoc13, cheeseToOneTap))
                    Actions.pushAction((char) weight, Actions.ID.ATTACK, attackLoc13, cheeseToOneTap);
                return;
            }
            if (bestHp < 0 || (hp > bestHp
                    && hp - GameConstants.RAT_BITE_DAMAGE - MAX_EXTRA_DAMAGE <= Globals.RC.getHealth())) {
                bestTarget = attackLoc13;
                bestHp = hp;
            }
        }
        if (Globals.RC.canAttack(attackLoc14)) {
            int hp = Globals.RC.senseRobotAtLocation(attackLoc14).getHealth();
            if (hp <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE) {
                int extraDamageNeeded = Math.max(0, hp - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                Globals.RC.setIndicatorString("Biting (one shot) with cheese " + cheeseToOneTap);
                if (Globals.RC.canAttack(attackLoc14, cheeseToOneTap))
                    Actions.pushAction((char) weight, Actions.ID.ATTACK, attackLoc14, cheeseToOneTap);
                return;
            }
            if (bestHp < 0 || (hp > bestHp
                    && hp - GameConstants.RAT_BITE_DAMAGE - MAX_EXTRA_DAMAGE <= Globals.RC.getHealth())) {
                bestTarget = attackLoc14;
                bestHp = hp;
            }
        }
        if (Globals.RC.canAttack(attackLoc15)) {
            int hp = Globals.RC.senseRobotAtLocation(attackLoc15).getHealth();
            if (hp <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE) {
                int extraDamageNeeded = Math.max(0, hp - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                Globals.RC.setIndicatorString("Biting (one shot) with cheese " + cheeseToOneTap);
                if (Globals.RC.canAttack(attackLoc15, cheeseToOneTap))
                    Actions.pushAction((char) weight, Actions.ID.ATTACK, attackLoc15, cheeseToOneTap);
                return;
            }
            if (bestHp < 0 || (hp > bestHp
                    && hp - GameConstants.RAT_BITE_DAMAGE - MAX_EXTRA_DAMAGE <= Globals.RC.getHealth())) {
                bestTarget = attackLoc15;
                bestHp = hp;
            }
        }
        if (Globals.RC.canAttack(attackLoc16)) {
            int hp = Globals.RC.senseRobotAtLocation(attackLoc16).getHealth();
            if (hp <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE) {
                int extraDamageNeeded = Math.max(0, hp - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                Globals.RC.setIndicatorString("Biting (one shot) with cheese " + cheeseToOneTap);
                if (Globals.RC.canAttack(attackLoc16, cheeseToOneTap))
                    Actions.pushAction((char) weight, Actions.ID.ATTACK, attackLoc16, cheeseToOneTap);
                return;
            }
            if (bestHp < 0 || (hp > bestHp
                    && hp - GameConstants.RAT_BITE_DAMAGE - MAX_EXTRA_DAMAGE <= Globals.RC.getHealth())) {
                bestTarget = attackLoc16;
                bestHp = hp;
            }
        }
        if (bestTarget == null) {
            return;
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
        if (Globals.RC.canAttack(bestTarget, cheese)) {
            Actions.pushAction((char) weight, Actions.ID.ATTACK, bestTarget, cheese);
        }
    }
}
