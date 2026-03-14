/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRearCameraDisplayStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.RCSP_REAR_CAMERA_STATE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class is responsible for notifying listeners about Rear Camera state change
 */
public final class RearCameraStatusProcessor extends IRearCameraDisplayStateListener.Stub {
    private final List<IRearCameraStatusProcessorListener> mListeners;
    private ERearCameraDisplayState mState = ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED;

    public RearCameraStatusProcessor(List<IRearCameraStatusProcessorListener> listeners) {
        Objects.requireNonNull(listeners,"TBM. RearCameraStatusProcessor. "
                + " list of listeners is null");
        if (listeners.contains(null)) {
            throw new IllegalArgumentException("TBM. RearCameraStatusProcessor. "
                    + " list of listeners contains null");
        }
        mListeners = new ArrayList<>(listeners);
    }

    @Override
    public void onRearCameraDisplayStateChanged(ERearCameraDisplayState state)
            throws RemoteException {
        if (mState != state) {
            MLog.i(TBM_FUNCTION_ID, RCSP_REAR_CAMERA_STATE_CHANGED, state.toString());
            mState = state;
            for (IRearCameraStatusProcessorListener listener : mListeners) {
                listener.onRearCameraStatusChanged(state);
            }
        }
    }
}
