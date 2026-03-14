/**
 * @file        PersonalAccountServiceCallback.java
 * @brief       This class provides interface for registerCallback,unRegisterCallback
 *              and registerSyncConnection.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anila.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountCloudInterface;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountCloudListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountDealerModeInterface;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountDealerModeListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountEnggModeInterface;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountEnggModeListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountKeyCallback;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceCallback;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceInterface;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief Interface implementation for registerCallback,unRegisterCallback and
 *        registerSyncConnection.
 */
public class PersonalAccountServiceCallback extends IPersonalAccountServiceCallback.Stub {

    /**
     * Member variable for keeping the instance of PersonalAccountManager.
     */
    private final PersonalAccountManager mPersonalAccountManagerInstance =
            PersonalAccountManager.getAccountManagerInstance();

    /**
     * Member variable for keeping the instance of ExternalInputKeyServiceManager
     */
    private ExternalInputKeyServiceManager mExternalInputKeyServiceManager;

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * @brief Default constructor.
     */
    public PersonalAccountServiceCallback() {
        //Default constructor
    }

    /**
     * @brief API to register call back.
     * @param accountListener : AIDL interface through which service communicate with HMI.
     */
    @Override
    public void registerCallback(IPersonalAccountListener accountListener) {
        mPersonalAccountManagerInstance.registerCallback(accountListener);
    }

    /**
     * @brief API to unregister call back.
     * @param accountListener : AIDL interface through which service communicate with HMI.
     */
    @Override
    public void unRegisterCallback(IPersonalAccountListener accountListener) {
        mPersonalAccountManagerInstance.unRegisterCallback(accountListener);
    }

    /**
     * @brief API to get account service interface object.
     * @return IPersonalAccountServiceInterface : It provides an AIDL interface which can be used
     *          to execute a task in service.
     */
    @Override
    public synchronized IPersonalAccountServiceInterface registerSyncConnection() {
        return new PersonalAccountServiceInterface();
    }

    /**
     * @brief API to get engineering mode interface object.
     * @return IPersonalAccountEnggModeInterface : It provides an AIDL interface which can be used
     *          to execute a task in service.
     */
    @Override
    public IPersonalAccountEnggModeInterface registerEngineeringModeInterface()  {
        return new PersonalAccountEnggModeInterface();
    }

    /**
     * @brief API to get Dealer mode interface object.
     * @return IPersonalAccountDealerModeInterface : It provides an AIDL interface which can be used
     *          to execute a task in service.
     */
    @Override
    public IPersonalAccountDealerModeInterface registerDealerModeInterface() {
        return new PersonalAccountDealerModeInterface();
    }

    /**
     * @brief Register Cloud Interface
     * @return IPersonalAccountCloudInterface It provides an AIDL interface which can be used
     *         to execute cloud api related task in service.
     * @throws RemoteException throws the exception
     */
    @Override
    public IPersonalAccountCloudInterface registerCloudInterfaces() throws RemoteException {
        return new PersonalAccountCloudInterface();
    }

    /**
     * @brief This method is called to register the callback listener.
     * @param keyCallback : instance of IPersonalAccountKeyCallback.
     */
    @Override
    public void addExternalInputKeyCallback(IPersonalAccountKeyCallback keyCallback) {
        mExternalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
        if (mExternalInputKeyServiceManager != null) {
            mExternalInputKeyServiceManager.registerAsyncExternalInputKeyCallBack(keyCallback);
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SERVICE_CALLBACK_ADD_EXTERNAL_INPUT_CALLBACK_SUCCESS);
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SERVICE_CALLBACK_ADD_EXTERNAL_INPUT_CALLBACK_FAILED);
        }
    }

    /**
     * @brief This method is called to register the callback listener.
     * @param keyCallback : instance of IPersonalAccountKeyCallback.
     */
    @Override
    public void removeExternalInputKeyCallback(IPersonalAccountKeyCallback keyCallback) {
        mExternalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
        if (mExternalInputKeyServiceManager != null) {
            mExternalInputKeyServiceManager.unregisterAsyncExternalInputKeyCallBack(keyCallback);
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SERVICE_CALLBACK_REMOVE_EXTERNAL_INPUT_CALLBACK_SUCCESS);
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SERVICE_CALLBACK_REMOVE_EXTERNAL_INPUT_CALLBACK_FAILED);
        }
    }

    /**
     * @brief Method used to register callback for IPersonalAccountEnggModeListener.
     * @param callback : Instance of IPersonalAccountEnggModeListener.
     */
    @Override
    public void registerEngineeringModeCallBack(IPersonalAccountEnggModeListener callback) {
        mPersonalAccountManagerInstance.registerEnggModeCallback(callback);
    }

    /**
     * @brief Method used to unregister callback for IPersonalAccountEnggModeListener.
     * @param callback Instance of IPersonalAccountEnggModeListener.
     */
    @Override
    public void unregisterEngineeringModeCallBack(IPersonalAccountEnggModeListener callback) {
        mPersonalAccountManagerInstance.unRegisterEnggModeCallback(callback);
    }

    /**
     * @brief Method used to register callback for IPersonalAccountDealerModeListener.
     * @param callback Instance of IPersonalAccountDealerModeListener.
     */
    @Override
    public void registerDealerModeCallBack(IPersonalAccountDealerModeListener callback) throws RemoteException {
        mPersonalAccountManagerInstance.registerDealerModeCallback(callback);

    }

    /**
     * @brief Method used to unregister callback for IPersonalAccountDealerModeListener.
     * @param callback Instance of IPersonalAccountDealerModeListener.
     */
    @Override
    public void unregisterDealerModeCallBack(IPersonalAccountDealerModeListener callback) throws RemoteException {
        mPersonalAccountManagerInstance.unRegisterDealerModeCallback(callback);
    }

    /**
     * @brief Method used to register callback for IPersonalAccountCloudListener
     * @param callback Instance of IPersonalAccountCloudListener.
     */
    @Override
    public void registerProfileManagerCallBack(IPersonalAccountCloudListener callback) throws RemoteException {
        mPersonalAccountManagerInstance.registerProfileManagerCallBack(callback);

    }

    /**
     * @brief Method used to unregister callback for IPersonalAccountCloudListener
     * @param callback Instance of IPersonalAccountCloudListener.
     */
    @Override
    public void unregisterProfileManagerCallBack(IPersonalAccountCloudListener callback) throws RemoteException {
        mPersonalAccountManagerInstance.unregisterProfileManagerCallBack(callback);
    }
}
