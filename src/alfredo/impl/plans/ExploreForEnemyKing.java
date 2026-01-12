package alfredo.impl.plans;

import alfredo.goalplans.PlanningMacroGoal;
import alfredo.impl.Globals;
import alfredo.impl.macros.ExploreMacro;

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
