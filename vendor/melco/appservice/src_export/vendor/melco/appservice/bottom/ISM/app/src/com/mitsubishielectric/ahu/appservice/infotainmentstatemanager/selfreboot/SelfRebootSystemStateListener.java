/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.selfreboot;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.processor.ISystemStateProcessorListener;
import java.util.Objects;

/**
 * Purpose of this class is to remember system uptime value when system state transits to STANDBY.
 */
public class SelfRebootSystemStateListener implements ISystemStateProcessorListener {
    private final ISelfRebootProcessor mSelfRebootProcessor;

    public SelfRebootSystemStateListener(ISelfRebootProcessor selfRebootProcessor) {
        mSelfRebootProcessor =
                Objects.requireNonNull(selfRebootProcessor, "SelfRebootProcessor is null");
    }

    @Override
    public void onStateChanged(ESystemState systemState) {
        if (systemState == ESystemState.STANDBY) {
            mSelfRebootProcessor.saveUptime();
        }
    }
}
