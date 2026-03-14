/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import java.util.Arrays;

/**
 * This class is responsible for store internal tbm popup constants
 */
public final class TbmPopupConstants {

    public static final String ICON_DISABLED_BROADCAST_ACTION =
            "com.mitsubishielectric.ahu.app.appdrawer.SOS_CALL_DISABLED_ITEM_CLICK";

    static final String TBM_POPUP_INTENT_ACTION_EXTRA = "tbmPopupSequenceNumber";
    static final String TBM_POPUP_INTENT_ACTION_SOS_FAIL_STS_POPUP =
            "closeIntentTbmPopupSosFail";
    static final String TBM_POPUP_INTENT_BUB_MAINTENANCE_FAIL_STS_POPUP =
            "closeIntentTbmBubMaintenanceFail";
    static final String TBM_POPUP_INTENT_BUB_DOWN_FAIL_STS_POPUP =
            "closeIntentTbmBubDownFail";
    static final String TBM_POPUP_INTENT_WIFI_FAIL_STS_POPUP =
            "closeIntentTbmWifiFail";
    static final String TBM_POPUP_INTENT_GPS_FAIL_STS_POPUP =
            "closeIntentTbmGpsFail";
    static final String TBM_POPUP_INTENT_SYSTEM_FAIL_STS_POPUP =
            "closeIntentTbmSystemFail";
    static final String TBM_POPUP_INTENT_CLOSE_FEATURE_NOT_AVAILABLE =
            "closeIntentTbmFeatureNotAvailable";
    static final String TBM_POPUP_LEGISLATIVE_CALL_START =
            "closeIntentLegislativeCallStart";
    static final String ICON_DISABLED_EXTRA_KEY = "enableCodeKey";
    static final String TBM_STATUS_BAR_POPUP_ACTION = "openCallAppIntentTbmService";
    static final String CALL_APP_PACKAGE = "callAppPackage";
    static final String SOS_CALL_APP_PACKAGE_NAME = "com.fca.uconnect.sos";
    static final String ASSIST_CALL_APP_PACKAGE_NAME = "com.fca.uconnect.assist";
    static final String IVA_CALL_APP_PACKAGE_NAME = ASSIST_CALL_APP_PACKAGE_NAME;

    static final String EMERGENCY_CALL = "phone_emergency_call";
    static final String EMERGENCY_CALL_SOS = "phone_sos_emergency_call";
    static final String EMERGENCY_CALL_SOS_SEC_TXT = "phone_sos_emergency_call_second_text";
    static final String EMERGENCY_ASSIST_CALL = "phone_assist_call";
    static final String EMERGENCY_CALL_ASSIST = "phone_assist_emergency_call";
    static final String EMERGENCY_CALL_ASSIST_SEC_TXT = "phone_assist_emergency_call_second_text";
    static final String EMERGENCY_CALL_HELP = "phone_help_emergency_call";
    static final String EMERGENCY_CALL_HELP_SEC_TXT = "phone_help_emergency_call_second_text";
    static final String PHONE_BUTTON_OK = "phone_second_phone_button_ok";
    static final String ASSIST_CALL_ENDED = "phone_assist_call_ended";
    static final String LEGISLATIVE_CALL_START_SOS = "tbm_legislative_sos";
    static final String LEGISLATIVE_CALL_START_HELP = "tbm_legislative_help";

    static final String STRING_TYPE_IDENTIFIER = "string";
    static final String HMI_COMMON_RESOURCES_PACKAGE = "hmi.common.resources";
    static final String EMPTY_STRING = "";

    static final String SOS_FAIL_TITLE = "emergency_call_error_popup_title";
    static final String SOS_FAIL_TEXT_1 = "tbm_sos_call_popup";
    static final String SOS_FAIL_TEXT_2 = "tbm_error_visit_dealer";
    static final String SYSTEM_FAIL_TITLE = "tbm_fota_update_error_popup_title";
    static final String SYSTEM_FAIL_TEXT_1 = "tbm_fota_update_error_popup_first_description";
    static final String SYSTEM_FAIL_TEXT_2 = "tbm_fota_update_error_popup_second_description";
    static final String BUB_DOWN_FAIL_TITLE = "tbm_system_fail_popup_title";
    static final String BUB_DOWN_FAIL_TEXT_1 = "tbm_bub_down_fail_popup";
    static final String BUB_DOWN_FAIL_TEXT_2 = "tbm_bub_fail_message";
    static final String BUB_MAINTENANCE_FAIL_TITLE = "tbm_system_fail_popup_title";
    static final String BUB_MAINTENANCE_FAIL_TEXT_1 = "tbm_bub_maintenance_fail_popup";
    static final String BUB_MAINTENANCE_FAIL_TEXT_2 = "tbm_bub_fail_message";
    static final String BUB_MAINTENANCE_FAIL_TEXT_3 = "tbm_error_visit_dealer";
    static final String GPS_FAIL_TITLE = "tbm_gps_fail_popup_title";
    static final String GPS_FAIL_TEXT_1 = "tbm_gps_fail_popup";
    static final String GPS_FAIL_TEXT_2 = "tbm_gps_fail_message";
    static final String GPS_FAIL_TEXT_3 = "tbm_error_visit_dealer";
    static final String WIFI_FAIL_TITLE = "tbm_wifi_fail_popup_title";
    static final String WIFI_FAIL_TEXT_1 = "tbm_wifi_fail_popup";
    static final String WIFI_FAIL_TEXT_2 = "tbm_fota_update_error_popup_second_description";

    static final int INVALID_LAYOUT_ID = 0;
    static final int INVALID_SEQUENCE_ID = -1;

    static final int DISPLAY_7_INCHES_WIDTH_DP = 855;
    static final int DISPLAY_7_INCHES_HEIGHT_DP = 481;
    static final int DISPLAY_8_4_INCHES_WIDTH_DP = 1077;
    static final int DISPLAY_8_4_INCHES_HEIGHT_DP = 596;
    static final int DISPLAY_10_1_INCHES_LAND_WIDTH_DP = 1371;
    static final int DISPLAY_10_1_INCHES_LAND_HEIGHT_DP = 637;
    static final int DISPLAY_10_1_INCHES_PORT_WIDTH_DP = 857;
    static final int DISPLAY_10_1_INCHES_PORT_HEIGHT_DP = 1174;
    static final int DISPLAY_10_25_INCHES_WIDTH_DP = 1379;
    static final int DISPLAY_10_25_INCHES_HEIGHT_DP = 504;

    static final int EMERGENCY_CALL_POPUP_DISPLAY_TIME = 5;

    static final int LEGISLATIVE_CALL_START_PRIO = 5;
    static final int LEGISLATIVE_CALL_START_DISPLAY_TIME = 10;

    // Constants below are used to show popups on HU restart in particular order.
    static final int POPUP_WEIGHT_SOS = 10;
    static final int POPUP_WEIGHT_SYSTEM = 9;
    static final int POPUP_WEIGHT_BUB = 7;
    static final int POPUP_WEIGHT_MINOR = 3;

    public enum IconState {

        ENABLED,
        DISABLED_BY_ECALL,
        DISABLED_BY_ACALL,
        UNKNOWN_STATE;

        public static IconState fromInt(int value) {
            return Arrays.stream(IconState.values())
                    .filter(s -> s.ordinal() == value)
                    .findFirst()
                    .orElse(UNKNOWN_STATE);
        }
    }

    private TbmPopupConstants() {
    }
}
