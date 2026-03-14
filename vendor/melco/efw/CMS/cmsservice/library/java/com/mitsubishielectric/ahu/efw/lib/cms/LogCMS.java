/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.cms;

import android.support.annotation.NonNull;
import android.util.Log;

/**
 * Class {@link Log} Wrapper You can also create a local.prop file that with the following in it:
 * 'log.mTag.<YOUR_LOG_TAG>=<LEVEL>' and place that in /data/local.prop.
 */
public class LogCMS {

    private final String TAG;
    private final String mMessagePrefix;

    public LogCMS(@NonNull String className) {
        this(className, Constants.LogCatTags.TAG_GLOBAL);
    }

    public LogCMS(@NonNull String className, @NonNull String tag) {
        mMessagePrefix = className + ":";
        TAG = tag;
    }

    /**
     * Send a {@link Log#DEBUG} log message. If current level above and including {@link Log#DEBUG}
     * will be logged
     *
     * @param message The message you would like logged.
     */
    public void d(@NonNull String message) {}

    /**
     * Send a {@link Log#ERROR} log message. If current level above and including {@link Log#ERROR}
     * will be logged
     *
     * @param message The message you would like logged.
     */
    public void e(@NonNull String message) {}

    /**
     * Send a {@link Log#ERROR} log message. If current level above and including {@link Log#ERROR}
     * will be logged
     *
     * @param message The message you would like logged.
     * @param e An exception to log
     */
    public void e(@NonNull String message, @NonNull Throwable e) {}

    /** Same as d(), but with prefix and debug level for UML drawing */
    public void uml(int debuglevel, @NonNull String message) {
        d("PUML" + debuglevel + ":" + message);
    }
    /* uml() with debug level 1 (assumed external calls) */
    public void uml1(@NonNull String message) {
        uml(1, message);
    }
    /* uml() with debug level 2 (assumed internal calls) */
    public void uml2(@NonNull String message) {
        uml(2, message);
    }

    /** Same as uml() + e() */
    public void umle(int debuglevel, @NonNull String message) {
        uml(debuglevel, message);
        e(message);
    }

    /** Same as uml() + e() */
    public void umle(int debuglevel, @NonNull String message, @NonNull Throwable e) {
        uml(debuglevel, message);
        e(message, e);
    }

    /* umle() with debug level 1 (assumed external calls) */
    public void umle1(@NonNull String message, @NonNull Throwable e) {
        umle(1, message, e);
    }

    public void umle1(@NonNull String message) {
        umle(1, message);
    }

    /* umle() with debug level 2 (assumed internal calls) */
    public void umle2(@NonNull String message, @NonNull Throwable e) {
        umle(2, message, e);
    }

    public void umle2(@NonNull String message) {
        umle(2, message);
    }

    @NonNull
    protected String getTag() {
        return TAG;
    }
}
