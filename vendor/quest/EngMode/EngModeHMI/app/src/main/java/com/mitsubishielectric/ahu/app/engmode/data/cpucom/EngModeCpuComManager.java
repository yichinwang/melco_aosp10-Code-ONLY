/**
 * @file      EngModeCpuComManager.java
 * @brief     This class interacts with CpuComService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Jayadev
 */

package com.mitsubishielectric.ahu.app.engmode.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.IBinder;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.data.EngModeServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;

/**
 * @breif This class interacts with CpuComService.
 */
public class EngModeCpuComManager implements IEngModeCpuComManager {

    /**
     * Member variable to store static instance of EngModeCpuComManager.
     */
    private static final EngModeCpuComManager VEHICLE_CPUCOM_MANAGER = new EngModeCpuComManager();

    /**
     * Member Variable to hold the value of HEXA Decimal.
     */
    private static final String HEXES = "0123456789ABCDEF";

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief Constructor to initialize the instance
     */
    public EngModeCpuComManager() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to get instance of EngModeCpuComManager class.
     * @return EngModeCpuComManager: Instance of EngModeCpuComManager class.
     */
    public static EngModeCpuComManager getInstance() {
        return VEHICLE_CPUCOM_MANAGER;
    }

    /**
     * @brief Method to send command to CpuComService.
     * @param cmd : Cpu command.
     */
    @Override
    public void sendCommand(CpuCommand cmd) {
        entryLog();
        if (CpuComManager.getInstance() != null) {
            if (cmd != null) {
                CpuComManager.getInstance().sendCmd(cmd);

                Integer[] messageData = new Integer[]{cmd.cmd, cmd.subCmd};
                mLogerInstance.debug(EngModeLogIds.ENG_MODE_VEHICLE_SEND_CMD_SENDING_CMD_SUB_CMD,
                        messageData);
                mLogerInstance.debug(EngModeLogIds.ENG_MODE_VEHICLE_SEND_CMD_SENDING_DATA,
                        byteArrayToHex(cmd.data));

            } else {
                mLogerInstance.warn(EngModeLogIds
                        .ENG_MODE_ENGMODECPUCOM_MANAGER_SEND_COMMAND_CPUCOMMAND_NULL);
            }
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
            mLogerInstance.debug(EngModeLogIds
                            .ENG_MODE_ENGMODECPUCOM_MANAGER_SET_CPUCOMBINDER_BINDER);
        } else {
            mLogerInstance.debug(EngModeLogIds
                            .ENG_MODE_ENGMODECPUCOM_MANAGER_SET_CPUCOMBINDER_BINDER_NULL);
        }

        //notify other managers that CpucomManager binder is set
        notifyCpuComServiceBinderReceived();
        exitLog();
    }

    /**
     * @brief Method to notify other class that CpucomManager binder is set
     */
    private void notifyCpuComServiceBinderReceived() {
        entryLog();
        EngModeServiceManager.getInstance().onCpuComBinderReceived();
        exitLog();
    }
}