/**
 * @file       MediaUtils.java
 * @brief      This file contains implementation of MediaUtils class
 *             Which contains common methods to be accessed within the application
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Radhika B S
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INDEX_ZERO;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

public class MediaUtils  {

    /**
     * @brief Private constructor to make class singleton
     */
    private MediaUtils() {

    }

    /**
     * @brief To send broadcast intent to media hmi to make it live.
     */
    public static void sendBroadcastToHmi(Context context, Bundle bundle) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "sendBroadcastToHmi() called");
        Intent implicitIntent = new Intent();
        implicitIntent.setAction(Constants.MEDIA_SERVICE_BROADCAST_ACTION);
        implicitIntent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
        if (bundle != null) {
            if (bundle.containsKey(Constants.BUNDLE_WIDGET_SOURCE)) {
                implicitIntent.putExtras(bundle);
            } else {
                implicitIntent.putExtra(Constants.BROADCAST_HMI_EXTRA, bundle);
            }
        }
        // Retrieve all Receivers that can match the given intent
        Intent explicitIntent;
        PackageManager pm = context.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent, 0);
        if (resolveInfoList == null || resolveInfoList.size() != 1) {
            TraceLog.log(Log.INFO, TAG, "No Receivers found");
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                explicitIntent = new Intent(implicitIntent);
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                context.sendBroadcast(explicitIntent, Constants.BROADCAST_PERMISSION_MEDIA_SERVICE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to find file name from song url
     * @param url : File path of the assigning file
     * @return String : file name from url without extention
     */
    public static String getFileNameFromUrl(String url) {
        String fileName;
        String fileNameWithoutExtenton = null;
        if (url != null) {
            fileName = url.substring(url.lastIndexOf('/') + 1);
            if (fileName != null) {
                int position = fileName.lastIndexOf('.');
                if (position > 0 && position < (fileName.length() - 1)) {
                    // there is a '.' and it's not the first, or last character.
                    fileNameWithoutExtenton = fileName.substring(
                            Constants.DEFAULT_INT_VALUE_ZERO, position);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "getFileNameFromUrl file name is null ");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "getFileNameFromUrl URL is null ");
        }
        return fileNameWithoutExtenton;
    }

    /**
     * @brief Method to get progress percentage.
     * @param totalDuration : totalDuration.
     * @param currentDuration : currentDuration.
     */
    public static int getProgressPercentage(int totalDuration, int currentDuration) {
        TraceLog.entryLog();
        double progressPercentage  = ((double) currentDuration / (double) totalDuration) * 100;
        TraceLog.exitLog();
        return (int) progressPercentage;
    }

    /**
     * @brief Method to get service type after removing port
     * @param serviceType : service type
     * @return String : corrected service type
     */
    public static String removePortIdFromServiceType(String serviceType) {
        TraceLog.entryLog();
        String correctedServiceType = Constants.ServiceType.INVALID;
        if (!TextUtils.isEmpty(serviceType)) {
            String[] splitArray = serviceType.split("-");
            if (splitArray.length > Constants.INDEX_ZERO) {
                correctedServiceType = splitArray[INDEX_ZERO];
            }
        }
        TraceLog.log(Log.INFO, TAG, "serviceType : " + serviceType);
        TraceLog.log(Log.INFO, TAG, "correctedServiceType : " + correctedServiceType);
        return correctedServiceType;
    }

    /**
     * @brief  Method to get string resource.
     * @param  context : instance of application context.
     * @param  resourceValue : value of string resource.
     * @return String: string resource from resource manager class.
     */
    @NonNull
    public static String getStringResource(Context context, int resourceValue) {
        TraceLog.entryLog();
        String stringResource = "";
        if (context != null) {
            try {
                stringResource = context.getResources().getString(resourceValue);
            } catch (NoSuchFieldError noSuchFieldError) {
                TraceLog.exceptionLog("NO_SUCH_FIELD_ERROR", noSuchFieldError);
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "CONTEXT_STATUS_NULL");
        }
        TraceLog.exitLog();
        return stringResource;
    }
}
