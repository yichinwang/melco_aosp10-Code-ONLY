/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.OLSS_WRITE_OTA_LOCK;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.storage.IOtaLockConfigProvider;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** Saves OTA lock state to config on OTA lock status changed */
public class OtaLockStateSaver implements IOtaLockStateProcessorListener {
    private final IOtaLockConfigProvider mOtaLockConfigProvider;

    public OtaLockStateSaver(IOtaLockConfigProvider otaLockConfigProvider) {
        mOtaLockConfigProvider =
                Objects.requireNonNull(
                        otaLockConfigProvider, "OtaLockStateSaver: otaLockConfigProvider is null");
    }

    @Override
    public void onOtaLockStateChanged(EOtaLockState state) {
        mOtaLockConfigProvider.saveOtaLockState(state);
        MLog.i(ISM_FUNCTION_ID, OLSS_WRITE_OTA_LOCK, state.toString());
    }
}
