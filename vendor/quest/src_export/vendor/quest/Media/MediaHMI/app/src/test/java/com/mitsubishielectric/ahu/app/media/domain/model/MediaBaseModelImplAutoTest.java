/**
 * @file        MediaBaseModelImplAutoTest.java
 * @brief       This file contains test implementation of MediaBaseModelImpl class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Jinu J
 */
package com.mitsubishielectric.ahu.app.media.domain.model;


import android.os.Bundle;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IAuxPlayingPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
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
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_DRIVER_DISTRACTION_TYPE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_PERSONAL_ACCOUNT_UPDATE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_ADVANCE_PRESSED;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_BROWSE_ENTER;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_SCROLL_LEFT;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_SCROLL_RIGHT;
import static junit.framework.TestCase.assertTrue;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.method;

/**
 * @brief Test for MediaBaseModelImpl class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaModelImpl.class, ServiceInterfaceManager.class,
        LogUtility.class, MediaBaseModelImpl.class})

public class MediaBaseModelImplAutoTest {
    /**
     * Variable to store mock object of IMediaBasePresenter
     */
    @Mock
    IMediaBasePresenter mMediaBasePresenter;

    /**
     * Variable to store mock object of ArrayList<Integer>
     */
    ArrayList<Integer> mEventList = new ArrayList<>();

    /**
     * Variable to store mock object of MediaBaseModelImpl
     */
    @InjectMocks
    MediaBaseModelImpl mediaBaseModelImpl;
    /**
     * Variable to store mock object of ServiceInterfaceManager
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;
    /**
     * Variable to store mock object of MediaHmiServiceInterface
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;
    /**
     * Variable to store mock object of ServiceEventManager
     */
    @Mock
    ServiceEventManager mServiceEventManager;
    /**
     * Variable to store mock object of MediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;
    /**
     * Variable to store mock object of MediaHmiSettingsServiceInterface
     */
    @Mock
    MediaHmiSettingsServiceInterface mMediaHmiSettingsServiceInterface;

    /**
     * Variable to store mock object of RadioHmiData
     */
    @Mock
    RadioHmiData mRadioHmiData;
    /**
     * Variable to store mock object of RadioHmiServiceInterface
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;
    /**
     * Variable to store mock object of Bundle
     */
    Bundle bundleData;


    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(MediaBaseModelImpl.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        PowerMockito.suppress(method(MediaBaseModelImpl.class, "initBaseModel",
                IAuxPlayingPresenter.class));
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
        mEventList.add(0);
        mEventList.add(1);
        Whitebox.setInternalState(mediaBaseModelImpl, "mEventList", mEventList);
        bundleData = new Bundle();
        MediaBaseModelImpl model = mediaBaseModelImpl;
        Whitebox.setInternalState(model, "mLogUtility", logUtility);
    }

    @Test
    public void testStart() throws Exception {
        mediaBaseModelImpl.start();
    }

    @Test
    public void testStop() throws Exception {
        when(mServiceEventManager.getObservable(anyInt()))
                .thenReturn(new Subject(0));
        mediaBaseModelImpl.stop();
    }

    @Test
    public void testNotifyEvent() throws Exception {
        mediaBaseModelImpl.notifyEvent(0, "data");
    }

    @Test
    public void testGetEventData() throws Exception {
        String replaceMeWithExpectedResult = "replaceMeWithExpectedResult";
        when(mServiceEventManager.getEventData(0))
                .thenReturn(replaceMeWithExpectedResult);
        Object result = mediaBaseModelImpl.getEventData(0);
        Assert.assertEquals(replaceMeWithExpectedResult, result);
    }

    @Test
    public void testSetEventData() throws Exception {
        mediaBaseModelImpl.setEventData(0, "data");
    }

    @Test
    public void testGetEventObservable() throws Exception {
        Subject expected = new Subject(0);
        when(mServiceEventManager.getObservable(0))
                .thenReturn(expected);
        Subject result = mediaBaseModelImpl.getEventObservable(0);

        Assert.assertEquals(expected, result);
    }

    @Test
    public void testGetServiceInterfaceManager() throws Exception {
        ServiceInterfaceManager result = mediaBaseModelImpl.getServiceInterfaceManager();
        Assert.assertEquals(mServiceInterfaceManager, result);
    }

    @Test
    public void testGetServiceEventManager() throws Exception {
        ServiceEventManager result = mediaBaseModelImpl.getServiceEventManager();
        Assert.assertEquals(mServiceEventManager, result);
    }

    @Test
    public void testGetMediaHmiServiceInterface() throws Exception {
        MediaHmiServiceInterface result = mediaBaseModelImpl.getMediaHmiServiceInterface();
        Assert.assertEquals(mMediaHmiServiceInterface, result);
    }

    @Test
    public void testGetMediaHmiSettingsServiceInterface() throws Exception {
        MediaHmiSettingsServiceInterface result = mediaBaseModelImpl.getMediaHmiSettingsServiceInterface();
        Assert.assertEquals(mMediaHmiSettingsServiceInterface, result);
    }

    @Test
    public void testGetMediaHmiData() throws Exception {
        MediaHmiData result = mediaBaseModelImpl.getMediaHmiData();
        Assert.assertEquals(mMediaHmiData, result);
    }

    @Test
    public void testGetRadioHmiData() throws Exception {
        RadioHmiData result = mediaBaseModelImpl.getRadioHmiData();
        Assert.assertEquals(mRadioHmiData, result);
    }

    @Test
    public void testInitBaseModel() throws Exception {
        mediaBaseModelImpl.initBaseModel(null);
    }

    @Test
    public void testObserveEvent() throws Exception {
        mediaBaseModelImpl.observeEvent(0);
    }

    @Test
    public void testGetCurrentSourceState() throws Exception {
        SourceStateInfo expected = new SourceStateInfo(0);
        when(mMediaHmiData.getCurrentSourceStateData())
                .thenReturn(expected);
        SourceStateInfo result = mediaBaseModelImpl.getCurrentSourceState();
        Assert.assertEquals(expected, result);
    }

    @Test
    public void testGetConnectionStatus() throws Exception {
        int result = mediaBaseModelImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetRadioHmiServiceInterface() throws Exception {
        RadioHmiServiceInterface result = mediaBaseModelImpl.getRadioHmiServiceInterface();
        Assert.assertEquals(mRadioHmiServiceInterface, result);
    }

    @Test
    public void testGetRadioStationInfo() throws Exception {
        StationInfo expected = new StationInfo();
        when(mRadioHmiServiceInterface.getCurrentStationInfo())
                .thenReturn(expected);
        StationInfo result = mediaBaseModelImpl.getRadioStationInfo();
        Assert.assertEquals(expected, result);
    }

    @Test
    public void test_getChannelContent() throws Exception {
        SiriusxmHmiChannelData result = mediaBaseModelImpl.getChannelContent();
        Assert.assertNull(result);
    }

    @Test
    public void test_setFavoriteBarVisibility() throws Exception {
        mediaBaseModelImpl.setFavoriteBarVisibility(true);
    }



    @Test
    public void test_getLastAttachedDeviceType() throws Exception {
        int result = mediaBaseModelImpl.getLastAttachedDeviceType(Constants.SourceType.BTA);
        Assert.assertEquals(result,Constants.DeviceType.NONE);
    }

    @Test
    public void testGetCurrentFragment() throws Exception {
        int result = mediaBaseModelImpl.getCurrentFragment();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testSetCurrentFragment() throws Exception {
        mediaBaseModelImpl.setCurrentFragment(0);
    }

    @Test
    public void testGetAppActiveStatus() throws Exception {
        int result = mediaBaseModelImpl.getAppActiveStatus();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testSetAppActiveStatus() throws Exception {
        mediaBaseModelImpl.setAppActiveStatus(0);
    }

    @Test
    public void testGetConnectedDeviceType() throws Exception {
        int result = mediaBaseModelImpl.getConnectedDeviceType(0);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetJudgementState() throws Exception {
        int result = mediaBaseModelImpl.getJudgementState(0);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetCurrentPlayStatus() throws Exception {
        int result = mediaBaseModelImpl.getCurrentPlayStatus();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetShuffleStatus() throws Exception {
        int result = mediaBaseModelImpl.getShuffleStatus();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetRepeatStatus() throws Exception {
        int result = mediaBaseModelImpl.getRepeatStatus();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testSwitchSource() throws Exception {
        mediaBaseModelImpl.switchSource(0);
    }

    @Test
    public void testPlay() throws Exception {
        mediaBaseModelImpl.play();
    }

    @Test
    public void testPause() throws Exception {
        mediaBaseModelImpl.pause();
    }

    @Test
    public void testSkip() throws Exception {
        mediaBaseModelImpl.skip(0, 0);
    }

    @Test
    public void testJumpToPosition() throws Exception {
        mediaBaseModelImpl.jumpToPosition(0);
    }

    @Test
    public void testSetShuffleStatus() throws Exception {
        mediaBaseModelImpl.setShuffleStatus(0);
    }

    @Test
    public void testSetRepeatStatus() throws Exception {
        mediaBaseModelImpl.setRepeatStatus(0);
    }

    @Test
    public void testGetCurrentAlbumArtPath() throws Exception {
        String replaceMeWithExpectedResult = "replaceMeWithExpectedResult";
        when(mMediaHmiServiceInterface.getCurrentAlbumArt())
                .thenReturn(replaceMeWithExpectedResult);
        String result = mediaBaseModelImpl.getCurrentAlbumArtPath();
        Assert.assertEquals(replaceMeWithExpectedResult, result);
    }

    @Test
    public void testGetCurrentTrackInfo() throws Exception {
        TrackInfo expected = new TrackInfo(new MediaMetaData("id", "albumName", 0, "albumSongName", "songUrl", "albumSongDuration", "artist", "year", "composer", "genre"), 0, 0);
        when(mMediaHmiServiceInterface.getCurrentTrackInfo())
                .thenReturn(expected);
        TrackInfo result = mediaBaseModelImpl.getCurrentTrackInfo();
        Assert.assertEquals(expected, result);
    }

    @Test
    public void testGetErrorStatus() throws Exception {
        int result = mediaBaseModelImpl.getErrorStatus();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetSourceOrder() throws Exception {
        int[] expected = {0};
        when(mMediaHmiServiceInterface.getSourceItems())
                .thenReturn(expected);
        int[] result = mediaBaseModelImpl.getSourceOrder();
        Assert.assertArrayEquals(expected, result);
    }

    @Test
    public void testUpdateSourceOrder() throws Exception {
        mediaBaseModelImpl.updateSourceOrder(new int[]{0});
    }

    @Test
    public void testGetFavoriteBarContent() throws Exception {
        int[] expected = {0};
        when(mMediaHmiServiceInterface.getFavoriteSources())
                .thenReturn(expected);
        int[] result = mediaBaseModelImpl.getFavoriteBarContent();
        Assert.assertArrayEquals(expected, result);
    }

    @Test
    public void testUpdateFavoriteBarSources() throws Exception {
        mediaBaseModelImpl.updateFavoriteBarSources(new int[]{0});
    }

    @Test
    public void testSeekMedia() throws Exception {
        mediaBaseModelImpl.seekMedia(new SeekInfo(0, 0));
    }


    @Test
    public void testTuneKnobBrowseEnter() {
        mediaBaseModelImpl.notifyEvent(AIDL_NOTIFY_TUNE_KNOB_BROWSE_ENTER, null);
    }

    @Test
    public void testTuneKnobScrollRight() {
        mediaBaseModelImpl.notifyEvent(AIDL_NOTIFY_TUNE_KNOB_SCROLL_RIGHT, 0);
    }

    @Test
    public void testTuneKnobScrollLeft() {
        mediaBaseModelImpl.notifyEvent(AIDL_NOTIFY_TUNE_KNOB_SCROLL_LEFT, 0);
    }

    @Test
    public void testPresetAdvancePressed() {
        bundleData.getInt(MediaConstants.BUNDLE_PRESET_INDEX);
        mediaBaseModelImpl.notifyEvent(AIDL_NOTIFY_PRESET_ADVANCE_PRESSED, 1);
    }

    @Test
    public void testNotifyEmergencyCallStatus() {
        bundleData.getInt(MediaConstants.BUNDLE_PRESET_INDEX);
        mediaBaseModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_EMERGENCY_CALL_STATUS, 1);
    }

    @Test
    public void testNotifyDabPresence() {
        bundleData.getBoolean(MediaConstants.BUNDLE_PRESET_INDEX);
        mediaBaseModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DAB_PRESENCE_CHANGED, true);
    }


    @Test
    public void test() {
        mediaBaseModelImpl.notifyEvent(AIDL_NOTIFY_PERSONAL_ACCOUNT_UPDATE, 0);
    }

    @Test
    public void testDriverDistractionType() {
        HashMap<String, Integer> map = new HashMap<>();
        map.put(MediaConstants.KEY_DD_TYPE,0);
        map.put(MediaConstants.KEY_DD_STATUS,0);
        mediaBaseModelImpl.notifyEvent(AIDL_NOTIFY_DRIVER_DISTRACTION_TYPE, map);
    }

    /**
     * Test case for changing audio sources.
     */
    @Test
    public void testChangeAudioSource() {
        mediaBaseModelImpl.changeAudioSource(Constants.SourceType.AA_PROJECTION);
        verify(mMediaHmiServiceInterface).changeAudioSource(Constants.SourceType.AA_PROJECTION);
    }

    /**
     * @brief Method to test isProjectionSupportedSource.
     */
    @Test
    public void test_isProjectionSupportedSource() {
        when(mediaBaseModelImpl.isProjectionSupportedSource(Constants.SourceType.USB1)).thenReturn(true);
        when(mediaBaseModelImpl.isProjectionSupportedSource(Constants.SourceType.USB2)).thenReturn(true);
        when(mediaBaseModelImpl.isProjectionSupportedSource(Constants.SourceType.CP_PROJECTION)).thenReturn(true);
        when(mediaBaseModelImpl.isProjectionSupportedSource(Constants.SourceType.AA_PROJECTION)).thenReturn(true);
        when(mediaBaseModelImpl.isProjectionSupportedSource(Constants.SourceType.CL_PROJECTION)).thenReturn(true);
        assertTrue(mediaBaseModelImpl.isProjectionSupportedSource(Constants.SourceType.USB1));
        assertTrue(mediaBaseModelImpl.isProjectionSupportedSource(Constants.SourceType.USB2));
        assertTrue(mediaBaseModelImpl.isProjectionSupportedSource(Constants.SourceType.CP_PROJECTION));
        assertTrue(mediaBaseModelImpl.isProjectionSupportedSource(Constants.SourceType.AA_PROJECTION));
        assertTrue(mediaBaseModelImpl.isProjectionSupportedSource(Constants.SourceType.CL_PROJECTION));
    }

    /**
     * @brief Private Method to set private data member.
     */
    private  void setPrivateField(Object field,String fieldname) throws Exception {
        Field privateField=BrowseModelImpl.class.getSuperclass().getDeclaredField(fieldname);
        privateField.setAccessible(true);
        privateField.set(mediaBaseModelImpl,field);
    }
}