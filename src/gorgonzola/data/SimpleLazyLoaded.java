package gorgonzola.data;

public abstract class SimpleLazyLoaded<T> extends LazyLoaded<T> {
    public final void reset() {
        data = null;
    }

    protected final boolean needsReload() {
        return data == null;
    }
}
