/**
 * @file        PhoneControlManager.java
 * @brief       This class interacts with Phone Service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.phone;

import static com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant.DEFAULT_BUNDLE_INT_VALUE;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyVehicle;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief PhoneControlManager class interacts with Phone Service.
 */
public class PhoneControlManager extends INotifyVehicle.Stub implements ServiceConnection {

    /**
     * Member variable to hold the static instance of PhoneControlManager.
     */
    private static final PhoneControlManager PHONE_CTL_MANAGER = new PhoneControlManager();

    /**
     * Member variable to hold the Phone service package name.
     */
    private static final String PS_PACKAGE =
            "com.mitsubishielectric.ahu.appservice.phoneservice";

    /**
     * Member variable to hold the Phone service Class name.
     */
    private static final String PS_SERVICE =
            "com.mitsubishielectric.ahu.appservice.phoneservice.PhoneService";

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of IPhoneService.
     */
    private IPhoneService mPhoneService = null;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Default constructor
     */
    private PhoneControlManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);

    }

    /**
     * @brief Method to get static instance of PhoneControlManager.
     * @return PhoneControlManager : Instance of PhoneControlManager.
     */
    public static PhoneControlManager getInstance() {
        entryLog();
        exitLog();
        return PHONE_CTL_MANAGER;
    }

    /**
     * @brief Method to Bind with Phone service through intent.
     * @param context : Context type.
     */
    public void bindPhoneService(Context context) {
        entryLog();
        mContext = context;
        if (mPhoneService == null) {
            Intent extSrvMngIntent = new Intent();
            extSrvMngIntent.setClassName(PS_PACKAGE, PS_SERVICE);
            extSrvMngIntent.putExtra(SystemSettingServiceConstant.BINDER_TYPE,
                    DEFAULT_BUNDLE_INT_VALUE);
            log("class name", PS_PACKAGE + PS_SERVICE);
            if (context.bindService(extSrvMngIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mLoggerInstance.warn(SystemSettingServiceLogId.PHONE_CONTROL_MANAGER_SERVICE_BINDING_SUCCESSFUL);
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.PHONE_CONTROL_MANAGER_SERVICE_BINDING_FAILED);
            }
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.PHONE_CONTROL_MANAGER_SERVICE_CONNECTED);
        }
        exitLog();
    }

    /**
     * @brief Method will call once Phone Service Connected.
     * @param componentName : Component Name.
     * @param iBinder : Binder.
     */
    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        entryLog();
        mPhoneService = IPhoneService.Stub.asInterface(iBinder);
        try {
            mPhoneService.registerVehicleCallbacks(this);
        } catch (RemoteException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId.PHONE_CONTROL_MANAGER_SERVICE_CONNECTION_EXCEPTION,
                    remoteException.getMessage());
        }
        exitLog();
    }

    /**
     * @brief Method will call once Phone Service disconnected.
     * @param componentName : Component Name
     */
    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        entryLog();
        mPhoneService = null;
        if (mContext != null) {
            bindPhoneService(mContext);
        }
        exitLog();
    }

    /**
     * @brief Method to get property value from Phone Service.
     * @param propertyId : property Id.
     * @return int : current value.
     */
    public int getProperty(int propertyId) {
        entryLog();
        if (mPhoneService == null) {
            mLoggerInstance.warn(SystemSettingServiceLogId
                    .PHONE_CONTROL_MANAGER_GET_PROPERTY_PHONE_CONTROL_SERVICE_NULL);
            SystemSettingManager.getInstance().bindService();
        }
        int currentValue = SystemSettingServiceConstant.DEFAULT_PHONE_VALUE_FALSE;
        if (mPhoneService != null) {
            try {
                if (propertyId == VsmServiceInterfaceConstants.Kind.DEVICE_MAMAGER) {
                    currentValue = mPhoneService.getCurrentCalls().isEmpty() ? SystemSettingServiceConstant
                            .DEFAULT_PHONE_VALUE_FALSE : SystemSettingServiceConstant.DEFAULT_PHONE_VALUE_TRUE;
                } else if (propertyId == VsmServiceInterfaceConstants.Kind.THREE_WAY_CALL_STATUS) {
                    currentValue = mPhoneService.isthreeWayCallAvailable() ? SystemSettingServiceConstant
                            .DEFAULT_PHONE_VALUE_TRUE : SystemSettingServiceConstant.DEFAULT_PHONE_VALUE_FALSE;
                } else {
                    log(SystemSettingServiceConstant.TAG,
                            "Property is not related to Device manager / Three way call status");
                    mLoggerInstance.info(SystemSettingServiceLogId.PHONE_CONTROL_MANAGER_THREE_WAY_CALL);
                }
            } catch (RemoteException remoteException) {
                mLoggerInstance.warn(SystemSettingServiceLogId.PHONE_CONTROL_MANAGER_GET_PROPERTY_EXCEPTION,
                        remoteException.getMessage());
            }
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.PHONE_CONTROL_MANAGER_GET_PROPERTY_PHONE_SERVICE_NULL);
        }
        exitLog();
        return currentValue;
    }


    /**
     * @brief This method notify call availability status.
     * @param isCallActive : call active or not (True/ false).
     */
    @Override
    public void activeCallAvailabilityChanged(boolean isCallActive) throws RemoteException {
        entryLog();
        log(SystemSettingServiceConstant.TAG, "Active call availability status " + isCallActive);
        mLoggerInstance.info(SystemSettingServiceLogId.PHONE_CONTROL_MANAGER_ACTIVE_CALL,
                isCallActive);
        if (isCallActive) {
            SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                    .DEVICE_MAMAGER, SystemSettingServiceConstant.DEFAULT_PHONE_VALUE_TRUE);
        } else {
            final Handler handler = new Handler(Looper.getMainLooper());
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    int currentValue = SystemSettingServiceConstant.DEFAULT_PHONE_VALUE_FALSE;
                    try {
                        currentValue = mPhoneService.getCurrentCalls().isEmpty() ? SystemSettingServiceConstant
                                .DEFAULT_PHONE_VALUE_FALSE : SystemSettingServiceConstant.DEFAULT_PHONE_VALUE_TRUE;
                    } catch (RemoteException exception) {
                        mLoggerInstance.info(SystemSettingServiceLogId
                                        .PHONE_CONTROL_MANAGER_CALL_AVAILABILITY_CHANGED_EXCEPTION,
                                exception.getMessage());
                    }
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .DEVICE_MAMAGER, currentValue);
                }
            }, PhoneConstants.CALL_TERMINATION_TIMEOUT_FOR_VEHICLE);
        }
        exitLog();
    }

    /**
     * @brief Method to handle Three way call availability status change.
     * @param isThreeWayCallActive : call active or not (True/ false).
     * @throws RemoteException : exception.
     */
    @Override
    public void activeThreeWayCallAvailabilityChanged(boolean isThreeWayCallActive) throws RemoteException {
        entryLog();
        log(SystemSettingServiceConstant.TAG, "Three way call availability status " + isThreeWayCallActive);
        mLoggerInstance.info(SystemSettingServiceLogId.PHONE_CONTROL_MANAGER_ACTIVE_3_WAY_CALL,
                isThreeWayCallActive);
        if (isThreeWayCallActive) {
            SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                    .THREE_WAY_CALL_STATUS, SystemSettingServiceConstant.DEFAULT_PHONE_VALUE_TRUE);
        } else {
            SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                    .THREE_WAY_CALL_STATUS, SystemSettingServiceConstant.DEFAULT_PHONE_VALUE_FALSE);
        }
        exitLog();
    }

}
