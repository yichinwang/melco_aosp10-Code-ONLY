/**
 * @file        DealerModeServiceManager.java
 * @brief       DealerModeServiceManager class contains the implementation of functionality related
 *              to DealerModeService.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.data;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Handler;
import android.os.Looper;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.dealermode.common.components.Util;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.dealermode.data.constant.CpuCommandConstants;
import com.mitsubishielectric.ahu.app.dealermode.data.constant.DealerModeServiceConstants;
import com.mitsubishielectric.ahu.app.dealermode.data.constant.VehicleServiceConstants;
import com.mitsubishielectric.ahu.app.dealermode.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.app.dealermode.data.cpucom.BhBcm1StatusGettingRequest;
import com.mitsubishielectric.ahu.app.dealermode.data.cpucom.BhBcm1StatusNotification;
import com.mitsubishielectric.ahu.app.dealermode.data.cpucom.DealerModeCpuComManager;
import com.mitsubishielectric.ahu.app.dealermode.data.cpucom.DealerModeRequest;
import com.mitsubishielectric.ahu.app.dealermode.data.cpucom.DealerModeResponse;
import com.mitsubishielectric.ahu.app.dealermode.data.cpucom.IDealerModeCpuComManager;
import com.mitsubishielectric.ahu.app.dealermode.data.cpucom.IgnitionStatusNotification;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.DealerModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.IDealerModeServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @brief DealerModeServiceManager class contains the implementation of functionality
 *        related to DealerModeService.
 */
public class DealerModeServiceManager implements IDealerModeServiceManager {

    /**
     * Member variable to store static instance of DealerModeServiceManager.
     */
    private static final DealerModeServiceManager DEALER_MODE_SERVICE_MANAGER =
            new DealerModeServiceManager();

    /**
     * Member variable to store instance of IDealerModeCpuComManager.
     */
    private IDealerModeCpuComManager mDealerModeCpuComManager =
            DealerModeCpuComManager.getInstance();


    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private final VehicleCfgManager mVehicleCfgManager = VehicleCfgManager.getInstance();

    /**
     * Member variable to hold the instance of DealerModeResponseStructure
     */
    private DealerModeResponseStructure mDealerModeResponse = new DealerModeResponseStructure();


    /**
     * Member variable to store the instance of list of callbacks.
     */
    private final RemoteCallbackList<IDealerModeServiceListener> mCallbacks
            = new RemoteCallbackList<>();

    /**
     * Member variable to hold the proxi value of software version.
     */
    private byte[] mSoftwareVersion = new byte[8];

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of IUtil class.
     */
    private Util mUtil = new Util();

    /**
     * Instance of Handler.
     */
    private final Handler mHandler = new Handler(Looper.getMainLooper());

    /**
     * Instance of Runnable.
     */
    private final Runnable mTimeOutRunnable = new Runnable() {
        @Override
        public void run() {
            notifyStatus(DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_TIME_OUT,
                    "Time Out");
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
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SERVICE_MANAGER_ON_RECEIVE_CMD,
                    new Integer[]{command, subCommand});
            if (command == CpuCommandConstants.CMD_DEALER_MODE) {
                if (subCommand == CpuCommandConstants.SUBCMD_DEALER_MODE_RESPONSE) {
                    setData(cpuCommand.data);
                } else {
                    mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_ON_RECEIVE_SUB_CMD, subCommand);
                }

            } else if (cpuCommand.cmd == CpuCommandConstants.CMD_SYSTEM_SETTING) {
                if (cpuCommand.subCmd == CpuCommandConstants.SUBCMD_BH_BCM1_STATUS_NOTIFICATION
                        || cpuCommand.subCmd == CpuCommandConstants.SUBCMD_IGN_STATUS_NOTIFICATION) {
                    checkWorkingStatus(cpuCommand.data);
                } else {
                    mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_ON_RECEIVE_CMD, command);
                }
                TraceLog.exitLog();
            } else {
                mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_ON_RECEIVE_CMD_INVALID, command);
            }
        }

        /**
         * @brief Method to check the Operation Mode
         * @param data : Data byte array of BHBCM1.
         */
        private void checkWorkingStatus(byte[] data) {
            TraceLog.entryLog();
            String vehicleModel = mUtil.getVehicleModelName();
            int operationModeStatus = 0;
            if (vehicleModel != null) {
                if (vehicleModel.equals(DealerModeServiceConstants.VehicleModel.TORO)
                        || vehicleModel.equals(DealerModeServiceConstants.VehicleModel.STRADA)) {
                    operationModeStatus = data[DealerModeServiceConstants.OPERATION_MODE_STATUS_POSITION];
                } else {
                    operationModeStatus = data[DealerModeServiceConstants.IGNITION_STATUS_POSITION];
                }
            }
            mLogerInstance.info(DealerModeLogIds
                            .DEALER_MODE_SERVICE_MANAGER_IGNITION_STATUS_VEHICLE_MODEL,
                    vehicleModel + " " + operationModeStatus);
            if (mUtil.isPnetArchSupport(vehicleModel) && !(mUtil.isVehicleDt25())) {
                if (operationModeStatus == DealerModeServiceConstants.PowerMode.IGN_LK) {
                    notifyStatus(DealerModeServiceInterfaceConstants.DealerModeKindId.IGNITION_OFF,
                            String.valueOf(operationModeStatus));
                }
            } else {
                if (operationModeStatus == DealerModeServiceConstants.OperationModeStatus.IGNITION_OFF) {
                    notifyStatus(DealerModeServiceInterfaceConstants.DealerModeKindId.IGNITION_OFF,
                            String.valueOf(operationModeStatus));
                }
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
            StringBuilder text = new StringBuilder();
            for (byte aData : data) {
                text.append(" ").append(aData);
            }
            TraceLog.exitLog();
            return text.toString();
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
            if (command == CpuCommandConstants.CMD_DEALER_MODE
                    && subCommand == CpuCommandConstants.SUBCMD_DEALER_MODE_RESPONSE) {
                setError(cpuCommand.data);
            }

        }
    };

    /**
     * Default Constructor
     */
    private DealerModeServiceManager() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to set data.
     */
    public void setData(byte[] data) {
        TraceLog.entryLog();
        if (data != null) {
            if (data.length > DealerModeServiceConstants.DEALER_MODE_ID_LENGTH) {
                byte dealerModeByte1 = data[DealerModeServiceConstants.DEALER_MODE_BYTE_1_POSITION];
                byte dealerModeByte2 = data[DealerModeServiceConstants.DEALER_MODE_BYTE_2_POSITION];

                //Based on Dealer Mode If byte 1 two groups are made group1 and group2
                switch (dealerModeByte1) {
                    case DealerModeServiceConstants.DealerModeGroup.GROUP1:
                        setGroup1Data(data);
                        break;
                    case DealerModeServiceConstants.DealerModeGroup.GROUP2:
                        setGroup2Data(data);
                        break;
                    default:
                        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SERVICE_MANAGER_INVALID_DATA);
                        break;
                }
            } else {
                mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SERVICE_MANAGER_INVALID_DATA_LENGTH,
                        data.length);
            }
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SERVICE_MANAGER_DATA_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to set Error.
     */
    public void setError(byte[] data) {

        if ((data != null) && (data.length > DealerModeServiceConstants.DEALER_MODE_ID_LENGTH)) {
            byte dealerModeByte1 = data[DealerModeServiceConstants.DEALER_MODE_BYTE_1_POSITION];
            byte dealerModeByte2 = data[DealerModeServiceConstants.DEALER_MODE_BYTE_2_POSITION];
            if (dealerModeByte1 == DealerModeServiceConstants.DealerModeGroup.GROUP2
                    && dealerModeByte2 == DealerModeServiceConstants.DealerMode.DOWNLOAD_EQ_SETTINGS_BYTE_2) {
                notifyStatus(DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_ERROR_DATA,
                        byteArrayToHex(data));
            }


        }
    }


    /**
     * @brief This method sets the value of group 1 Dealer mode
     * @param data : byte array
     */
    private void setGroup1Data(byte[] data) {
        TraceLog.entryLog();
        byte dealerModeByte1 = data[DealerModeServiceConstants.DEALER_MODE_BYTE_1_POSITION];
        byte dealerModeByte2 = data[DealerModeServiceConstants.DEALER_MODE_BYTE_2_POSITION];
        String strData;
        switch (dealerModeByte2) {
            case DealerModeServiceConstants.DealerMode.HW_PART_NUMBER_BYTE_2:
                strData = byteArrayToAsciiString(data);
                mDealerModeResponse.setHwPartNumber(strData);
                break;
            case DealerModeServiceConstants.DealerMode.SERIAL_NUMBER_BYTE_2:
                strData = byteArrayToAsciiString(data);
                mDealerModeResponse.setSerialNumber(strData);
                break;
            default:
                mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SERVICE_MANAGER_SET_GROUP1DATA);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method sets the value of group 2 Dealer mode
     * @param data : byte array
     */
    private void setGroup2Data(byte[] data) {
        TraceLog.entryLog();
        byte dealerModeByte1 = data[DealerModeServiceConstants.DEALER_MODE_BYTE_1_POSITION];
        byte dealerModeByte2 = data[DealerModeServiceConstants.DEALER_MODE_BYTE_2_POSITION];
        switch (dealerModeByte2) {
            case DealerModeServiceConstants.DealerMode.EQ_VERSION_BYTE_2:
                String eqVersion = byteArrayToAsciiString(data);
                mDealerModeResponse.setEqVersion(eqVersion);
                break;
            case DealerModeServiceConstants.DealerMode.DOWNLOAD_EQ_SETTINGS_BYTE_2:
                int totalSize = ((data[3] & 0xFF) | ((data[2] & 0xFF) << 8));
                final long longTotalSize = Integer.toUnsignedLong(totalSize);
                int sendSize = data[4] & 0xFF;
                int dataNo = ((data[6] & 0xFF) | ((data[5] & 0xFF) << 8));
                final long longDataNo = Integer.toUnsignedLong(dataNo);
                mLogerInstance.info(DealerModeLogIds.DEALER_MODE_EQ_SETTINGS_TOTAL_DATA_SIZE, totalSize);
                mLogerInstance.info(DealerModeLogIds.DEALER_MODE_EQ_SETTINGS_TOTAL_DATA_NUMBER, dataNo);
                mLogerInstance.info(DealerModeLogIds.DEALER_MODE_EQ_SETTINGS_SEND_SIZE, sendSize);
                if (longTotalSize == longDataNo) {
                    mHandler.removeCallbacks(mTimeOutRunnable);
                    notifyStatus(DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_END_DATA,
                            byteArrayToHex(data));
                } else {
                    mHandler.removeCallbacks(mTimeOutRunnable);
                    notifyStatus(DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_DATA,
                            byteArrayToHex(data));
                }
                break;
            default:
                mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SERVICE_MANAGER_SET_GROUP2DATA);
                break;
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get instance of DealerModeServiceManager class.
     * @return DealerModeServiceManager: Instance of DealerModeServiceManager class.
     */
    public static DealerModeServiceManager getInstance() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return DEALER_MODE_SERVICE_MANAGER;
    }

    /**
     * @brief This method should be called when CpuComService binder is received.
     */
    @Override
    public void onCpuComBinderReceived() {
        TraceLog.entryLog();
        subscribeDealerModeResponse();
        sendDealerModeRequest();
        TraceLog.exitLog();
    }

    /**
     * @brief  This interface provides value of the particular kind.
     * @param  kind : Kind constant of EtService.
     * @return String : Value of the kind.
     */
    @Override
    public String getStatus(int kind) {
        TraceLog.entryLog();
        String retVal;
        if (kind == DealerModeServiceInterfaceConstants.DealerModeKindId.SW_VERSION_NUMBER) {
            mVehicleCfgManager.getByteArray(VehicleServiceConstants.PROXI_SOFTWARE_VER,
                    mSoftwareVersion);
            retVal = byteArrayToHex(Arrays.copyOfRange(mSoftwareVersion,
                    DealerModeServiceConstants.SW_VERSION_START_BYTE,
                    DealerModeServiceConstants.SW_VERSION_END_BYTE));
        } else {
            retVal = mDealerModeResponse.getData(kind);
        }
        TraceLog.exitLog();
        return retVal;
    }

    /**
     * @brief  This interface subscribes the listener of IDealerModeServiceListener.
     * @param  listener : Instance of IDealerModeServiceListener.
     */
    @Override
    public void subscribe(IDealerModeServiceListener listener) {
        TraceLog.entryLog();
        if (listener != null) {
            mCallbacks.register(listener);
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SUBSCRIBE_SER_LISTENER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This interface subscribes the listener of IDealerModeServiceListener.
     * @param  listener : Instance of IDealerModeServiceListener.
     */
    @Override
    public void unsubscribe(IDealerModeServiceListener listener) {
        TraceLog.entryLog();
        if (listener != null) {
            mCallbacks.unregister(listener);
            List<CpuCommand> cupCommand = getCmdList();
            for (int i = 0; i < getCmdList().size(); i++) {
                mDealerModeCpuComManager.unsubscribe(cupCommand.get(i), mCpuComServiceListener);
            }
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_UN_SUBSCRIBE_SER_LISTENER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This interface notifies the change in kind value.
     * @param  kind : Kind constant of EtService.
     * @param  value : Change kind value.
     */
    @Override
    public void notifyStatus(int kind, String value) {
        TraceLog.entryLog();
        int broadcastCount = mCallbacks.beginBroadcast();
        for (int index = 0; index < broadcastCount; index++) {
            try {
                mCallbacks.getBroadcastItem(index).notifyStatus(kind, value);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("Notification BroadCast Failed : RemoteException", e);
                mLogerInstance.error(DealerModeLogIds.DEALER_MODE_NOTIFY_STATUS_ERROR, e.toString());
            }
        }
        mCallbacks.finishBroadcast();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to subscribe for the response of Dealer Mode
     */
    private void subscribeDealerModeResponse() {
        TraceLog.entryLog();
        mDealerModeCpuComManager.subscribeList(getCmdList(), mCpuComServiceListener);
        mDealerModeCpuComManager.subscribeError(mCpuComErrorListener);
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
        cpucmd = new DealerModeResponse();
        cmdList.add(cpucmd);

        String vehicleModel = mUtil.getVehicleModelName();
        if (vehicleModel != null) {
            if (vehicleModel.equals(DealerModeServiceConstants.VehicleModel.TORO)
                    || vehicleModel.equals(DealerModeServiceConstants.VehicleModel.STRADA)) {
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
     * @brief This method is used to send request to get the response of Dealer Mode
     */
    private void sendDealerModeRequest() {
        TraceLog.entryLog();
        mDealerModeCpuComManager.sendCommand(new DealerModeRequest(DealerModeServiceConstants
                .DealerModeReqId.HW_PART_NUMBER_REQ));
        mDealerModeCpuComManager.sendCommand(new DealerModeRequest(DealerModeServiceConstants
                .DealerModeReqId.SERIAL_NUMBER_REQ));
        mDealerModeCpuComManager.sendCommand(new DealerModeRequest(DealerModeServiceConstants
                .DealerModeReqId.EQ_VERSION_REQ));
        String vehicleModel = mUtil.getVehicleModelName();
        if (vehicleModel != null) {
            if (vehicleModel.equals(DealerModeServiceConstants.VehicleModel.TORO)
                    || vehicleModel.equals(DealerModeServiceConstants.VehicleModel.STRADA)) {
                mDealerModeCpuComManager.sendCommand(new BhBcm1StatusGettingRequest());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method should be called when VehicleConfigService binder is received.
     */
    @Override
    public void onVehicleConfigServiceBinderReceived() {
        entryLog();
        int softwareVer = mVehicleCfgManager.getByteArray(VehicleServiceConstants.PROXI_SOFTWARE_VER,
                mSoftwareVersion);
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SERVICE_MANAGER_V_CFG_BINDER_RECEIVER,
                softwareVer);
        exitLog();
    }

    /**
     * @brief  This interface sets value of the particular kind.
     * @param  kind : Kind constant of EtService.
     * @param value : value of EtService Kind
     */
    @Override
    public void setStatus(int kind, int value) {
        TraceLog.entryLog();
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SERVICE_MANAGER_SET_STATUS, value);
        switch (kind) {
            case DealerModeServiceInterfaceConstants.DealerModeKindId.DOWNLOAD_EQ_SETTINGS:
                mDealerModeCpuComManager.sendCommand(new DealerModeRequest(
                        DealerModeServiceConstants.DealerModeReqId.DOWNLOAD_EQ_SETTINGS));
                mHandler.postDelayed(mTimeOutRunnable, DealerModeHmiConstants.EQ_SETTING_TIME_OUT);
                break;
            case DealerModeServiceInterfaceConstants.DealerModeKindId.DOWNLOAD_EQ_SETTINGS_NEXT_DATA:
                mDealerModeCpuComManager.sendCommand(new DealerModeRequest(
                        DealerModeServiceConstants.DealerModeReqId.DOWNLOAD_EQ_SETTINGS_NEXT_DATA));
                mHandler.postDelayed(mTimeOutRunnable, DealerModeHmiConstants.EQ_SETTING_TIME_OUT);
                break;
            default:
                mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SERVICE_MANAGER_SET_STATUS_DEFAULT,
                        value);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to convert byte array to ASCII string.
     * @param data : Byte array.
     * @return String : Converted value.
     */
    private String byteArrayToAsciiString(byte[] data) {
        TraceLog.entryLog();
        /**
         * Below is the logic to remove the first three elements from array which consist of
         * eng mode id and data length
         */
        byte[] valueArray = Arrays.copyOfRange(data,
                DealerModeServiceConstants.DATA_LENGTH_TO_EXCLUDE, data.length);

        String retString = "";
        retString = new String(valueArray, StandardCharsets.US_ASCII); // for US-ASCII conversion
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
}