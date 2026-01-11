package japaya_alpha.impl.plans;

import japaya_alpha.goalplans.PlanningGoal;
import japaya_alpha.goalplans.Cost;
import japaya_alpha.goalplans.PlanningBranchingGoal;
import japaya_alpha.impl.Globals;
//import japaya_alpha.util.SymmetryManager;

public class DetermineEnemyLocation extends PlanningBranchingGoal{
    public DetermineEnemyLocation(){
        super(new Cost(100, 3), new Cost(100, 10));
        this.subgoals = new PlanningGoal[2];
        subgoals[0] = new MoveToSymmetricKingGoal();
        subgoals[1] = new ExploreForEnemyKing();
    }

    @Override
    public boolean isDoneImpl() {
        // TODO: return true if our map symmetry can tell us where an enemy king is or if we stumble across an enemy king
        //return SymmetryManager.getSym()!=0 || !Globals.getEnemyRatKings().isEmpty();
        return !Globals.getEnemyRatKings().isEmpty();
    }
    
    @Override
    public String toString(){
        return "DetermineEnemyLocation";
    }

}
