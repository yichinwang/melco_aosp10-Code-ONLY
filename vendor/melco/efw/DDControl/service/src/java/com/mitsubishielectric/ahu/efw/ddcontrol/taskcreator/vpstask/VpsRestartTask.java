/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.taskcreator.vpstask;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.ERROR_CALLING_VPM_RESTART_COMPLETE;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.ddcontrol.DdControlService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.Objects;

/** VpsRestartTask creates a task to handle VPS service connected APP_RESTART event */
public final class VpsRestartTask implements Runnable {
    private final VehiclePowerServiceManager mVehiclePowerManager;

    public VpsRestartTask(VehiclePowerServiceManager vehiclePowerServiceManager) {
        mVehiclePowerManager =
                Objects.requireNonNull(
                        vehiclePowerServiceManager,
                        "VpsRestartTask: VehiclePowerServiceManager should be not null");
    }

    @Override
    public void run() {
        try {
            mVehiclePowerManager.restartCompleteEfw(DdControlService.class.getCanonicalName());
        } catch (RemoteException e) {
            MLog.w(DDC_SRV_FUNCTION_ID, ERROR_CALLING_VPM_RESTART_COMPLETE);
        }
    }
}
