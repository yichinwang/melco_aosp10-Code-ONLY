/**
 * @file       IsmManager.java
 * @brief      IsmManager provides all functionality related to InfotainmentStateManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Nidheesh
 */


package com.mitsubishielectric.ahu.app.fotahmi.domain.model.ism;

import static com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants.DEFAULT_RETRY_TIME_INTERVAL;
import static com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiLogIds;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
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
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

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
    private int mInterval = DEFAULT_RETRY_TIME_INTERVAL;

    /**
     * @brief Member variable for the instance of infotainment service connection.
     */
    private ServiceConnection mIsmConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mLoggerInstance.info(FotaHmiLogIds.SW_UPDATE_ON_SERVICE_CONNECTED_CALLED_AFTER_ISM_BINDING,
                    "Infotainment service Connected");
            mInfotainmentStateManagerService = IInfotainmentStateManagerService.Stub.asInterface(service);
            if (mInfotainmentStateManagerService != null) {
                mIsmServiceIsConnected = true;
                startSubscribingToIsmSystemState();
            } else {
                mLoggerInstance.warn(FotaHmiLogIds.SW_UPDATE_INFORTAINMENT_SERVICE_IS_NULL,
                        "IISMService instance is null");
            }
            TraceLog.exitLog();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            mLoggerInstance.info(FotaHmiLogIds.SW_UPDATE_ON_SERVICE_DISCONNECTED_CALLED_AFTER_ISM_BINDING,
                    "Infotainment service Disconnected");
            mInfotainmentStateManagerService = null;
            mESystemState = ESystemState.UNKNOWN;
            mIsmServiceIsConnected = false;
            mInterval = DEFAULT_RETRY_TIME_INTERVAL;
        }
    };

    /**
     * Variable to store object of ism system state
     */
    private ISystemStateListener mISystemStateListener = new ISystemStateListener.Stub() {

        @Override
        public void onSystemStateChange(ESystemState eSystemState) {
            TraceLog.entryLog();
            mLoggerInstance.info(FotaHmiLogIds.SW_UPDATE_ON_SYSTEM_STATE_CHANGE_CALLED,
                    " ISM System State change triggered " +  eSystemState);
            mESystemState = eSystemState;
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
                        mLoggerInstance.info(FotaHmiLogIds
                                        .SW_UPDATE_ISM_SYSTEM_STATE_IS_UNKNOWN_SO_STARTING_SUBSCRIPTION,
                                " Run method of thread is running " + mInterval);
                        mInfotainmentStateManagerService.subscribeSystemState(mISystemStateListener);
                        mInterval = mInterval * 2;
                        mSubscribtionRetryHandler.postDelayed(mSubscriptionRetryThread, mInterval);
                    } catch (RemoteException e) {
                        mLoggerInstance.info(FotaHmiLogIds.SW_UPDATE_ISM_SYSTEM_STATE_SUBSCRIPTION_EXCEPTION,
                                " Exception occurred while subscribing system state ");
                    }
                } else {
                    mLoggerInstance.info(FotaHmiLogIds.SW_UPDATE_ISM_STATE_MANAGER_SERVICE_IS_NULL_IN_RETRY_THREAD,
                            " mInfotainmentStateManagerService is null");
                }
            }
            mLoggerInstance.info(FotaHmiLogIds
                            .SW_UPDATE_ISM_SYSTEM_STATE_SUBSCRIPTION_THREAD_EXITING,
                    " Exiting from thread ");
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Default Constructure.
     */
    private IsmManager() {
        TraceLog.entryLog();
        mLoggerInstance.info(FotaHmiLogIds.SW_UPDATE_ISM_MANAGER_INSTANCE_CREATED);
        TraceLog.exitLog();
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
                TraceLog.log(Log.WARN, TAG, " ISM Manager set to sIsmManager");
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "IsmManager instance is not null");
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
        Intent intentInfoService = new Intent(FotaHmiConstants.ISM_PACKAGE_NAME);
        intentInfoService.setClassName(FotaHmiConstants.ISM_PACKAGE_NAME,
                FotaHmiConstants.ISM_SERVICE_NAME);
        if (mContext.bindService(intentInfoService, mIsmConnection, Context.BIND_AUTO_CREATE)) {
            mLoggerInstance.info(FotaHmiLogIds.SW_UPDATE_ISM_BIND_SERVICE_SUCCESSFUL);
        } else {
            mLoggerInstance.info(FotaHmiLogIds.SW_UPDATE_ISM_BIND_SERVICE_UNSUCCESSFUL);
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
            mInterval = DEFAULT_RETRY_TIME_INTERVAL;
            mLoggerInstance.info(FotaHmiLogIds
                            .SW_UPDATE_ISM_BINDING_SUCCESS_SO_CREATE_THREAD_TO_SUBSCRIBING_SYSTEM_STATE,
                    " startSubscribingToIsmSystemState ");
            mSubscriptionRetryThread = new SubscriptionRetryThread();
            mSubscribtionRetryHandler.postDelayed(mSubscriptionRetryThread, mInterval);
        } else {
            mLoggerInstance.info(FotaHmiLogIds.SW_UPDATE_ISM_BINDING_NOT_SUCCESS_SO_AGAIN_BINDING);
            bindService(mContext);
        }
        TraceLog.exitLog();
    }

    /**
     * Method to return current system state.
     *
     * @return mESystemState -> ESystemState
     */
    public ESystemState getSystemState() {
        return mESystemState;
    }
}
