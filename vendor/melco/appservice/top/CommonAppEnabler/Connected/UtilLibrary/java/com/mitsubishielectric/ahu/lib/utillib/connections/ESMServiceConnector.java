/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.utillib.connections;

import android.annotation.NonNull;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;

public class ESMServiceConnector implements IServiceConnector {
    private static final int DB_CONTROL_CONNECTION_PERIOD_MILLI_SECONDS = 200;

    private final Context mContext;
    private final String mLogTag;
    private final IServiceConnectionHandler mHandler;
    private final ComponentName mComponentName;
    private final ServiceConnector mEsmSrvConnector;
    private final AtomicBoolean mIsConnected = new AtomicBoolean(false);
    private BroadcastReceiver mRestartReceiver = null;
    private ScheduledThreadPoolExecutor mScheduler;
    private final Runnable mExecutor;
    private final IServiceConnectionHandler mEsmHandler = new IServiceConnectionHandler() {
        @Override
        public boolean initManager(@NonNull ComponentName componentName,
                                   @NonNull IBinder binder) {
            MLog.i(UtilLibraryLog.FUNC_ID,
                    UtilLibraryLog.LOG_ID_ESM_SERVICE_INIT_MANAGER, getTag());
            ExtSrvManager.setBinder(binder);
            requestBinder();
            return true;
        }

        @Override
        public boolean uninitManager(@NonNull ComponentName componentName) {
            MLog.i(UtilLibraryLog.FUNC_ID,
                    UtilLibraryLog.LOG_ID_ESM_SERVICE_UNINIT_MANAGER, getTag());
            resetScheduler();
            mIsConnected.set(false);
            return true;
        }
    };

    /**
     * ***********************************************************************
     * logic that is related to initialization ESMServiceConnector and connecting to ESM itself
     * ***********************************************************************
     */
    public ESMServiceConnector(@NonNull Context context,
                               @NonNull String logTag,
                               @NonNull IServiceConnectionHandler handler,
                               @NonNull ComponentName componentName) {
        UtilLibraryLog.initialize();
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_ESM_SERVICE_CONNECTOR_CTOR, logTag);
        mContext = context;
        mLogTag = logTag;
        mHandler = handler;
        mComponentName = componentName;
        mEsmSrvConnector = new ServiceConnector(context, logTag, mEsmHandler,
                new ComponentName(Const.ESM_PACKAGE, Const.ESM_SERVICE));
        mExecutor = new RunnableImpl();
    }

    @Override
    public boolean isConnectionValid() {
        return mIsConnected.get();
    }

    @Override
    public void connectToService() {
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_ESM_SERVICE_CONNECT_TO_SERVICE, getTag());
        if (mEsmSrvConnector.isConnectionValid() == false) {
            mEsmSrvConnector.connectToService();
            createAndRegisterBroadcastReceiver();
        }
    }

    @Override
    public void disconnectFromService() {
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_ESM_SERVICE_DISCONNECT_FROM_SERVICE, getTag());
        resetScheduler();
        mIsConnected.set(false);
        unregisterBroadcastReceiver();
        mEsmSrvConnector.disconnectFromService();
    }

    private void requestBinder() {
        startScheduler();
    }

    private void createAndRegisterBroadcastReceiver() {
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_ESM_SERVICE_CREATE_AND_REGISTER_BROADCAST_RECEIVER,
                getTag());
        unregisterBroadcastReceiver();
        mRestartReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                MLog.i(UtilLibraryLog.FUNC_ID,
                        UtilLibraryLog.LOG_ID_ESM_SERVICE_BROADCAST_RECEIVER_ON_RECEIVE,
                        getTag());
                if (intent == null) {
                    MLog.w(UtilLibraryLog.FUNC_ID,
                            UtilLibraryLog.LOG_ID_ESM_SERVICE_BROADCAST_RECEIVER_ON_RECEIVE_NULL_INTENT,
                            getTag());
                    return;
                }
                final Bundle bundle = intent.getExtras();
                if (bundle == null) {
                    MLog.w(UtilLibraryLog.FUNC_ID,
                            UtilLibraryLog.LOG_ID_ESM_SERVICE_BROADCAST_RECEIVER_ON_RECEIVE_NULL_BUNDLE,
                            getTag());
                    return;
                }
                IBinder binder = bundle.getBinder(mComponentName.getClassName());

                if (binder != null) {
                    mIsConnected.set(false);
                    mHandler.uninitManager(mComponentName);
                    mIsConnected.set(mHandler.initManager(mComponentName, binder));
                } else {
                    MLog.w(UtilLibraryLog.FUNC_ID,
                            UtilLibraryLog.LOG_ID_ESM_SERVICE_BROADCAST_RECEIVER_ON_RECEIVE_NULL_BINDER,
                            getTag());
                }
            }
        };
        mContext.registerReceiver(
                mRestartReceiver,
                new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT),
                Const.ACCESS_MELCO_SERVICES, null);
    }

    private void unregisterBroadcastReceiver() {
        if (mRestartReceiver != null) {
            MLog.i(UtilLibraryLog.FUNC_ID,
                    UtilLibraryLog.LOG_ID_ESM_SERVICE_UNREGISTER_BROADCAST_RECEIVER,
                    getTag());
            mContext.unregisterReceiver(mRestartReceiver);
            mRestartReceiver = null;
        }
    }

    private void startScheduler() {
        mScheduler = (ScheduledThreadPoolExecutor) Executors.newScheduledThreadPool(1);
        try {
            mScheduler.scheduleAtFixedRate(mExecutor,
                    0, DB_CONTROL_CONNECTION_PERIOD_MILLI_SECONDS, TimeUnit.MILLISECONDS);
        } catch (RejectedExecutionException e) {
            final String cause = e.getCause() != null ? e.getCause().toString() : "Unknown cause";
            MLog.e(UtilLibraryLog.FUNC_ID,
                    UtilLibraryLog.LOG_ID_ESM_SERVICE_FAILED_TO_SCHEDULE_CONNECTION,
                    getTag() + ":" + cause);
        }
    }

    private void resetScheduler() {
        if (mScheduler != null) {
            try {
                mScheduler.shutdownNow();
            } catch (SecurityException e) {
            }
            mScheduler = null;
        }
    }

    private class RunnableImpl implements Runnable {
        @Override
        public void run() {
            if (mEsmSrvConnector.isConnectionValid() == false) {
                MLog.i(UtilLibraryLog.FUNC_ID,
                        UtilLibraryLog.LOG_ID_ESM_SERVICE_ESM_IS_NOT_CONNECTED,
                        getTag());
                return;
            }
            IBinder binder = null;
            try {
                binder = ExtSrvManager.getInstance().getService(mComponentName.getClassName());
            } catch (IllegalStateException e) {
                MLog.w(UtilLibraryLog.FUNC_ID,
                        UtilLibraryLog.LOG_ID_ESM_SERVICE_FAILED_TO_GET_SERVICE,
                        getTag() + ":" + e.toString());
                return;
            }
            if (binder == null) {
                // Most likely the service wasn't registered with ESM yet
                return;
            }

            mIsConnected.set(mHandler.initManager(mComponentName, binder));
            if (mIsConnected.get())
                resetScheduler();
        }
    }

    private String getTag() {
        return mLogTag + ":" + mComponentName.getClassName();
    }
}
