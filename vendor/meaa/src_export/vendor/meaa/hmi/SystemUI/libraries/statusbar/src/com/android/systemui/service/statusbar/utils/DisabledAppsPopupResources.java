/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.utils;

import com.android.systemui.R;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.DisabledAppsPopupManager.AppCode;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by Stepan Tarasenko (stepan.tarasenko@globallogic.com)
 */
public class DisabledAppsPopupResources {
    public static Map<AppCode, Integer> getLayoutIdToAppCodeMap() {
        Map<AppCode, Integer>  layoutIdToAppCodeMap = new HashMap<>();
        layoutIdToAppCodeMap.put(AppCode.AOTA_UPDATE, R.layout.fragment_popup_aota_update);
        layoutIdToAppCodeMap.put(AppCode.TBM_UPDATE, R.layout.fragment_popup_tbm_update);
        layoutIdToAppCodeMap.put(AppCode.WIFI_ERR, R.layout.fragment_popup_wifi_error);
        layoutIdToAppCodeMap.put(AppCode.APKHASH_ERR, R.layout.fragment_popup_error);
        layoutIdToAppCodeMap.put(AppCode.SIGNATURE_ERR, R.layout.fragment_popup_error);
        layoutIdToAppCodeMap.put(AppCode.INITIALIZING, R.layout.fragment_popup_initializing);
        layoutIdToAppCodeMap.put(AppCode.SYSTEM_ERR, R.layout.fragment_popup_system_error);
        layoutIdToAppCodeMap.put(AppCode.GPS_ERR, R.layout.fragment_popup_gps_error);
        layoutIdToAppCodeMap.put(AppCode.ECALL_ERR, R.layout.fragment_popup_call_error);
        layoutIdToAppCodeMap.put(AppCode.ECALL_ACTIVE, R.layout.fragment_popup_call_active);
        return layoutIdToAppCodeMap;
    }
    public static int[] getCloseButtonsIds() {
        return new int[] {
                R.id.icon_close_popup,
                R.id.button_popup_error_ok
        };
    }
    public static int[] getTextViewPopupBaseMessages() {
        return new int[] {
                R.id.text_view_base_popup_first_message,
                R.id.text_view_base_popup_second_message
        };
    }
}