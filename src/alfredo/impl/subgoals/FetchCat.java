package alfredo.impl.subgoals;

import alfredo.goals.LeafGoal;
import alfredo.impl.plans.BabyRatFetchCat;
import alfredo.util.Debugger;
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
