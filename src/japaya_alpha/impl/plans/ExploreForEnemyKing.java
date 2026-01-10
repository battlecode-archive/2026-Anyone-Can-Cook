package japaya_alpha.impl.plans;

import japaya_alpha.goalplans.PlanningMacroGoal;
import japaya_alpha.impl.Globals;
import japaya_alpha.impl.macros.ExploreMacro;

public class ExploreForEnemyKing extends PlanningMacroGoal{

    public ExploreForEnemyKing() {
        super(new ExploreMacro());
    }

    @Override
    protected boolean isDoneImpl() {
        return !Globals.getEnemyRatKings().isEmpty();
    }

    @Override
    public String toString(){
        return "ExploreForEnemyKing";
    }

}
