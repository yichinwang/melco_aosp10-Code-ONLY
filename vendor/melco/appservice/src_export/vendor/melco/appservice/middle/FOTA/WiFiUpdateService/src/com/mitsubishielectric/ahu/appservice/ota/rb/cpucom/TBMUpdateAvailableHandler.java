package com.mitsubishielectric.ahu.appservice.ota.rb.cpucom;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

public class TBMUpdateAvailableHandler extends ICpuComServiceListener.Stub {

    private static final int CMD = 0x40;
    private static final int NOTIFICATION_SUBCMD = 0x83;
    private static final int STATUS_POSITION = 6;
    private static int UPDATE_AVAILABLE = 0x1;
    private ITBMUpdateAvailableListener mListener;

    public TBMUpdateAvailableHandler(ITBMUpdateAvailableListener listener) {
        mListener = listener;
        IBinder cpucomBinder = ExtSrvManager.getInstance().getService(Const.CPU_COM_SERVICE);
        CpuComManager.setBinder(cpucomBinder);
        CpuComManager cpuComManager = CpuComManager.getInstance();
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = CMD;
        cpuCommand.subCmd = NOTIFICATION_SUBCMD;
        cpuComManager.subscribeCB(cpuCommand, this);
    }

    @Override
    public void onReceiveCmd(CpuCommand cpuCommand) throws RemoteException {
        if ((cpuCommand.cmd == CMD) && (cpuCommand.subCmd == NOTIFICATION_SUBCMD)) {
            if ((cpuCommand.data.length > STATUS_POSITION) && (cpuCommand.data[STATUS_POSITION] == UPDATE_AVAILABLE)) {
                mListener.onUpdateAvailable();
            }
        }
    }

}
