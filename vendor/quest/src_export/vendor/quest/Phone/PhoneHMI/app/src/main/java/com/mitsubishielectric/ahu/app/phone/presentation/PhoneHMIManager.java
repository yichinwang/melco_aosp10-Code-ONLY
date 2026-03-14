/**
 * @file PhoneHMIManager.java
 * @brief Manager class to check bind status
 * @copyright COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author Saji S A
 */

package com.mitsubishielectric.ahu.app.phone.presentation;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Process;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.IWidgetLoadingScreenObserver;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @brief Class used for Ext service binding .
 */
public class PhoneHMIManager {

    /**
     * int to store the delay time of vps early start status check.
     */
    private static final int VPS_EARLY_START_STATUS_CHECK_DELAY = 300;

    /**
     * int to store the delay time of vps early start status check.
     */
    private static final int EARLY_APP_START_STATUS_CHECK_DELAY = 0;
    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
    /**
     * variable to store the instance of PhoneHMIManager
     */
    private static PhoneHMIManager sPhoneHMIManager = null;
    /**
     * Variable to store EXT service bind reference counter.
     */
    private boolean mExtServiceBindStatus = false;
    /**
     * Variable to store EXT service bind reference counter.
     */
    private boolean mExtServiceBindOngoing = false;
    /**
     * Variable to store status of VPS early app started.
     */
    private boolean mIsAppEarlyStarted;
    /**
     * Variable to store status bar update handler.
     */
    private Handler mVpsStatusHandler;
    /**
     * Variable to store VPS handler thread.
     */
    private HandlerThread mVpsStatusHandlerThread;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Variable to store VPS binder set or not
     */
    private boolean mVehiclePowerServiceConnected;

    /**
     * Variable used to store the observers for sending information about loading screen.
     */
    private ArrayList<IWidgetLoadingScreenObserver>
            mWidgetLoadingScreenObservers = new ArrayList<IWidgetLoadingScreenObserver>();

    /**
     * Variable to check the VPS early app start status.
     */
    private Runnable mVpsStatusRunnable = () -> {
        try {
            if (VehiclePowerServiceManager.getInstance() != null) {
                mIsAppEarlyStarted = VehiclePowerServiceManager.getInstance().normalAppServicesStarted();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsAppEarlyStarted :"
                        + mIsAppEarlyStarted);
                sLogUtility.info(PhoneHmiLogIds.EARLY_APP_SERVICE_STARTED_VPS, mIsAppEarlyStarted);
                /*if mIsAppEarlyStarted is true, earlyAppStarted from VPS is checked else  */
                if (!mIsAppEarlyStarted) {
                    earlyAppStartedCheck(VPS_EARLY_START_STATUS_CHECK_DELAY);
                } else {
                    notifyEarlyAppBindStatus();
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "VehiclePowerServiceManager is null");
                sLogUtility.warn(PhoneHmiLogIds.VPS_INSTANCE_IS_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "exception" + remoteException);
            sLogUtility.warn(PhoneHmiLogIds.PHONE_HMI_MANAGER_VPS_REMOTE_EXCEPTION, remoteException.getMessage());
        }
    };
    /**
     * @brief Member variable for the instance of extended service manager connection.
     */
    private ServiceConnection mExtSrvMgrConnection = new ServiceConnection() {

        /**
         * @brief This method is called when the the extended service manager is connected.
         * @param name : component name.
         * @param service : binder service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mExtServiceBindStatus = true;
            sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_MANAGER_SERVICE_CONNECTED);
            onExtendedServiceConnected(service);
        }

        /**
         * @brief This method is called when the extended service manager is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mExtServiceBindStatus = false;
            //Re-Binding Extended Service
            bindExtendedService(mContext);
            sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_MANAGER_SERVICE_DISCONNECTED);
            TraceLog.exitLog();
        }
    };

    /**
     * Constructor of PhoneHMIManager.
     * @param sAppContext : Context instance.
     */
    private PhoneHMIManager(Context sAppContext) {
        TraceLog.entryLog();
        this.mContext = sAppContext;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "new process id in HMIManager: "
                + android.os.Process.myPid());
        mVpsStatusHandlerThread = new HandlerThread(getClass().getName(),
                Process.THREAD_PRIORITY_BACKGROUND);
        mVpsStatusHandlerThread.start();
        mVpsStatusHandler = new Handler(mVpsStatusHandlerThread.getLooper());
        findEarlyAppStartStatus(mContext);
        TraceLog.exitLog();
    }

    /**
     * @brief method will return the instance of PhoneHMIManager class
     * @param sAppContext : Context instance.
     * @return PhoneHMIManager : Instance of PhoneHMIManager
     */
    public static synchronized PhoneHMIManager getInstance(Context sAppContext) {
        TraceLog.entryLog();
        if (sPhoneHMIManager == null) {
            synchronized (PhoneHMIManager.class) {
                if (sPhoneHMIManager == null) {
                    sPhoneHMIManager = new PhoneHMIManager(sAppContext);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sPhoneHMIManager is not null");
            sLogUtility.warn(PhoneHmiLogIds.HMI_MANAGER_INSTANCE_IS_NULL);
        }
        TraceLog.exitLog();
        return sPhoneHMIManager;
    }

    /**
     * @brief Method to find early app status.
     * @param sAppContext : Context instance.
     */
    private void findEarlyAppStartStatus(Context sAppContext) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.FIND_EARLY_APP_STARTED,
                "findEarlyAppStartStatus: " + mIsAppEarlyStarted);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mIsAppEarlyStarted in findEarlyAppStartStatus" + mIsAppEarlyStarted);
        if (!mIsAppEarlyStarted) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mExtServiceBindOngoing in findEarlyAppStartStatus" + mExtServiceBindOngoing);
            sLogUtility.info(PhoneHmiLogIds.FIND_EXT_SERVICE_BINDING_STATUS,
                    "findExtBindingStatus: " + mExtServiceBindOngoing);
            if (!mExtServiceBindOngoing) {
                bindExtendedService(sAppContext);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mIsAppEarlyStarted in findEarlyAppStartStatus" + mIsAppEarlyStarted);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to bind service.
     * @param context : Instance of Context.
     */
    private void bindExtendedService(Context context) {
        TraceLog.entryLog();
        mExtServiceBindOngoing = true;
        if (context != null) {
            try {
                Intent intentExtService = new Intent(Const.ESM_PACKAGE);
                intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
                if (context.bindService(intentExtService, mExtSrvMgrConnection, Context.BIND_AUTO_CREATE)) {
                    //Do nothing
                } else {
                    mExtServiceBindOngoing = false;
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "mExtServiceBindStatus in bindExtendedService" + mExtServiceBindStatus);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "mExtServiceBindOngoing in bindExtendedService" + mExtServiceBindOngoing);
                sLogUtility.info(PhoneHmiLogIds.EXT_SERVICE_BINDING_STATUS, mExtServiceBindStatus);
            } catch (SecurityException exception) {
                mExtServiceBindOngoing = false;
                TraceLog.exceptionLog("bindExtendedService ", exception);
                sLogUtility.error(PhoneHmiLogIds.EXCEPTION_IN_EXTENDED_SERVICE_BINDING,
                        exception.getMessage());
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "context null bind popup service");
            mExtServiceBindOngoing = false;
            sLogUtility.warn(PhoneHmiLogIds.CONTEXT_IS_NULL);
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method to bind extended service manager.
     * @param binder : IBinder instance
     */
    private void onExtendedServiceConnected(IBinder binder) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_MANAGER_ON_EXTENDED_SERVICE_CONNECTED);
        if (binder != null) {
            ExtSrvManager.setBinder(binder);
            connectToVehiclePowerService(ExtSrvManager.getInstance());
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "binder : null");
            sLogUtility.warn(PhoneHmiLogIds.BINDER_INSTANCE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Connect to VehiclePowerService
     * @param extSrvManager : extended service param
     */
    private void connectToVehiclePowerService(ExtSrvManager extSrvManager) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONNECT_TO_VPS);
        if (extSrvManager != null) {
            IBinder vehiclePowerService = extSrvManager.getService(Const.VEHICLE_POWER_SERVICE);
            if (vehiclePowerService != null) {
                VehiclePowerServiceManager.setBinder(vehiclePowerService);
                mVehiclePowerServiceConnected = true;
                earlyAppStartedCheck(EARLY_APP_START_STATUS_CHECK_DELAY);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "vehiclePowerService is null");
                sLogUtility.warn(PhoneHmiLogIds.VEHICLE_POWER_SERVICE_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "CHECK extended service : null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the earlyAppStarted from VPS
     * @param delay : time intervel
     */
    private void earlyAppStartedCheck(int delay) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "delay :"
                + delay);
        sLogUtility.info(PhoneHmiLogIds.EARLY_APP_STARTED_CHECK_DELAY, delay);
        mVpsStatusHandler.removeCallbacks(mVpsStatusRunnable);
        mVpsStatusHandler.postDelayed(mVpsStatusRunnable, delay);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss loading screen using IWidgetLoadingScreenObserver.
     */
    private void notifyEarlyAppBindStatus() {
        TraceLog.entryLog();
        mVpsStatusHandler.removeCallbacks(mVpsStatusRunnable);
        if (mWidgetLoadingScreenObservers != null && mWidgetLoadingScreenObservers.size()
                > PhoneHmiConstants.CONSTANT_ZERO) {
            ArrayList<IWidgetLoadingScreenObserver>
                    widgetLoadingScreenObserversTemp = new ArrayList<>(mWidgetLoadingScreenObservers);
            for (IWidgetLoadingScreenObserver iWidgetLoadingScreenObserver : widgetLoadingScreenObserversTemp) {
                iWidgetLoadingScreenObserver.onDismissLoadScreen();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the status of earlyAppServicesStarted
     * @return boolean : status of earlyAppServicesStarted
     */
    public boolean isAppEarlyStarted() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsAppEarlyStarted :"
                + mIsAppEarlyStarted);
        sLogUtility.info(PhoneHmiLogIds.SERVICE_APP_STATUS_CHECK,
                "isAppEarlyStarted: " + mIsAppEarlyStarted);
        TraceLog.exitLog();
        return mIsAppEarlyStarted;
    }

    /**
     * @brief Method to register widget loading screen observer
     */
    public void register(IWidgetLoadingScreenObserver iWidgetLoadingScreenObserver) {
        TraceLog.entryLog();
        mWidgetLoadingScreenObservers.add(iWidgetLoadingScreenObserver);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unregister widget loading screen observer
     */
    public void unRegister(IWidgetLoadingScreenObserver iWidgetLoadingScreenObserver) {
        TraceLog.entryLog();
        mWidgetLoadingScreenObservers.remove(iWidgetLoadingScreenObserver);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to fetch early app started status from VPS directly
     * @return boolean : Early App started status
     */
    public boolean getEarlyAppStatusFromVehicle() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.GET_DEFAULT_EARLY_APP_SERVICE_STARTED_STS, mIsAppEarlyStarted);
        sLogUtility.info(PhoneHmiLogIds.GET_DEFAULT_EXTEND_SERVICE_BIND_STS, mExtServiceBindStatus);
        sLogUtility.info(PhoneHmiLogIds.GET_DEFAULT_VPS_BIND_STS, mVehiclePowerServiceConnected);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getEarlyAppStatusFromVehicle :"
                + mIsAppEarlyStarted + ":" + mExtServiceBindStatus + ":" + mVehiclePowerServiceConnected);
        if (!mIsAppEarlyStarted) {
            if (mExtServiceBindStatus) {
                try {
                    ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
                    if (extSrvManager != null && !mVehiclePowerServiceConnected) {
                        IBinder vehiclePowerService = extSrvManager.getService(Const.VEHICLE_POWER_SERVICE);
                        if (vehiclePowerService != null) {
                            VehiclePowerServiceManager.setBinder(vehiclePowerService);
                        }
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                "getEarlyAppStatusFromVehicle extSrvManager is null");
                        sLogUtility.warn(PhoneHmiLogIds.GEASFV_EXT_SRV_MGR_IS_NULL);
                    }
                    if (VehiclePowerServiceManager.getInstance() != null) {
                        mIsAppEarlyStarted = VehiclePowerServiceManager.getInstance().normalAppServicesStarted();
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "getEarlyAppStatusFromVehicle mIsAppEarlyStarted :" + mIsAppEarlyStarted);
                        sLogUtility.info(PhoneHmiLogIds.GET_EARLY_APP_SERVICE_STARTED_VPS, mIsAppEarlyStarted);
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                "getEarlyAppStatusFromVehicle VehiclePowerServiceManager is null");
                        sLogUtility.warn(PhoneHmiLogIds.GEASFV_VPS_INSTANCE_IS_NULL);
                    }
                } catch (RemoteException | IllegalStateException exception) {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "getEarlyAppStatusFromVehicle exception" + exception);
                    sLogUtility.warn(PhoneHmiLogIds.PHONE_HMI_MANAGER_DIRECT_VPS_REMOTE_EXCEPTION,
                            exception.getMessage());
                }
            } else {
                // Do nothing
            }
        }
        TraceLog.exitLog();
        return mIsAppEarlyStarted;
    }

    /**
     * @breif Method to reset values when system shuts down
     */
    public void resetOnAppStop() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneHMIManager resetOnAppStop");
        sLogUtility.info(PhoneHmiLogIds.ENTRY_ON_APP_STOP);
        sPhoneHMIManager = null;
        mIsAppEarlyStarted  = false;
        mExtServiceBindOngoing = false;
        mVpsStatusHandler.removeCallbacks(mVpsStatusRunnable);
        if (mVpsStatusHandlerThread != null) {
            mVpsStatusHandlerThread.quit();
            mVpsStatusHandlerThread = null;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the status of PhoneHMIManager availability
     * @return boolean : true if instance availabe
     */
    public static boolean isInstanceAvailable() {
        TraceLog.entryLog();
        return (sPhoneHMIManager != null);
    }

}
