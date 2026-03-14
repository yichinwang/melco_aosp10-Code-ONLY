/**
 * @file        UserClickProjectionTest.java
 * @brief       This file is for JUNIT testcases of UserClickProjection
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Binet B
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.bluetooth.BluetoothDevice;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

import static org.mockito.Mockito.*;

/*
 *@brief   This class is for JUNIT testcases of  UserClickProjection.
 */
@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class})
public class UserClickProjectionTest {

    @Rule
    public PowerMockRule rule = new PowerMockRule();
    @Mock
    LogUtility mLogUtility;
    /**
     * Instance of UserClickProjection
     */


    UserClickProjection userClickProjection;

    /**
     * Instance of DeviceData
     */

    private DeviceData mDeviceData;

    private BluetoothDevice mDevice;

    /**
     * @brief This method will run to
     *         initialise the member variables before running test
     */

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);

        int profileType = DeviceConstants.PROFILE_CAR_PLAY;
        Set<String> mCapabilities = new HashSet<>();
        mCapabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);
        userClickProjection = new UserClickProjection(mDeviceData,profileType,DeviceServiceConstants.Capability.ANDROID_AUTO);
    }

    /**
     * @brief Method to test UserClickProjection() with capabilities null
     */
    @Test
    public  void test_UserClickProjection_capabilitiesNull() {
        int profileType = DeviceConstants.PROFILE_CAR_PLAY;
        userClickProjection = new UserClickProjection(mDeviceData,profileType,null);
    }

    /**
     * @brief Method to test getDeviceData()
     */
    @Test
    public  void test_getDeviceData() {
        userClickProjection.getDeviceData();
    }

    /**
     * @brief Method to test getProfileType()
     */
    @Test
    public  void test_getProfileType() {
        userClickProjection.getProfileType();
    }

    /**
     * @brief Method to test getRequestType()
     */
    @Test
    public  void test_getRequestType() {
        userClickProjection.getRequestType();
    }

}
