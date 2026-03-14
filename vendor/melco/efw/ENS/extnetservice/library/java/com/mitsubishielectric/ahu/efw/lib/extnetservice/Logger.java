/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.extnetservice;

import static com.mitsubishielectric.ahu.efw.lib.ifdef.Ifdef.DEBUG;

import android.util.Log;

/** Class {@link Log} Wrapper */
public class Logger {

    private final String mTag;
    private final String mMessagePrefix;

    public Logger(String className) {
        this(className, Constants.PumlTags.TAG_SERVICE);
    }

    public Logger(String className, String tag) {
        mMessagePrefix = className + ": ";
        mTag = tag;
    }

    /**
     * Send a {@link Log#DEBUG} log message. If current level above and including {@link Log#DEBUG}
     * will be logged
     *
     * @param message The message you would like logged.
     */
    public void d(String message) {
        if (DEBUG) {
            Log.d(mTag, mMessagePrefix + message);
        }
    }

    /**
     * Send a {@link Log#ERROR} log message. If current level above and including {@link Log#ERROR}
     * will be logged
     *
     * @param message The message you would like logged.
     */
    public void e(String message) {
        e(message, null);
    }

    /**
     * Send a {@link Log#ERROR} log message. If current level above and including {@link Log#ERROR}
     * will be logged
     *
     * @param message The message you would like logged.
     * @param e An exception to log
     */
    public void e(String message, Throwable e) {
        if (DEBUG) {
            Log.e(mTag, mMessagePrefix + message, e);
        }
    }

    /** Same as d(), but with prefix and debug level for UML drawing */
    public void uml(int debuglevel, String message) {
        d("PUML" + debuglevel + ":" + message);
    }

    /** uml() with debug level 1 (assumed external calls) */
    public void uml1(String message) {
        uml(1, message);
    }
}
