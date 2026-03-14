/**
 * @file RovFotaCpuComManager.java
 * @brief This class interacts with CpuComService.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom;

import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.command.RovUpdateStatusNotification;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.command.RovUpdateStatusRequest;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.command.door.RovDoorStatusNotification;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.command.door.RovDoorStatusRequest;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.command.tbm.RovTbmStatusFd2Notification;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.command.tbm.RovTbmStatusRequest;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.CpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceLogId;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;


/**
 * @breif This class interacts with CpuComService.
 */
public class RovFotaCpuComManager implements IRovFotaCpuComManager {

    /**
     * Member Variable to hold the value of HEXA Decimal.
     */
    private static final String HEXES = "0123456789ABCDEF";
    /**
     * Static variable for TAG constant.
     */
    private static String sTAG = "TBM_FOTA_CPU_COM_MANGER";
    /**
     * Constant variable for position zero.
     */
    private static int sPositionZero = 0;
    /**
     * Constant variable for position one.
     */
    private static int sPositionOne = 1;
    /**
     * Member variable to store static instance of RovCpuComManager.
     */
    private static RovFotaCpuComManager sRovFotaCpuComManager;
    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member to hold the instance of IFotaCpuComServiceListener.
     */
    private IRovFotaCpuComServiceListener mRovFotaCpuComServiceListener;

    /**
     * Member variable to store instance of Cpu Com Service Listener.
     */
    private ICpuComServiceListener mCpuComServiceListener = new ICpuComServiceListener.Stub() {
        @Override
        public void onReceiveCmd(CpuCommand cpuCommand) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(sTAG, "onReceiveCmd called");
            int command = cpuCommand.cmd;
            int subCommand = cpuCommand.subCmd;
            byte[] data = cpuCommand.data;

            if (data != null) {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "Received : command: "
                                + Integer.toHexString(command) + " subCommand:"
                                + Integer.toHexString(subCommand) + " data:"
                                + Arrays.toString(data));
                mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_CPUCOM_MANAGER_SERVICE_SUBCOMMAND_ONRECEIVE,
                        "Received : command: "
                                + Integer.toHexString(command) + " subCommand:"
                                + Integer.toHexString(subCommand) + " data:"
                                + Arrays.toString(data));
                mLoggerInstance.debug(RovFotaServiceLogId.ROVFOTA_SERVICE_CPUCOMSERVICE_CMD_SCMD,
                        new Integer[]{command, subCommand});
                mLoggerInstance.debug(RovFotaServiceLogId.ROVFOTA_SERVICE_CPUCOMSERVICE_CMD_SCMD_DATA,
                        byteArrayToHex(data));
                if (command == RovFotaCpuCommands.CMD_ROV_UPDATE_STATUS_REQUEST) {
                    switch (subCommand) {
                        case RovFotaCpuCommands.SUBCMD_ROV_UPDATE_STATUS_REQUEST:
                            break;
                        case RovFotaCpuCommands.SUBCMD_ROV_FOTA_UPDATE_STATUS_NOTIFICATION_REQUEST_RESULT:
                            if (mRovFotaCpuComServiceListener != null) {
                                mRovFotaCpuComServiceListener
                                        .notifyRovUpdateStatusData(data[sPositionZero], data[sPositionOne]);
                            } else {
                                mLoggerInstance.info(RovFotaServiceLogId
                                        .ROVFOTA_SERVICE_CPUCOMMANGER_SERVICE_LISTENER_IS_NULL);
                            }
                            break;
                        default:
                            mLoggerInstance.debug(RovFotaServiceLogId
                                            .ROVFOTA_SERVICE_INVALID_CMD_SUBCMD_UPDATE_NOTIFICATION,
                                    new Integer[]{command, subCommand});
                            break;
                    }
                } else if (command == RovFotaCpuCommands.CMD_DOOR_STATUS_REQUEST) {
                    switch (subCommand) {
                        case RovFotaCpuCommands.SUBCMD_DOOR_STATUS_REQUEST:
                            break;
                        case RovFotaCpuCommands.SUBCMD_DOOR_STATUS_NOTIFICATION:
                            if (mRovFotaCpuComServiceListener != null) {
                                mRovFotaCpuComServiceListener
                                        .notifyDoorStatusData(data[sPositionZero], data[sPositionOne]);
                            } else {
                                mLoggerInstance.info(RovFotaServiceLogId
                                        .ROVFOTA_SERVICE_CPUCOMMANGER_SERVICE_LISTENER_IS_NULL);
                            }
                            break;
                        default:
                            mLoggerInstance.debug(RovFotaServiceLogId
                                            .ROVFOTA_SERVICE_INVALID_CMD_SUBCMD_DOOR_NOTIFICATION,
                                    new Integer[]{command, subCommand});
                            break;
                    }
                } else if (command == RovFotaCpuCommands.CMD_TBM_STATUS_REQUEST) {
                    switch (subCommand) {
                        case RovFotaCpuCommands.SUBCMD_TBM_STATUS_SCHEDULE_FD_2_NOTIFICATION:
                            int lTtets = data[21];
                            int signalStrength = data[27];
                            mLoggerInstance.info(RovFotaServiceLogId
                                    .ROVFOTA_SERVICE_CPUCOMMANGER_NOTIFY_TBM_LTE_DATA, lTtets
                                    + "");
                            mLoggerInstance.info(RovFotaServiceLogId
                                    .ROVFOTA_SERVICE_CPUCOMMANGER_NOTIFY_TBM_SIGNAL_DATA, signalStrength
                                    + "");
                            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                    "RovFotaCpuComManager onReceive lTESts: "
                                            + lTtets + " signalStrength:"
                                            + signalStrength);
                            if (mRovFotaCpuComServiceListener != null) {
                                boolean isNetworkAvailable;
                                if (!(lTtets == CpuComServiceConstants.TbmLteStatus.LTE_3G
                                        || lTtets == CpuComServiceConstants.TbmLteStatus.LTE_4G
                                        || lTtets == CpuComServiceConstants.TbmLteStatus.LTE_HPLUS)
                                        || signalStrength == CpuComServiceConstants.TbmSignalStregnth.SIGNAL_NA
                                        || signalStrength == CpuComServiceConstants.TbmSignalStregnth.SIGNAL_0
                                        || signalStrength == CpuComServiceConstants.TbmSignalStregnth.SIGNAL_1) {
                                    isNetworkAvailable = RovFotaServiceConstants.FALSE;
                                } else {
                                    isNetworkAvailable = RovFotaServiceConstants.TRUE;
                                }
                                mRovFotaCpuComServiceListener.notifyConnectionStatusData(isNetworkAvailable);
                            } else {
                                mLoggerInstance.info(RovFotaServiceLogId
                                        .ROVFOTA_SERVICE_CPUCOMMANGER_SERVICE_LISTENER_IS_NULL);
                            }
                            break;
                        case RovFotaCpuCommands.SUBCMD_TBM_STATUS_REQUEST:
                            break;
                        default:
                            mLoggerInstance.debug(RovFotaServiceLogId
                                            .ROVFOTA_SERVICE_INVALID_CMD_SUBCMD_TBM_NOTIFICATION,
                                    new Integer[]{command, subCommand});
                            break;
                    }
                } else {
                    mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_CPUCOM_MANAGER_RECEIVED_COMMAND_NOT_CONSUMED);
                }
            } else {
                mLoggerInstance.debug(RovFotaServiceLogId.ROVFOTA_SERVICE_ON_RECEIVED_DATA_NULL,
                        new Integer[]{command, subCommand});
            }
            TraceLog.exitLog();
        }
    };


    /**
     * Member variable to store instance of Cpu Com Service Error Listener.
     */
    private ICpuComServiceErrorListener mCpuComServiceErrorListener = new
            ICpuComServiceErrorListener.Stub() {
        @Override
        public void onError(int i, CpuCommand cpuCommand) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(sTAG, "onError called");
            TraceLog.exitLog();
        }
    };

    /**
     * @brief constuctor used to set logger instance and tbm cpucom listener
     * @params interfce object of IRovFotaCpuComServiceListener
     */
    private RovFotaCpuComManager(IRovFotaCpuComServiceListener itbmFotaCpuComServiceListener) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "RovFotaCpuComManager");
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID);
        this.mRovFotaCpuComServiceListener = itbmFotaCpuComServiceListener;
        TraceLog.exitLog();
    }

    /**
     * @return RovFotaCpuComManager: Instance of RovFotaCpuComManager class.
     * @brief Method to get instance of RovFotaCpuComManager class.
     */
    public static RovFotaCpuComManager getInstance(IRovFotaCpuComServiceListener itbmFotaCpuComServiceListener) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "RovFotaCpuComManager getInstance");
        if (sRovFotaCpuComManager == null) {
            synchronized (RovFotaCpuComManager.class) {
                sRovFotaCpuComManager = new RovFotaCpuComManager(itbmFotaCpuComServiceListener);
            }
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "RovFotaCpuComManager instance is not null");
        }
        TraceLog.exitLog();
        return sRovFotaCpuComManager;
    }

    /**
     * @param raw : Data byte array.
     * @brief Method to print the cpu command.
     */
    public static String byteArrayToHex(byte[] raw) {
        TraceLog.entryLog();
        String result = "Data is Empty";
        if (raw != null) {
            final StringBuilder hex = new StringBuilder(2 * raw.length);
            for (final byte b : raw) {
                hex.append(HEXES.charAt((b & 0xF0) >> 4))
                        .append(HEXES.charAt((b & 0x0F)));
            }
            result = hex.toString();
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @param text : Hex string
     * @brief Method to convert hex to byte array.
     */
    public static byte[] hexStringToByteArray(String text) {
        byte[] data = null;

        if ((text != null) && (!text.isEmpty())) {
            int len = text.length();
            while ((len % 4) != 0) {
                text = '0' + text;
                len = text.length();
            }
            if (text.length() > 1) {
                data = new byte[len / 2];
                for (int i = 0; i < len; i += 2) {
                    data[i / 2] = (byte) ((Character.digit(text.charAt(i), 16) << 4)
                            + Character.digit(text.charAt(i + 1), 16));
                }
            } else {
                data = new byte[1];
                data[0] = (byte) Character.digit(text.charAt(0), 16);
            }
        }

        return data;
    }

    /**
     * @param cmd      : Cpu command.
     * @param callback : Instance of Cpu com service listener.
     * @brief Method to subscribe command for CpuComService.
     */
    private void subscribe(CpuCommand cmd, ICpuComServiceListener callback) {
        TraceLog.entryLog();
        TraceLog.log(sTAG, "subscribe called");
        if (CpuComManager.getInstance() != null) {
            CpuComManager.getInstance().subscribeCB(cmd, callback);
        } else {
            mLoggerInstance.warn(RovFotaServiceLogId.CPUCOM_MANAGER_SUBSCRIBE_INSTANCE_NULL);
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "cpucom manager subscribe instance null");
        }
        TraceLog.exitLog();
    }

    /**
     * @param callback : Instance of Cpu com service error listener.
     * @brief Method to subscribe error listener for CpuComService.
     */
    private void subscribeError(ICpuComServiceErrorListener callback) {
        TraceLog.entryLog();
        TraceLog.log(sTAG, "subscribeError called");
        if (CpuComManager.getInstance() != null) {
            CpuComManager.getInstance().subscribeErrorCB(callback);
        } else {
            mLoggerInstance.warn(RovFotaServiceLogId.CPUCOM_MANAGER_ERROR_INSTANCE_NULL);
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "cpucom manager error instance null");
        }
        TraceLog.exitLog();
    }

    /**
     * @param cmd      : Cpu command.
     * @param callback : Instance of Cpu com service listener.
     * @brief Method to unsubscribe command for CpuComService.
     */
    private void unsubscribe(CpuCommand cmd, ICpuComServiceListener callback) {
        TraceLog.entryLog();
        if (CpuComManager.getInstance() != null) {
            CpuComManager.getInstance().unsubscribeCB(cmd, callback);
        } else {
            mLoggerInstance.warn(RovFotaServiceLogId.CPUCOM_MANAGER_UNSUBSCRIBE_INSTANCE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @param service : Binder instance of CpuComService.
     * @brief Method to set binder of CpuComService.
     */
    @Override
    public void setCpuComBinder(IBinder service) {
        TraceLog.entryLog();
        TraceLog.log(sTAG, "setCpuComBinder called");
        if (service != null) {
            CpuComManager.setBinder(service);
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_SET_CPUCOM_SERVICE_BINDER_INSTANCE);
            subscribe(new RovUpdateStatusNotification(), mCpuComServiceListener);
            subscribe(new RovDoorStatusNotification(), mCpuComServiceListener);
            subscribe(new RovTbmStatusFd2Notification(), mCpuComServiceListener);
            subscribeError(mCpuComServiceErrorListener);
        } else {
            mLoggerInstance.warn(RovFotaServiceLogId.CPUCOM_NULL_BINDER_RECEIVED);
        }
        TraceLog.exitLog();
    }

    /**
     * Method to send tbm and door status request to CpuComService.
     */
    public void sendTbmAndDoorStatusRequest() {
        TraceLog.entryLog();
        sendCommand(new RovDoorStatusRequest());
        sendCommand(new RovTbmStatusRequest());
        mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_DOOR_TBM_STATUS_REQUEST);
        TraceLog.exitLog();
    }

    /**
     * This method will be used for sending requests command to VCPU.
     */
    public void initialRequest() {
        TraceLog.entryLog();
        TraceLog.log(sTAG, "initialRequest called");
        mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_INITIAL_STATUS_REQUEST);
        sendCommand(new RovUpdateStatusRequest());
        sendCommand(new RovDoorStatusRequest());
        sendCommand(new RovTbmStatusRequest());
        TraceLog.exitLog();
    }

    /**
     * @param cmd : Instance of CpuCommand.
     * @brief Method to send command to VCPU.
     */
    @Override
    public void sendCommand(CpuCommand cmd) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "sendCommand called in RovFotaCpuComManager " + cmd);
        if (CpuComManager.getInstance() != null) {
            if (cmd != null) {
                CpuComManager.getInstance().sendCmd(cmd);
                mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_SEND_COMMAND,
                        "command " + Integer.toHexString(cmd.cmd) + "subCommand "
                                + Integer.toHexString(cmd.subCmd));

                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "command " + Integer.toHexString(cmd.cmd) + "subCommand "
                                + Integer.toHexString(cmd.subCmd));

                mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_CPUCOM_SENDCMD_DATA,
                        byteArrayToHex(cmd.data));
            } else {
                mLoggerInstance.warn(RovFotaServiceLogId.INVALID_CPU_SEND_COMMAND);
            }
        } else {
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_CPUCOM_MANAGER_SEND_INSTANCE_NULL);
        }
        TraceLog.exitLog();
    }

}
