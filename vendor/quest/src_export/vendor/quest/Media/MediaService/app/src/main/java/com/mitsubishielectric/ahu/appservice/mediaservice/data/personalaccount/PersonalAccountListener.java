/**
 * @file        PersonalAccountListener.java
 * @brief       PersonalAccountListener is used to receive VPS events.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief PersonalAccountListener class used to notify  Personal account change events to MediaServiceManager.
 */
public class PersonalAccountListener extends IPersonalAccountListener.Stub {

    /**
     * Member variable to send data from personal account change events to MediaServiceManager.
     */
    private IPersonalAccountListener mListener;

    /**
     * @brief Default constructor
     */
    public PersonalAccountListener() {
        //Empty constructor
    }

    /**
     * @brief Method to register PA callback listener
     * @param listener : PA listener
     */
    public void register(IPersonalAccountListener listener) {
        TraceLog.entryLog();
        mListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Function which will be invoked when there is a account switched
     * @param updateStatus : Variable to indicate the status of update.
     */
    @Override
    public void notifyPersonalAccountChange(int updateStatus) throws RemoteException {
        TraceLog.entryLog();
        if (mListener != null) {
            mListener.notifyPersonalAccountChange(updateStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface used to notify Personal account change events to MediaServiceManager.
     */
    public interface IPersonalAccountListener {
        /**
         * @brief Function which will be invoked when there is a account switched
         * @param updateStatus : Variable to indicate the status of update.
         */
        void notifyPersonalAccountChange(int updateStatus);
    }
}
