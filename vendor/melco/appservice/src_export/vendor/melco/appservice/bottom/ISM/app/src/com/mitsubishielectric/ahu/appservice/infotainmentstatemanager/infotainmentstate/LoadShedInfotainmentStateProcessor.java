/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LSISP_REMOVE_LOAD_SHED_STATE;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IVehiclePowerServiceStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * LoadShedInfotainmentStateProcessor class serve to remove {@link EISState#LoadShed} from active
 * states in case of {@link IVehiclePowerServiceStateListener#onAppStop()}
 *
 * <p>WARNING: This class have to be added after {@link
 * com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IsmLockProcessorVpsListener}
 * in {@link IVehiclePowerServiceStateListener} process list for zero chance when we remove {@link
 * EISState#LoadShed} no one can add this state again.
 */
public final class LoadShedInfotainmentStateProcessor implements IVehiclePowerServiceStateListener {
    IInfotainmentStateVcpuInputUpdater mInfotainmentStateControl;

    public LoadShedInfotainmentStateProcessor(
            IInfotainmentStateVcpuInputUpdater iInfotainmentStateControl) {
        mInfotainmentStateControl =
                Objects.requireNonNull(
                        iInfotainmentStateControl,
                        "LoadShedInfotainmentStateProcessor(): IInfotainmentStateControl is NULL.");
    }

    @Override
    public void onAppStart() {
        // do nothing
    }

    @Override
    public void onAppRestart() {
        // do nothing
    }

    @Override
    public void onAppStop() {
        MLog.i(ISM_FUNCTION_ID, LSISP_REMOVE_LOAD_SHED_STATE);

        mInfotainmentStateControl.deactivateState(EISState.LoadShed);
    }

    @Override
    public void onAppResume() {
        // do nothing
    }
}
