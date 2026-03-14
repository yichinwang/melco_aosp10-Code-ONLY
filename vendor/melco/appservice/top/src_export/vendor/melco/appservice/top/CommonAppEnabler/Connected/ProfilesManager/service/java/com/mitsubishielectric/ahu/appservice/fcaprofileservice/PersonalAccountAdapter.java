/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaprofileservice;

import android.annotation.NonNull;
import android.net.Uri;
import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.fca.uconnect.managers.IProfilesManager;
import com.fca.uconnectservice.AppManagerConstants;
import com.mitsubishielectric.ahu.appservice.fcaprofileservice.FcaProfileServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaFailCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaProfileChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaSyncTypeCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.ParselFCAProfile;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.FCAProfile;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountCloudInterface;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountCloudListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceCallback;
import com.mitsubishielectric.ahu.lib.utillib.adapters.ICaeAdapter;
import com.mitsubishielectric.ahu.lib.utillib.log.json.JSONLoggerWithErrorStatusCheck;
import com.mitsubishielectric.ahu.lib.utillib.Utils;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

import org.json.JSONException;
import org.json.JSONObject;

public final class PersonalAccountAdapter implements ICaeAdapter<IPersonalAccountServiceCallback> {
    private static final PersonalAccountAdapter INSTANCE = new PersonalAccountAdapter();

    private IPersonalAccountServiceCallback mPASBinder = null;
    private IPersonalAccountCloudInterface mPersonalAccountCloudInterface = null;

    private Map<String,RemoteCallbackList<IFcaFailCallback>> mIFcaFailCallback =
            new ConcurrentHashMap<>();
    private RemoteCallbackList<IFcaProfileChangeCallback> mIFcaProfileChangeCallback =
            new RemoteCallbackList<>();
    private RemoteCallbackList<IFcaSyncTypeCallback> mIFcaSyncTypeCallback =
            new RemoteCallbackList<>();

    private ExecutorService mLockStateHandlerThreadPool = null;
    private Handler mAidlPersonalAccountCallbacksEventsHandler = null;

    /**
     * Defines the maximum amount of time to wait before sending onProfileDataChange notification.
     * Notification can be sent before this timeout expires if the PROFILE_DATA_UNLOCKED
     * has been received (before or after the start of awaiting). TimeUnit is MILLISECONDS.
     */
    private static final long PAS_UNLOCK_WAIT_TIME = (long)(1 * 60 * 1000);

    /**
     * Valet profile ID from PAS used to identify if valet mode is active.
     */
    public static final String PAS_VALET_ACCOUT_ID = "6";

    private AtomicBoolean mPASLockState = new AtomicBoolean(false);
    private final Lock mPASLockStateLock = new ReentrantLock();
    private final Condition mPASLockStateCv = mPASLockStateLock.newCondition();

    private final AtomicBoolean mIsSettingsChangeReceivedOnLockedState =
            new AtomicBoolean(false);

    // tag-constants to log CPA data
    private static final String LOG_TAG_UPLOAD_LOGICAL = "upload_logical";
    private static final String LOG_TAG_UPLOAD_PHYSICAL = "upload_physical";
    private static final String LOG_TAG_DOWNLOAD_LOGICAL = "download_logical";
    private static final String LOG_TAG_DOWNLOAD_PHYSICAL = "download_physical";
    private static final String LOG_VAL_EMPTY_JSON_OBJECT = "Empty_JSONObject";

    private JSONLoggerWithErrorStatusCheck mJsonLogger = new JSONLoggerWithErrorStatusCheck(
            FcaProfileServiceLog.FUNC_ID_CAE_PROFILE_DATA,
            FcaProfileServiceLog.LOG_ID_PROFILE_DATA_LOG,
            FcaProfileServiceLog.LOG_ID_JSON_EXCEPTION_WITH_ARGUMENT);

    /**
     * AtomicReference is used because usage of monitor-based synchronization is redundant
     * since according the current logic read and write operations are mutually excluded.
     * (ProfileNotAvailableException will occur when a new request is received before
     * the completion of the previous one (that includes both success and error notification))
     */
    private AtomicReference<String> mProfileDataSetCallingPackageName = new AtomicReference<>();

    /**
     * CloudDataErrorTypes constatnts from PAS
     */
    private static final int SET_DOWNLOAD_SYNC_ERROR    = 1;
    private static final int SET_UPLOAD_SYNC_ERROR      = 2;
    private static final int SET_PROFILE_DATA_ERROR     = 3;
    private static final int SET_PROFILE_LOCKED         = 4;
    private static final int SET_PROFILE_UNLOCKED       = 5;

    // it is an Early Loading Singleton
    private PersonalAccountAdapter() {}

    public static PersonalAccountAdapter getInstance() {
        return INSTANCE;
    }

    // the following methods can be invoked in an invocation chain to simplify initialization
    public PersonalAccountAdapter setCallbacksHandler(Handler mAidlProfileServiceHandler) {
        mAidlPersonalAccountCallbacksEventsHandler = mAidlProfileServiceHandler;
        return this;
    }

    public PersonalAccountAdapter setFailCallbacks(
            Map<String,RemoteCallbackList<IFcaFailCallback>> callbacks) {
        mIFcaFailCallback = callbacks;
        return this;
    }

    public PersonalAccountAdapter setProfileChangeCallbacks(
            RemoteCallbackList<IFcaProfileChangeCallback> callbacks) {
        mIFcaProfileChangeCallback = callbacks;
        return this;
    }

    public PersonalAccountAdapter setSyncTypeCallbacks(
            RemoteCallbackList<IFcaSyncTypeCallback> callbacks) {
        mIFcaSyncTypeCallback = callbacks;
        return this;
    }

    @Override
    public boolean initializeConnection(@NonNull IPersonalAccountServiceCallback mPASCallback) {
        if (isAdapterInitialized()) {
            terminateConnection();
        }

        mLockStateHandlerThreadPool = Executors.newSingleThreadExecutor();
        mPASBinder = mPASCallback;
        boolean result = false;
        try {
            // get PersonalAccount AIDL to list, add and remove events
            mPersonalAccountCloudInterface = mPASBinder.registerCloudInterfaces();
            MLog.i(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_GET_CLOUD_AIDL);

            // register PASCloudListener
            mPASBinder.registerProfileManagerCallBack(mPersonalAccountCloudListener);
            result = true;
        } catch (RemoteException e) {
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
        }
        return result;
    }

    @Override
    public boolean terminateConnection() {
        if (isAdapterInitialized()) {
            try {
                mPASBinder.unregisterProfileManagerCallBack(mPersonalAccountCloudListener);
            } catch (RemoteException e) {
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
            } finally {
                mPASBinder = null;
                mPersonalAccountCloudInterface = null;
                mLockStateHandlerThreadPool.shutdownNow();
            }
        }
        return true;
    }

    private final IPersonalAccountCloudListener mPersonalAccountCloudListener =
            new IPersonalAccountCloudListener.Stub() {

        @Override
        public void notifySettingsChange() {
            /* ProfilesManager should check that the ProfilePropertyChangeMonitor logic
             * is not active in case of changing the profile settings on the HU side.
             * Then notify 2nd PartyApp about changing profile settings.
             *
             * Otherwise ProfilesManager must not send the "notifyProfileDataChange" notification
             * as a result of the "set" request if PAS has not notified about at least a single
             * successful modification in "Other Services".
             * As a result "set" operation cannot be executed at the same time with the HMI
             * modifications (it is not allowed for HMI to modify CPA data if there is the "set"
             * request from ProfilesManager is active due to PROFILE_LOCKED feature).
             */
            if (!ProfilePropertyChangeMonitor.getInstance().isMonitoringActive()) {
                /* 1) If the current profile data lock state is UNLOCKED, then all
                 *    the notifications are forwarded to 2ndPartyApps since they
                 *    are considered unique;
                 * 2) If the current profile data lock state is LOCKED, then only
                 *    a single (the very first) notification must be forwarded once
                 *    the UNLOCKED state is notified or PAS_UNLOCK_WAIT_TIME is elapsed.
                 *    The rest must be restrained because they are meant to be
                 *    duplicates of the very first one.
                 */
                if (!mPASLockState.get() ||
                        mIsSettingsChangeReceivedOnLockedState.compareAndSet(false, true)) {
                    notifyProfileDataChange();
                }
            }
        }

        @Override
        public void notifyErrorStatus(int errorType) {
            switch (errorType) {
                case SET_PROFILE_LOCKED:
                case SET_PROFILE_UNLOCKED:
                    mLockStateHandlerThreadPool.execute(() -> {
                        processLockStateChangeAsync(errorType);
                    });
                    break;
                default:
                    /* All the notifications that result in initiating broadcasting to 2ndPartyApps
                     * must be posted to a single-thread pool since only a single broadcast
                     * is allowed to be started on the specific RemoteCallbacksList object.
                     */
                    mAidlPersonalAccountCallbacksEventsHandler.post(() -> {
                        notifyErrorStatusAsync(errorType);
                    });
            }
        }

        @Override
        public void notifyProfileChange(String accountId, String username, Uri avatarUri) {
            mAidlPersonalAccountCallbacksEventsHandler.post(() -> {
                notifyProfileChangeAsync(accountId, username, avatarUri);
            });
        }

        @Override
        public void notifyProfileList(List<FCAProfile> fcaProfileList) {
            mAidlPersonalAccountCallbacksEventsHandler.post(() -> {
                notifyProfileListAsync(fcaProfileList);
            });
        }

        @Override
        public void onUploadSyncTypeChange(int newSyncType) {
            mAidlPersonalAccountCallbacksEventsHandler.post(() -> {
                onUploadSyncTypeChangeAsync(newSyncType);
            });
        }

        @Override
        public void onDownloadSyncTypeChange(int newSyncType) {
            mAidlPersonalAccountCallbacksEventsHandler.post(() -> {
                onDownloadSyncTypeChangeAsync(newSyncType);
            });
        }

        @Override
        public void notifyProfilePropertyChangeNotificationCount(int count) {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_NOTIFY_PROFILE_PROPERTY_CHANGE_NOTIFICATION_COUNT,
                    count);
            ProfilePropertyChangeMonitor.getInstance().start(count);
        }

        @Override
        public void notifyProfilePropertyChangeToCloud(int moduleId, int status) {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_NOTIFY_PROFILE_PROPERTY_CHANGE_TO_CLOUD,
                    moduleId, status);
            ProfilePropertyChangeMonitor.getInstance().receiveProfileChange(status);
        }
    };

    private void notifySettingsChangeAsync() {
        MLog.i(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_NOTIFY_SETTINGS_CHANGE);
        for (int i = mIFcaProfileChangeCallback.beginBroadcast() - 1; i >= 0; i--) {
            try {
                mIFcaProfileChangeCallback.getBroadcastItem(i).onProfileDataChange();
            } catch (RemoteException e) {
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
            }
        }
        mIFcaProfileChangeCallback.finishBroadcast();
    }

    public void notifyProfileDataChange() {
        mAidlPersonalAccountCallbacksEventsHandler.post(() -> {
            // If this notification is initiated during PROFILE_DATA_LOCKED state, then we need
            // to wait a considerable amount of time for PROFILE_DATA_UNLOCKED to process
            // the notification. If the timeout has been elapsed, the notification is sent
            // regardless of the lock state. Please refer to CACDF-160795 for additional details.
            if (mPASLockState.get()) {
                mPASLockStateLock.lock();
                try {
                    boolean isTimeoutElapsed = false;
                    // this loop is needed to prevent spurious wakeups from affecting the logic.
                    while (!isTimeoutElapsed && mPASLockState.get()) {
                        isTimeoutElapsed =
                                !mPASLockStateCv.await(PAS_UNLOCK_WAIT_TIME, TimeUnit.MILLISECONDS);
                        if (isTimeoutElapsed) {
                            mIsSettingsChangeReceivedOnLockedState.set(false);
                            MLog.w(FcaProfileServiceLog.FUNC_ID,
                                    FcaProfileServiceLog.LOG_ID_TIMEOUT_IS_OVER);
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    mPASLockStateLock.unlock();
                }
            }

            notifySettingsChangeAsync();
        });
    }

    private void broadcastSetSyncError(int errorType) {
        // notify all subscribers about the setting failure of sync type
        for (RemoteCallbackList<IFcaFailCallback> listeners : mIFcaFailCallback.values()) {
            for (int i = listeners.beginBroadcast() - 1; i >= 0; i--) {
                try {
                    switch (errorType) {
                        case SET_DOWNLOAD_SYNC_ERROR:
                            listeners.getBroadcastItem(i).onDownloadSyncTypeFail();
                            break;
                        case SET_UPLOAD_SYNC_ERROR:
                            listeners.getBroadcastItem(i).onUploadSyncTypeFailed();
                            break;
                    }
                } catch (RemoteException e) {
                    MLog.w(FcaProfileServiceLog.FUNC_ID,
                            FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
                }
            }
            listeners.finishBroadcast();
        }
    }

    private void broadcastSetProfileDataError() {
        String packageName = mProfileDataSetCallingPackageName.get();

        if (mIFcaFailCallback.containsKey(packageName)) {
            RemoteCallbackList<IFcaFailCallback> listeners = mIFcaFailCallback.get(packageName);
            for (int i = listeners.beginBroadcast() - 1; i >= 0; i--) {
                try {
                    listeners.getBroadcastItem(i).onSetConnectedProfileDataFailed();
                } catch (RemoteException e) {
                    MLog.w(FcaProfileServiceLog.FUNC_ID,
                            FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
                }
            }
            listeners.finishBroadcast();
        }
    }

    private void notifyErrorStatusAsync(int errorType) {
        MLog.i(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_NOTIFY_ERROR_STATUS, errorType);

        switch (errorType) {
            case SET_DOWNLOAD_SYNC_ERROR:
            case SET_UPLOAD_SYNC_ERROR:
                broadcastSetSyncError(errorType);
                break;
            case SET_PROFILE_DATA_ERROR:
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_NOTIFY_ERROR_STATUS_SET_PROFILE_DATA_ERROR);
                ProfilePropertyChangeMonitor.getInstance().receiveProfileChangeError();
                broadcastSetProfileDataError();
                break;
            default:
                break;
        }
    }

    private void processLockStateChangeAsync(int errorType) {
        switch (errorType) {
            case SET_PROFILE_LOCKED:
                if (mPASLockState.compareAndSet(false, true)) {
                    MLog.i(FcaProfileServiceLog.FUNC_ID,
                            FcaProfileServiceLog.LOG_ID_PROFILE_DATA_IS_LOCKED);
                }
                break;
            case SET_PROFILE_UNLOCKED:
                if (mPASLockState.compareAndSet(true, false)) {
                    MLog.i(FcaProfileServiceLog.FUNC_ID,
                            FcaProfileServiceLog.LOG_ID_PROFILE_DATA_IS_NOT_LOCKED);
                    mIsSettingsChangeReceivedOnLockedState.set(false);

                    mPASLockStateLock.lock();
                    try {
                        mPASLockStateCv.signalAll();
                    } finally {
                        mPASLockStateLock.unlock();
                    }
                }
                break;
            default:
                break;
        }
    }

    private void notifyProfileChangeAsync(String accountId, String username, Uri avatarUri) {
        MLog.i(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_NOTIFY_PROFILE_CHANGE);

        ParselFCAProfile parselFCAProfile = new ParselFCAProfile(
                profileIdValetModeConvert(accountId), username, URI.create(avatarUri.toString()));

        for (int i = mIFcaProfileChangeCallback.beginBroadcast() - 1; i >= 0; i--) {
            try {
                mIFcaProfileChangeCallback.getBroadcastItem(i)
                        .onCurrentProfileChange(parselFCAProfile);
            } catch (RemoteException e) {
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
            }
        }
        mIFcaProfileChangeCallback.finishBroadcast();
    }

    private void notifyProfileListAsync(List<FCAProfile> fcaProfileList) {
        MLog.i(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_NOTIFY_PROFILE_LIST);

        // fetch the list of currently existing profiles
        ProfilesDataStorageManager.getInstance().updateCurrentProfilesList(fcaProfileList.stream()
                .map(profile -> profileIdValetModeConvert(profile.getProfileId()))
                .collect(Collectors.toList()));

        ParselFCAProfile[] parselFCAProfileArr = new ParselFCAProfile[fcaProfileList.size()];

        for (int j = 0; j < fcaProfileList.size(); j++) {
            String profileId = fcaProfileList.get(j).getProfileId();

            parselFCAProfileArr[j] = new ParselFCAProfile(
                    profileIdValetModeConvert(profileId),
                    fcaProfileList.get(j).getUserName(),
                    URI.create(fcaProfileList.get(j).getAvatarUri().toString()));
        }

        for (int i = mIFcaProfileChangeCallback.beginBroadcast() - 1; i >= 0; i--) {
            try {
                mIFcaProfileChangeCallback.getBroadcastItem(i)
                        .onProfileListChange(parselFCAProfileArr);
            } catch (RemoteException e) {
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
            }
        }
        mIFcaProfileChangeCallback.finishBroadcast();
    }

    private void onUploadSyncTypeChangeAsync(int newSyncType) {
        MLog.i(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_ON_UPLOAD_SYNC_TYPE, newSyncType);

        for (int i = mIFcaSyncTypeCallback.beginBroadcast() - 1; i >= 0; i--) {
            try {
                mIFcaSyncTypeCallback.getBroadcastItem(i)
                        .onUploadSyncTypeChange(newSyncType);
            } catch (RemoteException e) {
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
            }
        }
        mIFcaSyncTypeCallback.finishBroadcast();
    }

    private void onDownloadSyncTypeChangeAsync(int newSyncType) {
        MLog.i(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_ON_DOWNLOAD_SYNC_TYPE, newSyncType);

        for (int i = mIFcaSyncTypeCallback.beginBroadcast() - 1; i >= 0; i--) {
            try {
                mIFcaSyncTypeCallback.getBroadcastItem(i)
                        .onDownloadSyncTypeChange(newSyncType);
            } catch (RemoteException e) {
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
            }
        }
        mIFcaSyncTypeCallback.finishBroadcast();
    }

    public ParselFCAProfile getCurrentProfile() {
        checkProfileDataNotAvailableState();
        ParselFCAProfile parselFCAProfile = null;

        if (!isAdapterInitialized()) {
            return parselFCAProfile;
        }

        try {
            FCAProfile fcaProfile = mPersonalAccountCloudInterface.getCurrentProfile();

            if (fcaProfile != null) {
                parselFCAProfile = new ParselFCAProfile(
                        profileIdValetModeConvert(fcaProfile.getProfileId()),
                        fcaProfile.getUserName(),
                        URI.create(fcaProfile.getAvatarUri().toString()));
            }
            else {
                // if IllegalStateException is thrown as a result of this check,
                // then PAS has returned null due to PROFILE_LOCKED state.
                checkProfileDataNotAvailableState();
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_PERSONAL_ACC_FCAPROFILE_NULL);
            }
        } catch (RemoteException e) {
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
        }

        return parselFCAProfile;
    }

    public ParselFCAProfile[] getProfileList() {
        checkProfileDataNotAvailableState();
        ParselFCAProfile[] parselFCAProfileArr = null;

        if (!isAdapterInitialized()) {
            return parselFCAProfileArr;
        }

        try {
            List<FCAProfile> mFCAProfileList = new ArrayList<FCAProfile>();
            mFCAProfileList = mPersonalAccountCloudInterface.getProfileList();

            if (mFCAProfileList != null) {
                parselFCAProfileArr = new ParselFCAProfile[mFCAProfileList.size()];

                for (int i = 0; i < mFCAProfileList.size(); i++) {
                    parselFCAProfileArr[i] = new ParselFCAProfile(
                            profileIdValetModeConvert(mFCAProfileList.get(i).getProfileId()),
                            mFCAProfileList.get(i).getUserName(),
                            URI.create(mFCAProfileList.get(i).getAvatarUri().toString()));
                }
            }
            else {
                // if IllegalStateException is thrown as a result of this check,
                // then PAS has returned null due to PROFILE_LOCKED state.
                checkProfileDataNotAvailableState();
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_PERSONAL_ACC_FCAPROFILE_LIST_NULL);
            }
        } catch (RemoteException e) {
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
        }

        return parselFCAProfileArr;
    }

    /** throws IllegalStateException if the current PAS state is LOCKED */
    private void checkProfileDataNotAvailableState() {
        if (mPASLockState.get()) {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_PROFILE_DATA_LOCKED);
            throw new IllegalStateException();
        }
    }

    public Map<String,String> getConnectedProfileData(int type) {
        checkProfileDataNotAvailableState();

        Map<String,String> resultingMap = new HashMap<>();

        if (!isAdapterInitialized()) {
            return resultingMap;
        }

        ParselFCAProfile profile = getCurrentProfile();
        String profileId = profile != null ? profile.getProfileID() : new String();

        if (type == IProfilesManager.VALUE_TYPE_DIFF) {
            /**
             * Since the HU data is considered prioritized, its data will be returned as DIFF,
             * filtering out all data sets which equal the cached ones
             * (which 2ndPartyApps are already aware of).
             */
            resultingMap = getAllProfileData();
            resultingMap.entrySet().removeAll(ProfilesDataStorageManager.getInstance()
                    .readCachedProfileData(profileId).entrySet());
        } else {
            resultingMap = getAllProfileData();
        }

        /**
         * The data returned from getConnectedProfileData() must be considered in the profile cache
         * regardless of a request type (ALL or DIFF) because this cache is meant to store data
         * that 2ndPartyApps are aware of to calculate DIFF later.
         */
        ProfilesDataStorageManager.getInstance().writeCachedProfileData(profileId, resultingMap);

        Map<String,String> logicalData =
                ProfileDataConverter.convertPhysicalDataToLogical(resultingMap);

        // for logging purposes
        if (!logicalData.isEmpty()) {
            mJsonLogger.logJson(LOG_TAG_UPLOAD_LOGICAL,
                    ProfileDataConverter.convertStringMapToJsonObject(logicalData));
        } else {
            mJsonLogger.logJson(LOG_TAG_UPLOAD_LOGICAL, LOG_VAL_EMPTY_JSON_OBJECT);
        }

        return logicalData;
    }

    public boolean setConnectedProfileData(Map<String,String> logicalData, int type,
            String callingPackageName) {
        checkProfileDataNotAvailableState();

        // for logging purposes
        if (!logicalData.isEmpty()) {
            mJsonLogger.logJson(LOG_TAG_DOWNLOAD_LOGICAL,
                    ProfileDataConverter.convertStringMapToJsonObject(logicalData));
        } else {
            mJsonLogger.logJson(LOG_TAG_DOWNLOAD_LOGICAL, LOG_VAL_EMPTY_JSON_OBJECT);
        }

        // it is guarded by mPASLockState (PAS_UNLOCKED is notified only
        // after receving success or error statuses)
        mProfileDataSetCallingPackageName.set(callingPackageName);

        boolean res = false;

        if (!isAdapterInitialized()) {
            return res;
        }

        // get future obj to wait for notification about the number of affected "Other Services"
        Callable<Integer> waitForProfileChangeMonitorTask =
                () -> ProfilePropertyChangeMonitor.getInstance().waitForStartAndGetModuleCount();
        Future<Integer> affectedModuleCountFuture = Executors.newSingleThreadExecutor()
                .submit(waitForProfileChangeMonitorTask);

        try {
            Map<String,String> physicalData =
                    ProfileDataConverter.convertLogicalDataToPhysical(logicalData);

            if (!physicalData.isEmpty()) {
                JSONObject pasDataJsonPhysical =
                        ProfileDataConverter.convertStringMapToJsonObject(physicalData);
                mJsonLogger.logJson(LOG_TAG_DOWNLOAD_PHYSICAL, pasDataJsonPhysical);

                /**
                 * Once the request to set data is submitted, update the cache for the current
                 * profile with the data specified as an argument of the "set" request.
                 * Because this data is the last known to 2ndPartyApps and will be used for
                 * DIFF calculation later.
                 *
                 * Suppose some data sets are rejected by Other Services (HU). In that case, the
                 * next getConnectedProfileData(DIFF) request will return the actual (HU) values of
                 * rejected keys (because they differ from the cached data), excluding successfully
                 * accepted data sets (because they will correspond to the cached data).
                 */
                ParselFCAProfile profile = getCurrentProfile();
                String profileId = profile != null ? profile.getProfileID() : new String();

                mPersonalAccountCloudInterface.setAllProfileData(pasDataJsonPhysical.toString());

                ProfilesDataStorageManager.getInstance()
                        .writeCachedProfileData(profileId, physicalData);

                res = true;
            } else {
                mJsonLogger.logJson(LOG_TAG_DOWNLOAD_PHYSICAL, LOG_VAL_EMPTY_JSON_OBJECT);
            }
        } catch (RemoteException e) {
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
        }

        // if the result is "false" at this step, then the PAS has not been requested
        // due to some system error that has occured on the ProfilesManager's side.
        if (!res) {
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_SET_CONNECTED_PROFILE_DATA_PAS_HAS_NOT_BEEN_REQUESTED);
            // cancel the initiation of the PropertyChangeMonitor
            ProfilePropertyChangeMonitor.getInstance().receiveProfileChangeError();
            broadcastSetProfileDataError();
        } else {
            int affectedModuleCount = -1;
            try {
                // wait for notification from PAS to get number of affected "Other Services".
                // this thread will not be blocked forever because there is a timeout in
                // ProfilePropertyChangeMonitor::waitForStartAndGetModuleCount()
                affectedModuleCount = affectedModuleCountFuture.get();
            } catch (InterruptedException|ExecutionException e) {
                String logMsg = e.getMessage();
                if (logMsg == null) {
                    logMsg = "Exception:message is empty";
                }

                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_AFFECTED_MODULE_COUNT_FUTURE_GET_EXCEPTION,
                        logMsg);

                if (e instanceof InterruptedException) {
                    /**
                     * We can get here only from a remote AIDL-call context, i.e., from here:
                     * setConnectedProfileData (FcaProfileService)
                     * This means this code is executed in a thread pool the platform maintains
                     * inside our process. Therefore, as we do not control the entire call stack of
                     * the interrupted thread, we should propagate this exception
                     * to the upper level.
                     */
                    Thread.currentThread().interrupt();
                }
            }

            if (affectedModuleCount <= 0) {
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_AFFECTED_MODULE_COUNT_IS_NOT_POSITIVE,
                        affectedModuleCount);

                /**
                 * Set the result to "false" if affectedModuleCount <= 0, it can happen due to:
                 * 1) The notification about the number of affected sub-modules
                 *    has not been received (because of timeout, etc);
                 * 2) PAS has decided that there are no affected sub-modules and
                 *    this operation can be skipped;
                 * 3) PAS has notified onSetProfileDataError() instead of the expecting number
                 *    of the affected sub-modules.
                 */
                res = false;
            }
        }

        return res;
    }

    public int getUploadSyncType() {
        // value returned by default VALUE_UPLOAD_SYNC_TYPE_MANUAL, corresponding to "1"
        int uploadSyncType = IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL;

        if (!isAdapterInitialized()) {
            return uploadSyncType;
        }

        try {
            int res = mPersonalAccountCloudInterface.getUploadSyncType();
            if (res == IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_AUTO) {
                uploadSyncType = res;
            }
        } catch (RemoteException e) {
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
        }

        return uploadSyncType;
    }

    public boolean setUploadSyncType(int type) {
        boolean isUploadTypeSet = false;

        if (!isAdapterInitialized()) {
            return isUploadTypeSet;
        }

        try {
            isUploadTypeSet = mPersonalAccountCloudInterface.setUploadSyncType(type);
        } catch (RemoteException e) {
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
        }

        return isUploadTypeSet;
    }

    public int getDownloadSyncType() {
        // value returned by default VALUE_DOWNLOAD_SYNC_TYPE_MANUAL, corresponding to "1"
        int downloadSyncType = IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_MANUAL;

        if (!isAdapterInitialized()) {
            return downloadSyncType;
        }

        try {
            int res = mPersonalAccountCloudInterface.getDownloadSyncType();
            if (res == IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_AUTO) {
                downloadSyncType = res;
            }
        } catch (RemoteException e) {
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
        }

        return downloadSyncType;
    }

    public boolean setDownloadSyncType(int type) {
        boolean isDownloadTypeSet = false;

        if (!isAdapterInitialized()) {
            return isDownloadTypeSet;
        }

        try {
            isDownloadTypeSet = mPersonalAccountCloudInterface.setDownloadSyncType(type);
        } catch (RemoteException e) {
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
        }

        return isDownloadTypeSet;
    }

    @Override
    public boolean isAdapterInitialized() {
        boolean res = true;

        if (mPersonalAccountCloudInterface == null || mPASBinder == null
                || mAidlPersonalAccountCallbacksEventsHandler == null) {
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_GET_DOWNLOAD_SYNC_TYPE_FAILED_BINDER_IS_NULL);
            res = false;
        }

        return res;
    }

    /**
     * Method requests all ProfileData from PAS and converts it to Map
     * @return ProfileData map OR an empty map if an error occurs
     */
    private Map<String,String> getAllProfileData() {
        MLog.i(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_GET_ALL_PROFILE_DATA);
        Map<String,String> newProfileData = new HashMap<>();

        try {
            // retrieving profile data from PAS
            String profileDataString = mPersonalAccountCloudInterface.getAllProfileData();

            if (profileDataString != null) {
                JSONObject profileDataJsonObj = new JSONObject(profileDataString);

                // for logging purposes during getConnectedProfileData() and initialize()
                if (profileDataJsonObj.length() > 0) {
                    mJsonLogger.logJson(LOG_TAG_UPLOAD_PHYSICAL, profileDataJsonObj);
                } else {
                    mJsonLogger.logJson(LOG_TAG_UPLOAD_PHYSICAL, LOG_VAL_EMPTY_JSON_OBJECT);
                }

                newProfileData =
                        ProfileDataConverter.convertJsonObjectToStringMap(profileDataJsonObj);
            } else {
                // if IllegalStateException is thrown as a result of this check,
                // then PAS has returned null due to PROFILE_LOCKED state.
                checkProfileDataNotAvailableState();
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_PROFILE_DATA_IS_NULL);
            }
        } catch (RemoteException e) {
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
            // return an empty map in case of an error
        } catch (JSONException e) {
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_JSON_EXCEPTION,
                    Utils.getLastMethodFromThrowable(e));
            // return an empty map in case of an error
            newProfileData.clear();
        }

        return newProfileData;
    }

    private String profileIdValetModeConvert(String fcaProfileId) {
        return PAS_VALET_ACCOUT_ID.equals(fcaProfileId) ?
                IProfilesManager.VALUE_PROFILE_ID_VALET_MODE : fcaProfileId;
    }
}
