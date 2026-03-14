/**
 * @file        PersonalAccountUtilInterfaces.java
 * @brief       Class for providing personal account common interfaces
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Sandeep.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountUtilInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief Class for providing personal account common interfaces
 */
public class PersonalAccountUtilInterfaces extends IPersonalAccountUtilInterface.Stub {

    /**
     * Member variable for keeping the instance of PersonalAccountManager.
     */
    private final PersonalAccountManager mPersonalAccountManagerInstance = PersonalAccountManager
            .getAccountManagerInstance();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility
            .getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * @brief method used to return Sxm Key of last deleted driver profile.
     * @return String : instance of string value
     */
    @Override
    public String getLastProfileSxmKey() {
        return mPersonalAccountManagerInstance.getLastKnownSxmKey();
    }

    /**
     * @brief Method to get PersonalAccountDataValues
     * @return int : Array of PersonalAccountDataValues
     */
    @Override
    public int[] getPersonalAccountDataValues() {
        return mPersonalAccountManagerInstance.getPersonalAccountDataValues();
    }

    /**
     * @brief method used to return Sxm Key of last deleted driver profile.
     * @return String : instance of string value
     */
    @Override
    public int getActiveAccountId() {
        int accountId = mPersonalAccountManagerInstance.getActiveAccountId();
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_UTIL_INTRFCE_GET_ACTIVE_ACC_ID, accountId);
        return accountId;
    }

    /**
     * @brief method used to return Sxm Key of last deleted driver profile.
     * @return String : instance of string value
     */
    @Override
    public int getProfilePreferenceStatus() {
        int accountId = mPersonalAccountManagerInstance.getProfilePreferenceStatus();
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_UTIL_INTRFCE_GET_PROFILE_PREF_STATUS, accountId);
        return accountId;
    }

    /**
     * @brief method used to notify profile property change status to personal account after processing cloud data.
     * @param moduleId allocated ids of each module
     * @param status 1 stands for no change, 2 stands for update succeed,
     */
    @Override
    public void notifyProfilePropertyChangeStatus(int moduleId, int status) {
        mPersonalAccountManagerInstance.notifyProfilePropertyChangeStatus(moduleId, status);
    }

    /**
     * @brief method used to notify profile property change status to personal account after processing cloud data.
     * @param moduleId allocated ids of each module
     * @param status true or false of operation,
     * @throws RemoteException exceptions that may occur during the execution of a remote method call
     */
    @Override
    public void notifyKeyValueChange(int moduleId, boolean status) throws RemoteException {
        mPersonalAccountManagerInstance.notifyKeyValueChange(moduleId, status);
    }

}