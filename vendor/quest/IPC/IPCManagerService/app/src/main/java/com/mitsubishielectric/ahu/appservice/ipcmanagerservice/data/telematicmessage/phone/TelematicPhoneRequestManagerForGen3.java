/**
 * @file      TelematicPhoneRequestManagerForGen3.java
 * @brief     TelematicPhoneRequestManagerForGen3 contains functionality to communicate
 *            between IpcManagerService service and other applications.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicRequestProvider;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

/**
 * @breif This class format Telematic phone request object for V-CPU .
 */
public class TelematicPhoneRequestManagerForGen3 extends RequestManager {

    /**
     * Instance of TelematicPhoneRequestManagerForGen3.
     */
    private static TelematicPhoneRequestManagerForGen3 sTelematicPhoneMessageManager;

    /**
     * @brief TelematicAudioRequestManagerForGen3 default constructor
     */
    private TelematicPhoneRequestManagerForGen3() {}

    /**
     * @brief Method to get instance of TelematicPhoneRequestManagerForGen3
     * @return instance of TelematicPhoneRequestManagerForGen3
     */
    public static TelematicPhoneRequestManagerForGen3 getInstance() {
        synchronized (TelematicPhoneRequestManagerForGen3.class) {
            if (sTelematicPhoneMessageManager == null) {
                sTelematicPhoneMessageManager = new TelematicPhoneRequestManagerForGen3();
            }
        }
        return sTelematicPhoneMessageManager;
    }

    /**
     * @brief Method to format the message to required V-CPU message.
     * @param requestData Contains Telematic request object.
     * @return Request for V-CPU
     */
    public AbstractCommand prepareInfoCodeRequest(IpcRequestData requestData) {
        entryLog();
        AbstractCommand infocodeRequest;
        PhoneInfoMessageForCherokeeAndMx mMsgRequest = (PhoneInfoMessageForCherokeeAndMx) requestData;
        Byte callStatus;
        if (mMsgRequest.getPhoneData1().getInfoCode() == IpcManagerConstants
                .PhoneInfoCodeForCherokee.INCOMING_CALL
                || mMsgRequest.getPhoneData1().getInfoCode() == IpcManagerConstants
                .PhoneInfoCodeForCherokee.INCOMING_CALL_ON_CARPLAY) {
            callStatus = IpcServiceManagerConstants.CallStatus.ACTIVE;
        } else {
            callStatus = IpcServiceManagerConstants.CallStatus.NOT_ACTIVE;
        }
        infocodeRequest = TelematicRequestProvider.Builder
                .getDjDtD2PhoneRequestBuilder()
                .setSubCmd(VCpuCommands.SUBCMD_CMD_TELEMATICS_CALL_STATUS)
                .setInfoCode(callStatus)
                .build();
        mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_ACTUAL_MESSAGE_DATA_LOG,
                "Call Status" + callStatus);

        exitLog();
        return infocodeRequest;
    }

    /**
     * @brief Method to format the message to required V-CPU message.
     * @param message Contains Telematic request object.
     * @return Request for V-CPU
     */
    public AbstractCommand prepareTelematicRequest(IpcRequestData message) {
        entryLog();
        AbstractCommand request;
        request = prepareRequest(message);
        exitLog();
        return request;
    }

    /**
     * @brief Method to be reformat input message.
     * @param message message data to be formatted.
     * @return Required TelematicInfoMessageRequest data.
     */
    private AbstractCommand prepareRequest(IpcRequestData message) {
        entryLog();
        AbstractCommand request = null;
        PhoneInfoMessageForCherokeeAndMx mPhoneInfoMessage = (PhoneInfoMessageForCherokeeAndMx) message;

        if (mPhoneInfoMessage != null) {
            mLogUtility.debug(IpcServiceManagerConstants.CURRENT_PROCESSING_TELEMATIC_ACTUAL_DATA,
                    mPhoneInfoMessage.toString());
            request = TelematicRequestProvider.Builder.getDjDtD2PhoneRequestBuilder()
                    .setFirstMessage(mPhoneInfoMessage.getPhoneData1())
                    .setSecondMessage(mPhoneInfoMessage.getPhoneData2())
                    .setThirdMessage(mPhoneInfoMessage.getPhoneData3())
                    .build();
        }

        exitLog();
        return  request;
    }

    /**
     * @brief Method to call when service connection is successfully connected to
     *        VehicleConfigService.
     */
    @Override
    public void vehicleConfigServiceBinderReceived() {
        entryLog();
        exitLog();
    }
}
