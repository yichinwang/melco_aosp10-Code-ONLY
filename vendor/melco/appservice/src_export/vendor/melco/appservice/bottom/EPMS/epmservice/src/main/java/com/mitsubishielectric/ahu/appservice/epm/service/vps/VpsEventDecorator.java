package com.mitsubishielectric.ahu.appservice.epm.service.vps;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IVpsEventListener;
import java.util.Objects;

public class VpsEventDecorator implements IVpsEventListener {
    private final IVpsEventListener mVpsEventListener;
    private final IVehiclePowerService mVehiclePowerService;

    public VpsEventDecorator(
            IVpsEventListener vpsEventListener, IVehiclePowerService vehiclePowerService) {
        mVpsEventListener =
                Objects.requireNonNull(
                        vpsEventListener,
                        "EPMS. VpsEventDecorator constructor requires a non null "
                                + "vpsEventListener argument");
        mVehiclePowerService =
                Objects.requireNonNull(
                        vehiclePowerService,
                        "EPMS. VpsEventDecorator constructor requires a non null "
                                + "vehiclePowerService argument");
    }

    @Override
    public void onAppRestart() {
        mVpsEventListener.onAppRestart();
        mVehiclePowerService.notifyRestartComplete();
    }

    @Override
    public void onAppResume() {
        mVpsEventListener.onAppResume();
        mVehiclePowerService.notifyResumeComplete();
    }

    @Override
    public void onAppStart() {
        mVpsEventListener.onAppStart();
        mVehiclePowerService.notifyStartComplete();
    }

    @Override
    public void onAppStop() {
        mVpsEventListener.onAppStop();
        mVehiclePowerService.notifyStopComplete();
    }
}
