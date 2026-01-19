package fettuccine.goals;

import fettuccine.Globals;
import fettuccine.Actions;
import fettuccine.util.FastMath;
import battlecode.common.*;

public class FightBabyRat {

    public static final int HURT_HP = 15;
    static boolean alwaysInRange = false;

    public static void evaluate(int weight) throws GameActionException {
        // there are a few different cases we want to consider
        // #1 are we carrying a rat?
        if (Globals.RC.getCarrying() == null) {
            // Not carrying a rat

            int chebyshevDistance = 0;
            switch (chebyshevDistance) {
                case 0:
                    // something is majorly wrong
                    // FIXME remove resign
                    Actions.pushAction(Character.MAX_VALUE, Actions.ID.RESIGN);
                    break;
                case 1:
                    // Nearest enemy is adjacent
                    // Execute grab micro
                    // TODO: change from standard XSquare micro to specialized grab micro
                    if (Attack.canAttack()) {
                        Attack.evaluate(weight);
                    } else if (Actions.canMove() && Actions.canTurn()) {
                        standardXSquareMicro(weight);
                    } else if (Actions.canTurn()) {
                        // If we can't move, turn to face enemy
                        Actions.pushAction((char) weight, Actions.ID.TURN, getBestTurnDir(Globals.RC.getLocation()));
                    } else {
                        Actions.pushAction((char) weight, Actions.ID.END_TURN);
                    }
                    break;
                case 2:
                    // Nearest enemy is a move away
                    // Excecute standard XSquare micro
                    if (Attack.canAttack()) {
                        Attack.evaluate(weight);
                    } else if (Actions.canMove() && Actions.canTurn()) {
                        standardXSquareMicro(weight);
                    } else if (Actions.canTurn()) {
                        // If we can't move, turn to face enemy
                        Actions.pushAction((char) weight, Actions.ID.TURN, getBestTurnDir(Globals.RC.getLocation()));
                    } else {
                        Actions.pushAction((char) weight, Actions.ID.END_TURN);
                    }
                    break;
                case 3:
                    // Nearest enemy is 2 moves away
                    // Maintain 2-move distance
                    if (Actions.canMove() && Actions.canTurn()) {
                        maintainTwoMoveDistance(weight);
                    } else if (Actions.canTurn()) {
                        // If we can't move, turn to face enemy
                        Actions.pushAction((char) weight, Actions.ID.TURN, getBestTurnDir(Globals.RC.getLocation()));
                    } else {
                        Actions.pushAction((char) weight, Actions.ID.END_TURN);
                    }
                    break;
                case 4:
                    // Nearest enemy is 3 moves away
                    // Move into 2-move distance
                    if (Actions.canMove() && Globals.RC.isTurningReady()) {
                        maintainTwoMoveDistance(weight);
                    } else if (Actions.canTurn()) {
                        // If we can't move, turn to face enemy
                        Actions.pushAction((char) weight, Actions.ID.TURN, getBestTurnDir(Globals.RC.getLocation()));
                    } else {
                        Actions.pushAction((char) weight, Actions.ID.END_TURN);
                    }
                    break;
                default:
                    // Move towards nearest enemy
                    // TODO: change to make repositioning smarter
                    MapLocation nearestEnemy = null;
                    BugNavGoal.evaluate(weight, nearestEnemy);
                    break;
            }
        } else {
            // Carrying a rat
            // TODO: change from standard XSquare micro to specialized throw micro
            if (Attack.canAttack()) {
                Attack.evaluate(weight);
            } else if (Actions.canMove() && Actions.canTurn()) {
                standardXSquareMicro(weight);
            } else if (Actions.canTurn()) {
                // If we can't move, turn to face enemy
                Actions.pushAction((char) weight, Actions.ID.TURN, getBestTurnDir(Globals.RC.getLocation()));
            } else {
                Actions.pushAction((char) weight, Actions.ID.END_TURN);
            }
        }
    }

    private static void standardXSquareMicro(int weight) {
        // Get the best movement direction
        MicroInfo2 microCenter = new MicroInfo2(Direction.CENTER);
        MicroInfo2 microNorth = new MicroInfo2(Direction.NORTH);
        MicroInfo2 microNorthEast = new MicroInfo2(Direction.NORTHEAST);
        MicroInfo2 microEast = new MicroInfo2(Direction.EAST);
        MicroInfo2 microSouthEast = new MicroInfo2(Direction.SOUTHEAST);
        MicroInfo2 microSouth = new MicroInfo2(Direction.SOUTH);
        MicroInfo2 microSouthWest = new MicroInfo2(Direction.SOUTHWEST);
        MicroInfo2 microWest = new MicroInfo2(Direction.WEST);
        MicroInfo2 microNorthWest = new MicroInfo2(Direction.NORTHWEST);

        alwaysInRange = false;
        if (!Globals.RC.isActionReady())
            alwaysInRange = true;
        if (Globals.RC.getHealth() <= HURT_HP)
            alwaysInRange = true;

        MicroInfo2 bestMicro = microCenter;
        if (microNorth.isBetter(bestMicro))
            bestMicro = microNorth;
        if (microNorthEast.isBetter(bestMicro))
            bestMicro = microNorthEast;
        if (microEast.isBetter(bestMicro))
            bestMicro = microEast;
        if (microSouthEast.isBetter(bestMicro))
            bestMicro = microSouthEast;
        if (microSouth.isBetter(bestMicro))
            bestMicro = microSouth;
        if (microSouthWest.isBetter(bestMicro))
            bestMicro = microSouthWest;
        if (microWest.isBetter(bestMicro))
            bestMicro = microWest;
        if (microNorthWest.isBetter(bestMicro))
            bestMicro = microNorthWest;

        Direction bestTurnDir = getBestTurnDir(Globals.RC.getLocation().add(bestMicro.dir));

        Actions.pushAction((char) weight, Actions.ID.STRAFE, bestMicro.dir, bestTurnDir);
    }

    // This microInfo is specifically for movement when the closest enemy is
    // currently chebyshev 2
    static class MicroInfo2 {
        Direction dir;
        MapLocation myLoc;
        boolean canMove = true;
        int minDistanceToEnemy = 99999;
        int moveNumEnemiesCheby1 = 0;
        int moveNumEnemiesCheby2 = 0;

        int moveNumAlliesCheby1 = 1;
        int moveNumAlliesCheby2 = 1;

        public MicroInfo2(Direction dir_) {
            dir = dir;
            myLoc = Globals.RC.getLocation();
            if (dir != Direction.CENTER && !Globals.RC.canMove(dir))
                canMove = false;

            updateEnemies();
            updateAllies();
        }

        void updateEnemies() {
            if (!canMove)
                return;
            MapLocation[] enemiesCheby3 = null;
            int numEnemiesCheby3 = 0;
            MapLocation[] enemiesCheby2 = null;
            int numEnemiesCheby2 = 0;
            MapLocation[] enemiesCheby1 = null;
            int numEnemiesCheby1 = 0;
            if (dir == Direction.CENTER) {
                moveNumEnemiesCheby1 = numEnemiesCheby1;
                moveNumEnemiesCheby2 = numEnemiesCheby2;
                return;
            }
            // Max iterations = 24
            for (int i = numEnemiesCheby3; --i >= 0;) {
                Direction d = myLoc.directionTo(enemiesCheby3[i]);
                int dif = d.getDeltaX() * dir.getDeltaX() + d.getDeltaY() * dir.getDeltaY();
                if (dif > 0) {
                    ++moveNumEnemiesCheby2;
                }
            }
            // Max iterations = 16
            for (int i = numEnemiesCheby2; --i >= 0;) {
                Direction d = myLoc.directionTo(enemiesCheby2[i]);
                int dif = d.getDeltaX() * dir.getDeltaX() + d.getDeltaY() * dir.getDeltaY();
                if (dif > 0) {
                    ++moveNumEnemiesCheby1;
                }
                if (dif == 0) {
                    ++moveNumEnemiesCheby2;
                }
            }
            // Max iterations = 8
            for (int i = numEnemiesCheby1; --i >= 0;) {
                Direction d = myLoc.directionTo(enemiesCheby1[i]);
                int dif = d.getDeltaX() * dir.getDeltaX() + d.getDeltaY() * dir.getDeltaY();
                if (dif >= 0) {
                    ++moveNumEnemiesCheby1;
                }
                if (dif < 0) {
                    ++moveNumEnemiesCheby2;
                }
            }

            if (moveNumEnemiesCheby2 > 0) {
                minDistanceToEnemy = 2;
            }
            if (moveNumEnemiesCheby1 > 0) {
                minDistanceToEnemy = 1;
            }
        }

        void updateAllies() {
            if (!canMove)
                return;
            MapLocation[] alliesCheby3 = null;
            int numAlliesCheby3 = 0;
            MapLocation[] alliesCheby2 = null;
            int numAlliesCheby2 = 0;
            MapLocation[] alliesCheby1 = null;
            int numAlliesCheby1 = 0;
            if (dir == Direction.CENTER) {
                moveNumAlliesCheby1 = numAlliesCheby1 + 1;
                moveNumAlliesCheby2 = numAlliesCheby2 + 1;
            }
            for (int i = numAlliesCheby3; --i >= 0;) {
                Direction d = myLoc.directionTo(alliesCheby3[i]);
                int dif = d.getDeltaX() * dir.getDeltaX() + d.getDeltaY() * dir.getDeltaY();
                if (dif > 0) {
                    ++moveNumAlliesCheby2;
                }
            }
            for (int i = numAlliesCheby2; --i >= 0;) {
                Direction d = myLoc.directionTo(alliesCheby2[i]);
                int dif = d.getDeltaX() * dir.getDeltaX() + d.getDeltaY() * dir.getDeltaY();
                if (dif > 0) {
                    ++moveNumAlliesCheby1;
                }
                if (dif == 0) {
                    ++moveNumAlliesCheby2;
                }
            }
            for (int i = numAlliesCheby1; --i >= 0;) {
                Direction d = myLoc.directionTo(alliesCheby1[i]);
                int dif = d.getDeltaX() * dir.getDeltaX() + d.getDeltaY() * dir.getDeltaY();
                if (dif >= 0) {
                    ++moveNumAlliesCheby1;
                }
                if (dif < 0) {
                    ++moveNumAlliesCheby2;
                }
            }
        }

        int safe() {
            if (!canMove)
                return -1;
            if (moveNumAlliesCheby1 <= 1)
                return 0;
            if (moveNumEnemiesCheby1 > 2)
                return 0;
            if (moveNumEnemiesCheby2 > moveNumAlliesCheby2)
                return 1;
            return 2;
        }

        boolean inRange() {
            if (alwaysInRange)
                return true;
            return moveNumAlliesCheby1 > 0;
        }

        /**
         * Comparator to choose which direction to move during micro.
         */
        boolean isBetter(MicroInfo2 M) {

            if (safe() > M.safe())
                return true;
            if (safe() < M.safe())
                return false;

            if (inRange() && !M.inRange())
                return true;
            if (!inRange() && M.inRange())
                return false;

            if (!inRange()) {
                if (minDistanceToEnemy < M.minDistanceToEnemy)
                    return true;
                if (minDistanceToEnemy > M.minDistanceToEnemy)
                    return false;
            }

            if (minDistanceToEnemy < M.minDistanceToEnemy)
                return true;
            if (minDistanceToEnemy > M.minDistanceToEnemy)
                return false;

            if (dir == Direction.CENTER)
                return true;
            if (M.dir == Direction.CENTER)
                return false;

            return true;
        }
    }

    // TODO: add behavior to expand a 'wall'
    private static void maintainTwoMoveDistance(int weight) {
        // To maintain 2 move distance
        // To do this, take into account each enemy and move to favor staying
        // chebyshev-3 away from them
        // If that's not completely possible, prioritize chebyshev-4 over chebyshev-2

        MapLocation enemy1 = null;
        MapLocation enemy2 = null;
        MapLocation enemy3 = null;
        int numEnemies = 0;

        Direction[] directions = Direction.values();
        MapLocation myLoc = Globals.RC.getLocation();

        Direction bestDir = Direction.CENTER;
        int bestScore = 0;

        // Get the best movement direction
        // TODO: unroll
        for (int i = directions.length; --i >= 0;) {
            if (!Globals.RC.canMove(directions[i])) {
                continue;
            }
            int score = 0;
            switch (numEnemies) {
                case 3:
                    int distance = FastMath.chebyshevDistance(myLoc, enemy3);
                    switch (distance) {
                        case 3:
                            ++score;
                            break;
                        case 2:
                            --score;
                            break;
                    }
                case 2:
                    distance = FastMath.chebyshevDistance(myLoc, enemy2);
                    switch (distance) {
                        case 3:
                            ++score;
                            break;
                        case 2:
                            --score;
                            break;
                    }
                case 1:
                    distance = FastMath.chebyshevDistance(myLoc, enemy1);
                    switch (distance) {
                        case 3:
                            ++score;
                            break;
                        case 2:
                            --score;
                            break;
                    }
            }
            if (score > bestScore) {
                bestScore = score;
                bestDir = directions[i];
            }
        }

        // Get the best turn direction
        // TODO: loop through every direction again
        Direction bestTurnDir = getBestTurnDir(myLoc.add(bestDir));

        Actions.pushAction((char) weight, Actions.ID.STRAFE, bestDir, bestTurnDir);
    }

    // This function should be pretty universal to all actions
    private static Direction getBestTurnDir(MapLocation myLoc) {
        // TODO: loop through every direction and score them (only if we have spare
        // bytecode)
        MapLocation enemy1 = null;
        return myLoc.directionTo(enemy1);
    }
}
