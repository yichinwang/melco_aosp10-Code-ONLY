/**
 * @file UserProfileKindType.java
 * @brief UserProfileKindType contains all the setting kind related to user profile.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Abhilash
 */

package com.mitsubishielectric.ahu.app.vehicle.common.components;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief UserProfileKindType contains all the setting kind related to user profile.
 */
public class UserProfileKindType {

    /**
     * Default Constructor
     */
    public UserProfileKindType() {
        //Default Constructor

    }

    /**
     * @breif This method provide status of kind, belongs to user profile setting.
     * @param kind : Kind Constant Type.
     * @return boolean : Is user profile setting Kind status.
     */
    public boolean showSettingSavedSystemSettingKind(int kind) {
        TraceLog.entryLog();
        boolean isSystemSetting;
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.DISPLAY_MODE:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME:
            case VsmServiceInterfaceConstants.Kind.THEME_MODE:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS:
            case VsmServiceInterfaceConstants.Kind.SHOW_MAIN_CATEGORY_BAR_LABELS:
            case VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER:
            case VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_NAV_TURN_BY_TURN:
            case VsmServiceInterfaceConstants.Kind.READY_TO_DRIVE_POP_UP:
            case VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24:
            case VsmServiceInterfaceConstants.Kind.TIME_CONVERSION:
            case VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP:
            case VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND :
            case VsmServiceInterfaceConstants.Kind.BALANCE_FADE:
            case VsmServiceInterfaceConstants.Kind.EQUALIZER:
            case VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME:
            case VsmServiceInterfaceConstants.Kind.SURROUND_SOUND:
            case VsmServiceInterfaceConstants.Kind.LOUDNESS:
            case VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET:
            case VsmServiceInterfaceConstants.Kind.AUTO_PLAY:
            case VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT:
            case VsmServiceInterfaceConstants.Kind.EQUALIZER_BASS:
            case VsmServiceInterfaceConstants.Kind.EQUALIZER_MIDDLE:
            case VsmServiceInterfaceConstants.Kind.EQUALIZER_TERBLE:
            case VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE:
            case VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE:
            case VsmServiceInterfaceConstants.Kind.VOLUME_MEDIA:
            case VsmServiceInterfaceConstants.Kind.VOLUME_NAVIGATION:
            case VsmServiceInterfaceConstants.Kind.VOLUME_PHONE:
            case VsmServiceInterfaceConstants.Kind.VOLUME_VOICE:
            case VsmServiceInterfaceConstants.Kind.VOLUME_RINGTONE:
            case VsmServiceInterfaceConstants.Kind.LANGUAGE:
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO:
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR:
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS:
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS:
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_NEW_TEXT_MSG_POPUP:
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE:
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_NAVIGATION_POPUP:
            case VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR:
            case VsmServiceInterfaceConstants.Kind.SHOW:
            case VsmServiceInterfaceConstants.Kind.GENERAL:
            case VsmServiceInterfaceConstants.Kind.ROUTING:
            case VsmServiceInterfaceConstants.Kind.SOUND:
            case VsmServiceInterfaceConstants.Kind.MAPVIEW:
                isSystemSetting = true;
                break;

            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY:
                isSystemSetting = new Util().isPnetArchitecture();
                break;

            default:
                isSystemSetting = false;
                break;
        }
        TraceLog.exitLog();
        return isSystemSetting;
    }

    /**
     * @breif This method provide status of kind, belongs to user profile setting.
     * @param kind : Kind Constant Type.
     * @return boolean : Is user profile setting Kind status.
     */
    public boolean showSettingSavedVsmKind(int kind) {
        TraceLog.entryLog();
        boolean isSystemSetting;
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION:
            case VsmServiceInterfaceConstants.Kind.UNIT_SET:
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY:

                isSystemSetting = true;
                break;

            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY:
                isSystemSetting = !new Util().isPnetArchitecture();
                break;

            default:
                isSystemSetting = false;
                break;
        }
        TraceLog.exitLog();
        return isSystemSetting;
    }
}
