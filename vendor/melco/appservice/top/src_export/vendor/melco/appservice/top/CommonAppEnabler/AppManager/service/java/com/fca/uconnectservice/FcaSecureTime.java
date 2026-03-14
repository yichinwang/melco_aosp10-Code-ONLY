/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice;

import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Date;

public final class FcaSecureTime {

    /**
     * Get the current time in milliseconds.
     *
     * Provides a date and time from system
     *
     * @return the difference, measured in milliseconds, between
     * the current time and midnight, January 1, 1970 UTC.
     */
    public static long getTimeMilli() {
        Date dt = new Date();
        long milli = dt.getTime();
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_FST_GET_TIME_MILLI,
                String.valueOf(milli));
        return milli;
    }

}
