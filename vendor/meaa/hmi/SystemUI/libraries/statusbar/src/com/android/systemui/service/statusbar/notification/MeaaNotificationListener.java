/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.notification;

import androidx.annotation.NonNull;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */

public interface MeaaNotificationListener {

    void onNotificationPosted(@NonNull MeaaNotification meaaNotification);

    void onNotificationRemoved(@NonNull MeaaNotification meaaNotification);

    void onNotificationUpdated(@NonNull MeaaNotification meaaNotification);

    void onNotificationChanges();
}
