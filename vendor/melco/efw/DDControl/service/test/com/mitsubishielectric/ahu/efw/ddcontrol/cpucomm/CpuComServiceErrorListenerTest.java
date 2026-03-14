/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_CCSEL_ON_ERROR;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest(MLog.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class CpuComServiceErrorListenerTest {
    @Test
    public void onErrorCheckLogWarningTest() throws RemoteException {
        PowerMockito.mockStatic(MLog.class);

        final CpuComServiceErrorListener listener = new CpuComServiceErrorListener();
        final int i = 0;
        final int command = 911;
        final int subcommand = 101;
        final CpuCommand cpuCommand = new CpuCommand(command, subcommand, null);
        listener.onError(i, cpuCommand);

        PowerMockito.verifyStatic(MLog.class);
        MLog.w(DDC_SRV_FUNCTION_ID, DDC_CCSEL_ON_ERROR, i, cpuCommand.cmd, cpuCommand.subCmd);
    }
}
