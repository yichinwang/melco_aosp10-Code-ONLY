/**
 * @file         CallWaitListener.java
 * @brief        Calls projection when all calls are ended
 * @copyright    COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *               ALL RIGHTS RESERVED
 * @author       Joshua Gomez
 */


package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.util.Log;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * Calls projection when all calls are ended
 */
public class CallWaitListener {

    /**
     * Instance of {@link ConnectionPolicyManager}
     */
    private ConnectionPolicyManager mConnectionPolicyManager;
    /**
     * Device id
     */
    private int mDeviceId;
    /**
     * Profile for projection
     */
    private int mProfile;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor for {@link CallWaitListener}
     * @param connectionPolicyManager : Instance of {@link ConnectionPolicyManager}
     * @param connectionManagerId : Connection manager id
     * @param profile : Profile for projection
     */
    public CallWaitListener(ConnectionPolicyManager connectionPolicyManager, int connectionManagerId, int profile) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "connectionManagerId = [" + connectionManagerId
                + "], profile = [" + profile + "]");
        mLogUtility.info(DeviceManagerServiceLogIds.CALL_WAIT_CLIENT_CONNECTION_PROFILE,
                new Integer[]{connectionManagerId, profile});
        mConnectionPolicyManager = connectionPolicyManager;
        mDeviceId = connectionManagerId;
        mProfile = profile;
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when all calls end. Then this method invokes start projection
     */
    public void onCallEnded() {
        TraceLog.entryLog();
        if (mConnectionPolicyManager != null) {
            if (!mConnectionPolicyManager.isAnyProjectionActive()) {
                mConnectionPolicyManager.startProjectionWithId(mDeviceId, mProfile);
            } else {
                // CACDF-30323: Ignore call end status when there is active projection.
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mConnectionPolicyManager is null");
            mLogUtility.warn(DeviceManagerServiceLogIds.CWL_OCE_MCONNECTION_POLICY_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }
}
