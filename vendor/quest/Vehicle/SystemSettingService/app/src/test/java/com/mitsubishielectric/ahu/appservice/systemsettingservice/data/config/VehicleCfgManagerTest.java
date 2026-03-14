/**
 * @file       VehicleCfgManagerTest.java
 * @brief      This file contains the Junit test cases for VehicleCfgManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */


package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.config;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.IBinder;
import android.os.Looper;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Method;

/**
 * @brief Class contains the JUnit test cases for VehicleCfgManager class.
 * All the test cases for methods in the VehicleCfgManager is included in this class.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleCfgManager.class, VehicleConfigManager.class,VCString.class,VCByte.class, LogUtility.class})
@PowerMockIgnore("org.mockito.*")
public class VehicleCfgManagerTest {

    /**
     * Variable to store  object of vehicleCfgManager.
     */
    @InjectMocks
    private VehicleCfgManager mVehicleCfgManager;

    /**
     * Variable to store mocked instance of IBinder.
     */
    @Mock
    private IBinder mBinder;

    /**
     * Variable to store mocked instance of VehicleConfigManager.
     */
    @Mock
    private VehicleConfigManager mVehicleConfigManager;

    /**
     * Variable to store mocked instance of VehicleConfigManager.
     */
    @Mock
    private IVehicleCfgServiceListener mIVehicleCfgServiceListener;

    /**
     * Variable to store mocked instance of VCString.
     */
    @Mock
    private VCString mVCString;

    /**
     * Variable to store mocked instance of VCByte.
     */
    @Mock
    VCByte mVCByte;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        mVehicleConfigManager = mock(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenAnswer((Answer<VehicleConfigManager>) invocation -> mVehicleConfigManager);
        PowerMockito.mockStatic(VCString.class);
        mVCString = Mockito.mock(VCString.class);
        suppress(constructor(VCString.class, new Class[0]));
        PowerMockito.mockStatic(VCByte.class);
        mVCByte = Mockito.mock(VCByte.class);
        suppress(constructor(VCByte.class, new Class[0]));
        suppress(constructor(SystemSettingManager.class, new Class[0]));
    }

    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
        VehicleCfgManager result = VehicleCfgManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test getByte method.
     */
    @Test
    public void test_GetByte() {
        mockStatic(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenAnswer((Answer<VehicleConfigManager>) invocation -> mVehicleConfigManager);
        VCByte vcByte = mock(VCByte.class);
        mVehicleCfgManager.getByte("key",vcByte);
    }

    /**
     * @brief Method to test subscribeCfgListener(null) method.
     */
    @Test
    public void test_subscribeCfgListener_null() {
        mVehicleCfgManager.subscribeCfgListener(null);
    }

    /**
     * @brief Method to test subscribeCfgListener method.
     */
    @Test
    public void test_subscribeCfgListener() {
        mVehicleCfgManager.subscribeCfgListener(mIVehicleCfgServiceListener);
    }


    @Test
    public void testGetString() throws Exception{
        Method method = VehicleCfgManager.class.getDeclaredMethod("getString", String.class, VCString.class);
        method.setAccessible(true);
        method.invoke(mVehicleCfgManager, "key", mock(VCString.class));
    }

    @Test
    public void testNotifyBinderReceived() throws Exception{
        Method method = mVehicleCfgManager.getClass().getDeclaredMethod("notifyBinderReceived");
        method.setAccessible(true);
        method.invoke(mVehicleCfgManager);
    }

    @Test
    public void testGetConfigValue() throws Exception{
        VCString vehicleModelValue = mock(VCString.class);
        whenNew(VCString.class).withNoArguments().thenReturn(vehicleModelValue);
        String[] vehicles = new String[]{VsmServiceInterfaceConstants.VehicleModelString.TORO,
                VsmServiceInterfaceConstants.VehicleModelString.STRADA,
                VsmServiceInterfaceConstants.VehicleModelString.BEV,
                VsmServiceInterfaceConstants.VehicleModelString.G_CHEROKEE,
                VsmServiceInterfaceConstants.VehicleModelString.TORO_MCA,
                VsmServiceInterfaceConstants.VehicleModelString.RENEGADE,
                VsmServiceInterfaceConstants.VehicleModelString.DUCATO,
                VsmServiceInterfaceConstants.VehicleModelString.TIPO,
                VsmServiceInterfaceConstants.VehicleModelString.B_UV,
                VsmServiceInterfaceConstants.VehicleModelString.FASTBACK,
                VsmServiceInterfaceConstants.VehicleModelString.D_UV,
                VsmServiceInterfaceConstants.VehicleModelString.COMPASS,
                VsmServiceInterfaceConstants.VehicleModelString.PROMASTER,
                VsmServiceInterfaceConstants.VehicleModelString.DT,
                VsmServiceInterfaceConstants.VehicleModelString.DS,
                VsmServiceInterfaceConstants.VehicleModelString.HDCC,
                VsmServiceInterfaceConstants.VehicleModelString.RU,
        };
        for (String i : vehicles) {
            vehicleModelValue.value = i;
            Method method = mVehicleCfgManager.getClass().getDeclaredMethod("getConfigValue");
            method.setAccessible(true);
            method.invoke(mVehicleCfgManager);
        }

    }


}