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

/*
 * Send StartDiagRead and startHealthCheck to Epm Daemon.
 */
public final class StartDiagRead extends AbstractEpmsState {
    private final IEpmDaemonAdapter mEpmDaemon;
    private final IStartStopRequestHandler mStartStopRequestHandler;

    public StartDiagRead(
            IEpmsStateMachine stateMachine,
            IStartStopRequestHandler startStopRequestHandler,
            IEpmDaemonAdapter epmDaemon) {
        super(stateMachine, startStopRequestHandler);
        mStartStopRequestHandler =
                Objects.requireNonNull(
                        startStopRequestHandler,
                        "StartDiagRead constructor requires a non null  startStopRequestHandler "
                                + "argument");
        mEpmDaemon =
                Objects.requireNonNull(
                        epmDaemon,
                        "StartDiagRead constructor requires a non null  epmDaemon argument");
    }

    @Override
    public void onEnter() {
        if (getContext().isGetStatusSupported()) {
            mEpmDaemon.startHealthCheck();
        }
        mEpmDaemon.startDiagRead();
        transitionTo(NormalOperation.class);
    }
}
