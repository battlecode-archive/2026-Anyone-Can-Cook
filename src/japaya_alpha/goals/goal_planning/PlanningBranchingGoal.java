package japaya_alpha.goals.goal_planning;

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
    public boolean isDone() {
        int favoredIndex = getFavoredIndex();
        return subgoals[favoredIndex].isDone();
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
        GameState state = GameState.GAMESTATE;

        int favoredIndex = getFavoredIndex();
        GoalPlan primaryPlan = subgoals[favoredIndex].goalPlan;

        double confidence = state.getConfidence();
        double multiplier = 1.0 - confidence;

        Cost currentCostBudget = applyMultiplier(maxCostBudget, multiplier);
        Cost currentRiskBudget = applyMultiplier(maxRiskBudget, multiplier);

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
        GameState state = GameState.GAMESTATE;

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
