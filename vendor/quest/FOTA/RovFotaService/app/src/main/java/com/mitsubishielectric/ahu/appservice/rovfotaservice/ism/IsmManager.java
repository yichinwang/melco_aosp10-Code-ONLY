/**
 * @file IsmManager.java
 * @brief IsmManager provides all functionality related to InfotainmentStateManager.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.ism;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionTbmFotaUpdateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ITbmFotaUpdateStatusListener;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceLogId;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief IsmManager provides all functionality related to InfotainmentStateManager.
 */
public class IsmManager {
    /**
     * Member variable to hold the static instance of IsmManager.
     */
    private static IsmManager sIsmManager;
    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    private IInfotainmentStateManagerService mInfotainmentStateManagerService;
    /**
     * Member variable to hold the static instance of ESystemState.
     */
    private ESystemState mESystemState = ESystemState.UNKNOWN;
    /**
     * Member variable to hold the instance of application context.
     */
    private Context mContext;
    /**
     * Member variable to hold instance of LogDog
     */
    private LogUtility mLoggerInstance;
    /**
     * Variable to store timed state information.
     */
    private boolean mIsTimedState = RovFotaServiceConstants.FALSE;
    /**
     * Variable to store object of tbm update status.
     */
    private IIsmServiceListener mIIsmServiceListener;
    /**
     * @brief Member variable for the instance of infotainment service connection.
     */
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
     * Variable to store value of ISM manager connection status.
     */
    private boolean mIsIsmServiceConnected = false;
    /**
     * Variable to store value of retry thread interval.
     */
    private int mInterval = RovFotaServiceConstants.DEFAULT_TIME_INTERVAL;
    /**
     * Variable to store value of timeout thread.
     */
    private TimedStateTimeOutThread mTimedStateTimeOutThread;
    /**
     * Variable to store value of timeout thread interval.
     */
    private int mTimeOutInterval = RovFotaServiceConstants.DEFAULT_TIMEOUT_INTERVAL;
    /**
     * Variable to store value of Timeout thread handler.
     */
    private Handler mTimeOutThreadHandler = new Handler();

    /**
     * Constant to denote 30minute timer is running or not.
     */
    private boolean mIsTimerRunning = false;

    /**
     * Variable to store Rov update status
     */
    private ETbmFotaUpdateStatus mRovFotaUpdateStatus;
    /**
     * Infotainment State Manager Service listener for notifying ROV FOTA Update Status
     */
    ITbmFotaUpdateStatusListener mITbmFotaUpdateStatusListener = new ITbmFotaUpdateStatusListener.Stub() {
        @Override
        public void onTbmFotaUpdateStatusChanged(ETbmFotaUpdateStatus tbmFotaUpdateStatus)
                throws RemoteException {
            TraceLog.entryLog();
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ROV_UPDATE_STATUS_CHANGED,
                    "onTbmFotaUpdateStatusChanged " + tbmFotaUpdateStatus);
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "onTbmFotaUpdateStatusChanged called" + tbmFotaUpdateStatus);
            mRovFotaUpdateStatus = tbmFotaUpdateStatus;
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
        public void onAvailabilityChange(EAvailabilityType eAvailabilityType, boolean b) {
            TraceLog.entryLog();
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ON_AVAILABILITY_CHANGE_VALUE,
                    " ISM onAvailabilityChange value EAvailabilityType: " + eAvailabilityType
                            + " EAvailabilityState: "
                            + mEAvailabilityStateForUserOnOff + " boolean value: " + b);
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " ISM onAvailabilityChange value EAvailabilityType: " + eAvailabilityType
                            + " EAvailabilityState: "
                            + mEAvailabilityStateForUserOnOff + " boolean value: " + b);
            if (eAvailabilityType == EAvailabilityType.UserOnOff) {
                if (b) {
                    if (mEAvailabilityStateForUserOnOff == EAvailabilityState.UNAVAILABLE) {
                        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                " onAvailabilityChange called in User On case "
                                        + " prev EAvailabilityState: "
                                        + mEAvailabilityStateForUserOnOff);
                        mLoggerInstance.info(RovFotaServiceLogId
                                        .ROVFOTA_SERVICE_ON_AVAILABILITY_CHANGE_VALUE_USERON_BACKLIGHT_HIDE,
                                " prev EAvailabilityState: "
                                        + mEAvailabilityStateForUserOnOff);
                        mIIsmServiceListener.onUserOnOffSateChanged(RovFotaServiceConstants.TRUE);
                    }
                    mEAvailabilityStateForUserOnOff = EAvailabilityState.AVAILABLE;
                } else {
                    mEAvailabilityStateForUserOnOff = EAvailabilityState.UNAVAILABLE;
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            " onAvailabilityChange called in User Off case "
                                    + " aftr EAvailabilityState: "
                                    + mEAvailabilityStateForUserOnOff);
                    mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ON_AVAILABILITY_CHANGE_VALUE_USEROFF,
                            " aftr EAvailabilityState: "
                                    + mEAvailabilityStateForUserOnOff);
                }
            }
            TraceLog.exitLog();
        }
    };
    /**
     * Variable to store object of ism system state
     */
    private ISystemStateListener mISystemStateListener = new ISystemStateListener.Stub() {
        @Override
        public void onSystemStateChange(ESystemState eSystemState) {
            TraceLog.entryLog();
            mLoggerInstance.info(RovFotaServiceLogId.ISM_SYSTEM_STATE_CHANGE,
                    "ISM System State change triggered " + eSystemState);
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "ISM onSystemStateChange called " + eSystemState);
            mESystemState = eSystemState;
            if (mIIsmServiceListener != null) {
                if (mESystemState == ESystemState.FULL) {
                    mIIsmServiceListener.onIsmSystemStateFull();
                } else {
                    mIIsmServiceListener.onIsmSystemStateNonFull();
                }
            }

            mIsTimedState = eSystemState == ESystemState.TIMED ? RovFotaServiceConstants.TRUE :
                    RovFotaServiceConstants.FALSE;
            mLoggerInstance.info(RovFotaServiceLogId.ON_SYSTEM_STATE_CHANGE_IS_TIMED_STATE,
                    "mIsTimedState: " + mIsTimedState);
            if (mIIsmServiceListener != null) {
                mIIsmServiceListener.onIsmSystemStateTimedOrExitFromTimed();
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "mInfotainmentStateManagerService is not null");
                mLoggerInstance.info(RovFotaServiceLogId.ISM_SYSTEM_STATE_CHANGE_LISTENER_NOT_NULL,
                        "mIIsmSystemStateChangeListener is not null");
            } else {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "mInfotainmentStateManagerService is null");
                mLoggerInstance.info(RovFotaServiceLogId.ISM_SYSTEM_STATE_CHANGE_LISTENER_NULL,
                        "mIIsmSystemStateChangeListener is null");
            }
            TraceLog.exitLog();
        }
    };
    /**
     * Infotainment State Manager Service listener for notifying ROV FOTA service about
     * system state transition notification
     */
    private ISystemStateTransitionTbmFotaUpdateListener mISystemStateTransnTbmFotaUpdateLstnr =
            new ISystemStateTransitionTbmFotaUpdateListener.Stub() {
        @Override
        public void notifyPowerButtonPressedTbmFotaUpdate() throws RemoteException {
            TraceLog.entryLog();
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_EVENT_POWER_BUTTON_PRESSED_RECEIVED,
                    "power button pressed received ");
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "notifyPowerButtonPressedTbmFotaUpdate");
            mIIsmServiceListener.onPowerButtonPressed();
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
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "Infotainment service Connected ");
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ISM_SERVICE_CONNECTED,
                    "Infotainment service Connected");
            mInfotainmentStateManagerService = IInfotainmentStateManagerService.Stub.asInterface(service);
            if (mInfotainmentStateManagerService != null) {
                try {
                    mIsIsmServiceConnected = true;
                    startSubscribingToIsmSystemState();
                    mInfotainmentStateManagerService.subscribeAvailability(mIAvailabilityChangeListener);
                    mInfotainmentStateManagerService
                            .subscribeSystemStateTransitionTbmFotaUpdate(mISystemStateTransnTbmFotaUpdateLstnr);
                    mInfotainmentStateManagerService.subscribeTbmFotaUpdateStatus(mITbmFotaUpdateStatusListener);
                    mEAvailabilityStateForUserOnOff = mInfotainmentStateManagerService
                            .getAvailability(EAvailabilityType.UserOnOff);
                    mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ISM_SERVICE_NOT_NULL,
                            "IISMService instance is not null");
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            "mInfotainmentStateManagerService is subscribed");
                    if (mIIsmServiceListener != null) {
                        mIIsmServiceListener.onIsmServiceConnected();
                    }
                } catch (RemoteException exception) {
                    mLoggerInstance.error(RovFotaServiceLogId.ROVFOTA_SERVICE_ISM_SERVICE_CAUGHT_EXCEPTION,
                            "mInfotainmentStateManagerService caught exception");
                    TraceLog.log(Log.ERROR, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            exception.getMessage());
                }
            } else {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "mInfotainmentStateManagerService is null");
                mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_ISM_SERVICE_NULL,
                        "IISMService instance is null");
            }
            TraceLog.exitLog();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "IsmConnection onServiceDisconnected");
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ISM_SERVICE_DISCONNECTED,
                    "Infotainment service Disconnected");
            try {
                if (mInfotainmentStateManagerService != null) {
                    mInfotainmentStateManagerService.unsubscribeAvailability(mIAvailabilityChangeListener);
                    mInfotainmentStateManagerService
                            .unsubscribeSystemStateTransitionTbmFotaUpdate(mISystemStateTransnTbmFotaUpdateLstnr);
                    mInfotainmentStateManagerService.unsubscribeTbmFotaUpdateStatus(mITbmFotaUpdateStatusListener);
                    mInfotainmentStateManagerService.unsubscribeSystemState(mISystemStateListener);
                }
            } catch (RemoteException e) {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "IsmConnection Disconnected");
                mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_REMOTE_EXCEPTION,
                        "RemoteException");
            }
            mInfotainmentStateManagerService = null;
            mIsIsmServiceConnected = false;
            mInterval = RovFotaServiceConstants.DEFAULT_TIME_INTERVAL;
            mESystemState = ESystemState.UNKNOWN;
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "Infotainment service Disconnected");
        }
    };

    /**
     * @param mIIsmServiceListener : instance of IIsmSystemStateChangeListener.
     * @brief Default Constructure.
     */
    private IsmManager(IIsmServiceListener mIIsmServiceListener) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID);
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " ISM Manager Constructor called ");
        mLoggerInstance.info(RovFotaServiceLogId.ISM_MANAGER_INSTANCE_CREATED);
        this.mIIsmServiceListener = mIIsmServiceListener;
        mEAvailabilityStateForUserOnOff = EAvailabilityState.UNKNOWN;
        TraceLog.exitLog();
    }

    /**
     * @param mIIsmServiceListener : instance of IIsmSystemStateChangeListener.
     * @return sIsmManager : Instance of IsmManager.
     * @brief Method to get static instance of IsmManager.
     */
    public static IsmManager getInstance(IIsmServiceListener mIIsmServiceListener) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " getInstance of ISM Manager Called");
        if (sIsmManager == null) {
            synchronized (IsmManager.class) {
                sIsmManager = new IsmManager(mIIsmServiceListener);
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        " ISM Manager set to sIsmManager");
            }
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "IsmManager instance is not null");
        }
        TraceLog.exitLog();
        return sIsmManager;
    }

    /**
     * Common method used for subscribing ISM system state in different use cases.
     */
    public void startSubscribingToIsmSystemState() {
        TraceLog.entryLog();
        mSubscriptionRetryThread = null;
        if (mIsIsmServiceConnected) {
            mInterval = RovFotaServiceConstants.DEFAULT_TIME_INTERVAL;
            mLoggerInstance.info(RovFotaServiceLogId.ISM_BINDING_SUCCESS_SO_CREATE_THREAD_TO_SUBSCRIBING_SYSTEM_STATE,
                    " startSubscribingToIsmSystemState ");
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "ISM binding success so start thread to subscribe system state: " + mIsIsmServiceConnected);
            mSubscriptionRetryThread = new SubscriptionRetryThread();
            mSubscribtionRetryHandler.postDelayed(mSubscriptionRetryThread, mInterval);
        } else {
            mLoggerInstance.info(RovFotaServiceLogId.ISM_BINDING_NOT_SUCCESS_SO_AGAIN_BINDING);
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "ISM binding not success so again trying to bind ISM" + mIsIsmServiceConnected);
            bindService(mContext);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method return timed state info.
     */
    public boolean isTimedState() {
        TraceLog.entryLog();
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ISMMANGER_TIMED_STATE_INFO,
                "mIsTimedState" + mIsTimedState);
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "ISM isTimedState " + mIsTimedState);
        TraceLog.exitLog();
        return mIsTimedState;
    }

    /**
     * @param context : instance of Context.
     * @brief Method of bind Ism Service.
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        mContext = context;
        Intent intentInfoService = new Intent(RovFotaServiceConstants.ISM_PACKAGE_NAME);
        intentInfoService.setClassName(RovFotaServiceConstants.ISM_PACKAGE_NAME,
                RovFotaServiceConstants.ISM_SERVICE_NAME);
        if (mContext.bindService(intentInfoService, mIsmConnection, Context.BIND_AUTO_CREATE)) {
            mLoggerInstance.info(RovFotaServiceLogId.ISM_BINDER_SUCCESSFUL);
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "Infotainment service binding success");
        } else {
            mLoggerInstance.info(RovFotaServiceLogId.ISM_BINDER_UNSUCCESSFUL);
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "Infotainment service binding failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @return state of User on/off.
     * @brief Method to get User ON/OFF State.
     */
    public boolean getUserOnOffState() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " get status of UserOnOffState " + mEAvailabilityStateForUserOnOff);
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_GET_STATUS_OF_USER_ON_OFF_STATE,
                " EAvailabilityState is " + mEAvailabilityStateForUserOnOff);
        boolean isUserOnOff;
        if (mEAvailabilityStateForUserOnOff == EAvailabilityState.AVAILABLE) {
            isUserOnOff = true;
        } else {
            isUserOnOff = false;
        }
        return isUserOnOff;
    }

    /**
     * @param eOtaLockState instance of EOtaLockSate holds on/off value.
     * @brief Method to send  main lock status to ISM
     */
    public void sendLockStatusChangeNotification(EOtaLockState eOtaLockState) {
        TraceLog.entryLog();
        if (mInfotainmentStateManagerService != null) {
            try {
                mInfotainmentStateManagerService.otaLockStateChanged(eOtaLockState);
                mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_ISM_SERVICE_EOTALOCKSTATE_LOCK_STATUS,
                        "eOtaLockState " + eOtaLockState.toString());
            } catch (RemoteException exception) {
                mLoggerInstance.error(RovFotaServiceLogId.ROVFOTA_SERVICE_ISM_SERVICE_LOCK_STATUS_CAUGHT_EXCEPTION,
                        "sendLockStatusChangeNotification mInfotainmentStateManagerService caught exception");
                TraceLog.log(Log.ERROR, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        exception.getMessage());
            }

        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "sendLockStatusChangeNotification mInfotainmentStateManagerService is null");
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_ISM_SERVICE_NULL_AT_LOCK_STATUS,
                    "IISMService sendLockStatusChangeNotification mInfotainmentStateManagerService is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send  Main status change notification(User Off) to ISM
     */
    public void sendMainStatusChangeNotificationUserOff() {
        TraceLog.entryLog();
        if (mInfotainmentStateManagerService != null) {
            try {
                mInfotainmentStateManagerService.tbmFotaUpdateStatusChanged(ETbmFotaUpdateStatus.AVAILABLE_USER_OFF);
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "User off status sent to ISM");
                mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_USER_OFF_STATUS_SENT_TO_ISM);
            } catch (RemoteException exception) {
                mLoggerInstance.error(RovFotaServiceLogId.ROVFOTA_SERVICE_EXCEPTION_WHILE_USER_OFF_STATUS_SENT_TO_ISM);
                TraceLog.log(Log.ERROR, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        exception.getMessage());
            }
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "sendMainStatusChangeNotificationUserOff mInfotainmentStateManagerService is null");
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_ISM_INSTANCE_IS_NULL,
                    "sendMainStatusChangeNotificationUserOff mInfotainmentStateManagerService is null");
        }
    }

    /**
     * Method used for starting timeout thread from TIMED state.
     */
    public void startThirtyMinuteTimer() {
        TraceLog.entryLog();
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_GOING_START_THIRTY_MINUTE_TIMER,
                " start TimeOut Thread For Timed State " + mESystemState);
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "Going to start 30 minute timer " + mESystemState);
        if (!mIsTimerRunning) {
            if (mTimeOutThreadHandler != null) {
                if (mTimedStateTimeOutThread != null) {
                    mTimeOutThreadHandler.removeCallbacks(mTimedStateTimeOutThread);
                    mTimedStateTimeOutThread = null;
                }
                mIsTimerRunning = true;
                mTimedStateTimeOutThread = new TimedStateTimeOutThread();
                mTimeOutThreadHandler.postDelayed(mTimedStateTimeOutThread, mTimeOutInterval);
                mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_THIRTY_MINUTE_TIMER_STARTED_SUCCESSFULLY,
                        "30 minute timer started successfully ");
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "30 minute timer started successfully");
            } else {
                mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_THIRTY_MINUTE_TIMER_CANNOT_START_HANDLER_NULL,
                        " 30 minute timer cannot start ");
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "30 minute timer cannot start ");
            }
        } else {
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_THIRTY_MINUTE_TIMER_ALREADY_STARTED,
                    " 30 minute timer already started,so skipping " + mESystemState);
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "30 minute timer already started,so skipping " + mESystemState);
        }
        TraceLog.exitLog();
    }

    /**
     * Method for cancelling 30 minute timer for exiting from TIMED state
     */
    public void cancelThirtyMinuteTimer() {
        TraceLog.entryLog();
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_THIRTY_MINUTE_TIMER_CANCELLING,
                " Cancelling thirty minute timer");
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "Cancelling thirty minute timer ");
        if (mTimeOutThreadHandler != null) {
            mTimeOutThreadHandler.removeCallbacks(mTimedStateTimeOutThread);
            mTimedStateTimeOutThread = null;
            mIsTimerRunning = false;
        } else {
            mLoggerInstance
                    .info(RovFotaServiceLogId.ROVFOTA_SERVICE_THIRTY_MINUTE_TIMER_CANNOT_CANCEL_HANDLER_NULL,
                            " 30 minute timer cannot cancel, handler null ");
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "30 minute timer cannot cancel, handler null ");
        }
        TraceLog.exitLog();
    }

    /**
     * Method for getting current system state in outside classes
     * @return -> mESystemState instance of ESystemState
     */
    public ESystemState getESystemState() {
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_GET_SYSTEM_STATE_CALLED,
                " getESystemState ");
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "get System State called: " + mESystemState);
        return mESystemState;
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
                        mLoggerInstance.info(RovFotaServiceLogId.ISM_SYSTEM_STATE_IS_UNKNOWN_SO_STARTING_SUBSCRIBTION,
                                " Run method of thread is running " + mInterval);
                        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                "ISM System state is UNKNOWN, so subscribing in Run method " + mInterval);
                        mInfotainmentStateManagerService.subscribeSystemState(mISystemStateListener);
                        mInterval = mInterval * 2;
                        mSubscribtionRetryHandler.postDelayed(mSubscriptionRetryThread, mInterval);
                    } catch (RemoteException e) {
                        mLoggerInstance.info(RovFotaServiceLogId.ISM_SYSTEM_STATE_SUBSCRIBTION_EXCEPTION,
                                " Exception occurred while subscribing system state ");
                        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                "Exception occurred while subscribing system state");
                    }
                } else {
                    mLoggerInstance.info(RovFotaServiceLogId.ISM_STATE_MANAGER_SERVICE_IS_NULL_IN_RETRY_THREAD,
                            " mInfotainmentStateManagerService is null");
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            "mInfotainmentStateManagerService is null in retry thread");
                }
            }
            mLoggerInstance.info(RovFotaServiceLogId.ISM_SYSTEM_STATE_SUBSCRIBTION_THREAD_EXITING,
                    " Exiting from thread ");
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "Exiting from thread  ");
            TraceLog.exitLog();
        }
    }

    /**
     * Thread which is responsible for exiting from TIMED state after 30 minutes.
     */
    private class TimedStateTimeOutThread implements Runnable {
        @Override
        public void run() {
            TraceLog.entryLog();
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_THIRTY_MINUTE_TIMER_RUNNING,
                    " Timeout thread running" + mESystemState + " " + mRovFotaUpdateStatus);
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " Timeout thread running " + mESystemState + " mRovFotaUpdateStatus "
                            + mRovFotaUpdateStatus);
            mIsTimerRunning = false;
            if (mESystemState != ESystemState.FULL
                    && mRovFotaUpdateStatus != ETbmFotaUpdateStatus.NOT_AVAILABLE) {
                mLoggerInstance.info(RovFotaServiceLogId
                                .ROVFOTA_SERVICE_THIRTY_MINUTE_TIMER_EXPIRED_IN_OTHER_THAN_FULL_STATE,
                        " Timeout thread expired");
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        " Timeout thread expired in not FULL state " + mESystemState);
                if (mIIsmServiceListener != null && mTimeOutThreadHandler != null) {
                    mIIsmServiceListener.onTimeOutTimerExpired();
                    mTimeOutThreadHandler.removeCallbacks(mTimedStateTimeOutThread);
                    mTimedStateTimeOutThread = null;
                } else {
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            " mIIsmServiceListener is null ");
                    mLoggerInstance.info(RovFotaServiceLogId.ISM_SYSTEM_STATE_CHANGE_LISTENER_NULL,
                            " mIIsmServiceListener is null ");
                }
            } else {
                mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_THIRTY_MINUTE_TIMER_EXPIRED_IN_FULL_STATE,
                        " Timeout thread expired in full state");
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        " Timeout thread expired in full state " + mESystemState);
            }
            TraceLog.exitLog();
        }
    }


}