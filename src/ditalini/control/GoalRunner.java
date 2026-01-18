package ditalini.control;

import java.util.PriorityQueue;

import battlecode.common.GameActionException;
import bolognese.control.actions.EndTurn;
import ditalini.control.actions.*;
import ditalini.control.goals.*;
import ditalini.impl.Globals;
import ditalini.util.*;

/**
 * The goal runner is responsible for using the DAG created by the Nodes and
 * weights to execute the robot's actions.
 */
public final class GoalRunner {

    /*
     * The root of the goal DAG
     */
    final static Goal root = Play.PLAY;

    final static OldNodeDistribution actions = new OldNodeDistribution();

    /*
     * The method that evaluates the goal DAG, and produces the next Action for the
     * robot to take. It propogates the weights by multiplying them, and goes until
     * an Action is found with a plurality.
     *
     * For terminology, a single branch of the tree is labeled with a weight, this
     * is the local information connecting two goals. Mass is what I am calling the
     * compounding of these weights. All actions will end up with a Mass between 0
     * and 1. We want to choose the goal with the highest Mass.
     *
     * Given the root, it executes a Best First Search on the goal DAG. This will be
     * done such that the goal with the highest mass is evaluated next. Actions are
     * accumulated with their masses, and once a plurality is guarnateed, that
     * action is returned.
     *
     * When the bot is very sure of what it should be doing, very little of the tree
     * needs to be evaluated. However, when it is not clear, the algorithm may
     * search a large portion of the tree.
     *
     * TODO: Think of a heuristic so that we can more efficiently search the DAG.
     * Something like A* but for goal weights.
     */
    public static void evaluate(Goal goal, int weight) throws GameActionException {

        NodeDistribution subNodes = goal.getSubNodes().normalize(weight);

        for (int i = subNodes.size(); --i >= 0;) {
            WeightedNode subNode = subNodes.atIndex(i);
            if (subNode.weight == 0) {
                continue;
            }
            switch (subNode.node) {
                case Goal subGoal -> {
                    evaluate(subGoal, subNode.weight);
                }
                case Action action -> {
                    actions.putOrIncrement(subNode.node.ID, subNode.weight);
                }
            }
        }
    }

    /*
     * The main method that runs the goal runner. It essentially just loops over the
     * evaluate function forever.
     */
    public static void run() {
        while (true) {
            try {
                // Debugger.resetClock("Eval loop");
                while (true) {
                    evaluate(root, Character.MAX_VALUE);
                    Action action = (Action) Node.Pool.get(actions.getBest());
                    actions.reset();
                    Debugger.info("Executing action: " + action);
                    if (!action.canRun()) {
                        Debugger.error("RETURNED ACTION THAT WE CAN'T DO");
                    }
                    action.run();
                    // Debugger.resetClock("Eval loop");
                }
            } catch (Exception e) {
                Debugger.exception(e);
                EndTurn.END_TURN.runNoThrow();
            }
        }
    }
}
