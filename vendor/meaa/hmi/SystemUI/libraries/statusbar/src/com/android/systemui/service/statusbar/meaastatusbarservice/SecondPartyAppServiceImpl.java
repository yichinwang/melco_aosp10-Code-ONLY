/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.meaastatusbarservice;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Binder;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.widget.RemoteViews;

import com.android.systemui.service.statusbar.model.StatusBarShortcut;
import com.android.systemui.service.statusbar.utils.Utils;
import com.android.systemui.service.statusbar.meaastatusbarservice.AppManagerConstants;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.SubscribeAppManagerHelper;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.model.DisabledAppModel;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static android.content.Intent.EXTRA_UID;
import static android.content.pm.PackageManager.GET_META_DATA;

/**
 * Created by artur.menchenko@globallogic.com on 08.10.19.
 */
public final class SecondPartyAppServiceImpl extends ISecondPartyAppService.Stub {
    private static final String LOG_TAG = SecondPartyAppServiceImpl.class.getSimpleName();

    private static final String PREFS = "2ndpartyappserviceprefs";
    private static final String PREFS_IDS_KEY = "knownIds";
    private static final String MANIFEST_META_SHORTCUT_ICON = "StatusBarDrawerIcon";
    private static final String MANIFEST_META_SHORTCUT_TEXT = "StatusBarDrawerIconRESID";

    private final static String PERMISSION_WRITE_LOW =
            "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_STATUSBAR_WRITE_LOW";
    private final static String PERMISSION_READ_LOW =
            "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_STATUSBAR_READ_LOW";

    private Context mContext;
    private IMeaaStatusBarService mMeaaStatusBarService;
    private final List<Integer> mClientIds = new ArrayList<>();
    private HandlerThread mBHT;
    private Handler mBH;
    @SuppressWarnings("FieldCanBeLocal")
    private Runnable mLoadSettingsRunnable = this::loadSettings;
    private Runnable mSaveSettingsRunnable = this::saveSettings;
    private Map<Integer, Integer> mNotificationToClientMap =
            Collections.synchronizedMap(new HashMap<>());
    private final Set<String> mKnownShortcutIds = Collections.synchronizedSet(new HashSet<>());
    private Map<Integer, String> mContentIdToShortcutId =
            Collections.synchronizedMap(new HashMap<>());
    private final List<StatusBarShortcut> mShortcuts =
            Collections.synchronizedList(new ArrayList<>());
    private boolean mSamStatus;
    private final Map<String, RemoteCallbackList<IStatusBarShortcutListener>> mShortcutsListenersMap
            = new HashMap<>();

    private final BroadcastReceiver mSamStatusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null) {
                if (intent.hasExtra(AppManagerConstants.EXTRA_SAM)) {
                    mSamStatus = intent.getBooleanExtra(AppManagerConstants.EXTRA_SAM,
                            false);
                    GLog.d(LOG_TAG, mSamStatus ? "SAM Enabled" : "SAM Disabled");
                }
            }
        }
    };

    SecondPartyAppServiceImpl(Context ctx) {
        super();
        mContext = ctx;
        if (mBHT == null) {
            mBHT = new HandlerThread("BHT");
            mBHT.start();
        }
        mBH = new Handler(mBHT.getLooper());
        mBH.post(mLoadSettingsRunnable);
        subscribeMeaaStatusBarService();
        initPackageInstallRemoveReceiver();
    }

    void registerSamStatusReceiver() {
        mContext.registerReceiver(mSamStatusReceiver,
                new IntentFilter(AppManagerConstants.ACTION_SEND_SAM),
                AppManagerConstants.PERMISSION, null);
    }

    void unregisterSamStatusReceiver() {
        mContext.unregisterReceiver(mSamStatusReceiver);
    }

    void requestSamStatus() {
        if (mContext != null) {
            Intent intent = new Intent(AppManagerConstants.ACTION_CHECK_SAM);
            intent.setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
            intent.putExtra(AppManagerConstants.EXTRA_PACKAGE_NAME, mContext.getPackageName());
            mContext.sendBroadcast(intent);
        }
    }

    private void initPackageInstallRemoveReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(Intent.ACTION_PACKAGE_ADDED);
        intentFilter.addAction(Intent.ACTION_PACKAGE_REMOVED);
        intentFilter.addDataScheme("package");
        mContext.registerReceiver(new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (intent == null || intent.getAction() == null) {
                    return;
                }
                switch (intent.getAction()) {
                    case Intent.ACTION_PACKAGE_ADDED:
                        mBH.post(() -> {
                            GLog.d(LOG_TAG, "get ACTION_PACKAGE_ADDED");
                            int packageUid = intent.getIntExtra(EXTRA_UID, -1);
                            if (packageUid != -1) {
                                String packageName =
                                        mContext.getPackageManager().getNameForUid(packageUid);
                                addShortcutForPackage(packageName);
                            }
                        });
                        break;
                    case Intent.ACTION_PACKAGE_REMOVED:
                        mBH.post(() -> {
                            GLog.d(LOG_TAG, "get ACTION_PACKAGE_REMOVED");
                            Uri data = intent.getData();
                            if (data != null) {
                                removeShortcutForPackage(data.getSchemeSpecificPart());
                            }
                        });
                        break;
                }
            }
        }, intentFilter);

    }

    private void addInstalledShortcuts() {
        GLog.d(LOG_TAG, "addInstalledShortcuts");
        //process all packages in the system
        List<PackageInfo> allApps = mContext.getPackageManager().getInstalledPackages(0);
        allApps.stream().forEach(packageInfo -> {
            GLog.d(LOG_TAG, "pkg= " + packageInfo.packageName);
            addShortcutForPackage(packageInfo.packageName);
        });
    }

    private void addShortcutForPackage(String callerPackageName) {
        ApplicationInfo applicationInfo = null;
        PackageManager pm = mContext.getPackageManager();
        GLog.d(LOG_TAG, "addShortcutForPackage: " + callerPackageName + ",service=" + mMeaaStatusBarService);
        try {
            applicationInfo = pm.getApplicationInfo(callerPackageName, GET_META_DATA);
        } catch (PackageManager.NameNotFoundException e) {
            GLog.d(LOG_TAG, e.getMessage());
        }
        if (applicationInfo != null && applicationInfo.metaData != null) {
            int defIconResId = applicationInfo.metaData.getInt(MANIFEST_META_SHORTCUT_ICON, -1);
            if (defIconResId == -1) {
                GLog.w(LOG_TAG, "failed to create 2ndpartyapp shortcut: defIconResId == -1");
                return;
            }
            int defIconString = applicationInfo.metaData.getInt(MANIFEST_META_SHORTCUT_TEXT, -1);
            if (defIconString == -1) {
                GLog.w(LOG_TAG, "failed to create 2ndpartyapp shortcut: defIconString == -1");
                return;
            }
            if (mMeaaStatusBarService != null) {
                String iconResName =
                        Utils.getResourceNameById(mContext, callerPackageName, defIconResId);
                Resources resources =
                        Utils.getResourcesFromPackage(mContext, callerPackageName);
                GLog.d(LOG_TAG, "adding:iconResName="+iconResName+",resources="+resources);
                if (resources == null) {
                    return;
                }
                StatusBarShortcut s = new StatusBarShortcut(callerPackageName,
                        resources.getString(defIconString),
                        resources.getResourceEntryName(defIconString),
                        callerPackageName, callerPackageName, iconResName, null,
                        true, StatusBarShortcut.NO_FEATURE_ID);
                s.setDefaultIcons(mContext);

                DisabledAppModel appModel = SubscribeAppManagerHelper.getInstance()
                        .getActualAppsStatusByPackageName(callerPackageName);
                if (appModel != null) {
                    GLog.d(LOG_TAG, "addShortcutForPackage. isDisabledByAppManager: "
                            + appModel.isDisabledByAppManager());
                    s.setIsDisabledByAppManager(appModel.isDisabledByAppManager());
                } else {
                    GLog.d(LOG_TAG, "addShortcutForPackage. DisabledAppModel is null");
                    s.setIsDisabledByAppManager(true);
                }

                try {
                    mMeaaStatusBarService.addShortcut(s);
                    GLog.d(LOG_TAG, "addShortcutForPackage(), shortcut added: " + s);
                } catch (RemoteException e) {
                    GLog.w(LOG_TAG, "failed to mMeaaStatusBarService.addShortcut(s)");
                }
                mKnownShortcutIds.add(callerPackageName);
            }
        }
    }

    private void removeShortcutForPackage(String packageName) {
        for (StatusBarShortcut s : mShortcuts) {
            if (s.getPackageName().equals(packageName)) {
                try {
                    mMeaaStatusBarService.removeShortcut(s);
                } catch (RemoteException e) {
                    GLog.d(LOG_TAG, "mMeaaStatusBarService.removeShortcut(s) failed");
                }
                mKnownShortcutIds.remove(s.getUniqueId());
            }
        }
        mBH.removeCallbacks(mSaveSettingsRunnable);
        mBH.post(mSaveSettingsRunnable);
    }

    private void subscribeMeaaStatusBarService() {
        GLog.d(LOG_TAG, "subscribeMeaaStatusBarService()");
        mContext.bindService(
                new Intent(mContext, MeaaStatusBarService.class), new ServiceConnection() {
                    @Override
                    public void onServiceConnected(ComponentName name, IBinder service) {
                        mMeaaStatusBarService = IMeaaStatusBarService.Stub.asInterface(service);
                        GLog.d(LOG_TAG, "connected=" + mMeaaStatusBarService);
                        addInstalledShortcuts();
                        try {
                            mMeaaStatusBarService.subscribeShortcutsCallbacks(mShortcutCallbacks);
                        } catch (RemoteException e) {
                            GLog.w(LOG_TAG, "subscribeShortcutsCallbacks() failed");
                        }
                    }

                    @Override
                    public void onServiceDisconnected(ComponentName name) {
                        mMeaaStatusBarService = null;
                    }
                }, Context.BIND_FOREGROUND_SERVICE);
    }

    private final IShortcutsCallbacks.Stub mShortcutCallbacks = new IShortcutsCallbacks.Stub() {
        @Override
        public void favoritesChanged(String[] favoritesIds) {
            //no-op
        }

        @Override
        public void shortcutsCleared() {
            mBH.post(mShortcuts::clear);
        }

        @Override
        public void shortcutAdded(StatusBarShortcut s) {
            mBH.post(() -> mShortcuts.add(s));
        }

        @Override
        public void shortcutUpdated(StatusBarShortcut s) {
            mBH.post(() -> {
                synchronized (mShortcuts) {
                    for (StatusBarShortcut statusBarShortcut : mShortcuts) {
                        if (s.getUniqueId().equals(statusBarShortcut.getUniqueId())) {
                            mShortcuts.remove(statusBarShortcut);
                            break;
                        }
                    }
                    mShortcuts.add(s);
                }
            });
        }

        @Override
        public void shortcutRemoved(StatusBarShortcut s) {
            mBH.post(() -> {
                synchronized (mShortcuts) {
                    for (StatusBarShortcut statusBarShortcut : mShortcuts) {
                        if (s.getUniqueId().equals(statusBarShortcut.getUniqueId())) {
                            mShortcuts.remove(statusBarShortcut);
                            break;
                        }
                    }
                }
            });
        }

        @Override
        public void shortcutClicked(StatusBarShortcut s) {
            mBH.post(() -> {
                if (s.isSecondPartyApp()) {
                    PackageManager pm = mContext.getPackageManager();
                    Intent intent = pm.getLaunchIntentForPackage(s.getPackageName());
                    if (intent != null) {
                        mContext.startActivity(intent);
                        for (Integer contentId : mContentIdToShortcutId.keySet()) {
                            String value = mContentIdToShortcutId.get(contentId);
                            if (value.equals(s.getUniqueId())) {
                                notifyShortcutPressed(contentId);
                            }
                        }
                    } else {
                        GLog.d(LOG_TAG, "shortcutClicked: fail app not install"
                                + s.getPackageName());
                    }
                }
            });
        }
    };

    @Override
    public int registerNewClient(ILinkToDeathObject o) throws IllegalStateException {
        final int uniqueId = generateUniqueClientId();
        mClientIds.add(uniqueId);
        try {
            o.asBinder().linkToDeath(() -> clientDied(uniqueId), 0);
        } catch (RemoteException e) {
            throwIllegalStateException("RemoteException in registerNewClient()");
        }
        return uniqueId;
    }

    private void clientDied(int uniqueId) {
        GLog.d(LOG_TAG, "Client session terminated " + uniqueId);
        if (mMeaaStatusBarService != null) {
            try {
                mMeaaStatusBarService.removeInfoAreaNotification(
                        mNotificationToClientMap.get(uniqueId));
            } catch (RemoteException ignored) {
            }
        }
    }

    @Override
    public int setDynamicContentToNotification(
            RemoteViews dynamicContentRv, int priority, int connectionId)
            throws IllegalStateException, SecurityException {
        GLog.d(LOG_TAG, "setContentFromSPA()");
        checkPermission(PERMISSION_WRITE_LOW);
        if (mMeaaStatusBarService != null) {
            try {
                Integer oldNotificationId = mNotificationToClientMap.get(connectionId);
                if (oldNotificationId != null) {
                    mMeaaStatusBarService.removeInfoAreaNotification(oldNotificationId);
                }
                int notificationId =
                        mMeaaStatusBarService.addInfoAreaNotification(dynamicContentRv, priority);
                mNotificationToClientMap.put(connectionId, notificationId);
                return notificationId;
            } catch (RemoteException e) {
                throwIllegalStateException("RemoteException in setDynamicContentToNotification()");
            }
        }
        return 0;
    }

    @Override
    public boolean updateDynamicContent(int id, RemoteViews dynamicContentRv, int priority,
                                        int connectionId) {
        checkPermission(PERMISSION_WRITE_LOW);
        if (mMeaaStatusBarService != null) {
            try {
                mMeaaStatusBarService.updateInfoAreaNotification(id, dynamicContentRv, priority);
            } catch (RemoteException e) {
                throwIllegalStateException("RemoteException in updateDynamicContent()");
            }
        }
        return true;
    }

    @Override
    public boolean removeNotification(int id, int connectionId)
            throws IllegalStateException, SecurityException {
        GLog.d(LOG_TAG, "removeNotification()");
        checkPermission(PERMISSION_WRITE_LOW);
        if (mMeaaStatusBarService != null) {
            try {
                mNotificationToClientMap.remove(connectionId);
                return mMeaaStatusBarService.removeInfoAreaNotification(id);
            } catch (RemoteException e) {
                throwIllegalStateException("RemoteException in removeNotification()");
            }
        }
        return false;
    }

    @Override
    public int addIconToStatusBarList(RemoteViews iconCfgRv, int connectionId)
            throws IllegalStateException, SecurityException {
        GLog.d(LOG_TAG, "addIconToStatusBarList()");
        checkPermission(PERMISSION_WRITE_LOW);
        if (!isVerifiedCaller()) {
            return -1;
        }

        PackageManager pm = mContext.getPackageManager();
        int contentId = generateUniqueShortcutContentId();
        String callerPackageName = pm.getNameForUid(Binder.getCallingUid());
        if (mMeaaStatusBarService != null) {
            synchronized (mShortcuts) {
                for (StatusBarShortcut statusBarShortcut : mShortcuts) {
                    if (statusBarShortcut.getPackageName().equals(callerPackageName)) {
                        //remove old contentId if exists and notify listeners
                        for (Integer oldContendId : mContentIdToShortcutId.keySet()) {
                            if (mContentIdToShortcutId.get(oldContendId)
                                    .equals(statusBarShortcut.getUniqueId())) {
                                mContentIdToShortcutId.remove(oldContendId);
                                notifyShortcutContentChanged(oldContendId, false);
                            }
                        }
                        mContentIdToShortcutId.put(contentId, statusBarShortcut.getUniqueId());
                        try {
                            mMeaaStatusBarService.setShortcutView(iconCfgRv, statusBarShortcut);
                        } catch (RemoteException e) {
                            throwIllegalStateException("RemoteException in addIconToStatusBarList()");
                        }
                        notifyShortcutContentChanged(contentId, true);
                        return contentId;
                    }
                }
            }
        }
        return -1;
    }

    @Override
    public boolean updateShortcutIcon(int id, RemoteViews iconCfgRv, int connectionId) {
        GLog.d(LOG_TAG, "updateShortcutIcon id = " + id);
        checkPermission(PERMISSION_WRITE_LOW);
        if (!isVerifiedCaller()) {
            return false;
        }
        PackageManager pm = mContext.getPackageManager();
        String callerPackageName = pm.getNameForUid(Binder.getCallingUid());
        synchronized (mShortcuts) {
            for (StatusBarShortcut statusBarShortcut : mShortcuts) {
                String shortcutUniqueId = mContentIdToShortcutId.get(id);
                if (shortcutUniqueId == null) {
                    GLog.d(LOG_TAG, "shortcutUniqueId == null");
                    return false;
                }
                if (statusBarShortcut.getUniqueId().equals(shortcutUniqueId)) {
                    if (!statusBarShortcut.getPackageName().equals(callerPackageName)) {
                        GLog.d(LOG_TAG, "!statusBarShortcut.getPackageName()" +
                                ".equals(callerPackageName)");
                        return false;
                    }
                    try {
                        mMeaaStatusBarService.setShortcutView(iconCfgRv, statusBarShortcut);
                    } catch (RemoteException e) {
                        throwIllegalStateException("RemoteException in updateShortcutIcon()");
                    }
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean removeIconFromStatusBarList(int id, int connectionId)
            throws IllegalStateException, SecurityException {
        GLog.d(LOG_TAG, "removeIconFromStatusBarList()");
        checkPermission(PERMISSION_WRITE_LOW);
        String shortcutId = mContentIdToShortcutId.get(id);
        if (shortcutId == null) {
            return false;
        }
        if (mMeaaStatusBarService != null) {
            synchronized (mShortcuts) {
                for (StatusBarShortcut s : mShortcuts) {
                    if (s.getUniqueId().equals(shortcutId)) {
                        try {
                            mMeaaStatusBarService.setShortcutView(null, s);
                        } catch (RemoteException e) {
                            throwIllegalStateException(
                                    "RemoteException in removeIconFromStatusBarList()");
                        }
                        mContentIdToShortcutId.remove(id);
                        notifyShortcutContentChanged(id, false);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public boolean registerStatusBarDynamicContentChange(
            IStatusBarDynamicContentListener l, int connectionId)
            throws IllegalStateException, SecurityException {
        GLog.d(LOG_TAG, "registerStatusBarDynamicContentListener()");
        checkPermission(PERMISSION_READ_LOW);
        if (mMeaaStatusBarService != null) {
            try {
                return mMeaaStatusBarService.registerStatusBarDynamicContentListener(l);
            } catch (RemoteException e) {
                throwIllegalStateException(
                        "RemoteException in registerStatusBarDynamicContentChange()");
            }
        }
        return false;
    }

    @Override
    public boolean unregisterStatusBarDynamicContentChange(
            IStatusBarDynamicContentListener l, int connectionId)
            throws IllegalStateException, SecurityException {
        GLog.d(LOG_TAG, "unregisterStatusBarDynamicContentListener()");
        checkPermission(PERMISSION_READ_LOW);
        if (mMeaaStatusBarService != null) {
            try {
                return mMeaaStatusBarService.unregisterStatusBarDynamicContentListener(l);
            } catch (RemoteException e) {
                throwIllegalStateException(
                        "RemoteException in unregisterStatusBarDynamicContentChange()");
            }
        }
        return false;
    }

    @Override
    public boolean registerStatusBarIconChange(IStatusBarShortcutListener l, int connectionId)
            throws SecurityException {
        checkPermission(PERMISSION_READ_LOW);

        PackageManager pm = mContext.getPackageManager();
        String callerPackageName = pm.getNameForUid(Binder.getCallingUid());

        RemoteCallbackList<IStatusBarShortcutListener> remoteCallbackList = mShortcutsListenersMap.get(callerPackageName);
        if(remoteCallbackList == null) {
            remoteCallbackList = new RemoteCallbackList<IStatusBarShortcutListener>();
            mShortcutsListenersMap.put(callerPackageName, remoteCallbackList);
        }

        return remoteCallbackList.register(l);
    }

    @Override
    public boolean unregisterStatusBarIconChange(IStatusBarShortcutListener l, int connectionId)
            throws SecurityException {
        checkPermission(PERMISSION_READ_LOW);

        PackageManager pm = mContext.getPackageManager();
        String callerPackageName = pm.getNameForUid(Binder.getCallingUid());
        RemoteCallbackList<IStatusBarShortcutListener> remoteCallbackList = mShortcutsListenersMap.get(callerPackageName);
        if (remoteCallbackList == null) {
            return false;
        }

        return remoteCallbackList.unregister(l);
    }

    private void saveSettings() {
        SharedPreferences sharedPreferences =
                mContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        synchronized (mKnownShortcutIds) {
            sharedPreferences.edit().putStringSet(PREFS_IDS_KEY, mKnownShortcutIds).apply();
        }
    }

    private void loadSettings() {
        SharedPreferences sharedPreferences =
                mContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        synchronized (mKnownShortcutIds) {
            mKnownShortcutIds.clear();
            mKnownShortcutIds.addAll(sharedPreferences.getStringSet(PREFS_IDS_KEY, new HashSet<>()));
        }
    }

    private boolean isVerifiedCaller() {
        PackageManager pm = mContext.getPackageManager();
        String callerPackageName = pm.getNameForUid(Binder.getCallingUid());
        for (PackageInfo packageInfo : pm.getInstalledPackages(GET_META_DATA)) {
            if (packageInfo.packageName.equals(callerPackageName) &&
                    packageInfo.applicationInfo.metaData != null) {
                if (packageInfo.applicationInfo.metaData
                        .getInt(MANIFEST_META_SHORTCUT_ICON, -1) != -1) {
                    return true;
                }
            }
        }
        GLog.d(LOG_TAG, "Caller does not have defined manifest tag!");
        return false;
    }

    private void notifyShortcutPressed(int id) {
        GLog.d(LOG_TAG, "notifyShortcutPressed()");
        RemoteCallbackList<IStatusBarShortcutListener> remoteCallbackList =
                mShortcutsListenersMap.get(mContentIdToShortcutId.get(id));
        if (remoteCallbackList == null) {
            return;
        }

        synchronized (remoteCallbackList) {
            int i = remoteCallbackList.beginBroadcast();
            while (i > 0) {
                i--;
                try {
                    remoteCallbackList.getBroadcastItem(i).onIconPressed(id);
                } catch (RemoteException e) {
                    GLog.w(LOG_TAG, "onIconPressed() failed");
                }
            }
            remoteCallbackList.finishBroadcast();
        }
    }

    private void notifyShortcutContentChanged(int id, boolean shown) {
        GLog.d(LOG_TAG, "notifyShortcutContentChanged()");
        RemoteCallbackList<IStatusBarShortcutListener> remoteCallbackList =
                mShortcutsListenersMap.get(mContentIdToShortcutId.get(id));
        if (remoteCallbackList == null) {
            return;
        }

        synchronized (remoteCallbackList) {
            int i = remoteCallbackList.beginBroadcast();
            while (i > 0) {
                i--;
                try {
                    remoteCallbackList.getBroadcastItem(i).onIconShownChange(id, shown);
                } catch (RemoteException e) {
                    GLog.w(LOG_TAG, "onIconShownChange() failed");
                }
            }
            remoteCallbackList.finishBroadcast();
        }
    }

    private int generateUniqueClientId() {
        GLog.d(LOG_TAG, "generateUniqueClientId()");
        int result;
        do {
            result = new Random().nextInt(Integer.MAX_VALUE);//NOSONAR
        } while (mClientIds.contains(result));
        return result;
    }

    private int generateUniqueShortcutContentId() {
        GLog.d(LOG_TAG, "generateUniqueClientId()");
        int result;
        do {
            result = new Random().nextInt(Integer.MAX_VALUE);//NOSONAR
        } while (mContentIdToShortcutId.containsKey(result));
        return result;
    }

    private void checkPermission(String permission) throws SecurityException {
        if (!mSamStatus) {
            try {
                mContext.enforceCallingPermission(permission, "No permission was granted");
            } catch (SecurityException e) {
                GLog.d(LOG_TAG, "Permission: " + permission);
                GLog.d(LOG_TAG, e.getMessage());
                throw e;
            }
        }
    }

    private void throwIllegalStateException(String message) throws IllegalStateException {
        GLog.d(LOG_TAG, message);
        throw new IllegalStateException(message);
    }
}
