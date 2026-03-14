/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ICVL_IGNITION_CYCLE_NUMBER;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonstatus.IBootDaemonStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ignition.IIgnitionCounter;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EScreenProgress;
import java.util.Objects;

/**
 * This class listens to notifications from Vehicle Power Service and calls corresponding functions
 * from IIgnitionCounter.
 */
public final class IgnitionControlVpsListener
        implements IVehiclePowerServiceStateListener, IBootDaemonStatusProcessorListener {

    private final IIgnitionCounter mIIgnitionCounter;

    public IgnitionControlVpsListener(IIgnitionCounter inIIgnitionCounter) {
        mIIgnitionCounter =
                Objects.requireNonNull(
                        inIIgnitionCounter,
                        "ISM: IgnitionControlVpsListener: inIIgnitionCounter is null");
    }

    @Override
    public void onAppStart() {
        MLog.i(
                ISM_FUNCTION_ID,
                ICVL_IGNITION_CYCLE_NUMBER,
                Integer.toString(mIIgnitionCounter.getIgnitionNumber()));
    }

    @Override
    public void onAppRestart() {
        MLog.i(
                ISM_FUNCTION_ID,
                ICVL_IGNITION_CYCLE_NUMBER,
                Integer.toString(mIIgnitionCounter.getIgnitionNumber()));
    }

    @Override
    public void onAppStop() {
        mIIgnitionCounter.onIgnition();
    }

    @Override
    public void onAppResume() {
        MLog.i(
                ISM_FUNCTION_ID,
                ICVL_IGNITION_CYCLE_NUMBER,
                Integer.toString(mIIgnitionCounter.getIgnitionNumber()));
    }

    @Override
    public void bootDaemonFinished(EScreenProgress screenProgress) {
        if (screenProgress == EScreenProgress.DISCLAIMER) {
            mIIgnitionCounter.clearIgnitionCounter();
        }
    }
}
