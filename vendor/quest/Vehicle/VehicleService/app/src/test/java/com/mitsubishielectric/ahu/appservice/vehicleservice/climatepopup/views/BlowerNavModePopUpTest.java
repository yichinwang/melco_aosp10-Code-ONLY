/**
 * @file      BlowerNavModePopUp.java
 * @brief     This is class for climate temp view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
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
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.List;

/**
 * @breif Method to update the climate temp popup view.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({BlowerNavModePopUpBuilder.class, BlowerNavModeViewBuilder.class,
        ClimatePopupUtil.class})
public class BlowerNavModePopUpTest {

    /**
     * Instance of the class.
     */
    @Mock
    BlowerNavModeViewBuilder mBlowerModeView;

    /**
     * Instance of the class.
     */
    BlowerNavModePopUpBuilder mBlowerNavModePopUp;

    /**
     * setup of the class.
     */
    @Before
    public void setUp() throws Exception {
        mBlowerNavModePopUp = Whitebox.newInstance(BlowerNavModePopUpBuilder.class);
        mBlowerModeView = Whitebox.newInstance(BlowerNavModeViewBuilder.class);
        Field f = BlowerNavModePopUpBuilder.class.getDeclaredField("mBlowerModeView");
        f.setAccessible(true);
        f.set(mBlowerNavModePopUp, mBlowerModeView);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_isSupportedValueType() throws Exception {
        boolean result = mBlowerNavModePopUp.isSupportedValueType(0);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_updateBlowerModeBitmap() throws Exception {

        Bundle result = mBlowerNavModePopUp.updateBlowerModeBitmap(10,1);

    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test(expected = Exception.class)
    public void test_updateBlowerSpeedBitmap() throws Exception {
        Bundle result = mBlowerNavModePopUp.updateBlowerSpeedBitmap(10,0);

    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getIntentList() throws Exception {
        List<Intent> result = mBlowerNavModePopUp.getIntentList();
      //  Assert.assertNull(result);
    }
}