package fettuccine;

import battlecode.common.*;
import fettuccine.ArrayComms.POI;
import fettuccine.data.NearbyRobotInfo;
import fettuccine.goals.BabyRat;
import fettuccine.goals.SpawnRat;

public class Actions {

    // This is used as the starter value for the action, making END_TURN the default
    // behavior, but with weight 0 so it will be overridden by any non-zero choice
    private static char[] starterValues = { 0, Character.MAX_VALUE, ID.END_TURN };

    // The stringbuilder used to store actions and their associated weights
    //
    // Each action has the format: Weight | Char Max | Action ID | Args...
    //
    // This allows us to perform lookups by weight or action
    private static StringBuilder actionWeights = new StringBuilder().append(starterValues);

    // FIXME: Remove this method, it is expensive and should only be for debugging
    private static void printActionString() {
        StringBuilder sb = new StringBuilder().append("Action string: { ");
        for (int i = 0; i < actionWeights.length(); i++) {
            sb.append((int) actionWeights.charAt(i)).append(" ");
        }
        sb.append("}");
        System.out.println(sb);
    }

    // We track the maximum weight so we can quickly identify the chosen action
    private static int maxWeight = 0;

    // Action identifiers to be used in the string builder
    public static class ID {
        // Intentionally not assigning 0, we could but it might hide a bug idk
        public static final char ATTACK = 1;
        public static final char BECOME_RAT_KING = 2;
        public static final char BUILD_RAT = 3;
        public static final char CARRY_RAT = 4;
        public static final char DISINTEGRATE = 5;
        public static final char DROP_RAT = 6;
        public static final char END_TURN = 7;
        public static final char MOVE = 8;
        public static final char PICK_UP_CHEESE = 9;
        public static final char PLACE_CAT_TRAP = 10;
        public static final char PLACE_RAT_TRAP = 11;
        public static final char PLACE_DIRT = 12;
        public static final char REMOVE_CAT_TRAP = 13;
        public static final char REMOVE_RAT_TRAP = 14;
        public static final char REMOVE_DIRT = 15;
        public static final char RESIGN = 16;
        public static final char THROW_RAT = 17;
        public static final char TRANSFER_CHEESE = 18;
        public static final char TURN = 19;
        public static final char STRAFE = 20;
    }

    private static class Encode {
        public static StringBuilder weight(int weight) {
            return new StringBuilder().append((char) weight).append(Character.MAX_VALUE);
        }

        public static StringBuilder id(char id) {
            return new StringBuilder().append(Character.MAX_VALUE).append(id);
        }

        public static void loc(StringBuilder sb, MapLocation loc) {
            // Loaction coords are [0-60), cast to char so only one digit
            sb.append((char) loc.x).append((char) loc.y);
        }

        public static void dir(StringBuilder sb, Direction dir) {
            // Direction ordinals are [0-9)
            sb.append((char) dir.ordinal());
        }

        public static void cheese(StringBuilder sb, int cheese) {
            // Cheese amounts (hopefully) are [0-65536), otherwise we have issues
            sb.append((char) cheese);
        }
    }

    // If the action is new, adds it to the list. Othwerise, increses the weight
    private static void putOrIncremnt(char weight, String actionStr) {
        int index = actionWeights.indexOf(actionStr);
        if (index == -1) {
            actionWeights.append(weight).append(actionStr);
            maxWeight = Math.max(maxWeight, weight);
            return;
        }
        int newWeight = actionWeights.charAt(index - 1) + weight;
        actionWeights.setCharAt(index - 1, (char) newWeight);
        maxWeight = Math.max(maxWeight, newWeight);
    }

    public static void pushAction(char weight, char id) {
        // FIXME: Remove this check for final submission, it uses bytecode
        switch (id) {
            case ID.BECOME_RAT_KING:
            case ID.DISINTEGRATE:
            case ID.END_TURN:
            case ID.RESIGN:
            case ID.THROW_RAT:
                break;
            default:
                throw new RuntimeException("Action ID encountered with wrong arguments () - " + (int) id);
        }
        StringBuilder sb = Encode.id(id);
        putOrIncremnt(weight, sb.toString());
    }

    public static void pushAction(char weight, char id, MapLocation loc) {
        // FIXME: Remove this check for final submission, it uses bytecode
        switch (id) {
            case ID.BUILD_RAT:
            case ID.CARRY_RAT:
            case ID.PICK_UP_CHEESE:
            case ID.PLACE_CAT_TRAP:
            case ID.PLACE_RAT_TRAP:
            case ID.PLACE_DIRT:
            case ID.REMOVE_CAT_TRAP:
            case ID.REMOVE_RAT_TRAP:
            case ID.REMOVE_DIRT:
                break;
            default:
                throw new RuntimeException("Action ID encountered with wrong arguments (loc) - " + (int) id);
        }
        StringBuilder sb = Encode.id(id);
        Encode.loc(sb, loc);
        putOrIncremnt(weight, sb.toString());
    }

    public static void pushAction(char weight, char id, Direction dir) {
        // FIXME: Remove this check for final submission, it uses bytecode
        switch (id) {
            case ID.DROP_RAT:
            case ID.MOVE:
            case ID.TURN:
                break;
            default:
                throw new RuntimeException("Action ID encountered with wrong arguments (dir) - " + (int) id);
        }
        StringBuilder sb = Encode.id(id);
        Encode.dir(sb, dir);
        putOrIncremnt(weight, sb.toString());
    }

    public static void pushAction(char weight, char id, Direction dir1, Direction dir2) {
        // FIXME: Remove this check for final submission, it uses bytecode
        switch (id) {
            case ID.STRAFE:
                break;
            default:
                throw new RuntimeException("Action ID encountered with wrong arguments (dir, dir) - " + (int) id);
        }
        StringBuilder sb = Encode.id(id);
        Encode.dir(sb, dir1);
        Encode.dir(sb, dir2);
        putOrIncremnt(weight, sb.toString());
    }

    public static void pushAction(char weight, char id, MapLocation loc, int cheese) {
        // FIXME: Remove this check for final submission, it uses bytecode
        switch (id) {
            case ID.ATTACK:
            case ID.TRANSFER_CHEESE:
                break;
            default:
                throw new RuntimeException("Action ID encountered with wrong arguments (loc, cheese) - " + (int) id);
        }
        StringBuilder sb = Encode.id(id);
        Encode.loc(sb, loc);
        Encode.cheese(sb, cheese);
        putOrIncremnt(weight, sb.toString());
    }

    // Functions to decode the arguments of an action
    private static class Decode {
        public static MapLocation loc(int index) {
            return new MapLocation(actionWeights.charAt(index), actionWeights.charAt(index + 1));
        }

        public static Direction dir(int index) {
            return Direction.values()[actionWeights.charAt(index)];
        }

        public static int cheese(int index) {
            return actionWeights.charAt(index);
        }
    }

    // Executes the highest weighted action in the list
    public static void executeChoice() throws GameActionException {
        // Retrieve the max value. +2 to get the offset of the action ID
        int maxIndex = actionWeights.indexOf(Encode.weight(maxWeight).toString()) + 2;
        switch (actionWeights.charAt(maxIndex)) {
            case ID.ATTACK:
                attack(Decode.loc(maxIndex + 1), Decode.cheese(maxIndex + 3));
                break;
            case ID.BECOME_RAT_KING:
                becomeRatKing();
                break;
            case ID.BUILD_RAT:
                buildRat(Decode.loc(maxIndex + 1));
                break;
            case ID.CARRY_RAT:
                carryRat(Decode.loc(maxIndex + 1));
                break;
            case ID.DISINTEGRATE:
                disintegrate();
                break;
            case ID.DROP_RAT:
                dropRat(Decode.dir(maxIndex + 1));
                break;
            case ID.END_TURN:
                endTurn();
                break;
            case ID.MOVE:
                move(Decode.dir(maxIndex + 1));
                break;
            case ID.PICK_UP_CHEESE:
                pickUpCheese(Decode.loc(maxIndex + 1));
                break;
            case ID.PLACE_CAT_TRAP:
                placeCatTrap(Decode.loc(maxIndex + 1));
                break;
            case ID.PLACE_RAT_TRAP:
                placeRatTrap(Decode.loc(maxIndex + 1));
                break;
            case ID.PLACE_DIRT:
                placeDirt(Decode.loc(maxIndex + 1));
                break;
            case ID.REMOVE_CAT_TRAP:
                removeCatTrap(Decode.loc(maxIndex + 1));
                break;
            case ID.REMOVE_RAT_TRAP:
                removeRatTrap(Decode.loc(maxIndex + 1));
                break;
            case ID.REMOVE_DIRT:
                removeDirt(Decode.loc(maxIndex + 1));
                break;
            case ID.RESIGN:
                resign();
                break;
            case ID.THROW_RAT:
                throwRat();
                break;
            case ID.TRANSFER_CHEESE:
                transferCheese(Decode.loc(maxIndex + 1), Decode.cheese(maxIndex + 3));
                break;
            case ID.TURN:
                turn(Decode.dir(maxIndex + 1));
                break;
            case ID.STRAFE:
                strafe(Decode.dir(maxIndex + 1), Decode.dir(maxIndex + 2));
                break;
            default:
                // FIXME: This case should be impossible, for final submission handle gracefully
                throw new RuntimeException("Unknown action ID encountered: " + (int) actionWeights.charAt(maxIndex));
        }
        actionWeights.setLength(0);
        actionWeights.append(starterValues);
        maxWeight = 0;
    }

    // Remaining are actual action wrappers that are responsible for updating state

    public static void attack(MapLocation loc, int cheese) throws GameActionException {
        Globals.RC.attack(loc, cheese);
        Globals.nearbyRobotInfos.reset();
        Globals.nearbyEnemies.reset();
    }

    public static void becomeRatKing() throws GameActionException {
        Globals.RC.becomeRatKing();
        Globals.ratKingInit();
        Globals.nearbyMapInfos.reset();
        Globals.nearbyRobotInfos.reset();
        Globals.enemyRatKings.reset();
        Globals.allyRatKings.reset();
        Globals.cats.reset();
        Globals.mines.reset();
    }

    public static void buildRat(MapLocation loc) throws GameActionException {
        Globals.RC.buildRat(loc);
        // NOTE: We squeak / assign the POI at the start of the next turn
        if (SpawnRat.spawnPOI != null && SpawnRat.spawnPOI.id == POI.ID.CHEESE_MINE) {
            ArrayComms.mineReturner(SpawnRat.spawnPOI.loc);
        }
        Globals.nearbyRobotInfos.reset();
    }

    public static void carryRat(MapLocation loc) throws GameActionException {
        Globals.RC.carryRat(loc);
        Globals.nearbyRobotInfos.reset();
        // If we carry a rat from either team, it is possible it left behind a rat still
        Globals.nearbyEnemies.reset();
        Globals.nearbyAllies.reset();
    }

    public static void disintegrate() {
        Globals.RC.disintegrate();
    }

    public static void dropRat(Direction dir) throws GameActionException {
        Globals.RC.dropRat(dir);
        Globals.nearbyRobotInfos.reset();
        Globals.nearbyEnemies.reset();
        Globals.nearbyAllies.reset();
    }

    public static void endTurn() throws GameActionException {
        SqueakComms.sendSqueak();
        MapLocation lastLoc = Globals.RC.getLocation();
        if (Globals.expectedTurn != Globals.RC.getRoundNum()) {
            System.out.println("BYTECODE OVERFLOW");
            throw new RuntimeException("BYTECODE OVERFLOW");
        }
        Clock.yield();
        // NOTE: Spawned robots can't hear squeaks on the turn they were spawned, this
        // is a slight workaround to handle that
        if (SpawnRat.spawnPOI != null) {
            SqueakComms.squeakAssignPOI(SpawnRat.spawnPOI);
            SpawnRat.spawnPOI = null;
        }
        Globals.expectedTurn++;
        MapLocation myLoc = Globals.RC.getLocation();
        if (Globals.RC.getType().isRatKingType()) {
            ArrayComms.heartbeat();
        } else if (lastLoc != myLoc) {
            // Our location can only change between turns if we are carried
            while (!lastLoc.equals(myLoc)) {
                Direction dir = lastLoc.directionTo(myLoc);
                NearbyRobotInfo.updateWallsMove(dir);
                Globals.nearbyEnemies.getNoReload().updateMove(dir);
                Globals.nearbyAllies.getNoReload().updateMove(dir);
                lastLoc = lastLoc.add(dir);
            }
            Globals.mines.reset();
        }
        Globals.nearbyEnemies.getNoReload().clear(Globals.RC.getDirection());
        Globals.nearbyAllies.getNoReload().clear(Globals.RC.getDirection());
        movedCenter = false;
        turnedCenter = false;
        Globals.nearbyMapInfos.reset();
        Globals.nearbyRobotInfos.reset();
        Globals.enemyRatKings.reset();
        Globals.allyRatKings.reset();
        Globals.nearbyEnemies.reset();
        Globals.nearbyAllies.reset();
        Globals.cats.reset();
        Globals.pointsOfInterest.reset();
        SqueakComms.readSqueaks();

        removeDirt();

        if (Globals.RC.getType().isRatKingType()) {
            MapLocation loc = ArrayComms.checkForExpiredMiners();
            if (loc != null) {
                System.out.println("Spawning baby for mine at " + loc);
                // Make sure we actually spawn the rat
                SpawnRat.evaluate(10000, new POI(POI.ID.CHEESE_MINE, loc));
                Actions.executeChoice();
            }
        }
    }

    // FIXME: add real dirt removing logic, not this mess
    private static void removeDirt() throws GameActionException {
        if (!Globals.RC.isActionReady()) {
            return;
        }
        MapLocation myLoc = Globals.RC.getLocation();
        MapLocation nextLoc = myLoc.add(Globals.RC.getDirection());

        if (Globals.RC.getType() == UnitType.BABY_RAT) {
            // Baby rats only remove dirt in a lattice
            if (!Globals.RC.canRemoveDirt(nextLoc)) {
                return;
            }
            int count = 0;
            if (Globals.RC.canSenseLocation(nextLoc.add(Direction.NORTH))
                    && !Globals.RC.senseMapInfo(nextLoc.add(Direction.NORTH)).isPassable()) {
                ++count;
            }
            if (Globals.RC.canSenseLocation(nextLoc.add(Direction.SOUTH))
                    && !Globals.RC.senseMapInfo(nextLoc.add(Direction.SOUTH)).isPassable()) {
                ++count;
            }
            if (Globals.RC.canSenseLocation(nextLoc.add(Direction.EAST))
                    && !Globals.RC.senseMapInfo(nextLoc.add(Direction.EAST)).isPassable()) {
                ++count;
            }
            if (Globals.RC.canSenseLocation(nextLoc.add(Direction.WEST))
                    && !Globals.RC.senseMapInfo(nextLoc.add(Direction.WEST)).isPassable()) {
                ++count;
            }

            if ((count >= 2)) {
                removeDirt(nextLoc);
            }
        } else {
            // Rat king
            // Always remove dirt
            MapLocation nextNextLoc = nextLoc.add(Globals.RC.getDirection());
            if (Globals.RC.canRemoveDirt(nextNextLoc)) {
                removeDirt(nextNextLoc);
                return;
            }
            nextNextLoc = nextLoc.add(Globals.RC.getDirection().rotateLeft());
            if (Globals.RC.canRemoveDirt(nextNextLoc)) {
                removeDirt(nextNextLoc);
                return;
            }
            nextNextLoc = nextLoc.add(Globals.RC.getDirection().rotateRight());
            if (Globals.RC.canRemoveDirt(nextNextLoc)) {
                removeDirt(nextNextLoc);
                return;
            }
        }
    }

    private static boolean movedCenter = false;

    public static boolean canMove() {
        return !movedCenter && Globals.RC.isMovementReady();
    }

    public static boolean canMove(Direction dir) {
        return !movedCenter && Globals.RC.canMove(dir);
    }

    private static boolean turnedCenter = false;

    public static boolean canTurn() {
        return !turnedCenter && Globals.RC.isTurningReady();
    }

    public static boolean canTurn(Direction dir) {
        return !turnedCenter && Globals.RC.canTurn(dir);
    }

    public static void move(Direction dir) throws GameActionException {
        if (dir.equals(Direction.CENTER)) {
            movedCenter = true;
            return;
        }
        if (Globals.RC.canTurn(dir)) {
            Globals.RC.turn(dir);
        }
        Globals.RC.move(dir);
        NearbyRobotInfo.updateWallsMove(dir);
        if (Globals.RC.getType().isBabyRatType()) {
            Globals.nearbyEnemies.getNoReload().updateMove(dir);
            Globals.nearbyAllies.getNoReload().updateMove(dir);
        } else {
            Globals.nearbyEnemies.getNoReload().clear();
            Globals.nearbyAllies.getNoReload().clear();
        }
        Globals.nearbyEnemies.reset();
        Globals.nearbyAllies.reset();
        if (Globals.RC.getType().isRatKingType()) {
            ArrayComms.updateKingLocation();
            Globals.allyRatKings.reset();
        }
        Globals.nearbyMapInfos.reset();
        Globals.nearbyRobotInfos.reset();
        Globals.enemyRatKings.reset();
        Globals.cats.reset();
        Globals.mines.reset();
    }

    public static void pickUpCheese(MapLocation loc) throws GameActionException {
        Globals.RC.pickUpCheese(loc);
        Globals.nearbyMapInfos.reset();
    }

    public static void placeCatTrap(MapLocation loc) throws GameActionException {
        Globals.RC.placeCatTrap(loc);
        Globals.nearbyMapInfos.reset();
    }

    public static void placeRatTrap(MapLocation loc) throws GameActionException {
        Globals.RC.placeRatTrap(loc);
        Globals.nearbyMapInfos.reset();
    }

    public static void placeDirt(MapLocation loc) throws GameActionException {
        Globals.RC.placeDirt(loc);
        Globals.nearbyMapInfos.reset();
    }

    public static void removeCatTrap(MapLocation loc) throws GameActionException {
        Globals.RC.removeCatTrap(loc);
        Globals.nearbyMapInfos.reset();
    }

    public static void removeRatTrap(MapLocation loc) throws GameActionException {
        Globals.RC.removeRatTrap(loc);
        Globals.nearbyMapInfos.reset();
    }

    public static void removeDirt(MapLocation loc) throws GameActionException {
        Globals.RC.removeDirt(loc);
        Globals.nearbyMapInfos.reset();
    }

    public static void resign() {
        Globals.RC.resign();
    }

    public static void throwRat() throws GameActionException {
        Globals.RC.throwRat();
        Globals.nearbyRobotInfos.reset();
    }

    public static void transferCheese(MapLocation loc, int amount) throws GameActionException {
        Globals.RC.transferCheese(loc, amount);
        if (BabyRat.targetPOI != null && BabyRat.targetPOI.id == POI.ID.CHEESE_MINE) {
            SqueakComms.squeakReturnCheese(BabyRat.targetPOI.loc);
        } else if (!Globals.mines.get().isEmpty()) {
            SqueakComms.squeakMineAbsolute(Globals.mines.get().getClosest(loc));
        }
    }

    public static void turn(Direction dir) throws GameActionException {
        if (dir == Direction.CENTER || dir == Globals.RC.getDirection()) {
            turnedCenter = true;
            return;
        }
        Globals.RC.turn(dir);
        Globals.nearbyEnemies.reset();
        Globals.nearbyAllies.reset();
        Globals.nearbyMapInfos.reset();
        Globals.nearbyRobotInfos.reset();
        Globals.enemyRatKings.reset();
        Globals.cats.reset();
        Globals.mines.reset();
    }

    // FIXME: strafe really shouldn't have to check for turnedCenter or movedCenter.
    // We do it for now for safety purposes
    public static void strafe(Direction turnDir, Direction moveDir) throws GameActionException {
        if (moveDir == turnDir) {
            // if we can avoid the additional cooldown, we do
            if (turnDir == Direction.CENTER || turnDir == Globals.RC.getDirection()) {
                turnedCenter = true;
            } else {
                Globals.RC.turn(turnDir);
            }
            if (moveDir == Direction.CENTER) {
                movedCenter = true;
            } else if (canMove(moveDir)) {
                Globals.RC.move(moveDir);
            }
        } else {
            if (moveDir == Direction.CENTER) {
                movedCenter = true;
            } else if (canMove(moveDir)) {
                Globals.RC.move(moveDir);
            }
            if (turnDir == Direction.CENTER || turnDir == Globals.RC.getDirection()) {
                turnedCenter = true;
            } else {
                Globals.RC.turn(turnDir);
            }
        }
        NearbyRobotInfo.updateWallsMove(moveDir);
        if (Globals.RC.getType().isBabyRatType()) {
            Globals.nearbyEnemies.getNoReload().updateMove(moveDir);
            Globals.nearbyAllies.getNoReload().updateMove(moveDir);
        } else {
            Globals.nearbyEnemies.getNoReload().clear();
            Globals.nearbyAllies.getNoReload().clear();
        }
        Globals.nearbyEnemies.reset();
        Globals.nearbyAllies.reset();
        if (Globals.RC.getType().isRatKingType()) {
            ArrayComms.updateKingLocation();
            Globals.allyRatKings.reset();
        }
        Globals.nearbyMapInfos.reset();
        Globals.nearbyRobotInfos.reset();
        Globals.enemyRatKings.reset();
        Globals.cats.reset();
        Globals.mines.reset();
    }
}
