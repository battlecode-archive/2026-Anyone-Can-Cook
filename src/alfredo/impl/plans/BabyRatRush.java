package alfredo.impl.plans;

import alfredo.goalplans.PlanningGoal;
import alfredo.goalplans.PlanningSequentialGoal;

public class BabyRatRush extends PlanningSequentialGoal {

    public BabyRatRush() {
        this.subgoals = new PlanningGoal[3];
        subgoals[0] = new DetermineEnemyLocation();
        subgoals[1] = new MoveToEnemyKingLocationGoal();
        //subgoals[2] = new BabyRatFightKing();
        subgoals[2] = new BabyRatBiteKingGoal();
    }

    @Override
    public boolean isDoneImpl() {
        // rush don't stop
        return false;
    }

    @Override
    public String toString(){
        return "BabyRatRush";
    }

}
