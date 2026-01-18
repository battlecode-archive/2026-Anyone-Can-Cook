package carbonara.impl.cached;

import battlecode.common.GameActionException;

import carbonara.util.*;

public abstract class SimpleCached<T> implements Cached<T> {
    protected T instance;

    public final void reset() {
        instance = null;
    }

    public final T get() throws GameActionException {
        if (!isCached()) {
            reload();
        }
        return instance;
    }

    public final boolean isCached() {
        return instance != null;
    }

    public abstract void reload() throws GameActionException;
}
