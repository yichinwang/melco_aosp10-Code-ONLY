/**
 * @file NormalRvcAppServiceTest.java
 * @brief This file contains the Junit test cases for NormalRvcAppService class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Revathy Surendran
 */
package com.mitsubishielectric.ahu.appservice.normalrvcappservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.common.Const;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * @brief Class contains the JUnit test cases for NormalRvcAppService class.
 * All the test cases for methods in the NormalRvcAppService is included in this class.
 */

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class NormalRvcAppServiceTest {

    /**
     * mock variable to store object of Intent.
     */
    @Mock
    Intent mIntent;
    /**
     * mock variable to store object of IBinder.
     */
    IBinder esmBinder;
    /**
     * mock variable to store object of Context.
     */
    @Mock
    Context mContext;
    @Mock
    BroadcastReceiver mReceiver;
    /**
     * variable to store object of NormalRvcAppService.
     */
    @InjectMocks
    private NormalRvcAppService mNormalRvcAppService;
    /**
     * variable to store object of NormalRvcAppServiceManager.
     */
    @Mock
    private NormalRvcAppServiceManager mNormalRvcAppServiceManager;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        mNormalRvcAppService = new NormalRvcAppService();
        MockitoAnnotations.initMocks(this);
        Whitebox.setInternalState(mNormalRvcAppService, "mAppDrawerObserver", mReceiver);
    }

    /**
     * @brief Method to test onCreate method.
     */
    @Test
    public void test_onCreate() throws NoSuchFieldException, IllegalAccessException {
        when(mNormalRvcAppService.getApplicationContext()).thenReturn(mContext);
        mNormalRvcAppService.onCreate();
        Whitebox.setInternalState(mNormalRvcAppService, "mAppDrawerObserver", (Object) null);
        mNormalRvcAppService.onCreate();
        BroadcastReceiver mReceiver = Whitebox.getInternalState(mNormalRvcAppService, "mAppDrawerObserver");
        mReceiver.onReceive(mContext, mIntent);
    }

    /**
     * @brief Method to test onBind method.
     */
    @Test(expected = NullPointerException.class)
    public void test_onBind() {
        mNormalRvcAppService.onBind(mIntent);
        assertNotNull(mNormalRvcAppService.onBind(mIntent));
    }

    /**
     * @brief Method to test fwServiceCrashReceiver method.
     */
    @Test
    public void test_fwServiceCrashReceiver() {
        mNormalRvcAppService.fwServiceCrashReceiver(mIntent);
    }

    /**
     * @brief Method to test onRegisteredToExtendedServiceManager method.
     */
    @Test(expected = RuntimeException.class)
    public void test_onRegisteredToExtendedServiceManager() {
        mNormalRvcAppService.onRegisteredToExtendedServiceManager();
    }

    /**
     * @brief Method to test registerToExtendedServiceManager method.
     */
    @Test(expected = NoSuchMethodError.class)
    public void test_registerToExtendedServiceManager() {
        when(mIntent.getExtras().getBinder(Const.ESM_SERVICE)).thenReturn(null);
        mNormalRvcAppService.registerToExtendedServiceManager(mIntent);
    }

    /**
     * @brief Method to test onStartCommand method.
     */
    @Test(expected = NullPointerException.class)
    public void test_onStartCommand() {
        assertEquals(Service.START_REDELIVER_INTENT, mNormalRvcAppService.onStartCommand(mIntent, 5, 6));
    }

    @Test(expected = NullPointerException.class)
    public void test_onDestroy() {
        Whitebox.setInternalState(mNormalRvcAppService, "mAppDrawerObserver", mReceiver);
        mNormalRvcAppService.onDestroy();
        Whitebox.setInternalState(mNormalRvcAppService, "mAppDrawerObserver", (Object) null);
        mNormalRvcAppService.onDestroy();
    }

    /**
     * @brief Method to test onConfigurationChanged method.
     */
    @Test
    public void test_onConfigurationChanged() {
        mNormalRvcAppService.onConfigurationChanged(mock(Configuration.class));
    }


}
