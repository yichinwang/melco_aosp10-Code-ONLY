/**
 * @file      DucatoInfoData.java
 * @brief     DucatoInfoData contains InfoCode for Vehicle Model Ducato.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import java.util.HashMap;

/**
 * @brief DucatoInfoData contains InfoCode for Vehicle Model Ducato.
 */
public class DucatoInfoData extends DefaultInfoCode {

    /**
     * @brief Default constructor for DucatoInfoData.
     */
    public DucatoInfoData() {
        prepareAllDataForDucato();
    }

    /**
     * @brief Method to prepare data for DucatoInfoData
     */
    private void prepareAllDataForDucato() {
        super.prepareDirectionIdList();
        prepareMediaInfoIdList();
        super.preparePhoneInfoCodeId();
        super.preparePhoneBrowsingInfoCodeId();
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
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.DAB,
                IpcServiceManagerConstants.MediaInfoCodeId.DAB);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.SAT,
                IpcServiceManagerConstants.MediaInfoCodeId.SAT);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.IPOD,
                IpcServiceManagerConstants.MediaInfoCodeId.IPOD);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AUX,
                IpcServiceManagerConstants.MediaInfoCodeId.AUX);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.APPS,
                IpcServiceManagerConstants.MediaInfoCodeIdForDucatoAndTipo.APPS);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.ANDROID_AUTO,
                IpcServiceManagerConstants.MediaInfoCodeIdForDucatoAndTipo.ANDROID_AUTO);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.CAR_PLAY,
                IpcServiceManagerConstants.MediaInfoCodeIdForDucatoAndTipo.APPLE_CAR_PLAY);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.MUTE,
                IpcServiceManagerConstants.MediaInfoCodeIdForDucatoAndTipo.MUTE);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.OTHER,
                IpcServiceManagerConstants.MediaInfoCodeId.CLEAR_AUDIO);
    }


    /**
     * @brief Method to Media infocode
     * @return : media infocode
     */
    @Override
    public Byte getMediaInfoCode(Integer info) {
        return mMediaInfoCodeId.get(info);
    }

    /**
     * @brief Method to Vehicle Model name
     * @return : vehicle model
     */
    @Override
    public String getModelName() {
        return IpcServiceManagerConstants.VehicleModel.DUCATO;
    }

}
