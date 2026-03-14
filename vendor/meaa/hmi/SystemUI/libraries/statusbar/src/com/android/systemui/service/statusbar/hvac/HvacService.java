/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.hvac;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.IBinder;
import android.os.RemoteException;

import com.android.systemui.SysUiServiceProvider;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.IHvacCallback;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.IHvacInterface;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.HvacData;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.HvacUpdateData;
import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.EXTRA_TOP_TASK_PACKAGE;
import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.TOP_TASK_CHANGED_ACTION;

/**
 * Created by sergii.muzychuk@globallogic.com on 10.06.20.
 */
public class HvacService extends Service {

    private static final String TAG = HvacService.class.getSimpleName();
    private static final String PACKAGE_NAME_NORMAL_RVC = "com.mitsubishielectric.ahu.app.normalrvc";

    private HvacService.HvacStub mBinder;
    private IInfotainmentStateManagerService mIsmService;
    private ISystemUiWindowsListener mSystemUiWindowsListener;
    private PlatformServicesManager.ServiceStateChangedCallback mServiceStateChangedCallback;
    private PlatformServicesManager mPlatformServicesManager;

    private String mForegroundAppPackage;
    private final BroadcastReceiver mForegroundAppPackageBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && intent.getExtras() != null) {
                mForegroundAppPackage = intent.getStringExtra(EXTRA_TOP_TASK_PACKAGE);
                GLog.d(TAG, "Foreground app: " + mForegroundAppPackage);

                if (PACKAGE_NAME_NORMAL_RVC.equals(mForegroundAppPackage) && mBinder != null) {
                    GLog.d(TAG, "RVC started, closing HVAC popup");
                    mBinder.closePopup();
                }
            }
        }
    };

    @Override
    public void onCreate() {
        GLog.d(TAG, "onCreate: ");
        super.onCreate();
        mBinder = new HvacService.HvacStub();
        initPlatformServiceManager();
        initSystemUIWindowsListener();
        initServicesStateChanged();
        subscribeServiceStateChange();

        registerReceiver(
                mForegroundAppPackageBroadcastReceiver, new IntentFilter(TOP_TASK_CHANGED_ACTION));
    }

    private void initPlatformServiceManager() {
        mPlatformServicesManager = SysUiServiceProvider.getComponent(this, PlatformServicesManager.class);
        if (mPlatformServicesManager == null) {
            mPlatformServicesManager = new PlatformServicesManager(this);
        }
    }

    private void subscribeServiceStateChange() {
        GLog.d(TAG, "subscribeServiceStateChange: ");
        mPlatformServicesManager.subscribeISMService(mServiceStateChangedCallback);
    }

    private void unsubscribeServiceStateChanged() {
        GLog.d(TAG, "unsubscribeServiceStateChanged: ");
        mPlatformServicesManager.unsubscribe(mServiceStateChangedCallback);
    }

    private void initSystemUIWindowsListener() {
        mSystemUiWindowsListener = new ISystemUiWindowsListener.Stub() {
            private static final long UNDEFINED = 0;
            private long mPreviousResult = UNDEFINED;

            @Override
            public void showHmi(long systemUIWindows) {
                GLog.d(TAG, "showHmi: ");
                if (isBlackScreen(systemUIWindows) || isScreenOff(systemUIWindows)) {
                    GLog.d(TAG, "showHmi: close pop up screen off enable");
                    mBinder.closePopup();
                } else if(isBlackScreen(mPreviousResult) || isScreenOff(mPreviousResult)) {
                    GLog.d(TAG, "showHmi: close pop up screen off disable");
                    mBinder.closePopup();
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

    private void initServicesStateChanged() {
        mServiceStateChangedCallback = binder -> {
            if (binder != null) {
                mIsmService = IInfotainmentStateManagerService.Stub.asInterface(binder);
                GLog.d(TAG, "onServiceStateChanged: ISM Service connected");
                subscribeSystemUIWindowsListener();
            } else {
                mIsmService = null;
                GLog.w(TAG, "onServiceStateChanged: ISM Service disconnected");
            }
        };
    }

    @Override
    public IBinder onBind(Intent intent) {
        GLog.d(TAG, "onBind: " + intent);
        return mBinder;
    }

    @Override
    public void onDestroy() {
        GLog.d(TAG, "onDestroy: ");
        unsubscribeSystemUIWindowsListener();
        unsubscribeServiceStateChanged();
        unregisterReceiver(mForegroundAppPackageBroadcastReceiver);
        super.onDestroy();
    }

    private void subscribeSystemUIWindowsListener() {
        GLog.d(TAG, "subscribeSystemUIWindowsListener: ");
        try {
            mIsmService.subscribeSystemUiWindowsManager(mSystemUiWindowsListener);
        } catch (RemoteException e) {
            GLog.w(TAG, "onServiceStateChanged: Request to ISM failed");
        }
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

    final class HvacStub extends IHvacInterface.Stub {

        private final HvacDialogManager mHvacDialogManager;
        HvacStub() {
            mHvacDialogManager = HvacDialogManager.getInstance();
            mHvacDialogManager.init(getApplicationContext());
        }

        @Override
        public void registerCallback(IHvacCallback callback) throws RemoteException {
            GLog.d(TAG, "registerCallback: callback");
            mHvacDialogManager.addCallback(callback);
        }

        @Override
        public void unregisterCallback(IHvacCallback callback) throws RemoteException {
            GLog.d(TAG, "unregisterCallback: callback");
            mHvacDialogManager.removeCallback(callback);
        }

        @Override
        public void closePopup() {
            GLog.d(TAG, "closePopup: ");
            mHvacDialogManager.dismiss();
        }

        @Override
        public void showPopup(HvacData hvacData){
            GLog.d(TAG, "showPopup: ");
            if (PACKAGE_NAME_NORMAL_RVC.equals(mForegroundAppPackage)) {
                GLog.d(TAG, "showPopup(): Not showing since Normal_RVC is currently running on top");
            } else {
                GLog.d(TAG, "showPopup(): showing");
                mHvacDialogManager.showPopup(hvacData);
            }
        }

        @Override
        public void updatePopup(HvacUpdateData hvacUpdateData){
            GLog.d(TAG, "updateDynamicPopup: ");
            mHvacDialogManager.updatePopup(hvacUpdateData);
        }

        public void setPosition(int x, int y) {
            GLog.d(TAG, "setPosition: x:" + x + "; y:" + y);
            mHvacDialogManager.setPosition(x, y);
        }
    }
}
