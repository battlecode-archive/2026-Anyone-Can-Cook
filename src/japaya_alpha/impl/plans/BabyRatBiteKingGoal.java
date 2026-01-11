package japaya_alpha.impl.plans;

import battlecode.common.*;
import japaya_alpha.goalplans.PlanningMacroGoal;
import japaya_alpha.impl.Globals;
import japaya_alpha.impl.macros.BabyRatBiteKingMacro;

public class BabyRatBiteKingGoal extends PlanningMacroGoal {

    public BabyRatBiteKingGoal() {
        super(new BabyRatBiteKingMacro());
        // TODO Auto-generated constructor stub
    }

    @Override
    public boolean isDoneImpl() {
        // TODO return true if the king we are currently fighting dies
        return false;
    }

    @Override
    public double getWeight(){
        //TODO: return weight*(fraction of rat king health our attack will deal)
        //reasoning: in most cases, 1 attack won't kill the king rat, so we can't weigh it like it completely solves the BabyRatFightKing goal.
        MapLocation kingLoc = Globals.getEnemyRatKings().getClosest(Globals.RC.getLocation());
        if(kingLoc==null){
            //No king, assume full health
            return weight * (double) GameConstants.RAT_BITE_DAMAGE / UnitType.RAT_KING.health;
        }
        int id = Globals.getEnemyKingID(kingLoc);
        int hp = Globals.getEnemyKingHp(id);

        //Determine the bite damage using the BabyRatBiteKingMacro's current cheese cost
        int cheese = this.macro.getCost().values[1];
        double damage = GameConstants.RAT_BITE_DAMAGE + (int) Math.sqrt(cheese);

        return weight * Math.min((damage/hp),1.0);
    }

    @Override
    public String toString(){
        MapLocation kingLoc = Globals.getEnemyRatKings().getClosest(Globals.RC.getLocation());
        //Determine the bite damage using the BabyRatBiteKingMacro's current cheese cost
        int cheese = this.macro.getCost().values[1];
        double damage = GameConstants.RAT_BITE_DAMAGE + (int) Math.sqrt(cheese);
        return "BabyRatBiteKing: "+kingLoc+", damage: "+damage;
    }

}
