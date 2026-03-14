/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer;

import android.net.Uri;
import androidx.annotation.StringDef;

import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Locale;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 */
public abstract class Constants {

    public static final String PACKAGE_NAME_TOGGLE_WILDCARD = "com.mitsubishielectric.ahu.app.appdrawer.stub.toggle.";

    public static final int ALL_CATEGORIES = 4;
    public static final int UNDEFINED = -1;

    //match xml values with java values, see config.xml
    public static final String DISPLAY_TYPE_UNDEFINED = "UNDEFINED";
    public static final String DISPLAY_TYPE_7_INCH = "7";
    public static final String DISPLAY_TYPE_8_4_INCH = "8.4";
    public static final String DISPLAY_TYPE_10_25_INCH = "10.25";
    public static final String DISPLAY_TYPE_10_1_INCH_PORT = "10.1port";
    public static final String DISPLAY_TYPE_10_1_INCH_LAND = "10.1land";
    public static final String ACTION_PLAY_REJECTION_TONE = "APPDRAWER_SERVICE_ACTION_PLAY_REJECTION_TONE";
    public static final String ACTION_CLICK_ON_OTA_DISABLED = "APPDRAWER_SERVICE_OTA_CLICK";
    public static final String ACTION_CLICK_ON_APP_MANAGER_DISABLED = "APPDRAWER_SERVICE_APP_MANAGER_CLICK";

    @Retention(RetentionPolicy.SOURCE)
    @StringDef({DISPLAY_TYPE_UNDEFINED, DISPLAY_TYPE_7_INCH, DISPLAY_TYPE_8_4_INCH,
            DISPLAY_TYPE_10_25_INCH, DISPLAY_TYPE_10_1_INCH_PORT, DISPLAY_TYPE_10_1_INCH_LAND})
    public @interface DisplayType {
    }

    public static final String SORT_A_TO_Z = "SORT_A_TO_Z";
    public static final String SORT_Z_TO_A = "SORT_Z_TO_A";
    public static final String NOT_SORTED = "UNDEFINED";
    public static final String SORT_TYPE = "SORT_TYPE";

    public static final Locale DEFAULT_LOCALE = Locale.ENGLISH;

    //from support
    public static final String EXTRA_SELECT_ROOT_SETTINGS_TAB = "extra_select_trip_or_settings_shortcut";
    public static final String NOTIFICATION_CENTER_ACTION =
            "com.android.systemui.service.statusbar.notification.NOTIFICATION_CENTER_ACTIVITY";
    public static final String MEDIA_SOURCE_APP_ACTION = "com.mitsubishielectric.ahu.app.media.LOAD_SOURCE";
    public static final String MEDIA_SOURCE_DATA_KEY = "MEDIA_SOURCE_DATA";
    public static final String AUDIO_SETTINGS_DATA_KEY = "extra_select_media_settings";
    public static final String DEVICE_MANAGER_DATA_KEY = "BUNDLE_TAB_POSITION";
    public static final String MEDIA_SOURCE_CP_ACTION = "com.mitsubishielectric.ahu.appservice.mediaservice.appDrawerSourceSwitch";

    // PHONE APP
    public static final String DEVICE_MANAGER_BUNDLE_KEY = "EXTRA_APPS_DEVICEMANAGER";
    public static final String DEVICE_MANAGER_SHORTCUT_BUNDLE_KEY = "EXTRA_HOME_SHORTCUT_DEVICEMANAGER";
    public static final String PHONE_BUNDLE_KEY = "EXTRA_APPS_PHONE";
    public static final String PHONE_SHORTCUT_BUNDLE_KEY = "EXTRA_HOME_SHORTCUT_PHONE";
    public static final String DEVICE_MANAGER_BOOTSTRAP_INTENT = "com.mitsubishielectric.ahu.appdrawer.DEVICE_MANAGER_BOOTSTRAP_INTENT";
    public static final String PHONE_ACTION = "com.mitsubishielectric.ahu.app.phone";
    public static final String PHONE_PERMISSION = "com.mitsubishielectric.ahu.appservice.phone.ACCESS_PHONE_BROADCAST";

    //EV
    public static final String EXTRA_BATTERY_LAUNCH_KEY = "extra_select_trip_or_settings_shortcut";
    public static final String PACKAGE_BATTERY_VEHICLE = "com.fca.uconnect.batteryvehicle.EVElectricEMEA";
    public static final int EXTRA_BATTERY_LAUNCH_VALUE = 15;

    //CAMERA
    public static final String EXTRA_CAMERA_LAUNCH_MODE = "EXTRA_CAMERA_LAUNCH_MODE";
    public static final String ACTION_APP_DRAWER_CAMERA_SELECT =
            "com.mitsubishielectric.ahu.appservice.normalrvcappservice.action.APP_DRAWER_CAMERA_SELECT";
    public static final String CAMERA_TYPE_BUNDLE_KEY = "NCS_CAMERA_DATA";
    public static final int CAMERA_TYPE_BUNDLE_VALUE = 4;

    //Projection
    public static final String SMART_PROJECTION_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.showprojection";
    public static final String ANDROID_AUTO_TOUCH_APP_DRAWER = "com.mitsubishielectric.ahu.appservice.showprojection.TOUCH_AA_APPDRAWER_ICON_ACTION";
    public static final String ANDROID_AUTO_TOUCH_LAUNCHER = "com.mitsubishielectric.ahu.appservice.showprojection.TOUCH_AA_SHORTCUT_ICON_ACTION";
    public static final String CAR_PLAY_TOUCH_LAUNCHER = "com.mitsubishielectric.ahu.appservice.showprojection.TOUCH_CP_SHORTCUT_ICON_ACTION";

    public static final String CAR_PLAY_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.showprojection";
    public static final String CAR_PLAY_BOOTSTRAP_INTENT = "com.mitsubishielectric.ahu.appdrawer.CAR_PLAY_BOOTSTRAP_INTENT";
    public static final String CAR_PLAY_ICON_TOUCH_ACTION = "com.mitsubishielectric.ahu.appservice.smartprojection.showprojection.TOUCH_CP_ICON_ACTION";
    public static final String CAR_LIFE_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.launchcarlife";
    public static final String CAR_LIFE_ICON_TOUCH_ACTION = "com.mitsubishielectric.ahu.appservice.showprojection.TOUCH_CL_ICON_ACTION";

    public static final int REAR_VIEW_CAMERA_ANALOGUE = 1;
    public static final int REAR_VIEW_CAMERA_DIGITAL = 2;
    public static final int SURROUND_VIEW_CAMERA = 3;
    public static final int FORWARD_FACING_CAMERA = 4;
    public static final int CARGO_CAMERA = 5;
    public static final int AUX_CAMERA_1 = 6;
    public static final int AUX_CAMERA_2 = 7;
    public static final int TRG = 15;
    public static final int TRAILER_SURROUND_CAM = 10;

    public static final boolean DEBUG = false;

    //MEDIA
    public static final int MEDIA_SOURCE_RADIO_AM_ID = 0;
    public static final int MEDIA_SOURCE_RADIO_FM_ID = 1;
    public static final int MEDIA_SOURCE_USB1_ID = 2;
    public static final int MEDIA_SOURCE_USB2_ID = 3;
    public static final int MEDIA_SOURCE_BLUETOOTH_ID = 4;
    public static final int MEDIA_SOURCE_AUX_ID = 5;
    public static final int MEDIA_SOURCE_DAB_ID = 1003;
    public static final int MEDIA_SOURCE_SIRIUS_ID = 6;
    public static final int MEDIA_SOURCE_CP_PROJECTION = 7;
    public static final int MEDIA_SOURCE_AA_PROJECTION = 8;
    public static final int AUDIO_SETTINGS_ID = 3;
    public static final int DEVICE_MANAGER_TAB_POSITION = 3;

    public static final int VEHICLE_SETTINGS_TAB_NUMBER = 3;
    public static final int VEHICLE_TRIP_TAB_NUMBER = 4;
    public static final int VEHICLE_CONTROLS_TAB_NUMBER = 8;

    public static final int UNDEFINE = -1;

    public static final String ECALL_BUTTON_VARIANT_KEY = "PROXI_ECALL_BUTTON_VARIANT";
    public static final String PNET_ECALL_BUTTON_VARIANT_KEY = "PNET_PROXI_ECALL_BUTTON_VARIANT";
    public static final String ERROR_CODE_KEY = "error_code";
    public static final String APP_DRAWER_RESET_TAB = "APP_DRAWER_RESET_TAB";

    public static final String INTENT_EXTRA_APP_DRAWER_SERVICE_CALL = "INTENT_EXTRA_APP_DRAWER_SERVICE_CALL";

    public static final String APP_DRAWER_CONTENT_COMFORT_NAME = "app_drawer_content_comfort_name";
    public static final String APP_DRAWER_CONTENT_VEHICLE_NAME = "app_drawer_content_vehicle_name";
    public static final String APP_DRAWER_CONTENT_AUX_CAMERA_1_NAME = "app_drawer_content_aux_camera_1_name";
    public static final String APP_DRAWER_CONTENT_AUX_CAMERA_1_SHORT_NAME = "app_drawer_content_aux_camera_1_short_name";
    public static final String APP_DRAWER_CONTENT_DRIVER_HEATED_SEAT_NAME =
            "cf_text_driver_heated_seat";
    public static final String APP_DRAWER_CONTENT_DRIVER_HEATED_SEAT_SHORT_NAME =
            "app_drawer_content_driver_heated_seat_short_name";
    public static final String APP_DRAWER_CONTENT_DRIVER_VENTED_SEAT_NAME =
            "cf_text_driver_vented_seat";
    public static final String APP_DRAWER_CONTENT_DRIVER_VENTED_SEAT_SHORT_NAME =
            "app_drawer_content_driver_vented_seat_short_name";
    public static final String APP_DRAWER_CONTENT_PSGR_HEAT_NAME = "cf_text_passenger_heated_seat";
    public static final String APP_DRAWER_CONTENT_PSGR_HEAT_SHORT_NAME =
            "app_drawer_content_psgr_heat_short_name";
    public static final String APP_DRAWER_CONTENT_PSGR_VENT_NAME = "cf_text_passenger_vented_seat";
    public static final String APP_DRAWER_CONTENT_PSGR_VENT_SHORT_NAME =
            "app_drawer_content_psgr_vent_short_name";

    /**
     *  This Uri is used for writing and reading to the Personal Account.
     * Used in class:
     * {@link com.mitsubishielectric.ahu.appdrawer.data.ApplicationRepositoryImpl},
     * {@link com.mitsubishielectric.ahu.appdrawer.data.ShortcutRepository},
     * {@link com.mitsubishielectric.ahu.appdrawer.controllers.SortController}
     */
    public static final Uri APP_DRAWER_URI = Uri.parse("content://" + PersonalAccountListenerConstants
            .PA_PROVIDER_NAME + "/" + PersonalAccountListenerConstants.PATH_APP_DRAWER);
    public static final String TBM_FOTA_GREY_OUT_CLICK_ACTION
            = "com.mitsubishielectric.ahu.app.appdrawer.TBM_FOTA_DISABLED_ITEM_CLICK";
    public static final String HU_FOTA_ACTION
            = "com.mitsubishielectric.ahu.app.systemui.HU_FOTA_DISABLED_ITEM_CLICK";
    public static final String ROV_FOTA_ACTION
            = "com.mitsubishielectric.ahu.app.systemui.ROV_FOTA_DISABLED_ITEM_CLICK";

    /**
     * Projection Profile types
     */
    @Retention(RetentionPolicy.SOURCE)
    @StringDef({ProjectionLaunchAction.CP_SHORTCUT,
            ProjectionLaunchAction.AA_SHORTCUT,
            ProjectionLaunchAction.AA_APPDRAWER})
    public @interface ProjectionLaunchAction {
        String CP_SHORTCUT = "CP_SHORTCUT_ICON";
        String AA_SHORTCUT = "AA_SHORTCUT_ICON";
        String AA_APPDRAWER = "AA_APPDRAWER_ICON";
    }

    /**
     *  Manifest's data
     */
    public static final String METADATA_CATEGORIES_KEY = "Category";
    public static final String METADATA_CATEGORIES_SEPARATOR = ",";
    public static final String METADATA_IS_FAVORITE_KEY = "IsFavorite";
    public static final String METADATA_IS_FAVORITE_KEY2 = "IsPrePopulatedFavorite";
    public static final String CATEGORY_OTHER = "app_drawer_content_other_name";


    public static final String PACKAGE_SETTINGS = "com.mitsubishielectric.ahu.app.appdrawer.stub.content_settings";
    public static final String PACKAGE_TRIP = "com.mitsubishielectric.ahu.app.appdrawer.stub.trip";
    public static final String PACKAGE_VEHICLE_CONTROLS = "com.mitsubishielectric.ahu.app.appdrawer.stub.vehicle_controls";
    public static final String PACKAGE_NOTIFICATION_CENTER = "com.mitsubishielectric.ahu.app.appdrawer.stub.stored_notifications";
    public static final String PACKAGE_DEVICE_MANAGER = "com.mitsubishielectric.ahu.app.appdrawer.stub.device_manager";
    public static final String PACKAGE_AM_RADIO = "com.mitsubishielectric.ahu.app.appdrawer.stub.am_radio";
    public static final String PACKAGE_FM_RADIO = "com.mitsubishielectric.ahu.app.appdrawer.stub.fm_radio";
    public static final String PACKAGE_BLUETOOTH = "com.mitsubishielectric.ahu.app.appdrawer.stub.bluetooth";
    public static final String PACKAGE_USB_1 = "com.mitsubishielectric.ahu.app.appdrawer.stub.usb_1";
    public static final String PACKAGE_USB_2 = "com.mitsubishielectric.ahu.app.appdrawer.stub.usb_2";
    public static final String PACKAGE_AUX = "com.mitsubishielectric.ahu.app.appdrawer.stub.auxilary_cable";
    public static final String PACKAGE_DAB = "com.mitsubishielectric.ahu.app.appdrawer.stub.dab";
    public static final String PACKAGE_SIRIUS = "com.mitsubishielectric.ahu.app.appdrawer.stub.sirius";
    public static final String PACKAGE_AUDIO_SETTINGS = "com.mitsubishielectric.ahu.app.appdrawer.stub.audio_settings";
    public static final String PACKAGE_PHONE = "com.mitsubishielectric.ahu.app.phone";
    public static final String PACKAGE_CAMERA_BACKUPCAM = "com.mitsubishielectric.ahu.app.appdrawer.stub.backup_cam";
    public static final String PACKAGE_CAMERA_SURROUND = "com.mitsubishielectric.ahu.app.appdrawer.stub.surround_camera";
    public static final String PACKAGE_CAMERA_FORWARD = "com.mitsubishielectric.ahu.app.appdrawer.stub.forward_cam";
    public static final String PACKAGE_CAMERA_AUX_1 = "com.mitsubishielectric.ahu.app.appdrawer.stub.aux_camera_1";
    public static final String PACKAGE_CAMERA_AUX_2 = "com.mitsubishielectric.ahu.app.appdrawer.stub.aux_camera_2";
    public static final String PACKAGE_CAMERA_CARGO = "com.mitsubishielectric.ahu.app.appdrawer.stub.cargo_cam";
    public static final String PACKAGE_CAMERA_TRAILER_SURROUND = "com.mitsubishielectric.ahu.app.appdrawer.stub.trailer_surround_camera";
    public static final String PACKAGE_CAMERA_TRG = "com.mitsubishielectric.ahu.app.appdrawer.stub.trg_camera";
    public static final String PACKAGE_ANDROID_AUTO = "com.mitsubishielectric.ahu.app.appdrawer.stub.android_auto";
    public static final String PACKAGE_APPLE_CARPLAY = "com.mitsubishielectric.ahu.app.appdrawer.stub.apple_carplay";
    public static final String PACKAGE_TIRE_FILL_ALERT = "com.mitsubishielectric.ahu.app.appdrawer.stub.select_tire_fill_alert";
    public static final String PACKAGE_VEHICLE = "com.mitsubishielectric.ahu.app.vehicle";
    public static final String PACKAGE_SCREEN_OFF = "com.mitsubishielectric.ahu.app.appdrawer.stub.screenoff";
    public static final String PACKAGE_VEHICLE_CAMERAS = "com.mitsubishielectric.ahu.app.appdrawer.stub.vehicle_cameras";
    public static final String VEHICLE_CAMERAS_EXTRA = "_extra_select_cameara_app_tab_";
    public static final String SCREEN_OFF_ACTION = PACKAGE_SCREEN_OFF+".ACTION_SCREEN_OFF";
    public static final String BUNDLE_PROJECTION_PROFILE_TYPE = "BUNDLE_PROJECTION_PROFILE_TYPE";
    public static final String PACKAGE_AA_MEDIA = "com.mitsubishielectric.ahu.app.appdrawer.stub.android_auto_media";
    public static final String PACKAGE_CP_MEDIA = "com.mitsubishielectric.ahu.app.appdrawer.stub.apple_carplay_media";
    public static final String PACKAGE_APP_DRAWER = "com.mitsubishielectric.ahu.appdrawer";
    public static final String PACKAGE_LAUNCHER = "com.mitsubishielectric.ahu.launcher";
    public static final String PACKAGE_CAMERA = "com.mitsubishielectric.ahu.app.normalrvc";
    public static final String HU_VP_PACKAGE_NAME = "com.fca.uconnect.huvideoplayer";
}
