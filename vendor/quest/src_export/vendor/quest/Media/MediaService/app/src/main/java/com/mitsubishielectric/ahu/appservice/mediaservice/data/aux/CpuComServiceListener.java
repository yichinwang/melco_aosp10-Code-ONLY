/**
 * @file            CpuComServiceListener.java
 * @brief           This class handles the callback of ICpuComServiceListener class.
 * @copyright       COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *                  ALL RIGHTS RESERVED
 * @author          Syamlal
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.aux;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief CpuComServiceListener class used to receive CpuComService events.
 */
public class CpuComServiceListener extends ICpuComServiceListener.Stub {

    /**
     * Member variable to keep the CpuComService callback single listener.
     */
    private ICpuComServiceListener mListener;

    /**
     * @brief Default constructor
     */
    public CpuComServiceListener() {
        //Empty constructor
    }

    /**
     * @brief Method to register vps callback listener
     * @param listener : cpu com listener
     */
    public void register(ICpuComServiceListener listener) {
        TraceLog.entryLog();
        mListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Callback from CpuComService
     * @param cpuCommand : cpu com command
     */
    @Override
    public void onReceiveCmd(CpuCommand cpuCommand) throws RemoteException {
        TraceLog.entryLog();
        if (mListener != null) {
            mListener.onReceiveCmd(cpuCommand);
        }
    }

    /**
     * @brief This interface used to define CpuComService callbacks
     */
    public interface ICpuComServiceListener {
        /**
         * @brief Callback from CpuComService
         * @param cpuCommand : cpu com command
         */
        void onReceiveCmd(CpuCommand cpuCommand) throws RemoteException;
    }
}
