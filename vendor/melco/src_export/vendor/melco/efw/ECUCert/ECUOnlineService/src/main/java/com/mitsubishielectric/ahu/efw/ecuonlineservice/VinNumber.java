/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.ACQUIRED_VIN;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.CAN_NOT_GET_CPU_BINDER;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.CPU_CMD_EMPTY;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.ECU_ONLINE_SERVICE_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.GET_VIN_NUMBER_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.GET_VIN_NUMBER_FINISHED_WAITING;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.GET_VIN_NUMBER_START_WAITING;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.CPU_COM_SERVICE;

import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.nio.charset.StandardCharsets;

public class VinNumber implements IVinNumber {
    private static final int waitServiceConnectionMs = 30000;
    private static final int vinLength = 17;
    private static final int vinCpuCommand = 0x85;
    private static final int vinCpuSubCommand = 0x0a;
    private static final int vinCpuSubCommandResponse = 0x8a;

    private CpuCommand mCpuCommand;
    private String mVin = null;

    synchronized void setVin(byte[] vin) {
        mVin = new String(vin, StandardCharsets.UTF_8);
        MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, ACQUIRED_VIN, mVin);
        notifyAll();
    }

    private ICpuComServiceListener mListener =
            new ICpuComServiceListener.Stub() {
                @Override
                public void onReceiveCmd(final CpuCommand cpuCommand) {
                    byte[] vin = new byte[vinLength];
                    System.arraycopy(cpuCommand.data, 0, vin, 0, vinLength);
                    setVin(vin);
                }
            };

    synchronized boolean initCpuComServiceConnection() {
        IBinder cpuBinder = ExtSrvManager.getInstance().getService(CPU_COM_SERVICE);
        boolean retVal = false;
        if (cpuBinder != null) {
            CpuComManager.setBinder(cpuBinder);

            mCpuCommand = new CpuCommand();
            mCpuCommand.cmd = vinCpuCommand;
            mCpuCommand.subCmd = vinCpuSubCommandResponse;
            CpuComManager.getInstance().subscribeCB(mCpuCommand, mListener);
            mCpuCommand.subCmd = vinCpuSubCommand;

            retVal = true;
        } else {
            MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, CAN_NOT_GET_CPU_BINDER);
        }
        return retVal;
    }

    @Override
    public synchronized String getVinNumber() {
        if (mVin == null) {
            if (mCpuCommand != null) {
                CpuComManager.getInstance().sendCmd(mCpuCommand);
                MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, GET_VIN_NUMBER_START_WAITING);
                try {
                    wait(waitServiceConnectionMs);
                } catch (InterruptedException e) {
                    MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, GET_VIN_NUMBER_EXCEPTION, e.toString());
                    /* Restore interrupted state... */
                    Thread.currentThread().interrupt();
                }
                MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, GET_VIN_NUMBER_FINISHED_WAITING);
            } else {
                MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, CPU_CMD_EMPTY);
            }
        }
        return mVin;
    }
}
