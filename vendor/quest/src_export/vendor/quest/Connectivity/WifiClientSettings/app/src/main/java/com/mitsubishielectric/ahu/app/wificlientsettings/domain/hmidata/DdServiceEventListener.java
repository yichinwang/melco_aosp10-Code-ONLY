/**
 * @file DdServiceEventListener.java
 * @brief Interface class between RecentsFragment and RecentsPresenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Binet B
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

public class DdServiceEventListener extends IJudgmentListener.Stub {

    /**
     * variable to store object of DdServiceEventHandler
     */
    private DdServiceEventHandler mDdServiceEventHandler;

    /**
     * variable to store previous state
     */
    private ERestrictionState mPreviousState = null;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief DdServiceEventListener constructor
     * @param ddServiceEventHandler : object of DdServiceEventHandler.
     */
    public DdServiceEventListener(DdServiceEventHandler ddServiceEventHandler) {
        TraceLog.entryLog();
        mDdServiceEventHandler = ddServiceEventHandler;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief override method to notify the driver distraction state changed
     * @param judgementType : Type of DriverDistraction
     * @param state : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
     */
    @Override
    public void onStateChanged(EJudgmentType judgementType, ERestrictionState state) {
        TraceLog.entryLog();
        HashMap<String, DriverDistractionInformation> hashMap = new HashMap<>();
        DriverDistractionInformation ddInfo = new DriverDistractionInformation();
        ddInfo.setDdStateChangeDetails(judgementType, state);

        mLogUtility.warn(WifiClientSettingsLogIds.DDSERVICE_EVENTLISTNR_ONSTATE_CHNGED,
                WifiClientSettingsHmiConstants.TAG,
                "onStateChanged : judgementType " + judgementType + " state " + state);

        hashMap.put(WifiClientSettingsHmiConstants.KEY_DDSERVICE_DATA, ddInfo);
        if (mDdServiceEventHandler != null) {
            if (checkPreviousStateNotSame(state)) {
                mLogUtility.info(WifiClientSettingsLogIds.DD_SERVICE_EVENT_HANDLER_PREVIOUS_STATE_NOT_SAME);
                mPreviousState = state;
                mDdServiceEventHandler.sendMessage(mDdServiceEventHandler.obtainMessage(
                        WifiClientSettingsHmiConstants.TYPE_DRIVER_DISTRACTION_STATUS, hashMap));
            } else {
                mLogUtility.info(WifiClientSettingsLogIds.DD_SERVICE_EVENT_HANDLER_PREVIOUS_STATE_SAME);
            }
        } else {
            mLogUtility.warn(WifiClientSettingsLogIds.DDSERVICEEVENTHANDLER_NULL,
                    "mDdServiceEventHandler is null",
                    WifiClientSettingsHmiConstants.TAG + " mDdServiceEventHandler is null");
        }
        TraceLog.exitLog();
    }

    /**
     * Method used to check whether current state and previous are same.
     * @param state Restriction state of vehicle
     * @return boolean: true if state is not same.
     */
    private boolean checkPreviousStateNotSame(ERestrictionState state) {
        boolean status;
        if (mPreviousState == null) {
            status = true;
        } else {
            status = mPreviousState != state;
        }
        return status;
    }

    /**
     * Method used to clear the event handler
     */
    public void clearEventHandler() {
        TraceLog.entryLog();
        mPreviousState = null;
        mDdServiceEventHandler = null;
        mLogUtility.warn(WifiClientSettingsLogIds.DD_SERVICE_EVENT_HANDLER_INSTANCE_CLEARED);
        TraceLog.exitLog();
    }
}
