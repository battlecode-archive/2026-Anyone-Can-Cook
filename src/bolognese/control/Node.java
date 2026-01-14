package bolognese.control;

import bolognese.util.Debugger;

/**
 * The Node interface is used to represent Nodes in the goals DAG. Nodes must be
 * either Goals, who suggest other Goals / Actions, or Actions, which are the
 * "Terminal" nodes of the DAG.
 */
public sealed abstract class Node permits Goal, Action {

    /**
     * A unique identifier for this action instance. This doubles as the index to
     * find the node in the pool
     */
    public final int ID;

    Node() {
        ID = Pool.put(this);
    }

    /**
     * The pool of nodes under management.
     */
    protected static class Pool {
        /**
         * The chunk size nodes are allocated in
         *
         * NOTE: POWERS OF 2 ARE MORE BYTECODE EFFICIENT
         */
        private static final int NODE_CHUNK_SIZE = 64;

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

        protected static int put(Node node) {
            int index = chunkNum * NODE_CHUNK_SIZE + chunkOffset;
            if (chunkOffset == 0) {
                nodes[chunkNum] = new Node[NODE_CHUNK_SIZE];
            }
            nodes[chunkNum][chunkOffset++] = node;
            chunkOffset %= NODE_CHUNK_SIZE;
            if (chunkOffset == 0) {
                ++chunkNum;
            }
            return index;
        }

        public static Node get(int index) {
            return nodes[index / NODE_CHUNK_SIZE][index % NODE_CHUNK_SIZE];
        }
    }

    @Override
    final public String toString() {
        String fullClassName = getClass().toString();
        return new StringBuilder().append(nodeCategory()).append(":")
                .append(fullClassName.substring(fullClassName.lastIndexOf('.') + 1)).append("(").append(paramString())
                .append(")").toString();
    }

    protected String nodeCategory() {
        return "";
    }

    protected String paramString() {
        return "";
    }
}
