/**
 * @file      FotaStringConstants.java
 * @brief     This file contains the string constants used for FOTA hmi.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Binet B
 */

package com.mitsubishielectric.ahu.app.fotahmi.common;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief This class contains the string constants used for FOTA hmi
 */
public class FotaStringConstants {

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
     * Constant to denote all string resource for Usb Software Update
     */
    @StringDef({
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_TITLE,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_PREREQUISITES,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_AVAILABLE_DETAIL,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATE_NOW,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_DECLINE,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_ERROR_CODE,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_INSTALL_DONE_DETAILS,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_INSTALL_COMPLETED_DETAILS,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_INSTALL_USB_SYSTEM_WILL_RESTART,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_INSTALL_PROGRESS,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_WHATS_NEW,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_INSTALL_OK,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_INSTALL_PROGRESS_DETAILS,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_INSTALL_TIME_REMAINING,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_OK_BUTTON,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATING_TEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_REBOOT_AND_START_TEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_CANCEL_TEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_CONTINUE_TEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_DO_NOT_REMOVE_TEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_NOT_COMPATIBLE_TEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_CURRENTTEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATETO_TEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_POPUP_ERROR_CODE,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATENOTAVAILABLE_SAME_TEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATENOTAVAILABLE_LOWER_TEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATEFAILED_TEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_REINSERTUSB_TEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_NOT_ENOUGH_SPACE_TEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_ERROR_MSG_TEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_INSTALLING_TEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATE_FAILED_TEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATE_FAILED_MSG_TEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_INSATALL_WAITING_TEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_BRICKED_DEVICE_ERROR_MSG_TEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_VCPU_UPDATE_ERROR_MSG_TEXT,
            SoftwareUpdateUsb.SOFTWARE_UPDATE_WHATS_NEW_HEADER_TEXT,
            SoftwareUpdateUsb.POPUP_SOFTWARE_UPDATE_COMPLETION_MESSAGE_TEXT,
            SoftwareUpdateUsb.POPUP_SOFTWARE_UPDATE_COMPLETION_MESSAGE_TEXT_USB

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SoftwareUpdateUsb {
        String SOFTWARE_UPDATE_USB_TITLE = "software_update_textview_usb_text";
        String SOFTWARE_UPDATE_PREREQUISITES = "software_update_textview_usb_prerequisites";
        String SOFTWARE_UPDATE_PREREQUISITES_EMEA = "software_update_textview_usb_prerequisites_emea";
        String SOFTWARE_UPDATE_AVAILABLE_DETAIL = "software_update_textview_usb_available_details";
        String SOFTWARE_UPDATE_USB_UPDATE_NOW = "software_update_button_usb_update_now";
        String SOFTWARE_UPDATE_USB_DECLINE = "software_update_button_usb_decline";
        String SOFTWARE_UPDATE_USB_ERROR_CODE = "software_update_textview_usb_error_code";
        String SOFTWARE_UPDATE_USB_INSTALL_COMPLETED_DETAILS = "software_update_textview_usb_install_completed_details";
        String SOFTWARE_UPDATE_USB_INSTALL_DONE_DETAILS  = "software_update_textview_usb_install_done_details";
        String SOFTWARE_UPDATE_INSTALL_USB_SYSTEM_WILL_RESTART = "software_update_textview_usb_system_will_restart";
        String SOFTWARE_UPDATE_USB_INSTALL_PROGRESS = "software_update_textview_usb_install_progress";
        String SOFTWARE_UPDATE_USB_WHATS_NEW = "software_update_textview_usb_whats_new";
        String SOFTWARE_UPDATE_USB_REBOOT_AND_START_TEXT = "software_update_textview_usb_reboot_and_start_text";
        String SOFTWARE_UPDATE_USB_INSTALL_OK = "software_update_button_ok_text";
        String SOFTWARE_UPDATE_USB_INSTALL_PROGRESS_DETAILS = "software_update_textview_usb_install_progress_details";
        String SOFTWARE_UPDATE_USB_INSTALL_TIME_REMAINING = "software_update_textview_usb_install_time_remaining";
        String SOFTWARE_UPDATE_OK_BUTTON = "software_update_ok_button_value";
        String SOFTWARE_UPDATE_USB_UPDATING_TEXT = "software_update_textview_usb_updating_text";
        String SOFTWARE_UPDATE_USB_CANCEL_TEXT = "software_update_button_usb_cancel_text";
        String SOFTWARE_UPDATE_USB_CONTINUE_TEXT = "software_update_button_usb_continue_text";
        String SOFTWARE_UPDATE_USB_DO_NOT_REMOVE_TEXT = "software_update_textview_usb_do_not_remove_text";
        String SOFTWARE_UPDATE_USB_NOT_COMPATIBLE_TEXT = "software_update_textview_usb_not_compatible_text";
        String SOFTWARE_UPDATE_USB_CURRENTTEXT = "software_update_textview_usb_current_text";
        String SOFTWARE_UPDATE_USB_UPDATETO_TEXT = "software_update_textview_usb_updateto_text";
        String SOFTWARE_UPDATE_USB_POPUP_ERROR_CODE = "software_update_textview_usb_popup_error_code";
        String SOFTWARE_UPDATE_USB_UPDATENOTAVAILABLE_SAME_TEXT =
                "software_update_textview_usb_updatenotavailable_same_text";
        String SOFTWARE_UPDATE_USB_UPDATENOTAVAILABLE_LOWER_TEXT =
                "software_update_textview_usb_updatenotavailable_lower_text";
        String SOFTWARE_UPDATE_USB_UPDATEFAILED_TEXT = "software_update_textview_usb_updatefailed_text";
        String SOFTWARE_UPDATE_USB_REINSERTUSB_TEXT = "software_update_textview_usb_reinsert_usb_text";
        String SOFTWARE_UPDATE_USB_NOT_ENOUGH_SPACE_TEXT = "software_update_textview_usb_not_enough_space_text";
        String SOFTWARE_UPDATE_USB_ERROR_MSG_TEXT = "software_update_textview_usb_error_msg_text";
        String SOFTWARE_UPDATE_USB_INSTALLING_TEXT = "software_update_textview_usb_installing_text";
        String SOFTWARE_UPDATE_USB_UPDATE_FAILED_TEXT = "software_update_textview_update_failed";
        String SOFTWARE_UPDATE_USB_UPDATE_FAILED_MSG_TEXT = "software_update_textview_update_failed_msg";
        String SOFTWARE_UPDATE_USB_UPDATE_PLACE_VEHICLE_TEXT = "software_update_textview_usb_place_vehicle_text";
        String SOFTWARE_UPDATE_USB_INSATALL_WAITING_TEXT = "software_update_textview_usb_install_waiting_text";
        String SOFTWARE_UPDATE_USB_BRICKED_DEVICE_ERROR_MSG_TEXT =
                "software_update_textview_usb_bricked_device_error_msg_text";
        String SOFTWARE_UPDATE_USB_VCPU_UPDATE_ERROR_MSG_TEXT =
                "software_update_textview_usb_vcpu_update_error_msg_text";
        String SOFTWARE_UPDATE_WHATS_NEW_HEADER_TEXT =
                "software_update_whats_new_header_text";
        String POPUP_SOFTWARE_UPDATE_COMPLETION_MESSAGE_TEXT = "software_update_textview_usb_completion_message_text";

        String POPUP_SOFTWARE_UPDATE_COMPLETION_MESSAGE_TEXT_USB = "software_update_usb_whatsnew_text";

    }

    /**
     * Constant to denote all string resource for WiFi Software Update
     */
    @StringDef({SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_UPDATE_NOW_BUTTON_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_AVAILABLE_MESSAGE1_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_AVAILABLE_MESSAGE2_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_NOW_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_OK_BUTTON_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_MINUTES_REMAINING_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_VEHICLE_MESSAGE_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_COMPLETE_MESSAGE_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_COMPLETION_MESSAGE_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_WHATSNEW_BUTTON_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_FEATURE_NOT_AVAILABLE_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_SYSTEM_RESTART_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_CANNOT_UPDATE_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_TEXT_ATTEMPT_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_NOT_COMPATIBLE_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_FAILED_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_NOT_ENOUGH_SPACE_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_DESCRIPTION_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_PERCENTAGE_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_ERROR_OCCUR_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_SYSTEM_REVERT_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_BRICKED_POPUP_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_ERROR_CODE_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_CONFIGURATION_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_OVER_WIFI_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_YES_BUTTON_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_NO_BUTTON_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_ERROR_CLOSE,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_INSTALL_PROGRESS,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_INSTALL_PROGRESS_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_CHECKNOW_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_REMINDMELATER_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_DO_NOT_SHOW_AGAIN_BUTTON_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_CONFIGURATION_PROMPT_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_REMINDER_TITLE,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_REMINDER_DES,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_REMINDER_CHECK_NOW_BTN,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_REMINDER_CHECK_LATER_BTN,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_DOWNLOAD_REJECTION_TITLE,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_DOWNLOAD_REJECTION_FIRST_DES,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_DOWNLOAD_REJECTION_SECOND_DES,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_DOWNLOAD_REJECTION_DOWNLOAD_BTN,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_DOWNLOAD_REJECTION_POSTPONE_BTN,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_TITLE,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_CONFIGURATION_PROMPT_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_CONFIGURATION_PROMPT_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_FIRST_DESCRIPTION,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_SECOND_DESCRIPTION,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_BUTTON_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_TIME_PICKER_SET_TIME_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_CONFIRMATION_FIRST_DESCRIPTION_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_CONFIRMATION_SECOND_DESCRIPTION_TEXT,
            SoftwareUpdateWifi.POPUP_WIFI_SETTINGS_TITLE,
            SoftwareUpdateWifi.POPUP_WIFI_SETTINGS_DESCRIPTION,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_ATTEMPT_TITLE_TEXT,
            SoftwareUpdateWifi.POPUP_WIFI_SETTINGS_DESCRIPTION,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_REVERTED_ERROR_MSG_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_REVERTED_ERROR_OK_BTN,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_ROLLBACK_ERROR_HEADER_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_ROLLBACK_ERROR_MSG_TEXT,
            SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_ERROR_TITLE_TEXT

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SoftwareUpdateWifi {
        String POPUP_SOFTWARE_UPDATE_WIFI_TEXT = "software_update_textview_wifi_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_UPDATE_NOW_BUTTON_TEXT = "software_update_button_wifi_update_now_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_AVAILABLE_MESSAGE1_TEXT =
                "software_update_textview_wifi_available_message1_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_AVAILABLE_MESSAGE2_TEXT
                = "software_update_textview_wifi_available_message2_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_AVAILABLE_MESSAGE2_EMEA =
                "software_update_textview_wifi_available_message2_emea";
        String POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_NOW_TEXT = "software_update_button_wifi_schedule_update_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_OK_BUTTON_TEXT = "software_update_button_ok_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_PROGRESS_MSG = "software_update_textview_wifi_progress_msg";
        String POPUP_SOFTWARE_UPDATE_WIFI_MINUTES_REMAINING_TEXT =
                "software_update_textview_wifi_minutes_remaining_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_VEHICLE_MESSAGE_TEXT = "software_update_textview_wifi_vehicle_message_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_COMPLETION_MESSAGE_TEXT =
                "software_update_textview_wifi_completion_message_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_COMPLETE_MESSAGE_TEXT =
                "software_update_textview_wifi_complete_message_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_WHATSNEW_BUTTON_TEXT =
                "software_update_button_wifi_whats_new_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_FEATURE_NOT_AVAILABLE_TEXT =
                "software_update_textview_wifi_feature_not_available_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_SYSTEM_RESTART_TEXT =
                "software_update_textview_wifi_system_restart_message_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_CANNOT_UPDATE_TEXT = "software_update_textview_wifi_cannot_update_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_TEXT_ATTEMPT_TEXT = "software_update_textview_wifi_text_attempt_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_NOT_COMPATIBLE_TEXT = "software_update_textview_wifi_not_compatible_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_FAILED_TEXT = "software_update_textview_wifi_failed_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_NOT_ENOUGH_SPACE_TEXT = "software_update_textview_wifi_not_enough_space_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_DESCRIPTION_TEXT =
                "software_update_textview_wifi_schedule_update_description_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_PERCENTAGE_TEXT = "software_update_textview_wifi_percentage_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_ERROR_OCCUR_TEXT = "software_update_textview_wifi_error_occur_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_SYSTEM_REVERT_TEXT = "software_update_textview_wifi_system_revert_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_BRICKED_POPUP_TEXT = "software_update_textview_wifi_bricked_popup_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_ERROR_CODE_TEXT = "software_update_textview_wifi_error_code_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_CONFIGURATION_TEXT = "software_update_textview_wifi_configuration_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_OVER_WIFI_TEXT = "software_update_textview_wifi_over_wifi_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_YES_BUTTON_TEXT = "software_update_button_wifi_yes_button_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_NO_BUTTON_TEXT = "software_update_button_wifi_no_button_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_ERROR_CLOSE = "software_update_button_wifi_error_close";
        String POPUP_SOFTWARE_UPDATE_WIFI_INSTALL_PROGRESS = "software_update_textview_wifi_install_progress";
        String POPUP_SOFTWARE_UPDATE_WIFI_INSTALL_PROGRESS_TEXT = "software_update_textview_wifi_install_progress_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_CHECKNOW_TEXT = "software_update_button_wifi_checknow_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_REMINDMELATER_TEXT = "software_update_textview_wifi_remindme_later_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_DO_NOT_SHOW_AGAIN_BUTTON_TEXT =
                "software_update_button_wifi_do_no_show_again_button_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_CONFIGURATION_PROMPT_TEXT =
                "software_update_textview_wifi_configuration_prompt_text";

        String POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_TITLE =
                "software_update_wifi_schedule_popup_title";
        String POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_FIRST_DESCRIPTION =
                "software_update_wifi_schedule_popup_first_description";
        String POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_SECOND_DESCRIPTION =
                "software_update_wifi_schedule_popup_second_description";
        String POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_SECOND_DESCRIPTION_EMEA =
                "software_update_wifi_schedule_popup_description2_emea";
        String POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_BUTTON_TEXT =
                "software_update_wifi_schedule_popup_schedule_button_text";

        String POPUP_SOFTWARE_UPDATE_WIFI_TIME_PICKER_SET_TIME_TEXT =
                "software_update_wifi_time_picker_set_time_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_CONFIRMATION_FIRST_DESCRIPTION_TEXT =
                "software_update_wifi_confirmation_first_description_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_CONFIRMATION_SECOND_DESCRIPTION_TEXT =
                "software_update_wifi_confirmation_second_description_text";
        String POPUP_WIFI_SETTINGS_TITLE = "wificlientsettings_textview_title";
        String POPUP_WIFI_SETTINGS_DESCRIPTION = "software_update_textview_wifi_settings_description";
        String POPUP_SOFTWARE_UPDATE_WIFI_TIME_PICKER_SET_TIME_TITLE =
                "software_update_wifi_time_picker_set_time_title";

        String POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_REMINDER_TITLE =
                "software_update_reminder_wo_tbm_popup_title";
        String POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_REMINDER_DES =
                "software_update_reminder_wo_tbm_popup_description";
        String POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_REMINDER_CHECK_NOW_BTN =
                "software_update_reminder_wo_tbm_popup_check_now_btn";
        String POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_REMINDER_CHECK_LATER_BTN =
                "software_update_reminder_wo_tbm_popup_remind_me_later_btn";

        String POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_DOWNLOAD_REJECTION_TITLE =
                "software_update_wo_tbm_wifi_warning_found_popup_title_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_DOWNLOAD_REJECTION_FIRST_DES =
                "software_update_wo_tbm_warnig_popup_description";
        String POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_DOWNLOAD_REJECTION_SECOND_DES =
                "software_update_textview_wifi_update_found_download_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_DOWNLOAD_REJECTION_DOWNLOAD_BTN =
                "software_update_wo_tbm_warning_popup_download_btn";
        String POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_DOWNLOAD_REJECTION_POSTPONE_BTN =
                "software_update_wo_tbm_warning_popup_postpone_btn";


        String POPUP_SOFTWARE_UPDATE_WIFI_FOUND_NO_TBM_TITLE =
                "software_update_wo_tbm_found_popup_title";
        String POPUP_SOFTWARE_UPDATE_WIFI_FOUND_NO_TBM_DES =
                "software_update_wo_tbm_found_popup_description";
        String POPUP_SOFTWARE_UPDATE_WIFI_FOUND_NO_TBM_SIZE_TEXT =
                "software_update_wo_tbm_found_popup_size_text";
        String POPUP_SOFTWARE_UPDATE_WIFI_FOUND_NO_TBM_YES_BTN =
                "software_update_wo_tbm_found_popup_yes_btn";
        String POPUP_SOFTWARE_UPDATE_WIFI_FOUND_NO_TBM_NO_BTN =
                "software_update_wo_tbm_found_popup_no_btn";

        String POPUP_SOFTWARE_UPDATE_VIA_WIFI_NOT_FOUND_WO_TBM_TITLE =
                "software_update_wo_tbm_not_found_popup_title";
        String POPUP_SOFTWARE_UPDATE_VIA_WIFI_NOT_FOUND_WO_TBM_DES =
                "software_update_wo_tbm_not_found_popup_description";
        String POPUP_SOFTWARE_UPDATE_VIA_WIFI_NOT_FOUND_WO_TBM_RETRY_BTN =
                "software_update_wo_tbm_not_found_popup_retry_btn";
        String POPUP_SOFTWARE_UPDATE_VIA_WIFI_NOT_FOUND_WO_TBM_EXIT_WIFI_BTN =
                "software_update_wo_tbm_not_found_popup_exit_wifi_btn";
        String POPUP_SOFTWARE_UPDATE_WIFI_ATTEMPT_TITLE_TEXT =
                "software_update_wifi_attempt";


        String POPUP_SOFTWARE_UPDATE_WIFI_REVERTED_ERROR_MSG_TEXT =
                "software_update_wifi_reverted_error_msg_txt";
        String POPUP_SOFTWARE_UPDATE_WIFI_REVERTED_ERROR_OK_BTN =
                "software_update_wifi_reverted_error_ok_btn";
        String POPUP_SOFTWARE_UPDATE_WIFI_ROLLBACK_ERROR_HEADER_TEXT =
                "software_update_wifi_rollback_error_header_txt";
        String POPUP_SOFTWARE_UPDATE_WIFI_ROLLBACK_ERROR_MSG_TEXT =
                "software_update_wifi_rollback_error_msg_txt";
        String POPUP_SOFTWARE_UPDATE_WIFI_ERROR_TITLE_TEXT =
                "software_update_wifi_error_title_txt";

    }

    /**
     * Constant to denote all string resource for TBM Software Update
     */
    @StringDef({TbmUpdate.POPUP_TBM_UPDATE_TITLE_TEXT,
            TbmUpdate.POPUP_TBM_UPDATE_NOW_BUTTON_TEXT,
            TbmUpdate.POPUP_TBM_UPDATE_LATER_BUTTON_TEXT,
            TbmUpdate.POPUP_TBM_UPDATE_AVAILABLE_MESSAGE1_TEXT,
            TbmUpdate.POPUP_TBM_UPDATE_AVAILABLE_MESSAGE2_TEXT,
            TbmUpdate.POPUP_TBM_UPDATE_AVAILABLE_MESSAGE3_TEXT,
            TbmUpdate.POPUP_TBM_FORCED_UPDATE_NOW_BUTTON_TEXT,
            TbmUpdate.POPUP_TBM_FORCED_UPDATE_AVAILABLE_MESSAGE1_TEXT,
            TbmUpdate.POPUP_TBM_FORCED_UPDATE_AVAILABLE_MESSAGE2_TEXT,
            TbmUpdate.POPUP_TBM_FORCED_UPDATE_AVAILABLE_MESSAGE3_TEXT,
            TbmUpdate.POPUP_TBM_ONGOING_OK_BUTTON_TEXT,
            TbmUpdate.POPUP_TBM_ONGOING_UPDATE_AVAILABLE_MESSAGE1_TEXT,
            TbmUpdate.POPUP_TBM_ONGOING_UPDATE_AVAILABLE_MESSAGE2_TEXT,
            TbmUpdate.POPUP_TBM_ONGOING_UPDATE_AVAILABLE_MESSAGE3_TEXT,
            TbmUpdate.POPUP_TBM_UPDATE_COMPLETE_OK_BUTTON_TEXT,
            TbmUpdate.POPUP_TBM_UPDATE_COMPLETE_MESSAGE1_TEXT,
            TbmUpdate.POPUP_TBM_UPDATE_ERROR_OK_BUTTON_TEXT,
            TbmUpdate.POPUP_TBM_UPDATE_ERROR_TITLE_TEXT,
            TbmUpdate.POPUP_TBM_UPDATE_ERROR_MESSAGE1_TEXT,
            TbmUpdate.POPUP_TBM_UPDATE_ERROR_MESSAGE2_TEXT,
            TbmUpdate.POPUP_TBM_UPDATE_ERROR_MESSAGE3_TEXT,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TbmUpdate {
        String POPUP_TBM_UPDATE_TITLE_TEXT = "tbm_fota_popup_title";

        String POPUP_TBM_UPDATE_NOW_BUTTON_TEXT = "tbm_fota_update_available_popup_btn_update_now";
        String POPUP_TBM_UPDATE_LATER_BUTTON_TEXT = "tbm_fota_update_available_popup_btn_update_later";
        String POPUP_TBM_UPDATE_AVAILABLE_MESSAGE1_TEXT =
                "tbm_fota_update_available_popup_first_description";
        String POPUP_TBM_UPDATE_AVAILABLE_MESSAGE2_TEXT
                = "tbm_fota_update_available_popup_second_description";
        String POPUP_TBM_UPDATE_AVAILABLE_MESSAGE3_TEXT
                = "tbm_fota_update_available_popup_third_description";


        String POPUP_TBM_FORCED_UPDATE_NOW_BUTTON_TEXT = "tbm_fota_forced_update_available_popup_btn_update_now";
        String POPUP_TBM_FORCED_UPDATE_AVAILABLE_MESSAGE1_TEXT =
                "tbm_fota_forced_update_available_popup_first_description";
        String POPUP_TBM_FORCED_UPDATE_AVAILABLE_MESSAGE2_TEXT
                = "tbm_fota_forced_update_available_popup_second_description";
        String POPUP_TBM_FORCED_UPDATE_AVAILABLE_MESSAGE3_TEXT
                = "tbm_fota_forced_update_available_popup_third_description";


        String POPUP_TBM_ONGOING_OK_BUTTON_TEXT = "tbm_fota_update_popup_btn_ok";
        String POPUP_TBM_ONGOING_UPDATE_AVAILABLE_MESSAGE1_TEXT =
                "tbm_fota_update_ongoing_popup_first_description";
        String POPUP_TBM_ONGOING_UPDATE_AVAILABLE_MESSAGE2_TEXT
                = "tbm_fota_update_ongoing_popup_second_description";
        String POPUP_TBM_ONGOING_UPDATE_AVAILABLE_MESSAGE3_TEXT
                = "tbm_fota_update_ongoing_popup_third_description";

        String POPUP_TBM_UPDATE_COMPLETE_OK_BUTTON_TEXT = "tbm_fota_update_popup_btn_ok";
        String POPUP_TBM_UPDATE_COMPLETE_MESSAGE1_TEXT = "tbm_fota_update_completed_popup_description";

        String POPUP_TBM_UPDATE_ERROR_OK_BUTTON_TEXT = "tbm_fota_update_popup_btn_ok";
        String POPUP_TBM_UPDATE_ERROR_TITLE_TEXT = "tbm_fota_update_error_popup_title";
        String POPUP_TBM_UPDATE_ERROR_MESSAGE1_TEXT =
                "tbm_fota_update_error_popup_first_description";
        String POPUP_TBM_UPDATE_ERROR_MESSAGE2_TEXT
                = "tbm_fota_update_error_popup_second_description";
        String POPUP_TBM_UPDATE_ERROR_MESSAGE3_TEXT
                = "tbm_fota_update_error_popup_third_description";
    }

    /**
     * @brief Default constructor of the class FotaStringConstants.
     */
    private FotaStringConstants() {
    }
}
