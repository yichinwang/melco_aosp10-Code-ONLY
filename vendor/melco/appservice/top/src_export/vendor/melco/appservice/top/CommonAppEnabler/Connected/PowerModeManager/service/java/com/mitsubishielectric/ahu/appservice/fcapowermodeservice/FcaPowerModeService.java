/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcapowermodeservice;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESecondAppPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionSecondAppPopupRequestListener;

import com.mitsubishielectric.ahu.appservice.fcapowermodeserviceinterface.IFCAPowerStateCallback;
import com.mitsubishielectric.ahu.appservice.fcapowermodeserviceinterface.IFCAPopupStateCallback;
import com.mitsubishielectric.ahu.appservice.fcapowermodeserviceinterface.IFcaPowerModeService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import com.fca.uconnect.managers.IPowerModeManager;
import com.fca.uconnectservice.AppManagerConstants;

/**
 * Created by Kyrylo Kravtsov on 13-AUG-2019
 */
public final class FcaPowerModeService extends Service {
    private final String mTAG = "FcaPowerModeService";

    private final RemoteCallbackList<IFCAPowerStateCallback> mFCAPowerStateCallbackList = new RemoteCallbackList<>();
    private final RemoteCallbackList<IFCAPopupStateCallback> mFCAPopupStateCallbackList =
            new RemoteCallbackList<>();

    private static ScheduledExecutorService mThreadPool = null;
    private ScheduledThreadPoolExecutor mTimerPopup = new ScheduledThreadPoolExecutor(1);
    public static final int DELAY = 150000;
    private ESystemState mLastSystemState = ESystemState.UNKNOWN;
    private final static Map<Integer, ESecondAppPopupStatus> sStatesMap = new HashMap<>();
    private static boolean sIsTimerExpired = false;
    private static boolean sIsTimerPopupCounts = false;
    private static boolean sIsSuspended = false;
    private int mUnprocessedCallbacksCount;
    /** Last popup state notified from a 2ndPartyApp. */
    private int mLastPopupState = IPowerModeManager.POPUP_STATE_INACTIVE;
    /** A handler for the popup timer task. */
    private ScheduledFuture<?> mTimerTaskPopupHandler;
    private int mLastPopupTypeID = -1;
    /** Last power state notified to subscribers. */
    private int mLastPowerState = -1;
    /** A monitor for synchronizing operations that are related to the power state. */
    private Object mPowerStateMonitor = new Object();

    static {
        // sStatesMap = new HashMap<>();
        sStatesMap.put(IPowerModeManager.POPUP_STATE_INACTIVE, ESecondAppPopupStatus.INACTIVE);
        sStatesMap.put(IPowerModeManager.POPUP_STATE_DISPLAYED, ESecondAppPopupStatus.DISPLAY);
        sStatesMap.put(IPowerModeManager.POPUP_STATE_PENDING, ESecondAppPopupStatus.PENDING);
    }

    /**
     * A runnabele that will be invoked on the expiration of the popup timer.
     * Sends INACTIVE popup state to the ISM.
     */
    private Runnable mTimerTaskPopup = new Runnable() {

        @Override
        public void run() {
            MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                    FcaPowerModeServiceLog.LOG_ID_TIMER_POPUP_FINISHED);
            try {
                ESecondAppPopupStatus ismStatus =
                        sStatesMap.get(IPowerModeManager.POPUP_STATE_INACTIVE);
                mIsmService.secondAppPopupStatusChanged(ismStatus);
                notifyAllPopupStateListeners(IPowerModeManager.POPUP_STATE_INACTIVE);
            } catch (RemoteException e) {
                MLog.w(FcaPowerModeServiceLog.FUNC_ID,
                        FcaPowerModeServiceLog.LOG_ID_SET_POPUP_EXCEPTION);
            }

            sIsTimerPopupCounts = false;
        }

    };

    private void sendSDTROFF() {
        if (!sIsTimerExpired) {
            MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                    FcaPowerModeServiceLog.LOG_ID_SEND_ALL_APPS_SUSPENDED);
            Intent intent = new Intent(AppManagerConstants.ACTION_ALL_APP_SUSPENDED);
            intent.setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
            this.sendBroadcast(intent);
        } else {
            MLog.w(FcaPowerModeServiceLog.FUNC_ID,
                    FcaPowerModeServiceLog.LOG_ID_SEND_ALL_APPS_SUSPENDED_TIMER_EXPIRED);
        }
    }

    private boolean mSamStatus;
    private boolean mSamStatusReceived;
    private Context mContext;

    private BroadcastReceiver mSamStatusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                    FcaPowerModeServiceLog.LOG_ID_SAM_ONRECEIVE);

            if (intent != null) {
                if (intent.hasExtra(AppManagerConstants.EXTRA_SAM)) {
                    mSamStatus = intent.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false);
                    mSamStatusReceived = true;

                    MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                        mSamStatus ? FcaPowerModeServiceLog.LOG_ID_SAM_ENABLED
                        : FcaPowerModeServiceLog.LOG_ID_SAM_DISABLED);
                }
            }
        }
    };

    private void registerIntentReceiver() {
        this.registerReceiver(mSamStatusReceiver,
                            new IntentFilter(AppManagerConstants.ACTION_SEND_SAM),
                            AppManagerConstants.PERMISSION_SAM_STATUS, null);
    }

    private void requestSamStatus() {
        MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                FcaPowerModeServiceLog.LOG_ID_IN_REQUEST_SAM_STATUS);

        if (!mSamStatusReceived) {
            Intent intent = new Intent(AppManagerConstants.ACTION_CHECK_SAM);
            intent.setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
            intent.putExtra(AppManagerConstants.EXTRA_PACKAGE_NAME, mContext.getPackageName());
            this.sendBroadcast(intent);

            MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                    FcaPowerModeServiceLog.LOG_ID_SAM_REQUEST_SENT);
        }

    }

    private void checkPermission(String permission, String message) {
        if (!mSamStatus) {
            MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                    FcaPowerModeServiceLog.LOG_ID_SAM_DISABLED_CHECK_PERMISSION);

            enforceCallingPermission(permission, message);
        }
    }


    private final IFcaPowerModeService.Stub mBinder = new IFcaPowerModeService.Stub() {
        @Override
        public boolean setPopupState(int popupTypeID, int popupState) {
            MLog.i(FcaPowerModeServiceLog.FUNC_ID, FcaPowerModeServiceLog.LOG_ID_SET_SET_POPUP_STATE,
              popupTypeID, popupState);

            checkPermission(
                    "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_POWERMODE_WRITE_LOW",
                    "setPopupState()");

            mLastPopupState = popupState;
            mLastPopupTypeID = popupTypeID;

            if (popupState == IPowerModeManager.POPUP_STATE_INACTIVE) {
                if (sIsTimerPopupCounts) {
                    cancelTimerPopup();
                }
            }

            boolean res = false;
            if (mIsmService != null) {
                try {
                    mIsmService.secondAppPopupStatusChanged(sStatesMap.get(popupState));
                    notifyAllPopupStateListeners();
                    res = true;
                } catch (RemoteException e) {
                    MLog.w(FcaPowerModeServiceLog.FUNC_ID,
                            FcaPowerModeServiceLog.LOG_ID_SET_POPUP_EXCEPTION);
                }
            }

            return res;
        }

        /**
         * Registers listening to changes to the power state.
         *
         * @param callBack for power state notifications.
         * @return boolean value to determine success
         */
        @Override
        public boolean registerPowerStateChange(IFCAPowerStateCallback callBack) {
            synchronized (mPowerStateMonitor) {
                MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                    FcaPowerModeServiceLog.LOG_ID_REGISTER_POWER_STATE_CHANGE);

                checkPermission(
                    "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_POWERMODE_READ_LOW",
                    "registerPowerStateChange()");

                if (callBack == null ) {
                    return false;
                }

                boolean result = mFCAPowerStateCallbackList.register(callBack);

                if (result) {
                    if (mLastPowerState == IPowerModeManager.STATE_PREPARE_SUSPEND) {
                        notifyListener(callBack, mLastPowerState);
                    }
                }

                return result;
            }
        }

        /**
         * Unregisters listening to changes to the power state.
         *
         * @param callBack for power state notifications.
         * @return boolean value to determine success
         */
        @Override
        public boolean unregisterPowerStateChange(IFCAPowerStateCallback callBack) {
            synchronized (mPowerStateMonitor) {
                MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                        FcaPowerModeServiceLog.LOG_ID_UNREGISTER_POWER_STATE_CHANGE);

                checkPermission(
                    "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_POWERMODE_READ_LOW",
                    "unregisterPowerStateChange()");

                // if (mVehiclePowerServiceManager == null ) {
                // return false;
                // }

                return mFCAPowerStateCallbackList.unregister(callBack);
            }
        }

        @Override
        public void cancelTimer() {
            if (sIsSuspended) {
                mUnprocessedCallbacksCount--;
                if (mUnprocessedCallbacksCount == 0) {
                    MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                            FcaPowerModeServiceLog.LOG_ID_CT_SEND_ALL_APPS_SUSPENDED);
                    shutdownThreadPool();
                    sendSDTROFF();
                } else {
                    MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                            FcaPowerModeServiceLog.LOG_ID_CT_WAITING);
                }
            } else {
                MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                        FcaPowerModeServiceLog.LOG_ID_CT_NO_ACTIONS);
            }
        }

        /**
         * Registers listening to changes to the pop-up state
         *
         * @param callBack for pop-up state notifications.
         * @return boolean value to determine success
         */
        @Override
        public boolean registerPopupStateChange(IFCAPopupStateCallback callBack) {
            MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                   FcaPowerModeServiceLog.LOG_ID_REGISTER_POPUP_STATE_CHANGE);
            if (callBack == null) {
                return false;
            }
            boolean result = mFCAPopupStateCallbackList.register(callBack);
            if (result) {
                notifyListener(callBack, mLastPopupState, mLastPopupTypeID);
            }
            return result;
        }

        /**
         * Unregisters listening to changes to the pop-up state.
         *
         * @param callBack for pop-up state notifications.
         * @return boolean value to determine success
         */
        @Override
        public boolean unregisterPopupStateChange(IFCAPopupStateCallback callBack) {
            MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                    FcaPowerModeServiceLog.LOG_ID_UNREGISTER_POPUP_STATE_CHANGE);
            return mFCAPopupStateCallbackList.unregister(callBack);
        }
    };

    private IInfotainmentStateManagerService mIsmService;
    private final ServiceConnection mIsmConnection = new ServiceConnection() {

        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            MLog.i(FcaPowerModeServiceLog.FUNC_ID, FcaPowerModeServiceLog.LOG_ID_ON_ISM_SERVICE_CONNECTED);
            if (iBinder == null) {
                MLog.w(FcaPowerModeServiceLog.FUNC_ID,
                FcaPowerModeServiceLog.LOG_ID_ISM_BINDER_IS_NULL);
                return;
            }
            mIsmService = IInfotainmentStateManagerService.Stub.asInterface(iBinder);

            subscribeSystemState();
            subscribeSystemStateBlockTransition();
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            unsubscribeSystemStateBlockTransition();

            MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                   FcaPowerModeServiceLog.LOG_ID_ISM_DISCONNECTED);
            mIsmService = null;
        }
    };

    private final void startTimer() {
        sIsTimerExpired = false;
        shutdownThreadPool();

        Runnable runnable = () -> {
            MLog.i(FcaPowerModeServiceLog.FUNC_ID, FcaPowerModeServiceLog.LOG_ID_TIMER_FINISHED);
            sendSDTROFF();
            sIsTimerExpired = true;
        };

        mThreadPool = Executors.newSingleThreadScheduledExecutor();
        mThreadPool.schedule(runnable, DELAY, TimeUnit.MILLISECONDS);
    }

    /**
     * Starts the popup timer. Timer will fire after 150 seconds from its start.
     * At this moment the INACTIVE popup state will be notified to the ISM.
     * Sets {@link #sIsTimerPopupCounts} to true.
     */
    private void startTimerPopup() {
        mTimerTaskPopupHandler = mTimerPopup.schedule(mTimerTaskPopup, 150, TimeUnit.SECONDS);
        sIsTimerPopupCounts = true;
        MLog.i(FcaPowerModeServiceLog.FUNC_ID, FcaPowerModeServiceLog.LOG_ID_TIMER_POPUP_STARTED);
    }

    /**
     * Cancels the popup timer.
     * Sets {@link #sIsTimerPopupCounts} to false.
     */
    private void cancelTimerPopup() {
        mTimerTaskPopupHandler.cancel(true);
        sIsTimerPopupCounts = false;
        MLog.i(FcaPowerModeServiceLog.FUNC_ID, FcaPowerModeServiceLog.LOG_ID_TIMER_POPUP_CANCELED);
    }

    private void notifyListener(IFCAPowerStateCallback listener, int powerState) {
        try {
            listener.onStateChange(powerState);
        } catch (RemoteException e) {
            MLog.w(FcaPowerModeServiceLog.FUNC_ID,
                    FcaPowerModeServiceLog.LOG_ID_NL_POWER_STATE_REMOTE_EXCEPTION);
        }
    }

    private void notifyListener(IFCAPopupStateCallback listener, int popupState, int popupTypeID) {
        if (popupState == -1) {
            return;
        }
        MLog.i(FcaPowerModeServiceLog.FUNC_ID, FcaPowerModeServiceLog.LOG_ID_NOTIFY_ONE,
                popupTypeID);
        try {
            listener.onPopupStateChange(popupTypeID, popupState);
        } catch (RemoteException e) {
            MLog.w(FcaPowerModeServiceLog.FUNC_ID,
                    FcaPowerModeServiceLog.LOG_ID_NOTIFY_EXCEPTION);
        }
    }

    private void notifyAllPopupStateListeners() {
        MLog.i(FcaPowerModeServiceLog.FUNC_ID, FcaPowerModeServiceLog.LOG_ID_NOTIFY_ALL,
                mLastPopupState);
        mFCAPopupStateCallbackList.beginBroadcast();
        try {
            for (int index = 0; index < mFCAPopupStateCallbackList.getRegisteredCallbackCount();
                    index++) {
                notifyListener(mFCAPopupStateCallbackList.getBroadcastItem(index),
                        mLastPopupState, mLastPopupTypeID);
            }
        } finally {
            mFCAPopupStateCallbackList.finishBroadcast();
        }
    }

    private void notifyAllPopupStateListeners(int popupState) {
        MLog.i(FcaPowerModeServiceLog.FUNC_ID, FcaPowerModeServiceLog.LOG_ID_NOTIFY_ALL,
                popupState);
        mFCAPopupStateCallbackList.beginBroadcast();
        try {
            for (int index = 0; index < mFCAPopupStateCallbackList.getRegisteredCallbackCount();
                    index++) {
                notifyListener(mFCAPopupStateCallbackList.getBroadcastItem(index),
                        popupState, mLastPopupTypeID);
            }
        } finally {
            mFCAPopupStateCallbackList.finishBroadcast();
        }
    }

    private boolean isEnteredSuspend(ESystemState newState) {
        if (newState == ESystemState.STANDBY && mLastSystemState != ESystemState.SLEEP
                && mLastSystemState != ESystemState.BENCH) {
            return true;
        } else {
            return false;
        }
    }

    private boolean isExitedSuspend(ESystemState newState) {
        if (!sIsSuspended) {
            return false;
        }

        switch (newState) {
            case FULL:
            case TIMED:
            case IDLE:
            case PARTIAL:
                return true;
            default:
                return false;
        }
    }

    private void notifyAllPowerStateListeners(int newState) {
        for (int i = mFCAPowerStateCallbackList.beginBroadcast() - 1; i >= 0; i--) {
            try {
                mFCAPowerStateCallbackList.getBroadcastItem(i).onStateChange(newState);
            } catch (RemoteException e) {
                MLog.w(FcaPowerModeServiceLog.FUNC_ID,
                        FcaPowerModeServiceLog.LOG_ID_NAL_POWER_STATE_REMOTE_EXCEPTION);
            }
        }
        mFCAPowerStateCallbackList.finishBroadcast();
    }

    private void processPowerState(ESystemState newState) {
        if (isEnteredSuspend(newState)) {
            MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                    FcaPowerModeServiceLog.LOG_ID_PPS_ENTER_SUSPEND);
            sIsSuspended = true;
            mLastPowerState = IPowerModeManager.STATE_PREPARE_SUSPEND;
            mUnprocessedCallbacksCount =
                    mFCAPowerStateCallbackList.getRegisteredCallbackCount();
            if (mUnprocessedCallbacksCount > 0) {
                MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                        FcaPowerModeServiceLog.LOG_ID_PPS_START_TIMER);
                startTimer();
                notifyAllPowerStateListeners(mLastPowerState);
            } else {
                MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                        FcaPowerModeServiceLog.LOG_ID_PPS_SEND_ALL_APPS_SUSPENDED);
                sendSDTROFF();
            }
        } else if (isExitedSuspend(newState)) {
            MLog.i(FcaPowerModeServiceLog.FUNC_ID, FcaPowerModeServiceLog.LOG_ID_PPS_EXIT_SUSPEND);
            sIsSuspended = false;
            if (mUnprocessedCallbacksCount > 0) {
                MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                        FcaPowerModeServiceLog.LOG_ID_PPS_CANCEL_TIMER);
                shutdownThreadPool();
                mLastPowerState = IPowerModeManager.STATE_SHUTDOWN_CANCELED;
            } else {
                MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                        FcaPowerModeServiceLog.LOG_ID_PPS_NOTIFY_RESUME);
                mLastPowerState = IPowerModeManager.STATE_RESUME;
            }
            notifyAllPowerStateListeners(mLastPowerState);
        } else {
            MLog.i(FcaPowerModeServiceLog.FUNC_ID, FcaPowerModeServiceLog.LOG_ID_PPS_NO_ACTIONS);
        }
    }

    private void processPopupState(ESystemState newState) {
        if (mLastPopupState == IPowerModeManager.POPUP_STATE_DISPLAYED ||
                mLastPopupState == IPowerModeManager.POPUP_STATE_PENDING) {
            if (newState == ESystemState.STANDBY || newState == ESystemState.TIMED) {
                if (!sIsTimerPopupCounts) {
                    startTimerPopup();
                }
            } else if (newState == ESystemState.FULL || newState == ESystemState.IDLE ||
                    newState == ESystemState.PARTIAL) {
                if (sIsTimerPopupCounts) {
                    cancelTimerPopup();
                }
            }
        }
    }

    private void shutdownThreadPool() {
        if (mThreadPool != null) {
            mThreadPool.shutdownNow();
        }
    }

    private final ISystemStateListener mSystemStateListener = new ISystemStateListener.Stub() {
        @Override
        public void onSystemStateChange(ESystemState state) {
            MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                    FcaPowerModeServiceLog.LOG_ID_ON_SYSTEM_STATE_CHANGE,
                    mLastSystemState.toString(),
                    state.toString());
            synchronized (mPowerStateMonitor) {
                processPowerState(state);
            }
            processPopupState(state);
            mLastSystemState = state;
        }
    };

    private final ISystemStateTransitionSecondAppPopupRequestListener
        mSystemStateTransitionSecondAppPopupRequestListener =
            new ISystemStateTransitionSecondAppPopupRequestListener.Stub() {
                @Override
                public void notifyPowerButtonPressedOrDoorOpenedInTimed() throws RemoteException {
                    MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                            FcaPowerModeServiceLog.LOG_ID_ON_NOTIFY_SYSTEM_STATE_BLOCK);
                    try {
                        mIsmService.secondAppPopupStatusChanged(sStatesMap.get(
                                IPowerModeManager.POPUP_STATE_INACTIVE));
                        if (sIsTimerPopupCounts) {
                            cancelTimerPopup();
                        }
                    } catch (RemoteException e) {
                        MLog.w(FcaPowerModeServiceLog.FUNC_ID,
                                FcaPowerModeServiceLog.LOG_ID_SET_INACTIVE_EXCEPTION);
                    }
                };
    };

    private void subscribeSystemState() {
        MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                FcaPowerModeServiceLog.LOG_ID_SUBSCRIBE_SYSTEM_STATE);

        try {
            mIsmService.subscribeSystemState(mSystemStateListener);
        } catch (RemoteException e) {
            MLog.w(FcaPowerModeServiceLog.FUNC_ID,
                    FcaPowerModeServiceLog.LOG_ID_SUBSCRIBE_SYSTEM_STATE_EXCEPTION);
        }
    }

    private void subscribeSystemStateBlockTransition() {
        MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                FcaPowerModeServiceLog.LOG_ID_SUBSCRIBE_SYSTEM_STATE_BLOCK);

        try {
            mIsmService.subscribeSystemStateTransitionSecondAppPopupRequest(
                    mSystemStateTransitionSecondAppPopupRequestListener);
        } catch (RemoteException e) {
            MLog.w(FcaPowerModeServiceLog.FUNC_ID,
                    FcaPowerModeServiceLog.LOG_ID_SUBSCRIBE_SYSTEM_STATE_BLOCK_EXCEPTION);
        }
    }

    private void unsubscribeSystemStateBlockTransition() {
        MLog.i(FcaPowerModeServiceLog.FUNC_ID,
                FcaPowerModeServiceLog.LOG_ID_UNSUBSCRIBE_SYSTEM_STATE_BLOCK);

        if (mIsmService != null) {
            try {
                mIsmService.unsubscribeSystemStateTransitionSecondAppPopupRequest(
                        mSystemStateTransitionSecondAppPopupRequestListener);
            } catch (RemoteException e) {
                MLog.w(FcaPowerModeServiceLog.FUNC_ID,
                        FcaPowerModeServiceLog.LOG_ID_UNSUBSCRIBE_SYSTEM_STATE_BLOCK_EXCEPTION);
            }
        }
    }

    /**
     * onBind request handler.
     *
     * @param intent intent that was used to bind to this service, as given to
     *               bindService()
     * @return IBinder through which clients can use this service
     */
    @Override
    public IBinder onBind(Intent intent) {
        MLog.i(FcaPowerModeServiceLog.FUNC_ID,
               FcaPowerModeServiceLog.LOG_ID_ON_BIND);

        requestSamStatus();
        return mBinder;
    }

    /**
     * Start service handler.
     *
     * @param intent  Intent supplied to Context.startService()
     * @param flags   additional data about this start request
     * @param startId an unique integer representing this specific request to start
     * @return value indicates what semantics the system should use for the
     *         service's current started state. Always returns START_STICKY
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.i(FcaPowerModeServiceLog.FUNC_ID,
               FcaPowerModeServiceLog.LOG_ID_ON_START_COMMAND,
               flags);

        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    private void connectToISM() {
        MLog.i(FcaPowerModeServiceLog.FUNC_ID, FcaPowerModeServiceLog.LOG_ID_CONNECT_TO_ISM);
        final Intent intent = new Intent();
        intent.setClassName(Const.ISM_PACKAGE, Const.ISM_SERVICE);
        bindService(intent, mIsmConnection, Context.BIND_AUTO_CREATE);
    }

    /**
     * Service creation handler.
     */
    @Override
    public void onCreate() {
        MLog.initialize(FcaPowerModeServiceLog.FUNC_ID, FcaPowerModeServiceLog.logMessageFormats);
        MLog.i(FcaPowerModeServiceLog.FUNC_ID,
               FcaPowerModeServiceLog.LOG_ID_ON_CREATE);

        // intent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        // bindService(intent, mESMServiceConnection, Context.BIND_AUTO_CREATE);
        mTimerPopup.setRemoveOnCancelPolicy(true);
        connectToISM();
        registerIntentReceiver();
        mContext = this;
        super.onCreate();
    }

    /**
     * Service destruction handler.
     */
    @Override
    public void onDestroy() {
        MLog.i(FcaPowerModeServiceLog.FUNC_ID,
               FcaPowerModeServiceLog.LOG_ID_ON_DESTROY);
        MLog.terminate(FcaPowerModeServiceLog.FUNC_ID);

        if (sIsTimerPopupCounts) {
            mTimerTaskPopupHandler.cancel(true);
        }
        mTimerPopup.shutdown();
        shutdownThreadPool();

        this.unregisterReceiver(mSamStatusReceiver);
        super.onDestroy();
    }
}
