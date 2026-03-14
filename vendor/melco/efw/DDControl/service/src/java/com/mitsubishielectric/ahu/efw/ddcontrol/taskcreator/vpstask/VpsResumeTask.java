/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.taskcreator.vpstask;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.ERROR_CALLING_VPM_RESUME_COMPLETE;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.ddcontrol.DdControlService;
import com.mitsubishielectric.ahu.efw.ddcontrol.JudgmentDisableInterface;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.Objects;

/** VpsResumeTask creates a task to handle VPS service connected APP_RESUME event */
public final class VpsResumeTask implements Runnable {
    private final VehiclePowerServiceManager mVehiclePowerManager;
    private final JudgmentDisableInterface mJudgmentDisabler;

    public VpsResumeTask(
            VehiclePowerServiceManager vehiclePowerServiceManager,
            JudgmentDisableInterface judgmentDisableInterface) {
        mVehiclePowerManager =
                Objects.requireNonNull(
                        vehiclePowerServiceManager,
                        "VpsResumeTask: vehiclePowerServiceManager should be not null");
        mJudgmentDisabler =
                Objects.requireNonNull(
                        judgmentDisableInterface,
                        "VpsResumeTask: judgmentDisableInterface should be not null");
    }

    @Override
    public void run() {
        mJudgmentDisabler.toggleDisable(false);
        try {
            mVehiclePowerManager.resumeCompleteEfw(DdControlService.class.getCanonicalName());
        } catch (RemoteException e) {
            MLog.w(DDC_SRV_FUNCTION_ID, ERROR_CALLING_VPM_RESUME_COMPLETE);
        }
    }
}
