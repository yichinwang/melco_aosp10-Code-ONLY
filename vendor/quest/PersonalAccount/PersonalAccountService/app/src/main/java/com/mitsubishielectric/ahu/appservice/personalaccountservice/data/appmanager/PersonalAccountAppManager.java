/**
 * @file        PersonalAccountAppManager.java
 * @brief       This class creates a connection with AppManager service class.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Amal Ramesan
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.appmanager;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TAG;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import com.fca.uconnectservice.ISecondAppStsCallback;
import com.fca.uconnectservice.ISecondAppStsManager;
import com.fca.uconnectservice.SecondAppSts;

/**
 * @brief PersonalAccountAppManager class creates a connection with AppManager service.
 */
public class PersonalAccountAppManager implements ServiceConnection {

    /**
     * Instance variable for PersonalAccountAppManager.
     */
    private static PersonalAccountAppManager sInstance;

    /**
     * Instance variable for Context.
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to hold the instance on ISecondAppStsManager.
     */
    private ISecondAppStsManager mISecondAppStsManager = null;

    /**
     * Member variable to hold the instance on SecondAppStsCallback.
     */
    private SecondAppStsCallback mISecondAppStsCallback = new SecondAppStsCallback();

    /**
     * Member variable for keeping the instance of PersonalAccountManager.
     */
    private final PersonalAccountManager mPersonalAccountManagerInstance = PersonalAccountManager
            .getAccountManagerInstance();

    /**
     * @brief PersonalAccountAppManager default constructor
     */
    private PersonalAccountAppManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);
    }

    /**
     * @brief To get the instance of PersonalAccountAppManager.
     * @return Instance of PersonalAccountAppManager.
     */
    public static PersonalAccountAppManager getInstance() {
        if (sInstance == null) {
            sInstance = new PersonalAccountAppManager();
        } else {
            log(Log.INFO, TAG, "sInstance is not null");
        }
        return sInstance;
    }

    /**
     * @brief Method to Bind with AppManager Service through intent.
     * @param context : Context.
     */
    public void bindAppManagerService(Context context) {
        this.mContext = context;
        Intent appManagerServiceIntent = new Intent();
        appManagerServiceIntent.setClassName(
                PersonalAccountServiceConstants.APP_MANAGER_SERVICE_PACKAGE_NAME,
                PersonalAccountServiceConstants.APP_MANAGER_SERVICE_CLASS_NAME);
        if (context.bindService(appManagerServiceIntent, this, Context.BIND_AUTO_CREATE)) {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_APP_MANAGER_BINDING_APP_SRV_SUCCESS,
                    "AppManager Service binding successful");
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_APP_MANAGER_BINDING_APP_SRV_FAILED,
                    "AppManager Service binding failed");
        }
    }

    /**
     * @brief Method is called when the the AppManager service is connected.
     * @param name    : Component Name.
     * @param service : binder service.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        if (service != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_APP_MANAGER_ON_SERVICE_CONNECT_SERVICE_NOT_NULL);
            mISecondAppStsManager = ISecondAppStsManager.Stub.asInterface(service);
            try {
                mISecondAppStsManager.registerSecondAppStsListener(mISecondAppStsCallback);
            } catch (RemoteException remoteException) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_APP_MANAGER_ON_SERVICE_CONNECT_REMOTE_EXCEPTION);
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_APP_MANAGER_ON_SERVICE_CONNECT_SERVICE_NULL);
        }
    }

    /**
     * @brief Method is called when the AppManager service is disconnected.
     * @param name : component name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        mISecondAppStsManager = null;
        if (mContext != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_APP_MANAGER_ON_SERVICE_DISCONNECT_CONTEXT_NOT_NULL);
            bindAppManagerService(mContext);
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_APP_MANAGER_ON_SERVICE_DISCONNECT_CONTEXT_IS_NULL);
        }
    }

    /**
     * @brief Method is using to check the availability of App manager service package name
     * @param updateStatus : SecondAppSts array type.
     */
    private void updateAppsStatus(SecondAppSts[] updateStatus) {
        if (updateStatus == null || updateStatus.length == 0) {
            return;
        }
        for (SecondAppSts sts : updateStatus) {
            if (PersonalAccountServiceConstants.CONNECTED_PROFILE_PACKAGE_NAME.equals(sts.getPackageName())) {
                if (sts.getAvailability()) {
                    mPersonalAccountManagerInstance.updateCloudAvailability(true);
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_APP_MANAGER_CONNECTED_PROFILE_AVAILABLE);
                } else {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_APP_MANAGER_CONNECTED_PROFILE_NOT_AVAILABLE);
                    mPersonalAccountManagerInstance.updateCloudAvailability(false);
                }
                break;
            }
        }
    }

    /**
     * @brief This class implemented for register callback
     */
    private class SecondAppStsCallback extends ISecondAppStsCallback.Stub {

        /**
         * @brief Method is using to check the App status change
         * @param updateStatus : SecondAppSts array type
         */
        @Override
        public void onSecondAppStsChange(SecondAppSts[] updateStatus) throws RemoteException {
            new Handler(Looper.getMainLooper()).post(() -> updateAppsStatus(updateStatus));
        }
    }
}
