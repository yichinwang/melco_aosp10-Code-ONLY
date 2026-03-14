/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.taskcreator.vpstask;

import com.mitsubishielectric.ahu.efw.ddcontrol.JudgmentDisableInterface;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.Objects;

/** VpsTaskCreator creates a task to handle VPS service connected event */
public final class VpsTaskCreator implements IVpsTaskCreator {
    private final VehiclePowerServiceManager mVehiclePowerManager;
    private final JudgmentDisableInterface mJudgmentDisabler;

    public VpsTaskCreator(
            VehiclePowerServiceManager vehiclePowerManager,
            JudgmentDisableInterface judgmentDisableInterface) {
        mVehiclePowerManager =
                Objects.requireNonNull(
                        vehiclePowerManager,
                        "VpsTaskCreator constructor requires a non null vehiclePowerManager");
        mJudgmentDisabler =
                Objects.requireNonNull(
                        judgmentDisableInterface,
                        "VpsTaskCreator constructor requires a non null judgmentDisableInterface");
    }

    @Override
    public Runnable create(EVpsEvent event) {
        Runnable task;
        if (event == EVpsEvent.APP_RESUME) {
            task = new VpsResumeTask(mVehiclePowerManager, mJudgmentDisabler);
        } else if (event == EVpsEvent.APP_STOP) {
            task = new VpsStopTask(mVehiclePowerManager);
        } else if (event == EVpsEvent.APP_RESTART) {
            task = new VpsRestartTask(mVehiclePowerManager);
        } else if (event == EVpsEvent.APP_START) {
            task = new VpsStartTask(mVehiclePowerManager, mJudgmentDisabler);
        } else {
            throw new IllegalArgumentException("Wrong Vps Event");
        }
        return task;
    }
}
