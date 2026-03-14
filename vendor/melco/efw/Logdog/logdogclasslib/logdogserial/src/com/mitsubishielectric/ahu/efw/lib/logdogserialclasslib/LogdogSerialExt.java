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
public class LogdogSerialExt {

    public static final int LD_SER_BUF_SYS = 0;
    public static final int LD_SER_BUF_1 = 1;
    public static final int LD_SER_BUF_2 = 2;
    public static final int LD_SER_BUF_3 = 3;
    public static final int LD_SER_BUF_4 = 4;
    public static final int LD_SER_BUF_NUM = 5;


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

    protected LogdogSerialExt() {
    }

    /**
     * Send a DEBUG log message and log the exception.
     *
     * @param buffId :Number of buffer
     * @param tag :Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg :The message you would like to logged.
     * @param tr  :An exception to log
     * @return The number of bytes written.
     */
    public static int d(int buffId, String tag, String msg, Throwable tr) {
        return d(buffId, tag, appendStackTraceString(msg, tr));
    }

    /**
     * Send a DEBUG log message.
     *
     * @param buffId :Number of buffer
     * @param tag : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg : The message you would like logged.
     * @return The number of bytes written.
     */
    public static int d(int buffId, String tag, String msg) {
        return println(buffId, DEBUG, tag, msg);
    }

    /**
     * Send a VERBOSE log message.
     *
     * @param buffId :Number of buffer
     * @param tag : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg : The message you would like logged.
     * @param tr  : An exception to log
     * @return The number of bytes written.
     */
    public static int v(int buffId, String tag, String msg, Throwable tr) {
        return v(buffId, tag, appendStackTraceString(msg, tr));
    }

    /**
     * Send a VERBOSE log message.
     *
     * @param buffId :Number of buffer
     * @param tag : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg : The message you would like logged.
     * @return The number of bytes written.
     */
    public static int v(int buffId, String tag, String msg) {
        return println(buffId, VERBOSE, tag, msg);
    }

    /**
     * Send an ERROR log message.
     *
     * @param buffId :Number of buffer
     * @param tag : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg : The message you would like logged.
     * @param tr  : An exception to log
     * @return The number of bytes written.
     */
    public static int e(int buffId, String tag, String msg, Throwable tr) {
        return e(buffId, tag, appendStackTraceString(msg, tr));
    }

    /**
     * Send an ERROR log message.
     *
     * @param buffId :Number of buffer
     * @param tag : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg : The message you would like logged.
     * @return The number of bytes written.
     */
    public static int e(int buffId, String tag, String msg) {
        return println(buffId, ERROR, tag, msg);
    }

    /**
     * Send a INFO log message and log the exception.
     *
     * @param buffId :Number of buffer
     * @param tag : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg : The message you would like logged.
     * @param tr  : An exception to log
     * @return The number of bytes written.
     */
    public static int i(int buffId, String tag, String msg, Throwable tr) {
        return i(buffId, tag, appendStackTraceString(msg, tr));
    }

    /**
     * Send an INFO log message.
     *
     * @param buffId :Number of buffer
     * @param tag : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg : The message you would like logged.
     * @return The number of bytes written.
     */
    public static int i(int buffId, String tag, String msg) {
        return println(buffId, INFO, tag, msg);
    }

    /**
     * Send a WARN log message.
     *
     * @param buffId :Number of buffer
     * @param tag : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg : The message you would like logged.
     * @param tr  : An exception to log
     * @return The number of bytes written.
     */
    public static int w(int buffId, String tag, String msg, Throwable tr) {
        return w(buffId, tag, appendStackTraceString(msg, tr));
    }

    /**
     * Send a WARN log message.
     *
     * @param buffId :Number of buffer
     * @param tag : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs.
     * @param msg : The message you would like logged.
     * @return The number of bytes written.
     */
    public static int w(int buffId, String tag, String msg) {
        return println(buffId, WARN, tag, msg);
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
     * @param buffId :Number of buffer
     * @param priority : The priority/type of this log message
     * @param tag      : Used to identify the source of a log message. It usually identifies the class or activity where the log call occurs
     * @param msg      : The message you would like logged.
     * @return The number of bytes written.
     */
    public static int println(int buffId, int priority, String tag, String msg) {
        return nativePrintlnExt(buffId, priority, tag, msg);
    }

    /**
     * Low-level logging call.
     * @param buffId :Number of buffer
     * @param priority The priority/type of this log message
     * @param tag Used to identify the source of a log message.  It usually identifies
     *        the class or activity where the log call occurs.
     * @param msg The message you would like logged.
     * @return The number of bytes written.
     */
    private static native int nativePrintlnExt(int buffId, int priority, String tag, String msg);

}
