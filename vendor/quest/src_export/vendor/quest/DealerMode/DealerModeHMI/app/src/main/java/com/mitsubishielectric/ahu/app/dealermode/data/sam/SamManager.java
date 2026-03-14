/**
 * @file      SamManager.java
 * @brief     SamManager class provides service to register SAM listner
 *            and get the status information of SAM.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Elakiya
 */

package com.mitsubishielectric.ahu.app.dealermode.data.sam;

import android.util.Log;

import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.efw.lib.dauth.ISecurityNotificationCallback;
import com.mitsubishielectric.ahu.efw.lib.dauth.SecurityNotificationReceiver;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.DealerModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief SamManager class provides service to register SAM listner
 *            and get the status information of SAM.
 */
public class SamManager {

    private static final String DEBUGGING_L_2 = "DebuggingL2";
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
    private int mSamStatus = DealerModeServiceInterfaceConstants.SamStatus.ABSENT;

    /**
     * Variable contains reference of SamNotificationCallback.
     */
    private SamNotificationCallback mSamNotificationCallback = new SamNotificationCallback();

    /**
     * Variable contains reference of SAMNotificationReceiver.
     */
    private SecurityNotificationReceiver mSamNotificationReceiver = null;

    private long mLastSeqId;


    /**
     * @brief Default Constructor.
     */
    private SamManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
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
            TraceLog.log(Log.WARN, DealerModeHmiConstants.TAG, "SamManager instance is not null");
        }
        TraceLog.exitLog();
        return sSamManager;
    }

    /**
     * @brief Instance of SamNotificationCallback.
     */
    class SamNotificationCallback implements ISecurityNotificationCallback {
        public void onNotify(boolean enabled, long seqId) {
            mLoggerInstance.info(DealerModeLogIds.SAM_MANAGER_ON_NOTIFY_STATUS,
                    "NOTIFY STATUS " + enabled);
            mLoggerInstance.info(DealerModeLogIds.SAM_MANAGER_ON_NOTIFY_STATUS,
                    "NOTIFY DATA " + seqId);

            if (seqId >= mLastSeqId) {
                if (enabled) {
                    mSamStatus = DealerModeServiceInterfaceConstants.SamStatus.PRESENT;
                } else {
                    mSamStatus = DealerModeServiceInterfaceConstants.SamStatus.ABSENT;
                }
            }
            mLastSeqId = seqId;
        }
    }

    /**
     *@brief Method to register SAM listener
     */
    public final void registerSamListener() {
        if (mSamNotificationCallback != null && mSamNotificationReceiver == null) {
            mSamNotificationReceiver = new SecurityNotificationReceiver(mSamNotificationCallback);
            mSamNotificationReceiver.start();
        }
    }

    /**
     *@brief Method to terminate SAM listener
     */
    public void terminateSamListener() {
        if (mSamNotificationReceiver != null) {
            mSamNotificationReceiver.stop();
            mSamNotificationReceiver = null;
        }
    }


    /**
     *@brief Method to get SAM Status
     */
    public int getSamStatus() {
        TraceLog.log(Log.INFO, "SAM", "SAM Manager Status " + mSamStatus);
        return mSamStatus;
    }
}
