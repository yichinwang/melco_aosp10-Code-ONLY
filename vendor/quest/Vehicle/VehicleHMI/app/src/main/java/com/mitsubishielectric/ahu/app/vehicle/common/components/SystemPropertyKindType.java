/**
 * @file SystemPropertyKindType.java
 * @brief SystemPropertyKindType contains all the setting kind and the setting value is accessed from
 *        VSM Service or SystemSettingService
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.common.components;

import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief SystemPropertyKindType contains all the setting kind and the setting value is accessed from
 *        VSM Service or SystemSettingService
 */
public class SystemPropertyKindType {

    /**
     * Default Constructor
     */
    public SystemPropertyKindType() {
        //Default Constructor

    }

    /**
     * @breif This method provide status of kind, belongs to SystemSettingService.
     * @param kind : Kind Constant Type.
     * @return boolean : Is SystemSettingService Kind status.
     */
    public boolean isSystemSettingKind(int kind) {
        TraceLog.entryLog();
        boolean isSystemSetting;
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.LANGUAGE :
            case VsmServiceInterfaceConstants.Kind.LANGUAGE_SET :
            case VsmServiceInterfaceConstants.Kind.DISPLAY_MODE :
            case VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON :
            case VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF :
            case VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME :
            case SysInterfaceConstant.Kind.THEME_MODE :
            case VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP :
            case VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND :
            case VsmServiceInterfaceConstants.Kind.SHOW_MAIN_CATEGORY_BAR_LABELS :
            case VsmServiceInterfaceConstants.Kind.SYSTEM_TEXT_SIZE :
            case VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER :
            case VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER :
            case VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION :
            case VsmServiceInterfaceConstants.Kind.DISPLAY_NAV_TURN_BY_TURN :
            case VsmServiceInterfaceConstants.Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS :
            case VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS :
            case VsmServiceInterfaceConstants.Kind.SET_TIME_HOURS :
            case VsmServiceInterfaceConstants.Kind.SET_TIME_MINUTES :
            case VsmServiceInterfaceConstants.Kind.SHOW_TIME_IN_STATUS_BAR :
            case VsmServiceInterfaceConstants.Kind.SET_DATE_DAY :
            case VsmServiceInterfaceConstants.Kind.SET_DATE_MONTH :
            case VsmServiceInterfaceConstants.Kind.SET_DATE_YEAR :
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO :
            case VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR :
            case VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS :
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE :
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE :
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME :
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME :
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE :
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND :
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME :
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME :
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_PIN_STATUS_OK :
            case VsmServiceInterfaceConstants.Kind.DO_NOT_DISTURB_ALL :
            case VsmServiceInterfaceConstants.Kind.DO_NOT_DISTURB_MODE :
            case VsmServiceInterfaceConstants.Kind.ENABLE_TWO_ACTIVE_PHONES :
            case VsmServiceInterfaceConstants.Kind.PHONE_POPUPS_DISPLAYED_IN_CLUSTER :
            case VsmServiceInterfaceConstants.Kind.BALANCE_FADE :
            case VsmServiceInterfaceConstants.Kind.EQUALIZER :
            case VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME :
            case VsmServiceInterfaceConstants.Kind.SURROUND_SOUND :
            case VsmServiceInterfaceConstants.Kind.LOUDNESS :
            case VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET :
            case VsmServiceInterfaceConstants.Kind.AUTO_PLAY :
            case VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT :
            case VsmServiceInterfaceConstants.Kind.EQUALIZER_BASS :
            case VsmServiceInterfaceConstants.Kind.EQUALIZER_MIDDLE :
            case VsmServiceInterfaceConstants.Kind.EQUALIZER_TERBLE :
            case VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE :
            case VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE :
            case VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE_AXIS_POINT :
            case VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE_AXIS_POINT :
            case VsmServiceInterfaceConstants.Kind.PROXI_AUX_AVAILABILITY :
            case VsmServiceInterfaceConstants.Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER :
            case VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION :
            case VsmServiceInterfaceConstants.Kind.RESET_MODEM_RESET :
            case VsmServiceInterfaceConstants.Kind.RESET_CLEAR_PERSONAL_DATA_USER_ACTION :
            case VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS :
            case VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION :
            case VsmServiceInterfaceConstants.Kind.RESET_WIFI_PASSWORD_PROJECTION :
            case VsmServiceInterfaceConstants.Kind.RESET_FACTORY_RESET :
            case VsmServiceInterfaceConstants.Kind.SOFTWARE_DOWNLOADS_OVER_WIFI :
            case VsmServiceInterfaceConstants.Kind.CHECK_FOR_SOFTWARE_UPDATES :
            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_DELAY :
            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES :
            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES :
            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES :
            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_REAR_DOOR :
            case SysInterfaceConstant.Kind.DAY_NIGHT_STATUS :
            case SysInterfaceConstant.Kind.FORMAT_12_24 :
            case SysInterfaceConstant.Kind.TIME_CONVERSION :
            case VsmServiceInterfaceConstants.Kind.VOLUME_MEDIA :
            case VsmServiceInterfaceConstants.Kind.VOLUME_NAVIGATION :
            case VsmServiceInterfaceConstants.Kind.VOLUME_PHONE :
            case VsmServiceInterfaceConstants.Kind.VOLUME_VOICE :
            case VsmServiceInterfaceConstants.Kind.VOLUME_RINGTONE:
            case VsmServiceInterfaceConstants.Kind.DEVICE_MAMAGER :
            case VsmServiceInterfaceConstants.Kind.SCREEN_ON_OFF:
            case VsmServiceInterfaceConstants.Kind.THREE_WAY_CALL_STATUS:

            case SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_REQ:
            case SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_REQ:
            case SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_REQ:
            case SysInterfaceConstant.Kind.RADIO_REGIONAL_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_ALARM_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_REQ:
            case SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES:
            case SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES:
            case SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES:
            case SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES:
            case SysInterfaceConstant.Kind.RADIO_REGIONAL_RES:
            case SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_RES:
            case SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES:
            case SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES:
            case SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES:
            case SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES:
            case SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES:
            case SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES:
            case SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES:
            case SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES:
            case SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES:
            case SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES:
            case SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES:
            case SysInterfaceConstant.Kind.TRAILER_LENGTH:
            case SysInterfaceConstant.Kind.TRAILER_TYPE:
            case SysInterfaceConstant.Kind.TRAILER_WIDTH:
            case SysInterfaceConstant.Kind.TRAILER_CAMERA_HEIGHT:
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR:
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_SOUND:
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS:
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS:
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_NEW_TEXT_MSG_POPUP:
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE:
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_NAVIGATION_POPUP:
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_TOUCH_KEY_SCREEN_EVENT:
            case VsmServiceInterfaceConstants.Kind.SYSTEM_ENCRYPTION_AND_CREDENTIALS :
            case VsmServiceInterfaceConstants.Kind.SYSTEM_OPENING_LINKS :
            case VsmServiceInterfaceConstants.Kind.SYSTEM_VERSION_INFO :
            case VsmServiceInterfaceConstants.Kind.SYSTEM_LICENSE_INFO :
            case VsmServiceInterfaceConstants.Kind.SYSTEM_FCC_ID :
            case VsmServiceInterfaceConstants.Kind.ENCRYPT_IMPORT_CREDENTIALS :
            case VsmServiceInterfaceConstants.Kind.ENCRYPT_VIEW_MODIFY_CREDENTIALS :
            case VsmServiceInterfaceConstants.Kind.ENCRYPT_STORAGE_TYPE :
            case VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS :
            case VsmServiceInterfaceConstants.Kind.ENCRYPT_ENCRYPT_DEVICE :
            case VsmServiceInterfaceConstants.Kind.VERSION_BUILD_NUMBER :
            case VsmServiceInterfaceConstants.Kind.VERSION_ANDROID_VERSION :
            case VsmServiceInterfaceConstants.Kind.VERSION_SECURITY_PATCH_LEVEL :
            case VsmServiceInterfaceConstants.Kind.VERSION_KERNEL_VERSION :
            case VsmServiceInterfaceConstants.Kind.VERSION_DEVICE_MODEL :
            case VsmServiceInterfaceConstants.Kind.LICENSE_INFO_SYSTEM_WEBVIEW_LICENSES :
            case VsmServiceInterfaceConstants.Kind.OPENING_LINKS_INSTANT_APPS :
            case VsmServiceInterfaceConstants.Kind.OPENING_LINKS_INSTALLED_APPS :
            case VsmServiceInterfaceConstants.Kind.DEVELOPER_OPTIONS :
            case VsmServiceInterfaceConstants.Kind.GEOLOCATION :
            case SysInterfaceConstant.Kind.SIRIUS_XM_ACCOUNT_PROFILE_SETTINGS :
            case SysInterfaceConstant.Kind.SIRIUS_XM_SETTINGS :
            case VsmServiceInterfaceConstants.Kind.PROXIMITY_WU :
            case VsmServiceInterfaceConstants.Kind.NAVIGATION :
            case VsmServiceInterfaceConstants.Kind.SHOW :
            case VsmServiceInterfaceConstants.Kind.GENERAL :
            case VsmServiceInterfaceConstants.Kind.ROUTING :
            case VsmServiceInterfaceConstants.Kind.SOUND :
            case VsmServiceInterfaceConstants.Kind.MAPVIEW :
            case VsmServiceInterfaceConstants.Kind.SETTING_ECALL_STATUS :
            case VsmServiceInterfaceConstants.Kind.SETTING_ECALL_NOT_AVAILABLE_POPUP :
            case VsmServiceInterfaceConstants.Kind.VALET_MODE :
            case VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY :
            case VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID :
            case VsmServiceInterfaceConstants.Kind.SVC_DELAY :
            case VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES :
            case VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES :
            case VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL :
            case VsmServiceInterfaceConstants.Kind.TRAILER_SURROUND_CAMERA :
            case VsmServiceInterfaceConstants.Kind.TBM_GPS_FAIL_STATUS:
            case VsmServiceInterfaceConstants.Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF:
            case VsmServiceInterfaceConstants.Kind.SHOW_TIME_DURING_SCREEN_OFF:
            case VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_DYNAMIC_CENTERLINE:
            case VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_GUIDEANCELINE:
            case VsmServiceInterfaceConstants.Kind.SURROUND_SOUND_AVAILABILITY:
            case VsmServiceInterfaceConstants.Kind.RADIO_DAB_SLIDESHOW_REQ:
            case VsmServiceInterfaceConstants.Kind.RADIO_DAB_SLIDESHOW_RES:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME:
                isSystemSetting = true;
                break;

            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY:
                isSystemSetting = new Util().isPnetArchitecture();
                break;

            default:
                isSystemSetting = false;
                break;
        }

        if (kind >= SysInterfaceConstant.TRUSTED_CREDENTIAL_START_INDEX) {
            isSystemSetting = true;
        }

        TraceLog.exitLog();
        return isSystemSetting;
    }

    /**
     * @breif This method provide status of Main Setting kind, belongs to SysteSettingService.
     * @param kind : Kind Constant Type.
     * @return boolean : Is SystemSettingService Kind status.
     */
    public boolean isSystemMainSettingKind(int kind) {
        TraceLog.entryLog();
        boolean isSystemSetting;
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.LANGUAGE :
            case VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE :
            case VsmServiceInterfaceConstants.Kind.CLOCK_SETTINGS :
            case VsmServiceInterfaceConstants.Kind.RESET :
            case VsmServiceInterfaceConstants.Kind.SOFTWARE_UPDATES :
            case VsmServiceInterfaceConstants.Kind.PHONE_BLUETOOTH :
            case VsmServiceInterfaceConstants.Kind.AUDIO :
            case VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME :
            case VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24 :
            case VsmServiceInterfaceConstants.Kind.SET_DATE :
            case VsmServiceInterfaceConstants.Kind.GEOLOCATION :
            case VsmServiceInterfaceConstants.Kind.CAMERA :
            case VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT :
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION :
            case VsmServiceInterfaceConstants.Kind.SIRIUS_XM_SETTINGS :
            case SysInterfaceConstant.Kind.RADIO_SET_UP :
            case SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES :
            case VsmServiceInterfaceConstants.Kind.SYSTEM_INFORMATION :
            case VsmServiceInterfaceConstants.Kind.SYSTEM_ENCRYPTION_AND_CREDENTIALS :
            case VsmServiceInterfaceConstants.Kind.SYSTEM_VERSION_INFO :
            case VsmServiceInterfaceConstants.Kind.SYSTEM_OPENING_LINKS :
            case VsmServiceInterfaceConstants.Kind.SYSTEM_LICENSE_INFO :
            case VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS :
            case VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM :
            case VsmServiceInterfaceConstants.Kind.ENCRYPT_VIEW_MODIFY_CREDENTIALS :
            case VsmServiceInterfaceConstants.Kind.DEVELOPER_OPTIONS :
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME:
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME:
            case VsmServiceInterfaceConstants.Kind.TRAILER_REVERSE_GUIDANCE:
            case VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND :
            case VsmServiceInterfaceConstants.Kind.NAVIGATION:
                isSystemSetting = true;
                break;
            default:
                isSystemSetting = false;
                break;
        }
        TraceLog.exitLog();
        return isSystemSetting;
    }
}
