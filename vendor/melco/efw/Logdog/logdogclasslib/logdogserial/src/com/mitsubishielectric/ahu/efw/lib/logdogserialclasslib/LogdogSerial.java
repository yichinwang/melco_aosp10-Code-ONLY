/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 *The wrapper class of android log.
 */
public class LogdogSerial {

    /**
     * Loading the interface JNI to Logdog lib.
     */
    static {
        System.loadLibrary("logdogcyclicjni");
    }

    /**
     * Priority constant for the println method; use Log.v.
     */
    public static final int VERBOSE = 2;

    /**
     * Priority constant for the println method; use Log.d.
     */
    public static final int DEBUG = 3;

    /**
     * Priority constant for the println method; use Log.i.
     */
    public static final int INFO = 4;

    /**
     * Priority constant for the println method; use Log.w.
     */
    public static final int WARN = 5;

    /**
     * Priority constant for the println method; use Log.e.
     */
    public static final int ERROR = 6;

    /**
     * Priority constant for the println method.
     */
    public static final int ASSERT = 7;

    protected LogdogSerial() {
    }

    /**
     * Send a DEBUG log message and log the exception.
     *
     * @param tag :Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg :The message you would like to logged.
     * @param tr  :An exception to log
     * @return The number of bytes written.
     */
    public static int d(String tag, String msg, Throwable tr) {
        return d(tag, appendStackTraceString(msg, tr));
    }

    /**
     * Send a DEBUG log message.
     *
     * @param tag : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg : The message you would like logged.
     * @return The number of bytes written.
     */
    public static int d(String tag, String msg) {
        return println(DEBUG, tag, msg);
    }

    /**
     * Send a VERBOSE log message.
     *
     * @param tag : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg : The message you would like logged.
     * @param tr  : An exception to log
     * @return The number of bytes written.
     */
    public static int v(String tag, String msg, Throwable tr) {
        return v(tag, appendStackTraceString(msg, tr));
    }

    /**
     * Send a VERBOSE log message.
     *
     * @param tag : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg : The message you would like logged.
     * @return The number of bytes written.
     */
    public static int v(String tag, String msg) {
        return println(VERBOSE, tag, msg);
    }

    /**
     * Send an ERROR log message.
     *
     * @param tag : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg : The message you would like logged.
     * @param tr  : An exception to log
     * @return The number of bytes written.
     */
    public static int e(String tag, String msg, Throwable tr) {
        return e(tag, appendStackTraceString(msg, tr));
    }

    /**
     * Send an ERROR log message.
     *
     * @param tag : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg : The message you would like logged.
     * @return The number of bytes written.
     */
    public static int e(String tag, String msg) {
        return println(ERROR, tag, msg);
    }

    /**
     * Send a INFO log message and log the exception.
     *
     * @param tag : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg : The message you would like logged.
     * @param tr  : An exception to log
     * @return The number of bytes written.
     */
    public static int i(String tag, String msg, Throwable tr) {
        return i(tag, appendStackTraceString(msg, tr));
    }

    /**
     * Send an INFO log message.
     *
     * @param tag : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg : The message you would like logged.
     * @return The number of bytes written.
     */
    public static int i(String tag, String msg) {
        return println(INFO, tag, msg);
    }

    /**
     * Send a WARN log message.
     *
     * @param tag : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg : The message you would like logged.
     * @param tr  : An exception to log
     * @return The number of bytes written.
     */
    public static int w(String tag, String msg, Throwable tr) {
        return w(tag, appendStackTraceString(msg, tr));
    }

    /**
     * Send a WARN log message.
     *
     * @param tag : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg : The message you would like logged.
     * @return The number of bytes written.
     */
    public static int w(String tag, String msg) {
        return println(WARN, tag, msg);
    }

    private static final int LS_LEN = System.lineSeparator().length();

    /**
     * Handy function to get a loggable stack trace from a Throwable
     *
     * @param tr : An exception to log
     * @return : stack trace String
     */
    public static String getStackTraceString(Throwable tr) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        tr.printStackTrace(new PrintStream(baos));
        byte[] ba = baos.toByteArray();
        return new String(ba, 0, ba.length - LS_LEN);
    }

    /**
     * add stack trace String to msg
     *
     * @param msg : The message you would like logged.
     * @param tr : An exception to log
     * @return : merged String
     */
    private static String appendStackTraceString(String msg, Throwable tr) {
        return new StringBuilder(msg).append(System.lineSeparator()).append(getStackTraceString(tr)).toString();
    }

    /**
     * Low-level logging call.
     *
     * @param priority : The priority/type of this log message
     * @param tag      : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs
     * @param msg      : The message you would like logged.
     * @return The number of bytes written.
     */
    public static int println(int priority, String tag, String msg) {
        return nativePrintln(priority, tag, msg);
    }

    /**
     * Low-level logging call.
     * @param priority The priority/type of this log message
     * @param tag Used to identify the source of a log message.  It usually identifies
     *        the class or activity where the log call occurs.
     * @param msg The message you would like logged.
     * @return The number of bytes written.
     */
    private static native int nativePrintln(int priority, String tag, String msg);

}
