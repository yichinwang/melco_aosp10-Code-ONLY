/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HBD_NOTIFY_USER_STATE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HBD_USER_STATE_CHANGE_IGNORED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.processor.IAvailabilityStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This decorator is intended to disable UserOff status processing and Black Screen activation
 * during early boot phase until handOffResponsibility is received
 */
public final class HmiBlackScreenDecorator
        implements IAvailabilityStateProcessorListener, ILkFinishedNotificationListener {
    private final IAvailabilityStateProcessorListener mBlackScreenController;
    private boolean mLkFinished;
    private Boolean mUserOn = null;

    public HmiBlackScreenDecorator(IAvailabilityStateProcessorListener blackScreenController) {
        mBlackScreenController =
                Objects.requireNonNull(
                        blackScreenController,
                        "ISM. HmiBlackScreenDecorator. BlackScreenController is null");
    }

    /**
     * Forward User status changes to BlackScreenController only after 'handOffResponsibility'
     *
     * @param availabilityType: Type of resource which availability was changed
     * @param state: boolean state of availability true for available, false for unavailable
     */
    @Override
    public synchronized void onStateChanged(EAvailabilityType availabilityType, boolean state) {
        if (availabilityType == EAvailabilityType.UserOnOff) {
            mUserOn = state;
            if (mLkFinished) {
                mBlackScreenController.onStateChanged(availabilityType, state);
            } else {
                MLog.i(ISM_FUNCTION_ID, HBD_USER_STATE_CHANGE_IGNORED);
            }
        }
    }

    /** After receiving 'handOffResponsibility', process current User status if it is defined */
    @Override
    public synchronized void onLkFinished() {
        mLkFinished = true;
        if (mUserOn != null) {
            MLog.i(ISM_FUNCTION_ID, HBD_NOTIFY_USER_STATE, mUserOn.toString());
            mBlackScreenController.onStateChanged(EAvailabilityType.UserOnOff, mUserOn);
        }
    }
}
