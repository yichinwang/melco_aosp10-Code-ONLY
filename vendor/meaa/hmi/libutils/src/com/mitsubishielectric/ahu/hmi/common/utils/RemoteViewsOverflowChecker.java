/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.common.utils;

import android.os.Parcel;
import android.widget.RemoteViews;

import java.util.Locale;

/**
 * Created by Oleksandr Strelchuk (oleksandr.strelchuk@globallogic.com)
 *
 * Utility class to check whether the size of a RemoteViews is exceeded.
 * It is used to prevent RemoteViews from bitmap accumulation.
 */
public final class RemoteViewsOverflowChecker {
    /**
     * Check whether a RemoteViews object is overflowed i.e. its total size more
     * than the specified limit.
     *
     * @param remoteViews view to check.
     * @param sizeLimit max allowable size.
     * @param methodNameToLog name of method which appears in exception if the limit is exceeded.
     *
     * @throws IllegalStateException if the size of the RemoteViews is exceeded the limit.
     */
    public static void checkOverflow(RemoteViews remoteViews, int sizeLimit, String methodNameToLog)
            throws IllegalArgumentException {
        if (remoteViews == null) {
            return;
        }
        //Check the size of a RemoteViews object
        final Parcel p = Parcel.obtain();
        //Disallow FDs only for checking the real size of the RemoteViews.
        p.pushAllowFds(false);
        remoteViews.writeToParcel(p, 0);
        final int dataSize = p.dataSize();
        p.recycle();

        if (dataSize > sizeLimit) {
            final String logString = String.format(Locale.US,
                    "Method '%s' has been failed. Too much data in RemoteViews. " +
                            "The size is %d, but the limit is %d",
                    methodNameToLog, dataSize, sizeLimit);
            throw new IllegalArgumentException(logString);
        }
    }
    private RemoteViewsOverflowChecker() {}
}
