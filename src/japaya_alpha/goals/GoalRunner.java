package japaya_alpha.goals;

import battlecode.common.*;
import japaya_alpha.impl.Globals;
import japaya_alpha.impl.actions.*;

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
            int iteration = 0;
            while (!root.isDone()) {
                Globals.debugStringBuilder.setLength(0);
                Globals.debugStringBuilder.append(++iteration);
                // Iterate throuh subgoals until we hit one that is done
                for (Goal goal = root; goal != null; goal = goal.getSubgoal()) {
                    if (goal.run()) {
                        break;
                    }
                }
            }
        } catch (GameActionException e) {
            System.out.println("GameActionException");
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("Exception");
            e.printStackTrace();
        } finally {
            new Crash("Exited the goal runner").runNoThrow();
        }
    }
}
