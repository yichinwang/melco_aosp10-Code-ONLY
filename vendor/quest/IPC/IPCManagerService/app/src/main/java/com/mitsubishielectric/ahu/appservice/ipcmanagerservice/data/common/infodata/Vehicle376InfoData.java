/**
 * @file      Vehicle376InfoData.java
 * @brief     Vehicle376InfoData contains InfoCode for Vehicle Model 376.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import java.util.HashMap;

/**
 * @brief Vehicle376InfoData contains InfoCode for Vehicle Model 376.
 */
public class Vehicle376InfoData extends DefaultInfoCode {

    /**
     * @brief Default constructor for Vehicle376InfoData
     */
    public Vehicle376InfoData() {
        prepareAllDataFor376Vehicle();
    }

    /**
     * @brief Method to prepare all data for Vehicle model 376.
     */
    private void prepareAllDataFor376Vehicle() {
        prepareMediaInfoIdList();
        super.prepareDirectionIdList();
        super.preparePhoneInfoCodeId();
        super.preparePhoneBrowsingInfoCodeId();
        super.prepareTurnByTurnInfoCodeId();
        super.prepareTurnByTurnPictogramId();
        super.prepareTurnByTurnUnit();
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
                IpcServiceManagerConstants.MediaInfoCodeId.ANDROID_AUTO);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.CAR_PLAY,
                IpcServiceManagerConstants.MediaInfoCodeId.APPLE_CAR_PLAY);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.MUTE,
                IpcServiceManagerConstants.MediaInfoCodeId.MUTE);
    }

    /**
     * @brief Method to Vehicle Model name
     * @return : vehicle model
     */
    @Override
    public String getModelName() {
        return IpcServiceManagerConstants.VehicleModel.VEHICLE_376;
    }
}
