/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import android.content.res.Configuration;

import junit.framework.Assert;

import org.junit.Test;

public class EDisplayTypeTest {

    @Test
    public void testGetDisplayTypeFromConfiguration() {
        Configuration configuration = new Configuration();
        configuration.screenWidthDp = TbmPopupConstants.DISPLAY_7_INCHES_WIDTH_DP;
        configuration.screenHeightDp = TbmPopupConstants.DISPLAY_7_INCHES_HEIGHT_DP;
        Assert.assertEquals(EDisplayType.DISPLAY_7, EDisplayType.fromSystemConfig(configuration));

        configuration.screenHeightDp = TbmPopupConstants.DISPLAY_8_4_INCHES_HEIGHT_DP;
        Assert.assertEquals(EDisplayType.DISPLAY_UNKNOWN,
                EDisplayType.fromSystemConfig(configuration));

        configuration.screenWidthDp = TbmPopupConstants.DISPLAY_10_25_INCHES_WIDTH_DP;
        Assert.assertEquals(EDisplayType.DISPLAY_UNKNOWN,
                EDisplayType.fromSystemConfig(configuration));
    }
}
