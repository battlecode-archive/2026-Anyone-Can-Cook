package japaya_alpha.impl.plans;

import japaya_alpha.goalplans.Macro;
import japaya_alpha.goalplans.PlanningMacroGoal;
import japaya_alpha.impl.Globals;
import japaya_alpha.impl.macros.GrabBabyRatMacro;

public class GrabBabyRatGoal extends PlanningMacroGoal {

    public GrabBabyRatGoal() {
        super(new GrabBabyRatMacro());
    }

    @Override
    protected boolean isDoneImpl() {
        return Globals.RC.getCarrying() != null;
    }

}
