/**
 * @file IsmManager.java
 * @brief IsmManager provides all functionality related to InfotainmentStateManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Abhilash
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.ism;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EHvacPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRearCameraDisplayStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.hvacpopup.ScreenOffHvacPopupManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;

/**
 * @brief IsmManager provides all functionality related to InfotainmentStateManager.
 */
public class IsmManager extends
    ISStateChangeListener.Stub implements IIsmManager {

    /**
     * Constant for Message ANTITHEFT
     */
    private static final String ANTITHEFT = "ANTITHEFT";

    /**
     * Member variable to hold the static instance of IsmManager.
     */
    private static IsmManager sIsmManager;

    /**
     * Member variable to hold the instance of application context.
     */
    private Context mContext;

    /**
     * Member variable to hold instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    private IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * Member to hold the listeners of IIsmBinderReceiver.
     */
    private ArrayList<IIsmListener> mIsmBinderListener = new ArrayList<>();

    /**
     * Member variable to hold the initial status of AntiTheft.
     */
    private int mAntiTheftStatus = VsmServiceInterfaceConstants.AntiTheftStatus.OFF;

    /**
     * Member variable to store Screen On/Off status.
     */
    private boolean mScreenOnOffStatus = true;

    /**
     * Member variable to store User On/Off status.
     */
    private boolean mUserOnOffStatus = true;

    /**
     * Member variable to store First time ignore status.
     */
    private boolean mIsFirstTime = true;

    /**
     * Member variable to store Splash screen status.
     */
    private boolean mIsSplashScreen = false;

    /**
     * Member variable to store Splash screen status.
     */
    private boolean mIsSplashOrDisclaimer = false;

    /**
     * System state
     */
    private boolean mValidSystemState = false;

    /**
     * @brief Member variable for the instance rear camera display state listener.
     */
    private IRearCameraDisplayStateListener mRearCameraDisplayStateListener = new IRearCameraDisplayStateListener
        .Stub() {
        @Override
        public void onRearCameraDisplayStateChanged(ERearCameraDisplayState eRearCameraDisplayState)
            throws RemoteException {
            if (eRearCameraDisplayState == ERearCameraDisplayState.REAR_CAMERA_DISPLAYED) {
                TraceLog.log(Log.WARN, "Rear Camera Display State", "eRearCameraDisplayState"
                    + eRearCameraDisplayState);
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_REAR_CAMERA_DISPLAYED);
                notifyIsmStateChange(VsmServiceInterfaceConstants.Kind.REAR_CAMERA_STATUS,
                    VsmServiceInterfaceConstants.RearCamera.ON);
            }
        }
    };

    /**
     * @brief Member variable for the instance availability change listener.
     */
    private IAvailabilityChangeListener mAvailabilityChangeListener = new IAvailabilityChangeListener.Stub() {
        @Override
        public void onAvailabilityChange(EAvailabilityType eAvailabilityType, boolean b) throws RemoteException {
            if (eAvailabilityType == EAvailabilityType.ScreenOnOff) {
                mScreenOnOffStatus = b;
                if (mScreenOnOffStatus) {
                    ComfortSeatServiceManager.getInstance()
                        .notifyScreenOff(ComfortSeatInterfaceConstants.ScreenOffStatus.ON);
                } else {
                    ComfortSeatServiceManager.getInstance()
                        .notifyScreenOff(ComfortSeatInterfaceConstants.ScreenOffStatus.OFF);
                }

            } else if (eAvailabilityType == EAvailabilityType.UserOnOff) {
                if (mIsFirstTime) {
                    mIsFirstTime = false;
                } else {
                    mUserOnOffStatus = b;
                }
            } else {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_AVAILABILITY_TYPE_UNKNOWN);
            }
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "onAvailabilityChange " + eAvailabilityType + " Status " + b);
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_AVAILABILITY_CHANGE_STATUS,
                "onAvailabilityChange " + eAvailabilityType + " Status " + b);
        }
    };

    /**
     * @brief Member variable for the instance system windows change listener.
     */
    private ISystemUiWindowsListener mSystemUiWindowsListener = new ISystemUiWindowsListener.Stub() {
        @Override
        public void showHmi(long displayMode) throws RemoteException {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "ISystemUiWindowsListener showHMI " + displayMode);
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SYSTEM_UI_WINDOW_LISTENER,
                "showHMI " + displayMode);
            if ((displayMode & STARTUP_ANIMATION) != 0) {
                mIsSplashOrDisclaimer = true;
            } else if ((displayMode & DISCLAIMER) != 0) {
                mIsSplashOrDisclaimer = true;
            } else if ((displayMode & SHUTDOWN_ANIMATION) != 0) {
                mIsSplashOrDisclaimer = true;
            } else {
                mIsSplashOrDisclaimer = false;
            }
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_I_SYS_UI_WINDOW_LISTENER_SHOW_HMI,
                    mIsSplashOrDisclaimer);
            if (mIsSplashOrDisclaimer) {
                ScreenOffHvacPopupManager.getInstance().closePopup();
            }
        }
    };

    /**
     * Member variable for ISystemStateListener.
     */
    private ISystemStateListener mSystemStateListener = new ISystemStateListener.Stub() {
        /**
         * @brief Method will call then ever System state change happened.
         * @param eSystemState : ESystemState value.
         * @throws RemoteException : Exception.
         */
        @Override
        public void onSystemStateChange(ESystemState eSystemState) throws RemoteException {
            entryLog();
            EISState mState = mInfotainmentStateManagerService.getSMState();
            if (eSystemState == ESystemState.IDLE || eSystemState == ESystemState.TIMED
                || eSystemState == ESystemState.FULL) {
                mValidSystemState = true;
            } else if (mState == EISState.AntiTheft && (eSystemState == ESystemState.SLEEP
                || eSystemState == ESystemState.STANDBY)) {
                mValidSystemState = true;
            } else {
                mValidSystemState = false;
            }
            TraceLog.log(Log.WARN, "ISystemStateListener", "onSystemStateChange"
                + eSystemState);
            if (!mValidSystemState) {
                ScreenOffHvacPopupManager.getInstance().closePopup();
            }
            exitLog();
        }
    };

    /**
     * @brief Member variable for the instance of infotainment service connection.
     */
    private ServiceConnection mIsmConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mInfotainmentStateManagerService = IInfotainmentStateManagerService.Stub.asInterface(service);
            if (mInfotainmentStateManagerService != null) {
                try {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "Infotainment service Connected");
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ISM_SERVICE_CONNECTED,
                        "Infotainment service Connected");
                    mInfotainmentStateManagerService.subscribeSMState(IsmManager.this);
                    EISState eisState = mInfotainmentStateManagerService.getSMState();
                    if (eisState == EISState.Splash) {
                        mIsSplashScreen = true;
                    }
                    mInfotainmentStateManagerService.subscribeSystemState(mSystemStateListener);
                    ESystemState eSystemState = mInfotainmentStateManagerService.getSystemState();
                    if (eSystemState == ESystemState.IDLE || eSystemState == ESystemState.TIMED
                        || eSystemState == ESystemState.FULL) {
                        mValidSystemState = true;
                    } else if (eisState == EISState.AntiTheft && (eSystemState == ESystemState.SLEEP
                            || eSystemState == ESystemState.STANDBY)) {
                        mValidSystemState = true;
                    } else {
                        mValidSystemState = false;
                    }
                    TraceLog.log(Log.WARN, "onServiceConnected", "eSystemState"
                        + eSystemState);
                    mInfotainmentStateManagerService.subscribeRearCameraDisplayState(mRearCameraDisplayStateListener);
                    subscribeScreenOff(mAvailabilityChangeListener);
                    subscribeSystemUiWindowsManager();
                } catch (RemoteException exception) {
                    TraceLog.exceptionLog(HvacServiceConstants.TAG, exception);
                }
            } else {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_ISM_SERVICE_NULL,
                    "IISMService instance is null");
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                    "IInfotainmentStateManagerService instance is null");
            }
            TraceLog.exitLog();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            mInfotainmentStateManagerService = null;
            if (mContext != null) {
                bindService(mContext);
            }
        }
    };

    /**
     * @brief Default Constructure.
     */
    private IsmManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get static instance of IsmManager.
     * @return sIsmManager : Instance of IsmManager.
     */
    public static IsmManager getInstance() {
        TraceLog.entryLog();
        if (sIsmManager == null) {
            synchronized (IsmManager.class) {
                sIsmManager = new IsmManager();
            }
        }
        TraceLog.exitLog();
        return sIsmManager;
    }

    /**
     * @brief Method to set application context.
     * @param context : instance of Context
     */
    @Override
    public void setContext(Context context) {
        this.mContext = context;
    }

    /**
     * @brief Method of bind Ism Service.
     * @param context : instance of Context.
     */
    @Override
    public void bindService(Context context) {
        entryLog();
        mContext = context;
        if (mInfotainmentStateManagerService == null) {
            Intent intentInfoService = new Intent(VsmServiceInterfaceConstants.ISM_PACKAGE_NAME);
            intentInfoService.setClassName(VsmServiceInterfaceConstants.ISM_PACKAGE_NAME,
                VsmServiceInterfaceConstants.ISM_SERVICE_NAME);
            if (mContext.bindService(intentInfoService, mIsmConnection, Context.BIND_AUTO_CREATE)) {
                mLoggerInstance.info(VehicleServiceLogId.ISM_BINDER_SUCCESSFUL);
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "Infotainment service binding success");
            } else {
                mLoggerInstance.info(VehicleServiceLogId.ISM_BINDER_UNSUCCESSFUL);
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "Infotainment service binding failed");
            }
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ISM_SERVICE_ALREADY_CONNECTED);
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "ISM service already connected");
        }
        exitLog();
    }

    /**
     * @brief Method to subscribe screen off.
     * @param availabilityChangeListener : instance of IAvailabilityChangeListener.
     */
    @Override
    public void subscribeScreenOff(IAvailabilityChangeListener availabilityChangeListener) {
        entryLog();
        try {
            if (mInfotainmentStateManagerService != null) {
                mInfotainmentStateManagerService.subscribeAvailability(availabilityChangeListener);
                mLoggerInstance.info(VehicleServiceLogId.SCREEN_OFF_SUBSCRIBE);
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "Subscribed");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
        }
        exitLog();
    }

    /**
     * @brief Method to unsubscribe screen off.
     * @param availabilityChangeListener : instance of IAvailabilityChangeListener.
     */
    @Override
    public void unSubscribeScreenOff(IAvailabilityChangeListener availabilityChangeListener) {
        entryLog();
        try {
            if (mInfotainmentStateManagerService != null) {
                mInfotainmentStateManagerService.unsubscribeAvailability(availabilityChangeListener);
                mLoggerInstance.info(VehicleServiceLogId.SCREEN_OFF_UNSUBSCRIBE);
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "Unsubscribed");

            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
        }
        exitLog();
    }

    /**
     * @brief This method is used to get Anti theft status.
     * @return int : Anti theft status.
     */
    @Override
    public int getAntiTheftStatus() {
        try {
            EISState mState = mInfotainmentStateManagerService.getSMState();
            if (mState == EISState.AntiTheft) {
                TraceLog.log(Log.WARN, ANTITHEFT, "mState" + mState);
                mAntiTheftStatus = VsmServiceInterfaceConstants.AntiTheftStatus.ON;
                TraceLog.log(Log.WARN, ANTITHEFT, "mAntiTheftStatus AT " + mAntiTheftStatus);
            } else {
                mAntiTheftStatus = VsmServiceInterfaceConstants.AntiTheftStatus.OFF;
                TraceLog.log(Log.WARN, ANTITHEFT, "mAntiTheftStatus AT " + mAntiTheftStatus);
            }

        } catch (RemoteException e) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
        }
        TraceLog.log(Log.WARN, ANTITHEFT, "mAntiTheftStatus " + mAntiTheftStatus);
        return mAntiTheftStatus;
    }

    /**
     * @brief Method to notify all listeners that the IsmManager binder is set.
     */
    @Override
    public void notifyIsmStateChange(int kind, int state) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.ISM_BINDER_LISTENER_SIZE, mIsmBinderListener.size());
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "ISM listener size"
            + mIsmBinderListener.size());

        for (int index = 0; index < mIsmBinderListener.size(); index++) {
            mIsmBinderListener.get(index).onIsStateChange(kind, state);
        }
        exitLog();
    }

    /**
     * @brief This interface is used to notify listeners that IsmManager Binder is received.
     * @param ismBinderReceiver : Instance of IIsmBinderReceiver.
     */
    @Override
    public void registerIsmListener(IIsmListener ismBinderReceiver) {
        entryLog();
        mIsmBinderListener.add(ismBinderReceiver);
        exitLog();
    }

    /**
     * @brief This interface is used to notify listeners ISState Change Listener.
     * @param eisState : Instance of EISState.
     */
    @Override
    public void onISStateChange(EISState eisState) throws RemoteException {
        if (eisState == EISState.AntiTheft) {
            TraceLog.log(Log.WARN, ANTITHEFT, "eisState" + eisState
                + " mScreenOnOffStatus " + mScreenOnOffStatus);
            notifyIsmStateChange(VsmServiceInterfaceConstants.Kind.ANTI_THEFT_STATUS,
                VsmServiceInterfaceConstants.AntiTheftStatus.ON);
        } else {

            notifyIsmStateChange(VsmServiceInterfaceConstants.Kind.ANTI_THEFT_STATUS,
                VsmServiceInterfaceConstants.AntiTheftStatus.OFF);

        }

        mIsSplashScreen = eisState == EISState.Splash;
        if (mIsSplashScreen) {
            ScreenOffHvacPopupManager.getInstance().closePopup();
        }

        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_EIS_STATE_CHANGE_STATUS,
            "onISStateChange " + eisState);
        TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "onISStateChange " + eisState);
    }

    /**
     * @brief This interface is used to set the radio off delay.
     * @param switchOffTime :Radio off delay in Seconds
     */
    @Override
    public void setswitchOffTimeoutSettingValueChanged(int switchOffTime) {
        entryLog();
        try {
            if (mInfotainmentStateManagerService != null) {
                Log.d(VehicleServiceConstants.TAG, "final notification event triggered "
                    + "from IsmManager to InfortainmentStateManager sswitchOffTime : " + switchOffTime);
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_SET_SWITCHOFF_TIMEOUT, switchOffTime);
                mInfotainmentStateManagerService.switchOffTimeoutSettingValueChanged(switchOffTime);
                Log.d("IsmManager", "Switchofftimeout: " + switchOffTime);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("set switch OffTimeout throw remote exception", e);
        }
        exitLog();
    }

    /**
     * @brief This interface is used to subscribe the system ui windows manager.
     */
    public void subscribeSystemUiWindowsManager() {
        if (null != mInfotainmentStateManagerService) {
            try {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_UI_WINDOW_MANAGER_STATUS_SUBSCRIBE,
                    "subscribeSystemUiWindowsManager ");
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "subscribeSystemUiWindowsManager: ");
                mInfotainmentStateManagerService.subscribeSystemUiWindowsManager(mSystemUiWindowsListener);
            } catch (RemoteException ex) {
                TraceLog.exceptionLog("subscribeSystemUiWindowsManager: ", ex);
            }
        }
    }

    /**
     * @brief This interface is used to unsubscribe the system ui windows manager.
     */
    public void unsubscribeSystemUiWindowsManager() {
        if (null != mInfotainmentStateManagerService) {
            try {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_UI_WINDOW_MANAGER_STATUS_UNSUBSCRIBE,
                    "unsubscribeSystemUiWindowsManager ");
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "unsubscribeSystemUiWindowsManager: ");
                mInfotainmentStateManagerService.unsubscribeSystemUiWindowsManager(mSystemUiWindowsListener);
            } catch (RemoteException ex) {
                TraceLog.exceptionLog("unsubscribeSystemUiWindowsManager: ", ex);
            }
        }
    }

    /**
     * @brief This interface is used to notify Popup is shown.
     */
    @Override
    public void notifyOnPopupShowed() {
        if (null != mInfotainmentStateManagerService) {
            try {
                TraceLog.log(VehicleServiceConstants.TAG, "notifyOnPopupShowed: onPopupShowed: ");
                mInfotainmentStateManagerService.hvacPopupStatusChanged(EHvacPopupStatus.SHOW);
            } catch (RemoteException ex) {
                TraceLog.exceptionLog("onPopupShowed: ", ex);
            }
        }
    }


    /**
     * @brief This interface is used to notify Popup is closed.
     */
    @Override
    public void notifyOnPopupClosed() {
        if (null != mInfotainmentStateManagerService) {
            try {
                TraceLog.log(VehicleServiceConstants.TAG, "notifyOnPopupClosed: onPopupClosed: ");
                mInfotainmentStateManagerService.hvacPopupStatusChanged(EHvacPopupStatus.HIDE);
            } catch (RemoteException ex) {
                TraceLog.exceptionLog("onPopupClosed: ", ex);
            }
        }
    }

    /**
     * @brief This interface is used to notify Popup is closed.
     * @return boolean : Screen/User On/Off status.
     */
    @Override
    public boolean getScreenUserOnOfStatus() {
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "ScreenUserOnOff " + !mScreenOnOffStatus
            + " UserOnOff " + !mUserOnOffStatus);
        return !mScreenOnOffStatus || !mUserOnOffStatus;
    }

    /**
     * @brief This method used to check current screen state
     * @return boolean : Splash screen or not.
     */
    public boolean isSplashScreen() {
        return mIsSplashScreen || mIsSplashOrDisclaimer;
    }

    /**
     * @brief This method used to check current screen state
     * @return boolean : Splash screen or not.
     */
    public boolean isValidSystemState() {
        try {
            EISState eisState = mInfotainmentStateManagerService.getSMState();
            ESystemState eSystemState = mInfotainmentStateManagerService.getSystemState();
            if (eisState == EISState.AntiTheft && (eSystemState == ESystemState.SLEEP
                    || eSystemState == ESystemState.STANDBY)) {
                mValidSystemState = true;
            }

        }  catch (RemoteException re) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, re);
        }

        return mValidSystemState;
    }

}
