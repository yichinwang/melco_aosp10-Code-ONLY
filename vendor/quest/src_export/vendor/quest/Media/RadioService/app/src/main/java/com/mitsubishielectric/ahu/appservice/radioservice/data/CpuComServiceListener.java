/**
 * @file            CpuComServiceListener.java
 * @brief           This class handles the callback of ICpuComServiceListener class.
 * @copyright       COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *                  ALL RIGHTS RESERVED
 * @author          Althaf Ahammed
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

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
     * @param listener : cpu com listener
     * @brief Method to register vps callback listener
     */
    public void register(ICpuComServiceListener listener) {
        TraceLog.entryLog();
        mListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @param cpuCommand : cpu com command
     * @brief Callback from CpuComService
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
         * @param cpuCommand : cpu com command
         * @brief Callback from CpuComService
         */
        void onReceiveCmd(CpuCommand cpuCommand) throws RemoteException;
    }
}
