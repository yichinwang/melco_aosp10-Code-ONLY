/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.IAmmSubscriptionControl;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.IStartStopStreamResultNotifier;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.AbstractEpmsState;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import java.util.Objects;

public final class NormalOperation extends AbstractEpmsState {
    private final IEpmDaemonAdapter mEpmDaemon;
    private final IAmmSubscriptionControl mAmmSubscriptionControl;
    private final IStartStopStreamResultNotifier mStartStopStreamResultNotifier;
    private final IStartStopRequestHandler mStartStopRequestHandler;

    public NormalOperation(
            IEpmsStateMachine stateMachine,
            IStartStopRequestHandler startStopRequestHandler,
            IEpmDaemonAdapter epmDaemon,
            IAmmSubscriptionControl ammSubscriptionControl,
            IStartStopStreamResultNotifier startStopStreamResultNotifier) {
        super(stateMachine, startStopRequestHandler);
        mStartStopRequestHandler =
                Objects.requireNonNull(
                        startStopRequestHandler,
                        "NormalOperation constructor requires a non null  startStopRequestHandler "
                                + "argument");
        mEpmDaemon =
                Objects.requireNonNull(
                        epmDaemon,
                        "NormalOperation constructor requires a non null  epmDaemon argument");
        mAmmSubscriptionControl =
                Objects.requireNonNull(
                        ammSubscriptionControl,
                        "NormalOperation constructor requires a non null ammSubscriptionControl argument");
        mStartStopStreamResultNotifier =
                Objects.requireNonNull(
                        startStopStreamResultNotifier,
                        "NormalOperation constructor requires a non null startStopStreamResultNotifier "
                                + "argument");
    }

    @Override
    public void onEnter() {
        getContext().setHwResetRequested(false);
        mAmmSubscriptionControl.subscribeAmmListener();
    }

    @Override
    public void onUsbDisconnected() {
        super.onUsbDisconnected();
    }

    @Override
    public void onHealtCheckFailure() {
        transitionTo(WaitForUsbConnected.class);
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
    public void onStartStreamResult(EStartStopStreamResult result) {
        mStartStopStreamResultNotifier.notifyStartResult(result);
    }

    @Override
    public void onStopStreamResult(EStartStopStreamResult result) {
        mStartStopStreamResultNotifier.notifyStopResult(result);
    }

    @Override
    public void onFotaUpdate(String path) {
        mAmmSubscriptionControl.unsubscribeAmmListener();
        mEpmDaemon.startUpdate(path);
        getContext().setUpdating(true);
        transitionTo(SwUpdate.class);
    }
}
