/**
 * @file      PromasterInfoCode.java
 * @brief     PromasterInfoCode contains InfoCode for Promaster Vehicle.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Devaraju B S
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import java.util.HashMap;

/**
 * @brief PromasterInfoCode contains InfoCode for Vehicle Model Promaster.
 */
public class PromasterInfo extends DefaultInfoCode {

    /**
     * @brief Default constructor for Promaster Vehicle
     */
    public PromasterInfo() {
        prepareAllDataForPromasterVehicle();
    }

    /**
     * @brief Method to prepare all data for Vehicle model Promaster.
     */
    private void prepareAllDataForPromasterVehicle() {
        prepareMediaInfoIdList();
        super.prepareDirectionIdList();
        super.preparePhoneInfoCodeId();
        super.preparePhoneBrowsingInfoCodeId();
    }

    /**
     * @brief Method to return Media actual info id list queue
     */
    @Override
    protected void prepareMediaInfoIdList() {
        mMediaInfoCodeId = new HashMap<>();
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.SEEKING,
                IpcServiceManagerConstants.MediaInfoCodeId.SEEKING);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                IpcServiceManagerConstants.MediaInfoCodeId.CLEAR_AUDIO);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.FM,
                IpcServiceManagerConstants.MediaInfoCodeId.FM);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AM,
                IpcServiceManagerConstants.MediaInfoCodeId.AM);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.USB1,
                IpcServiceManagerConstants.MediaInfoCodeId.USB1);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.USB2,
                IpcServiceManagerConstants.MediaInfoCodeId.USB2);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.SDCARD,
                IpcServiceManagerConstants.MediaInfoCodeId.SDCARD);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.BLUETOOTH,
                IpcServiceManagerConstants.MediaInfoCodeId.BLUETOOTH);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.IPOD,
                IpcServiceManagerConstants.MediaInfoCodeId.IPOD);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AUX,
                IpcServiceManagerConstants.MediaInfoCodeId.AUX);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.OTHER,
                IpcServiceManagerConstants.MediaInfoCodeId.CLEAR_AUDIO);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.ANDROID_AUTO,
                IpcServiceManagerConstants.MediaInfoCodeIdForPromaster.ANDROID_AUTO);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.CAR_PLAY,
                IpcServiceManagerConstants.MediaInfoCodeIdForPromaster.APPLE_CAR_PLAY);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.SAT,
                IpcServiceManagerConstants.MediaInfoCodeId.SAT);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.BAIDU_CAR_LIFE,
                IpcServiceManagerConstants.MediaInfoCodeIdForPromaster.BAIDU_CAR_LIFE);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.MUTE,
                IpcServiceManagerConstants.MediaInfoCodeIdForPromaster.MUTE);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.DAB,
                IpcServiceManagerConstants.MediaInfoCodeId.DAB);
    }



    /**
     * @brief Method to Vehicle Model name
     * @return : vehicle model
     */
    @Override
    public String getModelName() {
        return IpcServiceManagerConstants.VehicleModel.PROMASTER;
    }
}
