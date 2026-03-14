/**
 * @file        DeviceServiceEventHandler.java
 * @brief       This file contains implementation of DeviceServiceEventHandler class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen
 */

package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.model.CallDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.DeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IDeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBookModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneCallbackManagerModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.HashMap;

/**
 * @brief Handler class to handle events from service
 *
 */
public class DeviceServiceEventHandler extends Handler {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Variable to store weak reference of PhoneCallbackManagerModel object
     */
    private final WeakReference<PhoneCallbackManagerModel> mPhoneCallbackManagerModel;


    /**
     * @brief Constructor of class DeviceServiceEventHandler
     * @param phoneCallbackManagerModel : object of PhoneCallbackManagerModel
     */
    public DeviceServiceEventHandler(PhoneCallbackManagerModel phoneCallbackManagerModel) {
        mPhoneCallbackManagerModel = new WeakReference<>(phoneCallbackManagerModel);

    }

    /**
     * @brief Method is invoked when handler send message.
     * @param msg : Message
     */
    @Override
    public void handleMessage(Message msg) {
        TraceLog.entryLog();
        PhoneCallbackManagerModel phoneCallbackManagerModel = mPhoneCallbackManagerModel.get();

        if (phoneCallbackManagerModel == null) {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "phoneCallbackManagerModel instance "
                    + "is null");
            sLogUtility.warn(PhoneHmiLogIds.DSEH_HM_PHN_CALLBACK_MNGR_MDL_INSTANCE_NULL);
            return;
        }

        int type = msg.what;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type = " + type);
        HashMap hashMap = (HashMap) msg.obj;
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceServiceEventHandler: handleMessage" + type);
        sLogUtility.info(PhoneHmiLogIds.DSEH_TYPE, type);

        switch (type) {
            case PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE:
                updateDataOnDeviceDataStatusChange(hashMap);
                break;

            case PhoneHmiConstants.TYPE_PAIRED_DEVICE_LIST_CHANGED:
            case PhoneHmiConstants.TYPE_GLOBAL_DND_STATUS:
                DeviceDetailsModel.getInstance().updatePairedDeviceList();
                break;

            case PhoneHmiConstants.TYPE_CALL_TRANSFER_STATUS:
                updateTransferStatusChange(hashMap);
                break;

            case PhoneHmiConstants.TYPE_PROFILE_CONNECTION_STATUS_CHANGE:
                updateDataOnProfileConnectionStatusChange(hashMap);
                break;

            case PhoneHmiConstants.TYPE_DOWNLOAD_STATE:
                updateDownloadState(hashMap);
                break;

            case PhoneHmiConstants.TYPE_ON_APP_STOP_STATUS:
                updateOnAppStopStatus(hashMap);
                break;
            case  PhoneHmiConstants.TYPE_SIRI_STATUS:
                notifySiriStatus(hashMap);
                break;

            case PhoneHmiConstants.TYPE_BOND_BONDED_STATUS:
                notifyBondBondedToHmi(hashMap);
                break;

            default:
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceServiceEventHandler:Unhandled message");
                break;
        }
        phoneCallbackManagerModel.notifyStatus(type, hashMap);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the device data to model.
     * @param hashMap : Collection of object contains device data.
     */
    private void updateDataOnDeviceDataStatusChange(HashMap hashMap) {
        TraceLog.entryLog();
        if (hashMap != null) {
            IDeviceDetailsModel deviceDetailsModel = DeviceDetailsModel.getInstance();
            DeviceData deviceData = (DeviceData) hashMap.get(PhoneHmiConstants.KEY_DEVICE_DATA);
            if (deviceData != null) {
                deviceDetailsModel.updatePairedDeviceListOnDeviceDataChange(deviceData);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "DeviceData is null!!");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "hashMap is null in updateDataOnDeviceDataStatusChange");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the siri status change to model.
     * @param hashMap : Collection of object contains siri eyes free mode available information.
     */
    private void notifySiriStatus(HashMap hashMap) {
        TraceLog.entryLog();
        if (hashMap != null) {
            IDeviceDetailsModel deviceDetailsModel = DeviceDetailsModel.getInstance();
            boolean siristatus = (boolean) hashMap.get(PhoneHmiConstants.KEYSIRI2);
            deviceDetailsModel.setSiriStatus(siristatus);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "hashMap is null");
            sLogUtility.warn(PhoneHmiLogIds.DSEH_NSS_HASHMAP_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify bond state changed as Bond bonded
     * @param hashMap : Collection of object contains the bond bonded device Id
     */
    private void notifyBondBondedToHmi(HashMap hashMap) {
        TraceLog.entryLog();
        if (hashMap != null) {
            IDeviceDetailsModel deviceDetailsModel = DeviceDetailsModel.getInstance();
            String deviceId = (String) hashMap.get(PhoneHmiConstants.KEY_BOND_BONDED_DEV_ID);
            deviceDetailsModel.notifyBondBonded(deviceId);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "HashMap is null:");
            sLogUtility.warn(PhoneHmiLogIds.DSEH_BOND_STATUS_HASHMAP_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the profile status change to model.
     * @param hashMap : Collection of object contains HFP status and device Id.
     */
    private void updateDataOnProfileConnectionStatusChange(final HashMap hashMap) {
        TraceLog.entryLog();
        if (hashMap != null) {
            IDeviceDetailsModel deviceDetailsModel = DeviceDetailsModel.getInstance();
            PhoneData phoneData = (PhoneData)
                    hashMap.get(PhoneHmiConstants.KEY_PROFILE_CONNECTION_STATUS_CHANGED);
            if (phoneData != null) {
                if (deviceDetailsModel.getPairedDevicesListMap() != null) {
                    DeviceData deviceData =
                            deviceDetailsModel.getPairedDevicesListMap().get(phoneData.getDeviceId());
                    if (deviceData != null) {
                        deviceData.getProfileMap().put(
                                phoneData.getProfileType(), phoneData.getProfileStatus());
                        deviceDetailsModel.updatePairedDeviceListOnDeviceDataChange(deviceData);
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null!!");
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "PairedDevicesListMap is null!!");
                    sLogUtility.warn(PhoneHmiLogIds.DSEH_UDOPCSC_PAIRED_DEVICES_LISTMAP_NULL);
                }
                //The 'updateConnectedProfiles' method update the connection status based on PairedDevicesListMap
                deviceDetailsModel.updateConnectedProfiles(phoneData);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "phoneData is null!!");
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "hashMap is null in updateDataOnProfileConnectionStatusChange");
            sLogUtility.warn(PhoneHmiLogIds.DSEH_UDOPCSC_UPDT_DATA_ON_PRFL_STTS_CHNG_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update call transfer status to model.
     * @param hashMap : Collection of object contains transfer status
     */
    private void updateTransferStatusChange(HashMap hashMap) {
        TraceLog.entryLog();
        if (hashMap != null) {
            PhoneData phoneData = (PhoneData) hashMap.get(
                    PhoneHmiConstants.KEY_CALL_TRANSFER_DATA);
            if (phoneData != null) {
                CallDetailsModel.getInstance().updateAudioState(phoneData.getDeviceId(),
                        phoneData.getAudioState());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "hashMap is null in updateTransferStatusChange");
            sLogUtility.warn(PhoneHmiLogIds.DSEH_UTSC_UPDT_TRNFR_STTS_CHNG_HASHMAP_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Method used for updating download state.
     * @param hashMap : Instance of Hashmap.
     */
    private void updateDownloadState(HashMap hashMap) {
        TraceLog.entryLog();
        if (hashMap != null) {
            PhoneData phoneData = (PhoneData) hashMap.get(PhoneHmiConstants.KEY_DOWNLOAD_STATE);
            if (phoneData != null) {
                PhoneBookModel.getInstance().notifyDownloadStateChanged(phoneData.getDeviceId(),
                        phoneData.getDownloadState());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "hashMap is null in updateDownloadState");
            sLogUtility.warn(PhoneHmiLogIds.DSEH_UDS_UPDT_DWNLD_STATE_HASHMAP_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Method used for updating app stop status.
     * @param hashMap : Instance of Hashmap.
     */
    private void updateOnAppStopStatus(HashMap hashMap) {
        TraceLog.entryLog();
        if (hashMap != null) {
            IDeviceDetailsModel deviceDetailsModel = DeviceDetailsModel.getInstance();
            boolean status = (boolean) hashMap.get(PhoneHmiConstants.KEY_ON_APP_STOP_STATUS);
            deviceDetailsModel.notifyOnAppStopStatus(status);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "hashMap is null in updateOnAppStopStatus");
            sLogUtility.warn(PhoneHmiLogIds.DSEH_HASHMAP_NULL,
                    "DeviceServiceEventHandler updateOnAppStopStatus hashMap  null");
        }
        TraceLog.exitLog();
    }

}
