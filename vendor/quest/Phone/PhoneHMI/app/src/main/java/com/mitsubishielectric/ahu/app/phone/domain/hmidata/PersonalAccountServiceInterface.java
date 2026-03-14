/**
 * @file        PersonalAccountServiceInterface.java
 * @brief       This file contains the personal account service interface method implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Vijay Anand R
 */

package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.PhoneShortcutManager;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneCallbackManagerModel;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class contains the personal account service connection and
 *        interface method implementation
 */
public class PersonalAccountServiceInterface {

    /**
     * variable to store object of PhoneServiceInterface
     */
    private static PersonalAccountServiceInterface sPersonalAccountServiceInterface = null;

    /**
     * if phone service is connected this flag will became true.
     */
    private static boolean sPersonalAccountServiceConnected = false;

    /**
     * Service connection object to connect the Personal account service
     */
    private PersonalAccountManagerServiceConnection mServiceConnection = null;

    /**
     * Instance of {@link IPersonalAccountListenerService}
     */
    private IPersonalAccountListenerService mPersonalAccountListenerService;

    /**
     * variable to store object of PhoneCallbackManagerModel
     */
    private final PhoneCallbackManagerModel mCallbackManager;

    /**
     * variable to store object of PersonalAccountServiceEventHandler
     */
    private final PersonalAccountServiceEventHandler mPersonalAccountServiceEventHandler;


    /**
     * variable to store object of PersonalAccountServiceEventListener
     */
    private final PersonalAccountServiceEventListener mPersonalAccountServiceEventListener;

    /**
     * Variable to denote the instance of Context.
     */
    private Context mContext;

    /**
     * Variable to denote bind success or not.
     */
    private boolean mBindSuccess = false;

    /**
     * Variable to denote bind requested or not.
     */
    private boolean mBindRequested = false;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor of PersonalAccountServiceInterface class
     */
    private PersonalAccountServiceInterface() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mCallbackManager = PhoneCallbackManagerModel.getInstance();
        mPersonalAccountServiceEventHandler =
                new PersonalAccountServiceEventHandler(mCallbackManager);
        mPersonalAccountServiceEventListener =
                new PersonalAccountServiceEventListener(mPersonalAccountServiceEventHandler);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind personal account service
     * @param context : Holds context instance.
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        mContext = context;
        if (mContext != null) {
            try {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "mBindRequested : " + mBindRequested);
                mLogUtility.info(PhoneHmiLogIds.PERSONAL_ACC_SERVICE_INTERFACE_BIND_SERVICE_ISREQUESTED,
                        mBindRequested);
                if (!mBindRequested) {
                    mServiceConnection = new PersonalAccountManagerServiceConnection();
                    Intent profileServiceIntent = new Intent();
                    profileServiceIntent.setAction(PersonalAccountListenerConstants
                            .SERVICE_BIND_ACTION);
                    profileServiceIntent.setClassName(PersonalAccountListenerConstants
                            .PROFILE_SERVICE_PACKAGE_NAME, PersonalAccountListenerConstants
                            .PROFILE_SERVICE_PACKAGE_NAME + PersonalAccountListenerConstants
                            .PROFILE_SERVICE_CLASS_NAME);
                    profileServiceIntent.putExtra(PersonalAccountListenerConstants.BINDER_TYPE,
                            PersonalAccountListenerConstants.BINDER_DEFAULT_TYPE);
                    mBindRequested = true;
                    boolean bindResult = mContext.bindService(profileServiceIntent,
                            mServiceConnection, Context.BIND_AUTO_CREATE);

                    mLogUtility.info(PhoneHmiLogIds.PERSONAL_ACC_SERVICE_INTERFACE_BIND_RESULT, bindResult);
                    if (bindResult) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Bind success");

                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Bind un success");
                    }
                } else {
                    // Do nothing
                }

            } catch (SecurityException securityException) {
                TraceLog.exceptionLog("SecurityException : ", securityException);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "context null");
            mLogUtility.warn(PhoneHmiLogIds.SHOW_POPUP_CONTEXT_NULL,
                    "DeviceConnectionErrorHandler showPopup");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind device service
     */
    public void unbindService() {
        TraceLog.entryLog();
        mBindRequested = false;
        mLogUtility.info(PhoneHmiLogIds.PHONE_PERSONAL_ACCOUNT_SERVICE_UNBIND_BIND_STATUS,
                    mBindSuccess);
        if (mContext != null && mBindSuccess) {
            try {
                mContext.unbindService(mServiceConnection);
            } catch (IllegalArgumentException exception) {
                TraceLog.exceptionLog("IllegalArgumentException", exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_PERSONAL_ACCOUNT_SERVICE_UNBIND_EXCEPTION,
                    "Service may not be registered");
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "context null");
            mLogUtility.warn(PhoneHmiLogIds.SHOW_POPUP_CONTEXT_NULL,
                    "DeviceConnectionErrorHandler showPopup");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to getPersonalAccountServiceConnected status
     * @return boolean : Personal account service connected status
     */
    public static boolean getPersonalAccountServiceConnected() {
        return sPersonalAccountServiceConnected;
    }

    /**
     * @brief Method to get the singleton instance of personal account service interface class
     * @return ServiceInterfaceManager : service interface manager singleton instance
     */
    public static synchronized PersonalAccountServiceInterface getInstance() {
        TraceLog.entryLog();
        if (sPersonalAccountServiceInterface == null) {
            sPersonalAccountServiceInterface = new PersonalAccountServiceInterface();
        }
        TraceLog.exitLog();
        return sPersonalAccountServiceInterface;
    }

    /**
     * @brief Implementation for PersonalAccountManagerServiceConnection.
     *        This class contains the implementations required for
     *        interfacing the communication with service.
     */
    private class PersonalAccountManagerServiceConnection implements ServiceConnection {

        /**
         * @brief Method to setPersonalAccountServiceConnected status
         * @param status : Boolean connected status
         */
        private void setPersonalAccountServiceConnected(boolean status) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status: " + status);
            PersonalAccountServiceInterface.this.sPersonalAccountServiceConnected = status;
        }

        /**
         * @brief This function is called when a connection to the Service has been established.
         * @param name : The concrete component name of the service that has been connected
         * @param service : The IBinder of the Service's communication channel, which you can
         *                  now make calls on.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onServiceConnected!!");
            setPersonalAccountServiceConnected(true);
            mBindSuccess = true;
            mPersonalAccountListenerService =
                    IPersonalAccountListenerService.Stub.asInterface(service);
            try {
                mPersonalAccountListenerService.registerCallBack(
                        mPersonalAccountServiceEventListener);
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("RemoteException : ", remoteException);
            }
            //Intimate to phone shortcut manager about personal account connected
            PhoneShortcutManager.getInstance().onPersonalAccountConnected();
            TraceLog.exitLog();
        }

        /**
         * @brief This function is called when a connection to the Service has been lost.
         * @param name : The concrete component name of the service
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onServiceDisconnected!!");
            setPersonalAccountServiceConnected(false);
            mBindSuccess = false;
            mBindRequested = false;
            try {
                //Added Null check as part of crash issue fix.
                if (mPersonalAccountListenerService != null) {
                    mPersonalAccountListenerService.unregisterCallback(
                            mPersonalAccountServiceEventListener);
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "AccountService is null");
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("RemoteException : ", remoteException);
            }
            mPersonalAccountListenerService = null;
            TraceLog.exitLog();
        }
    }
}
