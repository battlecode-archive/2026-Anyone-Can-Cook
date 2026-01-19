package fettuccine.data;

public abstract class LazyLoaded<T> {

    public LazyLoaded() {
    }

    public LazyLoaded(T data) {
        this.data = data;
    }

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
