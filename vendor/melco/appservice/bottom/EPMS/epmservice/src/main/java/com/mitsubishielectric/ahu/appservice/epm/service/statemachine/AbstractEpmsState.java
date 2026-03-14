/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.DisableEndPoint;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.WaitForUsbConnected;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;
import java.util.Objects;

public class AbstractEpmsState implements IEpmsState {
    private final IEpmsStateMachine mStateMachine;
    private final IStartStopRequestHandler mStartStopRequestHandler;

    public AbstractEpmsState(
            IEpmsStateMachine stateMachine, IStartStopRequestHandler startStopRequestHandler) {
        mStateMachine =
                Objects.requireNonNull(
                        stateMachine,
                        "AbstractEpmsState constructor "
                                + "requires a non null stateMachine argument");
        mStartStopRequestHandler =
                Objects.requireNonNull(
                        startStopRequestHandler,
                        "AbstractEpmsState constructor requires a non null startStopRequestHandler "
                                + "argument");
    }

    protected void transitionTo(Class<? extends IEpmsState> targetStateClass) {
        mStateMachine.transitionTo(targetStateClass);
    }

    protected IEpmsFsmContext getContext() {
        return mStateMachine.getContext();
    }

    @Override
    public void onEnter() {}

    @Override
    public void onExit() {}

    @Override
    public String stateName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public void onStartStream() {
        mStartStopRequestHandler.startStream();
    }

    @Override
    public void onStopStream() {
        mStartStopRequestHandler.stopStream();
    }

    @Override
    public void onEsmConnected() {}

    @Override
    public void onFotaUpdate(String path) {}

    @Override
    public void onUsbConnected() {}

    @Override
    public void onUsbDisconnected() {
        transitionTo(WaitForUsbConnected.class);
    }

    @Override
    public void onUsbConnectionTimeout() {}

    @Override
    public void onAppRestart() {}

    @Override
    public void onAppResume() {}

    @Override
    public void onAppStart() {}

    @Override
    public void onAppStop() {
        getContext().setUpdating(false);
        getContext().setHwResetRequested(false);
        transitionTo(DisableEndPoint.class);
    }

    @Override
    public void onCheckStartupResult(EStartupResult result, boolean isGetStatusSupported) {}

    @Override
    public void onHealtCheckFailure() {}

    @Override
    public void onStartStreamResult(EStartStopStreamResult result) {}

    @Override
    public void onStopStreamResult(EStartStopStreamResult result) {}

    @Override
    public void onUpdateResult(EUpdateStatus updateStatus) {}

    @Override
    public void onVersionRequestResult(FwVersion fwVersion) {}

    @Override
    public void onHwResetRequested() {}
}
