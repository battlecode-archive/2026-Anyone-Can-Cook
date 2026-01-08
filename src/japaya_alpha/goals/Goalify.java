package japaya_alpha.goals;

import battlecode.common.*;

// This adapter turns any runnable class into a goal
public class Goalify<T extends Runnable> extends LeafGoal {

    @Override
    public String getClassName() {
        return "Goalify<" + internal.getClassName() + ">";
    }

    // Store the internal action state
    private final T internal;

    public Goalify(T runnable) {
        internal = runnable;
    }

    // Store whether we successfully did the action or not
    private boolean successful = false;

    public final boolean isDone() {
        return successful;
    }

    // Run only allows the internal run to be successfully executed once.
    public final void runImpl() throws GameActionException {
        successful = internal.run();
    }
}
