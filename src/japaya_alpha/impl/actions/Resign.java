package japaya_alpha.impl.actions;

import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

public final class Resign extends SafeAction {
    public boolean canRun() {
        return true;
    }

    protected boolean runImpl() {
        Globals.RC.resign();
        return true;
    }
}
