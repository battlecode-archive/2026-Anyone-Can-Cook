package japaya_alpha.impl.plans;

import japaya_alpha.goalplans.PlanningMacroGoal;
import japaya_alpha.impl.macros.BabyRatBiteKingMacro;

public class BabyRatBiteKingGoal extends PlanningMacroGoal{

    public BabyRatBiteKingGoal() {
        super(new BabyRatBiteKingMacro());
        //TODO Auto-generated constructor stub
    }

    @Override
    protected boolean isDoneImpl() {
        // TODO return true if the king we are currently fighting dies
        throw new UnsupportedOperationException("Unimplemented method 'isDoneImpl'");
    }
    
    @Override
    public double getWeight(){
        //TODO: return weight*(fraction of rat king health our attack will deal)
        //reasoning: in most cases, 1 attack won't kill the king rat, so we can't weigh it like it completely solves the BabyRatFightKing goal.
        return weight;
    }
}
