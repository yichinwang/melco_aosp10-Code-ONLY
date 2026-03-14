/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.POPUP_WEIGHT_BUB;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.POPUP_WEIGHT_MINOR;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.POPUP_WEIGHT_SOS;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.POPUP_WEIGHT_SYSTEM;

import java.util.Arrays;
import java.util.List;

/**
 * This enum contains internal popup names
 */
public enum InternalPopupNames {

    SOS_FAIL_STS_POPUP("tbm_sos_call_popup", POPUP_WEIGHT_SOS),
    BUB_MAINTENANCE_FAIL_STS_POPUP("tbm_bub_maintenance_fail_popup",
            POPUP_WEIGHT_BUB),
    BUB_DOWN_FAIL_STS_POPUP("tbm_bub_down_fail_popup", POPUP_WEIGHT_BUB),
    WIFI_FAIL_STS_POPUP("tbm_wifi_fail_popup", POPUP_WEIGHT_MINOR),
    GPS_FAIL_STS_POPUP("tbm_gps_fail_popup", POPUP_WEIGHT_MINOR),
    SYSTEM_FAIL_STS_POPUP("tbm_system_fail_popup", POPUP_WEIGHT_SYSTEM),
    CLOSE_BUTTON("tbm_closed_button"),

    SOS_CALL_IN_PROGRESS("phone_emergency_call_progress"),
    SOS_CALL_RETRYING("phone_emergency_call_retrying"),
    SOS_CALL_ENDED("phone_emergency_call_ended"),
    SOS_CALL_ERROR("phone_emergency_call_error"),
    SOS_CALL_IN_PROGRESS_NATIONAL("phone_emergency_call_progress_national"),
    SOS_CALL_FEATURE_NOT_AVAILABLE("phone_emergency_call_feature_not_available"),
    SOS_CALL_FAILED("phone_emergency_call_failed"),

    ASSIST_CALL_IN_PROGRESS("phone_assist_call_progress"),
    ASSIST_CALL_RETRYING("phone_assist_call_retrying"),
    ASSIST_CALL_ENDED("phone_assist_call_ended"),
    ASSIST_CALL_FAILED("phone_assist_call_failed"),

    FEATURE_NOT_AVAILABLE_EMERGENCY_CALL("ecall_active_feature_not_available"),
    FEATURE_NOT_AVAILABLE_ASSIST_CALL("acall_active_feature_not_available"),

    ASSIST_ENDED_UPON_LEGISLATIVE_SOS_START("acall_end_upon_sos_start");

    private static final List<InternalPopupNames> ERROR_POPUPS = Arrays.asList(SOS_FAIL_STS_POPUP,
            BUB_DOWN_FAIL_STS_POPUP, BUB_MAINTENANCE_FAIL_STS_POPUP, WIFI_FAIL_STS_POPUP,
            GPS_FAIL_STS_POPUP, SYSTEM_FAIL_STS_POPUP);
    private static final List<InternalPopupNames> USER_INTERACTION_POPUPS = Arrays.asList(
            FEATURE_NOT_AVAILABLE_EMERGENCY_CALL,
            FEATURE_NOT_AVAILABLE_ASSIST_CALL,
            ASSIST_ENDED_UPON_LEGISLATIVE_SOS_START
    );

    private final String mResourceManagerId;
    private String mIntentData;
    private int mWeight;

    InternalPopupNames(String resourceManagerId) {
        mResourceManagerId = resourceManagerId;
    }

    InternalPopupNames(String resourceManagerId, int weight) {
        mResourceManagerId = resourceManagerId;
        mWeight = weight;
    }

    public String getResManagerId() {
        return mResourceManagerId;
    }

    public void setIntentData(String intentData) {
        mIntentData = intentData;
    }

    public String getIntentData() {
        return mIntentData;
    }

    public int getWeight() {
        return mWeight;
    }

    public boolean isTbmErrorPopup() {
        return ERROR_POPUPS.contains(this);
    }

    public boolean isUserInteractionPopup() {
        return USER_INTERACTION_POPUPS.contains(this);
    }
}
