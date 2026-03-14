/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.AbstractEpmsState;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import java.util.Objects;

public final class RequestHwReset extends AbstractEpmsState {
    private final IEpmDaemonAdapter mEpmDaemon;

    public RequestHwReset(
            IEpmsStateMachine stateMachine,
            IStartStopRequestHandler startStopRequestHandler,
            IEpmDaemonAdapter epmDaemon) {
        super(stateMachine, startStopRequestHandler);
        mEpmDaemon =
                Objects.requireNonNull(
                        epmDaemon,
                        "EPMS. RequestHwReset constructor requires a non null epmDaemon argument");
    }

    @Override
    public void onEnter() {
        getContext().setHwResetRequested(true);
        if (!mEpmDaemon.disconnect() || !mEpmDaemon.hwReset()) {
            transitionTo(StartupFailed.class);
        }
    }
}
