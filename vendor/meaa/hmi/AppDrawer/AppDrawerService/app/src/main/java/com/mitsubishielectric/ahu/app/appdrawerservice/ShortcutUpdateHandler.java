/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.app.appdrawerservice;

import android.annotation.SuppressLint;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;

import com.mitsubishielectric.ahu.app.appdrawerservice.controllers.PersonalAccountManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper;
import com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper.VehiclePowerServiceListener;
import com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper.VehiclePowerServiceState;
import com.mitsubishielectric.ahu.app.appdrawerservice.data.shortcuts.ShortcutRepository;
import com.mitsubishielectric.ahu.app.appdrawerservice.utils.OperationsQueue;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnAllApplicationsChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnPAStatusChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.RemoteOnAllApplicationChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.RemoteOnPAStatusChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.exception.InvalidAppIntentException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

import static com.mitsubishielectric.ahu.hmi.common.constants.HmiConstants.KEY_DEFINED_SHORTCUT_NAME;
import static com.mitsubishielectric.ahu.app.appdrawerservice.ShortcutCommon.KEY_SHORTCUT_ID;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public class ShortcutUpdateHandler {
    private static final String TAG = ShortcutUpdateHandler.class.getSimpleName();
    private static final String INVALID_APP_NAME = "";
    private static final String APPS_CHANGED_TOKEN = "apps_changed_token";
    private static final String PA_READY_TOKEN = "pa_ready_token";
    private ShortcutCommon mShortcutCommon;
    private ShortcutRepository mShortcutRepository;
    private AppWidgetManager mAppWidgetManager;
    private IOnPAStatusChangeListener mRemoteOnPAStatusChangeListener;
    private RemoteOnPAStatusChangeListener.PAStatusChangeListener mPAStatusChangeListener;
    @SuppressWarnings("FieldCanBeLocal")
    private IOnAllApplicationsChangeListener mOnAppChangeListener;
    private final List<R1LApplication> mApplications = Collections.synchronizedList(new ArrayList<>());
    private Handler mBackgroundHandler;
    private HandlerThread mHandlerThread;
    private OperationsQueue mOperationsQueue;
    private boolean mIsAppStopped;
    private final AtomicBoolean mPersonalAccountReady = new AtomicBoolean(false);

    /**
     * All postponed shortcut ids to be updated when applications become available.
     */
    private Set<Integer> mShortcutIdsToUpdate;
    private Set<Integer> mShortcutIdsToAdd;
    private BiConsumer<List<R1LApplication>, String> mOnAllAppChangeRemoteListener;

    private ShortcutUpdateHandler() {
    }

    public static ShortcutUpdateHandler getInstance() {
        return InstanceHolder.sInstance;
    }

    void initialize(Context context) {
        GLog.d(TAG, "initialize(); context = " + context);
        if (mHandlerThread == null) {
            mHandlerThread = new HandlerThread("Shortcuts_BHT");
            mHandlerThread.start();
        }
        mBackgroundHandler = new Handler(mHandlerThread.getLooper());
        mShortcutCommon = ShortcutCommon.getInstance();
        mShortcutRepository = ShortcutRepository.getInstance();
        mAppWidgetManager = AppWidgetManager.getInstance(context);
        mShortcutIdsToUpdate = Collections.synchronizedSet(new HashSet<>());
        mShortcutIdsToAdd = Collections.synchronizedSet(new HashSet<>());
        VehiclePowerServiceManagerHelper.getInstance()
                .unsubscribeVehiclePowerService(mVehiclePowerServiceListener);
        VehiclePowerServiceManagerHelper.getInstance()
                .subscribeVehiclePowerService(mVehiclePowerServiceListener);
        mOperationsQueue = OperationsQueue.getInstance();
        subscribeOnPAStatusChanged();
    }

    private void subscribeAppChangeListener() {
        GLog.d(TAG, "subscribeAppChangeListener()");
        mOnAllAppChangeRemoteListener = (applications, lastModifiedItem) -> {
            GLog.d(TAG, "onAllApplicationSetChanged() lastModifiedItem: " + lastModifiedItem
                    + " received");
            if (lastModifiedItem == null) {
                mBackgroundHandler.removeCallbacksAndMessages(APPS_CHANGED_TOKEN);
            }
            mBackgroundHandler.postDelayed(() -> {
                GLog.d(TAG, "onAllApplicationSetChanged() lastModifiedItem: " + lastModifiedItem);
                if (applications == null || applications.isEmpty()) {
                    GLog.d(TAG, "onAllApplicationSetChanged(); apps == null or is empty");
                    return;
                }
                if (mIsAppStopped) {
                    GLog.d(TAG, "onAllApplicationSetChanged(); App is stopped. Skip");
                    return;
                }
                synchronized (mApplications) {
                    mApplications.clear();
                    mApplications.addAll(applications);
                }
                GLog.d(TAG, "onAllApplicationSetChanged(); mApplications = " + mApplications);
                if (!mPersonalAccountReady.get()) {
                    GLog.d(TAG, "onAllApplicationSetChanged(); PersonalAccount is not ready. Skip");
                    return;
                }
                if (lastModifiedItem == null) {
                    updateAllShortcuts();
                } else {
                    updateShortcutIfExist(lastModifiedItem);
                }
            }, APPS_CHANGED_TOKEN, 0);
        };
        mOnAppChangeListener = new RemoteOnAllApplicationChangeListener(
                mOnAllAppChangeRemoteListener);
        GLog.d(TAG, "try to subscribe OnAllApplicationsChanged(), listener = " +
                mOnAppChangeListener);
        AppDrawerApplicationsManager.getInstance()
                .subscribeOnAllApplicationsChanged(mOnAppChangeListener);
    }

    private void unsubscribeAppChangeListener() {
        GLog.d(TAG, "unsubscribeAppChangeListener(), listener = " + mOnAppChangeListener);
        AppDrawerApplicationsManager.getInstance()
                .unsubscribeOnAllApplicationsChanged(mOnAppChangeListener);
    }

    private void updateShortcutIfExist(String appPackage) {
        GLog.d(TAG, "updateShortcutIfExist(); appPackage = " + appPackage);
        mShortcutRepository.getSavedShortcutData()
                .thenAccept(shortcutIdToAppId -> {
                    GLog.d(TAG, "updateShortcutIfExist(); loaded shortcut packages = "
                            + shortcutIdToAppId.values());
                    if (!shortcutIdToAppId.containsValue(appPackage)) {
                        GLog.d(TAG, String.format(Locale.US,
                                "updateShortcutIfExist(); appPackage = %s. Shortcut not found",
                                appPackage));
                        return;
                    }
                    shortcutIdToAppId.entrySet().stream()
                            .filter(idToPackage -> idToPackage.getValue().equals(appPackage))
                            .findFirst()
                            .ifPresent(idToPackage -> {
                                int shortcutId = idToPackage.getKey();
                                updateShortcut(shortcutId, appPackage);
                                mShortcutIdsToUpdate.remove(shortcutId);
                            });
                });
    }

    private void updateAllShortcuts() {
        mShortcutRepository.getSavedShortcutData()
                .thenAccept(shortcutIdToAppId -> {
                    GLog.d(TAG, "updateAllShortcuts(); loaded shortcut ids = "
                            + shortcutIdToAppId.keySet());
                    shortcutIdToAppId.forEach((key, appPackage) -> {
                        int shortcutId = key;
                        updateShortcut(shortcutId, appPackage);
                        mShortcutIdsToUpdate.remove(shortcutId);
                    });
                    // prevent concurrent modification
                    Set<Integer> idsCopy = new HashSet<>(mShortcutIdsToUpdate);
                    idsCopy.forEach(id -> {
                        tryToRecoverShortcut(id);
                        mShortcutIdsToUpdate.remove(id);
                    });

                    if (!mShortcutIdsToAdd.isEmpty()) {
                        int[] ids = mShortcutIdsToAdd.stream()
                                .mapToInt(Number::intValue)
                                .toArray();
                        directlyAddShortcut(ids);
                    }
                });
    }

    private void updateShortcut(int shortcutId, String name) {
        GLog.d(TAG, String.format(Locale.US, "updateShortcut(); shortcutId(%d), name = %s",
                shortcutId, name));
        if (!isReady()) {
            GLog.d(TAG, "updateShortcut(); mApplications or PersonalAccount aren't ready");
            return;
        }
        GLog.d(TAG, "mApplications for shortcutUpdate = " + mApplications);
        mApplications.forEach(app -> {
            if (name.equals(app.getUniqueName())) {
                boolean isInEditMode = mShortcutCommon.isInEditMode(shortcutId);
                try {
                    mShortcutCommon.updateShortcut(app, shortcutId, isInEditMode);
                } catch (InvalidAppIntentException e) {
                    GLog.d(TAG, "InvalidAppIntentException is occurred.");
                }
            }
        });
    }

    private void tryToRecoverShortcut(int shortcutId) {
        GLog.d(TAG, "tryToRecoverShortcut(); shortcutId = " + shortcutId);
        Bundle bundle = new Bundle(mAppWidgetManager.getAppWidgetOptions(shortcutId));
        String appNameExtra = !bundle.getString(KEY_SHORTCUT_ID, INVALID_APP_NAME).isEmpty() ?
                bundle.getString(KEY_SHORTCUT_ID, INVALID_APP_NAME) :
                bundle.getString(KEY_DEFINED_SHORTCUT_NAME, INVALID_APP_NAME);
        boolean needToRecover = bundle.getBoolean(ShortcutCommon.EXTRA_SHORTCUT_RECOVERY_MODE);
        GLog.d(TAG, String.format(Locale.US,
                "tryToRecoverShortcut(); appNameExtra = %s, isNeedToRecover[%b]",
                appNameExtra, needToRecover));
        if (!appNameExtra.equals(INVALID_APP_NAME) && needToRecover) {
            GLog.d(TAG, "Trying to save shortcut");
            CompletableFuture.runAsync(() ->
                                    mShortcutRepository.saveShortcutData(shortcutId, appNameExtra),
                            mOperationsQueue.getQueueExecutor())
                    .thenRunAsync(() -> {
                        GLog.d(TAG, "shortcut data is saved.");
                        updateShortcut(shortcutId, appNameExtra);
                    }, mOperationsQueue.getQueueExecutor());
        }
    }

    void updateShortcuts(int[] shortcutIds) {
        GLog.d(TAG, "updateShortcuts(); shortcutIds = " + Arrays.toString(shortcutIds));
        if (!isReady()) {
            GLog.d(TAG, "updateShortcuts(); mApplications or PersonalAccount aren't ready");
            mShortcutCommon.updateShortcutsWithLoadingSate(shortcutIds);
            List<Integer> ids = Arrays.stream(shortcutIds).boxed().collect(Collectors.toList());
            mShortcutIdsToUpdate.addAll(ids);
        } else {
            loadShortcutData(shortcutIds);
        }
    }

    private void loadShortcutData(int[] shortcutIds) {
        GLog.d(TAG, "loadShortcutData(); shortcutIds = " + Arrays.toString(shortcutIds));
        mShortcutRepository.getSavedShortcutData()
                .thenAcceptAsync(shortcutIdToAppPackage -> {
                    GLog.d(TAG, "thenAccept(loadShortcutData()); loaded shortcut ids = " +
                            shortcutIdToAppPackage.keySet());
                    for (int shortcutId : shortcutIds) {
                        if (shortcutIdToAppPackage.containsKey(shortcutId)) {
                            String appPackage = shortcutIdToAppPackage.get(shortcutId);
                            // after reboot we need to update shortcuts
                            updateShortcut(shortcutId, appPackage);
                        } else {
                            GLog.d(TAG, "loadShortcutData(); not contains key = " + shortcutId);
                            // may be undo operation
                            tryToRecoverShortcut(shortcutId);
                        }
                    }
                }, mOperationsQueue.getQueueExecutor());
    }

    void deleteShortcuts(int[] shortcutIds) {
        GLog.d(TAG, "deleteShortcuts(); shortcutIds = " + Arrays.toString(shortcutIds));
        if (mIsAppStopped || !mPersonalAccountReady.get()) {
            GLog.d(TAG, "deleteShortcuts(); App is stopped or PA is not initialized. Skip");
            return;
        }
        mShortcutRepository.removeShortcutData(shortcutIds)
                .thenRun(() -> GLog.d(TAG, "shortcut data is removed."));
    }

    public void updateShortcuts(int shortcutId) {
        updateShortcuts(new int[]{shortcutId});
    }

    public void directlyAddShortcut(final int[] shortcutIds) {
        GLog.d(TAG, "directlyAddShortcut(); shortcutIds = " + Arrays.toString(shortcutIds));
        for (int id : shortcutIds) {
            // directly adding a shortcut without opening the configuration activity
            Bundle bundle = new Bundle(mAppWidgetManager.getAppWidgetOptions(id));
            String shortcutName = bundle.getString(KEY_DEFINED_SHORTCUT_NAME);
            boolean isAdded = bundle.getString(KEY_SHORTCUT_ID) != null;
            if (shortcutName == null || isAdded) {
                continue;
            }
            if (!isReady()) {
                GLog.d(TAG, "directlyAddShortcut(); mApplications or PersonalAccount aren't ready");
                mShortcutIdsToAdd.add(id);
                continue;
            }
            mApplications.stream()
                    .filter(application -> application.getUniqueName().equals(shortcutName))
                    .findFirst()
                    .ifPresent(application -> {
                        try {
                            ShortcutCommon.getInstance()
                                    .updateShortcut(application, id, false);
                            ShortcutRepository.getInstance()
                                    .saveShortcutData(id, application.getUniqueName());
                            mShortcutIdsToAdd.remove(id);
                            GLog.d(TAG, "directlyAddShortcut() SUCCESS: " + application.getLabel());
                        } catch (InvalidAppIntentException e) {
                            GLog.d(TAG, "directlyAddShortcut(): " + e.getMessage());
                        }
                    });
        }
        if (!mShortcutIdsToAdd.isEmpty()) {
            int[] ids = mShortcutIdsToAdd.stream()
                    .mapToInt(Number::intValue)
                    .toArray();
            mShortcutCommon.updateShortcutsWithLoadingSate(ids);
        }
    }

    public boolean isPAReady() {
        return mPersonalAccountReady.get() && !mIsAppStopped;
    }

    private boolean isReady() {
        return mApplications != null && !mApplications.isEmpty() && isPAReady();
    }

    private void subscribeOnPAStatusChanged() {
        GLog.d(TAG, "subscribeOnPAStatusChanged()");
        mPAStatusChangeListener = new RemoteOnPAStatusChangeListener.PAStatusChangeListener() {
            @Override
            public void onStatusChanged(int status) {
            }

            @Override
            public void onReady(boolean isReady) {
                GLog.d(TAG, String.format(Locale.US,
                        "onPersonalAccountReady() newStatus[%b]; oldStatus[%b]",
                        isReady, mPersonalAccountReady.get()));
                mPersonalAccountReady.set(isReady);
                if (isReady()) {
                    mBackgroundHandler.removeCallbacksAndMessages(PA_READY_TOKEN);
                    mBackgroundHandler.postDelayed(() -> updateAllShortcuts(), PA_READY_TOKEN, 0);
                } else if (!isReady){
                    ShortcutRepository.getInstance().clearCache();
                }
            }
        };

        mRemoteOnPAStatusChangeListener = new RemoteOnPAStatusChangeListener(mPAStatusChangeListener);
        PersonalAccountManager.getInstance()
                .subscribeOnPAStatusChanged(mRemoteOnPAStatusChangeListener);
    }

    private final VehiclePowerServiceListener mVehiclePowerServiceListener =
            new VehiclePowerServiceListener() {
                @Override
                public void notifyVPMState(VehiclePowerServiceState state) {
                    GLog.d(TAG, "state = " + state);
                    switch (state) {
                        case VPM_ON_APP_STOP:
                            mIsAppStopped = true;
                            unsubscribeAppChangeListener();
                            break;
                        case VPM_ON_APP_START:
                        case VPM_ON_APP_RESUME:
                        case VPM_ON_APP_RESTART:
                            mIsAppStopped = false;
                            mApplications.clear();
                            subscribeAppChangeListener();
                            break;
                        default:
                            break;
                    }
                }
            };

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final ShortcutUpdateHandler sInstance = new ShortcutUpdateHandler();
    }
}