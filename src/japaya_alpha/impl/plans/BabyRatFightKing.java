package japaya_alpha.impl.plans;

import japaya_alpha.goalplans.Cost;
import japaya_alpha.goalplans.PlanningBranchingGoal;
import japaya_alpha.goalplans.PlanningGoal;

public class BabyRatFightKing extends PlanningBranchingGoal {

    public BabyRatFightKing() {
        super(new Cost(100, 3), new Cost(100, 10));
        // TODO: pick better cost and risk budgets

        // None of these subgoals fully fulfill the goal of killing the king.
        // However, they are weighed so that we only have to consider 1 'iteration' of
        // each (ie: 1 throw, 1 attack, or 1 trap)
        // The subgoals are also structured to functionally never return
        // isDoneImpl()==true so they can loop
        this.subgoals = new PlanningGoal[1];
        this.subgoals[0] = new BabyRatBiteKingGoal();
        //this.subgoals[1] = new ThrowBabyRatAtKingGoal();
        //this.subgoals[2] = new LayTrapForEnemyKingGoal();
    }

    @Override
    public boolean isDoneImpl() {
        // TODO return true only when the king rat we are currently engaged with dies
        return false;
    }

    @Override
    public String toString(){
        return "BabyRatFightKing";
    }
}
