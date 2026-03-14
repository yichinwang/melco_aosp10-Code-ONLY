/**
 * @file        VehiclePowerServiceListener.java
 * @brief       VehiclePowerServiceListener is used to receive VPS events.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief VehiclePowerServiceListener class used to receive VPS events.
 */
public class VehiclePowerServiceListener extends IVehiclePowerServiceListener.Stub {

    /**
     * Member variable to keep the vps callback single listener.
     */
    private IVehiclePowerServiceListener mListener;

    /**
     * @brief Default constructor
     */
    public VehiclePowerServiceListener() {
        //Empty constructor
    }

    /**
     * @brief Method to register vps callback listener
     */
    public void registerVpsCallbackListener(IVehiclePowerServiceListener listener) {
        TraceLog.entryLog();
        mListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Application start
     * @throws RemoteException : remote exception
     */
    @Override
    public void onAppStart() throws RemoteException {
        TraceLog.entryLog();
        if (mListener != null) {
            mListener.onAppStart();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Application restart
     * @throws RemoteException : remote exception
     */
    @Override
    public void onAppRestart() throws RemoteException {
        TraceLog.entryLog();
        if (mListener != null) {
            mListener.onAppRestart();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Application stop
     * @throws RemoteException : remote exception
     */
    @Override
    public void onAppStop() throws RemoteException {
        TraceLog.entryLog();
        if (mListener != null) {
            mListener.onAppStop();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Application resume
     * @throws RemoteException : remote exception
     */
    @Override
    public void onAppResume() throws RemoteException {
        TraceLog.entryLog();
        if (mListener != null) {
            mListener.onAppResume();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface used to get VPS events to MediaServiceManager.
     */
    public interface IVehiclePowerServiceListener {
        /**
         * @brief Application start
         */
        void onAppStart() throws RemoteException;

        /**
         * @brief Application restart
         */
        void onAppRestart() throws RemoteException;

        /**
         * @brief Application stop
         */
        void onAppStop() throws RemoteException;

        /**
         * @brief Application resume
         */
        void onAppResume() throws RemoteException;
    }
}
