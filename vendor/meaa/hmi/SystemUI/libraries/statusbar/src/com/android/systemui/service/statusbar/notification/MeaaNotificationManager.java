/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.notification;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.RemoteInput;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutManager;
import android.os.Bundle;
import android.os.RemoteException;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import androidx.annotation.NonNull;
import android.text.TextUtils;
import android.util.Pair;

import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.service.statusbar.view.utils.AudioManager;
import com.android.systemui.util.NotificationChannels;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;

import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.SYSTEM_BARS_NOTITICATION_CHANNEL_ID;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */

public final class MeaaNotificationManager implements Executioner<MeaaNotification> {

    private static final String TAG = MeaaNotificationManager.class.getSimpleName();
    private static final String FOREGROUND_SERVICE_CHANNEL_ID = "FOREGROUND_SERVICE";

    private final Storage<MeaaNotification> mNotificationsStorage = new Storage<>();
    private final Storage<MeaaNotificationListener> mListenersStorage = new Storage<>();
    private List<MeaaNotification> mUnreadNotifications = new ArrayList<>();
    private Context mContext;
    private static NotificationPopupManager mNotificationPopupManager;
    private MeaaNotificationController mNotificationController;
    private final SystemSettingServiceListener mSystemSettingServiceListener =
            new SystemSettingServiceListener();
    private ISystemSettingServiceInterface mSystemSettingServiceInterface;
    private ArrayList<MeaaNotificationFilter> mMeaaNotificationFilters = new ArrayList<>();
    private boolean mAllowSoundNotification = false;
    private PlatformServicesManager.ServiceStateChangedCallback mSystemSettingsCallBack;

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final MeaaNotificationManager INSTANCE = new MeaaNotificationManager();
    }

    public static MeaaNotificationManager getInstance() {
        return InstanceHolder.INSTANCE;
    }

    private MeaaNotificationManager() {
    }

    public void init(Context context) {
        if (mContext == null) {
            mContext = context;
            mNotificationPopupManager = new NotificationPopupManager(mContext);
            mNotificationController = SysUiServiceProvider.getComponent(mContext, MeaaNotificationController.class);

            mMeaaNotificationFilters.add(new MeaaNotificationFilter(SysInterfaceConstant.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS, MeaaNotificationFilter.App.APPDRAWER));
            mMeaaNotificationFilters.add(new MeaaNotificationFilter(SysInterfaceConstant.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS, MeaaNotificationFilter.App.APPDRAWER));
            mMeaaNotificationFilters.add(new MeaaNotificationFilter(SysInterfaceConstant.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE, MeaaNotificationFilter.App.PHONE));

            bindSystemSettingsService();

        } else {
            GLog.d(TAG, "MeaaNotificationManager already initialized");
        }
    }

    public void onConfigChanged() {
        GLog.d(TAG, "onConfigChanged(),mNotificationPopupManager=" + mNotificationPopupManager);
        if (mNotificationPopupManager != null) {
            mNotificationPopupManager.onConfigChanged();
        }
    }

    public void tearDown() {
        if (mSystemSettingsCallBack != null) {
            SysUiServiceProvider.getComponent(mContext, PlatformServicesManager.class)
                    .unsubscribe(mSystemSettingsCallBack);
        }
        mSystemSettingsCallBack = null;
        mSystemSettingServiceInterface = null;
        mContext = null;
    }

    private void bindSystemSettingsService() {
        mSystemSettingsCallBack =
                binder -> {
                    GLog.d(TAG, "subscribeSystemSettingsService(): binder = " + binder);
                    if (binder != null) {
                        mSystemSettingServiceInterface =
                                ISystemSettingServiceInterface.Stub.asInterface(binder);
                        try {
                            mSystemSettingServiceInterface.subscribe(mSystemSettingServiceListener);
                            readSettings();
                        } catch (RemoteException e) {
                            GLog.w(TAG, e.getLocalizedMessage(), e);
                        }
                    } else {
                        mSystemSettingServiceInterface = null;
                    }
                };
        SysUiServiceProvider.getComponent(mContext, PlatformServicesManager.class)
                .subscribeSystemSettingsService(mSystemSettingsCallBack);
    }

    public final boolean hasNotifications() {
        return mNotificationsStorage.hasItems();
    }

    public final List<MeaaNotification> getAllNotifications() {
      GLog.d(TAG, "getAllNotifications:  Item in Storage:- " + mNotificationsStorage);
        return mNotificationsStorage.getItems();
    }

    public void executeNotification(MeaaNotification meaaNotification) {
        if (meaaNotification.getPendingIntent() != null) {
            try {
                meaaNotification.getPendingIntent().send();
            } catch (PendingIntent.CanceledException e) {
                GLog.d(TAG, "error to send a pending intent", e);
            }
            hidePopupNotification(meaaNotification);
        }
    }

    public void executeActionNotification(MeaaNotification meaaNotification, Notification.Action action) {
        if (action.actionIntent != null) {
            try {
                action.actionIntent.send();
            } catch (PendingIntent.CanceledException e) {
                GLog.d(TAG, "error to send an action", e);
            }
            if (!meaaNotification.isOngoing()) {
                hidePopupNotification(meaaNotification);
            }
        }
    }

    /**
     * Remove notification, also call
     * {@link android.app.NotificationManager#cancel(int)}
     *
     * @param meaaNotification
     */
    public final void removeNotification(MeaaNotification meaaNotification) {
        if (mNotificationController != null) {
            GLog.d(TAG, "removeNotification " + meaaNotification);
            mNotificationController.removeNotification(meaaNotification.getStatusBarNotification().getKey());
            handleMeaaNotificationRemoved(meaaNotification);
        } else {
            GLog.d(TAG, "mNotificationController has not initialized yet");
        }
    }

    /**
     * Remove all notification by specified channelId, also call
     * {@link android.app.NotificationManager#cancel(int)}
     *
     * @param channelId
     */
    public void removeAllNotificationsByChannelId(String channelId) {
        GLog.i(TAG, "removeAllNotificationsByChannelId: channel id = " + channelId);
        Iterator<MeaaNotification> iterator = getAllNotifications().iterator();
        while (iterator.hasNext()) {
            MeaaNotification notification = iterator.next();
            if (channelId.equals(notification.getChannelId())) {
                removeNotification(notification);
            }
        }
    }

    /**
     * Removing all notifications, also call {@link NotificationManager#cancelAll()}
     */
    public final void removeUserNotifications() {
        GLog.d(TAG, "removeUserNotifications: ");
        if (mNotificationController != null) {
            mNotificationsStorage.performEntry(notification ->
                    handleMeaaNotificationRemoved(notification));
            mNotificationController.removeAllNotifications();
        } else {
            GLog.d(TAG, "mNotificationController has not initialized yet");
        }
    }

    final MeaaNotification getNotification(int index) {
        return mNotificationsStorage.getItem(index);
    }

    @Override
    public final void performEntry(@NonNull Consumer<MeaaNotification> consumer) {
        mNotificationsStorage.performEntry(consumer);
    }

    public final void addListener(@NonNull MeaaNotificationListener listener) {
        mListenersStorage.addItem(listener);
    }

    public final boolean removeListener(@NonNull MeaaNotificationListener listener) {
        return mListenersStorage.removeItem(listener);
    }

    private void handleNotificationPosted(@NonNull StatusBarNotification sbn, int importance) {
        GLog.d(TAG, "handleNotificationPosted = " + sbn.getNotification());
        final MeaaNotification meaaNotification = new MeaaNotification(sbn);
        meaaNotification.setImportance(importance);

        // Currently, inline reply in notifications is not provided by the design,
        // but we should stick CTS tests that check it.
        handleRemoteInput(sbn);
        boolean isBlocked = isBlockedNotification(meaaNotification);

        GLog.d(TAG, "isPopupBlocked = " + isBlocked);

        if (isBlocked || isSkipGroup(meaaNotification, sbn)) {
            return;
        }

        boolean noHistory = meaaNotification.noHistory();
        boolean isNew;

        if (noHistory) {
            isNew = true;
        } else {
            isNew = mNotificationsStorage.addItem(meaaNotification);

            GLog.d(TAG, "mAllowSoundNotification = " + mAllowSoundNotification );

            if (mAllowSoundNotification) {
                playNotificationSound();
            }
        }

        if (isNew) {
            notifyPosted(meaaNotification);
        } else {
            //here, updating notifications
            updateNotification(meaaNotification);
        }
    }

    private void playNotificationSound() {
        GLog.d(TAG, "playNotificationSound()");
        AudioManager.getInstance().playNotificationTone();
    }

    private void handleRemoteInput(StatusBarNotification sbn) {
        if (mContext == null) {
            GLog.d(TAG, "mContext == null");
            return;
        }
        final Notification.Action[] actions = sbn.getNotification().actions;

        if (actions != null) {
            final Pair<Notification.Action, RemoteInput> actionRemoteInputPair = findReplyAction(actions);
            if (actionRemoteInputPair != null) {
                final Notification.Action action = actionRemoteInputPair.first;
                final RemoteInput remoteInput = actionRemoteInputPair.second;
                GLog.d(TAG, "found action with remoteInput: " + action);

                final Bundle results = new Bundle();
                results.putString(remoteInput.getResultKey(), "dummy");
                Intent fillInIntent = new Intent().addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
                RemoteInput.addResultsToIntent(action.getRemoteInputs(), fillInIntent,
                        results);

                mContext.getSystemService(ShortcutManager.class).onApplicationActive(
                        sbn.getPackageName(),
                        sbn.getUser().getIdentifier());

                final PendingIntent reply = action.actionIntent;

                try {
                    reply.send(mContext, 0, fillInIntent);
                } catch (PendingIntent.CanceledException e) {
                    GLog.w(TAG, "Unable to send remote input result");
                }
            }
        }
    }

    private Pair<Notification.Action, RemoteInput> findReplyAction(Notification.Action[] actions) {
        for (Notification.Action action : actions) {
            final RemoteInput remoteInput = getValidRemoteInput(action);
            if (remoteInput != null) {
                return new Pair<>(action, remoteInput);
            }
        }
        return null;
    }

    private RemoteInput getValidRemoteInput(Notification.Action action) {
        if (TextUtils.isEmpty(action.title) || action.actionIntent == null) {
            // Weird actions
            return null;
        }

        RemoteInput[] remoteInputs = action.getRemoteInputs();
        if (remoteInputs == null) {
            return null;
        }

        for (RemoteInput r : remoteInputs) {
            CharSequence[] choices = r.getChoices();
            if (r.getAllowFreeFormInput() || (choices != null && choices.length != 0)) {
                return r;
            }
        }
        return null;
    }

    public void handleNotificationPosted(List<MeaaNotification> savedNotifications) {
        if (savedNotifications != null) {
            GLog.d(TAG, "handleNotificationPosted: " + savedNotifications);
            savedNotifications.forEach(this::updateNotification);
        } else {
            GLog.d(TAG, "Couldn't notify, savedNotifications is null");
        }
    }

    private void updateNotification(MeaaNotification meaaNotification) {
        GLog.d(TAG, "updateNotification: " + meaaNotification);
        mNotificationsStorage.removeItem(meaaNotification);
        mNotificationsStorage.addItem(meaaNotification);
        notifyUpdated(meaaNotification);
    }

    private void handleMeaaNotificationRemoved(@NonNull MeaaNotification meaaNotification) {
        mNotificationsStorage.removeItem(meaaNotification);
        GLog.d(TAG, "handleNotificationRemoved " + meaaNotification.getId());
        notifyRemoved(meaaNotification);
    }

    void showPopupNotification(MeaaNotification meaaNotification) {
        if (mContext != null) {
            String channelId = meaaNotification.getChannelId();
            if (channelId != null && meaaNotification.getImportance() >= NotificationManager.IMPORTANCE_HIGH) {
                mNotificationPopupManager.showPopupNotification(meaaNotification);
            }
        }
    }

    void hidePopupNotification(MeaaNotification meaaNotification) {
        if (mContext != null) {
            GLog.i(TAG, "hidePopupNotification: " + " Notification= " + meaaNotification);
            mNotificationPopupManager.hidePopupNotification(meaaNotification);
        }
    }

    public void hidePopupNotification(String packageName, int id) {
        if (mContext != null) {
            GLog.i(TAG, "hidePopupNotification: " + " Notification.id= " + id);
            mNotificationPopupManager.hidePopupNotification(packageName, id);
        }
    }

    private void notifyPosted(MeaaNotification notification) {
        if (mContext == null) {
            GLog.d(TAG, "notifyPosted mContext == null");
            return;
        }
        if (!notification.noHistory()) {
                mListenersStorage.performEntry(object -> {
                    object.onNotificationPosted(notification);
                    object.onNotificationChanges();
                });
                mUnreadNotifications.add(notification);
                NotificationsStateIconController
                        .getInstance()
                        .setNotificationsState(NotificationsStateIconController.INBOX_NEW_NOTIFICATION);
                 GLog.d(TAG, "notifyPosted completed ");
        }
        showPopupNotification(notification);
    }

    private void notifyRemoved(MeaaNotification notification) {
        GLog.d(TAG, "notifyRemoved: " + notification);
        if (mContext == null) {
            GLog.d(TAG, "notifyRemoved mContext == null");
            return;
        }
        if (!notification.noHistory()) {
                mListenersStorage.performEntry(object -> {
                    object.onNotificationRemoved(notification);
                    object.onNotificationChanges();
                });
                mUnreadNotifications.remove(notification);
                if (mUnreadNotifications.isEmpty()) {
                    NotificationsStateIconController
                            .getInstance()
                            .setNotificationsState(NotificationsStateIconController.INBOX_NOTIFICATIONS_READ);
                }
                GLog.d(TAG, "notifyRemoved completed ");
        }
        hidePopupNotification(notification);
    }

    private void notifyUpdated(MeaaNotification notification) {
        GLog.d(TAG, "notifyUpdated: notification: " + notification);
        if (mContext == null) {
            GLog.d(TAG, "notifyUpdated mContext == null");
            return;
        }
        if (!notification.noHistory()) {
                mListenersStorage.performEntry(object -> {
                    object.onNotificationUpdated(notification);
                    object.onNotificationChanges();
                });
                NotificationsStateIconController
                        .getInstance()
                        .setNotificationsState(NotificationsStateIconController.INBOX_UPDATED_NOTIFICATION);
                GLog.d(TAG, "notifyPosted completed ");
        }
    }

    /**
     * Checks if notification has been sent for service reason only (to update StatusBar icon, etc)
     *
     * @param sbn {@link StatusBarNotification}
     * @return true if notification were sent via service notification channel, false otherwise
     */
    private boolean isNotificationAuxiliary(StatusBarNotification sbn) {
        final Notification notification = sbn.getNotification();
        String notificationChannelId = notification.getChannelId();
        return SYSTEM_BARS_NOTITICATION_CHANNEL_ID.equals(notificationChannelId);
    }

    /**
     * Checks if notification has been forbidden notification channel
     *
     * @param sbn {@link StatusBarNotification}
     * @return true if notification has forbidden notification channel, false otherwise
     */
    private boolean isForbiddenNotification(StatusBarNotification sbn) {
        final Notification notification = sbn.getNotification();
        String notificationChannelId = notification.getChannelId();
        return NotificationChannels.STORAGE.equals(notificationChannelId) ||
                FOREGROUND_SERVICE_CHANNEL_ID.equals(notificationChannelId);
    }


    /**
     * Checks if notification has been blocked from settings
     *
     * @param meaaNotification {@link MeaaNotification}
     * @return true if notification has been blocked, false otherwise
     */
    private boolean isBlockedNotification(final MeaaNotification meaaNotification) {
        MeaaNotificationFilter meaaNotificationFilterResult = null;
        for (MeaaNotificationFilter meaaNotificationFilter : mMeaaNotificationFilters) {
            final String packageName = meaaNotification.getPackageName();
            final int kindApp = meaaNotification.getKind();
            if (meaaNotificationFilter.isBlocked(packageName, kindApp)) {
                meaaNotificationFilterResult = meaaNotificationFilter;
                break;
            }
        }
        return meaaNotificationFilterResult != null;
    }

    /**
     * Updates the settings for the MeaaNotification
     * <p>
     * Set property with status show/block notifications for app
     *
     * @param meaaNotification
     */
    public final void updateNotificationSettings(@NonNull MeaaNotification meaaNotification) {
        final String packageName = meaaNotification.getPackageName();
        final int kind = meaaNotification.getKind();
        MeaaNotificationFilter filter = null;

        switch (packageName) {
            case MeaaNotificationFilter.App.APPDRAWER:
                filter = findFilter(packageName, kind);
                break;
            case MeaaNotificationFilter.App.PHONE:
                filter = findFilter(packageName,
                        kind <= 0 ? SysInterfaceConstant.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE : kind);
                break;
        }
        GLog.i(TAG, "mSystemSettingServiceInterface " + mSystemSettingServiceInterface + " filter " + filter);

        if (mSystemSettingServiceInterface != null && filter != null) {
            GLog.i(TAG, "updateNotificationSettings " + filter.getId() + " status " + filter.getStatus());
            try {
                //disable
                mSystemSettingServiceInterface.setStatus(filter.getId(), 0);
            } catch (RemoteException e) {
                GLog.w(TAG, "RemoteException updateNotificationSettings");
            }
        }
    }

    public boolean isSupportUpdateSettings(MeaaNotification meaaNotification) {
        return findFilterByPackageName(meaaNotification.getPackageName()) != null;
    }


    public final void addNotification(StatusBarNotification notification, int importance) {
        GLog.d(TAG, "addNotification = " + notification.getNotification());
        if (!isNotificationAuxiliary(notification) && !isForbiddenNotification(notification)) {
            handleNotificationPosted(notification, importance);
        }
    }

    private boolean isSkipGroup(MeaaNotification meaaNotification, StatusBarNotification notification) {
        boolean result = (notification.isGroup() &&
                !(SysInterfaceConstant.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE == meaaNotification.getKind()));
        GLog.d(TAG, "isSkipGroup: " + result);
        return result;
    }

    public final void updateNotification(StatusBarNotification notification, int importance) {
        GLog.d(TAG, "updateNotification = " + notification);
        addNotification(notification, importance);
    }

    public final void removeNotification(String key) {
        GLog.d(TAG, "removeNotification = " + key);
        List<MeaaNotification> allNotifications = getAllNotifications();
        MeaaNotification meaaNotificationCandidate = null;
        for (MeaaNotification meaaNotification : allNotifications) {
            if (key.equals(meaaNotification.getStatusBarNotification().getKey())) {
                meaaNotificationCandidate = meaaNotification;
                break;
            }
        }
        if (meaaNotificationCandidate != null && !isNotificationAuxiliary(meaaNotificationCandidate.getStatusBarNotification())
                && !isForbiddenNotification(meaaNotificationCandidate.getStatusBarNotification())) {
            handleMeaaNotificationRemoved(meaaNotificationCandidate);
        }
    }

    public final void updateNotifications() {

    }

    public final void updateVisibleNotification(boolean isCarInMotion) {
        GLog.i(TAG, "updateNotifications: car in motion = " + isCarInMotion);
        if(mNotificationPopupManager != null) {
            mNotificationPopupManager.updateVisibleNotification(isCarInMotion);
        }
    }

    public final void updateNotificationRanking(NotificationListenerService.RankingMap rankingMap) {
        GLog.d(TAG, "onRankingUpdate = " + rankingMap);
    }

    private void setSoundNotificationStatus(int status) {
        GLog.d(TAG, "setSoundNotificationStatus: status = " + status);
        mAllowSoundNotification = status == MeaaNotificationFilter.Status.ON;
    }

    private void readSettings() {
        if (mSystemSettingServiceInterface == null) {
            return;
        }
        try {
            int status = mSystemSettingServiceInterface.getStatus(
                    SysInterfaceConstant.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS);

            MeaaNotificationFilter meaaNotificationFilter;

            meaaNotificationFilter = findFilter(
                    SysInterfaceConstant.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS);
            if (meaaNotificationFilter != null) {
                meaaNotificationFilter.setStatus(status);
            }

            GLog.d(TAG, "readSettings: NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS = " + status);

            status = mSystemSettingServiceInterface.getStatus(
                    SysInterfaceConstant.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS);
            meaaNotificationFilter = findFilter(
                    SysInterfaceConstant.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS);
            if (meaaNotificationFilter != null) {
                meaaNotificationFilter.setStatus(status);
            }

            GLog.d(TAG, "readSettings: NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS = " + status);

            status = mSystemSettingServiceInterface.getStatus(
                    SysInterfaceConstant.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE);
            meaaNotificationFilter = findFilter(
                    SysInterfaceConstant.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE);
            if (meaaNotificationFilter != null) {
                meaaNotificationFilter.setStatus(status);
            }
            GLog.d(TAG, "readSettings: NOTIFICATION_MISSED_CALLS_MESSAGE = " + status);

            status = mSystemSettingServiceInterface.getStatus(
                    SysInterfaceConstant.Kind.NOTIFICATION_SOUND);
            GLog.d(TAG, "readSettings: NOTIFICATION_SOUND = " + status);
            setSoundNotificationStatus(status);

        } catch (RemoteException e) {
            GLog.d(TAG, "readSettings " + e);
        }
    }

    private MeaaNotificationFilter findFilter(int kind) {
        MeaaNotificationFilter meaaNotificationFilterResult = null;
        for (MeaaNotificationFilter meaaNotificationFilter : mMeaaNotificationFilters) {
            if (meaaNotificationFilter.getId() == kind) {
                meaaNotificationFilterResult = meaaNotificationFilter;
                break;
            }
        }
        return meaaNotificationFilterResult;
    }


    private MeaaNotificationFilter findFilter(String packageName, int kind) {
        MeaaNotificationFilter meaaNotificationFilterResult = null;
        for (MeaaNotificationFilter meaaNotificationFilter : mMeaaNotificationFilters) {
            if (meaaNotificationFilter.getPackageName().equals(packageName) && meaaNotificationFilter.getId() == kind) {
                meaaNotificationFilterResult = meaaNotificationFilter;
                break;
            }
        }
        return meaaNotificationFilterResult;
    }

    private MeaaNotificationFilter findFilterByPackageName(String packageName) {
        MeaaNotificationFilter meaaNotificationFilterResult = null;
        for (MeaaNotificationFilter meaaNotificationFilter : mMeaaNotificationFilters) {
            if (meaaNotificationFilter.getPackageName().equals(packageName)) {
                meaaNotificationFilterResult = meaaNotificationFilter;
                break;
            }
        }
        return meaaNotificationFilterResult;
    }

    private void setNotificationFilterStatus(int kind, int value) {
        MeaaNotificationFilter filter = findFilter(kind);
        if (filter != null) {
            filter.setStatus(value);
        }
    }

    private class SystemSettingServiceListener extends ISystemSettingServiceListener.Stub {
        @Override
        public void notifyStatus(int kind, int value) {

            MeaaNotificationFilter meaaNotificationFilter = null;

            switch (kind) {
                case SysInterfaceConstant.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS:
                    GLog.d(TAG, "SystemSettingServiceListener NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS kind = ["
                            + kind + "], value = [" + value + "]");
                    setNotificationFilterStatus(kind, value);
                    break;
                case SysInterfaceConstant.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS:
                    GLog.d(TAG, "SystemSettingServiceListener NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS kind = ["
                            + kind + "], value = [" + value + "]");
                    setNotificationFilterStatus(kind, value);
                    break;
                case SysInterfaceConstant.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE:
                    GLog.d(TAG, "SystemSettingServiceListener NOTIFICATION_MISSED_CALLS_MESSAGE kind = ["
                            + kind + "], value = [" + value + "]");
                    setNotificationFilterStatus(kind, value);
                    break;
                case SysInterfaceConstant.Kind.NOTIFICATION_SOUND:
                    GLog.d(TAG, "SystemSettingServiceListener NOTIFICATION_SOUND kind = ["
                            + kind + "], value = [" + value + "]");
                    setSoundNotificationStatus(value);
                    break;
            }
        }
    }
}
