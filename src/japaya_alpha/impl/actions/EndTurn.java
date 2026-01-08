package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;

public final class EndTurn extends Action {
    public boolean canRun() {
        return true;
    }

    protected boolean runImpl() {
        Clock.yield();
        return true;
    }
}
