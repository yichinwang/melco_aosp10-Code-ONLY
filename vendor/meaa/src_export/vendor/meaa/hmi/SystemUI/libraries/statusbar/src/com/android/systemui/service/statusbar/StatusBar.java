/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar;

import android.annotation.Nullable;
import android.app.Fragment;
import android.app.NotificationManager;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.ContentObserver;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;

import com.android.internal.statusbar.NotificationVisibility;
import com.android.internal.statusbar.RegisterStatusBarResult;
import com.android.systemui.plugins.qs.QS;
import com.android.systemui.qs.QSFragment;
import com.android.systemui.service.statusbar.controller.KnobServiceConnection;
import com.android.systemui.service.statusbar.controller.PersonalAccountManager;
import com.android.systemui.service.statusbar.notification.NotificationsStateIconController;
import com.android.systemui.service.statusbar.utils.CarInMotionManager;
import com.android.systemui.service.statusbar.utils.IsmServiceInstanceProvider;
import com.android.systemui.service.statusbar.utils.StatusBarAppsFilter;
import com.android.systemui.service.statusbar.view.notificationlist.NotificationActivityToggle;
import com.android.systemui.statusbar.phone.AutoHideController;

import androidx.annotation.NonNull;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import android.view.WindowManagerGlobal;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import com.android.internal.statusbar.StatusBarIcon;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.fragments.FragmentHostManager;
import com.android.systemui.service.navigationbar.MeaaNavigationBarFragment;
import com.android.systemui.service.navigationbar.NavBar;
import com.android.systemui.service.navigationbar.utils.TaskNotificationProvider;
import com.android.systemui.service.statusbar.AntiTheftStateObserver.AntiTheftStateListener;
import com.android.systemui.service.statusbar.hvac.HvacDialogHelper;
import com.android.systemui.service.statusbar.meaastatusbarservice.MeaaStatusBarService;
import com.android.systemui.service.statusbar.meaastatusbarservice.SecondPartyAppService;
import com.android.systemui.service.statusbar.model.StatusBarShortcut;
import com.android.systemui.service.statusbar.notification.MeaaNotificationController;
import com.android.systemui.service.statusbar.notification.MeaaNotificationManager;
import com.android.systemui.service.statusbar.privacy.PrivacyIconController;
import com.android.systemui.service.statusbar.statusbarwindows.MeaaStatusBarWindowsManager;
import com.android.systemui.service.statusbar.statusbarwindows.blackscreen.BlackScreenWindow;
import com.android.systemui.service.statusbar.statusbarwindows.blackscreen.ScreenOffWindow;
import com.android.systemui.service.statusbar.statusbarwindows.contextualtheme.ContextualThemeAnimationManager;
import com.android.systemui.service.statusbar.statusbarwindows.disclaimer.DisclaimerManager;
import com.android.systemui.service.statusbar.statusbarwindows.shutdownanimation.ShutdownAnimationManager;
import com.android.systemui.service.statusbar.statusbarwindows.splashscreen.SplashScreenManager;
import com.android.systemui.service.statusbar.statusbarwindows.startupanimation.StartupAnimationManager;
import com.android.systemui.service.statusbar.support.MeaaSystemBars;
import com.android.systemui.service.statusbar.support.StatusBarViewsUpdater;
import com.android.systemui.service.statusbar.support.SystemBarsService;
import com.android.systemui.service.statusbar.utils.DeviceManagerServiceHelper;
import com.android.systemui.service.statusbar.utils.DisabledAppsPopupResources;
import com.android.systemui.service.statusbar.utils.GraphicUtils;
import com.android.systemui.service.statusbar.utils.Utils;
import com.android.systemui.service.statusbar.view.utils.AudioManager;
import com.android.systemui.statusbar.StatusBarState;
import com.android.systemui.statusbar.notification.NotificationEntryListener;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.phone.CollapsedStatusBarFragment;
import com.android.systemui.statusbar.phone.LightBarController;
import com.android.systemui.statusbar.phone.NavigationBarFragment;
import com.android.systemui.statusbar.policy.DeviceProvisionedController;
import com.android.systemui.statusbar.policy.UserSwitcherController;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.DisabledAppsPopupManager;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.SubscribeAppManagerHelper;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.Logger;
import com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.hmi.support.systemui.IPrivacyCallback;
import com.mitsubishielectric.ahu.hmi.support.systemui.privacy.EPrivacyPopupType;
import com.mitsubishielectric.ahu.thememanager.MeaaTheme;
import com.mitsubishielectric.ahu.thememanager.MeaaThemeManagerService;
import com.mitsubishielectric.ahu.thememanager.ThemeManagerServiceConnector;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import static android.view.Display.DEFAULT_DISPLAY;
import static com.android.systemui.service.statusbar.Constants.PopupType.ECALL_ERROR_POPUP;
import static com.android.systemui.service.statusbar.Constants.PopupType.PRIVACY_POPUP;
import static com.android.systemui.service.statusbar.StatusBarStateManager.Constants.COLLAPSE_EXPANDED_BAR_ACTION;
import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.PROJECTION_ANDROID_AUTO;
import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.PROJECTION_CAR_PLAY;
import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.PROJECTION_OFF;
import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.PROJECTION_STATUS_URI;


/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class StatusBar extends com.android.systemui.statusbar.phone.StatusBar
        implements DeviceProvisionedController.DeviceProvisionedListener {

    private static final String TAG = StatusBar.class.getSimpleName();
    private StatusBarFragment mCurrentStatusBarFragment = new StatusBarFragment();
    private StatusBarExpandedFragment mCurrentExpandedStatusBarFragment = new StatusBarExpandedFragment();
    private ExpandedStatusBarFragmentProxy mExpandedStatusBarFragmentProxy;
    private MeaaSystemBars mMeaaSystemBars;
    private MeaaFullscreenUserSwitcher mFullscreenUserSwitcher;
    private View mStatusBarPanelRootView;
    private NavigationBarFragment mNavigationBar;
    private LightBarController mLightBarController;
    private StatusBarViewsUpdater mStatusBarViewsUpdater;
    private NavBar mNavBarController;
    private MeaaStatusBarWindowsManager mMeaaWindowManager;
    private AntiTheftStateObserver mAntiTheftStateObserver = AntiTheftStateObserver.getInstance();
    private AntiTheftStateListener mAntiTheftStateListener;
    private PrivacyPopupManager mPrivacyPopupManager = PrivacyPopupManager.getInstance();
    private NotificationEntryManager mEntryManager;
    private ECallPopupManager mECallPopupManager = ECallPopupManager.getInstance();
    private int mStatusBarLeftMarginTempContainer = 0;
    private int mMarketArea;
    private PlatformServicesManager mPlatformServicesManager;
    private PlatformServicesManager.ServiceStateChangedCallback mVehicleConfigCallback;
    private PlatformServicesManager.ServiceStateChangedCallback mPopupServiceCallback;
    private PlatformServicesManager.ServiceStateChangedCallback mAudioManagerCallback;
    private final SubscribeAppManagerHelper mSubscribeAppManagerHelper = SubscribeAppManagerHelper.getInstance();
    private final DisabledAppsPopupManager mDisabledAppsPopupManager = DisabledAppsPopupManager.getInstance();
    private VehiclePowerServiceManagerHelper mVehiclePowerServiceManagerHelper;
    private final PrivacyIconController mPrivacyIconController = PrivacyIconController.getInstance();
    private final DeviceManagerServiceHelper mDeviceManagerServiceHelper = DeviceManagerServiceHelper.getInstance();
    private MeaaThemeManagerService mMeaaThemeManagerService;
    private MeaaTheme mActiveTheme;

    @Override
    public void start() {
        GLog.initLogdog(Logger.MEAA_SYSTEM_UI_FUNCTION_ID);
        GLog.d(TAG, "SystemUI start");
        initPlatformServiceManger();
        mVehiclePowerServiceManagerHelper = VehiclePowerServiceManagerHelper.getInstance();
        mVehiclePowerServiceManagerHelper.init(mContext);
        PersonalAccountManager.getInstance().init(mPlatformServicesManager);
        mStatusBarViewsUpdater = new StatusBarViewsUpdater(mContext);
        mMeaaSystemBars = new MeaaSystemBars(mContext);
        mMeaaSystemBars.setStatusBar(this);
        mExpandedStatusBarFragmentProxy = new ExpandedStatusBarFragmentProxy();
        mExpandedStatusBarFragmentProxy.setExpandedStatusBar(mCurrentExpandedStatusBarFragment);

        mEntryManager = Dependency.get(NotificationEntryManager.class);
        mSubscribeAppManagerHelper.init(mContext);
        mPrivacyIconController.init(mContext, mPlatformServicesManager);
        mDeviceManagerServiceHelper.init(mContext);
        mDisabledAppsPopupManager.init(
                mContext,
                DisabledAppsPopupResources.getLayoutIdToAppCodeMap(),
                DisabledAppsPopupResources.getCloseButtonsIds(),
                DisabledAppsPopupResources.getTextViewPopupBaseMessages()
        );
        KnobServiceConnection.getInstance().init(mContext);
        IsmServiceInstanceProvider.getInstance().init(mPlatformServicesManager);
        CarInMotionManager.getInstance().init(mContext);

        putComponent(MeaaNotificationController.class, mNotificationController);
        putComponent(StatusBarViewsUpdater.class, mStatusBarViewsUpdater);
        putComponent(MeaaSystemBars.class, mMeaaSystemBars);
        mMeaaWindowManager = new MeaaStatusBarWindowsManager(mContext);
        TaskNotificationProvider taskNotificationProvider = new TaskNotificationProvider(mContext);
        HvacDialogHelper hvacDialogHelper = new HvacDialogHelper(mContext);
        mDeviceProvisionedController.addCallback(this);

        putComponent(HvacDialogHelper.class, hvacDialogHelper);
        putComponent(TaskNotificationProvider.class, taskNotificationProvider);
        putComponent(MeaaStatusBarWindowsManager.class, mMeaaWindowManager);
        putComponent(ExpandedStatusBarFragmentProxy.class, mExpandedStatusBarFragmentProxy);
        putComponent(NotificationActivityToggle.class, new NotificationActivityToggle(mContext));

        subscribeNotifications();
        ScreenOffWindow.getInstance().init(mContext);
        BlackScreenWindow.getInstance().init(mContext);
        StartupAnimationManager.getInstance().init(mContext);
        ShutdownAnimationManager.getInstance().init(mContext);
        DisclaimerManager.getInstance().init(mContext);
        SplashScreenManager.getInstance().init(mContext);
        ContextualThemeAnimationManager.getInstance().init(mContext);
        NotificationsStateIconController.init(mContext);
        initPrivacyPopupManager();
        initECallPopupManager();
        initStatusBarViewHelper();
        initStatusBarShortcutHelper();

        mPlatformServicesManager.subscribeVehicleConfigService(mVehicleConfigCallback = binder -> {
            GLog.d(TAG, "subscribeVehicleConfigService(): binder = " + binder);
            if (binder == null) {
                return;
            }
            VehicleConfigManager.setReaderBinder(binder);
            VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
            int theme = VehicleConfig.getVehicleBrand(vehicleConfigManager);
            GLog.d(TAG, "theme=" + theme);

            mMarketArea = VehicleConfig.getMarketArea(vehicleConfigManager);
            GLog.d(TAG, "marketArea=" + mMarketArea);

            int audio = VehicleConfig.getAudioBrand(vehicleConfigManager);
            int sdars = VehicleConfig.getSDARSPresence(vehicleConfigManager);
            if (VehicleConfig.isPnetCANArchitecture(vehicleConfigManager)) {
                GLog.d(TAG, "PNET brand id=" + theme);
                theme = Utils.convertPnetBrandToAtl(theme);
                StartupAnimationManager.getInstance().setupPNetAnimation(theme, audio);
                ShutdownAnimationManager.getInstance().setupPNetAnimation(theme, audio);
            } else {
                StartupAnimationManager.getInstance().setupAtlAnimation(theme);
                ShutdownAnimationManager.getInstance().setupAtlAnimation(theme);
                GLog.d(TAG, "Atl brand id=" + theme);
            }
            SplashScreenManager.getInstance().setupLogoData(theme, audio, sdars);
            DisclaimerManager.getInstance().setupLogoData(theme);
            GLog.d(TAG, "sdars presence=" + sdars);
            GLog.d(TAG, "audio=" + audio);
            mMeaaWindowManager.onThemeReady();
        });
        mPlatformServicesManager.subscribePopupService(mPopupServiceCallback = binder -> {
            GLog.d(TAG, "subscribePopupService(): binder = " + binder);
            if (binder == null) {
                putComponent(PopupManager.class, null);
            } else {
                PopupManager.setBinder(binder);
                putComponent(PopupManager.class, PopupManager.getInstance());
            }
        });
        mPlatformServicesManager.subscribeAudioManager(mAudioManagerCallback = binder -> {
            GLog.d(TAG, "subscribeAudioManager(): binder = " + binder);
            if (binder != null) {
                AudioModeManager.setBinder(binder);
                AudioManager.getInstance().init(AudioModeManager.getInstance());
            }
        });
        ThemeManagerServiceConnector.getInstance(mContext).connect(new ThemeManagerServiceConnector.Connection() {
            @Override
            public void onServiceConnected(MeaaThemeManagerService meaaThemeManagerService) {
                mMeaaThemeManagerService = meaaThemeManagerService;
                mActiveTheme = mMeaaThemeManagerService.getActiveTheme();
                GLog.d(TAG, "MeaaThemeManagerService connected. mActiveTheme = " + mActiveTheme);
                ContextualThemeAnimationManager.getInstance().invalidateAssets();
            }

            @Override
            public void onServiceDisconnected() {
                mMeaaThemeManagerService = null;
            }
        });

        // Init container for expanded status bar fragment
        mStatusBarPanelRootView = LayoutInflater.from(mContext).
                inflate(R.layout.meaa_status_bar_panel, null);
        mMeaaWindowManager.addExpandedStatusBarView(mStatusBarPanelRootView);

        initMeaaStatusBarService();
        initSecondPartyAppService();
        super.start();
        mLightBarController = Dependency.get(LightBarController.class);

        //Setting the speed of registration of notifications.
        //Solutions to the problem of loss of notifications at a high intensity of departure.
        //The value of 50f is taken from the previous version of Android (Android N Car)

        Settings.Global.putFloat(mContext.getContentResolver(),
                Settings.Global.MAX_NOTIFICATION_ENQUEUE_RATE, 50f);

        applyWallpaper();

    }

    private void subscribeNotifications() {
        mEntryManager.addNotificationEntryListener(new NotificationEntryListener() {
            @Override
            public void onPendingEntryAdded(NotificationEntry entry) {
                addNotification(entry.notification, entry.importance);
            }

            @Override
            public void onPostEntryUpdated(NotificationEntry entry) {
                updateNotification(entry.notification, entry.importance);
            }

            @Override
            public void onEntryRemoved(
                    NotificationEntry entry,
                    NotificationVisibility visibility,
                    boolean removedByUser) {
                removeNotification(entry.notification.getKey(), entry.importance);
            }
        });
    }

    private void initStatusBarViewHelper() {
        StatusBarFragmentViewsHelper mStatusBarFragmentViewsHelper = getComponent(StatusBarFragmentViewsHelper.class) ;
        if (mStatusBarFragmentViewsHelper == null) {
            mStatusBarFragmentViewsHelper = new StatusBarFragmentViewsHelper();
            putComponent(StatusBarFragmentViewsHelper.class, mStatusBarFragmentViewsHelper);
        }
    }

    private void initStatusBarShortcutHelper() {
        StatusBarFragmentShortcutHelper mStatusBarFragmentShortcutHelper = getComponent(StatusBarFragmentShortcutHelper.class) ;
        if (mStatusBarFragmentShortcutHelper == null) {
            mStatusBarFragmentShortcutHelper = new StatusBarFragmentShortcutHelper();
            putComponent(StatusBarFragmentShortcutHelper.class, mStatusBarFragmentShortcutHelper);
        }
    }

    private void initPlatformServiceManger() {
        mPlatformServicesManager = getComponent(PlatformServicesManager.class);
        if (mPlatformServicesManager == null) {
            mPlatformServicesManager = new PlatformServicesManager(mContext.getApplicationContext());
            putComponent(PlatformServicesManager.class, mPlatformServicesManager);
        }
    }

    private void initPrivacyPopupManager() {
        mPrivacyPopupManager.init(mContext);
        mPrivacyPopupManager.setPrivacyPopupManagerListener(new PrivacyPopupManager.PrivacyPopupManagerListener() {
            @Override
            public void onShowPopup() {
                mMeaaWindowManager.enablePopup(PRIVACY_POPUP);
            }

            @Override
            public void onClosePopup() {
                mMeaaWindowManager.disablePopup(PRIVACY_POPUP);
            }
        });
    }

    private void initECallPopupManager() {
        mECallPopupManager.init(mContext);
        ECallPopupManager.ECallPopupManagerListener eCallPopupManagerListener =
                new ECallPopupManager.ECallPopupManagerListener() {
                    @Override
                    public void onPopupShowed() {
                        mMeaaWindowManager.enablePopup(ECALL_ERROR_POPUP);
                    }

                    @Override
                    public void onPopupClosed() {
                        mMeaaWindowManager.disablePopup(ECALL_ERROR_POPUP);
                    }
                };
        mECallPopupManager.setECallPopupManagerListener(eCallPopupManagerListener);
    }

    @Override
    public void onConfigChanged(Configuration newConfig) {
        super.onConfigChanged(newConfig);
        GLog.v(TAG, "configuration changed: " + mContext.getResources().getConfiguration());
        if (mNavBarController != null) {
            mNavBarController.onConfigurationChanged(newConfig);
        }
        MeaaNotificationManager.getInstance().onConfigChanged();
        if (mCurrentStatusBarFragment != null) {
            mCurrentStatusBarFragment.forceCollapse();
        }
        if (mMeaaThemeManagerService != null) {
            MeaaTheme newTheme = mMeaaThemeManagerService.getActiveTheme();
            GLog.d(TAG, "onConfigChanged() mActiveTheme: " + mActiveTheme + "; newTheme: " + newTheme);
            if (newTheme != null && !newTheme.equals(mActiveTheme)) {
                mActiveTheme = newTheme;
                ContextualThemeAnimationManager.getInstance().invalidateAssets();
            }
        } else {
            GLog.d(TAG, "onConfigChanged() mMeaaThemeManagerService == null");
        }
    }

    //This never gets called but I do not want to throw this code away.
    //Everything in MeaaSystemUI supports destruction but SystemUI itself is designed to keep
    //everything that's been created until the process is destroyed.
    public void destroy() {
        GLog.d(TAG, "destroy() " + this + " navBar " + mNavBarController);
        AudioManager.getInstance().destroy();
        mPrivacyPopupManager.onDestroy();
        mECallPopupManager.onDestroy();
        ScreenOffWindow.getInstance().tearDown();
        BlackScreenWindow.getInstance().tearDown();
        DisclaimerManager.getInstance().tearDown();
        ShutdownAnimationManager.getInstance().tearDown();
        StartupAnimationManager.getInstance().tearDown();
        SplashScreenManager.getInstance().tearDown();
        ContextualThemeAnimationManager.getInstance().tearDown();
        MeaaNotificationManager.getInstance().tearDown();
        mStatusBarViewsUpdater.onDestroy();
        mMeaaWindowManager.onDestroy();
        mVehiclePowerServiceManagerHelper = null;
        mDisabledAppsPopupManager.onDestroy(mContext);
        mSubscribeAppManagerHelper.onDestroy();
        IsmServiceInstanceProvider.getInstance().destroy();
        KnobServiceConnection.getInstance().destroy();
        CarInMotionManager.getInstance().destroy();
        if (mNavBarController != null) {
            mNavBarController.destroy();
        }
        if (mPlatformServicesManager != null) {
            if (mAudioManagerCallback != null) {
                mPlatformServicesManager.unsubscribe(mAudioManagerCallback);
            }
            if (mVehicleConfigCallback != null) {
                mPlatformServicesManager.unsubscribe(mVehicleConfigCallback);
            }
            if (mPopupServiceCallback != null) {
                mPlatformServicesManager.unsubscribe(mPopupServiceCallback);
            }
        }
        if (mAntiTheftStateObserver != null) {
            mAntiTheftStateObserver.unsubscribeAntiTheftStateListener(mAntiTheftStateListener);
        }
        PersonalAccountManager.getInstance().destroy();
    }

    private void initMeaaStatusBarService() {
        GLog.d(TAG, "initMeaaStatusBarService()");
        Intent i = new Intent(mContext, MeaaStatusBarService.class);
        mContext.startService(i);
    }

    private void initSecondPartyAppService() {
        GLog.d(TAG, "initSecondPartyAppService()");
        Intent i = new Intent(mContext, SecondPartyAppService.class);
        mContext.startService(i);
    }

    private void applyWallpaper() {
        Drawable mainBackground = mContext.getDrawable(hmi.common.resources.R.drawable.system_bg);
        int width = Resources.getSystem().getDisplayMetrics().widthPixels;
        int height = Resources.getSystem().getDisplayMetrics().heightPixels;

        Bitmap mainBackgroundBmp = GraphicUtils.createBitmapFromDrawable(mainBackground, height, width);
        try {
            WallpaperManager.getInstance(mContext).setBitmap(mainBackgroundBmp);
        } catch (IOException e) {
            GLog.d(TAG, "applyWallpaper ", e);
        }
    }

    @Override
    public void makeStatusBarView(@Nullable RegisterStatusBarResult result) {
        super.makeStatusBarView(result);
        logCurrentFragments("makeStatusBarView");

        hideAndroidNativeStatusBarFragment();
        addMeaaExpandedStatusBarFragment();
        addMeaaStatusBarFragment();

        if (mNavigationBar != null) {
            mNavigationBar.setLightBarController(mLightBarController);
        }
        registerProjectionModeSupport();
        registerAntiTheftSupport();
    }

    private void addMeaaStatusBarFragment() {
        logCurrentFragments("addMeaaStatusBarFragment");
        FragmentHostManager
                .get(mStatusBarWindow)
                .addTagListener(StatusBarFragment.TAG, (tag, fragment) -> {
                    mCurrentStatusBarFragment = (StatusBarFragment) fragment;
                }).getFragmentManager()
                .beginTransaction()
                .add(R.id.status_bar_container, mCurrentStatusBarFragment, StatusBarFragment.TAG)
                .commit();
    }

    private void addMeaaExpandedStatusBarFragment() {
        logCurrentFragments("addMeaaExpandedStatusBarFragment");
        FragmentHostManager
                .get(mStatusBarPanelRootView)
                .addTagListener(StatusBarExpandedFragment.TAG, (tag, fragment) -> {
                    mCurrentExpandedStatusBarFragment = (StatusBarExpandedFragment) fragment;
                    mExpandedStatusBarFragmentProxy.setExpandedStatusBar(mCurrentExpandedStatusBarFragment);
                }).getFragmentManager()
                .beginTransaction()
                .add(R.id.slide_layout, mCurrentExpandedStatusBarFragment, StatusBarExpandedFragment.TAG)
                .commit();
    }

    private void logCurrentFragments(String methodName) {
        GLog.d(TAG, methodName + " current fragment " + mCurrentStatusBarFragment);
        final List<Fragment> fragments = FragmentHostManager.get(mStatusBarWindow)
                .getFragmentManager().getFragments();
        GLog.d(TAG, methodName + " all added fragments " + fragments);
    }

    private void hideAndroidNativeStatusBarFragment() {
        GLog.d(TAG, "hideAndroidNativeStatusBarFragment()");
        //Hide android native statusbar fragment
        FragmentHostManager.get(mStatusBarWindow)
                .addTagListener(CollapsedStatusBarFragment.TAG, (tag, fragment) -> {
                    if (fragment instanceof CollapsedStatusBarFragment) {
                        fragment.getFragmentManager()
                                .beginTransaction()
                                .remove(fragment)
                                .commit();
                    }
                });
        FragmentHostManager.get(mStatusBarWindow)
                .addTagListener(QS.TAG, (tag, fragment) -> {
                    if (fragment instanceof QSFragment) {
                        fragment.getFragmentManager()
                                .beginTransaction()
                                .remove(fragment)
                                .commit();
                    }
                });
    }

    private void registerProjectionModeSupport() {
        mContext.getContentResolver().registerContentObserver(
                PROJECTION_STATUS_URI, true, new ContentObserver(mHandler) {
                    @Override
                    public void onChange(boolean selfChange, Uri uri) {
                        super.onChange(selfChange, uri);
                        int projectionMode = 0;
                        try {
                            projectionMode = Integer.valueOf(uri.getLastPathSegment());
                        } catch (Exception ignored) {
                        }
                        GLog.d(TAG, "Projection mode: onChange uri = " + uri);
                        if (projectionMode != PROJECTION_OFF) {
                            mCurrentStatusBarFragment.forceCollapse();
                        }
                        LocalBroadcastManager.getInstance(mContext)
                                .sendBroadcast(new Intent(COLLAPSE_EXPANDED_BAR_ACTION));
                        toggleProjectionMode(projectionMode);
                        GLog.d(TAG, "Projection mode: onChange :END: uri = " + uri);
                    }
                });
    }

    private void toggleProjectionMode(int projectionMode) {
        GLog.d(TAG, "toggleProjectionMode(): projectionMode = " + projectionMode);
        final StatusBarFragment.Mode mode = mCurrentStatusBarFragment.getMode();

        if (projectionMode == PROJECTION_ANDROID_AUTO && mode != StatusBarFragment.Mode.Projection_AA) {
            mCurrentStatusBarFragment.setMode(StatusBarFragment.Mode.Projection_AA);
            mCurrentExpandedStatusBarFragment.setMode(StatusBarFragment.Mode.Projection_AA);
            mStatusBarWindowController.setBarHeight(
                    mContext.getResources().getDimensionPixelSize(R.dimen.status_bar_docked_height));
        } else if (projectionMode == PROJECTION_CAR_PLAY && mode != StatusBarFragment.Mode.Projection_CP) {
            mCurrentStatusBarFragment.setMode(StatusBarFragment.Mode.Projection_CP);
            mCurrentExpandedStatusBarFragment.setMode(StatusBarFragment.Mode.Projection_CP);
            mStatusBarWindowController.setBarHeight(
                    mContext.getResources().getDimensionPixelSize(R.dimen.status_bar_height));
        } else if (projectionMode == PROJECTION_OFF && mode != StatusBarFragment.Mode.Normal) {
            mCurrentStatusBarFragment.setMode(StatusBarFragment.Mode.Normal);
            mCurrentExpandedStatusBarFragment.setMode(StatusBarFragment.Mode.Normal);
            mStatusBarWindowController.setBarHeight(
                    mContext.getResources().getDimensionPixelSize(R.dimen.status_bar_height));
        }

        if (projectionMode == PROJECTION_ANDROID_AUTO || projectionMode == PROJECTION_CAR_PLAY) {
            mNavBarController.populateTopActivityIfNeeded();
        }

        GLog.d(TAG, "toggleProjectionMode: end");
    }

    private void registerAntiTheftSupport() {
        mAntiTheftStateObserver.init(mPlatformServicesManager);
        GLog.i(TAG, "registerAntiTheftSupport " + mAntiTheftStateObserver);
        mAntiTheftStateObserver.subscribeAntiTheftStateListener(
                mAntiTheftStateListener = isAntiTheftEnabled -> {
            GLog.i(TAG, "isAntiTheftEnabled = " + isAntiTheftEnabled);
            if (isAntiTheftEnabled) {
                mCurrentStatusBarFragment.setAntiTheftViewVisible(true);
                mNavBarController.onAntiTheftDisabled();
            } else {
                mCurrentStatusBarFragment.setAntiTheftViewVisible(false);
                mNavBarController.onAntiTheftEnabled();
            }
        });
    }

    @Override
    protected void createNavigationBar(@Nullable RegisterStatusBarResult result) {
        try {
            GLog.d(TAG, "createNavigationBar: mNavigationBar = " + mNavigationBar);
            if (mNavigationBar != null) {
                return;
            }

            String navigationClassName = mContext.getResources().getString(R.string.config_navigationBarComponent);
            Class<?> navigationClass = Class.forName(navigationClassName); //NOSONAR
            mNavBarController = (NavBar) navigationClass.newInstance();

            mNavBarController.mContext = mContext;
            mNavBarController.mComponents = mComponents;
            mNavBarController.start();
            MeaaNavigationBarFragment.create(mContext, new FragmentHostManager.FragmentListener() {
                        @Override
                        public void onFragmentViewCreated(String tag, Fragment fragment) {
                            GLog.d(TAG, "NavBar fragment view created");
                            mNavigationBar = (MeaaNavigationBarFragment) fragment;
                            if (mLightBarController != null) {
                                mNavigationBar.setLightBarController(mLightBarController);
                            }

                            final AutoHideController autoHideController = Dependency.get(AutoHideController.class);
                            mNavigationBar.setAutoHideController(autoHideController);
                            mNavigationBar.restoreSystemUiVisibilityState();

                            mNavBarController.onNavBarFragmentViewCreated(
                                    (com.android.systemui.service.navigationbar.view.NavigationBarView)
                                    fragment.getView());
                        }

                        @Override
                        public void onFragmentViewDestroyed(String tag, Fragment fragment) {
                            GLog.d(TAG, "NavBar fragment view destroyed");
                            mNavBarController.onNavBarFragmentViewDestroyed();
                        }
                    }
            );
            mMeaaSystemBars.setNavBar(mNavBarController);
            mContext.startService(new Intent(mContext, SystemBarsService.class));
        } catch (Resources.NotFoundException | ClassNotFoundException |
                InstantiationException | IllegalAccessException e) {
            GLog.d(TAG, "addNavigationBar failed:", e);
        }

        mNavigationBarController.createNavigationBars(false /* includeDefaultDisplay */, result);
    }

    @Override
    public void onDisplayRemoved(int displayId) {
        if (displayId == DEFAULT_DISPLAY && mNavigationBar != null) {
            GLog.d(TAG, "Default display removed");
            View navigationWindow = mNavigationBar.getView().getRootView();
            WindowManagerGlobal.getInstance()
                               .removeView(navigationWindow, true /* immediate */);
            mNavigationBar = null;
        }
    }

    @Override
    protected void createUserSwitcher() {
        GLog.i(TAG, "createUserSwitcher");

        UserSwitcherController userSwitcherController = Dependency.get(UserSwitcherController.class);
        mFullscreenUserSwitcher = MeaaFullscreenUserSwitcher.getInstance();
        mFullscreenUserSwitcher.init(this, userSwitcherController, mStatusBarWindow.findViewById(R.id.keyguard_user_switcher));
        mFullscreenUserSwitcher.onUserSwitched(mDeviceProvisionedController.getCurrentUser());
    }

    private void userSwitched(int newUserId) {
        GLog.i(TAG, "userSwitched " + newUserId + " mFullscreenUserSwitcher=" + mFullscreenUserSwitcher);

        if (mFullscreenUserSwitcher != null) {
            mFullscreenUserSwitcher.onUserSwitched(newUserId);
        }
    }

    @Override
    public void onStateChanged(int newState) {
        super.onStateChanged(newState);
        GLog.i(TAG, "updateKeyguardState mFullscreenUserSwitcher = " + mFullscreenUserSwitcher + " mState = " + mState);

        if (mFullscreenUserSwitcher != null) {
            if (mState == StatusBarState.FULLSCREEN_USER_SWITCHER) {
                mFullscreenUserSwitcher.show();
            } else {
                mFullscreenUserSwitcher.hide();
            }
        }
    }

    @Override
    public void setSystemUiVisibility(int displayId, int vis, int fullscreenStackVis,
                                      int dockedStackVis, int mask, Rect fullscreenStackBounds, Rect dockedStackBounds,
                                      boolean navbarColorManagedByIme) {
        GLog.d(TAG, "setSystemUiVisibility vis:" + Integer.toBinaryString(vis));

        if (getStatusBarView() != null && getStatusBarView().getParent() != null) {
            ViewGroup statusBarContainer = (ViewGroup) getStatusBarView().getParent();

            boolean hideNavigationFlag = (vis & View.SYSTEM_UI_FLAG_HIDE_NAVIGATION) != 0;
            boolean hideStatusBarFlag = (vis & View.SYSTEM_UI_FLAG_FULLSCREEN) != 0;

            if (hideNavigationFlag && !hideStatusBarFlag) {
                removeStatusBarLeftMargin(statusBarContainer);
            } else if (!hideNavigationFlag && !hideStatusBarFlag) {
                restoreStatusBarLeftMargin(statusBarContainer);
            }
        }
        super.setSystemUiVisibility(displayId, vis, fullscreenStackVis, dockedStackVis, mask, 
                fullscreenStackBounds, dockedStackBounds, navbarColorManagedByIme);
    }

    private void removeStatusBarLeftMargin(ViewGroup statusBarContainer) {
        if (statusBarContainer == null) {
            GLog.w(TAG, "statusBarContainer == null");
            return;
        }
        if (mStatusBarLeftMarginTempContainer != 0) {
            //already stretched
            return;
        }
        GLog.d(TAG, "removeStatusBarLeftMargin()");
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) statusBarContainer.getLayoutParams();
        mStatusBarLeftMarginTempContainer = lp.leftMargin;
        lp.leftMargin = 0;
        statusBarContainer.setLayoutParams(lp);
    }

    private void restoreStatusBarLeftMargin(ViewGroup statusBarContainer) {
        if (statusBarContainer == null) {
            GLog.w(TAG, "statusBarContainer == null");
            return;
        }
        if (mStatusBarLeftMarginTempContainer == 0) {
            //already shrinked
            return;
        }
        GLog.d(TAG, "restoreStatusBarLeftMargin()");
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) statusBarContainer.getLayoutParams();
        lp.leftMargin = mStatusBarLeftMarginTempContainer;
        mStatusBarLeftMarginTempContainer = 0;
        statusBarContainer.setLayoutParams(lp);
    }

    @Override
    public int getStatusBarHeight() {
        return mContext.getResources().getDimensionPixelSize(R.dimen.status_bar_height);
    }

    private void addNotification(StatusBarNotification notification,
                                int importance) {
        GLog.d(TAG, "addNotification key=" + notification.getKey());
        String key = notification.getKey();
        if (importance < NotificationManager.IMPORTANCE_HIGH) {
            GLog.d(TAG, "No Fullscreen intent: not important enough: "
                    + key);
        }
        MeaaNotificationManager.getInstance()
                .addNotification(notification, importance);
    }

    private void updateNotification(StatusBarNotification notification, int importance) {
        GLog.d(TAG, "updateNotification key=" + notification.getKey());
        MeaaNotificationManager.getInstance()
                .updateNotification(notification, importance);
    }

    private void removeNotification(String key, int importance) {
        GLog.d(TAG, "removeNotification key=" + key);
        MeaaNotificationManager.getInstance().removeNotification(key);

        if (importance >= NotificationManager.IMPORTANCE_HIGH) {
            String[] parts = key.split("\\|");
            String packageName = parts[1];
            int id = Integer.parseInt(parts[2]);
            MeaaNotificationManager.getInstance().hidePopupNotification(packageName, id);
        }
    }

    public void addStatusBarView(String category, String slot, Bundle viewData) {
        mStatusBarViewsUpdater.addStatusBarView(category, slot, viewData);
    }

    public void removeStatusBarView(String category, String slot) {
        mStatusBarViewsUpdater.removeStatusBarView(category, slot);
    }

    public void addStatusBarTimeView(Bundle viewData, boolean show) {
        mStatusBarViewsUpdater.addStatusBarTimeView(viewData, show);
    }

    @Override
    protected boolean toggleSplitScreenMode(int metricsDockAction, int metricsUndockAction) {
        return super.toggleSplitScreenMode(metricsDockAction, metricsUndockAction);
    }

    @Override
    public void maybeEscalateHeadsUp() {

    }

/*   @Check @Override
    public boolean isPanelFullyCollapsed() {
        return false;
    }

    @Override
    protected int getMaxKeyguardNotifications(boolean recompute) {
        return 0;
    }

    }*/

/*    @Check @Override
    protected void updateNotifications() {
        mNotificationData.filterAndSort();
        MeaaNotificationManager.getInstance().updateNotifications();
    }*/


/*    @Check @Override
    protected void updateNotificationRanking(NotificationListenerService.RankingMap ranking) {
    }

    @Override
    protected void updateHeadsUp(String key, NotificationData.Entry entry, boolean shouldPeek, boolean alertAgain) {

    }

    @Override
    protected boolean isSnoozedPackage(StatusBarNotification sbn) {
        return false;
    }*/

    @Override
    public void setIcon(String slot, StatusBarIcon icon) {

    }

    @Override
    public void removeIcon(String slot) {

    }

    @Override
    public void animateExpandNotificationsPanel() {
        try {
            mCurrentStatusBarFragment.openNotificationShortcut();
        } catch (Exception e) {
            GLog.w(TAG, "Failed to animate opening notifications", e);
        }
    }

    @Override
    public void animateCollapsePanels(int flags) {

    }

    @Override
    public void animateExpandSettingsPanel(String obj) {

    }

    @Override
    public void showScreenPinningRequest(int taskId) {

    }

    @Override
    public void onCameraLaunchGestureDetected(int source) {

    }

    @Override
    public void addQsTile(ComponentName tile) {

    }

    @Override
    public void remQsTile(ComponentName tile) {

    }

    @Override
    public void clickTile(ComponentName tile) {

    }

    public void showPrivacyPopup(int type, boolean mode) {
        if (mCurrentStatusBarFragment != null) {
            final boolean isShown = type != EPrivacyPopupType.NOT_DISPLAY_VALUE && mode;
            mCurrentStatusBarFragment.activatePrivacyMode(isShown);
        }
        if (type != EPrivacyPopupType.NOT_DISPLAY_VALUE) {
            mPrivacyPopupManager.showPrivacyPopup(EPrivacyPopupType.getPopupTypeByValue(type), mode);
        }
    }

    public void cancelPrivacyPopup() {
        mPrivacyPopupManager.cancelPopup();
    }

    public void registerPrivacyCallback(IPrivacyCallback callback) {
        mPrivacyPopupManager.registerPrivacyCallback(callback);
    }

    public void setStatusBarStyle(int style, String callingAppName) {
        GLog.d(TAG, String.format(Locale.US, "setStatusBarStyle(%d, %s)",
                style, callingAppName));
        if (StatusBarAppsFilter.canStatusBarStyleBeChanged(callingAppName)) {
            StatusBarAppsFilter.saveCurrentState(callingAppName, style);
            if (mCurrentStatusBarFragment != null) {
                mCurrentStatusBarFragment.setStatusBarStyle(style);
            }
        }
    }

    @Override
    public void onUserSetupChanged() {
        userSwitched(mDeviceProvisionedController.getCurrentUser());
    }

    class ExpandedStatusBarFragmentProxy {
        private StatusBarExpandedFragment mExpandedStatusBar;
        private OnClockSettingsClickListener mOnClockSettingsClickListener;
        private StatusBarExpandedFragment.ShortcutsChangeRequestCallBack mShortcutsChangeRequestCallBack;

        private void setExpandedStatusBar(StatusBarExpandedFragment expandedStatusBar) {
            mExpandedStatusBar = expandedStatusBar;
            mExpandedStatusBar.setShortcutsChangeRequestCallBack(mShortcutsChangeRequestCallBack);
            mExpandedStatusBar.setOnClockSettingsClickListener(mOnClockSettingsClickListener);
        }

        void updateShortcutDataSet(@NonNull List<StatusBarShortcut> dataSet) {
            mExpandedStatusBar.updateShortcutDataSet(dataSet);
        }

        void updateShortcut(StatusBarShortcut item) {
            mExpandedStatusBar.updateShortcut(item);
        }

        void updateNotificationIcon() {
            mExpandedStatusBar.updateNotificationIcon();
        }

        void setOnClockSettingsClickListener(OnClockSettingsClickListener onClockSettingsClickListener) {
            mOnClockSettingsClickListener = onClockSettingsClickListener;
            mExpandedStatusBar.setOnClockSettingsClickListener(onClockSettingsClickListener);
        }

        void setShortcutsChangeRequestCallBack(StatusBarExpandedFragment.ShortcutsChangeRequestCallBack c) {
            mShortcutsChangeRequestCallBack = c;
            mExpandedStatusBar.setShortcutsChangeRequestCallBack(c);
        }

        View getRootView() {
            return mStatusBarPanelRootView;
        }

        public void setEditMode(boolean isEditMode) {
            mExpandedStatusBar.setEditMode(isEditMode);
        }

        void clearDragAndDrop() {
            mExpandedStatusBar.disableDragAndDrop();
        }
    }

    public static class Constants {
        public static final String FEATURE_SET_SERVICE_CLASS_NAME = "com.mitsubishielectric.ahu.appservice.featuresetservice.FeatureSetService";
        public static final String FEATURE_SET_SERVICE_PACKAGE = "com.mitsubishielectric.ahu.appservice.featuresetservice";
        public static final String NOTIFICATIONS_HMI_PACKAGE_NAME = "com.android.systemui.service.statusbar.notification";
        public static final String VEHICLE_SETTINGS_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.vehicle";
        public static final String EXPANDED_ITEM_MIME_TYPE = "meaa/expanded_item";
        public static final String ENGINEER_SERVICES_DISPATCH_ACTIVITY_INTENT_ACTION =
                "com.android.systemui.service.statusbar.ENGINEER_SERVICES_ACTIVITY";
        public static final String MARKET_AREA = "PROXI_MARKET_AREA";
        public static final String PROXI_COMPASS_DISPLAY = "PROXI_COMPASS_DISPLAY";
        public static final String ENGINEER_SERVICES_MODE_KEY = "engineer_services_mode";
        public static final String ENG_MODE = "engmode";
        public static final String DEALER_MODE = "dealermode";
        public static final String OVERLOADED_ICON_PROPERTY_NAME = "change_icon_property";
        public static final String OVERLOADED_FAVORITES_ICON_PROPERTY_NAME = "change_favorites_icon_property";
        public static final String HMI_RESOURCES_PACKAGE_NAME = "hmi.common.resources";
        public static final String ANTI_THEFT_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.antitheft";
        public static final String ANTI_THEFT_CLASS_NAME = "AntiTheftService";
        public static final String ANTI_THEFT_MODE_CALLED_KEY = "Antitheft_Mode_Called";
        public static final String CUSTOM_CLOCK_VIEW = "Custom_Clock_View(devices)";
        public static final String TBM_FOTA_GREY_OUT_CLICK_ACTION
                = "com.mitsubishielectric.ahu.app.appdrawer.TBM_FOTA_DISABLED_ITEM_CLICK";
        public static final String PACKAGE_PROJECTION = "com.mitsubishielectric.ahu.appservice.showprojection";
        public static final String APP_DRAWER_RESET_TAB = "APP_DRAWER_RESET_TAB";
    }

    private final MeaaNotificationController mNotificationController = new MeaaNotificationController() {
        @Override
        public void removeAllNotifications() {
            GLog.d(TAG, "removeAllNotifications");
            mNotificationListener.cancelAllNotifications();
        }

        @Override
        public void removeNotification(String tag) {
            GLog.d(TAG, "cancelNotification tag = " + tag);
            mNotificationListener.cancelNotification(tag);
        }
    };
}
