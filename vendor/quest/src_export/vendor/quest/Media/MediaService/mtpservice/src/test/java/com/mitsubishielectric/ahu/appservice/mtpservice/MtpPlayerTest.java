/**
 * @file      MtpPlayerTest.java
 * @brief     This file contains the Junit test cases for MtpPlayer class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Resmi T M
 */

package com.mitsubishielectric.ahu.appservice.mtpservice;

import com.mitsubishielectric.ahu.appservice.mtpservice.mtpbrowserclient.MtpServiceClient;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static junit.framework.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Class contains the JUnit test cases for MtpPlayer class.
 * All the test cases for methods in the MtpServiceInterface is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class MtpPlayerTest {

    /**
     * Member variable for keeping the instance of MtpPlayer
     */
    private MtpPlayer mMtpPlayer;

    /**
     * Member variable for keeping the instance of IMtpServiceNotification.
     */
    @Mock
    private IMtpServiceNotification mIMtpServiceNotification;

    /**
     * Member variable for keeping the instance of TrackInfo.
     */
    @Mock
    private TrackInfo mTrackInfo;
    /**
     * Member variable for keeping the instance of BrowseContext.
     */
    @Mock
    private BrowseContext mBrowseContext;

    /**
     * Member variable for keeping the instance of SeekInfo.
     */
    @Mock
    private SeekInfo mSeekInfo;

    /**
     * Member variable for keeping the instance of MtpServiceClient.
     */
    private MtpServiceClient mMtpServiceClient;

    /**
     * Member variable for keeping the instance of MediaIndexingStatus.
     */
    @Mock
    private MediaIndexingStatus mMediaIndexingStatus;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMtpServiceClient = mock(MtpServiceClient.class);
        mMtpPlayer = new MtpPlayer(mIMtpServiceNotification);
        Whitebox.setInternalState(mMtpPlayer, "mMtpServiceClient", mMtpServiceClient);
    }

    /**
     * Method for testing initPlayer.
     */
    @Test
    public void test_initPlayer() {
        mMtpPlayer.initPlayer();
        //TODO: need to complete correct implementation
    }

    /**
     * @brief Method for testing playUsingContext.
     */
    @Test
    public void test_playUsingContext() {
        mMtpPlayer.playUsingContext(mBrowseContext);
        Mockito.verify(mMtpServiceClient, Mockito.atLeastOnce()).playUsingContext(mBrowseContext);
    }

    /**
     * Method for testing paly.
     */
    @Test
    public void test_play() {
        mMtpPlayer.play();
        Mockito.verify(mMtpServiceClient, Mockito.atLeastOnce()).play();
    }

    /**
     * Method for testing pause.
     */
    @Test
    public void test_pause() {
        mMtpPlayer.pause(false);
        Mockito.verify(mMtpServiceClient, Mockito.atLeastOnce()).pause(false);
    }

    /**
     * Method for testing skip.
     */
    @Test
    public void test_skip() {
        mMtpPlayer.skip(Constants.SkipDirection.NEXT);
        Mockito.verify(mMtpServiceClient, Mockito.atLeastOnce()).skip(Constants.SkipDirection.NEXT);
    }

    /**
     * Method for testing seek.
     */
    @Test
    public void test_seek() {
        mMtpPlayer.seek(mSeekInfo);
        Mockito.verify(mMtpServiceClient, Mockito.atLeastOnce()).seek(mSeekInfo);
    }

    /**
     * @brief Method for testing setShuffleStatus method.
     */
    @Test
    public void test_setShuffleStatus() {
        mMtpPlayer.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        Mockito.verify(mMtpServiceClient, Mockito.atLeastOnce()).setShuffleStatus
                (Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * @brief Method for testing getShuffleStatus method.
     */
    @Test
    public void test_getShuffleStatus() {
        Mockito.when(mMtpServiceClient.getShuffleStatus()).thenReturn
                (Constants.ShuffleStatus.SHUFFLE_ON);
        assertEquals( mMtpPlayer.getShuffleStatus(), Constants.ShuffleStatus.SHUFFLE_ON);
    }

    /**
     * @brief Method for testing setRepeatStatus method.
     */
    @Test
    public void test_setRepeatStatus() {
        mMtpPlayer.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
        Mockito.verify(mMtpServiceClient, Mockito.atLeastOnce()).setRepeatStatus
                (Constants.RepeatStatus.REPEAT_ALL);
    }

    /**
     * @brief Method for testing getRepeatStatus method.
     */
    @Test
    public void test_getRepeatStatus() {
        Mockito.when(mMtpServiceClient.getRepeatStatus()).thenReturn
                (Constants.RepeatStatus.REPEAT_ONE);
        assertEquals( mMtpPlayer.getRepeatStatus(),Constants.RepeatStatus.REPEAT_ONE);
    }

    /**
     * @brief Method for testing jumpToPosition.
     */
    @Test
    public void test_jumpToPosition() {
        mMtpPlayer.jumpToPosition(100);
        Mockito.verify(mMtpServiceClient, Mockito.atLeastOnce()).jumpToPosition(100);
    }

    /**
     * @brief Method for testing getPlayStatus.
     */
    @Test
    public void test_getPlayStatus() {
        Mockito.when(mMtpServiceClient.getPlayStatus()).thenReturn(true);
        assertEquals(mMtpPlayer.getPlayStatus(), true);
    }

    /**
     * @brief Method for testing getCurrentTrackData.
     */
    @Test
    public void test_getCurrentTrackData() {
        Mockito.when(mMtpServiceClient.getCurrentTrackData()).thenReturn(mTrackInfo);
        assertEquals(mMtpPlayer.getCurrentTrackData(), mTrackInfo);
    }

    /**
     * @brief Method for testing readAlbumArt.
     */
    @Test
    public void test_readAlbumArt() {
        Mockito.when(mMtpServiceClient.readAlbumArt()).thenReturn("album art path");
        assertEquals(mMtpPlayer.readAlbumArt(), "album art path");
    }

    /**
     * @brief Method for testing getErrorStatus.
     */
    @Test
    public void test_getErrorStatus() {
        Mockito.when(mMtpServiceClient.getErrorStatus()).thenReturn(1);
        assertEquals(mMtpPlayer.getErrorStatus(), 1);
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mMtpPlayer = null;
    }
}