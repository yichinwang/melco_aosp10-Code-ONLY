/**
 * @file        PersonalAccountServiceManager.java
 * @brief       PersonalAccountServiceManager This class creates a connection with PersonalAccount Service class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.personalaccount;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountUtilInterface;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief PersonalAccountServiceManager class creates a connection with PersonalAccount Service class.
 */
public class PersonalAccountServiceManager implements ServiceConnection {


    /**
     * Instance variable for PersonalAccountServiceManager.
     */
    private static PersonalAccountServiceManager sInstance = new PersonalAccountServiceManager();

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of IComfortSeatServiceInterface.
     */
    private IPersonalAccountUtilInterface mPersonalAccUtilServiceInterface = null;

    /**
     * Instance of IPersonalAccountListenerService.
     */
    private IPersonalAccountListenerService mIPersonalAccountListenerService  = null;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * @brief Constructor of VehicleControlManager class.
     */
    private PersonalAccountServiceManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
    }

    /**
     * @brief To get the Instance of VsmServiceManager.
     * @return Instance of VsmServiceManager.
     */
    public static PersonalAccountServiceManager getInstance() {
        return sInstance;
    }


    /**
     * @brief Method to Bind with vehicle service through intent.
     * @param context : Context type.
     */
    public void bindService(Context context) {

        mContext = context;
        if (mIPersonalAccountListenerService == null) {
            Intent profileServiceIntent = new Intent();
            profileServiceIntent.setAction(PersonalAccountListenerConstants.SERVICE_BIND_ACTION);
            profileServiceIntent.setClassName(PersonalAccountListenerConstants
                            .PROFILE_SERVICE_PACKAGE_NAME,
                    PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME
                            + PersonalAccountListenerConstants.PROFILE_SERVICE_CLASS_NAME);

            mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_COMFORT_SET_SERVICE_PACKAGE_NAME,
                    PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME
                            + PersonalAccountListenerConstants.PROFILE_SERVICE_CLASS_NAME);

            profileServiceIntent.putExtra(IpcServiceManagerConstants.BINDER_TYPE,
                    IpcServiceManagerConstants.DEFAULT_INT_VALUE);
            if (context.bindService(profileServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_PERSONAL_ACC_SERVICE_BIND_SUCCESS);
            } else {
                mLoggerInstance.warn(IpcServiceManagerConstants.IPC_MANAGER_PERSONAL_ACC_SERVICE_BIND_FAILED);
            }
        } else {
            mLoggerInstance.debug(IpcServiceManagerConstants.NULL_INTERFACE,
                    "Bind service PersonalAccountInterface is null");
        }

    }


    /**
     * @brief To get PersonalAccount Data.
     * @return byte array values.
     */
    public  int[] getPersonalAccData() {
        int[] data = null;
        try {
            if (mPersonalAccUtilServiceInterface != null) {
                data = mPersonalAccUtilServiceInterface.getPersonalAccountDataValues();
                mLoggerInstance.debug(IpcServiceManagerConstants.IPC_PERSONAL_ACC_SERVICE_GET_VALUES,
                        new Integer[]{data[IpcManagerConstants.PersonalAccData.PROFILE_NUMBER],
                                data[IpcManagerConstants.PersonalAccData.PROFILE_SAVE_RECALL],
                                data[IpcManagerConstants.PersonalAccData.CLEAR_PERSONAL_DATA],
                                data[IpcManagerConstants.PersonalAccData.RETSORE_DEFAULT_SETTING]});

            } else {
                mLoggerInstance.debug(IpcServiceManagerConstants.NULL_INTERFACE, "PersonalAccountInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getPersonalAccountDataValues() exception occurred", e);
            mLoggerInstance.warn(IpcServiceManagerConstants.IPC_MANAGER_PERSONAL_ACC_SERVICE_GET_VALUE_ERROR,
                    e.getMessage());
        }
        return data;
    }



    /**
     * @brief Method invokes when service is connected.
     * @param name    : Component name.
     * @param service : Service object.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        mIPersonalAccountListenerService = IPersonalAccountListenerService.Stub.asInterface(service);
        try {
            mPersonalAccUtilServiceInterface = mIPersonalAccountListenerService.registerUtilInterfaces();
        } catch (RemoteException e) {
            TraceLog.exceptionLog("onServiceConnected() exception occurred", e);
        }

    }

    /**
     * @brief Method invokes when service is disconnected.
     * @param name : Component Name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        mPersonalAccUtilServiceInterface = null;
        if (mContext != null) {
            bindService(mContext);
        }
    }
}
