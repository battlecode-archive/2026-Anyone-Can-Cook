package japaya_alpha.impl.plans;

import japaya_alpha.goalplans.PlanningGoal;
import japaya_alpha.goalplans.PlanningSequentialGoal;

public class BabyRatRush extends PlanningSequentialGoal {

    public BabyRatRush() {
        this.subgoals = new PlanningGoal[3];
        subgoals[0] = new DetermineEnemyLocation();
        subgoals[1] = new MoveToEnemyLocation();
        subgoals[2] = new BabyRatFightKing();
    }

    @Override
    protected boolean isDoneImpl() {
        // rush don't stop
        return false;
    }

}
