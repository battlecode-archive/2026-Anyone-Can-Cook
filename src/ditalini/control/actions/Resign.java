package ditalini.control.actions;

import ditalini.control.*;
import ditalini.impl.*;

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
