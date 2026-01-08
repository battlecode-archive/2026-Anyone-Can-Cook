package japaya_alpha.impl.plans;

import japaya_alpha.goalplans.PlanningMacroGoal;
import japaya_alpha.impl.macros.RepositionAndThrowBabyRatMacro;

public class RepositionAndThrowBabyRatGoal extends PlanningMacroGoal{

    public RepositionAndThrowBabyRatGoal() {
        super(new RepositionAndThrowBabyRatMacro());
        //TODO Auto-generated constructor stub
    }

    @Override
    protected boolean isDoneImpl() {
        // TODO return whether our thrown rat will hit a rat king
        // TODO Bonus: hold off on returning true if we can move closer to the rat king (closer range throws deal more damage)
        throw new UnsupportedOperationException("Unimplemented method 'isDoneImpl'");
    }
    
}
