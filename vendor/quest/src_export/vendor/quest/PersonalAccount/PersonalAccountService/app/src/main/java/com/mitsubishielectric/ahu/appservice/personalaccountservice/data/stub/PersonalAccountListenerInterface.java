/**
 * @file        PersonalAccountListenerInterface.java
 * @brief       PersonalAccountListenerInterface provides interface for Listener service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Tony.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub;

import android.os.Bundle;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountConnectedProfileListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountEventNotificationInterface;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;

import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountUtilInterface;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountVehicleInterface;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountVehicleListener;

import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;



/**
 * @brief PersonalAccountListenerInterface provides interface for Listener service.
 */
public class PersonalAccountListenerInterface extends IPersonalAccountListenerService.Stub
        implements IPersonalAccountBroadcastInterface {

    /**
     * Member variable for keeping the instance of PersonalAccountManager.
     */
    private final PersonalAccountManager mPersonalAccountManagerInstance =
            PersonalAccountManager.getAccountManagerInstance();

    /**
     * mCallbacks is an instance of RemoteCallbackList.
     */
    private final RemoteCallbackList<IPersonalAccountListener> mCallbacks = new RemoteCallbackList<>();

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * @brief Default constructor.
     */
    public PersonalAccountListenerInterface() {
        mPersonalAccountManagerInstance.setBroadcastListener(PersonalAccountListenerInterface.this);
    }

    /**
     * @brief API to get vehicle service interface object.
     * @return IPersonalAccountVehicleInterface : It provides an AIDL interface which can be used
     *          to execute a task in service.
     */
    @Override
    public IPersonalAccountVehicleInterface registerVehicleInterface() {
        return new PersonalAccountVehicleInterface();
    }

    /**
     * @brief API to get event notification service interface object.
     * @return IPersonalAccountEventNotificationInterface : It provides an AIDL interface which can be used
     *          to execute a task in service.
     */
    @Override
    public IPersonalAccountEventNotificationInterface registerEventNotificationInterface() {
        return new PersonalAccountEventNotificationInterface();
    }

    /**
     * @brief Function to register IPersonalAccountListener callback.
     * @param callback : AIDL interface through which service communicate with HMI.
     */
    @Override
    public void registerCallBack(IPersonalAccountListener callback) {
        if (callback != null) {
            mCallbacks.register(callback);
            if (isPersonalAccountInitialised()) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_SERVICE_INTERFACE_REGISTER_CALLBACK_PA_INITIALISED_STATUS,
                        isPersonalAccountInitialised());
                try {
                    callback.notifyPersonalAccountChange(PersonalAccountListenerConstants
                            .OperationStatus.ACCOUNT_LOADED);
                } catch (RemoteException remoteException) {
                    mLogUtility.warn(PersonalAccountLogUtilityConstants
                            .PA_LISTENER_INTERFACE_REGISTER_CALLBACK_REMOTE_EXCEPTION);
                }
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_SERVICE_INTERFACE_REGISTER_CALLBACK_PA_INITIALISED_STATUS,
                        false);
            }
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SERVICE_INTERFACE_REGISTER_CALLBACKS_VALUE_NOT_NULL);
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SERVICE_INTERFACE_REGISTER_CALLBACKS_VALUE_NULL);
        }
    }


    /**
     * @brief Function to unregister IPersonalAccountListener callback.
     * @param callback : AIDL interface through which service communicate with HMI.
     */
    @Override
    public void unregisterCallback(IPersonalAccountListener callback) {
        if (callback != null && mCallbacks != null) {
            mCallbacks.unregister(callback);
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SERVICE_INTERFACE_UNREGISTER_CALLBACKS_VALUE_NOT_NULL);
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SERVICE_INTERFACE_UNREGISTER_CALLBACKS_VALUE_NULL);
        }
    }

    /**
     * @brief Method used to register vehicle module callback.
     * @param callback : Instance of IPersonalAccountCallback.
     */
    @Override
    public void registerCallBackForVehicleModule(IPersonalAccountVehicleListener callback) {
        mPersonalAccountManagerInstance.registerVehicleModuleCallback(callback);
    }

    /**
     * @brief Method used to unregister vehicle module callback.
     * @param callback : Instance of IPersonalAccountCallback.
     */
    @Override
    public void unregisterCallbackForVehicleModule(IPersonalAccountVehicleListener callback) {
        mPersonalAccountManagerInstance.unregisterVehicleModuleCallback(callback);
    }

    /**
     * @brief API to get personal account utilities interface object.
     * @return IPersonalAccountUtilInterface : It provides an AIDL interface which can be used
     *          to execute a task in service.
     */
    @Override
    public IPersonalAccountUtilInterface registerUtilInterfaces() {
        return new PersonalAccountUtilInterfaces();
    }

    /**
     * @brief This method is used by all modules to fetch the personal account initialised status.
     * @return boolean : true if personal account is initialised and false otherwise.
     */
    @Override
    public boolean isPersonalAccountInitialised() {
        return mPersonalAccountManagerInstance.isPersonalAccountInitialised();
    }

    /**
     * @brief Function to register IPersonalAccountConnectedProfileListener callback
     * @param callback : AIDL interface through which service communicate.
     */
    @Override
    public void registerCallBackForCloudData(IPersonalAccountConnectedProfileListener callback) {
        mPersonalAccountManagerInstance.registerCallBackForCloudData(callback);
    }

    /**
     * @brief Function to unregister IPersonalAccountConnectedProfileListener callback
     * @param callback : AIDL interface through which service communicate.
     */
    @Override
    public void unregisterCallbackForCloudData(IPersonalAccountConnectedProfileListener callback) {
        mPersonalAccountManagerInstance.unregisterCallbackForCloudData(callback);
    }

    /**
     * @breif Method to broadcast call backs
     * @param notificationType : Type of notification.
     * @param bundle : Instance of bundle.
     */
    @Override
    public synchronized void broadcastCallbacks(int notificationType, Bundle bundle) {
        sendBroadcast(notificationType);
    }

    /**
     * @breif Method to event notification broadcast call backs
     * @param notificationType : Type of notification.
     */
    @Override
    public void broadcastEventNotificationCallbacks(int notificationType) {
        sendBroadcast(notificationType);
    }

    /**
     * @brief Method to send broadcast to all callbacks
     * @param notificationType : Type of notification send to call back
     */
    private synchronized void sendBroadcast(int notificationType) {
        int broadcastCount = mCallbacks.beginBroadcast();
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_SERVICE_INTERFACE_SEND_BROADCAST_NOTIFICATION_TYPE, notificationType);
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_SERVICE_INTERFACE_SEND_BROADCAST_COUNT, broadcastCount);
        for (int index = 0; index < broadcastCount; index++) {
            try {
                mCallbacks.getBroadcastItem(index).notifyPersonalAccountChange(notificationType);

            } catch (RemoteException exception) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_SERVICE_INTERFACE_SEND_BROADCAST_REMOTE_EXCEPTION, exception
                        .getMessage());
            }
        }
        mCallbacks.finishBroadcast();
    }

}
