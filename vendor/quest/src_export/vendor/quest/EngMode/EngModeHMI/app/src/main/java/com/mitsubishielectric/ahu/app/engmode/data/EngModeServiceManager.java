/**
 * @file EngModeServiceManager.java
 * @brief EngModeServiceManager class contains the implementation of functionality related to EngModeService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.app.engmode.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.engmode.common.components.Util;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.engmode.data.constant.CpuCommandConstants;
import com.mitsubishielectric.ahu.app.engmode.data.constant.EngModeServiceConstants;
import com.mitsubishielectric.ahu.app.engmode.data.constant.EngModeServiceConstants.EngModeGroup;
import com.mitsubishielectric.ahu.app.engmode.data.constant.EngModeServiceConstants.EngModeReqId;
import com.mitsubishielectric.ahu.app.engmode.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.app.engmode.data.cpucom.BhBcm1StatusGettingRequest;
import com.mitsubishielectric.ahu.app.engmode.data.cpucom.BhBcm1StatusNotification;
import com.mitsubishielectric.ahu.app.engmode.data.cpucom.EngModeCpuComManager;
import com.mitsubishielectric.ahu.app.engmode.data.cpucom.EngModeRequest;
import com.mitsubishielectric.ahu.app.engmode.data.cpucom.EngModeResponse;
import com.mitsubishielectric.ahu.app.engmode.data.cpucom.IEngModeCpuComManager;
import com.mitsubishielectric.ahu.app.engmode.data.cpucom.IgnitionStatusNotification;
import com.mitsubishielectric.ahu.app.engmode.data.ddcontrols.DdControlManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.EngModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.EngModeServiceInterfaceConstants.EngModeKindId;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.IEngModeServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @brief EngModeServiceManager class contains the implementation of functionality related to EngModeService.
 */
public class EngModeServiceManager implements IEngModeServiceManager {

    /**
     * Member variable to store static instance of EngModeServiceManager.
     */
    private static final EngModeServiceManager ENG_MODE_SERVICE_MANAGER = new EngModeServiceManager();


    /**
     * Member variable to store instance of DdControlManager.
     */
    private final DdControlManager mDdControlManager = DdControlManager.getInstance();

    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private final VehicleCfgManager mVehicleCfgManager = VehicleCfgManager.getInstance();
    /**
     * Member variable to store the instance of list of callbacks.
     */
    private final RemoteCallbackList<IEngModeServiceListener> mCallbacks = new
            RemoteCallbackList<>();
    /**
     * Member variable to store instance of IEngModeCpuComManager.
     */
    private IEngModeCpuComManager mEngModeCpuComManager = EngModeCpuComManager.getInstance();

    /**
     * Member variable to hold the instance of EngModeResponseStructure
     */
    private EngModeResponseStructure mEngModeResponse = new EngModeResponseStructure();

    /**
     * Member variable to hold the proxi value of Build Configuration Type
     */
    private VCByte mSerialLogType = new VCByte();

    /**
     * Member variable to hold the proxi value of Build Configuration Type
     */
    private VCByte mCyclicLogType = new VCByte();

    /**
     * Member variable to hold the proxi value of Build Configuration Type
     */
    private VCByte mLogCatType = new VCByte();

    /**
     * Member variable to hold the proxi value of Build Configuration Type
     */
    private VCByte mKmsgType = new VCByte();

    /**
     * Member variable to hold the proxi value of software version.
     */
    private byte[] mVehicleProxy = new byte[255];

    /**
     * Member variable to hold the proxi value of software version.
     */
    private byte[] mSoftwareVersion = new byte[8];

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * instance of Next Data Count
     */
    private int mNextDataCount;

    /**
     * instance of Initial Counter.
     */
    private int mInitialCount = 0;

    /**
     * instance of Initial EcuVoltage.
     */
    private String mInitialEcuVoltage = "0";

    /**
     * Instance of IUtil class.
     */
    private Util mUtil = new Util();


    /**
     * Instance of Handler.
     */
    private final Handler mHandler = new Handler(Looper.getMainLooper());

    /**
     * variable to hold Time out.
     */
    private final Runnable mTimeOutRunnable  = new Runnable() {
        @Override
        public void run() {
            notifyStatus(EngModeKindId.DTC_TIME_OUT, "Time Out error");
            mLogerInstance.debug(EngModeLogIds.ENG_MODE_SERVICE_MANG_DTC_TIME_OUT);
        }
    };


    /**
     *  Member variable to store instance of Cpu Com Service Listener.
     */
    private ICpuComServiceListener mCpuComServiceListener = new ICpuComServiceListener.Stub() {
        @Override
        public void onReceiveCmd(CpuCommand cpuCommand) throws RemoteException {
            TraceLog.entryLog();

            int command = cpuCommand.cmd;
            int subCommand = cpuCommand.subCmd;

            Integer[] messageData = new Integer[]{command, subCommand};
            /*mLogerInstance.debug(EngModeLogIds.ENG_MODE_ICPUCOM_SERVICE_LISTENER_COMMAND_SUBCOMMAND,
                    messageData);
            mLogerInstance.debug(EngModeLogIds.ENG_MODE_ICPUCOM_SERVICE_LISTENER_DATA,
                    byteArrayToHex(cpuCommand.data));*/

            if (command == CpuCommandConstants.CMD_ENG_MODE) {
                if (subCommand == CpuCommandConstants.SUBCMD_ENG_MODE_RESPONSE) {
                    setData(cpuCommand.data);
                } else {
                    mLogerInstance.warn(EngModeLogIds
                                    .ENG_MODE_ICPUCOM_SERVICE_LISTENER_UNHANDLED_CPUCOM_SUBCOMMAND_RECEIVED,
                            subCommand);
                }

            } else if (cpuCommand.cmd == CpuCommandConstants.CMD_SYSTEM_SETTING) {
                if (cpuCommand.subCmd == CpuCommandConstants.SUBCMD_BH_BCM1_STATUS_NOTIFICATION
                        || cpuCommand.subCmd == CpuCommandConstants.SUBCMD_IGN_STATUS_NOTIFICATION) {
                    checkWorkingStatus(cpuCommand.data);
                }
            }  else {
                mLogerInstance.warn(EngModeLogIds
                                .ENG_MODE_ICPUCOM_SERVICE_LISTENER_UNHANDLED_CPUCOM_COMMAND_RECEIVED,
                        command);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to check the Operation Mode
         * @param data : Data byte array of BHBCM1.
         */
        private void checkWorkingStatus(byte[] data) {
            TraceLog.entryLog();
            String vehicleModel = getVehicleModelName();
            int operationModeStatus = 0;
            if (vehicleModel != null) {
                if (vehicleModel.equals(EngModeHmiConstants.VehicleModel.TORO)
                        || vehicleModel.equals(EngModeHmiConstants.VehicleModel.STRADA)) {
                    operationModeStatus = data[EngModeServiceConstants.OPERATION_MODE_STATUS_POSITION];
                } else {
                    operationModeStatus = data[EngModeServiceConstants.IGNITION_STATUS_POSITION];
                }
            }

            mLogerInstance.info(EngModeLogIds
                            .ENG_MODE_SERVICE_MANAGER_IGNITION_STATUS_VEHICLE_MODEL,
                    vehicleModel + " " + operationModeStatus);
            if (mUtil.isPnetArchSupport(vehicleModel)) {
                if (operationModeStatus == EngModeServiceConstants.PowerMode.IGN_LK) {
                    notifyStatus(EngModeKindId.IGNITION_STATUS_OFF, String.valueOf(operationModeStatus));
                }
            } else {
                if (operationModeStatus == EngModeServiceConstants.OperationModeStatus.IGNITION_OFF) {
                    notifyStatus(EngModeKindId.IGNITION_STATUS_OFF, String.valueOf(operationModeStatus));
                }
            }
            TraceLog.exitLog();
        }

    };

    /**
     *  Member variable to store instance of Cpu Com Service error Listener.
     */
    private ICpuComServiceErrorListener mCpuComErrorListener = new ICpuComServiceErrorListener.Stub() {
        @Override
        public void onError(int i, CpuCommand cpuCommand) throws RemoteException {
            int command = cpuCommand.cmd;
            int subCommand = cpuCommand.subCmd;

            Integer[] messageData = new Integer[]{command, subCommand, i};
            mLogerInstance.debug(EngModeLogIds.ENG_MODE_ICPUCOM_SERVICE_LISTENER_ERROR_DATA,
                    messageData);
            if (command == CpuCommandConstants.CMD_ENG_MODE
                    && (subCommand == CpuCommandConstants.SUBCMD_ENG_MODE_RESPONSE)) {
                setError(cpuCommand.data);
            }
        }
    };

    /**
     * @brief Constructor to initialize the instance
     */
    public EngModeServiceManager() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
    }

    /**
     * @return EngModeServiceManager: Instance of EngModeServiceManager class.
     */
    public static EngModeServiceManager getInstance() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return ENG_MODE_SERVICE_MANAGER;
    }

    /**
     * @brief This method should be called when CpuComService binder is received.
     */
    @Override
    public void onCpuComBinderReceived() {
        TraceLog.entryLog();
        subscribeEngModeResponse();
        sendEngModeRequest();
        TraceLog.exitLog();
    }

    /**
     * @brief This interface provides value of the particular kind.
     * @param  kind : Kind constant of EtService.
     * @return String : Value of the kind.
     */
    @Override
    public String getStatus(int kind) {
        TraceLog.entryLog();
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_SERVICE_MANG_GET_STATUS_KIND, kind);
        String value;
        switch (kind) {
            case EngModeKindId.SERIAL_LOG:
                mVehicleCfgManager.getByte(EngModeServiceConstants.VehicleConfigProxy
                        .LOGDOG_SERIAL_ADB_OUTPUT, mSerialLogType);
                value = String.valueOf(mSerialLogType.value);
                break;
            case EngModeKindId.CYCLIC_LOG:
                mVehicleCfgManager.getByte(EngModeServiceConstants.VehicleConfigProxy
                        .LOGDOG_CYCLIC_RAM_SAVE, mCyclicLogType);
                value = String.valueOf(mCyclicLogType.value);
                break;
            case EngModeKindId.LOG_CAT:
                mVehicleCfgManager.getByte(EngModeServiceConstants.VehicleConfigProxy
                        .LOGDOG_LOGCAT_RAM_SAVE, mLogCatType);
                value = String.valueOf(mLogCatType.value);
                break;
            case EngModeKindId.KMSG:
                mVehicleCfgManager.getByte(EngModeServiceConstants.VehicleConfigProxy
                        .LOGDOG_KMSG_RAM_SAVE, mKmsgType);
                value = String.valueOf(mKmsgType.value);
                break;
            case EngModeKindId.EQ_VERSION:
                mVehicleCfgManager.getByteArray(EngModeServiceConstants.VehicleConfigProxy
                        .PROXI_SOFTWARE_VER, mSoftwareVersion);
                value = byteArrayToHex(Arrays.copyOfRange(mSoftwareVersion,
                        EngModeServiceConstants.SW_VERSION_START_BYTE,
                        EngModeServiceConstants.SW_VERSION_END_BYTE));
                break;
            case EngModeKindId.VEHICLE_DATA_DOWNLOAD_PROXY:
                mVehicleCfgManager.getByteArray(EngModeServiceConstants.VehicleConfigProxy
                        .PROXI_ALL_DATA, mVehicleProxy);
                value = byteArrayToString(mVehicleProxy);
                break;
            case EngModeKindId.VEHICLE_SPEED_LOCKOUT:
                value = String.valueOf(getVehicleSpeedLockoutStatus());
                break;
            case EngModeKindId.PROXI_VEHICLE_LINE_CONFIGURATION:
                VCByte vehicleLineConfigValue = new VCByte();
                mVehicleCfgManager.getByte(EngModeServiceConstants.VehicleConfigProxy
                        .VEHICLE_LINE_CONFIGURATION, vehicleLineConfigValue);
                value = String.valueOf(vehicleLineConfigValue.value);
                break;
            case EngModeKindId.MIC_1_STATUS_BYTE:
            case EngModeKindId.MIC_2_STATUS_BYTE:
            case EngModeKindId.FL_SPEAKER_STATUS:
            case EngModeKindId.FR_SPEAKER_STATUS:
            case EngModeKindId.RL_SPEAKER_STATUS:
            case EngModeKindId.RR_SPEAKER_STATUS:
                value = getConnectionStatus(mEngModeResponse.getData(kind));
                break;
            default:
                value = mEngModeResponse.getData(kind);
                break;
        }
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_SERVICE_MANG_GET_STATUS_VALUE, value);
        TraceLog.exitLog();
        return value;
    }

    /**
     * @brief This interface sets value of the particular kind.
     * @return String : status.
     */
    private int getVehicleSpeedLockoutStatus() {
        int isDdControlEnabled = 0;
        isDdControlEnabled = (mDdControlManager.isDdControlEnabled() ? EngModeHmiConstants.ToggleSelection.CHECKED :
                EngModeHmiConstants.ToggleSelection.NOT_CHECKED);
        mLogerInstance.info(EngModeLogIds
                .ENG_MODE_ENGMODESERVICEMANAGER_GET_VEHICLESPEEDLOCKOUTSTATUS, isDdControlEnabled);
        return isDdControlEnabled;
    }

    /**
     * @brief Method to get vehicle model name
     * @return
     */
    private String getVehicleModelName() {
        VCString vehicleModel = new VCString();
        VehicleCfgManager.getInstance().getString(EngModeHmiConstants.VehicleProxy.VEHICLE_MODEL,
                    vehicleModel);
        mLogerInstance.info(EngModeLogIds.ENG_MODE_VEHICLE_MODEL,
                vehicleModel.value + "vehicle model");
        return vehicleModel.value;
    }

    /**
     * @brief This interface sets value of the particular kind.
     * @param  kind : Kind constant of EtService.
     * @param value : value of EtService Kind
     */
    @Override
    public void setStatus(int kind, int value) {
        TraceLog.entryLog();
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_SERVICE_MANG_SET_STATUS, new Integer[]{kind, value});
        switch (kind) {
            case EngModeKindId.VEHICLE_SPEED_LOCKOUT:
                setVehicleSpeedLocKout(value);
                break;
            case EngModeKindId.CYCLIC_LOG:
                mVehicleCfgManager.setByte(EngModeServiceConstants
                        .VehicleConfigProxy.LOGDOG_CYCLIC_RAM_SAVE, (byte) value);
                break;
            case EngModeKindId.SERIAL_LOG:
                mVehicleCfgManager.setByte(EngModeServiceConstants
                        .VehicleConfigProxy.LOGDOG_SERIAL_ADB_OUTPUT, (byte) value);
                break;
            case EngModeKindId.LOG_CAT:
                mVehicleCfgManager.setByte(EngModeServiceConstants
                        .VehicleConfigProxy.LOGDOG_LOGCAT_RAM_SAVE, (byte) value);
                break;
            case EngModeKindId.KMSG:
                mVehicleCfgManager.setByte(EngModeServiceConstants
                        .VehicleConfigProxy.LOGDOG_KMSG_RAM_SAVE, (byte) value);
                break;
            case EngModeKindId.DTC_DATA_REQUEST:
                mEngModeCpuComManager.sendCommand(new EngModeRequest(EngModeReqId.DTC_INFO_REQ));
                mHandler.postDelayed(mTimeOutRunnable, EngModeHmiConstants.SCREEN_TEST_TIMEOUT);
                break;

            case EngModeKindId.DTC_DATA_REQUEST_NEXT_DATA:
                mEngModeCpuComManager.sendCommand(new EngModeRequest(EngModeReqId.DTC_INFO_REQ_DATA));
                mHandler.postDelayed(mTimeOutRunnable, EngModeHmiConstants.SCREEN_TEST_TIMEOUT);
                break;

            case EngModeKindId.HU_RESET_START_REQUEST:
                mEngModeCpuComManager.sendCommand(new EngModeRequest(EngModeReqId.HU_RESET_START_REQ));
                break;
            default:
                mLogerInstance.warn(EngModeLogIds
                        .ENG_MODE_ENGMODESERVICEMANAGER_SETSTATUS_INVALID_ENGMODE_KINDID);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface sets value of the particular kind.
     * @param  vehicleDataDownloadProxy : Kind constant of proxy.
     * @param proxyData : byte data of vehicle proxy
     */
    public void setByteArray(String vehicleDataDownloadProxy, byte[] proxyData) {
        TraceLog.entryLog();
        mVehicleCfgManager.setByteArray(vehicleDataDownloadProxy, proxyData);
        TraceLog.exitLog();
    }

    /**
     * @brief This interface sets value for VehicleSpeed Lock out.
     * @param value : value of EtService Kind
     */
    private void setVehicleSpeedLocKout(int value) {
        TraceLog.entryLog();
        mLogerInstance.info(EngModeLogIds
                .ENG_MODE_ENGMODESERVICEMANAGER_SETVEHICLESPEEDLOCK_VALUE, value);
        if (value == EngModeServiceInterfaceConstants.ToggleStatus.ENABLE) {
            mDdControlManager.enableVehicleSpeedLockOut();
        } else if (value == EngModeServiceInterfaceConstants.ToggleStatus.DISABLE) {
            mDdControlManager.disableVehicleSpeedLockOut();
        } else {
            mLogerInstance.warn(EngModeLogIds
                            .ENG_MODE_ENGMODESERVICEMANAGER_SETVEHICLESPEEDLOCK_INVALID_VALUE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface subscribes the listener of IEngModeServiceListener.
     * @param  listener : Instance of IEngModeServiceListener.
     */
    @Override
    public void subscribe(IEngModeServiceListener listener) {
        TraceLog.entryLog();
        if (listener != null) {
            mCallbacks.register(listener);
        } else {
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_ENGMODESERVICEMANAGER_SUBSCRIBE_INVALID_ENGMODESERVICE_LISTENER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface subscribes the listener of IEngModeServiceListener.
     * @param  listener : Instance of IEngModeServiceListener.
     */
    @Override
    public void unsubscribe(IEngModeServiceListener listener) {
        TraceLog.entryLog();
        if (listener != null) {
            mCallbacks.unregister(listener);
            List<CpuCommand> cupCommand = getCmdList();
            for (int i = 0; i < getCmdList().size(); i++) {
                mEngModeCpuComManager.unsubscribe(cupCommand.get(i), mCpuComServiceListener);
            }
        } else {
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_ENGMODESERVICEMANAGER_UNSUBSCRIBE_INVALID_ENGMODESERVICE_LISTENER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface notifies the change in kind value.
     * @param  kind : Kind constant of EtService.
     * @param  value : Change kind value.
     */
    @Override
    public void notifyStatus(int kind, String value) {
        TraceLog.entryLog();
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_SERVICE_MANG_NOTIFY_STATUS_KEY, kind);
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_SERVICE_MANG_NOTIFY_STATUS_VALUES, value);
        int broadcastCount = mCallbacks.beginBroadcast();
        for (int index = 0; index < broadcastCount; index++) {
            try {
                mCallbacks.getBroadcastItem(index).notifyStatus(kind, value);
            } catch (RemoteException remoteException) {
                String exception = "Notification BroadCast Failed : RemoteException" + remoteException;
                mLogerInstance.debug(EngModeLogIds
                                .ENG_MODE_ENGMODESERVICEMANAGER_NOTIFYSTATUS_BROADCAST_FAILED_EXCEPTION,
                        exception);
            }
        }
        mCallbacks.finishBroadcast();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to subscribe for the response of Engineering Mode
     */
    private void subscribeEngModeResponse() {
        TraceLog.entryLog();
        mEngModeCpuComManager.subscribeList(getCmdList(), mCpuComServiceListener);
        mEngModeCpuComManager.subscribeError(mCpuComErrorListener);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get list of Cpu command for the subscription of vehicle related features
     * @return List of cpu command.
     */
    private List<CpuCommand> getCmdList() {
        TraceLog.entryLog();

        List<CpuCommand> cmdList = new ArrayList<>();
        AbstractCommand cpucmd;
        cpucmd = new EngModeResponse();
        cmdList.add(cpucmd);
        String vehicleModel = getVehicleModelName();
        if (vehicleModel != null) {
            if (vehicleModel.equals(EngModeHmiConstants.VehicleModel.TORO)
                    || vehicleModel.equals(EngModeHmiConstants.VehicleModel.STRADA)) {
                cpucmd = new BhBcm1StatusNotification();
                cmdList.add(cpucmd);
            } else {
                cpucmd = new IgnitionStatusNotification();
                cmdList.add(cpucmd);
            }
        }
        TraceLog.exitLog();
        return cmdList;

    }


    /**
     * @brief This method is used to send request to get the response of Engineering Mode
     */
    private void sendEngModeRequest() {
        TraceLog.entryLog();
        mEngModeCpuComManager.sendCommand(new EngModeRequest(EngModeReqId.HW_PART_NUMBER_REQ));
        mEngModeCpuComManager.sendCommand(new EngModeRequest(EngModeReqId.SERIAL_NUMBER_REQ));
        mEngModeCpuComManager.sendCommand(new EngModeRequest(EngModeReqId.HW_PRODUCTION_DATE_REQ));
        mEngModeCpuComManager.sendCommand(new EngModeRequest(EngModeReqId.HW_RELEASE_NUMBER_REQ));
        mEngModeCpuComManager.sendCommand(new EngModeRequest(EngModeReqId.ECU_VOLTAGE_BYTE_REQ));
        mEngModeCpuComManager.sendCommand(new EngModeRequest(EngModeReqId.MIC_STATUS_BYTE_REQ));
        mEngModeCpuComManager.sendCommand(new EngModeRequest(EngModeReqId.SPEAKER_STATUS_REQ));
        mEngModeCpuComManager.sendCommand(new EngModeRequest(EngModeReqId.WIFI_CONNECTION_STATUS_REQ));
        mEngModeCpuComManager.sendCommand(new EngModeRequest(EngModeReqId.GPS_SIGNAL_STRENGTH_REQ));
        mEngModeCpuComManager.sendCommand(new EngModeRequest(EngModeReqId.EQ_VERSION_REQ));
        mEngModeCpuComManager.sendCommand(new EngModeRequest(EngModeReqId.USER_EQ_SETTING_REQ));
        String vehicleModel = getVehicleModelName();
        if (vehicleModel != null) {
            if (vehicleModel.equals(EngModeHmiConstants.VehicleModel.TORO)
                    || vehicleModel.equals(EngModeHmiConstants.VehicleModel.STRADA)) {
                mEngModeCpuComManager.sendCommand(new BhBcm1StatusGettingRequest());
            }
        }
        VCByte vcByte = new VCByte();
        VehicleCfgManager.getInstance().getSdarProxiValue(vcByte);
        int proxiPresenceValue = vcByte.value;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_SDAR_PROXY_PRESENCE_VALUES, proxiPresenceValue);
        if (proxiPresenceValue == EngModeHmiConstants.PROXI_ABSENCE) {
            mEngModeCpuComManager.sendCommand(new EngModeRequest(EngModeReqId.GPS_CONNECTION_STATUS_REQ));
        } else {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_SERVICE_MANGER_GETTING_VALUE_FROM_SIRIUS_SERVICE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to convert byte array to string
     * @param data : byte array
     * @return String : Value of byte array in string
     */
    private String getByteString(byte[] data) {
        TraceLog.entryLog();
        StringBuilder text = new StringBuilder("");
        for (int i = 0; i < data.length; i++) {
            text = text.append(" " + data[i]);
        }
        TraceLog.exitLog();
        return text.toString();
    }

    /**
     * @brief Method to set data.
     */
    public void setData(byte[] data) {
        TraceLog.entryLog();
        if (data != null) {
            if (data.length > EngModeServiceConstants.ENG_MODE_ID_LENGTH) {
                byte engModeByte1 = data[EngModeServiceConstants.ENG_MODE_BYTE_1_POSITION];
                byte engModeByte2 = data[EngModeServiceConstants.ENG_MODE_BYTE_2_POSITION];

                //Based on Engineering Mode If byte 1 four groups are made group1, group2, group3 and group4
                switch (engModeByte1) {
                    case EngModeGroup.GROUP1:
                        setGroup1Data(data);
                        break;
                    case EngModeGroup.GROUP2:
                        setGroup2Data(data);
                        break;
                    case EngModeGroup.GROUP3:
                        setGroup3Data(data);
                        break;
                    case EngModeGroup.GROUP4:
                        setGroup4Data(data);
                        break;
                    case EngModeGroup.GROUP5:
                        setGroup5Data(data);
                        break;
                    default:
                        mLogerInstance.warn(EngModeLogIds
                                        .ENG_MODE_ENGMODESERVICEMANAGER_SETDATA_INVALID_ENGMODE_RECEIVED,
                                engModeByte1);
                        break;
                }
            } else {
                mLogerInstance.warn(EngModeLogIds
                                .ENG_MODE_ENGMODESERVICEMANAGER_SETDATA_INVALID_DATA_LENGTH,
                        data.length);
            }
        } else {
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_ENGMODESERVICEMANAGER_SETDATA_NULL_BYTE_ARRAY);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to set Error.
     */
    public void setError(byte[] data) {
        if ((data != null) && (data.length > EngModeServiceConstants.ENG_MODE_ID_LENGTH)) {
            byte engModeByte1 = data[EngModeServiceConstants.ENG_MODE_BYTE_1_POSITION];
            byte engModeByte2 = data[EngModeServiceConstants.ENG_MODE_BYTE_2_POSITION];
            if (engModeByte1 == EngModeGroup.GROUP4
                    && engModeByte2 == EngModeServiceConstants.EngineeringMode.DTC_INFO_BYTE_2) {
                notifyStatus(EngModeKindId.DTC_ERROR_DATA, byteArrayToHex(data));
            }
        }
    }


    /**
     * @brief This method sets the value of group 1 Eng mode
     * @param data : byte array
     */
    private void setGroup1Data(byte[] data) {
        TraceLog.entryLog();
        if (data != null) {
            if (data.length > EngModeServiceConstants.ENG_MODE_ID_LENGTH) {
                byte engModeByte1 = data[EngModeServiceConstants.ENG_MODE_BYTE_1_POSITION];
                byte engModeByte2 = data[EngModeServiceConstants.ENG_MODE_BYTE_2_POSITION];
                String strData;
                switch (engModeByte2) {
                    case EngModeServiceConstants.EngineeringMode.HW_PART_NUMBER_BYTE_2:
                        strData = byteArrayToAsciiString(data);
                        if (!mEngModeResponse.getHwPartNumber().equalsIgnoreCase(strData)) {
                            mEngModeResponse.setHwPartNumber(strData);
                            notifyStatus(EngModeKindId.HW_PART_NUMBER, strData);
                        }
                        break;
                    case EngModeServiceConstants.EngineeringMode.SERIAL_NUMBER_BYTE_2:
                        strData = byteArrayToAsciiString(data);
                        if (!mEngModeResponse.getSerialNumber().equalsIgnoreCase(strData)) {
                            mEngModeResponse.setSerialNumber(strData);
                            notifyStatus(EngModeKindId.SERIAL_NUMBER, strData);
                        }
                        break;
                    case EngModeServiceConstants.EngineeringMode.HW_PRODUCTION_DATE_BYTE_2:
                        strData = byteArrayToAsciiString(data);
                        if (!mEngModeResponse.getHwProductionDate().equalsIgnoreCase(strData)) {
                            mEngModeResponse.setHwProductionDate(strData);
                            notifyStatus(EngModeKindId.HW_PRODUCTION_DATE, strData);
                        }
                        break;
                    case EngModeServiceConstants.EngineeringMode.HW_RELEASE_NUMBER_BYTE_2:
                        strData = byteArrayToAsciiString(data);
                        if (!mEngModeResponse.getHwReleaseNumber().equalsIgnoreCase(strData)) {
                            mEngModeResponse.setHwReleaseNumber(strData);
                            notifyStatus(EngModeKindId.HW_RELEASE_NUMBER, strData);
                        }
                        break;
                    case EngModeServiceConstants.EngineeringMode.ECU_VOLTAGE_BYTE_2:
                        setEcuVoltage(data);
                        break;
                    default:
                        mLogerInstance.warn(EngModeLogIds
                                        .ENG_MODE_ENGMODESERVICEMANAGER_SETGROUP1DATA_INVALID_ENGMODE_RECEIVED,
                                engModeByte1);
                        break;
                }
            } else {
                mLogerInstance.warn(EngModeLogIds
                                .ENG_MODE_ENGMODESERVICEMANAGER_SETGROUP1DATA_INVALID_DATA_LENGTH,
                        data.length);
            }
        } else {
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_ENGMODESERVICEMANAGER_SETGROUP1DATA_NULL_BYTE_ARRAY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method sets the value of group 2 Eng mode
     * @param data : byte array
     */
    private void setGroup2Data(byte[] data) {
        TraceLog.entryLog();
        if (data != null) {
            if (data.length > EngModeServiceConstants.ENG_MODE_ID_LENGTH) {
                byte engModeByte1 = data[EngModeServiceConstants.ENG_MODE_BYTE_1_POSITION];
                byte engModeByte2 = data[EngModeServiceConstants.ENG_MODE_BYTE_2_POSITION];

                switch (engModeByte2) {
                    case EngModeServiceConstants.EngineeringMode.MIC_STATUS_BYTE_2:
                        setMicStatus(data);
                        break;
                    case EngModeServiceConstants.EngineeringMode.SPEAKER_STATUS_BYTE_2:
                        setSpeakerStatus(data);
                        break;
                    case EngModeServiceConstants.EngineeringMode.WIFI_CONNECTION_STATUS_BYTE_2:
                        setWifiAntennaStatus(data);
                        break;
                    case EngModeServiceConstants.EngineeringMode.GPS_CONNECTION_STATUS_BYTE_2:
                        setGpsAntennaStatus(data);
                        break;
                    case EngModeServiceConstants.EngineeringMode.GPS_SIGNAL_STRENGTH_BYTE_2:
                        if (!mEngModeResponse.getGpsSignalStrength().equalsIgnoreCase(byteArrayToString(data))) {
                            mEngModeResponse.setGpsSignalStrength(byteArrayToString(data));
                        }
                        break;
                    default:
                        mLogerInstance.warn(EngModeLogIds
                                        .ENG_MODE_ENGMODESERVICEMANAGER_SETGROUP2DATA_INVALID_ENGMODE_RECEIVED,
                                engModeByte1);
                        break;
                }
            } else {
                mLogerInstance.warn(EngModeLogIds
                                .ENG_MODE_ENGMODESERVICEMANAGER_SETGROUP2DATA_INVALID_DATA_LENGTH,
                        data.length);
            }
        } else {
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_ENGMODESERVICEMANAGER_SETGROUP2DATA_NULL_BYTE_ARRAY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method sets the value of group 3 Eng mode
     * @param data : byte array
     */
    private void setGroup3Data(byte[] data) {
        TraceLog.entryLog();
        if (data != null) {
            if (data.length > EngModeServiceConstants.ENG_MODE_ID_LENGTH) {
                byte engModeByte1 = data[EngModeServiceConstants.ENG_MODE_BYTE_1_POSITION];
                byte engModeByte2 = data[EngModeServiceConstants.ENG_MODE_BYTE_2_POSITION];

                switch (engModeByte2) {
                    case EngModeServiceConstants.EngineeringMode.EQ_VERSION_BYTE_2:
                        if (!mEngModeResponse.getEqVersion().equalsIgnoreCase(byteArrayToString(data))) {
                            mEngModeResponse.setEqVersion(byteArrayToString(data));
                            notifyStatus(EngModeKindId.EQ_VERSION, byteArrayToString(data));
                        }
                        break;
                    case EngModeServiceConstants.EngineeringMode.USER_EQ_SETTING_BYTE_2:
                        break;
                    default:
                        mLogerInstance.warn(EngModeLogIds
                                        .ENG_MODE_ENGMODESERVICEMANAGER_SETGROUP3DATA_INVALID_ENGMODE_RECEIVED,
                                engModeByte1);
                        break;
                }
            } else {
                mLogerInstance.warn(EngModeLogIds
                                .ENG_MODE_ENGMODESERVICEMANAGER_SETGROUP3DATA_INVALID_DATA_LENGTH,
                        data.length);
            }
        } else {
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_ENGMODESERVICEMANAGER_SETGROUP3DATA_NULL_BYTE_ARRAY);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This method sets the value of group 4 Eng mode
     * @param data : byte array
     */
    private void setGroup4Data(byte[] data) {
        TraceLog.entryLog();
        byte engModeByte1 = data[EngModeServiceConstants.ENG_MODE_BYTE_1_POSITION];
        byte engModeByte2 = data[EngModeServiceConstants.ENG_MODE_BYTE_2_POSITION];
        if (engModeByte2 == EngModeServiceConstants.EngineeringMode.DTC_INFO_BYTE_2) {
            if (data.length == (EngModeServiceConstants.ENG_MODE_ID_LENGTH
                    + EngModeServiceConstants.DTC_INFO_BYTE_INI_LENGTH)) {
                byte[] lByteDataNo = Arrays.copyOfRange(data,
                        EngModeServiceConstants.DTC_NEXT_DATA_START_INDEX,
                        EngModeServiceConstants.DTC_NEXT_DATA_END_INDEX);
                String lStrDataNo = byteArrayToHex(lByteDataNo);
                mNextDataCount = Integer.parseInt(lStrDataNo, 16);
                notifyStatus(EngModeKindId.DTC_DATA_COUNT, String.valueOf(mNextDataCount));
                mHandler.removeCallbacks(mTimeOutRunnable);
                if (mNextDataCount > 0) {
                    mEngModeCpuComManager.sendCommand(new EngModeRequest(EngModeReqId.DTC_INFO_REQ_DATA));
                    mHandler.postDelayed(mTimeOutRunnable, EngModeHmiConstants.SCREEN_TEST_TIMEOUT);
                    mNextDataCount--;
                }
            } else if (data.length == (EngModeServiceConstants.ENG_MODE_ID_LENGTH
                    + EngModeServiceConstants.DTC_INFO_BYTE_DATA_LENGTH)) {
                if (mNextDataCount > 0) {
                    mHandler.removeCallbacks(mTimeOutRunnable);
                    notifyStatus(EngModeKindId.DTC_DATA_RECEIVE, byteArrayToHex(data));
                }
                if (mNextDataCount == 0) {
                    mHandler.removeCallbacks(mTimeOutRunnable);
                    notifyStatus(EngModeKindId.DTC_DATA_END, byteArrayToHex(data));
                }
                mNextDataCount--;
            } else {
                mLogerInstance.warn(EngModeLogIds
                        .ENG_MODE_ENGMODESERVICEMANAGER_NEXTDATACOUNT_INVALID, mNextDataCount);
            }
        } else {

            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_ENGMODESERVICEMANAGER_SETGROUP4DATA_INVALID_ENGMODE_RECEIVED, data.length);

        }
        TraceLog.exitLog();
    }

    private void setGroup5Data(byte[] data) {
        TraceLog.entryLog();
        byte engModeByte1 = data[EngModeServiceConstants.ENG_MODE_BYTE_1_POSITION];
        byte engModeByte2 = data[EngModeServiceConstants.ENG_MODE_BYTE_2_POSITION];
        mLogerInstance.warn(EngModeLogIds
                .ENG_MODE_ENGMODESERVICEMANAGER_SETGROUP4DATA_INVALID_ENGMODE_RECEIVED, data.length);
    }




    /**
     * @brief Method to set Ecu Voltage value
     * @param data : byte array
     */
    private void setEcuVoltage(byte[] data) {
        TraceLog.entryLog();
        if (data != null) {
            if (data.length == (EngModeServiceConstants.ENG_MODE_ID_LENGTH
                    + EngModeServiceConstants.ECU_VOLTAGE_DATA_BYTE_LENGTH)) {
                String ecuVoltage = String.valueOf((data[2] & 0xFF) / 10.0);
                if (!ecuVoltage.equals(mEngModeResponse.getEcuVoltage())) {
                    mEngModeResponse.setEcuVoltage(ecuVoltage);
                    if (mInitialCount == 0) {
                        mInitialEcuVoltage = ecuVoltage;
                        mInitialCount++;
                    }
                    if (!mInitialEcuVoltage.equals(ecuVoltage)) {
                        notifyStatus(EngModeKindId.ECU_VOLTAGE_BYTE, ecuVoltage);
                        mInitialEcuVoltage = ecuVoltage;
                    }
                }
            } else {
                mLogerInstance.warn(EngModeLogIds
                                .ENG_MODE_ENGMODESERVICEMANAGER_SETECUVOLTAGE_INVALID_DATA_LENGTH,
                        data.length);
            }
        } else {
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_ENGMODESERVICEMANAGER_SETECUVOLTAGE_NULL_BYTE_ARRAY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Mic Status
     * @param data : byte array
     */
    private void setMicStatus(byte[] data) {
        TraceLog.entryLog();
        if (data != null) {
            if (data.length == (EngModeServiceConstants.ENG_MODE_ID_LENGTH
                    + EngModeServiceConstants.MIC_STATUS_DATA_BYTE_LENGTH)) {
                mLogerInstance.info(EngModeLogIds
                        .ENG_MODE_ENGMODESERVICEMANAGER_SET_MIC_STATUS_DATA, getByteString(data));
                String mic1Status = Byte.toString(data[EngModeServiceConstants.MIC_1_STATUS_DATA_BYTE_POSITION]);
                String mic2Status = Byte.toString(data[EngModeServiceConstants.MIC_2_STATUS_DATA_BYTE_POSITION]);

                if (!mic1Status.equals(mEngModeResponse.getMic1Status())) {
                    mEngModeResponse.setMic1Status(mic1Status);
                    notifyStatus(EngModeKindId.MIC_1_STATUS_BYTE, getConnectionStatus(mic1Status));
                }
                if (!mic2Status.equals(mEngModeResponse.getMic2Status())) {
                    mEngModeResponse.setMic2Status(mic2Status);
                    notifyStatus(EngModeKindId.MIC_2_STATUS_BYTE, getConnectionStatus(mic2Status));
                }
                mLogerInstance.info(EngModeLogIds.ENG_MODE_ENGMODESERVICEMANAGER_SETMICSTATUS_MIC1,
                        mic1Status);
                mLogerInstance.info(EngModeLogIds.ENG_MODE_ENGMODESERVICEMANAGER_SETMICSTATUS_MIC2,
                        mic2Status);
            } else {
                mLogerInstance.warn(EngModeLogIds
                                .ENG_MODE_ENGMODESERVICEMANAGER_SETMICSTATUS_INVALID_DATA_LENGTH,
                        data.length);
            }
        } else {
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_ENGMODESERVICEMANAGER_SETMICSTATUS_NULL_BYTE_ARRAY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Speaker status
     * @param data : byte array
     */
    private void setSpeakerStatus(byte[] data) {
        TraceLog.entryLog();
        if (data != null) {
            if (data.length == (EngModeServiceConstants.ENG_MODE_ID_LENGTH
                    + EngModeServiceConstants.SPEAKER_STATUS_DATA_BYTE_LENGTH)) {
                mLogerInstance.info(EngModeLogIds
                        .ENG_MODE_ENGMODESERVICEMANAGER_SET_SPEAKER_STATUS_DATA, getByteString(data));
                final String frontLeftLoudSpeakerStatus = Byte.toString(data[EngModeServiceConstants
                        .FRONT_LEFT_SPEAKER_DATA_BYTE_POSITION]);
                final String frontRightLoudSpeakerStatus = Byte.toString(data[EngModeServiceConstants
                        .FRONT_RIGHT_SPEAKER_DATA_BYTE_POSITION]);
                final String rearLeftLoudSpeakerStatus = Byte.toString(data[EngModeServiceConstants
                        .REAR_LEFT_SPEAKER_DATA_BYTE_POSITION]);
                final String rearRightLoudSpeakerStatus = Byte.toString(data[EngModeServiceConstants
                        .REAR_RIGHT_SPEAKER_DATA_BYTE_POSITION]);

                if (!frontLeftLoudSpeakerStatus.equals(mEngModeResponse.getFrontLeftLoudSpeakerStatus())) {
                    mEngModeResponse.setFrontLeftLoudSpeakerStatus(frontLeftLoudSpeakerStatus);
                    notifyStatus(EngModeKindId.FL_SPEAKER_STATUS,
                            getConnectionStatus(frontLeftLoudSpeakerStatus));
                }

                if (!frontRightLoudSpeakerStatus.equals(mEngModeResponse.getFrontRightLoudSpeakerStatus())) {
                    mEngModeResponse.setFrontRightLoudSpeakerStatus(frontRightLoudSpeakerStatus);
                    notifyStatus(EngModeKindId.FR_SPEAKER_STATUS,
                            getConnectionStatus(frontRightLoudSpeakerStatus));
                }

                if (!rearRightLoudSpeakerStatus.equals(mEngModeResponse.getRearRightLoudSpeakerStatus())) {
                    mEngModeResponse.setRearRightLoudSpeakerStatus(rearRightLoudSpeakerStatus);
                    notifyStatus(EngModeKindId.RR_SPEAKER_STATUS,
                            getConnectionStatus(rearRightLoudSpeakerStatus));
                }

                if (!rearLeftLoudSpeakerStatus.equals(mEngModeResponse.getRearLeftLoudSpeakerStatus())) {
                    mEngModeResponse.setRearLeftLoudSpeakerStatus(rearLeftLoudSpeakerStatus);
                    notifyStatus(EngModeKindId.RL_SPEAKER_STATUS,
                            getConnectionStatus(rearLeftLoudSpeakerStatus));
                }
                mLogerInstance.info(EngModeLogIds.ENG_MODE_ENGMODESERVICEMANAGER_SETSPEAKERSTATUS_FL,
                        frontLeftLoudSpeakerStatus);
                mLogerInstance.info(EngModeLogIds.ENG_MODE_ENGMODESERVICEMANAGER_SETSPEAKERSTATUS_FR,
                        frontRightLoudSpeakerStatus);
                mLogerInstance.info(EngModeLogIds.ENG_MODE_ENGMODESERVICEMANAGER_SETSPEAKERSTATUS_RL,
                        rearLeftLoudSpeakerStatus);
                mLogerInstance.info(EngModeLogIds.ENG_MODE_ENGMODESERVICEMANAGER_SETSPEAKERSTATUS_RR,
                        rearRightLoudSpeakerStatus);
            } else {
                mLogerInstance.warn(EngModeLogIds
                                .ENG_MODE_ENGMODESERVICEMANAGER_SETSPEAKERSTATUS_INVALID_DATA_LENGTH,
                        data.length);
            }
        } else {
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_ENGMODESERVICEMANAGER_SETSPEAKERSTATUS_NULL_BYTE_ARRAY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Wifi Antenna Connection status
     * @param data : byte array
     */
    private void setWifiAntennaStatus(byte[] data) {
        TraceLog.entryLog();
        if (data != null) {
            if (data.length == (EngModeServiceConstants.ENG_MODE_ID_LENGTH
                    + EngModeServiceConstants.WIFI_ANTENNA_DATA_BYTE_LENGTH)) {
                String wifiAntennaConnectionStatus = Byte.toString(data[EngModeServiceConstants
                        .WIFI_ANTENNA_DATA_BYTE_POSITION]);

                if (!wifiAntennaConnectionStatus.equals(mEngModeResponse.getWifiAntennaConnectionStatus())) {
                    mEngModeResponse.setWifiAntennaConnectionStatus(getConnectionStatus(wifiAntennaConnectionStatus));
                    notifyStatus(EngModeKindId.WIFI_CONNECTION_STATUS,
                            getConnectionStatus(wifiAntennaConnectionStatus));
                }
                mLogerInstance.info(EngModeLogIds
                                .ENG_MODE_ENGMODESERVICEMANAGER_SETWIFI_ANTENNA_STATUS_CONNECTION_STATUS,
                        wifiAntennaConnectionStatus);
            } else {
                mLogerInstance.warn(EngModeLogIds
                                .ENG_MODE_ENGMODESERVICEMANAGER_SETWIFI_ANTENNA_STATUS_INVALID_DATA_LENGTH,
                        data.length);
            }
        } else {
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_ENGMODESERVICEMANAGER_SETWIFI_ANTENNA_STATUS_NULL_BYTE_ARRAY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set GPS Antenna Connection status
     * @param data : byte array
     */
    private void setGpsAntennaStatus(byte[] data) {
        TraceLog.entryLog();
        if (data != null) {
            if (data.length == (EngModeServiceConstants.ENG_MODE_ID_LENGTH
                    + EngModeServiceConstants.GPS_ANTENNA_DATA_BYTE_LENGTH)) {
                String gpsAntennaConnectionStatus = Byte.toString(data[EngModeServiceConstants
                        .GPS_ANTENNA_DATA_BYTE_POSITION]);
                mLogerInstance.info(EngModeLogIds
                        .ENG_MODE_ENGMODESERVICEMANAGER_SET_GPS_ANTENNA_STATUS_DATA, getByteString(data));
                if (!gpsAntennaConnectionStatus.equals(mEngModeResponse.getGpsAntennaConnectionStatus())) {
                    mEngModeResponse.setGpsAntennaConnectionStatus(getConnectionStatus(gpsAntennaConnectionStatus));
                    notifyStatus(EngModeKindId.GPS_CONNECTION_STATUS,
                            getConnectionStatus(gpsAntennaConnectionStatus));
                }
                mLogerInstance.info(EngModeLogIds
                                .ENG_MODE_ENGMODESERVICEMANAGER_SETGPS_ANTENNA_STATUS_CONNECTION_STATUS,
                        gpsAntennaConnectionStatus);
            } else {
                mLogerInstance.warn(EngModeLogIds
                                .ENG_MODE_ENGMODESERVICEMANAGER_SETGPS_ANTENNA_STATUS_INVALID_DATA_LENGTH,
                        data.length);
            }
        } else {
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_ENGMODESERVICEMANAGER_SETGPS_ANTENNA_STATUS_NULL_BYTE_ARRAY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method should be called when VehicleConfigService binder is received.
     */
    @Override
    public void onVehicleConfigServiceBinderReceived() {
        TraceLog.entryLog();
        int serialLogValue = mVehicleCfgManager.getByte(
                EngModeServiceConstants.VehicleConfigProxy.LOGDOG_SERIAL_ADB_OUTPUT, mSerialLogType);
        mLogerInstance.info(EngModeLogIds.ENG_MODE_ENGMODESERVICEMANAGER_SERIAL_LOG_VALUE,
                serialLogValue);
        int cyclicLogValue = mVehicleCfgManager.getByte(
                EngModeServiceConstants.VehicleConfigProxy.LOGDOG_CYCLIC_RAM_SAVE, mCyclicLogType);
        mLogerInstance.info(EngModeLogIds.ENG_MODE_ENGMODESERVICEMANAGER_CYCLIC_LOG_VALUE,
                cyclicLogValue);
        int logCatValue = mVehicleCfgManager.getByte(
                EngModeServiceConstants.VehicleConfigProxy.LOGDOG_LOGCAT_RAM_SAVE, mLogCatType);
        mLogerInstance.info(EngModeLogIds.ENG_MODE_ENGMODESERVICEMANAGER_LOG_CAT_VALUE,
                logCatValue);
        int kmsgValue = mVehicleCfgManager.getByte(
                EngModeServiceConstants.VehicleConfigProxy.LOGDOG_KMSG_RAM_SAVE, mKmsgType);
        mLogerInstance.info(EngModeLogIds.ENG_MODE_ENGMODESERVICEMANAGER_KMSG_VALUE,
                kmsgValue);
        int softwareVer = mVehicleCfgManager.getByteArray(
                EngModeServiceConstants.VehicleConfigProxy.PROXI_SOFTWARE_VER,
                mSoftwareVersion);
        mLogerInstance.info(EngModeLogIds.ENG_MODE_ENGMODESERVICEMANAGER_SOFTWARE_VERSION_VALUE,
                softwareVer);
        int vehicleProxy = mVehicleCfgManager.getByteArray(
                EngModeServiceConstants.VehicleConfigProxy.PROXI_ALL_DATA,
                mVehicleProxy);
        mLogerInstance.info(EngModeLogIds.ENG_MODE_ENGMODESERVICEMANAGER_VEHICLE_PROXY_VALUE,
                vehicleProxy);
        TraceLog.exitLog();
    }

    @Override
    public void setContext(Context context) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to convert byte array to string.
     * @param data : Byte array.
     * @return String : Converted value.
     */
    private String byteArrayToString(byte[] data) {
        TraceLog.entryLog();
        byte[] valueArray = Arrays.copyOfRange(data,
                EngModeServiceConstants.DATA_LENGTH_TO_EXCLUDE, data.length);

        StringBuilder value = new StringBuilder();
        for (final byte b : valueArray) {
            value.append(b);
        }
        TraceLog.exitLog();
        return value.toString();

    }

    /**
     * @brief Method to convert byte array to ASCII string.
     * @param data : Byte array.
     * @return String : Converted value.
     */
    private String byteArrayToAsciiString(byte[] data) {
        TraceLog.entryLog();
        byte[] valueArray = Arrays.copyOfRange(data,
                EngModeServiceConstants.DATA_LENGTH_TO_EXCLUDE, data.length);
        String retString = new String(valueArray, StandardCharsets.US_ASCII); // for US-ASCII conversion
        TraceLog.exitLog();
        return retString;

    }

    /**
     * @brief Method to convert byte array to string.
     * @param bytes : Byte array.
     * @return String : Converted value.
     */
    private static String byteArrayToHex(byte[] bytes) {
        final char[] hexArray = "0123456789ABCDEF".toCharArray();
        String hexString = null;
        if (bytes != null) {
            char[] hexChars = new char[bytes.length * 2];
            for (int j = 0; j < bytes.length; j++) {
                int v = bytes[j] & 0xFF;
                hexChars[j * 2] = hexArray[v >>> 4];
                hexChars[j * 2 + 1] = hexArray[v & 0x0F];
            }
            hexString = new String(hexChars);
        } else {
            hexString = "";
        }
        return hexString;
    }

    /**
     * @brief Method to get connection status for Speaker,Mic,Wifi or GPS Antenna.
     * @param connectionStatus : speaker status.
     * @return String : speaker status.
     */
    private String getConnectionStatus(String connectionStatus) {
        String speakerStatus;
        switch (connectionStatus) {
            case EngModeServiceInterfaceConstants.ParameterStatus.CONNECTED:
                speakerStatus = EngModeServiceConstants.SpeakerStatus.CONNECTED;
                break;
            case EngModeServiceInterfaceConstants.ParameterStatus.SHORT_TO_GROUND:
                speakerStatus = EngModeServiceConstants.SpeakerStatus.SHORT_TO_GROUND;
                break;
            case EngModeServiceInterfaceConstants.ParameterStatus.SHORT_TO_BATT:
                speakerStatus = EngModeServiceConstants.SpeakerStatus.SHORT_TO_BATT;
                break;
            case EngModeServiceInterfaceConstants.ParameterStatus.SHORT_BETWEEN:
                speakerStatus = EngModeServiceConstants.SpeakerStatus.SHORT_BETWEEN;
                break;
            case EngModeServiceInterfaceConstants.ParameterStatus.OPEN_CIRCUIT:
                speakerStatus = EngModeServiceConstants.SpeakerStatus.OPEN_CIRCUIT;
                break;
            case EngModeServiceInterfaceConstants.ParameterStatus.UNUSED:
                speakerStatus = EngModeServiceConstants.SpeakerStatus.UNUSED;
                break;
            case EngModeServiceInterfaceConstants.INVALID_VALUE:
                speakerStatus = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
                break;
            default:
                speakerStatus = EngModeHmiConstants.MIC_SPEAKER_STATUS_OTHERS;
                break;
        }
        return speakerStatus;
    }

}
