/**
 * @file IsmManager.java
 * @brief IsmManager provides all functionality related to InfotainmentStateManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Roney Joseph
 */


package com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata;

import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.CAMPAIGN_STATUS_CODE;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.DEFAULT_TIME_INTERVAL;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.WIFI_CLIENT_TIMER_INTENT;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.preference.PreferenceManager;
import android.util.Log;

import com.mitsubishielectric.ahu.app.wificlientsettings.WifiClientSettingsActivity;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief IsmManager provides all functionality related to InfotainmentStateManager.
 */
public class IsmManager {

    /**
     * Variable to store Interval
     */
    public static final int USER_INTERACTION_TIME_INTERVAL = 60000;

    /**
     * Variable to store Interval
     */
    public static final int ISM_FULL_TIME_INTERVAL = 1000;

    /**
     * Member variable to hold the static instance of IsmManager.
     */
    private static IsmManager sIsmManager;

    /**
     * Member variable to hold the instance of application context.
     */
    private static Context sContext;
    /**
     * Variable to store object of WifiClientManager.
     */
    private final WifiManager mWifiManager;
    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    private IInfotainmentStateManagerService mInfotainmentStateManagerService;
    /**
     * Member variable to hold the static instance of ESystemState.
     */
    private ESystemState mESystemState = ESystemState.UNKNOWN;
    /**
     * Variable to store ISM state
     */
    private String mIsmStatePreviously = "NOT_FULL";
    /**
     * Variable to store currnet ISM state
     */
    private String mIsmStateValue;
    /**
     * Variable to store shared preference
     */
    private SharedPreferences mPreferences;
    /**
     * Member variable to hold instance of LogDog
     */
    private LogUtility mLogUtility;
    /**
     * Variable to store object of ism system state status
     */
    private int mIsmFullSatus;
    /**
     * Variable to store object of tbm update status.
     */
    private IIsmServiceListener mIIsmServiceListener;
    /**
     * Variable to store value of EAvailabilityState for UserON/OF.
     */
    private EAvailabilityState mEAvailabilityStateForUserOnOff;
    /**
     * Variable to store value of Retry handler.
     */
    private Handler mSubscribtionRetryHandler = new Handler();
    /**
     * Variable to store value of Retry thread.
     */
    private SubscriptionRetryThread mSubscriptionRetryThread;
    /**
     * Variable to store value of ISM bind status
     */
    private boolean mIsmServiceBindStatus = false;
    /**
     * Variable to store value of retry thread interval.
     */
    private int mInterval = DEFAULT_TIME_INTERVAL;
    /**
     * Contains the screen on status
     */
    private boolean mIsScreenOnStatus = true;

    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyInterfaceServiceManager mExternalInputKeyInterfaceServiceManager
            = ExternalInputKeyInterfaceServiceManager.getInstance();

    /**
     * Variable to store handler object
     */
    private Handler mNoUserInteractionHandler = new Handler();

    /**
     * Variable to store handler object
     */
    private Handler mIsmFullHandler = new Handler();

    /**
     * Variable to store value of User interaction timeout thread.
     */
    private UserInteractionTimeOutThread mUserInteractionTimeOutThread;

    /**
     * Variable to store the status of thread
     */
    private boolean mIsUserInteractionTimerRunning = false;
    /**
     * Variable to store object of ism system state
     */
    private ISystemStateListener mISystemStateListener = new ISystemStateListener.Stub() {

        @Override
        public void onSystemStateChange(ESystemState eSystemState) {
            TraceLog.entryLog();
            mLogUtility.info(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_SYSTEM_STATE_CHANGE,
                    " ISM System State change triggered ",
                    " ISM SystemState change:" + eSystemState);
            mESystemState = eSystemState;
            if (ESystemState.FULL == eSystemState) {
                mIsmStateValue = "FULL";
                mLogUtility.info(WifiClientSettingsLogIds.ISM_SYSTEM_STATE_FULL);
                if (mIIsmServiceListener != null) {
                    mIIsmServiceListener.onIsmSystemStateFull(mIsmFullSatus);

                    //CACAQ-17980 - Wifi client setting: dismiss popups on IGN OFF -> ON
                    if (getIsmStatePreference().equals("TIMED") || getIsmStatePreference().equals("STANDBY")) {
                        if (sContext instanceof WifiClientSettingsActivity) {
                            mLogUtility.info(WifiClientSettingsLogIds.WC_INSIDE_WIFICLIENTSETTINGSACTIVITY_INSTANCE);
                            mLogUtility.info(WifiClientSettingsLogIds.WC_FINISHING_ON_IGN_OFF_TO_FULL);
                            if (mPreferences != null) {
                                mLogUtility.info(WifiClientSettingsLogIds.WC_CAMPAIGN_STATUS_CODE_TO_FALSE_ISMMANAGER);
                                SharedPreferences.Editor editor = mPreferences.edit();
                                editor.putBoolean(CAMPAIGN_STATUS_CODE, false);
                                editor.apply();
                            }
                            ((WifiClientSettingsActivity) sContext).switchToHostMode();
                            ((WifiClientSettingsActivity) sContext).finish();
                        } else {
                            mLogUtility.info(WifiClientSettingsLogIds.WC_NOT_WIFICLIENTSETTINGSACTIVITY_INSTANCE);
                        }
                    } else {
                        mLogUtility.info(WifiClientSettingsLogIds.WC_ISM_PREVIOUSSTATE_NOT_TIMED);

                    }
                } else {
                    mLogUtility.info(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_SYSTEM_STATE_CHANGE_LISTENER_NULL);
                    mLogUtility.info(WifiClientSettingsLogIds.ON_SYSTEM_STATE_CHANGE_VALUE_FULL,
                            " onSystemStateChange called " + eSystemState);
                }
            } else if (ESystemState.TIMED == eSystemState) {
                mIsmStateValue = "TIMED";
                mIIsmServiceListener.onIsmSystemStateChangedtoTimed(true);
            } else if (ESystemState.STANDBY == eSystemState) {
                mIsmStateValue = "STANDBY";
                mLogUtility.info(WifiClientSettingsLogIds.WC_ISM_STATE_STANDBY);
            } else {
                mIsmStateValue = "NOT_FULL";
                mLogUtility.info(WifiClientSettingsLogIds.ON_SYSTEM_STATE_CHANGE_VALUE_NOT_FULL,
                        " onSystemStateChange called NOT_FULL " + eSystemState);
            }
            setIsmStatePreference(mIsmStateValue);
            TraceLog.exitLog();
        }
    };
    /**
     * Variable to store object of IAvailabilityChangeListener.
     */
    private IAvailabilityChangeListener mIAvailabilityChangeListener = new IAvailabilityChangeListener.Stub() {
        /**
         * @brief onAvailabilityChange used to get the Availability status of UserOnOff
         */
        @Override
        public void onAvailabilityChange(EAvailabilityType eAvailabilityType, boolean action) {
            TraceLog.entryLog();
            mLogUtility.info(WifiClientSettingsLogIds.WC_ISM_AVAILABILITY_CHANGE_ACTION,
                    action);

            if (eAvailabilityType == EAvailabilityType.ScreenOnOff) {
                mIsScreenOnStatus = action;
                mExternalInputKeyInterfaceServiceManager.notifyScreenOffStatus(mIsScreenOnStatus);
                mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                        "onAvailabilityChange screenonoff",
                        WifiClientSettingsHmiConstants.TAG + "onAvailabilityChange screenonoff");
            } else {
                mLogUtility.warn(WifiClientSettingsLogIds.WC_ISM_AVAILABILITY_CHANGE_ACTION,
                        WifiClientSettingsHmiConstants.TAG,
                        "Unhandled eAvailabilityType : " + eAvailabilityType);
            }
            TraceLog.exitLog();
        }
    };
    /**
     * @brief Member variable for the instance of infotainment service connection.
     */
    private ServiceConnection mIsmConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mLogUtility.info(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_ISM_SERVICE_CONNECTED,
                    "Infotainment service Connected");
            mInfotainmentStateManagerService = IInfotainmentStateManagerService.Stub.asInterface(service);
            if (mInfotainmentStateManagerService != null) {
                try {
                    startSubscribingToIsmSystemState();
                    mEAvailabilityStateForUserOnOff = mInfotainmentStateManagerService
                            .getAvailability(EAvailabilityType.UserOnOff);
                    mLogUtility.info(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_ISM_SERVICE_NOT_NULL,
                            "IISMService instance is not null " + mIsmServiceBindStatus);

                    if (mIIsmServiceListener != null) {
                        mIIsmServiceListener.onIsmServiceConnected();
                    }
                    if (mIAvailabilityChangeListener != null) {
                        mInfotainmentStateManagerService.subscribeAvailability(mIAvailabilityChangeListener);
                        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                                "mIAvailabilityChangeListener !null",
                                WifiClientSettingsHmiConstants.TAG + "mIAvailabilityChangeListener !null");
                    } else {
                        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                                "mIAvailabilityChangeListener obj null",
                                WifiClientSettingsHmiConstants.TAG + "mIAvailabilityChangeListener obj null");
                    }
                } catch (RemoteException exception) {
                    mLogUtility.error(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_ISM_SERVICE_CAUGHT_EXCEPTION);
                }
            } else {
                mLogUtility.warn(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_SERVICE_ISM_SERVICE_NULL);
            }
            TraceLog.exitLog();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            mLogUtility.info(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_ISM_SERVICE_DISCONNECTED,
                    "Infotainment service Disconnected" + mIsmServiceBindStatus);
            mInfotainmentStateManagerService = null;
            mESystemState = ESystemState.UNKNOWN;
            mInterval = DEFAULT_TIME_INTERVAL;
        }
    };

    /**
     * @brief Default Constructure.
     * @param mIIsmServiceListener : instance of IIsmSystemStateChangeListener.
     */
    public IsmManager(IIsmServiceListener mIIsmServiceListener, Context mContext) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
        mLogUtility.info(WifiClientSettingsLogIds.ISM_MANAGER_INSTANCE_CREATED);
        this.mIIsmServiceListener = mIIsmServiceListener;
        mWifiManager = (WifiManager) mContext.getSystemService(Context.WIFI_SERVICE);
        mEAvailabilityStateForUserOnOff = EAvailabilityState.UNKNOWN;
        mPreferences = PreferenceManager.getDefaultSharedPreferences(mContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get static instance of IsmManager.
     * @param mIIsmServiceListener : instance of IIsmSystemStateChangeListener.
     * @return sIsmManager : Instance of IsmManager.
     */
    public static IsmManager getInstance(IIsmServiceListener mIIsmServiceListener, Context context) {
        TraceLog.entryLog();
        sContext = context;
        if (sIsmManager == null) {
            synchronized (IsmManager.class) {
                sIsmManager = new IsmManager(mIIsmServiceListener, sContext);
                TraceLog.log(Log.WARN, WifiClientSettingsHmiConstants.TAG,
                        " ISM Manager set to sIsmManager");
            }
        } else {
            TraceLog.log(Log.WARN, WifiClientSettingsHmiConstants.TAG,
                    "IsmManager instance is not null");
        }
        TraceLog.exitLog();
        return sIsmManager;
    }

    /**
     * @brief Method of bind Ism Service.
     */
    public void bindService() {
        TraceLog.entryLog();
        Intent intentInfoService = new Intent(WifiClientSettingsHmiConstants.ISM_PACKAGE_NAME);
        intentInfoService.setClassName(WifiClientSettingsHmiConstants.ISM_PACKAGE_NAME,
                WifiClientSettingsHmiConstants.ISM_SERVICE_NAME);
        if (sContext.bindService(intentInfoService, mIsmConnection, Context.BIND_AUTO_CREATE)) {
            mIsmServiceBindStatus = true;
            mLogUtility.info(WifiClientSettingsLogIds.ISM_BINDER_SUCCESSFUL);
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.ISM_BINDER_UNSUCCESSFUL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Overridden function used to unbind the ISM service connection
     * @param wifiClientContext : Object of context.
     */
    public void unbindIsmConnection(Context wifiClientContext) {
        TraceLog.entryLog();
        if (mIsmServiceBindStatus) {
            if (wifiClientContext != null) {
                wifiClientContext.unbindService(mIsmConnection);
                mIsmConnection = null;
                mLogUtility.info(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_UNBINDISMSERVICE);
                mIsmServiceBindStatus = false;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * Common method used for subscribing ISM system state in different use cases.
     */
    public void startSubscribingToIsmSystemState() {
        TraceLog.entryLog();
        mSubscriptionRetryThread = null;

        if (mIsmServiceBindStatus) {
            mInterval = DEFAULT_TIME_INTERVAL;
            mLogUtility.info(WifiClientSettingsLogIds.ISM_BINDING_SUCCESS_SO_CREATE_THREAD_TO_SUBSCRIBING_SYSTEM_STATE,
                    "ISM binding success so start thread to subscribe system state: " + mIsmServiceBindStatus);
            mSubscriptionRetryThread = new SubscriptionRetryThread();
            mSubscribtionRetryHandler.postDelayed(mSubscriptionRetryThread, mInterval);
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.ISM_BINDING_NOT_SUCCESS_SO_AGAIN_BINDING,
                    "ISM binding not success so again trying to bind ISM" + mIsmServiceBindStatus);
            bindService();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to setup timer for no user interaction
     */
    public void startTimerToUserInteraction() {
        TraceLog.entryLog();
        ESystemState eSystemState = IsmManager.getInstance(mIIsmServiceListener, sContext).getSystemState();
        mLogUtility.info(WifiClientSettingsLogIds.WC_SYSTEM_STATE_IN_SETTIMERTOBROADCAST,
                " startTimerToUserInteraction eSystemState " + eSystemState,
                "startTimerToUserInteraction eSystemState " + eSystemState);
        if (eSystemState == ESystemState.TIMED) {
            mLogUtility.info(WifiClientSettingsLogIds.WC_USER_INTERACTION_TIMER_GOING_TO_START_IN_TIMED);
            if (mUserInteractionTimeOutThread != null) {
                mLogUtility.info(WifiClientSettingsLogIds.WC_USER_INTERACTION_TIMER_NOT_NULL_SO_CANCELLING);
                mNoUserInteractionHandler.removeCallbacks(mUserInteractionTimeOutThread);
                mNoUserInteractionHandler.removeCallbacksAndMessages(null);
                mUserInteractionTimeOutThread = null;
            }
            mIsUserInteractionTimerRunning = true;
            mUserInteractionTimeOutThread = new UserInteractionTimeOutThread();
            mNoUserInteractionHandler.postDelayed(mUserInteractionTimeOutThread, USER_INTERACTION_TIME_INTERVAL);
            mLogUtility.info(WifiClientSettingsLogIds.WC_ISM_SETTING_ONE_MINUTE_TIMER);
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_USER_INTERACTION_TIMER_NOT_STARTING_NON_TIMED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to setup timer for no user interaction
     */
    public void rescheduleTimerToUserInteraction() {
        TraceLog.entryLog();
        ESystemState eSystemState = IsmManager.getInstance(mIIsmServiceListener, sContext).getSystemState();
        mLogUtility.info(WifiClientSettingsLogIds.WC_SYSTEM_STATE_IN_RESCHEDULETIMERTOBROADCAST,
                "rescheduleTimerToUserInteraction eSystemState " + eSystemState,
                "rescheduleTimerToUserInteraction eSystemState " + eSystemState);
        cancelTimerToUserInteraction();
        startTimerToUserInteraction();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to stop timer for no user interaction
     */
    public void cancelTimerToUserInteraction() {
        TraceLog.entryLog();
        if (mIsUserInteractionTimerRunning && mUserInteractionTimeOutThread != null) {
            mLogUtility.info(WifiClientSettingsLogIds.WC_USER_INTERACTION_TIMER_NOT_NULL_ALL_READY_RUNNING);
            mNoUserInteractionHandler.removeCallbacks(mUserInteractionTimeOutThread);
            mNoUserInteractionHandler.removeCallbacksAndMessages(null);
            mUserInteractionTimeOutThread = null;
            mLogUtility.info(WifiClientSettingsLogIds.WC_CANCEL_TIMER_THREAD_FOR_USERINTERACTION);
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_USER_INTERACTION_TIMER_NOT_RESCHEDULED);
        }
        TraceLog.exitLog();
    }

    /**
     * Function to get ISM State in sharedpreference.
     */
    public String getIsmStatePreference() {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_ISM_GET_SAVED_CURRENT_STATE);
        mIsmStatePreviously = mPreferences.getString("ISMSTATE",
                WifiClientSettingsHmiConstants.ISM_SYSTEM_STATE_DEFAULT);
        TraceLog.exitLog();
        return mIsmStatePreviously;
    }


    /**
     * Function to store ISM State in sharedpreference.
     */
    public void setIsmStatePreference(String mIsmStateValue) {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_ISM_SAVE_CURRENT_STATE);
        SharedPreferences.Editor editor = mPreferences.edit();
        editor.putString("ISMSTATE", mIsmStateValue);
        editor.apply();
        TraceLog.exitLog();
    }

    /**
     * Method to return current system state.
     * @return mESystemState -> ESystemState
     */
    public ESystemState getSystemState() {
        return mESystemState;
    }

    /**
     * Method used to clear instance of ISM Manager
     */
    public void clearInstance() {
        TraceLog.entryLog();
        sIsmManager = null;
        mLogUtility.info(WifiClientSettingsLogIds.ISM_MANAGER_INSTANCE_CLEARED);
        TraceLog.exitLog();
    }

    /**
     * Thread which is responsible for subscribing ISM system state.
     */
    private class SubscriptionRetryThread implements Runnable {
        @Override
        public void run() {
            TraceLog.entryLog();
            if (mESystemState == ESystemState.UNKNOWN) {
                if (mInfotainmentStateManagerService != null && mSubscribtionRetryHandler != null) {
                    try {
                        mLogUtility.info(WifiClientSettingsLogIds.ISM_SYSTEM_STATE_IS_UNKNOWN_SO_STARTING_SUBSCRIBTION,
                                " Run method of thread is running " + mInterval);
                        mInfotainmentStateManagerService.subscribeSystemState(mISystemStateListener);
                        mInterval = mInterval * 2;
                        mSubscribtionRetryHandler.postDelayed(mSubscriptionRetryThread, mInterval);
                    } catch (RemoteException e) {
                        mLogUtility.info(WifiClientSettingsLogIds.ISM_SYSTEM_STATE_SUBSCRIBTION_EXCEPTION);
                    }
                } else {
                    mLogUtility.info(WifiClientSettingsLogIds.ISM_STATE_MANAGER_SERVICE_IS_NULL_IN_RETRY_THREAD);
                }
            }
            mLogUtility.info(WifiClientSettingsLogIds.ISM_SYSTEM_STATE_SUBSCRIBTION_THREAD_EXITING);
            TraceLog.exitLog();
        }
    }

    /**
     * Thread which is responsible for exiting from 60sec thread.
     */
    private class UserInteractionTimeOutThread implements Runnable {
        @Override
        public void run() {
            TraceLog.entryLog();
            mIsUserInteractionTimerRunning = false;
            ESystemState eSystemState = IsmManager.getInstance(mIIsmServiceListener, sContext).getSystemState();
            mLogUtility.info(WifiClientSettingsLogIds.WC_INSIDE_RUN_OF_USER_INTERACTION_THREAD,
                    " Run method of UserInteractionTimerThread is running " + eSystemState,
                    WifiClientSettingsHmiConstants.TAG
                            + " Run method of UserInteractionTimerThread:" + eSystemState);
            synchronized (this) {
                if (eSystemState == ESystemState.TIMED) {
                    mLogUtility.info(WifiClientSettingsLogIds
                                    .WC_SYSTEM_STATE_IS_TIMED_IN_THREAD_SO_SENDING_INTENT_TO_SERVICE,
                            " UserInteractionTimeOutThread eSystemState:" + eSystemState,
                            WifiClientSettingsHmiConstants.TAG + " UserInteractionTimeOutThread eSystemState:"
                                    + eSystemState);
                    // Send no user intent to service when 60sec timer expired.
                    mLogUtility.info(WifiClientSettingsLogIds.WC_SENDING_NO_USERINTERACTION_FROM_WIFICLIENTSETTINGS);
                    Intent newIntent = new Intent();
                    newIntent.setAction(WIFI_CLIENT_TIMER_INTENT);
                    newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                    sContext.sendBroadcast(newIntent);
                    cancelTimerToUserInteraction();
                } else {
                    cancelTimerToUserInteraction();
                    mLogUtility.info(WifiClientSettingsLogIds
                            .WC_CANCEL_TIMER_THREAD_FOR_USERINTERACTIONSYSTEM_STATE_IS_NOT_TIMED);
                    mLogUtility.info(WifiClientSettingsLogIds.WC_SYSTEM_STATE_IS_NOT_TIMED_IN_THREAD,
                            " UserInteractionTimeOutThread eSystemState: " + eSystemState,
                            " UserInteractionTimeOutThread eSystemState: " + eSystemState);
                }
            }
            TraceLog.exitLog();
        }
    }
}
