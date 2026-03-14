/**
 * @file        MediaServiceTest.java
 * @brief       This file contains the Junit test cases for MediaService class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */
package com.mitsubishielectric.ahu.appservice.mediaservice;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.driverdistraction.DriverDistractionManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for MediaService class.
 * All the test cases for methods in the MediaService is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ExtSrvManager.class, DriverDistractionManager.class,
        ContextWrapper.class, Context.class, LogUtility.class})
public class MediaServiceTest {

    /**
     * Instance of MediaService.
     */
    private MediaService mMediaService;

    /**
     * Instance of Intent.
     */
    @Mock
    private Intent mIntent;

    /**
     * Instance of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Instance of ExtSrvManager.
     */
    @Mock
    private ExtSrvManager mExtSrvManager;

    /**
     * Instance of ExtSrvManager.
     */
    @Mock
    private ContextWrapper mContextWrapper;

    /**
     * Mock of ISourceNotifications class.
     */
    @Mock
    private BroadcastReceiver mLocaleObserver;

    /**
     * Mock of ISourceNotifications class.
     */
    @Mock
    private ServiceConnection mExtSrvMgrConnection;

    /**
     * Instance of Bundle.
     */
    @Mock
    private Bundle mBundle;

    /**
     * Instance of DriverDistractionManager.
     */
    @Mock
    DriverDistractionManager mDriverDistractionManager;

    /**
     * Instance of MediaServiceManager.
     */
    private MediaServiceManager mMediaServiceManager;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(DriverDistractionManager.class);
        PowerMockito.mockStatic(ContextWrapper.class);
        MediaServiceManager mediaServiceManager = mock(MediaServiceManager.class);
        mLocaleObserver = mock(BroadcastReceiver.class);
        mExtSrvMgrConnection = mock(ServiceConnection.class);
        Whitebox.setInternalState(MediaServiceManager.class, "MEDIA_SERVICE_MANAGER", mediaServiceManager);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(DriverDistractionManager.getInstance()).thenReturn(mDriverDistractionManager);
        when(mContextWrapper.getApplicationContext()).thenReturn(mContext);
        mMediaService = spy(MediaService.class);
        when(mMediaService.getApplicationContext()).thenReturn(mContext);
    }

    /**
     * @brief Method to test onCreate.
     */
    @Test
    public void test_onCreate() throws Exception {
        mMediaService.onCreate();

    }

    /**
     * @brief Method to test onStartCommand.
     */
    @Test
    public void test_onStartCommand() {
        assertEquals(Service.START_STICKY, mMediaService.onStartCommand(mIntent, 5, 6));
    }

    /**
     * @brief Method to test onBind.
     */
    @Test
    public void test_onBind() {
        assertNotNull(mMediaService.onBind(mIntent));
    }

    /**
     * @brief Method to test onDestroy.
     */
    @Test
    public void test_onDestroy() {
        mMediaService.onDestroy();
    }

    /**
     * @brief Test case for onServiceConnected method
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        ServiceConnection connection = Whitebox.getInternalState(mMediaService, "mExtSrvMgrConnection");
        connection.onServiceConnected(mock(ComponentName.class), mock(IBinder.class));
    }

    /**
     * @brief Test case for onServiceDisConnected method
     */
    @Test
    public void test_onServiceDisConnected() throws Exception {
        ServiceConnection connection = Whitebox.getInternalState(mMediaService, "mExtSrvMgrConnection");
        connection.onServiceDisconnected(mock(ComponentName.class));
    }

    /**
     * @brief Test case for onReceive method
     */
    @Test
    public void test_onReceive() throws Exception {
        BroadcastReceiver receiver = Whitebox.getInternalState(mMediaService, "mExtSrvMgnBroadcastReceiver");
        IBinder iBinder = mock(IBinder.class);
        Bundle bundle = mock(Bundle.class);
        when(mIntent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.ESM_SERVICE)).thenReturn(iBinder);
        receiver.onReceive(mContext, mIntent);
    }

    /**
     * @brief Test case for onReceive method
     */
    @Test
    public void test_onReceive_for_Esm_Broadcast() throws Exception {
        BroadcastReceiver receiver = Whitebox.getInternalState(mMediaService, "mEsmBroadcastReceiver");
        IBinder iBinder = mock(IBinder.class);
        Bundle bundle = mock(Bundle.class);
        when(mIntent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.ESM_SERVICE)).thenReturn(iBinder);
        receiver.onReceive(mContext, mIntent);
    }

    /**
     * @brief Test case for fwServiceCrashReceiver method
     */
    @Test
    public void testFwServiceCrashReceiver() throws Exception {

        when(mIntent.getExtras()).thenReturn(mBundle);
        when(mIntent.hasExtra(Const.AUDIO_MODE_MANAGER)).thenReturn(true);
        when(mIntent.hasExtra(Const.CPU_COM_SERVICE)).thenReturn(true);
        when(mIntent.hasExtra(Const.ESM_SERVICE)).thenReturn(true);
        when(mIntent.hasExtra(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)).thenReturn(true);
        when(mIntent.hasExtra(Const.CMS_SERVICE)).thenReturn(true);
        when(mIntent.hasExtra(Const.AUDIO_MODE_SERVICE)).thenReturn(true);
        when(mIntent.hasExtra(Const.EXTERNAL_INPUT_KEY_SERVICE)).thenReturn(true);
        when(mIntent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(true);
        Whitebox.invokeMethod(mMediaService, "fwServiceCrashReceiver", mIntent);
    }

    /**
     * @brief Test case for fwServiceCrashReceiver method
     */
    @Test
    public void testFwServiceCrashReceiver_else() throws Exception {
        when(mIntent.getExtras()).thenReturn(null);
        Whitebox.invokeMethod(mMediaService, "fwServiceCrashReceiver", mIntent);
        Whitebox.invokeMethod(mMediaService, "fwServiceCrashReceiver", null);
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mMediaService.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Testcase for test_onConfigurationChanged method
     */
    @Test
    public void test_onConfigurationChanged() {
        Configuration newConfig = mock(Configuration.class, "newConfig");
        mMediaService.onConfigurationChanged(newConfig);
    }

    /**
     * @brief Testcase for test_registerAppDrawerChange method
     */
    @Test
    public void test_registerAppDrawerChange() throws Exception {
        Whitebox.setInternalState(mMediaService, "mAppDrawerObserver", (Object) null);
        Whitebox.invokeMethod(mMediaService, "registerAppDrawerChange");
        BroadcastReceiver receiver = Whitebox.getInternalState(mMediaService, "mAppDrawerObserver");
        when(mIntent.getAction()).thenReturn(Constants.APP_DRAWER_ACTION_SWITCH_SOURCE);
        when(mIntent.getExtras()).thenReturn(mBundle);
        when(mIntent.hasExtra(Constants.SOURCE_SWITCH_BUNDLE_KEY)).thenReturn(true);
        receiver.onReceive(mContext, mIntent);
    }

    /**
     * @brief Testcase for test_registerForLocaleChange method
     */
    @Test
    public void test_registerForLocaleChange() throws Exception {
        Whitebox.setInternalState(mMediaService, "mLocaleObserver", (Object) null);
        Whitebox.invokeMethod(mMediaService, "registerForLocaleChange");
        BroadcastReceiver receiver = Whitebox.getInternalState(mMediaService, "mLocaleObserver");
        receiver.onReceive(mContext, mIntent);
    }

    /**
     * @brief Testcase for test_bindExtendedService method
     */
    @Test
    public void test_bindExtendedService() throws Exception {
        Whitebox.setInternalState(mMediaService, "mExtSrvMgrConnection", mExtSrvMgrConnection);
        when(mContext.bindService(any(), any(), anyInt())).thenReturn(true);
        Whitebox.invokeMethod(mMediaService, "bindExtendedService");
    }

}
