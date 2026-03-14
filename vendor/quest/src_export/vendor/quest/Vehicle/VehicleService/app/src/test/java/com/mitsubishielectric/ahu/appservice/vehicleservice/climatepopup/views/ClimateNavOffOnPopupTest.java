/**
 * @file      ClimateNavOffOnPopup.java
 * @brief     This is class for climate power view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suvindas e
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.content.Intent;
import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.List;

import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @breif Method to update the climate power view.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateNavOffOnPopupBuilder.class, ClimateNavOffOnViewBuilder.class,
        ClimatePopupUtil.class})
public class ClimateNavOffOnPopupTest {

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavOffOnViewBuilder mClimateOffPopupView;

    /**
     * Instance of the class.
     */
    ClimateNavOffOnPopupBuilder climateNavOffOnPopup;

    /**
     * setup of the class.
     */
    @Before
    public void setUp() throws Exception {
        climateNavOffOnPopup = Whitebox.newInstance(ClimateNavOffOnPopupBuilder.class);
        mClimateOffPopupView = Whitebox.newInstance(ClimateNavOffOnViewBuilder.class);
        Field f = ClimateNavOffOnPopupBuilder.class.getDeclaredField("mClimateOffPopupView");
        f.setAccessible(true);
        f.set(climateNavOffOnPopup, mClimateOffPopupView);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_isSupportedValueType() throws Exception {
        boolean result = climateNavOffOnPopup.isSupportedValueType(0);
        Assert.assertFalse(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test(expected = Exception.class)
    public void test_updateClimatePowerStatusText() throws Exception {
        when(mClimateOffPopupView.getPowerStatusTextBundle(anyInt())).thenReturn(null);
        Bundle result = climateNavOffOnPopup.updateClimatePowerStatusText(0);
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getIntentList() throws Exception {
        List<Intent> result = climateNavOffOnPopup.getIntentList();

       // Assert.assertNull(result);
    }
}