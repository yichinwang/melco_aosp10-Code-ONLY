/**
 * @file RovHmiAdapter.java
 * @brief Receiver class for software update action intents.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.hmi;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.command.RovUpdateInstallAcceptanceActionNotification;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.command.RovUpdateScheduledInstallActionNotification;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceLogId;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.RovFotaCpuComManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief RovHmiAdapter.java:
 *        RovHmiAdapter contains functionality of update action notifications from FOTA-HMI to ROVService.
 */
public class RovHmiAdapter extends BroadcastReceiver {

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable contains reference of IRovHmiActionServiceListener
     */
    private IRovHmiActionServiceListener mRovHmiActionServiceListener;

    /**
     * Member variable to hold the instance of application context.
     */
    private Context mContext;

    /**
     * Constructor for RovHmiAdapter
     *
     * @param mRovHmiActionServiceListener - Interface for communicating to ROVFotaService.
     */
    public RovHmiAdapter(IRovHmiActionServiceListener mRovHmiActionServiceListener) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "RovHmiAdapter");
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID);
        this.mRovHmiActionServiceListener = mRovHmiActionServiceListener;
        mContext = (Context) mRovHmiActionServiceListener;

        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "RovUpdate hmiAdapter intent register");
        mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_HMI_ADAPTER_INTENT_REGISTER);
        IntentFilter intentFilterAction = new IntentFilter();
        intentFilterAction.addCategory(RovFotaServiceConstants.CATEGORY_ROV_UPDATE);
        intentFilterAction.addAction(RovFotaServiceConstants.ACTION_ROV_UPDATE_RESPONSE);
        intentFilterAction.addAction(RovFotaServiceConstants.ACTION_ROV_ROV_REBOOT_RESPONSE);
        intentFilterAction.addAction(RovFotaServiceConstants.ACTION_ROV_COMPLETE_UPDATE_RESPONSE);
        mContext.registerReceiver(RovHmiAdapter.this, intentFilterAction);

        TraceLog.exitLog();
    }

    /**
     * Method for unregistering intents from hmi.
     */
    public void unregisterReceiver() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "RovUpdate hmiAdapter intent unregister");
        mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_HMI_ADAPTER_INTENT_UNREGISTER);
        mContext.unregisterReceiver(this);
        TraceLog.exitLog();
    }

    /**
     * Method for send intent events to hmi.
     */
    public void sendEventToHmi(Intent intent) {
        TraceLog.entryLog();
        if (intent != null) {
            intent.setPackage(RovFotaServiceConstants.ROV_FOTA_HMI_PACKAGE_NAME);
            intent.addCategory(RovFotaServiceConstants.CATEGORY_ROV_UPDATE);
            mContext.sendBroadcast(intent);
        } else {
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_UPDATE_SEND_EVENT_TOHMI_INTENT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @param context The Context in which the receiver is running.
     * @param intent  The Intent being received.
     * @brief This method is called when the BroadcastReceiver is receiving an Intent
     *        broadcast.  During this time you can use the other methods on
     *        BroadcastReceiver to view/modify the current result values.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "RovHmiAdapter onReceive Called");
        if (intent == null) {
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_UPDATE_ACTION_RECEIVER_NULL);
            return;
        }
        TraceLog.log(Log.INFO, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE
                + "RovHmiAdapter action not null", intent.getAction());
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UPDATE_ACTION_RECEIVER_NOT_NULL);
        if (intent.hasCategory(RovFotaServiceConstants.CATEGORY_ROV_UPDATE)) {
            if (intent.getAction() != null) {
                if (intent.getAction().equalsIgnoreCase(RovFotaServiceConstants.ACTION_ROV_UPDATE_RESPONSE)
                        & intent.getExtras() != null) {
                    int updateAction = intent.getExtras().getInt(RovFotaServiceConstants.EXTRA_ROV_UPDATE_ACTION);
                    int updateScheduleValue = intent.getExtras()
                            .getInt(RovFotaServiceConstants.EXTRA_ROV_UPDATE_SCHEDULE_ACTION_VALUE);
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            "RovUpdate Action Value is updateAction:"
                                    + updateAction
                                    + " ,updateScheduleValue:"
                                    + updateScheduleValue);
                    mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_UPDATE_ACTION_VALUE,
                            "Action Value is updateAction:"
                                    + updateAction
                                    + " ,updateScheduleValue:"
                                    + updateScheduleValue);
                    if (mRovHmiActionServiceListener != null) {
                        mRovHmiActionServiceListener.onRovStatusChangeNotifyArbiter();
                    } else {
                        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                "ERROR :mRovHmiActionServiceListener is null");
                        mLoggerInstance.warn(RovFotaServiceLogId
                                .ROVFOTA_SERVICE_UPDATE_HMI_ACTION_SERVICE_LISTENER_NULL);
                    }
                    if (updateScheduleValue >= RovFotaServiceConstants.FOTA_UPDATE_SCHEDULE_TIME_ZERO
                            && updateScheduleValue <= RovFotaServiceConstants.FOTA_UPDATE_SCHEDULE_TIME_MAX) {
                        String hex = Integer.toHexString(updateScheduleValue);
                        byte[] bytes = RovFotaCpuComManager.hexStringToByteArray(hex);
                        if (bytes != null && bytes.length == 2) {
                            mLoggerInstance.info(RovFotaServiceLogId
                                            .ROVFOTA_SERVICE_HMI_ADAPTER_ONRECEIVE_CONVERTED_TIME,
                                    "SendingTime : scheduledTimeMSB: "
                                            + Integer.toHexString(bytes[0]) + " scheduledTimeLSB:"
                                            + Integer.toHexString(bytes[1]));
                            if (mRovHmiActionServiceListener != null) {
                                mRovHmiActionServiceListener.onHmiActionSendCommand(
                                        new RovUpdateScheduledInstallActionNotification(bytes[0], bytes[1]));
                                mRovHmiActionServiceListener.onHmiScheduleActionOtaLockStateUnlockRequest();
                            } else {
                                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                        "ERROR :mRovHmiActionServiceListener is null");
                                mLoggerInstance.warn(RovFotaServiceLogId
                                                .ROVFOTA_SERVICE_HMIADAPTER_ACTION_SERVICE_LISTENER_NULL,
                                        "Action value is " + updateAction);
                            }
                        } else {
                            mLoggerInstance.warn(RovFotaServiceLogId
                                    .ROVFOTA_SERVICE_HMI_ADAPTER_CONVERTED_TIME_INVALID);
                        }
                    } else {
                        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                "RovUpdate HmiAdapter onReceive invalid time"
                                        + " ,updateScheduleValue:"
                                        + updateScheduleValue);
                        mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_HMI_ADAPTER_SCHEDULE_TIME_INVALID);
                    }
                    if (mRovHmiActionServiceListener != null) {
                        mRovHmiActionServiceListener.onHmiActionSendCommand(
                                new RovUpdateInstallAcceptanceActionNotification(updateAction));
                    } else {
                        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                "ERROR :mRovFotaCpuComManager is null");
                        mLoggerInstance.warn(RovFotaServiceLogId
                                        .ROVFOTA_SERVICE_HMIADAPTER_ACTION_SERVICE_LISTENER_NULL,
                                "Action value is " + updateAction);
                    }
                } else if (intent.getAction().equalsIgnoreCase(RovFotaServiceConstants
                        .ACTION_ROV_COMPLETE_UPDATE_RESPONSE)) {
                    if (mRovHmiActionServiceListener != null) {
                        mRovHmiActionServiceListener.onUpdateCompleteReceivedFromHmiAction();
                    } else {
                        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                "ERROR :mRovHmiActionServiceListener is null after getting update complete ");
                        mLoggerInstance.warn(RovFotaServiceLogId
                                .ROVFOTA_SERVICE_UPDATE_HMI_ACTION_SERVICE_LISTENER_NULL);
                    }
                } else {
                    TraceLog.log(Log.INFO, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            "ERROR : Intent has no valid ROV_ACTION_NOTIFICATION");
                    mLoggerInstance.warn(RovFotaServiceLogId
                            .ROVFOTA_SERVICE_UPDATE_HMI_ACTION_INTENT_HAS_NO_VALID_ACTION);
                }
            } else {
                TraceLog.log(Log.INFO, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "ERROR : Intent has no ROV_ACTION_NOTIFICATION");
                mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_UPDATE_HMI_ACTION_INTENT_HAS_NO_ACTION);
            }
            TraceLog.exitLog();
        }
    }

}
