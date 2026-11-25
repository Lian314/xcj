package javax.microedition.midlet;

public abstract class MIDlet {
    protected MIDlet() {
    }

    protected abstract void destroyApp(boolean z) throws MIDletStateChangeException;

    public final String getAppProperty(String str) {
        return MIDletManager.getInstance().getAppProperty(this, str);
    }

    public final void notifyDestroyed() {
        MIDletManager.getInstance().notifyDestroyed();
        MIDletManager.getInstance().notifyExit();
    }

    public final void notifyPaused() {
        MIDletManager.getInstance().notifyPaused();
    }

    protected abstract void pauseApp();

    public final boolean platformRequest(String str) {
        return false;
    }

    public void resumeRequest() {
        MIDletManager.getInstance().notifyResumed();
    }

    protected abstract void startApp() throws MIDletStateChangeException;
}
