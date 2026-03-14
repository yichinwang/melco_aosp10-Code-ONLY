/**
 * @file      TbmFotaUpdateActionReceiver.java
 * @brief     Receiver class for software update action intents.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nidheesh
 */

package com.mitsubishielectric.ahu.appservice.tbmfotaservice;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.arbiter.ITbmUpdateStatusChangeListener;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.command.TbmActionUpdateNotification;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceLogId;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.ITbmFotaCpuComManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief TbmFotaUpdateActionReceiver.java:
 *        TbmFotaUpdateActionReceiver contains functionality of update action notifications from FOTA-HMI to TBMService.
 */

public class TbmFotaUpdateActionReceiver extends BroadcastReceiver {

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable contains reference of ITbmFotaCpuComManager
     */
    private ITbmFotaCpuComManager mTbmFotaCpuComManager;

    /**
     * Variable contains reference of IIsmServiceListener
     */
    private ITbmUpdateStatusChangeListener mITbmUpdateStatusChangeListener;

    /**
     * Constructor for TbmFotaUpdateActionReceiver
     *
     * @param mTbmFotaCpuComManager - Interface for communicating to TBMFotaService.
     */
    public TbmFotaUpdateActionReceiver(ITbmFotaCpuComManager mTbmFotaCpuComManager) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_SRV_FUNCTION_ID);
        this.mTbmFotaCpuComManager = mTbmFotaCpuComManager;
        mITbmUpdateStatusChangeListener = (TBMFotaService) mTbmFotaCpuComManager;
        TraceLog.exitLog();
    }

    /**
     * This method is called when the BroadcastReceiver is receiving an Intent
     * broadcast.  During this time you can use the other methods on
     * BroadcastReceiver to view/modify the current result values.
     * @param context The Context in which the receiver is running.
     * @param intent  The Intent being received.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        TraceLog.entryLog();
        if (intent == null) {
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_UPDATE_ACTION_RECEIVER_NULL);
            return;
        }
        mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_UPDATE_ACTION_RECEIVER_NOT_NULL);

        if (intent.hasCategory(TbmFotaServiceConstants.CATEGORY_TBM_UPDATE_ACTION_NOTIFICATION)) {

            if (intent.getAction() != null) {
                if (intent.getAction().equalsIgnoreCase(TbmFotaServiceConstants.ACTION_TBM_UPDATE)
                        & intent.getExtras() != null) {

                    int updateAction = intent.getExtras().getInt(TbmFotaServiceConstants.EXTRA_TBM_UPDATE_ACTION);
                    mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_UPDATE_ACTION_RECEIVER_VALUE,
                            " Action value is " + updateAction);

                    mITbmUpdateStatusChangeListener.onTbmUpdateStatusChanged();

                    if (mTbmFotaCpuComManager != null) {
                        mTbmFotaCpuComManager.sendCommand(new TbmActionUpdateNotification(updateAction));
                        mLoggerInstance.warn(TbmFotaServiceLogId
                                .TBMFOTA_SERVICE_CPUCOM_MGR_NOT_NULL_IN_UPDATE_ACTION_RECEIVER);
                    } else {
                        mLoggerInstance.warn(TbmFotaServiceLogId
                                .TBMFOTA_SERVICE_CPUCOM_MGR_NULL_IN_UPDATE_ACTION_RECEIVER);
                    }
                } else if (intent.getAction().equalsIgnoreCase(TbmFotaServiceConstants
                        .ACTION_TBM_UPDATE_NOT_AVAILABLE)) {
                    mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_UPDATE_ACTION_RECEIVER_NOT_AVAILABLE,
                            "User Action received from fotahmi");
                    if (mITbmUpdateStatusChangeListener != null) {
                        mITbmUpdateStatusChangeListener.onTbmUpdateStatusChanged();
                    } else {
                        mLoggerInstance.warn(TbmFotaServiceLogId.TBM_STATUS_CHANGE_LISTENER_IS_NULL,
                                "TBM Status Change Listener is NULL");
                    }
                } else if (intent.getAction().equalsIgnoreCase(TbmFotaServiceConstants
                        .ACTION_TBM_UPDATE_ONGOING)) {
                    mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_UPDATE_ACTION_RECEIVER_ONGOING,
                            " User Action received from Ongoing popup ");
                    if (mITbmUpdateStatusChangeListener != null) {
                        mITbmUpdateStatusChangeListener.onTbmUpdateStatusStart();
                    } else {
                        mLoggerInstance.warn(TbmFotaServiceLogId.TBM_STATUS_CHANGE_LISTENER_IS_NULL,
                                "TBM Status Change Listener is NULL");
                    }
                } else if (intent.getAction().equalsIgnoreCase(TbmFotaServiceConstants
                        .ACTION_TBM_UPDATE_TIMEOUT)) {
                    mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_UPDATE_ACTION_RECEIVER_TIMEOUT,
                            " User Action received from Start or Complete or End ");
                    if (mITbmUpdateStatusChangeListener != null) {
                        mITbmUpdateStatusChangeListener
                                .onIsmOneMinuteExpiredInTbmUpdate(ETbmFotaUpdateStatus.AVAILABLE_USER_OFF);
                    }

                }
            }
        } else {
            mLoggerInstance.warn(TbmFotaServiceLogId.TBM_FOTA_UPDATE_ACTION_RECEIVER_INTENT_HAS_NO_CATEGORY);
        }
        TraceLog.exitLog();
    }
}
