package japaya_alpha.impl.plans;

import japaya_alpha.goalplans.PlanningGoal;
import japaya_alpha.goalplans.PlanningSequentialGoal;

public class BabyRatFetchCat extends PlanningSequentialGoal{
    public BabyRatFetchCat(){
        this.subgoals = new PlanningGoal[2];
        // Find cat
        this.subgoals[0]=new BabyRatExploreForCat();
        // Bait cat
        this.subgoals[1]=new BabyRatBaitCatGoal();
    }

    @Override
    public boolean isDoneImpl() {
        // fetch don't stop
        // maybe it stops when we reach an enemy rat king + we have a cat on our tail
        return false;
    }

    @Override
    public String toString(){
        return "BabyRatRush";
    }
}
