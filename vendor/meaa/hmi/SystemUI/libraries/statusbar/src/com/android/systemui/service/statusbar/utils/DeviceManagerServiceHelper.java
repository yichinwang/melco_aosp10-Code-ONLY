/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.utils;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IHmiLastModeReadyListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager.ServiceStateChangedCallback;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;

/**
 * Created by Stepan Tarasenko (stepan.tarasenko@globallogic.com)
 */
public class DeviceManagerServiceHelper {
    public static final String DEVICE_MANAGER_SERVICE_SERVICE
            = "com.mitsubishielectric.ahu.appservice.devicemanagerservice.DeviceManagerService";
    private static final String DEVICE_MANAGER_SERVICE_PACKAGE
            = "com.mitsubishielectric.ahu.appservice.devicemanagerservice";
    private static final String TAG = DeviceManagerServiceHelper.class.getSimpleName();

    private Context mContext;

    private PlatformServicesManager mPlatformServicesManager;
    private ServiceStateChangedCallback mISMCallback;
    private IInfotainmentStateManagerService mIsmService;
    private Handler mHandler = new Handler();
    private IDeviceManagerService mDeviceManagerService;
    private final ServiceConnection mDeviceManagerServiceConnection = new ServiceConnection() {
        public void onServiceConnected(ComponentName className, IBinder service) {
            GLog.d(TAG, "Service has successfully connected ");
            mDeviceManagerService = IDeviceManagerService.Stub.asInterface(service);
        }

        public void onServiceDisconnected(ComponentName className) {
            GLog.d(TAG, "Service has unexpectedly disconnected");
            mDeviceManagerService = null;
        }

        @Override
        public void onBindingDied(ComponentName name) {
            GLog.d(TAG, "Service binding died.");
            subscribeDeviceManagerService();
        }
    };

    private DeviceManagerServiceHelper() {
    }

    public static DeviceManagerServiceHelper getInstance() {
        return LazyHolder.INSTANCE;
    }

    public void init(Context context) {
        GLog.d(TAG, "init()");
        mContext = context;
        subscribeISMService();
    }


    private void subscribeISMService() {
        mPlatformServicesManager = new PlatformServicesManager(mContext);
        mPlatformServicesManager.subscribeISMService(mISMCallback = binder -> {
            GLog.d(TAG, "subscribeISMService binder = " + binder);
            if (binder != null) {
                mIsmService = IInfotainmentStateManagerService.Stub.asInterface(binder);
                subscribeLastMode();
            }
        });
    }

    private void subscribeDeviceManagerService() {
        GLog.d(TAG, "Subscribing DeviceManager service. mContext: " + mContext);
        if (mContext != null) {
            Intent ismBindIntent = new Intent();
            ismBindIntent.setClassName(DEVICE_MANAGER_SERVICE_PACKAGE, DEVICE_MANAGER_SERVICE_SERVICE);
            boolean serviceStatus = mContext.bindService(ismBindIntent, mDeviceManagerServiceConnection,
                    Context.BIND_AUTO_CREATE);
            if (!serviceStatus) {
                GLog.d(TAG, "subscribeDeviceManager service status: " + serviceStatus);
            }
        }
    }

    private void subscribeLastMode() {
        if (mIsmService != null) {
            try {
                mIsmService.subscribeHmiLastModeReady(new IHmiLastModeReadyListener.Stub() {
                    @Override
                    public void notifyLastModeReady() {
                        GLog.d(TAG, "notifyLastModeReady()");
                        mHandler.post(() -> subscribeDeviceManagerService());
                    }
                });
            } catch (RemoteException e) {
                GLog.d(TAG, "Request to ISM failed");
            }
        } else {
            GLog.d(TAG, "mIsmService == null");
        }
    }

    public void showDeviceManagerNotAvailablePopup() {
        if (mDeviceManagerService != null) {
            try {
                mDeviceManagerService.showFunctionNotAvailablePopup(DeviceConstants.ModuleType.STATUS_BAR);
            } catch (RemoteException e) {
                GLog.d(TAG, "showDeviceManagerNotAvailablePopup() failed");
            }
        }
    }

    private static class LazyHolder {
        @SuppressLint("StaticFieldLeak")
        static final DeviceManagerServiceHelper INSTANCE = new DeviceManagerServiceHelper();
    }
}

