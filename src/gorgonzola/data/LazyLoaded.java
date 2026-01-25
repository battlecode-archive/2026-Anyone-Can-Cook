package gorgonzola.data;

import battlecode.common.GameActionException;

public abstract class LazyLoaded<T> {

    public LazyLoaded() {
    }

    public LazyLoaded(T data) {
        this.data = data;
    }

    protected T data;

    protected abstract void reload() throws GameActionException;

    public abstract void reset();

    protected abstract boolean needsReload();

    public void set(T newData) {
        data = newData;
    }

    public T get() throws GameActionException {
        if (needsReload()) {
            reload();
        }
        return data;
    }

    public T getNoReload() {
        return data;
    }
}
