package japaya_alpha.impl.actions;

import battlecode.common.*;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class WriteSharedArray extends Action {
    private final int index, value;

    public WriteSharedArray(int index, int value) {
        this.index = index;
        this.value = value;
    }

    public boolean canRun() {
        return Globals.RC.getType() == UnitType.RAT_KING;
    }

    protected boolean runImpl() throws GameActionException {
        Globals.RC.writeSharedArray(index, value);
        return true;
    }
}
