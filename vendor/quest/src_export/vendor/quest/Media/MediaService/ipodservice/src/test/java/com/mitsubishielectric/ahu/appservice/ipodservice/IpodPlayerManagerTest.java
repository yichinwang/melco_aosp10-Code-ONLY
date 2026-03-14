/**
 * @file      IpodPlayerManagerTest.java
 * @brief     This file contains the Junit test cases for IpodPlayerManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Kiran
 */

package com.mitsubishielectric.ahu.appservice.ipodservice;

import com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodId3Info;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.ipod.IpodIapManagerProxy;


import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for IpodPlayerManager class.
 * All the test cases for methods in the IpodServiceInterface is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"org.mockito", "org.robolectric.*" })
@PrepareForTest({TrackInfo.class, LogUtility.class, MediaMetaData.class})
public class IpodPlayerManagerTest {

    /**
     * Member variable for keeping the instance of IpodPlayerManager
     */
    IpodPlayerManager mIpodPlayer;

    /**
     * Member variable for keeping the instance of IpodIapManagerProxy.
     */
    @Mock
    private IpodIapManagerProxy mIpodIapManagerProxy;

    /**
     * Member variable for keeping the instance of mIpodTrackInfo.
     */
    @Mock
    private TrackInfo mIpodTrackInfo;

    /**
     * Member variable to keep the current metadata
     */
    @Mock
    private MediaMetaData mMediaMetaData;

    /**
     * Member variable for keeping the instance of IipodServiceNotification.
     */
    @Mock
    private IipodServiceNotification mIipodServiceNotification;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mIpodPlayer = new IpodPlayerManager(mIipodServiceNotification,mIpodIapManagerProxy);
        Whitebox.setInternalState(mIpodPlayer, "mMediaMetaData", mMediaMetaData);
        mMediaMetaData=mock(MediaMetaData.class);
        setReflectPrivateField("mMediaMetaData").set(mIpodPlayer, mMediaMetaData);
        mIpodTrackInfo=mock(TrackInfo.class);
        setReflectPrivateField("mIpodTrackInfo").set(mIpodPlayer, mIpodTrackInfo);
        mMediaMetaData = new MediaMetaData();
        mIpodTrackInfo = new TrackInfo(mMediaMetaData, 1, 100);
    }

    /**
     * @brief Method for testing onMediaUpdateProgress method.
     */
    @Test
    public void test_onMediaUpdateProgress() {
        mIpodPlayer.onMediaUpdateProgress(1, 1, 100);
        mIpodPlayer.onMediaUpdateProgress(1, 2, 100);

        mIpodPlayer.onMediaUpdateProgress(1, 100, 100);
        mIpodPlayer.onMediaUpdateProgress(1, 102, 100);
    }

    /**
     * @brief Method for testing onTrackInfoChanged method.
     */
    @Test
    public void test_onTrackInfoChanged() {
        IpodId3Info ipodId3Info=mock(IpodId3Info.class);
        when(ipodId3Info.getArtist()).thenReturn("aaa");
        when(ipodId3Info.getTitle()).thenReturn("aaa");
        when(ipodId3Info.getAlbum()).thenReturn("aaa");
        when(ipodId3Info.getPid()).thenReturn("2");
        when(ipodId3Info.getArtist()).thenReturn("aaa");
        when(ipodId3Info.getComposer()).thenReturn("aaa");
        mIpodPlayer.onTrackInfoChanged(ipodId3Info);

    }

    /**
     * @brief Method for testing onTrackInfoChanged method.
     */
    public void test_onTrackInfoChanged_audiobook_false() throws NoSuchFieldException, IllegalAccessException {
        IpodId3Info ipodId3Info=mock(IpodId3Info.class);
        when(ipodId3Info.getArtist()).thenReturn("aaa");
        when(ipodId3Info.getTitle()).thenReturn("aaa");
        when(ipodId3Info.getAlbum()).thenReturn("aaa");
        when(ipodId3Info.getPid()).thenReturn("2");
        when(ipodId3Info.getArtist()).thenReturn("aaa");
        when(ipodId3Info.getComposer()).thenReturn("aaa");
        when(ipodId3Info.getMediaType()).thenReturn(Constants.MediaType.AUDIOBOOK);
        setReflectPrivateFinalField("mIsAudiobook").set(mIpodPlayer, false);
        mIpodPlayer.onTrackInfoChanged(ipodId3Info);

    }

    /**
     * @brief Method for testing onTrackInfoChanged method.
     */
    public void test_onTrackInfoChanged_audiobook_true() throws NoSuchFieldException, IllegalAccessException {
        IpodId3Info ipodId3Info=mock(IpodId3Info.class);
        when(ipodId3Info.getArtist()).thenReturn("aaa");
        when(ipodId3Info.getTitle()).thenReturn("aaa");
        when(ipodId3Info.getAlbum()).thenReturn("aaa");
        when(ipodId3Info.getPid()).thenReturn("2");
        when(ipodId3Info.getArtist()).thenReturn("aaa");
        when(ipodId3Info.getComposer()).thenReturn("aaa");
        ipodId3Info.setMediaType(Constants.MediaType.AUDIOBOOK);
        setReflectPrivateFinalField("mIsAudiobook").set(mIpodPlayer, true);
        mIpodPlayer.onTrackInfoChanged(ipodId3Info);
    }

    /**
     * @brief Method for testing onTrackInfoChanged method.
     */
    public void test_onTrackInfoChanged_podcast_true() throws NoSuchFieldException, IllegalAccessException {
        IpodId3Info ipodId3Info=mock(IpodId3Info.class);
        when(ipodId3Info.getArtist()).thenReturn("aaa");
        when(ipodId3Info.getTitle()).thenReturn("aaa");
        when(ipodId3Info.getAlbum()).thenReturn("aaa");
        when(ipodId3Info.getPid()).thenReturn("2");
        when(ipodId3Info.getArtist()).thenReturn("aaa");
        when(ipodId3Info.getComposer()).thenReturn("aaa");
        when(ipodId3Info.getMediaType()).thenReturn(Constants.MediaType.PODCAST);
        setReflectPrivateFinalField("mIsPodcast").set(mIpodPlayer, true);
        mIpodPlayer.onTrackInfoChanged(ipodId3Info);

    }

    /**
     * @brief Method for testing onTrackInfoChanged method.
     */
    public void test_onTrackInfoChanged_podcast_false() throws NoSuchFieldException, IllegalAccessException {
        IpodId3Info ipodId3Info=mock(IpodId3Info.class);
        when(ipodId3Info.getArtist()).thenReturn("aaa");
        when(ipodId3Info.getTitle()).thenReturn("aaa");
        when(ipodId3Info.getAlbum()).thenReturn("aaa");
        when(ipodId3Info.getPid()).thenReturn("2");
        when(ipodId3Info.getArtist()).thenReturn("aaa");
        when(ipodId3Info.getComposer()).thenReturn("aaa");
        when(ipodId3Info.getMediaType()).thenReturn(Constants.MediaType.PODCAST);
        setReflectPrivateFinalField("mIsPodcast").set(mIpodPlayer, false);
        mIpodPlayer.onTrackInfoChanged(ipodId3Info);

    }

    /**
     * @brief Method for testing getShuffleStatus method.
     */
    @Test
    public void test_getShuffleStatus() {
        when(mIpodIapManagerProxy.getShuffleMode()).thenReturn(Constants.ShuffleStatus.SHUFFLE_ON);
        Assert.assertEquals(Constants.ShuffleStatus.SHUFFLE_ON, mIpodPlayer.getShuffleStatus());
    }

    /**
     * @brief Method for testing mapToMediaPlayStatus method.
     */
    @Test
    public void test_mapToMediaPlayStatus() {
        for (int i=0;i<10;i++)
        mIpodPlayer.mapToMediaPlayStatus(i);
    }

    /**
     * @brief Method for testing mapToIpodError method.
     */
    @Test
    public void test_mapToIpodError() {
       mIpodPlayer.mapToIpodError(IpodServiceConstants.IpodDeviceError.IPOD_DEVICE_CONNECT_ERROR);
       mIpodPlayer.mapToIpodError(IpodServiceConstants.IpodDeviceError.IPOD_DEVICE_UNKNOWN_ERROR);
       mIpodPlayer.mapToIpodError(IpodServiceConstants.IpodDeviceError.INVALID);
    }

    /**
     * @brief Method for testing notifyA2dpConnectionStatus method.
     */
    @Test
    public void test_notifyA2dpConnectionStatus() {
        mIpodPlayer.notifyA2dpConnectionStatus(1,1);
    }

    /**
     * @brief Method for testing onElapsedTimeAvailable method.
     */
    @Test
    public void test_onElapsedTimeAvailable() {
        mIpodPlayer.onElapsedTimeAvailable(1);
    }

    /**
     * @brief Method for testing getPlayStatus PLAY.
     */
    @Test
    public void test_getPlayStatus_PLAY() {
        when(mIpodIapManagerProxy.getPlayStatus()).thenReturn(Constants.PlayStatus.PLAY);
        Assert.assertEquals(true, mIpodPlayer.getPlayStatus());
    }

    /**
     * @brief Method for testing getPlayStatus PAUSE.
     */
    @Test
    public void test_getPlayStatus_PAUSE() {
        when(mIpodIapManagerProxy.getPlayStatus()).thenReturn(Constants.PlayStatus.PAUSE);
        Assert.assertEquals(false, mIpodPlayer.getPlayStatus());
    }

    /**
     * @brief Method for testing getPlayStatus STOP.
     */
    @Test
    public void test_getPlayStatus_STOP() {
        when(mIpodIapManagerProxy.getPlayStatus()).thenReturn(Constants.PlayStatus.STOP);
        Assert.assertEquals(false, mIpodPlayer.getPlayStatus());
    }

    /**
     * @brief Method for testing getRepeatStatus method.
     */
    @Test
    public void test_getRepeatStatus() {
        when(mIpodIapManagerProxy.getRepeatMode()).thenReturn(Constants.RepeatStatus.REPEAT_ALL);
        Assert.assertEquals(Constants.RepeatStatus.REPEAT_ALL, mIpodPlayer.getRepeatStatus());
    }

    /**
     * Method for testing getCurrentAlbumArt.
     */
    @Test
    public void getCurrentAlbumArt() {
        mIpodPlayer.getCurrentAlbumArt();
    }

    /**
     * Method for testing play.
     */
    @Test
    public void test_play() {
        mIpodPlayer.play();
        Mockito.verify(mIpodIapManagerProxy, atLeastOnce()).play();
    }

    /**
     * Method for testing pause.
     */
    @Test
    public void test_play_1() {
        mIpodPlayer.play(1);
        mIpodPlayer.play(0);
    }

    /**
     * Method for testing pause.
     */
    @Test
    public void test_pause() {
        mIpodPlayer.pause();
        Mockito.verify(mIpodIapManagerProxy, atLeastOnce()).pause();
    }

    /**
     * Method for testing pause.
     */
    @Test
    public void test_pause_1() {
        mIpodPlayer.pause(1);
        mIpodPlayer.pause(0);
    }

    /**
     * Method for testing skip- NEXT.
     */
    @Test
    public void test_skip_next() {
        mIpodPlayer.skip(Constants.SkipDirection.NEXT);
        Mockito.verify(mIpodIapManagerProxy, atLeastOnce()).next();
    }

    /**
     * Method for testing skip- PREV.
     */
    @Test
    public void test_skip_prev() {
        mIpodPlayer.skip(Constants.SkipDirection.PREV);
        Mockito.verify(mIpodIapManagerProxy, atLeastOnce()).previous();
    }

    /**
     * Method for testing getMediaCount .
     */
    @Test
    public void test_getMediaCount() {
        mIpodPlayer.getMediaCount();
    }

    /**
     * Method for testing forwardRewindSkip- Forward.
     */
    @Test
    public void test_forwardRewindSkip_fwd() {
        mIpodPlayer.forwardRewindSkip(Constants.SkipDirection.FORWARD);
        Mockito.verify(mIpodIapManagerProxy, atLeastOnce()).seek(0);
    }

    /**
     * Method for testing forwardRewindSkip- Rewind.
     */
    @Test
    public void test_forwardRewindSkip_rew() {
        mIpodPlayer.forwardRewindSkip(Constants.SkipDirection.REWIND);
        Mockito.verify(mIpodIapManagerProxy, atLeastOnce()).seek(0);
    }

    /**
     * Method for testing onTrackIndexChanged.
     */
    @Test
    public void test_onTrackIndexChanged() {
        mIpodPlayer.onTrackIndexChanged();
    }

    /**
     * @brief Method for testing jumpToPosition.
     */
    @Test
    public void test_jumpToPosition() {
        mIpodPlayer.jumpToPosition(100);
        Mockito.verify(mIpodIapManagerProxy, atLeastOnce()).seek(100);
    }

    /**
     * @brief Method for testing setShuffleStatus method.
     */
    @Test
    public void test_setShuffleStatus() {
        mIpodPlayer.shuffle(Constants.ShuffleStatus.SHUFFLE_OFF);
        Mockito.verify(mIpodIapManagerProxy, atLeastOnce()).shuffle();
    }

    /**
     * @brief Method for testing setShuffleStatus method.
     */
    @Test
    public void test_setShuffleStatus_1() {
        mIpodPlayer.shuffle(Constants.ShuffleStatus.SHUFFLE_OFF,Constants.KEY_PRESS_DOWN);
        mIpodPlayer.shuffle(Constants.ShuffleStatus.SHUFFLE_OFF,0);
        Mockito.verify(mIpodIapManagerProxy, atLeastOnce()).shuffle();
    }

    /**
     * @brief Method for testing setRepeatStatus method.
     */
    @Test
    public void test_setRepeatStatus() {
        mIpodPlayer.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
        Mockito.verify(mIpodIapManagerProxy, atLeastOnce()).repeat();
    }

    /**
     * @brief Method for testing setRepeatStatus method.
     */
    @Test
    public void test_setRepeatStatus_pressState() {
        mIpodPlayer.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL,Constants.KEY_PRESS_DOWN);
        Mockito.verify(mIpodIapManagerProxy, atLeastOnce()).repeat();
    }

    /**
     * @brief Method for testing getCurrentTrackData.
     */
    @Test
    public void test_getCurrentTrackData() {
        mIpodPlayer.getCurrentTrackInfo();
        Mockito.verify(mIpodIapManagerProxy, atLeastOnce()).getTrackInfo();

    }

    /**
     * @brief Method for testing seek startFastForward.
     */
    @Test
    public void test_seek_startFastForward() {
        SeekInfo seekInfo = new SeekInfo(Constants.SeekStatus.SEEK_START, Constants.SeekDirection.FAST_FORWARD);
        mIpodPlayer.seekMedia(seekInfo);
        Mockito.verify(mIpodIapManagerProxy, atLeastOnce()).startFastForward();
    }

    /**
     * @brief Method for testing seek stop.
     */
    @Test
    public void test_seek_stopFastForward() {
        SeekInfo seekInfo = new SeekInfo(Constants.SeekStatus.SEEK_STOP, Constants.SeekDirection.FAST_FORWARD);
        mIpodPlayer.seekMedia(seekInfo);
        Mockito.verify(mIpodIapManagerProxy, atLeastOnce()).stopFastForwardOrRewind();
    }

    /**
     * @brief Method for testing seek stop.
     */
    @Test
    public void test_seek_stopRewind() {
        SeekInfo seekInfo = new SeekInfo(Constants.SeekStatus.SEEK_STOP, Constants.SeekDirection.FAST_REWIND);
        mIpodPlayer.seekMedia(seekInfo);
        Mockito.verify(mIpodIapManagerProxy, atLeastOnce()).stopFastForwardOrRewind();
    }

    /**
     * @brief Method for testing start FAST_REWIND.
     */
    @Test
    public void test_seek_start_rewind() {
        SeekInfo seekInfo = new SeekInfo(Constants.SeekStatus.SEEK_START, Constants.SeekDirection.FAST_REWIND);
        mIpodPlayer.seekMedia(seekInfo);
        Mockito.verify(mIpodIapManagerProxy, atLeastOnce()).startRewind();
    }

    /**
     * @brief Method for testing seek Default.
     */
    @Test
    public void test_seekMedia_default() {
        SeekInfo seekInfo = new SeekInfo(Constants.SeekStatus.SEEK_START, 0);
        mIpodPlayer.seekMedia(seekInfo);
    }

    /**
     * @brief Method for testing onPlayStatusChanged.
     */
    @Test
    public void test_onPlayStatusChanged() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mUsbPort").set(mIpodPlayer, 1);
        mIpodPlayer.onPlayStatusChanged(IpodServiceConstants.IpodPlayStatus.PLAY);
        Mockito.verify(mIipodServiceNotification, atLeastOnce()).notifyPlayStatus(
                Constants.PlayStatus.PLAY, 1);

        mIpodPlayer.onPlayStatusChanged(IpodServiceConstants.IpodPlayStatus.STOP);
        mIpodPlayer.onPlayStatusChanged(IpodServiceConstants.IpodPlayStatus.UNKNOWN);

    }

    /**
     * @brief Method for testing onRepeatModeChanged.
     */
    @Test
    public void test_onRepeatModeChanged() {
        mIpodPlayer.onRepeatModeChanged(Constants.RepeatStatus.REPEAT_ONE);
        Mockito.verify(mIipodServiceNotification, atLeastOnce()).
                notifyRepeatStatus(Constants.RepeatStatus.REPEAT_ONE);
    }

    /**
     * @brief Method for testing onTrackMsOffsetChanged.
     * @exception  NoSuchFieldException : Handles unhandled NoSuchFieldException
     * @exception  IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_onTrackMsOffsetChanged() throws NoSuchFieldException, IllegalAccessException {
        int trackOffset = 1;
        int mTotalTrackDuration = 10;
        setReflectPrivateFinalField("mTotalTrackDuration").set(mIpodPlayer, mTotalTrackDuration);
        mIpodPlayer.onTrackMsOffsetChanged(trackOffset);
         Mockito.verify(mIipodServiceNotification, atLeastOnce()).
               notifyOnTrackMsOffsetChanged(trackOffset, mTotalTrackDuration);
    }

    /**
     * @brief Method for testing onShuffleModeChanged.
     */
    @Test
    public void test_onShuffleModeChanged() {
        mIpodPlayer.onShuffleModeChanged(Constants.ShuffleStatus.SHUFFLE_ON);
        Mockito.verify(mIipodServiceNotification, atLeastOnce()).
                notifyShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
    }

    /**
     * @brief Method for testing onIpodArtworkChanged.
     */
    @Test
    public void test_onIpodArtworkChanged() {
        String coverArtPath = null;
        mIpodPlayer.onIpodArtworkChanged(coverArtPath);
        Mockito.verify(mIipodServiceNotification, atLeastOnce()).notifyArtWorkChange(coverArtPath);
    }

    /**
     * @brief Method for testing getErrorStatus.
     */
    @Test
    public void test_getErrorStatus() {
       mIpodPlayer.getErrorStatus();
    }

    /**
     * @brief Method for testing executeStartPlaySequence.
     */
    @Test
    public void test_executeStartPlaySequence() {
        mIpodPlayer.executeStartPlaySequence(2);
    }

    /**
     * @brief Method for testing executeStopPlaySequence.
     */
    @Test
    public void test_executeStopPlaySequence() {
        mIpodPlayer.executeStopPlaySequence();
    }

    /**
     * Method for testing onIpodEvent.
     */
    @Test
    public void test_onIpodEvent()  {
        mIpodPlayer.onIpodEvent(1,1,1);
        mIpodPlayer.onIpodEvent(0x2000,1,1);

    }

    /**
     * @brief Method for testing onIpodAppInfoChanged.
     */
    @Test
    public void test_onIpodAppInfoChanged_null() {
        mIpodPlayer.onIpodAppInfoChanged(null, null);
    }

    /**
     * @brief Method for testing onIpodAppInfoChanged.
     */
    @Test
    public void test_onIpodAppInfoChanged_null_appName_podcast() {
        mIpodPlayer.onIpodAppInfoChanged(null, Constants.IpodAppBundleId.PODCAST);
    }

    /**
     * @brief Method for testing onIpodAppInfoChanged.
     */
    @Test
    public void test_onIpodAppInfoChanged_null_podcastbundle() {
        mIpodPlayer.onIpodAppInfoChanged(Constants.IpodAppName.PODCAST, null);
    }

    /**
     * @brief Method for testing onIpodAppInfoChanged.
     */
    @Test
    public void test_onIpodAppInfoChanged_podcast() {
        mIpodPlayer.onIpodAppInfoChanged(Constants.IpodAppName.PODCAST, Constants.IpodAppBundleId.PODCAST);
    }

    /**
     * @brief Method for testing onIpodAppInfoChanged.
     */
    @Test
    public void test_onIpodAppInfoChanged_null_appName_audiobook() {
        mIpodPlayer.onIpodAppInfoChanged(null, Constants.IpodAppBundleId.AUDIOBOOK);
    }

    /**
     * @brief Method for testing onIpodAppInfoChanged.
     */
    @Test
    public void test_onIpodAppInfoChanged_null_audiobook_bundle() {
        mIpodPlayer.onIpodAppInfoChanged(Constants.IpodAppName.AUDIOBOOK, null);
    }

    /**
     * @brief Method for testing onIpodAppInfoChanged.
     */
    @Test
    public void test_onIpodAppInfoChanged_audio() {
        mIpodPlayer.onIpodAppInfoChanged(Constants.IpodAppName.AUDIOBOOK,
                Constants.IpodAppBundleId.AUDIOBOOK);
    }

    /**
     * @brief Method for testing onIpodAppInfoChanged.
     */
    @Test
    public void test_onIpodAppInfoChanged_null_appName_music() {
        mIpodPlayer.onIpodAppInfoChanged(null, Constants.IpodAppBundleId.MUSIC);
    }

    /**
     * @brief Method for testing onIpodAppInfoChanged.
     */
    @Test
    public void test_onIpodAppInfoChanged_null_music_bundle() {
        mIpodPlayer.onIpodAppInfoChanged(Constants.IpodAppName.MUSIC, null);
    }

    /**
     * @brief Method for testing onIpodAppInfoChanged.
     */
    @Test
    public void test_onIpodAppInfoChanged_music() {
        mIpodPlayer.onIpodAppInfoChanged(Constants.IpodAppName.MUSIC,
                Constants.IpodAppBundleId.MUSIC);
    }


    /**
     * @brief Method for testing onTrackTotalDurationChanged.
     */
    @Test
    public void test_onTrackTotalDurationChanged() {
        mIpodPlayer.onTrackTotalDurationChanged(0);
    }

    /**
     * @brief Method to test notifyTrackOnAppChange
     */
    @Test
    public void test_notifyTrackOnAppChange() throws Exception{
        try {
            setReflectPrivateFinalField("mIipodServiceNotification").set(mIpodPlayer,
                    mIipodServiceNotification);
            setReflectPrivateFinalField("mIpodTrackInfo").set(mIpodPlayer,
                    new TrackInfo(mMediaMetaData, 1, 100));
            Method privateMethod = mIpodPlayer.getClass().getDeclaredMethod("notifyTrackOnAppChange",
                    int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mIpodPlayer, Constants.MediaType.AUDIOBOOK);
        } catch (IllegalAccessException | InvocationTargetException e) {
            TraceLog.exceptionLog("Exception",e);
        }
    }

    /**
     * @brief Method to test notifyTrackOnAppChange
     */
    @Test
    public void test_notifyTrackOnAppChange_metadata_null() throws Exception{
        try {
            setReflectPrivateFinalField("mIipodServiceNotification").set(mIpodPlayer,
                    mIipodServiceNotification);
            setReflectPrivateFinalField("mIpodTrackInfo").set(mIpodPlayer,
                    new TrackInfo(null, 1, 100));
            Method privateMethod = mIpodPlayer.getClass().getDeclaredMethod("notifyTrackOnAppChange",
                    int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mIpodPlayer, Constants.MediaType.AUDIOBOOK);
        } catch (IllegalAccessException | InvocationTargetException e) {
            TraceLog.exceptionLog("Exception",e);
        }
    }

    /**
     * @brief Method to test notifyTrackOnAppChange
     */
    @Test
    public void test_notifyTrackOnAppChange_trackinfo_null() throws Exception{
        try {
            setReflectPrivateFinalField("mIipodServiceNotification").set(mIpodPlayer,
                    mIipodServiceNotification);
            setReflectPrivateFinalField("mIpodTrackInfo").set(mIpodPlayer, null);
            Method privateMethod = mIpodPlayer.getClass().getDeclaredMethod("notifyTrackOnAppChange",
                    int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mIpodPlayer, Constants.MediaType.AUDIOBOOK);
        } catch (IllegalAccessException | InvocationTargetException e) {
            TraceLog.exceptionLog("Exception",e);
        }
    }

    /**
     * @brief Method for testing handleIpodError.
     */
    @Test
    public void test_handleIpodError() {
        mIpodPlayer.handleIpodError(0);
    }

    /**
     * @brief Method for testing notifyError.
     */
    @Test
    public void test_notifyError() {
        int errorStatus = 1;
        mIpodPlayer.notifyError(errorStatus);
        //TODO: Implementation is incomplete.
    }

    /**
     * @brief Method for testing onTracksNumChanged.
     */
    @Test
    public void test_onTracksNumChanged() {
        mIpodPlayer.onTracksNumChanged(1);
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mIpodPlayer = null;
    }

    /**
     * @brief Method for reflection of private final variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateFinalField(String declarable)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mIpodPlayer.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mIpodPlayer.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }
}