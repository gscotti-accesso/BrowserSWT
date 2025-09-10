// Browser/src/main/java/org/eclipse/swt/internal/ExceptionStash.java
package org.eclipse.swt.internal;

import org.eclipse.swt.widgets.Display;

public class ExceptionStash implements AutoCloseable {
    Throwable storedThrowable;

    public void stash(Throwable throwable) {
        /* First, try to pass it to the global handler */
        try {
            Display display = Display.getCurrent();
            if (display != null) {
                if (throwable instanceof RuntimeException) {
                    display.getRuntimeExceptionHandler().accept((RuntimeException) throwable);
                    /* If handler doesn't throw then the exception is fully handled */
                    return;
                } else if (throwable instanceof Error) {
                    display.getErrorHandler().accept((Error) throwable);
                    /* If handler doesn't throw then the exception is fully handled */
                    return;
                }
            }
        } catch (Throwable ex) {
            /* Handler may have thrown something new */
            throwable = ex;
        }

        /* No handler or it also thrown */
        if (storedThrowable != null) {
            storedThrowable.addSuppressed(throwable);
        } else {
            storedThrowable = throwable;
        }
    }

    public void close() {
        if (storedThrowable == null) return;

        Throwable throwable = storedThrowable;
        storedThrowable = null;

        if (throwable instanceof RuntimeException) {
            throw (RuntimeException) throwable;
        } else if (throwable instanceof Error) {
            throw (Error) throwable;
        }
    }
}
