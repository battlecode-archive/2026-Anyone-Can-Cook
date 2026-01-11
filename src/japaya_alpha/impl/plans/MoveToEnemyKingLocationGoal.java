package japaya_alpha.impl.plans;

import japaya_alpha.goalplans.PlanningMacroGoal;
import japaya_alpha.impl.Globals;
import japaya_alpha.impl.macros.MoveToEnemyKingLocationMacro;

public class MoveToEnemyKingLocationGoal extends PlanningMacroGoal {

    public MoveToEnemyKingLocationGoal() {
        super(new MoveToEnemyKingLocationMacro());
    }

    @Override
    public boolean isDoneImpl() {
        // TODO return true if we are within 'attacking range' of an enemy king
        // 'attacking range isn't necessarily a baby rat's attack range. It is simply
        // the effective range where we can start doing our FightEnemy
        if (Globals.getEnemyRatKings().isEmpty()) {
            return false;
        }
        return Globals.FASTMATH.chebyshevDistance(Globals.RC.getLocation(),
                Globals.getEnemyRatKings().getClosest(Globals.RC.getLocation())) < 5; // idk
    }

    @Override
    public String toString() {
        return "MoveToEnemyKingLocationGoal: " + Globals.getEnemyRatKings().getClosest(Globals.RC.getLocation());
    }

}
