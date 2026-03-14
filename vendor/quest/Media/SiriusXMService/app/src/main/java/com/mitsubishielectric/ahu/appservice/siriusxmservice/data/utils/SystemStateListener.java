/**
 * @file        SystemStateListener.java
 * @brief       SystemStateListener is used to receive System state events.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Chandrima K P
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class SystemStateListener extends ISystemStateListener.Stub {

    /**
     * Member variable to keep SystemState Listener object.
     */
    private ISystemStateListener mListener;

    /**
     * @brief Default constructor
     */
    public SystemStateListener() {
        //Empty Constructor
    }

    /**
     * @brief Method to register SystemState callback listener.
     * @param listener : SystemState listener.
     */
    public void register(ISystemStateListener listener) {
        TraceLog.entryLog();
        mListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when system state is changed
     * @param eSystemState : ESystemState
     * @throws RemoteException : remote exception.
     */
    @Override
    public void onSystemStateChange(ESystemState eSystemState) throws RemoteException {
        if (mListener != null) {
            mListener.onSystemStateChange(eSystemState);
        }
    }

    /**
     * This interface is used to get SystemState change events to SiriusxmInfotainmentStateManager.
     */
    public interface ISystemStateListener {

        /**
         * @brief Method invoked when system state is changed
         * @param eSystemState : ESystemState
         */
        void onSystemStateChange(ESystemState eSystemState);
    }
}
