package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import java.util.HashMap;

public class ToroMcaInfoData extends DefaultInfoCode {

    /**
     * @brief Default constructor for ToroInfoData
     */
    public ToroMcaInfoData() {
        prepareAllDataForToroMca();
    }

    /**
     * @brief Method to prepare all data for ToroMCA.
     */
    private void prepareAllDataForToroMca() {
        prepareDirectionIdList();
        prepareMediaInfoIdList();
        preparePhoneInfoCodeId();
        preparePhoneBrowsingInfoCodeId();
    }

    /**
     * @brief Method to return Media actual info id list queue
     */
    @Override
    protected void prepareMediaInfoIdList() {
        mMediaInfoCodeId = new HashMap<>();
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                IpcServiceManagerConstants.MediaInfoCodeId.CLEAR_AUDIO);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.SEEKING,
                IpcServiceManagerConstants.MediaInfoCodeId.SEEKING);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.FM,
                IpcServiceManagerConstants.MediaInfoCodeId.FM);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AM,
                IpcServiceManagerConstants.MediaInfoCodeId.AM);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.USB1,
                IpcServiceManagerConstants.MediaInfoCodeId.USB1);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.USB2,
                IpcServiceManagerConstants.MediaInfoCodeId.USB2);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.BLUETOOTH,
                IpcServiceManagerConstants.MediaInfoCodeId.BLUETOOTH);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.DAB,
                IpcServiceManagerConstants.MediaInfoCodeId.DAB);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.SAT,
                IpcServiceManagerConstants.MediaInfoCodeId.SAT);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.IPOD,
                IpcServiceManagerConstants.MediaInfoCodeId.IPOD);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AUX,
                IpcServiceManagerConstants.MediaInfoCodeId.AUX);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.OTHER,
                IpcServiceManagerConstants.MediaInfoCodeId.CLEAR_AUDIO);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.ANDROID_AUTO,
                IpcServiceManagerConstants.MediaInfoCodeId.ANDROID_AUTO);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.CAR_PLAY,
                IpcServiceManagerConstants.MediaInfoCodeId.APPLE_CAR_PLAY);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.MUTE,
                IpcServiceManagerConstants.MediaInfoCodeId.MUTE);
    }

    /**
     * @brief Method to return Phone browsing actual info id list queue.
     */
    @Override
    protected void preparePhoneBrowsingInfoCodeId() {
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .CLEAR_BROWSING,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.CLEAR_BROWSING);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .FULL_LIST_LAST_CALL,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.FULL_LIST_LAST_CALL);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .UPDATE_ROW_LAST_CALL,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.UPDATE_ROW_LAST_CALL);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .LAST_MULTI_FRAME_LAST_CALL,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.LAST_MULTI_FRAME_LAST_CALL);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .INFORMATION_NOT_AVAILABLE,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.INFORMATION_NOT_AVAILABLE);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .EMPTY_CALL_LIST,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.EMPTY_CALL_LIST);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .SHOW_BROWSING,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.SHOW_BROWSING);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .EXIT_BROWSING,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.EXIT_BROWSING);
        mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .OTHER,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.EXIT_BROWSING);
    }


    /**
     * @brief Method to Vehicle Model name
     * @return : vehicle model
     */
    @Override
    public String getModelName() {
        return IpcServiceManagerConstants.VehicleModel.TORO_MCA;
    }
}

