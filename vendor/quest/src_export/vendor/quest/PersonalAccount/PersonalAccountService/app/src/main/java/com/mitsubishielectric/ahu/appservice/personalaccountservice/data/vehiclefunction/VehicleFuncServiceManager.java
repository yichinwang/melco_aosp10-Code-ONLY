/**
 * @file        VehicleFuncServiceManager.java
 * @brief       This class is used to vehicle setting service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Al Ameen
 */


package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.vehiclefunction;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * Class used to handled vehicle setting service.
 */
public class VehicleFuncServiceManager {

    /**
     * Singleton instance of VehicleFuncServiceManager
     */
    private static VehicleFuncServiceManager sVehicleFuncServiceManager
            = new VehicleFuncServiceManager();

    /**
     * Current Context
     */
    private Context mContext;

    /**
     * Instance of ISystemSettingServiceInterface
     */
    private ISystemSettingServiceInterface mSystemSettingServiceInterface = null;
    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility
            .PA_SRV_FUNCTION_ID);

    /**
     * Member variable to store object of IProjectionDeviceManagerCallbacks stub
     */
    private ISystemSettingServiceListener mSystemSettingServiceListener = new ISystemSettingServiceListener.Stub() {
        /**
         * @brief Device manager notification for audio settings
         * @param kind  : settings kind
         * @param value : settings value
         */
        @Override
        public void notifyStatus(int kind, int value) throws RemoteException {
            if (kind == SysInterfaceConstant.Kind.TOUCH_SCREEN_BEEP) {
                VehicleSettingManager.getInstance().setTouchScreenBeepValue(value);
            } else if (kind == SysInterfaceConstant.Kind.GEOLOCATION) {
                VehicleSettingManager.getInstance().setGeolocationValue(value);
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .VF_SERVICE_MNGR_ISYSTEM_SETTNG_SERVICE_LISTNR_INVALID_KIND);
            }
        }
    };

    /**
     * Settings service connection
     */
    private ServiceConnection mServiceConnection = new ServiceConnection() {

        /**
         * @brief Method used for service connection
         * @param componentName : component name.
         * @param iBinder : IBinder  Service instance.
         */
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            mSystemSettingServiceInterface = ISystemSettingServiceInterface.Stub.asInterface(iBinder);
            registerListener();
            if (iBinder != null) {
                try {
                    iBinder.linkToDeath(new IBinder.DeathRecipient() {
                        @Override
                        public void binderDied() {
                            if (mContext != null) {
                                bindService(mContext.getApplicationContext());
                            }
                        }
                    }, 0);
                } catch (RemoteException e) {
                    mLogUtility.warn(PersonalAccountLogUtilityConstants
                            .VF_SERVICE_MNGR_ONSERVICE_CONNECTED_REMOTE_EXCEPTION);
                }
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants.VF_SERVICE_MNGR_ONSERVICE_CONNECTED_IBINDER_NULL);
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            unregisterListener();
            mSystemSettingServiceInterface = null;
        }
    };

    /**
     * Method to get the VehicleFuncServiceManager instance.
     *
     * @return
     */
    public static VehicleFuncServiceManager getInstance() {
        return sVehicleFuncServiceManager;
    }

    /**
     * Method to initialize the setting service binding
     *
     * @param context current context
     */
    public void init(Context context) {
        this.mContext = context;
        if (mSystemSettingServiceInterface == null) {
            bindService(context.getApplicationContext());
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants.VF_SERVICE_MNGR_INIT_BINDED_ALREADY);
        }

    }


    /**
     * Method for binding Vehicle Function service.
     *
     * @param context current context
     */
    private void bindService(Context context) {
        if (context != null) {
            Intent vehicleServiceIntent = new Intent();
            vehicleServiceIntent.setClassName(SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME,
                    SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME
                            + SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_CLASS_NAME);
            if (context.bindService(vehicleServiceIntent, mServiceConnection, Context.BIND_AUTO_CREATE)) {
                mLogUtility.info(PersonalAccountLogUtilityConstants.VF_SERVICE_MNGR_BIND_SERVICE_SUCCESS);
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants.VF_SERVICE_MNGR_BIND_SERVICE_FAILED);
            }
        }
    }

    /**
     * Register the setting listener
     */
    private void registerListener() {
        if (mSystemSettingServiceInterface != null) {
            try {
                mSystemSettingServiceInterface
                        .subscribeSystemSettingsListener(
                                SysInterfaceConstant.Kind.TOUCH_SCREEN_BEEP, mSystemSettingServiceListener);
            } catch (RemoteException e) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants.VF_SERVICE_MNGR_REGISTER_LISTNER_REMOTE_EXCEPTION);
            }
        }
    }

    /**
     * Unregister the settings listener
     */
    private void unregisterListener() {
        if (mSystemSettingServiceInterface != null) {
            try {
                mSystemSettingServiceInterface
                        .unsubscribeSystemSettingsListener(
                                SysInterfaceConstant.Kind.TOUCH_SCREEN_BEEP, mSystemSettingServiceListener);
            } catch (RemoteException e) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .VF_SERVICE_MNGR_UNREGISTER_LISTNER_REMOTE_EXCEPTION);
            }
        }
    }

    /**
     * Method to get geolocation value from vehicle
     * @return geolocation value
     */
    public int getGeoLocation() {
        int geolLocationValue = 0;
        if (mSystemSettingServiceInterface != null) {
            try {
                geolLocationValue = mSystemSettingServiceInterface.getStatus(SysInterfaceConstant.Kind.GEOLOCATION);
            } catch (RemoteException e) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .VF_SERVICE_MNGR_GET_GEO_LOCATION_LISTNER_REMOTE_EXCEPTION);
            }
        }
        return geolLocationValue;
    }
}
