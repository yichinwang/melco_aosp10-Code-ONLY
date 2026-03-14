/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.common.notification;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;

import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.ScreenDiagonal;

import static com.mitsubishielectric.ahu.launcher.presentation.view.common.notification.NotificationsManager.ACTION_UNDO_REMOVE_PAGE;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 19.02.20.
 */
final class RemovePageCommon {
    private static final String CHANNEL_NAME_UNDO_REMOVE_PAGE =
            "Remove a page";

    private final Context mContext;

    RemovePageCommon(Context context) {
        mContext = context;
    }

    void showPageRemovedNotification() {
        Drawable notificationIconDrawable = mContext.
                getDrawable(hmi.common.resources.R.drawable.ic_popup_notification_check);
        String notificationTitle = mContext.
                getResources().getString(hmi.common.resources.R.string.home_delete_page_notification_subtitle);
        Intent undoActionIntent = new Intent(ACTION_UNDO_REMOVE_PAGE);
        String actionTitle = mContext.
                getResources().getString(hmi.common.resources.R.string.undo_button_text);
        PendingIntent undoActionPendingIntent =
                PendingIntent.getBroadcast(mContext, 0, undoActionIntent, 0);
        final int notificationDuration = mContext.
                getResources().getInteger(R.integer.page_removed_notification_duration);
        NotificationCommon.Builder builder = new NotificationCommon.Builder(mContext);
        builder.setChannelName(CHANNEL_NAME_UNDO_REMOVE_PAGE)
                .setIcon(notificationIconDrawable)
                .setTitle(notificationTitle)
                .setActionTitle(actionTitle)
                .setPendingIntent(undoActionPendingIntent)
                .setCancelOnTouchOutside()
                .setDurationSeconds(notificationDuration);
        NotificationCommon.getInstance().show(builder);
    }
}
