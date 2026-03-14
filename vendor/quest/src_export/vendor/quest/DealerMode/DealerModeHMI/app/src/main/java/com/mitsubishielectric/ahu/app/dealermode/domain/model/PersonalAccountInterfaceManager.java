/**
 * @file       PersonalAccountInterfaceManager.java
 * @brief      PersonalAccountInterfaceManager This class creates a connection with PersonalAccountManager
 *             service class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.data.constant.DealerModeServiceConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountDealerModeInterface;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountDealerModeListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceCallback;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   PersonalAccountInterfaceManager This class creates a connection with PersonalAccountManager
 *          service class
 */
public class PersonalAccountInterfaceManager {

    /**
     * Instance variable for PersonalAccountInterfaceManager.
     */
    private static PersonalAccountInterfaceManager sInstance
            = new PersonalAccountInterfaceManager();

    /**
     * Instance variable for PersonalAccountInterface.
     */
    private IPersonalAccountDealerModeInterface mIPersonalAccountInterface;

    /**
     * Instance variable for PersonalAccountCallback.
     */
    private IPersonalAccountServiceCallback mIPersonalAccountCallback = null;

    /**
     * Instance of PersonalAccount value.
     */
    private String mOutputPersonalAccount;

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Variable to strore boolean value for unbond service
     */
    private boolean mIsUnbindService;

    /**
     * Member variable for service bound check
     */
    private boolean mIsBound = false;

    /**
     * Instance of PersonalAccountServiceConnection.
     */
    private PersonalAccountServiceConnection mPersonalAccountServiceConnection = new
            PersonalAccountServiceConnection();

    private IPersonalAccountDealerModeListener mIPersonalAccountListener = new
            IPersonalAccountDealerModeListener.Stub() {
            @Override
            public String exportSettingsDataToDealerMode(String value) throws RemoteException {
                String accountDataStatus;
                mLogerInstance.info(DealerModeLogIds.DEALER_MODE_GET_VALUE_FROM_PERSONAL_ACC, value);
                mOutputPersonalAccount = value;
                if (mOutputPersonalAccount.isEmpty()) {
                    accountDataStatus = DealerModeHmiConstants.EXPORTING_ACCOUNT_DATA_FAILURE;
                } else {
                    accountDataStatus = DealerModeHmiConstants.EXPORTING_ACCOUNT_DATA_SUCCESS;
                }
                return accountDataStatus;
            }
        };

    /**
     * @brief Constructor of DealerModeInterfaceManager class.
     */
    private PersonalAccountInterfaceManager() {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief To get the Instance of DealerModeInterfaceManager.
     * @return Instance of DealerModeInterfaceManager.
     */
    public static PersonalAccountInterfaceManager getInstance() {
        return sInstance;
    }

    /**
     * @brief Method to Bind with DealerMode service through intent.
     * @param context : Context type.
     */
    public void bindService(Context context) {
        if (!mIsBound) {
            mContext = context;
            Intent profileServiceIntent = new Intent();
            profileServiceIntent.setClassName(DealerModeServiceConstants.PROFILE_SERVICE_PACKAGE_NAME,
                    DealerModeServiceConstants.PROFILE_SERVICE_PACKAGE_NAME + DealerModeServiceConstants
                            .PROFILE_SERVICE_CLASS_NAME);
            profileServiceIntent.putExtra(DealerModeServiceConstants.DEALER_MODE_BINDER_TYPE, 2);
            boolean bindResult = context.bindService(profileServiceIntent, mPersonalAccountServiceConnection,
                    Context.BIND_AUTO_CREATE);
            if (bindResult) {
                mIsBound = true;
                mLogerInstance.info(DealerModeLogIds.DEALER_MODE_PROFILE_SERVICE_BIND);
            } else {
                mLogerInstance.info(DealerModeLogIds.DEALER_MODE_PROFILE_SERVICE_BIND_FAILED);
            }
        }
    }

    /**
     * @brief Method to get User Account Data.
     */
    public String getUserAccountData() {
        return  mOutputPersonalAccount;
    }

    /**
     * @brief Method to restore UserData.
     * @param data : user profile data
     * @return String : status of restoring.
     */
    public String restoreUserAccountData(String data) {
        String restoreResult = null;
        try {
            if (mIPersonalAccountInterface != null) {
                restoreResult = mIPersonalAccountInterface.importDataFromDealerMode(data);
            } else {
                mLogerInstance.info(DealerModeLogIds.DEALER_MODE_PROFILE_ACC_INTERFACE_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(DealerModeServiceConstants.TAG + "restoreUserAccountData: remote exception",
                    remoteException);
            mLogerInstance.error(DealerModeLogIds.DEALER_MODE_RESTORE_USER_DATA_REMOTE_EX,
                    remoteException.toString());
        }
        return restoreResult;
    }

    /**
     * Interface implementation for Personal account ServiceConnection.
     */
    public class PersonalAccountServiceConnection implements ServiceConnection {
        /**
         * @brief Method invokes when service is connected.
         * @param name    : Component name.
         * @param service : Service object.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            if (!mIsBound) {
                return;
            }
            TraceLog.entryLog();
            mIPersonalAccountCallback = IPersonalAccountServiceCallback.Stub.asInterface(service);
            try {
                mIPersonalAccountCallback.registerDealerModeCallBack(mIPersonalAccountListener);
                mIPersonalAccountInterface = mIPersonalAccountCallback
                        .registerDealerModeInterface();
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(DealerModeServiceConstants.TAG + "onServiceConnected: remote exception",
                        remoteException);
                mLogerInstance.error(DealerModeLogIds.DEALER_MODE_RESTORE_SERVICE_CONN_REMOTE_EX,
                        remoteException.toString());
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method invokes when service is disconnected.
         * @param name : Component Name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mIPersonalAccountCallback = null;
            mLogerInstance.info(DealerModeLogIds
                    .DEALER_MODE_PA_INTERFACE_MANAGER_ONSERVICEDISCONNECTED_SUCCESSFUL);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to set the vehicle proxy byte array.
     * @param context : Context of current Activity/Fragment.
     */
    public void unbindService(Context context) {
        TraceLog.entryLog();
        if (!mIsBound) {
            return;
        }
        try {
            if (mIPersonalAccountCallback != null) {
                mIPersonalAccountCallback
                        .unregisterDealerModeCallBack(mIPersonalAccountListener);
            }
            mIPersonalAccountInterface = null;
            mIPersonalAccountCallback = null;
            context.unbindService(mPersonalAccountServiceConnection);
            mIsBound = false;

        } catch (RemoteException e) {
            mLogerInstance.error(DealerModeLogIds
                    .DEALER_MODE_PA_INTERFACE_MANAGER_UNREGISTERCALLBACK_EXCEPTION, e.toString());
            TraceLog.exceptionLog(DealerModeHmiConstants.TAG + "onServiceDisconnected: exception ",
                    e);
        }
        TraceLog.exitLog();
    }
}
