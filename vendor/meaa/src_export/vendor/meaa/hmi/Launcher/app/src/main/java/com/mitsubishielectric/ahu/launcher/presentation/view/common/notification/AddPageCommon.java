/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.common.notification;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.ScreenDiagonal;

import static com.mitsubishielectric.ahu.launcher.presentation.view.common.notification.NotificationsManager.ACTION_REORDER_PAGES;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
final class AddPageCommon {
    private static final String TAG = AddPageCommon.class.getSimpleName();
    private static final String CHANNEL_NAME_MAX_PAGES_NUMBER_REACHED =
            "Maximum_number_of_pages_reached";
    private static final String CHANNEL_NAME_ADD_HOME_PAGE = "add_home_page";
    private static final int PAGE_ADDED_NOTIFICATION_ID = 66666666;

    private final Context mContext;

    AddPageCommon(Context context) {
        mContext = context;
    }

    void showMaxPageCountWasReachedNotification() {
        GLog.i(TAG, "showMaxPageCountWasReachedNotification()");
        Drawable notificationIconDrawable = mContext
                .getDrawable(hmi.common.resources.R.drawable.ic_alert_64);
        String notificationTitle = mContext.getResources()
                .getString(hmi.common.resources.R.string.home_page_max_added);
        final int notificationDuration = mContext.
                getResources().getInteger(R.integer.max_page_count_notification_duration);
        NotificationCommon.Builder builder = new NotificationCommon.Builder(mContext);
        builder.setChannelName(CHANNEL_NAME_MAX_PAGES_NUMBER_REACHED)
                .setIcon(notificationIconDrawable)
                .setDurationSeconds(notificationDuration)
                .setTitle(notificationTitle);
        NotificationCommon.getInstance().show(builder);
    }

    void showPageAddedNotification() {
        GLog.i(TAG, "showPageAddedNotification()");
        String actionTitle = mContext.getResources()
                .getString(hmi.common.resources.R.string.home_reorder_button_text);
        Intent reorderActionIntent = new Intent(ACTION_REORDER_PAGES);
        PendingIntent reorderActionPendingIntent =
                PendingIntent.getBroadcast(mContext, 0, reorderActionIntent, 0);
        final int notificationDuration = mContext.
                getResources().getInteger(R.integer.page_added_notification_duration);


        NotificationCommon.Builder builder = new NotificationCommon.Builder(mContext);
        builder.setChannelName(CHANNEL_NAME_ADD_HOME_PAGE)
                .setIcon(null)
                .setTitle(getTitle())
                .setActionTitle(actionTitle)
                .setPendingIntent(reorderActionPendingIntent)
                .setDurationSeconds(notificationDuration)
                .setNotificationId(PAGE_ADDED_NOTIFICATION_ID)
                .setUseSmallIcon(false)
                .setCancelOnTouchOutside();

        NotificationCommon.getInstance().show(builder);
    }

    private boolean isUseSmallIcon(ScreenDiagonal screenDiagonal) {
        return (screenDiagonal != ScreenDiagonal.L_8_4);
    }

    private Drawable getIcon(ScreenDiagonal screenDiagonal) {
        Drawable notificationIconDrawable = null;
        if (screenDiagonal != ScreenDiagonal.L_8_4) {
            notificationIconDrawable = mContext
                    .getDrawable(hmi.common.resources.R.drawable.ic_alert_64);
        }
        return notificationIconDrawable;
    }

    private String getTitle() {
        String notificationTitle = mContext.getResources().getString(
                hmi.common.resources.R.string.home_add_page_notification_subtitle);
        return notificationTitle;
    }
}