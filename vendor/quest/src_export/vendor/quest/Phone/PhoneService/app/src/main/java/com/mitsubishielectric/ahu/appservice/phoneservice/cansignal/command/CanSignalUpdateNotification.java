/**
 * @file      CanSignalUpdateNotification.java
 * @brief     This class inherits AbstractCommand class for generating
 *            CAN(CALL/VR) Signal update request commands
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Jeena Paulson
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.cansignal.command;

import android.os.Parcel;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.cansignal.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.phoneservice.cansignal.cpucom.CanSignalCpuCommands;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class used for sending CAN signal (CALL/VR) UpdateStatus notification actions to VCPU.
 */

public class CanSignalUpdateNotification extends AbstractCommand {

    /**
     * Variable contains reference of LogUtility.
     */
    private static LogUtility sLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * @brief Constructor method of class CanSignalUpdateNotification with Parcel parameter.
     * @param in : Parcel type
     */
    protected CanSignalUpdateNotification(Parcel in) {
        super(in);
    }

    /**
     * Constructor method of class CanSignalUpdateNotification with int parameter.
     * @param updateActionCall - Update Action  CALL type.
     * @param updateActionVr - Update Action VR type
     */
    public CanSignalUpdateNotification(int updateActionCall, int updateActionVr) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "CMD_CAN_UPDATE_STATUS_REQUEST" + CanSignalCpuCommands.CMD_CAN_UPDATE_STATUS_REQUEST);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "SUBCMD_CAN_UPDATE_REQUEST" +  CanSignalCpuCommands.SUBCMD_CAN_UPDATE_REQUEST);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "updateActionCall" + updateActionCall
                        + "updateActionVR" + updateActionVr);
        sLoggerInstance.info(PhoneServiceLogIds.CPUCOM_CAN_CALL_ACTION_UPDATE_NOTIFICATION, updateActionCall);
        sLoggerInstance.info(PhoneServiceLogIds.CPUCOM_CAN_VR_ACTION_UPDATE_NOTIFICATION, updateActionVr);
        super.setCmd(CanSignalCpuCommands.CMD_CAN_UPDATE_STATUS_REQUEST);
        super.setSubCmd(CanSignalCpuCommands.SUBCMD_CAN_UPDATE_REQUEST);
        super.setData(new byte[]{(byte) updateActionCall, (byte) updateActionVr});

        TraceLog.exitLog();
    }
}
