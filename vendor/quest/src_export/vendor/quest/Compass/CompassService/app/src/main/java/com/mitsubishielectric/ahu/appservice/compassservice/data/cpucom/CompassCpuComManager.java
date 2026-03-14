/**
 * @file CompassCpuComManager.java
 * @brief This class interacts with CpuComService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Mounika
 */

package com.mitsubishielectric.ahu.appservice.compassservice.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;

/**
 * @breif This class interacts with CpuComService.
 */
public class CompassCpuComManager {

    /**
     * Member variable to store static instance of CompassCpuComManager.
     */
    private static final CompassCpuComManager COMPASS_CPUCOM_MANAGER
            = new CompassCpuComManager();

    /**
     * variable to represent hexa decimal string
     */
    private static final String HEXES = "0123456789ABCDEF";


    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief Constructor to initialize the instance
     */
    private CompassCpuComManager() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ANTI_THEFT_HMI_ID);
    }

    /**
     * @brief Method to get instance of CompassCpuComManager class.
     * @return CompassCpuComManager: Instance of CompassCpuComManager class.
     */
    public static CompassCpuComManager getInstance() {
        return COMPASS_CPUCOM_MANAGER;
    }

    /**
     * @brief Method to send command to CpuComService.
     * @param cmd : Cpu command.
     */
    public void sendCommand(CpuCommand cmd) {
        entryLog();
        if (CpuComManager.getInstance() != null) {
            if (cmd != null) {
                CpuComManager.getInstance().sendCmd(cmd);

                mLogerInstance.debug(CompassServiceLogIds.COMPASSCPUCOMMANAGER_SENDCOMMAND,
                        "Command : " + cmd.cmd);
                mLogerInstance.debug(CompassServiceLogIds.COMPASSCPUCOMMANAGER_SENDCOMMAND_SUBCOMMAND,
                        "SubCommand : " + cmd.subCmd);
            } else {
                mLogerInstance.debug(CompassServiceLogIds.COMPASSCPUCOMMANAGER_SENDCOMMAND_INVALID_CPUCOMMAND);
            }
        } else {
            mLogerInstance.debug(CompassServiceLogIds.COMPASSCPUCOMMANAGER_CPUCOMMANAGER_GETINSTANCE,
                    "sendCommand() CpuComManager.getInstance() is null");
        }
        exitLog();
    }

    /**
     * @brief Method to convert Byte Array to Hex
     * @param raw : array of Byte
     * @return String : hex strings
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
     * @param cmd :  Cpu command.
     * @param callback : Instance of Cpu com service listener.
     */
    public void subscribe(CpuCommand cmd, ICpuComServiceListener callback) {
        entryLog();
        if (CpuComManager.getInstance() != null) {
            CpuComManager.getInstance().subscribeCB(cmd, callback);
        } else {
            mLogerInstance.debug(CompassServiceLogIds.COMPASSCPUCOMMANAGER_SUBSCRIBE_CPUCOMMANAGER,
                    "subscribe() CpuComManager.getInstance() is null");
        }
        exitLog();
    }

    /**
     * @brief Method to subscribe list of command for CpuComService.
     * @param cmdList :  Cpu command.
     * @param callback : Instance of Cpu com service listener.
     */
    public void subscribeList(List<CpuCommand> cmdList, ICpuComServiceListener callback) {
        entryLog();
        if (CpuComManager.getInstance() != null) {
            CpuComManager.getInstance().subscribeListCB(cmdList, callback);
        } else {
            mLogerInstance.debug(CompassServiceLogIds.COMPASSCPUCOMMANAGER_SUBSCRIBELIST_CPUCOMMANAGER,
                    "subscribeList() CpuComManager.getInstance() is null");
        }
        exitLog();
    }


    /**
     * @brief Method to subscribe error listener for CpuComService.
     * @param callback : Instance of Cpu com service error listener.
     */
    public void subscribeError(ICpuComServiceErrorListener callback) {
        entryLog();
        if (CpuComManager.getInstance() != null) {
            CpuComManager.getInstance().subscribeErrorCB(callback);
        } else {
            mLogerInstance.debug(CompassServiceLogIds.COMPASSCPUCOMMANAGER_SUBSCRIBEERROR,
                    "subscribeError() CpuComManager.getInstance() is null");
        }
        exitLog();
    }

    /**
     * @brief Method to unsubscribe command for CpuComService.
     * @param cmd :      Cpu command.
     * @param callback : Instance of Cpu com service listener.
     */
    public void unsubscribe(CpuCommand cmd, ICpuComServiceListener callback) {
        entryLog();
        if (CpuComManager.getInstance() != null) {
            CpuComManager.getInstance().unsubscribeCB(cmd, callback);
        } else {
            mLogerInstance.debug(CompassServiceLogIds.COMPASSCPUCOMMANAGER_UNSUBSCRIBE,
                    "unsubscribe() CpuComManager.getInstance() is null");
        }
        exitLog();
    }

    /**
     * @brief Method to set binder of CpuComService.
     * @param service : Binder instance of CpuComService.
     */
    public void setCpuComBinder(IBinder service) {
        entryLog();
        if (service != null) {
            CpuComManager.setBinder(service);
            mLogerInstance.debug(CompassServiceLogIds.COMPASSCPUCOMMANAGER_SETCPUCOMBINDER_CPUCOMSERVICEBINDER,
                    "CpuComService binder is set");
            //notify other managers that CpucomManager binder is set
            notifyCpuComServiceBinderReceived();
        } else {
            mLogerInstance.debug(CompassServiceLogIds.COMPASSCPUCOMMANAGER_SETCPUCOMBINDER_CPUCOMSERVICEBINDER_NULL,
                    "Null binder received for CpuComService");
        }
        exitLog();
    }

    /**
     * @brief Method to notify other class that CpucomManager binder is set
     */
    private void notifyCpuComServiceBinderReceived() {
        entryLog();
        CompassCpuManager compassCpuManager = CompassCpuManager.getInstance();
        compassCpuManager.onCpuComServiceBinderReceived();
        exitLog();
    }
}
