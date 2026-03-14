/**
 * @file        PersonalAccountServiceEventListener.java
 * @brief       This file contains the personal account service event listener implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Vijay Anand R
 */

package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

/**
 * @brief This file contains the personal account service event listener implementation
 */
public class PersonalAccountServiceEventListener extends IPersonalAccountListener.Stub {

    /**
     * @brief Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store object of DeviceServiceEventHandler
     */
    private final PersonalAccountServiceEventHandler mPersonalAccountServiceEventHandler;

    /**
     * @brief DeviceServiceEventListener constructor
     * @param personalAccountServiceEventHandler : object of personalAccountServiceEventHandler
     */
    public PersonalAccountServiceEventListener(
            PersonalAccountServiceEventHandler personalAccountServiceEventHandler) {
        mPersonalAccountServiceEventHandler = personalAccountServiceEventHandler;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method triggered when user profile changes.
     * @param updateStatus : Variable to indicate the status of update.
     * @throws RemoteException : Remote Exception
     */
    @Override
    public void notifyPersonalAccountChange(int updateStatus)
            throws RemoteException {
        TraceLog.entryLog();
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "notifyPersonalAccountChange :"
                + updateStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_PERSONAL_ACCOUNT_LISTENER_NOTIFY_PERSONAL_TYPE, updateStatus);

        if (updateStatus == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING) {
            // Need to implement
        } else if (updateStatus
                == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_LOADED
                || updateStatus
                == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED) {
            HashMap<String, Integer> hashMap = new HashMap<>();
            hashMap.put(PhoneHmiConstants.KEY_PERSONAL_ACT_UPDATE_STATUS, updateStatus);
            mPersonalAccountServiceEventHandler.sendMessage(
                    mPersonalAccountServiceEventHandler.obtainMessage(
                            PhoneHmiConstants.TYPE_PERSONAL_ACCOUNT_CHANGE, hashMap));
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updateStatus is not defined");
        }
        TraceLog.exitLog();
    }
}
