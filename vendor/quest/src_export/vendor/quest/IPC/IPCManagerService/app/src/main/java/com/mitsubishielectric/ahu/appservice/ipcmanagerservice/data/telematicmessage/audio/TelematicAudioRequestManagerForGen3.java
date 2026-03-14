/**
 * @file      TelematicAudioRequestManagerForGen3.java
 * @brief     TelematicAudioRequestManagerForGen3 contains functionality to communicate
 *            between IpcManagerService service and other applications.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicInfoMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicRequestProvider;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

/**
 * @breif This class format Telematic audio request object for V-CPU .
 */
public class TelematicAudioRequestManagerForGen3 extends RequestManager {

    /**
     * Instance of TelematicAudioRequestManagerForGen3.
     */
    private static TelematicAudioRequestManagerForGen3 sTelematicAudioMessageManager;

    /**
     * @brief TelematicAudioRequestManagerForGen3 default constructor
     */
    private TelematicAudioRequestManagerForGen3() {}

    /**
     * @brief Method to get instance of TelematicAudioRequestManagerForGen3
     * @return instance of TelematicAudioRequestManagerForGen3
     */
    public static TelematicAudioRequestManagerForGen3 getInstance() {
        synchronized (TelematicAudioRequestManagerForGen3.class) {
            if (sTelematicAudioMessageManager == null) {
                sTelematicAudioMessageManager = new TelematicAudioRequestManagerForGen3();
            }
        }
        return sTelematicAudioMessageManager;
    }

    /**
     * @brief Method to format the message to required V-CPU message.
     * @param requestData Contains Telematic request object.
     * @param phonePopupSetting Value of phone popup setting.
     * @return Request for V-CPU
     */
    public AbstractCommand prepareInfoCodeRequest(IpcRequestData requestData, int phonePopupSetting) {
        entryLog();
        AbstractCommand infocodeRequest;
        TelematicInfoMessage mMsgRequest = (TelematicInfoMessage) requestData;
        Byte actualInfo = getActualInfoCode(mMsgRequest.getInfoCode(), mMsgRequest.getRequestType());
        if (actualInfo == null) {
            infocodeRequest = null;
        } else {
            Byte audioHighPriority;
            Byte audiMode;

            if (Util.getInstance().isVehicleRu()
                    && (mMsgRequest.getInfoCode() == IpcManagerConstants.MediaInfoCode.ANDROID_AUTO
                    || mMsgRequest.getInfoCode() == IpcManagerConstants.MediaInfoCode.CAR_PLAY)) {
                mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_ACTUAL_MESSAGE_DATA_LOG,
                        "RU23 processing");
                audioHighPriority = actualInfo;
                audiMode = IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.USB1;

            } else {

                if (mMsgRequest.getInfoCode() == IpcManagerConstants.MediaInfoCode.ANDROID_AUTO
                        || mMsgRequest.getInfoCode() == IpcManagerConstants.MediaInfoCode.CAR_PLAY
                        || mMsgRequest.getInfoCode() == IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA
                        || mMsgRequest.getInfoCode() == IpcManagerConstants.MediaInfoCode.MUTE) {
                    audioHighPriority = actualInfo;
                    audiMode = IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.SNA;
                } else {
                    audiMode = actualInfo;
                    audioHighPriority = IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.NONE;
                }

            }
            infocodeRequest = preparePhonePopupSettingRequest((byte) phonePopupSetting, audioHighPriority, audiMode);
            String msg = "PhonePopupSetting req " + "audioHighPriority" + audioHighPriority + "audiMode"
                    + audiMode + "phonePopupSetting" + phonePopupSetting;
            mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_ACTUAL_MESSAGE_DATA_LOG, msg);
        }

        exitLog();
        return infocodeRequest;
    }

    /**
     * @brief Method to format the message to required V-CPU message.
     * @param phonePopupSetting Contains phone popup setting status.
     * @param audioHighPriority Value of high priority audio.
     * @param audiMode Value of audio mode.
     * @return Request for V-CPU
     */
    public AbstractCommand preparePhonePopupSettingRequest(int phonePopupSetting,
                                                           Byte audioHighPriority, Byte audiMode) {
        entryLog();
        AbstractCommand infocodeRequest;
        infocodeRequest = TelematicRequestProvider.Builder
                .getDjDtD2InfoCodeRequestBuilder()
                .setPhonePopupSetting((byte) phonePopupSetting)
                .setAudioModeHighPriority(audioHighPriority)
                .setAudioMode(audiMode)
                .build();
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

            String msg = "Telimatic req : " + firstMsg + " " + secMsg + " " + thirdMsg;
            mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_ACTUAL_MESSAGE_DATA_LOG, msg);

            request = TelematicRequestProvider.Builder
                    .getDjDtD2AudioRequestBuilder()
                    .setFirstMessage(firstMsg)
                    .setSecondMessage(secMsg)
                    .setThirdMessage(thirdMsg)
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
