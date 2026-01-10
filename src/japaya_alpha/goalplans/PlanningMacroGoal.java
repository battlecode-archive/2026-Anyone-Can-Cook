package japaya_alpha.goalplans;

/**
 * A leaf-level goal that produces a single macro.
 * Completion is determined by a simple state key check.
 */
public abstract class PlanningMacroGoal extends PlanningGoal {
    //I know technically we could hold the 1 macro in goalPlan, but this makes things more clear
    protected final Macro macro;

    /**
     * Initializes an macro goal.
     * 
     * @param macro   The macro to produce.
     */
    public PlanningMacroGoal(Macro macro) {
        this.macro = macro;
    }

    @Override
    public Cost getCost() {
        return macro.getCost();
    }

    @Override
    public Cost getRisk() {
        return macro.getRisk();
    }

    @Override
    public void updateWeights(double parentWeight) {
        this.weight = parentWeight;
    }

    @Override
    /**
     * IMPORTANT: evaluate must be called on the leaf nodes first so they can update the macros before anything else
     * TODO: figure out a way to remove this coupling/ordering-dependency
     */
    public void evaluate() {
        macro.updateCost();
        macro.updateRisk();
        GoalPlan plan = new GoalPlan(1);
        if (!isDoneImpl()) {
            plan.addMacro(macro);
        }
        this.goalPlan = plan;
    }
}
