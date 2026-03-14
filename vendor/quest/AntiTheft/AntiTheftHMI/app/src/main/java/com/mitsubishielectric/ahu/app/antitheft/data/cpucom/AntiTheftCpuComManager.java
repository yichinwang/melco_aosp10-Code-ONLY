/**
 * @file AntiTheftCpuComManager.java
 * @brief This class interacts with CpuComService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Praveen
 */

package com.mitsubishielectric.ahu.app.antitheft.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.IBinder;

import com.mitsubishielectric.ahu.app.antitheft.common.AntiTheftLogIds;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;


/**
 * @breif This class interacts with CpuComService.
 */
public class AntiTheftCpuComManager {
    /**
     * Member variable to store static instance of AntiTheftCpuComManager.
     */
    private static final AntiTheftCpuComManager ANTITHEFT_CPUCOM_MANAGER
            = new AntiTheftCpuComManager();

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
    private AntiTheftCpuComManager() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ANTI_THEFT_HMI_ID);
    }

    /**
     * @brief Method to get instance of AntiTheftCpuComManager class.
     * @return AntiTheftCpuComManager: Instance of AntiTheftCpuComManager class.
     */
    public static AntiTheftCpuComManager getInstance() {
        return ANTITHEFT_CPUCOM_MANAGER;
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

                mLogerInstance.debug(AntiTheftLogIds.ANTITHEFTCPUCOMMANAGER_SENDCOMMAND,
                        "Command : " + cmd.cmd);
                mLogerInstance.debug(AntiTheftLogIds.ANTITHEFTCPUCOMMANAGER_SENDCOMMAND_SUBCOMMAND,
                        "SubCommand : " + cmd.subCmd);
            } else {
                mLogerInstance.debug(AntiTheftLogIds.ANTITHEFTCPUCOMMANAGER_SENDCOMMAND_INVALID_CPUCOMMAND);
            }
        } else {
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFTCPUCOMMANAGER_CPUCOMMANAGER_GETINSTANCE,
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
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFTCPUCOMMANAGER_SUBSCRIBE_CPUCOMMANAGER,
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
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFTCPUCOMMANAGER_SUBSCRIBELIST_CPUCOMMANAGER,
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
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFTCPUCOMMANAGER_SUBSCRIBEERROR,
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
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFTCPUCOMMANAGER_UNSUBSCRIBE,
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
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFTCPUCOMMANAGER_SETCPUCOMBINDER_CPUCOMSERVICEBINDER,
                    "CpuComService binder is set");

            //notify other managers that CpucomManager binder is set
            notifyCpuComServiceBinderReceived();
        } else {
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFTCPUCOMMANAGER_SETCPUCOMBINDER_CPUCOMSERVICEBINDER_NULL,
                    "Null binder received for CpuComService");
        }
        exitLog();
    }

    /**
     * @brief Method to notify other class that CpucomManager binder is set
     */
    private void notifyCpuComServiceBinderReceived() {
        entryLog();
        AntiTheftManager mAntiTheftManager = AntiTheftManager.getInstance();
        mAntiTheftManager.onCpuComServiceBinderReceived();
        exitLog();
    }
}
