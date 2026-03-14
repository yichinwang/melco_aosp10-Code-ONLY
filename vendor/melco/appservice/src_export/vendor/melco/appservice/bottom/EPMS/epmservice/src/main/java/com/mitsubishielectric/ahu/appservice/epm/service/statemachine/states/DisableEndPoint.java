/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.IAmmSubscriptionControl;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.AbstractEpmsState;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import java.util.Objects;

public final class DisableEndPoint extends AbstractEpmsState {
    private final IEpmDaemonAdapter mEpmDaemon;
    private final IAmmSubscriptionControl mAmmSubscriptionControl;

    public DisableEndPoint(
            IEpmsStateMachine stateMachine,
            IStartStopRequestHandler startStopRequestHandler,
            IEpmDaemonAdapter epmDaemon,
            IAmmSubscriptionControl ammSubscriptionControl) {
        super(stateMachine, startStopRequestHandler);
        mEpmDaemon =
                Objects.requireNonNull(
                        epmDaemon,
                        "DisableEndPoint constructor requires a non null  epmDaemon argument");
        mAmmSubscriptionControl =
                Objects.requireNonNull(
                        ammSubscriptionControl,
                        "DisableEndPoint constructor requires a non null "
                                + "ammSubscriptionControl argument");
    }

    @Override
    public void onEnter() {
        mEpmDaemon.stopUpdate();
        mEpmDaemon.stopHealthCheck();
        mEpmDaemon.stopDiagRead();
        mAmmSubscriptionControl.unsubscribeAmmListener();
        mEpmDaemon.disconnect();
        mEpmDaemon.disableEndpoint();

        transitionTo(Suspend.class);
    }

    @Override
    public void onUsbDisconnected() {
        // there is no need to handle usb disconnection here, so suppress
        // unwanted call by definition of an empty method
    }

    @Override
    public void onAppStop() {}
}
