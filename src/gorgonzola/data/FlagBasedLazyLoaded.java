package gorgonzola.data;

import battlecode.common.GameActionException;

public abstract class FlagBasedLazyLoaded<T> extends LazyLoaded<T> {
    public FlagBasedLazyLoaded() {
    }

    public FlagBasedLazyLoaded(T data) {
        super(data);
    }

    private boolean outdated = true;

    protected final void reload() throws GameActionException {
        reloadImpl();
        outdated = false;
    }

    protected abstract void reloadImpl() throws GameActionException;

    public final void reset() {
        outdated = true;
    }

    protected final boolean needsReload() {
        return outdated;
    }
}
