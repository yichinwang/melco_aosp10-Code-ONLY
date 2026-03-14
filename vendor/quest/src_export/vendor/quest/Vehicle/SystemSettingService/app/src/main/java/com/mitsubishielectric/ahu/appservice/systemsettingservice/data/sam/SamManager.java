/**
 * @file       SamManager.java
 * @brief      SamManager class provides all functionality related to SAM Notification.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suvindas E
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.sam;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.PropertyValueConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.efw.lib.dauth.ISecurityNotificationCallback;
import com.mitsubishielectric.ahu.efw.lib.dauth.SecurityNotificationReceiver;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.HashMap;

/**
 * @brief SamManager provides all functionality related to SAM Notification.
 */
public class SamManager {

    /**
     * Instance of SamManager
     */
    private static SamManager sSamManager;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable to hold SAM status.
     */
    private int mSamStatus = VsmServiceInterfaceConstants.SamStatus.ABSENT;

    /**
     * Variable contains reference of SecurityNotificationReceiver.
     */
    private SecurityNotificationReceiver mSecurityNotificationReceiver = null;

    /**
     * Variable contains last seqid.
     */
    private long mLastSeqId = SysInterfaceConstant.INVALID_VALUE;

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private HashMap<Integer, Integer> mPropertyValueMap = PropertyValueConstant.getInstance()
            .getProprtyValue();

    /**
     * @brief Instance of SecurityNotificationCallback.
     */
    private ISecurityNotificationCallback mSecurityNotificationCallback = new ISecurityNotificationCallback() {
        @Override
        public void onNotify(boolean enabled, long seqId) {
            try {
                mLoggerInstance.info(SystemSettingServiceLogId.SAM_MANAGER_ON_NOTIFY_STATUS,
                        "NOTIFY STATUS " + enabled);
                Log.d("SAM", "Notify Status:" + enabled + "seqId: " + seqId
                        + "mLastSeqId: " + mLastSeqId);
                mLoggerInstance.info(SystemSettingServiceLogId.SAM_MANAGER_ON_NOTIFY_STATUS,
                        "seqId: " + seqId + "mLastSeqId: " + mLastSeqId);
                if (seqId >= mLastSeqId) {
                    if (enabled) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SAM_STATUS,
                                VsmServiceInterfaceConstants.SamStatus.PRESENT);
                        mSamStatus = VsmServiceInterfaceConstants.SamStatus.PRESENT;
                    } else {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SAM_STATUS,
                                VsmServiceInterfaceConstants.SamStatus.ABSENT);
                        mPropertyValueMap.put(SysInterfaceConstant.Kind.DEV_OPTION_AVAILABILITY,
                                VsmServiceInterfaceConstants.SamStatus.ABSENT);
                        mSamStatus = VsmServiceInterfaceConstants.SamStatus.ABSENT;
                    }
                    mLastSeqId = seqId;
                }
            } catch (NullPointerException exception) {
                mLoggerInstance.info(SystemSettingServiceLogId.SAM_MANAGER_LISTNER_NULL_EXCEPTION);
            }
        }
    };

    /**
     * @brief Default Constructor.
     */
    private SamManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        registerSamListener();
    }

    /**
     * @brief Get instance of SamManager
     * @return instance of SamManager
     */
    public static SamManager getInstance() {
        TraceLog.entryLog();
        if (sSamManager == null) {
            synchronized (SamManager.class) {
                sSamManager = new SamManager();
            }
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "SamManager instance is not null");
        }
        TraceLog.exitLog();
        return sSamManager;
    }

    /**
     *@brief Method to register SAM listener
     */

    public void registerSamListener() {
        mLoggerInstance.info(SystemSettingServiceLogId.SAM_MANAGER_REG_SAM_LISTENER);
        if (mSecurityNotificationCallback != null && mSecurityNotificationReceiver == null) {
            Log.d("SAM", "registerSamListener- mSecurityNotificationCallback not null");
            mLoggerInstance.info(SystemSettingServiceLogId.SAM_MANAGER_REG_SAM_ASSIGN_NOTIFICATION_RECEIVER);
            mSecurityNotificationReceiver = new SecurityNotificationReceiver(mSecurityNotificationCallback);
            mSecurityNotificationReceiver.start();
        } else {
            Log.d("SAM", "registerSamListener- mSecurityNotificationCallback null");
        }
    }

    /**
     *@brief Method to terminate SAM listener
     */

    public void terminateSamListener() {
        mLoggerInstance.info(SystemSettingServiceLogId.SAM_MANAGER_TERMINATE_SAM_LISTENER);
        if (mSecurityNotificationReceiver != null) {
            Log.d("SAM", "terminateSamListener- mSecurityNotificationReceiver not null");
            mLoggerInstance.info(SystemSettingServiceLogId.SAM_MANAGER_TERMINATE_NOTIFICATION_RECEIVER);
            mSecurityNotificationReceiver.stop();
            mSecurityNotificationReceiver = null;
        } else {
            Log.d("SAM", "terminateSamListener- mSecurityNotificationReceiver null");
        }
    }

    /**
     *@brief Method to get SAM Status
     */
    public int getSamStatus() {
        mLoggerInstance.info(SystemSettingServiceLogId.SAM_MANAGER_SAM_STATUS, mSamStatus);
        return mSamStatus;

    }

    /**
     * @brief Method to reset last sequence id.
     */
    public void resetLastSeqId() {
        this.mLastSeqId = SysInterfaceConstant.INVALID_VALUE;
    }
}
