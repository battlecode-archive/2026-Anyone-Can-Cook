package bolognese.control.goals;

import bolognese.util.*;
import bolognese.control.*;
import bolognese.control.actions.Attack;
import bolognese.control.actions.Move;
import bolognese.impl.Comms;
import bolognese.impl.Globals;
import battlecode.common.*;

// IMPORTANT: Only call for baby rats. King rats should follow different logic
// Note: this class may have the unintended side effect of attacking king rats if they have lower hp than surrounding baby rats. This feels like acceptable behavior though...
public class FightBabyRat extends Goal {

    public static FightBabyRat FIGHT_BABY_RAT = new FightBabyRat();

    public static final int MAX_CHEESE_FOR_ATTACK = 16;
    public static final int MAX_EXTRA_DAMAGE = 4; // = sqrt(MAX_CHEESE_FOR_ATTACK)

    @Override
    public NodeDistribution getSubNodes() throws GameActionException {
        if (Globals.RC.isMovementReady()) {
            // First, do a greedy check to see if we can one tap a rat before moving
            if (Globals.RC.isActionReady()) {
                NodeDistribution greedyAttacks = getGreedyAttackDistribution();
                // Only return the greedy attacks if it contains an op
                if (greedyAttacks.size() > 0) {
                    return greedyAttacks;
                }
            }
            return getMoveMicroDistribution();
        }
        if (Globals.RC.isActionReady()) {
            return getAttackMicroDistribution();
        }
        return NodeDistribution.EMPTY;
    }

    // Attack a rat only if we can one tap it
    private NodeDistribution getGreedyAttackDistribution() {
        // Manually check the 3 adjacent locations
        NodeDistribution greedyAttacks = new NodeDistribution();
        MapLocation myLoc = Globals.RC.getLocation();
        Direction myDir = Globals.RC.getDirection();

        MapLocation attackLoc1 = myLoc.add(myDir);
        MapLocation attackLoc2 = myLoc.add(myDir.rotateLeft());
        MapLocation attackLoc3 = myLoc.add(myDir.rotateRight());

        int maxCheeseForAttacks = Math.min(MAX_CHEESE_FOR_ATTACK, Globals.RC.getAllCheese());

        // canAttack bundles together several checks
        // 1. can we see the loc
        // 2. is the loc adjacent (it should always be in our case here)
        // 3. is there a robot at the loc
        // 4. is that robot on the opponet's team
        try {
            if (Globals.RC.canAttack(attackLoc1)) {
                // extraDamage needed calculates the amount of damage on top of the base bite
                // needed to one-tap a rat
                // note that extraDamage calc might be negative, in which case the extraDamage
                // needed should be 0
                int extraDamageNeeded = Math.max(0,
                        Globals.RC.senseRobotAtLocation(attackLoc1).getHealth() - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                if (cheeseToOneTap <= maxCheeseForAttacks) {
                    greedyAttacks.putOrGet(Attack.get(attackLoc1, cheeseToOneTap).ID, 1);
                }
            }
            if (Globals.RC.canAttack(attackLoc2)) {
                int extraDamageNeeded = Math.max(0,
                        Globals.RC.senseRobotAtLocation(attackLoc2).getHealth() - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                if (cheeseToOneTap <= maxCheeseForAttacks) {
                    greedyAttacks.putOrGet(Attack.get(attackLoc2, cheeseToOneTap).ID, 1);
                }
            }
            if (Globals.RC.canAttack(attackLoc3)) {
                int extraDamageNeeded = Math.max(0,
                        Globals.RC.senseRobotAtLocation(attackLoc3).getHealth() - GameConstants.RAT_BITE_DAMAGE);
                int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
                if (cheeseToOneTap <= maxCheeseForAttacks) {
                    greedyAttacks.putOrGet(Attack.get(attackLoc3, cheeseToOneTap).ID, 1);
                }
            }
        } catch (Exception e) {
        }

        return greedyAttacks;
    }

    // Temporary: Emulate XSquare micro
    private NodeDistribution getMoveMicroDistribution() throws GameActionException {
        NodeDistribution moves = new NodeDistribution();
        final int ATTACK_PLUS_MOVE_RANGE = 5;
        Direction[] directions = Direction.values();
        MapLocation myLoc = Globals.RC.getLocation();

        FastSpatialStorage enemies = Globals.enemyBabyRats.getSpatialStorage();
        FastSpatialStorage allies = Globals.allyBabyRats.getSpatialStorage();

        int minDistanceToEnemyNoMove = enemies.getClosest(myLoc).distanceSquaredTo(myLoc);
        for (int i = directions.length; --i >= 0;) {
            if (!Globals.RC.canMove(directions[i]))
                continue;
            // This whole for loop is for figuring out the weight of a move
            int weight;
            MapLocation moveLoc = myLoc.add(directions[i]);

            // Variables XSquare takes into account (in priority order)
            // #1 Safe: quantified as having more allies within a certain range than enemies
            // #2 inRange: is an enemy in attacking range?
            // #3 minDistanceToEnemy: do we get closer to an enemy?
            // #4 dir == Direction.CENTER: save move cooldown whenever possible

            // Safe calculation
            // TODO: implement FastSpatialStorage.getNumLocsInRange()
            // XSquare micro uses these 2 metrics to determine how many allies there are

            // # allies that could probably be attacking the same targets as us
            // (the extra + 1 is including self)
            int noMoveSynchAllies = allies.getAllInRange(moveLoc, GameConstants.ATTACK_DISTANCE_SQUARED).size + 1;
            // # allies that could move to be attacking the same targets as us
            int moveSynchAllies = allies.getAllInRange(moveLoc, ATTACK_PLUS_MOVE_RANGE).size + 1;
            // # enemies that are attacking us
            int enemiesInRange = enemies.getAllInRange(moveLoc, GameConstants.ATTACK_DISTANCE_SQUARED).size;
            // # enemies that are can attack us if they move
            int enemiesInMoveRange = enemies.getAllInRange(moveLoc, ATTACK_PLUS_MOVE_RANGE).size;

            if (noMoveSynchAllies < enemiesInRange || enemiesInRange > 2) {
                weight = 0;
            } else if (enemiesInMoveRange > moveSynchAllies) {
                weight = 16;
            } else {
                weight = 32;
            }

            // inRange calculation
            if (enemiesInRange > 0) {
                weight += 8;
            }

            // minDistanceToEnemy calculation
            int minDistanceToEnemy = enemies.getClosest(myLoc).distanceSquaredTo(myLoc);
            if (minDistanceToEnemy < minDistanceToEnemyNoMove) {
                weight += 4;
            }

            // DIRECTION.CENTER calculation
            if (directions[i] == Direction.CENTER) {
                weight += 2;
            }
            moves.putOrGet(Move.get(directions[i]).ID, weight);
        }
        return moves;
    }

    // Pick enemy in attack range with lowest hp
    private NodeDistribution getAttackMicroDistribution() throws GameActionException {
        // Manually check the 3 adjacent locations
        NodeDistribution attacks = new NodeDistribution();
        MapLocation myLoc = Globals.RC.getLocation();
        Direction myDir = Globals.RC.getDirection();

        MapLocation attackLoc1 = myLoc.add(myDir);
        MapLocation attackLoc2 = myLoc.add(myDir.rotateLeft());
        MapLocation attackLoc3 = myLoc.add(myDir.rotateRight());

        int maxCheeseForAttacks = Math.min(MAX_CHEESE_FOR_ATTACK, Globals.RC.getAllCheese());

        // canAttack bundles together several checks
        // 1. can we see the loc
        // 2. is the loc adjacent (it should always be in our case here)
        // 3. is there a robot at the loc
        // 4. is that robot on the opponet's team
        if (Globals.RC.canAttack(attackLoc1)) {
            int biteCheeseAmount = 0;
            int hp = Globals.RC.senseRobotAtLocation(attackLoc1).getHealth();

            // Pick cheese amount to cleanly kill
            for (int d = GameConstants.RAT_BITE_DAMAGE; d <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE; ++d) {
                if (hp % d < 2 && (d - GameConstants.RAT_BITE_DAMAGE)
                        * (d - GameConstants.RAT_BITE_DAMAGE) <= maxCheeseForAttacks) {
                    biteCheeseAmount = (d - GameConstants.RAT_BITE_DAMAGE) * (d - GameConstants.RAT_BITE_DAMAGE);
                    break;
                }
            }

            // Pick cheese amount to get king rat to exactly 50 health (1 shot by trap)
            if (hp > TrapType.RAT_TRAP.damage + GameConstants.RAT_BITE_DAMAGE
                    && hp <= TrapType.RAT_TRAP.damage + GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE
                    && (hp - 60) * (hp - 60) <= maxCheeseForAttacks) {
                biteCheeseAmount = (hp - 60) * (hp - 60);
            }

            // Pick a cheese amount to 1-shot, 2-shot, etc
            for (int i = 1; i < MAX_EXTRA_DAMAGE; ++i) {
                if ((hp / i - GameConstants.RAT_BITE_DAMAGE) * (hp / i - GameConstants.RAT_BITE_DAMAGE)
                        * i <= maxCheeseForAttacks) {
                    biteCheeseAmount = (hp / i - GameConstants.RAT_BITE_DAMAGE)
                            * (hp / i - GameConstants.RAT_BITE_DAMAGE);
                    break;
                }
            }

            attacks.putOrGet(Attack.get(attackLoc1, biteCheeseAmount).ID, UnitType.BABY_RAT.getHealth() - hp);
        }
        if (Globals.RC.canAttack(attackLoc2)) {
            int biteCheeseAmount = 0;
            int hp = Globals.RC.senseRobotAtLocation(attackLoc2).getHealth();

            // Pick cheese amount to cleanly kill
            for (int d = GameConstants.RAT_BITE_DAMAGE; d <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE; ++d) {
                if (hp % d < 2 && (d - GameConstants.RAT_BITE_DAMAGE)
                        * (d - GameConstants.RAT_BITE_DAMAGE) <= maxCheeseForAttacks) {
                    biteCheeseAmount = (d - GameConstants.RAT_BITE_DAMAGE) * (d - GameConstants.RAT_BITE_DAMAGE);
                    break;
                }
            }

            // Pick cheese amount to get king rat to exactly 50 health (1 shot by trap)
            if (hp > TrapType.RAT_TRAP.damage + GameConstants.RAT_BITE_DAMAGE
                    && hp <= TrapType.RAT_TRAP.damage + GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE
                    && (hp - 60) * (hp - 60) <= maxCheeseForAttacks) {
                biteCheeseAmount = (hp - 60) * (hp - 60);
            }

            // Pick a cheese amount to 1-shot, 2-shot, etc
            for (int i = 1; i < MAX_EXTRA_DAMAGE; ++i) {
                if ((hp / i - GameConstants.RAT_BITE_DAMAGE) * (hp / i - GameConstants.RAT_BITE_DAMAGE)
                        * i <= maxCheeseForAttacks) {
                    biteCheeseAmount = (hp / i - GameConstants.RAT_BITE_DAMAGE)
                            * (hp / i - GameConstants.RAT_BITE_DAMAGE);
                    break;
                }
            }

            attacks.putOrGet(Attack.get(attackLoc2, biteCheeseAmount).ID, UnitType.BABY_RAT.getHealth() - hp);
        }
        if (Globals.RC.canAttack(attackLoc3)) {
            int biteCheeseAmount = 0;
            int hp = Globals.RC.senseRobotAtLocation(attackLoc3).getHealth();

            // Pick cheese amount to cleanly kill
            for (int d = GameConstants.RAT_BITE_DAMAGE; d <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE; ++d) {
                if (hp % d < 2 && (d - GameConstants.RAT_BITE_DAMAGE)
                        * (d - GameConstants.RAT_BITE_DAMAGE) <= maxCheeseForAttacks) {
                    biteCheeseAmount = (d - GameConstants.RAT_BITE_DAMAGE) * (d - GameConstants.RAT_BITE_DAMAGE);
                    break;
                }
            }

            // Pick cheese amount to get king rat to exactly 50 health (1 shot by trap)
            if (hp > TrapType.RAT_TRAP.damage + GameConstants.RAT_BITE_DAMAGE
                    && hp <= TrapType.RAT_TRAP.damage + GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE
                    && (hp - 60) * (hp - 60) <= maxCheeseForAttacks) {
                biteCheeseAmount = (hp - 60) * (hp - 60);
            }

            // Pick a cheese amount to 1-shot, 2-shot, etc
            for (int i = 1; i < MAX_EXTRA_DAMAGE; ++i) {
                if ((hp / i - GameConstants.RAT_BITE_DAMAGE) * (hp / i - GameConstants.RAT_BITE_DAMAGE)
                        * i <= maxCheeseForAttacks) {
                    biteCheeseAmount = (hp / i - GameConstants.RAT_BITE_DAMAGE)
                            * (hp / i - GameConstants.RAT_BITE_DAMAGE);
                    break;
                }
            }

            attacks.putOrGet(Attack.get(attackLoc3, biteCheeseAmount).ID, UnitType.BABY_RAT.getHealth() - hp);
        }
        return attacks;
    }

}
