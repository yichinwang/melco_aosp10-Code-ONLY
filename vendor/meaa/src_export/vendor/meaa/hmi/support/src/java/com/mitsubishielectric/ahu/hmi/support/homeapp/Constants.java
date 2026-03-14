/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.homeapp;

import android.net.Uri;

/**
 * Created by Artur Menchenko (artur.menchenko@globallogic.com)
 * <p>
 * Internal constants to generate Intent
 */

final class Constants {

    static final String LAUNCHER_SERVICE_PACKAGE_NAME = "com.mitsubishielectric.ahu.launcher.service";
    static final String LAUNCHER_SERVICE_CLASS_NAME =
            "com.mitsubishielectric.ahu.launcher.service.LauncherService";
    static final String SECONDARY_USER_SERVICE_CLASS_NAME =
            "com.android.systemui.service.statusbar.support.SecondaryUserServiceProvider";

    /**
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    static final String INTENT_EXTRA_SHORTCUT_ACTION = "shortcut_action";
    /**
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    static final String INTENT_EXTRA_SHORTCUT_DATA = "shortcut_data";
    /**
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    static final String INTENT_EXTRA_SHORTCUT_ICON = "shortcut_icon";
    /**
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    static final String INTENT_EXTRA_SHORTCUT_NAME = "shortcut_name";
    /**
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    static final String INTENT_EXTRA_SHORTCUT_ENABLED = "shortcut_enabled";
    /**
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    static final String INTENT_EXTRA_SHORTCUT_STRING_ID = "shortcut_string_id";
    /**
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    static final String INTENT_EXTRA_SHORTCUT_STRING_IDS = "shortcut_string_ids";
    /**
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    static final String INTENT_EXTRA_SHORTCUT_TYPE_PROJECTION = "shortcut_type_projection";
    static final Uri URI_QUERY_VISIBLE_WIDGETS =
            Uri.parse("content://com.mitsubishielectric.ahu.launcher.Widgets/visibleWidgets");

    private Constants() {
    }

}
