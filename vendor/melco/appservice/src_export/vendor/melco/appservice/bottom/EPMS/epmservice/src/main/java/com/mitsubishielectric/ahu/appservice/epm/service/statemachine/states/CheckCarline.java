/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.AbstractEpmsState;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.vc.IVehicleDataProvider;
import java.util.Objects;

public final class CheckCarline extends AbstractEpmsState {
    private static final String VEHICLE_MODEL_GC_STRING = "G.Cherokee";
    private static final String VEHICLE_MODEL_DT_STRING = "DT";
    private static final Byte VEHICLE_DT_YEAR = 25;
    private final IVehicleDataProvider mVehicleDataProvider;

    public CheckCarline(
            IEpmsStateMachine stateMachine,
            IStartStopRequestHandler startStopRequestHandler,
            IVehicleDataProvider provider) {
        super(stateMachine, startStopRequestHandler);
        mVehicleDataProvider =
                Objects.requireNonNull(
                        provider, "CheckCarline constructor requires a non null provider argument");
    }

    @Override
    public void onEnter() {
        if (isValidVehicle()) {
            transitionTo(ConnectToVps.class);
        } else {
            transitionTo(InvalidCarline.class);
        }
    }

    private boolean isValidVehicle() {
        final String vehicleModel = mVehicleDataProvider.getVehicleModel();
        if (VEHICLE_MODEL_GC_STRING.equals(vehicleModel)) {
            return true;
        } else if (VEHICLE_MODEL_DT_STRING.equals(vehicleModel)) {
            final Byte vehicleYear = mVehicleDataProvider.getVehicleYear();
            return vehicleYear >= VEHICLE_DT_YEAR;
        }
        return false;
    }
}
