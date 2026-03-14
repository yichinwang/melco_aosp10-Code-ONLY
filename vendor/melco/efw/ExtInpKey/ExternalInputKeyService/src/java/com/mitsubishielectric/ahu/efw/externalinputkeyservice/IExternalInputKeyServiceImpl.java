/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice;

import static com.mitsubishielectric.ahu.efw.externalinputkeyservice.ExternalInputKeyServiceLog.EIKS;
import static com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter.KeyPressType.LONG_PRESS_EVENT;
import static com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter.KeyPressType.PRESS_EVENT;
import static com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter.KeyPressType.RELEASE_EVENT;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.ExternalInputKeyServiceLog.LogID;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.androidfwkeyhandler.IAndroidFwKeySender;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter.AndroidFwKeyConverter;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter.IAndroidFwKeyConverter;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter.ISecondPartyAppKeyConverter;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter.SecondPartyAppKeyConverter;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyService;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;

public class IExternalInputKeyServiceImpl extends IExternalInputKeyService.Stub {

    static {
        System.loadLibrary("externalinputkey_jni");
    }

    private static final String TAG = "IExternalInputKeyServiceImpl";
    private static final String TEMPORARY_DISABLE_PERMISSION =
            "com.mitsubishielectric.ahu.efw.externalinputkeyservice.permission.TEMPORARY_DISABLE";
    private static final String MONITOR_KEY_PERMISSION =
            "com.mitsubishielectric.ahu.efw.externalinputkeyservice.permission.MONITOR_KEY";
    private static final int KEY_RANGE_MAX = 255;
    private static final int KEY_RANGE_MIN = 0;

    private final Context mContext;
    private final List<Integer> mAllKeyList;
    private final List<Integer> mMonitorKeyList;

    private final Object mLockObj = new Object();

    private IAndroidFwKeySender mAndroidFwKeySender;
    private ISecondPartyAppKeyConverter mSecondPartyAppKeyConverter =
            new SecondPartyAppKeyConverter();
    private IAndroidFwKeyConverter mAndroidFwKeyConverter = new AndroidFwKeyConverter();

    public IExternalInputKeyServiceImpl(
            Context context, List<Integer> allKeys, List<Integer> monitorKeys) {
        mContext = Objects.requireNonNull(context, "IExternalInputKeyServiceImpl: Context is null");
        this.mAllKeyList =
                Objects.requireNonNull(allKeys, "IExternalInputKeyServiceImpl: AllKeyList is null");
        this.mMonitorKeyList =
                Objects.requireNonNull(
                        monitorKeys, "IExternalInputKeyServiceImpl: MonitorKeys is null");
    }

    interface IRemoteCallbackDied<E extends IExternalInputKeyServiceListener> {
        public void remoteCallbackDied(E callback, Object cookie);
    }

    static class RemoteCallbackListWithDiedCB<E extends IExternalInputKeyServiceListener>
            extends RemoteCallbackList<E> {
        IRemoteCallbackDied<E> mRemoteCallbackDied;

        public RemoteCallbackListWithDiedCB(IRemoteCallbackDied<E> remoteCallbackDied) {
            mRemoteCallbackDied = remoteCallbackDied;
        }

        @Override
        public void onCallbackDied(E callback, Object cookie) {
            super.onCallbackDied(callback, cookie);
            mRemoteCallbackDied.remoteCallbackDied(callback, cookie);
        }
    }

    class RemoteCallbackDied implements IRemoteCallbackDied<IExternalInputKeyServiceListener> {
        @Override
        public void remoteCallbackDied(IExternalInputKeyServiceListener listener, Object cookie) {
            ListenerContext listenerContext = (ListenerContext) cookie;
            int listenerId = getListenerId(listener);
            synchronized (mLockObj) {
                if (isProviderExistsNative(listenerContext.pid)) {
                    MLog.d(
                            EIKS,
                            LogID.ExternalInputKeyServiceImpl_RemoveClient,
                            listenerContext.pid,
                            listenerId);
                    removeProviderNative(listenerContext.pid);
                } else {
                    MLog.d(
                            EIKS,
                            LogID.ExternalInputKeyServiceImpl_ClientAlreadyRemoved,
                            listenerContext.pid,
                            listenerId);
                }
            }
        }
    };

    private final IRemoteCallbackDied<IExternalInputKeyServiceListener> mRemoteCallbackDied =
            new RemoteCallbackDied();

    private RemoteCallbackListWithDiedCB<IExternalInputKeyServiceListener> mKeyListeners =
            new RemoteCallbackListWithDiedCB<>(mRemoteCallbackDied);

    static class ListenersMap
            extends HashMap<
                    Integer, RemoteCallbackListWithDiedCB<IExternalInputKeyServiceListener>> {}

    /** The class defines context information corresponding to an ExternalInputKey listener */
    static class ListenerContext {
        /**
         * Constructor
         *
         * @param pid Id of the process the listener belongs to
         * @param key Key the listener is subscribed to
         * @param priority Priority the listener is subscribed to
         * @param listenerId is the id of the listener
         */
        ListenerContext(int pid, int key, int priority, int listenerId) {
            this.pid = pid;
            this.key = key;
            this.priority = priority;
            this.listenerId = listenerId;
            inPressReleaseCycle = false;
            pendingUnregisterOnKeyRelease = false;
        }

        final int pid;
        final int key;
        final int priority;
        final int listenerId;
        boolean inPressReleaseCycle;
        boolean pendingUnregisterOnKeyRelease;
    }

    /** The class aggregates ExternalInputKey listener and corresponding context information */
    static class ContextedListener {
        /**
         * Constructor
         *
         * @param listener ExternalInputKey listener
         * @param context Listener context
         */
        ContextedListener(IExternalInputKeyServiceListener listener, ListenerContext context) {
            this.listener = listener;
            this.context = context;
        }

        final IExternalInputKeyServiceListener listener;
        final ListenerContext context;
    }

    private final ListenersMap mPressMap = new ListenersMap();
    private final ListenersMap mLongPressMap = new ListenersMap();
    private final ListenersMap mShortPressMap = new ListenersMap();
    private final ListenersMap mMonitorPressMap = new ListenersMap();

    public native int initNativeResource();

    public native int terminateNativeResource();

    public native int suspendKeyEventsNotificationNative(int pid, int key);

    public native int suspendKeyEventsNotificationListNative(int pid, int[] keys);

    public native int subscribeMonitorAllKeysNative(int pid, int listenerId);

    public native int subscribeKeyPressNative(int pid, int keyCode, int keyPrio, int listenerId);

    public native int subscribeKeyLongPressNative(int pid, int key, int listenerId);

    public native int subscribeKeyShortPressNative(int pid, int key, int listenerId);

    public native int subscribeMonitorKeyNative(int pid, int key, int listenerId);

    public native int subscribeKeyListNative(
            int pid, int[] keyArray, int[] keyPrioArray, int listenerId);

    public native int subscribeMonitorKeyListNative(int pid, int[] keys, int listenerId);

    public native int resumeKeyEventsNotificationNative(int pid, int key);

    public native int resumeKeyEventsNotificationListNative(int pid, int[] keys);

    public native int unsubscribeMonitorAllKeysNative(int pid, int listenerId);

    public native int unsubscribeKeyPressNative(int pid, int key, int listenerId);

    public native int unsubscribeKeyLongPressNative(int pid, int key, int listenerId);

    public native int unsubscribeKeyShortPressNative(int pid, int key, int listenerId);

    public native int unsubscribeMonitorKeyNative(int pid, int key, int listenerId);

    public native int unsubscribeAllKeysNative(int pid);

    public native int unsubscribeMonitorKeyListNative(int pid, int[] keys, int listenerId);

    public native void addProviderNative(int pid);

    public native boolean isProviderExistsNative(int pid);

    public native void removeProviderNative(int pid);

    public native void initServiceClient();

    public native void requestKeyEventProcessing(int key, int value);

    public native void subscribeAndroidFwKeyEvents();

    public native void subscribeSecondPartyAppKeyEvents();

    public int suspendKeyEventsNotification(int key) {
        int pid = Binder.getCallingPid();
        int uid = Binder.getCallingUid();
        int result = Error.ERR_FAILED;
        MLog.d(
                EIKS,
                LogID.ExternalInputKeyServiceImpl_SuspendKeyEventsNotification_Enter,
                pid,
                key);
        if (!mMonitorKeyList.contains(key)) {
            synchronized (mLockObj) {
                if (isPermissionGranted(pid, uid)) {
                    result = doSuspendKeyEventsNotification(pid, key);
                } else {
                    MLog.d(
                            EIKS,
                            LogID
                                    .ExternalInputKeyServiceImpl_SuspendKeyEventsNotification_PermissionDenied,
                            pid,
                            key);
                }
            }
        } else {
            MLog.w(
                    EIKS,
                    LogID.ExternalInputKeyServiceImpl_SuspendKeyEventsNotification_No_Access_To_Key,
                    key);
        }
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_SuspendKeyEventsNotification_Exit, result);
        return result;
    }

    public int suspendKeyEventsNotificationList(int[] keys) {
        int pid = Binder.getCallingPid();
        int uid = Binder.getCallingUid();
        int result = Error.ERR_FAILED;
        MLog.d(
                EIKS,
                LogID.ExternalInputKeyServiceImpl_SuspendKeyEventsNotificationList_Enter,
                pid,
                keys.length);

        synchronized (mLockObj) {
            if (isPermissionGranted(pid, uid)) {
                result = doSuspendKeyEventsNotificationList(pid, keys);
            } else {
                MLog.d(
                        EIKS,
                        LogID
                                .ExternalInputKeyServiceImpl_SuspendKeyEventsNotificationList_PermissionDenied,
                        pid,
                        keys.length);
            }
        }
        MLog.d(
                EIKS,
                LogID.ExternalInputKeyServiceImpl_SuspendKeyEventsNotificationList_Exit,
                result);
        return result;
    }

    public int subscribeMonitorAllKeys(IExternalInputKeyServiceListener listener) {
        final int pid = Binder.getCallingPid();
        final int uid = Binder.getCallingUid();
        final int listenerId = getListenerId(listener);
        final int len = mAllKeyList.size();
        int result = Error.ERR_FAILED;
        MLog.d(
                EIKS,
                LogID.ExternalInputKeyServiceImpl_SubscribeMonitorAllKeys_Enter,
                pid,
                listenerId);

        if (isMonitorPermissionGranted(pid, uid)) {
            synchronized (mLockObj) {
                if (!isProviderExistsNative(pid)) {
                    addProviderNative(pid);
                }
                result = subscribeMonitorAllKeysNative(pid, listenerId);
                if (result == Error.ERR_SUCCESS) {

                    for (int key = 0; key < len; key++) {
                        ContextedListener contextedListener =
                                findListener(
                                        mMonitorPressMap,
                                        key,
                                        context ->
                                                context.pid == pid
                                                        && context.listenerId == listenerId);
                        if (contextedListener != null) {
                            MLog.w(
                                    EIKS,
                                    LogID
                                            .ExternalInputKeyServiceImpl_SubscribeMonitorKey_CannotSubscribeListener,
                                    listenerId);
                            MLog.w(
                                    EIKS,
                                    LogID
                                            .ExternalInputKeyServiceImpl_SubscribeMonitorKey_SubscriptionAlreadyExists,
                                    pid,
                                    key);
                        } else {
                            addListenerToMap(mMonitorPressMap, pid, key, 0, listener);
                            MLog.d(
                                    EIKS,
                                    LogID
                                            .ExternalInputKeyServiceImpl_SubscribeMonitorAllKeys_Subscribed,
                                    pid,
                                    listenerId,
                                    key);
                        }
                    }

                } else {
                    MLog.w(
                            EIKS,
                            LogID.ExternalInputKeyServiceImpl_SubscribeMonitorAllKeys_Failure,
                            pid,
                            listenerId);
                }
            }
        } else {
            MLog.w(
                    EIKS,
                    LogID.ExternalInputKeyServiceImpl_SubscribeMonitorAllKeys_PermissionDenied,
                    pid,
                    listenerId);
        }
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_SubscribeMonitorAllKeys_Exit, result);
        return result;
    }

    public int subscribeKeyPress(
            KeyPriorityPair keyPrioPair, IExternalInputKeyServiceListener listener) {
        int pid = Binder.getCallingPid();
        int key = keyPrioPair.getKeyCode();
        int priority = keyPrioPair.getKeyPrio();
        int listenerId = getListenerId(listener);
        int result = Error.ERR_FAILED;
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_SubscribeKeyPress_Enter, pid, key, priority);

        if (!mMonitorKeyList.contains(key)) {
            synchronized (mLockObj) {
                if (isValidKey(key) && isValidPrio(priority)) {
                    ContextedListener contextedListener =
                            findListener(
                                    mPressMap,
                                    key,
                                    context -> context.pid == pid && context.priority == priority);
                    if (contextedListener == null) {
                        if (!isProviderExistsNative(pid)) {
                            addProviderNative(pid);
                        }

                        result = subscribeKeyPressNative(pid, key, priority, listenerId);

                        if (result == Error.ERR_SUCCESS) {
                            // If listener for the given key/priority already exists and is
                            // currently receiving events from Press-Release sequence,
                            // it must be set up for unregistering on the next key Release event
                            scheduleUnregisteringOfListenerInPressReleaseCycle(key, priority);

                            // If listener for the given key/priority already exists and is not
                            // currently receiving events from Press-Release sequence,
                            // it must be unregistered
                            ContextedListener previouslySubscribedListener =
                                    findListener(
                                            mPressMap,
                                            key,
                                            context ->
                                                    context.priority == priority
                                                            && !context.inPressReleaseCycle);
                            unregisterListener(mPressMap, key, previouslySubscribedListener);

                            // Register a new listener
                            addListenerToMap(mPressMap, pid, key, priority, listener);
                            MLog.d(
                                    EIKS,
                                    LogID.ExternalInputKeyServiceImpl_SubscribeKeyPress_Subscribed,
                                    pid,
                                    listenerId,
                                    key,
                                    priority);
                            if (previouslySubscribedListener != null) {
                                disconnectIfNotSubscribed(previouslySubscribedListener.context.pid);
                            }
                        } else {
                            MLog.w(
                                    EIKS,
                                    LogID.ExternalInputKeyServiceImpl_SubscribeKeyPress_Failure,
                                    pid,
                                    listenerId,
                                    key,
                                    priority);
                        }
                    } else {
                        MLog.w(
                                EIKS,
                                LogID
                                        .ExternalInputKeyServiceImpl_SubscribeKeyPress_CannotSubscribeListener,
                                listenerId);
                        MLog.w(
                                EIKS,
                                LogID
                                        .ExternalInputKeyServiceImpl_SubscribeKeyPress_SubscriptionAlreadyExists,
                                pid,
                                key,
                                priority);
                    }
                } else {
                    MLog.w(
                            EIKS,
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyPress_ListenerNotSubscribed,
                            pid,
                            listenerId);
                    MLog.w(
                            EIKS,
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyPress_InvalidKeyPrioSubscribe,
                            key,
                            priority);
                }
            }
        } else {
            MLog.w(EIKS, LogID.ExternalInputKeyServiceImpl_SubscribeKeyPress_No_Access_To_Key, key);
        }
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_SubscribeKeyPress_Exit, result);
        return result;
    }

    public int subscribeKeyLongPress(int key, IExternalInputKeyServiceListener listener) {
        int pid = Binder.getCallingPid();
        int listenerId = getListenerId(listener);
        int result = Error.ERR_FAILED;
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_SubscribeKeyLongPress_Enter, pid, key);

        if (!mMonitorKeyList.contains(key)) {
            synchronized (mLockObj) {
                if (isValidKey(key)) {
                    ContextedListener contextedListener =
                            findListener(mLongPressMap, key, context -> context.pid == pid);
                    if (contextedListener == null) {
                        if (!isProviderExistsNative(pid)) {
                            addProviderNative(pid);
                        }

                        // Request unsubscribe current Long Press listener from native service
                        ContextedListener currentContextedListener =
                                findListener(mLongPressMap, key, context -> true);
                        if (currentContextedListener != null) {
                            unsubscribeKeyLongPressNative(
                                    currentContextedListener.context.pid,
                                    key,
                                    getListenerId(currentContextedListener.listener));
                        }

                        result = subscribeKeyLongPressNative(pid, key, listenerId);

                        if (result == Error.ERR_SUCCESS) {
                            // Unregister any existing listener subscribed to the Long Press event
                            // for the given key
                            ContextedListener previouslySubscribedListener =
                                    findListener(mLongPressMap, key, context -> true);
                            unregisterListener(mLongPressMap, key, previouslySubscribedListener);

                            // Register a new listener
                            addListenerToMap(mLongPressMap, pid, key, 0, listener);
                            MLog.d(
                                    EIKS,
                                    LogID
                                            .ExternalInputKeyServiceImpl_SubscribeKeyLongPress_Subscribed,
                                    pid,
                                    listenerId,
                                    key);
                            if (previouslySubscribedListener != null) {
                                disconnectIfNotSubscribed(previouslySubscribedListener.context.pid);
                            }
                        } else {

                            MLog.w(
                                    EIKS,
                                    LogID.ExternalInputKeyServiceImpl_SubscribeLongPress_Failure,
                                    pid,
                                    listenerId,
                                    key);
                        }
                    } else {
                        MLog.w(
                                EIKS,
                                LogID
                                        .ExternalInputKeyServiceImpl_SubscribeKeyLongPress_CannotSubscribeListener,
                                listenerId);
                        MLog.w(
                                EIKS,
                                LogID
                                        .ExternalInputKeyServiceImpl_SubscribeKeyLongPress_SubscriptionAlreadyExists,
                                pid,
                                key);
                    }
                } else {

                    MLog.w(
                            EIKS,
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyLongPress_ListenerNotSubscribed,
                            pid,
                            listenerId);
                    MLog.w(
                            EIKS,
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyLongPress_InvalidKeySubscribe,
                            key);
                }
            }
        } else {
            MLog.w(
                    EIKS,
                    LogID.ExternalInputKeyServiceImpl_SubscribeKeyLongPress_No_Access_To_Key,
                    key);
        }
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_SubscribeKeyLongPress_Exit, result);
        return result;
    }

    public int subscribeKeyShortPress(int key, IExternalInputKeyServiceListener listener) {
        int pid = Binder.getCallingPid();
        int listenerId = getListenerId(listener);
        int result = Error.ERR_FAILED;
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_SubscribeKeyShortPress_Enter, pid, key);

        if (!mMonitorKeyList.contains(key)) {
            synchronized (mLockObj) {
                if (isValidKey(key)) {
                    ContextedListener contextedListener =
                            findListener(mShortPressMap, key, context -> context.pid == pid);
                    if (contextedListener == null) {
                        if (!isProviderExistsNative(pid)) {
                            addProviderNative(pid);
                        }

                        // Request unsubscribe current Short Press listener from native service
                        ContextedListener currentContextedListener =
                                findListener(mShortPressMap, key, context -> true);
                        if (currentContextedListener != null) {
                            unsubscribeKeyShortPressNative(
                                    currentContextedListener.context.pid,
                                    key,
                                    getListenerId(currentContextedListener.listener));
                        }

                        result = subscribeKeyShortPressNative(pid, key, listenerId);

                        if (result == Error.ERR_SUCCESS) {
                            // Unregister any existing listener subscribed to the Short Press event
                            // for the given key
                            ContextedListener previouslySubscribedListener =
                                    findListener(mShortPressMap, key, context -> true);
                            unregisterListener(mShortPressMap, key, previouslySubscribedListener);

                            // Register a new listener
                            addListenerToMap(mShortPressMap, pid, key, 0, listener);
                            MLog.d(
                                    EIKS,
                                    LogID
                                            .ExternalInputKeyServiceImpl_SubscribeKeyShortPress_Subscribed,
                                    pid,
                                    listenerId,
                                    key);
                            if (previouslySubscribedListener != null) {
                                disconnectIfNotSubscribed(previouslySubscribedListener.context.pid);
                            }
                        } else {
                            MLog.w(
                                    EIKS,
                                    LogID
                                            .ExternalInputKeyServiceImpl_SubscribeKeyShortPress_Failure,
                                    pid,
                                    listenerId,
                                    key);
                        }
                    } else {
                        MLog.w(
                                EIKS,
                                LogID
                                        .ExternalInputKeyServiceImpl_SubscribeKeyShortPress_CannotSubscribeListener,
                                listenerId);
                        MLog.w(
                                EIKS,
                                LogID
                                        .ExternalInputKeyServiceImpl_SubscribeKeyShortPress_SubscriptionAlreadyExists,
                                pid,
                                key);
                    }
                } else {
                    MLog.w(
                            EIKS,
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyShortPress_ListenerNotSubscribed,
                            pid,
                            listenerId);
                    MLog.w(
                            EIKS,
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyShortPress_InvalidKey,
                            key);
                }
            }
        } else {
            MLog.w(
                    EIKS,
                    LogID.ExternalInputKeyServiceImpl_SubscribeKeyShortPress_No_Access_To_Key,
                    key);
        }
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_SubscribeKeyShortPress_Exit, result);
        return result;
    }

    public int subscribeMonitorKey(int key, IExternalInputKeyServiceListener listener) {
        final int pid = Binder.getCallingPid();
        final int uid = Binder.getCallingUid();
        final int listenerId = getListenerId(listener);
        int result = Error.ERR_FAILED;
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKey_Enter, pid, key);

        if (isMonitorPermissionGranted(pid, uid)) {
            synchronized (mLockObj) {
                if (isValidKey(key)) {
                    ContextedListener contextedListener =
                            findListener(
                                    mMonitorPressMap,
                                    key,
                                    context ->
                                            context.pid == pid && context.listenerId == listenerId);
                    if (contextedListener == null) {
                        if (!isProviderExistsNative(pid)) {
                            addProviderNative(pid);
                        }

                        result = subscribeMonitorKeyNative(pid, key, listenerId);

                        if (result == Error.ERR_SUCCESS) {
                            // Register a new listener
                            addListenerToMap(mMonitorPressMap, pid, key, 0, listener);
                            MLog.d(
                                    EIKS,
                                    LogID
                                            .ExternalInputKeyServiceImpl_SubscribeMonitorKey_Subscribed,
                                    pid,
                                    listenerId,
                                    key);
                        } else {
                            MLog.w(
                                    EIKS,
                                    LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKey_Failure,
                                    pid,
                                    listenerId,
                                    key);
                        }
                    } else {
                        MLog.w(
                                EIKS,
                                LogID
                                        .ExternalInputKeyServiceImpl_SubscribeMonitorKey_CannotSubscribeListener,
                                listenerId);
                        MLog.w(
                                EIKS,
                                LogID
                                        .ExternalInputKeyServiceImpl_SubscribeMonitorKey_SubscriptionAlreadyExists,
                                pid,
                                key);
                    }
                } else {
                    MLog.w(
                            EIKS,
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeMonitorKey_ListenerNotSubscribed,
                            pid,
                            listenerId);
                    MLog.w(
                            EIKS,
                            LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKey_InvalidKey,
                            key);
                }
            }
        } else {
            MLog.w(
                    EIKS,
                    LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKey_PermissionDenied,
                    pid,
                    key,
                    listenerId);
        }
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKey_Exit, result);
        return result;
    }

    public int subscribeKeyList(
            List<KeyPriorityPair> keyPrioList, IExternalInputKeyServiceListener listener) {
        int pid = Binder.getCallingPid();
        int listenerId = getListenerId(listener);
        int result = Error.ERR_SUCCESS;
        int len = keyPrioList.size();
        int[] keyArray = new int[len];
        int[] prioArray = new int[len];
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_SubscribeKeyList_Enter, pid, len);

        synchronized (mLockObj) {
            for (int i = 0; i < len; i++) {
                keyArray[i] = keyPrioList.get(i).getKeyCode();
                prioArray[i] = keyPrioList.get(i).getKeyPrio();

                if (!isValidKey(keyArray[i]) || !isValidPrio(prioArray[i])) {
                    MLog.w(
                            EIKS,
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyList_ListenerNotSubscribed,
                            pid,
                            listenerId);
                    MLog.w(
                            EIKS,
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyList_InvalidKeySubscribe,
                            keyArray[i],
                            prioArray[i],
                            i);
                    result = Error.ERR_FAILED;
                    break;
                }
            }

            if (result == Error.ERR_SUCCESS) {

                if (!isProviderExistsNative(pid)) {

                    addProviderNative(pid);
                }
                result = subscribeKeyListNative(pid, keyArray, prioArray, listenerId);

                if (result == Error.ERR_SUCCESS) {
                    MLog.d(
                            EIKS,
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyList_Subscribed,
                            pid,
                            listenerId,
                            len);
                    for (int i = 0; i < len; i++) {
                        int key = keyArray[i];
                        int priority = prioArray[i];

                        // If listener for the given key/priority already exists and is currently
                        // receiving events from Press-Release sequence,
                        // it must be set up for unregistering on the next key Release event
                        scheduleUnregisteringOfListenerInPressReleaseCycle(key, priority);

                        // If listener for the given key/priority already exists and is not
                        // currently receiving events from Press-Release sequence,
                        // it must be unregistered
                        ContextedListener previouslySubscribedListener =
                                findListener(
                                        mPressMap,
                                        key,
                                        context ->
                                                context.priority == priority
                                                        && !context.inPressReleaseCycle);
                        unregisterListener(mPressMap, key, previouslySubscribedListener);

                        // Register a new listener
                        addListenerToMap(mPressMap, pid, key, priority, listener);
                        if (previouslySubscribedListener != null) {
                            disconnectIfNotSubscribed(previouslySubscribedListener.context.pid);
                        }
                    }
                } else {

                    MLog.w(
                            EIKS,
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyList_Failure,
                            pid,
                            listenerId);
                }
            }
        }
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_SubscribeKeyList_Exit, result);
        return result;
    }

    public int subscribeMonitorKeyList(int[] keys, IExternalInputKeyServiceListener listener) {
        final int pid = Binder.getCallingPid();
        final int uid = Binder.getCallingUid();
        final int listenerId = getListenerId(listener);
        int result = Error.ERR_FAILED;
        MLog.d(
                EIKS,
                LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKeyList_Enter,
                pid,
                keys.length,
                listenerId);

        if (isMonitorPermissionGranted(pid, uid)) {
            result = Error.ERR_SUCCESS;
            synchronized (mLockObj) {
                for (int i = 0; i < keys.length; i++) {
                    if (!isValidKey(keys[i])) {
                        MLog.w(
                                EIKS,
                                LogID
                                        .ExternalInputKeyServiceImpl_SubscribeMonitorKeyList_InvalidKey,
                                pid,
                                keys[i],
                                i);
                        result = Error.ERR_FAILED;
                        break;
                    }
                }

                if (result == Error.ERR_SUCCESS) {
                    if (!isProviderExistsNative(pid)) {
                        addProviderNative(pid);
                    }
                    result = subscribeMonitorKeyListNative(pid, keys, listenerId);
                    if (result == Error.ERR_SUCCESS) {
                        MLog.d(
                                EIKS,
                                LogID
                                        .ExternalInputKeyServiceImpl_SubscribeMonitorKeyList_Subscribed,
                                pid,
                                keys.length);

                        for (int i = 0; i < keys.length; i++) {
                            int key = keys[i];
                            ContextedListener contextedListener =
                                    findListener(
                                            mMonitorPressMap,
                                            key,
                                            context ->
                                                    context.pid == pid
                                                            && context.listenerId == listenerId);

                            if (contextedListener != null) {
                                MLog.w(
                                        EIKS,
                                        LogID
                                                .ExternalInputKeyServiceImpl_SubscribeMonitorKey_CannotSubscribeListener,
                                        listenerId);
                                MLog.w(
                                        EIKS,
                                        LogID
                                                .ExternalInputKeyServiceImpl_SubscribeMonitorKey_SubscriptionAlreadyExists,
                                        pid,
                                        key);
                            } else {
                                addListenerToMap(mMonitorPressMap, pid, key, 0, listener);
                            }
                        }
                    } else {
                        MLog.w(
                                EIKS,
                                LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKeyList_Failed,
                                pid);
                    }
                }
            }
        } else {
            MLog.w(
                    EIKS,
                    LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKeyList_PermissionDenied,
                    pid,
                    keys.length,
                    listenerId);
        }
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKeyListExit, result);
        return result;
    }

    public int resumeKeyEventsNotification(int key) {
        int pid = Binder.getCallingPid();
        int uid = Binder.getCallingUid();
        int result = Error.ERR_FAILED;
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_Enter, pid, key);

        if (!mMonitorKeyList.contains(key)) {
            synchronized (mLockObj) {
                if (isPermissionGranted(pid, uid)) {
                    result = doResumeKeyEventsNotification(pid, key);
                } else {
                    MLog.d(
                            EIKS,
                            LogID
                                    .ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_PermissionDenied,
                            pid,
                            key);
                }
            }
        } else {
            MLog.w(
                    EIKS,
                    LogID.ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_No_Access_To_Key,
                    key);
        }
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_Exit, result);
        return result;
    }

    public int resumeKeyEventsNotificationList(int[] keys) {
        int pid = Binder.getCallingPid();
        int uid = Binder.getCallingUid();
        int result = Error.ERR_FAILED;
        MLog.d(
                EIKS,
                LogID.ExternalInputKeyServiceImpl_ResumeKeyEventsNotificationList_Enter,
                pid,
                keys.length);

        synchronized (mLockObj) {
            if (isPermissionGranted(pid, uid)) {
                result = doResumeKeyEventsNotificationList(pid, keys);
            } else {
                MLog.d(
                        EIKS,
                        LogID
                                .ExternalInputKeyServiceImpl_ResumeKeyEventsNotificationList_PermissionDenied,
                        pid,
                        keys.length);
            }
        }
        MLog.d(
                EIKS,
                LogID.ExternalInputKeyServiceImpl_ResumeKeyEventsNotificationList_Exit,
                result);
        return result;
    }

    public void unsubscribeMonitorAllKeys(IExternalInputKeyServiceListener listener) {
        final int pid = Binder.getCallingPid();
        final int listenerId = getListenerId(listener);
        MLog.d(
                EIKS,
                LogID.ExternalInputKeyServiceImpl_UnsubscribeMonitorAllKeys_Enter,
                pid,
                listenerId);

        synchronized (mLockObj) {
            for (int key = 0; key < mAllKeyList.size(); key++) {
                if (!(mMonitorPressMap.get(key).unregister(listener))) {
                    MLog.w(
                            EIKS,
                            LogID
                                    .ExternalInputKeyServiceImpl_UnsubscribeMonitorAllKeys_NotSubscribedBefore,
                            pid,
                            listenerId,
                            key);
                }
            }
            unsubscribeMonitorAllKeysNative(pid, listenerId);
            disconnectIfNotSubscribed(pid);
        }

        MLog.d(
                EIKS,
                LogID.ExternalInputKeyServiceImpl_UnsubscribeMonitorAllKeys_Unsubscribed,
                pid,
                listenerId);
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_UnsubscribeMonitorAllKeys_Exit);
    }

    public void unsubscribeKeyPress(int key, IExternalInputKeyServiceListener listener) {
        int pid = Binder.getCallingPid();
        int listenerId = getListenerId(listener);
        MLog.d(
                EIKS,
                LogID.ExternalInputKeyServiceImpl_UnsubscribeKeyPress_Enter,
                pid,
                listenerId,
                key);

        synchronized (mLockObj) {
            if (mPressMap.get(key).unregister(listener)) {
                unsubscribeKeyPressNative(pid, key, listenerId);
                MLog.d(
                        EIKS,
                        LogID.ExternalInputKeyServiceImpl_UnsubscribeKeyPress_Unsubscribed,
                        pid,
                        listenerId,
                        key);
                disconnectIfNotSubscribed(pid);
            } else {
                MLog.w(
                        EIKS,
                        LogID.ExternalInputKeyServiceImpl_UnsubscribeKeyPress_NotSubscribedBefore,
                        pid,
                        listenerId,
                        key);
            }
        }
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_UnsubscribeKeyPress_Exit);
    }

    public void unsubscribeKeyLongPress(int key, IExternalInputKeyServiceListener listener) {
        int pid = Binder.getCallingPid();
        int listenerId = getListenerId(listener);
        MLog.d(
                EIKS,
                LogID.ExternalInputKeyServiceImpl_UnsubscribeKeyLongPress_Enter,
                pid,
                listenerId,
                key);

        synchronized (mLockObj) {
            if (mLongPressMap.get(key).unregister(listener)) {
                unsubscribeKeyLongPressNative(pid, key, listenerId);
                MLog.d(
                        EIKS,
                        LogID.ExternalInputKeyServiceImpl_UnsubscribeKeyLongPress_Unsubscribed,
                        pid,
                        listenerId,
                        key);
                disconnectIfNotSubscribed(pid);
            } else {
                MLog.w(
                        EIKS,
                        LogID
                                .ExternalInputKeyServiceImpl_UnsubscribeKeyLongPress_NotSubscribedBefore,
                        pid,
                        listenerId,
                        key);
            }
        }
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_UnsubscribeKeyLongPress_Exit);
    }

    public void unsubscribeKeyShortPress(int key, IExternalInputKeyServiceListener listener) {
        int pid = Binder.getCallingPid();
        int listenerId = getListenerId(listener);
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_UnsubscribeKeyShortPress_Enter, pid, key);

        synchronized (mLockObj) {
            if (mShortPressMap.get(key).unregister(listener)) {
                unsubscribeKeyShortPressNative(pid, key, listenerId);
                MLog.d(
                        EIKS,
                        LogID.ExternalInputKeyServiceImpl_UnsubscribeKeyShortPress_Unsubscribed,
                        pid,
                        listenerId,
                        key);
                disconnectIfNotSubscribed(pid);
            } else {
                MLog.w(
                        EIKS,
                        LogID
                                .ExternalInputKeyServiceImpl_UnsubscribeKeyShortPress_NotSubscribedBefore,
                        pid,
                        listenerId,
                        key);
            }
        }
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_UnsubscribeKeyShortPress_Exit);
    }

    public void unsubscribeMonitorKey(int key, IExternalInputKeyServiceListener listener) {
        final int pid = Binder.getCallingPid();
        final int listenerId = getListenerId(listener);
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_UnsubscribeMonitorKey_Enter, pid, key);
        synchronized (mLockObj) {
            if (mMonitorPressMap.get(key).unregister(listener)) {
                unsubscribeMonitorKeyNative(pid, key, listenerId);
                MLog.d(
                        EIKS,
                        LogID.ExternalInputKeyServiceImpl_UnsubscribeMonitorKey_Unsubscribed,
                        pid,
                        listenerId,
                        key);
                disconnectIfNotSubscribed(pid);
            } else {
                MLog.w(
                        EIKS,
                        LogID.ExternalInputKeyServiceImpl_UnsubscribeMonitorKey_NotSubscribedBefore,
                        pid,
                        listenerId,
                        key);
            }
        }
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_UnsubscribeMonitorKey_Exit);
    }

    public void unsubscribeAllKeys() {
        int pid = Binder.getCallingPid();
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_UnsubscribeAllKeys_Enter, pid);

        synchronized (mLockObj) {
            removeAllListenersFromMapByPid(mPressMap, pid);
            unsubscribeAllKeysNative(pid);
            disconnectIfNotSubscribed(pid);
        }

        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_UnsubscribeAllKeys_Unsubscribed, pid);
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_UnsubscribeAllKeys_Exit);
    }

    public void unsubscribeMonitorKeyList(int[] keys, IExternalInputKeyServiceListener listener) {
        final int pid = Binder.getCallingPid();
        final int listenerId = getListenerId(listener);
        MLog.d(
                EIKS,
                LogID.ExternalInputKeyServiceImpl_UnsubscribeMonitorKeyList_Enter,
                pid,
                listenerId,
                keys.length);
        synchronized (mLockObj) {
            for (int i = 0; i < keys.length; i++) {
                if (mMonitorPressMap.get(keys[i]).unregister(listener)) {
                    MLog.d(
                            EIKS,
                            LogID
                                    .ExternalInputKeyServiceImpl_UnsubscribeMonitorKeyList_Unsubscribed,
                            pid,
                            listenerId,
                            keys[i]);
                } else {
                    MLog.w(
                            EIKS,
                            LogID
                                    .ExternalInputKeyServiceImpl_UnsubscribeMonitorKeyList_NotSubscribedBefore,
                            pid,
                            listenerId,
                            keys[i]);
                }
            }
            unsubscribeMonitorKeyListNative(pid, keys, listenerId);
            disconnectIfNotSubscribed(pid);
        }
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_UnsubscribeMonitorKeyList_Exit);
    }

    public void onKeyCB(int pid, int key, int priority, int value) {
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_OnKeyCB_Enter, pid, key, priority, value);
        ContextedListener contextedListener =
                findListener(
                        mPressMap,
                        key,
                        context -> context.pid == pid && context.priority == priority);

        if (contextedListener != null) {
            synchronized (mLockObj) {
                try {
                    contextedListener.listener.onKeyCB(key, value, priority);

                    if (value == PRESS_EVENT) {
                        contextedListener.context.inPressReleaseCycle = true;
                    } else if (value == RELEASE_EVENT) {
                        contextedListener.context.inPressReleaseCycle = false;

                        if (contextedListener.context.pendingUnregisterOnKeyRelease) {
                            mPressMap.get(key).unregister(contextedListener.listener);
                            disconnectIfNotSubscribed(contextedListener.context.pid);
                        }
                    }

                    int listenerId = getListenerId(contextedListener.listener);
                    MLog.d(
                            EIKS,
                            LogID.ExternalInputKeyServiceImpl_onKeyCB_NotifyListener,
                            pid,
                            listenerId,
                            key,
                            priority,
                            value);
                } catch (final RemoteException ex) {
                    MLog.w(EIKS, LogID.ExternalInputKeyServiceImpl_OnKeyCallback_Exception);
                }
            }
        } else {
            MLog.w(EIKS, LogID.ExternalInputKeyServiceImpl_onKeyCB_ListenerNotFound, pid, key);
        }
    }

    public void onKeyLongPressCB(int pid, int key) {
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_OnKeyLongPressCB_Enter, pid, key);
        ContextedListener contextedListener =
                findListener(mLongPressMap, key, context -> context.pid == pid);

        if (contextedListener != null) {
            synchronized (mLockObj) {
                try {
                    contextedListener.listener.onKeyLongPressCB(key);
                    int listenerId = getListenerId(contextedListener.listener);
                    MLog.d(
                            EIKS,
                            LogID.ExternalInputKeyServiceImpl_OnKeyLongPressCB_NotifyListener,
                            pid,
                            listenerId,
                            key);
                } catch (final RemoteException ex) {
                    MLog.w(EIKS, LogID.ExternalInputKeyServiceImpl_OnKeyLongPressCB_Exception);
                }
            }
        } else {
            MLog.w(
                    EIKS,
                    LogID.ExternalInputKeyServiceImpl_OnKeyLongPressCB_ListenerNotFound,
                    pid,
                    key);
        }
    }

    public void onKeyShortPressCB(int pid, int key) {
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_OnKeyShortPressCB_Enter, pid, key);
        ContextedListener contextedListener =
                findListener(mShortPressMap, key, context -> context.pid == pid);

        if (contextedListener != null) {
            synchronized (mLockObj) {
                try {
                    contextedListener.listener.onKeyShortPressCB(key);
                    int listenerId = getListenerId(contextedListener.listener);
                    MLog.d(
                            EIKS,
                            ExternalInputKeyServiceLog.LogID
                                    .ExternalInputKeyServiceImpl_onKeyShortPressCB_NotifyListener,
                            pid,
                            listenerId,
                            key);
                } catch (final RemoteException ex) {
                    MLog.w(EIKS, LogID.ExternalInputKeyServiceImpl_OnKeyShortPressCB_Exception);
                }
            }
        } else {
            MLog.w(
                    EIKS,
                    LogID.ExternalInputKeyServiceImpl_onKeyShortPressCB_ListenerNotFound,
                    pid,
                    key);
        }
    }

    public void onMonitorKeyCB(int pid, int key, int listenerId, int value) {
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_OnMonitorKeyCB_Enter, pid, listenerId, key);
        ContextedListener contextedListener =
                findListener(
                        mMonitorPressMap,
                        key,
                        context -> context.pid == pid && context.listenerId == listenerId);

        if (contextedListener != null) {
            synchronized (mLockObj) {
                try {
                    contextedListener.listener.onKeyCB(key, value, 0);

                    MLog.d(
                            EIKS,
                            LogID.ExternalInputKeyServiceImpl_onMonitorKeyCB_NotifyListener,
                            pid,
                            listenerId,
                            key,
                            value);
                } catch (final RemoteException ex) {
                    MLog.w(EIKS, LogID.ExternalInputKeyServiceImpl_OnMonitorKeyCB_Exception);
                }
            }
        } else {
            MLog.w(
                    EIKS,
                    LogID.ExternalInputKeyServiceImpl_onMonitorKeyCB_ListenerNotFound,
                    pid,
                    key);
        }
    }

    public void setAndroidFwKeySender(IAndroidFwKeySender androidFwKeySender) {
        mAndroidFwKeySender = Objects.requireNonNull(androidFwKeySender);
    }

    public void onSecondPartyAppKeyPressCB(int key, int value) {
        MLog.i(EIKS, LogID.ExternalInputKeyServiceImpl_onSecondPartyAppKeyPressCB, key, value);

        Integer keyCode = mSecondPartyAppKeyConverter.toAndroidKeyCode(key);
        if (keyCode != null) {
            if (value == RELEASE_EVENT) {
                mAndroidFwKeySender.sendKeyRelease(keyCode);
            } else if (value == PRESS_EVENT) {
                mAndroidFwKeySender.sendKeyPress(keyCode);
            } else if (value == LONG_PRESS_EVENT) {
                mAndroidFwKeySender.sendKeyLongPress(keyCode);
            }
        }
    }

    public void onAndroidFwKeyPressCB(int key, int value) {
        MLog.i(EIKS, LogID.ExternalInputKeyServiceImpl_onAndroidFwKeyPressCB, key, value);

        Integer keyCode = mAndroidFwKeyConverter.toAndroidKeyCode(key);
        if (keyCode != null) {
            if (value == RELEASE_EVENT) {
                mAndroidFwKeySender.sendKeyRelease(keyCode);
            } else if (value == PRESS_EVENT) {
                mAndroidFwKeySender.sendKeyPress(keyCode);
            } else if (value == LONG_PRESS_EVENT) {
                mAndroidFwKeySender.sendKeyLongPress(keyCode);
            }
        }
    }

    private boolean unregisterListener(
            ListenersMap listeners, int key, ContextedListener contextedListener) {
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_UnregisterListener, key);
        boolean result = false;
        if (contextedListener != null) {
            listeners.get(key).unregister(contextedListener.listener);
            result = true;
        }
        return result;
    }

    private void addListenerToMap(
            ListenersMap listenersMap,
            int pid,
            int key,
            int prio,
            IExternalInputKeyServiceListener listener) {
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_AddListenerToMap, pid, key, prio);

        if (!listenersMap.containsKey(key)) {
            listenersMap.put(
                    key,
                    new RemoteCallbackListWithDiedCB<IExternalInputKeyServiceListener>(
                            mRemoteCallbackDied));
        }

        int listenerId = getListenerId(listener);
        ListenerContext context = new ListenerContext(pid, key, prio, listenerId);
        listenersMap.get(key).register(listener, context);
        MLog.v(
                EIKS,
                LogID.ExternalInputKeyServiceImpl_AddListenerToMap_Added,
                getListenerId(listener),
                key,
                prio);
    }

    private void removeAllListenersFromMapByPid(ListenersMap listenersMap, int pid) {
        MLog.v(EIKS, LogID.ExternalInputKeyServiceImpl_RemoveAllListeners_Enter, pid);
        for (Map.Entry<Integer, RemoteCallbackListWithDiedCB<IExternalInputKeyServiceListener>>
                entry : listenersMap.entrySet()) {

            List<IExternalInputKeyServiceListener> ll =
                    new ArrayList<IExternalInputKeyServiceListener>();
            int key = entry.getKey();
            RemoteCallbackListWithDiedCB<IExternalInputKeyServiceListener> listeners =
                    entry.getValue();
            int listenersCount = listeners.getRegisteredCallbackCount();

            for (int i = 0; i < listenersCount; i++) {
                ListenerContext context =
                        (ListenerContext) listeners.getRegisteredCallbackCookie(i);

                if (context.pid == pid) {

                    ll.add(listeners.getRegisteredCallbackItem(i));
                }
            }

            if (!ll.isEmpty()) {
                MLog.v(
                        EIKS,
                        LogID.ExternalInputKeyServiceImpl_RemoveAllListeners_Removed,
                        ll.size(),
                        pid);

                for (IExternalInputKeyServiceListener l : ll) {

                    int listenerId = getListenerId(l);
                    listeners.unregister(l);
                    MLog.v(
                            EIKS,
                            LogID
                                    .ExternalInputKeyServiceImpl_RemoveAllListeners_RemovedListenerById,
                            listenerId);
                }
            } else {

                MLog.v(
                        EIKS,
                        LogID.ExternalInputKeyServiceImpl_RemoveAllListeners_ListenersNotFound,
                        pid);
            }
        }
    }

    private void scheduleUnregisteringOfListenerInPressReleaseCycle(int key, int priority) {
        MLog.v(
                EIKS,
                LogID
                        .ExternalInputKeyServiceImpl_scheduleUnregisteringOfListenerInPressReleaseCycle,
                key,
                priority);
        ContextedListener contextedListener =
                findListener(
                        mPressMap,
                        key,
                        context -> context.priority == priority && context.inPressReleaseCycle);

        if (contextedListener != null) {
            contextedListener.context.pendingUnregisterOnKeyRelease = true;
        }
    }

    private ContextedListener findListener(
            ListenersMap listeners, int key, Predicate<ListenerContext> contextPredicate) {
        ContextedListener contextedListener = null;

        RemoteCallbackListWithDiedCB<IExternalInputKeyServiceListener> keyListeners =
                listeners.get(key);
        if (keyListeners != null) {
            int listenersCount = keyListeners.getRegisteredCallbackCount();

            for (int i = 0; i < listenersCount; i++) {
                ListenerContext context =
                        (ListenerContext) keyListeners.getRegisteredCallbackCookie(i);
                if (contextPredicate.test(context)) {
                    contextedListener =
                            new ContextedListener(
                                    keyListeners.getRegisteredCallbackItem(i), context);
                    break;
                }
            }
        }

        return contextedListener;
    }

    private static boolean isValidKey(int key) {
        return key >= KEY_RANGE_MIN && key <= KEY_RANGE_MAX;
    }

    private static boolean isValidPrio(int prio) {
        return prio >= EKeyPriority.PRIORITY_MIN && prio <= EKeyPriority.PRIORITY_MAX;
    }

    private static int getListenerId(IExternalInputKeyServiceListener listener) {
        int ret = 0;

        if (listener != null) {

            ret = listener.asBinder().hashCode();
        }

        return ret;
    }

    private static String toStringListenerId(int listenerId) {
        String ret = "null";

        if (listenerId != 0) {

            ret = Integer.toHexString(listenerId);
        }

        return ret;
    }

    private boolean isPermissionGranted(int pid, int uid) {
        return mContext != null
                && mContext.checkPermission(TEMPORARY_DISABLE_PERMISSION, pid, uid)
                        == PackageManager.PERMISSION_GRANTED;
    }

    private boolean isMonitorPermissionGranted(int pid, int uid) {
        return mContext != null
                && mContext.checkPermission(MONITOR_KEY_PERMISSION, pid, uid)
                        == PackageManager.PERMISSION_GRANTED;
    }

    private int doSuspendKeyEventsNotification(int pid, int key) {
        int result = Error.ERR_FAILED;
        ;
        if (isValidKey(key)) {

            if (!isProviderExistsNative(pid)) {
                addProviderNative(pid);
            }

            result = suspendKeyEventsNotificationNative(pid, key);

            if (result == Error.ERR_SUCCESS) {
                MLog.d(
                        EIKS,
                        LogID.ExternalInputKeyServiceImpl_SuspendedKeyEventsNotification_Suspended,
                        pid,
                        key);
            } else {
                MLog.w(
                        EIKS,
                        LogID.ExternalInputKeyServiceImpl_SuspendKeyEventsNotification_Failed,
                        key,
                        pid);
            }
        } else {
            MLog.w(
                    EIKS,
                    LogID.ExternalInputKeyServiceImpl_SuspendKeyEventsNotification_InvalidKey,
                    pid,
                    key);
        }

        return result;
    }

    private int doSuspendKeyEventsNotificationList(int pid, int[] keys) {
        int result = Error.ERR_SUCCESS;

        for (int i = 0; i < keys.length; i++) {
            if (!isValidKey(keys[i])) {
                MLog.w(
                        EIKS,
                        LogID
                                .ExternalInputKeyServiceImpl_SuspendKeyEventsNotificationList_InvalidKey,
                        pid,
                        keys[i],
                        i);
                result = Error.ERR_FAILED;
                break;
            }
        }

        if (result == Error.ERR_SUCCESS) {
            if (!isProviderExistsNative(pid)) {
                addProviderNative(pid);
            }
            result = suspendKeyEventsNotificationListNative(pid, keys);

            if (result == Error.ERR_SUCCESS) {
                MLog.d(
                        EIKS,
                        LogID
                                .ExternalInputKeyServiceImpl_SuspendKeyEventsNotificationList_Suspended,
                        pid,
                        keys.length);
            } else {
                MLog.w(
                        EIKS,
                        LogID.ExternalInputKeyServiceImpl_SuspendKeyEventsNotificationList_Failed,
                        pid);
            }
        }
        return result;
    }

    private int doResumeKeyEventsNotification(int pid, int key) {
        int result = Error.ERR_FAILED;
        if (isValidKey(key)) {
            if (!isProviderExistsNative(pid)) {
                addProviderNative(pid);
            }

            result = resumeKeyEventsNotificationNative(pid, key);

            if (result == Error.ERR_SUCCESS) {
                MLog.d(
                        EIKS,
                        LogID.ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_Resumed,
                        pid,
                        key);
            } else {
                MLog.w(
                        EIKS,
                        LogID.ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_Failed,
                        key,
                        pid);
            }
        } else {
            MLog.w(
                    EIKS,
                    LogID.ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_InvalidKey,
                    key,
                    pid);
        }

        return result;
    }

    private int doResumeKeyEventsNotificationList(int pid, int[] keys) {
        int result = Error.ERR_SUCCESS;
        for (int i = 0; i < keys.length; i++) {
            if (!isValidKey(keys[i])) {
                MLog.w(
                        EIKS,
                        LogID
                                .ExternalInputKeyServiceImpl_ResumeKeyEventsNotificationList_InvalidKey,
                        keys[i],
                        i,
                        pid);
                result = Error.ERR_FAILED;
                break;
            }
        }

        if (result == Error.ERR_SUCCESS) {
            if (!isProviderExistsNative(pid)) {
                addProviderNative(pid);
            }
            result = resumeKeyEventsNotificationListNative(pid, keys);

            if (result == Error.ERR_SUCCESS) {
                MLog.d(
                        EIKS,
                        LogID.ExternalInputKeyServiceImpl_ResumeKeyEventsNotificationList_Resumed,
                        keys.length,
                        pid);
            } else {
                MLog.w(
                        EIKS,
                        ExternalInputKeyServiceLog.LogID
                                .ExternalInputKeyServiceImpl_ResumeKeyEventsNotificationList_Failed,
                        pid);
            }
        }
        return result;
    }

    private void disconnectIfNotSubscribed(int pid) {
        if (!isListenerSubscribed(pid)) {
            if (isProviderExistsNative(pid)) {
                MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_RemoveUnsubscribedClient, pid);
                try {
                    removeProviderNative(pid);
                } catch (Exception e) {
                    MLog.w(
                            EIKS,
                            LogID.ExternalInputKeyServiceImpl_RemoveUnsubscribedClient_Exception,
                            e.toString());
                }
            } else {
                MLog.d(
                        EIKS,
                        LogID.ExternalInputKeyServiceImpl_UnsubscribedClientAlreadyRemoved,
                        pid);
            }
        }
    }

    private boolean isListenerSubscribed(int pid) {
        MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_IsListenerSubscribed, pid);
        final boolean result =
                findListenerInMap(mPressMap, pid)
                        || findListenerInMap(mLongPressMap, pid)
                        || findListenerInMap(mShortPressMap, pid)
                        || findListenerInMap(mMonitorPressMap, pid);
        if (!result) {
            MLog.d(EIKS, LogID.ExternalInputKeyServiceImpl_ListenerNotSubscribed, pid);
        }
        return result;
    }

    private boolean findListenerInMap(ListenersMap listenersMap, int pid) {
        for (Map.Entry<Integer, RemoteCallbackListWithDiedCB<IExternalInputKeyServiceListener>>
                entry : listenersMap.entrySet()) {

            RemoteCallbackListWithDiedCB<IExternalInputKeyServiceListener> listeners =
                    entry.getValue();
            int listenersCount = listeners.getRegisteredCallbackCount();

            for (int i = 0; i < listenersCount; i++) {
                ListenerContext context =
                        (ListenerContext) listeners.getRegisteredCallbackCookie(i);

                if (context.pid == pid) {
                    return true;
                }
            }
        }
        return false;
    }
}
