package bolognese.impl.cached;

import battlecode.common.GameActionException;

public interface Cached<T> {
    public void reset();

    public T get() throws GameActionException;

    public boolean isCached();
}
