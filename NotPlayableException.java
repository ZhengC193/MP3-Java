//NotPlayableException(String pathname, String msg)

//NotPlayableException(String pathname, Throwable t)
//NotPlayableException(String pathname, String msg, Throwable t)
package studiplayer.audio;


public class NotPlayableException extends Exception {
    private String pathname;
 
    public NotPlayableException(String pathname, String msg) {
        super(msg);
        this.pathname = pathname;
    }

    public NotPlayableException(String pathname, Throwable t) {
        super(t);
        this.pathname = pathname;
    }

    public NotPlayableException(String pathname, String msg, Throwable t) {
        super(msg, t);
        this.pathname = pathname;
    }

    public String getPathname() {
        return pathname;
    }
    public String toString() {
        String msg = super.getMessage();
        return this.getClass().getName() + ": Pfad: " + pathname + ", Grund: " + msg;
    }
}
