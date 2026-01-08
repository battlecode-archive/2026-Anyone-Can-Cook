package japaya_alpha.impl.plans;

import japaya_alpha.goalplans.PlanningGoal;
import japaya_alpha.goalplans.PlanningSequentialGoal;

public class DetermineEnemyLocation extends PlanningSequentialGoal{
    public DetermineEnemyLocation(){
        this.subgoals = new PlanningGoal[3];
        subgoals[0] = new DetermineSymmetry();
        subgoals[1] = new ExploreForEnemyKing();
    }

    @Override
    protected boolean isDoneImpl() {
        // TODO: return true if our map symmetry can tell us where an enemy king is or if we stumble across an enemy king
        throw new UnsupportedOperationException("Unimplemented method 'isDoneImpl'");
    }
    
}
