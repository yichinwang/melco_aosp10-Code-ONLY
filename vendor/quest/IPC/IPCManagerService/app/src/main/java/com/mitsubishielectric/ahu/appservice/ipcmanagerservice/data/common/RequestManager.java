/**
 * @file      RequestManager.java
 * @brief     RequestManager class to provide the parent manager class details details.
 * @see com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.ismmanager.IpcIsmManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicRequestProvider;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhoneInfoMessageForCherokeeAndMx;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.exceptions.DataInitializationError;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Parent class for all the request manager
 */
public abstract class RequestManager {

    /**
     * Instance of logdog initialization.
     */
    protected LogUtility mLogUtility;

    /**
     * Variable to store current display is medium or  not.
     */
    protected boolean mIsMediumClusterDisplay;

    /**
     * Member variable to hold the instance of  VehicleCfgManager.
     */
    private VehicleCfgManager mVehicleCfgManager;

    /**
     * @brief Default constructor.
     */
    protected RequestManager() {
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get the actual info code.
     * @param infoCode Position of info code.
     * @param type Message type.
     * @return Actual info code.
     */
    protected Byte getActualInfoCode(int infoCode, int type) {
        Byte actualInfo;
        try {
            actualInfo = Util.getInstance().getActualInfoCode(infoCode, type);
        } catch (DataInitializationError e) {
            TraceLog.exceptionLog(IpcServiceManagerConstants.TAG, e);
            actualInfo = null;
        }
        return actualInfo;
    }

    /**
     * @brief Method to get the clear command for given message type.
     * @param type Message type.
     * @return Clear cmd request data.
     */
    public AbstractCommand getClearCommand(int type) {
        AbstractCommand request;
        switch (type) {
            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO:
            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA:
                request = getAudioClearRequest(type);
                break;

            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE:
            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_DETAILS:
            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_BROWSER:
                request = getTelematicClearCmd(type);
                break;

            default:
                request = null;
        }
        return request;
    }

    /**
     * @brief Method to provide the clear command for the Telematic request.
     * @param type Message type.
     * @return Abstract command.
     */
    private AbstractCommand getTelematicClearCmd(int type) {
        Byte actualInfo = getActualInfoCode(Util.getInstance()
                .getClearInfoCode(type), type);
        AbstractCommand request = null;
        if (actualInfo != null) {
            request = TelematicRequestProvider.Builder
                    .getTelematicBuilder()
                    .setInfoCode(actualInfo)
                    .build();
        }
        return request;
    }

    /**
     * @breif Method to provide the cleat command for the Audio on the
     *        basis of vehicle type.
     *        Method will return Null if the vehicle is of Cherokee.
     * @param type Message type.
     * @return Abstract command.
     */
    private AbstractCommand getAudioClearRequest(int type) {
        AbstractCommand request;
        if (Util.getInstance().isVehicleCherokee()) {
            request = null;
        } else {
            Byte actualInfo = getActualInfoCode(Util.getInstance()
                    .getClearInfoCode(type), type);
            if (actualInfo != null) {
                request = TelematicRequestProvider.Builder
                        .getTelematicBuilder()
                        .setInfoCode(actualInfo)
                        .build();
            } else {
                request = null;
            }
        }
        return request;
    }

    /**
     * @brief Method to be reformat info code request of cluster button for vehicle WL and MX.
     * @param message message data to get info code.
     * @return Required AbstractCommand data.
     */
    protected AbstractCommand prepareClusterButtonInfoCodeRequest(IpcRequestData message) {
        entryLog();
        PhoneInfoMessageForCherokeeAndMx mPhoneInfoMessage = (PhoneInfoMessageForCherokeeAndMx) message;

        mLogUtility.debug(IpcServiceManagerConstants.CURRENT_PROCESSING_TELEMATIC_ACTUAL_DATA,
                "Cluster button : " + mPhoneInfoMessage.toString());
        String clusterButtonKey = null;
        if (IpcIsmManager.getInstance().isEaCall()) {
            clusterButtonKey = IpcServiceManagerConstants.MessageDataType.EACALL_TYPE + ""
                    + IpcServiceManagerConstants.ClusterStatus.EA_CALL;
        } else {
            int clusterInfoCode = getClusterInfoCode(mPhoneInfoMessage);
            if (clusterInfoCode != IpcServiceManagerConstants.INVALID_INT_VALUE) {
                clusterButtonKey = message.getRequestType() + "" + clusterInfoCode;
            }
        }
        AbstractCommand request = prepareClusterButtonRequest(clusterButtonKey);
        exitLog();
        return request;
    }

    /**
     * @brief Method to prepare request of cluster button for vehicle WL and MX.
     * @param key Key to get Cluster button Byte code from HashMap.
     * @return Required AbstractCommand data.
     */
    protected AbstractCommand prepareClusterButtonRequest(String key) {
        entryLog();
        AbstractCommand request = null;
        try {
            if (Util.getInstance().isSteeringWheelControlAvailable() && key != null
                    && Util.getInstance().getCenterClusterButton(key) != null
                    && Util.getInstance().getLeftArrowClusterButton(key) != null
                    && Util.getInstance().getRightArrowClusterButton(key) != null) {
                request = TelematicRequestProvider.Builder
                        .getClusterButtonRequestBuilder()
                        .setCenterClusterButtonInfo(Util.getInstance().getCenterClusterButton(key))
                        .setLeftArrowClusterButtonInfo(Util.getInstance().getLeftArrowClusterButton(key))
                        .setRightArrowClusterButtonInfo(Util.getInstance().getRightArrowClusterButton(key))
                        .build();
            }
        } catch (DataInitializationError dataInitializationError) {
            TraceLog.exceptionLog("prepareClusterButtonInfoCodeRequest() info code null",
                    dataInitializationError);
        }
        exitLog();
        return request;
    }

    /**
     * @brief Method to get info-code for cluster button for vehicle MX and WL.
     */
    protected int getClusterInfoCode(PhoneInfoMessageForCherokeeAndMx mPhoneInfoMessage) {
        entryLog();
        int info1 = IpcServiceManagerConstants.INVALID_INT_VALUE;
        int info2 = IpcServiceManagerConstants.INVALID_INT_VALUE;
        int info3 = IpcServiceManagerConstants.INVALID_INT_VALUE;
        int infoCode = IpcServiceManagerConstants.INVALID_INT_VALUE;

        if (mPhoneInfoMessage.getPhoneData1() != null) {
            info1 = mPhoneInfoMessage.getPhoneData1().getInfoCode();
        }

        if (mPhoneInfoMessage.getPhoneData2() != null) {
            info2 = mPhoneInfoMessage.getPhoneData2().getInfoCode();
        }

        if (mPhoneInfoMessage.getPhoneData3() != null) {
            info3 = mPhoneInfoMessage.getPhoneData3().getInfoCode();
        }

        if (info1 == IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING
                || info2 == IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING
                || info3 == IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING) {
            infoCode = IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING;
        } else if (info1 == IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL
                || info2 == IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL
                || info3 == IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL) {
            infoCode = IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL;
        } else if (info1 == IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL_ON_CARPLAY
                || info2 == IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL_ON_CARPLAY
                || info3 == IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL_ON_CARPLAY) {
            infoCode = IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL_ON_CARPLAY;
        } else if (info1 == IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING_ON_CARPLAY
                || info2 == IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING_ON_CARPLAY
                || info3 == IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING_ON_CARPLAY) {
            infoCode = IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING_ON_CARPLAY;
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.CURRENT_PROCESSING_TELEMATIC_ACTUAL_DATA,
                    "Cluster button invalid phone info code " + infoCode);
        }
        exitLog();
        return infoCode;
    }


    /**
     * @brief Method to call when service connection is successfully connected to
     *        VehicleConfigService.
     */
    public abstract void vehicleConfigServiceBinderReceived();

    /**
     * @brief Method to get Cluster display type.
     */
    protected int getClusterDisplayTypeValue() {
        VCByte mClusterDisplayType = new VCByte();
        mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy.CLUSTER_DISPLAY_TYPE,
                mClusterDisplayType);
        int mClusterDisplayTypeValue = mClusterDisplayType.value;

        mLogUtility.debug(IpcServiceManagerConstants.CLUSTER_DISPLAY_TYPE,
                mClusterDisplayTypeValue);
        return mClusterDisplayTypeValue;
    }

    /**
     * @brief Method to check if current display is Medium display or not.
     * @param displayValue Contains value for display fom V-CPU.
     * @return Is medium display value or not.
     */
    protected boolean checkDisplayIsMedium(int displayValue) {
        return displayValue == IpcServiceManagerConstants.ClusterDisplayType.MEDIUM_DISPLAY;
    }

}
