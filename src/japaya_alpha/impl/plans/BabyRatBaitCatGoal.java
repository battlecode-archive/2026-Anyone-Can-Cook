package japaya_alpha.impl.plans;

import japaya_alpha.goalplans.PlanningMacroGoal;
import japaya_alpha.impl.macros.BabyRatBaitCatMacro;

public class BabyRatBaitCatGoal extends PlanningMacroGoal{

    public BabyRatBaitCatGoal() {
        super(new BabyRatBaitCatMacro());
    }

    @Override
    protected boolean isDoneImpl() {
        //TODO: return true once we've brought a cat into close range of an enemy king
        return false;
    }

    @Override
    public String toString(){
        return "BabyRatBaitCat";
    }
    
}
