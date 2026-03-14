/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import com.mitsubishielectric.ahu.appservice.epm.service.ens.IEnsSubscriptionControl;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.AbstractEpmsState;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.IVehiclePowerService;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.IVpsSubscriptionConrol;
import java.util.Objects;

/**
 * ConnectToVps state is responsible for initiate subscription to VPS and handle onAppStart
 * notification from it
 */
public final class ConnectToVps extends AbstractEpmsState {
    private final IEnsSubscriptionControl mEnsSubscriptionControl;
    private final IVpsSubscriptionConrol mVpsSubscriptionConrol;
    private final IVehiclePowerService mVehiclePowerService;

    public ConnectToVps(
            IEpmsStateMachine stateMachine,
            IStartStopRequestHandler startStopRequestHandler,
            IEnsSubscriptionControl ensSubscriptionControl,
            IVpsSubscriptionConrol vpsSubscriptionConrol,
            IVehiclePowerService vehiclePowerService) {
        super(stateMachine, startStopRequestHandler);
        mEnsSubscriptionControl =
                Objects.requireNonNull(
                        ensSubscriptionControl,
                        "ConnectToVps requires a non null ensSubscriptionControl argument ");
        mVpsSubscriptionConrol =
                Objects.requireNonNull(
                        vpsSubscriptionConrol,
                        "ConnectToVps requires a non null vpsSubscriptionControl argument ");
        mVehiclePowerService =
                Objects.requireNonNull(
                        vehiclePowerService,
                        "ConnectToVps requires a non null vehiclePowerService argument ");
    }

    @Override
    public void onEnter() {
        mVpsSubscriptionConrol.subscribeVpsListener();
    }

    @Override
    public void onAppStart() {
        subscribeEnsListener();
    }

    @Override
    public void onAppRestart() {
        subscribeEnsListener();
    }

    @Override
    public void onAppResume() {
        subscribeEnsListener();
    }

    @Override
    public void onAppStop() {
        subscribeEnsListener();
    }

    private void subscribeEnsListener() {
        if (mEnsSubscriptionControl.subscribeEnsListener()) {
            getContext().setSubscribedToEns(true);
            transitionTo(WaitForUsbConnected.class);
        } else {
            transitionTo(StartupFailed.class);
        }
    }
}
