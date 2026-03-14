/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.systemui;


/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 * <p>
 * Internal constants to communicate with the bars
 */
final class Constants {
    static final String EXTRA_EXCEPT_ITEMS = "_extra_except_items";
    static final String EXTRA_LAUNCHED_FROM_QS_PANEL = "_extra_is_launched_from_quick_settigs_";

    static final String STATE_BLACK_SCREEN = "_state_black_screen_";

    static final String ACTION_UPDATE_STATE_BLACK_SCREEN = "_action_update_state_black_screen_";
    static final String ACTION_DISABLE_MENU_BAR = "_action_disable_menu_bar_";
    static final String ACTION_ENABLE_MENU_BAR = "_action_enable_menu_bar_";

    static final String ACTION_ENABLE_MENU_BAR_ITEM_TITLE = "_enable_navbar_item_title_";
    static final String ACTION_DISABLE_MENU_BAR_ITEM_TITLE = "_disable_navbar_item_title_";

    static final String AUTHORITY = "com.mitsubishielectric.ahu.hmi.service.earlyAccessInfo";
    static final String PROJECTION_STATUS_PATH = "projectionStatus";
    static final String PROJECTION_STATUS_CV_KEY = "projectionStatusCV";
    static final int MEAA_BARS_LOCK_FULLSCREEN = 0x00004000;
    static final String TOP_TASK_CHANGED_ACTION = "_top_task_changed_action_";
    static final String EXTRA_TOP_TASK_PACKAGE = "_top_task_package_name_";
    static final String ACTION_HMI_VISIBLE = "_action_hmi_visible_";
    static final String EXTRA_HMI_VISIBLE = "_extra_hmi_visible_";
    static final String EXTRA_ITEM_POSITION = "_extra_item_position_";

    static final String SYSTEM_UI_PACKAGE_NAME = "com.android.systemui";
    static final String SYSTEM_BARS_SERVICE_CLASS_NAME =
            "com.android.systemui.service.statusbar.support.SystemBarsService";
    static final String SECONDARY_USER_SERVICE_CLASS_NAME =
            "com.android.systemui.service.statusbar.support.SecondaryUserServiceProvider";

    // Since the Binder transaction buffer has a limited fixed size, currently 1Mb
    // all bitmaps should be limited to this value
    static final int BITMAP_MAX_SIZE_BYTES = 1024 * 512;//half of 1MB
    static final int REMOTE_VIEW_MAX_SIZE_BYTES = 1024 * 100;//100kb

    @interface InternalBlackScreenState {
        String SHOW_BLACK_SCREEN = "_show_black_screen_";
        String HIDE_BLACK_SCREEN = "_hide_black_screen_";
    }

    @interface InternalItem {
        String HOME = "_item_home_";
        String COMFORT = "_item_comfort_";
        String VEHICLE = "_item_vehicle_";
        String PHONE = "_item_phone_";
        String MEDIA = "_item_media_";
        String APPS = "_item_apps_";
        String NAVI = "_item_navi_";
    }

    @interface InternalCategory {
        String DRIVER = "driver";
        String PASSENGER = "passenger";
    }

    @interface InternalSlot {
        String TEMPERATURE = "temperature";
        String SEAT = "seat";
        String WHEEL = "wheel";
    }

    private Constants() {
    }
}
