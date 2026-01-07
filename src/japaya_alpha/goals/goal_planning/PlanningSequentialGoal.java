package japaya_alpha.goals.goal_planning;

/**
 * A goal that executes its subgoals in a strict total-order sequence.
 * The total cost and risk are the sum of the subgoals.
 */
public abstract class PlanningSequentialGoal extends PlanningGoal {

    @Override
    public boolean isDone() {
        GameState state = GameState.GAMESTATE;

        for (int i = 0; i < subgoals.length; i++) {
            if (!subgoals[i].isDone()) {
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
        GameState state = GameState.GAMESTATE;

        GoalPlan plan = null;

        int metrics = subgoals[0].getCost().values.length;

        for (int i = 0; i < subgoals.length; i++) {
            if (!subgoals[i].isComplete()) {
                GoalPlan subgoalPlan = subgoals[i].goalPlan;
                if (plan == null) {
                    plan = subgoalPlan;
                } else {
                    plan.append(subgoalPlan, Cost.zero(metrics), Cost.zero(metrics));
                }
            }
        }
        goalPlan = plan != null ? plan : new GoalPlan();
    }
}
