/**
 * @file        InbandSupportManagerTest.java
 * @brief       This class is used to handle ringtone play for non inband supported devices
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sumesh S S
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager;

import android.app.Application;
import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Environment;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;
/**
 * @brief Test class for InbandSupportManager
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({AudioManager.class, RingtoneManager.class})
public class InbandSupportManagerTest {
    /**
     * Instance of PowerMockRule.
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Instance of InbandSupportManager
     */
    @Mock
    InbandSupportManager sInstance;

    /**
     * Instance of Context
     */
    @Mock
    Context mContext;

    /**
     * Instance of MediaPlayer
     */
    @Mock
    MediaPlayer mMediaPlayer;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogerInstance;

    /**
     * Instance of InbandSupportManager
     */
    @InjectMocks
    InbandSupportManager mInbandSupportManager;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mInbandSupportManager = mock(InbandSupportManager.class);
        //PowerMockito.mockStatic(MediaPlayer.class);
    }

    /**
     * @brief test case for getInstance()
     */
    @Test
    public void test_getInstance() throws Exception {

        InbandSupportManager result = InbandSupportManager.getInstance(null);
        Assert.assertEquals(InbandSupportManager.getInstance(null), result);
    }

    /**
     * @brief test case for getInstance with instance null
     */
    @Test
    public void test_getInstance_withInstanceNull() throws Exception {
        Field field = InbandSupportManager.class.getDeclaredField("sInstance");
        field.setAccessible(true);
        field.set(mInbandSupportManager, null);
        InbandSupportManager result = InbandSupportManager.getInstance(mContext);
        Assert.assertEquals(result, InbandSupportManager.getInstance(mContext));
    }

    /**
     * @brief test case for startRingtonePlay()
     */
    @Test
    public void test_startRingtonePlay() throws Exception {
        Field field = InbandSupportManager.class.getDeclaredField("mMediaPlayer");
        field.setAccessible(true);
        field.set(mInbandSupportManager, mMediaPlayer);
        mInbandSupportManager.startRingtonePlay();
    }

    /**
     * @brief test case for startRingtonePlay with not playing.
     */
    @Test
    public void test_startRingtonePlay_withNotPlaying() throws Exception {
        Field field = InbandSupportManager.class.getDeclaredField("mMediaPlayer");
        field.setAccessible(true);
        field.set(mInbandSupportManager, mMediaPlayer);
        when(mMediaPlayer.isPlaying()).thenReturn(true);
        mInbandSupportManager.startRingtonePlay();
    }

    /**
     * @brief test case for startRingtonePlay with MediaPlayer null
     */
    @Test
    public void test_startRingtonePlay_withMediaPlayerNull() throws Exception {
        Field field = InbandSupportManager.class.getDeclaredField("mMediaPlayer");
        field.setAccessible(true);
        field.set(mInbandSupportManager, null);
        when(mMediaPlayer.isPlaying()).thenReturn(true);
        mInbandSupportManager.startRingtonePlay();
    }

    /**
     * @brief test case for stopRingtonePlay
     */
    @Test
    public void test_stopRingtonePlay() throws Exception {
        Field field = InbandSupportManager.class.getDeclaredField("mMediaPlayer");
        field.setAccessible(true);
        field.set(mInbandSupportManager, mMediaPlayer);
        when(mMediaPlayer.isPlaying()).thenReturn(true);
        mInbandSupportManager.stopRingtonePlay();
    }

    /**
     * @brief test case for stopRingtonePlay with media player null
     */
    @Test
    public void test_stopRingtonePlay_withMediaPlayerNull() throws Exception {
        mInbandSupportManager.stopRingtonePlay();
    }

    /**
     * @brief test case for isRingtonePlaying()
     */
    @Test
    public void test_isRingtonePlaying() throws Exception {

        Field mediaPlayer=InbandSupportManager.class.getDeclaredField("mMediaPlayer");
        mediaPlayer.setAccessible(true);
        mediaPlayer.set(mInbandSupportManager,mMediaPlayer);
        when(mMediaPlayer.isPlaying()).thenReturn(true);
        boolean result = mInbandSupportManager.isRingtonePlaying();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief test case for setUpRingtone
     */
    @Test
    public void test_setUpRingtone() throws Exception {
        AudioAttributes attrs = mock(AudioAttributes.class);
        //PowerMockito.mockStatic(AudioManager.class);
        //PowerMockito.mockStatic(MediaPlayer.class);
        mInbandSupportManager.setUpRingtone(attrs);
    }

    /**
     * @brief test case for setUpRingtone with context null
     */
    @Test
    public void test_setUpRingtone_contextNull() throws Exception {
        AudioAttributes attrs = mock(AudioAttributes.class);
        Field field = InbandSupportManager.class.getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mInbandSupportManager, null);
        mInbandSupportManager.setUpRingtone(attrs);
    }

    /**
     * @brief test case for onPrepared with DefaultRingtonePlayStatus true/false
     */
    @Test
    public void test_onPrepared() throws Exception {
        Field field = InbandSupportManager.class.getDeclaredField("mDefaultRingtonePlayStatus");
        field.setAccessible(true);
        field.set(mInbandSupportManager, true);
        MediaPlayer mediaPlayer = mock(MediaPlayer.class);
        mInbandSupportManager.onPrepared(mediaPlayer);
        field.set(mInbandSupportManager, false);
        mInbandSupportManager.onPrepared(mediaPlayer);
    }

    /**
     * @brief test case for setDefaultRingtonePlaying.
     */
    @Test
    public void set_defaultRingtonePlaying() throws Exception {
        mInbandSupportManager.setDefaultRingtonePlaying(true);
    }

}
