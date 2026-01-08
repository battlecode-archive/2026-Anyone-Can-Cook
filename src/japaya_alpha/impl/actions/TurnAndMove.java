package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;

public final class TurnAndMove extends CompoundAction {

    public TurnAndMove(Direction dir) {
        super(new Turn(dir), new Move(dir));
    }

    // Turning and moving are independent so we can do this
    public boolean canRun() {
        return actions[0].canRun() && actions[1].canRun();
    }
}
