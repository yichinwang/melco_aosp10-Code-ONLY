/**
 * @file      VehicleCpuComManager.java
 * @brief     This class interacts with CpuComService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Jayadev
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


/**
 * @breif This class interacts with CpuComService.
 */
public class VehicleCpuComManager implements IVehicleCpuComManager {
    /**
     * Member variable to store static instance of VehicleCpuComManager.
     */
    private static final VehicleCpuComManager VEHICLE_CPUCOM_MANAGER = new VehicleCpuComManager();

    /**
     * Member Variable to hold the value of HEXA Decimal.
     */
    private static final String HEXES = "0123456789ABCDEF";

    /**
     * Constant to hold the message CpuComManager.getInstance is null.
     */
    private static final String CPU_COM_MANAGER_INSTANCE_NULL = "CpuComManager.getInstance is null";

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member to hold the listeners of ICpuComBinderReceiver.
     */
    private ArrayList<ICpuComBinderReceiver> mCpuComBinderListener = new ArrayList<>();

    /**
     * Default constructor
     */
    private VehicleCpuComManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);

    }

    /**
     * @brief Method to get instance of VehicleCpuComManager class.
     * @return VehicleCpuComManager: Instance of VehicleCpuComManager class.
     */
    public static VehicleCpuComManager getInstance() {
        return VEHICLE_CPUCOM_MANAGER;
    }

    /**
     * @brief Method to add register to CpuComBinder receive event.
     * @param cpuComBinderReceiver : Instance of ICpuComBinderReceiver.
     */
    @Override
    public void registerCpuComBinderListener(ICpuComBinderReceiver cpuComBinderReceiver) {
        entryLog();
        mCpuComBinderListener.add(cpuComBinderReceiver);
        exitLog();
    }

    /**
     * @brief Method to send command to CpuComService.
     * @param cmd : Cpu command.
     */
    @Override
    public void sendCommand(CpuCommand cmd) {
        entryLog();
        try {
            if ((! SystemSettingManager.getInstance().isOnAppStopReceived())
                    && CpuComManager.getInstance() != null) {
                if (cmd != null) {
                    CpuComManager.getInstance().sendCmd(cmd);

                    if (cmd.cmd == VCpuCommands.CMD_TIME_DATE
                            && cmd.subCmd == VCpuCommands.SUBCMD_OUTSIDE_RTC_SET_REQUEST) {

                        SystemSettingManager.getInstance().setRtcRequestSent(true);
                        mLoggerInstance.info(SystemSettingServiceLogId
                                .SSS_CPUCOM_MANAGER_SEND_COMMAND_RTCREQUEST_SET_TRUE);
                    }

                    log(Log.INFO, SystemSettingServiceConstant.TAG, "cmd.cmd : "
                            + Integer.toHexString(cmd.cmd) + " cmd.subCmd : " + Integer.toHexString(cmd
                            .subCmd) + " cmd.data : " + Arrays.toString(cmd.data));

                    mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_SEND_COMMAND,
                            new Integer[]{cmd.cmd, cmd.subCmd});
                } else {
                    mLoggerInstance.warn(SystemSettingServiceLogId.INVALID_CPU_SEND_COMMAND);
                }
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.CPUCOM_MANAGER_SEND_INSTANCE_NULL,
                        new Integer[]{cmd.cmd, cmd.subCmd});
            }
        } catch (IllegalStateException exception) {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_SEND_COMMAND_BINDER_NOT_SET,
                    exception.getMessage());
        } catch (NullPointerException exception) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_SEND_COMMAND_BINDER_NOT_SET,
                    exception.getMessage());
        }
        exitLog();
    }



    /**
     * @brief Method to print the cpu command.
     * @param raw : Data byte array.
     */
    public static String byteArrayToHex(byte[] raw) {
        String result = "Data is Empty";
        if (raw != null) {
            final StringBuilder hex = new StringBuilder(2 * raw.length);
            for (final byte b : raw) {
                hex.append(HEXES.charAt((b & 0xF0) >> 4))
                        .append(HEXES.charAt((b & 0x0F)));
            }
            result = hex.toString();
        }
        return result;
    }

    /**
     * @brief Method to subscribe command for CpuComService.
     * @param cmd : Cpu command.
     * @param callback : Instance of Cpu com service listener.
     */
    @Override
    public void subscribe(CpuCommand cmd, ICpuComServiceListener callback) {
        entryLog();
        if (CpuComManager.getInstance() != null) {
            CpuComManager.getInstance().subscribeCB(cmd, callback);
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.CPUCOM_MANAGER_SUBSCRIBE_INSTANCE_NULL);
        }
        exitLog();
    }

    /**
     * @brief Method to subscribe list of command for CpuComService.
     * @param cmdList :  Cpu command.
     * @param callback : Instance of Cpu com service listener.
     */
    @Override
    public void subscribeList(List<CpuCommand> cmdList, ICpuComServiceListener callback) {
        entryLog();
        if (CpuComManager.getInstance() != null) {
            CpuComManager.getInstance().subscribeListCB(cmdList, callback);
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId
                    .CPUCOM_MANAGER_SUBSCRIBE_LIST_INSTANCE_NULL);
        }
        exitLog();
    }


    /**
     * @brief Method to subscribe error listener for CpuComService.
     * @param callback : Instance of Cpu com service error listener.
     */
    @Override
    public void subscribeError(ICpuComServiceErrorListener callback) {
        entryLog();
        if (CpuComManager.getInstance() != null) {
            CpuComManager.getInstance().subscribeErrorCB(callback);
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.CPUCOM_MANAGER_ERROR_INSTANCE_NULL);
        }
        exitLog();
    }

    /**
     * @brief Method to unsubscribe command for CpuComService.
     * @param cmd : Cpu command.
     * @param callback : Instance of Cpu com service listener.
     */
    @Override
    public void unsubscribe(CpuCommand cmd, ICpuComServiceListener callback) {
        entryLog();
        if (CpuComManager.getInstance() != null) {
            CpuComManager.getInstance().unsubscribeCB(cmd, callback);
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.CPUCOM_MANAGER_UNSUBSCRIBE_INSTANCE_NULL);
        }
        exitLog();
    }

    /**
     * @brief Method to set binder of CpuComService.
     * @param service : Binder instance of CpuComService.
     */
    @Override
    public void setCpuComBinder(IBinder service) {
        entryLog();
        if (service != null) {
            CpuComManager.setBinder(service);
            mLoggerInstance.warn(SystemSettingServiceLogId.SET_CPUCOM_BINDER_INSTANCE_NULL);
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.CPUCOM_NULL_BINDER_RECEIVED);
        }

        //notify other managers that CpucomManager binder is set
        notifyCpuComServiceBinderListener();
        exitLog();
    }

    /**
     * @brief Method to notify other class that CpucomManager binder is set
     */
    private void notifyCpuComServiceBinderListener() {
        entryLog();
        mLoggerInstance.warn(SystemSettingServiceLogId.CPUCOM_LISTENER_SIZE,
                mCpuComBinderListener.size());
        for (int index = 0; index < mCpuComBinderListener.size(); index++) {
            mCpuComBinderListener.get(index).onCpuComServiceBinderReceived();
        }

        SystemSettingManager.getInstance().onCpuComServiceBinderReceived();
        exitLog();
    }
}
