/**
 * @file RovFotaStringConstants.java
 * @brief This file contains the string constants used for FOTA hmi.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Krishnendhu
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.common;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief This class contains the string constants used for FOTA hmi
 */
public class RovFotaStringConstants {

    /**
     * @brief Default constructor of the class RovFotaStringConstants.
     */
    private RovFotaStringConstants() {
    }

    /**
     * Driver Distraction Judgment State constants will be added here.
     */
    @IntDef({JudgmentState.RESTRICTED,
            JudgmentState.NOT_RESTRICTED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface JudgmentState {
        int NOT_RESTRICTED = 0;
        int RESTRICTED = 1;
    }

    /**
     * Constant to denote all string resource for ROVFOTA Software Update
     */
    @StringDef({SoftwareUpdateRov.ROVFOTA_NEW_SOFTWARE_AND_FEATURE_AVAILABLE_TEXT,
            SoftwareUpdateRov.ROVFOTA_FOTA_DURING_THE_UPDATE_PROCESS_TEXT,
            SoftwareUpdateRov.ROVFOTA_UPDATE_AVAILABLE_ESTIMATED_TIME_TEXT,
            SoftwareUpdateRov.ROVFOTA_UPDATE_AVAILABLE_SECOND_DESCRIPTION_TEXT,
            SoftwareUpdateRov.ROVFOTA_UPDATE_AVAILABLE_THIRD_DESCRIPTION_TEXT,
            SoftwareUpdateRov.ROVFOTA_UPDATE_FAILED_TEXT,
            SoftwareUpdateRov.ROVFOTA_UPDATE_ERROR_MSG,
            SoftwareUpdateRov.ROVFOTA_UPDATE_REVERTED_TO_PREVIOUS_VERSION,
            SoftwareUpdateRov.ROVFOTA_SCHEDULE_UPDATE_MSG,
            SoftwareUpdateRov.ROVFOTA_UPDATE_CONNECTION_ERROR_FIRST_TEXT,
            SoftwareUpdateRov.ROVFOTA_UPDATE_CONNECTION_ERROR_SECOND_TEXT,
            SoftwareUpdateRov.ROVFOTA_BUTTON_UPDATE_NOW_TEX,
            SoftwareUpdateRov.ROVFOTA_BUTTON_WHATS_NEW_TEX,
            SoftwareUpdateRov.ROVFOTA_BUTTON_SCEDULE_UPDATE_TEX,
            SoftwareUpdateRov.ROVFOTA_SOFTWARE_UPDATE_TEXT,
            SoftwareUpdateRov.ROVFOTA_UPDATE_NOW_BUTTON_OK_TEXT,
            SoftwareUpdateRov.ROVFOTA_UPDATE_COMPLETE_MESSAGE_TEXT,
            SoftwareUpdateRov.ROVFOTA_UPDATE_SYSTEM_RESTART_TEXT,
            SoftwareUpdateRov.ROVFOTA_UPDATE_FUNCTION_NOT_AVAILABLE_TEXT,
            SoftwareUpdateRov.ROV_UPDATE_WHATS_NEW_HEADER_TEXT,
            SoftwareUpdateRov.POPUP_SOFTWARE_UPDATE_WIFI_TIME_PICKER_SET_TIME_TEXT,
            SoftwareUpdateRov.POPUP_SOFTWARE_UPDATE_WIFI_TIME_PICKER_SET_TIME_TITLE,
            SoftwareUpdateRov.SOFTWARE_UPDATE_USB_CANCEL_TEXT,
            SoftwareUpdateRov.SOFTWARE_UPDATE_USB_INSTALLING_TEXT,
            SoftwareUpdateRov.SOFTWARE_UPDATE_FAILED_CONTACT_DEALER,
            SoftwareUpdateRov.POPUP_SOFTWARE_UPDATE_INSTALL_PROGRESSS_TEXT,
            SoftwareUpdateRov.POPUP_SOFTWARE_UPDATE_WIFI_INSTALL_PROGRESS,
            SoftwareUpdateRov.POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_TITLE,
            SoftwareUpdateRov.POPUP_SOFTWARE_UPDATE_WIFI_CONFIRMATION_FIRST_DESCRIPTION_TEXT,
            SoftwareUpdateRov.POPUP_SOFTWARE_UPDATE_WIFI_CONFIRMATION_SECOND_DESCRIPTION_TEXT,
            SoftwareUpdateRov.POPUP_SOFTWARE_UPDATE_WIFI_OK_BUTTON_TEXT,
            SoftwareUpdateRov.POPUP_SOFTWARE_UPDATE_COMPLETION_MESSAGE_TEXT,
            SoftwareUpdateRov.ROV_FOTA_UPDATE_ASSIST_CALL_TEXT,
            SoftwareUpdateRov.POPUP_SOFTWARE_UPDATE_WIFI_TIME_PICKER_INTERNET_TEXT,
            SoftwareUpdateRov.POPUP_SOFTWARE_UPDATE_WIFI_TIME_PICKER_INTERNET_TEXT_LONG,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SoftwareUpdateRov {
        String ROVFOTA_NEW_SOFTWARE_AND_FEATURE_AVAILABLE_TEXT = "rov_fota_new_software_and_feature_available_txt";
        String ROVFOTA_FOTA_DURING_THE_UPDATE_PROCESS_TEXT = "rov_fota_during_the_update_process_txt";
        String ROVFOTA_UPDATE_AVAILABLE_ESTIMATED_TIME_TEXT = "rov_fota_update_available_estimated_time_txt";
        String ROVFOTA_UPDATE_AVAILABLE_SECOND_DESCRIPTION_TEXT = "rov_fota_update_available_second_description_txt";
        String ROVFOTA_UPDATE_AVAILABLE_THIRD_DESCRIPTION_TEXT = "rov_fota_upate_avalable_third_description_txt";
        String ROVFOTA_UPDATE_FAILED_TEXT = "rov_fota_update_failed_text";
        String ROVFOTA_UPDATE_ERROR_MSG = "rov_fota_update_error_msg";
        String ROVFOTA_UPDATE_REVERTED_TO_PREVIOUS_VERSION = "rov_fota_update_reverted_to_previous_version_txt";
        String ROVFOTA_SCHEDULE_UPDATE_MSG = "rov_fota_schedule_update_message";
        String ROVFOTA_UPDATE_CONNECTION_ERROR_FIRST_TEXT = "rov_fota_update_internet_connection_error_first_txt";
        String ROVFOTA_UPDATE_CONNECTION_ERROR_SECOND_TEXT = "rov_fota_update_internet_connection_error_second_txt";
        String ROVFOTA_BUTTON_UPDATE_NOW_TEX = "software_update_button_wifi_update_now_text";
        String ROVFOTA_BUTTON_WHATS_NEW_TEX = "rov_fota_update_whatsnew_text";
        String ROVFOTA_BUTTON_SCEDULE_UPDATE_TEX = "software_update_button_wifi_schedule_update_text";
        String ROVFOTA_SOFTWARE_UPDATE_TEXT = "software_update_textview_wifi_text";
        String ROVFOTA_UPDATE_NOW_BUTTON_OK_TEXT = "software_update_button_ok_text";
        String ROVFOTA_UPDATE_COMPLETE_MESSAGE_TEXT =
                "software_update_textview_wifi_complete_message_text";
        String ROVFOTA_UPDATE_SYSTEM_RESTART_TEXT =
                "software_update_textview_wifi_system_restart_message_text";
        String ROVFOTA_UPDATE_FUNCTION_NOT_AVAILABLE_TEXT =
                "wificlientsettings_textview_vehicle_motion_text";
        String ROV_UPDATE_WHATS_NEW_HEADER_TEXT =
                "software_update_whats_new_header_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_TIME_PICKER_SET_TIME_TEXT =
                "software_update_wifi_time_picker_set_time_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_TIME_PICKER_SET_TIME_TITLE =
                "software_update_wifi_time_picker_set_time_title";
        String SOFTWARE_UPDATE_USB_CANCEL_TEXT = "software_update_button_usb_cancel_text";
        String SOFTWARE_UPDATE_USB_INSTALLING_TEXT = "software_update_textview_usb_installing_text";
        String SOFTWARE_UPDATE_FAILED_CONTACT_DEALER = "software_update_textview_usb_bricked_device_error_msg_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_VEHICLE_MESSAGE_TEXT = "software_update_textview_wifi_vehicle_message_text";
        String POPUP_SOFTWARE_UPDATE_INSTALL_PROGRESSS_TEXT = "rov_fota_update_progress_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_INSTALL_PROGRESS = "software_update_textview_wifi_install_progress";
        String POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_TITLE =
                "software_update_wifi_schedule_popup_title";
        String POPUP_SOFTWARE_UPDATE_WIFI_CONFIRMATION_FIRST_DESCRIPTION_TEXT =
                "software_update_wifi_confirmation_first_description_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_CONFIRMATION_SECOND_DESCRIPTION_TEXT =
                "rov_fota_schedule_confirmation_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_OK_BUTTON_TEXT = "software_update_button_ok_text";
        String POPUP_SOFTWARE_UPDATE_COMPLETION_MESSAGE_TEXT =
                "software_update_textview_usb_completion_message_text";
        String ROV_FOTA_UPDATE_ASSIST_CALL_TEXT =
                "rov_fota_update_assist_call_text";
        String ROV_FOTA_UPDATE_BRAND_UNBRANDED =
                "rov_fota_update_brand_unbranded";
        String ROV_FOTA_UPDATE_BRAND_FIAT =
                "rov_fota_update_brand_fiat";
        String ROV_FOTA_UPDATE_BRAND_LANCIA =
                "rov_fota_update_brand_lancia";
        String ROV_FOTA_UPDATE_BRAND_ALFA_ROMEO =
                "rov_fota_update_brand_alfa_romeo";
        String ROV_FOTA_UPDATE_BRAND_FIAT_PROFESSIONAL =
                "rov_fota_update_brand_fiat_professional";
        String ROV_FOTA_UPDATE_BRAND_ABARTH =
                "rov_fota_update_brand_abarth";
        String ROV_FOTA_UPDATE_BRAND_MASERATI =
                "rov_fota_update_brand_maserati";
        String ROV_FOTA_UPDATE_BRAND_FERRARI =
                "rov_fota_update_brand_ferrari";
        String ROV_FOTA_UPDATE_BRAND_CHRYSLER =
                "rov_fota_update_brand_chrysler";
        String ROV_FOTA_UPDATE_BRAND_DODGE =
                "rov_fota_update_brand_dodge";
        String ROV_FOTA_UPDATE_BRAND_JEEP =
                "rov_fota_update_brand_jeep";
        String ROV_FOTA_UPDATE_BRAND_RAM =
                "rov_fota_update_brand_ram";
        String ROV_FOTA_UPDATE_BRAND_SRT =
                "rov_fota_update_brand_srt";
        String ROV_FOTA_UPDATE_BRAND_PSA_CITROEN =
                "rov_fota_update_brand_psa_citroen";
        String ROV_FOTA_UPDATE_BRAND_PSA_PEUGEOT =
                "rov_fota_update_brand_psa_peugeot";
        String ROV_FOTA_UPDATE_BRAND_FORD =
                "rov_fota_update_brand_ford";
        String POPUP_SOFTWARE_UPDATE_WIFI_TIME_PICKER_INTERNET_TEXT =
                "popup_software_update_wifi_time_picker_internet_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_TIME_PICKER_INTERNET_TEXT_LONG =
                "popup_software_update_wifi_time_picker_internet_text_long";

    }
}
