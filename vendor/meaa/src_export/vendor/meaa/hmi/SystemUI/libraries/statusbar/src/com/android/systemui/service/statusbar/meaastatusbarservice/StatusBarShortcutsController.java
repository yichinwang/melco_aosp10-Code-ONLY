/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.meaastatusbarservice;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Icon;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.RemoteViews;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.android.systemui.R;
import com.android.systemui.service.statusbar.ShortcutsOverloadManager;
import com.android.systemui.service.statusbar.StatusBar;
import com.android.systemui.service.statusbar.controller.PersonalAccountManager;
import com.android.systemui.service.statusbar.controller.PersonalAccountManager.PAStatusChangeListener;
import com.android.systemui.service.statusbar.data.ShortcutRepositoryImpl;
import com.android.systemui.service.statusbar.model.OverloadedShortcutIcon;
import com.android.systemui.service.statusbar.model.ShortcutsRepository;
import com.android.systemui.service.statusbar.model.StatusBarShortcut;
import com.android.systemui.service.statusbar.overload.OverloadPropertyManager.OverloadInfo;
import com.android.systemui.service.statusbar.view.utils.AudioManager;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.DisabledAppsPopupManager;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.SubscribeAppManagerHelper;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.model.DisabledAppModel;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.android.systemui.service.statusbar.utils.DeviceManagerServiceHelper;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.android.systemui.service.statusbar.StatusBar.Constants.OVERLOADED_FAVORITES_ICON_PROPERTY_NAME;
import static com.android.systemui.service.statusbar.StatusBar.Constants.OVERLOADED_ICON_PROPERTY_NAME;
import static com.mitsubishielectric.ahu.hmi.common.appsdisabler.SubscribeAppManagerHelper.DisabledByAppManagerListener;
import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.StatusBarShortcuts;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.ACCOUNT_SWITCHING;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.VALET_MODE_ACTIVATED;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.VALET_MODE_DEACTIVATED;
import static com.android.systemui.service.statusbar.StatusBarStateManager.Constants.COLLAPSE_EXPANDED_BAR_ACTION;


/**
 * This class stores and manages information relative to configurable status bar shortcuts.
 */
public final class StatusBarShortcutsController {

    private static final String TAG = StatusBarShortcutsController.class.getSimpleName();
    public static final int FAVORITE_SHORTCUTS_MAX = 3;
    private static final int CARLINE_UNSPECIFIED = -2;
    private static final int MARKET_UNSPECIFIED = -1;

    private Context mContext;
    private AtomicBoolean mShortcutsParsed = new AtomicBoolean(false);
    private HandlerThread mBHT;
    private Handler mBH;

    private final Handler mUIHandler = new Handler(Looper.getMainLooper());

    private ShortcutsRepository mShortcutsRepository;
    private ShortcutsOverloadManager mShortcutsOverloadManager;
    private ShortcutInteractor mShortcutInteractor = ShortcutInteractor.getInstance();
    private final LinkedHashSet<OverloadedShortcutIcon> mOverloadedShortcutIcons = new LinkedHashSet<>();

    private byte mCarlineVcByteValue = CARLINE_UNSPECIFIED;
    private String mVehicleModelStringValue = VCConstants.VehicleModel.UNKNOWN;
    private int mMarket = MARKET_UNSPECIFIED;
    private final String mAlexaPackage;

    private final RemoteCallbackList<IShortcutsCallbacks> mShortcutsCallbacks
            = new RemoteCallbackList<>();
    private final Object mLock = new Object();
    private Runnable mLoadShortcutsRunnable = this::loadShortcuts;
    private Runnable mLoadShortcutsSecondPartyRunnable = this::loadShortcutsSecondParty;
    private Runnable mSaveShortcutsRunnable = this::saveShortcuts;

    private IFeatureSetService mFeatureSetService;
    private PlatformServicesManager mPlatformServicesManager;
    private PlatformServicesManager.ServiceStateChangedCallback mVehicleConfigCallback;
    private PlatformServicesManager.ServiceStateChangedCallback mFeatureSetCallback;
    private final DisabledByAppManagerListener mDisabledByAppManagerListener = new DisabledByAppManagerListener() {
        @Override
        public void onSecondPartyAppStatusChanged(DisabledAppModel disabledAppModel,
                                                  boolean shouldChangeAvailability) {
            processNewAppStatus(disabledAppModel);
        }
    };

    private final PAStatusChangeListener mPersonalAccountListener = new PAStatusChangeListener() {
        @Override
        public void onStatusChanged(int status) {
            GLog.d(TAG, "notifyPersonalAccountChange status=" + status);
            switch (status) {
                case ACCOUNT_CHANGING:
                case ACCOUNT_SWITCHING:
                    //prevent operations with wrong account
                    GLog.d(TAG, "ACCOUNT_SWITCHING");
                    mBH.removeCallbacks(mSaveShortcutsRunnable);
                    mBH.removeCallbacks(mLoadShortcutsRunnable);
                    mShortcutInteractor.fillSecondPartyShortcuts();
                    mShortcutsParsed.set(false);
                    break;
                case ACCOUNT_DATA_LOADED:
                    mBH.removeCallbacks(mLoadShortcutsRunnable);
                    mBH.post(mLoadShortcutsRunnable);
                    break;
                case VALET_MODE_ACTIVATED:
                case VALET_MODE_DEACTIVATED:
                    GLog.w(TAG, "VALET MODE state has been changed. State " + status);
                    mShortcutsParsed.set(false);
                    mBH.removeCallbacks(mSaveShortcutsRunnable);
                    mBH.removeCallbacks(mLoadShortcutsRunnable);
                    mBH.post(mLoadShortcutsRunnable);
                    break;
            }
        }

        @Override
        public void onReady(boolean isReady) {
            GLog.d(TAG, "onPersonalAccountReady() newStatus: " + isReady);
            if (isReady) {
                if ((mVehicleConfigCallback == null || mFeatureSetCallback == null))
                    mUIHandler.post(() -> {
                        subscribeVehicleConfigService(mPlatformServicesManager);
                        subscribeFeatureSetService(mPlatformServicesManager);
                    });
                mBH.removeCallbacks(mLoadShortcutsRunnable);
                mBH.post(mLoadShortcutsRunnable);
            }
        }
    };

    StatusBarShortcutsController(Context context, PlatformServicesManager platformServicesManager) {
        GLog.d(TAG, "onCreate");
        mContext = context;
        if (mBHT == null) {
            mBHT = new HandlerThread("BHT");
            mBHT.start();
        }
        mBH = new Handler(mBHT.getLooper());
        SubscribeAppManagerHelper.getInstance().subscribeOnDisabledByAppManagerListener(mDisabledByAppManagerListener);
        mShortcutsRepository = new ShortcutRepositoryImpl(context);
        mShortcutInteractor.init(mContext, mShortcutsRepository);
        mShortcutsOverloadManager = new ShortcutsOverloadManager(context);
        mShortcutsOverloadManager.addPropertyOverloadObserver(
                (statusBarShortcut, overloadInfo) -> notifyShortcutChanged(statusBarShortcut));
        mPlatformServicesManager = platformServicesManager;
        PersonalAccountManager.getInstance().subscribeOnPAStatusChanged(mPersonalAccountListener);
        mAlexaPackage = context.getResources().getString(R.string.meaa_statusbar_shortcut_alexa);
    }

    private void processNewAppStatus(DisabledAppModel app) {
        GLog.d(TAG, "processNewAppStatus: app - " + app);
        mBH.post(() -> {
            GLog.d(TAG, "processNewAppStatus: processing app=" + app);
            synchronized (mShortcutInteractor.getShortcuts()) {
                LinkedHashSet<StatusBarShortcut> shortcuts = ShortcutInteractor.getInstance().getShortcuts();
                shortcuts.stream()
                        .filter(statusBarShortcut -> statusBarShortcut.getPackageName().equals(app.getPackageName()))
                        .findFirst()
                        .ifPresent(statusBarShortcut -> {
                            statusBarShortcut.setIsDisabledByAppManager(!app.isAvailable());
                            statusBarShortcut.setAppManagerDisabledCode(app.getErrorCode());
                            notifyShortcutChanged(statusBarShortcut);
                        });
            }
        });
    }

    private void subscribeVehicleConfigService(PlatformServicesManager platformServicesManager) {
        platformServicesManager.subscribeVehicleConfigService(mVehicleConfigCallback = binder -> {
            if (binder != null) {
                VehicleConfigManager.setReaderBinder(binder);
                final VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
                final int lineConfiguration = VehicleConfig.getVehicleLine(vehicleConfigManager);
                mCarlineVcByteValue = Byte.parseByte(String.valueOf(lineConfiguration));
                mVehicleModelStringValue = VehicleConfig.getVehicleModel(vehicleConfigManager);
                mMarket = VehicleConfig.getMarketArea(vehicleConfigManager);
                GLog.d(TAG, "VEHICLE_LINE_CONFIGURATION " + lineConfiguration);
                GLog.d(TAG, "VEHICLE_MODEL " + mVehicleModelStringValue);
                GLog.d(TAG, "VEHICLE_MARKET " + mMarket);
                mShortcutInteractor.setVehicleInfo(mCarlineVcByteValue,
                        mVehicleModelStringValue, mMarket);
                mBH.removeCallbacks(mLoadShortcutsRunnable);
                mBH.post(mLoadShortcutsRunnable);
            }
        });
    }

    private void subscribeFeatureSetService(PlatformServicesManager platformServicesManager) {
        platformServicesManager.subscribeFeatureSetService(mFeatureSetCallback = binder -> {
            if (binder != null) {
                mFeatureSetService = IFeatureSetService.Stub.asInterface(binder);
                GLog.d(TAG, "Feature set service is ready");
                mBH.removeCallbacks(mLoadShortcutsRunnable);
                mBH.post(mLoadShortcutsRunnable);
            }
        });
    }

    public void onConfigChanged() {
        reloadShortcuts();
    }

    public void reloadShortcuts() {
        mShortcutInteractor.fillSecondPartyShortcuts();
        mShortcutsParsed.set(false);
        GLog.d(TAG, "reloadShortcuts()");
        mBH.removeCallbacks(mSaveShortcutsRunnable);
        mBH.removeCallbacks(mLoadShortcutsRunnable);
        mBH.post(mLoadShortcutsRunnable);
        mBH.post(mLoadShortcutsSecondPartyRunnable);
    }

    public void subscribeShortcutsCallbacks(IShortcutsCallbacks c) {
        mShortcutsCallbacks.register(c);
        if (mShortcutsParsed.get()) {
            notifyShortcutsChanged();
            notifyFavoritesChanged();
        }
    }

    public void unsubscribeShortcutsCallbacks(IShortcutsCallbacks c) {
        mShortcutsCallbacks.unregister(c);
    }

    public void onShortcutSetFavorite(int position, StatusBarShortcut statusBarShortcut) {
        GLog.d(TAG, "updateFavoriteShortcut() pos: " + position);
        mShortcutInteractor.addShortcutToFavorite(position, statusBarShortcut);
        saveFavoriteShortcuts();
        saveCarline();
        notifyFavoritesChanged();
    }

    public void onShortcutRemoveFavorite(StatusBarShortcut statusBarShortcut) {
        GLog.d(TAG, "deleteFavoriteShortcut()");
        if (statusBarShortcut == null) {
            GLog.w(TAG, "statusBarShortcut == null");
            return;
        }
        mShortcutInteractor.removeShortcutFromFavorite(statusBarShortcut);
        saveFavoriteShortcuts();
        saveCarline();
        notifyFavoritesChanged();
    }

    public void onShortcutClicked(StatusBarShortcut s) {
        GLog.d(TAG, "onShortcutClicked(): " + s.toShortString());
        if (s.getPackageName().equals(mAlexaPackage)) {
            DisabledAppModel alexa = SubscribeAppManagerHelper.getInstance()
                    .getActualAppsStatusByPackageName(mAlexaPackage);
            if (alexa != null) {
                GLog.d(TAG, "Alexa isDisabledByAppManager: " + alexa.isDisabledByAppManager());
            } else {
                GLog.d(TAG, "Alexa status from AppManagerHelper: null");
            }
        }
        if (!s.isEnabled()) {
            handleDisabledShortcutClick(s);
        } else if (s.isEnabled() && s.isDisabledByAppManager()) {
            handleDisabledByAppManagerItemClick(s);
        } else if(s.isEnabled()) {
            LocalBroadcastManager.getInstance(mContext)
                .sendBroadcast(new Intent(COLLAPSE_EXPANDED_BAR_ACTION));
            notifyShortcutClicked(s);
        }
    }

    private void handleDisabledShortcutClick(StatusBarShortcut s) {
        GLog.d(TAG, "handleDisabledShortcutClick");
        AudioManager.getInstance().playRejectionTone();
        if (s.getUniqueId().equalsIgnoreCase(
                mContext.getString(R.string.meaa_statusbar_shortcut_device_manager))) {
            DeviceManagerServiceHelper.getInstance().showDeviceManagerNotAvailablePopup();
        }
    }

    private void handleDisabledByAppManagerItemClick(StatusBarShortcut s) {
        GLog.d(TAG, "handleDisabledByAppManagerItemClick()");
        if (s.getAppManagerErrorCode() == DisabledAppsPopupManager.AppCode.TBM_UPDATE.mAppCode) {
            mContext.sendBroadcast(new Intent(StatusBar.Constants.TBM_FOTA_GREY_OUT_CLICK_ACTION));
        } else {
            AudioManager.getInstance().playRejectionTone();
            DisabledAppsPopupManager.getInstance().showPopup(
                    mContext, s.getAppManagerErrorCode(), s.getName());
        }
    }

    public void setDefaultShortcutIcon(StatusBarShortcut s) {
        GLog.i(TAG, "setDefaultShortcutIcon s= " + s);
        s.setDefaultIcons(mContext);
        notifyShortcutChanged(s);
    }

    public void setShortcutView(RemoteViews rv, StatusBarShortcut s) {
        GLog.i(TAG, "setShortcutView rv=" + rv + ", s= " + s);
        if (rv == null) {
            //remove dynamic shortcut view
            s.setDefaultIcons(mContext);
            notifyShortcutChanged(s);
            return;
        }
        FrameLayout frameLayout = new FrameLayout(mContext);
        View v = rv.apply(mContext, frameLayout);
        v.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        v.layout(0, 0, v.getMeasuredWidth(), v.getMeasuredHeight());
        v.setDrawingCacheEnabled(true);
        v.buildDrawingCache(true);
        Bitmap b = Bitmap.createBitmap(v.getDrawingCache());
        v.setDrawingCacheEnabled(false);
        processOverloadProperty(s.getUniqueId(), Icon.createWithBitmap(b), false, false);
    }

    public void addShortcut(StatusBarShortcut s) {
        GLog.i(TAG, "addShortcut " + s.toShortString());
        synchronized (mLock) {
            synchronized (mShortcutInteractor.getShortcuts()) {
                int shortCutListSize = mShortcutInteractor.getShortcuts().size();
                if (shortCutListSize > 0) {
                    final String alexaPackageName =
                            mContext.getResources().getString(R.string.meaa_statusbar_shortcut_alexa);
                    if (s.getUniqueId().equalsIgnoreCase(alexaPackageName)) {
                        mShortcutInteractor.addAlexaShortcut(s, mFeatureSetService, mMarket);
                    } else {
                        mShortcutInteractor.addShortcut(s);
                    }
                    mShortcutsOverloadManager.addOverloadedData(Collections.singletonList(s));
                    notifyShortcutsChanged();
                    notifyFavoritesChanged();
                    mBH.removeCallbacks(mSaveShortcutsRunnable);
                    mBH.post(mSaveShortcutsRunnable);
                } else {
                    if (s.isSecondPartyApp()) {
                        GLog.i(TAG, "addSecondPartyShortcut");
                        mShortcutInteractor.addSecondPartyShortcut(s);
                    }
                    GLog.i(TAG, "addShortcut ignored, no shortcuts ");
                }
            }
        }
    }

    public void removeShortcut(StatusBarShortcut s) {
        if (s == null) {
            GLog.w(TAG, "removeShortcut() s == null");
            return;
        }
        GLog.i(TAG, "removeShortcut " + s.toShortString());
        synchronized (mShortcutInteractor.getShortcuts()) {
            int shortCutListSize = mShortcutInteractor.getShortcuts().size();
            if (shortCutListSize > 0) {
                mShortcutInteractor.removeShortcutFromFavorite(s);
                notifyFavoritesChanged();
                mShortcutInteractor.removeShortcut(s);
                notifyShortcutRemoved(s);
                mBH.removeCallbacks(mSaveShortcutsRunnable);
                mBH.post(mSaveShortcutsRunnable);
            } else {
                GLog.i(TAG, "removeShortcut ignored, no shortcuts ");
            }
        }
    }

    private void notifyFavoritesChanged() {
        GLog.d(TAG, "notifyFavoritesChanged()");
        synchronized (mShortcutsCallbacks) {
            int i = mShortcutsCallbacks.beginBroadcast();
            while (i > 0) {
                i--;
                try {
                    mShortcutsCallbacks.getBroadcastItem(i)
                            .favoritesChanged(mShortcutInteractor.getFavoriteShortcuts());
                } catch (RemoteException e) {
                    GLog.w(TAG, "favoritesChanged() failed");
                }
            }
            mShortcutsCallbacks.finishBroadcast();
        }
    }

    private void notifyShortcutsChanged() {
        GLog.d(TAG, "notifyShortcutsChanged()");
        synchronized (mLock) {
            synchronized (mShortcutsCallbacks) {
                int i = mShortcutsCallbacks.beginBroadcast();
                while (i > 0) {
                    i--;
                    try {
                        mShortcutsCallbacks.getBroadcastItem(i).shortcutsCleared();
                    } catch (RemoteException e) {
                        GLog.w(TAG, "shortcutsCleared() failed");
                    }
                }
                mShortcutsCallbacks.finishBroadcast();

                synchronized (mShortcutInteractor.getShortcuts()) {
                    for (StatusBarShortcut s : mShortcutInteractor.getShortcuts()) {
                        int j = mShortcutsCallbacks.beginBroadcast();
                        while (j > 0) {
                            j--;
                            try {
                                mShortcutsCallbacks.getBroadcastItem(j).shortcutAdded(s);
                            } catch (RemoteException e) {
                                GLog.w(TAG, "shortcutAdded() failed");
                            }
                        }
                        mShortcutsCallbacks.finishBroadcast();
                    }
                }
            }
        }
    }

    private void notifyShortcutChanged(StatusBarShortcut item) {
        GLog.d(TAG, "shortcutUpdated(): " + item.toShortString());
        synchronized (mLock) {
            synchronized (mShortcutsCallbacks) {
                int i = mShortcutsCallbacks.beginBroadcast();
                while (i > 0) {
                    i--;
                    try {
                        mShortcutsCallbacks.getBroadcastItem(i).shortcutUpdated(item);
                    } catch (RemoteException e) {
                        GLog.w(TAG, "shortcutUpdated() failed");
                    }
                }
                mShortcutsCallbacks.finishBroadcast();
            }
        }
    }

    private void notifyShortcutRemoved(StatusBarShortcut s) {
        synchronized (mShortcutsCallbacks) {
            int i = mShortcutsCallbacks.beginBroadcast();
            while (i > 0) {
                i--;
                try {
                    mShortcutsCallbacks.getBroadcastItem(i).shortcutRemoved(s);
                } catch (RemoteException e) {
                    GLog.w(TAG, "shortcutRemoved() failed");
                }
            }
            mShortcutsCallbacks.finishBroadcast();
        }
    }

    private void notifyShortcutClicked(StatusBarShortcut s) {
        synchronized (mShortcutsCallbacks) {
            int i = mShortcutsCallbacks.beginBroadcast();
            while (i > 0) {
                i--;
                try {
                    mShortcutsCallbacks.getBroadcastItem(i).shortcutClicked(s);
                } catch (RemoteException e) {
                    GLog.w(TAG, "shortcutClicked() failed");
                }
            }
            mShortcutsCallbacks.finishBroadcast();
        }
    }

    private void saveFavoriteShortcuts() {
        GLog.d(TAG, "saveFavoriteShortcuts()");
        mBH.post(() -> {
            mShortcutInteractor.saveFavoriteShortcuts();
        });
    }

    private void saveCarline() {
        GLog.d(TAG, "saveCarline()");
        mBH.post(() -> {
            mShortcutsRepository.saveCarline(mCarlineVcByteValue);
        });
    }



    private void processOverloadProperty(String targetId, Icon icon,
            boolean isPersistent, boolean isFavoritesIcon) {
        String handlerToken = targetId;
        if (isFavoritesIcon) {
            handlerToken = handlerToken + "_favorites";
        }
        mBH.removeCallbacksAndMessages(handlerToken);
        mBH.postAtTime(new OverloadPropertyRunnable(targetId, icon, isPersistent, isFavoritesIcon),
                handlerToken, 0);
    }

    private void updateShortcutEnableState(StatusBarShortcuts statusBarShortcuts, String packageName, boolean isEnabled) {
        GLog.d(TAG, "updateShortcutEnableState() packageName = ["
                + packageName + "], isEnabled = [" + isEnabled + "]");
        StatusBarShortcut shortcut = mShortcutInteractor.getShortcutByPackageName(packageName);
        if (shortcut != null) {
            GLog.d(TAG, "updateShortcutEnableState(),shortcut=" + shortcut);
            shortcut.setEnabled(isEnabled);
            notifyShortcutChanged(shortcut);
            String handlerToken = shortcut.getUniqueId() + "_availability";
            mBH.removeCallbacksAndMessages(handlerToken);
            mBH.postAtTime(mSaveShortcutsRunnable, handlerToken, 0);
        } else {
            saveShortcutEnabledDisabledState(retrieveShortcutUniqueId(statusBarShortcuts), isEnabled);
            GLog.d(TAG, "updateShortcutEnableState, no shortcut for pkg=" + packageName);
        }
    }

    private void saveShortcutEnabledDisabledState(String uniqueId, boolean state) {GLog.w(TAG, "saveShortcutEnabledDisabledState() uniqueId=" + uniqueId + ",state=" + state);

        String handlerToken = uniqueId + "_single_availability";
        mBH.removeCallbacksAndMessages(handlerToken);
        mBH.postAtTime(() -> mShortcutsRepository.saveShortcutEnabledDisabledState(uniqueId, state),
                handlerToken, 0);
    }

    private String retrieveShortcutPackageName(StatusBarShortcuts statusBarShortcuts) {
        String packageName = null;
        if (statusBarShortcuts == null) {
            return packageName;
        }
        switch (statusBarShortcuts) {
            case SHORTCUT_PROFILE: {
                packageName = mContext.getResources().getString(R.string.profile_hmi_package_name);
                break;
            }
            case SHORTCUT_COMPASS: {
                packageName = mContext.getResources().getString(R.string.compass_package_name);
                break;
            }
            case SHORTCUT_CAMERAS: {
                packageName = mContext.getResources().getString(R.string.normalrvc_package_name);
                break;
            }
            case SHORTCUT_NOTIFICATION: {
                packageName = mContext.getResources().getString(R.string.notification_hmi_package_name);
                break;
            }
            case SHORTCUT_TEMP: {
                packageName = mContext.getResources().getString(R.string.temp_package_name);
                break;
            }
            case SHORTCUT_DEVICE_MANAGER: {
                packageName = mContext.getResources().getString(R.string.device_manager_package_name);
                break;
            }
            case SHORTCUT_VEHICLE_CAMERAS: {
                packageName = mContext.getResources().getString(R.string.vehicle_package_name);
                break;
            }
        }
        return packageName;
    }

    private String retrieveShortcutUniqueId(StatusBarShortcuts statusBarShortcuts) {
        String shortcutUniqueId = null;
        if (statusBarShortcuts == null) {
            return shortcutUniqueId;
        }
        switch (statusBarShortcuts) {
            case SHORTCUT_PROFILE: {
                shortcutUniqueId = mContext.getResources().getString(R.string.meaa_statusbar_shortcut_profile);
                break;
            }
            case SHORTCUT_COMPASS: {
                shortcutUniqueId = mContext.getResources().getString(R.string.meaa_statusbar_shortcut_compass);
                break;
            }
            case SHORTCUT_CAMERAS: {
                shortcutUniqueId = mContext.getResources().getString(R.string.meaa_statusbar_shortcut_cameras);
                break;
            }
            case SHORTCUT_NOTIFICATION: {
                shortcutUniqueId = mContext.getResources().getString(R.string.meaa_statusbar_shortcut_notification);
                break;
            }
            case SHORTCUT_TEMP: {
                shortcutUniqueId = mContext.getResources().getString(R.string.meaa_statusbar_shortcut_temp);
                break;
            }
            case SHORTCUT_DEVICE_MANAGER: {
                shortcutUniqueId = mContext.getResources().getString(R.string.meaa_statusbar_shortcut_device_manager);
                break;
            }
            case SHORTCUT_WIFI: {
                shortcutUniqueId = mContext.getResources().getString(R.string.meaa_statusbar_shortcut_hotspot);
                break;
            }
            case SHORTCUT_VEHICLE_CAMERAS: {
                shortcutUniqueId = mContext.getResources().getString(R.string.meaa_statusbar_shortcut_vehicle_cameras);
                break;
            }
        }
        return shortcutUniqueId;
    }

    private void saveShortcuts() {
        mShortcutInteractor.saveShortcuts();
    }

    private void loadShortcuts() {
        if (!PersonalAccountManager.getInstance().isPersonalAccountReady()) {
            GLog.w(TAG, "loadShortcuts() failed, PersonalAccount is not ready");
            return;
        }
        if (mCarlineVcByteValue == CARLINE_UNSPECIFIED) {
            GLog.w(TAG, "loadShortcuts() failed, mCarlineVcByteValue == CARLINE_UNSPECIFIED");
            return;
        }

        if (mFeatureSetService == null) {
            GLog.w(TAG, "loadShortcuts() failed, mFeatureSetService == null");
            return;
        }

        if (mShortcutsParsed.get()) {
            GLog.w(TAG, "loadShortcuts() already loaded");
            return;
        }

        mShortcutInteractor.loadShortcuts(mFeatureSetService, mMarket);

        manageOverloadedInfo();

        mShortcutsParsed.set(true);
        notifyShortcutsChanged();
        notifyFavoritesChanged();
        //Saving carLine to PA must be after loading shortcuts
        saveCarline();
    }

    private void manageOverloadedInfo() {
        final List<OverloadedShortcutIcon> overloadedShortcutIcons =
                mShortcutsRepository.getOverloadedShortcutIcons();
        GLog.d(TAG, "overloadedShortcutIcons from repo : " + overloadedShortcutIcons);
        final List<OverloadInfo> overloadInfoList = new ArrayList<>();
        for (OverloadedShortcutIcon overloadedShortcutIcon : overloadedShortcutIcons) {
            final Icon icon = overloadedShortcutIcon.loadIcon();
            final String targetId = overloadedShortcutIcon.getShortcutTargetId();
            final boolean isFavoritesIcon = overloadedShortcutIcon.isFavoritesIcon();
            if (icon != null) {
                if (isFavoritesIcon) {
                    overloadInfoList.add(
                            new OverloadInfo<>(icon, OVERLOADED_FAVORITES_ICON_PROPERTY_NAME, targetId));
                } else {
                    overloadInfoList.add(
                            new OverloadInfo<>(icon, OVERLOADED_ICON_PROPERTY_NAME, targetId));
                }
            }
        }
        mOverloadedShortcutIcons.clear();
        mOverloadedShortcutIcons.addAll(overloadedShortcutIcons);
        mShortcutsOverloadManager.clearData();
        mShortcutsOverloadManager.addOverloadedData(new ArrayList<>(mShortcutInteractor.getShortcuts()));
        mShortcutsOverloadManager.applyOverload(overloadInfoList, false);
    }

    private void loadShortcutsSecondParty() {
        mShortcutInteractor.loadShortcutsSecondParty();
    }

    private void saveOverloadedShortcutIcon(OverloadedShortcutIcon overloadedShortcutIcon) {
        mOverloadedShortcutIcons.remove(overloadedShortcutIcon);
        mOverloadedShortcutIcons.add(overloadedShortcutIcon);
        GLog.d(TAG, "saveOverloadedShortcutIcon() save icons " + mOverloadedShortcutIcons);
        mShortcutsRepository.saveOverloadedShortcutIcons(mOverloadedShortcutIcons);
    }

    final void setShortcutIconAvailability(final int shortcut, final boolean isEnabled) {
        mBH.post(() -> {
            final StatusBarShortcuts statusBarShortcuts = getStatusBarShortcutsById(shortcut);
            final String packageName = retrieveShortcutPackageName(statusBarShortcuts);
            updateShortcutEnableState(statusBarShortcuts, packageName, isEnabled);
        });
    }

    final void setShortcutIcon(final int shortcut, final Icon expandedIcon,
            final Icon favoritesIcon, final boolean isPersistent) {
        mBH.post(() -> {
            final StatusBarShortcuts statusBarShortcuts = getStatusBarShortcutsById(shortcut);
            final String packageName = retrieveShortcutPackageName(statusBarShortcuts);
            StatusBarShortcut s = mShortcutInteractor.getShortcutByPackageName(packageName);
            if (s != null) {
                if (expandedIcon != null) {
                    processOverloadProperty(s.getUniqueId(), expandedIcon, isPersistent, false);
                }
                if (favoritesIcon != null) {
                    processOverloadProperty(s.getUniqueId(), favoritesIcon, isPersistent, true);
                }
            }
        });
    }

    private StatusBarShortcuts getStatusBarShortcutsById(@StatusBarSupport.StatusBarShortcut int shortcut) {
        StatusBarShortcuts statusBarShortcut = null;
        switch (shortcut) {
            case StatusBarSupport.STATUS_BAR_SHORTCUT_PROFILE:
                statusBarShortcut = StatusBarShortcuts.SHORTCUT_PROFILE;
                break;
            case StatusBarSupport.STATUS_BAR_SHORTCUT_COMPASS:
                statusBarShortcut = StatusBarShortcuts.SHORTCUT_COMPASS;
                break;
            case StatusBarSupport.STATUS_BAR_SHORTCUT_CAMERAS:
                statusBarShortcut = StatusBarShortcuts.SHORTCUT_CAMERAS;
                break;
            case StatusBarSupport.STATUS_BAR_SHORTCUT_NOTIFICATION:
                statusBarShortcut = StatusBarShortcuts.SHORTCUT_NOTIFICATION;
                break;
            case StatusBarSupport.STATUS_BAR_SHORTCUT_WIFI:
                statusBarShortcut = StatusBarShortcuts.SHORTCUT_WIFI;
                break;
            case StatusBarSupport.STATUS_BAR_SHORTCUT_TEMP:
                statusBarShortcut = StatusBarShortcuts.SHORTCUT_TEMP;
                break;
            case StatusBarSupport.STATUS_BAR_SHORTCUT_DEVICE_MANAGER:
                statusBarShortcut = StatusBarShortcuts.SHORTCUT_DEVICE_MANAGER;
                break;
            case StatusBarSupport.STATUS_BAR_SHORTCUT_VEHICLE_CAMERAS:
                statusBarShortcut = StatusBarShortcuts.SHORTCUT_VEHICLE_CAMERAS;
                break;
        }
        GLog.d(TAG, "getStatusBarShortcutsById shortcut=" + shortcut + ",statusBarShortcut=" + statusBarShortcut);
        return statusBarShortcut;
    }

    final void setShortcutText(final int shortcut, final String text, final boolean isPersistent) {
        //not used
    }

    public void onDestroy() {
        GLog.d(TAG, "onDestroy()");
        PersonalAccountManager.getInstance().unsubscribeOnPAStatusChanged(mPersonalAccountListener);
        if (mPlatformServicesManager != null) {
            if (mVehicleConfigCallback != null) {
                mPlatformServicesManager.unsubscribe(mVehicleConfigCallback);
                mVehicleConfigCallback = null;
            }
            if (mFeatureSetCallback != null) {
                mPlatformServicesManager.unsubscribe(mFeatureSetCallback);
                mFeatureSetCallback = null;
            }
            mPlatformServicesManager = null;
        }
        SubscribeAppManagerHelper.getInstance().
                unsubscribeOnDisabledByAppManagerListener(mDisabledByAppManagerListener);
    }

    private final class OverloadPropertyRunnable implements Runnable {
        private final Icon mIcon;
        private final boolean mIsPersistent;
        private final String mTargetId;
        private final boolean mIsFavoritesIcon;

        OverloadPropertyRunnable(String targetId, Icon icon,
                boolean isPersistent, boolean isFavoritesIcon) {
            mTargetId = targetId;
            mIcon = icon;
            mIsPersistent = isPersistent;
            mIsFavoritesIcon = isFavoritesIcon;
        }

        @Override
        public void run() {
            final int iconType = mIcon.getType();
            OverloadedShortcutIcon overloadedShortcutIcon = null;
            Icon shortcutIcon = null;

            if (iconType == Icon.TYPE_BITMAP) {
                final Bitmap bitmap = mIcon.getBitmap();
                if (bitmap != null) {
                    overloadedShortcutIcon = OverloadedShortcutIcon
                            .createWithBitmap(mContext, mTargetId, bitmap, mIsFavoritesIcon);
                }

            } else if (iconType == Icon.TYPE_RESOURCE) {
                final String resPackage = mIcon.getResPackage();
                final int resId = mIcon.getResId();
                overloadedShortcutIcon = OverloadedShortcutIcon
                        .createWithResource(mContext, mTargetId, resPackage, resId, mIsFavoritesIcon);
            }

            if (overloadedShortcutIcon != null) {
                shortcutIcon = overloadedShortcutIcon.loadIcon();
            }

            if (shortcutIcon != null) {
                OverloadInfo<Icon> overloadInfo;
                if (mIsFavoritesIcon) {
                    overloadInfo = new OverloadInfo<>(shortcutIcon,
                            OVERLOADED_FAVORITES_ICON_PROPERTY_NAME, mTargetId);
                } else {
                    overloadInfo = new OverloadInfo<>(shortcutIcon,
                            OVERLOADED_ICON_PROPERTY_NAME, mTargetId);
                }
                boolean isOverloaded = mShortcutsOverloadManager.applyOverload(overloadInfo, true);
                if (isOverloaded && mIsPersistent) {
                    saveOverloadedShortcutIcon(overloadedShortcutIcon);
                }
            }
        }
    }
}
