/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.DISPLAY_10_1_INCHES_LAND_HEIGHT_DP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.DISPLAY_10_1_INCHES_LAND_WIDTH_DP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.DISPLAY_10_1_INCHES_PORT_HEIGHT_DP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.DISPLAY_10_1_INCHES_PORT_WIDTH_DP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.DISPLAY_10_25_INCHES_HEIGHT_DP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.DISPLAY_10_25_INCHES_WIDTH_DP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.DISPLAY_7_INCHES_HEIGHT_DP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.DISPLAY_7_INCHES_WIDTH_DP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.DISPLAY_8_4_INCHES_HEIGHT_DP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.DISPLAY_8_4_INCHES_WIDTH_DP;

import android.content.res.Configuration;

import java.util.Arrays;

public enum EDisplayType {

    DISPLAY_7(DISPLAY_7_INCHES_WIDTH_DP, DISPLAY_7_INCHES_HEIGHT_DP),
    DISPLAY_8_4(DISPLAY_8_4_INCHES_WIDTH_DP, DISPLAY_8_4_INCHES_HEIGHT_DP),
    DISPLAY_10_1_LANDSCAPE(DISPLAY_10_1_INCHES_LAND_WIDTH_DP, DISPLAY_10_1_INCHES_LAND_HEIGHT_DP),
    DISPLAY_10_1_PORTRAIT(DISPLAY_10_1_INCHES_PORT_WIDTH_DP, DISPLAY_10_1_INCHES_PORT_HEIGHT_DP),
    DISPLAY_10_25(DISPLAY_10_25_INCHES_WIDTH_DP, DISPLAY_10_25_INCHES_HEIGHT_DP),
    DISPLAY_UNKNOWN(0, 0);

    private int mWidth;
    private int mHeight;

    EDisplayType(int width, int height) {
        mWidth = width;
        mHeight = height;
    }

    public static EDisplayType fromSystemConfig(Configuration configuration) {
        return Arrays.stream(EDisplayType.values())
                .filter(screen -> screen.mWidth == configuration.screenWidthDp)
                .filter(screen -> screen.mHeight == configuration.screenHeightDp)
                .findFirst()
                .orElse(DISPLAY_UNKNOWN);
    }
}
