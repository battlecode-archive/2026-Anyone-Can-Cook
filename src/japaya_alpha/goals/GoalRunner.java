package japaya_alpha.goals;

import japaya_alpha.impl.Globals;
import japaya_alpha.impl.actions.*;
import japaya_alpha.util.*;

// This is the goal driver. It is responsible for managing the running
// of the goals. To use, all that should be necessary is to call:
//
//      GoalRunner.run(rc, rootGoal);
//
// This will execute rootGoal's run() method, which should be implemented
// to create subgoals, with their own execution.
//
// The run method is called on each goal, from the root to the leaf
// after every action, allowing each goal to "preempt" its sub-goal
// and change course on every state change.
public final class GoalRunner {

    private static int iteration = 0;
    private static int lastAction = 0;
    private static final int INACTION_THRESHOLD = 1;

    // Run starts with the root goal, and executes each subgoal.
    // Goals can set their subgoals when they are run. If a goal
    // is marked either done, or null, it will not be executed.
    public static void run(Goal root) {
        try {
            // We should never be passed a null root goal
            if (root == null) {
                new Crash("Root goal is null").run();
            }

            // Repeatedly run the root goal until it is completed
            while (!root.isDone()) {
                Debugger.resetDebugString(Integer.toString(++iteration));
                // Iterate throuh subgoals until we hit one that is done
                for (Goal goal = root; goal != null; goal = goal.getSubgoal()) {
                    if (goal.run()) {
                        recordAction(); // Completing a goal is considered an action here
                        break;
                    }
                }

                if (lastAction + INACTION_THRESHOLD <= iteration) {
                    Debugger.error(
                            "Went " + INACTION_THRESHOLD + " goal iteration(s) without action, ending turn");
                    Globals.endTurn.run();
                }
            }
        } catch (Exception e) {
            Debugger.exception(e);
        } finally {
            new Crash("Exited the goal runner").runNoThrow();
        }
    }

    public static void recordAction() {
        lastAction = iteration;
    }
}
