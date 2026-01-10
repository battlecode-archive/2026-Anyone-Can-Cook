package japaya_alpha.impl.plans;

import battlecode.common.*;
import japaya_alpha.goalplans.PlanningMacroGoal;
import japaya_alpha.impl.Globals;
import japaya_alpha.impl.macros.LayTrapForEnemyKingMacro;

public class LayTrapForEnemyKingGoal extends PlanningMacroGoal {

    public LayTrapForEnemyKingGoal() {
        super(new LayTrapForEnemyKingMacro());
    }

    @Override
    public boolean isDoneImpl() {
        // TODO return true only when the king rat we are currently engaged with dies
        return false;
    }

    @Override
    public double getWeight(){
        //TODO: return weight*(fraction of rat king health a trap will deal)
        //reasoning: in most cases, 1 trap won't kill the king rat, so we can't weigh it like it completely solves the BabyRatFightKing goal.
        MapLocation kingLoc = Globals.getEnemyRatKings().getClosest(Globals.RC.getLocation());
        int id = Globals.getEnemyKingID(kingLoc);
        int hp = Globals.getEnemyKingHp(id);
        return weight * Math.min((50.0/hp),1.0);
    }

    @Override
    public String toString(){
        return "LayTrapForEnemyKingGoal";
    }

}
