/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.selfreboot.ISelfRebootProcessor;
import java.util.Objects;

/**
 * This class listens to notifications from Vehicle Power Service and calls corresponding functions
 * from SelfRebootProcessor.
 */
public final class SelfRebootProcessorVpsListener implements IVehiclePowerServiceStateListener {

    private final ISelfRebootProcessor mISelfRebootProcessor;

    public SelfRebootProcessorVpsListener(ISelfRebootProcessor inISelfRebootProcessor) {
        mISelfRebootProcessor =
                Objects.requireNonNull(
                        inISelfRebootProcessor,
                        "ISM: SelfRebootProcessorVpsListener: inISelfRebootProcessor is null");
    }

    @Override
    public void onAppStart() {}

    @Override
    public void onAppRestart() {}

    @Override
    public void onAppStop() {
        mISelfRebootProcessor.checkSelfReboot();
    }

    @Override
    public void onAppResume() {
        mISelfRebootProcessor.checkSelfReboot();
    }
}
