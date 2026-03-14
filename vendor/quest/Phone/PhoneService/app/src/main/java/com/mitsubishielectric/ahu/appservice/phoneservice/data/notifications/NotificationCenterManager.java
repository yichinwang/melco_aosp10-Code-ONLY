/**
 * @file        NotificationCenterManager.java
 * @brief       This class handles the Notification management
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Merlin
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.notifications;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.widget.RemoteViews;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * @brief Class for managing Notification .
 */
public class NotificationCenterManager {

    /**
     * Instance of Log dog
     */
    private LogUtility mLoggerInstance;

    /**
     * NotificationManager object to show and handle notifications
     */
    private NotificationManager mNotificationManager;

    /**
     * ID for default notification channel
     */
    private String mNotificationChannelId;

    /**
     * Context in which notification has to be shown
     */
    private Context mContext;

    /**
     * @brief Constructor of NotificationCenterManager.
     * @param context : Context of the notification
     * @param channelId : ID of the default channel for an app.
     * @param channelName : User visible name of the channel.
     * @param channelDescription : User visible description of this channel.
     */
    public NotificationCenterManager(Context context, String channelId, String channelName,
                                     String channelDescription) {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        mContext = context;
        mNotificationChannelId = channelId;
        createNotificationChannel(channelName, channelDescription);
    }

    /**
     * @brief Create notification channel for API 26+
     * @param channelName : Notification channel name
     * @param channelDescription : Notification channel description
     */
    private void createNotificationChannel(String channelName, String channelDescription) {
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is new and not in the support library
        if (mContext != null) {
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(mNotificationChannelId, channelName, importance);
            channel.setDescription(channelDescription);
            channel.setShowBadge(true);
            // Register the channel with the system; you can't change the importance
            // or other notification behaviors after this
            mNotificationManager = mContext.getSystemService(NotificationManager.class);
            mNotificationManager.createNotificationChannel(channel);
        } else {
            TraceLog.log(PhoneServiceConstants.TAG, "mContext is null");
            mLoggerInstance.warn(PhoneServiceLogIds.NCM_CNC_MCONTEXT_NULL);
        }
    }

    /**
     * @brief Method to show a basic default notification
     * @param icon : Notification icon
     * @param title : Notification title to be shown
     * @param subTitle : Notification subtitle
     * @param pendingIntent : Action to be performed on Notification click
     */
    public void showNotification(int icon, int notificationId,
                                String title, String subTitle, PendingIntent pendingIntent) {
        //id An identifier for this notification unique within application.
        TraceLog.log(PhoneServiceConstants.TAG, "Showing notification - " + title + " notification id - "
                + notificationId);

        if (title != null) {
            mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NOTIF_CENTER_MANAGER_SHOW_NOTIF_TITLE,
                    title,
                    "NotificationCenterManager showNotification title : " + title);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.NCM_SN_TITLE_NULL);
        }
        mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NOTIF_CENTER_MANAGER_SHOW_NOTIF_OLD_ID,
                notificationId,
                "NotificationCenterManager showNotification oldId : " + notificationId);

        NotificationCompat.Builder builder = new
                NotificationCompat.Builder(mContext, mNotificationChannelId)
                .setSmallIcon(icon)
                .setContentTitle(title)
                .setContentText(subTitle)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        if (pendingIntent != null) {
            builder.setContentIntent(pendingIntent);
        }
        TraceLog.log(PhoneServiceConstants.TAG, "notifying notification id - "
                + notificationId);

        mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NOTIF_CENTER_MANAGER_SHOW_NOTIF_NOTIF_ID,
                notificationId,
                "NotificationCenterManager showNotification notifying notification id : "
                        + notificationId);

        mNotificationManager.notify(notificationId,
                builder.build());
    }

    /**
     * @brief Method to show a basic notification with an action button
     * @param icon : Notification icon
     * @param title : Notification title to be shown
     * @param subTitle : Notification subtitle
     * @param contentIntent : Action to be performed on notification click from center
     * @param notificationAction : CustomNotificationAction object
     */
    public int showNotification(int icon, String title, String subTitle,
                                PendingIntent contentIntent, CustomNotificationAction notificationAction) {

        //id An identifier for this notification unique within application.
        int notificationId =
                ThreadLocalRandom.current().nextInt(Integer.MIN_VALUE,
                        Integer.MAX_VALUE);
        NotificationCompat.Builder builder = new
                NotificationCompat.Builder(mContext, mNotificationChannelId)
                .setSmallIcon(icon)
                .setContentTitle(title)
                .setContentText(subTitle)
                .setPriority(NotificationCompat.PRIORITY_HIGH);
        if (contentIntent != null) {
            builder.setContentIntent(contentIntent);
        }
        if (notificationAction != null) {
            builder.addAction(notificationAction.getActionIconId(), notificationAction.getActionText(),
                    notificationAction.getActionIntent());
        }
        mNotificationManager.notify(notificationId,
                builder.build());
        return notificationId;

    }

    /**
     * @brief Method to show a basic notification with multiple actions
     * @param icon : Notification icon
     * @param title : Notification title to be shown
     * @param subTitle : Notification subtitle
     * @param notificationActions : List of CustomNotificationAction objects
     */
    public int showNotification(int icon, String title, String subTitle, PendingIntent contentIntent,
                                List<CustomNotificationAction> notificationActions) {

        //id An identifier for this notification unique within application.
        int notificationId =
                ThreadLocalRandom.current().nextInt(Integer.MIN_VALUE,
                        Integer.MAX_VALUE);
        NotificationCompat.Builder builder = new
                NotificationCompat.Builder(mContext, mNotificationChannelId)
                .setSmallIcon(icon)
                .setContentTitle(title)
                .setContentText(subTitle)
                .setPriority(NotificationCompat.PRIORITY_HIGH);
        if (contentIntent != null) {
            builder.setContentIntent(contentIntent);
        }
        if (notificationActions != null && !notificationActions.isEmpty()) {
            for (CustomNotificationAction notificationAction : notificationActions) {
                if (notificationAction != null) {
                    builder.addAction(notificationAction.getActionIconId(), notificationAction.getActionText(),
                            notificationAction.getActionIntent());
                }
            }
        }

        mNotificationManager.notify(notificationId,
                builder.build());
        return notificationId;

    }

    /**
     * @brief Method to show a custom notification with Remoteviews
     * @param icon : Notification icon
     * @param title : Notification title to be shown
     * @param subTitle : Notification subtitle
     * @param contentIntent : Action to be performed on notification click from center
     * @param remoteViews : Custom notification layout to be populated
     */
    public int showNotification(int icon, String title, String subTitle,
                                PendingIntent contentIntent, RemoteViews remoteViews) {
        //id An identifier for this notification unique within application.
        int notificationId =
                ThreadLocalRandom.current().nextInt(Integer.MIN_VALUE,
                        Integer.MAX_VALUE);

        NotificationCompat.BigTextStyle bigTextStyle = new NotificationCompat.BigTextStyle();
        NotificationCompat.Builder builder = new
                NotificationCompat.Builder(mContext, mNotificationChannelId)
                .setSmallIcon(icon)
                .setLargeIcon(getBitmapFromVectorDrawable(mContext,
                        icon))
                .setContentTitle(title)
                .setContentText(subTitle)
                .setCustomBigContentView(remoteViews)
                .setStyle(bigTextStyle)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);
        if (contentIntent != null) {
            builder.setContentIntent(contentIntent);
        }
        mNotificationManager.notify(notificationId,
                builder.build());
        return notificationId;
    }

    /**
     * @brief Method to cancel an existing notification
     * @param context : Application's context
     * @param notificationId : Unique notification id
     */
    public void cancelNotitifcation(Context context, int notificationId) {
        if (mNotificationManager != null) {
            mNotificationManager.cancel(notificationId);
            mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CANCEL_NOTIFICATION_ID,
                    notificationId);
        }
    }

    /**
     * @brief Method to convert vector drawable to bitmap
     * @param context : Application's context
     * @param drawableId : Drawable resource ID
     */
    private Bitmap getBitmapFromVectorDrawable(Context context, int drawableId) {
        Drawable drawable = ContextCompat.getDrawable(context, drawableId);
        Bitmap bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(),
                drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmap;
    }


}
