/**
 * @file        MediaModelImplAutoTest.java
 * @brief       This file contains test implementation of MediaModelImpl class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Jinu J
 */
package com.mitsubishielectric.ahu.app.media.domain.model;

import android.content.Context;
import android.os.Handler;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_CAMERA_STATE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_PROJECTION_SOURCE_ACTIVE_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_SCREEN_ON_OFF;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_READY;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_BIND_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAY_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_SEEK_CHANGE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_FILE_ERROR;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_METADATA;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_METADATA;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_FAVORITE_CHANGE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_SHUFFLE_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_REPEAT_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_BALANCE_FADE_CHANGE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_SURROUND_SOUND_SETTINGS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_PLAY_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_RADIO_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_AUX_VOLUME_SETTINGS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_EQUALIZER_SETTINGS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_COVER_ART_PATH;

import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IAuxPlayingPresenter;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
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

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_START;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.AIDL_NOTIFY_CHANNEL_CHANGE;
import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.method;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaModelImpl.class, ServiceInterfaceManager.class, MediaBaseModelImpl.class,
        ApplicationSupport.class, ExternalInputKeyManager.class, LogUtility.class, MediaLiveModelImpl.class})
/**
 * @brief Test for MediaModelImpl class
 */
public class MediaModelImplAutoTest {
    /**
     * Variable to store mock object of IMediaPresenter
     */
    @Mock
    IMediaPresenter mMediaPresenter ;
    /**
     * Variable to store mock object of IMediaBasePresenter
     */
    @Mock
    IMediaBasePresenter mMediaBasePresenter;

    /**
     * Variable to store mock object MediaModelImpl
     */
    MediaModelImpl mediaModelImpl ;

    /**
     * Variable to store mock object MediaModelImpl
     */
    MediaBaseModelImpl mMediaBaseModelImpl;
    /**
     * Variable to store mock object of ServiceInterfaceManager
     */
    ServiceInterfaceManager mServiceInterfaceManager;
    /**
     * Variable to store mock object of MediaHmiData
     */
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
     * Variable to store mock object of ServiceEventManager
     */
    @Mock
    ServiceEventManager mServiceEventManager;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(MediaLiveModelImpl.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(MediaBaseModelImpl.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        PowerMockito.suppress(method(MediaBaseModelImpl.class, "initBaseModel",
                MediaPresenterImpl.class));
        PowerMockito.when(MediaLiveModelImpl.getInstance())
                .thenReturn(mock(MediaLiveModelImpl.class));
        MockitoAnnotations.initMocks(this);
        mServiceInterfaceManager = mock(ServiceInterfaceManager.class);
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
        mServiceEventManager = mock(ServiceEventManager.class);
        when(mServiceInterfaceManager.getServiceEventManager())
                .thenReturn(mServiceEventManager);
        mMediaHmiSettingsServiceInterface = mock(MediaHmiSettingsServiceInterface.class);
        when(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface())
                .thenReturn(mMediaHmiSettingsServiceInterface);
        PowerMockito.mockStatic(ApplicationSupport.class);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        mediaModelImpl = new MediaModelImpl(mMediaPresenter);
        mMediaBaseModelImpl = mediaModelImpl;
        ArrayList<Object> value = new ArrayList<>();
        Whitebox.setInternalState(mMediaBaseModelImpl, "mEventList", value);
        MediaBaseModelImpl model = mMediaBaseModelImpl;
        Whitebox.setInternalState(model, "mLogUtility", logUtility);
    }

    /**
     * @breif Method to test notifyEvent.
     */
    @Test
    public void testNotifyEvent() throws Exception {
        mediaModelImpl.notifyEvent(0, true);
    }

    /**
     * @breif Method to test initialize.
     */
    @Test
    public void testInitialize() throws Exception {
        mediaModelImpl.initialize(mContext,0);
    }

    /**
     * @breif Method to test deInitialize.
     */
    @Test
    public void testDeInitialize() throws Exception {
        mediaModelImpl.deInitialize();
    }

    /**
     * @breif Method to test onMediaResume.
     */
    @Test
    public void testOnMediaResume() throws Exception {
        SourceStateInfo sourceStateInfo = new SourceStateInfo(Constants.SourceType.NONE);
        when(mediaModelImpl.getCurrentSourceState()).thenReturn(sourceStateInfo);
        mediaModelImpl.onMediaResume();
    }

    /**
     * @breif Method to test onMediaPause.
     */
    @Test
    public void testOnMediaPause() throws Exception {
        mediaModelImpl.onMediaPause();
    }

    /**
     * @breif Method to test start.
     */
    @Test
    public void testStart() throws Exception {
        ArrayList<Integer> eventList = new ArrayList<>();
        eventList.add(15);
        try {
            setReflectPrivateField("mEventList").set(mediaModelImpl ,eventList);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mediaModelImpl.start();
    }

    /**
     * @breif Method to test stop.
     */
    @Test
    public void testStop() throws Exception {
        ArrayList<Integer> eventList = new ArrayList<>();
        eventList.add(15);
        try {
            setReflectPrivateField("mEventList").set(mediaModelImpl ,eventList);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mediaModelImpl.stop();
    }

    /**
     * @breif Method to test getEventData.
     */
    @Test
    public void testGetEventData() throws Exception {
        String replaceMeWithExpectedResult = "replaceMeWithExpectedResult";
        when(mServiceEventManager.getEventData(0))
                .thenReturn(replaceMeWithExpectedResult);
        Object result = mediaModelImpl.getEventData(0);
        Assert.assertEquals(replaceMeWithExpectedResult, result);
    }

    /**
     * @breif Method to test setEventData.
     */
    @Test
    public void testSetEventData() throws Exception {
        mediaModelImpl.setEventData(0, "data");
    }

    /**
     * @breif Method to test getEventObservable.
     */
    @Test
    public void testGetEventObservable() throws Exception {
        Subject expected = new Subject(0);
        when(mServiceEventManager.getObservable(0))
                .thenReturn(expected);
        Subject result = mediaModelImpl.getEventObservable(0);
        Assert.assertEquals(expected, result);
    }

    /**
     * @breif Method to test getServiceInterfaceManager.
     */
    @Test
    public void testGetServiceInterfaceManager() throws Exception {
        ServiceInterfaceManager result = mediaModelImpl.getServiceInterfaceManager();
        Assert.assertEquals(mServiceInterfaceManager, result);
    }

    /**
     * @breif Method to test getServiceEventManager.
     */
    @Test
    public void testGetServiceEventManager() throws Exception {
        ServiceEventManager result = mediaModelImpl.getServiceEventManager();
        Assert.assertEquals(mServiceEventManager, result);
    }

    /**
     * @breif Method to test getMediaHmiServiceInterface.
     */
    @Test
    public void testGetMediaHmiServiceInterface() throws Exception {
        MediaHmiServiceInterface result = mediaModelImpl.getMediaHmiServiceInterface();
        Assert.assertEquals(mMediaHmiServiceInterface, result);
    }

    /**
     * @breif Method to test getMediaHmiSettingsServiceInterface.
     */
    @Test
    public void testGetMediaHmiSettingsServiceInterface() throws Exception {
        MediaHmiSettingsServiceInterface result = mediaModelImpl.getMediaHmiSettingsServiceInterface();
        Assert.assertEquals(mMediaHmiSettingsServiceInterface, result);
    }

    /**
     * @breif Method to test getMediaHmiData.
     */
    @Test
    public void testGetMediaHmiData() throws Exception {
        MediaHmiData result = mediaModelImpl.getMediaHmiData();
        Assert.assertEquals(mMediaHmiData, result);
    }

    /**
     * @breif Method to test getRadioHmiData.
     */
    @Test
    public void testGetRadioHmiData() throws Exception {
        when(mServiceInterfaceManager.getRadioHmiData())
                .thenReturn(mRadioHmiData);
        RadioHmiData result = mediaModelImpl.getRadioHmiData();
        Assert.assertEquals(mRadioHmiData, result);
    }


    /**
     * @breif Method to test initBaseModel.
     */
    @Test
    public void testInitBaseModel() throws Exception {
        mediaModelImpl.initBaseModel(null);
    }

    /**
     * @breif Method to test observeEvent.
     */
    @Test
    public void testObserveEvent() throws Exception {
        mediaModelImpl.observeEvent(0);
    }

    /**
     * @breif Method to test getCurrentSourceState.
     */
    @Test
    public void testGetCurrentSourceState() throws Exception {
        SourceStateInfo expected = new SourceStateInfo(0);
        when(mMediaHmiData.getCurrentSourceStateData())
                .thenReturn(expected);
        SourceStateInfo result = mediaModelImpl.getCurrentSourceState();
        Assert.assertEquals(expected, result);
    }

    /**
     * @breif Method to test getConnectionStatus.
     */
    @Test
    public void testGetConnectionStatus() throws Exception {
        int result = mediaModelImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getRadioHmiServiceInterface.
     */
    @Test
    public void testGetRadioHmiServiceInterface() throws Exception {
        RadioHmiServiceInterface result = mediaModelImpl.getRadioHmiServiceInterface();
        Assert.assertEquals(mRadioHmiServiceInterface, result);
    }

    /**
     * @breif Method to test getRadioStationInfo.
     */
    @Test
    public void testGetRadioStationInfo() throws Exception {
        StationInfo expected = new StationInfo();
        when(mRadioHmiServiceInterface.getCurrentStationInfo())
                .thenReturn(expected);
        StationInfo result = mediaModelImpl.getRadioStationInfo();
        Assert.assertEquals(expected, result);
    }


    /**
     * @breif Method to test getCurrentFragment.
     */
    @Test
    public void testGetCurrentFragment() throws Exception {
        int result = mediaModelImpl.getCurrentFragment();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test setCurrentFragment.
     */
    @Test
    public void testSetCurrentFragment() throws Exception {
        mediaModelImpl.setCurrentFragment(0);
    }

    /**
     * @breif Method to test getAppActiveStatus.
     */
    @Test
    public void testGetAppActiveStatus() throws Exception {
        int result = mediaModelImpl.getAppActiveStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test setAppActiveStatus.
     */
    @Test
    public void testSetAppActiveStatus() throws Exception {
        mediaModelImpl.setAppActiveStatus(0);
    }

    /**
     * @breif Method to test getConnectedDeviceType.
     */
    @Test
    public void testGetConnectedDeviceType() throws Exception {
        int result = mediaModelImpl.getConnectedDeviceType(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getJudgementState.
     */
    @Test
    public void testGetJudgementState() throws Exception {
        int result = mediaModelImpl.getJudgementState(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getCurrentSourceState2.
     */
    @Test
    public void testGetCurrentSourceState2() throws Exception {
        SourceStateInfo expected = new SourceStateInfo(0);
        when(mMediaHmiData.getCurrentSourceStateData())
                .thenReturn(expected);
        SourceStateInfo result = mediaModelImpl.getCurrentSourceState();
        Assert.assertEquals(expected, result);
    }

    /**
     * @breif Method to test getConnectionStatus2.
     */
    @Test
    public void testGetConnectionStatus2() throws Exception {
        int result = mediaModelImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getCurrentPlayStatus.
     */
    @Test
    public void testGetCurrentPlayStatus() throws Exception {
        int result = mediaModelImpl.getCurrentPlayStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getShuffleStatus.
     */
    @Test
    public void testGetShuffleStatus() throws Exception {
        int result = mediaModelImpl.getShuffleStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getRepeatStatus.
     */
    @Test
    public void testGetRepeatStatus() throws Exception {
        int result = mediaModelImpl.getRepeatStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test switchSource.
     */
    @Test
    public void testSwitchSource() throws Exception {
        mediaModelImpl.switchSource(0);
    }

    /**
     * @breif Method to test play.
     */
    @Test
    public void testPlay() throws Exception {
        mediaModelImpl.play();
    }

    /**
     * @breif Method to test pause.
     */
    @Test
    public void testPause() throws Exception {
        mediaModelImpl.pause();
    }

    /**
     * @breif Method to test skip.
     */
    @Test
    public void testSkip() throws Exception {
        mediaModelImpl.skip(0, 0);
    }

    /**
     * @breif Method to test jumpToPosition.
     */
    @Test
    public void testJumpToPosition() throws Exception {
        mediaModelImpl.jumpToPosition(0);
    }

    /**
     * @breif Method to test setShuffleStatus.
     */
    @Test
    public void testSetShuffleStatus() throws Exception {
        mediaModelImpl.setShuffleStatus(0);
    }

    /**
     * @breif Method to test setRepeatStatus.
     */
    @Test
    public void testSetRepeatStatus() throws Exception {
        mediaModelImpl.setRepeatStatus(0);
    }

    /**
     * @breif Method to test getCurrentAlbumArtPath.
     */
    @Test
    public void testGetCurrentAlbumArtPath() throws Exception {
        String replaceMeWithExpectedResult = "replaceMeWithExpectedResult";
        when(mMediaHmiServiceInterface.getCurrentAlbumArt())
                .thenReturn(replaceMeWithExpectedResult);
        String result = mediaModelImpl.getCurrentAlbumArtPath();
        Assert.assertEquals(replaceMeWithExpectedResult, result);
    }

    /**
     * @breif Method to test getCurrentTrackInfo.
     */
    @Test
    public void testGetCurrentTrackInfo() throws Exception {
        TrackInfo expected = new TrackInfo(new MediaMetaData("id", "albumName", 0, "albumSongName", "songUrl", "albumSongDuration", "artist", "year", "composer", "genre"), 0, 0);
        when(mMediaHmiServiceInterface.getCurrentTrackInfo())
                .thenReturn(expected);
        TrackInfo result = mediaModelImpl.getCurrentTrackInfo();
        Assert.assertEquals(expected, result);
    }

    /**
     * @breif Method to test getErrorStatus.
     */
    @Test
    public void testGetErrorStatus() throws Exception {
        int result = mediaModelImpl.getErrorStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getSourceOrder.
     */
    @Test
    public void testGetSourceOrder() throws Exception {
        int[] expecteds = {0};
        when(mMediaHmiServiceInterface.getSourceItems())
                .thenReturn(expecteds);
        int[] result = mediaModelImpl.getSourceOrder();
        Assert.assertArrayEquals(expecteds, result);
    }

    /**
     * @breif Method to test updateSourceOrder.
     */
    @Test
    public void testUpdateSourceOrder() throws Exception {
        mediaModelImpl.updateSourceOrder(new int[]{0});
    }

    /**
     * @breif Method to test getFavoriteBarContent.
     */
    @Test
    public void testGetFavoriteBarContent() throws Exception {
        int[] expecteds = {0};
        when(mMediaHmiServiceInterface.getFavoriteSources())
                .thenReturn(expecteds);
        int[] result = mediaModelImpl.getFavoriteBarContent();
        Assert.assertArrayEquals(expecteds, result);
    }

    /**
     * @breif Method to test updateFavoriteBarSources.
     */
    @Test
    public void testUpdateFavoriteBarSources() throws Exception {
        mediaModelImpl.updateFavoriteBarSources(new int[]{0});
    }

    /**
     * @breif Method to test seekMedia.
     */
    @Test
    public void testSeekMedia() throws Exception {
        mediaModelImpl.seekMedia(null);
    }

    /**
     * @breif Method to test serviceReady.
     */
    @Test
    public void testServiceReady() {
        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(new SourceStateInfo(0));
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_SERVICE_READY, true);
    }

    /**
     * @breif Method to test bindStatus.
     */
    @Test
    public void testBindStatus() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_BIND_STATUS, true);
    }

    /**
     * @breif Method to test sourceStateChange.
     */
    @Test
    public void testSourceStateChange() {
        when(mMediaHmiData.getCurrentSourceStateData())
                .thenReturn(new SourceStateInfo(0));
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_SOURCE_STATE_CHANGE, new SourceStateInfo(0));
    }

    /**
     * @breif Method to test trackChange.
     */
    @Test
    public void testTrackChange() {
        when(mMediaHmiServiceInterface.getCurrentAlbumArt()).thenReturn("test");
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_TRACK_CHANGE, null);
    }

    /**
     * @breif Method to test playStatus.
     */
    @Test
    public void testPlayStatus() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_PLAY_STATUS, 0);
    }

    @Test
    public void testSeekChange() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_SEEK_CHANGE, null);
    }

    /**
     * @breif Method to test deviceConnect.
     */
    @Test
    public void testDeviceConnect() {
        when(mMediaHmiSettingsServiceInterface.getAutoPlaySettings())
                .thenReturn(Constants.AutoPlayStatus.AUTO_PLAY_ON);
        when(mRadioHmiData.getSeekProgress())
                .thenReturn(true);
        when(mRadioHmiData.getFastseekProgress())
                .thenReturn(true);
        when(mMediaHmiData.getCurrentSourceStateData())
                .thenReturn(new SourceStateInfo(Constants.SourceType.BTA));
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_DEVICE_CONNECT, new DeviceConnectionInfo(Constants.SourceType.BTA,
                Constants.ConnectionStatus.CONNECTED,Constants.DeviceType.IPOD));
    }

    /**
     * @breif Method to test fileError.
     */
    @Test
    public void testFileError() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_FILE_ERROR, 0);
    }

    /**
     * @breif Method to test changeWaveBand.
     */
    @Test
    public void testChangeWaveBand() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_CHANGE_WAVE_BAND, null);
    }

    /**
     * @breif Method to test radioMetadata.
     */
    @Test
    public void testRadioMetadata() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_RADIO_METADATA, 0);
    }

    @Test
    public void testStationChange() {
        StationInfo stationInfo = new StationInfo();
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_STATION_CHANGE, stationInfo);
    }

    /**
     * @breif Method to test siriusxmMetadata.
     */
    @Test
    public void testSiriusxmMetadata() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_SIRIUSXM_METADATA, 0);
    }

    /**
     * @breif Method to test channelChange.
     */
    @Test
    public void testChannelChange() {
        TrackInfo data = mock(TrackInfo.class);
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_CHANNEL_CHANGE, data);
    }

    /**
     * @breif Method to test favoriteChange.
     */
    @Test
    public void testFavoriteChange() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_FAVORITE_CHANGE, 0);
    }

    /**
     * @breif Method to test shuffleStatus.
     */
    @Test
    public void testShuffleStatus() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_SHUFFLE_STATUS, 0);
    }

    /**
     * @breif Method to test repeatStatus.
     */
    @Test
    public void testRepeatStatus() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_REPEAT_STATUS, 0);
    }

    /**
     * @breif Method to test indexingStatus.
     */
    @Test
    public void testIndexingStatus() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_INDEXING_STATUS, null);
    }

    /**
     * @breif Method to test balanceFadeChange.
     */
    @Test
    public void testBalanceFadeChange() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_BALANCE_FADE_CHANGE, null);
    }

    /**
     * @breif Method to test speedAdjustedVolumeChange.
     */
    @Test
    public void testSpeedAdjustedVolumeChange() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE, 0);
    }

    /**
     * @breif Method to test surroundSoundSettings.
     */
    @Test
    public void testSurroundSoundSettings() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_SURROUND_SOUND_SETTINGS, 0);
    }

    /**
     * @breif Method to test autoPlayStatus.
     */
    @Test
    public void testAutoPlayStatus() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_AUTO_PLAY_STATUS, 0);
    }

    /**
     * @breif Method to test autoRadioStatus.
     */
    @Test
    public void testAutoRadioStatus() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_AUTO_RADIO_STATUS, 0);
    }

    /**
     * @breif Method to test radioOffWithDoorStatus.
     */
    @Test
    public void testRadioOffWithDoorStatus() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS, 0);
    }

    /**
     * @breif Method to test auxVolumeSettings.
     */
    @Test
    public void testAuxVolumeSettings() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_AUX_VOLUME_SETTINGS, 0);
    }

    /**
     * @breif Method to test equalizerSettings.
     */
    @Test
    public void testEqualizerSettings() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_EQUALIZER_SETTINGS, null);
    }

    /**
     * @breif Method to test coverArtPath.
     */
    @Test
    public void testCoverArtPath() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_COVER_ART_PATH, null);
    }

    @Test
    public void testCameraState() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_CAMERA_STATE, Constants.DEFAULT_INT_VALUE_ONE);
    }

    /**
     * @breif Method to test screenOnOff.
     */
    @Test
    public void testScreenOnOff() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_SCREEN_ON_OFF, true);
    }

    /**
     * @breif Method to test projectionSourceActiveStatus.
     */
    @Test
    public void testProjectionSourceActiveStatus() {
        mediaModelImpl.notifyEvent(AIDL_NOTIFY_PROJECTION_SOURCE_ACTIVE_STATUS, true);
    }

    /**
     * @breif Method to test isRadioServiceBound.
     */
    @Test
    public void testIsRadioServiceBound() throws Exception {
        mediaModelImpl.isRadioServiceBound();
    }

    /**
     * @breif Method to test initializeHmiData.
     */
    @Test
    public void testInitializeHmiData() throws Exception {
        Method method = mediaModelImpl.getClass()
                .getDeclaredMethod("initializeHmiData", boolean.class);
        method.setAccessible(true);
        method.invoke(mediaModelImpl, true);
    }

    /**
     * @breif Method to test setScreenStatus.
     */
    @Test
    public void testSetScreenStatus() throws Exception {
        Method method = mediaModelImpl.getClass()
                .getDeclaredMethod("setScreenStatus", boolean.class);
        method.setAccessible(true);
        method.invoke(mediaModelImpl, true);
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return Object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mediaModelImpl.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @breif Method to init ServiceInterfaceManager.
     */
    protected ServiceInterfaceManager initServiceInterfaceManager() throws NoSuchFieldException {
        if (mServiceInterfaceManager == null ){

            when(mServiceEventManager.getObservable(anyInt())).thenReturn(mock(Subject.class));
            Whitebox.setInternalState(mMediaHmiServiceInterface,
                    "mAsyncTaskHandler", mock(Handler.class));
        }
        return mServiceInterfaceManager;
    }

}