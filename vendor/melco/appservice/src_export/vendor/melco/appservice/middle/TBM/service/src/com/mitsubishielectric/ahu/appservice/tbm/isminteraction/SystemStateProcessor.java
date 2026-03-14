/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.List;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SYSSP_SYSTEM_STATE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class is client of ISM System state subscription. Also performs internal subscription for system state notifications
 */
public final class SystemStateProcessor extends ISystemStateListener.Stub {
    private final List<ISystemStateProcessorListener> mListeners;

    public SystemStateProcessor(List<ISystemStateProcessorListener> listeners) {
        mListeners = Objects.requireNonNull(listeners, "TBM. SystemStateProcessor listeners" +
                " list parameter is null");
        if (listeners.contains(null)) {
            throw new IllegalArgumentException("TBM. SystemStateProcessor list of listeners" +
                    " contains null");
        }
    }

    @Override
    public void onSystemStateChange(ESystemState eSystemState) {
        MLog.i(TBM_FUNCTION_ID, SYSSP_SYSTEM_STATE_CHANGED, eSystemState.toString());
        for(ISystemStateProcessorListener listener : mListeners) {
            listener.onSystemStateChanged(eSystemState);
        }
    }
}
