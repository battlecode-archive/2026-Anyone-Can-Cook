package japaya_alpha.goals;

// Generic branching goal type
public abstract class BranchingGoal extends Goal {

    protected final Goal getSubgoalImpl() {

    }

    protected final boolean isDoneImpl() {

    }

    protected final void runImpl() throws GameActionException {

    }

    protected abstract int chooseSubgoal() {

    }
}
