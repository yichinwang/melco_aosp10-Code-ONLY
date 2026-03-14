/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.AbstractEpmsState;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.IVehiclePowerService;
import java.util.Objects;

public final class Suspend extends AbstractEpmsState {
    private final IVehiclePowerService mVehiclePowerService;

    public Suspend(
            IEpmsStateMachine stateMachine,
            IStartStopRequestHandler startStopRequestHandler,
            IVehiclePowerService vehiclePowerService) {
        super(stateMachine, startStopRequestHandler);
        mVehiclePowerService =
                Objects.requireNonNull(
                        vehiclePowerService,
                        "ConnectToVps requires a non null vehiclePowerService argument ");
    }

    private void toNextState() {
        if (getContext().getSubscribedToEns()) {
            transitionTo(WaitForUsbConnected.class);
        } else {
            transitionTo(StartupFailed.class);
        }
    }

    @Override
    public void onAppResume() {
        toNextState();
    }

    @Override
    public void onAppRestart() {
        toNextState();
    }

    @Override
    public void onUsbDisconnected() {
        // there is no need to handle usb disconnection here, so suppress
        // unwanted call by definition of an empty method
    }

    @Override
    public void onAppStop() {}
}
