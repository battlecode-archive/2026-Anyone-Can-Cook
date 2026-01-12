package alfredo.impl.plans;

import alfredo.goalplans.PlanningMacroGoal;
import alfredo.impl.macros.MoveToSymmetricKingMacro;
import alfredo.impl.Globals;

public class MoveToSymmetricKingGoal extends PlanningMacroGoal {

    public MoveToSymmetricKingGoal() {
        super(new MoveToSymmetricKingMacro());
    }

    @Override
    public boolean isDoneImpl() {
        return !Globals.getEnemyRatKings().isEmpty();
    }

    @Override
    public String toString(){
        return "MoveToSymmetricKingGoal";
    }
}
