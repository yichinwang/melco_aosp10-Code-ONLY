/**
 * @file      ClimateNavOffOnPopup.java
 * @brief     This is class for climate power view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suvindas e
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.List;

/**
 * @breif Method to update the climate power view.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateNavAutoPopupBuilder.class, ClimateNavAutoViewBuilder.class,
        ClimatePopupUtil.class})
public class ClimateNavAutoPopupTest {

    /**
     * Instance of the class.
     */
    @Mock
    ExtPopupReqInfo mReqInfo;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavAutoViewBuilder mClimateAutoPopupView;

    /**
     * Instance of the class.
     */
    ClimateNavAutoPopupBuilder climateNavAutoPopup;

    /**
     * setup of the class.
     */
    @Before
    public void setUp() throws Exception {
        climateNavAutoPopup = Whitebox.newInstance(ClimateNavAutoPopupBuilder.class);
        mClimateAutoPopupView = Whitebox.newInstance(ClimateNavAutoViewBuilder.class);
        Field f = ClimateNavAutoPopupBuilder.class.getDeclaredField("mClimateAutoPopupView");
        f.setAccessible(true);
        f.set(climateNavAutoPopup, mClimateAutoPopupView);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_isSupportedValueType() throws Exception {
        boolean result = climateNavAutoPopup.isSupportedValueType(0);
        Assert.assertFalse(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getIntentList() throws Exception {
        List<Intent> result = climateNavAutoPopup.getIntentList();
        //Assert.assertNull(result);
    }
}