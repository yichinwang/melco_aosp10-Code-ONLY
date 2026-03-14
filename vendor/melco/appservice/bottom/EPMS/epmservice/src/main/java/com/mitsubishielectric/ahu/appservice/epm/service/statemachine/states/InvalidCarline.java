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

public final class InvalidCarline extends AbstractEpmsState {
    private final IVehiclePowerService mVehiclePowerService;

    public InvalidCarline(
            IEpmsStateMachine stateMachine,
            IStartStopRequestHandler startStopRequestHandler,
            IVehiclePowerService vehiclePowerService) {
        super(stateMachine, startStopRequestHandler);
        mVehiclePowerService =
                Objects.requireNonNull(
                        vehiclePowerService,
                        "InvalidCarline constructor requires a non null vehiclePowerService argument");
    }

    @Override
    public void onEnter() {}

    @Override
    public void onUsbDisconnected() {
        // there is no need to handle usb disconnection here, so suppress
        // unwanted call by definition of an empty method
    }

    @Override
    public void onAppStop() {}
}
