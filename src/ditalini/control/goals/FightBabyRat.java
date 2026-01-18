package ditalini.control.goals;

import ditalini.util.*;
import ditalini.control.*;
import ditalini.control.actions.*;
import ditalini.impl.Comms;
import ditalini.impl.Globals;

import battlecode.common.*;

// IMPORTANT: Only call for baby rats. King rats should follow different logic
// Note: this class may have the unintended side effect of attacking king rats if they have lower hp than surrounding baby rats. This feels like acceptable behavior though...
public class FightBabyRat extends Goal {

    public static FightBabyRat FIGHT_BABY_RAT = new FightBabyRat();

    public static final int MAX_CHEESE_FOR_ATTACK = 16;
    public static final int MAX_EXTRA_DAMAGE = 4; // = sqrt(MAX_CHEESE_FOR_ATTACK)
    public static final int MAX_BYTECODE = 10000;

    private final Attack[] attacks = new Attack[3];
    private final int[] attackWeights = new int[3];
    private final CarryRat[] grabs = new CarryRat[3];
    private final int[] grabWeights = new int[3];

    private final Node[] moves = new Node[9];
    private final int[] moveWeights = new int[9];

    @Override
    public NodeDistribution getSubNodes() throws GameActionException {
        if (Move.canMove()) {
            if (Globals.RC.getCarrying() != null) {
                // We are carrying a rat, do throw logic
                NodeDistribution frow = getThrowDistribution();
                if (frow.size() > 0) {
                    return frow;
                }
            } else if (Globals.RC.isActionReady()) {
                // Greedy grab (grabbing is good)
                NodeDistribution grabs = getGrabDistribution();
                if (grabs.size() > 0) {
                    return grabs;
                }
                // First, do a greedy check to see if we can one tap a rat before moving
                NodeDistribution greedyAttacks = getGreedyAttackDistribution();
                // Only return the greedy attacks if it contains an op
                if (greedyAttacks.size() > 0) {
                    return greedyAttacks;
                }
            }
            if (Clock.getBytecodesLeft() > MAX_BYTECODE) {
                return getMoveMicroDistribution();
            }
        }
        if (Globals.RC.getCarrying() != null) {
            // We are carrying a rat, do throw logic
            NodeDistribution frow = getThrowDistribution();
            if (frow.size() > 0) {
                return frow;
            }
        } else if (Globals.RC.isActionReady()) {
            NodeDistribution grabs = getGrabDistribution();
            if (grabs.size() > 0) {
                return grabs;
            }
            return getAttackMicroDistribution();
        }
        return NodeDistribution.EMPTY;
    }

    // We always want to grab a rat. Call this everywhere we want to grab.
    private NodeDistribution getGrabDistribution() throws GameActionException {
        boolean grabFound = false;

        grabWeights[0] = 0;
        grabWeights[1] = 0;
        grabWeights[2] = 0;

        // Manually check the 3 adjacent locations
        MapLocation myLoc = Globals.RC.getLocation();
        Direction myDir = Globals.RC.getDirection();

        MapLocation grabLoc1 = myLoc.add(myDir);
        MapLocation grabLoc2 = myLoc.add(myDir.rotateLeft());
        MapLocation grabLoc3 = myLoc.add(myDir.rotateRight());

        int maxCheeseForAttacks = Math.min(MAX_CHEESE_FOR_ATTACK, Globals.RC.getAllCheese());

        // canAttack bundles together several checks
        // 1. can we see the loc
        // 2. is the loc adjacent (it should always be in our case here)
        // 3. is there a robot at the loc
        // 4. is that robot on the opponet's team
        // canCarryRat just checks if that opponent matches the grab conditions
        if (Globals.RC.canAttack(grabLoc1) && Globals.RC.canCarryRat(grabLoc1)) {
            grabs[0] = CarryRat.get(grabLoc1);
            // We want to prioritize grabbing enemies with higher health (to take a bigger
            // hp chunk out of the enemy army)
            grabWeights[0] = Globals.RC.senseRobotAtLocation(grabLoc1).getHealth();
            grabFound = true;
        }
        if (Globals.RC.canAttack(grabLoc2) && Globals.RC.canCarryRat(grabLoc2)) {
            grabs[1] = CarryRat.get(grabLoc2);
            grabWeights[1] = Globals.RC.senseRobotAtLocation(grabLoc2).getHealth();
            grabFound = true;
        }
        if (Globals.RC.canAttack(grabLoc3) && Globals.RC.canCarryRat(grabLoc3)) {
            grabs[2] = CarryRat.get(grabLoc3);
            grabWeights[2] = Globals.RC.senseRobotAtLocation(grabLoc3).getHealth();
            grabFound = true;
        }

        if (grabFound) {
            return new NodeDistribution(grabs, grabWeights);
        } else {
            return NodeDistribution.EMPTY;
        }
    }

    // We always want to try to throw. Call this everywhere we want to throw
    private NodeDistribution getThrowDistribution() throws GameActionException {
        // Throwing logic is actually so easy
        // since there's only 1 decision to make: throw or not throw.
        // For now we won't worry about turning to target a throw
        // (we'll just assume moveMicro takes care of it)

        // Check 1: can we throw into an obstacle?

        // (note, thrown rat only moves 2 tiles in one turn. We can assume allies move
        // out of the way after 1 turn)
        Direction facingDir = Globals.RC.getDirection();
        MapLocation loc1 = Globals.RC.getLocation().add(facingDir);
        MapLocation loc2 = loc1.add(facingDir);
        if (!Globals.allyBabyRats.contains(loc1) && !Globals.allyBabyRats.contains(loc2) && Globals.RC.canThrowRat()) {
            return new NodeDistribution(ThrowRat.THROW_RAT, 1);
        }

        // Check 2: If we are about to drop a rat, throw it instead
        if (Globals.RC.getRoundNum() - CarryRat.GRAB_ROUND >= GameConstants.MAX_CARRY_DURATION
                && Globals.RC.canThrowRat()) {
            return new NodeDistribution(ThrowRat.THROW_RAT, 1);
        }
        return NodeDistribution.EMPTY;
    }

    // Attack a rat only if we can one tap it
    private NodeDistribution getGreedyAttackDistribution() throws GameActionException {
        // Debugger.info("getting greedy attack");

        boolean attackFound = false;

        attackWeights[0] = 0;
        attackWeights[1] = 0;
        attackWeights[2] = 0;

        // Manually check the 3 adjacent locations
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
            // extraDamage needed calculates the amount of damage on top of the base bite
            // needed to one-tap a rat
            // note that extraDamage calc might be negative, in which case the extraDamage
            // needed should be 0
            int extraDamageNeeded = Math.max(0,
                    Globals.RC.senseRobotAtLocation(attackLoc1).getHealth() - GameConstants.RAT_BITE_DAMAGE);
            int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
            if (cheeseToOneTap <= maxCheeseForAttacks) {
                attacks[0] = Attack.get(attackLoc1, cheeseToOneTap);
                attackWeights[0] = 1;
                attackFound = true;
            }
        }
        if (Globals.RC.canAttack(attackLoc2)) {
            int extraDamageNeeded = Math.max(0,
                    Globals.RC.senseRobotAtLocation(attackLoc2).getHealth() - GameConstants.RAT_BITE_DAMAGE);
            int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
            if (cheeseToOneTap <= maxCheeseForAttacks) {
                attacks[1] = Attack.get(attackLoc2, cheeseToOneTap);
                attackWeights[1] = 1;
                attackFound = true;
            }
        }
        if (Globals.RC.canAttack(attackLoc3)) {
            int extraDamageNeeded = Math.max(0,
                    Globals.RC.senseRobotAtLocation(attackLoc3).getHealth() - GameConstants.RAT_BITE_DAMAGE);
            int cheeseToOneTap = extraDamageNeeded * extraDamageNeeded;
            if (cheeseToOneTap <= maxCheeseForAttacks) {
                attacks[2] = Attack.get(attackLoc3, cheeseToOneTap);
                attackWeights[2] = 1;
                attackFound = true;
            }
        }

        if (attackFound) {
            return new NodeDistribution(attacks, attackWeights);
        } else {
            return NodeDistribution.EMPTY;
        }
    }

    /**
     * Our movement micro needs to be reworked to prioritize
     * 1. Our movement micro must pick a location AND a direction. The direction is
     * the direction we want to face at the end of the turn, and it's crucial to not
     * get grabbed. This may take extra bytecode, but the logic for direction
     * picking can be much simpler.
     * 2. Don't get grabbed. Detect all enemies within attack range. If they can
     * move to a position where they can grab us, we should basically never move
     * there. If there was a way to detect movement cooldown, that would be
     * invaluable here. Unfortunately though, we would have to calculate that
     * ourselves.
     * 3. Get a grab. If we can grab without moving, that's great and we should do
     * that + strafe to move away from enemies who could grab us.
     * 4. Prevent allies from getting grabbed. This involves getting the locations
     * of allies who have already moved (or allies who are carrying an enemy) in the
     * turn and moving to positions that
     * body-block their grabbable locations.
     * 5. Simplify biting-micro-movement. Only move to bite enemies who are at the
     * lowest ungrabbable hp. Don't take into account allies for bite micro.
     * 6. Throwing micro: If we can detect an enemy to throw at, pull the trigger.
     * If we detect a wall/dirt tile to throw at also probably pull the trigger
     * (some room for improvement here) to allow us to grab something else. If we
     * are about to drop our captive, throw.
     * 7. Bite-cheese decision-making. Top priority for damage threshold is to get
     * enemy hp to be less than our own hp (so we don't get grabbed)
     */
    private NodeDistribution getMoveMicroDistribution() throws GameActionException {
        // Debugger.resetClock(">>>>> move micro");
        Direction[] directions = Direction.values();
        final int ATTACK_PLUS_MOVE_RANGE = 5;
        MapLocation myLoc = Globals.RC.getLocation();

        FastSpatialStorage enemies = Globals.enemyBabyRats.getSpatialStorage();

        MapLocation closestEnemy = enemies.getClosest(myLoc);
        int minDistanceToEnemyNoMove = closestEnemy.distanceSquaredTo(myLoc);

        if (minDistanceToEnemyNoMove > ATTACK_PLUS_MOVE_RANGE) {
            return new NodeDistribution(PathfindMove.get(closestEnemy), 1);
        }

        FastSpatialStorage allies = Globals.allyBabyRats.getSpatialStorage();

        MapLocation[] nearestAllies = allies.getNClosest(myLoc, 4);
        MapLocation[] nearestEnemies = enemies.getNClosest(myLoc, 4);

        for (int i = directions.length; --i >= 0;) {
            if (!Move.get(directions[i]).canRun()) {
                moveWeights[i] = 0;
                continue;
            }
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
            int noMoveSynchAllies = 1;
            // # allies that could move to be attacking the same targets as us
            int moveSynchAllies = 1;
            // # enemies that are attacking us
            int enemiesInRange = 0;
            // # enemies that are can attack us if they move
            int enemiesInMoveRange = 0;

            // This massive ugly switch statement is to take bytecode usage from ~500 to ~85
            // per iteration
            switch (nearestAllies.length) {
                case 4:
                    int ally3 = nearestAllies[3].distanceSquaredTo(moveLoc);
                    if (ally3 < GameConstants.ATTACK_DISTANCE_SQUARED) {
                        ++noMoveSynchAllies;
                    }
                    if (ally3 < ATTACK_PLUS_MOVE_RANGE) {
                        ++moveSynchAllies;
                    }
                case 3:
                    int ally2 = nearestAllies[2].distanceSquaredTo(moveLoc);
                    if (ally2 < GameConstants.ATTACK_DISTANCE_SQUARED) {
                        ++noMoveSynchAllies;
                    }
                    if (ally2 < ATTACK_PLUS_MOVE_RANGE) {
                        ++moveSynchAllies;
                    }
                case 2:
                    int ally1 = nearestAllies[1].distanceSquaredTo(moveLoc);
                    if (ally1 < GameConstants.ATTACK_DISTANCE_SQUARED) {
                        ++noMoveSynchAllies;
                    }
                    if (ally1 < ATTACK_PLUS_MOVE_RANGE) {
                        ++moveSynchAllies;
                    }
                case 1:
                    int ally0 = nearestAllies[0].distanceSquaredTo(moveLoc);
                    if (ally0 < GameConstants.ATTACK_DISTANCE_SQUARED) {
                        ++noMoveSynchAllies;
                    }
                    if (ally0 < ATTACK_PLUS_MOVE_RANGE) {
                        ++moveSynchAllies;
                    }
                default:
                    break;
            }

            switch (nearestEnemies.length) {
                case 4:
                    int enemy3 = nearestEnemies[3].distanceSquaredTo(moveLoc);
                    if (enemy3 < GameConstants.ATTACK_DISTANCE_SQUARED) {
                        ++enemiesInRange;
                    }
                    if (enemy3 < ATTACK_PLUS_MOVE_RANGE) {
                        ++enemiesInMoveRange;
                    }
                case 3:
                    int enemy2 = nearestEnemies[2].distanceSquaredTo(moveLoc);
                    if (enemy2 < GameConstants.ATTACK_DISTANCE_SQUARED) {
                        ++enemiesInRange;
                    }
                    if (enemy2 < ATTACK_PLUS_MOVE_RANGE) {
                        ++enemiesInMoveRange;
                    }
                case 2:
                    int enemy1 = nearestEnemies[1].distanceSquaredTo(moveLoc);
                    if (enemy1 < GameConstants.ATTACK_DISTANCE_SQUARED) {
                        ++enemiesInRange;
                    }
                    if (enemy1 < ATTACK_PLUS_MOVE_RANGE) {
                        ++enemiesInMoveRange;
                    }
                case 1:
                    int enemy0 = nearestEnemies[0].distanceSquaredTo(moveLoc);
                    if (enemy0 < GameConstants.ATTACK_DISTANCE_SQUARED) {
                        ++enemiesInRange;
                    }
                    if (enemy0 < ATTACK_PLUS_MOVE_RANGE) {
                        ++enemiesInMoveRange;
                    }
                default:
                    break;
            }
            // Debugger.setDebugString("noMoveSynchAllies: " + noMoveSynchAllies + ",
            // moveSynchAllies: " + moveSynchAllies
            // + ", enemiesInRange: " + enemiesInRange + ", enemiesInMoveRange: " +
            // enemiesInMoveRange);
            if (noMoveSynchAllies < enemiesInRange || enemiesInRange > 2) {
                weight = 0;
                // Globals.RC.setIndicatorDot(moveLoc, 255, 0, 0);
            } else if (enemiesInMoveRange > moveSynchAllies) {
                weight = 16;
                // Globals.RC.setIndicatorDot(moveLoc, 0, 128, 0);
            } else {
                weight = 32;
                // Globals.RC.setIndicatorDot(moveLoc, 0, 255, 0);
            }

            // inRange calculation
            if (enemiesInRange > 0) {
                weight += 8;
                // Globals.RC.setIndicatorDot(moveLoc, 0, 64, 0);
            }

            // ADDITION: make sure we can see the closest enemy
            Direction newDirection = myLoc.directionTo(moveLoc);
            if (directions[i] == Direction.CENTER) {
                newDirection = Globals.RC.getDirection();
            }
            if (Globals.canSee90(moveLoc, newDirection, closestEnemy)) {
                weight += 4;
                // Globals.RC.setIndicatorDot(moveLoc, 0, 32, 0);
            }

            // minDistanceToEnemy calculation
            int minDistanceToEnemy = closestEnemy.distanceSquaredTo(moveLoc);
            // Debugger.showClock("Attack heuristics " + noMoveSynchAllies + " " +
            // moveSynchAllies + " " + enemiesInRange
            // + " " + enemiesInMoveRange + " " + minDistanceToEnemy);
            if (minDistanceToEnemy < minDistanceToEnemyNoMove) {
                weight += 2;
                // Globals.RC.setIndicatorDot(moveLoc, 0, 16, 0);
            }

            // DIRECTION.CENTER calculation
            if (Move.MOVES[i].goalDir == Direction.CENTER) {
                weight += 1;
                // Globals.RC.setIndicatorDot(moveLoc, 0, 8, 0);
            }
            // Debugger.showClock("Added dir " + directions[i] + " with weight " + weight);

            // If move is Direction.CENTER, try to turn to face the nearest enemy
            // TODO: if we never want to strafe, we need to move this check somewhere else
            if (Move.MOVES[i].goalDir == Direction.CENTER && Globals.RC.canTurn()
                    && !myLoc.equals(closestEnemy) && Globals.RC.getDirection() != myLoc.directionTo(closestEnemy)) {
                moves[i] = Turn.get(myLoc.directionTo(closestEnemy));
                moveWeights[i] = weight;
            } else {
                moves[i] = Move.get(directions[i]);
                moveWeights[i] = weight;
            }
        }
        // Debugger.showClock("Done");
        return new NodeDistribution(moves, moveWeights);
    }

    // Pick enemy in attack range with lowest hp
    private NodeDistribution getAttackMicroDistribution() throws GameActionException {
        // Debugger.resetClock(">>>>> attack micro");
        // Manually check the 3 adjacent locations
        MapLocation myLoc = Globals.RC.getLocation();
        Direction myDir = Globals.RC.getDirection();

        attackWeights[0] = 0;
        attackWeights[1] = 0;
        attackWeights[2] = 0;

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
            // Debugger.showClock("Can attack 1");
            int biteCheeseAmount = 0;
            int hp = Globals.RC.senseRobotAtLocation(attackLoc1).getHealth();

            // Pick cheese amount to cleanly kill
            for (int d = GameConstants.RAT_BITE_DAMAGE; d <= GameConstants.RAT_BITE_DAMAGE + MAX_EXTRA_DAMAGE; ++d) {
                // Debugger.showClock("1a: Trying damabage " + d);
                if (hp % d < 2 && (d - GameConstants.RAT_BITE_DAMAGE)
                        * (d - GameConstants.RAT_BITE_DAMAGE) <= maxCheeseForAttacks) {
                    biteCheeseAmount = (d - GameConstants.RAT_BITE_DAMAGE) * (d - GameConstants.RAT_BITE_DAMAGE);
                    // Debugger.showClock("set cheese amount " + biteCheeseAmount);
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

            attacks[0] = Attack.get(attackLoc1, biteCheeseAmount);
            attackWeights[0] = UnitType.BABY_RAT.getHealth() - hp + 1;
        }
        if (Globals.RC.canAttack(attackLoc2)) {
            // Debugger.showClock("Can attack 2");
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

            // Debugger.showClock("Adding attack loc 2: " + Attack.get(attackLoc2,
            // biteCheeseAmount));
            attacks[1] = Attack.get(attackLoc2, biteCheeseAmount);
            attackWeights[1] = UnitType.BABY_RAT.getHealth() - hp + 1;
        }
        if (Globals.RC.canAttack(attackLoc3)) {
            // Debugger.showClock("Can attack 3");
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

            // Debugger.showClock("Adding attack loc 3: " + Attack.get(attackLoc3,
            // biteCheeseAmount));
            attacks[2] = Attack.get(attackLoc3, biteCheeseAmount);
            attackWeights[2] = UnitType.BABY_RAT.getHealth() - hp + 1;
        }
        // Debugger.showClock("Returning " + attacks);
        // Debugger.showClock("Done");
        return new NodeDistribution(attacks, attackWeights);
    }

}
