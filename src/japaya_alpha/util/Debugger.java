package japaya_alpha.util;

import japaya_alpha.impl.Globals;

public final class Debugger {

    // Define filters for the loggeed outputs
    public static boolean shouldLog(String msg) {
        return true;
    }

    private static final boolean ENABLED = true;

    private static final StringBuilder STRING_BUILDER = new StringBuilder();
    private static int iteration = 0;

    public enum Level {
        ERROR,
        INFO,
        DEBUG,
        FINE,
    }

    public static Level logLevel = Level.FINE;

    public static void resetDebugString() {
        if (!ENABLED) {
            return;
        }
        STRING_BUILDER.setLength(0);
        STRING_BUILDER.append(++iteration);
        Globals.RC.setIndicatorString(Debugger.STRING_BUILDER.toString());
    }

    public static void appendDebugString(String msg) {
        if (!ENABLED) {
            return;
        }
        STRING_BUILDER.append(":").append(msg);
        Globals.RC.setIndicatorString(Debugger.STRING_BUILDER.toString());
    }

    public static void log(Level level, String msg) {
        if (!ENABLED || level.compareTo(logLevel) > 0 || !shouldLog(msg)) {
            return;
        }
        System.out.println(level.name() + " - " + STRING_BUILDER + msg);
    }
}
