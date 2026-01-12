package japaya_alpha.goalplans;

import battlecode.common.*;
import japaya_alpha.util.Debugger;

/**
 * A goal that executes its subgoals in a strict total-order sequence.
 * The total cost and risk are the sum of the subgoals.
 */
public abstract class PlanningSequentialGoal extends PlanningGoal {

    @Override
    public boolean isDoneImpl() {

        for (int i = 0; i < subgoals.length; i++) {
            if (!subgoals[i].isDoneImpl()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Propagates weight to subgoals.
     */
    @Override
    public void updateWeights(double parentWeight) {
        this.weight = parentWeight;

        double childWeight = parentWeight / subgoals.length;
        for (int i = 0; i < subgoals.length; i++) {
            subgoals[i].updateWeights(childWeight);
        }
    }

    @Override
    public void evaluate() {
        GoalPlan plan = null;
        for (int i = 0; i < subgoals.length; i++) {
            //int bytecodeBefore = Clock.getBytecodeNum();
            subgoals[i].evaluate();
            //Debugger.appendDebugString("[Sequential] Bytecode spent evaluating "+subgoals[i].toString()+": "+(Clock.getBytecodeNum()-bytecodeBefore));
            //System.out.println("[Sequential] "+subgoals[i].toString()+" plan: "+subgoals[i].goalPlan.toString());
            if (!subgoals[i].isDoneImpl()) {
                GoalPlan subgoalPlan = subgoals[i].goalPlan;
                if (plan == null) {
                    plan = subgoalPlan;
                } else {
                    plan.append(subgoalPlan);
                }
            }
        }
        goalPlan = plan != null ? plan : new GoalPlan();
    }
}
