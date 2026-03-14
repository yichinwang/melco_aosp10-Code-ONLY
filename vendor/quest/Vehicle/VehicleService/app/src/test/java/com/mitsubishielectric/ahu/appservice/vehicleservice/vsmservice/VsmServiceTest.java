/**
 * @file       VsmServiceTest.java
 * @brief      This file contains the Junit test cases for VsmService class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suvindas E
 */
package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import android.app.Service;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacService;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceInterface;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

/**
 * Test for VsmService class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VsmService.class,VsmServiceManager.class,LogUtility.class,})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class VsmServiceTest {

    /**
     * Variable to store object of VsmServiceManager
     */
    @Mock
    VsmServiceManager mVsmServiceManager;

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Variable to store object of IVsmServiceInterface
     */
    @Mock
    IVsmServiceInterface.Stub mCallback;

    /**
     * Variable to store object of VsmService
     */
    @InjectMocks
    VsmService vsmService;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(VsmServiceManager.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(VsmServiceManager.getInstance()).thenReturn(mVsmServiceManager);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLoggerInstance);

        vsmService = new VsmService();
    }

//    /**
//     * @brief Method to test Oncreate
//     */
//    @Test
//    public void testOnCreate() throws Exception {
//        vsmService.onCreate();
//    }
//
//    /**
//     * @brief Method to test StartCommand service.
//     */
//    @Test
//    public void testOnStartCommand() throws Exception {
//        vsmService.onCreate();
//        int result = vsmService.onStartCommand(null, 0, 0);
//        Assert.assertEquals(Service.START_REDELIVER_INTENT, result);
//    }
//
//    /**
//     * @brief Method to test bind service.
//     */
//    @Test
//    public void testOnBind() throws Exception {
//        IBinder result = vsmService.onBind(null);
//        Assert.assertNotNull(result);
//    }
}

