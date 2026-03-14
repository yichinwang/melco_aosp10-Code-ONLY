/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.pppconservice;

import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.TAG_PPP_SERVICE;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_CON_SRV_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.logException;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppUtils.getLogdogMessageById;

import android.annotation.NonNull;
import android.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/** Log Class Wrapper */
public class PppLogWrapper {

    private final String mTag;

    public PppLogWrapper() {
        this(TAG_PPP_SERVICE);
    }

    public PppLogWrapper(String tag) {
        mTag = tag;
    }

    /**
     * Send MLog Info log message and Send an INFO log message If this is userdebug build
     *
     * @param logId Logdog message ID would like logged.
     */
    public void i(int logId) {
        MLog.i(PPP_CON_SRV_FUNCTION_ID, logId);
        DebugLogger.i(mTag, getLogdogMessageById(logId));
    }

    /**
     * Send MLog Info log message and Send an INFO log message If this is userdebug build
     *
     * @param logId Logdog message ID would like logged.
     * @param message The message you would like logged.
     */
    public void i(int logId, @Nullable String message) {
        String logMessage = message != null ? message : "null";
        MLog.i(PPP_CON_SRV_FUNCTION_ID, logId, logMessage);
        DebugLogger.i(logId, mTag, logMessage);
    }

    /**
     * Send a MLog#WARING log message and Send an ERROR log message. If this is userdebug build
     *
     * @param logId Id of logdog message
     * @param e Exception you would like logged.
     */
    public void e(int logId, @NonNull Exception e) {
        logException(logId, e);
        DebugLogger.e(logId, mTag, e);
    }

    /**
     * Send a DEBUG log message. If this is userdebug build
     *
     * @param message The message you would like logged.
     */
    public void d(String message) {
        DebugLogger.d(mTag, message);
    }
}
