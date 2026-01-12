package alfredo.impl.actions;

import alfredo.goals.*;
import alfredo.impl.*;

public final class Disintegrate extends SafeAction {
    public boolean canRun() {
        return true;
    }

    protected boolean runImpl() {
        Globals.RC.disintegrate();
        return true;
    }
}
