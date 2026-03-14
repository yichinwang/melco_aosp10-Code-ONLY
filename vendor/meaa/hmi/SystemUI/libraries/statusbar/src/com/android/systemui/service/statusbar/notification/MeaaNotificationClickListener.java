/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.notification;

import android.graphics.Rect;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public interface MeaaNotificationClickListener {

    void onItemClick(MeaaNotification notification);

    void onActionItemClick(MeaaNotification notification, Rect rect);
}
