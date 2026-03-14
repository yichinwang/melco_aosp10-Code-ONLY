package com.siriusxm.emmademo;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.siriusxm.emma.generated.ISatSystemService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.UserNotification;
import com.siriusxm.emma.generated.VectorUserNotificationType;

import com.siriusxm.emmademo.notifications.NotificationUtil;

import com.siriusxm.emma.generated.ApiNeriticLink;
import com.siriusxm.emma.generated.AppNeriticLink;
import com.siriusxm.emma.generated.NeriticLink;
import com.siriusxm.emma.generated.NotificationStateType;
import com.siriusxm.emma.generated.Status;

import java.util.concurrent.atomic.AtomicInteger;

public class UserMessageUtil {
    public static final String TAG = UserMessageUtil.class.getSimpleName();

    static public void showUserMessage(MainViewCallback cb){
        StringBuilder builder = new StringBuilder();
        UserNotification notification = new UserNotification();

        IUserDataService service = ServiceUtil.getUserDataService();
        if (service != null && service.getFirstMessage(notification).isSuccessful() && !notification.isNull()) {
            Log.d(TAG,"Notification Guid: " + notification.getGuid());
            builder.append("\n" + "getBodyText: " + notification.getBodyText() + "\n");
            builder.append("getTitleText: " + notification.getTitleText() + "\n");
            builder.append("getOutOfAppText: " + notification.getOutOfAppText() + "\n");
            builder.append("daysRemaining: " + notification.daysRemaining() + "\n");
            builder.append("hoursRemaining: " + notification.hoursRemaining());
        } else{
            builder.append("\n" + " ~!failure");
        }

        if (notification.hasAudio()) {
            ISatSystemService satSystemService = ServiceUtil.getSatSystemService();
            if (satSystemService != null && satSystemService.playIvsmAudio().isSuccessful()) {
                builder.append("\nSuccessfully played IVSM Audio");
            } else {
                builder.append("\nFailed to play IVSM Audio");
            }
        }

        cb.displayGeneralInfo(builder.toString());
        cb.receivedMessage(notification);
    }

    static public  void showBackgroundNotification(Context context) {
        Log.v(TAG, "showNotification:");
        UserNotification notification = new UserNotification();

        IUserDataService service = ServiceUtil.getUserDataService();
        if (service != null && service.getFirstMessage(notification).isSuccessful() && !notification.isNull()) {
            NotificationStateType state = new NotificationStateType();
            state.set(UserNotification.NotificationState.Visible);
            NeriticLink link = new NeriticLink();
            Status status = notification.updateNotificationState(state, link);
            if (status == Status.OK) {
                Log.d(TAG,"UpdateNotificationState was successful for visiblity");
                Log.d(TAG, "Neritic Link = " + link.getType().get().toString());

                AppNeriticLink appLink = new AppNeriticLink();
                ApiNeriticLink apiLink = new ApiNeriticLink();
                if (link.getAppNeriticLink(appLink) == Status.OK) {
                    String screenName = appLink.getScreen();
                    Log.d(TAG, "AppNeriticLink = " +screenName);
                    NotificationUtil.INSTANCE.sendNotification((MainActivity)context, notification, "Click to launch AppNeriticLink");
                } else if (link.getApiNeriticLink(apiLink) == Status.OK) {
                    Log.d(TAG, "sending neriticlink Api about to tune");
                    NotificationUtil.INSTANCE.sendNotification((MainActivity)context, notification, link.rawLink());
                } else {
                    Log.d(TAG, "neriticlink unknown and using guid: " + notification.getGuid() + " to tune");
                    NotificationUtil.INSTANCE.sendNotification((MainActivity)context, notification, "Use Guid to tune");
                }
            }
        }
    }

    static public  void setUserMessageDismiss(Context context, String msgGuid) {
        Log.d(TAG, "setUserMessageDismiss:");
        StringBuilder builder = new StringBuilder();

        IUserDataService service = ServiceUtil.getUserDataService();
        VectorUserNotificationType notifications = new VectorUserNotificationType();

        if (service != null && service.getAllMessages(notifications).isSuccessful() && !notifications.isNull()) {
             UserNotification notification = new UserNotification();
             for(int i=0; i < notifications.size(); i++) {
                 notification = notifications.at(i);
                 Log.d(TAG, "setUserMessageDismiss: Notification Guid: " + notification.getGuid() + ",msgGuid: " + msgGuid);
                 if (notification.getGuid().equals(msgGuid)) {
                     NotificationStateType state = new NotificationStateType();
                     state.set(UserNotification.NotificationState.Dismissed);
                     NeriticLink link = new NeriticLink();
                     Status status = notification.updateNotificationState(state, link);
                     if (status == Status.OK) {
                         Log.d(TAG,"UpdateNotificationState was successful for Dismissed State");
                     }
                     return;
                 }
             }
         }
     }
}
