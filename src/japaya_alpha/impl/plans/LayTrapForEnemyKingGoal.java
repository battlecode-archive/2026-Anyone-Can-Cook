package japaya_alpha.impl.plans;

import japaya_alpha.goalplans.PlanningMacroGoal;
import japaya_alpha.impl.macros.LayTrapForEnemyKingMacro;

public class LayTrapForEnemyKingGoal extends PlanningMacroGoal{

    public LayTrapForEnemyKingGoal() {
        super(new LayTrapForEnemyKingMacro());
    }

    @Override
    protected boolean isDoneImpl() {
        // TODO return true only when the king rat we are currently engaged with dies
        throw new UnsupportedOperationException("Unimplemented method 'isDoneImpl'");
    }
    
    @Override
    public double getWeight(){
        //TODO: return weight*(fraction of rat king health a trap will deal)
        //reasoning: in most cases, 1 trap won't kill the king rat, so we can't weigh it like it completely solves the BabyRatFightKing goal.
        return weight;
    }
}
