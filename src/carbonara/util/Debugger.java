package carbonara.util;

import battlecode.common.Clock;
import carbonara.impl.*;

public final class Debugger {

    // Supreme setting. If false, nothing here will matter
    private static final boolean ENABLED = true;

    // Define filters for the loggeed outputs (robot id, message contents, etc)
    public static boolean shouldLog(String msg) {
        return Globals.RC.getID() == 3 || Globals.RC.getID() == 10611;
    }

    public enum Level {
        ERROR,
        WARN,
        INFO,
        DEBUG,
        FINE,
    }

    private static Level logLevel = Level.INFO;

    public static void setLevel(Level level) {
        logLevel = level;
    }

    public static void ASSERT(boolean value, String msg) {
        if (!ENABLED || value) {
            return;
        }
        exception(new Exception("ASSERT FAILED: " + msg));
    }

    public static void error(String msg) {
        log(Level.ERROR, msg, 2);
    }

    public static void warn(String msg) {
        log(Level.WARN, msg, 2);
    }

    public static void info(String msg) {
        log(Level.INFO, msg, 2);
    }

    public static void debug(String msg) {
        log(Level.DEBUG, msg, 2);
    }

    public static void fine(String msg) {
        log(Level.FINE, msg, 2);
    }

    private static final StringBuilder STRING_BUILDER = new StringBuilder();

    public static void resetDebugString() {
        setDebugString("");
    }

    public static void setDebugString(String newString) {
        if (!ENABLED) {
            return;
        }
        STRING_BUILDER.setLength(0);
        STRING_BUILDER.append(newString);
        Globals.RC.setIndicatorString(Debugger.STRING_BUILDER.toString());
    }

    public static void appendDebugString(String msg) {
        if (!ENABLED) {
            return;
        }
        STRING_BUILDER.append(":").append(msg);
        Globals.RC.setIndicatorString(Debugger.STRING_BUILDER.toString());
    }

    public static String getDebugString() {
        return STRING_BUILDER.length() == 0 ? "null" : STRING_BUILDER.toString();
    }

    private static void log(Level level, String msg, int callDepth) {
        if (!ENABLED || level.compareTo(logLevel) > 0 || !shouldLog(msg)) {
            return;
        }
        StackTraceElement e = new Throwable().getStackTrace()[callDepth];
        System.out.println(String.format("%5s | %s - %s (%s:%s)", level.name(), getDebugString(), msg, e.getFileName(),
                e.getLineNumber()));
    }

    public static void exception(Exception e) {
        if (e == null) {
            return;
        }
        Debugger.error("EXCEPTION: " + e.getMessage());
        e.printStackTrace();
        if (ENABLED) {
            try {
                Globals.resign.run();
            } catch (Exception e2) {
                Debugger.error("Caught excepion " + e2 + " trying to resign in our exception handler");
                e.printStackTrace();
            }
        }
    }

    private static int clockStart;
    private static int clockLast;
    private static String clockLabel;

    // Hand tuned value, update this if you update the below function
    private static final int RESET_CLOCK_OVERHEAD = 57;

    public static void resetClock(String label) {
        clockStart = Clock.getBytecodeNum() + RESET_CLOCK_OVERHEAD;
        clockLast = clockStart;
        clockLabel = label;
        Debugger.log(Level.INFO, "Starting Clock " + clockLabel, 2);
    }

    // Hand tuned value, update this if you update the below function
    private static final int SHOW_CLOCK_OVERHEAD = 66;

    public static void showClock(String label) {
        int now = Clock.getBytecodeNum();
        Debugger.log(Level.INFO, "Showing Clock " + clockLabel + " (" + label + ") - "
                + (now - clockStart) + " (+" + (now - clockLast) + ")", 2);
        clockLast = now + SHOW_CLOCK_OVERHEAD;
        clockStart += SHOW_CLOCK_OVERHEAD;
    }
}
