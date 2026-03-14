/**
 * @file MediaHmiServiceInterfaceTest.java
 * @brief This file contains test implementation of MediaHmiServiceInterface class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.media;

import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.WindowManager;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.TestUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaSettingsInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SoundSettingAdjust;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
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
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Test for MediaHmiServiceInterface class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaHmiServiceInterface.class, LogUtility.class})

public class MediaHmiServiceInterfaceTest {

    /**
     * Variable to store mock object of MediaHmiServiceInterface
     */
    MediaHmiServiceInterface mMediaHmiServiceInterface;

    /**
     * Variable to store mock object of MediaHmiData
     */
    @Mock
    private MediaHmiData mMediaHmiData;


    /**
     * Variable to store mock object of IMediaServiceInterface
     */
    @Mock
    IMediaServiceInterface mMediaServiceInterface;

    /**
     * Variable to store mock object of BrowseFilter
     */
    @Mock
    BrowseFilter mBrowseFilter;

    /**
     * Variable to store mock object of BrowseContext
     */
    @Mock
    BrowseContext mBrowseContext;

    /**
     * Mock Instance of ScreenResolution.
     */
    @Mock
    private ScreenResolution mScreenResolution;

    @Mock
    WindowManager mWindowManager;
    /**
     * Mock Instance of Display.
     */
    @Mock
    Display mDisplay;

    /**
     * Mock Async task handler to process hmi async requests to service
     */
    @Mock
    private Handler mAsyncTaskHandler;

    /**
     * Mock instance of Display metrics
     */
    @Mock
    private DisplayMetrics mMetrics;

    /**
     * Variable to store mock object of mContext
     */
    @Mock
    Context mContext;

    /**
     * Variable to store mock object of Handler
     */
    @Mock
    Handler mHandler;

    /**
     * Variable to store invalid value
     */
    int INVALID_VALUE = -1;

    /**
     * int to store browse category search list size
     */
    int mSearchListSize;
    /**
     * Variable to store search keyword
     */
    String keyword;
    /**
     * List to store browse abc char list
     */
    List<AbcSectionIndex> mAbcCharList;
    /**
     * Variable to store album art path
     */
    String mCurrentAlbumArt = "current_album_art";
    /**
     * Variable to store album art path
     */
    String mCurrentMspLogo = "current_msp_logo";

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
     * Variable to store mock object of SourceStateInfo
     */
    @Mock
    SourceStateInfo mSourceStateInfo;
    /**
     * Variable to store mock object of ControllerList
     */
    @Mock
    ControllerList mControllerList;
    /**
     * Variable to store mock object of MediaIndexingStatus
     */
    @Mock
    MediaIndexingStatus mMediaIndexingStatus;


    /**
     * Variable to store the Source list details.
     */
    int[] mSourceList = {
            Constants.SourceType.RADIO_FM,
            Constants.SourceType.RADIO_AM,
            Constants.SourceType.USB1,
            Constants.SourceType.USB2,
            Constants.SourceType.BTA,
            Constants.SourceType.AUX
    };

    /**
     * Variable to store the favorite list details.
     */
    int[] mFavoritesList = {
            Constants.SourceType.RADIO_FM,
            Constants.SourceType.RADIO_AM,
            Constants.SourceType.USB1
    };


    private void setPrivateField(Object field, String fieldname) throws Exception {
        Field privateField = mMediaHmiServiceInterface.getClass().getDeclaredField(fieldname);
        privateField.setAccessible(true);
        privateField.set(mMediaHmiServiceInterface, field);
    }

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */


    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMediaHmiServiceInterface = new MediaHmiServiceInterface(mMediaHmiData);
        Whitebox.setInternalState(mMediaHmiServiceInterface, "mAsyncTaskHandler", mAsyncTaskHandler);
        setPrivateField(mMediaServiceInterface, "mMediaServiceInterface");

    }

    /**
     * @brief Method to test initialize
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_initialize() throws Exception {
        mMediaHmiServiceInterface.initialize(mMediaServiceInterface);
        Field mMediaServiceInterfaceField = mMediaHmiServiceInterface.getClass().getDeclaredField(
                "mMediaServiceInterface");
        mMediaServiceInterfaceField.setAccessible(true);
        IMediaServiceInterface mIMediaServiceInterface =
                (IMediaServiceInterface) mMediaServiceInterfaceField.get(mMediaHmiServiceInterface);
        assertEquals(mMediaServiceInterface, mIMediaServiceInterface);
    }

    /**
     * @brief Method to test getCurrentSource with return NONE
     */
    @Test
    public void test_getCurrentSource_sourceTypeNone() throws Exception {
        Mockito.when(mMediaServiceInterface.getCurrentSource()).thenReturn(
                Constants.SourceType.NONE);
        assertEquals(Constants.SourceType.NONE, mMediaHmiServiceInterface.getCurrentSource());
    }

    /**
     * @brief Method to test getCurrentSource with return USB
     */
    @Test
    public void test_getCurrentSource_usb() throws Exception {
        Mockito.when(mMediaServiceInterface.getCurrentSource()).thenReturn(
                Constants.SourceType.USB1);
        assertEquals(Constants.SourceType.USB1, mMediaHmiServiceInterface.getCurrentSource());
    }

    /**
     * @brief Method to test getCurrentSource with return BTA
     */
    @Test
    public void test_getCurrentSource_bt1() throws Exception {
        Mockito.when(mMediaServiceInterface.getCurrentSource()).thenReturn(
                Constants.SourceType.BTA);
        assertEquals(Constants.SourceType.BTA, mMediaHmiServiceInterface.getCurrentSource());
    }

    /**
     * @brief Method to test getCurrentSource with return exception
     */
    @Test
    public void test_getCurrentSource_exception() throws Exception {
        Mockito.when(mMediaServiceInterface.getCurrentSource()).thenReturn(0);
        assertEquals(0, mMediaHmiServiceInterface.getCurrentSource());
    }

    /**
     * @brief Method to test getCurrentPlayStatus with return true
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getCurrentPlayStatus_play() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getCurrentPlayStatus()).thenReturn(true);
        assertEquals(1, mMediaHmiServiceInterface.getCurrentPlayStatus());
    }

    /**
     * @brief Method to test getCurrentPlayStatus with exception
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getCurrentPlayStatus_play_exception() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getCurrentPlayStatus()).thenThrow(new RemoteException());
        assertEquals(1, mMediaHmiServiceInterface.getCurrentPlayStatus());
    }

    /**
     * @brief Method to test getCurrentPlayStatus with return false
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getCurrentPlayStatus_pause() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getCurrentPlayStatus()).thenReturn(false);
        assertEquals(0, mMediaHmiServiceInterface.getCurrentPlayStatus());
    }

    /**
     * @brief Method to test getCurrentPlayStatus with exception
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getCurrentPlayStatus_pause_exception() throws RemoteException {
        Mockito.when(
                mMediaServiceInterface.getCurrentPlayStatus()).thenThrow(new RemoteException());
        assertEquals(1, mMediaHmiServiceInterface.getCurrentPlayStatus());
    }

    /**
     * @brief Method to test getConnectionStatus with return USB
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getConnectionStatus_connected_usb() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getConnectionStatus(Constants.SourceType.USB1)).
                thenReturn(Constants.ConnectionStatus.CONNECTED);
        assertEquals(Constants.ConnectionStatus.CONNECTED,
                mMediaHmiServiceInterface.getConnectionStatus(Constants.SourceType.USB1));
    }

    /**
     * @brief Method to test getConnectionStatus with return USB disconnected
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getConnectionStatus_disconnected_usb() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getConnectionStatus(Constants.SourceType.USB1)).
                thenReturn(Constants.ConnectionStatus.DISCONNECTED);
        assertEquals(Constants.ConnectionStatus.DISCONNECTED,
                mMediaHmiServiceInterface.getConnectionStatus(Constants.SourceType.USB1));
    }

    /**
     * @brief Method to test getConnectionStatus with return BTA
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getConnectionStatus_connected_bt() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getConnectionStatus(Constants.SourceType.BTA)).
                thenReturn(Constants.ConnectionStatus.CONNECTED);
        assertEquals(Constants.ConnectionStatus.CONNECTED,
                mMediaHmiServiceInterface.getConnectionStatus(Constants.SourceType.BTA));
    }

    /**
     * @brief Method to test getConnectionStatus with return BTA disconnected
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getConnectionStatus_disconnected_bt() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getConnectionStatus(Constants.SourceType.BTA)).
                thenReturn(Constants.ConnectionStatus.DISCONNECTED);
        assertEquals(Constants.ConnectionStatus.DISCONNECTED,
                mMediaHmiServiceInterface.getConnectionStatus(Constants.SourceType.BTA));
    }

    /**
     * @brief Method to test getConnectionStatus with return USB not supported
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getConnectionStatus_notsupported_usb() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getConnectionStatus(Constants.SourceType.USB1)).
                thenReturn(Constants.ConnectionStatus.NOT_SUPPORTED);
        assertEquals(Constants.ConnectionStatus.NOT_SUPPORTED,
                mMediaHmiServiceInterface.getConnectionStatus(Constants.SourceType.USB1));
    }

    /**
     * @brief Method to test getConnectionStatus with return BTA not supported
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getConnectionStatus_notsupported_bt() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getConnectionStatus(Constants.SourceType.BTA)).
                thenReturn(Constants.ConnectionStatus.NOT_SUPPORTED);
        assertEquals(Constants.ConnectionStatus.NOT_SUPPORTED,
                mMediaHmiServiceInterface.getConnectionStatus(Constants.SourceType.BTA));
    }

    /**
     * @brief Method to test getConnectionStatus with return USB exception
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getConnectionStatus_exception_usb() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getConnectionStatus(Constants.SourceType.USB1)).
                thenThrow(new RemoteException());
        mMediaHmiServiceInterface.getConnectionStatus(Constants.SourceType.USB1);
        assertEquals(0,
                mMediaHmiServiceInterface.getConnectionStatus(Constants.SourceType.USB1));
    }

    /**
     * @brief Method to test getConnectionStatus with return BTA exception
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getConnectionStatus_exception_bt() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getConnectionStatus(Constants.SourceType.BTA)).
                thenThrow(new RemoteException());
        mMediaHmiServiceInterface.getConnectionStatus(Constants.SourceType.BTA);
        assertEquals(0,
                mMediaHmiServiceInterface.getConnectionStatus(Constants.SourceType.BTA));
    }

    /**
     * @brief Method to test switchSource to USB
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_switchSource_usb() throws RemoteException {
        mMediaHmiServiceInterface.switchSource(Constants.SourceType.USB1);

    }

    /**
     * @brief Method to test switchSource to BTA
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_switchSource_bt1() throws RemoteException {
        mMediaHmiServiceInterface.switchSource(Constants.SourceType.BTA);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_SWITCH_SOURCE,
                Constants.SourceType.BTA);
    }

    /**
     * @brief Method to test switchSource to none
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_switchSource_none() throws RemoteException {
        mMediaHmiServiceInterface.switchSource(Constants.SourceType.NONE);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_SWITCH_SOURCE,
                Constants.SourceType.NONE);
    }


    /**
     * @brief Method to test switchSource to invalid
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_switchSource_invalid() throws RemoteException {
        mMediaHmiServiceInterface.switchSource(INVALID_VALUE);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_SWITCH_SOURCE,
                INVALID_VALUE);
    }

    /**
     * @brief Method to test play
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_play() throws RemoteException {
        mMediaHmiServiceInterface.play();
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_PLAY, null);
    }

    /**
     * @brief Method to test playPressAction with press state
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void testPlayPressActionPress() throws RemoteException {
        mMediaHmiServiceInterface.playPressAction(Constants.KEY_PRESS_DOWN);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_PLAY_WITH_PRESS_ACTION,
                Constants.KEY_PRESS_DOWN);
    }

    /**
     * @brief Method to test playPressAction with release state
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void testPlayPressActionRelease() throws RemoteException {
        mMediaHmiServiceInterface.playPressAction(Constants.KEY_PRESS_RELEASE);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_PLAY_WITH_PRESS_ACTION,
                Constants.KEY_PRESS_RELEASE);
    }

    /**
     * @brief Method to test pause
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_pause() throws RemoteException {
        mMediaHmiServiceInterface.pause();
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_PAUSE, null);
    }

    /**
     * @brief Method to test pausePressAction with press state
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void testPausePressActionPress() throws RemoteException {
        mMediaHmiServiceInterface.pausePressAction(Constants.KEY_PRESS_DOWN);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_PAUSE_WITH_PRESS_ACTION,
                Constants.KEY_PRESS_DOWN);
    }

    /**
     * @brief Method to test pausePressAction with release state
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void testPausePressActionRelease() throws RemoteException {
        mMediaHmiServiceInterface.pausePressAction(Constants.KEY_PRESS_RELEASE);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_PAUSE_WITH_PRESS_ACTION,
                Constants.KEY_PRESS_RELEASE);
    }

    /**
     * @brief Method to test skip prev
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_skip_prev() throws RemoteException {
        mMediaHmiServiceInterface.skip(Constants.SkipDirection.PREV, MediaConstants.CONST_ONE);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_SKIP,
                Constants.SkipDirection.PREV, MediaConstants.CONST_ONE);
    }

    /**
     * @brief Method to test skip next
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_skip_next() throws RemoteException {
        mMediaHmiServiceInterface.skip(Constants.SkipDirection.NEXT, MediaConstants.CONST_ONE);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_SKIP,
                Constants.SkipDirection.NEXT, MediaConstants.CONST_ONE);    }

    /**
     * @brief Method to test forwardRewindSkip forward
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_forwardRewindSkip_fed() throws RemoteException {
        mMediaHmiServiceInterface.forwardRewindSkip(Constants.SkipDirection.FORWARD);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_REWIND_FORWARD_SKIP,
                Constants.SkipDirection.FORWARD);
    }

    /**
     * @brief Method to test forwardRewindSkip rewind
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_forwardRewindSkip_rew() throws RemoteException {
        mMediaHmiServiceInterface.forwardRewindSkip(Constants.SkipDirection.REWIND);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_REWIND_FORWARD_SKIP,
                Constants.SkipDirection.REWIND);
    }

    /**
     * @brief Method to test nextPressAction with press state
     */
    @Test
    public void testNextPressActionPress() {
        mMediaHmiServiceInterface.nextPressAction(Constants.KEY_PRESS_DOWN);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_NEXT_WITH_PRESS_ACTION,
                Constants.KEY_PRESS_DOWN);
    }

    /**
     * @brief Method to test nextPressAction with release state
     */
    @Test
    public void testNextPressActionRelease() {
        mMediaHmiServiceInterface.nextPressAction(Constants.KEY_PRESS_RELEASE);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_NEXT_WITH_PRESS_ACTION,
                Constants.KEY_PRESS_RELEASE);
    }

    /**
     * @brief Method to test previousPressAction with press state
     */
    @Test
    public void testPreviousPressActionPress() {
        mMediaHmiServiceInterface.previousPressAction(Constants.KEY_PRESS_DOWN);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_PREVIOUS_WITH_PRESS_ACTION,
                Constants.KEY_PRESS_DOWN);
    }

    /**
     * @brief Method to test previousPressAction with release state
     */
    @Test
    public void testPreviousPressActionRelease() {
        mMediaHmiServiceInterface.previousPressAction(Constants.KEY_PRESS_RELEASE);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_PREVIOUS_WITH_PRESS_ACTION,
                Constants.KEY_PRESS_RELEASE);
    }

    /**
     * @brief Method to test skip invalid
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_skip_invalid() throws RemoteException {
        mMediaHmiServiceInterface.skip(INVALID_VALUE, MediaConstants.CONST_ONE);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_SKIP,
                INVALID_VALUE, MediaConstants.CONST_ONE);
    }

    /**
     * @brief Method to test jumpToPosition
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_jumpToPosition() throws RemoteException {
        mMediaHmiServiceInterface.jumpToPosition(1);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_JUMP_TO_POSITION,
                1);
    }

    /**
     * @brief Method to test jumpToPosition invalid
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_jumpToPosition_invalid() throws RemoteException {
        mMediaHmiServiceInterface.jumpToPosition(INVALID_VALUE);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_JUMP_TO_POSITION,
                INVALID_VALUE);
    }

    /**
     * @brief Method to test getCurrentAlbumArt
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getCurrentAlbumArt() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getCurrentAlbumArt()).thenReturn(mCurrentAlbumArt);
        assertEquals(mCurrentAlbumArt, mMediaHmiServiceInterface.getCurrentAlbumArt());
    }

    /**
     * @brief Method to test getCurrentAlbumArt with return exception
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getCurrentAlbumArt_exception() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getCurrentAlbumArt()).thenThrow(new RemoteException());
        assertEquals("", mMediaHmiServiceInterface.getCurrentAlbumArt());
    }

    /**
     * @brief Method to test getCurrentMspLogo
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getCurrentMspLogo() throws RemoteException {
        Whitebox.setInternalState(mMediaHmiServiceInterface, "mMediaServiceInterface", mMediaServiceInterface);
        Mockito.when(mMediaServiceInterface.getCurrentMspLogo()).thenReturn(mCurrentMspLogo);
        assertEquals(mCurrentMspLogo, mMediaHmiServiceInterface.getCurrentMspLogo());
    }

    /**
     * @brief Method to test getCurrentMspLogo with return exception
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getCurrentMspLogo_exception() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getCurrentMspLogo()).thenThrow(new RemoteException());
        assertEquals("", mMediaHmiServiceInterface.getCurrentMspLogo());
    }

    /**
     * @brief Method to test getCurrentTrackInfo
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getCurrentTrackInfo() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getCurrentTrackInfo()).thenReturn(mTrackInfo);
        assertEquals(mTrackInfo, mMediaHmiServiceInterface.getCurrentTrackInfo());
    }

    /**
     * @brief Method to test getCurrentTrackInfo with return exception
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getCurrentTrackInfo_exception() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getCurrentTrackInfo()).thenThrow(new RemoteException());
        assertEquals(null, mMediaHmiServiceInterface.getCurrentTrackInfo());
    }

    /**
     * @brief Method to test getCurrentTrackInfo with return null
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getCurrentTrackInfo_null() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getCurrentTrackInfo()).thenReturn(null);
        assertEquals(null, mMediaHmiServiceInterface.getCurrentTrackInfo());
    }

    /**
     * @brief Method to test  getCurrentSourceState
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getCurrentSourceState() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getSourceStateInfo()).thenReturn(mSourceStateInfo);
        assertEquals(mSourceStateInfo, mMediaHmiServiceInterface.getCurrentSourceState());
    }

    /**
     * @brief Method to test  getCurrentSourceState with null
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getCurrentSourceState_null() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getSourceStateInfo()).thenReturn(null);
        assertEquals(null, mMediaHmiServiceInterface.getCurrentSourceState());
    }

    /**
     * @brief Method to test  getCurrentSourceState with exception
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getCurrentSourceState_exception() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getSourceStateInfo()).thenThrow(new RemoteException());
        assertEquals(null, mMediaHmiServiceInterface.getCurrentSourceState());
    }

    /**
     * @brief Method to test  getErrorStatus with file error
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getErrorStatus_file_error() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getErrorStatus()).thenReturn(
                Constants.ErrorStatus.FILE_ERROR);
        assertEquals(Constants.ErrorStatus.FILE_ERROR, mMediaHmiServiceInterface.getErrorStatus());
    }

    /**
     * @brief Method to test  getErrorStatus with no error
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getErrorStatus_no_error() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getErrorStatus()).thenReturn(
                Constants.ErrorStatus.NO_ERROR);
        assertEquals(Constants.ErrorStatus.NO_ERROR, mMediaHmiServiceInterface.getErrorStatus());
    }

    /**
     * @brief Method to test  getErrorStatus with unknown error
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getErrorStatus_unknown_error() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getErrorStatus()).thenReturn(
                Constants.ErrorStatus.UNKNOWN);
        assertEquals(Constants.ErrorStatus.UNKNOWN, mMediaHmiServiceInterface.getErrorStatus());
    }

    /**
     * @brief Method to test  getErrorStatus with exception
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getErrorStatus_exception() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getErrorStatus()).thenThrow(new RemoteException());
        assertEquals(Constants.ErrorStatus.NO_ERROR, mMediaHmiServiceInterface.getErrorStatus());
    }

    /**
     * @brief Method to test  getShuffleStatus with Off
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getShuffleStatus_off() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getShuffleStatus()).thenReturn(
                Constants.ShuffleStatus.SHUFFLE_OFF);
        assertEquals(
                Constants.ShuffleStatus.SHUFFLE_OFF, mMediaHmiServiceInterface.getShuffleStatus());
    }

    /**
     * @brief Method to test  getShuffleStatus with On
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getShuffleStatus_on() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getShuffleStatus()).thenReturn(
                Constants.ShuffleStatus.SHUFFLE_ON);
        assertEquals(
                Constants.ShuffleStatus.SHUFFLE_ON, mMediaHmiServiceInterface.getShuffleStatus());
    }

    /**
     * @brief Method to test  getShuffleStatus with notsupported
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getShuffleStatus_notsupported() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getShuffleStatus()).thenReturn(
                Constants.ShuffleStatus.NOT_SUPPORTED);
        assertEquals(Constants.ShuffleStatus.NOT_SUPPORTED,
                mMediaHmiServiceInterface.getShuffleStatus());
    }

    /**
     * @brief Method to test  getShuffleStatus with exception
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getShuffleStatus_exception() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getShuffleStatus()).thenThrow(new RemoteException());
        assertEquals(Constants.ShuffleStatus.NOT_SUPPORTED,
                mMediaHmiServiceInterface.getShuffleStatus());
    }

    /**
     * @brief Method to test  getRepeatStatus with one
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getRepeatStatus_one() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getRepeatStatus()).thenReturn(
                Constants.RepeatStatus.REPEAT_ONE);
        assertEquals(Constants.RepeatStatus.REPEAT_ONE,
                mMediaHmiServiceInterface.getRepeatStatus());
    }

    /**
     * @brief Method to test  getRepeatStatus with all
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getRepeatStatus_off() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getRepeatStatus()).thenReturn(
                Constants.RepeatStatus.REPEAT_ALL);
        assertEquals(Constants.RepeatStatus.REPEAT_ALL,
                mMediaHmiServiceInterface.getRepeatStatus());
    }

    /**
     * @brief Method to test  getRepeatStatus with notsupported
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getRepeatStatus_notsupported() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getRepeatStatus()).thenReturn(
                Constants.RepeatStatus.NOT_SUPPORTED);
        assertEquals(
                Constants.RepeatStatus.NOT_SUPPORTED, mMediaHmiServiceInterface.getRepeatStatus());
    }

    /**
     * @brief Method to test  getRepeatStatus with exception
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getRepeatStatus_exception() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getRepeatStatus()).thenThrow(new RemoteException());
        assertEquals(Constants.RepeatStatus.NOT_SUPPORTED,
                mMediaHmiServiceInterface.getRepeatStatus());
    }

    /**
     * @brief Method to test  getIndexingStatus with notAvailable
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getIndexingStatus_notAvailable() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getIndexingStatus()).thenReturn(mMediaIndexingStatus);
        assertEquals(mMediaIndexingStatus, mMediaHmiServiceInterface.getIndexingStatus());
    }

    /**
     * @brief Method to test  getIndexingStatus with started
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getIndexingStatus_started() throws RemoteException {
        MediaIndexingStatus indexingStatus = new MediaIndexingStatus(
                Constants.IndexingStatus.STARTED, MediaConstants.CONST_ZERO);
        Mockito.when(mMediaServiceInterface.getIndexingStatus()).thenReturn(indexingStatus);
        assertEquals(Constants.IndexingStatus.STARTED,
                mMediaHmiServiceInterface.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test  getIndexingStatus with inProgress
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getIndexingStatus_inProgress() throws RemoteException {
        MediaIndexingStatus indexingStatus = new MediaIndexingStatus(
                Constants.IndexingStatus.IN_PROGRESS, MediaConstants.CONST_ZERO);
        Mockito.when(mMediaServiceInterface.getIndexingStatus()).thenReturn(indexingStatus);
        assertEquals(Constants.IndexingStatus.IN_PROGRESS,
                mMediaHmiServiceInterface.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test  getIndexingStatus with completed
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getIndexingStatus_completed() throws RemoteException {
        MediaIndexingStatus indexingStatus = new MediaIndexingStatus(
                Constants.IndexingStatus.COMPLETED, MediaConstants.CONST_ZERO);
        Mockito.when(mMediaServiceInterface.getIndexingStatus()).thenReturn(indexingStatus);
        assertEquals(Constants.IndexingStatus.COMPLETED,
                mMediaHmiServiceInterface.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test seekMedia fastforward start
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_seekMedia_fastfwdStart() throws RemoteException {
        mSeekInfo = new SeekInfo(
                Constants.SeekStatus.SEEK_START, Constants.SeekDirection.FAST_FORWARD);
        mMediaHmiServiceInterface.seekMedia(mSeekInfo);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_SEEK_MEDIA,
                mSeekInfo);
    }

    /**
     * @brief Method to test seekMedia fastforward end
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_seekMedia_fastfwdEnd() throws RemoteException {
        mSeekInfo = new SeekInfo(
                Constants.SeekStatus.SEEK_STOP, Constants.SeekDirection.FAST_FORWARD);
        mMediaHmiServiceInterface.seekMedia(mSeekInfo);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_SEEK_MEDIA,
                mSeekInfo);
    }

    /**
     * @brief Method to test seekMedia rewind start
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_seekMedia_fastrwdStart() throws RemoteException {
        mSeekInfo = new SeekInfo(
                Constants.SeekStatus.SEEK_START, Constants.SeekDirection.FAST_REWIND);
        mMediaHmiServiceInterface.seekMedia(mSeekInfo);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_SEEK_MEDIA,
                mSeekInfo);
    }

    /**
     * @brief Method to test seekMedia fastrewind end
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_seekMedia_fastrwdEnd() throws RemoteException {
        mSeekInfo = new SeekInfo(
                Constants.SeekStatus.SEEK_STOP, Constants.SeekDirection.FAST_REWIND);
        mMediaHmiServiceInterface.seekMedia(mSeekInfo);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_SEEK_MEDIA,
                mSeekInfo);
    }

    /**
     * @brief Method to test setShuffleStatus off
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_setShuffleStatus_off() throws RemoteException {
        mMediaHmiServiceInterface.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_SET_SHUFFLE,
                Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * @brief Method to test setShuffleStatus on
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_setShuffleStatus_on() throws RemoteException {
        mMediaHmiServiceInterface.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_SET_SHUFFLE,
                Constants.ShuffleStatus.SHUFFLE_ON);
    }

    /**
     * @brief Method to test setShuffleStatus notsupported
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_setShuffleStatus_notsupported() throws RemoteException {
        mMediaHmiServiceInterface.setShuffleStatus(Constants.ShuffleStatus.NOT_SUPPORTED);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_SET_SHUFFLE,
                Constants.ShuffleStatus.NOT_SUPPORTED);
    }

    /**
     * @brief Method to test setRepeatStatus off
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_setRepeatStatus_off() throws RemoteException {
        mMediaHmiServiceInterface.setRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_SET_REPEAT,
                Constants.RepeatStatus.REPEAT_OFF);
    }

    /**
     * @brief Method to test setRepeatStatus one
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_setRepeatStatus_one() throws RemoteException {
        mMediaHmiServiceInterface.setRepeatStatus(Constants.RepeatStatus.REPEAT_ONE);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_SET_REPEAT,
                Constants.RepeatStatus.REPEAT_ONE);
    }

    /**
     * @brief Method to test setRepeatStatus all
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_setRepeatStatus_all() throws RemoteException {
        mMediaHmiServiceInterface.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_SET_REPEAT,
                Constants.RepeatStatus.REPEAT_ALL);    }

    /**
     * @brief Method to test setRepeatStatus notsupported
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_setRepeatStatus_notsupported() throws RemoteException {
        mMediaHmiServiceInterface.setRepeatStatus(Constants.RepeatStatus.NOT_SUPPORTED);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_SET_REPEAT,
                Constants.RepeatStatus.NOT_SUPPORTED);    }

    /**
     * @brief Method to test setSourceItems
     * @throws Exception: Handle unhandled exception
     */
    @Test
    public void test_setSourceItems() throws RemoteException {
        mMediaHmiServiceInterface.setSourceItems(mSourceList);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_SET_SOURCE_ITEMS,
                mSourceList);
    }

    /**
     * @brief Method to test setFavouriteSources
     * @throws Exception: Handle unhandled exception
     */
    @Test
    public void test_setFavouriteSources() throws RemoteException {
        mMediaHmiServiceInterface.setFavouriteSources(mFavoritesList);
        verify(mAsyncTaskHandler, times(1)).sendMessage(any());
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_SET_FAVOURITE_ITEMS,
                mFavoritesList);
    }

    /**
     * @brief Method to test getFavoriteSources
     * @throws Exception: Handle unhandled exception
     */
    @Test
    public void test_getFavoriteSources() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getFavoriteSources()).thenReturn(mSourceList);
        assertEquals(mSourceList, mMediaHmiServiceInterface.getFavoriteSources());
    }

    /**
     * @brief Method to test getSourceItems
     * @throws Exception: Handle unhandled exception
     */
    @Test
    public void test_getSourceItems() throws RemoteException {
        Display display = Mockito.spy(Display.class);
        when(mWindowManager.getDefaultDisplay()).thenReturn(mDisplay);
        when(mContext.getSystemService(Context
                .WINDOW_SERVICE)).thenReturn(mWindowManager);
        try {
            Whitebox.setInternalState(mMediaHmiServiceInterface, "mScreenResolution", mScreenResolution);
            Whitebox.setInternalState(mMediaHmiServiceInterface, "mAsyncTaskHandler", mAsyncTaskHandler);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        Mockito.when(mMediaServiceInterface.getSourceItems()).thenReturn(mFavoritesList);
        assertEquals(mFavoritesList, mMediaServiceInterface.getSourceItems());
    }

    /**
     * @brief Method to test getCategoryListSize
     * @throws Exception: Handle unhandled exception
     */
    @Test
    public void test_getCategoryListSize() throws RemoteException {
        mMediaHmiServiceInterface.getCategoryListSize(mBrowseContext);
        verify(mMediaServiceInterface,
                times(1)).getCategoryListSize(mBrowseContext);
    }

    /**
     * @brief Method to test getCategoryListSize with zero
     * @throws Exception: Handle unhandled exception
     */
    @Test
    public void test_getCategoryListSize_zero() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getCategoryListSize(mBrowseContext)).thenReturn(
                MediaConstants.CONST_ZERO);
        assertEquals(MediaConstants.CONST_ZERO, mMediaHmiServiceInterface.getCategoryListSize(
                mBrowseContext));
    }

    /**
     * @brief Method to test getCategoryListSize with invalid value
     * @throws Exception: Handle unhandled exception
     */
    @Test
    public void test_getCategoryListSize_invalid() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getCategoryListSize(mBrowseContext)).thenReturn(
                MediaConstants.INVALID_POSITION);
        assertEquals(MediaConstants.INVALID_POSITION, mMediaHmiServiceInterface.getCategoryListSize(
                mBrowseContext));
    }

    /**
     * @brief Method to test getCategoryListItems
     * @throws Exception: Handle unhandled exception
     */
    @Test
    public void test_getCategoryListItems() throws RemoteException, NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field refField = mMediaHmiServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        refField.setAccessible(true);
        refField.set(mMediaHmiServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_BROWSE_LIST_ITEMS, mBrowseFilter);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_BROWSE_LIST_ITEMS, mBrowseFilter))
                .thenReturn(msg);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiServiceInterface.getCategoryListItems(mBrowseFilter);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test playUsingContext
     * @throws NoSuchFieldException : Handles NoSuchFieldException
     * @throws IllegalAccessException : Handles IllegalAccessException
     * @throws NoSuchMethodException : Handles NoSuchMethodException
     * @throws InvocationTargetException : Handles InvocationTargetException
     */
    @Test
    public void test_playUsingContext() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field refField = mMediaHmiServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        refField.setAccessible(true);
        refField.set(mMediaHmiServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_PLAY_USING_CONTEXT, mBrowseContext);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_PLAY_USING_CONTEXT, mBrowseContext))
                .thenReturn(msg);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiServiceInterface.playUsingContext(mBrowseContext);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test getSearchItemSize
     * @throws Exception: Handle unhandled exception
     */
    @Test
    public void test_getSearchItemSize() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getSearchItemSize(
                keyword, Constants.BrowseCategory.BROWSE_ALBUM)).thenReturn(mSearchListSize);
        assertEquals(mSearchListSize, mMediaHmiServiceInterface.getSearchItemSize(keyword,
                Constants.BrowseCategory.BROWSE_ALBUM));
    }

    /**
     * @brief Method to test getSearchItemSize with o
     * @throws Exception: Handle unhandled exception
     */
    @Test
    public void test_getSearchItemSize_zero() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getSearchItemSize(keyword,
                Constants.BrowseCategory.BROWSE_ARTIST)).thenReturn(MediaConstants.CONST_ZERO);
        assertEquals(MediaConstants.CONST_ZERO, mMediaHmiServiceInterface.getSearchItemSize(
                keyword, Constants.BrowseCategory.BROWSE_ARTIST));
    }

    /**
     * @brief Method to test getSearchItemSize with invalid value
     * @throws Exception: Handle unhandled exception
     */
    @Test
    public void test_getSearchItemSize_invalid() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getSearchItemSize(keyword,
                Constants.BrowseCategory.BROWSE_SONGS)).thenReturn(MediaConstants.INVALID_POSITION);
        assertEquals(MediaConstants.INVALID_POSITION, mMediaHmiServiceInterface.getSearchItemSize(
                keyword, Constants.BrowseCategory.BROWSE_SONGS));
    }

    /**
     * @brief Method to test getAvailableAbcChars
     * @throws Exception: Handle unhandled exception
     */
    @Test
    public void test_getAvailableAbcChars() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getAbcIndexTable()).thenReturn(mAbcCharList);
        assertEquals(mAbcCharList, mMediaHmiServiceInterface.getAvailableAbcChars());
    }

    /**
     * @brief Method to test getEmergencyCallStatus for started
     */
    @Test
    public void test_getEmergencyCallStatus_started() throws Exception {
        Mockito.when(mMediaServiceInterface.getEmergencyCallStatus())
                .thenReturn(Constants.EPhoneCallStatus.STARTED);
        mMediaHmiServiceInterface.getEmergencyCallStatus();
        assertEquals(Constants.EPhoneCallStatus.STARTED, mMediaServiceInterface.getEmergencyCallStatus());
    }

    /**
     * @brief Method to test getEmergencyCallStatus for failed
     */
    @Test
    public void test_getEmergencyCallStatus_failed() throws Exception {
        Mockito.when(mMediaServiceInterface.getEmergencyCallStatus())
                .thenReturn(Constants.EPhoneCallStatus.FAILED);
        mMediaHmiServiceInterface.getEmergencyCallStatus();
        assertEquals(Constants.EPhoneCallStatus.FAILED, mMediaServiceInterface.getEmergencyCallStatus());
    }

    /**
     * @brief Method to test getEmergencyCallStatus for terminated
     */
    @Test
    public void test_getEmergencyCallStatus_terminated() throws Exception {
        Mockito.when(mMediaServiceInterface.getEmergencyCallStatus())
                .thenReturn(Constants.EPhoneCallStatus.TERMINATED);
        mMediaHmiServiceInterface.getEmergencyCallStatus();
        assertEquals(Constants.EPhoneCallStatus.TERMINATED, mMediaServiceInterface.getEmergencyCallStatus());
    }

    /**
     * @brief Method to test showEmergencyCallActivePopup for failed
     */
    @Test
    public void test_showEmergencyCallActivePopup() throws Exception {
        TestUtils.setFieldValue("mAsyncTaskHandler", mMediaHmiServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
        mMediaHmiServiceInterface.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
        mMediaServiceInterface.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
        Mockito.verify(mMediaServiceInterface, atLeastOnce()).showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
    }

    /**
     * @brief Method to test getBtBrowseListCompletionStatus
     * @throws Exception : Handles exception
     */
    @Test
    public void test_getBtBrowseListCompletionStatus() throws Exception {
        mMediaHmiServiceInterface.getBtBrowseListCompletionStatus();
        Mockito.verify(mMediaServiceInterface, atLeastOnce()).getBtBrowseListCompletionStatus();
    }

    /**
     * @brief Method to test bt paired device available
     * @throws Exception : Handles exception
     */
    @Test
    public void isBtPairedDeviceAvailable() throws Exception {
        mMediaHmiServiceInterface.isBtPairedDeviceAvailable();
        Mockito.verify(mMediaServiceInterface, atLeastOnce()).isBtPairedDeviceAvailable();
    }

    /**
     * @brief Method to test bt paired device available
     * @throws Exception : Handles exception
     */
    @Test
    public void isBtPairedDeviceAvailable_null() throws Exception {
        Whitebox.setInternalState(mMediaHmiServiceInterface,
                ("mMediaServiceInterface"),
                (Object) null);
        boolean result  = mMediaHmiServiceInterface.isBtPairedDeviceAvailable();
        assertFalse(result);
    }

    /**
     * @brief Method to test getAvailableAbcChars with null
     * @throws Exception: Handle unhandled exception
     */
    @Test
    public void test_getAvailableAbcChars_null() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getAbcIndexTable()).thenReturn(null);
        assertEquals(null, mMediaHmiServiceInterface.getAvailableAbcChars());
    }

    /**
     * @breif Method to test {@link MediaHmiServiceInterface#isMediaServiceReady()}
     * with return true
     */
    @Test
    public void test_IsMediaServiceReady() throws Exception {
        when(mMediaServiceInterface.isMediaServiceReady()).thenReturn(true);
        boolean result = mMediaHmiServiceInterface.isMediaServiceReady();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to test isAlexaLinked
     * @throws Exception : Handles exception
     */
    @Test
    public void test_isAlexaLinked() throws Exception {
        mMediaHmiServiceInterface.isAlexaLinked();
        Mockito.verify(mMediaServiceInterface, atLeastOnce()).isAlexaLinked();
    }

    /**
     * @brief Method to test  getControllerList
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getControllerList() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getControllerList()).thenReturn(mControllerList);
        assertEquals(mControllerList, mMediaHmiServiceInterface.getControllerList());
    }

    /**
     * @breif Method to test setThumbUpState_true
     */
    @Test
    public void test_setThumbUpState_true() throws RemoteException {
        mMediaHmiServiceInterface.setThumbUpState(true);
    }

    /**
     * @breif Method to test setThumbUpState_true
     */
    @Test
    public void test_setThumbDownState_true() throws Exception {
        mMediaHmiServiceInterface.setThumbDownState(true);
    }

    /**
     * @breif Method to test setThumbUpState_false
     */
    @Test
    public void test_setThumbUpState_false() throws RemoteException {
        mMediaHmiServiceInterface.setThumbUpState(false);
    }

    /**
     * @breif Method to test setThumbUpState_false
     */
    @Test
    public void test_setThumbDownState_false() throws Exception {
        mMediaHmiServiceInterface.setThumbDownState(false);
    }

    /**
     * @brief Method to test getThumbUpState_true
     * @throws Exception : Handles exception
     */
    @Test
    public void test_getThumbUpState_true() throws Exception {
        when(mMediaServiceInterface.getThumbUpState()).thenReturn(true);
        boolean result = mMediaHmiServiceInterface.getThumbUpState();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to test getThumbDownState_true
     * @throws Exception : Handles exception
     */
    @Test
    public void test_getThumbDownState_true() throws Exception {
        when(mMediaServiceInterface.getThumbDownState()).thenReturn(true);
        boolean result = mMediaHmiServiceInterface.getThumbDownState();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to test getThumbUpState_false
     * @throws Exception : Handles exception
     */
    @Test
    public void test_getThumbUpState_false() throws Exception {
        when(mMediaServiceInterface.getThumbUpState()).thenReturn(false);
        boolean result = mMediaHmiServiceInterface.getThumbUpState();
        assertFalse(result);
    }

    /**
     * @brief Method to test getThumbDownState_false
     * @throws Exception : Handles exception
     */
    @Test
    public void test_getThumbDownState_false() throws Exception {
        when(mMediaServiceInterface.getThumbDownState()).thenReturn(false);
        boolean result = mMediaHmiServiceInterface.getThumbDownState();
        assertFalse(result);
    }

    /**
     * Method to test alexaButtonActivated .
     **/
    @Test
    public void test_alexaButtonActivated() throws RemoteException {
        mMediaHmiServiceInterface.alexaButtonActivated();
        verify(mAsyncTaskHandler).obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_ALEXA_SESSION);
    }

    /**
     * Method to test getStartedButtonActivated .
     **/
    @Test
    public void test_getStartedButtonActivated() throws RemoteException {
        mMediaHmiServiceInterface.getStartedButtonActivated();
        verify(mAsyncTaskHandler).obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_GET_STARTED);
    }

    /**
     * @brief Method to test startAsyncTaskHandler()
     * @throws RemoteException: Handle Exception
     */
    @Test
    public void test_startAsyncTaskHandler() throws Exception {

        Method startAsyncTaskHandler = mMediaHmiServiceInterface.getClass().getDeclaredMethod("startAsyncTaskHandler");

        startAsyncTaskHandler.setAccessible(true);
        startAsyncTaskHandler.invoke(mMediaHmiServiceInterface);

        Field mAsyncTaskHandler = mMediaHmiServiceInterface.getClass().getDeclaredField("mAsyncTaskHandler");
        mAsyncTaskHandler.setAccessible(true);

        Object obj = mAsyncTaskHandler.get(mMediaHmiServiceInterface);

        Method handleMessage = obj.getClass().getDeclaredMethod("handleMessage", Message.class);
        handleMessage.setAccessible(true);
        Message msg = new Message();
        IMediaSettingsInterface mMediaSettingsInterface = mock(IMediaSettingsInterface.class);
        Field field = mMediaHmiServiceInterface.getClass().getDeclaredField("mMediaServiceInterface");
        field.setAccessible(true);
        field.set(mMediaHmiServiceInterface, mMediaServiceInterface);

        MediaHmiData mediaHmiData = mock(MediaHmiData.class);

        Field hmiData = mMediaHmiServiceInterface.getClass().getDeclaredField("mMediaHmiData");
        hmiData.setAccessible(true);
        hmiData.set(mMediaHmiServiceInterface, mediaHmiData);
        when(mediaHmiData.isServiceReady()).thenReturn(true);

        SoundSettingAdjust soundSettingAdjust = mock(SoundSettingAdjust.class);
        VolumeData volumeData = mock(VolumeData.class);
        BalanceFadeValues balanceFadeValues = mock(BalanceFadeValues.class);


        for (int i = 1; i < 40; i++) {
            msg.obj = i;


            try {
                msg.what = i;
                handleMessage.invoke(obj, msg);
            } catch (Exception ex) {
                i++;
            }
        }


    }
}