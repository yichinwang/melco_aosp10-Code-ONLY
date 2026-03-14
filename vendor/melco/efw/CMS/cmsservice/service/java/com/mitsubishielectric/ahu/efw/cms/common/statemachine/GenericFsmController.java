/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.common.statemachine;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.GenericFsmControllerEnum.HANDLE_EVENT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.GENERIC_FSM_CONTROLLER;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.Objects;

public class GenericFsmController {

    private static final LogdogCMSImpl mLog = new LogdogCMSImpl(GENERIC_FSM_CONTROLLER);

    private final IFsmContext mFsmContext;
    private IState mState;

    public GenericFsmController(@NonNull IState initialState, @NonNull IFsmContext fsmContext) {
        mState = Objects.requireNonNull(initialState);
        mFsmContext = Objects.requireNonNull(fsmContext);
    }

    public synchronized boolean handleEvent(int eventCode) {
        mLog.i(HANDLE_EVENT, "ev: " + eventCode);
        FsmResponse response = mState.handleEvent(eventCode, mFsmContext, this);
        mState = response.getState();
        mLog.i(
                HANDLE_EVENT,
                "event handled with: "
                        + response.getResult()
                        + " result with switch to : "
                        + mState.getClass().getSimpleName()
                        + " state");

        return response.getResult();
    }
}
