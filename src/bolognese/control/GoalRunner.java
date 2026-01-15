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
        Debugger.resetClock("Evaluate");

        int x = 3;

        Debugger.showClock("----------");
        int casted = (char) x;
        Debugger.showClock("int -> char cast");
        String s = String.format("%.3f", 1.23481);
        Debugger.showClock("double -> string fmt");
        Globals.RC.resign();

        if (root == null) {
            return null;
        }

        Debugger.showClock("null check");
        // If the root is an action we can skip all this
        if (root instanceof Action) {
            return (Action) root;
        }
        Debugger.showClock("Action check");

        // The priority queue of Nodes to search next
        final PriorityQueue<Weighted<Goal>> fringe = new PriorityQueue<>(
                (w1, w2) -> Double.compare(w2.weight, w1.weight));

        Debugger.showClock("Priority Queue Init");

        // Map of actions to their masses
        final IntToDoubleMap actions = new IntToDoubleMap();

        Debugger.showClock("Action Map Init");

        // The best action we have found
        Weighted<Action> candidate = new Weighted<>(EndTurn.END_TURN, 0);

        Debugger.showClock("Candidate init");

        // Pull from the queue until we run out or have a plurality
        fringe.add(new Weighted<>((Goal) root, 1));

        Debugger.showClock("Added new root to queue");
        Weighted<Goal> item;
        while ((item = fringe.poll()) != null) {
            Debugger.showClock("Loop condition check");
            Debugger.showClock("Evaluating " + item);
            Goal goal = item.value;
            double weight = item.weight;

            Debugger.showClock("Local references to goal / weight");
            NodeDistribution subNodes = goal.getSubNodes().normalize();
            Debugger.showClock("Get subnodes");
            if (subNodes == null) {
                continue;
            }
            Debugger.showClock("Null subnodes check");
            double[] weights = subNodes.getWeights();
            Node[] nodes = subNodes.getValues();
            Debugger.showClock("Local refs to weights / nodes ");
            for (int i = nodes.length; --i >= 0;) {
                Debugger.showClock("Subnode condition check");
                Debugger.showClock("Subnode " + nodes[i]);
                if (weights[i] == 0) {
                    continue;
                }
                Debugger.showClock("Zero weight check");
                switch (nodes[i]) {
                    case Goal subGoal -> {
                        Debugger.showClock("Switch type check (goal case)");
                        Weighted<Goal> weighted = new Weighted<Goal>(subGoal, weight * weights[i]);
                        Debugger.showClock("Created new weighted");
                        fringe.add(weighted);
                        Debugger.showClock("Pushed weighted to queue");
                    }
                    case Action action -> {
                        Debugger.showClock("Switch type check (action case)");
                        double newWeight = weight * weights[i] + actions.get(action.ID);
                        Debugger.showClock("Calculated new action weight");
                        double mass = actions.put(action.ID, newWeight);
                        Debugger.showClock("Put new action in map");
                        // TODO: Once we have a candidate, we can start checking bytecode limits
                        // and stop iterating if we get close
                        if (mass > candidate.weight) {
                            Debugger.showClock("New best check");
                            candidate = new Weighted<>(action, mass);
                            Debugger.showClock("New best set");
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
