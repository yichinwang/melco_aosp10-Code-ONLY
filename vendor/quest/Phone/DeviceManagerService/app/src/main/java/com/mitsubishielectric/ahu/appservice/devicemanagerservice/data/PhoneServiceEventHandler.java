/**
 * @file        PhoneServiceEventHandler.java
 * @brief       This file contains implementation of PhoneServiceEventHandler class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen John Abraham
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.HashMap;

/**
 * @brief Handler class to handle events from service
 *
 */
public class PhoneServiceEventHandler extends Handler {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);

    /**
     * Variable to store weak reference of PhoneCallbackManagerModel object
     */
    private final WeakReference<PhoneCallbackManagerModel> mPhoneCallbackManagerModel;

    /**
     * @brief Constructor of class PhoneServiceEventHandler
     * @param phoneCallbackManagerModel : object of PhoneCallbackManagerModel
     */
    public PhoneServiceEventHandler(PhoneCallbackManagerModel phoneCallbackManagerModel) {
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
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "phoneCallbackManagerModel instance "
                    + "is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.PSEH_HM_PHONE_CALLBACK_MNGR_MODEL_INSTANCE_NULL);
            return;
        }

        int type = msg.what;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "type = " + type);
        HashMap hashMap = (HashMap) msg.obj;
        if (type == DeviceServiceConstants.TYPE_CALL_STATUS) {
            phoneCallbackManagerModel.notifyStatus(type, hashMap);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "Unhandled message");
        }

        TraceLog.exitLog();
    }

}
