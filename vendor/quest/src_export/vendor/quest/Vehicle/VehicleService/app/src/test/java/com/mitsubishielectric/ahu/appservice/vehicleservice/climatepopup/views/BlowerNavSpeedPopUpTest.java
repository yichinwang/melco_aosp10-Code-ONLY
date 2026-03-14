/**
 * @file      ClimateNavOffOnPopup.java
 * @brief     This is class for climate power view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.content.Intent;
import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;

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
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @breif Method to update the climate blower view.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({BlowerNavSpeedPopUpBuilder.class, BlowerNavSpeedViewBuilder.class,
        ClimatePopupUtil.class})
public class BlowerNavSpeedPopUpTest {

    /**
     * Instance of the class.
     */
    @Mock
    ExtPopupReqInfo mReqInfo;

    /**
     * Instance of the class.
     */
    @Mock
    BlowerNavSpeedViewBuilder mBlowerProgressView;

    /**
     * Instance of the class.
     */
    BlowerNavSpeedPopUpBuilder blowerNavSpeedPopUp;

    /**
     * setup of the class.
     */
    @Before
    public void setUp() throws Exception {
        blowerNavSpeedPopUp = Whitebox.newInstance(BlowerNavSpeedPopUpBuilder.class);
        mBlowerProgressView = mock(BlowerNavSpeedViewBuilder.class);
        Field f = BlowerNavSpeedPopUpBuilder.class.getDeclaredField("mBlowerProgressView");
        f.setAccessible(true);
        f.set(blowerNavSpeedPopUp, mBlowerProgressView);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_isSupportedValueType() throws Exception {
        boolean result = blowerNavSpeedPopUp.isSupportedValueType(0);
        Assert.assertFalse(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_updateBlowerSpeedBitmap() throws Exception {

        Bundle mBundle=mock(Bundle.class);
       when(mBlowerProgressView.getBlowerSpeedUpdate(0,0)).thenReturn(mBundle);
        Bundle result = blowerNavSpeedPopUp.updateBlowerSpeedBitmap(0,0);

    }


}