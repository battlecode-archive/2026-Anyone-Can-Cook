package japaya_alpha.impl.actions;

import japaya_alpha.util.*;
import japaya_alpha.goals.*;
import japaya_alpha.impl.*;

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
