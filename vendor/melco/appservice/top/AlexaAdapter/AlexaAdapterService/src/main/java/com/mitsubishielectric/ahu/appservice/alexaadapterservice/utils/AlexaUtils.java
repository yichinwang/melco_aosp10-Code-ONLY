/**
 * @file        AlexaUtils.java
 * Class used to handle common alexa operations.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import androidx.annotation.NonNull;

import java.util.List;

/**
 * Class used to handle common alexa operations.
 */
public class AlexaUtils {

    /**
     * Constructor for alexa utils.
     */
    private AlexaUtils() {
        // empty constructor
    }

    /**
     * Method to get string resource.
     * @param  context : instance of application context.
     * @param  resourceValue : value of string resource.
     * @return String: string resource from resource manager class.
     */
    @NonNull
    public static String getStringResource(Context context, int resourceValue) {
        String stringResource = "";
        if (context != null) {
            try {
                stringResource = context.getResources().getString(resourceValue);
            } catch (NoSuchFieldError noSuchFieldError) {
                AlexaAdapterLog.getLogInstance().warn(AlexaAdapterManagerLogId.AAM_DEBUG_LOG,
                        Constants.TAG + " AlexaUtils", noSuchFieldError);
            }
        } else {
            AlexaAdapterLog.log("AlexaUtils", "CONTEXT_STATUS_NULL");
        }
        return stringResource;
    }

    /**
     * Method to convert the short value to byte.
     * @param shortData : data.
     * @return converted byte array.
     */
    public static byte[] short2byte(short shortData) {
        byte[] bytes = new byte[2];
        bytes[0] = (byte) (shortData & 0x00FF);
        bytes[1] = (byte) (shortData >> 8);
        return bytes;
    }

    /**
     * Method to send broadcast for tom tom navi app.
     * @param context : context.
     */
    public static void sendCloseAlexaSessionToNavi(Context context, String action) {
        Intent implicitIntent = new Intent();
        implicitIntent.setAction(action);
        implicitIntent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
        // Retrieve all Receivers that can match the given intent
        Intent explicitIntent;
        PackageManager pm = context.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent, 0);
        if (resolveInfoList == null || resolveInfoList.size() != 1) {
            AlexaAdapterLog.log(Constants.TAG, "sendCloseAlexaSessionToNavi list null");
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                explicitIntent = new Intent(implicitIntent);
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                context.sendBroadcast(explicitIntent, Constants.BROADCAST_PERMISSION_PHONE_SERVICE_MELCO_APPS);
            }
        }
    }
}
