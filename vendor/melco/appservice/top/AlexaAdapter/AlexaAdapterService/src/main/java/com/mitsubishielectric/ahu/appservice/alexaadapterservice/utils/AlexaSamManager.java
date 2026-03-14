/**
 * @file        AlexaSamManager.java
 * Class used to handle SAM manager permissions.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import com.mitsubishielectric.ahu.efw.lib.dauth.ISecurityNotificationCallback;
import com.mitsubishielectric.ahu.efw.lib.dauth.SecurityNotificationReceiver;

/**
 * AlexaSamManager provides all functionality related to SAM Notification.
 */
public class AlexaSamManager {

    /**
     * Instance of AlexaSamManager
     */
    private static AlexaSamManager sAppManagerSAM;

    /**
     * Variable to store the SAM status.
     */
    private boolean mSamEnabled = false;

    /**
     * Variable to store the SAM sequence status.
     */
    private long mLatestSeqId = -1;

    /**
     * Variable to store the SAM notification receiver.
     */
    private SecurityNotificationReceiver mNotificationReceiver;

    /**
     * Variable to store the object of alexa adapter log.
     */
    private AlexaAdapterLog mAdapterLog;

    /**
     * Instance of SecurityNotificationCallback.
     */
    private final ISecurityNotificationCallback mSecurityCallback = (enabled, seqId) -> {
        mAdapterLog.info(AlexaAdapterServiceLogId.AAS_REG_SAM_LISTENER_CALL,
                "isEnabled : " + enabled + " sequnceId : " + seqId);
        if (seqId >= mLatestSeqId) {
            mLatestSeqId = seqId;
            mSamEnabled = enabled;
        } else {
            AlexaAdapterLog.log("AlexaSamManager", "SecurityNotificationCallback event not handled");
        }
    };


    /**
     * Default Constructor.
     */
    private AlexaSamManager() {
        mAdapterLog = AlexaAdapterLog.getLogInstance();
    }

    /**
     * Get instance of AlexaSamManager
     * @return instance of AlexaSamManager
     */
    public static synchronized AlexaSamManager getInstance() {
        if (sAppManagerSAM == null) {
            sAppManagerSAM = new AlexaSamManager();
        }
        return sAppManagerSAM;
    }

    /**
     * Method to register SAM listener
     */
    public void registerSamListener() {
        if (mNotificationReceiver == null) {
            mNotificationReceiver = new SecurityNotificationReceiver(mSecurityCallback);
            mNotificationReceiver.start();
            mAdapterLog.info(AlexaAdapterServiceLogId.AAS_REG_SAM_LISTENER);
        } else {
            AlexaAdapterLog.log("SAM", "registerSamListener- mSecurityNotificationCallback null");
        }
    }

    /**
     * Method to terminate SAM listener
     */
    public void terminateSamListener() {
        if (mNotificationReceiver != null) {
            mNotificationReceiver.stop();
            mNotificationReceiver = null;
            mAdapterLog.info(AlexaAdapterServiceLogId.AAS_STOP_SAM_LISTENER);
        } else {
            AlexaAdapterLog.log("SAM", "terminateSamListener- mSecurityNotificationReceiver null");
        }
    }

    /**
     * Method to get the sam state.
     * @return : sam state.
     */
    public boolean getSamState() {
        mAdapterLog.info(AlexaAdapterServiceLogId.AAS_GET_SAM_STATE, mSamEnabled);
        return mSamEnabled;
    }

    /**
     * Method to reset last sequence id of SAM library.
     */
    public void resetLatestSeqId() {
        mLatestSeqId = Constants.INVALID_VALUE;
        mSamEnabled = false;
    }
}
