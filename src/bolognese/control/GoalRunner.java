package bolognese.control;

import java.util.PriorityQueue;

import bolognese.control.actions.*;
import bolognese.control.goals.*;
import bolognese.impl.Globals;
import bolognese.util.*;

/**
 * The goal runner is responsible for using the DAG created by the Nodes and
 * weights to execute the robot's actions.
 */
public final class GoalRunner {

    /*
     * The root of the goal DAG
     */
    final static Node root = Play.PLAY;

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
    public static Action evaluate() {
        if (root == null) {
            return null;
        }

        // If the root is an action we can skip all this
        if (root instanceof Action) {
            return (Action) root;
        }

        // The priority queue of Nodes to search next
        final PriorityQueue<Weighted<Goal>> fringe = new PriorityQueue<>(
                (w1, w2) -> Double.compare(w2.weight, w1.weight));

        // Map of actions to their masses
        final IntToDoubleMap actions = new IntToDoubleMap();

        // The best action we have found
        Weighted<Action> candidate = new Weighted<>(new EndTurn(), 0);
        Debugger.setDebugString(candidate.toString());

        // Pull from the queue until we run out or have a plurality
        fringe.add(new Weighted<>((Goal) root, 1));
        Weighted<Goal> item;
        while ((item = fringe.poll()) != null) {
            Debugger.debug("Evaluating " + item);
            Goal goal = item.value;
            double weight = item.weight;

            NodeDistribution subNodes = goal.getSubNodes().normalize();
            if (subNodes == null) {
                continue;
            }
            double[] weights = subNodes.getWeights();
            Node[] nodes = subNodes.getValues();
            for (int i = nodes.length; --i >= 0;) {
                if (weights[i] == 0) {
                    continue;
                }
                switch (nodes[i]) {
                    case Goal subGoal -> {
                        Weighted<Goal> weighted = new Weighted<Goal>(subGoal, weight * weights[i]);
                        Debugger.fine("Pushing " + weighted + " to the queue");
                        fringe.add(weighted);
                    }
                    case Action action -> {
                        double newWeight = weight * weights[i] + actions.get(action.ID);
                        Debugger.fine("Putting action " + action + " with weight " + newWeight);
                        double mass = actions.put(action.ID, newWeight);
                        // TODO: Once we have a candidate, we can start checking bytecode limits
                        // and stop iterating if we get close
                        if (mass > candidate.weight) {
                            candidate = new Weighted<>(action, mass);
                            Debugger.debug("Found new best action " + candidate);
                            Debugger.setDebugString(candidate.toString());
                        }
                    }
                }
            }
        }
        return candidate.value;
    }

    /*
     * The main method that runs the goal runner. It essentially just loops over the
     * evaluate function forever.
     */
    public static void run() {
        Action action;
        try {
            while ((action = evaluate()) != null) {
                Debugger.info("Executing action: " + action);
                action.run();
            }
        } catch (Exception e) {
            Debugger.exception(e);
        }
    }
}
