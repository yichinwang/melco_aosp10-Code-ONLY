/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.common.notification;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import androidx.core.app.NotificationCompat;

import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.Utils;

import java.util.Objects;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com) 07.05.2019
 */
final class NotificationCommon {
    private static final String mNotificationChannelId = "HOME";

    private static final NotificationCommon sOurInstance = new NotificationCommon();
    private static final Utils sUtils =  new Utils();
    private static final boolean IS_NO_HISTORY = true;
    private static final boolean IS_CANCEL_BY_TOUCH_OUTSIDE = false;

    private NotificationCommon() {
    }

    static NotificationCommon getInstance() {
        return sOurInstance;
    }

    static class Builder {
        private final Context mContext;
        private Drawable mNotificationIcon;
        private String mChannelName;
        //Popup will not appear if popup title is null or empty string
        private String mNotificationTitle = " ";
        private String mNotificationSubTitle = " ";
        private String mActionTitle;
        private PendingIntent mPendingIntent;
        private int mDurationSeconds;
        private int mNotificationId;
        private boolean mIsUseSmallIcon = true;
        private boolean mTouchOutside = IS_CANCEL_BY_TOUCH_OUTSIDE;

        Builder(Context context) {
            mContext = context;
        }

        Builder setIcon(Drawable notificationIcon) {
            mNotificationIcon = notificationIcon;
            return this;
        }

        Builder setChannelName(String channelName) {
            mChannelName = channelName;
            return this;
        }

        Builder setTitle(String notificationTitle) {
            mNotificationTitle = notificationTitle;
            return this;
        }

        Builder setSubtitle(String notificationSubtitle) {
            mNotificationSubTitle = notificationSubtitle;
            return this;
        }

        Builder setActionTitle(String actionTitle) {
            mActionTitle = actionTitle;
            return this;
        }

        Builder setPendingIntent(PendingIntent pendingIntent) {
            mPendingIntent = pendingIntent;
            return this;
        }

        Builder setDurationSeconds(int durationSeconds) {
            mDurationSeconds = durationSeconds;
            return this;
        }

        Builder setNotificationId(int notificationId) {
            mNotificationId = notificationId;
            return this;
        }

        Builder setUseSmallIcon(boolean useSmallIcon) {
            mIsUseSmallIcon = useSmallIcon;
            return this;
        }

        Builder setCancelOnTouchOutside() {
            mTouchOutside = true;
            return this;
        }
    }

    void show(NotificationCommon.Builder builder) {
        showNotification(builder.mContext, builder.mChannelName, builder.mNotificationIcon,
                builder.mNotificationTitle, builder.mNotificationSubTitle, builder.mActionTitle,
                builder.mPendingIntent, builder.mDurationSeconds, builder.mNotificationId,
                builder.mIsUseSmallIcon, builder.mTouchOutside);
    }

    private void showNotification(Context context, String channelName, Drawable notificationIcon,
                                  String notificationTitle, String notificationSubTitle,
                                  String actionTitle, PendingIntent pendingIntent,
                                  int durationSeconds, int notificationId, boolean isUseSmallIcon,
                                  boolean touchOutside) {
        NotificationChannel channel = new NotificationChannel(mNotificationChannelId, channelName,
                NotificationManager.IMPORTANCE_HIGH);

        Bitmap notificationIconBitmap = sUtils.drawableToBitmap(notificationIcon);
        final Bundle bundle = new Bundle();
        bundle.putInt(StatusBarSupport.EXTRA_NOTIFICATION_DURATION_IN_SECONDS, durationSeconds);
        bundle.putBoolean(StatusBarSupport.EXTRA_NOTIFICATION_NO_HISTORY, IS_NO_HISTORY);
        bundle.putBoolean(StatusBarSupport.EXTRA_NOTIFICATION_SHOW_SMALL_ICON, isUseSmallIcon);
        bundle.putBoolean(StatusBarSupport.EXTRA_NOTIFICATION_CANCELED_BY_TOUCH_OUTSIDE, touchOutside);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context,
                mNotificationChannelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setLargeIcon(notificationIconBitmap)
                .setContentTitle(notificationTitle)
                .setContentText(notificationSubTitle)
                .setAutoCancel(true)
                .addExtras(bundle)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);
        if (Objects.nonNull(pendingIntent)) {
            // We need add stub icon because action inside creates Icon with this resource id
            // and as result it will lead to Resources$NotFoundException
            builder.addAction(R.mipmap.ic_launcher, actionTitle, pendingIntent);
        }

        NotificationManager notificationManager =
                context.getSystemService(NotificationManager.class);
        if (notificationManager != null) {
            notificationManager.createNotificationChannel(channel);
            notificationManager.notify(notificationId == 0 ?
                    Long.hashCode(System.currentTimeMillis()) : notificationId, builder.build());
        }
    }
}