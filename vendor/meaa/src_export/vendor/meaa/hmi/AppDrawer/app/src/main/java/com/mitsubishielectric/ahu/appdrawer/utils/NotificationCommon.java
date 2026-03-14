/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer.utils;


import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.graphics.drawable.Icon;
import android.os.Bundle;

import com.mitsubishielectric.ahu.appdrawer.R;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 01/06/20.
 */
public class NotificationCommon {

    private static final String NOTIFICATION_CHANNEL_ID = "APPS";

    private NotificationCommon() {
    }

    public static NotificationCommon getInstance() {
        return InstanceHolder.sInstance;
    }

    public void showNotification(Context context, String channelName, Icon smallIcon,
                                 Icon largeIcon, String title,
                                 boolean noHistory, int notificationId) {

        final Bundle bundle =  new Bundle();
        bundle.putBoolean(StatusBarSupport.EXTRA_NOTIFICATION_NO_HISTORY, noHistory);
        showNotification(context, channelName, smallIcon, largeIcon, title, " ",
                null, bundle, notificationId);
    }

    public void showNotificationWithAction(Context context, String channelName, Icon smallIcon,
                                           Icon largeIcon, CharSequence title, CharSequence subTitle,
                                           String actionTitle, PendingIntent pendingIntent,
                                           boolean noHistory, boolean isFavourite, int notificationId) {

        Notification.Action action = new Notification.Action
                .Builder(null, actionTitle, pendingIntent)
                .build();

        final int notificationDurationInSec = context.
                getResources().getInteger(R.integer.notification_duration);
        final Bundle bundle =  new Bundle();
        bundle.putInt(StatusBarSupport.EXTRA_NOTIFICATION_DURATION_IN_SECONDS, notificationDurationInSec);
        bundle.putBoolean(StatusBarSupport.EXTRA_NOTIFICATION_NO_HISTORY, noHistory);
        bundle.putBoolean(StatusBarSupport.EXTRA_NOTIFICATION_CANCELED_BY_TOUCH_OUTSIDE, false);
        bundle.putInt(StatusBarSupport.EXTRA_NOTIFICATION_KIND, isFavourite ?
                SysInterfaceConstant.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS :
                SysInterfaceConstant.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS);

        showNotification(context, channelName, smallIcon, largeIcon,
                title, subTitle, action, bundle, notificationId);
    }

    private void showNotification(Context context, String channelName, Icon smallIcon,
                                  Icon largeIcon, CharSequence title, CharSequence subTitle,
                                  Notification.Action action, Bundle bundle, int notificationId) {

        NotificationChannel channel = new NotificationChannel(NOTIFICATION_CHANNEL_ID,
                channelName, NotificationManager.IMPORTANCE_HIGH);

        Notification notification = new Notification.Builder(context, NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(smallIcon)
                .setLargeIcon(largeIcon)
                .setContentTitle(title)
                .setContentText(subTitle)
                .setAutoCancel(true)
                .addExtras(bundle)
                .addAction(action)
                .build();

        NotificationManager notificationManager =
                context.getSystemService(android.app.NotificationManager.class);
        if (notificationManager != null) {
            notificationManager.createNotificationChannel(channel);
            notificationManager.notify(notificationId, notification);
        }
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final NotificationCommon sInstance = new NotificationCommon();
    }
}

