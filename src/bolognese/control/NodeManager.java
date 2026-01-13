package bolognese.control;

import battlecode.common.*;
import bolognese.control.actions.*;
import bolognese.control.goals.*;
import bolognese.util.Debugger;
import bolognese.util.FastGenericMap;

/**
 * Contains factory methods for actions / goals, to handle duplicates
 */
public final class NodeManager {

    /**
     * All goal management is in this class
     */
    public static class Goals {

        // Fully stateless
        public static final RatKing RAT_KING = new RatKing();
        public static final SpawnRat SPAWN_RAT = new SpawnRat();

        /**
         * Some goals will need to maintain state. See the actions below for that. This
         * might include things like ProtectCheeseMine(loc), or Pathfind(loc) We would
         * want one goal per location.
         */
    }

    /**
     * All action management it in this class
     */
    public static class Actions {

        // Fully stateless
        public static final BecomeRatKing BECOME_RAT_KING = new BecomeRatKing();
        public static final Disintegrate DISINTEGRATE = new Disintegrate();
        public static final EndTurn END_TURN = new EndTurn();
        public static final Resign RESIGN = new Resign();
        public static final ThrowRat THROW_RAT = new ThrowRat();

        /**
         * There are some actions we know we will need. We can hard code these instead
         * of using the general node storage.
         */

        // Move directions...
        public static final Move MOVE_N = new Move(Direction.NORTH);
        public static final Move MOVE_NE = new Move(Direction.NORTHEAST);
        public static final Move MOVE_E = new Move(Direction.EAST);
        public static final Move MOVE_SE = new Move(Direction.SOUTHEAST);
        public static final Move MOVE_S = new Move(Direction.SOUTH);
        public static final Move MOVE_SW = new Move(Direction.SOUTHWEST);
        public static final Move MOVE_W = new Move(Direction.WEST);
        public static final Move MOVE_NW = new Move(Direction.NORTHWEST);
        public static final Move MOVE_C = new Move(Direction.CENTER);

        public static Move getMove(Direction dir) {
            return switch (dir) {
                case NORTH -> MOVE_N;
                case NORTHEAST -> MOVE_NE;
                case EAST -> MOVE_E;
                case SOUTHEAST -> MOVE_SE;
                case SOUTH -> MOVE_S;
                case SOUTHWEST -> MOVE_SW;
                case WEST -> MOVE_W;
                case NORTHWEST -> MOVE_NW;
                case CENTER -> MOVE_C;
            };
        }

        // DropRat directions...
        public static final DropRat DROP_RAT_N = new DropRat(Direction.NORTH);
        public static final DropRat DROP_RAT_NE = new DropRat(Direction.NORTHEAST);
        public static final DropRat DROP_RAT_E = new DropRat(Direction.EAST);
        public static final DropRat DROP_RAT_SE = new DropRat(Direction.SOUTHEAST);
        public static final DropRat DROP_RAT_S = new DropRat(Direction.SOUTH);
        public static final DropRat DROP_RAT_SW = new DropRat(Direction.SOUTHWEST);
        public static final DropRat DROP_RAT_W = new DropRat(Direction.WEST);
        public static final DropRat DROP_RAT_NW = new DropRat(Direction.NORTHWEST);
        public static final DropRat DROP_RAT_C = new DropRat(Direction.CENTER);

        public static DropRat getDropRat(Direction dir) {
            return switch (dir) {
                case NORTH -> DROP_RAT_N;
                case NORTHEAST -> DROP_RAT_NE;
                case EAST -> DROP_RAT_E;
                case SOUTHEAST -> DROP_RAT_SE;
                case SOUTH -> DROP_RAT_S;
                case SOUTHWEST -> DROP_RAT_SW;
                case WEST -> DROP_RAT_W;
                case NORTHWEST -> DROP_RAT_NW;
                case CENTER -> DROP_RAT_C;
            };
        }

        // Turn directions...
        public static final Turn TURN_N = new Turn(Direction.NORTH);
        public static final Turn TURN_NE = new Turn(Direction.NORTHEAST);
        public static final Turn TURN_E = new Turn(Direction.EAST);
        public static final Turn TURN_SE = new Turn(Direction.SOUTHEAST);
        public static final Turn TURN_S = new Turn(Direction.SOUTH);
        public static final Turn TURN_SW = new Turn(Direction.SOUTHWEST);
        public static final Turn TURN_W = new Turn(Direction.WEST);
        public static final Turn TURN_NW = new Turn(Direction.WEST);
        public static final Turn TURN_C = new Turn(Direction.CENTER);

        public static Turn getTurn(Direction dir) {
            return switch (dir) {
                case NORTH -> TURN_N;
                case NORTHEAST -> TURN_NE;
                case EAST -> TURN_E;
                case SOUTHEAST -> TURN_SE;
                case SOUTH -> TURN_S;
                case SOUTHWEST -> TURN_SW;
                case WEST -> TURN_W;
                case NORTHWEST -> TURN_NW;
                case CENTER -> TURN_C;
            };
        }

        /**
         * These are the methods to get actions that we allocate on demand
         */

        public static class LocIntToIntMap extends FastGenericMap {
            public LocIntToIntMap() {
                super(3, 1);
            }

            public static String encodeKey(MapLocation keyLoc, int keyVal) {
                return "" + (char) keyLoc.x + (char) keyLoc.y + (char) keyVal;
            }

            public static String encodeVal(int val) {
                return "" + (char) val;
            }

            public static int decodeVal(String valEnc) {
                return valEnc == null ? -1 : valEnc.charAt(0);
            }

            public int put(MapLocation keyLoc, int keyVal, int val) {
                putInternal(encodeKey(keyLoc, keyVal), encodeVal(val));
                return val; // For convenience, return the value
            }

            public int get(MapLocation keyLoc, int keyVal) {
                return decodeVal(getInternal(encodeKey(keyLoc, keyVal)));
            }
        }

        public static class LocToIntMap extends FastGenericMap {
            public LocToIntMap() {
                super(2, 1);
            }

            public static String encodeKey(MapLocation key) {
                return "" + (char) key.x + (char) key.y;
            }

            public static String encodeVal(int val) {
                return "" + (char) val;
            }

            public static int decodeVal(String valEnc) {
                return valEnc == null ? -1 : valEnc.charAt(0);
            }

            public int put(MapLocation keyLoc, int val) {
                putInternal(encodeKey(keyLoc), encodeVal(val));
                return val; // For convenience, return the value
            }

            public int get(MapLocation keyLoc) {
                return decodeVal(getInternal(encodeKey(keyLoc)));
            }
        }

        private static final LocIntToIntMap attackIndices = new LocIntToIntMap();

        public static Attack getAttack(MapLocation loc, int cheese) {
            int id = attackIndices.get(loc, cheese);
            if (id == -1) {
                id = attackIndices.put(loc, cheese, Nodes.put(new Attack(loc, cheese)));
            }
            return (Attack) Nodes.get(id);
        }

        private static final LocToIntMap buildRatIndices = new LocToIntMap();

        public static BuildRat getBuildRat(MapLocation loc) {
            int id = buildRatIndices.get(loc);
            if (id == -1) {
                id = buildRatIndices.put(loc, Nodes.put(new BuildRat(loc)));
            }
            BuildRat builder = (BuildRat) Nodes.get(id);
            return builder;
        }

        private static final LocToIntMap carryRatIndices = new LocToIntMap();

        public static CarryRat getCarryRat(MapLocation loc) {
            int id = carryRatIndices.get(loc);
            if (id == -1) {
                id = carryRatIndices.put(loc, Nodes.put(new CarryRat(loc)));
            }
            return (CarryRat) Nodes.get(id);
        }

        private static final LocToIntMap pickUpCheeseIndices = new LocToIntMap();

        public static PickUpCheese getPickUpCheese(MapLocation loc) {
            int id = pickUpCheeseIndices.get(loc);
            if (id == -1) {
                id = pickUpCheeseIndices.put(loc, Nodes.put(new PickUpCheese(loc)));
            }
            return (PickUpCheese) Nodes.get(id);
        }

        private static final LocToIntMap placeCatTrapIndices = new LocToIntMap();

        public static PlaceCatTrap getPlaceCatTrap(MapLocation loc) {
            int id = placeCatTrapIndices.get(loc);
            if (id == -1) {
                id = placeCatTrapIndices.put(loc, Nodes.put(new PlaceCatTrap(loc)));
            }
            return (PlaceCatTrap) Nodes.get(id);
        }

        private static final LocToIntMap placeRatTrapIndices = new LocToIntMap();

        public static PlaceRatTrap getPlaceRatTrap(MapLocation loc) {
            int id = placeRatTrapIndices.get(loc);
            if (id == -1) {
                id = placeRatTrapIndices.put(loc, Nodes.put(new PlaceRatTrap(loc)));
            }
            return (PlaceRatTrap) Nodes.get(id);
        }

        private static final LocToIntMap placeDirtIndices = new LocToIntMap();

        public static PlaceDirt getPlaceDirt(MapLocation loc) {
            int id = placeDirtIndices.get(loc);
            if (id == -1) {
                id = placeDirtIndices.put(loc, Nodes.put(new PlaceDirt(loc)));
            }
            return (PlaceDirt) Nodes.get(id);
        }

        private static final LocToIntMap removeCatTrapIndices = new LocToIntMap();

        public static RemoveCatTrap getRemoveCatTrap(MapLocation loc) {
            int id = removeCatTrapIndices.get(loc);
            if (id == -1) {
                id = removeCatTrapIndices.put(loc, Nodes.put(new RemoveCatTrap(loc)));
            }
            return (RemoveCatTrap) Nodes.get(id);
        }

        private static final LocToIntMap removeRatTrapIndices = new LocToIntMap();

        public static RemoveRatTrap getRemoveRatTrap(MapLocation loc) {
            int id = removeRatTrapIndices.get(loc);
            if (id == -1) {
                id = removeRatTrapIndices.put(loc, Nodes.put(new RemoveRatTrap(loc)));
            }
            return (RemoveRatTrap) Nodes.get(id);
        }

        private static final LocToIntMap removeDirtIndices = new LocToIntMap();

        public static RemoveDirt getRemoveDirt(MapLocation loc) {
            int id = removeDirtIndices.get(loc);
            if (id == -1) {
                id = removeDirtIndices.put(loc, Nodes.put(new RemoveDirt(loc)));
            }
            return (RemoveDirt) Nodes.get(id);
        }

        private static final LocIntToIntMap transferCheeseIndices = new LocIntToIntMap();

        public static TransferCheese getTransferCheese(MapLocation loc, int cheese) {
            int id = transferCheeseIndices.get(loc, cheese);
            if (id == -1) {
                id = transferCheeseIndices.put(loc, cheese, Nodes.put(new TransferCheese(loc, cheese)));
            }
            return (TransferCheese) Nodes.get(id);
        }
    }

    /**
     * Manages the internal storage of dynamic actions and goals
     */
    private static class Nodes {
        /**
         * The chunk size nodes are allocated in
         *
         * NOTE: POWERS OF 2 ARE MORE BYTECODE EFFICIENT
         */
        private static final int NODE_CHUNK_SIZE = 32;

        /**
         * The maximum number of node chunks
         */
        private static final int MAX_NUM_CHUNKS = 128;

        /**
         * The internal nodes, allocated in chunks to save bytecode
         */
        private static final Node[][] nodes = new Node[MAX_NUM_CHUNKS][];

        /**
         * The next available ID to put in the node list
         */
        private static int chunkNum = 0;
        private static int chunkOffset = 0;

        public static int put(Node node) {
            int index = chunkNum * NODE_CHUNK_SIZE + chunkOffset;
            if (chunkOffset == 0) {
                nodes[chunkNum] = new Node[NODE_CHUNK_SIZE];
            }
            nodes[chunkNum][chunkOffset++] = node;
            chunkOffset &= NODE_CHUNK_SIZE;
            if (chunkOffset == 0) {
                ++chunkNum;
            }
            return index;
        }

        public static Node get(int id) {
            return nodes[id / NODE_CHUNK_SIZE][id % NODE_CHUNK_SIZE];
        }
    }
}
