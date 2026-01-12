package alfredo.impl.subgoals;

import battlecode.common.*;
import alfredo.goals.LeafGoal;
import alfredo.impl.plans.BabyRatRush;
import alfredo.util.Debugger;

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
        //int bytecodeBefore = Clock.getBytecodeNum();
        planningRoot.evaluate();
        //int bytecodeBetween = Clock.getBytecodeNum();
        //Debugger.appendDebugString("Total evaluate bytecode: "+(bytecodeBetween-bytecodeBefore));
        //System.out.println("[ROOT] goalplan: "+planningRoot.goalPlan);
        Debugger.appendDebugString(planningRoot.goalPlan.toString());
        planningRoot.runImpl();
        //Debugger.appendDebugString("Total runImpl bytecode: "+(Clock.getBytecodeNum()-bytecodeBetween));
    }
    
}
