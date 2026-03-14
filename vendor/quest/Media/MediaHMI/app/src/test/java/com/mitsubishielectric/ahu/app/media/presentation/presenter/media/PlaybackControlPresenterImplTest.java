/**
 * @file       PlaybackControlPresenterImplTest.java
 * @brief      This file contains test implementation of PlaybackControlPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;


import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.IMediaServiceRequests;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaProgress;
import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.media.PlaybackControlModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IPlaybackControlView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for PlaybackControlPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaBaseModelImpl.class, IMediaServiceRequests.class, LogUtility.class})
public class PlaybackControlPresenterImplTest {

    /**
     * Variable to store mock object of IPlaybackControlView
     */
    @Mock
    IPlaybackControlView mPlaybackControlView;

    /**
     * Variable to store mock object of PlaybackControlModelImpl
     */
    @Mock
    PlaybackControlModelImpl mPlaybackControlModel;

    /**
     * Variable to store mock object of DeviceConnectionInfo
     */
    @Mock
    DeviceConnectionInfo mDeviceConnectionInfo;

    /**
     * Variable to store mock object of TrackInfo
     */
    @Mock
    TrackInfo mTrackInfo;

    /**
     * Variable to store mock object of SeekInfo
     */
    @Mock
    SeekInfo mSeekInfo;

    /**
     * Variable to store mock object of PlaybackControlPresenterImpl
     */
    @Mock
    PlaybackControlPresenterImpl mPlaybackControlPresenterImpl;

    /**
     * Variable to store mock object of IMediaBaseModel
     */
    @Mock
    IMediaBaseModel mMediaBaseModel;

    /**
     * Variable to store mock object of MediaProgress
     */
    @Mock
    MediaProgress mMediaProgress;

    /**
     * Variable to store mock object of ControllerList
     */
    @Mock
    ControllerList mControllerList;

    /**
     * Variable to store invalid value
     */
    int INAVLID_VALUE = -1;

    /**
     * Variable to store invalid value
     */
    @Mock
    MediaIndexingStatus mIndexingStatus;

    /**
     * Variable to store error type
     */
    int mErrorType;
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
        PowerMockito.mockStatic(IMediaServiceRequests.class);
        PowerMockito.suppress(MemberMatcher.methodsDeclaredIn(IMediaServiceRequests.class));
        MockitoAnnotations.initMocks(this);
        mPlaybackControlPresenterImpl = new PlaybackControlPresenterImpl(mPlaybackControlView);
        Whitebox.setInternalState(mPlaybackControlPresenterImpl, "mPlaybackControlModel", mPlaybackControlModel);
    }

    /**
     * @brief Method to test play
     */
    @Test
    public void test_play() {
        mPlaybackControlPresenterImpl.play();
        verify(mPlaybackControlModel, times(1)).play();
    }

    /**
     * @brief Method to test playPressAction with press state
     */
    @Test
    public void test_playPressAction_press() {
        mPlaybackControlPresenterImpl.playPressAction(Constants.KEY_PRESS_DOWN);
        verify(mPlaybackControlModel, times(1)).playPressAction(Constants.KEY_PRESS_DOWN);
    }

    /**
     * @brief Method to test playPressAction with release state
     */
    @Test
    public void test_playPressAction_release() {
        mPlaybackControlPresenterImpl.playPressAction(Constants.KEY_PRESS_RELEASE);
        verify(mPlaybackControlModel, times(1)).playPressAction(Constants.KEY_PRESS_RELEASE);
    }

    /**
     * @brief Method to test pause
     */
    @Test
    public void test_pause() {
        mPlaybackControlPresenterImpl.pause();
        verify(mPlaybackControlModel, times(1)).pause();
    }

    /**
     * @brief Method to test pausePressAction with press state
     */
    @Test
    public void test_pausePressAction_press() {
        mPlaybackControlPresenterImpl.pausePressAction(Constants.KEY_PRESS_DOWN);
        verify(mPlaybackControlModel, times(1)).pausePressAction(Constants.KEY_PRESS_DOWN);
    }

    /**
     * @brief Method to test pausePressAction with release state
     */
    @Test
    public void test_pausePressAction_release() {
        mPlaybackControlPresenterImpl.pausePressAction(Constants.KEY_PRESS_RELEASE);
        verify(mPlaybackControlModel, times(1)).pausePressAction(Constants.KEY_PRESS_RELEASE);
    }

    /**
     * @brief Method to test skip with next
     */
    @Test
    public void test_skip_next() {
        mPlaybackControlPresenterImpl.skip(Constants.SkipDirection.NEXT,MediaConstants.CONST_ONE);
        verify(mPlaybackControlModel, times(1)).
                skip(Constants.SkipDirection.NEXT,MediaConstants.CONST_ONE);
    }

    /**
     * @brief Method to test skip with invalid
     */
    @Test
    public void test_skip_next_invalid() {
        mPlaybackControlPresenterImpl.skip(INAVLID_VALUE,MediaConstants.CONST_ONE);
        verify(mPlaybackControlModel, times(1)).skip(INAVLID_VALUE,MediaConstants.CONST_ONE);
    }

    /**
     * @brief Method to test skip with prev
     */
    @Test
    public void test_skip_prev() {
        mPlaybackControlPresenterImpl.skip(Constants.SkipDirection.PREV,MediaConstants.CONST_ONE);
        verify(mPlaybackControlModel, times(1)).
                skip(Constants.SkipDirection.PREV,MediaConstants.CONST_ONE);
    }

    /**
     * @brief Method to test forwardRewindSkip with forward
     */
    @Test
    public void test_forwardRewindSkip_fwd() {
        mPlaybackControlPresenterImpl.forwardRewindSkip(Constants.SkipDirection.FORWARD);
        verify(mPlaybackControlModel, times(1)).
                forwardRewindSkip(Constants.SkipDirection.FORWARD);
    }

    /**
     * @brief Method to test forwardRewindSkip with forward
     */
    @Test
    public void test_forwardRewindSkip_rew() {
        mPlaybackControlPresenterImpl.forwardRewindSkip(Constants.SkipDirection.REWIND);
        verify(mPlaybackControlModel, times(1)).
                forwardRewindSkip(Constants.SkipDirection.REWIND);
    }

    /**
     * @brief Method to test nextPressAction with press state
     */
    @Test
    public void test_nextPressAction_press() {
        mPlaybackControlPresenterImpl.nextPressAction(Constants.KEY_PRESS_DOWN);
        verify(mPlaybackControlModel, times(1)).
        nextPressAction(Constants.KEY_PRESS_DOWN);
    }

    /**
     * @brief Method to test nextPressAction with release state
     */
    @Test
    public void test_nextPressAction_release() {
        mPlaybackControlPresenterImpl.nextPressAction(Constants.KEY_PRESS_RELEASE);
        verify(mPlaybackControlModel, times(1)).
        nextPressAction(Constants.KEY_PRESS_RELEASE);
    }

    /**
     * @brief Method to test previousPressAction with press state
     */
    @Test
    public void test_previousPressAction_press() {
        mPlaybackControlPresenterImpl.previousPressAction(Constants.KEY_PRESS_DOWN);
        verify(mPlaybackControlModel, times(1)).
        previousPressAction(Constants.KEY_PRESS_DOWN);
    }

    /**
     * @brief Method to test previousPressAction with release state
     */
    @Test
    public void test_previousPressAction_release() {
        mPlaybackControlPresenterImpl.previousPressAction(Constants.KEY_PRESS_RELEASE);
        verify(mPlaybackControlModel, times(1)).
        previousPressAction(Constants.KEY_PRESS_RELEASE);
    }

    /**
     * @brief Method to test jumpToPosition
     */
    @Test
    public void test_skip_jumpToPosition() {
        mPlaybackControlPresenterImpl.jumpToPosition(1);
        verify(mPlaybackControlModel, times(1)).jumpToPosition(1);
    }

    /**
     * @brief Method to test jumpToPosition invalid
     */
    @Test
    public void test_skip_jumpToPosition_invalid() {
        mPlaybackControlPresenterImpl.jumpToPosition(INAVLID_VALUE);
        verify(mPlaybackControlModel, times(1)).jumpToPosition(INAVLID_VALUE);
    }

    /**
     * @brief Method to test getCurrentMediaProgress
     */
    @Test
    public void test_getCurrentMediaProgress() {
        mPlaybackControlPresenterImpl.getCurrentMediaProgress();
        verify(mPlaybackControlModel, times(1)).getCurrentMediaProgress();
    }

    /**
     * @brief Method to test getCurrentPlayStatus false
     */
    @Test
    public void test_getCurrentPlayStatus_false() {
        when(mMediaBaseModel.getCurrentPlayStatus()).thenReturn(0);

        mPlaybackControlPresenterImpl.getCurrentPlayStatus();
        assertEquals(0, mPlaybackControlPresenterImpl.getCurrentPlayStatus());
    }

    /**
     * @brief Method to test onNotifyPlayStatus with play
     */
    @Test
    public void test_onNotifyPlayStatus_play() {
        mPlaybackControlPresenterImpl.onNotifyPlayStatus(Constants.PlayStatus.PLAY);
        verify(mPlaybackControlView, times(1)).
                onNotifyPlayStatus(Constants.PlayStatus.PLAY);
    }

    /**
     * @brief Method to test onNotifyPlayStatus with pause
     */
    @Test
    public void test_onNotifyPlayStatus_pause() {
        mPlaybackControlPresenterImpl.onNotifyPlayStatus(Constants.PlayStatus.PAUSE);
        verify(mPlaybackControlView, times(1)).
                onNotifyPlayStatus(Constants.PlayStatus.PAUSE);
    }

    /**
     * @brief Method to test onNotifyPlayStatus with invalid
     */
    @Test
    public void test_onNotifyPlayStatus_invalid() {
        mPlaybackControlPresenterImpl.onNotifyPlayStatus(INAVLID_VALUE);
        verify(mPlaybackControlView, times(1)).
                onNotifyPlayStatus(INAVLID_VALUE);
    }

    /**
     * @brief Method to test onNotifyProgressUpdate
     */
    @Test
    public void test_onNotifyProgressUpdate() {
        mPlaybackControlPresenterImpl.onNotifyProgressUpdate(mMediaProgress);
        verify(mPlaybackControlView, times(1)).
                onNotifyProgressUpdate(mMediaProgress);
    }

    /**
     * @brief Method to test onNotifyProgressUpdate with null values
     */
    @Test
    public void test_onNotifyProgressUpdate_null() {
        mPlaybackControlPresenterImpl.onNotifyProgressUpdate(null);
        verify(mPlaybackControlView, times(1)).
                onNotifyProgressUpdate(null);
    }

    /**
     * @brief Method to test onNotifyDeviceConnection
     */
    @Test
    public void test_onNotifyDeviceConnection() {
        mPlaybackControlPresenterImpl.onNotifyDeviceConnection(mDeviceConnectionInfo);
        verify(mPlaybackControlView, times(1)).
                onNotifyDeviceConnection(mDeviceConnectionInfo);
    }

    /**
     * @brief Method to test onNotifyDeviceConnection with null values
     */
    @Test
    public void test_onNotifyDeviceConnection_null() {
        DeviceConnectionInfo emptyDeviceConnectionInfo = null;
        mPlaybackControlPresenterImpl.onNotifyDeviceConnection(emptyDeviceConnectionInfo);
        verify(mPlaybackControlView, times(1)).
                onNotifyDeviceConnection(emptyDeviceConnectionInfo);
    }

    /**
     * @brief Method to test setShuffleStatus with shuffle OFF
     */
    @Test
    public void test_setShuffleStatus_OFF() {
        mPlaybackControlPresenterImpl.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        verify(mPlaybackControlModel, times(1)).
                setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * @brief Method to test setShuffleStatusPressAction with shuffle OFF and press state
     */
    @Test
    public void test_setShuffleStatusPressAction_OFF_press() {
        mPlaybackControlPresenterImpl.setShuffleStatusPressAction(Constants.ShuffleStatus.SHUFFLE_OFF,
                Constants.KEY_PRESS_DOWN);
        verify(mPlaybackControlModel, times(1))
                .setShuffleStatusPressAction(Constants.ShuffleStatus.SHUFFLE_OFF, Constants.KEY_PRESS_DOWN);
    }

    /**
     * @brief Method to test setShuffleStatusPressAction with shuffle OFF and press state
     */
    @Test
    public void test_setShuffleStatusPressAction_OFF_release() {
        mPlaybackControlPresenterImpl.setShuffleStatusPressAction(Constants.ShuffleStatus.SHUFFLE_OFF,
                Constants.KEY_PRESS_RELEASE);
        verify(mPlaybackControlModel, times(1))
        .setShuffleStatusPressAction(Constants.ShuffleStatus.SHUFFLE_OFF, Constants.KEY_PRESS_RELEASE);
    }

    /**
     * @brief Method to test setShuffleStatus with shuffle ON
     */
    @Test
    public void test_setShuffleStatus_ON() {
        mPlaybackControlPresenterImpl.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
        verify(mPlaybackControlModel, times(1)).
                setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
    }

    /**
     * @brief Method to test setShuffleStatusPressAction with shuffle ON and press state
     */
    @Test
    public void test_setShuffleStatusPressAction_ON_press() {
        mPlaybackControlPresenterImpl.setShuffleStatusPressAction(Constants.ShuffleStatus.SHUFFLE_ON,
                Constants.KEY_PRESS_DOWN);
        verify(mPlaybackControlModel, times(1))
                .setShuffleStatusPressAction(Constants.ShuffleStatus.SHUFFLE_ON, Constants.KEY_PRESS_DOWN);
    }

    /**
     * @brief Method to test setShuffleStatusPressAction with shuffle ON and press state
     */
    @Test
    public void test_setShuffleStatusPressAction_ON_release() {
        mPlaybackControlPresenterImpl.setShuffleStatusPressAction(Constants.ShuffleStatus.SHUFFLE_ON,
                Constants.KEY_PRESS_RELEASE);
        verify(mPlaybackControlModel, times(1))
                .setShuffleStatusPressAction(Constants.ShuffleStatus.SHUFFLE_ON, Constants.KEY_PRESS_RELEASE);
    }

    /**
     * @brief Method to test setShuffleStatus with shuffle not Supported
     */
    @Test
    public void test_setShuffleStatus_NOTSUPPORTED() {
        mPlaybackControlPresenterImpl.setShuffleStatus(Constants.ShuffleStatus.NOT_SUPPORTED);
        verify(mPlaybackControlModel, times(1)).
                setShuffleStatus(Constants.ShuffleStatus.NOT_SUPPORTED);
    }

    /**
     * @brief Method to test setShuffleStatus with invalid
     */
    @Test
    public void test_setShuffleStatus_Invalid() {
        mPlaybackControlPresenterImpl.setShuffleStatus(INAVLID_VALUE);
        verify(mPlaybackControlModel, times(1)).
                setShuffleStatus(INAVLID_VALUE);
    }

    /**
     * @brief Method to test setRepeatStatus with repeat OFF
     */
    @Test
    public void test_setRepeatStatus_OFF() {
        mPlaybackControlPresenterImpl.setRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
        verify(mPlaybackControlModel, times(1)).
                setRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
    }

    /**
     * @brief Method to test setRepeatStatusPressAction with repeat OFF and press state
     */
    @Test
    public void test_setRepeatStatusPressAction_OFF_press() {
        mPlaybackControlPresenterImpl.setRepeatStatusPressAction(Constants.RepeatStatus.REPEAT_OFF,
                Constants.KEY_PRESS_DOWN);
        verify(mPlaybackControlModel, times(1))
                .setRepeatStatusPressAction(Constants.RepeatStatus.REPEAT_OFF, Constants.KEY_PRESS_DOWN);
    }

    /**
     * @brief Method to test setRepeatStatusPressAction with repeat OFF and press state
     */
    @Test
    public void test_setRepeatStatusPressAction_OFF_release() {
        mPlaybackControlPresenterImpl.setRepeatStatusPressAction(Constants.RepeatStatus.REPEAT_OFF,
                Constants.KEY_PRESS_RELEASE);
        verify(mPlaybackControlModel, times(1))
                .setRepeatStatusPressAction(Constants.RepeatStatus.REPEAT_OFF, Constants.KEY_PRESS_RELEASE);

    }

    /**
     * @brief Method to test setRepeatStatus with repeat ONE
     */
    @Test
    public void test_setRepeatStatus_ONE() {
        mPlaybackControlPresenterImpl.setRepeatStatus(Constants.RepeatStatus.REPEAT_ONE);
        verify(mPlaybackControlModel, times(1)).
                setRepeatStatus(Constants.RepeatStatus.REPEAT_ONE);
    }

    /**
     * @brief Method to test setRepeatStatusPressAction with repeat ONE and press state
     */
    @Test
    public void test_setRepeatStatusPressAction_ONE_press() {
       mPlaybackControlPresenterImpl.setRepeatStatusPressAction(Constants.RepeatStatus.REPEAT_ONE,
                Constants.KEY_PRESS_DOWN);
        verify(mPlaybackControlModel, times(1))
                .setRepeatStatusPressAction(Constants.RepeatStatus.REPEAT_ONE, Constants.KEY_PRESS_DOWN);
    }

    /**
     * @brief Method to test setRepeatStatusPressAction with repeat ONE and press state
     */
    @Test
    public void test_setRepeatStatusPressAction_ONE_release() {
        mPlaybackControlPresenterImpl.setRepeatStatusPressAction(Constants.RepeatStatus.REPEAT_ONE,
                Constants.KEY_PRESS_RELEASE);
        verify(mPlaybackControlModel, times(1))
                .setRepeatStatusPressAction(Constants.RepeatStatus.REPEAT_ONE, Constants.KEY_PRESS_RELEASE);
    }

    /**
     * @brief Method to test setRepeatStatus with repeat ALL
     */
    @Test
    public void test_setRepeatStatus_ALL() {
        mPlaybackControlPresenterImpl.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
        verify(mPlaybackControlModel, times(1)).
                setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
    }

    /**
     * @brief Method to test setRepeatStatusPressAction with repeat ALL and press state
     */
    @Test
    public void test_setRepeatStatusPressAction_ALL_press() {
        mPlaybackControlPresenterImpl.setRepeatStatusPressAction(Constants.RepeatStatus.REPEAT_ALL,
                Constants.KEY_PRESS_DOWN);
        verify(mPlaybackControlModel, times(1))
                .setRepeatStatusPressAction(Constants.RepeatStatus.REPEAT_ALL, Constants.KEY_PRESS_DOWN);
    }

    /**
     * @brief Method to test setRepeatStatusPressAction with repeat ALL and press state
     */
    @Test
    public void test_setRepeatStatusPressAction_ALL_release() {
        mPlaybackControlPresenterImpl.setRepeatStatusPressAction(Constants.RepeatStatus.REPEAT_ALL,
                Constants.KEY_PRESS_RELEASE);
        verify(mPlaybackControlModel, times(1))
                .setRepeatStatusPressAction(Constants.RepeatStatus.REPEAT_ALL, Constants.KEY_PRESS_RELEASE);
    }

    /**
     * @brief Method to test setRepeatStatus with repeat Not supported
     */
    @Test
    public void test_setRepeatStatus_NOTSUPPORTED() {
        mPlaybackControlPresenterImpl.setRepeatStatus(Constants.RepeatStatus.NOT_SUPPORTED);
        verify(mPlaybackControlModel, times(1)).
                setRepeatStatus(Constants.RepeatStatus.NOT_SUPPORTED);
    }

    /**
     * @brief Method to test setRepeatStatus with invalid
     */
    @Test
    public void test_setRepeatStatus_Invalid() {
        mPlaybackControlPresenterImpl.setRepeatStatus(INAVLID_VALUE);
        verify(mPlaybackControlModel, times(1)).
                setRepeatStatus(INAVLID_VALUE);
    }

    /**
     * @brief Method to test Fast Forward Start
     */
    @Test
    public void test_seekMedia_Fwd_start() {
        mSeekInfo = new SeekInfo(Constants.SeekStatus.SEEK_START, Constants.SeekDirection.FAST_FORWARD);
        mPlaybackControlPresenterImpl.seekMedia(mSeekInfo);
        verify(mPlaybackControlModel, times(1)).seekMedia(mSeekInfo);
    }

    /**
     * @brief Method to test Fast Forward end
     */
    @Test
    public void test_seekMedia_Fwd_end() {
        mSeekInfo = new SeekInfo(Constants.SeekStatus.SEEK_STOP, Constants.SeekDirection.FAST_FORWARD);
        mPlaybackControlPresenterImpl.seekMedia(mSeekInfo);
        verify(mPlaybackControlModel, times(1)).seekMedia(mSeekInfo);
    }

    /**
     * @brief Method to test Fast rewind Start
     */
    @Test
    public void test_seekMedia_Rwd_start() {
        mSeekInfo = new SeekInfo(Constants.SeekStatus.SEEK_START, Constants.SeekDirection.FAST_REWIND);
        mPlaybackControlPresenterImpl.seekMedia(mSeekInfo);
        verify(mPlaybackControlModel, times(1)).seekMedia(mSeekInfo);
    }

    /**
     * @brief Method to test Fast rewind end
     */
    @Test
    public void test_seekMedia_Rwd_end() {
        mSeekInfo = new SeekInfo(Constants.SeekStatus.SEEK_STOP, Constants.SeekDirection.FAST_REWIND);
        mPlaybackControlPresenterImpl.seekMedia(mSeekInfo);
        verify(mPlaybackControlModel, times(1)).seekMedia(mSeekInfo);
    }

    /**
     * @brief Method to test getShuffleStatus with shuffle OFF
     */
    @Test
    public void test_getShuffleStatus_OFF() {
        when(mPlaybackControlModel.getShuffleStatus()).thenReturn(Constants.ShuffleStatus.SHUFFLE_OFF);
        assertEquals(Constants.ShuffleStatus.SHUFFLE_OFF, mPlaybackControlPresenterImpl.getShuffleStatus());
    }

    /**
     * @brief Method to test getShuffleStatus with shuffle ON
     */
    @Test
    public void test_getShuffleStatus_ON() {
        when(mPlaybackControlModel.getShuffleStatus()).thenReturn(Constants.ShuffleStatus.SHUFFLE_ON);
        assertEquals(Constants.ShuffleStatus.SHUFFLE_ON, mPlaybackControlPresenterImpl.getShuffleStatus());
    }
    /**
     * @brief Method to test getShuffleStatus with shuffle not Supported
     */
    @Test
    public void test_getShuffleStatus_NOTSUPPORTED() {
        when(mPlaybackControlModel.getShuffleStatus()).thenReturn(Constants.ShuffleStatus.NOT_SUPPORTED);
        assertEquals(Constants.ShuffleStatus.NOT_SUPPORTED, mPlaybackControlPresenterImpl.getShuffleStatus());
    }

    /**
     * @brief Method to test getShuffleStatus with invalid
     */
    @Test
    public void test_getShuffleStatus_Invalid() {
        when(mPlaybackControlModel.getShuffleStatus()).thenReturn(INAVLID_VALUE);
        assertEquals(INAVLID_VALUE, mPlaybackControlPresenterImpl.getShuffleStatus());
    }

    /**
     * @brief Method to test getRepeatStatus with repeat OFF
     */
    @Test
    public void test_getRepeatStatus_OFF() {
        when(mPlaybackControlModel.getRepeatStatus()).thenReturn(Constants.RepeatStatus.REPEAT_OFF);
        assertEquals(Constants.RepeatStatus.REPEAT_OFF, mPlaybackControlPresenterImpl.getRepeatStatus());
    }

    /**
     * @brief Method to test getRepeatStatus with ONE
     */
    @Test
    public void test_getRepeatStatus_ONE() {
        when(mPlaybackControlModel.getRepeatStatus()).thenReturn(Constants.RepeatStatus.REPEAT_ONE);
        assertEquals(Constants.RepeatStatus.REPEAT_ONE, mPlaybackControlPresenterImpl.getRepeatStatus());
    }

    /**
     * @brief Method to test getShuffleStatus with ALL
     */
    @Test
    public void test_getRepeatStatus_ALL() {
        when(mPlaybackControlModel.getRepeatStatus()).thenReturn(Constants.RepeatStatus.REPEAT_ALL);
        assertEquals(Constants.RepeatStatus.REPEAT_ALL, mPlaybackControlPresenterImpl.getRepeatStatus());
    }

    /**
     * @brief Method to test getRepeatStatus with not Supported
     */
    @Test
    public void test_test_getRepeatStatus_NOTSUPPORTED() {
        when(mPlaybackControlModel.getShuffleStatus()).thenReturn(Constants.RepeatStatus.NOT_SUPPORTED);
        assertEquals(Constants.RepeatStatus.NOT_SUPPORTED, mPlaybackControlPresenterImpl.getShuffleStatus());
    }

    /**
     * @brief Method to test getRepeatStatus with invalid
     */
    @Test
    public void test_getRepeatStatus_Invalid() {
        when(mPlaybackControlModel.getRepeatStatus()).thenReturn(INAVLID_VALUE);
        assertEquals(INAVLID_VALUE, mPlaybackControlPresenterImpl.getRepeatStatus());
    }

    /**
     * @brief Method to test getErrorStatus for unknown error
     */
    @Test
    public void test_getErrorStatus_unknown() {
        when(mPlaybackControlModel.getErrorStatus()).thenReturn(Constants.ErrorStatus.UNKNOWN);
        assertEquals(Constants.ErrorStatus.UNKNOWN, mPlaybackControlPresenterImpl.getErrorStatus());
    }

    /**
     * @brief Method to test getErrorStatus with no error
     */
    @Test
    public void test_getErrorStatus_no_error() {
        when(mPlaybackControlModel.getErrorStatus()).thenReturn(Constants.ErrorStatus.NO_ERROR);
        assertEquals(Constants.ErrorStatus.NO_ERROR, mPlaybackControlPresenterImpl.getErrorStatus());
    }
    /**
     * @brief Method to test getErrorStatus with file error
     */
    @Test
    public void test_getErrorStatus_file_error() {
        when(mPlaybackControlModel.getErrorStatus()).thenReturn(Constants.ErrorStatus.FILE_ERROR);
        assertEquals(Constants.ErrorStatus.FILE_ERROR, mPlaybackControlPresenterImpl.getErrorStatus());
    }

    /**
     * @brief Method to test getErrorStatus with invalid
     */
    @Test
    public void test_getErrorStatus_invalid() {
        when(mPlaybackControlModel.getErrorStatus()).thenReturn(INAVLID_VALUE);
        assertEquals(INAVLID_VALUE, mPlaybackControlPresenterImpl.getErrorStatus());
    }

    /**
     * @brief Method to test getErrorStatus with completed
     */
    @Test
    public void test_getIndexingStatus_completed() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.COMPLETED, MediaConstants.CONST_ZERO);
        when(mPlaybackControlModel.getIndexingStatus()).thenReturn(indexingStatus);
        assertEquals(Constants.IndexingStatus.COMPLETED,
                mPlaybackControlPresenterImpl.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test getCurrentTrackInfo
     */
    @Test
    public void test_getCurrentTrackInfo() {
        when(mPlaybackControlModel.getCurrentTrackInfo()).thenReturn(mTrackInfo);
        assertEquals(mTrackInfo,
                mPlaybackControlPresenterImpl.getCurrentTrackInfo());
    }

    /**
     * @brief Method to test OnNotifyShuffleStatus with OFF
     */
    @Test
    public void test_onNotifyShuffleStatus_OFF() {
        mPlaybackControlPresenterImpl.onNotifyShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        verify(mPlaybackControlView, times(1)).
                onNotifyShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * @brief Method to test OnNotifyShuffleStatus with ON
     */
    @Test
    public void test_onNotifyShuffleStatus_ON() {
        mPlaybackControlPresenterImpl.onNotifyShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
        verify(mPlaybackControlView, times(1)).
                onNotifyShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
    }

    /**
     * @brief Method to test OnNotifyShuffleStatus with NOTSUPPORTED
     */
    @Test
    public void test_onNotifyShuffleStatus_NOTSUPPORTED() {
        mPlaybackControlPresenterImpl.onNotifyShuffleStatus(Constants.ShuffleStatus.NOT_SUPPORTED);
        verify(mPlaybackControlView, times(1)).
                onNotifyShuffleStatus(Constants.ShuffleStatus.NOT_SUPPORTED);
    }

    /**
     * @brief Method to test OnNotifyRepeatStatus with OFF
     */
    @Test
    public void test_onNotifyRepeatStatus_OFF() {
        mPlaybackControlPresenterImpl.onNotifyRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
        verify(mPlaybackControlView, times(1)).
                onNotifyRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
    }

    /**
     * @brief Method to test onNotifyRepeatStatus with ONE
     */
    @Test
    public void test_onNotifyRepeatStatus_ONE() {
        mPlaybackControlPresenterImpl.onNotifyRepeatStatus(Constants.RepeatStatus.REPEAT_ONE);
        verify(mPlaybackControlView, times(1)).
                onNotifyRepeatStatus(Constants.RepeatStatus.REPEAT_ONE);
    }

    /**
     * @brief Method to test onNotifyRepeatStatus with ALL
     */
    @Test
    public void test_onNotifyRepeatStatus_ALL() {
        mPlaybackControlPresenterImpl.onNotifyRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
        verify(mPlaybackControlView, times(1)).
                onNotifyRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
    }

    /**
     * @brief Method to test onNotifyRepeatStatus with NOTSUPPORTED
     */
    @Test
    public void test_onNotifyRepeatStatus_NOTSUPPORTED() {
        mPlaybackControlPresenterImpl.onNotifyRepeatStatus(Constants.RepeatStatus.NOT_SUPPORTED);
        verify(mPlaybackControlView, times(1)).
                onNotifyRepeatStatus(Constants.RepeatStatus.NOT_SUPPORTED);
    }

    /**
     * @brief Method to test onNotifyTrackChange
     */
    @Test
    public void test_onNotifyTrackChange() {
        mPlaybackControlPresenterImpl.onNotifyTrackChange(mTrackInfo);
        verify(mPlaybackControlView, times(1)).onNotifyTrackChange(mTrackInfo);
    }

    /**
     * @brief Method to test onNotifyIndexingStatus
     */
    @Test
    public void test_onNotifyIndexingStatus() {
        mPlaybackControlPresenterImpl.onNotifyIndexingStatus(mIndexingStatus);
        verify(mPlaybackControlView, times(1))
                .onNotifyIndexingStatus(mIndexingStatus);
    }

    /**
     * @brief Method to test onNotifyIndexingStatus null
     */
    @Test
    public void test_onNotifyIndexingStatus_null() {
        mPlaybackControlPresenterImpl.onNotifyIndexingStatus(null);
        verify(mPlaybackControlView, times(1))
                .onNotifyIndexingStatus(null);
    }

    /**
     * @brief Method to test onNotifyIndexingStatus null
     */
    @Test
    public void test_onNotifyFileError() {
        mPlaybackControlPresenterImpl.onNotifyFileError(mErrorType);
        verify(mPlaybackControlView, times(1))
                .onNotifyFileError(mErrorType);
    }

    /**
     * @brief Method to test onNotifyIndexingStatus null
     */
    @Test
    public void test_onNotifySourceStateChange() {
        SourceStateInfo sourceStateInfo = new SourceStateInfo(Constants.SourceType.RADIO_FM);
        mPlaybackControlPresenterImpl.onNotifySourceStateChange(sourceStateInfo);
        verify(mPlaybackControlView, times(1))
                .onNotifySourceStateChange(sourceStateInfo);
    }

    /**
     * @brief Method to test onNotifyControllerChanged
     */
    @Test
    public void test_onNotifyControllerChanged() {
        mPlaybackControlPresenterImpl.onNotifyControllerChanged(mControllerList);
        verify(mPlaybackControlView, times(1))
                .onNotifyControllerChanged(mControllerList);
    }
}
