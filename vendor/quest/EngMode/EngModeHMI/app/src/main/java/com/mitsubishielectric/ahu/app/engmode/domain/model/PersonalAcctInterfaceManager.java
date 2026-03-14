/**
 * @file       PersonalAcctInterfaceManager.java
 * @brief      PersonalAcctInterfaceManager This class creates a connection with PersonalAccountManager
 *             service class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.engmode.common.components.EngModeProperty;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.data.constant.EngModeServiceConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountEnggModeInterface;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountEnggModeListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceCallback;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief   PersonalAcctInterfaceManager This class creates a connection with PersonalAccountManager
 *          service class
 */
public class PersonalAcctInterfaceManager {

    /**
     * Instance variable for PersonalAcctInterfaceManager.
     */
    private static PersonalAcctInterfaceManager sInstance
            = new PersonalAcctInterfaceManager();

    /**
     * Instance of PersonalAccountServiceConnection.
     */
    private PersonalAccountServiceConnection mPersonalAccountServiceConnection = new
            PersonalAccountServiceConnection();
    /**
     * Instance of mIPersonalAccountEnggModeInterface.
     */
    private IPersonalAccountEnggModeInterface mIPersonalAccountEnggModeInterface;

    /**
     * Instance of mIPersonalAccountEnggModeInterface.
     */
    private IPersonalAccountServiceCallback mIPersonalAccountEnggModeCallback = null;

    /**
     * variable to hold Settings data
     */
    private String mSettingsData;

    /**
     * variable to hold Personal Account data
     */
    private String mPersonalAccount;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of EngModePropertyPool.
     */
    private EngModePropertyPool mEngModePropertyPool;

    /**
     * Instance of EngModeProperty.
     */
    private EngModeProperty mChangedEngModeId;

    /**
     * Instance of IPersonalAccountEnggModeListener.
     */
    private IPersonalAccountEnggModeListener mIPersonalAccountEnggModeListener = new
            IPersonalAccountEnggModeListener.Stub() {
            /**
             * @brief Method used to get personal account data from personal account service.
             */
            @Override
            public String exportAccountDataToEngineeringMode(String value) {
                String accountDataStatus;
                mPersonalAccount = value;
                mLogerInstance.info(EngModeLogIds
                        .PERSONALACCSERVICE_INTERFACE_MANAGER_ACCOUNT_DATA);
                updateData(EngModeHmiConstants.EngModeMainList.HWINFO_DOWNLOAD_USER_DATA,
                        mPersonalAccount);
                if (mPersonalAccount.isEmpty()) {
                    accountDataStatus = EngModeHmiConstants.EXPORTING_ACCOUNT_DATA_FAILURE;
                } else {
                    accountDataStatus = EngModeHmiConstants.EXPORTING_ACCOUNT_DATA_SUCCESS;
                }
                return accountDataStatus;
            }

            /**
             * @brief Method used to get settings data from personal account service.
             */
            @Override
            public String exportSettingsDataToEngineeringMode(String value) {
                String settingsDataStatus;
                mSettingsData = value;
                mLogerInstance.info(EngModeLogIds
                        .PERSONALACCSERVICE_INTERFACE_MANAGER_SETTINGS_DATA);
                updateData(EngModeHmiConstants.EngModeMainList.DOWNLOAD_SETTINGS,
                        mSettingsData);
                if (mSettingsData.isEmpty()) {
                    settingsDataStatus = EngModeHmiConstants.EXPORTING_SETTINGS_DATA_FAILURE;
                } else {
                    settingsDataStatus = EngModeHmiConstants.EXPORTING_SETTINGS_DATA_SUCCESS;
                }
                return settingsDataStatus;
            }


            /**
             * @brief method to update Data to the property pool.
             */
            private void updateData(int propertyName, String propertyValue) {
                List<EngModeListItem> detailList = mEngModePropertyPool
                        .getEngModeDetailList();
                for (int i = 0; i < detailList.size(); i++) {
                    if (detailList.get(i).getPropertyId() == propertyName) {
                        detailList.get(i).setPropertyValue(propertyValue);
                        break;
                    }
                }
                mEngModePropertyPool.setEngModeDetailList(detailList);
                mChangedEngModeId.setPropertyData(propertyName);
            }

    };

    /**
     * @brief Constructor of RadioServiceInterfaceManager class.
     */
    public PersonalAcctInterfaceManager() {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        mEngModePropertyPool = EngModePropertyPool.getInstance();

        //Get all observable properties for EngMode front
        if (mEngModePropertyPool != null) {
            mChangedEngModeId = mEngModePropertyPool.getObservable(EngModeHmiConstants
                    .EngModePropertyId.ENG_MODE_CHANGED_ID);
        } else {
            mLogerInstance.warn(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_PROPERTYPOOL_NOT_INITIALIZED);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief To get the Instance of RadioServiceInterfaceManager.
     * @return Instance of RadioServiceInterfaceManager.
     */
    public static PersonalAcctInterfaceManager getInstance() {
        return sInstance;
    }

    /**
     * @brief Method to Bind with device service through intent.
     * @param context : Context type.
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        if (mIPersonalAccountEnggModeCallback == null) {
            Intent personalAccountServiceIntent = new Intent();
            personalAccountServiceIntent.setClassName(EngModeHmiConstants.PA_SERVICE_PACKAGE_NAME,
                    EngModeHmiConstants.PA_SERVICE_PACKAGE_NAME
                            + EngModeHmiConstants.PA_SERVICE_CLASS_NAME);
            personalAccountServiceIntent.putExtra(EngModeHmiConstants.ACCOUNT_BINDER_TYPE,
                    EngModeHmiConstants.HMI_BINDER_TYPE);
            if (context.bindService(personalAccountServiceIntent,
                    mPersonalAccountServiceConnection, Context.BIND_AUTO_CREATE)) {
                mLogerInstance.info(EngModeLogIds.PA_SERVICE_INTERFACE_MANAGER_BINDING_SUCCESS);
            } else {
                mLogerInstance.warn(EngModeLogIds.PA_SERVICE_INTERFACE_MANAGER_BINDING_FAILURE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to restore User Account Data.
     * @param data : user profile data.
     * @return String : status of restoring.
     */
    public String restoreUserAccountData(String data) {
        String lResult = null;
        try {
            if (mIPersonalAccountEnggModeInterface != null) {
                lResult = mIPersonalAccountEnggModeInterface.restoreAccountDataFromEngineeringMode(data);
            } else {
                mLogerInstance.info(EngModeLogIds.ENG_MODE_PROFILE_ACC_INTERFACE_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(EngModeServiceConstants.TAG + "restoreUserData: remote exception",
                    remoteException);
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_RESTORE_USER_DATA_REMOTE_EX,
                    remoteException.toString());
        }
        return lResult;
    }


    /**
     * @brief Method to restore User settings Data.
     * @param data : user settings data.
     * @return String : status of restoring.
     */
    public String restoreUserSettingsData(String data) {
        String lResult = null;
        try {
            if (mIPersonalAccountEnggModeInterface != null) {
                lResult = mIPersonalAccountEnggModeInterface.restoreSettingsDataFromEngineeringMode(data);
            } else {
                mLogerInstance.info(EngModeLogIds.ENG_MODE_PROFILE_ACC_INTERFACE_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(EngModeServiceConstants.TAG + "restoreUserData: remote exception",
                    remoteException);
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_RESTORE_USER_DATA_REMOTE_EX,
                    remoteException.toString());
        }
        return lResult;
    }

    /**
     * Interface implementation for Personal account ServiceConnection.
     */
    private class PersonalAccountServiceConnection implements ServiceConnection {
        /**
         * @param name    : Component name.
         * @param service : Service object.
         * @brief Method invokes when service is connected.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mIPersonalAccountEnggModeCallback = IPersonalAccountServiceCallback.Stub
                    .asInterface(service);
            mLogerInstance.info(EngModeLogIds
                            .ENG_MODE_PERSONALACC_INTERFACE_MANAGER_SERVICE_CALLBACK_VALUE,
                    String.valueOf(mIPersonalAccountEnggModeCallback));
            try {
                mIPersonalAccountEnggModeCallback
                        .registerEngineeringModeCallBack(mIPersonalAccountEnggModeListener);
                mIPersonalAccountEnggModeInterface = mIPersonalAccountEnggModeCallback
                        .registerEngineeringModeInterface();
            } catch (RemoteException remoteException) {
                mLogerInstance.warn(EngModeLogIds
                                .ENG_MODE_PERSONALACC_INTERFACE_MANAGER_SERVICE_INTERFACE_NOT_FOUND_EXCEPTION,
                        String.valueOf(remoteException));
            } catch (IllegalStateException exception) {
                mLogerInstance.warn(EngModeLogIds
                                .ENG_MODE_PERSONALACC_INTERFACE_MANAGER_ON_SERVICECONNECTED_ILLEGALSTATEEXCEPTION,
                        exception.toString());
                TraceLog.exceptionLog(EngModeHmiConstants.TAG + "onServiceConnected: IllegalStateException",
                        exception);
            }
            TraceLog.exitLog();
        }

        /**
         * @param name : Component Name.
         * @brief Method invokes when service is disconnected.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mIPersonalAccountEnggModeCallback = null;
            mLogerInstance.info(EngModeLogIds
                    .ENG_MODE_PA_INTERFACE_MANAGER_ONSERVICEDISCONNECTED_SUCCESSFUL);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method get personal Account data.
     */
    public String getPersonalAccountData() {
        return mPersonalAccount;
    }

    /**
     * @brief Method get personal settings data.
     */
    public String getPersonalSettingsData() {
        return mSettingsData;
    }


    /**
     * @brief Method to set the vehicle proxy byte array.
     * @param context : Context of current Activity/Fragment.
     */
    public void unbindService(Context context) {
        TraceLog.entryLog();
        try {
            if (mIPersonalAccountEnggModeCallback != null) {
                mIPersonalAccountEnggModeCallback
                        .unregisterEngineeringModeCallBack(mIPersonalAccountEnggModeListener);
                mLogerInstance.info(EngModeLogIds
                        .PERSONAL_ACC_INTERFACE_MANAGER_UNREGISTERED_CALLBACKS);
                mIPersonalAccountEnggModeInterface = null;
                mIPersonalAccountEnggModeCallback = null;
                context.unbindService(mPersonalAccountServiceConnection);
            }
        } catch (RemoteException exception) {
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_PA_INTERFACE_MANAGER_UNREGISTERCALLBACK_EXCEPTION, exception.toString());
            TraceLog.exceptionLog(EngModeHmiConstants.TAG + "onServiceDisconnected: exception ",
                    exception);
        }
        TraceLog.exitLog();
    }

}
