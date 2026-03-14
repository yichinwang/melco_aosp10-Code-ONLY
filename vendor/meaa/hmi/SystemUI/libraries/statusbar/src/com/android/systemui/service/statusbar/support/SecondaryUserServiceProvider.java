/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.support;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.os.UserHandle;

import com.mitsubishielectric.ahu.hmi.support.systemui.ISecondaryUserServiceProvider;
import com.mitsubishielectric.ahu.hmi.support.systemui.ISystemUserServiceCallback;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Created by Oleksandr Strelchuk (oleksandr.strelchuk@globallogic.com)
 *
 * This class allows other applications that are run on behalf of a secondary(non-system) user to
 * bind to the various system user services and interact with them in a multi-user system without
 * granting android.permission.INTERACT_ACROSS_USERS and android.permission.INTERACT_ACROSS_USERS_FULL
 * permissions.
 *
 * Clients use {@link SecondaryUserServiceProviderImpl#bindSystemUserService(ISystemUserServiceCallback,
 * ComponentName)} method to bind to the particular service.
 */
public final class SecondaryUserServiceProvider extends Service {
    private static final String TAG = SecondaryUserServiceProvider.class.getSimpleName();

    private SecondaryUserServiceProviderImpl mSecondaryUserServiceProvider;

    @Override
    public void onCreate() {
        super.onCreate();
        GLog.d(TAG, "Service started for user = " + UserHandle.myUserId());
        mSecondaryUserServiceProvider = new SecondaryUserServiceProviderImpl(this);
    }

    @Override
    public IBinder onBind(Intent intent) {
        GLog.d(TAG, "Service onBind for user = " + UserHandle.myUserId());
        return mSecondaryUserServiceProvider.asBinder();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        GLog.d(TAG, "Service is destroyed for user = " + UserHandle.myUserId());
        mSecondaryUserServiceProvider.onDestroyService();
    }

    private static class SecondaryUserServiceProviderImpl extends ISecondaryUserServiceProvider.Stub {
        private final Map<ComponentName, SystemUserServiceConnection> mSystemUserServiceMap = new HashMap<>();
        private final Handler mHandler;
        private final Context mContext;

        private SecondaryUserServiceProviderImpl(Context context) {
            mContext = context;
            mHandler = new Handler();
        }

        @Override
        public void bindSystemUserService(ISystemUserServiceCallback callback, ComponentName serviceName) {
            synchronized (mSystemUserServiceMap) {
                GLog.d(TAG, "boundSystemUserService = " + serviceName + " for user " + UserHandle.myUserId());
                final SystemUserServiceConnection systemUserServiceConnection = mSystemUserServiceMap.get(serviceName);
                if (systemUserServiceConnection == null) {
                    final SystemUserServiceConnection serviceConnection = new SystemUserServiceConnection(serviceName);
                    final boolean isBind = bind(serviceName, serviceConnection);
                    if (isBind) {
                        serviceConnection.getRemoteCallbackList().register(callback);
                        mSystemUserServiceMap.put(serviceName, serviceConnection);
                        rebindServiceWithTimeout(serviceConnection);
                    } else {
                        GLog.d(TAG, "service bind failed" + serviceName + " for user " + UserHandle.myUserId());
                    }
                } else {
                    systemUserServiceConnection.getRemoteCallbackList().register(callback);
                    final IBinder binder = systemUserServiceConnection.getBinder();
                    if (binder != null) {
                        try {
                            callback.onServiceUp(binder, serviceName);
                        }  catch (RemoteException e) {
                            GLog.w(TAG, "Unable to call onServiceUp callback");
                        }
                    } else {
                        if (!mHandler.hasMessages(ProviderHandler.MESSAGE_BIND_SERVICE, systemUserServiceConnection)) {
                            Message msg = mHandler.obtainMessage(ProviderHandler.MESSAGE_BIND_SERVICE);
                            msg.obj = systemUserServiceConnection;
                            mHandler.sendMessage(msg);
                        }
                    }
                }
            }
        }

        @Override
        public void unbindSystemUserService(ISystemUserServiceCallback callback) {
            synchronized (mSystemUserServiceMap) {
                for (SystemUserServiceConnection value : mSystemUserServiceMap.values()) {
                    value.getRemoteCallbackList().unregister(callback);
                }
            }
        }

        private void rebindServiceWithTimeout(ServiceConnection serviceConnection) {
            final Message msg = mHandler.obtainMessage(ProviderHandler.MESSAGE_BIND_SERVICE);
            msg.obj = serviceConnection;
            mHandler.sendMessageDelayed(msg, ProviderHandler.TIMEOUT_BIND_MS);
        }

        private boolean bind(ComponentName componentName, ServiceConnection serviceConnection) {
            final Intent intent = new Intent();
            intent.setComponent(componentName);
            return mContext.bindServiceAsUser(intent,
                    serviceConnection, Context.BIND_AUTO_CREATE, UserHandle.SYSTEM);
        }

        private void unbind(ServiceConnection serviceConnection) {
            mContext.unbindService(serviceConnection);
        }

        private void onDestroyService() {
            mHandler.removeCallbacksAndMessages(null);
            synchronized (mSystemUserServiceMap) {
                for (SystemUserServiceConnection connection : mSystemUserServiceMap.values()) {
                    unbind(connection);
                    connection.notifyServiceDown();
                }
            }
        }

        private interface ServiceConnectionConsumer {
            void accept(ISystemUserServiceCallback c, SystemUserServiceConnection susc) throws RemoteException;
        }

        private class ProviderHandler extends Handler {
            private static final int MESSAGE_BIND_SERVICE = 100;
            private static final int TIMEOUT_BIND_MS = 3000; //Maximum msec to wait for a bind

            @Override
            public void handleMessage(Message msg) {
                switch (msg.what) {
                    case MESSAGE_BIND_SERVICE:
                        final SystemUserServiceConnection susc = (SystemUserServiceConnection) msg.obj;
                        removeMessages(MESSAGE_BIND_SERVICE, susc);
                        final boolean isBind = bind(susc.getComponentName(), susc);
                        if (isBind) {
                            rebindServiceWithTimeout(susc);
                        }
                        break;
                }
            }
        }

        private class SystemUserServiceConnection implements ServiceConnection, IBinder.DeathRecipient {
            private IBinder mBinder;
            private final ComponentName mComponentName;
            private final RemoteCallbackList<ISystemUserServiceCallback>
                    mRemoteCallbackList = new RemoteCallbackList<>();

            private final ServiceConnectionConsumer mNotifyServiceUp = (c, susc) ->
                    c.onServiceUp(susc.getBinder(), susc.getComponentName());
            private final ServiceConnectionConsumer mNotifyServiceDown = (c, susc) ->
                    c.onServiceDown(susc.getComponentName());

            private SystemUserServiceConnection(ComponentName componentName) {
                mComponentName = componentName;
            }

            private IBinder getBinder() {
                return mBinder;
            }

            private void setBinder(IBinder binder) {
                mBinder = binder;
            }

            private ComponentName getComponentName() {
                return mComponentName;
            }

            private RemoteCallbackList<ISystemUserServiceCallback> getRemoteCallbackList() {
                return mRemoteCallbackList;
            }

            private void notifyServiceUp() {
                notifyAll(mNotifyServiceUp);
            }

            private void notifyServiceDown() {
                notifyAll(mNotifyServiceDown);
            }

            private void notifyAll(ServiceConnectionConsumer connectionConsumer) {
                final int n = mRemoteCallbackList.beginBroadcast();
                try {
                    for (int i = 0; i < n; i++) {
                        try {
                            connectionConsumer.accept(mRemoteCallbackList.getBroadcastItem(i), this);
                        } catch (RemoteException e) {
                            GLog.w(TAG, "Unable to call remote callback");
                        }
                    }
                } finally {
                    mRemoteCallbackList.finishBroadcast();
                }
            }

            @Override
            public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                GLog.d(TAG, "onServiceConnected service " + componentName + " user " +
                        UserHandle.myUserId());
                synchronized (mSystemUserServiceMap) {
                    mHandler.removeMessages(ProviderHandler.MESSAGE_BIND_SERVICE, this);
                    try {
                        iBinder.linkToDeath(this, 0);
                    } catch (RemoteException e) {
                        GLog.w(TAG, "Unable to linkToDeath");
                    }
                    setBinder(iBinder);
                    notifyServiceUp();
                }
            }

            @Override
            public void onServiceDisconnected(ComponentName componentName) {
                GLog.d(TAG, "onServiceDisconnected service " + componentName + " user " +
                        UserHandle.myUserId());
                if (mBinder == null) {
                    return;
                }
                try {
                    mBinder.unlinkToDeath(this, 0);
                } catch (NoSuchElementException e) {
                    GLog.w(TAG, "Unable to unlinkToDeath");
                }

                synchronized (mSystemUserServiceMap) {
                    setBinder(null);
                    notifyServiceDown();
                }
            }

            @Override
            public void onBindingDied(ComponentName className) {
                GLog.d(TAG, "onBindingDied service " + className + " user " +
                        UserHandle.myUserId());
                unbind(this);
                binderDied();
            }

            @Override
            public void binderDied() {
                GLog.d(TAG, "binderDied service " + mComponentName + " user " +
                        UserHandle.myUserId());
                onServiceDisconnected(mComponentName);
                rebindServiceWithTimeout(this);
            }
        }
    }
}
