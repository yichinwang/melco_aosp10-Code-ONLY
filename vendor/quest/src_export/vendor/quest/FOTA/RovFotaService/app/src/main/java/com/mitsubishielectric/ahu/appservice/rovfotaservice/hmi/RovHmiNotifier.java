/**
 * @file RovHmiNotifier.java
 * @brief Notifier class for sending events to hmi
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.hmi;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceLogId;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief RovHmiNotifier.java:
 *        RovHmiNotifier contains functionality of update action notifications from ROVService to FOTA-HMI.
 */
public class RovHmiNotifier implements IRovHmiNotifier {

    /**
     * Member variable to hold the instance of RovHmiAdapter.
     */
    RovHmiAdapter mRovHmiAdapter;
    /**
     * Member variable to hold the instance of application context.
     */
    private Context mContext;
    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Constructor for RovHmiNotifier
     * @param mRovHmiAdapter - Hmi broadcast sdapter instance for communication.
     * @param context - Variable to hold the instance of application context.
     */
    public RovHmiNotifier(RovHmiAdapter mRovHmiAdapter, Context context) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "RovHmiNotifier");
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID);
        this.mRovHmiAdapter = mRovHmiAdapter;
        this.mContext = context;
        TraceLog.exitLog();
    }

    /**
     * Method for send update request events to hmi.
     * @param delayProhibited - variable holds the value forced update data.
     * @param mVehicleLineConfigValue - vehicle line info
     */
    @Override
    public void updateRequestToHmi(int delayProhibited, int mVehicleLineConfigValue) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " RovHmiNotifier updateRequestToHMI Send: delayProhibited "
                        + delayProhibited + "mVehicleLineConfigValue "
                        + mVehicleLineConfigValue);
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UPDATE_REQUEST_TO_HMI,
                " RovHmiNotifier updateRequestToHMI Send: delayProhibited "
                        + delayProhibited + "mVehicleLineConfigValue "
                        + mVehicleLineConfigValue);
        Intent rovIntent = new Intent(RovFotaServiceConstants.ACTION_ROV_UPDATE);
        rovIntent.putExtra(RovFotaServiceConstants.ROV_UPDATE_STATUS_CODE, delayProhibited);
        rovIntent.putExtra(RovFotaServiceConstants
                .ROV_UPDATE_VEHICLE_MODEL_CONFIGURATION_VALUE, mVehicleLineConfigValue);
        if (mRovHmiAdapter != null) {
            mRovHmiAdapter.sendEventToHmi(rovIntent);
        } else {
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UPDATE_REQUEST_HMI_ADAPTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to notify close status.
     */
    @Override
    public void sendCloseStatusToHmi() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " RovHmiNotifier sendCloseStatusToHMI");
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_CLOSE_MESSAGE_TO_HMI);
        Intent rovIntent = new Intent(RovFotaServiceConstants.ACTION_ROV_UPDATE_ACTION_CLOSE);
        if (mRovHmiAdapter != null) {
            mRovHmiAdapter.sendEventToHmi(rovIntent);
        } else {
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UPDATE_REQUEST_HMI_ADAPTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Method for send tbm connection status to hmi.
     * @param connectionStatus - variable holds the connection information.
     */
    @Override
    public void sendConnectionStatusToHmi(boolean connectionStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " RovHmiNotifier sendConnectionStatusToHMI Send: connectionStatus "
                        + connectionStatus);
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_CONNECTION_STATUS_TO_HMI,
                " RovHmiNotifier sendConnectionStatusToHMI Send: connectionStatus "
                        + connectionStatus);
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_CONNECTION_MESSAGE_TO_HMI);
        Intent rovIntent = new Intent(RovFotaServiceConstants.ACTION_ROV_UPDATE_ACTION_CONNECTION_STATUS);
        rovIntent.putExtra(RovFotaServiceConstants.ROV_UPDATE_CONNECTION_BOOL, connectionStatus);
        if (mRovHmiAdapter != null) {
            mRovHmiAdapter.sendEventToHmi(rovIntent);
        } else {
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UPDATE_REQUEST_HMI_ADAPTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Method for send error message to hmi.
     * @param code - variable holds the error type.
     */
    @Override
    public void errorMessageToHmi(int code) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " RovHmiNotifier errorMessageToHMI Send: code "
                        + code);
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ERROR_MESSAGE_TO_HMI,
                " RovHmiNotifier errorMessageToHMI Send: code "
                        + code);
        Intent rovIntent = new Intent(RovFotaServiceConstants.ACTION_ROV_UPDATE_ERROR_MSG);
        rovIntent.putExtra(RovFotaServiceConstants.ROV_UPDATE_ERROR_INT, code);
        if (mRovHmiAdapter != null) {
            mRovHmiAdapter.sendEventToHmi(rovIntent);
        } else {
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UPDATE_REQUEST_HMI_ADAPTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Method for send progress message to hmi.
     * @param progress - variable holds the progress value.
     * @param remainingTime - variable holds the progress value.
     * @param estimatedTime - variable holds the progress value.
     */
    @Override
    public void progressMessageToHmi(int progress, int remainingTime, int estimatedTime) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " RovHmiNotifier progressMessageToHMI Send: progress "
                        + progress);
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_PROGRESS_MESSAGE_TO_HMI,
                " RovHmiNotifier progressMessageToHMI Send: progress "
                        + progress);

        Intent rovIntent = new Intent(RovFotaServiceConstants.ACTION_ROV_UPDATE_PROGRESS_REQUEST);
        rovIntent.putExtra(RovFotaServiceConstants.ROV_UPDATE_PROGRESS_VALUE, progress);
        rovIntent.putExtra(RovFotaServiceConstants.ROV_UPDATE_REMAINING_TIME_VALUE, remainingTime);
        rovIntent.putExtra(RovFotaServiceConstants.ROV_UPDATE_ESTIMATED_TIME_VALUE, estimatedTime);

        if (mRovHmiAdapter != null) {
            mRovHmiAdapter.sendEventToHmi(rovIntent);
        } else {
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UPDATE_REQUEST_HMI_ADAPTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Method for send update complete message to hmi.
     * @param text - variable holds the update information.
     */
    @Override
    public void updateCompleteToHmi(String text) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " RovHmiNotifier updateCompleteToHMI Send: text "
                        + text);
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UPDATE_COMPLETE_TO_HMI,
                " RovHmiNotifier updateCompleteToHMI Send: text "
                        + text);
        Intent rovIntent = new Intent(RovFotaServiceConstants.ACTION_ROV_UPDATE_COMPLETE_REQUEST);
        rovIntent.putExtra(RovFotaServiceConstants.ROV_UPDATE_DESCRIPTION, text);
        if (mRovHmiAdapter != null) {
            mRovHmiAdapter.sendEventToHmi(rovIntent);
        } else {
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UPDATE_REQUEST_HMI_ADAPTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Method for send reboot request to hmi.
     */
    @Override
    public void updateRebootToHmi() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " RovHmiNotifier updateRebootToHMI");
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UPDATE_REBOOT_TOHMI);
        Intent rovIntent = new Intent(RovFotaServiceConstants.ACTION_ROV_UPDATE_COMPLETE_REBOOT_REQUEST);
        if (mRovHmiAdapter != null) {
            mRovHmiAdapter.sendEventToHmi(rovIntent);
        } else {
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UPDATE_REQUEST_HMI_ADAPTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Method for send estimated time to hmi.
     */
    @Override
    public void estimatedTimeToHmi(int estTime) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " RovHmiNotifier estimatedTimeToHmi");
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ESTIMATED_TIME_TO_HMI);
        Intent rovIntent = new Intent(RovFotaServiceConstants.ACTION_ROV_UPDATE_ESTIMATED_TIME);
        rovIntent.putExtra(RovFotaServiceConstants.ROV_UPDATE_ESTIMATED_TIME_INT, estTime);
        if (mRovHmiAdapter != null) {
            mRovHmiAdapter.sendEventToHmi(rovIntent);
        } else {
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UPDATE_REQUEST_HMI_ADAPTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Method for send vehicle line value to hmi.
     */
    @Override
    public void updateVehicleModelValueToHmi(int vehicleModelConfigValue) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " RovHmiNotifier updateVehicleLineConfigValueToHmi Send: vehicleLineConfigValue "
                        + vehicleModelConfigValue);
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ERROR_MESSAGE_TO_HMI,
                " RovHmiNotifier updateVehicleLineConfigValueToHmi Send: vehicleLineConfigValue "
                        + vehicleModelConfigValue);
        Intent rovIntent = new Intent(RovFotaServiceConstants.ACTION_ROV_UPDATE_VEHICLE_MODEL_MSG);
        rovIntent.putExtra(RovFotaServiceConstants.ROV_UPDATE_VEHICLE_MODEL_INT, vehicleModelConfigValue);
        if (mRovHmiAdapter != null) {
            mRovHmiAdapter.sendEventToHmi(rovIntent);
        } else {
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UPDATE_REQUEST_HMI_ADAPTER_NULL);
        }
        TraceLog.exitLog();
    }
}
