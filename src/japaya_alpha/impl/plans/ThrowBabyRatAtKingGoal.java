package japaya_alpha.impl.plans;

import japaya_alpha.goalplans.PlanningGoal;
import japaya_alpha.goalplans.PlanningSequentialGoal;

public class ThrowBabyRatAtKingGoal extends PlanningSequentialGoal{

    public ThrowBabyRatAtKingGoal(){
        this.subgoals=new PlanningGoal[2];
        this.subgoals[0]=new GrabBabyRatGoal();
        this.subgoals[1]=new RepositionAndThrowBabyRatGoal();
    }

    @Override
    protected boolean isDoneImpl() {
        // TODO return true only when the king rat we are currently engaged with dies
        throw new UnsupportedOperationException("Unimplemented method 'isDoneImpl'");
    }

    @Override
    public double getWeight(){
        //TODO: return weight*(fraction of rat king health we expect the throw to deal)
        //reasoning: in most cases, 1 throw won't kill the king rat, so we can't weigh it like it completely solves the BabyRatFightKing goal.
        return weight;
    }
}
