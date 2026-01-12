package japaya_alpha.impl.subgoals;

import japaya_alpha.goals.LeafGoal;
import japaya_alpha.impl.plans.BabyRatFetchCat;
import japaya_alpha.util.Debugger;
import battlecode.common.*;

public class FetchCat extends LeafGoal{
    BabyRatFetchCat planningRoot;

    public FetchCat(){
        planningRoot = new BabyRatFetchCat();
    }

    @Override
    public boolean isDone() {
        return planningRoot.isDoneImpl();
    }

    @Override
    protected void runImpl() throws GameActionException {
        planningRoot.evaluate();
        //System.out.println("[ROOT] goalplan: "+planningRoot.goalPlan);
        //Debugger.appendDebugString(planningRoot.goalPlan.toString());
        planningRoot.runImpl();
    }
}
