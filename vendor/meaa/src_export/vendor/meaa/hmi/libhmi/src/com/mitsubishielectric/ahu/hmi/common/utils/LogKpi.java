package com.mitsubishielectric.ahu.hmi.common.utils;

import androidx.annotation.NonNull;
import android.util.Log;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Created by dgluskyi on 29.02.16.
 */
public final class LogKpi {
    private static String TAG = LogKpi.class.getSimpleName();
    private static Method mPrintMarkerMethod = null;

    public static void printMarker(@NonNull String marker) {
        if (mPrintMarkerMethod == null) {
            try {
                Log.d(TAG, "Trying to obtain Log.printMarker() method");
                mPrintMarkerMethod = Log.class.getMethod("printMarker", String.class);
            } catch (NoSuchMethodException e) {
                Log.e(TAG, "Failed to get Log.printMarker() method", e);
                return;
            }
        }

        try {
            mPrintMarkerMethod.invoke(null, marker);
        } catch (InvocationTargetException | IllegalAccessException e) {
            Log.e(TAG, "Failed to call Log.printMarker() method", e);
        }
    }
}
