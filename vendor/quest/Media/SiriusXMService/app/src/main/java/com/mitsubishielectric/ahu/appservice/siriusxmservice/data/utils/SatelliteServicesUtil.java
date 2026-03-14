/*
 * @file      SatelliteServicesUtil.java
 * @brief     This is the satellite service utils class for start and stop operation
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.DL_ACTION_START_SERVICE;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.DL_ENABLED_SERVICES;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.DL_EXTRA_DATA_SERVICES;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.DL_EXTRA_DEVICE_PATH;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.DL_EXTRA_SERVER;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.DL_PACKAGE_STRING;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.DL_SERVICE_STRING;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * @brief SatelliteServicesUtil is used to start and stop the service call to SXEDL.
 */
public class SatelliteServicesUtil {

    /**
     * @brief Default constructor.
     */
    private SatelliteServicesUtil() {}

    /**
     * @brief            This is method is used to start the sxedl service
     * @param context    context instance
     * @param dlDevPath  Possible values:
     *                   "/dev/ttyS1" or whatever the uart path is.
     *                   "123.456.78.1:1515" or wherever the IP-based Mimosa host is (if running
     *                   the IP-based Mimosa-specific SvcSxeDL apk).
     * @param dlServer   Mandatory.  ":8089" or "127.0.0.1:8089" or some unix domain socket host
     */
    public static void startSxeDl(Context context, String dlDevPath, String dlServer) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "startSxeDl params:- dlDevPath: " + dlDevPath
                + " dlServer:" + dlServer + " dlDataService" + DL_EXTRA_DATA_SERVICES
                + " dlEnabledServices:" + DL_ENABLED_SERVICES + " dlPackageString:" + DL_PACKAGE_STRING
                + " dlServiceString:" + DL_SERVICE_STRING + " dlActionStartService:" + DL_ACTION_START_SERVICE);
        Intent intent;
        intent = new Intent();
        intent.putExtra(DL_EXTRA_DATA_SERVICES, DL_ENABLED_SERVICES);
        if (dlDevPath != null) {
            intent.putExtra(DL_EXTRA_DEVICE_PATH, dlDevPath);
        }
        if (dlServer == null) {
            TraceLog.log(Log.INFO, TAG, "dlServer set to null -- the option must be specified");
            return;
        }
        intent.putExtra(DL_EXTRA_SERVER, dlServer);
        intent.setComponent(
                new ComponentName(DL_PACKAGE_STRING, DL_SERVICE_STRING));
        intent.setAction(DL_ACTION_START_SERVICE);
        if (context != null) {
            context.startService(intent);
        } else {
            // No app is available to receive the intent.
            TraceLog.log(Log.INFO, TAG, "startSxeDl context is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief         This is method is used to stop the sxedl service.
     * @param context The instance of context.
     * @return        The status the service is stopped or not.
     */
    public static boolean stopSxeDl(Context context) {
        TraceLog.entryLog();
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(DL_PACKAGE_STRING, DL_SERVICE_STRING));
        intent.setAction(DL_ACTION_START_SERVICE);
        boolean stopped = false;
        if (context != null) {
            stopped = context.stopService(intent);
        } else {
            // no app is available to receive the intent
            logUtility.warn(SiriusServiceLogIds.SATELLITE_SERVICE_UTIL_STOPSXEDL,
                    "FAILED TO STOP SXEDLSERVICE");
        }
        TraceLog.exitLog();
        return stopped;
    }

    /**
     * @brief This is method is used set Android system property (setprop).
     * @param setPropCommand Setprop command.
     */
    public static void setAndroidProperty(String setPropCommand) {
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        Process proc = null;
        BufferedReader successResult = null;
        BufferedReader errorResult = null;
        Runtime runtime = Runtime.getRuntime();
        TraceLog.log(Log.INFO, TAG, "exec command: " + setPropCommand);
        logUtility.info(SiriusServiceLogIds.SXM_SET_PROPERTY, "Command: " + setPropCommand);
        try {
            proc = runtime.exec(setPropCommand);
            successResult = new BufferedReader(new InputStreamReader(proc.getInputStream()));
            errorResult = new BufferedReader(new InputStreamReader(proc.getErrorStream()));
            String result;
            while ((result = successResult.readLine()) != null) {
                TraceLog.log(Log.INFO, TAG, "exec command: " + result);
                logUtility.info(SiriusServiceLogIds.SXM_SET_PROPERTY, "Execution result: "
                        + result);
            }
            while ((result = errorResult.readLine()) != null) {
                TraceLog.log(Log.INFO, TAG, "exec command: " + result);
                logUtility.info(SiriusServiceLogIds.SXM_SET_PROPERTY, "Execution result: "
                        + result);
            }
        } catch (IOException e) {
            TraceLog.log(Log.INFO, TAG, "Error running shell command: " + e);
            logUtility.info(SiriusServiceLogIds.SXM_SET_PROPERTY, "IOException " + e);
        } finally {
            try {
                if (successResult != null) {
                    successResult.close();
                }
                if (errorResult != null) {
                    errorResult.close();
                }
            } catch (IOException e) {
                TraceLog.log(Log.INFO, TAG, "Error running shell command: " + e);
                logUtility.info(SiriusServiceLogIds.SXM_SET_PROPERTY, "finally IOException "
                        + e);
            }
            if (proc != null) {
                proc.destroy();
            }
        }
    }
}