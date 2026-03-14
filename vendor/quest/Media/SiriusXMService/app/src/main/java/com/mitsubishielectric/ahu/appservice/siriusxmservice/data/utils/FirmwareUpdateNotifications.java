/*
 * @file      FirmwareUpdateNotifications.java
 * @brief     This is the intermediate class between Handler and other classes which notifies
 *            callback for firmware updates.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.os.Handler;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.FirmwareUpdateHandler;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief  This is the intermediate class between Handler and other classes which notifies
 *         callback for firmware updates.
 */
public class FirmwareUpdateNotifications implements ISiriusxmFirmwareUpdateNotifications, ILogBase {

    /**
     * Member variable for keeping the instances of Handler.
     */
    private final Handler mDiagnosticHandler;

    /**
     * @brief This is the default constructor for Siriusxm diagnostic notifications.
     * @param firmwareUpdateHandler : Instance of SiriusxmEngModeHandler.
     */
    public FirmwareUpdateNotifications(FirmwareUpdateHandler firmwareUpdateHandler) {
        TraceLog.entryLog();
        mDiagnosticHandler = firmwareUpdateHandler;
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is defined to get the progress of firmware update.
     * @param progress : Progress int value (range 0 - 100).
     */
    @Override
    public void onProgressUpdate(int progress) {
        TraceLog.entryLog();
        log("onProgressUpdate: " + progress, SiriusServiceLogIds.FW_UP_NOTIFY_PROGRESS);
        mDiagnosticHandler.sendMessage(
                mDiagnosticHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_FW_UP_PROGRESS, progress));
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is defined to get the status of firmware update.
     * @param status : Status int values defined under SiriusxmConstants.FirmwareUpdateStatus.
     */
    @Override
    public void onStatusUpdate(@SiriusxmConstants.FirmwareUpdateStatus int status) {
        TraceLog.entryLog();
        log("onStatusUpdate: " + status, SiriusServiceLogIds.FW_UP_NOTIFY_STATUS);
        mDiagnosticHandler.sendMessage(
                mDiagnosticHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_FW_UP_STATUS, status));
        TraceLog.exitLog();

    }
}
