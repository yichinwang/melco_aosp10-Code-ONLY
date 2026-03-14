/**
 * @file      TbmFotaHmiStringConstants.java
 * @brief     This file contains the string constants used for FOTA hmi.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Sreejith S
 */

package com.mitsubishielectric.ahu.app.tbmfotahmi.common;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief This class contains the string constants used for TbmFotaHmi
 */
public class TbmFotaHmiStringConstants {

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
            TbmUpdate.POPUP_TBM_UPDATE_MESSAGE3_HELP_TEXT,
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
        String POPUP_TBM_UPDATE_STATUS_BAR_TEXT
                = "tbm_fota_status_bar_sos_updating_text";

        String POPUP_TBM_UPDATE_MESSAGE3_HELP_TEXT = "tbm_fota_update_third_description_help";
    }

    /**
     * @brief Default constructor of the class TbmFotaHmiStringConstants.
     */
    private TbmFotaHmiStringConstants() {
    }
}
