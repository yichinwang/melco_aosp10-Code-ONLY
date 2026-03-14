/**
 * @file      CanSignalCpuComManager.java
 * @brief     This class interacts with CpuComService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Jeena Paulson
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.cansignal.cpucom;

import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.cansignal.ICanSignalListener;
import com.mitsubishielectric.ahu.appservice.phoneservice.cansignal.command.CanSignalUpdateNotification;
import com.mitsubishielectric.ahu.appservice.phoneservice.cansignal.constants.CanSignalServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;

/**
 * @brief This class interacts with CpuComService.
 */
public class CanSignalCpuComManager implements ICanSignalCpuComManager, ICanSignalListener {

    /**
     * Member variable to store static instance of CpuComManager.
     */
    private static CanSignalCpuComManager sCanSignalCpuComManager;

    /**
     * Variable contains reference of LogUtility.
     */
    private static LogUtility sLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * @brief Constructor for CanSignalCpuComManager.
     **/
    private CanSignalCpuComManager() {
        //Empty Constructor to avoid Sonarqube code smells.
    }

    /**
     * @brief Method to get instance of CanSignalCpuComManager class.
     * @return CanSignalCpuComManager: Instance of CanSignalCpuComManager class.
     */
    public static synchronized CanSignalCpuComManager getInstance() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "CanSignalCpuComManager getInstance");
        sLoggerInstance.info(PhoneServiceLogIds.CANSIGNAL_CPU_MANAGER);
        if (sCanSignalCpuComManager == null) {
            sLoggerInstance.info(PhoneServiceLogIds.CANSIGNAL_CPU_MANAGER_NULL);
            sCanSignalCpuComManager = new CanSignalCpuComManager();

        }
        TraceLog.exitLog();
        return sCanSignalCpuComManager;
    }

    /**
     * @brief Method to set binder of CpuComService.
     * @param service : Binder instance of CpuComService.
     */
    @Override
    public void setCpuComBinder(IBinder service) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "setCpuComBinder called");
        if (service != null) {
            CpuComManager.setBinder(service);
            sLoggerInstance.info(PhoneServiceLogIds.CANSIGNAL_SERVICE_SET_CPUCOM_SERVICE_BINDER_INSTANCE);
        } else {
            sLoggerInstance.info(PhoneServiceLogIds.CPUCOM_NULL_BINDER_RECEIVED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send command to vcpu.
     * @param cmd : CpuCommand instance to be sent to vcpu.
     */
    @Override
    public void sendCommand(CpuCommand cmd) {
        TraceLog.entryLog();
        sLoggerInstance.info(PhoneServiceLogIds.CANSIGNAL_SERVICE_SET_CPUCOM_SERVICE_BINDER_INSTANCE);
        CpuComManager cpuComManager = CpuComManager.getInstance();
        if (cpuComManager != null && cmd != null) {
            cpuComManager.sendCmd(cmd);
            TraceLog.log(Log.INFO, CanSignalServiceConstants.TAG_CAN_SIGNAL_SERVICE, "cmd.cmd : "
                    + Integer.toHexString(cmd.cmd) + " cmd.subCmd : " + Integer.toHexString(cmd
                    .subCmd) + " cmd.data : " + Arrays.toString(cmd.data));
            sLoggerInstance.info(PhoneServiceLogIds.CANSIGNALCPU_SENDCMND, Integer.toHexString(cmd.cmd));
        } else {
            StringBuilder builder = new StringBuilder();
            builder.append("cpuComManager null: ").append(cpuComManager == null);
            builder.append(",cmd null: ").append(cmd == null);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, builder.toString());
            sLoggerInstance.info(PhoneServiceLogIds.CPUCOM_MGR_NULL_RECEIVED, builder.toString());
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Function to process CANsignal which will be sent to VCPU
     * @param callState : call state
     * @param vrState : vr state
     */
    @Override
    public void onCanSignalStateReceived(int callState, int vrState) {
        sLoggerInstance.info(PhoneServiceLogIds.CPUCOM_ONCANSIGNALSTATE_RECEIVED);
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "call state in CanSignalCpuComManager" + callState);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "VR state in CanSignalCpuComManager" + vrState);
        sLoggerInstance.info(PhoneServiceLogIds.CPUCOM_ONCANSIGNALSTATE_CALL, callState);
        sLoggerInstance.info(PhoneServiceLogIds.CPUCOM_ONCANSIGNALSTATE_VR, vrState);
        sendCommand(new CanSignalUpdateNotification(callState, vrState));
        TraceLog.exitLog();
    }
}
