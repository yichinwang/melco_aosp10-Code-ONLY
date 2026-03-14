/**
 * @file        PhoneCallStateListener.java
 * @brief       PhoneCallStateListener is used to receive Phone call state events.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Chandrima K P
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IPhoneCallStateListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class PhoneCallStateListener extends IPhoneCallStateListener.Stub {

    /**
     * Member variable to keep PhoneCallState Listener object.
     */
    private IPhoneCallStateListener mListener;

    /**
     * @brief Default constructor
     */
    public PhoneCallStateListener() {
        //Empty Constructor
    }

    /**
     * @brief Method to register PhonecallState callback listener.
     * @param listener : PhoneCallState listener.
     */
    public void register(IPhoneCallStateListener listener) {
        TraceLog.entryLog();
        mListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when phone call state is changed
     * @param ePhoneCallState : EPhoneCallState
     * @throws RemoteException : remote exception.
     */
    @Override
    public void onPhoneCallStateChanged(EPhoneCallState ePhoneCallState) throws RemoteException {
        TraceLog.entryLog();
        if (mListener != null) {
            mListener.onPhoneCallStateChanged(ePhoneCallState);
        }
        TraceLog.exitLog();
    }

    /**
     * This interface is used to get PhonecallState change events to SiriusxmInfotainmentStateManager.
     */
    public interface IPhoneCallStateListener {

        /**
         * @brief Method invoked when system state is changed
         * @param ePhoneCallState : EPhoneCallState
         */
        void onPhoneCallStateChanged(EPhoneCallState ePhoneCallState);
    }
}
