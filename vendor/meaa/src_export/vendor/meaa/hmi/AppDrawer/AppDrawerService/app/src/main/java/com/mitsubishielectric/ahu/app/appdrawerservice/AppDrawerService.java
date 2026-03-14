/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.app.appdrawerservice;

import android.app.Service;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.text.TextUtils;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.appdrawerservice.controllers.PersonalAccountManager;
import com.mitsubishielectric.ahu.app.appdrawerservice.controllers.TBMAppsStatusManager;
import com.mitsubishielectric.ahu.app.appdrawerservice.data.shortcuts.ShortcutRepository;
import com.mitsubishielectric.ahu.app.appdrawerservice.model.AllApplicationsObserver;
import com.mitsubishielectric.ahu.app.appdrawerservice.receivers.ApplicationsManagerClickReceiver;
import com.mitsubishielectric.ahu.app.appdrawerservice.receivers.OtaClickReceiver;
import com.mitsubishielectric.ahu.app.appdrawerservice.receivers.PlayRejectionSoundReceiver;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.TBMAppsStatusHelper;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IAppDrawerService;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnAllApplicationsChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnApplicationsChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnPAStatusChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.PlatformServicesManagerProvider;
import com.mitsubishielectric.ahu.lib.commonappdrawer.ServiceConnectionManager;

/**
 * Created by artur.menchenko@globallogic.com on 07/09/20.
 */
public class AppDrawerService extends Service {

    private static final String TAG = AppDrawerService.class.getSimpleName();
    private AppDrawerServiceImpl mAppDrawerServiceImpl = new AppDrawerServiceImpl();
    private AppDrawerServiceSupportImpl mAppDrawerServiceSupportImpl = new AppDrawerServiceSupportImpl();
    private AppDrawerApplicationsManager mApplicationsManager = AppDrawerApplicationsManager.getInstance();
    private final VehiclePowerServiceManagerHelper mVehiclePowerServiceManagerHelper
            = VehiclePowerServiceManagerHelper.getInstance();
    private PlatformServicesManagerProvider mPlatformManagerProvider
            = PlatformServicesManagerProvider.getInstance();

    @Override
    public void onCreate() {
        super.onCreate();
        GLog.d(TAG, "onCreate()");
        mPlatformManagerProvider.init(getApplicationContext());
        mApplicationsManager.init(getApplicationContext());
        TBMAppsStatusManager.getInstance().setApplicationContext(getApplicationContext());
        ServiceConnectionManager.getInstance().init(getApplicationContext());
        mVehiclePowerServiceManagerHelper.init(getApplicationContext());
        PersonalAccountManager.getInstance().init(this);
        ShortcutCommon.getInstance().init(getApplicationContext(), AppWidgetManager.getInstance(getApplicationContext()));
        ShortcutRepository.getInstance().init(this);
        ShortcutUpdateHandler.getInstance().initialize(this);
        AllApplicationsObserver.getInstance().init();
        initRejectionToneReceiver();
        initClickOnOtaDisableReceiver();
        initClickOnAppManagerReceiver();
    }

    private void initClickOnAppManagerReceiver() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(Constants.ACTION_CLICK_ON_APP_MANAGER_DISABLED);
        registerReceiver(new ApplicationsManagerClickReceiver(), filter);
    }

    private void initClickOnOtaDisableReceiver() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(Constants.ACTION_CLICK_ON_OTA_DISABLED);
        registerReceiver(new OtaClickReceiver(), filter);
    }

    private void initRejectionToneReceiver() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(Constants.ACTION_PLAY_REJECTION_TONE);
        filter.addAction(TBMAppsStatusHelper.BROADCAST_ACTION_CLICK);
        filter.addAction(Constants.TBM_FOTA_GREY_OUT_CLICK_ACTION);
        filter.addAction(Constants.ANDROID_AUTO_TOUCH_APP_DRAWER);
        filter.addAction(Constants.CAR_PLAY_BOOTSTRAP_INTENT);
        filter.addAction(Constants.ACTION_CLICK_ON_APP_MANAGER_DISABLED);
        filter.addAction(Constants.ACTION_CLICK_ON_OTA_DISABLED);
        filter.addAction(Constants.ACTION_APP_DRAWER_CAMERA_SELECT);
        registerReceiver(new PlayRejectionSoundReceiver(), filter);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        if (Constants.INTENT_EXTRA_APP_DRAWER_SERVICE_CALL.equals(intent.getAction())) {
            GLog.d(TAG, "Binding to extended version " +
                    "of AppDrawerService(AppDrawerServiceSupportImpl)");
            return mAppDrawerServiceImpl.asBinder();
        }
        GLog.d(TAG, "Binding to base version " +
                "of AppDrawerService(AppDrawerServiceImpl)");
        return mAppDrawerServiceSupportImpl.asBinder();
    }

    private static class AppDrawerServiceImpl extends IAppDrawerService.Stub {
        private Handler mH = new Handler(Looper.getMainLooper());

        private AppDrawerServiceImpl() {
        }

        @Override
        public boolean setApplicationAvailable(String packageName, boolean available) {
            GLog.d(TAG, "setApplicationAvailable() " + packageName + " " + available);
            if (packageName != null && !packageName.isEmpty()) {
                mH.post(() -> AppDrawerApplicationsManager.getInstance()
                        .setApplicationAvailable(packageName, available, true));
                return true;
            }
            return false;
        }

        @Override
        public boolean setApplicationEnabled(String packageName, boolean enabled) {
            GLog.d(TAG, "setApplicationEnabled() " + packageName + " " + enabled);
            if (packageName != null && !packageName.isEmpty()) {
                mH.post(() -> AppDrawerApplicationsManager.getInstance()
                        .setApplicationEnabled(packageName, enabled));
                return true;
            }
            return false;
        }

        @Override
        public boolean updateApplicationIconWithBitmapByPackageName(String packageName,
                                                                    Bitmap iconBitmap) {
            GLog.d(TAG, "updateApplicationIconWithBitmapByPackageName() " +
                    packageName + " " + iconBitmap);
            if (packageName != null && !packageName.isEmpty()) {
                mH.post(() -> AppDrawerApplicationsManager.getInstance()
                        .updateApplicationIcon(packageName, iconBitmap));
                return true;
            }
            return false;
        }

        @Override
        public boolean updateApplicationIconWithDrawableResIdByPackageName(String packageName,
                                                                           int drawableId) {
            GLog.d(TAG, "updateApplicationIconWithBitmapByPackageName() " +
                    packageName + " " + drawableId);
            if (packageName != null && !packageName.isEmpty()) {
                mH.post(() -> AppDrawerApplicationsManager.getInstance()
                        .updateApplicationIcon(packageName, drawableId, drawableId));
                return true;
            }
            return false;
        }

        @Override
        public boolean updateApplicationIconWithBitmapByFeatureId(int featureId,
                                                                  Bitmap iconBitmap) {
            GLog.d(TAG, "updateApplicationIconWithBitmapByFeatureId() " +
                    featureId + " " + iconBitmap);
            if (featureId != -1) {
                mH.post(() -> AppDrawerApplicationsManager.getInstance()
                        .updateApplicationIcon(featureId, iconBitmap));
                return true;
            }
            return false;
        }

        @Override
        public boolean updateApplicationIconWithDrawableResIdByFeatureId(int featureId,
                                                                         int drawableId,
                                                                         int notificationDrawableId) {
            GLog.d(TAG, "updateApplicationIconWithBitmapByFeatureId() " +
                    featureId + " " + drawableId);
            if (featureId != -1) {
                mH.post(() -> AppDrawerApplicationsManager.getInstance()
                        .updateApplicationIcon(featureId, drawableId, notificationDrawableId));
                return true;
            }
            return false;
        }

        @Override
        public void setApplicationEnabledByTBMWithCode(int enableCode) {
            GLog.d(TAG, "setApplicationEnabledByTBMWithCode() " +
                    enableCode);
            mH.post(
                    () -> TBMAppsStatusManager.getInstance()
                            .setApplicationEnabledByTBMWithCode(enableCode)
            );
        }

        @Override
        public boolean setApplicationFavoriteStatus(String packageName, boolean isFavorite) {
            GLog.d(TAG, "setApplicationFavoriteStatus() " + packageName + " " + isFavorite);
            if (!TextUtils.isEmpty(packageName)) {
                mH.post(() -> {
                    if (isFavorite) {
                        AppDrawerApplicationsManager.getInstance()
                                .addApplicationToFavouritesToPosition(0, packageName);
                    } else {
                        AppDrawerApplicationsManager.getInstance()
                                .removeApplicationFromFavourites(packageName);
                    }
                });
                return true;
            }
            return false;
        }

        @Override
        public boolean getApplicationFavoriteStatus(String packageName) {
            GLog.d(TAG, "getApplicationFavoriteStatus() " + packageName);
            if (!TextUtils.isEmpty(packageName)) {
                return AppDrawerApplicationsManager.getInstance().isFavorite(packageName);
            }
            return false;
        }

        @Override
        public void disableApplicationByAppManager(String appPackage, int errorCode) {
            mH.post(() ->
                    AppDrawerApplicationsManager.getInstance()
                            .updateApplicationByAppManager(appPackage, true, errorCode));
        }

        @Override
        public void enableApplicationByAppManager(String appPackage) {
            mH.post(() ->
                    AppDrawerApplicationsManager.getInstance()
                            .updateApplicationByAppManager(appPackage, false, 0));
        }

        @Override
        public void reloadAll() {
            mH.post(() -> AppDrawerApplicationsManager.getInstance().reloadAll());
        }

        @Override
        public void resetFavoritesOrder() {
            mH.post(() -> AppDrawerApplicationsManager.getInstance().resetFavoritesOrder());
        }

        @Override
        public void enableApplicationsByOta() {
            mH.post(() -> AppDrawerApplicationsManager.getInstance().enableApplicationsByOta());
        }

        @Override
        public void disableApplicationsByOta() {
            mH.post(() -> AppDrawerApplicationsManager.getInstance().disableApplicationsByOta());
        }

        @Override
        public void enableApplicationsByAntiTheft() {
            mH.post(() -> AppDrawerApplicationsManager.getInstance().enableApplicationsByAntiTheft());
        }

        @Override
        public void disableApplicationsByAntiTheft() {
            mH.post(() -> AppDrawerApplicationsManager.getInstance().disableApplicationsByAntiTheft());
        }

        @Override
        public void onLocaleChanged() {
            mH.post(() -> AppDrawerApplicationsManager.getInstance().onLocaleChanged());
        }

        @Override
        public void removeApplicationFromFavourites(String packageName) {
            mH.post(() -> AppDrawerApplicationsManager.getInstance().removeApplicationFromFavourites(packageName));
        }

        @Override
        public void addApplicationToFavouritesToPosition(int position, String packageName) {
            mH.post(() -> AppDrawerApplicationsManager.getInstance()
                    .addApplicationToFavouritesToPosition(position, packageName));
        }

        @Override
        public void swapFavorites(String one, String two) {
            mH.post(() -> AppDrawerApplicationsManager.getInstance().swapFavorites(one, two));
        }

        @Override
        public void moveFavorite(String packageName, String packageTo) {
            mH.post(() -> AppDrawerApplicationsManager.getInstance().moveFavorite(packageName, packageTo));
        }

        @Override
        public void addApplicationToRecent(String packageName) {
            mH.post(() -> AppDrawerApplicationsManager.getInstance().addApplicationToRecent(packageName));
        }

        @Override
        public int getFavoritesCount() {
            return AppDrawerApplicationsManager.getInstance().getFavoritesCount();
        }

        @Override
        public boolean isFSSReady() {
            return AppDrawerApplicationsManager.getInstance().isFSSReady();
        }

        @Override
        public int getFavoritesPosition(String packageName) {
            return AppDrawerApplicationsManager.getInstance().getFavoritesPosition(packageName);
        }

        @Override
        public void subscribeOnAllApplicationsChanged(IOnAllApplicationsChangeListener l) {
            mH.post(
                    () -> AppDrawerApplicationsManager.getInstance().subscribeOnAllApplicationsChanged(l)
            );
        }

        @Override
        public void unsubscribeOnAllApplicationsChanged(IOnAllApplicationsChangeListener l) {
            mH.post(
                    () -> AppDrawerApplicationsManager.getInstance().unsubscribeOnAllApplicationsChanged(l)
            );
        }

        @Override
        public void subscribeOnFavouriteApplicationsChanged(IOnApplicationsChangeListener l) {
            mH.post(
                    () -> AppDrawerApplicationsManager.getInstance().subscribeOnFavouriteApplicationsChanged(l)
            );
        }

        @Override
        public void unsubscribeOnFavouriteApplicationsChanged(IOnApplicationsChangeListener l) {
            mH.post(
                    () -> AppDrawerApplicationsManager.getInstance().unsubscribeOnFavouriteApplicationsChanged(l)
            );
        }

        @Override
        public void subscribeOnRecentApplicationsChanged(IOnApplicationsChangeListener l) {
            mH.post(
                    () -> AppDrawerApplicationsManager.getInstance().subscribeOnRecentApplicationsChanged(l)
            );
        }

        @Override
        public void unsubscribeOnRecentApplicationsChanged(IOnApplicationsChangeListener l) {
            mH.post(
                    () -> AppDrawerApplicationsManager.getInstance().unsubscribeOnRecentApplicationsChanged(l)
            );
        }

        @Override
        public void subscribeOnPAStatusChanged(IOnPAStatusChangeListener l) {
            mH.post(() -> PersonalAccountManager.getInstance().subscribeOnPAStatusChanged(l));
        }

        @Override
        public void unsubscribeOnPAStatusChanged(IOnPAStatusChangeListener l) {
            mH.post(() -> PersonalAccountManager.getInstance().unsubscribeOnPAStatusChanged(l));
        }
    }

    private static class AppDrawerServiceSupportImpl
            extends com.mitsubishielectric.ahu.hmi.support.apps.IAppDrawerService.Stub {
        private Handler mH = new Handler(Looper.getMainLooper());

        private AppDrawerServiceSupportImpl() {
        }

        @Override
        public boolean setApplicationAvailable(String packageName, boolean available) {
            GLog.d(TAG, "setApplicationAvailable() " + packageName + " " + available);
            if (packageName != null && !packageName.isEmpty()) {
                mH.post(() -> AppDrawerApplicationsManager.getInstance()
                        .setApplicationAvailable(packageName, available, true));
                return true;
            }
            return false;
        }

        @Override
        public boolean setApplicationEnabled(String packageName, boolean enabled) {
            GLog.d(TAG, "setApplicationEnabled() " + packageName + " " + enabled);
            if (packageName != null && !packageName.isEmpty()) {
                mH.post(() -> AppDrawerApplicationsManager.getInstance()
                        .setApplicationEnabled(packageName, enabled));
                return true;
            }
            return false;
        }

        @Override
        public void setApplicationEnabledAsync(String packageName, boolean enabled) {
            GLog.d(TAG, "setApplicationEnabled() " + packageName + " " + enabled);
            if (packageName != null && !packageName.isEmpty()) {
                mH.post(() -> AppDrawerApplicationsManager.getInstance()
                        .setApplicationEnabled(packageName, enabled));
            }
        }

        @Override
        public boolean updateApplicationIconWithBitmapByPackageName(String packageName,
                                                                    Bitmap iconBitmap) {
            GLog.d(TAG, "updateApplicationIconWithBitmapByPackageName() " +
                    packageName + " " + iconBitmap);
            if (packageName != null && !packageName.isEmpty()) {
                mH.post(() -> AppDrawerApplicationsManager.getInstance()
                        .updateApplicationIcon(packageName, iconBitmap));
                return true;
            }
            return false;
        }

        @Override
        public boolean updateApplicationIconWithDrawableResIdByPackageName(String packageName,
                                                                           int drawableId) {
            GLog.d(TAG, "updateApplicationIconWithBitmapByPackageName() " +
                    packageName + " " + drawableId);
            if (packageName != null && !packageName.isEmpty()) {
                mH.post(() -> AppDrawerApplicationsManager.getInstance()
                        .updateApplicationIcon(packageName, drawableId, drawableId));
                return true;
            }
            return false;
        }

        @Override
        public boolean updateApplicationIconWithBitmapByFeatureId(int featureId,
                                                                  Bitmap iconBitmap) {
            GLog.d(TAG, "updateApplicationIconWithBitmapByFeatureId() " +
                    featureId + " " + iconBitmap);
            if (featureId != -1) {
                mH.post(() -> AppDrawerApplicationsManager.getInstance()
                        .updateApplicationIcon(featureId, iconBitmap));
                return true;
            }
            return false;
        }

        @Override
        public boolean updateApplicationIconWithDrawableResIdByFeatureId(int featureId,
                                                                         int drawableId,
                                                                         int notificationDrawableId) {
            GLog.d(TAG, "updateApplicationIconWithBitmapByFeatureId() " +
                    featureId + " " + drawableId + " " + notificationDrawableId);
            if (featureId != -1) {
                mH.post(() -> AppDrawerApplicationsManager.getInstance()
                        .updateApplicationIcon(featureId, drawableId, notificationDrawableId));
                return true;
            }
            return false;
        }

        @Override
        public void setApplicationEnabledByTBMWithCode(int enableCode) {
            GLog.d(TAG, "setApplicationEnabledByTBMWithCode() " +
                    enableCode);
            mH.post(
                    () -> TBMAppsStatusManager.getInstance()
                            .setApplicationEnabledByTBMWithCode(enableCode)
            );
        }

        @Override
        public boolean setApplicationFavoriteStatus(String packageName, boolean isFavorite) {
            GLog.d(TAG, "setApplicationFavoriteStatus() " + packageName + " " + isFavorite);
            if (!TextUtils.isEmpty(packageName)) {
                mH.post(() -> {
                    if (isFavorite) {
                        AppDrawerApplicationsManager.getInstance()
                                .addApplicationToFavouritesToPosition(0, packageName);
                    } else {
                        AppDrawerApplicationsManager.getInstance()
                                .removeApplicationFromFavourites(packageName);
                    }
                });
                return true;
            }
            return false;
        }

        @Override
        public boolean getApplicationFavoriteStatus(String packageName) {
            GLog.d(TAG, "getApplicationFavoriteStatus() " + packageName);
            if (!TextUtils.isEmpty(packageName)) {
                return AppDrawerApplicationsManager.getInstance().isFavorite(packageName);
            }
            return false;
        }

        @Override
        public boolean setProjectionShortcutEnabled(String packageName, boolean enabled) {
            GLog.d(TAG, "setProjectionShortcutEnabled() " + packageName + " " + enabled);
            if (!TextUtils.isEmpty(packageName)) {
                mH.post(() -> {
                    AppDrawerApplicationsManager.getInstance()
                            .setProjectionShortcutEnabled(packageName, enabled);
                });
                return true;
            }
            return false;
        }
    }
}
