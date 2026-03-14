/**
 * @file       MediaModelImplTest.java
 * @brief      This file contains test implementation of MediaModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */
package com.mitsubishielectric.ahu.app.media.domain.model;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaPresenter;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaSettingsValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;


import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.annotation.Config;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.CONST_FALSE;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import static org.powermock.api.mockito.PowerMockito.when;
/**
 * @brief Test for MediaModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaModelImpl.class, ServiceInterfaceManager.class,ApplicationSupport.class,
        ExternalInputKeyServiceManager.class, AsyncTask.class, MediaHmiSettingsServiceInterface.class,
        LogUtility.class})

public class MediaModelImplTest {

    /**
     * Variable to store object of negative boundary
     */
    private static final int NEGATIVE_BOUNDARY = -1;

    /**
     * Variable to store object of positive boundary
     */
    private static final int POSITIVE_BOUNDARY = 4;

    /**
     * Inject mock for MediaModelImpl
     */
    MediaModelImpl mMediaModelImpl;

    /**
     * Variable to store mock object of MediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;

    /**
     * Variable to store mock object of SiriusxmHmiData
     */
    @Mock
    SiriusxmHmiData mSiriusxmHmiData;

    /**
     * Variable to store mock object of RadioHmiData
     */
    @Mock
    RadioHmiData mRadioHmiData;

    /**
     * Variable to store mock object of IMediaPresenter
     */
    @Mock
    IMediaPresenter mMediaPresenter;

    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context mContext;

    /**
     * Variable to store the mock object of Balance/Fade.
     */
    @Mock
    BalanceFadeValues mBalanceFadeValue;

    /**
     * Variable to store object of ServiceInterfaceManager
     */
    ServiceInterfaceManager serviceInterfaceManager;

    /**
     * Variable to store the mock object of EqualizerValues.
     */
    @Mock
    EqualizerValues mEqualizerValues;

    /**
     * Variable to store the mock object of MediaHmiServiceInterface.
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;

    /**
     * Variable to store the mock object of RadioHmiServiceInterface.
     */
    @Mock
    RadioHmiServiceInterface mRadioServiceInterface;

    /**
     * Variable to store the mock object of RadioHmiServiceInterface.
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;

    /**
     * Variable to store the mock object of RadioHmiServiceInterface.
     */
    @Mock
    SiriusxmHmiServiceInterface mSiriusxmHmiServiceInterface;

    @Mock
    ExternalInputKeyServiceManager externalInputKeyServiceManager;
    private SourceStateInfo sourceStateInfo;
    private DeviceConnectionInfo deviceConnectionInfo;
    private SourceStateInfo currentSourceState;
    private SourceStateInfo stateInfo;
    private LogUtility logUtility;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        serviceInterfaceManager= PowerMockito.mock(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(ApplicationSupport.class);
        PowerMockito.mockStatic(ExternalInputKeyServiceManager.class);
        PowerMockito.mockStatic(MediaHmiSettingsServiceInterface.class);

        when(ExternalInputKeyServiceManager.getInstance()).thenReturn(externalInputKeyServiceManager);

        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        when(serviceInterfaceManager.getRadioHmiData()).thenReturn(mRadioHmiData);
        when(serviceInterfaceManager.getSiriusHmiData()).thenReturn(mSiriusxmHmiData);
        when(serviceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mMediaHmiServiceInterface );
        when(serviceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioServiceInterface);
        when(serviceInterfaceManager.getSiriusxmHmiServiceInterface()).thenReturn(mSiriusxmHmiServiceInterface);
        mMediaModelImpl = new MediaModelImpl(mMediaPresenter);
    }

    /**
     * @brief Method to test initialize
     */
    @Test
    public void test_initialize() {
        ServiceEventManager serviceEventManager=mock(ServiceEventManager.class);
        when(serviceInterfaceManager.getServiceEventManager()).thenReturn(serviceEventManager);
        Subject subject=mock(Subject.class);
        when(serviceEventManager.getObservable(anyInt())).thenReturn(subject);


        mMediaModelImpl.initialize(mContext, MediaConstants.ApplicationType.MEDIA_HMI);
    }

    /**
     * @brief Method to test deInitialize
     */
    @Test
    public void test_deInitialize() {
        mMediaModelImpl.deInitialize();
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_BIND_STATUS with false
     */
    @Test
    public void test_notifyEvent_media_init_false() {
        Boolean data = false;
        when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_BIND_STATUS, data);

    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_SERVICE_READY with false
     */
    @Test
    public void test_notifyEvent_notify_service_ready() {
        Boolean data = true;
        when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mMediaHmiServiceInterface.getVehicleConfiguration()).thenReturn(mock(VehicleConfig.class));
        when(mMediaHmiServiceInterface.getVehicleConfiguration().getSiriusxmPresence()).thenReturn(true);
        when(serviceInterfaceManager.getSiriusxmServiceInterface()).thenReturn(mock(ISiriusxmServiceInterface.class));
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_READY, data);


        when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mMediaHmiServiceInterface.getVehicleConfiguration()).thenReturn(mock(VehicleConfig.class));
        when(mMediaHmiServiceInterface.getVehicleConfiguration().getSiriusxmPresence()).thenReturn(true);
        when(serviceInterfaceManager.getSiriusxmServiceInterface()).thenReturn(null);
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_READY, data);

        when(mMediaHmiServiceInterface.getVehicleConfiguration().getSiriusxmPresence()).thenReturn(false);
        when(serviceInterfaceManager.getSiriusxmServiceInterface()).thenReturn(null);
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_READY, data);

        when(mMediaHmiServiceInterface.getVehicleConfiguration()).thenReturn(null);
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_READY, data);

        when(serviceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(null);
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_READY, data);

        Boolean data1 = false;
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_READY, data1);

    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_BIND_STATUS with true
     */
    @Test
    public void test_notifyEvent_media_init_true() {
        Boolean data = true;
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_BIND_STATUS, data);

    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_SOURCE_STATE_CHANGE with null
     */
    @Test
    public void test_notifyEvent_source_change_case() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE,
                null);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_SOURCE_STATE_CHANGE with same source
     */
    @Test
    public void test_notifyEvent_source_change_same_as_previous_source() {
        SourceStateInfo sourceStateInfo = new SourceStateInfo(Constants.SourceType.USB1);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();
        mediaHmiData.setErrorData(Constants.ErrorStatus.FILE_ERROR);
        mediaHmiData.setCurrentSourceStateData(sourceStateInfo);
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE,
                sourceStateInfo);

    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_SOURCE_STATE_CHANGE with one/all/off
     */
    @Test
    public void test_notifyEvent_AIDL_NOTIFY_SOURCE_STATE_CHANGE() {
        sourceStateInfo = mock(SourceStateInfo.class);
        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(mock(SourceStateInfo.class));
        when(sourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        when(mMediaHmiData.getConnectedDeviceType(anyInt())).thenReturn(Constants.DeviceType.IPOD);
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE,
                sourceStateInfo);

        when(mMediaHmiData.getConnectedDeviceType(anyInt())).thenReturn(Constants.DeviceType.PROJECTION_WIRELESS_CP);
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE,
                sourceStateInfo);

        when(sourceStateInfo.getSourceType()).thenReturn(-1);
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE,
                sourceStateInfo);

    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_DEVICE_CONNECT with one/all/off
     */
    @Test
    public void test_notifyEvent_AIDL_NOTIFY_DEVICE_CONNECT() {
        deviceConnectionInfo = mock(DeviceConnectionInfo.class);
        stateInfo = mock(SourceStateInfo.class);

        when(deviceConnectionInfo.getConnectionStatus()).thenReturn(Constants.ConnectionStatus.CONNECTED);
        when(deviceConnectionInfo.getSourceType()).thenReturn(Constants.SourceType.USB1);
        MediaHmiSettingsServiceInterface serviceInterface = mock(MediaHmiSettingsServiceInterface.class);
        when(serviceInterfaceManager.getMediaHmiSettingsServiceInterface())
                .thenReturn(serviceInterface);
        when(serviceInterface.getAutoPlaySettings()).thenReturn(Constants.AutoPlayStatus.AUTO_PLAY_ON);
        when(mRadioHmiData.getSeekProgress()).thenReturn(true);
        when(mRadioHmiData.getFastseekProgress()).thenReturn(true);
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT,
                deviceConnectionInfo);

        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(stateInfo);
        when(stateInfo.getSourceType()).thenReturn(1);
        when(deviceConnectionInfo.getSourceType()).thenReturn(1);
        when(deviceConnectionInfo.getConnectionStatus()).thenReturn(Constants.ConnectionStatus.DISCONNECTED);
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT,
                deviceConnectionInfo);

        when(deviceConnectionInfo.getSourceType()).thenReturn(1);
        when(stateInfo.getSourceType()).thenReturn(Constants.SourceType.BTA);
        when(deviceConnectionInfo.getConnectionStatus()).thenReturn(Constants.ConnectionStatus.CONNECTED);
        when(deviceConnectionInfo.getSourceType()).thenReturn(Constants.SourceType.BTA);
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT,
                deviceConnectionInfo);

        when(deviceConnectionInfo.getSourceType()).thenReturn(1);
        when(stateInfo.getSourceType()).thenReturn(Constants.SourceType.BTA);
        when(deviceConnectionInfo.getConnectionStatus()).thenReturn(Constants.ConnectionStatus.NOT_AVAILABLE);
        when(deviceConnectionInfo.getSourceType()).thenReturn(Constants.SourceType.BTA);
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT,
                deviceConnectionInfo);



    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_SOURCE_STATE_CHANGE with different source
     */
    @Test
    public void test_notifyEvent_source_change_different_source() {
        SourceStateInfo sourceStateInfo = new SourceStateInfo(Constants.SourceType.USB1);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();
        mediaHmiData.setErrorData(Constants.ErrorStatus.FILE_ERROR);
        mediaHmiData.setCurrentSourceStateData(new SourceStateInfo(Constants.SourceType.AUX));
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE,
                sourceStateInfo);

    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_TRACK_CHANGE with track info
     */
    @Test
    public void test_notifyEvent_track_change_with_any_data() {
        TrackInfo trackInfo = new TrackInfo(null, 1, 1);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();
        mediaHmiData.setCurrentSourceStateData(new SourceStateInfo(Constants.SourceType.AUX));
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE,
                trackInfo);

    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_PLAY_STATUS with any data
     */
    @Test
    public void test_notifyEvent_play_status_with_any_data() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAY_STATUS,
                1);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_SEEK_CHANGE with any data
     */
    @Test
    public void test_notifyEvent_seek_change_with_any_data() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SEEK_CHANGE,
                null);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_DEVICE_CONNECT with null
     */
    @Test
    public void test_notifyEvent_device_connect_with_null() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT,
                null);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_DEVICE_CONNECT with usb disconnected
     */
    @Test
    public void test_notifyEvent_device_connect_with_usb_disconnected() {
        DeviceConnectionInfo deviceConnectionInfo = new DeviceConnectionInfo(
                Constants.SourceType.USB1,
                Constants.ConnectionStatus.DISCONNECTED, Constants.DeviceType.NONE);
        SourceStateInfo sourceStateInfo = new SourceStateInfo(Constants.SourceType.USB1);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();
        mediaHmiData.setCurrentSourceStateData(sourceStateInfo);
        ServiceInterfaceManager.getInstance().getMediaHmiData();
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT,
                deviceConnectionInfo);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_DEVICE_CONNECT with source state null
     */
    @Test
    public void test_notifyEvent_device_connect_with_source_state_null() {
        DeviceConnectionInfo deviceConnectionInfo = new DeviceConnectionInfo(
                Constants.SourceType.USB1,
                Constants.ConnectionStatus.DISCONNECTED, Constants.DeviceType.NONE);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();
        mediaHmiData.setCurrentSourceStateData(null);
        ServiceInterfaceManager.getInstance().getMediaHmiData();
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT,
                deviceConnectionInfo);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_FILE_ERROR with any data
     */
    @Test
    public void test_notifyEvent_file_error_with_any_data() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FILE_ERROR,
                Constants.ErrorStatus.FILE_ERROR);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_CHANGE_WAVE_BAND with any data
     */
    @Test
    public void test_notifyEvent_change_wave_band_with_any_data() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND,
                null);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_RADIO_METADATA with any data
     */
    @Test
    public void test_notifyEvent_radio_metadata_with_any_data() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_METADATA,
                null);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_STATION_CHANGE with any data
     */
    @Test
    public void test_notifyEvent_station_change_with_any_data() {
        StationInfo stationInfo=mock(StationInfo.class);
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE,
                stationInfo);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE with any data
     */
    @Test
    public void test_notifyEvent_siriusxm_channel_change() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE,
                null);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE with any data
     */
    @Test
    public void test_notifyEvent_loudness() {
        int data =  Constants.AutoRadioStatus.AUTO_RADIO_ON;
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_LOUDNESS_STATUS,
                data);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE with any data
     */
    @Test
    public void test_notifyEvent_sxm_navigation() {
        Bundle bundle = new Bundle();
        bundle.putString(SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM,"screen value1");
        bundle.putString(SiriusXmConstants.BUNDLE_PARAM_SXM,"param value1");
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT,
                bundle);
    }


    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_FAVORITE_CHANGE with any data
     */
    @Test
    public void test_notifyEvent_favorite_change_with_any_data() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FAVORITE_CHANGE,
                null);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_SHUFFLE_STATUS with on/off
     */
    @Test
    public void test_notifyEvent_shuffle_status_with_on() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SHUFFLE_STATUS,
                Constants.ShuffleStatus.SHUFFLE_ON);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_REPEAT_STATUS with one/all/off
     */
    @Test
    public void test_notifyEvent_repeat_status_with_on() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_REPEAT_STATUS,
                Constants.RepeatStatus.REPEAT_ONE);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_INDEXING_STATUS with one/all/off
     */
    @Test
    public void test_notifyEvent_indexing_status() {
        MediaIndexingStatus mediaIndexingStatus = mock(MediaIndexingStatus.class);
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS,
                mediaIndexingStatus);

    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_COVER_ART_PATH with one/all/off
     */
    @Test
    public void test_notifyEvent_cover_art_path() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_COVER_ART_PATH,
                "test path");
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_MSP_LOGO_PATH with one/all/off
     */
    @Test
    public void test_notifyEvent_msp_logo_path() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_MSP_LOGO_PATH,
                "test path");
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_CAMERA_STATE with one/all/off
     */
    @Test
    public void test_notifyEvent_camera_state() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CAMERA_STATE,
                1);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_SCREEN_ON_OFF with one/all/off
     */
    @Test
    public void test_notifyEvent_screen_on_off() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SCREEN_ON_OFF,
                true);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_PROJECTION_SOURCE_ACTIVE_STATUS with one/all/off
     */
    @Test
    public void test_notifyEvent_aidl_notify_projection_source_active_status() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_PROJECTION_SOURCE_ACTIVE_STATUS,
                true);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_CONTROLLER_CHANGED with one/all/off
     */
    @Test
    public void test_notifyEvent_AIDL_NOTIFY_CONTROLLER_CHANGED() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CONTROLLER_CHANGED,
                mock(ControllerList.class));
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_THUMB_DOWN_STATE with one/all/off
     */
    @Test
    public void test_notifyEvent_AIDL_NOTIFY_THUMB_DOWN_STATE() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_THUMB_DOWN_STATE,
                true);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_THUMB_UP_STATE with one/all/off
     */
    @Test
    public void test_notifyEvent_AIDL_NOTIFY_THUMB_UP_STATE() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_THUMB_UP_STATE,
                true);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_TOP_ACTIVITY_CHANGE with one/all/off
     */
    @Test
    public void test_notifyEvent_AIDL_NOTIFY_TOP_ACTIVITY_CHANGE() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TOP_ACTIVITY_CHANGE,
                Constants.MEDIA_ACTIVITY_NAME);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_CONFIGURATION_CHANGE with one/all/off
     */
    @Test
    public void test_notifyEvent_AIDL_NOTIFY_CONFIGURATION_CHANGE() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CONFIGURATION_CHANGE,
                mock(IMediaPresenter.class));
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_SIRIUSXM_METADATA with one/all/off
     */
    @Test
    public void test_notifyEvent_AIDL_NOTIFY_SIRIUSXM_METADATA() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_METADATA, null);
    }

    /**
     * @brief Method to test notifyEvent with default event
     */
    @Test
    public void test_notifyEvent_default() {
        mMediaModelImpl.notifyEvent(255, null);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_BALANCE_FADE_CHANGE
     */
    @Test
    public void test_notifyEvent_balance_fade_change() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_BALANCE_FADE_CHANGE,
                mBalanceFadeValue);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_BALANCE_FADE_CHANGE with null.
     */
    @Test
    public void test_notifyEvent_balance_fade_change_null() {
        BalanceFadeValues balanceFadeValues = null;
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_BALANCE_FADE_CHANGE,
                balanceFadeValues);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();
        assertEquals(balanceFadeValues, mediaHmiData.getBalanceFadeSettings());
    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_AUTO_PLAY_STATUS with negative boundary
     */
    @Test
    public void test_notifyEvent_autoplay_status_with_negative_boundary() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_PLAY_STATUS,
                NEGATIVE_BOUNDARY);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_AUTO_PLAY_STATUS with positive boundary
     */
    @Test
    public void test_notifyEvent_autoplay_status_with_positive_boundary() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_PLAY_STATUS,
                POSITIVE_BOUNDARY);

    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_AUTO_RADIO_STATUS with negative boundary
     */
    @Test
    public void test_notifyEvent_auto_radio_status_with_negative_boundary() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_RADIO_STATUS,
                NEGATIVE_BOUNDARY);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_AUTO_RADIO_STATUS with positive boundary
     */
    @Test
    public void test_notifyEvent_auto_radio_status_with_positive_boundary() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_RADIO_STATUS,
                POSITIVE_BOUNDARY);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS with
     * negative boundary
     */
    @Test
    public void test_notifyEvent_radio_off_status_with_negative_boundary() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS, NEGATIVE_BOUNDARY);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS
     * with positive boundary
     */
    @Test
    public void test_notifyEvent_radio_off_status_with_positive_boundary() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS, POSITIVE_BOUNDARY);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_SURROUND_SOUND_SETTINGS with available
     */
    @Test
    public void test_notifyEventSurroundSoundChange_available() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SURROUND_SOUND_SETTINGS,
                Constants.SurroundStatus.AVAILABLE);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_SURROUND_SOUND_SETTINGS with not available
     */
    @Test
    public void test_notifyEventSurroundSoundChange_notAvailable() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SURROUND_SOUND_SETTINGS,
                Constants.SurroundStatus.NOT_AVAILABLE);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();
        assertEquals(Constants.SurroundStatus.NOT_AVAILABLE,
                mediaHmiData.getSurroundSoundSettings());
    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_SURROUND_SOUND_SETTINGS
     * with negative boundary
     */
    @Test
    public void test_notifyEventSurroundSoundChange_negativeBoundary() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SURROUND_SOUND_SETTINGS,
                NEGATIVE_BOUNDARY);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_SURROUND_SOUND_SETTINGS
     * with positive boundary
     */
    @Test
    public void test_notifyEventSurroundSoundChange_positiveBoundary() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SURROUND_SOUND_SETTINGS,
                POSITIVE_BOUNDARY);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     *@brief Method to test notifyEvent of AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE with vol off
     */
    @Test
    public void test_notifyEventSpeedAdjustedVolumeChange_volOff() {
        mMediaModelImpl.notifyEvent(MediaConstants
                        .ServiceEvent.AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE,
                Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();
        assertEquals(Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF,
                mediaHmiData.getSpeedAdjustedVolSetting());
    }

    /**
     *@brief Method to test notifyEvent of AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE with vol one
     */
    @Test
    public void test_notifyEventSpeedAdjustedVolumeChange_volOne() {
        mMediaModelImpl.notifyEvent(MediaConstants
                        .ServiceEvent.AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE,
                Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     *@brief Method to test notifyEvent of AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE with vol two
     */
    @Test
    public void test_notifyEventSpeedAdjustedVolumeChange_volTwo() {
        mMediaModelImpl.notifyEvent(MediaConstants
                        .ServiceEvent.AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE,
                Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     *@brief Method to test notifyEvent of AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE with vol three
     */
    @Test
    public void test_notifyEventSpeedAdjustedVolumeChange_volThree() {
        mMediaModelImpl.notifyEvent(MediaConstants
                        .ServiceEvent.AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE,
                Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE);


    }

    /**
     *@brief Method to test notifyEvent of AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE
     *  with negative boundary
     */
    @Test
    public void test_notifyEventSpeedAdjustedVolumeChange_negativeBoundary() {
        mMediaModelImpl.notifyEvent(MediaConstants
                .ServiceEvent.AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE, NEGATIVE_BOUNDARY);


    }

    /**
     *@brief Method to test notifyEvent of AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE
     *  with positive boundary
     */
    @Test
    public void test_notifyEventSpeedAdjustedVolumeChange_positiveBoundary() {
        mMediaModelImpl.notifyEvent(MediaConstants
                .ServiceEvent.AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE, POSITIVE_BOUNDARY);


    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_AUX_VOLUME_SETTINGS
     */
    @Test
    public void test_notifyEvent_volumeoffset() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUX_VOLUME_SETTINGS,
                MediaConstants.CONST_ZERO);

    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_AUX_VOLUME_SETTINGS with invalid.
     */
    @Test
    public void test_notifyEvent_volumeoffset_null() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUX_VOLUME_SETTINGS,
                MediaConstants.ITEM_INVALID);


    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_EQUALIZER_SETTINGS
     */
    @Test
    public void test_notifyEvent_equalizerVal() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_EQUALIZER_SETTINGS,
                mEqualizerValues);

    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_AUX_VOLUME_SETTINGS with null.
     */
    @Test
    public void test_notifyEvent_equalizerVal_null() {
        EqualizerValues equalizerValues = null;
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_EQUALIZER_SETTINGS,
                equalizerValues);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();
        assertEquals(equalizerValues, mediaHmiData.getEqualizerValues());
    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_AUTO_PLAY_STATUS with ON
     */
    @Test
    public void test_notifyEvent_autoplay_status_with_on() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_PLAY_STATUS,
                Constants.AutoPlayStatus.AUTO_PLAY_ON);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_AUTO_PLAY_STATUS with OFF
     */
    @Test
    public void test_notifyEvent_autoplay_status_with_off() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_PLAY_STATUS,
                Constants.AutoPlayStatus.AUTO_PLAY_OFF);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();
        assertEquals(Constants.AutoPlayStatus.AUTO_PLAY_OFF, mediaHmiData.getAutoPlaySettings());
    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_AUTO_PLAY_STATUS with Recall
     */
    @Test
    public void test_notifyEvent_autoplay_status_with_recall() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_PLAY_STATUS,
                Constants.AutoPlayStatus.AUTO_PLAY_ON);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS with ON
     */
    @Test
    public void test_notifyEvent_radio_off_status_with_on() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent
                        .AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS,
                Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS with OFF
     */
    @Test
    public void test_notifyEvent_radio_off_status_with_off() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent
                        .AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS,
                Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_AUTO_RADIO_STATUS with ON
     */
    @Test
    public void test_notifyEvent_auto_radio_status_with_on() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_RADIO_STATUS,
                Constants.AutoRadioStatus.AUTO_RADIO_ON);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_AUTO_RADIO_STATUS with OFF
     */
    @Test
    public void test_notifyEvent_auto_radio_status_with_off() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_RADIO_STATUS,
                Constants.AutoRadioStatus.AUTO_RADIO_OFF);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();

    }

    /**
     * @brief Method to test notifyEvent of AIDL_NOTIFY_AUTO_RADIO_STATUS with Recall
     */
    @Test
    public void test_notifyEvent_auto_radio_status_with_recall() {
        mMediaModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_RADIO_STATUS,
                Constants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST);
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();
        assertEquals(Constants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST,
                mediaHmiData.getAutoRadioSettings());
    }

    /**
     * @brief Method to test onMediaResume.
     */
    @Test
    public void test_onMediaResume() {
        MediaHmiData mediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();
        SourceStateInfo sourceStateInfo=mock(SourceStateInfo.class);
        when(mediaHmiData.getCurrentSourceStateData()).thenReturn(sourceStateInfo);
        mMediaModelImpl.onMediaResume();
    }

    /**
     * @brief Method to test isSiriusServiceBound.
     */
    @Test
    public void test_isSiriusServiceBound() {
        Mockito.when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface())
                .thenReturn(mSiriusxmHmiServiceInterface);
        Mockito.when(serviceInterfaceManager.getSiriusHmiData()).thenReturn(mSiriusxmHmiData);
        Mockito.when(mSiriusxmHmiServiceInterface.isSiriusServiceBound()).thenReturn(CONST_FALSE);
        Assert.assertEquals(CONST_FALSE,mMediaModelImpl.isSiriusServiceBound());
    }

    /**
     * @brief Method to test onMediaPause.
     */
    @Test
    public void test_onMediaPause() {
        mMediaModelImpl.onMediaPause();
    }

    /**
     * Method to test serviceReadyActions.
     **/
    @Test
    public void test_serviceReadyActions() throws Exception {
        Whitebox.invokeMethod(mMediaModelImpl, "serviceReadyActions", mMediaHmiData);
    }

    /**
     * Method to test isRadioServiceBound.
     **/
    @Test
    public void test_isRadioServiceBound() throws Exception {
        mMediaModelImpl.isRadioServiceBound();
    }

    /**
     * Method to test getTopActivity.
     **/
    @Test
    public void test_getTopActivity() throws Exception {
        mMediaModelImpl.getTopActivity();

        when(serviceInterfaceManager.getMediaHmiData()).thenReturn(null);
        mMediaModelImpl.getTopActivity();
    }

    /**
     * Method to test setScreenStatus.
     **/
    @Test
    public void test_setScreenStatus() throws Exception {
        when(mMediaHmiData.getAppActiveStatus()).thenReturn(MediaConstants.ActiveTag.ACTIVE);
        Whitebox.invokeMethod(mMediaModelImpl, "setScreenStatus", true);

        when(mMediaHmiData.getAppActiveStatus()).thenReturn(MediaConstants.ActiveTag.ACTIVE);
        Whitebox.invokeMethod(mMediaModelImpl, "setScreenStatus", false);
    }


    /**
     * Method to test initializeHmiData.
     **/
    @Test
    public void test_initializeHmiData() throws Exception {
        when(mMediaHmiServiceInterface.getVehicleConfiguration()).thenReturn(mock(VehicleConfig.class));


        PowerMockito.mockStatic(AsyncTask.class);
        Whitebox.invokeMethod(mMediaModelImpl, "initializeHmiData", true);
        PowerMockito.verifyStatic(AsyncTask.class);
        ArgumentCaptor<Runnable> runnable = ArgumentCaptor.forClass(Runnable.class);
        AsyncTask.execute(runnable.capture());
        runnable.getValue().run();

        when(serviceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(null);
        AsyncTask.execute(runnable.capture());
        runnable.getValue().run();

        when(serviceInterfaceManager.getMediaHmiSettingsServiceInterface())
                .thenReturn(mock(MediaHmiSettingsServiceInterface.class));
        AsyncTask.execute(runnable.capture());
        runnable.getValue().run();

        when(serviceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mock(MediaHmiServiceInterface.class));
        when(mMediaHmiServiceInterface.getVehicleConfiguration()).thenReturn(null);
        AsyncTask.execute(runnable.capture());
        runnable.getValue().run();

        Whitebox.invokeMethod(mMediaModelImpl, "initializeHmiData", false);
    }
}
