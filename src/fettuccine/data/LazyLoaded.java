package fettuccine.data;

public abstract class LazyLoaded<T> {
    protected T data;

    protected abstract void reload();

    public abstract void reset();

    protected abstract boolean needsReload();

    public T get() {
        if (needsReload()) {
            reload();
        }
        return data;
    }
}
