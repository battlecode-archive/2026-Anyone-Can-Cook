package japaya_alpha.impl.plans;

import japaya_alpha.goalplans.PlanningSequentialGoal;

public class MoveToEnemyLocation extends PlanningSequentialGoal{

    @Override
    protected boolean isDoneImpl() {
        // TODO return true if we are within 'attacking range' of an enemy king
        // 'attacking range isn't necessarily a baby rat's attack range. It is simply the effective range where we can start doing our FightEnemy
        throw new UnsupportedOperationException("Unimplemented method 'isDoneImpl'");
    }
    
}
