package japaya_alpha.impl.subgoals;

import battlecode.common.*;
import japaya_alpha.goals.LeafGoal;
import japaya_alpha.impl.plans.BabyRatRush;
import japaya_alpha.util.Debugger;

public class RushKing extends LeafGoal{

    BabyRatRush planningRoot;

    public RushKing(){
        planningRoot = new BabyRatRush();
    }

    @Override
    public boolean isDone() {
        return planningRoot.isDoneImpl();
    }

    @Override
    protected void runImpl() throws GameActionException {
        planningRoot.evaluate();
        //System.out.println("[ROOT] goalplan: "+planningRoot.goalPlan);
        Debugger.appendDebugString(planningRoot.goalPlan.toString());
        planningRoot.runImpl();
    }
    
}
