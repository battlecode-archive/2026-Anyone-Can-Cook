package alfredo.impl.plans;

import alfredo.goalplans.PlanningMacroGoal;
import alfredo.impl.Globals;
import alfredo.impl.macros.ExploreMacro;

public class BabyRatExploreForCat extends PlanningMacroGoal{
    public BabyRatExploreForCat() {
        super(new ExploreMacro());
    }

    @Override
    protected boolean isDoneImpl() {
        //return !Globals.getEnemyRatKings().isEmpty();
        // Return true if we have a cat in our range and its within our vision radius (with some wiggle room)
        return !Globals.getCats().isEmpty();
    }

    @Override
    public String toString(){
        return "ExploreForCats";
    }
}
