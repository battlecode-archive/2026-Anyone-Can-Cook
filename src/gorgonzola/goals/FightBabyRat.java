package gorgonzola.goals;

import gorgonzola.Globals;
import gorgonzola.data.NearbyRobotInfo;
import gorgonzola.Actions;
import battlecode.common.*;

public class FightBabyRat {

    public static final int HURT_HP = 50;
    static boolean alwaysInRange = false;

    public static void evaluate(int weight) throws GameActionException {
        // there are a few different cases we want to consider
        // #1 are we carrying a rat?
        if (Globals.RC.getCarrying() == null) {
            // Not carrying a rat

            NearbyRobotInfo nearbyEnemies = Globals.nearbyEnemies.get();
            switch (nearbyEnemies.getNearestDist(Direction.CENTER)) {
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
                        int moveNumAlliesCheby1 = Globals.nearbyAllies.get().getNumInCheby1(Direction.CENTER);
                        int moveNumAlliesCheby2 = Globals.nearbyAllies.get().getNumInCheby2(Direction.CENTER);
                        int moveNumAlliesCheby3 = Globals.nearbyEnemies.get().getNumInCheby3(Direction.CENTER);
                        if (moveNumAlliesCheby3 + 2 > moveNumAlliesCheby1 + moveNumAlliesCheby2) {
                            maintainTwoMoveDistance(weight);
                        } else {
                            standardXSquareMicro(weight);
                        }
                    } else if (Actions.canTurn()) {
                        // If we can't move, turn to face enemy
                        Actions.pushAction((char) weight, Actions.ID.TURN, getBestTurnDir(Globals.RC.getLocation()));
                    } else if (Attack.canAttack()) {
                        Attack.evaluate(weight);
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
                    if (Actions.canMove()) {
                        // Move towards nearest enemy
                        // TODO: change to make repositioning smarter
                        Actions.pushAction((char) weight, Actions.ID.BUGNAV_MOVE, nearbyEnemies.getNearest());
                    }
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

    private static void standardXSquareMicro(int weight) throws GameActionException {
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
        if (Globals.RC.getCarrying() != null) {
            alwaysInRange = true;
        }

        Globals.RC.setIndicatorString(
                microCenter + ", " + microNorth + ", " + microNorthEast + ", " + microEast + ", " + microSouthEast
                        + ", " + microSouth + ", " + microSouthWest + ", " + microWest + ", " + microNorthWest);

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

        // Globals.RC.setIndicatorString("XSquare micro chose "+bestMicro.dir);

        Actions.pushAction((char) weight, Actions.ID.STRAFE, bestTurnDir, bestMicro.dir);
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

        public MicroInfo2(Direction dir_) throws GameActionException {
            dir = dir_;
            myLoc = Globals.RC.getLocation();
            if (dir != Direction.CENTER && !Globals.RC.canMove(dir))
                canMove = false;

            updateEnemies();
            updateAllies();
        }

        void updateEnemies() throws GameActionException {
            if (!canMove)
                return;
            moveNumEnemiesCheby2 = Globals.nearbyEnemies.get().getNumInCheby2(dir);
            moveNumEnemiesCheby1 = Globals.nearbyEnemies.get().getNumInCheby1(dir);

            if (moveNumEnemiesCheby2 > 0) {
                minDistanceToEnemy = 2;
            }
            if (moveNumEnemiesCheby1 > 0) {
                minDistanceToEnemy = 1;
            }
        }

        void updateAllies() throws GameActionException {
            if (!canMove)
                return;
            moveNumAlliesCheby2 = Globals.nearbyAllies.get().getNumInCheby2(dir);
            moveNumAlliesCheby1 = Globals.nearbyAllies.get().getNumInCheby1(dir);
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

        @Override
        public String toString() {
            if (!canMove)
                return dir + " cantmove";
            return dir + "," + moveNumAlliesCheby1 + "," + moveNumAlliesCheby2 + "," + moveNumEnemiesCheby1 + ","
                    + moveNumEnemiesCheby2 + "," + safe() + "," + inRange() + "," + minDistanceToEnemy;
        }
    }

    private static void maintainTwoMoveDistance(int weight) throws GameActionException {
        // To maintain 2 move distance
        // To do this, take into account each enemy and move to favor staying
        // chebyshev-3 away from them
        // If that's not completely possible, prioritize chebyshev-4 over chebyshev-2

        Direction[] directions = Direction.values();
        MapLocation myLoc = Globals.RC.getLocation();

        Direction bestDir = Direction.CENTER;
        int bestScore = -1;
        NearbyRobotInfo nearbyEnemies = Globals.nearbyEnemies.get();

        // Get the best movement direction
        // TODO: unroll
        for (int i = directions.length; --i >= 0;) {
            if (!Globals.RC.canMove(directions[i])) {
                continue;
            }
            int score = 0;
            // We don't want to move ourselves into cheby2 ever
            if (nearbyEnemies.getNumInCheby2(directions[i]) > 0) {
                score = -100;
                Globals.RC.setIndicatorDot(myLoc.add(directions[i]), 255, 0, 100);
            }
            // We want to maintain cheby3 distance
            if (nearbyEnemies.getNearestDist(directions[i]) == 3) {
                score += 10;
            }
            // We want to move out of the way of our teammates so they too can get in cheby3
            // distance (wall)
            int teammatesInTheWay = Globals.nearbyAllies.get().getNumInCheby1(directions[i]);
            score -= teammatesInTheWay;

            if (score > bestScore) {
                bestScore = score;
                bestDir = directions[i];
            }
        }

        // Get the best turn direction
        // TODO: loop through every direction again
        Direction bestTurnDir = getBestTurnDir(myLoc.add(bestDir));

        Actions.pushAction((char) weight, Actions.ID.STRAFE, bestTurnDir, bestDir);
        Globals.RC.setIndicatorString("Keeping move distance of 2");
    }

    // This function should be pretty universal to all actions
    private static Direction getBestTurnDir(MapLocation myLoc) throws GameActionException {
        // TODO: loop through every direction and score them (only if we have spare
        // bytecode)
        return myLoc.directionTo(Globals.nearbyEnemies.get().getNearest());
    }
}
