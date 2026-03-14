/**
 * @file      IpcServiceCpuComManager.java
 * @brief     This class interacts with CpuComService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.processor.MessageProcessor;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicRequestProvider;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.Arrays;
import java.util.List;


/**
 * @breif This class interacts with CpuComService.
 */
public class IpcServiceCpuComManager {

    /**
     * Member variable to store static instance of IpcServiceCpuComManager.
     */
    private static IpcServiceCpuComManager sIpcServiceCpuComManager;
    /**
     * Member variable for hexadecimal numbers.
     */
    private static final String HEXES = "0123456789ABCDEF";

    /**
     * Instance of logdog initialization.
     */
    private LogUtility mLogUtility;

    /**
     * instance of Util
     */
    private Util mUtil = Util.getInstance();

    /**
     * @brief IpcServiceCpuComManager default constructor
     */
    private IpcServiceCpuComManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get instance of IpcServiceCpuComManager class.
     * @return IpcServiceCpuComManager: Instance of IpcServiceCpuComManager class.
     */
    public static IpcServiceCpuComManager getInstance() {
        synchronized (IpcServiceCpuComManager.class) {
            if (sIpcServiceCpuComManager == null) {
                sIpcServiceCpuComManager = new IpcServiceCpuComManager();
            }
        }
        return sIpcServiceCpuComManager;
    }

    /**
     * @param cmd : Cpu command.
     * @brief Method to send command to CpuComService.
     */
    public void sendCommand(CpuCommand cmd) {
        entryLog();
        MessageProcessor messageProcessor = Util.getInstance().getMessageProcessorInstance();
        boolean workingStatus = messageProcessor.getWorkingStatus();

        if (CpuComManager.getInstance() != null && cmd != null) {
            Integer[] messageData = new Integer[]{cmd.cmd, cmd.subCmd};
            if (workingStatus || isStartupCmd(cmd) || isComfortEnableCmd(cmd)
                    || (IpcCpuComServiceListener.getInstance()
                    .getNavigationWorkingStatusForCherokee() && isNavigationCmd(cmd))
                    || (isTimeAndDate(cmd)
                    && !messageProcessor.getVcpuCommunicationStopped())) {
                CpuComManager.getInstance().sendCmd(cmd);
                mLogUtility.debug(IpcServiceManagerConstants.CPU_COM_COMMAND_SENDING_MESSAGE_DATA,
                        Arrays.toString(messageData) + ", workingStatus: " + workingStatus);
                mLogUtility.debug(IpcServiceManagerConstants.CPU_COM_SENDING_COMMAND_DATA,
                        byteArrayToHex(cmd.data));
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.INVALID_CPU_COM_SENDING_COMMAND);
            }
        } else {
            mLogUtility.warn(IpcServiceManagerConstants.CPU_COM_INITIALIZATION_ERROR);
        }
        exitLog();
    }

    private boolean isTimeAndDate(CpuCommand cmd) {
        return (cmd.cmd == VCpuCommands.CMD_TELEMATICS_REQUEST
                && cmd.subCmd == VCpuCommands.SUBCMD_TELEMATIC_FD_1);
    }

    /**
     * @param cmd : Cpu command.
     * @return boolean : Is this cmd a startUp command to sent to VCPU.
     * @brief Method to check whether command is to check ignition status CpuComService.
     */
    private boolean isStartupCmd(CpuCommand cmd) {
        return (cmd.cmd == VCpuCommands.CMD_BH_BCM1_STATUS_NOTIFICATION
                && cmd.subCmd == VCpuCommands.SUBCMD_IGN_STATUS_REQUEST_CHEROKEE);
    }

    /**
     * @param cmd : Cpu command.
     * @return boolean : Is this cmd a comfort enable command to sent to VCPU.
     * @brief Method to check whether command is to check comfort enable status CpuComService.
     */
    private boolean isComfortEnableCmd(CpuCommand cmd) {
        return (cmd.cmd == VCpuCommands.CMD_NAVIGATION_FUNC
                && cmd.subCmd == VCpuCommands.SUBCMD_COMFORT_ENABLE_REQ);
    }

    /**
     * @param cmd : Cpu command.
     * @return boolean : Is this cmd a comfort enable command to sent to VCPU.
     * @brief Method to check whether command is Nav Req.
     */
    private boolean isNavigationCmd(CpuCommand cmd) {
        return (cmd.cmd == VCpuCommands.CMD_NAVIGATION_FUNC
                && cmd.subCmd == VCpuCommands.SUBCMD_TELEMATICS_NAVIGATION_REQ_CHEROKEE);
    }

    /**
     * @brief Method to print the cpu command.
     */
    private static String byteArrayToHex(byte[] raw) {
        String dataString;
        if (raw != null) {
            final StringBuilder hex = new StringBuilder(2 * raw.length);
            for (final byte b : raw) {
                hex.append(HEXES.charAt((b & 0xF0) >> 4))
                        .append(HEXES.charAt((b & 0x0F)));
            }
            dataString = hex.toString();
        } else {
            dataString = "Data part is empty";
        }

        return dataString;
    }

    /**
     * @brief Method to subscribe command for CpuComService.
     * @param cmd :      Cpu command.
     * @param callback : Instance of Cpu com service listener.
     */
    public void subscribe(CpuCommand cmd, ICpuComServiceListener callback) {
        entryLog();
        if (CpuComManager.getInstance() != null) {
            CpuComManager.getInstance().subscribeCB(cmd, callback);
        } else {
            mLogUtility.warn(IpcServiceManagerConstants.CPU_COM_INITIALIZATION_ERROR);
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
            mLogUtility.warn(IpcServiceManagerConstants.CPU_COM_INITIALIZATION_ERROR);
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
            mLogUtility.warn(IpcServiceManagerConstants.CPU_COM_INITIALIZATION_ERROR);
        }
        exitLog();
    }

    /**
     * @brief Method to unsubscribe command for CpuComService.
     * @param cmdList :      Cpu command.
     * @param callback : Instance of Cpu com service listener.
     */
    public void unsubscribeList(List<CpuCommand> cmdList, ICpuComServiceListener callback) {
        entryLog();
        if (CpuComManager.getInstance() != null) {
            CpuComManager.getInstance().unsubscribeListCB(cmdList, callback);
        } else {
            mLogUtility.warn(IpcServiceManagerConstants.CPU_COM_INITIALIZATION_ERROR);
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
            mLogUtility.debug(IpcServiceManagerConstants.CPU_COM_CONNECTED_SUCCESSFULLY);
            notifyCpuComServiceBinderReceived();
        } else {
            mLogUtility.warn(IpcServiceManagerConstants.CPU_COM_CONNECTION_FAILED,
                    "CPU_CUM connection failed.");
        }
        exitLog();
    }

    /**
     * @brief Method to notify other class that CpucomManager binder is set
     */
    private void notifyCpuComServiceBinderReceived() {
        entryLog();
        Util.getInstance().getMessageProcessorInstance().onCpuComServiceBinderReceived();
        exitLog();
    }

    /**
     * @brief Interface to get display information from CpuComService.
     */
    public void getDisplayInformation() {
        entryLog();
        //send command to start listening display information change
        sendCommand(TelematicRequestProvider.Builder
                .getDisplayInformationBuilder()
                .setSubCmd(VCpuCommands.SUBCMD_CMD_DISPLAY_INFO_REQ)
                .build());

        exitLog();
    }
}
