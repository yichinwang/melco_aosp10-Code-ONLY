/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.OLPVPSL_READ_OTA_LOCK_ON;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.storage.IOtaLockConfigProvider;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IOtaLockConfigStateProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class listens to notifications from Vehicle Power Service and calls corresponding functions
 * from OtaLockProcessor.
 */
public final class OtaLockProcessorVpsListener implements IVehiclePowerServiceStateListener {

    private final IOtaLockConfigStateProcessor mOtaLockStateProcessor;
    private final IOtaLockConfigProvider mOtaLockConfigProvider;

    public OtaLockProcessorVpsListener(
            IOtaLockConfigStateProcessor otaLockStateProcessor,
            IOtaLockConfigProvider otaLockConfigProvider) {
        mOtaLockStateProcessor =
                Objects.requireNonNull(
                        otaLockStateProcessor,
                        "ISM: OtaLockProcessorVpsListener: otaLockStateProcessor is null");
        mOtaLockConfigProvider =
                Objects.requireNonNull(
                        otaLockConfigProvider,
                        "ISM: OtaLockProcessorVpsListener: otaLockConfigProvider is null");
    }

    @Override
    public void onAppStart() {
        EOtaLockState state = mOtaLockConfigProvider.loadOtaLockState();
        if (state == EOtaLockState.ON) {
            MLog.i(ISM_FUNCTION_ID, OLPVPSL_READ_OTA_LOCK_ON);
            mOtaLockStateProcessor.onOtaLockConfigProviderNotification(state);
        }
    }

    @Override
    public void onAppRestart() {
        // do nothing
    }

    @Override
    public void onAppStop() {
        // do nothing
    }

    @Override
    public void onAppResume() {
        // do nothing
    }
}
