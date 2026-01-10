package japaya_alpha.goalplans;

import battlecode.common.*;

/**
 * Abstract base class for all goals in the framework.
 * Goals represent objectives that can be decomposed into instructions.
 */
public abstract class PlanningGoal {
    /** The fractional contribution of this goal to the root objective. */
    protected double weight = 1.0;

    protected PlanningGoal[] subgoals;

    // We only want to run `evaluate` when the game state updates. We store the resulting goalPlan
    public GoalPlan goalPlan=null;

    /**
     * Calculates the estimated cost of achieving this goal.
     * Does so by getting the constituent goalPlan's cost
     * 
     * @return Estimated cost metrics.
     */
    public Cost getCost(){
        if(goalPlan!=null){
            return goalPlan.getTotalCost();
        }else{
            //return intmax
            return new Cost(2147483647,2147483647);
        }
    }

    /**
     * Calculates the estimated risk of achieving this goal.
     * Does so by getting the constituent goalPlan's risk
     * 
     * @return Estimated risk metrics.
     */
    public Cost getRisk(){
        if(goalPlan!=null){
            return goalPlan.getTotalRisk();
        }else{
            //return intmax
            return new Cost(2147483647,214748364);
        }
    }

    /**
     * Runs the goal by simply running the first macro in the goalPlan
     */
    public void runImpl() throws GameActionException{
        if(goalPlan!=null){
            goalPlan.runImpl();
        }
    }

    /**
     * Gets the weight or priority of this goal's contribution to high-level
     * objectives.
     * Calculated as a percentage of the root goal.
     * 
     * @return Calculated weight value.
     */
    public double getWeight() {
        return weight;
    }


    /**
     * Goals are responsible for checking the global gamestate to see if they are done
     * 
     * @return whether the goal is done or not
     */
    protected abstract boolean isDoneImpl();

    /**
     * Recursively updates weights throughout the hierarchy.
     * 
     * @param parentWeight The weight inherited from the parent.
     */
    public abstract void updateWeights(double parentWeight);

    /**
     * Evaluates the goal and returns a plan consisting of instructions.
     * This is the hierarchical decomposition step.
     * Only run when the GameState changes
     * 
     * Instead of returning a goal plan, we set the goalPlan variable
     */
    public abstract void evaluate();

    @Override
    public String toString(){
        return "toString not implemented for goal type";
    }
}
