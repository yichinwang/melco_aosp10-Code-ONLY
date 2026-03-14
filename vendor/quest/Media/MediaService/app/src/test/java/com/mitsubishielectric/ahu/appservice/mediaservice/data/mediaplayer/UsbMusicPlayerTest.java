/**
 * @file        UsbMusicPlayerTest.java
 * @brief       This file contains the Junit test cases for UsbMusicPlayer class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.mediaplayer;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.MAX_VOLUME;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.MIN_VOLUME;

import android.media.AudioAttributes;
import android.media.MediaPlayer;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

import java.io.IOException;
import java.lang.reflect.Field;

/**
 * @brief Class contains the JUnit test cases for UsbMusicPlayer class.
 * All the test cases for methods in the UsbMusicPlayer is included in this class.
 */
@SuppressWarnings("JavaDoc")
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class UsbMusicPlayerTest {

    /**
     * Variable to keep UsbMusicPlayer
     */
    private UsbMusicPlayer mUsbMusicPlayer;

    /**
     * Variable store mock object of MediaPlayer
     */
    @Mock
    private MediaPlayer mMediaPlayer;

    /**
     * Variable store mock object of IEventListener
     */
    @Mock
    private IEventListener mEventListener;

    /**
     * Variable store mock object of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to keep IsSourceSet.
     */
    private boolean mIsSourceSet;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() {
        PowerMockito.mockStatic(LogUtility.class);
        mLogUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", mLogUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        mUsbMusicPlayer = new UsbMusicPlayer();
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", mMediaPlayer);
        Whitebox.setInternalState(mUsbMusicPlayer, "mEventListener", mEventListener);
    }

    /**
     * @brief Method to test onError IO.
     */
    @Test
    public void test_onError_io() {
        boolean result = mUsbMusicPlayer.onError(mMediaPlayer, Constants.FILE_NOT_SUPPORT_ERROR,
                MediaPlayer.MEDIA_ERROR_IO);
        assertEquals(result, true);
    }

    /**
     * @brief Method to test onError Malformed.
     */
    @Test
    public void test_onError_malformed() {
        boolean result = mUsbMusicPlayer.onError(mMediaPlayer, Constants.FILE_NOT_SUPPORT_ERROR,
                MediaPlayer.MEDIA_ERROR_MALFORMED);
        assertEquals(result, true);
    }

    /**
     * @brief Method to test OnError Unsupported.
     */
    @Test
    public void test_onError_unsupported() {
        boolean result = mUsbMusicPlayer.onError(mMediaPlayer, Constants.FILE_NOT_SUPPORT_ERROR,
                MediaPlayer.MEDIA_ERROR_UNSUPPORTED);
        assertEquals(result, true);
    }

    /**
     * @brief Method to test onError Timedout.
     */
    @Test
    public void test_onError_timedout() {
        boolean result = mUsbMusicPlayer.onError(mMediaPlayer, Constants.UNKNOWN_ERROR,
                MediaPlayer.MEDIA_ERROR_TIMED_OUT);
        assertEquals(result, true);
    }

    /**
     * @brief Method to test onError default.
     */
    @Test
    public void test_onError_default() {
        boolean result = mUsbMusicPlayer.onError(mMediaPlayer, Constants.UNKNOWN_ERROR, 0);
        assertEquals(result, true);
    }

    /**
     * @brief Method to test seek to audio.
     * @exception IllegalStateException
     */
    @Test
    public void test_seekToValue() throws Exception {
        mUsbMusicPlayer.seekToValue(1500);
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", (Object[]) null);
        mUsbMusicPlayer.seekToValue(1500);
        mIsSourceSet = true;
        setPrivateField("mIsSourceSet", mIsSourceSet);
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", mMediaPlayer);
        doThrow(IllegalStateException.class).when(mMediaPlayer).seekTo(anyInt());
        mUsbMusicPlayer.seekToValue(-5);
    }

    /**
     * @brief Method to test seek to audio.
     * @exception IllegalStateException
     */
    @Test
    public void test_seekToValue_invalidArgument() {
        mUsbMusicPlayer.seekToValue(-5);
    }

    /**
     * @brief Method to test seek to audio.
     * @exception IllegalStateException
     */
    @Test
    public void test_seekToValue_exception() {
        mUsbMusicPlayer.seekToValue(1500);
    }

    /**
     * @brief Method to test pause audio
     * @exception IllegalStateException
     */
    @Test
    public void test_pausePlayer() throws Exception {
        mUsbMusicPlayer.pausePlayer();
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", (Object[]) null);
        mUsbMusicPlayer.pausePlayer();
        mIsSourceSet = true;
        setPrivateField("mIsSourceSet", mIsSourceSet);
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", mMediaPlayer);
        doThrow(IllegalStateException.class).when(mMediaPlayer).pause();
        mUsbMusicPlayer.pausePlayer();
    }

    /**
     * @brief Method to test resume play.
     * @exception IllegalStateException
     */
    @Test
    public void test_resume() {
        mUsbMusicPlayer.resume();
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", (Object[]) null);
        mUsbMusicPlayer.resume();
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", mMediaPlayer);
        mUsbMusicPlayer.resume();
    }

    /**
     * @brief Method to test stop player.
     * @exception IllegalStateException
     */
    @Test
    public void test_stopPlayer() {
        mUsbMusicPlayer.stopPlayer();
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", mMediaPlayer);
        doThrow(IllegalStateException.class).when(mMediaPlayer).setOnErrorListener(null);
        mUsbMusicPlayer.stopPlayer();
    }

    /**
     * @brief Method to test reset player.
     * @exception IllegalStateException
     */
    @Test
    public void test_resetPlayer() {
        mUsbMusicPlayer.reset();
    }

    /**
     * @brief Method to test release player.
     * @exception IllegalStateException
     */
    @Test
    public void test_releasePlayer() {
        mUsbMusicPlayer.releasePlayer();
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", mMediaPlayer);
        doThrow(IllegalStateException.class).when(mMediaPlayer).release();
        mUsbMusicPlayer.releasePlayer();
    }

    /**
     * @brief Method to test set source to player.
     * @exception IllegalStateException
     * @exception java.io.IOException
     */
    @Test
    public void test_setSourceToPlayer() throws Exception {
        mUsbMusicPlayer.setSourceToPlayer("/home/Songs");
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", mMediaPlayer);
        doThrow(IllegalStateException.class).when(mMediaPlayer).setDataSource("/home/Songs");
        mUsbMusicPlayer.setSourceToPlayer("/home/Songs");
    }

    /**
     * @brief Method to test set source to player with null input.
     * @exception IllegalStateException
     * @exception java.io.IOException
     */
    @Test
    public void test_setSourceToPlayer_nullInput() {
        mUsbMusicPlayer.setSourceToPlayer(null);
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", (Object[]) null);
        mUsbMusicPlayer.setSourceToPlayer(null);
    }

    /**
     * @brief Method to test set source to player when exception occured,
     * @exception IllegalStateException
     * @exception java.io.IOException
     */
    @Test
    public void test_setSourceToPlayer_exception() throws IOException {
        mUsbMusicPlayer.setSourceToPlayer("");
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", mMediaPlayer);
        doThrow(IOException.class).when(mMediaPlayer).setDataSource("");
        mUsbMusicPlayer.setSourceToPlayer("");
    }

    /**
     * @brief Method to test get play status
     * @exception IllegalStateException
     */
    @Test
    public void test_getPlayStatus() {
        boolean result = mUsbMusicPlayer.getPlayStatus();
        assertEquals(result, false);
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", (Object[]) null);
        mUsbMusicPlayer.getPlayStatus();
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", mMediaPlayer);
        doThrow(IllegalStateException.class).when(mMediaPlayer).isPlaying();
        mUsbMusicPlayer.getPlayStatus();
    }

    /**
     * @brief Method to test prepare media player for play.
     * @exception IllegalStateException
     */
    @Test
    public void test_prepareForPlay() {
        mUsbMusicPlayer.prepareForPlay();
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", (Object[]) null);
        mUsbMusicPlayer.prepareForPlay();
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", mMediaPlayer);
        doThrow(IllegalStateException.class).when(mMediaPlayer).isPlaying();
        mUsbMusicPlayer.prepareForPlay();
    }

    /**
     * @brief Method to test  if media player source is already set.
     */
    @Test
    public void test_isSourceSet() {
        boolean result = mUsbMusicPlayer.isSourceSet();
        assertEquals(result, false);
    }

    /**
     * @brief Method to test get song duration.
     */
    @Test
    public void test_getSongDuration() {
        int result = mUsbMusicPlayer.getSongDuration();
        assertNotNull(result);
        mUsbMusicPlayer.getSongDuration();
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", mMediaPlayer);
        doThrow(IllegalStateException.class).when(mMediaPlayer).getDuration();
        mUsbMusicPlayer.getSongDuration();
    }

    /**
     * @brief Method to test result event of preparedAsync.
     */
    @Test
    public void test_onPrepared() throws Exception {
        mUsbMusicPlayer.onPrepared(mMediaPlayer);
        Whitebox.setInternalState(mUsbMusicPlayer, "mEventListener", (Object[]) null);
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", (Object[]) null);
        mUsbMusicPlayer.onPrepared(mMediaPlayer);
    }

    /**
     * @brief Method to test onCompletion event.
     */
    @Test
    public void test_onCompletion() {
        mUsbMusicPlayer.onCompletion(mMediaPlayer);
        Whitebox.setInternalState(mUsbMusicPlayer, "mEventListener", (Object[]) null);
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", (Object[]) null);
        mUsbMusicPlayer.onCompletion(mMediaPlayer);
    }

    /**
     * @brief Method to test set eventListener.
     */
    @Test
    public void test_setEventListener() {
        mUsbMusicPlayer.setEventListener(mEventListener);
    }

    /**
     * @brief Method to test set play back speed.
     */
    @Test
    public void test_setPlayBackSpeed_InvalidDirection() {
        mUsbMusicPlayer.setPlayBackSpeed(1);
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", (Object) null);
        mUsbMusicPlayer.setPlayBackSpeed(1);
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", mMediaPlayer);
        mUsbMusicPlayer.setPlayBackSpeed(1);
    }

    /**
     * @brief Method to test set play back speed.
     */
    @Test
    public void test_setPlayBackSpeed_fastForward() {
        mUsbMusicPlayer.setPlayBackSpeed(3);
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", (Object[]) null);
        mUsbMusicPlayer.setPlayBackSpeed(3);
    }

    /**
     * @brief Method to test set play back speed.
     */
    @Test
    public void test_setPlayBackSpeed_fastRewind() {
        mUsbMusicPlayer.setPlayBackSpeed(4);
    }

    /**
     * @brief Method to test set reset speed.
     */
    @Test
    public void test_resetSpeed() {
        mUsbMusicPlayer.resetSpeed();
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", (Object[]) null);
        mUsbMusicPlayer.resetSpeed();
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", mMediaPlayer);
        doThrow(IllegalStateException.class).when(mMediaPlayer).setVolume(MAX_VOLUME, MAX_VOLUME);
        mUsbMusicPlayer.resetSpeed();
    }

    /**
     * @brief Method to test set current progress
     */
    @Test
    public void test_setCurrentProgress() {
        mUsbMusicPlayer.setCurrentProgress(1);
    }

    /**
     * @brief Method to test get current progress.
     */
    @Test
    public void test_getCurrentProgress() {
        mUsbMusicPlayer.getCurrentProgress();
    }

    /**
     * @brief Method to test set player
     */
    @Test
    public void test_setPlayer() {
        mUsbMusicPlayer.setPlayer();
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", (Object[]) null);
        mUsbMusicPlayer.setPlayer();
        Whitebox.setInternalState(mUsbMusicPlayer, "mMediaPlayer", mMediaPlayer);
        doThrow(IllegalStateException.class).when(mMediaPlayer).setOnErrorListener(null);
        mUsbMusicPlayer.setPlayer();
    }

    /**
     * @brief Method to test resetTotalElapsedTime
     */
    @Test
    public void test_resetTotalElapsedTime() {
        mUsbMusicPlayer.resetTotalElapsedTime();
    }

    /**
     * @brief Method to test getTotalElapsedTime()
     */
    @Test
    public void test_getTotalElapsedTime() {
        int result = mUsbMusicPlayer.getTotalElapsedTime();
        assertNotNull(result);
    }

    /**
     * @brief Method to test isPauseActionPending
     */
    @Test
    public void test_isPauseActionPending() {
        boolean result = mUsbMusicPlayer.isPauseActionPending();
        assertEquals(result, false);
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mUsbMusicPlayer = null;
    }

    /**
     * @brief Method for test setPrivateField
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mUsbMusicPlayer.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mUsbMusicPlayer, value);
    }
}