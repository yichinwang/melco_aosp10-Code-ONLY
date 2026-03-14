/**
 * @file      Dt25InfoData.java
 * @brief     Dt25InfoData.java contains InfoCode for Vehicle Model DT25.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Akshay K B
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import java.util.HashMap;

/**
 * @brief Dt25InfoData contains InfoCode for Vehicle Model DT25.
 */
public class Dt25InfoData extends DefaultInfoCode {

    /**
     * @brief Default constructor for Dt25InfoData
     */
    public Dt25InfoData() {
        prepareAllDataForDtVehicle();
    }

    /**
     * @brief Method to prepare all data for Vehicle model DT25.
     */
    private void prepareAllDataForDtVehicle() {
        prepareMediaInfoIdList();
        prepareDirectionIdList();
        preparePhoneInfoCodeId();
        prepareCenterInfoCodeId();
        prepareLeftArrowInfoCodeId();
        prepareRightArrowInfoCodeId();
    }

    /**
     * @brief Method to return actual Direction id map.
     */
    @Override
    protected void prepareDirectionIdList() {
        mDirectionId = new HashMap<>();
        mDirectionId.put(IpcManagerConstants.GcherokeeDirection.CMP_N,
                IpcServiceManagerConstants.GcherokeeDirectionId.NORTH);
        mDirectionId.put(IpcManagerConstants.GcherokeeDirection.CMP_N_E,
                IpcServiceManagerConstants.GcherokeeDirectionId.NORTH_EAST);
        mDirectionId.put(IpcManagerConstants.GcherokeeDirection.CMP_E,
                IpcServiceManagerConstants.GcherokeeDirectionId.EAST);
        mDirectionId.put(IpcManagerConstants.GcherokeeDirection.CMP_S_E,
                IpcServiceManagerConstants.GcherokeeDirectionId.SOUTH_EAST);
        mDirectionId.put(IpcManagerConstants.GcherokeeDirection.CMP_S,
                IpcServiceManagerConstants.GcherokeeDirectionId.SOUTH);
        mDirectionId.put(IpcManagerConstants.GcherokeeDirection.CMP_S_W,
                IpcServiceManagerConstants.GcherokeeDirectionId.SOUTH_WEST);
        mDirectionId.put(IpcManagerConstants.GcherokeeDirection.CMP_W,
                IpcServiceManagerConstants.GcherokeeDirectionId.WEST);
        mDirectionId.put(IpcManagerConstants.GcherokeeDirection.CMP_N_W,
                IpcServiceManagerConstants.GcherokeeDirectionId.NORTH_WEST);
        mDirectionId.put(IpcManagerConstants.GcherokeeDirection.NONE,
                IpcServiceManagerConstants.GcherokeeDirectionId.NONE);
        mDirectionId.put(IpcManagerConstants.GcherokeeDirection.SNA,
                IpcServiceManagerConstants.GcherokeeDirectionId.SNA);
    }

    /**
     * @brief Method to return Media actual info id list queue
     */
    @Override
    protected void prepareMediaInfoIdList() {
        mMediaInfoCodeId = new HashMap<>();
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.FM,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.FM);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AM,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.AM);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.USB1,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.USB1);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.USB2,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.USB2);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.USB3,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.USB3);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.BLUETOOTH,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.BLUETOOTH);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.DAB,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.DAB);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.SAT,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.SAT);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AUX,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.AUX);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.APPS,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.APPS);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.ANDROID_AUTO,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.ANDROID_AUTO);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.CAR_PLAY,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.APPLE_CAR_PLAY);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.HU_LOCKED,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.LOCKED_RADIO);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.MUTE,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.MUTE);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AUDIO_OFF,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.AUDIO_OFF);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.UNKNOWN_SOURCE,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.UNKNOWN_SOURCE);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.AMAZON_ALEXA);
    }

    /**
     * @brief Method to return Phone actual info id list queue.
     */
    @Override
    protected void preparePhoneInfoCodeId() {
        mPhoneInfoCodeId = new HashMap<>();
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee.NO_TEXT,
                IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.NO_TEXT);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL,
                IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.INCOMING_CALL);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL_ON_CARPLAY,
                IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.INCOMING_CALL_ON_CARPLAY);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING,
                IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.CALL_ACTIVE_OR_CALLING);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING_ON_CARPLAY,
                IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.CALL_ACTIVE_OR_CALLING_ON_CARPLAY);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee.PHONE_NAME,
                IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.PHONE_NAME);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee.CONTACT_NAME_OR_PHONE_NUMBER,
                IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.CONTACT_NAME_OR_PHONE_NUMBER);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee.SECOND_PHONE_INCOMING_CALL,
                IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.SECOND_PHONE_INCOMING_CALL);

    }

    /**
     * @brief Method to return center cluster button actual info id list queue.
     */
    protected void prepareCenterInfoCodeId() {
        mCenterButtonId = new HashMap<>();
        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.FM,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AM,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.USB1,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.USB2,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.USB3,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.BLUETOOTH,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.DAB,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.SAT,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AUX,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.ANDROID_AUTO,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.CAR_PLAY,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.BAIDU_CAR_LIFE,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.HU_LOCKED,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.MUTE,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.UNMUTE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AUDIO_OFF,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.UNKNOWN_SOURCE,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.TRANSFER_CALL_TO_DEVICE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL_ON_CARPLAY,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.TRANSFER_CALL_TO_DEVICE);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING_ON_CARPLAY,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.EACALL_TYPE + ""
                        + IpcServiceManagerConstants.ClusterStatus.EA_CALL,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);
    }

    /**
     * @brief Method to return lesft arrow cluster button actual info id list queue.
     */
    protected void prepareLeftArrowInfoCodeId() {
        mLeftArrowId = new HashMap<>();
        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.FM,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PRESET_MINUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AM,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PRESET_MINUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.USB1,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PREVIOUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.USB2,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PREVIOUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.USB3,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PREVIOUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.BLUETOOTH,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PREVIOUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.DAB,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PRESET_MINUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.SAT,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PRESET_MINUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AUX,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.ANDROID_AUTO,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PREVIOUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.CAR_PLAY,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PREVIOUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.BAIDU_CAR_LIFE,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PREVIOUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PREVIOUS);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.HU_LOCKED,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.MUTE,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AUDIO_OFF,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.UNKNOWN_SOURCE,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL_ON_CARPLAY,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING_ON_CARPLAY,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.EACALL_TYPE + ""
                        + IpcServiceManagerConstants.ClusterStatus.EA_CALL,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);
    }

    /**
     * @brief Method to return right arrow cluster button actual info id list queue.
     */
    protected void prepareRightArrowInfoCodeId() {
        mRightArrowId = new HashMap<>();
        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.FM,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PRESET_PLUS);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AM,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PRESET_PLUS);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.USB1,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.NEXT);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.USB2,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.NEXT);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.USB3,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.NEXT);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.BLUETOOTH,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.NEXT);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.DAB,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PRESET_PLUS);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.SAT,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PRESET_PLUS);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AUX,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.ANDROID_AUTO,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.NEXT);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.CAR_PLAY,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.NEXT);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.BAIDU_CAR_LIFE,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.NEXT);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.NEXT);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.HU_LOCKED,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.MUTE,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AUDIO_OFF,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.UNKNOWN_SOURCE,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL_ON_CARPLAY,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE + ""
                        + IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING_ON_CARPLAY,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.EACALL_TYPE + ""
                        + IpcServiceManagerConstants.ClusterStatus.EA_CALL,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);
    }


    /**
     * @brief Method to Vehicle Model name
     * @return : vehicle model
     */
    @Override
    public String getModelName() {
        return IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25;
    }

}
