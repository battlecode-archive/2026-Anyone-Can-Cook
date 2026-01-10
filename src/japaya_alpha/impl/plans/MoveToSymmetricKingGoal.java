package japaya_alpha.impl.plans;

import japaya_alpha.goalplans.PlanningMacroGoal;
import japaya_alpha.impl.macros.MoveToSymmetricKingMacro;
import japaya_alpha.impl.Globals;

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
