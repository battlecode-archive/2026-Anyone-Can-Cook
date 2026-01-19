package fettuccine.data;

public abstract class FlagBasedLazyLoaded<T> extends LazyLoaded<T> {
    public FlagBasedLazyLoaded() {
    }

    public FlagBasedLazyLoaded(T data) {
        super(data);
    }

    private boolean outdated = true;

    public final void reset() {
        outdated = true;
    }

    protected final boolean needsReload() {
        return outdated;
    }
}
