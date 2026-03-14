/**
 * @file        PhoneCallbackManagerModel.java
 * @brief       Model class to Manage phone callback
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief Class used for managing phone callbacks.
 */
public class PhoneCallbackManagerModel implements IRegisterObserver {

    /**
     * Repeating message used in trace log
     */
    private static final String LOG_MSG_INVALID_VALUE = "Invalid value:";

    /**
     * PhoneCallbackManagerModel instance
     */
    private static PhoneCallbackManagerModel sInstance;

    /**
     * Array list variable for getting list of call status observer
     */
    private final CopyOnWriteArrayList<ICallStatusObserver> mCallStatusObserver
            = new CopyOnWriteArrayList<>();

    /**
     * @brief Constructor of the class to initialise some values if needed.
     */
    private PhoneCallbackManagerModel() {
        // Required empty constructor
    }

    /**
     * @brief To get the instance of PhoneCallbackManagerModel.
     * @return PhoneCallbackManagerModel : Instance of PhoneCallbackManagerModel.
     */
    public static synchronized PhoneCallbackManagerModel getInstance() {
        if (sInstance == null) {
            sInstance = new PhoneCallbackManagerModel();
        }
        return sInstance;
    }

    /**
     * @brief The function is to register the observer.
     * @param type : Type of pairing status
     * @param statusObserver : Phone observer object
     */
    @Override
    public void registerObserver(int type, IPhoneBaseObserver statusObserver) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "type " + type);
        if (type == DeviceServiceConstants.TYPE_CALL_STATUS_OBSERVER) {
            mCallStatusObserver.add((ICallStatusObserver) statusObserver);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, LOG_MSG_INVALID_VALUE + type);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to remove the observer.
     * @param type : Type of pairing status
     * @param statusObserver : Phone observer object
     */
    @Override
    public void unRegisterObserver(int type, IPhoneBaseObserver statusObserver) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "type " + type);
        if (type == DeviceServiceConstants.TYPE_CALL_STATUS_OBSERVER) {
            mCallStatusObserver.remove(statusObserver);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, LOG_MSG_INVALID_VALUE + type);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to notify different types of status to the corresponding observers.
     * @param type : Type of status
     * @param hashMap : Collection of object contains status
     */
    public void notifyStatus(int type, HashMap hashMap) {
        TraceLog.entryLog();
        if (hashMap != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "type = " + type + ", hashmap = "
                    + hashMap.toString());
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "type :" + type);
            if (type == DeviceServiceConstants.TYPE_CALL_STATUS) {
                //Update call status to presenter
                notifyCallStatus(hashMap);
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                            LOG_MSG_INVALID_VALUE + type);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "hashMap value is null");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to update call status changes to model.
     * @param hashMap : collection of object contains current call data
     */
    private void notifyCallStatus(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "mCallStatusObserver.size() : " + mCallStatusObserver.size());
        for (ICallStatusObserver callStatusObserver : mCallStatusObserver) {
            List<CallData> callDataList =
                    (List<CallData>) hashMap.get(DeviceServiceConstants.KEY_CALL_STATUS_DATA);
            if (callDataList != null) {
                callStatusObserver.callStatusChanged(callDataList);
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "callDataList is null");
            }
        }
        TraceLog.exitLog();
    }

}
