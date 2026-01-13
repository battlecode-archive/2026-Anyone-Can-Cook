package bolognese.control.actions;

import bolognese.control.*;
import bolognese.impl.*;

public final class Disintegrate extends Action {
    public boolean canRun() {
        return true;
    }

    public boolean runUnchecked() {
        Globals.RC.disintegrate();
        return true;
    }
}
