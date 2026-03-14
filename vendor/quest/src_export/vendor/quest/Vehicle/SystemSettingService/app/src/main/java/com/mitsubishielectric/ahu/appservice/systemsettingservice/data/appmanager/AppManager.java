/**
 * @file AppManager.java
 * @brief AppManager class provides all functionality related to AppManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.appmanager;

import static com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant.DEFAULT_BUNDLE_INT_VALUE;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingsFormatter;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import com.fca.uconnectservice.ISecondAppStsCallback;
import com.fca.uconnectservice.ISecondAppStsManager;
import com.fca.uconnectservice.SecondAppSts;

import java.util.HashMap;

/**
 * @brief AppManager class provides all functionality related to AppManager
 */
public class AppManager implements IAppManager {
    /**
     * Member variable to hold the package name of phev app
     */
    public static final String APP_PACKAGE_PHEV = "com.fca.uconnect.phev";

    /**
     * Member variable to hold the package name of battery vehicle app
     */
    public static final String APP_PACKAGE_BATTERY_VEHICLE = "com.fca.uconnect.batteryvehicle";

    /**
     * Member variable to hold the package name of battery vehicle app
     */
    public static final String APP_PACKAGE_MHEV = "com.fca.uconnect.mhev";

    /**
     * Member variable to hold the static instance of IsmManager.
     */
    private static final AppManager APP_MANAGER = new AppManager();


    /**
     * Member variable to hold the instance of application context.
     */
    private Context mContext;

    /**
     * Member variable to hold instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold instance of ISecondAppStsManager
     */
    private ISecondAppStsManager mSecondAppStsManager;

    /**
     * Member variable to store the status received from App Manager
     */
    private int mStatusReceived = SystemSettingServiceConstant.DEFAULT_PHONE_VALUE_FALSE;

    /**
     * Member variable holds list of mapping data between package name and corresponding package
     * value
     */
    private HashMap<String, Boolean> mSecondAppPackages = secondAppPackages();


    /**
     * Member variable to hold the secondAppList
     */
    private HashMap<String, Integer> mSecondAppList = secondAppList();


    /**
     * @brief Listener class for notifying aidl broadcast from AppManger service.
    This will notify second app status change notifications.
     */
    private ISecondAppStsCallback mSecondAppStsChangeListener = new ISecondAppStsCallback.Stub() {
        /**
         * @brief Listener method for receiving second app status change  notifications.
         * @param     updateStatus : Key action.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onSecondAppStsChange(SecondAppSts[] updateStatus) throws RemoteException {
            entryLog();
            Log.d("SYS_APP", "onSecondAppStsChange");
            mLoggerInstance.info(SystemSettingServiceLogId.ON_SECOND_APP_STS_CHANGE, updateStatus.toString());
            String carModel = SystemSettingsFormatter.getInstance().getVehicleModel();
            if (carModel.equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.BEV)
                    || carModel.equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.COMPASS)
                    || carModel.equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.TIPO)) {
                updateSeconAppPackages(updateStatus, carModel);
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "app visibilty is not applicable");
            }
            exitLog();
        }
    };

    /**
     * @brief Member variable for the instance of AppManager service connection.
     */
    private ServiceConnection mAppManagerConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            Log.d("SYS_APP", "onServiceConnected");
            mSecondAppStsManager = ISecondAppStsManager.Stub.asInterface(service);
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "SecondApp Status Manager");
            registerSeconAppListerner();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            Log.d("SYS_APP", "onServiceDisconnected");
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "service disconnected");
            mSecondAppStsManager = null;
            if (mContext != null) {
                bindAppManagerService(mContext);
            }
        }
    };

    /**
     * @brief Default Constructure.
     */
    private AppManager() {
        mLoggerInstance = LogUtility.getLogInstance();
    }

    /**
     * @brief Method to get static instance of AppManager.
     * @return APP_MANAGER : Instance of AppManager.
     */
    public static AppManager getInstance() {
        entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, " instance method return ");
        exitLog();
        return APP_MANAGER;
    }

    /**
     * @brief Method to set application context.
     * @param context : instance of Context
     */
    @Override
    public void setContext(Context context) {
        Log.d("SYS_APP", "setContext");
        this.mContext = context;
    }

    @Override
    public void bindAppManagerService(Context context) {
        entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "AppManager bind service");
        Log.d("SYS_APP", "bindAppManagerService");
        mContext = context;
        Intent intentAppManagerService = new Intent();
        intentAppManagerService.setClassName(SystemSettingServiceConstant.APP_MANAGER_PACKAGE_NAME,
                SystemSettingServiceConstant.APP_MANAGE_SERVICE_NAME);
        intentAppManagerService.putExtra(SystemSettingServiceConstant.BINDER_TYPE,
                DEFAULT_BUNDLE_INT_VALUE);
        if (mContext.bindService(intentAppManagerService, mAppManagerConnection,
                Context.BIND_AUTO_CREATE)) {
            Log.d("SYS_APP", "bindAppManagerService 1");
            mLoggerInstance.info(SystemSettingServiceLogId.APPMANAGER_BINDER_SUCCESSFUL);
        } else {
            Log.d("SYS_APP", "bindAppManagerService 2");
            mLoggerInstance.info(SystemSettingServiceLogId.APPMANAGER_BINDER_UNSUCCESSFUL);
        }
        exitLog();

    }

    /**
     * @brief Method to register second app listener.
     */
    public void registerSeconAppListerner() {
        entryLog();
        Log.d("SYS_APP", "registerSeconAppListerner");
        try {
            if (mSecondAppStsManager != null) {
                Log.d("SYS_APP", "registerSeconAppListerner 1");
                mSecondAppStsManager.registerSecondAppStsListener(mSecondAppStsChangeListener);
                mLoggerInstance.info(SystemSettingServiceLogId.REGISTER_SECOND_APP_LISTENER);
            } else {
                Log.d("SYS_APP", "registerSeconAppListerner 2");
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        " Not Registered SecondApp Status Manager is null");
            }
        } catch (RemoteException e) {
            Log.d("SYS_APP", "registerSeconAppListerner 3");
            mLoggerInstance.info(SystemSettingServiceLogId.REGISTER_SECOND_APP_LISTENER_REMOTE_EXCEPTION);

        }
        exitLog();
    }

    /**
     * @brief Method to unregister second app listener.
     */
    public void unregisterSeconAppListerner() {
        entryLog();
        try {
            if (mSecondAppStsManager != null) {
                mSecondAppStsManager.unregisterSecondAppStsListener(mSecondAppStsChangeListener);
                mLoggerInstance.info(SystemSettingServiceLogId.UNREGISTER_SECOND_APP_LISTENER);
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        " Cant  unRegister SecondApp Status Manager is null");
            }
        } catch (RemoteException e) {
            mLoggerInstance.info(SystemSettingServiceLogId.UNREGISTER_SECOND_APP_LISTENER_REMOTE_EXCEPTION);
        }
        exitLog();
    }

    /**
     *  @brief Method to set the software packages and value map with properties.
     *  @return softwarepackageeMap : Reference to psoftware ackages map.
     */
    public HashMap<String, Boolean> secondAppPackages() {

        HashMap<String, Boolean> map = new HashMap<>();

        map.put(SysInterfaceConstant.SecondAppPackage.AOTA_UPDATER, true);
        map.put(SysInterfaceConstant.SecondAppPackage.AOTA, true);
        map.put(SysInterfaceConstant.SecondAppPackage.ASSIST, true);
        map.put(SysInterfaceConstant.SecondAppPackage.BATTERY_VEHICLE, true);
        map.put(SysInterfaceConstant.SecondAppPackage.ECO_ALGORITHM_SERVICE, true);
        map.put(SysInterfaceConstant.SecondAppPackage.ECO_CACHING, true);
        map.put(SysInterfaceConstant.SecondAppPackage.IVA, true);
        map.put(SysInterfaceConstant.SecondAppPackage.IVM, true);
        map.put(SysInterfaceConstant.SecondAppPackage.MARKET, true);
        map.put(SysInterfaceConstant.SecondAppPackage.PHEV, true);
        map.put(SysInterfaceConstant.SecondAppPackage.SOS, true);
        map.put(SysInterfaceConstant.SecondAppPackage.TC, true);
        map.put(SysInterfaceConstant.SecondAppPackage.WIFI_HOTSTOP, true);
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "initialized the second App Packages Hash map : " + map.toString());
        return map;
    }


    /**
     *  @brief Method to set the software packages and value map with properties.
     *  @return softwarepackageeMap : Reference to psoftware ackages map.
     */
    public HashMap<String, Integer> secondAppList() {

        HashMap<String, Integer> map = new HashMap<>();
        map.put(SysInterfaceConstant.SecondAppPackage.BATTERY_VEHICLE, -1);
        map.put(SysInterfaceConstant.SecondAppPackage.PHEV, -1);
        map.put(SysInterfaceConstant.SecondAppPackage.MHEV, -1);
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "initialized the second App list Hash map : " + map.toString());
        return map;
    }

    /**
     *  @brief Method to update the second app packages .
     */
    public void updateSeconAppPackages(SecondAppSts[] updateStatus, String carModel) {
        Log.d("SYS_APP", "updateSeconAppPackages length - " + updateStatus.length);
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "second App Packages : " + updateStatus.toString());
        int previousStatus = -1;
        int receivedStatus = -1;

        int previousPhevStatus = -1;
        int receivedPhevStatus = -1;

        int previousMhevStatus = -1;
        int receivedMhevStatus = -1;

        //To get current status of the app
        if (carModel.equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.BEV)) {
            previousStatus = mSecondAppList.get(APP_PACKAGE_BATTERY_VEHICLE);
        } else if (carModel.equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.COMPASS)
                || carModel.equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.TIPO)) {
            previousStatus = mSecondAppList.get(APP_PACKAGE_PHEV);
        } else if (carModel.equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.TIPO)) {
            previousPhevStatus = mSecondAppList.get(APP_PACKAGE_PHEV);
            previousMhevStatus = mSecondAppList.get(APP_PACKAGE_MHEV);
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "updateSeconAppPackages car model : " + carModel);
        }

        for (int i = 0; i < updateStatus.length; i++) {
            Log.d("SYS_APP", "updateSeconAppPackages - " + updateStatus[i].getPackageName()
                    + " - " + updateStatus[i].getAvailability());
            if (carModel.equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.BEV)) {
                if (updateStatus[i].getPackageName().equalsIgnoreCase(APP_PACKAGE_BATTERY_VEHICLE)) {
                    setAppManagerNotificationReceivedStatus(SystemSettingServiceConstant
                            .DEFAULT_PHONE_VALUE_TRUE);
                    mSecondAppPackages.put(updateStatus[i].getPackageName(),
                            updateStatus[i].getAvailability());
                    mSecondAppList.put(updateStatus[i].getPackageName(),
                            (updateStatus[i].getAvailability()) ? 1 : 0);

                }
            } else if (carModel.equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.COMPASS)
                    || carModel.equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.TIPO)) {
                if (updateStatus[i].getPackageName().equalsIgnoreCase(APP_PACKAGE_PHEV)) {
                    setAppManagerNotificationReceivedStatus(SystemSettingServiceConstant
                            .DEFAULT_PHONE_VALUE_TRUE);
                    mSecondAppPackages.put(updateStatus[i].getPackageName(),
                            updateStatus[i].getAvailability());
                    mSecondAppList.put(updateStatus[i].getPackageName(),
                            (updateStatus[i].getAvailability()) ? 1 : 0);
                }
            } else if (carModel.equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.TIPO)) {
                if (updateStatus[i].getPackageName().equalsIgnoreCase(APP_PACKAGE_MHEV)) {
                    setAppManagerNotificationReceivedStatus(SystemSettingServiceConstant
                            .DEFAULT_PHONE_VALUE_TRUE);
                    mSecondAppPackages.put(updateStatus[i].getPackageName(),
                            updateStatus[i].getAvailability());
                    mSecondAppList.put(updateStatus[i].getPackageName(),
                            (updateStatus[i].getAvailability()) ? 1 : 0);
                } else if (updateStatus[i].getPackageName().equalsIgnoreCase(APP_PACKAGE_PHEV)) {
                    setAppManagerNotificationReceivedStatus(SystemSettingServiceConstant
                            .DEFAULT_PHONE_VALUE_TRUE);
                    mSecondAppPackages.put(updateStatus[i].getPackageName(),
                            updateStatus[i].getAvailability());
                    mSecondAppList.put(updateStatus[i].getPackageName(),
                            (updateStatus[i].getAvailability()) ? 1 : 0);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "package name: " + updateStatus[i].getPackageName());
                }
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "updateSeconAppPackages car model : " + carModel);
            }
        }

        //To get received status of the app
        if (carModel.equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.BEV)) {
            receivedStatus = mSecondAppList.get(APP_PACKAGE_BATTERY_VEHICLE);
        } else if (carModel.equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.COMPASS)
                || carModel.equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.TIPO)) {
            receivedStatus = mSecondAppList.get(APP_PACKAGE_PHEV);
        } else if (carModel.equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.TIPO)) {
            receivedPhevStatus = mSecondAppList.get(APP_PACKAGE_PHEV);
            receivedMhevStatus = mSecondAppList.get(APP_PACKAGE_MHEV);
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "updateSeconAppPackages car model : " + carModel);
        }

        Log.d("SYS_APP", "updateSeconAppPackages prev status : " + previousStatus
                + " Cur status: " + receivedStatus + " carModel : " + carModel);
        //To notify HMI only if there is a new change

        if (previousStatus != receivedStatus && (carModel
                .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.BEV)
                || carModel.equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.COMPASS))) {
            Log.d("SYS_APP", "updateSeconAppPackages notification sent for bev or compass");
            SystemSettingManager.getInstance().notifyStatus(SysInterfaceConstant.Kind
                    .SECOND_APP_PACKAGES_LIST, SystemSettingServiceConstant
                    .DEFAULT_PHONE_VALUE_TRUE);
        } else if (carModel.equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.TIPO)) {
            if (previousPhevStatus != receivedPhevStatus) {
                Log.d("SYS_APP", "updateSeconAppPackages notification sent for tipo phev");
                SystemSettingManager.getInstance().notifyStatus(SysInterfaceConstant.Kind
                        .SECOND_APP_PACKAGES_LIST, SystemSettingServiceConstant
                        .DEFAULT_PHONE_VALUE_TRUE);
            }

            if (previousMhevStatus != receivedMhevStatus) {
                Log.d("SYS_APP", "updateSeconAppPackages notification sent for tipo mhev");
                SystemSettingManager.getInstance().notifyStatus(SysInterfaceConstant.Kind
                        .SECOND_APP_PACKAGES_LIST, SystemSettingServiceConstant
                        .DEFAULT_PHONE_VALUE_TRUE);
            }
        } else {
            Log.d("SYS_APP", "updateSeconAppPackages notification not sent");
        }
    }

    /**
     *  @brief Method to get the software packages and hash map with .
     *  @return mSecondAppPackages : Reference to psoftware ackages map.
     */
    public HashMap<String, Boolean> getSecondAppHashMap() {
        Log.d("SYS_APP", "getSecondAppHashMap");
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "second App Packages : " + mSecondAppPackages.toString());
        return mSecondAppPackages;
    }

    /**
     * @brief Method to get the status of notification from App manager
     * @return int : Status of notification received
     */
    public int getAppManagerNotificationReceivedStatus() {
        Log.d("SYS_APP", "getAppManagerNotificationReceivedStatus" + mStatusReceived);
        return mStatusReceived;
    }

    /**
     * @brief Method to set the status of notification from App manager
     * @param  statusReceived : Status of notification received
     */
    public void setAppManagerNotificationReceivedStatus(int statusReceived) {
        Log.d("SYS_APP", "setAppManagerNotificationReceivedStatus" + statusReceived);
        mStatusReceived = statusReceived;
    }

}
