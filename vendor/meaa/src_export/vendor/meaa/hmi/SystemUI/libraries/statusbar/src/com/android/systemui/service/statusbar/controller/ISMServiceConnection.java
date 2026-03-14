/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.controller;

import android.content.Context;
import android.os.RemoteException;

import com.android.systemui.SysUiServiceProvider;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener;

/**
 * Created by Veronika Antonenko (veronika.antonenko@globallogic.com)
 */

public class ISMServiceConnection {

    private static final String TAG = ISMServiceConnection.class.getSimpleName();

    private PlatformServicesManager mPlatformServicesManager;
    private PlatformServicesManager.ServiceStateChangedCallback mServiceStateChangedCallback;
    private IInfotainmentStateManagerService mIsmService;
    private ISystemUiWindowsListener mSystemUiWindowsListener;
    private boolean mIsScreenVisible = true;
    private boolean mIsDestroyed;
    private ScreenStateListener mScreenStateListener;

    public ISMServiceConnection(Context context) {
        mPlatformServicesManager = SysUiServiceProvider.getComponent(context, PlatformServicesManager.class);
        mServiceStateChangedCallback = binder -> {
            GLog.d(TAG, "subscribeInfotainmentStateManagerService binder = " + binder);
            if (mIsDestroyed) {
                GLog.d(TAG, "ISMServiceConnection has been destroyed");
                return;
            }
            if (binder != null && mPlatformServicesManager != null) {
                mIsmService = IInfotainmentStateManagerService.Stub.asInterface(binder);
                GLog.d(TAG, "onServiceStateChanged: ISM Service connected");
                initSystemUIWindowsListener();
                if (mSystemUiWindowsListener != null) {
                    subscribeSystemUIWindowsListener();
                }
            }
        };
        mPlatformServicesManager.subscribeISMService(mServiceStateChangedCallback);
    }

    public void setScreenStateListener(ScreenStateListener screenStateListener) {
        mScreenStateListener = screenStateListener;
    }

    private void subscribeSystemUIWindowsListener() {
        GLog.d(TAG, "subscribeSystemUIWindowsListener: ");
        try {
            mIsmService.subscribeSystemUiWindowsManager(mSystemUiWindowsListener);
        } catch (RemoteException e) {
            GLog.w(TAG, "onServiceStateChanged: Request to ISM failed");
        }
    }

    private void initSystemUIWindowsListener() {
        mSystemUiWindowsListener = new ISystemUiWindowsListener.Stub() {
            private static final long UNDEFINED = 0;
            private long mPreviousResult = UNDEFINED;

            @Override
            public void showHmi(long systemUIWindows) {
                if (isBlackScreen(systemUIWindows) || isScreenOff(systemUIWindows)) {
                    mIsScreenVisible = false;
                    updateScreenState();
                    GLog.d(TAG, "showHmi: screen off enabled");
                } else if(isBlackScreen(mPreviousResult) || isScreenOff(mPreviousResult)) {
                    mIsScreenVisible = true;
                    updateScreenState();
                    GLog.d(TAG, "showHmi: screen off disabled");
                }
                mPreviousResult = systemUIWindows;
            }

            private boolean isScreenOff(long systemUIWindows) {
                return ((systemUIWindows & SCREEN_OFF) != 0);
            }

            private boolean isBlackScreen(long systemUIWindows) {
                return ((systemUIWindows & BLACK_SCREEN) != 0);
            }
        };
    }

    public boolean isScreenVisible() {
        return mIsScreenVisible;
    }

    public void destroy() {
        mIsDestroyed = true;
        mScreenStateListener = null;
        if (mPlatformServicesManager != null) {
            GLog.d(TAG, "destroy");
            mPlatformServicesManager.unsubscribe(mServiceStateChangedCallback);
            mPlatformServicesManager = null;
        }
        unsubscribeSystemUIWindowsListener();
    }

    private void unsubscribeSystemUIWindowsListener() {
        GLog.d(TAG, "unsubscribeSystemUIWindowsListener: ");
        if (mIsmService != null) {
            try {
                mIsmService.unsubscribeSystemUiWindowsManager(mSystemUiWindowsListener);
            } catch (RemoteException exception) {
                GLog.w(TAG, "unsubscribeSystemUIWindowsListener: ERROR");
            }
            mSystemUiWindowsListener = null;
            mIsmService = null;
        }
    }

    private void updateScreenState() {
        if (mScreenStateListener != null) {
            mScreenStateListener.updateScreenState(mIsScreenVisible);
        }
    }

    public interface ScreenStateListener {
        void updateScreenState(boolean isVisible);
    }
}
