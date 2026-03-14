/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.loadshedwirelesscontrol;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LSWCP_IGNORE_LOAD_SHED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LSWCP_NOTIFY_LOAD_SHED;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.processor.IACallStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.processor.IECallStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ILoadShedNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class notifies Load Shed status change to the listener Notification is disabled during
 * active E-Call/A-Call
 */
public final class LoadShedWirelessControlProcessor
        implements ILoadShedNotificationProcessor,
                IACallStatusProcessorListener,
                IECallStatusProcessorListener {
    private final ILoadShedWirelessControl mWirelessControl;
    private EECallStatus mECallStatus = EECallStatus.OFF;
    private EACallStatus mACallStatus = EACallStatus.OFF;
    private boolean mLoadShedState;

    public LoadShedWirelessControlProcessor(ILoadShedWirelessControl wirelessControl) {
        mWirelessControl =
                Objects.requireNonNull(
                        wirelessControl,
                        "ISM. "
                                + "LoadShedWirelessControlProcessor. ILoadShedWirelessControl is null");
    }

    @Override
    public synchronized void onACallStatusChanged(EACallStatus status) {
        mACallStatus = status;
    }

    @Override
    public synchronized void onECallStatusChanged(EECallStatus status) {
        mECallStatus = status;
    }

    @Override
    public synchronized void onLoadShedNotification(boolean loadShedState) {
        if (callIsActive()) {
            if (mLoadShedState) {
                MLog.i(ISM_FUNCTION_ID, LSWCP_IGNORE_LOAD_SHED);
                onLoadShedStateChanged(false);
            }
        } else {
            if (mLoadShedState != loadShedState) {
                onLoadShedStateChanged(loadShedState);
            }
        }
    }

    private boolean callIsActive() {
        return (mECallStatus == EECallStatus.LEGISLATIVE_ON
                || mECallStatus == EECallStatus.PRIVATE_ON
                || mACallStatus == EACallStatus.ON);
    }

    private void onLoadShedStateChanged(boolean state) {
        MLog.i(ISM_FUNCTION_ID, LSWCP_NOTIFY_LOAD_SHED, Boolean.toString(state));
        mWirelessControl.onLoadShedStateChanged(state);
        mLoadShedState = state;
    }
}
