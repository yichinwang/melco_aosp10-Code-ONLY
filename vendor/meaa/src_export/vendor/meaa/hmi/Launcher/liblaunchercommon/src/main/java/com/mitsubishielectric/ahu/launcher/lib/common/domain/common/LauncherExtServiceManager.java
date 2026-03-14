/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.common;

import android.annotation.SuppressLint;
import android.os.RemoteException;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.LauncherAudioManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerConnectionCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;

import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;


/**
 * Current manager is used to connect to ESM service and initialize particular services
 */
// TODO avoid using classes from the presentation layer
public final class LauncherExtServiceManager {
    private static final String TAG = LauncherExtServiceManager.class.getSimpleName();

    @SuppressLint("StaticFieldLeak")
    private static LauncherExtServiceManager sLauncherExtServiceManager;

    private IDeviceManagerService mDeviceManagerService;
    private IFeatureSetService mFeatureSetService;

    // todo move all the logic related to device connection to another class
    private DmConnectionListener mDmConnectionListener;
    /**
     * In case when {@link IDeviceManagerService#unregisterDeviceConnectionCallbacks} is called
     * from an activity, fragment, etc. it will lead to a memory leak even in case if
     * {@link IDeviceManagerService#registerDeviceConnectionCallbacks} was not called. So we
     * can't register callbacks directly in the service.
     */
    private IDeviceManagerConnectionCallbacks.Stub mInternalDeviceManagerCallback;
    private IDeviceManagerConnectionCallbacks.Stub mDeviceManagerCallback;

    private LauncherExtServiceManager() {
    }

    public void init(PlatformServicesManager platformServicesManager) {
        String logString = String.format(Locale.US, "init(%s); this = %s"
                , platformServicesManager, this);
        GLog.d(TAG, logString);

        platformServicesManager.subscribeFeatureSetService((binder) -> {
            GLog.w(TAG, "subscribeFeatureSetService() binder = " + binder);
            if (binder != null) {
                mFeatureSetService = IFeatureSetService.Stub.asInterface(binder);
            }
        });
        platformServicesManager.subscribeDeviceManager(binder -> {
            GLog.w(TAG, "subscribeDeviceManager() binder = " + binder);
            if (binder != null) {
                mDeviceManagerService = IDeviceManagerService.Stub.asInterface(binder);
                if (mDmConnectionListener != null) {
                    mDmConnectionListener.onConnect(mDeviceManagerService);
                }
            }
        });
        platformServicesManager.subscribeAudioManager(binder -> {
            GLog.w(TAG, "subscribeAudioManager() binder = " + binder);
            if (binder != null) {
                AudioModeManager.setBinder(binder);
                LauncherAudioManager.getInstance().init(AudioModeManager.getInstance());
            }
        });
        platformServicesManager.subscribeVehicleConfigService(binder -> {
            GLog.w(TAG, "subscribeVehicleConfigService() binder = " + binder);
            if (binder == null) {
                return;
            }
            VehicleConfigManager.setReaderBinder(binder);
        });
        subscribeSystemSettingService(platformServicesManager);
    }

    /**
     * Make sure that init() is called to pass the Context reference.
     */
    @NonNull
    public static synchronized LauncherExtServiceManager getInstance() {
        if (sLauncherExtServiceManager == null) {
            GLog.d(TAG, "Instance created");
            sLauncherExtServiceManager = new LauncherExtServiceManager();
        }
        return sLauncherExtServiceManager;
    }

    public final IFeatureSetService getFeatureSetService() {
        return mFeatureSetService;
    }

    public interface DmConnectionListener {
        void onConnect(@NonNull IDeviceManagerService dm);
    }

    public void subscribeOnDmConnect(@NonNull DmConnectionListener listener) {
        mDmConnectionListener = listener;
        if (mDeviceManagerService != null) {
            mDmConnectionListener.onConnect(mDeviceManagerService);
        }
    }

    public void unsubscribeOnDmConnect() {
        mDmConnectionListener = null;
    }

    /**
     * A client must invoke {@link #unsubscribeDeviceConnectionListener()} when updates are no
     * longer required.
     *
     * @param callback is called every time the profile status is changed.
     */
    public void subscribeDeviceConnectionListener(IDeviceManagerConnectionCallbacks.Stub callback) {
        // need to unsubscribe to dispatch the last update to the new callback
        unsubscribeDeviceConnectionListener();
        mDeviceManagerCallback = callback;
        mInternalDeviceManagerCallback = new IDeviceManagerConnectionCallbacks.Stub() {
            @Override
            public void notifyProfileStatusChanged(String deviceId, int profileType,
                                                   int profileStatus) throws RemoteException {
                if (mDeviceManagerCallback != null) {
                    mDeviceManagerCallback.notifyProfileStatusChanged(deviceId, profileType,
                            profileStatus);
                }
            }
        };

        try {
            if (mDeviceManagerService != null) {
                mDeviceManagerService
                        .registerDeviceConnectionCallbacks(mInternalDeviceManagerCallback);
            }
        } catch (RemoteException e) {
            GLog.w(TAG, "An error occurred while registering device connection callback.");
        }
    }

    public void unsubscribeDeviceConnectionListener() {
        mDeviceManagerCallback = null;
        try {
            if (mDeviceManagerService != null) {
                mDeviceManagerService.unregisterDeviceConnectionCallbacks(
                        mInternalDeviceManagerCallback);
                mInternalDeviceManagerCallback = null;
            }
        } catch (RemoteException e) {
            GLog.w(TAG, "An error occurred while unregistering device connection callback.");
        }
    }

    private void subscribeSystemSettingService(PlatformServicesManager platformServicesManager) {
        GLog.d(TAG, "subscribeSystemSettingsService()");
        platformServicesManager.subscribeSystemSettingsService(binder -> {
            GLog.d(TAG, "subscribeSystemSettingsService() binder = " + binder);
            if (binder == null) {
                return;
            }
            ISystemSettingServiceInterface systemSettingServiceInterface
                    = ISystemSettingServiceInterface.Stub.asInterface(binder);
            try {
                int touchBeepStatus = systemSettingServiceInterface.getStatus(
                        SysInterfaceConstant.Kind.TOUCH_SCREEN_BEEP);
                LauncherAudioManager.getInstance().setTouchBeepEnabled(touchBeepStatus == 1);
                GLog.d(TAG, "readSettings TOUCH_SCREEN_BEEP = " + touchBeepStatus);
            } catch (RemoteException e) {
                GLog.w(TAG, "readSettings error = " + e.getLocalizedMessage());
            }
            try {
                systemSettingServiceInterface.subscribe(new ISystemSettingServiceListener.Stub() {
                    @Override
                    public void notifyStatus(int kind, int value) {
                        if (kind == SysInterfaceConstant.Kind.TOUCH_SCREEN_BEEP) {
                            GLog.d(TAG, "TOUCH_SCREEN_BEEP, value=" + value);
                            LauncherAudioManager.getInstance().setTouchBeepEnabled(value == 1);
                        }
                    }
                });
                } catch (RemoteException e) {
                    GLog.w(TAG, "Failed to register System Setting Service callback");
                }
        });
    }
}
