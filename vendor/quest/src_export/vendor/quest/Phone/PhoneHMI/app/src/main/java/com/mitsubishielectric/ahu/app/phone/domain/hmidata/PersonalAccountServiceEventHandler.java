/**
 * @file        PersonalAccountServiceEventHandler.java
 * @brief       This file contains implementation of PersonalAccountServiceEventHandler class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Vijay Anand R
 */

package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneCallbackManagerModel;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.HashMap;

/**
 *  @brief This class contains implementation of PersonalAccountService event handlers
 */
public class PersonalAccountServiceEventHandler extends Handler {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Variable to store weak reference of PhoneCallbackManagerModel object
     */
    private final WeakReference<PhoneCallbackManagerModel> mPhoneCallbackManagerModel;

    /**
     * @brief Constructor of PersonalAccountServiceEventHandler class
     * @param phoneCallbackManagerModel : object of PhoneCallbackManagerModel
     */
    public PersonalAccountServiceEventHandler(
            PhoneCallbackManagerModel phoneCallbackManagerModel) {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel = new WeakReference<>(phoneCallbackManagerModel);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is invoked when handler send message.
     * @param msg : Holds Message value.
     */
    @Override
    public void handleMessage(Message msg) {
        TraceLog.entryLog();
        PhoneCallbackManagerModel phoneCallbackManagerModel = mPhoneCallbackManagerModel.get();
        if (phoneCallbackManagerModel != null) {
            int type = msg.what;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type = " + type);
            sLogUtility.info(PhoneHmiLogIds.PH_PASEH_MESSAGE_TYPE, type);
            HashMap hashMap = (HashMap) msg.obj;
            phoneCallbackManagerModel.notifyStatus(type, hashMap);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "phoneCallbackManagerModel instance is null");
            sLogUtility.warn(PhoneHmiLogIds.PASEH_HM_PHN_CALLBACK_MNGR_MDL_INSTANCE_NULL);
        }

        TraceLog.exitLog();
    }
}
