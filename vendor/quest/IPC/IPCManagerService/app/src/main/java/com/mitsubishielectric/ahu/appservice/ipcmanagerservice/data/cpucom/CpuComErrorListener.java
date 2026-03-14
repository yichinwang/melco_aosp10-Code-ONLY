/**
 * @file      CpuComErrorListener.java
 * @brief     This class inherits the functionality of CpuCommand class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to provide the listener for the cpu com error listener.
 */
public class CpuComErrorListener extends ICpuComServiceErrorListener.Stub {

    /**
     * @brief Member variable to store instance of Cpu Com Service Error Listener.
     */
    @Override
    public void onError(int i, CpuCommand cpuCommand) throws RemoteException {

        TraceLog.log(Log.INFO, IpcServiceManagerConstants.TAG, cpuCommand.toString());

    }
}
