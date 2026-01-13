package bolognese.control;

import bolognese.control.goals.*;

/**
 * The Goal class represents a longer term plan that the robot wants to carry
 * out. It is responsible for returning a weighted list of Nodes when it runs.
 *
 * The weights in the list indicate how confident we are that we should choose
 * this subgoal. The weights should add up to 1. These weights are propogated
 * throughout the DAG so every goal has an input on the final Action.
 *
 * The interconnected Goals should form a DAG. It is perfectly fine for multiple
 * goals to pick the same Goal or Action as a sub-Node. This allows us to hedge
 * our bets, and choose actions that are likely to benefit multiple Goals.
 *
 * A Goal can choose a mix of Actions and Goals as their sub-Nodes. This allows
 * for full freedom in mixing long and short term planning.
 */
non-sealed public abstract class Goal extends Node {

    /**
     * This method should return the Distribution of sub-Nodes that the goal
     * chooses. It is free to make this decision however it wants. It can be fixed,
     * or a function of the game state, or have any sort of internal logic. It may
     * return just Actions, just Goals, or a mix of both.
     *
     * The only requirements are that the total weights in the distribution must add
     * up to 1.
     */
    public abstract Distribution<Node> getSubNodes();

    @Override
    final public String toString() {
        String fullClassName = getClass().toString();
        return "Goal:" + fullClassName.substring(fullClassName.lastIndexOf('.') + 1);
    }

    // Fully stateless
    public static final RatKing RAT_KING = new RatKing();
    public static final SpawnRat SPAWN_RAT = new SpawnRat();

    /**
     * Some goals will need to maintain state. See Actions for examples of that.
     * This
     * might include things like ProtectCheeseMine(loc), or Pathfind(loc) We would
     * want one goal per location.
     */
}
