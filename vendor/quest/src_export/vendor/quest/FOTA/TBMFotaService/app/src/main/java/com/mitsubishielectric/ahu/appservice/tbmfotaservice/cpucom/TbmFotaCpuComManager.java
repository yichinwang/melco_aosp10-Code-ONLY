/**
 * @file      TbmFotaCpuComManager.java
 * @brief     This class interacts with CpuComService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Sreejith S
 */

package com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.tbmfotaservice.command.TbmUpdateStatusNotification;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.command.TbmUpdateStatusRequest;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceLogId;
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
public class TbmFotaCpuComManager implements ITbmFotaCpuComManager {

    /**
     * Static variable for TAG constant.
     */
    private static String sTAG = "TBM_FOTA_CPU_COM_MANGER";
    /**
     * Constant variable for position zero.
     */
    private static int sPositionZero = 0;

    /**
     * Member variable to store static instance of VehicleCpuComManager.
     */
    private static TbmFotaCpuComManager sTbmFotaCpuComManager;

    /**
     * Member Variable to hold the value of HEXA Decimal.
     */
    private static final String HEXES = "0123456789ABCDEF";

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member to hold the instance of IFotaCpuComServiceListener.
     */
    private ITbmFotaCpuComServiceListener mTbmFotaCpuComServiceListener;

    /**
     *  Member variable to store instance of Cpu Com Service Listener.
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
                log(Log.WARN, sTAG, "Received : command: "
                        + Integer.toHexString(command) + " subCommand:"
                        + Integer.toHexString(subCommand) + " data:"
                        + Arrays.toString(data));

                mLoggerInstance.debug(TbmFotaServiceLogId.TBMFOTA_SERVICE_CPUCOMSERVICE_CMD_SCMD,
                        "command " + Integer.toHexString(command)
                                + "subCommand " + Integer.toHexString(subCommand));
                mLoggerInstance.debug(TbmFotaServiceLogId.TBMFOTA_SERVICE_CPUCOMSERVICE_CMD_SCMD_DATA,
                        byteArrayToHex(data));

                if (command == TbmFotaCpuCommands.CMD_TBM_UPDATE_STATUS_REQUEST) {
                    switch (subCommand) {
                        case TbmFotaCpuCommands.SUBCMD_TBM_UPDATE_STATUS_REQUEST:
                            break;
                        case TbmFotaCpuCommands.SUBCMD_TBM_FOTA_UPDATE_STATUS_REQUEST_RESULT:
                            if (mTbmFotaCpuComServiceListener != null) {
                                mTbmFotaCpuComServiceListener.notifyTbmData(data[sPositionZero]);
                            } else {
                                TraceLog.log(sTAG, "mTbmFotaCpuComServiceListener is null");
                                mLoggerInstance.debug(TbmFotaServiceLogId.TBM_STATUS_CHANGE_LISTENER_IS_NULL);
                            }
                            break;
                        default:
                            mLoggerInstance.debug(TbmFotaServiceLogId.TBMFOTA_SERVICE_INVALID_CMD_SUBCMD,
                                    "command " + command + "subCommand " + subCommand);
                            break;
                    }
                }
            } else {
                mLoggerInstance.debug(TbmFotaServiceLogId.TBMFOTA_SERVICE_ON_RECEIVED_DATA_NULL,
                        "command " + command + "subCommand " + subCommand);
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
     * @params itbmFotaCpuComServiceListener interfce object of ITbmFotaCpuComServiceListener
     */
    private TbmFotaCpuComManager(ITbmFotaCpuComServiceListener itbmFotaCpuComServiceListener) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_SRV_FUNCTION_ID);
        this.mTbmFotaCpuComServiceListener = itbmFotaCpuComServiceListener;
        mLoggerInstance.info(TbmFotaServiceLogId.TBM_FOTA_CPU_COM_MANAGER_INSTANCE_CREATED);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get instance of VehicleCpuComManager class.
     * @return VehicleCpuComManager: Instance of VehicleCpuComManager class.
     */
    public static TbmFotaCpuComManager getInstance(ITbmFotaCpuComServiceListener itbmFotaCpuComServiceListener) {
        TraceLog.entryLog();
        if (sTbmFotaCpuComManager == null) {
            synchronized (TbmFotaCpuComManager.class) {
                sTbmFotaCpuComManager = new TbmFotaCpuComManager(itbmFotaCpuComServiceListener);
            }
        } else {
            TraceLog.log(Log.INFO, TbmFotaServiceConstants.TAG_TBM_FOTA_SERVICE,
                    "TbmFotaCpuComManager instance is not null");
        }
        TraceLog.exitLog();
        return sTbmFotaCpuComManager;
    }

    /**
     * @brief Method to print the cpu command.
     * @param raw : Data byte array.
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
     * @brief Method to subscribe command for CpuComService.
     * @param cmd : Cpu command.
     * @param callback : Instance of Cpu com service listener.
     */
    private void subscribe(CpuCommand cmd, ICpuComServiceListener callback) {
        TraceLog.entryLog();
        TraceLog.log(sTAG, "subscribe called");
        if (CpuComManager.getInstance() != null) {
            CpuComManager.getInstance().subscribeCB(cmd, callback);
        } else {
            mLoggerInstance.warn(TbmFotaServiceLogId.CPUCOM_MANAGER_SUBSCRIBE_INSTANCE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe error listener for CpuComService.
     * @param callback : Instance of Cpu com service error listener.
     */
    private void subscribeError(ICpuComServiceErrorListener callback) {
        TraceLog.entryLog();
        TraceLog.log(sTAG, "subscribeError called");
        if (CpuComManager.getInstance() != null) {
            CpuComManager.getInstance().subscribeErrorCB(callback);
        } else {
            mLoggerInstance.warn(TbmFotaServiceLogId.CPUCOM_MANAGER_ERROR_INSTANCE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unsubscribe command for CpuComService.
     * @param cmd : Cpu command.
     * @param callback : Instance of Cpu com service listener.
     */
    private void unsubscribe(CpuCommand cmd, ICpuComServiceListener callback) {
        TraceLog.entryLog();
        if (CpuComManager.getInstance() != null) {
            CpuComManager.getInstance().unsubscribeCB(cmd, callback);
        } else {
            mLoggerInstance.warn(TbmFotaServiceLogId.CPUCOM_MANAGER_UNSUBSCRIBE_INSTANCE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set binder of CpuComService.
     * @param service : Binder instance of CpuComService.
     */
    @Override
    public void setCpuComBinder(IBinder service) {
        TraceLog.entryLog();
        TraceLog.log(sTAG, "setCpuComBinder called");
        if (service != null) {
            CpuComManager.setBinder(service);
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_SET_CPUCOM_SERVICE_BINDER_INSTANCE);

            subscribe(new TbmUpdateStatusNotification(), mCpuComServiceListener);
            subscribeError(mCpuComServiceErrorListener);
        } else {
            mLoggerInstance.warn(TbmFotaServiceLogId.CPUCOM_NULL_BINDER_RECEIVED);
        }
        TraceLog.exitLog();
    }

    /**
     * This method will be used for sending TBMUpdate request command to VCPU.
     */
    public void initialRequest() {
        TraceLog.entryLog();
        TraceLog.log(sTAG, "initialRequest called");
        mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_INITIAL_STATUS_REQUEST,
                "command 40" + "subCommand 07");
        sendCommand(new TbmUpdateStatusRequest());
        TraceLog.exitLog();
    }

    @Override
    public void sendCommand(CpuCommand cmd) {
        TraceLog.entryLog();
        if (CpuComManager.getInstance() != null) {
            if (cmd != null) {
                CpuComManager.getInstance().sendCmd(cmd);
                mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_SEND_COMMAND,
                        "command " + Integer.toHexString(cmd.cmd) + "subCommand "
                                + Integer.toHexString(cmd.subCmd));
                mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_CPUCOM_SENDCMD_DATA,
                        byteArrayToHex(cmd.data));
            } else {
                mLoggerInstance.warn(TbmFotaServiceLogId.INVALID_CPU_SEND_COMMAND);
            }
        } else {
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_CPUCOM_MANAGER_SEND_INSTANCE_NULL);
        }
        TraceLog.exitLog();
    }

}
