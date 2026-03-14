/**
 * @file      ClimateNavTempPopup.java
 * @brief     This is class for climate temp view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suvindas e
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.content.Intent;
import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.List;

import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.when;

/**
 * @breif Method to update the climate temp popup view.
 */
public class ClimateNavTempPopupTest {

    /**
     * Instance of the class.
     */
    @Mock
    HvacServiceManager mHvacServiceManager;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavTempViewBuilder mClimateTempView;

    /**
     * Instance of the class.
     */
    ClimateNavTempPopupBuilder climateNavTempPopup;

    /**
     * setup of the class.
     */
    @Before
    public void setUp() throws Exception {
        climateNavTempPopup = Whitebox.newInstance(ClimateNavTempPopupBuilder.class);
        mClimateTempView = Whitebox.newInstance(ClimateNavTempViewBuilder.class);
        Field f = ClimateNavTempPopupBuilder.class.getDeclaredField("mClimateTempView");
        f.setAccessible(true);
        f.set(climateNavTempPopup, mClimateTempView);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_isSupportedValueType() throws Exception {
        boolean result = climateNavTempPopup.isSupportedValueType(0);
        Assert.assertFalse(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_updateClimateTempText() throws Exception {
        when(HvacServiceManager.getInstance()).thenReturn(mHvacServiceManager);
        when(mClimateTempView.getDriverTempTextUpdate(anyInt())).thenReturn(null);

        Bundle result = climateNavTempPopup.updateClimateTempText(0, 0);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_updateClimateTempProgress() throws Exception {
        Bundle result = climateNavTempPopup.updateClimateTempProgress(0, 0);
        Assert.assertNull(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getIntentList() throws Exception {
        List<Intent> result = climateNavTempPopup.getIntentList();
        Assert.assertNull(result);
    }
}