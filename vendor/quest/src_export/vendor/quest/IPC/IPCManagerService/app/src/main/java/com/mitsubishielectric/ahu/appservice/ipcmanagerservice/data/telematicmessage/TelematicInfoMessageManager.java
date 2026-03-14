/**
 * @file TelematicInfoMessageManager.java
 * @brief TelematicInfoMessageManager contains functionality to communicate
 *        between IpcManagerService service and other applications.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.ismmanager.IpcIsmManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio.MxAudioTelematicRequest;

/**
 * @breif This class format Telematic request object for V-CPU .
 */
public class TelematicInfoMessageManager extends RequestManager {

    /**
     * Instance of TelematicInfoMessageManager.
     */
    private static TelematicInfoMessageManager sTelematicInfoMessageManager;

    /**
     * @brief VehicleSettingsManager default constructor
     */
    private TelematicInfoMessageManager() {}

    /**
     * @brief get instance of VehicleSettingsManager
     * @return instance of VehicleSettingsManager
     */
    public static TelematicInfoMessageManager getInstance() {
        synchronized (TelematicInfoMessageManager.class) {
            if (sTelematicInfoMessageManager == null) {
                sTelematicInfoMessageManager = new TelematicInfoMessageManager();
            }
        }
        return sTelematicInfoMessageManager;
    }

    /**
     * @brief Method to format the message to required V-CPU message.
     * @param message Contains Telematic request object.
     * @return TelematicInfoMessageRequest for V-CPU
     */
    public AbstractCommand prepareTelematicMsg(IpcRequestData message) {
        entryLog();
        AbstractCommand request;
        request = prepareTelematicRequest(message);
        exitLog();
        return request;
    }

    /**
     * @brief Method to format the message to required V-CPU message.
     * @param message Contains Telematic request object.
     * @return TelematicInfoMessageRequest for V-CPU
     */
    public AbstractCommand prepareInfoCode(IpcRequestData message) {
        entryLog();
        exitLog();
        return prepareInfoCodeRequest(message);
    }

    /**
     * @brief Method to format the message to required V-CPU message.
     * @param message Contains Telematic request object.
     * @return AbstractCommand for V-CPU
     */
    public AbstractCommand prepareClusterButtonInfoCode(IpcRequestData message) {
        entryLog();
        exitLog();
        return prepareAudioClusterButtonInfoCodeRequest(message);
    }


    /**
     * @brief Method to call when service connection is successfully connected to
     *        VehicleConfigService.
     */
    @Override
    public void vehicleConfigServiceBinderReceived() {
        entryLog();
        mIsMediumClusterDisplay = checkDisplayIsMedium(getClusterDisplayTypeValue());
        exitLog();
    }

    /**
     * @brief Method to be reformat input message.
     * @param message message data to be formatted.
     * @return Required TelematicInfoMessageRequest data.
     */
    private AbstractCommand prepareTelematicRequest(IpcRequestData message) {

        AbstractCommand request;
        TelematicInfoMessage mTlmInfoMessage = (TelematicInfoMessage) message;

        mLogUtility.debug(IpcServiceManagerConstants.CURRENT_PROCESSING_TELEMATIC_ACTUAL_DATA,
                mTlmInfoMessage.toString());

        Byte actualInfo = getActualInfoCode(mTlmInfoMessage.getInfoCode(),
                mTlmInfoMessage.getRequestType());

        if (actualInfo == null) {
            request = null;
        } else {

            String firstMsg = mTlmInfoMessage.getFirstMessage();
            String secMsg = mTlmInfoMessage.getSecondMessage();
            String thirdMsg = mTlmInfoMessage.getThirdMessage();

            String msg = "Telimatic actual data : " + firstMsg + " " + secMsg + " " + thirdMsg;
            mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_ACTUAL_MESSAGE_DATA_LOG, msg);

            if (Util.getInstance().isVehicleCherokee() || Util.getInstance().isVehicleDt25()) {
                request = TelematicRequestProvider.Builder
                        .getCherokeeTelematicBuilder()
                        .setFirstMessage(firstMsg)
                        .setSecondMessage(secMsg)
                        .setThirdMessage(thirdMsg)
                        .build();
            } else if (Util.getInstance().isVehicleMx() || Util.getInstance().isVehicleDuv()) {
                request = TelematicRequestProvider.Builder
                        .getMxAudioBuilder()
                        .setmFirstMessage(firstMsg)
                        .setmSecondMessage(secMsg)
                        .setmThirdMessage(thirdMsg)
                        .build();
            } else {
                request = TelematicRequestProvider.Builder.getTelematicBuilder()
                        .setInfoCode(actualInfo)
                        .setDisplayType(mIsMediumClusterDisplay)
                        .setmFirstMessage(firstMsg)
                        .setmSecondMessage(secMsg)
                        .setmThirdMessage(thirdMsg)
                        .build();

                int frameTime = request.getFrameTime();
                mLogUtility.info(IpcServiceManagerConstants.CURRENT_TELEMATIC_MESSAGE_FRAME_COUNT,
                        frameTime);
            }
        }

        return request;
    }

    /**
     * @brief Method to be reformat info code request.
     * @param message message data to get info code to be formatted.
     * @return Required TelematicInfoMessageRequest data.
     */
    private AbstractCommand prepareInfoCodeRequest(IpcRequestData message) {
        TelematicInfoMessage mMsgRequest = (TelematicInfoMessage) message;
        AbstractCommand request;

        mLogUtility.debug(IpcServiceManagerConstants.CURRENT_PROCESSING_TELEMATIC_ACTUAL_DATA,
                mMsgRequest.toString());
        Byte actualInfo = getActualInfoCode(mMsgRequest.getInfoCode(), mMsgRequest.getRequestType());
        if (actualInfo == null) {
            request = null;
        } else {

            if (Util.getInstance().isVehicleCherokee() || Util.getInstance().isVehicleDt25()) {
                request = TelematicRequestProvider.Builder
                        .getCherokeeTelematicBuilder()
                        .setSubCommand(VCpuCommands.SUBCMD_CMD_TELEMATICS_INFO_CODE_REQ)
                        .setInfoCode(actualInfo)
                        .build();
            } else if (Util.getInstance().isVehicleMx() || Util.getInstance().isVehicleDuv()) {
                request = MxAudioTelematicRequest.Builder.newInstance()
                        .setSubCommand(VCpuCommands.SUBCMD_CMD_TELEMATICS_INFO_CODE_REQ)
                        .setInfoCode(actualInfo)
                        .build();

            } else {
                request = TelematicRequestProvider.Builder
                        .getTelematicBuilder()
                        .setInfoCode(actualInfo)
                        .build();
            }

            String msg = "Telimatic info code request : " + actualInfo;
            mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_ACTUAL_MESSAGE_DATA_LOG, msg);
        }

        return request;
    }

    /**
     * @brief Method to be reformat info code request of cluster button.
     * @param message message data to get info code.
     * @return Required AbstractCommand data.
     */
    private AbstractCommand prepareAudioClusterButtonInfoCodeRequest(IpcRequestData message) {
        entryLog();
        TelematicInfoMessage mMsgRequest = (TelematicInfoMessage) message;

        mLogUtility.debug(IpcServiceManagerConstants.CURRENT_PROCESSING_TELEMATIC_ACTUAL_DATA,
                "Cluster button : " + mMsgRequest.toString());
        String clusterInfoCodeKey;
        if (IpcIsmManager.getInstance().isEaCall()) {
            clusterInfoCodeKey = IpcServiceManagerConstants.MessageDataType.EACALL_TYPE + ""
                    + IpcServiceManagerConstants.ClusterStatus.EA_CALL;
        } else {
            clusterInfoCodeKey = mMsgRequest.getRequestType() + "" + mMsgRequest.getInfoCode();
        }
        AbstractCommand request = prepareClusterButtonRequest(clusterInfoCodeKey);

        exitLog();
        return request;
    }
}
