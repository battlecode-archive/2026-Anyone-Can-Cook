package fettuccine.data;

public abstract class LazyLoaded<T> {
    private T data;

    abstract protected T reload();

    public void reset() {
        data = null;
    }

    public T get() {
        if (data == null) {
            data = reload();
        }
        return data;
    }
}
