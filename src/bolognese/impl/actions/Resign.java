package bolognese.impl.actions;

import bolognese.goals.*;
import bolognese.impl.*;

public final class Resign extends Action {
    public boolean canRun() {
        return true;
    }

    public boolean runUnchecked() {
        Globals.RC.resign();
        return true;
    }
}
