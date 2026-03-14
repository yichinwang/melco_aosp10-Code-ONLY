/**
 * @file        MediaServiceCallbackTest.java
 * @brief       This file contains the Junit test cases for MediaServiceCallback class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.stub;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.aux.AuxManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.driverdistraction.DriverDistractionManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.factory.SourceFactory;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.PersonalAccountListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaInfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaUtils;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.VehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaDiagInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaListener;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaSettingsInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaSettingsListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static junit.framework.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Class contains the JUnit test cases for MediaServiceCallback class.
 * All the test cases for methods in the MediaServiceCallback is included in this class.
 */
@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility")
@PrepareForTest({LogUtility.class, AuxManager.class, MediaServiceManager.class,
        MediaUtils.class, ICpuComServiceListener.Stub.class, SourceFactory.class,
        DriverDistractionManager.class, MediaInfotainmentStateManager.class,
        IVehiclePowerServiceListener.class, IVehiclePowerServiceListener.Stub.class,
        IExternalInputKeyServiceListener.Stub.class})
public class MediaServiceCallbackTest {

    /**
     * Instance of MediaServiceCallback
     */
    private MediaServiceCallback mMediaServiceCallback;

    /**
     * Instance of Context
     */
    @Mock
    private Context mContext;

    /**
     * Instance of IMediaListener
     */
    @Mock
    private IMediaListener mMediaListener;

    /**
     * Instance of MediaServiceManager
     */
    private MediaServiceManager mMediaServiceManager;

    /**
     * Instance of IMediaSettingsListener
     */
    @Mock
    private IMediaSettingsListener mediaSettingsListener;

    /**
     * @brief Method to initialise all object
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        PowerMockito.mockStatic(DriverDistractionManager.class);
        PowerMockito.mockStatic(MediaInfotainmentStateManager.class);
        PowerMockito.mockStatic(IVehiclePowerServiceListener.class);
        PowerMockito.mockStatic(IVehiclePowerServiceListener.Stub.class);
        PowerMockito.mockStatic(IPersonalAccountListener.Stub.class);
        PowerMockito.mockStatic(PersonalAccountListener.class);
        PowerMockito.mockStatic(VehiclePowerServiceListener.class);
        PowerMockito.mockStatic(ExternalInputKeyServiceListener.class);
        PowerMockito.mockStatic(IExternalInputKeyServiceListener.Stub.class);
        suppress(constructor(IVehiclePowerServiceListener.Stub.class));
        suppress(constructor(VehiclePowerServiceListener.class));
        suppress(constructor(ExternalInputKeyServiceListener.class));
        suppress(constructor(IPersonalAccountListener.Stub.class));
        suppress(methodsDeclaredIn(IVehiclePowerServiceListener.Stub.class));
        suppress(methodsDeclaredIn(IPersonalAccountListener.Stub.class));
        mMediaServiceCallback = new MediaServiceCallback();
        MockitoAnnotations.initMocks(this);
        mMediaServiceManager = mock(MediaServiceManager.class);
        FieldSetter.setField(mMediaServiceCallback, MediaServiceCallback.class.getDeclaredField("mMediaServiceManager"),
                mMediaServiceManager);
    }

    /**
     * @brief Method to test get sync connection object.
     */
    @Test
    public void test_getSyncConnection() throws Exception {
        IMediaServiceInterface mediaServiceInterface = mMediaServiceCallback.getSyncConnection();
        assertNotNull(mediaServiceInterface);
    }

    /**
     * @brief Method to test register async connection.
     */
    @Test
    public void test_registerAsyncConnection() throws Exception {
        mMediaServiceCallback.registerAsyncConnection(mMediaListener);
        Mockito.verify(mMediaServiceManager, Mockito.atLeastOnce()).registerAsyncCallBack(mMediaListener);

    }

    /**
     * @brief Method to test unregister async connection.
     */
    @Test
    public void test_unRegisterAsyncConnection() throws Exception {
        mMediaServiceCallback.unRegisterAsyncConnection(mMediaListener);
        Mockito.verify(mMediaServiceManager, Mockito.atLeastOnce()).unRegisterAsyncCallBack(mMediaListener);
    }

    /**
     * @brief Testcase for test_registerSettingsAsyncConnection method
     */
    @Test
    public void test_registerSettingsAsyncConnection() throws Exception {
        mMediaServiceCallback.registerSettingsAsyncConnection(mediaSettingsListener);
    }

    /**
     * @brief Testcase for test_unRegisterSettingsSyncConnection method
     */
    @Test
    public void test_unRegisterSettingsSyncConnection() throws Exception {
        mMediaServiceCallback.unRegisterSettingsSyncConnection(mediaSettingsListener);
    }

    /**
     * @brief Testcase for test_getSettingsSyncConnection method
     */
    @Test
    public void test_getSettingsSyncConnection() throws Exception {
        IMediaSettingsInterface mediaSettingsInterface = mMediaServiceCallback.getSettingsSyncConnection();
        assertNotNull(mediaSettingsInterface);
    }

    /**
     * @brief Testcase for test_getMediaDiagInterface method
     */
    @Test
    public void test_getMediaDiagInterface() throws Exception {
        IMediaDiagInterface mediaDiagInterface = mMediaServiceCallback.getMediaDiagInterface();
        assertNotNull(mediaDiagInterface);
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mMediaServiceCallback = null;
    }

}