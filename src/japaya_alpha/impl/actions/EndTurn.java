package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;

public final class EndTurn extends Action {
    public boolean canRun() { return true; }
    protected void runImpl() { Clock.yield(); }
}
