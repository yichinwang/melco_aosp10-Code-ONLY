/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_CCSEL_ON_ERROR;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * This class implements ICpuComServiceErrorListener which used for notification about CpuCom send
 * errors
 */
public final class CpuComServiceErrorListener extends ICpuComServiceErrorListener.Stub {

    /**
     * This method should be invoked when some errors occurred on CpuCom during send CpuCom command
     */
    @Override
    public void onError(int i, CpuCommand cpuCommand) throws RemoteException {
        MLog.w(DDC_SRV_FUNCTION_ID, DDC_CCSEL_ON_ERROR, i, cpuCommand.cmd, cpuCommand.subCmd);
    }
}
