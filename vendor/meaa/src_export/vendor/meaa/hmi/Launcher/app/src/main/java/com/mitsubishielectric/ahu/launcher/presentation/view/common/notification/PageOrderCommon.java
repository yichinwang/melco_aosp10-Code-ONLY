/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.common.notification;

import android.content.Context;
import android.graphics.drawable.Drawable;

import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.ScreenDiagonal;

/**
 * Created by Volodymyr Maifet <volodymyr.maifet@globallogic.com> on 03.09.20.
 */
final class PageOrderCommon {
    private static final String CHANNEL_NAME_SAVE_PAGE_ORDER = "Save page order";

    private final Context mContext;

    PageOrderCommon(Context context) {
        mContext = context;
    }

    void showPageOrderSavedSuccessfullyNotification() {
        Drawable notificationIconDrawable = mContext.getResources().
                getDrawable(hmi.common.resources.R.drawable.ic_popup_notification_check, mContext.getTheme());
        String notificationTitle = mContext.
                getString(hmi.common.resources.R.string.home_page_order_saved_successfully);
        final int notificationDuration = mContext.
                getResources().getInteger(R.integer.page_order_saved_notification_duration);
        NotificationCommon.Builder builder = new NotificationCommon.Builder(mContext);
        builder.setChannelName(CHANNEL_NAME_SAVE_PAGE_ORDER)
                .setIcon(notificationIconDrawable)
                .setTitle(notificationTitle)
                .setDurationSeconds(notificationDuration);

        NotificationCommon.getInstance().show(builder);
    }
}
