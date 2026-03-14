/**
 * @file WifiClientSettingsUtilitiesTest.java
 * @brief test class for WifiClientSettingsUtilities.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Binet B
 */


package com.mitsubishielectric.ahu.app.wificlientsettings.common;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.text.Editable;

import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view.IKeyBoardListener;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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

public class WifiClientSettingsUtilitiesTest {


    @Mock
    Context context;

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
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
    }


    @Test
    public void test_getResourceString() throws Exception {
        Resources resources = mock(Resources.class);
        PowerMockito.when(context.getResources()).thenReturn(resources);
        PowerMockito.when(resources.getIdentifier("resourceName", "string",
                "hmi.common.resources")).thenReturn(1);
        WifiClientSettingsUtilities.getResourceString(context, "resourceName");
    }

    @Test
    public void test_getResourceDrawable() throws Exception {
        Context context = mock(Context.class);
        PowerMockito.when(ResourceHandler.getDrawableImage(context, "resourceName")).thenReturn(mock(Drawable.class));
        WifiClientSettingsUtilities.getResourceDrawable(context, "resourceName");
    }

    @Test
    public void test_getResourceImageDrawable() throws Exception {
        Resources resources = mock(Resources.class);
        PowerMockito.when(context.getResources()).thenReturn(resources);
        when(resources.getDrawable(1, null)).thenReturn(mock(Drawable.class));
        WifiClientSettingsUtilities.getResourceImageDrawable(context, 1);
    }

    @Test
    public void test_convertFloatFromDimen_if() throws Exception {
        Resources resources = mock(Resources.class);
        PowerMockito.when(context.getResources()).thenReturn(resources);
        WifiClientSettingsUtilities.convertFloatFromDimen(context, 1);
    }

    @Test
    public void test_convertFloatFromDimen_else() throws Exception {
        Resources resources = mock(Resources.class);
        PowerMockito.when(context.getResources()).thenReturn(resources);
        WifiClientSettingsUtilities.convertFloatFromDimen(null, 1);
    }

    @Test
    public void test_getScreenSize_if() throws Exception {
        Context context = mock(Context.class);
        PowerMockito.when(ScreenResolution.getInstance(context)).thenReturn(mock(ScreenResolution.class));
        WifiClientSettingsUtilities.getScreenSize(context);
    }

    @Test
    public void test_getScreenSize_else() throws Exception {
        Context context = mock(Context.class);
        PowerMockito.when(ScreenResolution.getInstance(context)).thenReturn(null);
        WifiClientSettingsUtilities.getScreenSize(context);
    }

    @Test
    public void test_getCountryCode() throws Exception {
        VehicleConfigManager vehicleConfigManager = mock(VehicleConfigManager.class);
        VCByte mCountryCode = new VCByte();
        PowerMockito.when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        PowerMockito.when(vehicleConfigManager.getByte(WifiClientSettingsHmiConstants.PROXI_CAN_ARCHI_CODE, mCountryCode)).thenReturn(Error.ERR_SUCCESS);

        WifiClientSettingsUtilities.getCountryCode();
    }

    @Test
    public void test_isEightPointFourOrTenPointOneVariant_if() throws Exception {
        Context context = mock(Context.class);
        ScreenResolution screenResolution = mock(ScreenResolution.class);
        PowerMockito.when(ScreenResolution.getInstance(context)).thenReturn(screenResolution);
        PowerMockito.when(screenResolution.getScreenSize()).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE);

        WifiClientSettingsUtilities.isEightPointFourOrTenPointOneVariant(context);
    }

    @Test
    public void test_isEightPointFourOrTenPointOneVariant_else() throws Exception {
        Context context = mock(Context.class);
        PowerMockito.when(ScreenResolution.getInstance(context)).thenReturn(null);

        WifiClientSettingsUtilities.isEightPointFourOrTenPointOneVariant(context);
    }


    @Test
    public void test_isTenPointOneP() throws Exception {
        context = mock(Context.class);
        ScreenResolution screenResolution = mock(ScreenResolution.class);
        PowerMockito.when(ScreenResolution.getInstance(context)).thenReturn(screenResolution);

        WifiClientSettingsUtilities.isTenPointOneP(context);
    }

    @Test
    public void test_getVehicleModel() {
        VehicleConfigManager vehicleConfigManager = mock(VehicleConfigManager.class);
        VCByte mCountryCode = new VCByte();
        PowerMockito.when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        PowerMockito.when(vehicleConfigManager.getByte(WifiClientSettingsHmiConstants.PROXI_CAN_ARCHI_CODE, mCountryCode)).thenReturn(Error.ERR_SUCCESS);

        WifiClientSettingsUtilities.getVehicleModel();
    }

    @Test
    public void test_beforeTextChanged() {
        WifiClientSettingsUtilities.WifiClientSettingsTextWatcher wifiClientSettingsTextWatcher = new WifiClientSettingsUtilities.WifiClientSettingsTextWatcher();
        wifiClientSettingsTextWatcher.beforeTextChanged(mock(CharSequence.class), 1, 1, 1);
    }

    @Test
    public void test_onTextChanged() {
        WifiClientSettingsUtilities.WifiClientSettingsTextWatcher wifiClientSettingsTextWatcher = new WifiClientSettingsUtilities.WifiClientSettingsTextWatcher();
        wifiClientSettingsTextWatcher.onTextChanged(mock(CharSequence.class), 1, 1, 1);
    }

    @Test
    public void test_afterTextChanged() {
        WifiClientSettingsUtilities.WifiClientSettingsTextWatcher wifiClientSettingsTextWatcher = new WifiClientSettingsUtilities.WifiClientSettingsTextWatcher();
        Editable editable = mock(Editable.class);
        wifiClientSettingsTextWatcher.setmKeyBoardListener(mock(IKeyBoardListener.class));

        when(editable.length()).thenReturn(0);
        wifiClientSettingsTextWatcher.afterTextChanged(editable);

        wifiClientSettingsTextWatcher.setmKeyBoardListener(mock(IKeyBoardListener.class));
        when(editable.length()).thenReturn(10);
        wifiClientSettingsTextWatcher.afterTextChanged(editable);
    }

    @Test
    public void test_getCanArchitecture() throws Exception {
        VehicleConfigManager vehicleConfigManager = mock(VehicleConfigManager.class);
        VCByte canArch = new VCByte();
        PowerMockito.when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        PowerMockito.when(vehicleConfigManager.getByte(WifiClientSettingsHmiConstants.PROXI_CAN_ARCHI_CODE, canArch)).thenReturn(Error.ERR_SUCCESS);
        WifiClientSettingsUtilities.getCanArchitecture();
    }

    @Test
    public void test_getCountryCodeForPNetArch() throws Exception {
        VehicleConfigManager vehicleConfigManager = mock(VehicleConfigManager.class);
        VCByte mCountryCode = new VCByte();
        PowerMockito.when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        PowerMockito.when(vehicleConfigManager.getByte(WifiClientSettingsHmiConstants.PROXI_CAN_ARCHI_CODE, mCountryCode)).thenReturn(Error.ERR_SUCCESS);

        WifiClientSettingsUtilities.getCountryCodeForPNetArch();
    }

}
