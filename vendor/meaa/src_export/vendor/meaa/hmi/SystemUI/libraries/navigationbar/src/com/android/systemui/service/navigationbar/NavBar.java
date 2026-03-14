/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.navigationbar;

import android.app.ActivityOptions;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Process;
import android.os.SystemClock;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import android.text.TextUtils;
import android.view.View;
import android.widget.RemoteViews;

import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.SystemUI;
import com.android.systemui.SystemUIApplication;
import com.android.systemui.service.navigationbar.apps.adapter.NavBarItemsAdapter;
import com.android.systemui.service.navigationbar.apps.data.ApplicationRepositoryImpl;
import com.android.systemui.service.navigationbar.apps.listener.AppClickListener;
import com.android.systemui.service.navigationbar.apps.model.NavBarItem;
import com.android.systemui.service.navigationbar.utils.GraphicUtils;
import com.android.systemui.service.navigationbar.utils.TaskNotificationProvider;
import com.android.systemui.service.navigationbar.view.NavigationBarView;
import com.android.systemui.service.statusbar.Starter;
import com.android.systemui.service.statusbar.controller.PersonalAccountManager;
import com.android.systemui.service.statusbar.controller.PersonalAccountManager.PAStatusChangeListener;
import com.android.systemui.service.statusbar.utils.Utils;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;

import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static android.content.pm.PackageManager.GET_META_DATA;
import static com.android.systemui.service.navigationbar.apps.model.NavBarItem.UNDEFINED_COLOR;
import static com.android.systemui.service.statusbar.Constants.NAVBAR_POSITION_UNKNOWN;
import static com.android.systemui.service.statusbar.StatusBar.Constants.ANTI_THEFT_CLASS_NAME;
import static com.android.systemui.service.statusbar.StatusBar.Constants.ANTI_THEFT_MODE_CALLED_KEY;
import static com.android.systemui.service.statusbar.StatusBar.Constants.ANTI_THEFT_PACKAGE_NAME;
import static com.mitsubishielectric.ahu.hmi.common.constants.SystemUIConstants.SECOND_PARTY_APPS;
import static com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport.EXTRA_MENU_BAR_ITEM_POSITION;

/**
 * Created by kluzan on 9/16/15.
 */
public final class NavBar extends SystemUI implements AppClickListener, NavigationBarView.NavBarItemsChangedListener {
    public static final String PREFS_SHOW_NAVBAR_ITEM_TITLE = "show_navbar_item_title";
    private static final String TAG = NavBar.class.getSimpleName();
    private static final String PROJECTION_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.showprojection";
    private static final String PROJECTION_CP_ICON_ACTION = "com.mitsubishielectric.ahu.appservice.smartprojection.showprojection.TOUCH_CP_ICON_ACTION";
    private static final String ACTION_LOAD_DATA = "load_data_action";
    private static final String ACTION_SAVE_DATA = "save_data_action";
    private static final String BUNDLE_EXTRA_IS_HOME_RESELECTED = "IS_HOME_RESELECTED";

    private final String[] mSkipAnimationPackagesArray = {PROJECTION_PACKAGE_NAME};
    private static final int UNDEFINED_VEHICLE_LINE_CONFIGURATION = Integer.MIN_VALUE;
    private boolean mIsAntiTheftOn;

    private NavigationBarView mNavigationBarRootView;
    private ApplicationRepositoryImpl mApplicationRepository;
    private final List<NavBarItem> mCurrentItems = new ArrayList<>();
    private final Handler mUIHandler = new Handler();
    private Handler mBackgroundHandler;
    private HandlerThread mHandlerThread;
    private final Set<OverloadedNavBarItem> mOverloadedNavBarItems = new HashSet<>();
    private Map<String, Map<String, OverloadedNavBarItem>> mItemNameWithViewInfoMap = new HashMap<>();
    private int mCurrentLineConfiguration = UNDEFINED_VEHICLE_LINE_CONFIGURATION;
    private @Nullable
    String mCurrentVehicleModel = "NOT_SPECIFIED";
    private PlatformServicesManager mPlatformServicesManager;

    private IFeatureSetService mFeatureSetService;
    private NavBarItemsAdapter mNavBarItemsAdapter;
    private final ServiceConnectionStatus mServiceConnectionStatus = new ServiceConnectionStatus();
    private PlatformServicesManager.ServiceStateChangedCallback mVehicleConfigCallback;
    private PlatformServicesManager.ServiceStateChangedCallback mFeatureSetServiceCallback;
    private Runnable mRunnableLaunchApplication;
    private boolean mIsHomeReSelected;
    private final AtomicBoolean mIsIgnoreApplications = new AtomicBoolean(false);
    private String mLastClickedAppPackage;
    private int mLastIgnoredAppPosition = NAVBAR_POSITION_UNKNOWN;
    private Runnable mRunnableStopIgnoringApplications;
    private OverloadedNavBarItem mOverloadedNavBarItemInfo;
    private TaskNotificationProvider.TopPackageChangeListener mTopPackageChangeListener =
            this::onTopPackageNameChanged;

    private final PAStatusChangeListener mPersonalAccountListener = new PAStatusChangeListener() {

        @Override
        public void onStatusChanged(int status) {
        }

        @Override
        public void onReady(boolean isReady) {
            GLog.d(TAG, String.format(Locale.US,
                    "onPersonalAccountReady() newStatus[%b]; oldStatus[%b]",
                    isReady, mServiceConnectionStatus.isPersonalAccountReady));
            mServiceConnectionStatus.isPersonalAccountReady = isReady;
            if (mServiceConnectionStatus.isPersonalAccountReady) {
                restoreNavBarItems();
            } else {
                //prevent saving data to wrong account
                mBackgroundHandler.removeCallbacksAndMessages(ACTION_SAVE_DATA);
            }
        }
    };

    @Override
    public void start() {
        GLog.d(TAG, String.format(Locale.US, "NavBar start(); this = %s", this));

        mApplicationRepository = new ApplicationRepositoryImpl(mContext);
        mApplicationRepository.setFeatureSetService(mFeatureSetService);

        if (mHandlerThread == null) {
            mHandlerThread = new HandlerThread("NavBar_HandlerThread",
                    Process.THREAD_PRIORITY_BACKGROUND);
            mHandlerThread.start();
            mBackgroundHandler = new Handler(mHandlerThread.getLooper());
        }
        initServicesConnection();
        boolean horizontalNavigationBar = GraphicUtils.isHorizontalNavigationBar(mContext);
        if (mNavBarItemsAdapter != null) {
            mNavBarItemsAdapter.onDestroy();
        }
        mNavBarItemsAdapter = new NavBarItemsAdapter(mContext, horizontalNavigationBar);

        mIsIgnoreApplications.set(false);
        subscribeTopPackageChanged(mContext.getApplicationContext());
    }

    public void destroy() {
        GLog.d(TAG, "destroy() " + this);
        PersonalAccountManager.getInstance().unsubscribeOnPAStatusChanged(mPersonalAccountListener);
    }

    private void initServicesConnection() {
        GLog.d(TAG, "initServicesConnection()");
        mPlatformServicesManager =
                SysUiServiceProvider.getComponent(mContext, PlatformServicesManager.class);
        PersonalAccountManager.getInstance().subscribeOnPAStatusChanged(mPersonalAccountListener);

        mPlatformServicesManager.subscribeFeatureSetService(mFeatureSetServiceCallback = binder -> {
            GLog.d(TAG, "subscribeFSS(): binder = " + binder);
            if (binder == null) {
                return;
            }
            mFeatureSetService = IFeatureSetService.Stub.asInterface(binder);
            if (mApplicationRepository != null) {
                GLog.d(TAG, "subscribeFSS() setFeatureSetService " + mNavigationBarRootView);
                mApplicationRepository.setFeatureSetService(mFeatureSetService);
                GLog.d(TAG, "initServicesConnection : restoreNavBarItems cause featureSetServiceInitialised");
                restoreNavBarItems();
            }
        });

        mPlatformServicesManager.subscribeVehicleConfigService(mVehicleConfigCallback = binder -> {
            GLog.d(TAG, "subscribeVehicleConfigService(): binder = " + binder);
            if (binder == null) {
                return;
            }
            VehicleConfigManager.setReaderBinder(binder);
            VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();

            final int lineConfiguration = VehicleConfig.getVehicleLine(vehicleConfigManager);
            final String vehicleModel = VehicleConfig.getVehicleModel(vehicleConfigManager);
            GLog.d(TAG, String.format(Locale.US, "config: vehicle line = %s, model = %s",
                    lineConfiguration, vehicleModel));
            if (lineConfiguration != mCurrentLineConfiguration ||
                    !Objects.equals(mCurrentVehicleModel, vehicleModel)) {
                mCurrentLineConfiguration = lineConfiguration;
                mCurrentVehicleModel = vehicleModel;
                mServiceConnectionStatus.isVehicleConfigReady = true;
                GLog.d(TAG, "initServicesConnection : restoreNavBarItems cause vehicleConfigInitialised");
                restoreNavBarItems();
            }
        });
    }

    public void onNavBarFragmentViewCreated(@NonNull NavigationBarView view) {
        GLog.d(TAG, String.format(Locale.US, "onNavBarFragmentViewCreated(%s); this = %s",
                view, this));

        mNavigationBarRootView = view;
        mNavigationBarRootView.setRecyclerViewAdapter(mNavBarItemsAdapter);
        mNavigationBarRootView.setNavBarItemsChangedListener(this);
        mNavigationBarRootView.setAppClickListener(this);

        if (!mCurrentItems.isEmpty()) {
            applyNewData(mCurrentItems);
        }

        if (mOverloadedNavBarItemInfo != null && mFeatureSetService != null) {
            mOverloadedNavBarItemInfo.updateIconView(mNavigationBarRootView);
            mOverloadedNavBarItemInfo = null;
        }
    }

    public void onNavBarFragmentViewDestroyed() {
        GLog.d(TAG, "onNavBarFragmentViewDestroyed()");
        if (mNavigationBarRootView != null) {
            mNavigationBarRootView.setNavBarItemsChangedListener(null);
            mNavigationBarRootView.setAppClickListener(null);
            mNavigationBarRootView.setRecyclerViewAdapter(null);
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        GLog.d(TAG, String.format(Locale.US,
                "onConfigurationChanged changed: %s, mNavigationBarRootView = %s",
                mContext.getResources().getConfiguration(), mNavigationBarRootView));
    }

    private void saveItems(List<NavBarItem> navBarItems) {
        GLog.d(TAG, String.format(Locale.US, "saveItems(%s)", navBarItems));

        GLog.d(TAG, String.format(Locale.US,
                "saveItems(); LineConfiguration = %s, mFeatureSetService = %s, ServiceConnectionStatus = %b",
                mCurrentLineConfiguration, mFeatureSetService, mServiceConnectionStatus.isReady()));
        if (mBackgroundHandler != null &&
                mCurrentLineConfiguration != UNDEFINED_VEHICLE_LINE_CONFIGURATION &&
                mFeatureSetService != null &&
                mServiceConnectionStatus.isReady()) {
            mBackgroundHandler.removeCallbacksAndMessages(ACTION_SAVE_DATA);
            mBackgroundHandler.postAtTime(() -> {
                GLog.d(TAG, "mBackgroundHandler.postAtTime at " + new Throwable().getStackTrace()[0].getLineNumber());
                GLog.d(TAG, String.format("Save items %s, \nSIZE = %d", navBarItems, navBarItems.size()));
                mApplicationRepository.saveApplications(navBarItems, mCurrentLineConfiguration);
            }, ACTION_SAVE_DATA, SystemClock.uptimeMillis());
        }
    }

    private void restoreNavBarItems() {
        GLog.d(TAG, String.format("restoreNavBarItems: \nmBackgroundHandler = %s, " +
                        "mIsVehicleConfigReady [%b], mIsPersonalAccountReady [%b]",
                mBackgroundHandler, mServiceConnectionStatus.isVehicleConfigReady,
                mServiceConnectionStatus.isPersonalAccountReady));

        mServiceConnectionStatus.isNavBarItemsPrepared = false;
        if (mBackgroundHandler != null &&
                mServiceConnectionStatus.isVehicleConfigReady &&
                mServiceConnectionStatus.isPersonalAccountReady &&
                mFeatureSetService != null) {
            if (mNavigationBarRootView != null) {
                mNavigationBarRootView.setNewDataIsLoading(true);
            }
            mBackgroundHandler.removeCallbacksAndMessages(ACTION_LOAD_DATA);
            mBackgroundHandler.postAtTime(() -> {
                GLog.d(TAG, "mBackgroundHandler.postAtTime() at "
                        + new Throwable().getStackTrace()[0].getLineNumber());
                final List<NavBarItem> applications = mApplicationRepository
                        .getApplications(mCurrentLineConfiguration, mCurrentVehicleModel);

                if (applications.isEmpty()) {
                    applications.addAll(mApplicationRepository.getDefaultApplications(
                            mCurrentLineConfiguration, mCurrentVehicleModel));
                    GLog.d(TAG, "saved items are empty. Use default set: " + applications);
                }
                if (mFeatureSetService != null) {
                    mServiceConnectionStatus.isNavBarItemsPrepared = true;
                }
                if (mNavigationBarRootView != null) {
                    mUIHandler.post(() -> {
                        GLog.d(TAG, "mUIHandler.post() at " +
                                new Throwable().getStackTrace()[0].getLineNumber());
                        onDataLoaded(applications);
                    });
                } else {
                    GLog.d(TAG, "restoreNavBarItems failed cause of NavigationBarRootView");
                }
            }, ACTION_LOAD_DATA, SystemClock.uptimeMillis());
        } else {
            GLog.d(TAG, "restoreNavBarItems failed cause of ready states");
        }
    }

    private void onDataLoaded(List<NavBarItem> navBarItems) {
        String logString = String.format(Locale.US, "onDataLoaded(%s); this = %s",
                navBarItems, this);
        GLog.d(TAG, logString);
        mCurrentItems.clear();
        mCurrentItems.addAll(navBarItems);
        applyNewData(navBarItems);
    }

    private void applyNewData(List<NavBarItem> navBarItems) {
        String logString = String.format(Locale.US, "applyNewData(%s); this = %s",
                navBarItems, this);
        GLog.d(TAG, logString);

        if (mNavigationBarRootView == null) {
            return;
        }
        mNavBarItemsAdapter = mNavigationBarRootView.updateAdapterWithData(
                navBarItems, mIsAntiTheftOn);
        mNavigationBarRootView.setAppClickListener(this);
        mNavigationBarRootView.setNewDataIsLoading(false);
        applyOverloadedItems();
    }

    @Override
    public void onDataSetChanged(List<NavBarItem> navBarItems) {
        String logString = String.format(Locale.US, "onDataSetChanged(%s); this = %s",
                navBarItems, this);
        GLog.d(TAG, logString);

        if (navBarItems.isEmpty()) {
            return;
        }
        mCurrentItems.clear();
        mCurrentItems.addAll(navBarItems);
        saveItems(navBarItems);
    }

    public void onAntiTheftEnabled() {
        GLog.d(TAG, String.format(Locale.US, "onAntiTheftEnabled(); this = %s", this));

        if (mIsAntiTheftOn) {
            mIsAntiTheftOn = false;
            mNavigationBarRootView.setAntiTheftMode(false);
        }
    }

    public void onAntiTheftDisabled() {
        GLog.d(TAG, String.format(Locale.US, "onAntiTheftDisabled(); this = %s", this));

        if (!mIsAntiTheftOn) {
            mIsAntiTheftOn = true;
            mNavigationBarRootView.setAntiTheftMode(true);
        }
    }

    private void launchApplication(@Nullable String applicationPackage, final int adapterPosition) {
        if (mRunnableLaunchApplication != null) {
            mBackgroundHandler.removeCallbacks(mRunnableLaunchApplication);
        }
        mRunnableLaunchApplication = createRunnableLaunchApplication(applicationPackage, adapterPosition);
        mBackgroundHandler.post(mRunnableLaunchApplication);
    }

    private Runnable createRunnableLaunchApplication(String applicationPackage, int adapterPosition) {
        return () -> {
            GLog.d(TAG, String.format(Locale.US, "launchApplication(%s, %d)",
                    applicationPackage, adapterPosition));

            final int count = mNavBarItemsAdapter != null ? mNavBarItemsAdapter.getItemCount() : 0;
            NavBarItem navBarItem = null;
            if (mNavBarItemsAdapter != null && mNavBarItemsAdapter.getData() != null) {
                navBarItem = mNavBarItemsAdapter.getData().get(adapterPosition);
            }
            if (navBarItem == null) {
                GLog.d(TAG, "launchApplication() FAIL navBarItem == null");
                return;
            }

            final int position = adapterPosition + 1;
            GLog.d(TAG, String.format(Locale.US, "launchApplication = %s, pos = %d, count = %d",
                    applicationPackage, position, count));
            if (!TextUtils.isEmpty(applicationPackage)) {
                final PackageManager packageManager = mContext.getPackageManager();
                final Intent intent;
                if (mIsAntiTheftOn && !mNavBarItemsAdapter.checkNotAntiThiefListApp(navBarItem)) {
                    intent = new Intent();
                    intent.putExtra(ANTI_THEFT_MODE_CALLED_KEY, true);
                    intent.setComponent(new ComponentName(ANTI_THEFT_PACKAGE_NAME, ANTI_THEFT_PACKAGE_NAME
                            + "." + ANTI_THEFT_CLASS_NAME));
                    mContext.startService(intent);
                    return;
                } else {
                    intent = packageManager.getLaunchIntentForPackage(applicationPackage);
                }

                if (intent != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CUPCAKE) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_NEW_TASK);
                    }

                    try {
                        //To decrease the time between CarPlay icon pressing and
                        //CarPlay launching send requestUI cmd to iPhone more
                        //early, at the same time when navigation bar starting activity.
                        if (PROJECTION_PACKAGE_NAME.equals(applicationPackage)) {
                            Starter.getInstance().sendBroadCast(mContext, new Intent(PROJECTION_CP_ICON_ACTION));
                        }
                        if (mIsHomeReSelected) {
                            intent.putExtra(BUNDLE_EXTRA_IS_HOME_RESELECTED, mIsHomeReSelected);
                        }
                        if (isSkipAnimation(applicationPackage)) {
                            GLog.w(TAG, "launchApplication skip animation:" + applicationPackage);
                            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                            Starter.getInstance().startActivity(mContext, intent);
                        } else {
                            GLog.w(TAG, "launchApplication animation:" + applicationPackage);
                            ActivityOptions options = ActivityOptions.makeCustomAnimation(mContext, R.anim.fadein, R.anim.fadeout);
                            //add position and quantity to bundle
                            final String itemPositionData = position + "/" + count;
                            intent.putExtra(EXTRA_MENU_BAR_ITEM_POSITION, itemPositionData);
                            Starter.getInstance().startActivity(mContext, intent, options.toBundle());
                        }
                    } catch (ActivityNotFoundException e) {
                        GLog.i(TAG, "not found application", e);
                    }
                } else {
                    GLog.i(TAG, "not found application");
                }
            }
        };
    }

    private boolean isSkipAnimation(String applicationPackage) {
        boolean result = false;
        for (String skipPackage : mSkipAnimationPackagesArray) {
            if (skipPackage.equals(applicationPackage)) {
                result = true;
                break;
            }
        }

        GLog.d(TAG, String.format(Locale.US, "isSkipAnimation(%s) => %b; this = %s",
                applicationPackage, result, this));

        return result;
    }

    public void startIgnoringApplicationsFor(long millis) {
        GLog.d(TAG, "startIgnoringApplicationsFor(): mRunnableStopIgnoringApplications = "
                + mRunnableStopIgnoringApplications);
        mIsIgnoreApplications.set(true);
        if (mRunnableStopIgnoringApplications != null) {
            mBackgroundHandler.removeCallbacks(mRunnableStopIgnoringApplications);
        }
        mRunnableStopIgnoringApplications = () -> {
            mRunnableStopIgnoringApplications = null;
            stopIgnoringApplications();
        };
        mBackgroundHandler.postDelayed(mRunnableStopIgnoringApplications, millis);
    }

    public void stopIgnoringApplications() {
        if (mIsIgnoreApplications.compareAndSet(true, false)) {
            GLog.d(TAG, "stopIgnoringApplications: mIsIgnoreApplications = true");
            if (mRunnableStopIgnoringApplications != null) {
                mBackgroundHandler.removeCallbacks(mRunnableStopIgnoringApplications);
                mRunnableStopIgnoringApplications = null;
            }
            if (mLastIgnoredAppPosition != NAVBAR_POSITION_UNKNOWN) {
                NavBarItem lastIgnoredNavBarItem = mNavBarItemsAdapter
                        .findItemBy(mLastIgnoredAppPosition);
                if (lastIgnoredNavBarItem != null) {
                    launchApplication(lastIgnoredNavBarItem.getPriorityPackageName(),
                            mLastIgnoredAppPosition);
                }
                mLastIgnoredAppPosition = NAVBAR_POSITION_UNKNOWN;
            }
        }
    }

    public String getLastClickedAppPackageName() {
        GLog.d(TAG, "getLastClickedAppPackageName: mLastClickedAppPackage = "
                + mLastClickedAppPackage);
        return mLastClickedAppPackage;
    }

    @Override
    public void onClickByApp(View view, NavBarItem navBarItem, int adapterPosition, boolean isHomeReSelected) {
        GLog.d(TAG, String.format(Locale.US, "onClickByApp(%s, %s, %d); this = %s",
                view, navBarItem, adapterPosition, this));

        mIsHomeReSelected = isHomeReSelected;
        // WA for ActivityView:
        if (mIsIgnoreApplications.get()) {
            GLog.d(TAG, "Application ignored, position: " + adapterPosition);
            mLastIgnoredAppPosition = adapterPosition;
        } else {
            mLastClickedAppPackage = navBarItem.getPriorityPackageName();
            launchApplication(navBarItem.getPriorityPackageName(), adapterPosition);
        }
    }

    @Override
    public void onLongClickByApp(View view, int adapterPosition) {
        GLog.d(TAG, String.format(Locale.US, "onLongClickByApp(%s, %d); this = %s",
                view, adapterPosition, this));

        mNavigationBarRootView.longClick(view, adapterPosition);
    }

    private void removeOverloadedItemIfExists(String itemId) {
        GLog.d(TAG, String.format(Locale.US, "removeOverloadedItemIfExists(%s); this = %s",
                itemId, this));

        final Iterator<OverloadedNavBarItem> iterator = mOverloadedNavBarItems.iterator();
        while (iterator.hasNext()) {
            final OverloadedNavBarItem next = iterator.next();
            if (itemId.equals(next.mItem)) {
                iterator.remove();
                GLog.d(TAG, "removeOverloadedItemIfExists() SUCCESS");
                break;
            }
        }

        GLog.d(TAG, "removeOverloadedItemIfExists() FAIL");
    }

    private void applyOverloadedItems() {
        GLog.d(TAG, String.format(Locale.US, "applyOverloadedItems(%s); this = %s",
                mOverloadedNavBarItems, this));
        if (mNavigationBarRootView == null) {
            GLog.d(TAG, "applyOverloadedItems: mNavigationBarRootView == null");
            return;
        }

        for (OverloadedNavBarItem overloadedNavBarItem : mOverloadedNavBarItems) {
            if (overloadedNavBarItem.mRemoteViews != null) {
                mNavigationBarRootView.updateItemView(overloadedNavBarItem.mItem, overloadedNavBarItem.mRemoteViews);
            } else {
                mNavigationBarRootView.updateItemIcon(
                        overloadedNavBarItem.mItem, overloadedNavBarItem.mIcon,
                        overloadedNavBarItem.mLabel, overloadedNavBarItem.mPackageToLaunch, UNDEFINED_COLOR,
                        overloadedNavBarItem.mIconResName);
            }
        }
    }

    public final void updateItemView(String item, RemoteViews remoteViews, String callingAppName) {
        GLog.d(TAG, String.format(Locale.US, "updateItemView(%s, %s, %s)",
                item, remoteViews, callingAppName));

        if (mNavigationBarRootView == null) {
            GLog.d(TAG, "updateItemView: mNavigationBarRootView == null");
            return;
        }

        OverloadedNavBarItem info = getLastReceivedViewInfo(new OverloadedNavBarItem(item, remoteViews),
                callingAppName);
        updateItem(item, info);
    }

    public final void updateItemIcon(String item, Icon icon, String label, String packageToLaunch,
                                     int color, String callingAppName, String iconResName) {
        GLog.d(TAG, String.format(Locale.US,
                "updateItemIcon(%s, %s, %s, %s, %d, %s, %s); this = %s",
                item, icon, label, packageToLaunch, color, callingAppName, iconResName, this));

        if (mNavigationBarRootView == null) {
            GLog.d(TAG, "updateItemIcon: mNavigationBarRootView == null");
        }
        if (SECOND_PARTY_APPS.contains(packageToLaunch)) {
            // Label for second party applications must be sourced from the application package
            PackageManager packageManager = mContext.getPackageManager();
            Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
            mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> apps =
                    packageManager.queryIntentActivities(mainIntent, GET_META_DATA);
            for (ResolveInfo ri : apps) {
                if (ri.activityInfo.packageName.equals(packageToLaunch)) {
                    label = ri.activityInfo.loadLabel(mContext.getPackageManager()).toString();
                    GLog.d(TAG, String.format(Locale.US, "Updated label to %s for package %s",
                            label, packageToLaunch));
                    break;
                }
            }
        }

        OverloadedNavBarItem info = getLastReceivedViewInfo(new OverloadedNavBarItem(item, icon, label,
                packageToLaunch, color, iconResName), callingAppName);
        updateItem(item, info);
    }

    private OverloadedNavBarItem getLastReceivedViewInfo(@NonNull OverloadedNavBarItem info,
                                                         String callingAppName) {
        if (!mItemNameWithViewInfoMap.containsKey(info.mItem)) {
            mItemNameWithViewInfoMap.put(info.mItem, new LinkedHashMap<>());
        }
        Map<String, OverloadedNavBarItem> appNameToNavBarItemMap =
                mItemNameWithViewInfoMap.get(info.mItem);
        if (!appNameToNavBarItemMap.containsKey(callingAppName) && !info.isEmpty()) {
            GLog.d(TAG, String.format("getLastReceivedViewInfo: add %s for app %s",
                    info, callingAppName));
            appNameToNavBarItemMap.put(callingAppName, info);
        } else {
            if (info.isEmpty()) {
                GLog.d(TAG, String.format("getLastReceivedViewInfo: remove %s for app %s",
                        info, callingAppName));
                appNameToNavBarItemMap.remove(callingAppName);
            } else {
                GLog.d(TAG, String.format("getLastReceivedViewInfo: update %s for app %s",
                        info, callingAppName));
                appNameToNavBarItemMap.replace(callingAppName, info);
            }
        }
        mItemNameWithViewInfoMap.put(info.mItem, appNameToNavBarItemMap);

        OverloadedNavBarItem resultInfo = info;
        int mapSize = appNameToNavBarItemMap.size();
        if (mapSize > 0) {
            resultInfo = (OverloadedNavBarItem) appNameToNavBarItemMap.values().toArray()[mapSize - 1];
        }

        GLog.d(TAG, String.format("getLastReceivedViewInfo: map %s, resultInfo %s",
                appNameToNavBarItemMap, resultInfo.toString()));
        return resultInfo;
    }

    private void updateItem(String item, @NonNull OverloadedNavBarItem info) {
        mUIHandler.post(() -> {
            GLog.d(TAG, "mUIHandler.post() at " + new Throwable().getStackTrace()[0].getLineNumber());
            removeOverloadedItemIfExists(item);
            mOverloadedNavBarItems.add(info);
            GLog.d(TAG, String.format("mNavigationBarRootView = %s, fss = %s",
                    mNavigationBarRootView, mFeatureSetService));
            if (mNavigationBarRootView != null && mFeatureSetService != null) {
                info.updateIconView(mNavigationBarRootView);
            } else {
                mOverloadedNavBarItemInfo = info;
            }
        });
    }

    public final void updateItemIconByRes(String item, String resName, String packageName, String packageNameToLaunch,
                                          String label, String colorResName, String callingAppName) {
        GLog.d(TAG, String.format(Locale.US, "updateItemIconByRes(%s, %s, %s, %s, %s, %s, %s); this = %s",
                item, resName, packageName, packageNameToLaunch, label, colorResName, callingAppName, this));

        int labelColor = UNDEFINED_COLOR;
        if (!TextUtils.isEmpty(packageName)) {
            Resources externalResources = Utils.getResourcesFromPackage(mContext, packageName);
            if (!TextUtils.isEmpty(colorResName)) {
                int externalResId = Utils.getResourceIdByName(mContext, packageName, colorResName, "color");
                if (externalResources != null) {
                    labelColor = externalResources.getColor(externalResId, mContext.getTheme());
                }
            }
        }
        updateItemIcon(item, null, label, packageNameToLaunch, labelColor, callingAppName, resName);
    }

    public final String getItemPosition(String item) {
        String result = null;
        if (mNavBarItemsAdapter != null) {
            final int count = mNavBarItemsAdapter.getItemCount();
            int adapterPosition = mNavBarItemsAdapter.getItemPosition(item);
            int position = ++adapterPosition;
            result = position + "/" + count;
        }

        GLog.d(TAG, String.format(Locale.US, "getItemPosition(%s) => %s; this = %s",
                item, result, this));
        return result;
    }

    public final void setCaretState(final String item, final int state) {
        GLog.d(TAG, String.format(Locale.US, "setCaretState(%s, %d); mNavBarItemsAdapter = %s, " +
                        "mNavigationBarRootView = %s; this = %s",
                item, state, mNavBarItemsAdapter, mNavigationBarRootView, this));

        if (mNavigationBarRootView != null && mNavBarItemsAdapter != null) {
            mUIHandler.post(() -> {
                GLog.d(TAG, "mUIHandler.post() at " + new Throwable().getStackTrace()[0].getLineNumber());
                mNavBarItemsAdapter.setCaretState(item, state);
            });
        }
    }

    public boolean highlightMenuBarItem(String itemPackageName) {
        boolean result = mNavBarItemsAdapter.highlightMenuBarItem(itemPackageName);

        GLog.d(TAG, String.format(Locale.US, "highlightMenuBarItem(%s) => %s; this = %s",
                itemPackageName, result, this));

        return result;
    }

    public boolean removeMenuBarItemHighlighting(String itemPackageName) {
        boolean result = mNavBarItemsAdapter.removeMenuBarItemHighlighting(itemPackageName);

        GLog.d(TAG, String.format(Locale.US, "removeMenuBarItemHighlighting(%s) => %b; this = %s",
                itemPackageName, result, this));

        return result;
    }

    private void subscribeTopPackageChanged(Context context) {
        SystemUIApplication systemUIApplication = (SystemUIApplication) context;
        TaskNotificationProvider taskNotificationProvider =
                systemUIApplication.getComponent(TaskNotificationProvider.class);
        taskNotificationProvider.subscribeTopPackageChange(mTopPackageChangeListener);
    }

    public void onTopPackageNameChanged(final String packageName, final String activityName) {
        if (mNavigationBarRootView != null) {
            mNavigationBarRootView.onTopPackageNameChanged(packageName, activityName);
        }
        if (mNavBarItemsAdapter != null) {
            mNavBarItemsAdapter.onTopPackageNameChange(packageName, activityName);
        }
    }

    public void populateTopActivityIfNeeded() {
        if (mNavBarItemsAdapter != null) {
            mNavBarItemsAdapter.populateTopActivityIfNeeded();
        }
    }

    private static class OverloadedNavBarItem {
        String mItem;
        Icon mIcon;
        String mLabel;
        String mPackageToLaunch;
        RemoteViews mRemoteViews;
        int mColor = UNDEFINED_COLOR;
        String mIconResName;

        OverloadedNavBarItem(String item, Icon icon, String label, String packageToLaunch, int color,
                             String iconResName) {
            mItem = item;
            mIcon = icon;
            mLabel = label;
            mPackageToLaunch = packageToLaunch;
            mColor = color;
            mIconResName = iconResName;
        }

        OverloadedNavBarItem(String item, RemoteViews remoteViews) {
            mItem = item;
            mRemoteViews = remoteViews;
        }

        boolean isEmpty() {
            return mIcon == null && mRemoteViews == null && mIconResName == null;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            OverloadedNavBarItem that = (OverloadedNavBarItem) o;
            return Objects.equals(mItem, that.mItem);
        }

        @Override
        public int hashCode() {
            return Objects.hash(mItem);
        }

        void updateIconView(NavigationBarView view) {
            if (mRemoteViews != null) {
                view.updateItemView(mItem, mRemoteViews);
            } else {
                view.updateItemIcon(mItem, mIcon, mLabel, mPackageToLaunch, mColor, mIconResName);
            }
        }

        @Override
        public String toString() {
            return "OverloadedNavBarItem{" +
                    "mItem='" + mItem + '\'' +
                    ", mIcon=" + mIcon +
                    ", mLabel='" + mLabel + '\'' +
                    ", mPackageToLaunch='" + mPackageToLaunch + '\'' +
                    ", mRemoteViews=" + mRemoteViews +
                    ", mColor=" + mColor +
                    ", mIconResName=" + mIconResName +
                    '}';
        }
    }

    private final class ServiceConnectionStatus {
        private boolean isPersonalAccountReady;
        private boolean isVehicleConfigReady;
        private boolean isNavBarItemsPrepared;

        boolean isReady() {
            return isPersonalAccountReady && isVehicleConfigReady && isNavBarItemsPrepared;
        }
    }
}
