package japaya_alpha.goalplans;


import battlecode.common.*;

import japaya_alpha.impl.Globals;
/**
 * A goal that has multiple subgoals representing different paths.
 * Selecting the "favored" path is based on a Value heuristic (Weight / (Cost +
 * Risk)).
 * Other paths are merged into the plan based on the state confidence and global
 * budgets.
 */
public abstract class PlanningBranchingGoal extends PlanningGoal {

    private final Cost maxCostBudget;
    private final Cost maxRiskBudget;

    public PlanningBranchingGoal(Cost maxCostBudget, Cost maxRiskBudget) {
        this.maxCostBudget = maxCostBudget;
        this.maxRiskBudget = maxRiskBudget;
    }


    @Override
    public boolean isDoneImpl() {
        int favoredIndex = getFavoredIndex();
        return subgoals[favoredIndex].isDoneImpl();
    }

    @Override
    public void updateWeights(double parentWeight) {
        this.weight = parentWeight;
        for (int i = 0; i < subgoals.length; i++) {
            subgoals[i].updateWeights(parentWeight);
        }
    }

    @Override
    public void evaluate() {

        int favoredIndex = getFavoredIndex();

        double confidence = Globals.confidence;
        double multiplier = 1.0 - confidence;

        Cost currentCostBudget = applyMultiplier(maxCostBudget, multiplier);
        Cost currentRiskBudget = applyMultiplier(maxRiskBudget, multiplier);

        for (int i = 0; i < subgoals.length; i++) {
            int bytecodeBefore = Clock.getBytecodeNum();
            subgoals[i].evaluate();
            //System.out.println("[Branching] Bytecode spent evaluating "+subgoals[i].toString()+": "+(Clock.getBytecodeNum()-bytecodeBefore));
            //System.out.println("[Sequential] "+subgoals[i].toString()+" plan: "+subgoals[i].goalPlan.toString());
        }
        
        GoalPlan primaryPlan = subgoals[favoredIndex].goalPlan;

        for (int i = 0; i < subgoals.length; i++) {
            if (i == favoredIndex)
                continue;

            GoalPlan secondaryPlan = subgoals[i].goalPlan;
            primaryPlan.merge(
                secondaryPlan,
                currentCostBudget,
                currentRiskBudget
            );
        }

        goalPlan = primaryPlan;
    }

    /**
     * Value = Weight / (Cost + Risk)
     */
    private int getFavoredIndex() {
        int favoredIndex = 0;
        double bestValue = -1.0;

        for (int i = 0; i < subgoals.length; i++) {
            double weight = subgoals[i].getWeight();

            Cost cr = subgoals[i].getCost().copy();
            cr.add(subgoals[i].getRisk());

            double costMag = 0;
            for (int v : cr.values)
                costMag += v;

            if (costMag <= 0)
                costMag = 0.01;

            double value = weight / costMag;
            if (value > bestValue) {
                bestValue = value;
                favoredIndex = i;
            }
        }
        return favoredIndex;
    }

    private Cost applyMultiplier(Cost budget, double multiplier) {
        int[] vals = new int[budget.values.length];
        for (int i = 0; i < vals.length; i++) {
            vals[i] = (int) (budget.values[i] * multiplier);
        }
        return new Cost(vals);
    }
}
