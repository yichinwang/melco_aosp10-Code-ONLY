/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.cpucom;

import android.os.Looper;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.CpuNotificationTask;
import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EVpsState;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static com.mitsubishielectric.ahu.appservice.ota.common.cpucom.VcpuInfoManager.ENGINEERING_MODE_REQUEST_TASK;
import static com.mitsubishielectric.ahu.appservice.ota.common.vin.VINResolver.VIN_REQUEST_TASK;

public class CpuComHelper {
    private final String TAG = getClass().getSimpleName();

    // When timeout below is equal or more than 5 seconds it leads to ANR and service process
    // termination by ActivityManager when there was no response from VCPU side and CpuComHelper
    // is used on main thread.
    // See more: https://developer.android.com/reference/android/content/BroadcastReceiver
    private final int OPERATION_TIMEOUT_SECS_ON_MAIN_THREAD = 1;
    private final int OPERATION_TIMEOUT_SECS_ON_NOT_MAIN_THREAD = 60;
    // we have 5 seconds fraame, so left 2 seconds spare
    private final int TOTAL_OPERATION_TIMEOUT_MSECS_ON_MAIN_THREAD = 3000;

    public CpuComHelper() {}

    public CpuCommand createCpuCommand(int command, int subCommand) {
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = command;
        cpuCommand.subCmd = subCommand;

        return cpuCommand;
    }

    private boolean runningOnMainThread() {
        return Looper.getMainLooper().getThread() == Thread.currentThread();
    }

    private int getOperationTimeoutSecs() {
        return runningOnMainThread() ? OPERATION_TIMEOUT_SECS_ON_MAIN_THREAD
                                     : OPERATION_TIMEOUT_SECS_ON_NOT_MAIN_THREAD;
    }

    private int getOperationTimeoutMSecs() {
        return getOperationTimeoutSecs() * 1000;
    }

    /**
     *  Return <code>true</code> if:
     * 1) Running on main thread AND executionTimeMsec is less than TOTAL_OPERATION_TIMEOUT_MSECS_ON_MAIN_THREAD
     * 2) Not running on main thread
     *
     * Return <code>false</code> otherwise

     * @param executionTimeMsec <code>true</code> current time execution of task execution in msec
     */
    private boolean canContinueExecution(int executionTimeMsec) {
        return !(executionTimeMsec > TOTAL_OPERATION_TIMEOUT_MSECS_ON_MAIN_THREAD && runningOnMainThread());
    }

    private boolean isSystemGoingToShutdown() {
        try {
            VehiclePowerServiceManager vehiclePowerServiceManager = VehiclePowerServiceManager.getInstance();
            if (vehiclePowerServiceManager.getNotifiedEvent().equals(EVpsState.APP_STOP)) {
                return true;
            }
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "CpuComHelper: Failed " +
                    "to get Notified event from VehiclePowerServiceManager:" + e.getMessage());
        } catch (Exception e) {
            CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "CpuComHelper: Failed " +
                    "to get Notified event from VehiclePowerServiceManager:" + e.getMessage());
        }
        return false;
    }

    // Try to run CpuNotificationTask up to retryCount times with retryDelay interval.
    // Return response command buffer or null if reply command
    // doesnt contain data buffer
    public CpuCommand doWithRetry(CpuNotificationTask taskOrigin, String taskName, int retryCount, long retryDelay)
            throws CpuComException {
        CpuNotificationTask tempTask = taskOrigin;
        int executionTimeMsec = 0;
        do {
            if ((ENGINEERING_MODE_REQUEST_TASK.equals(taskName) || VIN_REQUEST_TASK.equals(taskName))
                    && isSystemGoingToShutdown()) {
                CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "CpuComHelper: " +
                        "APP_STOP event received, " + taskName + " skipped");
                continue;
            }
            try {
                if (tempTask.get(getOperationTimeoutSecs(), TimeUnit.SECONDS)) {
                    return tempTask.getResponseCommand();
                }
                executionTimeMsec += getOperationTimeoutMSecs();

                tempTask = new CpuNotificationTask(taskOrigin);
                CommonLog.w(LibOtaCommonLog.LogID.VU_DO_TASK_ERROR_IS, taskName);
            } catch (InterruptedException e) {
                CommonLog.w(LibOtaCommonLog.LogID.VU_DO_TASK_INTERRUPT_IS, taskName);
                Thread.currentThread().interrupt();
            } catch (TimeoutException e) {
                CommonLog.w(LibOtaCommonLog.LogID.VU_DO_TASK_TIMEOUT_IS, taskName);
            }

            if (retryCount > 0) {
                try {
                    executionTimeMsec += retryDelay;
                    if (!canContinueExecution(executionTimeMsec)) {
                        CommonLog.w(LibOtaCommonLog.LogID.VU_DO_TASK_EXEC_TIMEOUT, executionTimeMsec);
                        break;
                    }
                    Thread.sleep(retryDelay);
                } catch (InterruptedException e) {
                    CommonLog.w(LibOtaCommonLog.LogID.VU_DO_TASK_INTERRUPT_IS, taskName);
                    Thread.currentThread().interrupt();
                }
            }
        } while (retryCount-- > 0);

        throw new CpuComException("Failed to execute command " + taskName);
    }
}
