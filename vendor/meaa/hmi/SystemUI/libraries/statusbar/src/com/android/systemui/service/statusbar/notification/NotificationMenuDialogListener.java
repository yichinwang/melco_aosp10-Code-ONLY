/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.notification;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public interface NotificationMenuDialogListener {

    void onDeleteClick(MeaaNotification notification);

    void onIgnoreClick(MeaaNotification notification);
}
