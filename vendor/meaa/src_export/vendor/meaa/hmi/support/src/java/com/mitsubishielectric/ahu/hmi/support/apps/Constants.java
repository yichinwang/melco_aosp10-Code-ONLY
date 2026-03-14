/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.apps;

import android.net.Uri;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
final class Constants {
    static final String APP_DRAWER_SERVICE_PACKAGE = "com.mitsubishielectric.ahu.app.appdrawerservice";
    static final String APPDRAWER_SERVICE_CLASS_NAME =
            "com.mitsubishielectric.ahu.app.appdrawerservice.AppDrawerService";
    static final String SECONDARY_USER_SERVICE_CLASS_NAME =
            "com.android.systemui.service.statusbar.support.SecondaryUserServiceProvider";
    private static final String AUTHORITY = "com.android.meaa.provider.ContentProvider";
    private static final String MANAGE_APPLICATION_PATH = "manage_applications";
    static final Uri MANAGE_APPLICATION_URI = Uri.parse("content://" + AUTHORITY + "/" + MANAGE_APPLICATION_PATH);
    static final String APP_DRAWER_MARKER = "app_started_from_app_drawer";
    static final int BITMAP_MAX_SIZE_BYTES = 1024 * 512;//half of 1MB

    private Constants() {}
}
