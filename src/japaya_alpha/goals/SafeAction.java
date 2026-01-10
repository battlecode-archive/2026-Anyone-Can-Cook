package japaya_alpha.goals;

// This class represnts atomic operations
public abstract class SafeAction extends Action implements SafeRunnable {

    protected abstract boolean runImpl();

    // Tries to execute the action and returns whether it was successful or not
    @Override
    public final boolean run() {
        return canRun() && runImpl();
    }
}
