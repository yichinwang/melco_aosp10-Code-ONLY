/**
 * @file      ClimateNavDefrostPopup.java
 * @brief     This is class for climate power view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;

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
@PrepareForTest({ClimateNavDefrostPopupBuilder.class, ClimateNavDefrostViewBuilder.class,
        ClimatePopupUtil.class})
public class ClimateNavDefrostPopupTest {

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavDefrostViewBuilder mClimateAutoPopupView;

    /**
     * Instance of the class.
     */
    ClimateNavDefrostPopupBuilder climateNavDefrostPopup;

    /**
     * setup of the class.
     */
    @Before
    public void setUp() throws Exception {
        climateNavDefrostPopup = Whitebox.newInstance(ClimateNavDefrostPopupBuilder.class);
        mClimateAutoPopupView = Whitebox.newInstance(ClimateNavDefrostViewBuilder.class);
        Field f = ClimateNavDefrostPopupBuilder.class.getDeclaredField("mClimateAutoPopupView");
        f.setAccessible(true);
        f.set(climateNavDefrostPopup, mClimateAutoPopupView);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_isSupportedValueType() throws Exception {
        boolean result = climateNavDefrostPopup.isSupportedValueType(0);
        Assert.assertFalse(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getIntentList() throws Exception {
        List<Intent> result = climateNavDefrostPopup.getIntentList();
      //  Assert.assertNull(result);
    }
}
