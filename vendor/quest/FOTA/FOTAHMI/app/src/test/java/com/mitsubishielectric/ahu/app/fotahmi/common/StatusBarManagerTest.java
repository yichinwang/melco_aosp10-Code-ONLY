/**
 * @file StatusBarManagerTest.java
 * @brief Test class for StatusBarManager
 * @copyright COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Subin Suresh
 */

package com.mitsubishielectric.ahu.app.fotahmi.common;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;
import android.content.pm.PackageManager;

import com.mitsubishielectric.ahu.app.fotahmi.domain.model.DriverDistractionModel;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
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
@PrepareForTest({LogUtility.class,StatusBarSupport.class, VehicleConfigManager.class, DriverDistractionModel.class, PackageManager.class, ResourceHandler.class, ScreenResolution.class})
public class StatusBarManagerTest{


    @Mock
    LogUtility mLogUtility;

    @Mock
    StatusBarManager statusBarManager;

    @Mock
    Context context;

    @Mock
    StatusBarSupport statusBarSupport;


    @Before
    public void setUp() throws Exception {

        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PackageManager.class);
        PowerMockito.mockStatic(ResourceHandler.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.mockStatic(StatusBarSupport.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        context = mock(Context.class);
        when(StatusBarSupport.getInstance(context)).thenReturn(statusBarSupport);
        statusBarManager = StatusBarManager.getInstance(context);
    }

    @Test
    public void test_addTbmUpdateStatus() throws Exception{
        statusBarManager.addTbmUpdateStatus();
    }

    @Test
    public void test_hideTbmUpdateStatus() throws Exception{
        statusBarManager.hideTbmUpdateStatus();
    }

}