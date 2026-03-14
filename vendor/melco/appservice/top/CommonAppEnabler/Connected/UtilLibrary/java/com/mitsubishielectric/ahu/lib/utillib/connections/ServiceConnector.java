/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.utillib.connections;

import android.annotation.NonNull;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

import java.lang.SecurityException;
import java.util.concurrent.atomic.AtomicBoolean;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;

public class ServiceConnector implements ServiceConnection, IServiceConnector {
    private final String mLogTag;
    private final IServiceConnectionHandler mHandler;
    private final Context mContext;
    private final Intent mBindingIntent;
    private final AtomicBoolean mIsConnected = new AtomicBoolean(false);

    public ServiceConnector(@NonNull Context context,
                            @NonNull String logTag,
                            @NonNull IServiceConnectionHandler handler,
                            @NonNull ComponentName componentName) {
        this(context, logTag, handler, initializeIntent(componentName));
    }

    /**
     * This constructor is used to specify a cusyom binding intent.
     * @param context
     * @param log tag
     * @param service connection handler
     * @param binding intent -  this intent must contain className and can contain custom action
     * of extras, for example.
     */
    public ServiceConnector(@NonNull Context context,
                            @NonNull String logTag,
                            @NonNull IServiceConnectionHandler handler,
                            @NonNull Intent bindingIntent) {
        UtilLibraryLog.initialize();
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_SERVICE_CONNECTOR_CTOR, logTag);
        mContext = context;
        mLogTag = logTag;
        mHandler = handler;

        mBindingIntent = new Intent(bindingIntent);
    }

    @Override
    public void connectToService() {
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_SERVICE_CONNECTOR_CONNECT_TO_SERVICE, getTag());
        try {
            if (!mContext.bindService(mBindingIntent, this, Context.BIND_AUTO_CREATE)) {
                // TODO: how to handle this case: reschedule request?
                MLog.e(UtilLibraryLog.FUNC_ID,
                        UtilLibraryLog.LOG_ID_SERVICE_CONNECTOR_FAILED_TO_BIND_SERVICE,
                        getTag());
            }
        } catch (SecurityException e) {
            mContext.unbindService(this);
        }
    }

    @Override
    public boolean isConnectionValid() {
        return mIsConnected.get();
    }

    @Override
    public void disconnectFromService() {
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_SERVICE_CONNECTOR_DISCONNECT_FROM_SERVICE, getTag());
        mIsConnected.set(false);
        mContext.unbindService(this);
    }

    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_SERVICE_CONNECTOR_ON_SERVICE_CONNECTED, getTag());
        mIsConnected.set(mHandler.initManager(componentName, iBinder));
    }

    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_SERVICE_CONNECTOR_ON_SERVICE_DISCONNECTED, getTag());
        mIsConnected.set(false);
        mHandler.uninitManager(componentName);
    }

    @Override
    public void onNullBinding(ComponentName componentName) {
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_SERVICE_CONNECTOR_ON_NULL_BINDING, getTag());
        mIsConnected.set(false);
        mHandler.uninitManager(componentName);
        mContext.unbindService(this);
    }

    @Override
    public void onBindingDied(ComponentName componentName) {
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_SERVICE_CONNECTOR_ON_BINDING_DIED, getTag());
        mIsConnected.set(false);
        mHandler.uninitManager(componentName);
        mContext.unbindService(this);
        connectToService();
    }

    private String getTag() {
        return mLogTag + ":" + mBindingIntent.getComponent().getClassName();
    }

    private static Intent initializeIntent(@NonNull ComponentName componentName) {
        Intent bindingIntent = new Intent();
        bindingIntent.setClassName(componentName.getPackageName(), componentName.getClassName());
        return bindingIntent;
    }
}
