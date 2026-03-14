/**
 * @file       PlayingModelImplTest.java
 * @brief      This file contains test implementation of PlayingModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import android.content.Context;
import android.os.Bundle;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IPlayingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IAuxPlayingPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ErrorStatus.FILE_ERROR;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.method;

/**
 * @brief Test for PlayingModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PlayingModelImpl.class, ServiceInterfaceManager.class,
        LogUtility.class, Bundle.class})

public class PlayingModelImplTest {

    /**
     * Variable to store object of PlayingModelImpl
     */
    @InjectMocks
    PlayingModelImpl mPlayingModelImpl;

    /**
     * Variable to store mock object of IPlayingPresenter
     */
    @Mock
    IPlayingPresenter mPlayingPresenter;

    /**
     * Variable to store mock object of DeviceConnectionInfo
     */
    @Mock
    DeviceConnectionInfo mDeviceConnectionInfodata;

    /**
     * Variable to store mock object of TrackInfo
     */
    @Mock
    TrackInfo mTrackInfo;

    @Mock
    MediaHmiData mMediaHmiData;
    /**
     * Variable to store mock object of RadioHmiData
     */
    @Mock
    RadioHmiData mRadioHmiData;

    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context mContext;
    /**
     * Variable to store mock object of RadioHmiServiceInterface
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;
    /**
     * Variable to store mock object of MediaHmiServiceInterface
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;
    /**
     * Variable to store mock object of MediaHmiSettingsServiceInterface
     */
    @Mock
    MediaHmiSettingsServiceInterface mMediaHmiSettingsServiceInterface;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(MediaBaseModelImpl.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        PowerMockito.suppress(method(MediaBaseModelImpl.class, "initBaseModel",
                IAuxPlayingPresenter.class));
        MockitoAnnotations.initMocks(this);
        ServiceInterfaceManager mServiceInterfaceManager = mock(ServiceInterfaceManager.class);
        PowerMockito.when(ServiceInterfaceManager.getInstance())
                .thenReturn(mServiceInterfaceManager);
        mRadioHmiServiceInterface = mock(RadioHmiServiceInterface.class);
        when(mServiceInterfaceManager.getRadioHmiServiceInterface())
                .thenReturn(mRadioHmiServiceInterface);
        mRadioHmiData = mock(RadioHmiData.class);
        when(mServiceInterfaceManager.getRadioHmiData())
                .thenReturn(mRadioHmiData);
        mMediaHmiData = mock(MediaHmiData.class);
        when(mServiceInterfaceManager.getMediaHmiData())
                .thenReturn(mMediaHmiData);
        mMediaHmiServiceInterface = mock(MediaHmiServiceInterface.class);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface())
                .thenReturn(mMediaHmiServiceInterface);
        mMediaHmiSettingsServiceInterface = mock(MediaHmiSettingsServiceInterface.class);
        when(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface())
                .thenReturn(mMediaHmiSettingsServiceInterface);
        MediaBaseModelImpl model = mPlayingModelImpl;
        Whitebox.setInternalState(model, "mLogUtility", logUtility);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT
     */
    @Test
    public void test_notifyEvent_device_connect_case() {
        mPlayingModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT,
                mDeviceConnectionInfodata);
        verify(mPlayingPresenter, times(1))
                .onNotifyDeviceConnection(mDeviceConnectionInfodata);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT with null
     */
    @Test
    public void test_notifyEvent_device_connect_case_null() {
        DeviceConnectionInfo data = null;
        mPlayingModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT, data);
        verify(mPlayingPresenter, times(1)).onNotifyDeviceConnection(data);
    }

    /**
     * @brief Method to test notifyEvent with NOTIFY_SOURCE_CHANGE with null
     */
    @Test
    public void test_notifyEvent_source_change_case() {
        mPlayingModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE,
                null);
        verify(mPlayingPresenter, times(1))
                .onNotifySourceStateChange(null);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE
     */
    @Test
    public void test_notifyEvent_track_change_case() {
        mPlayingModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE, mTrackInfo);
        verify(mPlayingPresenter, times(1)).onNotifyTrackChange(mTrackInfo);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE with null
     */
    @Test
    public void test_notifyEvent_track_change_case_null() {
        mPlayingModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE
                , null);
        verify(mPlayingPresenter, times(1))
                .onNotifyTrackChange(null);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE with null
     */
    @Test
    public void test_notifyEvent_change_wave_band_case_null() {
        mPlayingModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND
                , null);
        verify(mPlayingPresenter, times(1))
                .onWaveBandChanged(null);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE with null
     */
    @Test
    public void test_notifyEvent_indexingStatus() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.STARTED, MediaConstants.CONST_ZERO);
        mPlayingModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS
                , indexingStatus);
        verify(mPlayingPresenter, times(1))
                .onNotifyIndexingStatus(indexingStatus);
    }


    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE with null
     */
    @Test
    public void test_notifyEvent_onNotifyFileError() {
        int error = FILE_ERROR;
        mPlayingModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FILE_ERROR
                , error);
        verify(mPlayingPresenter, times(1))
                .onNotifyFileError(error);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE with null
     */
    @Test
    public void test_notifyEvent_sxm_screen_navigation() {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        String name = BUNDLE_SCREEN_NAME_SXM;
        when(bundle.getString(BUNDLE_SCREEN_NAME_SXM))
                .thenReturn(name);
        mPlayingModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT
                , bundle);
        verify(mPlayingPresenter, times(1))
                .sxmScreenNavigationEvent(name);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_BIND_STATUS
     */
    @Test
    public void test_notifyEvent_default_case() {
        mPlayingModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_BIND_STATUS,
                mDeviceConnectionInfodata);
    }

    /**
     * @brief Method to test notifyEvent with NOTIFY_CHANGE_WAVE_BAND with null
     */
    @Test
    public void test_notifyEvent_change_wave_band() {
        mPlayingModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND
                , null);
        verify(mPlayingPresenter, times(1))
                .onWaveBandChanged(null);
    }

    /**
     * @brief Method to test getPresetButtonPressStatus
     */
    @Test
    public void test_getPresetButtonPressStatus() {
        mPlayingModelImpl.setPresetButtonPressStatus(true);
        when(mRadioHmiServiceInterface.getPresetButtonPressStatus()).thenReturn(true);
        Assert.assertEquals(true, mPlayingModelImpl.getPresetButtonPressStatus());
    }

    /**
     * @brief Method to test setPresetButtonPressStatus
     */
    @Test
    public void test_setPresetButtonPressStatus() {
        mPlayingModelImpl.setPresetButtonPressStatus(true);
        when(mRadioHmiServiceInterface.getPresetButtonPressStatus()).thenReturn(true);
        Assert.assertEquals(true, mPlayingModelImpl.getPresetButtonPressStatus());
    }

    /**
     * @brief Method to test tunePreset
     */
    @Test
    public void test_tunePreset() {
        StationIdInfo stationIdInfo = new StationIdInfo();
        PlayingModelImpl playingModel = Mockito.spy(mPlayingModelImpl);
        playingModel.tunePreset(Constants.USB_DEVICE_INDEX_ONE, stationIdInfo);
        verify(playingModel, times(1)).
                tunePreset(Constants.USB_DEVICE_INDEX_ONE, stationIdInfo);
    }

    /**
     * @brief Method to test setHighlightedIndex
     */
    @Test
    public void test_setHighlightedIndex() {
        PlayingModelImpl playingModel = Mockito.spy(mPlayingModelImpl);
        playingModel.setHighlightedIndex(Constants.USB_DEVICE_INDEX_ONE);
        verify(playingModel, times(1)).
                setHighlightedIndex(Constants.USB_DEVICE_INDEX_ONE);
    }

    /**
     * @brief Method to test getRecentSource
     */
    @Test
    public void test_getRecentSource() {
        PlayingModelImpl playingModel = Mockito.spy(mPlayingModelImpl);
        playingModel.getRecentSource(CommonControlConstants.ScreenSize.SEVEN_INCH);
        verify(playingModel, times(1)).
                getRecentSource(CommonControlConstants.ScreenSize.SEVEN_INCH);
    }

    /**
     * @brief Method to test showProjection
     */
    public void showProjection() {
        PlayingModelImpl playingModel = Mockito.spy(mPlayingModelImpl);
        mPlayingModelImpl.showProjection();
        verify(playingModel, times(1)).
                showProjection();
    }
}