/**
 * @file ExternalInputKeyServiceInterfaceManager.java
 * @brief Test class for ExternalInputKeyServiceInterfaceManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anagha PV
 * */
package com.mitsubishielectric.ahu.app.engmode.external;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModePropertyPool;
import com.mitsubishielectric.ahu.app.engmode.ism.IsmManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DDControlDiagnosticManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.tomtom.navinfo.INavInfoListener;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * @brief Junit test class for the ExternalInputKeyServiceInterfaceManager .
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ExternalInputKeyServiceInterfaceManager.class,VehicleCfgManager.class,VehicleConfigManager.class
,ScreenResolution.class})
public class ExternalInputKeyServiceInterfaceManagerTest {

    /**
     * Variable to store instance of ExternalInputKeyServiceInterfaceManager .
     */
    @InjectMocks
    ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager;

    /**
     * Variable to store instance of VehicleConfigManager .
     */
    @Mock
    VehicleConfigManager mVehicleConfigManager;

    /**
     * Variable to store instance of ScreenResolution .
     */
    @Mock
    ScreenResolution mScreenResolution;

    /**
     * Variable to store instance of Context .
     */
    @Mock
    Context mContext;

    /**
     * Variable to store instance of ExternalInputKeyManager .
     */
    @Mock
    ExternalInputKeyManager mExtKeyManager;

    int screenSize;
    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        PowerMockito.suppress(MemberMatcher.constructor(IExternalInputKeyServiceListener.Stub.class));
        mExternalInputKeyServiceInterfaceManager= ExternalInputKeyServiceInterfaceManager.getInstance();
        PowerMockito.mockStatic(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
        when(mVehicleConfigManager.getString(any(),any())).thenReturn(1);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(mScreenResolution);
        when(mScreenResolution.getScreenSize()).thenReturn(1);

    }

    /**
     * @brief Method to check setContext.
     */
    @Test
    public void test_setContext() throws Exception {
        Context context = mock(Context.class);
        mExternalInputKeyServiceInterfaceManager.setContext(context);
    }

    /**
     * @brief Method to check subscribeExternalKeyPress.
     */
    @Test
    public void test_subscribeExternalKeyPress() throws Exception {
        when(ScreenResolution.getInstance(mContext)).thenReturn(mScreenResolution);
        mExternalInputKeyServiceInterfaceManager.subscribeExternalKeyPress();
    }

    /**
     * @brief Method to check unSubscribeExternalKeyPress.
     */
    @Test
    public void test_unSubscribeExternalKeyPress() throws Exception {
        Whitebox.setInternalState(mExternalInputKeyServiceInterfaceManager,"mExtKeyManager",mExtKeyManager);
        mExternalInputKeyServiceInterfaceManager.unSubscribeExternalKeyPress();
    }

    /**
     * @brief Method to check unSubscribeExternalKeyPress.
     */
    @Test
    public void test_unSubscribeExternalKeyPress_else() throws Exception {
        Whitebox.setInternalState(mExternalInputKeyServiceInterfaceManager,"mExtKeyManager",(Object[]) null);
        mExternalInputKeyServiceInterfaceManager.unSubscribeExternalKeyPress();
    }

    /**
     * @brief Method to check onKeyCB.
     */
    @Test
    public void test_onKeyCB() throws Exception {
        mExternalInputKeyServiceInterfaceManager.onKeyCB(1,1,1);
    }

    /**
     * @brief Method to check onKeyLongPressCB.
     */
    @Test
    public void test_onKeyLongPressCB() throws Exception {
        mExternalInputKeyServiceInterfaceManager.onKeyLongPressCB(1);
    }

    /**
     * @brief Method to check onKeyShortPressCB.
     */
    @Test
    public void test_onKeyShortPressCB() throws Exception {
        mExternalInputKeyServiceInterfaceManager.onKeyShortPressCB(1);
    }

    /**
     * @brief Method to check getScreenSize.
     */
    @Test
    public void test_getScreenSize() throws Exception {
        Whitebox.invokeMethod(mExternalInputKeyServiceInterfaceManager,"getScreenSize");
    }

    /**
     * @brief Method to check getVehicleModelName.
     */
    @Test
    public void test_getVehicleModelName() throws Exception {
        Whitebox.invokeMethod(mExternalInputKeyServiceInterfaceManager,"getVehicleModelName");
    }

}