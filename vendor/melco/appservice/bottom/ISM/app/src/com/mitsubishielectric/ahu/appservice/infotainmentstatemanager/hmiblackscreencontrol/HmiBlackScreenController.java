/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HBC_ABNORMAL_DISP_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HBC_BLACK_SCREEN_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HBC_BLACK_SCREEN_ON;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HBC_CONTAINS_CONDITION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HBC_HIDING_CONDITION_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HBC_HIDING_CONDITION_NOT_PRESENT;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HBC_SCREEN_OFF_STATE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HBC_USER_OFF_STATE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.processor.IAvailabilityStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IBlackScreenControl;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Process black screen display mode depending on infotainment state and abnormal display
 * temperature status
 */
public final class HmiBlackScreenController
        implements IAbnormalDisplayStatusListener,
                IBlackScreenHideNotificationListener,
                IScreenOffStateListener,
                IAvailabilityStateProcessorListener {
    private final List<IBlackScreenHideCondition> mHideConditions = new ArrayList<>();
    private IBlackScreenControl mBlackScreenRequestListener;
    private boolean mUserOffStatus;
    private boolean mScreenOffStatus;
    private boolean mIsHidingConditionActive;
    private boolean mAbnormalStatus;
    private boolean mCurrentBlackScreenOnOff;
    private boolean mScreenOffInfotainmentStateLast;

    public void addBlackScreenRequestListener(IBlackScreenControl listener) {
        mBlackScreenRequestListener =
                Objects.requireNonNull(
                        listener, "ISM.HmiBlackScreenController: IBlackScreenControl is null.");
    }

    public void addBlackScreenHideCondition(IBlackScreenHideCondition condition) {
        Objects.requireNonNull(
                condition,
                "ISM. HmiBlackScreenController. "
                        + "addBlackScreenHideCondition(): BlackScreenHideCondition is null.");
        if (!mHideConditions.contains(condition)) {
            mHideConditions.add(condition);
        } else {
            MLog.w(ISM_FUNCTION_ID, HBC_CONTAINS_CONDITION);
        }
    }

    @Override
    public synchronized void onAbnormalDisplayStatusChanged(boolean abnormalStatus) {
        MLog.i(ISM_FUNCTION_ID, HBC_ABNORMAL_DISP_STATUS_CHANGED, Boolean.toString(abnormalStatus));
        mAbnormalStatus = abnormalStatus;
        processBlackScreen();
    }

    @Override
    public synchronized void onScreenOffStateChanged(boolean screenOffStatus) {
        MLog.i(ISM_FUNCTION_ID, HBC_SCREEN_OFF_STATE_CHANGED, Boolean.toString(screenOffStatus));
        mScreenOffStatus = screenOffStatus;
        processBlackScreen();
    }

    @Override
    public synchronized void onStateChanged(EAvailabilityType availabilityType, boolean state) {
        if (availabilityType == EAvailabilityType.UserOnOff) {
            MLog.i(ISM_FUNCTION_ID, HBC_USER_OFF_STATE_CHANGED, Boolean.toString(!state));
            mUserOffStatus = !state;
            processBlackScreen();
        }
    }

    @Override
    public synchronized void onBlackScreenHidingConditionChanged() {
        MLog.i(ISM_FUNCTION_ID, HBC_HIDING_CONDITION_CHANGED);
        processBlackScreen();
    }

    private boolean isBlackScreenActivationConditionPresent() {
        return (mScreenOffStatus || mUserOffStatus || mAbnormalStatus);
    }

    private void processBlackScreen() {
        for (IBlackScreenHideCondition condition : mHideConditions) {
            if (condition.isBlackScreenDisabled(
                    mUserOffStatus, mScreenOffStatus, mAbnormalStatus)) {
                setBlackScreen(false, true);
                return;
            }
        }
        MLog.i(ISM_FUNCTION_ID, HBC_HIDING_CONDITION_NOT_PRESENT);
        setBlackScreen(isBlackScreenActivationConditionPresent(), false);
    }

    private void setBlackScreen(boolean status, boolean isHidingConditionActive) {
        if (mCurrentBlackScreenOnOff != status
                || mScreenOffInfotainmentStateLast != mScreenOffStatus
                || mIsHidingConditionActive != isHidingConditionActive) {
            if (status) {
                MLog.i(ISM_FUNCTION_ID, HBC_BLACK_SCREEN_ON);
                mBlackScreenRequestListener.showBlackScreen(mScreenOffStatus);
            } else {
                MLog.i(ISM_FUNCTION_ID, HBC_BLACK_SCREEN_OFF);
                if (isHidingConditionActive) {
                    mBlackScreenRequestListener.hideBlackScreen(mScreenOffStatus);
                } else {
                    mBlackScreenRequestListener.removeBlackScreen(mScreenOffStatus);
                }
            }
            mCurrentBlackScreenOnOff = status;
            mScreenOffInfotainmentStateLast = mScreenOffStatus;
            mIsHidingConditionActive = isHidingConditionActive;
        }
    }
}
