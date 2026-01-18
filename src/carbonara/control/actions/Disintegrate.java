package carbonara.control.actions;

import carbonara.control.*;
import carbonara.impl.*;

public final class Disintegrate extends Action {

    public static final Disintegrate DISINTEGRATE = new Disintegrate();

    public boolean canRun() {
        return true;
    }

    public boolean runUnchecked() {
        Globals.RC.disintegrate();
        return true;
    }

}
