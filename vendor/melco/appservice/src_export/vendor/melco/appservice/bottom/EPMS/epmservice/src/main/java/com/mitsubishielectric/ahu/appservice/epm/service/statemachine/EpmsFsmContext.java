/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_CONTEXT_SET_GET_STATUS_SUPPORTED;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_CONTEXT_SET_HW_RESET_REQUESTED;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_CONTEXT_SET_STARTUP_RESULT;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_CONTEXT_SET_SUBSCRIBED_TO_ENS;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_CONTEXT_SET_UPDATING;

import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public class EpmsFsmContext implements IEpmsFsmContext {
    private boolean mUpdating = false;
    private boolean mHwReset = false;
    private boolean mIsGetStatusSupported = false;
    private EStartupResult mStartupResult = EStartupResult.UNCONFIRMED;
    private boolean mSubscribedToEns = false;

    @Override
    public void setUpdating(boolean isUpdating) {
        MLog.i(EPMS_FUNCTION_ID, FSM_CONTEXT_SET_UPDATING, Boolean.toString(isUpdating));
        mUpdating = isUpdating;
    }

    @Override
    public boolean getUpdating() {
        return mUpdating;
    }

    @Override
    public void setHwResetRequested(boolean isHwResetRequested) {
        MLog.i(
                EPMS_FUNCTION_ID,
                FSM_CONTEXT_SET_HW_RESET_REQUESTED,
                Boolean.toString(isHwResetRequested));
        mHwReset = isHwResetRequested;
    }

    @Override
    public boolean getHwResetRequested() {
        return mHwReset;
    }

    @Override
    public void setGetSupportedFlag(boolean isGetStatusSupported) {
        MLog.i(
                EPMS_FUNCTION_ID,
                FSM_CONTEXT_SET_GET_STATUS_SUPPORTED,
                Boolean.toString(isGetStatusSupported));
        mIsGetStatusSupported = isGetStatusSupported;
    }

    @Override
    public boolean isGetStatusSupported() {
        return mIsGetStatusSupported;
    }

    @Override
    public void setStartupResult(EStartupResult result) {
        MLog.i(EPMS_FUNCTION_ID, FSM_CONTEXT_SET_STARTUP_RESULT, result.toString());
        mStartupResult = result;
    }

    @Override
    public EStartupResult getStartupResult() {
        return mStartupResult;
    }

    @Override
    public void setSubscribedToEns(boolean subscribedToEns) {
        MLog.i(
                EPMS_FUNCTION_ID,
                FSM_CONTEXT_SET_SUBSCRIBED_TO_ENS,
                Boolean.toString(subscribedToEns));
        mSubscribedToEns = subscribedToEns;
    }

    @Override
    public boolean getSubscribedToEns() {
        return mSubscribedToEns;
    }
}
