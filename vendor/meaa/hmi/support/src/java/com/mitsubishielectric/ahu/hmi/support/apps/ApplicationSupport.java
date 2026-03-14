/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.apps;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.os.UserHandle;

import com.mitsubishielectric.ahu.hmi.common.utils.Logger;
import com.mitsubishielectric.ahu.hmi.support.common.OnCallFailureListener;
import com.mitsubishielectric.ahu.hmi.support.common.SLog;
import com.mitsubishielectric.ahu.hmi.support.common.SupportMethod;
import com.mitsubishielectric.ahu.hmi.support.systemui.ISecondaryUserServiceProvider;
import com.mitsubishielectric.ahu.hmi.support.systemui.ISystemUserServiceCallback;

import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import static com.mitsubishielectric.ahu.hmi.support.apps.Constants.APPDRAWER_SERVICE_CLASS_NAME;
import static com.mitsubishielectric.ahu.hmi.support.apps.Constants.APP_DRAWER_SERVICE_PACKAGE;
import static com.mitsubishielectric.ahu.hmi.support.apps.Constants.BITMAP_MAX_SIZE_BYTES;
import static com.mitsubishielectric.ahu.hmi.support.apps.Constants.SECONDARY_USER_SERVICE_CLASS_NAME;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public final class ApplicationSupport {

    /**
     * Indicates an application was started by AppDrawer. Used in Intent extras.
     */
    public static final String STARTED_FROM_APP_DRAWER = Constants.APP_DRAWER_MARKER;
    public static final String PACKAGE_SETTINGS = "com.mitsubishielectric.ahu.app.appdrawer.stub.content_settings";
    public static final String PACKAGE_TRIP = "com.mitsubishielectric.ahu.app.appdrawer.stub.trip";
    public static final String PACKAGE_VEHICLE_CONTROLS = "com.mitsubishielectric.ahu.app.appdrawer.stub.vehicle_controls";
    public static final String PACKAGE_NOTIFICATION_CENTER = "com.mitsubishielectric.ahu.app.appdrawer.stub.stored_notifications";
    public static final String PACKAGE_DEVICE_MANAGER = "com.mitsubishielectric.ahu.app.appdrawer.stub.device_manager";
    public static final String PACKAGE_AM_RADIO = "com.mitsubishielectric.ahu.app.appdrawer.stub.am_radio";
    public static final String PACKAGE_FM_RADIO = "com.mitsubishielectric.ahu.app.appdrawer.stub.fm_radio";
    public static final String PACKAGE_BLUETOOTH = "com.mitsubishielectric.ahu.app.appdrawer.stub.bluetooth";
    public static final String PACKAGE_USB_1 = "com.mitsubishielectric.ahu.app.appdrawer.stub.usb_1";
    public static final String PACKAGE_USB_2 = "com.mitsubishielectric.ahu.app.appdrawer.stub.usb_2";
    public static final String PACKAGE_AUX = "com.mitsubishielectric.ahu.app.appdrawer.stub.auxilary_cable";
    public static final String PACKAGE_DAB = "com.mitsubishielectric.ahu.app.appdrawer.stub.dab";
    public static final String PACKAGE_SIRIUS = "com.mitsubishielectric.ahu.app.appdrawer.stub.sirius";
    public static final String PACKAGE_AUDIO_SETTINGS = "com.mitsubishielectric.ahu.app.appdrawer.stub.audio_settings";
    public static final String PACKAGE_CAMERA_BACKUPCAM = "com.mitsubishielectric.ahu.app.appdrawer.stub.backup_cam";
    public static final String PACKAGE_CAMERA_SURROUND = "com.mitsubishielectric.ahu.app.appdrawer.stub.surround_camera";
    public static final String PACKAGE_CAMERA_FORWARD = "com.mitsubishielectric.ahu.app.appdrawer.stub.forward_cam";
    public static final String PACKAGE_CAMERA_AUX_1 = "com.mitsubishielectric.ahu.app.appdrawer.stub.aux_camera_1";
    public static final String PACKAGE_CAMERA_AUX_2 = "com.mitsubishielectric.ahu.app.appdrawer.stub.aux_camera_2";
    public static final String PACKAGE_CAMERA_CARGO = "com.mitsubishielectric.ahu.app.appdrawer.stub.cargo_cam";
    public static final String PACKAGE_CAMERA_TRAILER_SURROUND = "com.mitsubishielectric.ahu.app.appdrawer.stub.trailer_surround_camera";
    public static final String PACKAGE_CAMERA_TRG = "com.mitsubishielectric.ahu.app.appdrawer.stub.trg_camera";
    public static final String PACKAGE_ANDROID_AUTO = "com.mitsubishielectric.ahu.app.appdrawer.stub.android_auto";
    public static final String PACKAGE_APPLE_CARPLAY = "com.mitsubishielectric.ahu.app.appdrawer.stub.apple_carplay";
    public static final String PACKAGE_TIRE_FILL_ALERT = "com.mitsubishielectric.ahu.app.appdrawer.stub.select_tire_fill_alert";
    public static final String PACKAGE_DRIVER_HEATED_SEAT = "com.mitsubishielectric.ahu.app.appdrawer.stub.toggle.driver_heated_seat";
    public static final String PACKAGE_DRIVER_VENTED_SEAT = "com.mitsubishielectric.ahu.app.appdrawer.stub.toggle.driver_vented_seat";
    public static final String PACKAGE_PASSENGER_HEATED_SEAT = "com.mitsubishielectric.ahu.app.appdrawer.stub.toggle.psgr_heat";
    public static final String PACKAGE_PASSENGER_VENTED_SEAT = "com.mitsubishielectric.ahu.app.appdrawer.stub.toggle.psgr_vent";
    public static final String PACKAGE_HEATED_STEERING_WHEEL = "com.mitsubishielectric.ahu.app.appdrawer.stub.toggle.heated_wheel";
    public static final String PACKAGE_AA_MEDIA = "com.mitsubishielectric.ahu.app.appdrawer.stub.android_auto_media";
    public static final String PACKAGE_CP_MEDIA = "com.mitsubishielectric.ahu.app.appdrawer.stub.apple_carplay_media";

    private static final String TAG = ApplicationSupport.class.getSimpleName();

    private IAppDrawerService mService;
    private ISecondaryUserServiceProvider mSecondaryUserServiceProvider;
    private Context mContext;
    private Handler mHandler;
    private final Set<OnInitializedListener> mOnInitializedListeners =
            Collections.synchronizedSet(new HashSet<>());
    private final Set<OnCallFailureListener> mOnCallFailureListeners =
            Collections.synchronizedSet(new HashSet<>());

    private ApplicationSupport() {
    }

    private ServiceConnection mConnection;

    private static String sCallingAppName;

    public static void init(Context context) {
        String packageName = context.getApplicationInfo().packageName;
        int lastSegmentIndexStart = packageName.lastIndexOf(".") + 1;
        sCallingAppName = packageName.substring(lastSegmentIndexStart);
        InstanceHolder.sInstance.mContext = context;
        InstanceHolder.sInstance.init();
    }

    public static void init(Context context, OnCallFailureListener onCallFailureListener) {
        init(context);
        InstanceHolder.sInstance.addOnCallFailureListener(onCallFailureListener);
    }

    public static void getInstance(OnInitializedListener onReady) {
        ApplicationSupport applicationSupport = InstanceHolder.sInstance;
        if (applicationSupport.mContext == null) {
            throw new IllegalStateException("init() must be called first!");
        }
        applicationSupport.mHandler.post(() -> {
            applicationSupport.mOnInitializedListeners.add(onReady);
            if (applicationSupport.mService != null) {
                onReady.onReady(applicationSupport);
            }
        });
    }

    /**
     * Removes OnInitializedListener from the Set of listeners
     *
     * @param onInitializedListener - callback interface
     */
    public void unregisterOnInitializedListener(OnInitializedListener onInitializedListener) {
        mOnInitializedListeners.remove(onInitializedListener);
    }

    private void init() {
        SLog.initLogdog(Logger.MEAA_APP_HMI_FUNCTION_ID);
        SLog.d(TAG, sCallingAppName + " init");

        mHandler = new Handler(Looper.getMainLooper());
        mConnection = new ServiceConnection() {
            public void onServiceConnected(ComponentName className, IBinder service) {
                SLog.i(TAG, "onServiceConnected: " + className);
                if (className.getClassName().equals(APPDRAWER_SERVICE_CLASS_NAME)) {
                    serviceReady(service);
                } else if (className.getClassName().equals(SECONDARY_USER_SERVICE_CLASS_NAME)) {
                    mSecondaryUserServiceProvider =
                            ISecondaryUserServiceProvider.Stub.asInterface(service);
                    retrieveSystemUserBarsService();
                } else {
                    //no-op, required by SonarCuber
                }
            }

            public void onServiceDisconnected(ComponentName className) {
                SLog.i(TAG, "onServiceDisconnected: " + className);
                mService = null;
                notifyIsInitialized(null);
            }
        };
        final String serviceName;
        //Always create service
        final int flags = Context.BIND_AUTO_CREATE;
        Intent intent = new Intent();
        if (UserHandle.myUserId() == UserHandle.SYSTEM.getIdentifier()) {
            serviceName = APPDRAWER_SERVICE_CLASS_NAME;
            intent.setClassName(APP_DRAWER_SERVICE_PACKAGE, serviceName);
        } else {
            serviceName = SECONDARY_USER_SERVICE_CLASS_NAME;
            intent.setComponent(new ComponentName(APP_DRAWER_SERVICE_PACKAGE, serviceName));
        }
        mContext.bindService(intent, mConnection, flags);
    }

    public void addOnCallFailureListener(OnCallFailureListener onCallFailureListener) {
        mOnCallFailureListeners.add(onCallFailureListener);
    }

    public void removeOnCallFailureListener(OnCallFailureListener onCallFailureListener) {
        mOnCallFailureListeners.remove(onCallFailureListener);
    }

    private void retrieveSystemUserBarsService() {
        final ISystemUserServiceCallback serviceCallBack = new ISystemUserServiceCallback.Stub() {
            @Override
            public void onServiceUp(IBinder service, ComponentName serviceName) {
                SLog.d(TAG, "Get Service " + serviceName + " for user " + UserHandle.myUserId());
                serviceReady(service);
            }

            @Override
            public void onServiceDown(ComponentName serviceName) {
                mConnection.onServiceDisconnected(serviceName);
            }
        };
        try {
            mSecondaryUserServiceProvider.bindSystemUserService(serviceCallBack,
                    new ComponentName(APP_DRAWER_SERVICE_PACKAGE, APPDRAWER_SERVICE_CLASS_NAME));
        } catch (RemoteException e) {
            SLog.w(TAG, "Can't get service:" + APPDRAWER_SERVICE_CLASS_NAME);
        }
    }

    private void serviceReady(IBinder service) {
        mService = IAppDrawerService.Stub.asInterface(service);
        notifyIsInitialized(InstanceHolder.sInstance);
    }

    private void notifyIsInitialized(ApplicationSupport applicationSupport) {
        synchronized (mOnInitializedListeners) {
            for (ApplicationSupport.OnInitializedListener w : mOnInitializedListeners) {
                w.onReady(applicationSupport);
            }
        }
    }

    /**
     * Enables/disables apps by TBMService to send broadcast
     * each time disabled app is pushed during E/A call.
     * {@link SupportMethod} id = {@link SupportMethod#APPLICATION_SET_APPLICATION_ENABLED_BY_TBM_WITH_CODE}
     *
     * @param enableCode - is not equal zero, if apps should be disabled;
     *                   will be returned in broadcast intent extras, if app disabled by TBMService
     *                   is pushed.
     * @return success of the operation
     */
    public boolean setApplicationEnabledByTBMWithCode(int enableCode) {
        SLog.d(TAG, "setApplicationEnabledByTBMWithCode: " + enableCode);
        try {
            if (mService != null) {
                mService.setApplicationEnabledByTBMWithCode(enableCode);
                return true;
            }
        } catch (Exception e) {
            SLog.d(TAG, e.getLocalizedMessage());
        }

        notifyOnCallFailureListeners(
                SupportMethod.APPLICATION_SET_APPLICATION_ENABLED_BY_TBM_WITH_CODE);
        return false;
    }

    /**
     * Hides/shows the application in AppDrawer
     * {@link SupportMethod} id = {@link SupportMethod#APPLICATION_SET_APPLICATION_AVAILABLE}
     *
     * @param packageName - applications package name
     * @return success of the operation
     */
    public boolean setApplicationAvailable(String packageName, boolean isAvailable) {
        String logString = String.format(Locale.US, "%s: setApplicationAvailable(%s, %b) ",
                sCallingAppName, packageName, isAvailable);
        SLog.d(TAG, logString);
        try {
            if (mService != null) {
                return mService.setApplicationAvailable(packageName, isAvailable);
            }
        } catch (Exception e) {
            SLog.d(TAG, e.getLocalizedMessage());
        }

        notifyOnCallFailureListeners(SupportMethod.APPLICATION_SET_APPLICATION_AVAILABLE);
        return false;
    }

    /**
     * Enables/Disables the application in AppDrawer
     * {@link SupportMethod} id = {@link SupportMethod#APPLICATION_SET_APPLICATION_ENABLED}
     *
     * @param packageName - applications package name
     * @return success of the operation
     */
    public boolean setApplicationEnabled(String packageName, boolean isEnabled) {
        String logString = String.format(Locale.US, "%s: setApplicationEnabled(%s, %b) ",
                sCallingAppName, packageName, isEnabled);
        SLog.d(TAG, logString);
        try {
            if (mService != null) {
                return mService.setApplicationEnabled(packageName, isEnabled);
            }
        } catch (Exception e) {
            SLog.d(TAG, e.getLocalizedMessage());
        }

        notifyOnCallFailureListeners(SupportMethod.APPLICATION_SET_APPLICATION_ENABLED);
        return false;
    }

    /**
     * Asynchronously Enables/Disables the application in AppDrawer
     * {@link SupportMethod} id = {@link SupportMethod#APPLICATION_SET_APPLICATION_ENABLED}
     *
     * @param packageName - applications package name
     * @return success of the operation
     */
    public boolean setApplicationEnabledAsync(String packageName, boolean isEnabled) {
        String logString = String.format(Locale.US, "%s: setApplicationEnabledAsync(%s, %b) ",
                sCallingAppName, packageName, isEnabled);
        SLog.d(TAG, logString);
        try {
            if (mService != null) {
                mService.setApplicationEnabledAsync(packageName, isEnabled);
                return true;
            }
        } catch (Exception e) {
            SLog.d(TAG, e.getLocalizedMessage());
        }

        notifyOnCallFailureListeners(SupportMethod.APPLICATION_SET_APPLICATION_ENABLED);
        return false;
    }


    /**
     * Enables/Disables the shortcut handled by AppDrawer
     * @param packageName - applications package name
     * {@link SupportMethod} id = {@link SupportMethod#APPLICATION_SET_PROJECTION_SHORTCUT_ENABLED}
     *
     * АА - {@value #PACKAGE_ANDROID_AUTO}
     * CP - {@value #PACKAGE_APPLE_CARPLAY}
     *
     * @return success of the operation
     */
    public boolean setProjectionShortcutEnabled(String packageName, boolean isEnabled) {
        String logString = String.format(Locale.US, "%s: setProjectionShortcutEnabled(%s, %b) ",
                sCallingAppName, packageName, isEnabled);
        SLog.d(TAG, logString);
        try {
            if (mService != null) {
                return mService.setProjectionShortcutEnabled(packageName, isEnabled);
            }
        } catch (Exception e) {
            SLog.d(TAG, e.getLocalizedMessage());
        }

        notifyOnCallFailureListeners(SupportMethod.APPLICATION_SET_PROJECTION_SHORTCUT_ENABLED);
        return false;
    }

    /**
     * Updates an application icon by provided packageName
     * Note: If there are several features by the same package - all of the feature icons will be
     * updated
     * {@link SupportMethod} id = {@link SupportMethod#APPLICATION_UPDATE_APPLICATION_ICON_BY_PACKAGE_NAME_BITMAP}
     *
     * @param packageName - package to update
     * @param iconBitmap  - new Bitmap icon
     * @return number of affected applications
     */
    public int updateApplicationIconByPackageName(String packageName, Bitmap iconBitmap) {
        String logString = String.format(Locale.US, "%s: updateApplicationIconByPackageName(%s) Bitmap",
                sCallingAppName, packageName);
        SLog.d(TAG, logString);
        int result = 0;
        if (packageName == null || packageName.isEmpty()) {
            return result;
        }
        if (iconBitmap != null) {
            final int sizeInBytes = iconBitmap.getAllocationByteCount();
            if (sizeInBytes > BITMAP_MAX_SIZE_BYTES) {
                throw new IllegalArgumentException("Bitmap is too large. " +
                        "Bitmap's size must be no more than one megabyte!");
            }
        }
        try {
            if (mService != null) {
                result = mService.updateApplicationIconWithBitmapByPackageName(packageName, iconBitmap) ? 1 : 0;
            }
        } catch (Exception e) {
            SLog.d(TAG, e.getLocalizedMessage());
        }

        if (result == 0) {
            notifyOnCallFailureListeners(
                    SupportMethod.APPLICATION_UPDATE_APPLICATION_ICON_BY_PACKAGE_NAME_BITMAP);
        }
        return result;
    }

    /**
     * Updates an application icon by provided packageName
     * Note: If there are several features by the same package - all of the feature icons will be
     * updated
     * {@link SupportMethod} id = {@link SupportMethod#APPLICATION_UPDATE_APPLICATION_ICON_BY_PACKAGE_NAME}
     *
     * @param packageName - package to update
     * @param drawableId  - drawable ID of the new icon. This method will work ONLY
     *                    if the drawable resource is placed into hmi.common-res project.
     * @return number of affected applications
     */
    public int updateApplicationIconByPackageName(String packageName, int drawableId) {
        String logString = String.format(Locale.US, "%s: updateApplicationIconByPackageName(%s, %d) DrawableId",
                sCallingAppName, packageName, drawableId);
        SLog.d(TAG, logString);
        int result = 0;
        if (packageName == null || packageName.isEmpty()) {
            return result;
        }
        try {
            if (mService != null) {
                result = mService.updateApplicationIconWithDrawableResIdByPackageName(packageName, drawableId) ? 1 : 0;
            }
        } catch (Exception e) {
            SLog.d(TAG, e.getLocalizedMessage());
        }

        if (result == 0) {
            notifyOnCallFailureListeners(
                    SupportMethod.APPLICATION_UPDATE_APPLICATION_ICON_BY_PACKAGE_NAME);
        }
        return result;
    }

    /**
     * Updates an application icon by provided featureId
     * {@link SupportMethod} id = {@link SupportMethod#APPLICATION_UPDATE_APPLICATION_ICON_BY_FEATURE_ID_BITMAP}
     *
     * @param featureId  - feature to be update
     * @param iconBitmap - new Bitmap icon
     * @return number of affected applications
     */
    public int updateApplicationIconByFeatureId(int featureId, Bitmap iconBitmap) {
        String logString = String.format(Locale.US, "%s: updateApplicationIconByFeatureId(%d) Bitmap",
                sCallingAppName, featureId);
        SLog.d(TAG, logString);
        int result = 0;
        if (iconBitmap != null) {
            final int sizeInBytes = iconBitmap.getAllocationByteCount();
            if (sizeInBytes > BITMAP_MAX_SIZE_BYTES) {
                throw new IllegalArgumentException("Bitmap is too large. " +
                        "Bitmap's size must be no more than one megabyte!");
            }
        }
        try {
            if (mService != null) {
                result = mService.updateApplicationIconWithBitmapByFeatureId(featureId, iconBitmap) ? 1 : 0;
            }
        } catch (Exception e) {
            SLog.d(TAG, e.getLocalizedMessage());
        }

        if (result == 0) {
            notifyOnCallFailureListeners(
                    SupportMethod.APPLICATION_UPDATE_APPLICATION_ICON_BY_FEATURE_ID_BITMAP);
        }
        return result;
    }

    /**
     * Updates an application icon by provided featureId
     * {@link SupportMethod} id = {@link SupportMethod#APPLICATION_UPDATE_APPLICATION_ICON_BY_FEATURE_ID}
     *
     * @param featureId  - feature to update
     * @param drawableId - drawable ID of the new icon. This method will work ONLY
     *                   if the drawable resource is placed into hmi.common-res project.
     * @return number of affected features
     */
    public int updateApplicationIconByFeatureId(int featureId, int drawableId, int notificationDrawableId) {
        String logString = String.format(Locale.US, "%s: updateApplicationIconByFeatureId(%d, %d) DrawableId",
                sCallingAppName, featureId, drawableId);
        SLog.d(TAG, logString);
        int result = 0;
        try {
            if (mService != null) {
                result = mService.updateApplicationIconWithDrawableResIdByFeatureId(featureId, drawableId, notificationDrawableId) ? 1 : 0;
            }
        } catch (Exception e) {
            SLog.d(TAG, e.getLocalizedMessage());
        }

        if (result == 0) {
            notifyOnCallFailureListeners(
                    SupportMethod.APPLICATION_UPDATE_APPLICATION_ICON_BY_FEATURE_ID);
        }
        return result;
    }

    /**
     * Indicates whether application with matched package name
     * would be shown in Favorites tab
     * {@link SupportMethod} id = {@link SupportMethod#APPLICATION_SET_APPLICATION_FAVORITE_STATUS}
     *
     * @param packageName - application package
     * @return true if success, otherwise false
     */
    public boolean setApplicationFavoriteStatus(String packageName, boolean isFavorite) {
        String logString = String.format(Locale.US, "%s: setApplicationFavoriteStatus(%s, %b) ",
                sCallingAppName, packageName, isFavorite);
        SLog.d(TAG, logString);
        boolean isSuccessful = false;
        try {
            if (mService != null) {
                isSuccessful = mService.setApplicationFavoriteStatus(packageName, isFavorite);
            }
        } catch (Exception e) {
            SLog.d(TAG, e.getLocalizedMessage());
        }

        if (!isSuccessful) {
            notifyOnCallFailureListeners(SupportMethod.APPLICATION_SET_APPLICATION_FAVORITE_STATUS);
        }

        return isSuccessful;
    }

    /**
     * Gets application favorite status
     * {@link SupportMethod} id = {@link SupportMethod#APPLICATION_GET_APPLICATION_FAVORITE_STATUS}
     *
     * @param packageName - application package
     * @return true if the application with matched package name
     *                   is present in Favorites tab, false otherwise
     */
    public boolean getApplicationFavoriteStatus(String packageName) {
        String logString = String.format(Locale.US, "%s: getApplicationFavoriteStatus(%s) ",
                sCallingAppName, packageName);
        SLog.d(TAG, logString);
        try {
            if (mService != null) {
                return mService.getApplicationFavoriteStatus(packageName);
            }
        } catch (Exception e) {
            SLog.d(TAG, e.getLocalizedMessage());
        }

        notifyOnCallFailureListeners(SupportMethod.APPLICATION_GET_APPLICATION_FAVORITE_STATUS);
        return false;
    }

    private void notifyOnCallFailureListeners(SupportMethod method) {
        synchronized (mOnCallFailureListeners) {
            mOnCallFailureListeners.forEach(
                    onCallFailureListener -> onCallFailureListener.onCallFailure(method));
        }
    }

    public interface OnInitializedListener {
        void onReady(ApplicationSupport support);
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final ApplicationSupport sInstance = new ApplicationSupport();
    }
}
