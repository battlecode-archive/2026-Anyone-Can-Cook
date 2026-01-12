package alfredo.impl.actions;

import alfredo.util.*;
import alfredo.goals.*;
import alfredo.impl.*;

public final class Crash extends SafeAction {

    private final String debugString;

    public Crash(String debug) {
        debugString = debug;
    }

    public boolean canRun() {
        return true;
    }

    public boolean runImpl() {
        Debugger.exception(new Exception("CRASH - " + debugString));
        Globals.disintegrate.run();
        return true;
    }
}
