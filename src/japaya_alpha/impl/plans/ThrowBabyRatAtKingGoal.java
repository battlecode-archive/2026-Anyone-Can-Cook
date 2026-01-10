package japaya_alpha.impl.plans;

import battlecode.common.*;
import japaya_alpha.goalplans.PlanningGoal;
import japaya_alpha.goalplans.PlanningSequentialGoal;
import japaya_alpha.impl.Globals;

public class ThrowBabyRatAtKingGoal extends PlanningSequentialGoal {

    public ThrowBabyRatAtKingGoal() {
        this.subgoals = new PlanningGoal[2];
        this.subgoals[0] = new GrabBabyRatGoal();
        this.subgoals[1] = new RepositionAndThrowBabyRatGoal();
    }

    @Override
    public boolean isDoneImpl() {
        // TODO return true only when the king rat we are currently engaged with dies
        return false;
    }

    @Override
    public double getWeight() {
        // TODO: return weight*(fraction of rat king health we expect the throw to deal)
        // reasoning: in most cases, 1 throw won't kill the king rat, so we can't weigh
        // it like it completely solves the BabyRatFightKing goal.
        MapLocation kingLoc = Globals.getEnemyRatKings().getClosest(Globals.RC.getLocation());
        int id = Globals.getEnemyKingID(kingLoc);
        int hp = Globals.getEnemyKingHp(id);
        return weight * Math.min((10.0 / hp), 1.0);
    }

    @Override
    public String toString(){
        return "ThrowBabyRatAtKingGoal";
    }
}
