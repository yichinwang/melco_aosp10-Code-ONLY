/**
 * @file      DjD2InfoData.java
 * @brief     DjD2InfoData contains InfoCode for Vehicle Model DJ.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

/**
 * @brief DjD2InfoData contains InfoCode for Vehicle Model DJ.
 */
public class DjD2InfoData extends DefaultInfoCode {

    /**
     * @brief Default constructor for DjD2InfoData
     */
    public DjD2InfoData() {
        prepareAllDataForDjVehicle();
    }

    /**
     * @brief Method to prepare all data for Vehicle model DJ.
     */
    private void prepareAllDataForDjVehicle() {
        prepareMediaInfoIdList();
        prepareDirectionIdList();
        preparePhoneInfoCodeId();
        super.preparePhoneBrowsingInfoCodeId();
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
                IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.FM);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AM,
                IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.AM);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.USB1,
                IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.USB1);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.USB2,
                IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.USB2);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.USB3,
                IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.USB3);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.BLUETOOTH,
                IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.BLUETOOTH);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.DAB,
                IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.DAB);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.SAT,
                IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.SAT);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AUX,
                IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.AUX);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.APPS,
                IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.APPS);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.ANDROID_AUTO,
                IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.ANDROID_AUTO);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.CAR_PLAY,
                IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.APPLE_CAR_PLAY);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.HU_LOCKED,
                IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.HU_LOCKED);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.MUTE,
                IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.MUTE);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AUDIO_OFF,
                IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.AUDIO_OFF);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA,
                IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.AMAZON_ALEXA);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return Phone actual info id list queue.
     */
    @Override
    protected void preparePhoneInfoCodeId() {
        mPhoneInfoCodeId = new HashMap<>();
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee.NO_TEXT,
                IpcServiceManagerConstants.PhoneInfoCodeIdForGen3Model.NO_TEXT);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL,
                IpcServiceManagerConstants.PhoneInfoCodeIdForGen3Model.INCOMING_CALL);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING,
                IpcServiceManagerConstants.PhoneInfoCodeIdForGen3Model.CALL_ACTIVE_OR_CALLING);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee.CONTACT_NAME_OR_PHONE_NUMBER,
                IpcServiceManagerConstants.PhoneInfoCodeIdForGen3Model.CONTACT_NAME_OR_PHONE_NUMBER);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL_ON_CARPLAY,
                IpcServiceManagerConstants.PhoneInfoCodeIdForGen3Model.INCOMING_CALL_ON_CARPLAY);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING_ON_CARPLAY,
                IpcServiceManagerConstants.PhoneInfoCodeIdForGen3Model.CALL_ACTIVE_OR_CALLING_ON_CARPLAY);

    }

    /**
     * @brief Method to Vehicle Model name
     * @return : vehicle model
     */
    @Override
    public String getModelName() {
        return IpcServiceManagerConstants.VehicleModel.VEHICLE_DJD2;
    }
}
