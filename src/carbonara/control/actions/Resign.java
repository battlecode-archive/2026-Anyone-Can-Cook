package carbonara.control.actions;

import carbonara.control.*;
import carbonara.impl.*;

public final class Resign extends Action {

    public static final Resign RESIGN = new Resign();

    public boolean canRun() {
        return true;
    }

    public boolean runUnchecked() {
        Globals.RC.resign();
        return true;
    }
}
