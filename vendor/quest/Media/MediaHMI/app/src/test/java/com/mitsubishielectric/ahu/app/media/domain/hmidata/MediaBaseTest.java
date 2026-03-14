/**
 * @file       MediaBaseTest.java
 * @brief      This file contains test implementation of MediaBrowseListPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sreekanth
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import android.content.Context;
import android.os.Handler;

import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.VolumePopupManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceConnectionLog;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.hmi.support.homeapp.HomeSupport;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.hmi.support.volume.VolumeManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IExternalInputKeyCallback;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.api.support.membermodification.MemberModifier;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;


/**
 * @brief This class contains impilmetationof for MediaBaseTest class
 */
@RunWith(PowerMockRunner.class)
//@PowerMockRunnerDelegate(RobolectricTestRunner.class)
@PrepareForTest({LogUtility.class,
        ServiceConnectionLog.class,
        HomeSupport.class,
        ServiceInterfaceManager.class,
        StatusBarSupport.class,
        ExternalInputKeyServiceManager.class,
        VolumePopupManager.class,
        VolumeManager.class,
        IExternalInputKeyCallback.class,
        PopupManager.class,
        ApplicationSupport.class, MediaPopupManager.class})

public class MediaBaseTest {
    @Mock
    private LogUtility mLogUtility;

    private ServiceConnectionLog mServiceConnectionLog;
    /**
     * Variable to store the object of MediaHmiData.
     **/

    private MediaHmiData mMediaHmiData;
    /**
     * Variable to store the object of MediaHmiServiceInterface.
     **/
    private MediaHmiServiceInterface mMediaHmiServiceInterface;
    /**
     * Variable to store the object of MediaHmiSettingsServiceInterface.
     **/
    private MediaHmiSettingsServiceInterface mMediaHmiSettingsServiceInterface;
    /**
     * Variable to store the object of ServiceEventManager.
     **/
    private ServiceEventManager mServiceEventManager;
    /**
     * Variable to store the object of ServiceInterfaceManager.
     **/
    private ServiceInterfaceManager mServiceInterfaceManager;
    /**
     * Variable to store the object of RadioHmiServiceInterface.
     **/
    private RadioHmiServiceInterface mRadioHmiServiceInterface;
    /**
     * Variable to store the object of RadioHmiData.
     **/
    private RadioHmiData mRadioHmiData;
    /**
     * Variable to store the object of ApplicationSupport.
     **/
    private ApplicationSupport mApplicationSupport;

    /**
     * Variable to store the object of IExternalInputKeyCallback.
     **/
    private IExternalInputKeyCallback mIExternalInputKeyCallback;

    /**
     * Variable to store the object of VolumeManager.
     **/
    protected VolumeManager mVolumeManager;
    /**
     * Variable to store the object of ExternalInputKeyServiceManager.
     **/
    private ExternalInputKeyServiceManager mExternalInputKeyServiceManager;
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(ApplicationSupport.class);
        PowerMockito.mockStatic(VolumeManager.class);
        PowerMockito.mockStatic(IExternalInputKeyCallback.class);
        PowerMockito.mockStatic(PopupManager.class);
        mApplicationSupport = mock(ApplicationSupport.class);
        mServiceConnectionLog = mock(ServiceConnectionLog.class);
        mIExternalInputKeyCallback = mock(IExternalInputKeyCallback.class);
        //PowerMockito.when(ApplicationSupport.getInstance(any(Context.class)))
        //        .thenReturn(mApplicationSupport);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ExternalInputKeyServiceManager.class);
        mLogUtility = mock(LogUtility.class);
        PopupManager popupManager = mock(PopupManager.class);
        mVolumeManager = mock(VolumeManager.class);
        mExternalInputKeyServiceManager = mock(ExternalInputKeyServiceManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        /*PowerMockito.mockStatic(ServiceConnectionLog.class);
        PowerMockito.whenNew(ServiceConnectionLog.class)
                .withAnyArguments().thenReturn(mServiceConnectionLog);*/
        /*
        PowerMockito.whenNew(ExternalInputKeyServiceManager.class)
                .withAnyArguments().thenReturn(mExternalInputKeyServiceManager);
        */
        PowerMockito.when(ExternalInputKeyServiceManager.getInstance()).thenReturn(mExternalInputKeyServiceManager);
        MemberModifier.suppress(MemberMatcher.constructor(ServiceConnectionLog.class));
        /*PowerMockito.whenNew(VolumeManager.class).withAnyArguments().thenReturn(mVolumeManager);*/
        MockitoAnnotations.initMocks(this);
        mServiceInterfaceManager = initServiceInterfaceManager();
    }

    /**
     * @breif Method to init ServiceInterfaceManager.
     */
    protected ServiceInterfaceManager initServiceInterfaceManager() throws NoSuchFieldException {
        if (mServiceInterfaceManager == null ){
            mServiceInterfaceManager = mock(ServiceInterfaceManager.class);
            FieldSetter.setField(mServiceInterfaceManager,
                    ServiceInterfaceManager.class.getDeclaredField("sServiceInterfaceManager")
                    ,mServiceInterfaceManager);
            mMediaHmiData = mock(MediaHmiData.class);
            when(mServiceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
            mMediaHmiServiceInterface = mock(MediaHmiServiceInterface.class);
            when(mServiceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mMediaHmiServiceInterface);
            mMediaHmiSettingsServiceInterface = mock(MediaHmiSettingsServiceInterface.class);
            when(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface()).thenReturn(mMediaHmiSettingsServiceInterface);
            mServiceEventManager = mock(ServiceEventManager.class);
            when(mServiceInterfaceManager.getServiceEventManager()).thenReturn(mServiceEventManager);
            mRadioHmiServiceInterface = mock(RadioHmiServiceInterface.class);
            when(mServiceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);

            mRadioHmiData = mock(RadioHmiData.class);
            when(mServiceInterfaceManager.getRadioHmiData()).thenReturn(mRadioHmiData);

            when(mServiceEventManager.getObservable(anyInt())).thenReturn(mock(Subject.class));
            PowerMockito.mockStatic(ServiceInterfaceManager.class);

            when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
            FieldSetter.setField(mMediaHmiServiceInterface,
                    MediaHmiServiceInterface.class.getDeclaredField("mLogUtility"),
                    mLogUtility);

            FieldSetter.setField(mMediaHmiServiceInterface,
                    MediaHmiServiceInterface.class.getDeclaredField("mAsyncTaskHandler"),
                    mock(Handler.class));
        }
        return mServiceInterfaceManager;
    }

    /**
     * @breif Method to get MediaHmiData.
     */
    public MediaHmiData getMediaHmiData() {
        return mMediaHmiData;
    }

    /**
     * @breif Method to get MediaHmiServiceInterface.
     */
    public MediaHmiServiceInterface getMediaHmiServiceInterface() {
        return mMediaHmiServiceInterface;
    }

    /**
     * @breif Method to get MediaHmiSettingsServiceInterface.
     */
    public MediaHmiSettingsServiceInterface getMediaHmiSettingsServiceInterface() {
        return mMediaHmiSettingsServiceInterface;
    }

    /**
     * @breif Method to get ServiceEventManager.
     */
    public ServiceEventManager getServiceEventManager() {
        return mServiceEventManager;
    }

    /**
     * @breif Method to get RadioHmiServiceInterface.
     */
    public RadioHmiServiceInterface getRadioHmiServiceInterface() {
        return mRadioHmiServiceInterface;
    }

    /**
     * @breif Method to get RadioHmiData.
     */
    public RadioHmiData getRadioHmiData() {
        return mRadioHmiData;
    }

    /**
     * @breif Method to get ServiceInterfaceManager.
     */
    public ServiceInterfaceManager getServiceInterfaceManager() {
        return mServiceInterfaceManager;
    }


    /**
     * @brief Method to set fields to private variables.
     * @param fieldName : field name to get.
     * @param object : object.
     * @throws NoSuchFieldException,IllegalAccessException : NoSuchFieldException,IllegalAccessException
     */
    public static Object getFieldFromObject(Object object , String fieldName) throws NoSuchFieldException, IllegalAccessException {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(object);
    }

    @Test
    public void test_some() {
        ServiceInterfaceManager.getInstance();
    }
}