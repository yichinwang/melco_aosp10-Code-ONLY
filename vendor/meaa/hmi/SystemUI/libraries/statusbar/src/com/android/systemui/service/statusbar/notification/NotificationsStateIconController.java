/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.notification;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;

import androidx.annotation.StringDef;

import com.android.systemui.R;
import com.android.systemui.SystemUIApplication;
import com.android.systemui.service.navigationbar.utils.TaskNotificationProvider;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.List;

/**
 * This class is used to manage Notifications state
 * icons changes and notify listeners when these changes occur.
 */
public final class NotificationsStateIconController {
    public static final String INBOX_NEW_NOTIFICATION = "new_notification_message";
    public static final String INBOX_UPDATED_NOTIFICATION = "updated_notification_message";
    public static final String INBOX_NOTIFICATIONS_READ = "all_notifications_are_read";
    public static final String INBOX_IS_OPEN = "notifications_open";
    public static final String INBOX_IS_CLOSED = "notifications_closed";
    private Context mContext;
    private final List<StateIconCallback> mStateIconCallbacks;
    private IconState mNotificationState;
    private final TaskNotificationProvider.TopPackageChangeListener mTopPackageChangeListener =
            this::onTopPackageChanged;

    private NotificationsStateIconController() {
        mNotificationState = new DefaultState();
        mStateIconCallbacks = new ArrayList<>();
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final NotificationsStateIconController sInstance = new NotificationsStateIconController();
    }

    public static NotificationsStateIconController getInstance() {
        if (InstanceHolder.sInstance.mContext == null) {
            throw new IllegalStateException("init() must be called first!");
        }
        return InstanceHolder.sInstance;
    }

    public static void init(Context context) {
        InstanceHolder.sInstance.mContext = context;
        InstanceHolder.sInstance.subscribeTopPackageChanged();
    }

    public void setNotificationsState(@NotificationsState String status) {
        switch (status) {
            case INBOX_IS_CLOSED:
                mNotificationState = new DefaultState();
                break;
            case INBOX_NOTIFICATIONS_READ:
                if (!(mNotificationState instanceof InboxOpenState)) {
                    mNotificationState = new DefaultState();
                }
                break;
            case INBOX_IS_OPEN:
                mNotificationState = new InboxOpenState();
                break;
            case INBOX_UPDATED_NOTIFICATION:
            case INBOX_NEW_NOTIFICATION:
                if (!(mNotificationState instanceof InboxOpenState)) {
                    mNotificationState = new UnreadNotificationState();
                }
                break;
        }
        notifyListeners();
    }

    private void notifyListeners() {
        Drawable drawable = mNotificationState.getNotificationDrawable();
        if (drawable != null) {
            for (StateIconCallback stateIconCallback : mStateIconCallbacks) {
                stateIconCallback.onStateChanged(drawable);
            }
        }
    }

    private void subscribeTopPackageChanged() {
        SystemUIApplication systemUIApplication =
                (SystemUIApplication) mContext.getApplicationContext();
        TaskNotificationProvider taskNotificationProvider =
                systemUIApplication.getComponent(TaskNotificationProvider.class);
        taskNotificationProvider.subscribeTopPackageChange(mTopPackageChangeListener);
    }

    private void onTopPackageChanged(String topPackage, String topActivity) {
        String notificationActivityName = mContext.getString(R.string.notification_hmi_activity_name);
        if (TextUtils.equals(topActivity, notificationActivityName)) {
            setNotificationsState(INBOX_IS_OPEN);
        } else if (mNotificationState instanceof InboxOpenState) {
            setNotificationsState(INBOX_IS_CLOSED);
        }
    }

    public Drawable getCurrentDrawable() {
        return mNotificationState.getNotificationDrawable();
    }

    public int getCurrentExpandedDrawable() {
        return mNotificationState.getExpandedNotificationDrawable();
    }

    public void addStateIconCallback(StateIconCallback callback) {
        if (!mStateIconCallbacks.contains(callback)) {
            mStateIconCallbacks.add(callback);
        }
    }

    public void removeStateIconCallback(StateIconCallback callback) {
        mStateIconCallbacks.remove(callback);
    }

    @Retention(RetentionPolicy.SOURCE)
    @StringDef({INBOX_NEW_NOTIFICATION, INBOX_UPDATED_NOTIFICATION, INBOX_NOTIFICATIONS_READ, INBOX_IS_OPEN, INBOX_IS_CLOSED})
    private @interface NotificationsState {
    }

    public interface StateIconCallback {
        void onStateChanged(Drawable drawable);
    }

    private abstract class IconState {

        abstract Drawable getNotificationDrawable();
        abstract int getExpandedNotificationDrawable();
    }

    private class InboxOpenState extends IconState {

        @Override
        Drawable getNotificationDrawable() {
            return mContext.getDrawable(R.drawable.ic_notification_selected);
        }

        @Override
        int getExpandedNotificationDrawable() {
            return R.drawable.ic_notification_expanded_statusbar_icon_selector;
        }
    }

    private class DefaultState extends IconState {

        @Override
        Drawable getNotificationDrawable() {
            return mContext.getDrawable(R.drawable.ic_notification_statusbar_icon);
        }

        @Override
        int getExpandedNotificationDrawable() {
            return R.drawable.ic_notification_expanded_statusbar_icon_selector;
        }
    }

    private class UnreadNotificationState extends IconState {

        @Override
        Drawable getNotificationDrawable() {
            return mContext.getDrawable(R.drawable.ic_notification_pending_statusbar_icon);
        }

        @Override
        int getExpandedNotificationDrawable() {
            return R.drawable.ic_notification_expanded_pending_statusbar_icon_selector;
        }
    }
}