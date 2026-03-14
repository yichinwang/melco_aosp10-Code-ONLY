/**
 * @file FotaUtilitiesTest.java
 * @brief Test class for FotaUtilities
 * @copyright COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Subin Suresh
 */
package com.mitsubishielectric.ahu.app.fotahmi.common;

import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;

import com.mitsubishielectric.ahu.app.fotahmi.domain.model.DriverDistractionModel;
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
@PrepareForTest({LogUtility.class, VehicleConfigManager.class, DriverDistractionModel.class, PackageManager.class, ResourceHandler.class, ScreenResolution.class})
public class FotaUtilitiesTest extends TestCase {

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
        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID))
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
        FotaUtilities.getResourceString(context, "test");
    }

    @Test
    public void test_getResourceDrawable() throws Exception {
        Context context = mock(Context.class);
        when(ResourceHandler.getDrawableImage(context, "test")).thenReturn(mock(Drawable.class));
        FotaUtilities.getResourceDrawable(context, "test");
    }

    @Test
    public void test_getScreenSize_if() throws Exception {
        Context context = mock(Context.class);
        when(ScreenResolution.getInstance(context)).thenReturn(mock(ScreenResolution.class));
        FotaUtilities.getScreenSize(context);
    }

    @Test
    public void test_getScreenSize_else() throws Exception {
        Context context = mock(Context.class);
        when(ScreenResolution.getInstance(context)).thenReturn(null);
        FotaUtilities.getScreenSize(context);
    }

    @Test
    public void test_getMethodForProgressBarColourChange() throws Exception {
        FotaUtilities.getMethodForProgressBarColourChange("test");
    }

    @Test
    public void test_isEightPointFourOrTenPointOneVariant_if() throws Exception {
        Context context = mock(Context.class);
        ScreenResolution screenResolution = mock(ScreenResolution.class);
        when(ScreenResolution.getInstance(context)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE);

        FotaUtilities.isEightPointFourOrTenPointOneVariant(context);
    }

    @Test
    public void test_isEightPointFourOrTenPointOneVariant_else() throws Exception {
        Context context = mock(Context.class);
        when(ScreenResolution.getInstance(context)).thenReturn(null);

        FotaUtilities.isEightPointFourOrTenPointOneVariant(context);
    }

    @Test
    public void test_getCanArchitecture() throws Exception {
        VehicleConfigManager vehicleConfigManager = mock(VehicleConfigManager.class);
        VCByte canArch = new VCByte();
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        when(vehicleConfigManager.getByte(FotaHmiConstants.PROXI_CAN_ARCHI_CODE, canArch)).thenReturn(Error.ERR_SUCCESS);
        FotaUtilities.getCanArchitecture();
    }

    @Test
    public void test_getCountryCodeForPNetArch() throws Exception {
        VehicleConfigManager vehicleConfigManager = mock(VehicleConfigManager.class);
        VCByte mCountryCode = new VCByte();
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        when(vehicleConfigManager.getByte(FotaHmiConstants.PROXI_CAN_ARCHI_CODE, mCountryCode)).thenReturn(Error.ERR_SUCCESS);

        FotaUtilities.getCountryCodeForPNetArch();
    }

}