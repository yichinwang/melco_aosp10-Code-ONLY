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

/**
 * Created by Volodymyr Maifet <volodymyr.maifet@globallogic.com> on 03.09.20.
 */
final class NoPhoneCommon {
    private static final String CHANNEL_NAME_NO_PHONE_IS_CONNECTED = "No_phone_is_connected";

    private final Context mContext;

    NoPhoneCommon(Context context) {
        mContext = context;
    }

    void showNoPhonePopup() {
        Drawable notificationIconDrawable = mContext
                .getDrawable(hmi.common.resources.R.drawable.ic_popup_notification_check);
        String notificationTitle = mContext.getResources()
                .getString(hmi.common.resources.R.string.home_no_phone_is_connected_title);
        String actionTitle = mContext.getResources()
                .getString(hmi.common.resources.R.string.home_ok_button_text);
        Intent noPhoneActionIntent = new Intent();
        PendingIntent noPhoneActionPendingIntent =
                PendingIntent.getActivity(mContext, 0, noPhoneActionIntent, 0);
        final int notificationDuration = mContext.
                getResources().getInteger(R.integer.no_phone_is_connected_notification_duration);
        NotificationCommon.Builder builder = new NotificationCommon.Builder(mContext);
        builder.setChannelName(CHANNEL_NAME_NO_PHONE_IS_CONNECTED)
                .setIcon(notificationIconDrawable)
                .setActionTitle(actionTitle)
                .setPendingIntent(noPhoneActionPendingIntent)
                .setDurationSeconds(notificationDuration)
                .setTitle(notificationTitle);
        NotificationCommon.getInstance().show(builder);
    }
}
