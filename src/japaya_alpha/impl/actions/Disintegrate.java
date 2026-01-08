package japaya_alpha.impl.actions;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class Disintegrate extends Action {
    public boolean canRun() {
        return true;
    }

    protected boolean runImpl() {
        Globals.RC.disintegrate();
        return true;
    }
}
