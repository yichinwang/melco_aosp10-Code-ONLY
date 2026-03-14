/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.thememanager;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.overlay.IMeaaThemeManagerService;

/**
 * <p>
 * Created by Oleksandr Strelchuk (oleksandr.strelchuk@globallogic.com)
 * </p>
 *
 * <p>
 * This class is used to establish a connection with {@link MeaaThemeManagerService} service.
 * Use {@link ThemeManagerServiceConnector#connect(Connection)} to retrieve the service.
 * </p>
 *
 * @see #connect(Connection)
 * @see #disconnect()
 * @see Connection
 */
public final class ThemeManagerServiceConnector {
    private static final String TAG = ThemeManagerServiceConnector.class.getSimpleName();
    private static final String OVERLAY_SERVICE_CLASS_NAME = "com.mitsubishielectric.ahu.hmi.overlay.OverlayService";
    private static final String HMI_PACKAGE = "com.mitsubishielectric.ahu.hmi";

    private MeaaThemeManagerService mMeaaThemeManager;
    private Context mContext;
    private Connection mConnection;
    private boolean mIsBounded;
    private boolean mIsConnected;

    private ThemeManagerServiceConnector() { }

    private static class InstanceHolder {
        static final ThemeManagerServiceConnector sInstance = new ThemeManagerServiceConnector();
    }

    /**
     * Retrieves instance of {@link ThemeManagerServiceConnector}.
     * @param context {@link Context}
     * @return instance of {@link ThemeManagerServiceConnector}.
     */
    public static ThemeManagerServiceConnector getInstance(Context context) {
        InstanceHolder.sInstance.mContext = context;
        InstanceHolder.sInstance.init();
        return InstanceHolder.sInstance;
    }

    private void init () {
        mMeaaThemeManager = new MeaaThemeManagerService(mContext);
        bindToService();
    }

    /**
     * Connects to the {@link MeaaThemeManagerService} and notifies when the
     * connection is established.
     *
     * @param connection {@link Connection}.
     */
    public void connect(Connection connection) {
        mConnection = connection;
        GLog.d(TAG, "establish connection " + connection);
        if (mIsBounded) {
            if (mIsConnected) {
                connection.onServiceConnected(mMeaaThemeManager);
            }
        } else {
            GLog.d(TAG, "bind to service with connection: " + connection);
            bindToService();
        }
    }

    /**
     * Disconnects from the service {@link MeaaThemeManagerService}. Usually,
     * it is called in Activity's OnDestroy() callback.
     */
    public void disconnect() {
        if (mIsBounded) {
            mContext.unbindService(mServiceConnection);
            mConnection = null;
            mIsBounded = false;
            mIsConnected = false;
        }
    }

    /**
     * Interface for monitoring the state of an {@link MeaaThemeManagerService} service.
     */
    public interface Connection {
        /**
         * Called when a connection to {@link MeaaThemeManagerService} service has been established.
         *
         * @param meaaThemeManager instance of {@link MeaaThemeManagerService}.
         */
        void onServiceConnected(MeaaThemeManagerService meaaThemeManager);

        /**
         * Called when a connection to the {@link MeaaThemeManagerService} service has been lost.
         * When connection to the service will remain active, you will receive a call
         * to {@link #onServiceConnected}.
         */
        void onServiceDisconnected();
    }

    private void notifyConnectionStateChanged(boolean isConnected) {
        if (mConnection != null) {
            if (isConnected) {
                mConnection.onServiceConnected(mMeaaThemeManager);
                return;
            }
            mConnection.onServiceDisconnected();
        }
    }

    private void bindToService() {
        final Intent intent = new Intent();
        intent.setClassName(HMI_PACKAGE, OVERLAY_SERVICE_CLASS_NAME);
        mContext.bindService(intent, mServiceConnection, Context.BIND_AUTO_CREATE);
        mIsBounded = true;
    }

    private final ServiceConnection mServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            final IMeaaThemeManagerService themeManagerService = IMeaaThemeManagerService
                    .Stub.asInterface(service);
            GLog.d(TAG, "onServiceConnected: " + themeManagerService);
            mMeaaThemeManager.setMeaaThemeService(themeManagerService);
            mIsConnected = true;
            notifyConnectionStateChanged(true);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            GLog.d(TAG, "onServiceDisconnected:");
            mMeaaThemeManager.setMeaaThemeService(null);
            mIsConnected = false;
            notifyConnectionStateChanged(false);
        }
    };
}
