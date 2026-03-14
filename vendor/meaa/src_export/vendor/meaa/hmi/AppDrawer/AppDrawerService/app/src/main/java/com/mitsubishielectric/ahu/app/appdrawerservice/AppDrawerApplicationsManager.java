/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.app.appdrawerservice;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Pair;

import com.mitsubishielectric.ahu.app.appdrawerservice.controllers.PersonalAccountManager;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.SubscribeAppManagerHelper;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.model.DisabledAppModel;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.app.appdrawerservice.controllers.AntiTheftController;
import com.mitsubishielectric.ahu.app.appdrawerservice.controllers.CarInMotionController;
import com.mitsubishielectric.ahu.app.appdrawerservice.controllers.OtaLockController;
import com.mitsubishielectric.ahu.app.appdrawerservice.data.ApplicationRepositoryImpl;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnAllApplicationsChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnApplicationsChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnPAStatusChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.RemoteOnPAStatusChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.RemotePAConnectedProfileListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Utils;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.AppLabelsResolver;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.ApplicationRepositoryUtils;
import com.mitsubishielectric.ahu.app.appdrawerservice.utils.CustomCarLineIconResolver;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static android.content.pm.PackageManager.GET_META_DATA;
import static com.mitsubishielectric.ahu.hmi.common.appsdisabler.SubscribeAppManagerHelper.DisabledByAppManagerListener;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.METADATA_CATEGORIES_KEY;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.METADATA_CATEGORIES_SEPARATOR;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.METADATA_IS_FAVORITE_KEY;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.METADATA_IS_FAVORITE_KEY2;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_AUDIO_SETTINGS;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.utils.ApplicationRepositoryUtils.FAVOURITE_APPLICATIONS_KEY;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.utils.ApplicationRepositoryUtils.MODULE_APP_DRAWER_SERVICE_ID;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.utils.ApplicationRepositoryUtils.UPDATE_STATUS_CHANGED_SUCCESSFULLY;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.utils.ApplicationRepositoryUtils.UPDATE_STATUS_NO_CHANGE;

import androidx.annotation.Nullable;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 * Updated by Artur Menchenko (artur.menchenko@globallogic.com)
 * <p>
 * This class controls the addition / removal of applications in the database of favorites and recent.
 * If successful, a popup message is created.
 * Notifies subscribers about the change of favorites and recent.
 */
public final class AppDrawerApplicationsManager {
    private static final String TAG = AppDrawerApplicationsManager.class.getSimpleName();

    private static final String SECOND_PARTY_APPS_PREFIX = "com.fca.uconnect";
    private static final String APP_MANAGER_SPLITTER = "SPLIT";
    public static final String ALL_APPS_NOTIFY_PREFIX = "ALL_APPS";
    public static final String RECENT_APPS_NOTIFY_PREFIX = "RECENT_APPS";
    public static final String FAVORITES_APPS_NOTIFY_PREFIX = "FAVORITES_APPS";
    // Strings to represent apps categories that needs to be enabled during Anti-Theft
    private static final String VEHICLE_CATEGORY = "app_drawer_content_vehicle_name";
    private static final String COMFORT_CATEGORY = "app_drawer_content_comfort_name";
    private static final String HU_VP_PACKAGE_NAME = "com.fca.uconnect.huvideoplayer";
    private static final String EMERGENCY_APP_PACKAGE = "com.fca.uconnect.sos";
    private static final String BACKGROUND_THREAD_NAME = "BACKGROUND_THREAD_NAME";
    private int mRecentAppsMaxListSize = 6; //default

    //Hold this lock first before performing any nasty operation in this class.
    private final Object mLock = new Object();

    private final RemoteCallbackList<IOnAllApplicationsChangeListener> mOnAllApplicationChangeListeners =
            new RemoteCallbackList<>();
    private final RemoteCallbackList<IOnApplicationsChangeListener> mOnFavouriteApplicationChangeListeners =
            new RemoteCallbackList<>();
    private final RemoteCallbackList<IOnApplicationsChangeListener> mOnRecentApplicationChangeListeners =
            new RemoteCallbackList<>();
    private final ExecutorService mExecutorService = Executors.newSingleThreadExecutor();

    private final Handler mH = new Handler(Looper.getMainLooper());
    private ApplicationRepositoryImpl mApplicationRepository;
    private PlatformServicesManager mPlatformServicesManager;
    private Context mContext;
    private IOnPAStatusChangeListener mRemoteOnPAStatusChangeListener;
    private RemoteOnPAStatusChangeListener.PAStatusChangeListener mPAStatusChangeListener;
    private IFeatureSetService mFeatureSetService;
    @SuppressWarnings({"FieldCanBeLocal", "unused"})
    private AntiTheftController mAntiTheftController;
    @SuppressWarnings({"FieldCanBeLocal", "unused"})
    private OtaLockController mOtaLockController;
    private RemotePAConnectedProfileListener mRemotePAConnectedProfileListener;
    private RemotePAConnectedProfileListener.PAConnectedProfileListener mLocalPAConnectedProfileListener;

    private final AtomicBoolean mIsFeatureIdsReady = new AtomicBoolean(false);
    private final AtomicBoolean mPersonalAccountReady = new AtomicBoolean(false);
    private final Object mLoadApplicationsToken = new Object();
    private boolean mIsDataInitialized = false;
    private String mPAPropertyCloudData = null;

    private final List<R1LApplication> mAllApplications = new ArrayList<>();
    private final Map<String, R1LApplication> mAppNamesToApplications = new ConcurrentHashMap<>();
    private final Set<String> mAppsAvailableByAppManager = Collections.synchronizedSet(new HashSet<>());

    /*This list contains package names that might not be present in the system.
     * These names must not be deleted from the list
     * Otherwise, temporary disabled applications or not installed yet would be erased as well.
     * */
    private final List<String> mFavouriteApplicationsPackageNames = new ArrayList<>();
    private final List<String> mRecentApplicationsNames = new ArrayList<>();

    private final Map<String, String> mCustomIconsNamesToResourceNames =
            Collections.synchronizedMap(new HashMap<>());
    private final Map<String, String> mCustomIconsNameToImageBytes =
            Collections.synchronizedMap(new HashMap<>());
    private final Map<String, String> mCustomNotificationIconsNamesToResourceNames =
            Collections.synchronizedMap(new HashMap<>());

    private TemporaryAppStatusProxy mAppManagerStatus;
    private TemporaryAppStatusProxy mAppEnableStatus;
    private TemporaryAppStatusProxy mAppAvailableStatus;
    private TemporaryAppStatusProxy mAppTBMStatus;
    private TemporaryAppStatusProxy mAppShortcutEnableStatus;

    private int[] mFeatureIds;

    private AppLabelsResolver mAppLabelsResolver;
    private CustomCarLineIconResolver mCustomCarLineIconResolver;
    private final DisabledByAppManagerListener mDisabledByAppManagerListener =
            new DisabledByAppManagerListener() {
                //This is a listener to the #SubscribeAppManagerHelper which manages interconnect with
                //custom ApplicationsManagerService.
                //ApplicationsManagerService is under responsibility of 2AppAdapter team
                //and indicates which applications should be visible to user among all installed.

                @Override
                public void onSecondPartyAppStatusChanged(DisabledAppModel disabledAppModel,
                                                          boolean shouldChangeAvailability) {
                    processNewAppStatus(disabledAppModel, shouldChangeAvailability);
                }

                @Override
                public void onAvailableAppsChanged(Set<String> appsAvailableByAppManager) {

                    synchronized (mAllApplications) {
                        for (R1LApplication app : mAllApplications) {
                            if (!appsAvailableByAppManager.contains(app.getPackageName()) &&
                                    mAppsAvailableByAppManager.contains(app.getPackageName())) {
                                //case where application was allowed earlier and now it is not
                                app.setAvailable(false);
                                GLog.d(TAG, String.format("App %s is not available by" +
                                        " appmanagerservice anymore - removing", app.getUniqueName()));
                                notifyAllApplicationsChanged(app.getUniqueName());
                            }
                        }
                    }

                    synchronized (mAppsAvailableByAppManager) {
                        mAppsAvailableByAppManager.clear();
                        mAppsAvailableByAppManager.addAll(appsAvailableByAppManager);
                    }
                }
            };
    private final CarInMotionController.CarInMotionListener mCarInMotionListener =
            this::updateApplicationByCarInMotion;

    private IDeviceManagerService mDeviceManagerService;
    private Handler mBackgroundHandler;
    private HandlerThread mHandlerThread;

    private AppDrawerApplicationsManager() {
    }

    public static AppDrawerApplicationsManager getInstance() {
        return InstanceHolder.sInstance;
    }

    void init(Context context) {
        mContext = context;
        mRecentAppsMaxListSize = mContext.getResources().getInteger(R.integer.max_apps_for_page);
        mApplicationRepository = new ApplicationRepositoryImpl(context);
        mPlatformServicesManager = new PlatformServicesManager(context);
        mCustomCarLineIconResolver = new CustomCarLineIconResolver(context, mPlatformServicesManager);
        mOtaLockController = new OtaLockController(mPlatformServicesManager);
        mAntiTheftController = new AntiTheftController(mPlatformServicesManager);
        mAppLabelsResolver = new AppLabelsResolver(context);
        CarInMotionController.getInstance().init(mPlatformServicesManager);
        SubscribeAppManagerHelper.getInstance()
                .subscribeOnDisabledByAppManagerListener(mDisabledByAppManagerListener);
        registerPackageInstallReceiver();
        subscribePersonalAccountService();
        subscribeFeatureSetService();
        subscribeDeviceManagerService();
        CarInMotionController.getInstance().add(mCarInMotionListener);
        initializeTemporaryAppStatusProxies();
    }

    private void initializeTemporaryAppStatusProxies() {
        if (mHandlerThread == null) {
            mHandlerThread = new HandlerThread(BACKGROUND_THREAD_NAME);
            mHandlerThread.start();
        }
        if (mBackgroundHandler == null) {
            mBackgroundHandler = new Handler(mHandlerThread.getLooper());
        }
        if (mAppManagerStatus == null) {
            mAppManagerStatus = new TemporaryAppStatusProxy(mBackgroundHandler, mAppStatus -> {
                mApplicationRepository.saveDisabledByAppManagerApplications(mAppStatus);
            }, (application, status) -> updateAppManagerDisablingStatus(application, status));
        }
        if (mAppAvailableStatus == null) {
            mAppAvailableStatus = new TemporaryAppStatusProxy(mBackgroundHandler, mAppStatus -> {
                mApplicationRepository.saveTemporaryAvailableUnAvailableApp(mAppStatus);
            }, (application, status) -> application.setAvailable(Boolean.parseBoolean(status)));
        }
        if (mAppTBMStatus == null) {
            mAppTBMStatus = new TemporaryAppStatusProxy(mBackgroundHandler, mAppStatus -> {
                mApplicationRepository.saveDisabledByTBMApplications(mAppStatus);
            }, (application, status) -> updateTBMDisablingStatus(application, status));
        }
        if (mAppShortcutEnableStatus == null) {
            mAppShortcutEnableStatus = new TemporaryAppStatusProxy(mBackgroundHandler, mAppStatus -> {
                mApplicationRepository.saveTemporaryEnabledDisabledAppShortcut(mAppStatus);
            }, (application, status) -> {
                application.setShortcutEnabled(Boolean.parseBoolean(status));
            });
        }
        if (mAppEnableStatus == null) {
            mAppEnableStatus = new TemporaryAppStatusProxy(mBackgroundHandler, mAppStatus -> {
                mApplicationRepository.saveTemporaryEnabledDisabledApp(mAppStatus);
            }, (application, status) -> application.setEnabled(Boolean.parseBoolean(status)));
        }
    }

    private void processNewAppStatus(DisabledAppModel app, boolean shouldChangeAvailability) {
        if (shouldChangeAvailability) {
            setApplicationAvailable(app.getPackageName(), true, false);
        }
        if (app.isAvailable()) {
            updateApplicationByAppManager(app.getPackageName(), false, 0);
        } else {
            updateApplicationByAppManager(app.getPackageName(), true, app.getErrorCode());
        }
    }

    public void removeApplicationFromFavourites(String name) {
        mFavouriteApplicationsPackageNames.remove(name);
        mApplicationRepository.saveFavoriteApplications(mFavouriteApplicationsPackageNames,
                getAllApplicationPackages());
        R1LApplication app = getApplicationByPackageName(name);
        if (app != null) {
            app.setFavorite(false);
            notifyAllApplicationsChanged(app.getUniqueName());
        }
        notifyFavouriteApplicationsChanged(name);
    }

    public void addApplicationToFavouritesToPosition(int position, String name) {
        int indexOf = mFavouriteApplicationsPackageNames.indexOf(name);
        if (indexOf == position) {
            GLog.d(TAG, "addApplicationToFavouritesToPosition() SKIP add to same position");
            return;
        }
        GLog.d(TAG, "addApplicationToFavouritesToPosition() " + position + " " + name);
        if (indexOf != -1) {
            mFavouriteApplicationsPackageNames.remove(indexOf);
        }
        mFavouriteApplicationsPackageNames.add(position, name);
        mApplicationRepository.saveFavoriteApplications(mFavouriteApplicationsPackageNames,
                getAllApplicationPackages());
        R1LApplication app = getApplicationByPackageName(name);
        if (app != null) {
            app.setFavorite(true);
            notifyAllApplicationsChanged(app.getUniqueName());
        }
        notifyFavouriteApplicationsChanged(name);
    }

    public void swapFavorites(String one, String two) {
        synchronized (mFavouriteApplicationsPackageNames) {
            Collections.swap(mFavouriteApplicationsPackageNames,
                    mFavouriteApplicationsPackageNames.indexOf(one),
                    mFavouriteApplicationsPackageNames.indexOf(two));
        }
        notifyFavouriteApplicationsChanged(null);
        mH.removeCallbacksAndMessages(mFavouriteApplicationsPackageNames);
        mH.postAtTime(() -> mApplicationRepository.saveFavoriteApplications(
                mFavouriteApplicationsPackageNames, getAllApplicationPackages()),
                mFavouriteApplicationsPackageNames, 0);
    }

    public void moveFavorite(String packageName, String packageTo) {
        synchronized (mFavouriteApplicationsPackageNames) {
            int realTargetPos = mFavouriteApplicationsPackageNames.indexOf(packageTo);
            mFavouriteApplicationsPackageNames.remove(packageName);
            mFavouriteApplicationsPackageNames.add(realTargetPos, packageName);
        }
        notifyFavouriteApplicationsChanged(null);
        mH.removeCallbacksAndMessages(mFavouriteApplicationsPackageNames);
        mH.postAtTime(() -> mApplicationRepository.saveFavoriteApplications(
                mFavouriteApplicationsPackageNames, getAllApplicationPackages()),
                mFavouriteApplicationsPackageNames, 0);
    }

    /**
     * Adds an application to the mRecentApplications fields, processes updating
     * for mOnApplicationChangeListeners
     * and saves mRecentApplications to the PersonalAccount
     *
     * @param packageName is the last started app from the AppDrawer
     */
    public final void addApplicationToRecent(String packageName) {
        GLog.d(TAG, "addApplicationToRecent() " + packageName);
        if (packageName == null || packageName.equals("")) {
            GLog.w(TAG, "Invalid package name");
            return;
        }

        if (!mRecentApplicationsNames.isEmpty() &&
                mRecentApplicationsNames.get(0).equals(packageName)) {
            //do nothing
            return;
        }

        if (mRecentApplicationsNames.contains(packageName)) {
            mRecentApplicationsNames.remove(packageName);
            mRecentApplicationsNames.add(0, packageName);
        } else {
            mRecentApplicationsNames.add(0, packageName);
            if (mRecentApplicationsNames.size() > mRecentAppsMaxListSize) {
                IntStream.range(mRecentAppsMaxListSize, mRecentApplicationsNames.size())
                        .forEach(mRecentApplicationsNames::remove);
            }
        }
        notifyRecentApplicationsChanged(packageName);
        mApplicationRepository.saveRecentApplications(mRecentApplicationsNames);
    }

    public int getFavoritesCount() {
        int result;
        synchronized (mLock) {
            result = (int) mAllApplications.stream().filter(R1LApplication::isFavorite).count();
        }
        return result;
    }

    public boolean isFavorite(String packageName) {
        return mFavouriteApplicationsPackageNames.stream().anyMatch(s -> s.equals(packageName));
    }

    public final boolean isFSSReady() {
        return mIsFeatureIdsReady.get();
    }

    public void subscribeOnAllApplicationsChanged(IOnAllApplicationsChangeListener l) {
        GLog.d(TAG, "subscribeOnAllApplicationsChanged(); listener = " + l);
        mOnAllApplicationChangeListeners.register(l);
        notifyRemoteSubscribersOnAllAppsChanged(mAllApplications, null, l);
    }

    private void notifyRemoteSubscribersOnAllAppsChanged(List<R1LApplication> allApplications,
                                                         String lastModifiedApp,
                                                         IOnAllApplicationsChangeListener lastAddedCallback) {
        synchronized (mLock) {
            GLog.d(TAG, "notifyRemoteSubscribersOnAllAppsChanged(); lastModifiedApp = " +
                    lastModifiedApp + ", lastAddedCallback = " + lastAddedCallback);
            if (lastAddedCallback == null) {
                synchronized (mOnAllApplicationChangeListeners) {
                    int count = mOnAllApplicationChangeListeners.beginBroadcast();
                    while (count > 0) {
                        count--;
                        final IOnAllApplicationsChangeListener callback =
                                mOnAllApplicationChangeListeners.getBroadcastItem(count);
                        if (callback != null) {
                            try {
                                callback.onChanged(allApplications, lastModifiedApp);
                            } catch (RemoteException ignored) {
                                GLog.w(TAG, "RemoteException");
                            }
                        }
                    }
                    mOnAllApplicationChangeListeners.finishBroadcast();
                }
            } else {
                try {
                    lastAddedCallback.onChanged(allApplications, lastModifiedApp);
                } catch (RemoteException e) {
                    GLog.d(TAG, "Notify last subscriber failed " + e.getLocalizedMessage());
                }
            }
        }
    }

    public void unsubscribeOnAllApplicationsChanged(IOnAllApplicationsChangeListener l) {
        GLog.d(TAG, "unsubscribeOnAllApplicationsChanged(); listener = " + l);
        if (l != null) {
            mOnAllApplicationChangeListeners.unregister(l);
        }
    }

    public void subscribeOnFavouriteApplicationsChanged(IOnApplicationsChangeListener l) {
        GLog.d(TAG, "subscribeOnFavouriteApplicationsChanged(); listener = " + l);
        mOnFavouriteApplicationChangeListeners.register(l);
        notifyRemoteSubscribersOnFavouriteAppsChanged(mFavouriteApplicationsPackageNames,
                null, l);
    }

    private void notifyRemoteSubscribersOnFavouriteAppsChanged(List<String> favouriteApps,
                                                               String lastModifiedAppPackage,
                                                               IOnApplicationsChangeListener lastAddedCallback) {
        synchronized (mLock) {
            GLog.d(TAG, "subscribeOnFavouriteApplicationsChanged(); lastModifiedAppPackage = "
                    + lastModifiedAppPackage + ", lastAddedCallback = " + lastAddedCallback);
            if (lastAddedCallback == null) {
                GLog.d(TAG, "lastAddedCallback == null");
                synchronized (mOnFavouriteApplicationChangeListeners) {
                    int count = mOnFavouriteApplicationChangeListeners.beginBroadcast();
                    while (count > 0) {
                        count--;
                        final IOnApplicationsChangeListener callback =
                                mOnFavouriteApplicationChangeListeners.getBroadcastItem(count);
                        if (callback != null) {
                            try {
                                callback.onChanged(favouriteApps, lastModifiedAppPackage);
                            } catch (RemoteException ignored) {
                                GLog.w(TAG, "RemoteException");
                            }
                        }
                    }
                    mOnFavouriteApplicationChangeListeners.finishBroadcast();
                }
            } else {
                GLog.d(TAG, "lastAddedCallback != null");
                try {
                    lastAddedCallback.onChanged(favouriteApps, lastModifiedAppPackage);
                } catch (RemoteException e) {
                    GLog.d(TAG, "Notify last subscriber failed " + e.getLocalizedMessage());
                }
            }
        }
    }

    public void unsubscribeOnFavouriteApplicationsChanged(IOnApplicationsChangeListener l) {
        GLog.d(TAG, "unsubscribeOnFavouriteApplicationsChanged(); listener = " + l);
        if (l == null) {
            GLog.d(TAG, "IOnApplicationsChangeListener = null, cancel unregister");
            return;
        }
        mOnFavouriteApplicationChangeListeners.unregister(l);
    }

    public void subscribeOnRecentApplicationsChanged(IOnApplicationsChangeListener l) {
        GLog.d(TAG, "subscribeOnRecentApplicationsChanged(); listener = " + l);
        mOnRecentApplicationChangeListeners.register(l);
        notifyRemoteSubscribersOnRecentAppsChanged(mRecentApplicationsNames,
                null, l);
    }

    private void notifyRemoteSubscribersOnRecentAppsChanged(List<String> recentApps,
                                                            String lastModifiedApp,
                                                            IOnApplicationsChangeListener lastAddedCallback) {
        synchronized (mLock) {
            GLog.d(TAG, "notifyRemoteSubscribersOnRecentAppsChanged(); lastModifiedApp = " +
                    lastModifiedApp + ", lastAddedCallback = " + lastAddedCallback);
            if (lastAddedCallback == null) {
                GLog.d(TAG, "lastAddedCallback == null");
                synchronized (mOnRecentApplicationChangeListeners) {
                    int count = mOnRecentApplicationChangeListeners.beginBroadcast();
                    while (count > 0) {
                        count--;
                        final IOnApplicationsChangeListener callback =
                                mOnRecentApplicationChangeListeners.getBroadcastItem(count);
                        if (callback != null) {
                            try {
                                callback.onChanged(recentApps, lastModifiedApp);
                            } catch (RemoteException ignored) {
                                GLog.w(TAG, "RemoteException");
                            }
                        }
                    }
                    mOnRecentApplicationChangeListeners.finishBroadcast();
                }
            } else {
                GLog.d(TAG, "lastAddedCallback != null");
                try {
                    lastAddedCallback.onChanged(recentApps, lastModifiedApp);
                } catch (RemoteException e) {
                    GLog.d(TAG, "Notify last subscriber failed " + e.getLocalizedMessage());
                }
            }
        }
    }

    public void unsubscribeOnRecentApplicationsChanged(IOnApplicationsChangeListener l) {
        GLog.d(TAG, "unsubscribeOnRecentApplicationsChanged(); listener = " + l);
        mOnRecentApplicationChangeListeners.unregister(l);
    }

    public final void onLocaleChanged() {
        GLog.d(TAG, "onLocaleChanged()");
        loadApplications();
    }

    public void disableApplicationsByAntiTheft() {
        GLog.d(TAG, "disableApplicationsByAntiTheft()");
        synchronized (mLock) {
            for (R1LApplication app : mAllApplications) {
                if ((!(app.getCategories().contains(Constants.APP_DRAWER_CONTENT_COMFORT_NAME)
                        || app.getCategories().contains(Constants.APP_DRAWER_CONTENT_VEHICLE_NAME)))
                        || app.getUniqueName().equals(PACKAGE_AUDIO_SETTINGS)) {
                    app.setIsDisabledByAntiTheft(true);
                }
            }
        }
        notifyAllApplicationsChanged(null);
    }

    public void enableApplicationsByAntiTheft() {
        GLog.d(TAG, "enableApplicationsByAntiTheft()");
        synchronized (mLock) {
            for (R1LApplication app : mAllApplications) {
                app.setIsDisabledByAntiTheft(false);
            }
        }
        notifyAllApplicationsChanged(null);
    }

    public void disableApplicationsByOta() {
        GLog.d(TAG, "disableApplicationsByOta()");
        synchronized (mLock) {
            for (R1LApplication app : mAllApplications) {
                if (!(app.getCategories().contains(VEHICLE_CATEGORY)
                        || app.getCategories().contains(COMFORT_CATEGORY))) {
                    app.setIsDisabledByOta(true);
                }
            }
        }
        notifyAllApplicationsChanged(null);
    }

    public void enableApplicationsByOta() {
        GLog.d(TAG, "enableApplicationsByOta()");
        synchronized (mLock) {
            for (R1LApplication app : mAllApplications) {
                app.setIsDisabledByOta(false);
            }
        }
        notifyAllApplicationsChanged(null);
    }

    public final void resetFavoritesOrder() {
        GLog.d(TAG, "resetFavoritesOrder()");
        ArrayList<R1LApplication> apps;
        synchronized (mLock) {
            apps = new ArrayList<>(mAllApplications);
        }
        apps.sort((o1, o2) -> {
            if (o1 == null || o1.getLabel() == null) {
                return -1;
            } else if (o2 == null || o2.getLabel() == null) {
                return 1;
            } else {
                return Collator.getInstance().compare(o1.getLabel(), o2.getLabel());
            }
        });
        List<String> favAppsPackages = new ArrayList<>();
        for (R1LApplication app : apps) {
            if (mFavouriteApplicationsPackageNames.contains(app.getPackageName())) {
                favAppsPackages.add(app.getPackageName());
            }
        }
        //Add those applications that are currently missing but may be available some time later.
        for (String appPackage : mFavouriteApplicationsPackageNames) {
            if (!favAppsPackages.contains(appPackage)) {
                favAppsPackages.add(appPackage);
            }
        }
        mH.removeCallbacksAndMessages(mFavouriteApplicationsPackageNames);
        mH.postAtTime(() -> mApplicationRepository.saveFavoriteApplications(
                favAppsPackages, getAllApplicationPackages()), favAppsPackages, 0);
    }

    public final void reloadAll() {
        loadApplications();
    }

    private R1LApplication getApplicationByPackageName(String packageName) {
        synchronized (mAllApplications) {
            for (R1LApplication app:mAllApplications) {
                if (app.getPackageName().equals(packageName)) {
                    return app;
                }
            }
        }
        return null;
    }

    private R1LApplication getApplicationByClassName(String appName) {
        return mAppNamesToApplications.get(appName);
    }

    private List<String> getAllApplicationPackages() {
        List<String> allAppsPackages = mAllApplications
                .stream()
                .map(R1LApplication::getPackageName)
                .collect(Collectors.toList());
        return allAppsPackages;
    }

    void updateApplicationByAppManager(String appPackage, boolean isDisable, int errorCode) {
        GLog.d(TAG, "updateApplicationByAppManager(); appPackage = " + appPackage +
                ", isDisable = " + isDisable + ", errorCode = " + errorCode);
        if (isDataInitialized()) {
            GLog.d(TAG, "isDataInitialized");
            List<R1LApplication> applicationsWithRequestedPackage = new ArrayList<>();
            synchronized (mAllApplications) {
                for (R1LApplication app : mAllApplications) {
                    if (app.getPackageName().equals(appPackage)) {
                        applicationsWithRequestedPackage.add(app);
                    }
                }
            }
            for (R1LApplication application : applicationsWithRequestedPackage) {
                if (application == null || application.isDisabledByAppManager() == isDisable
                        && application.getAppManagerErrorCode() == errorCode) {
                    if (Utils.isDebug(TAG)) {
                        GLog.d(TAG, "enableApplicationByAppManager: SKIP" + application);
                    }
                    return;
                }
                GLog.d(TAG, "enableApplicationByAppManager: " + appPackage);
                application.setIsDisabledByAppManager(isDisable);
                application.setAppManagerErrorCode(errorCode);
                notifyAllApplicationsChanged(application.getUniqueName());
            }
        } else {
            GLog.d(TAG, "updateApplicationByAppManager() data is not initialized");
        }

        String newValue = makeAppManagerString(isDisable, errorCode);
        mAppManagerStatus.setAndUpdateRepository(appPackage, newValue);
    }

    void updateApplicationByCarInMotion(boolean isCarInMotion) {
        GLog.i(TAG, "updateApplicationByCarInMotion: isCarInMotion = " + isCarInMotion);
        if (isDataInitialized()) {
            R1LApplication app = getApplicationByClassName(HU_VP_PACKAGE_NAME);
            if (app != null) {
                app.setDisabledByCarInMotion(isCarInMotion);
                notifyAllApplicationsChanged(app.getUniqueName());
            }
        }
    }

    /**
     * Set {@link R1LApplication#setTBMEnableCode(int)} for apps from
     * {@link com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.TBMAppsStatusManager#TBM_APPS}
     * to send broadcast each time disabled by TBM app is pushed.
     */
    public void setApplicationEnabledByTBM(String packageName, int enableCode) {
        GLog.d(TAG, "setApplicationEnabledByTBM(); packageName = " + packageName +
                ", enableCode = " + enableCode);
        if (isDataInitialized()) {
            List<R1LApplication> applicationsWithRequestedPackage = new ArrayList<>();
            synchronized (mAllApplications) {
                for (R1LApplication app : mAllApplications) {
                    if (app.getPackageName().equals(packageName)) {
                        applicationsWithRequestedPackage.add(app);
                    }
                }
            }
            for (R1LApplication application: applicationsWithRequestedPackage) {
                application.setTBMEnableCode(enableCode);
                notifyAllApplicationsChanged(application.getUniqueName());
            }
        } else {
            GLog.d(TAG, "setApplicationEnabledByTBM() data is not initialized");
        }
        mAppTBMStatus.setAndUpdateRepository(packageName, String.valueOf(enableCode));
    }

    public void startDeviceManager(String name) {
        GLog.d(TAG, "startDeviceManager() name = " + name);
        try {
            mDeviceManagerService.launchDeviceManager(name);
        } catch (RemoteException e) {
            GLog.i(TAG, "RemoteException:" +
                    " mDeviceManagerService.startDeviceManager");
        }
    }

    private void subscribeFeatureSetService() {
        GLog.d(TAG, "subscribeFeatureSetService()");
        mPlatformServicesManager.subscribeFeatureSetService(binder -> {
            GLog.d(TAG, "subscribeFeatureSetService binder = " + binder);
            if (binder != null) {
                mFeatureSetService = IFeatureSetService.Stub.asInterface(binder);
                tryLoadFeatureIds();
            }
        });
    }

    private void subscribeDeviceManagerService() {
        GLog.d(TAG, "subscribeDeviceManager()");
        mPlatformServicesManager.subscribeDeviceManager(binder -> {
            GLog.d(TAG, "subscribeDeviceManager binder = " + binder);
            if (binder != null) {
                mDeviceManagerService = IDeviceManagerService.Stub.asInterface(binder);
            }
        });
    }

    private void subscribePersonalAccountService() {
        GLog.d(TAG, "subscribePersonalAccountService()");
        mPAStatusChangeListener = new RemoteOnPAStatusChangeListener.PAStatusChangeListener() {
            @Override
            public void onStatusChanged(int status) {
            }

            @Override
            public void onReady(boolean isReady) {
                GLog.d(TAG, "onPersonalAccountReady() newStatus: " + isReady +
                        "; oldStatus: " + mPersonalAccountReady.get());
                if (isReady) {
                    mPersonalAccountReady.set(true);
                    if (!mIsFeatureIdsReady.get()) {
                        tryLoadFeatureIds();
                    } else {
                        loadApplications();
                    }
                }
            }
        };

        mRemoteOnPAStatusChangeListener = new RemoteOnPAStatusChangeListener(mPAStatusChangeListener);
        PersonalAccountManager.getInstance()
                .subscribeOnPAStatusChanged(mRemoteOnPAStatusChangeListener);

        mLocalPAConnectedProfileListener =
                new RemotePAConnectedProfileListener.PAConnectedProfileListener() {
                    @Override
                    public void notifyProfilePropertyChangeFromCloud(String profilePropertyData) {
                        handleProfilePropertyChangeFromCloud(profilePropertyData);
                    }

                    @Override
                    public void notifyProfilePropertyChanges(int type) {
                        // Currently changes are already being saved on
                        // notifyProfilePropertyChangeFromCloud but according to requirement
                        // user should see changes after notifyProfilePropertyChanges is called.
                        // As we don't expect any changes from user between this method calls
                        // notifyProfilePropertyChanges may be ignored
                        mH.postAtTime(() -> {
                            notifyAllApplicationsChanged(null);
                            notifyFavouriteApplicationsChanged(null);
                        }, SystemClock.uptimeMillis());
                    }
                };
        mRemotePAConnectedProfileListener = new RemotePAConnectedProfileListener(
                mLocalPAConnectedProfileListener);
        PersonalAccountManager.getInstance().subscribePAConnectedProfileListener(
                mRemotePAConnectedProfileListener);
    }

    private void handleProfilePropertyChangeFromCloud(String profilePropertyData) {
        if (!PersonalAccountManager.getInstance().isPersonalAccountUtilInterfaceReady()) {
            GLog.d(TAG, "handleProfilePropertyChangeFromCloud: " +
                    "mPersonalAccountUtilInterface is null");
            return;
        }

        boolean isFavoritesChangeInProperties = false;
        try {
            isFavoritesChangeInProperties =
                    (new JSONObject(profilePropertyData))
                            .has(FAVOURITE_APPLICATIONS_KEY);
        } catch (JSONException e) {
            GLog.d(TAG, "Json exception on reading profilePropertyData");
        }

        try {
            PersonalAccountManager.getInstance().notifyKeyValueChange(
                    MODULE_APP_DRAWER_SERVICE_ID,
                    isFavoritesChangeInProperties
            );
        } catch (RemoteException e) {
            GLog.d(TAG, "RemoteException:" +
                    " mPersonalAccountUtilInterface.notifyKeyValueChange");
            return;
        }

        if (!isFavoritesChangeInProperties) {
            GLog.d(TAG, "handleProfilePropertyChangeFromCloud: " +
                    "favorites data is not in properties, nothing to change");
            return;
        }

        synchronized (mLock) {
            if (!isDataInitialized()) {
                mPAPropertyCloudData = profilePropertyData;
                return;
            }
        }
        updateFromPAPropertyData(profilePropertyData);
    }

    private void updateFromPAPropertyData(final String profilePropertyData) {
        if (isDataInitialized()) {
            Runnable updateFavoritesOnCloudChange = () -> {
                GLog.d(TAG, "updateFromPAPropertyData()");
                boolean isFavoriteChanged = false;
                try {
                    JSONObject cloudFavoritesData = new JSONObject(
                            (new JSONObject(profilePropertyData))
                            .getString(FAVOURITE_APPLICATIONS_KEY));
                    Pair<List<String>, List<String>> favoritesSplitLists =
                            ApplicationRepositoryUtils.convertPAFavoritesToSplitLists(
                                    cloudFavoritesData);
                    for (String favoritedAppPackage: favoritesSplitLists.first) {
                        R1LApplication app = getApplicationByPackageName(favoritedAppPackage);
                        if (app != null) {
                            if (!app.isFavorite()) {
                                app.setFavorite(true);
                                mFavouriteApplicationsPackageNames.add(favoritedAppPackage);
                                isFavoriteChanged = true;
                            }
                        }
                    }

                    for (String unfavoritedAppPackage: favoritesSplitLists.second) {
                        R1LApplication app = getApplicationByPackageName(unfavoritedAppPackage);
                        if (app != null) {
                            if (app.isFavorite()) {
                                app.setFavorite(false);
                                mFavouriteApplicationsPackageNames.remove(unfavoritedAppPackage);
                                isFavoriteChanged = true;
                            }
                        }
                    }

                    mApplicationRepository.saveFavoriteApplications(
                            mFavouriteApplicationsPackageNames, getAllApplicationPackages());

                    if (isFavoriteChanged) {
                        notifyAllApplicationsChanged(null);
                        notifyFavouriteApplicationsChanged(null);
                    }
                } catch (JSONException e) {
                    GLog.d(TAG, "Json exception on reading profilePropertyData");
                }

                final int favoritesChangedStatus = isFavoriteChanged?
                        UPDATE_STATUS_CHANGED_SUCCESSFULLY : UPDATE_STATUS_NO_CHANGE;
                try {
                    PersonalAccountManager.getInstance().notifyProfilePropertyChangeStatus(
                            MODULE_APP_DRAWER_SERVICE_ID, favoritesChangedStatus);
                } catch (RemoteException e) {
                    GLog.d(TAG, "updateFromPAPropertyData: remote exception on " +
                            "mPersonalAccountUtilInterface.notifyProfilePropertyChangeStatus");
                }
            };
            mH.postAtTime(updateFavoritesOnCloudChange, SystemClock.uptimeMillis());
        }
    }

    private void tryLoadFeatureIds() {
        GLog.d(TAG, "tryLoadFeatureIds()");
        if (!mPersonalAccountReady.get()) {
            GLog.d(TAG, "mPersonalAccountReady == false");
            return;
        }
        if (mFeatureSetService == null) {
            GLog.d(TAG, "mFeatureSetService == null");
            return;
        }

        mExecutorService.execute(() -> {
            if (mIsFeatureIdsReady.get()) {
                return;
            }
            Set<Integer> resultList = new TreeSet<>();
            long start = System.currentTimeMillis();
            for (FeatureSet feature : FeatureSet.values()) {
                try {
                    if (mFeatureSetService.isAvailable(feature.getFeatureId())) {
                        resultList.add(feature.getFeatureId());
                    }
                } catch (RemoteException e) {
                    GLog.w(TAG, "RemoteException: mFeatureSetService.isAvailable()");
                }
            }
            GLog.i(TAG, "Reading features took: " + (System.currentTimeMillis() - start));
            LinkedList<String> featuresLogList = new LinkedList<>();
            for (Integer fi : resultList) {
                featuresLogList.add(Integer.toHexString(fi));
            }
            GLog.d(TAG, "Features list: " + featuresLogList.toString());
            if (!resultList.isEmpty()) {
                List<Integer> features = new ArrayList<>(resultList);
                mFeatureIds = features.stream().mapToInt(i -> i).toArray();
            } else {
                GLog.w(TAG, "FeatureSetService did not return any feature ids");
            }
            mIsFeatureIdsReady.set(true);
            loadApplications();
        });
    }

    private void loadApplications() {
        mH.removeCallbacksAndMessages(mLoadApplicationsToken);
        mH.postAtTime(getLoadApplicationsRunnable(), mLoadApplicationsToken,
                SystemClock.uptimeMillis());
    }

    private Runnable getLoadApplicationsRunnable() {
        return () -> {
            mH.removeCallbacksAndMessages(mLoadApplicationsToken);
            mIsDataInitialized = false;
            if (!mIsFeatureIdsReady.get()) {
                return;
            }
            synchronized (mLock) {
                long currentTime = System.currentTimeMillis();
                List<R1LApplication> list = mApplicationRepository.getFirstPartyApplications();
                loadAllowedByFssApps(list);
                loadSecondPartyApps(list);
                loadAvailableByAppManagerApps(list);
                mAppLabelsResolver.resolveAppLabels(list, mFeatureIds);
                loadFavouriteApps(list,
                        mApplicationRepository.getFavouriteApplicationsPackageNames());
                loadRecentApps(list, mApplicationRepository.getRecentApplicationsPackageNames());
                loadPackagesToIconResourceNames(list,
                        mApplicationRepository.getPackagesToIconResourceNames(),
                        mApplicationRepository.getPackagesNotificationsToIconResourceNames());
                loadApplicationsImages(list, mApplicationRepository.getApplicationsImages());
                mCustomCarLineIconResolver.resolveOverriddenAppImages(list);
                loadTemporaryAvailableUnAvailableApp(list,
                        mApplicationRepository.getTemporaryAvailableUnAvailableApp());
                loadTemporaryEnabledDisabledApp(list,
                        mApplicationRepository.getTemporaryEnabledDisabledApp());
                loadTemporaryEnabledDisabledAppShortcut(list,
                        mApplicationRepository.getTemporaryEnabledDisabledAppShortcut());
                loadDisabledByAppManagerApps(list,
                        mApplicationRepository.getDisabledByAppManagerApplications());
                loadDisabledByTBMApps(list,
                        mApplicationRepository.getDisabledByTBMApplications());
                loadApplicationsByCategories(list,
                        mApplicationRepository.getApplicationsByCategories());
                GLog.d(TAG, "Applications are loaded, took "
                        + (System.currentTimeMillis() - currentTime) + " ms");
                mIsDataInitialized = true;
                mOtaLockController.reloadState();
                mAntiTheftController.reloadState();
                notifyFavouriteApplicationsChanged(null);
                notifyRecentApplicationsChanged(null);
                notifyAllApplicationsChanged(null);
                updateApplicationByCarInMotion(CarInMotionController.getInstance().isCarInMotion());
            }

            if (mPAPropertyCloudData != null) {
                updateFromPAPropertyData(mPAPropertyCloudData);
                mPAPropertyCloudData = null;
            }
        };
    }

    private void loadAvailableByAppManagerApps(List<R1LApplication> applications) {
        GLog.d(TAG, "loadAvailableByAppManagerApps()");
        GLog.d(TAG, "Available by AppManager: " + mAppsAvailableByAppManager.toString());
        for (R1LApplication app : applications) {
            if (mAppsAvailableByAppManager.contains(app.getPackageName())) {
                app.setAvailable(true);
            }
        }
    }

    private void loadAllowedByFssApps(List<R1LApplication> list) {
        GLog.d(TAG, "loadAllowedByFssApps()");
        //Match predefined applications against featureIds allowed by Feature Set
        //Service. Filter entries without match.
        ArrayList<R1LApplication> allowedByFSS = new ArrayList<>();
        list.forEach((application -> {
            for (int featureId : mFeatureIds) {
                if (featureId == application.getFeatureId()) {
                    allowedByFSS.add(application);
                }
            }
        }));
        list.clear();
        list.addAll(allowedByFSS);
        GLog.d(TAG, "First party applications allowed by fss: "
                + allowedByFSS.size());
    }

    private void loadSecondPartyApps(List<R1LApplication> applications) {
        GLog.d(TAG, "loadSecondPartyApps()");
        //Query package manager for all available activities with action MAIN and
        //category CATEGORY_LAUNCHER.
        PackageManager packageManager = mContext.getPackageManager();
        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps =
                packageManager.queryIntentActivities(mainIntent, GET_META_DATA);

        List<R1LApplication> secondPartyApplications = new LinkedList<>();

        for (ResolveInfo ri : apps) {
            GLog.d(TAG, ri.toString());
            boolean shouldAddPackage = true;
            for (R1LApplication app : applications) {
                if (app.getUniqueName().equals(ri.activityInfo.packageName)) {
                    //Discard adding installed application if it is matched
                    //with predefined one
                    shouldAddPackage = false;
                    break;
                }
            }
            if (!shouldAddPackage) {
                continue;
            }
            R1LApplication app2ndParty = createNewApplication(ri.activityInfo, false);
            if (app2ndParty != null) {
                secondPartyApplications.add(app2ndParty);
            } else {
                GLog.d(TAG, "app2ndParty = null, info " + ri.activityInfo.name);
            }
        }
        applications.addAll(secondPartyApplications);
        buildAllApplication(applications);
    }

    private void loadFavouriteApps(List<R1LApplication> applications, List<String> strings) {
        GLog.d(TAG, "loadFavouriteApps()");
        //Fill out the favourite packages list
        synchronized (mFavouriteApplicationsPackageNames) {
            mFavouriteApplicationsPackageNames.clear();
            mFavouriteApplicationsPackageNames.addAll(strings);
        }
        GLog.d(TAG, "Favorite applications: "
                + mFavouriteApplicationsPackageNames.toString());

        //Apply favourite flag for each application
        applications.forEach((application) -> {
            if (strings.contains(application.getPackageName())) {
                application.setFavorite(true);
            }
        });
    }

    private void loadRecentApps(List<R1LApplication> applications, List<String> strings) {
        GLog.d(TAG, "loadRecentApps()");
        //Restore recent applications
        synchronized (mRecentApplicationsNames) {
            mRecentApplicationsNames.clear();
            mRecentApplicationsNames.addAll(strings);
        }
        GLog.d(TAG, "Recent applications: "
                + mRecentApplicationsNames.toString());
    }

    private void loadPackagesToIconResourceNames(
            List<R1LApplication> applications, Map<String, String> packageNameToImageResName,
            Map<String, String> packageNameNotificationsToImageResName) {
        GLog.d(TAG, "loadPackagesToIconResourceNames()");
        //Apply custom image resources if any available
        packageNameToImageResName.keySet().forEach((packageName) -> {
            if (!mCustomIconsNamesToResourceNames.containsKey(packageName)) {
                mCustomIconsNamesToResourceNames.put(
                        packageName, packageNameToImageResName.get(packageName));
            }
        });
        packageNameNotificationsToImageResName.keySet().forEach((packageName) -> {
            if (!mCustomNotificationIconsNamesToResourceNames.containsKey(packageName)) {
                mCustomNotificationIconsNamesToResourceNames.put(
                        packageName, packageNameNotificationsToImageResName.get(packageName));
            }
        });

        mCustomIconsNamesToResourceNames.forEach((name, resName) -> {
            for (R1LApplication app : applications) {
                if (app.getUniqueName().equals(name)) {
                    app.setTemporaryImageRes(resName);
                }
            }
        });

        mCustomNotificationIconsNamesToResourceNames.forEach((name, resName) -> {
            for (R1LApplication app : applications) {
                if (app.getUniqueName().equals(name)) {
                    app.setImageNotificationRes(resName);
                }
            }
        });
        GLog.d(TAG, "Custom icons resources: "
                + mCustomIconsNamesToResourceNames.toString());
    }

    private void loadApplicationsImages(List<R1LApplication> applications,
                                        Map<String, String> nameToImageData) {
        GLog.d(TAG, "loadApplicationsImages()");
        //Apply custom image data if any available
        nameToImageData.keySet().forEach((appName) ->
                applications.forEach((application -> {
                    if (application.getUniqueName().equals(appName)) {
                        if (!mCustomIconsNameToImageBytes.containsKey(appName)) {
                            mCustomIconsNameToImageBytes.put(appName,
                                    nameToImageData.get(appName));
                        }
                        application.setTemporaryImageData(Utils.decodeBitmapFromByteArray(
                                Base64.getDecoder().decode(mCustomIconsNameToImageBytes.get(appName))));
                        GLog.d(TAG, "Added custom image data for " + appName);
                    }
                })));
    }

    private void loadTemporaryAvailableUnAvailableApp(
            List<R1LApplication> applications, Map<String, String> map) {
        GLog.d(TAG, "loadTemporaryAvailableUnAvailableApp()");
        //Restore applications temporary available/unavailable
        mAppAvailableStatus.restoreAppStatus(map, mAppNamesToApplications);
        GLog.d(TAG, "Custom availability: " + map.toString());
    }

    private void loadTemporaryEnabledDisabledApp(
            List<R1LApplication> applications, Map<String, String> map) {
        GLog.d(TAG, "loadTemporaryEnabledDisabledApp()");
        mAppEnableStatus.restoreAppStatus(map, mAppNamesToApplications);
        GLog.d(TAG, "Custom enableability: " + map.toString());
    }

    private void loadTemporaryEnabledDisabledAppShortcut(
            List<R1LApplication> applications, Map<String, String> map) {
        mAppShortcutEnableStatus.restoreAppStatus(map, mAppNamesToApplications);
        GLog.d(TAG, "Custom shortcut enableability: " + map.toString());
    }

    private void loadDisabledByAppManagerApps(List<R1LApplication> applications,
                                              Map<String, String> map) {
        GLog.d(TAG, "loadDisabledByAppManagerApps()");
        mAppManagerStatus.restoreAppStatus(map, mAppNamesToApplications);
    }

    private void loadDisabledByTBMApps(List<R1LApplication> applications,
                                       Map<String, String> map) {
        GLog.d(TAG, "loadDisabledByTBMApps()");
        //The result map may contain values like "trueSPLIT0"
        //if HU has been updated without factory reset. See CACAQ-13407
        boolean result = map.entrySet().removeIf(e -> e.getValue().contains(APP_MANAGER_SPLITTER));
        if (result) {
            GLog.d(TAG, "Old values removed, disabled by TBM: " + map.toString());
            mApplicationRepository.saveDisabledByTBMApplications(map);
        }
        mAppTBMStatus.restoreAppStatus(map, mAppNamesToApplications);
        GLog.d(TAG, "Disabled by TBM: " + map.toString());
    }

    private void loadApplicationsByCategories(List<R1LApplication> applications,
                                              Map<String, String[]> map) {
        GLog.d(TAG, "loadApplicationsByCategories()");
        //Apply proper categories to each application
        for (R1LApplication app : applications) {
            //Get predefined categories for each application
            List<String> categories = new ArrayList<>();
            map.keySet().forEach(s -> {
                        String[] appsOfCategory = map.get(s);
                        for (String appName : appsOfCategory) {
                            if (appName.equals(app.getPackageName())) {
                                categories.add(s);
                            }
                        }
                    }
            );
            if (categories.isEmpty()) {
                //Application's package name is not mentioned under any category - try
                //read manifest first.
                String[] categoriesFromManifest =
                        parseCategoryMetaData(app.getPackageName());
                if (categoriesFromManifest != null &&
                        categoriesFromManifest.length > 0) {
                    categories.addAll(Arrays.asList(categoriesFromManifest));
                } else {
                    //Add single category Other
                    categories.add(Constants.CATEGORY_OTHER);
                }
            }
            app.setCategories(categories);
            GLog.d(TAG, "Set categories: " + app.getUniqueName() + " " +
                    categories.toString());
        }
    }

    private void buildAllApplication(List<R1LApplication> list) {
        GLog.d(TAG, "buildAllApplication()");
        synchronized (mLock) {
            mAllApplications.clear();
            mAppNamesToApplications.clear();
            for (R1LApplication application : list) {
                mAllApplications.add(application);
                mAppNamesToApplications.put(application.getUniqueName(), application);
            }
        }
    }

    private String makeAppManagerString(boolean isDisable, int code) {
        return isDisable + APP_MANAGER_SPLITTER + code;
    }

    private boolean extractAppManagerIsDisabled(String enablerString) {
        return Boolean.parseBoolean(enablerString.split(APP_MANAGER_SPLITTER)[0]);
    }

    private int extractErrorCode(String enablerString) {
        return Integer.parseInt(enablerString.split(APP_MANAGER_SPLITTER)[1]);
    }

    private void registerPackageInstallReceiver() {
        GLog.d(TAG, "registerPackageInstallReceiver()");
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(Intent.ACTION_PACKAGE_ADDED);
        intentFilter.addAction(Intent.ACTION_PACKAGE_REMOVED);
        intentFilter.addAction(Intent.ACTION_PACKAGE_CHANGED);
        intentFilter.addDataScheme("package");
        mContext.registerReceiver(mPackageInstallReceiver, intentFilter);
    }

    private final BroadcastReceiver mPackageInstallReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action == null || intent.getData() == null) {
                GLog.d(TAG, "Malformed intent");
                return;
            }
            String packageName = intent.getData().getEncodedSchemeSpecificPart();
            if (action.equals(Intent.ACTION_PACKAGE_ADDED)) {
                GLog.d(TAG, "Add package: " + packageName);

                PackageManager packageManager = mContext.getPackageManager();
                Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
                mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
                List<ResolveInfo> apps =
                        packageManager.queryIntentActivities(mainIntent, GET_META_DATA);
                for (ResolveInfo ri : apps) {
                    if (ri.activityInfo.packageName.equals(packageName)) {
                        //Discard adding installed application if it is not whitelisted by
                        //AppManager
                        R1LApplication app = createNewApplication(ri.activityInfo, true);
                        if (app!=null && mAppsAvailableByAppManager.contains(app.getPackageName()
                                /*AppManager provides package names only*/)) {
                            app.setAvailable(true);
                        }
                        break;
                    }
                }
            } else if (action.equals(Intent.ACTION_PACKAGE_REMOVED)) {
                GLog.d(TAG, "Remove package: " + packageName);
                removeApplication(packageName);
                notifyAllApplicationsChanged(packageName);
            } else if (Intent.ACTION_PACKAGE_CHANGED.equals(action)) {
                GLog.d(TAG, "Package changed: " + packageName);
                reloadAll();
            }
        }
    };

    private void removeApplication(String packageName) {
        GLog.d(TAG, "removeApplication with package: " + packageName);
        R1LApplication application = getApplicationByClassName(packageName);
        mAllApplications.remove(application);
        mAppNamesToApplications.remove(packageName);
    }

    private void notifyAllApplicationsChanged(String lastModifiedItem) {
        GLog.d(TAG, "notifyAllApplicationsChanged(); lastModifiedItem = " + lastModifiedItem);
        Object token = lastModifiedItem == null
                ? mOnAllApplicationChangeListeners
                : (ALL_APPS_NOTIFY_PREFIX + lastModifiedItem).intern();
        mH.removeCallbacksAndMessages(token);
        mH.postAtTime(() -> {
            GLog.d(TAG, "notifyAllApplicationsChanged()");
            synchronized (mOnAllApplicationChangeListeners) {
                notifyRemoteSubscribersOnAllAppsChanged(mAllApplications,
                        lastModifiedItem, null);
            }
        }, token, SystemClock.uptimeMillis());
    }

    private void notifyFavouriteApplicationsChanged(String lastModifiedItemPackage) {
        GLog.d(TAG, "notifyFavouriteApplicationsChanged(); lastModifiedItemPackage = "
                + lastModifiedItemPackage);
        Object token = lastModifiedItemPackage == null
                ? mOnFavouriteApplicationChangeListeners
                : (FAVORITES_APPS_NOTIFY_PREFIX + lastModifiedItemPackage).intern();
        mH.removeCallbacksAndMessages(token);
        mH.postAtTime(() -> {
            GLog.d(TAG, "notifyFavouriteApplicationsChanged()");
            synchronized (mOnFavouriteApplicationChangeListeners) {
                notifyRemoteSubscribersOnFavouriteAppsChanged(mFavouriteApplicationsPackageNames,
                        lastModifiedItemPackage, null);
            }
        }, token, SystemClock.uptimeMillis());
    }

    private void notifyRecentApplicationsChanged(String lastModifiedItemPackage) {
        GLog.d(TAG, "notifyRecentApplicationsChanged(); lastModifiedItemPackage = "
                + lastModifiedItemPackage);
        Object token = lastModifiedItemPackage == null
                ? mOnRecentApplicationChangeListeners
                : (RECENT_APPS_NOTIFY_PREFIX + lastModifiedItemPackage).intern();
        mH.removeCallbacksAndMessages(token);
        mH.postAtTime(() -> {
            GLog.d(TAG, "notifyRecentApplicationsChanged()");
            synchronized (mOnRecentApplicationChangeListeners) {
                removeUnavailablePackageFromRecentApps(mRecentApplicationsNames, lastModifiedItemPackage);
                notifyRemoteSubscribersOnRecentAppsChanged(mRecentApplicationsNames,
                        lastModifiedItemPackage, null);
            }
        }, token, SystemClock.uptimeMillis());
    }

    private void removeUnavailablePackageFromRecentApps(List<String> mRecentApplicationsNames,
                                                        String lastModifiedItemPackage) {
        GLog.d(TAG, "removeUnavailablePackageFromRecentApps()");
        if (lastModifiedItemPackage != null) {
            R1LApplication lastModifiedApp = getApplicationByClassName(lastModifiedItemPackage);
            if (lastModifiedApp != null && !lastModifiedApp.isAvailable()
                    && mRecentApplicationsNames.contains(lastModifiedItemPackage)) {
                mRecentApplicationsNames.remove(lastModifiedItemPackage);
                mApplicationRepository.saveRecentApplications(mRecentApplicationsNames);
                GLog.d(TAG, "last modified item removed" + lastModifiedItemPackage + " isAvailabel " + lastModifiedApp.isAvailable());
            }

        } else {
            GLog.d(TAG, "lastModifiedItemPackage is null");
        }
    }

    @Nullable
    private R1LApplication createNewApplication(ActivityInfo activityInfo, boolean isNewlyInstalled) {
        GLog.d(TAG, "createNewApplication(); name = " + activityInfo.name +
                ", isNewlyInstalled = " + isNewlyInstalled);
        PackageManager packageManager = mContext.getPackageManager();
        R1LApplication newApplication = new R1LApplication(
                activityInfo.name, activityInfo.packageName);
        boolean isFavorite = false;
        try {
            ApplicationInfo appInfo =
                    packageManager.getApplicationInfo(activityInfo.packageName, GET_META_DATA);
            Bundle metaData = appInfo.metaData;
            if (metaData != null) {
                isFavorite = metaData.getBoolean(METADATA_IS_FAVORITE_KEY,
                        metaData.getBoolean(METADATA_IS_FAVORITE_KEY2, false));
                GLog.d(TAG, "App=" + activityInfo.packageName + " Metadata: " + metaData);
                GLog.w(TAG, "Favorite=" + isFavorite + ",name=" + activityInfo.packageName);
            }
            newApplication.setLabel(
                    activityInfo.loadLabel(mContext.getPackageManager()).toString());
            newApplication.setShortLabel(
                    activityInfo.loadLabel(mContext.getPackageManager()).toString());
            newApplication.setIsSecondPartyApp(true);
        } catch (final PackageManager.NameNotFoundException e) {
            GLog.w(TAG, "Error reading appName" + e.getLocalizedMessage());
            return null;
        }
        if (isNewlyInstalled) {
            boolean statusFav = isFavorite ||
                    mFavouriteApplicationsPackageNames.contains(newApplication.getPackageName());
            GLog.w(TAG, "isNewlyInstalled statusFav="  + statusFav);
            newApplication.setFavorite(statusFav);

            add(newApplication);
            String[] categories = parseCategoryMetaData(activityInfo.packageName);
            if (categories != null) {
                newApplication.setCategories(Arrays.asList(categories));
            } else {
                newApplication.setCategories(Collections.singletonList(Constants.CATEGORY_OTHER));
            }
            notifyAllApplicationsChanged(newApplication.getUniqueName());
            if (isFavorite) {
                if (!mFavouriteApplicationsPackageNames.contains(newApplication.getPackageName())) {
                    mFavouriteApplicationsPackageNames.add(0, activityInfo.packageName);
                    mH.removeCallbacksAndMessages(mFavouriteApplicationsPackageNames);
                    mH.postAtTime(() -> mApplicationRepository.saveFavoriteApplications(
                            mFavouriteApplicationsPackageNames, getAllApplicationPackages()),
                            mFavouriteApplicationsPackageNames, 0);
                }
                notifyFavouriteApplicationsChanged(activityInfo.packageName);
            }
        } else {
            newApplication.setFavorite(isFavorite);
        }
        //Request from TBM - all second party apps should be unavailable by default
        newApplication.setAvailable(false);
        updateAppManagerDisablingStatus(
                newApplication, mAppManagerStatus.getStatus(activityInfo.packageName));
        updateTBMDisablingStatus(
                newApplication, mAppTBMStatus.getStatus(activityInfo.packageName));

        return newApplication;
    }

    private void updateAppManagerDisablingStatus(R1LApplication app, String fullErrorCode) {
        if (fullErrorCode != null) {
            boolean isDisabled = extractAppManagerIsDisabled(fullErrorCode);
            int errorCode = extractErrorCode(fullErrorCode);
            app.setIsDisabledByAppManager(isDisabled);
            app.setAppManagerErrorCode(errorCode);
        }
    }

    private void updateTBMDisablingStatus(R1LApplication app, String enableCodeString) {
        if (enableCodeString != null) {
            app.setTBMEnableCode(Integer.parseInt(enableCodeString));
        }
    }

    private void add(R1LApplication newApplication) {
        if (!mAllApplications.contains(newApplication)) {
            mAllApplications.add(newApplication);
            mAppNamesToApplications.put(newApplication.getUniqueName(), newApplication);
        }
    }

    private String[] parseCategoryMetaData(String packageName) {
        GLog.d(TAG, "Parsing category metadata with packageName: " + packageName);
        PackageManager packageManager = mContext.getPackageManager();
        try {
            Bundle metaData = packageManager.getApplicationInfo(packageName,
                    GET_META_DATA).metaData;
            if (metaData != null) {
                String metaValue = metaData.getString(METADATA_CATEGORIES_KEY);
                if (!TextUtils.isEmpty(metaValue)) {
                    //Important note: categoryId from manifest looks like "Media" while
                    //actual category name is "app_drawer_content_media_name"
                    //That is why a bit complicated comparisons are made down below
                    //to match manifest ids against actual categories names
                    String[] categoriesIdsFromManifest =
                            metaValue.split(METADATA_CATEGORIES_SEPARATOR);
                    String[] categoriesFromManifest =
                            new String[categoriesIdsFromManifest.length];
                    String[] categoriesIds = mContext.getResources().getStringArray(
                            hmi.common.resources.R.array.
                                    appdrawer_categories_to_identifiers);
                    for (int i = 0; i < categoriesIdsFromManifest.length; i++) {
                        for (String categoryIdToName : categoriesIds) {
                            String categoryId = categoryIdToName.split(Pattern.quote("|"))[1];
                            String categoryName = categoryIdToName.split(Pattern.quote("|"))[0];
                            GLog.d(TAG, "categoryIdFromManifest=" + categoriesFromManifest[i]
                                    + " packageName=" + packageName);
                            if (categoriesIdsFromManifest[i].equals(categoryId)) {
                                categoriesFromManifest[i] = categoryName;
                            }
                        }
                    }
                    return categoriesFromManifest;
                }
            }
        } catch (PackageManager.NameNotFoundException e) {
            GLog.w(TAG, "Error reading app Category from Manifest using PackageManager");
        }
        return null;
    }

    public void setApplicationAvailable(String appPackageName, boolean available, boolean shouldRemember) {
        GLog.d(TAG, "setApplicationAvailable(); appPackageName = " + appPackageName +
                ", isAvailable = " + available + ", shouldRemember = " + shouldRemember);

        synchronized (mAppsAvailableByAppManager) {
            if (available) {
                mAppsAvailableByAppManager.add(appPackageName);
            } else {
                mAppsAvailableByAppManager.remove(appPackageName);
            }
        }
        if (isDataInitialized()) {
            GLog.d(TAG, "isDataInitialized()");
            R1LApplication app = getApplicationByPackageName(appPackageName);
            if (app == null) {
                GLog.d(TAG, "setApplicationAvailable() SKIP: " + app);
                return;
            }
            GLog.d(TAG, "setApplicationAvailable() " + appPackageName + " " + available);
            app.setAvailable(available);
            notifyAllApplicationsChanged(app.getUniqueName());
            notifyFavouriteApplicationsChanged(appPackageName);
            notifyRecentApplicationsChanged(appPackageName);
        } else {
            GLog.d(TAG, "setApplicationAvailable() data is not initialized");
        }
        if (shouldRemember) {
            mAppAvailableStatus.setAndUpdateRepository(appPackageName, String.valueOf(available));
        }
    }

    public boolean isDataInitialized() {
        return mIsDataInitialized;
    }

    public void setApplicationEnabled(String appName, boolean enabled) {
        GLog.d(TAG, "setApplicationEnabled(); appName = " + appName +
                ", isEnabled = " + enabled);
        if (isDataInitialized()) {
            GLog.d(TAG, "isDataInitialized()");
            R1LApplication app = getApplicationByClassName(appName);
            if (app == null) {
                GLog.d(TAG, "setApplicationEnabled() SKIP" + app);
                return;
            }
            GLog.d(TAG, "setApplicationEnabled() " + appName + " " + enabled);
            app.setEnabled(enabled);
            if (!ApplicationSupport.PACKAGE_ANDROID_AUTO.equals(appName)) {
                app.setShortcutEnabled(enabled);
            }
            notifyAllApplicationsChanged(app.getUniqueName());
        } else {
            GLog.d(TAG, "setApplicationEnabled() data is not initialized");
        }

        mAppEnableStatus.setAndUpdateRepository(appName, String.valueOf(enabled));
    }

    public void setProjectionShortcutEnabled(String appName, boolean enabled) {
        GLog.d(TAG, "setProjectionShortcutEnabled(); appName = " + appName +
                ", isEnabled = " + enabled);
        if (isDataInitialized()) {
            R1LApplication app = getApplicationByClassName(appName);
            if (app == null) {
                GLog.d(TAG, "setProjectionShortcutEnabled() SKIP" + app);
                return;
            }
            GLog.d(TAG, "setProjectionShortcutEnabled() " + appName + " " + enabled);
            app.setShortcutEnabled(enabled);
            notifyAllApplicationsChanged(app.getUniqueName());
        } else {
            GLog.d(TAG, "setProjectionShortcutEnabled() data is not initialized");
        }

        mAppShortcutEnableStatus.setAndUpdateRepository(appName, String.valueOf(enabled));
    }

    public void updateApplicationIcon(String appName, Bitmap iconBitmap) {
        GLog.d(TAG, "updateApplicationIcon() " + appName + " " + iconBitmap);
        if (iconBitmap != null) {
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            iconBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            byte[] bytes = stream.toByteArray();
            iconBitmap.recycle();
            mCustomIconsNameToImageBytes.put(
                    appName,
                    Base64.getEncoder().encodeToString(bytes));
        } else {
            mCustomIconsNameToImageBytes.remove(appName);
        }
        mH.removeCallbacksAndMessages(mCustomIconsNameToImageBytes);
        mH.postAtTime(() -> mApplicationRepository.saveApplicationsImages(
                mCustomIconsNameToImageBytes),
                mCustomIconsNameToImageBytes, 0);

        R1LApplication app = getApplicationByClassName(appName);
        if (app != null) {
            if (mCustomIconsNameToImageBytes.containsKey(appName)) {
                app.setTemporaryImageData(Utils.decodeBitmapFromByteArray(
                        Base64.getDecoder().decode(
                                mCustomIconsNameToImageBytes.get(appName))));
            } else {
                app.resetTemporaryImage();
            }
            notifyAllApplicationsChanged(app.getUniqueName());
        }
    }

    public void updateApplicationIcon(String appName, int drawableId, int notificationDrawableId) {
        GLog.d(TAG, "updateApplicationIcon(); appName = " + appName +
                ", drawableId = " + drawableId);
        try {
            final Resources resources = mContext.getResources();
            String resName = resources.getResourceEntryName(drawableId);
            String resNotificationName = resources.getResourceEntryName(notificationDrawableId);
            mCustomIconsNamesToResourceNames.put(appName, resName);
            mCustomNotificationIconsNamesToResourceNames.put(appName, resNotificationName);
        } catch (Resources.NotFoundException e) {
            GLog.d(TAG, "updateApplicationIcon() " + e.getLocalizedMessage());
            mCustomIconsNamesToResourceNames.remove(appName);
            mCustomNotificationIconsNamesToResourceNames.remove(appName);
        }
        mH.removeCallbacksAndMessages(mCustomIconsNamesToResourceNames);
        mH.postAtTime(() -> {
                    mApplicationRepository.saveApplicationsIconsResNames(
                            mCustomIconsNamesToResourceNames);
                    mApplicationRepository.saveApplicationsNotificationIconsResNames(
                            mCustomNotificationIconsNamesToResourceNames);
                },
                mCustomIconsNamesToResourceNames, 0);

        R1LApplication app = getApplicationByClassName(appName);
        if (app != null) {
            if (mCustomIconsNamesToResourceNames.containsKey(appName)) {
                app.setTemporaryImageRes(mCustomIconsNamesToResourceNames.get(appName));
                app.setImageNotificationRes(mCustomNotificationIconsNamesToResourceNames.get(appName));
            } else {
                app.resetTemporaryImage();
            }
            notifyAllApplicationsChanged(app.getUniqueName());
        }
    }

    public void updateApplicationIcon(int featureId, Bitmap iconBitmap) {
        mH.post(() -> {
            GLog.d(TAG, "updateApplicationIcon() " + featureId + " " + iconBitmap);
            for (R1LApplication app : mApplicationRepository.getFirstPartyApplications()) {
                if (app.getFeatureId() == featureId) {
                    mH.post(() -> updateApplicationIcon(app.getUniqueName(), iconBitmap));
                }
            }
        });
    }

    public void updateApplicationIcon(int featureId, int drawableId, int notificationDrawableId) {
        mH.post(() -> {
            GLog.d(TAG, "updateApplicationIcon() " + featureId + " " + drawableId);
            for (R1LApplication app : mApplicationRepository.getFirstPartyApplications()) {
                if (app.getFeatureId() == featureId) {
                    mH.post(() ->  {
                        updateApplicationIcon(app.getUniqueName(), drawableId, notificationDrawableId);
                    });
                }
            }
        });
    }

    public int getFavoritesPosition(String packageName) {
        return mFavouriteApplicationsPackageNames.indexOf(packageName);
    }

    public String getEmergencyApplicationLabel() {
        synchronized (mAllApplications) {
            for (R1LApplication app:mAllApplications) {
                if (EMERGENCY_APP_PACKAGE.equals(app.getPackageName())) {
                    return app.getLabel();
                }
            }
        }
        return "";
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final AppDrawerApplicationsManager sInstance = new AppDrawerApplicationsManager();
    }
}
