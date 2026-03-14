/**
 * @file        VehiclePowerServiceListener.java
 * @brief       VehiclePowerServiceListener is used to receive VPS events.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Chandrima K P
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class VehiclePowerServiceListener extends IVehiclePowerServiceListener.Stub {

    /**
     * Member variable to keep VehiclePowerService Listener object.
     */
    private IVehiclePowerServiceListener mListener;

    /**
     * @brief Default constructor
     */
    public VehiclePowerServiceListener() {
        //Empty Constructor
    }

    /**
     * @brief Method to register VPS callback listener.
     * @param listener : VPS listener.
     */
    public void register(IVehiclePowerServiceListener listener) {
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
        SiriusxmCommonInfo.getInstance().setAppStartStatus(true);
        if (mListener != null) {
            mListener.onAppStart();
        }
        SiriusxmServiceManager.getInstance().startTenSecTimer();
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
        SiriusxmServiceManager.getInstance().startTenSecTimer();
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
        SiriusxmServiceManager.getInstance().cancelTenSecTimer();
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
        SiriusxmServiceManager.getInstance().startTenSecTimer();
        TraceLog.exitLog();
    }

    /**
     * @brief This interface is used to get VPS events to SiriusxmExtendedServiceManager.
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
