/**
 * @file       RadioUtilsTest.java
 * @brief      This file contains test implementation of RadioUtils class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Gokul
 */
package com.mitsubishielectric.ahu.app.media.common.utilities;

import android.content.Context;
import android.view.Display;
import android.view.WindowManager;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.TabIndex.INVALID;
import static org.mockito.ArgumentMatchers.anyInt;

/**
 * @brief Class contains the JUnit test cases for RadioUtilsTest class.
 * All the test cases for methods in the DabGenrePtyDataTest is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioUtils.class})

public class RadioUtilsTest {

    /**
     * Mock instance of RadioUtils class
     */
    @Mock
    RadioUtils mRadioUtils;
    /**
     * Mock instance of StationInfo
     */
    @Mock
    StationInfo mStationInfo;

    /**
     * Mock instance of PresetInfo
     */
    @Mock
    PresetInfo mPresetInfo;

    @Mock
    Context mContext;

    /**
     * @brief Method for set up testing
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }


    @Test
    public void test_getFreqForStationInfo_non_null() {
       Assert.assertNotNull(RadioUtils.getFreqForStationInfo(mStationInfo));
    }

    @Test
    public void test_getFreqForPresetInfo_non_null() {
        Assert.assertNotNull(RadioUtils.getFreqForPresetInfo(mPresetInfo));
    }

   @Test
    public void test_textWrapper_non_null() {
       Assert.assertNotNull(RadioUtils.textWrapper("abc",2));
   }

    @Test
    public void test_textWrapper_char_four() {
        Assert.assertNotNull(RadioUtils.textWrapper("abc",4));
    }

   /**
    * @brief Method to test getCountryCode().
    */

    @Test
    public void test_getCountryCode_non_null() {
        Assert.assertNotNull(RadioUtils.getCountryCode());
    }
    /**
     * @brief Method to test isShortLabelSupportedRegion().
     */
    @Test
    public void test_isShortLabelSupportedRegion_true() {
        Assert.assertTrue(RadioUtils.isShortLabelSupportedRegion(RadioConstants.ProxiCountryCodeRow
                .UNITED_ARAB_EMIRATES));
        Assert.assertTrue(RadioUtils.isShortLabelSupportedRegion(RadioConstants.ProxiCountryCodeRow
                .SAUDI_ARABIA));
    }

    /**
     * @brief Method to test isShortLabelSupportedRegion().
     */
    @Test
    public void test_isShortLabelSupportedRegion_false() {
        Assert.assertFalse(RadioUtils.isShortLabelSupportedRegion(1));
    }


    /**
     * @brief Method to test getBankScrollButtonIndex().
     */
    @Test
    public void test_getBankScrollButtonIndex_all_presets_true() {
    RadioUtils.getBankScrollButtonIndex(mContext,
            MediaStringConstants.RADIO_BROWSE_ALL_PRESETS,
            RadioConstants.Band.BAND_FM,
            RadioConstants.fm2Proxy.FM2_PROXY_PRESENT);
    }

    /**
     * @brief Method to test getBankScrollButtonIndex().
     */
    @Test
    public void test_getBankScrollButtonIndex_all_presets_false() {
        RadioUtils.getBankScrollButtonIndex(mContext,
                MediaStringConstants.RADIO_BROWSE_ALL_PRESETS,
                RadioConstants.Band.BAND_FM,
                RadioConstants.fm2Proxy.FM2_PROXY_PRESENT);
    }

    /**
     * @brief Method to test getBankScrollButtonIndex().
     */
    @Test
    public void test_getBankScrollButtonIndex_browse_all_false() {
        WindowManager windowManager = Mockito.mock(WindowManager.class);
        Mockito.when(mContext.getSystemService(Context.WINDOW_SERVICE)).thenReturn(windowManager);
        Mockito.when(windowManager.getDefaultDisplay()).thenReturn(Mockito.mock(Display.class));
        RadioUtils.getBankScrollButtonIndex(mContext,
                MediaStringConstants.RADIO_BROWSE_ALL_STATIONS,
                INVALID,
                INVALID);
    }

    /**
     * @brief Method to test getBankScrollButtonIndex().
     */
    @Test
    public void test_getBankScrollButtonIndex_radio_sort_strength_false() {
        RadioUtils.getBankScrollButtonIndex(mContext,
                MediaStringConstants.RADIO_STATION_SORT_BY_STRENGTH,
                INVALID,
                INVALID);
    }

    /**
     * @brief Method to test getBankScrollButtonIndex().
     */
    @Test
    public void test_getBankScrollButtonIndex_radio_sort_frequency_false() {
        RadioUtils.getBankScrollButtonIndex(mContext,
                MediaStringConstants.RADIO_STATION_SORT_BY_FREQUENCY,
                INVALID,
                INVALID);
    }
}
