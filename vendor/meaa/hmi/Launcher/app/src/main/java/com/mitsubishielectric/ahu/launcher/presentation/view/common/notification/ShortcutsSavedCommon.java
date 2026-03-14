/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.common.notification;

import android.content.Context;
import android.graphics.drawable.Drawable;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.ScreenDiagonal;

/**
 * Created by Volodymyr Maifet <volodymyr.maifet@globallogic.com> on 03.09.20.
 */
final class ShortcutsSavedCommon {
    private static final String CHANNEL_NAME_UPDATE_SHORTCUTS = "Update shortcuts";

    private final Context mContext;

    ShortcutsSavedCommon(Context context) {
        mContext = context;
    }

    void showShortcutsSavedSuccessfullyNotification() {
        Drawable notificationIconDrawable = mContext.getDrawable(
                hmi.common.resources.R.drawable.ic_popup_notification_check);
        String notificationTitle = mContext.getString(
                hmi.common.resources.R.string.home_page_order_saved_successfully);
        NotificationCommon.Builder builder = new NotificationCommon.Builder(mContext);
        builder.setChannelName(CHANNEL_NAME_UPDATE_SHORTCUTS)
                .setIcon(notificationIconDrawable)
                .setTitle(notificationTitle);

        NotificationCommon.getInstance().show(builder);
    }
}
