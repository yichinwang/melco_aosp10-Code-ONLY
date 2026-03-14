/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib;

import android.annotation.NonNull;

import java.io.StringWriter;
import java.io.PrintWriter;

/**
 * This class is used to provide any utilities that may be helpful for all CAE services
 * Consider creating comment for every method added in this class to describe its purpose and
 * how it can be used.
 */
public final class Utils {

    /**
     * Method is used to get fully qualified name of the method, that threw an exception.
     * Fully-qualified name of the method contains package name, filename and line at which
     * exception occured.
     * Can be used in 'catch' block for logging.
     */
    public static String getLastMethodFromThrowable(@NonNull Throwable e) {
        StackTraceElement[] stackTraceElements = e.getStackTrace();
        if (stackTraceElements != null && stackTraceElements.length > 0) {
            StackTraceElement methodThatThrew = stackTraceElements[0];
            return methodThatThrew.toString();
        }
        return "";
    }

    /**
     * Method is used to get the message and the stack trace from the throwable
     * in form of one String.
     * Can be used in 'catch' block for logging.
     */
    public static String getStackTraceFromThrowable(@NonNull Throwable e) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        pw.append(e.getMessage()).append(" : ");
        e.printStackTrace(pw);

        return sw.toString();
    }
}
