/**
 * @file       IsmManager.java
 * @brief      IsmManager provides all functionality related to InfotainmentStateManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sreejith S
 */


package com.mitsubishielectric.ahu.appservice.tbmfotaservice.ism;

import static com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants.DEFAULT_TIMEOUT_INTERVAL;
import static com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants.DEFAULT_TIME_INTERVAL;
import static com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants.TBM_UPDATE_AVAIL;
import static com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants.TBM_UPDATE_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants.TBM_UPDATE_FORCED;
import static com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants.TBM_UPDATE_SILENT;
import static com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants.TBM_UPDATE_START;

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
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionTbmFotaUpdateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ITbmFotaUpdateStatusListener;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceLogId;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.ITbmFotaCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.TbmFotaCpuComManager;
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
     * Variable to store object of tbm update status.
     */
    private int mTbmUpdateSatus;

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
     * Variable to store value of ISM manager connection status.
     */
    private boolean mIsmServiceIsConnected = false;

    /**
     * Variable to store value of retry thread interval.
     */
    private int mInterval = DEFAULT_TIME_INTERVAL;

    /**
     * Variable to store instance of TbmFotaCpuComManager
     */
    private TbmFotaCpuComManager mTbmFotaCpuComManager;

    /**
     * Variable to store value of timeout thread.
     */
    private TimedStateTimeOutThread mTimedStateTimeOutThread;

    /**
     * Variable to store value of timeout thread interval.
     */
    private int mTimeOutInterval = DEFAULT_TIMEOUT_INTERVAL;

    /**
     * Variable to store value of Timeout thread handler.
     */
    private Handler mTimeOutThreadHandler = new Handler();

    /**
     * Variable to store Rov update status
     */
    private ETbmFotaUpdateStatus mTbmFotaUpdateStatus;

    /**
     * Constant to denote 30minute timer is running or not.
     */
    private boolean mIsTimerRunning = false;

    /**
     * @brief Member variable for the instance of infotainment service connection.
     */
    private ServiceConnection mIsmConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ISM_SERVICE_CONNECTED,
                    "Infotainment service Connected");
            mInfotainmentStateManagerService = IInfotainmentStateManagerService.Stub.asInterface(service);
            if (mInfotainmentStateManagerService != null) {
                try {
                    mIsmServiceIsConnected = true;
                    startSubscribingToIsmSystemState();
                    mInfotainmentStateManagerService.subscribeAvailability(mIAvailabilityChangeListener);
                    mInfotainmentStateManagerService
                            .subscribeSystemStateTransitionTbmFotaUpdate(mISystemStateTransitionTbmFotaUpdateListener);
                    mInfotainmentStateManagerService.subscribeTbmFotaUpdateStatus(mITbmFotaUpdateStatusListener);
                    mEAvailabilityStateForUserOnOff = mInfotainmentStateManagerService
                            .getAvailability(EAvailabilityType.UserOnOff);
                    mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ISM_SERVICE_NOT_NULL,
                            "IISMService instance is not null " + mIsmServiceIsConnected);
                    if (mIIsmServiceListener != null) {
                        mIIsmServiceListener.onIsmServiceConnected();
                    }
                } catch (RemoteException exception) {
                    mLoggerInstance.error(TbmFotaServiceLogId.TBMFOTA_SERVICE_ISM_SERVICE_CAUGHT_EXCEPTION,
                            exception.getMessage());
                }
            } else {
                mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_ISM_SERVICE_NULL,
                        "IISMService instance is null");
            }
            TraceLog.exitLog();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ISM_SERVICE_DISCONNECTED,
                    "Infotainment service Disconnected");
            try {
                if (mInfotainmentStateManagerService != null) {
                    mInfotainmentStateManagerService.unsubscribeAvailability(mIAvailabilityChangeListener);
                    mInfotainmentStateManagerService
                            .unsubscribeSystemStateTransitionTbmFotaUpdate(
                                    mISystemStateTransitionTbmFotaUpdateListener);
                    mInfotainmentStateManagerService.unsubscribeTbmFotaUpdateStatus(mITbmFotaUpdateStatusListener);
                    mInfotainmentStateManagerService.unsubscribeSystemState(mISystemStateListener);
                }
            } catch (RemoteException e) {
                mLoggerInstance.error(TbmFotaServiceLogId.TBMFOTA_SERVICE_REMOTE_EXCEPTION,
                        e.getMessage());
            }
            mInfotainmentStateManagerService = null;
            mESystemState = ESystemState.UNKNOWN;
            mIsmServiceIsConnected = false;
            mInterval = DEFAULT_TIME_INTERVAL;
        }
    };

    /**
     * Infotainment State Manager Service listener for notifying ROV FOTA Update Status
     */
    ITbmFotaUpdateStatusListener mITbmFotaUpdateStatusListener =
            new ITbmFotaUpdateStatusListener.Stub() {

        @Override
        public void onTbmFotaUpdateStatusChanged(ETbmFotaUpdateStatus tbmFotaUpdateStatus)
                throws RemoteException {
            TraceLog.entryLog();
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_TBM_FOTA_UPDATE_STATUS_CHANGED,
                    "onTbmFotaUpdateStatusChanged " + tbmFotaUpdateStatus);
            mTbmFotaUpdateStatus = tbmFotaUpdateStatus;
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
            mLoggerInstance.info(TbmFotaServiceLogId.ISM_SYSTEM_STATE_CHANGE,
                    " ISM System State change triggered " + eSystemState);
            mESystemState = eSystemState;
            if (mIIsmServiceListener != null) {
                mIIsmServiceListener.onEsystemStateChanged(eSystemState);
            }
            if (ESystemState.TIMED == eSystemState && (mTbmUpdateSatus == TBM_UPDATE_AVAIL
                    || mTbmUpdateSatus == TBM_UPDATE_FORCED
                    || mTbmUpdateSatus == TBM_UPDATE_SILENT)) {
                if (mIIsmServiceListener != null) {
                    mIIsmServiceListener.onIsmSystemStateTimed(mTbmUpdateSatus);
                    mLoggerInstance.info(TbmFotaServiceLogId.ISM_SYSTEM_STATE_CHANGE_LISTENER_NOT_NULL,
                            " mIIsmServiceListener is not null ");
                    mLoggerInstance.info(TbmFotaServiceLogId.ON_SYSTEM_STATE_CHANGE_VALUE_TIMED,
                            " onSystemStateChange called " + eSystemState);
                } else {
                    mLoggerInstance.info(TbmFotaServiceLogId.ISM_SYSTEM_STATE_CHANGE_LISTENER_NULL,
                            " mIIsmServiceListener is null, " + " ESystemState: " + eSystemState);
                }
            } else if (ESystemState.FULL == eSystemState) {
                mTbmFotaCpuComManager = TbmFotaCpuComManager
                        .getInstance((ITbmFotaCpuComServiceListener) mIIsmServiceListener);
                if (mTbmFotaCpuComManager != null) {
                    mLoggerInstance.info(TbmFotaServiceLogId.ON_SYSTEM_STATE_CHANGE_VALUE_FULL,
                            " onSystemStateChange called " + eSystemState);
                    mTbmFotaCpuComManager.initialRequest();
                } else {
                    mLoggerInstance.info(TbmFotaServiceLogId.ISM_SYSTEM_STATE_LISTENER_CPU_COM_MANAGER_NULL);
                }
            } else {
                mLoggerInstance.info(TbmFotaServiceLogId.ON_SYSTEM_STATE_CHANGE_VALUE_NOT_TIMED,
                        " onSystemStateChange called NOT_TIMED " + eSystemState);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Variable to store object of ISystemStateTransitionTbmFotaUpdateListener. Listener notifies power
     * button pressed for TbmFotaUpdate.
     */
    private ISystemStateTransitionTbmFotaUpdateListener mISystemStateTransitionTbmFotaUpdateListener
            = new ISystemStateTransitionTbmFotaUpdateListener.Stub() {

                @Override
                public void notifyPowerButtonPressedTbmFotaUpdate() throws RemoteException {
                    TraceLog.entryLog();
                    if (mIIsmServiceListener != null) {
                        mLoggerInstance.info(TbmFotaServiceLogId
                                        .TBMFOTA_SERVICE_ISM_SERVICE_LISTENER_NOT_NULL_IN_NOTIFY_POWER_BUTTON_PRESSED,
                                " mTbmUpdateStatus: " + mTbmUpdateSatus);
                        mIIsmServiceListener.onPowerButtonPressed();
                    } else {
                        mLoggerInstance.info(TbmFotaServiceLogId
                                        .TBMFOTA_SERVICE_ISM_SERVICE_LISTENER_NULL_IN_NOTIFY_POWER_BUTTON_PRESSED,
                                " mTbmUpdateStatus: " + mTbmUpdateSatus);
                    }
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
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ON_AVAILABILITY_CHANGE_VALUE,
                    " ISM onAvailabilityChange value EAvailabilityType: " + eAvailabilityType
                            + " tbmUpdateStatus: " + mTbmUpdateSatus + " EAvailabilityState: "
                            + mEAvailabilityStateForUserOnOff + " boolean value: " + b);
            if (eAvailabilityType == EAvailabilityType.UserOnOff) {

                if (b) {
                    if (mEAvailabilityStateForUserOnOff == EAvailabilityState.UNAVAILABLE
                            && (mTbmUpdateSatus == TBM_UPDATE_START
                            || mTbmUpdateSatus == TBM_UPDATE_FAIL)) {
                        mIIsmServiceListener.onUserOnOffStatusChanged(b);
                        mLoggerInstance.info(TbmFotaServiceLogId
                                        .TBMFOTA_SERVICE_ON_AVAILABILITY_CHANGE_VALUE_USERON_BACKLIGHT_HIDE,
                                " tbmStatus: " + mTbmUpdateSatus + " prev EAvailabilityState: "
                                        + mEAvailabilityStateForUserOnOff);
                        //setTbmFotaDisplayStatus(ETbmFotaPopupStatus.HIDE);
                        mIIsmServiceListener.onIsmDismissPopup();
                    } else if (mESystemState == ESystemState.TIMED && (mTbmUpdateSatus == TBM_UPDATE_AVAIL
                            || mTbmUpdateSatus == TBM_UPDATE_FORCED
                            || mTbmUpdateSatus == TBM_UPDATE_SILENT)) {
                        mLoggerInstance.info(TbmFotaServiceLogId
                                        .TBMFOTA_SERVICE_ESYSTEMSTATE_IN_ON_AVAILABILITY_CHANGE_LISTENER,
                                " mESystemState: " + mESystemState);
                        return;
                    } else {
                        mIIsmServiceListener.onUserOnOffStatusChanged(b);
                        TraceLog.log(Log.WARN, TbmFotaServiceConstants.TAG_TBM_FOTA_SERVICE,
                                " ESystemState in onAvailabilityChangeListener in Complete "
                                        + " or NoUpdate");
                        mLoggerInstance.info(TbmFotaServiceLogId
                                        .TBMFOTA_SERVICE_ON_AVAILABILITY_CHANGE_LISTENER_IN_COMPLETE_OR_NOUPDATE,
                                " mESystemState: " + mESystemState);
                    }

                    mEAvailabilityStateForUserOnOff = EAvailabilityState.AVAILABLE;
                } else {
                    mIIsmServiceListener.onUserOnOffStatusChanged(b);
                    mEAvailabilityStateForUserOnOff = EAvailabilityState.UNAVAILABLE;
                    mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ON_AVAILABILITY_CHANGE_VALUE_USEROFF,
                            " tbmStatus: " + mTbmUpdateSatus + " prev EAvailabilityState: "
                                    + mEAvailabilityStateForUserOnOff);
                }
            }
            TraceLog.exitLog();
        }
    };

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
                        mLoggerInstance.info(TbmFotaServiceLogId.ISM_SYSTEM_STATE_IS_UNKNOWN_SO_STARTING_SUBSCRIBTION,
                                " Run method of thread is running " + mInterval);
                        mInfotainmentStateManagerService.subscribeSystemState(mISystemStateListener);
                        mInterval = mInterval * 2;
                        mSubscribtionRetryHandler.postDelayed(mSubscriptionRetryThread, mInterval);
                    } catch (RemoteException e) {
                        mLoggerInstance.error(TbmFotaServiceLogId.ISM_SYSTEM_STATE_SUBSCRIBTION_EXCEPTION,
                                e.getMessage());
                    }
                } else {
                    mLoggerInstance.info(TbmFotaServiceLogId.ISM_STATE_MANAGER_SERVICE_IS_NULL_IN_RETRY_THREAD,
                            " mInfotainmentStateManagerService is null");
                }
            }
            mLoggerInstance.info(TbmFotaServiceLogId.ISM_SYSTEM_STATE_SUBSCRIBTION_THREAD_EXITING,
                    " Exiting from thread ");
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Default Constructure.
     * @param mIIsmServiceListener : instance of IIsmSystemStateChangeListener.
     */
    private IsmManager(IIsmServiceListener mIIsmServiceListener) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogInstance();
        mLoggerInstance.info(TbmFotaServiceLogId.ISM_MANAGER_INSTANCE_CREATED);
        this.mIIsmServiceListener = mIIsmServiceListener;
        mEAvailabilityStateForUserOnOff = EAvailabilityState.UNKNOWN;
        mTbmFotaCpuComManager = TbmFotaCpuComManager.getInstance((ITbmFotaCpuComServiceListener) mIIsmServiceListener);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get static instance of IsmManager.
     * @param mIIsmServiceListener : instance of IIsmSystemStateChangeListener.
     * @return sIsmManager : Instance of IsmManager.
     */
    public static IsmManager getInstance(IIsmServiceListener mIIsmServiceListener) {
        TraceLog.entryLog();
        if (sIsmManager == null) {
            synchronized (IsmManager.class) {
                sIsmManager = new IsmManager(mIIsmServiceListener);
            }
        } else {
            TraceLog.log(Log.INFO, TbmFotaServiceConstants.TAG_TBM_FOTA_SERVICE,
                    "IsmManager instance is not null");
        }
        TraceLog.exitLog();
        return sIsmManager;
    }

    /**
     * @brief Method of bind Ism Service.
     * @param context : instance of Context.
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        mContext = context;
        Intent intentInfoService = new Intent(TbmFotaServiceConstants.ISM_PACKAGE_NAME);
        intentInfoService.setClassName(TbmFotaServiceConstants.ISM_PACKAGE_NAME,
                TbmFotaServiceConstants.ISM_SERVICE_NAME);
        if (mContext.bindService(intentInfoService, mIsmConnection, Context.BIND_AUTO_CREATE)) {
            mLoggerInstance.info(TbmFotaServiceLogId.ISM_BINDER_SUCCESSFUL);
        } else {
            mLoggerInstance.info(TbmFotaServiceLogId.ISM_BINDER_UNSUCCESSFUL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to set the tbm status code from tbm fota hmi
     * @param tbmStatusCode : constant for tbm update state
     */
    public void setTbmStatusCode(int tbmStatusCode) {
        TraceLog.entryLog();
        mLoggerInstance.info(TbmFotaServiceLogId.SET_TBM_STATUS_CODE_TO_ISM,
                " tbmStatusCode is " + tbmStatusCode);
        mTbmUpdateSatus = tbmStatusCode;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get User ON/OFF State.
     * @return state of User on/off.
     */
    public boolean getUserOnOffState() {
        TraceLog.entryLog();
        mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_GET_STATUS_OF_USER_ON_OFF_STATE,
                " EAvailabilityState is " + mEAvailabilityStateForUserOnOff);
        boolean isUserOnOff;
        if (mEAvailabilityStateForUserOnOff != EAvailabilityState.UNAVAILABLE) {
            isUserOnOff = true;
        } else {
            isUserOnOff = false;
        }
        return isUserOnOff;
    }

    /**
     * @brief This method is used to set backlight on/off status
     * @param mETbmFotaPopupStatus : Enum for tbm popup display staus
     */
    public void setTbmFotaDisplayStatus(ETbmFotaPopupStatus mETbmFotaPopupStatus) {
        TraceLog.entryLog();
        try {
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_SET_TBM_FOTA_POPUP_DISPLY_STATUS_TO_ISM,
                    " ETbmFotaPopupStatus is " + mETbmFotaPopupStatus);
            if (mInfotainmentStateManagerService != null) {
                mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ISM_SRV_NOT_NULL_IN_SET_TBMFOTA_DISPLAY_STATUS,
                        " ETbmFotaPopupStatus is " + mETbmFotaPopupStatus);
                mInfotainmentStateManagerService.tbmFotaPopupDisplayStatusChanged(mETbmFotaPopupStatus);
            } else {
                mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ISM_SRV_NULL_IN_SET_TBMFOTA_DISPLAY_STATUS);
            }
        } catch (RemoteException exception) {
            mLoggerInstance.error(TbmFotaServiceLogId.TBMFOTA_SERVICE_ISM_SRV_EXCEPTION_IN_SET_TBMFOTA_DISPLAY_STATUS,
                    " Exception in setTbmFotaDisplayStatus " + exception.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * Common method used for subscribing ISM system state in different use cases.
     */
    public void startSubscribingToIsmSystemState() {
        TraceLog.entryLog();
        mSubscriptionRetryThread = null;

        if (mIsmServiceIsConnected) {
            mInterval = DEFAULT_TIME_INTERVAL;
            mLoggerInstance.info(TbmFotaServiceLogId.ISM_BINDING_SUCCESS_SO_CREATE_THREAD_TO_SUBSCRIBING_SYSTEM_STATE,
                    " startSubscribingToIsmSystemState ");
            mSubscriptionRetryThread = new SubscriptionRetryThread();
            mSubscribtionRetryHandler.postDelayed(mSubscriptionRetryThread, mInterval);
        } else {
            mLoggerInstance.info(TbmFotaServiceLogId.ISM_BINDING_NOT_SUCCESS_SO_AGAIN_BINDING);
            bindService(mContext);
        }
        TraceLog.exitLog();
    }

    /**
     * Method used for starting timeout thread from TIMED state.
     */
    public void startThirtyMinuteTimer() {
        TraceLog.entryLog();
        mLoggerInstance.info(TbmFotaServiceLogId.ISM_STATE_MANAGER_START_THIRTY_MINUTE_TIMER,
                " startTimeOutThreadForTimedState ");
        if (!mIsTimerRunning) {
            if (mTimeOutThreadHandler != null) {
                if (mTimedStateTimeOutThread != null) {
                    mTimeOutThreadHandler.removeCallbacks(mTimedStateTimeOutThread);
                    mTimedStateTimeOutThread = null;
                }
                mIsTimerRunning = true;
                mTimedStateTimeOutThread = new TimedStateTimeOutThread();
                mTimeOutThreadHandler.postDelayed(mTimedStateTimeOutThread, mTimeOutInterval);
                mLoggerInstance.info(TbmFotaServiceLogId.TBM_FOTA_THIRTY_MINUTE_TIMER_STARTED_SUCCESSFULLY,
                        "30 minute timer started successfully ");
            } else {
                mLoggerInstance.info(TbmFotaServiceLogId.TBM_FOTA_THIRTY_MINUTE_TIMER_HANDLER_IS_NULL,
                        " 30 minute timer cannot start ");
            }
        } else {
            mLoggerInstance.info(TbmFotaServiceLogId.TBM_FOTA_THIRTY_MINUTE_TIMER_ALREADY_STARTED,
                    " 30 minute timer already started,so skipping ");
        }
        TraceLog.exitLog();
    }

    /**
     * Method used for cancelling timeout thread from TIMED state.
     */
    public void cancelTimeoutThread() {
        TraceLog.entryLog();
        mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_CANCELLING_TIMER);
        if (mTimeOutThreadHandler != null) {
            mTimeOutThreadHandler.removeCallbacks(mTimedStateTimeOutThread);
            mTimedStateTimeOutThread = null;
            mIsTimerRunning = false;
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_CANCELLED_TIMER_SUCCESSFULLY);
        } else {
            mLoggerInstance.info(TbmFotaServiceLogId.ISM_STATE_MANAGER_TIMEOUT_HANDLER_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Thread which is responsible for exiting from TIMED state after 30 minutes.
     */
    private class TimedStateTimeOutThread implements Runnable {
        @Override
        public void run() {
            TraceLog.entryLog();
            mLoggerInstance.info(TbmFotaServiceLogId.ISM_STATE_MANAGER_TIMEOUT_THREAD_RUNNING,
                    " Timeout thread running " + mESystemState + " mTbmFotaUpdateStatus "
                            + mTbmFotaUpdateStatus);
            mIsTimerRunning = false;
            if (mESystemState != ESystemState.FULL
                    && mTbmFotaUpdateStatus != ETbmFotaUpdateStatus.NOT_AVAILABLE) {
                mLoggerInstance.info(TbmFotaServiceLogId.TBM_FOTA_THIRTY_MINUTE_TIMER_EXPIRED,
                        " Timeout thread expired");
                if (mIIsmServiceListener != null && mTimeOutThreadHandler != null) {
                    mIIsmServiceListener.onTimeOutTimerExpired();
                    cancelTimeoutThread();
                } else {
                    mLoggerInstance.info(TbmFotaServiceLogId.ISM_SYSTEM_STATE_CHANGE_LISTENER_NULL,
                            " mIIsmServiceListener is null ");
                }
            } else {
                mLoggerInstance.info(TbmFotaServiceLogId.TBM_FOTA_THIRTY_MINUTE_TIMER_EXPIRED_IS_IN_FULL_STATE,
                        " Timeout thread expired ");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method triggers when one minute of user interaction expires
     * @param eTbmFotaUpdateStatus : instance of ETbmFotaUpdateStatus
     */
    public void onIsmOneMinuteExpired(ETbmFotaUpdateStatus eTbmFotaUpdateStatus) {
        TraceLog.entryLog();
        try {
            mLoggerInstance.info(TbmFotaServiceLogId.ON_ISM_ONE_MINUTE_TIME_EXPIRED,
                    " onIsmOneMinuteExpired Called " + eTbmFotaUpdateStatus);
            if (mInfotainmentStateManagerService != null) {
                mLoggerInstance.info(TbmFotaServiceLogId.ON_ISM_ONE_MINUTE_TIME_EXPIRED_ISM_SERVICE_NOT_NULL,
                        " onIsmOneMinuteExpired Called " + eTbmFotaUpdateStatus);
                mInfotainmentStateManagerService.tbmFotaUpdateStatusChanged(eTbmFotaUpdateStatus);
            } else {
                mLoggerInstance.info(TbmFotaServiceLogId.ON_ISM_ONE_MINUTE_TIME_EXPIRED_ISM_SERVICE_NULL,
                        " onIsmOneMinuteExpired Called " + eTbmFotaUpdateStatus);
            }
        } catch (RemoteException e) {
            mLoggerInstance.error(TbmFotaServiceLogId.TBMFOTA_SERVICE_EXCEPTION_IN_ONE_MINUTE_TIMEOUT_EXPIRED,
                    " Exception: " + e.getMessage());
        }
        TraceLog.exitLog();
    }

}
