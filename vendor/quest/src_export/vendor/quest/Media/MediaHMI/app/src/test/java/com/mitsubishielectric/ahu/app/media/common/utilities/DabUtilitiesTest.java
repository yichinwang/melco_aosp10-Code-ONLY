/**
 * @file       DabUtilitiesTest.java
 * @brief      This file contains test implementation of DabUtilitiesTest class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Aysha Thasneem G
 */
package com.mitsubishielectric.ahu.app.media.common.utilities;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.renderscript.Allocation;
import android.renderscript.ScriptIntrinsicBlur;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.util.Calendar;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Test for DabUtilities class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({DabUtilities.class, ScriptIntrinsicBlur.class, Bitmap.class, Allocation.class})
public class DabUtilitiesTest {

    /**
     * Mock object for Context class
     */
    @Mock
    Context mContext;

    /**
     * Variable to store mock object of StationInfo.
     */
    @Mock
    private StationInfo mStationInfo;

    @Mock
    Bitmap bitmap = mock(Bitmap.class);



    @Before
    public void setup() throws Exception{
        Bitmap.Config config = Bitmap.Config.ARGB_8888;

        PowerMockito.mockStatic(Bitmap.class);
        PowerMockito.mockStatic(ScriptIntrinsicBlur.class);
        when(ScriptIntrinsicBlur.create(any(),any())).thenReturn(mock(ScriptIntrinsicBlur.class));
        PowerMockito.mockStatic(Allocation.class);
        when(Allocation.createFromBitmap(any(),any())).thenReturn(mock(Allocation.class));
        when(bitmap.getConfig()).thenReturn(mock(Bitmap.Config.class));
        when(Bitmap.createBitmap(bitmap.copy(config,true))).thenReturn(mock((Bitmap.class)));
    }

    /**
     * @brief Method to test getAnnouncementTypeEnableStatus()
     */
    @Test
    public void testGetAnnouncementTypeEnableStatus() throws Exception {
        boolean result = DabUtilities.getAnnouncementTypeEnableStatus();
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_getDabAnnouncementSettingsListFromResource() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        when(MediaUtils.getStringFromResource(mContext,0)).thenReturn("data");
        Assert.assertNotNull(DabUtilities.getDabAnnouncementSettingsListFromResource(mContext));
    }

    @Test
    public void test_getRadioSettingsListFromResource() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        when(MediaUtils.getStringFromResource(mContext,0)).thenReturn("data");
        Assert.assertNotNull(DabUtilities.getRadioSettingsListFromResource(mContext));
    }

    @Test
    public void test_getGenreListFromResource() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        when(MediaUtils.getStringFromResource(mContext,0)).thenReturn("data");
        Assert.assertNotNull(DabUtilities.getGenreListFromResource(mContext));
    }


    /**
     * @brief Method to test getGenreListFromResource()
     */
    @Test(expected = Exception.class)
    public void testGetGenreListFromResource() throws Exception {
        String[] result = DabUtilities.getGenreListFromResource(mContext);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test getDabAnnouncementSettingsListFromResource()
     */
    @Test(expected = Exception.class)
    public void testGetRadioSettingsList() throws Exception {
        String[] result = DabUtilities.getRadioSettingsListFromResource(mContext);
        Assert.assertNotNull(result);
    }
    /**
     * @brief Method to test getDabAnnouncementList()
     */
    @Test()
    public void test_getDabAnnouncementList() {
        List<Integer> result = DabUtilities.getDabAnnouncementList();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test getDabAnnouncementList()
     */
    @Test()
    public void test_getCalendarInstance() {
        com.mitsubishielectric.ahu.lib.radioserviceinterface
                .RadioCalendar radioCalendar = mock(com.mitsubishielectric.ahu.lib.radioserviceinterface
                .RadioCalendar.class);
        Calendar result = DabUtilities.getCalendarInstance(radioCalendar);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test blur.
     */
    @Test()
    public void test_blur() {
        DabUtilities.blur(bitmap, mContext);
    }
    /**
     * @brief Method to test getDabAnnouncementList()
     */
    @Test()
    public void test_getAbcCharArray() {
        StationInfo stationInfo = new StationInfo();
        char character = 'a';

        DabUtilities.normalisedChar(character);
    }

    /**
     * @brief Method to test isNormalisationRequiredString()
     */
    @Test()
    public void test_isNormalisationRequiredString() {
        Assert.assertTrue(DabUtilities.isNormalisationRequiredString('c'));
        Assert.assertFalse(DabUtilities.isNormalisationRequiredString('5'));
    }

    /**
     * @brief Method to test isNormalisationRequiredString()
     */
    @Test()
    public void test_isEpgListShown() {
        DabUtilities.setEpgListVisibilityStatus(true);
        Assert.assertTrue(DabUtilities.isEpgListShown());
    }

}
