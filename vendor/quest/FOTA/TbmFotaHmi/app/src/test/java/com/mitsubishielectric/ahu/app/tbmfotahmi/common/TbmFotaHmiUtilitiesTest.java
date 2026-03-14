/**
 * @file TbmFotaHmiUtilitiesTest.java
 * @brief Test class for TbmFotaHmiUtilities
 * @copyright COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Subin Suresh
 */
package com.mitsubishielectric.ahu.app.tbmfotahmi.common;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;

import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, VehicleConfigManager.class, PackageManager.class, ResourceHandler.class, ScreenResolution.class})
public class TbmFotaHmiUtilitiesTest extends TestCase {

    @Mock
    LogUtility mLogUtility;


    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException, InstantiationException {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PackageManager.class);
        PowerMockito.mockStatic(ResourceHandler.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);

/*        Field field  = driverDistractionModel.getClass().getDeclaredField("mDdServiceInterface");
        field.setAccessible(true);
        field.set(driverDistractionModel,mock(DdServiceInterface.class));*/


    }

    @Test
    public void test_getResourceString() throws Exception {
        Context context = mock(Context.class);
        Resources resources = mock(Resources.class);
        when(context.getResources()).thenReturn(resources);
        when(resources.getIdentifier("test", "string",
                "hmi.common.resources")).thenReturn(1);
        TbmFotaHmiUtilities.getResourceString(context, "test");
    }

    @Test
    public void test_getResourceDrawable() throws Exception {
        Context context = mock(Context.class);
        when(ResourceHandler.getDrawableImage(context, "test")).thenReturn(mock(Drawable.class));
        TbmFotaHmiUtilities.getResourceDrawable(context, "test");
    }

    @Test
    public void test_getScreenSize_if() throws Exception {
        Context context = mock(Context.class);
        when(ScreenResolution.getInstance(context)).thenReturn(mock(ScreenResolution.class));
        TbmFotaHmiUtilities.getScreenSize(context);
    }

    @Test
    public void test_getScreenSize_else() throws Exception {
        Context context = mock(Context.class);
        when(ScreenResolution.getInstance(context)).thenReturn(null);
        TbmFotaHmiUtilities.getScreenSize(context);
    }

    @Test
    public void test_getMethodForProgressBarColourChange() throws Exception {
        TbmFotaHmiUtilities.getMethodForProgressBarColourChange("test");
    }

    @Test
    public void test_isEightPointFourOrTenPointOneVariant_if() throws Exception {
        Context context = mock(Context.class);
        ScreenResolution screenResolution = mock(ScreenResolution.class);
        when(ScreenResolution.getInstance(context)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE);

        TbmFotaHmiUtilities.isEightPointFourOrTenPointOneVariant(context);
    }

    @Test
    public void test_isEightPointFourOrTenPointOneVariant_else() throws Exception {
        Context context = mock(Context.class);
        when(ScreenResolution.getInstance(context)).thenReturn(null);

        TbmFotaHmiUtilities.isEightPointFourOrTenPointOneVariant(context);
    }



}