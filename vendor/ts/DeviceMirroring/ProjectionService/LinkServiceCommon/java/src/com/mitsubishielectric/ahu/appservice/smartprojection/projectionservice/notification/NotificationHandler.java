/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    NotificationHandler.java
/// @brief    Notification Handler.
/// @details  Notification Handler. Used to update state asynchronous.
/// @version 1.0
/// @author  xufusheng
/// @date    2018-11-12
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-11-12            xufusheng         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification;

import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;

public class NotificationHandler extends Handler {

    public static final String TAG = "NotificationHandler";

    /** Message state is MEDIA_STATE_STOPPED. */
    public static final int MSG_MEDIA_STATE_STOPPED = 1;

    /** Message state is MEDIA_STATE_PLAYING. */
    public static final int MSG_MEDIA_STATE_PLAYING = 2;

    /** Message state is MEDIA_STATE_PAUSED. */
    public static final int MSG_MEDIA_STATE_PAUSED = 3;

    /** Message state is PHONE_STATE_PAUSED. */
    public static final int MSG_PHONE_STATE_UPDATE = 4;

    /** Message state is MEDIA_NOTIFICATION_UPDATE. */
    public static final int MEDIA_NOTIFICATION_UPDATE = 5;

    /** Message state is MSG_SHOW_MEDIA_NOTIFICATION. */
    public static final int MSG_SHOW_MEDIA_NOTIFICATION = 6;

    /** Message state is MSG_HIDE_MEDIA_NOTIFICATION. */
    public static final int MSG_HIDE_MEDIA_NOTIFICATION = 7;

    /** Message state is MSG_MEDIA_NOTIFICATION_UPDATE. */
    public static final int MSG_MEDIA_NOTIFICATION_UPDATE = 8;

    /** Message state is MSG_PHONE_NOTIFICATION_UPDATE. */
    public static final int MSG_PHONE_NOTIFICATION_UPDATE = 9;

    public NotificationHandler(Looper looper) {
        super(looper);
    }

    @Override
    public void handleMessage(Message msg) {
        switch (msg.what) {
            case MSG_MEDIA_STATE_STOPPED:
            case MSG_MEDIA_STATE_PLAYING:
            case MSG_MEDIA_STATE_PAUSED:
            case MSG_SHOW_MEDIA_NOTIFICATION:
            case MSG_HIDE_MEDIA_NOTIFICATION:
            case MSG_MEDIA_NOTIFICATION_UPDATE:
                MediaNotificationController.getInstance().handleMessage(msg);
                break;
            case MSG_PHONE_STATE_UPDATE:
            case MSG_PHONE_NOTIFICATION_UPDATE:
                PhoneNotificationController.getInstance().handleMessage(msg);
                break;
            case MEDIA_NOTIFICATION_UPDATE:
                MediaNotificationController.getInstance().handleMessage(msg);
                break;
            default:
                break;
        }
    }
}
