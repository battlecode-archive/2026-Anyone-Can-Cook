package alfredo.impl.actions;

import alfredo.goals.*;
import alfredo.impl.*;

public final class Resign extends SafeAction {
    public boolean canRun() {
        return true;
    }

    protected boolean runImpl() {
        Globals.RC.resign();
        return true;
    }
}
