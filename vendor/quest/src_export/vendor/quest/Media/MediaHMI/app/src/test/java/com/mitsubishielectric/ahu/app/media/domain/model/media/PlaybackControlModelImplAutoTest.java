/**
 * @file       PlaybackControlModelImplAutoTest.java
 * @brief      This file contains test implementation of PlaybackControlModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author     Jinu J
 */
package com.mitsubishielectric.ahu.app.media.domain.model.media;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaProgress;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IAuxPlayingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IPlaybackControlPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.PlaybackControlPresenterImpl;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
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

import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({PlaybackControlModelImpl.class, LogUtility.class,
        MediaBaseModelImpl.class, ServiceInterfaceManager.class})
/**
 * @brief Test for PlaybackControlModelImpl class
 */

public class PlaybackControlModelImplAutoTest {
    /**
     * Variable to store mock object of IPlaybackControlPresenter
     */
    @Mock
    IPlaybackControlPresenter mPlaybackControlPresenter;
    /**
     * Variable to store mock object of IMediaBasePresenter
     */
    @Mock
    IMediaBasePresenter mMediaBasePresenter;
    /**
     * Variable to store mock object of ArrayList
     */
    @Mock
    ArrayList<Integer> mEventList;
    /**
     * Variable to store mock object of PlaybackControlModelImpl
     */
    @InjectMocks
    PlaybackControlModelImpl playbackControlModelImpl;

    /**
     * Variable to store mock object of mServiceInterfaceManager
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;
    /**
     * Variable to store mock object of mMediaHmiServiceInterface
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;
    /**
     * Variable to store mock object of mRadioHmiData
     */
    @Mock
    RadioHmiData mRadioHmiData;
    /**
     * Variable to store mock object of mServiceEventManager
     */
    @Mock
    ServiceEventManager mServiceEventManager;
    /**
     * Variable to store mock object of mMediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;
    /**
     * Variable to store mock object of RadioHmiServiceInterface
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;
    /**
     * Variable to store mock object of MediaHmiSettingsServiceInterface
     */
    @Mock
    MediaHmiSettingsServiceInterface mMediaHmiSettingsServiceInterface;

    /**
     * @throws Exception: Handle unhandled exception
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(MediaBaseModelImpl.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        PowerMockito.suppress(method(MediaBaseModelImpl.class, "initBaseModel",
                PlaybackControlPresenterImpl.class));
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
        MediaBaseModelImpl model = playbackControlModelImpl;
        Whitebox.setInternalState(model, "mLogUtility", mock(LogUtility.class));
    }

    /**
     * @breif Method to test notifyEvent.
     */
    @Test
    public void testNotifyEvent() throws Exception {
        playbackControlModelImpl.notifyEvent(0, "data");
    }

    /**
     * @breif Method to test getCurrentMediaProgress.
     */
    @Test
    public void testGetCurrentMediaProgress() throws Exception {
        MediaProgress mediaProgress=new MediaProgress(0, 0);
        when(mMediaHmiData.getCurrentProgress())
                .thenReturn(mediaProgress);
        MediaProgress result = playbackControlModelImpl.getCurrentMediaProgress();
        Assert.assertEquals(mediaProgress, result);
    }

    /**
     * @breif Method to test getShuffleStatus.
     */
    @Test
    public void testGetShuffleStatus() throws Exception {
        int result = playbackControlModelImpl.getShuffleStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getRepeatStatus.
     */
    @Test
    public void testGetRepeatStatus() throws Exception {
        int result = playbackControlModelImpl.getRepeatStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getErrorStatus.
     */
    @Test
    public void testGetErrorStatus() throws Exception {
        int result = playbackControlModelImpl.getErrorStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getIndexingStatus.
     */
    @Test
    public void testGetIndexingStatus() throws Exception {
        MediaIndexingStatus indexingStatus=new MediaIndexingStatus(0, 0);
        when(mMediaHmiData.getIndexingStatus())
                .thenReturn(indexingStatus);
        MediaIndexingStatus result = playbackControlModelImpl.getIndexingStatus();
        Assert.assertEquals(indexingStatus, result);
    }

    /**
     * @breif Method to test playConfirmationTone.
     */
    @Test
    public void testPlayConfirmationTone() throws Exception {
        playbackControlModelImpl.playConfirmationTone(0);
    }

    /**
     * @breif Method to test getCurrentSourceState.
     */
    @Test
    public void testGetCurrentSourceState() throws Exception {
        SourceStateInfo sourceState=new SourceStateInfo(0);
        when(mMediaHmiData.getCurrentSourceStateData())
                .thenReturn(sourceState);
        SourceStateInfo result = playbackControlModelImpl.getCurrentSourceState();
        Assert.assertEquals(sourceState, result);
    }

    /**
     * @breif Method to test getConnectionStatus.
     */
    @Test
    public void testGetConnectionStatus() throws Exception {
        int result = playbackControlModelImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getCurrentFragment.
     */
    @Test
    public void testGetCurrentFragment() throws Exception {
        int result = playbackControlModelImpl.getCurrentFragment();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test setCurrentFragment.
     */
    @Test
    public void testSetCurrentFragment() throws Exception {
        playbackControlModelImpl.setCurrentFragment(0);
    }

    /**
     * @breif Method to test getConnectedDeviceType.
     */
    @Test
    public void testGetConnectedDeviceType() throws Exception {
        int result = playbackControlModelImpl.getConnectedDeviceType(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getJudgementState.
     */
    @Test
    public void testGetJudgementState() throws Exception {
        int result = playbackControlModelImpl.getJudgementState(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getCurrentSourceState2.
     */
    @Test
    public void testGetCurrentSourceState2() throws Exception {
        SourceStateInfo sourceState=new SourceStateInfo(0);
        when(mMediaHmiData.getCurrentSourceStateData())
                .thenReturn(sourceState);
        SourceStateInfo result = playbackControlModelImpl.getCurrentSourceState();
        Assert.assertEquals(sourceState, result);
    }

    /**
     * @breif Method to test getConnectionStatus2.
     */
    @Test
    public void testGetConnectionStatus2() throws Exception {
        int result = playbackControlModelImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getCurrentPlayStatus.
     */
    @Test
    public void testGetCurrentPlayStatus() throws Exception {
        int result = playbackControlModelImpl.getCurrentPlayStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test play.
     */
    @Test
    public void testPlay() throws Exception {
        playbackControlModelImpl.play();
    }

    /**
     * @breif Method to test pause.
     */
    @Test
    public void testPause() throws Exception {
        playbackControlModelImpl.pause();
    }

    /**
     * @breif Method to test skip.
     */
    @Test
    public void testSkip() throws Exception {
        playbackControlModelImpl.skip(0,0);
    }

    /**
     * @breif Method to test jumpToPosition.
     */
    @Test
    public void testJumpToPosition() throws Exception {
        playbackControlModelImpl.jumpToPosition(0);
    }

    /**
     * @breif Method to test setShuffleStatus.
     */
    @Test
    public void testSetShuffleStatus() throws Exception {
        playbackControlModelImpl.setShuffleStatus(0);
    }

    /**
     * @breif Method to test setRepeatStatus.
     */
    @Test
    public void testSetRepeatStatus() throws Exception {
        playbackControlModelImpl.setRepeatStatus(0);
    }

    /**
     * @breif Method to test getCurrentTrackInfo.
     */
    @Test
    public void testGetCurrentTrackInfo() throws Exception {
        TrackInfo track = new TrackInfo(null, 0, 0);
        when(mMediaHmiData.getCurrentTrackData())
                .thenReturn(track);
        TrackInfo result = playbackControlModelImpl.getCurrentTrackInfo();
        Assert.assertEquals(track, result);
    }

    /**
     * @breif Method to test seekMedia.
     */
    @Test
    public void testSeekMedia() throws Exception {
        playbackControlModelImpl.seekMedia(null);
    }

    /**
     * @breif Method to test notifyPlayStatus.
     */
    @Test
    public void testNotifyPlayStatus() {
        playbackControlModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAY_STATUS, 0);
        verify(mPlaybackControlPresenter).onNotifyPlayStatus(0);
    }

    /**
     * @breif Method to test notifySeekChange.
     */
    @Test
    public void testNotifySeekChange() {
        playbackControlModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SEEK_CHANGE, null);
        verify(mPlaybackControlPresenter).onNotifyProgressUpdate(any());
    }

    /**
     * @breif Method to test notifyDeviceConnect.
     */
    @Test
    public void testNotifyDeviceConnect() {
        playbackControlModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT, null);
        verify(mPlaybackControlPresenter).onNotifyDeviceConnection(any());
    }

    /**
     * @breif Method to test notifyShuffleStatus.
     */
    @Test
    public void testNotifyShuffleStatus() {
        playbackControlModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SHUFFLE_STATUS, 0);
        verify(mPlaybackControlPresenter).onNotifyShuffleStatus(0);
    }

    /**
     * @breif Method to test notifyRepeatStatus.
     */
    @Test
    public void testNotifyRepeatStatus() {
        playbackControlModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_REPEAT_STATUS, 0);
        verify(mPlaybackControlPresenter).onNotifyRepeatStatus(0);
    }

    /**
     * @breif Method to test notifyTrackChange.
     */
    @Test
    public void testNotifyTrackChange() {
        playbackControlModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE, null);
        verify(mPlaybackControlPresenter).onNotifyTrackChange(any());
    }

    /**
     * @breif Method to test notifyIndexingStatus.
     */
    @Test
    public void testNotifyIndexingStatus() {
        playbackControlModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS, null);
        verify(mPlaybackControlPresenter).onNotifyIndexingStatus( any());
    }

    /**
     * @breif Method to test notifyFileError.
     */
    @Test
    public void testNotifyFileError() {
        playbackControlModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FILE_ERROR, 0);
        verify(mPlaybackControlPresenter).onNotifyFileError(0);
    }

    /**
     * @breif Method to test getThumbUpState
     */
    @Test
    public void test_getThumbUpState() throws Exception {
        when(mMediaHmiData.getThumbUpState()).thenReturn(true);
        boolean result = playbackControlModelImpl.getThumbUpState();
        Assert.assertEquals(true, result);
    }

    /**
     * @breif Method to test getThumbDownState
     */
    @Test
    public void test_getThumbDownState() throws Exception {
        when(mMediaHmiData.getThumbDownState()).thenReturn(true);
        boolean result = playbackControlModelImpl.getThumbDownState();
        Assert.assertEquals(true, result);
    }

}