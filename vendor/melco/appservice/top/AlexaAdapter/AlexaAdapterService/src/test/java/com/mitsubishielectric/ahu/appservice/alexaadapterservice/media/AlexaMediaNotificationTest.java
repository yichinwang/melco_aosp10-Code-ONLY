/**
 * @file        AlexaMediaNotificationTest.java
 * Class used to test AlexaMediaNotification.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.media;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Bundle;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.SharedMemory;
import android.support.v4.media.session.PlaybackStateCompat;

import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ControlType;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaMediaListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.MediaMetadata;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.Collections;
import java.util.List;

/**
 * Class used to test AlexaMediaNotification.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class,
        LogdogCyclicData.class, SharedMemory.class, Bundle.class})
public class AlexaMediaNotificationTest {

    /**
     * Variable to store the instance of IAlexaMediaListener.
     */
    @Mock
    private IAlexaMediaListener mAlexaMediaListener;

    /**
     * Variable to store the instance of RemoteCallbackList.
     */
    @Mock
    private RemoteCallbackList<IAlexaMediaListener> mAlexaMediaListeners;

    /**
     * Variable to store the instance of RemoteCallbackList.
     */
    @Mock
    private MediaServiceEventHandler mHandler;

    /**
     * Variable to store the instance of AlexaMediaNotification.
     */
    @InjectMocks
    private AlexaMediaNotification mAlexaMediaNotification;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        mAlexaMediaNotification = new AlexaMediaNotification();
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.mockStatic(Bundle.class);
        AlexaAdapterLog adapterLog = PowerMockito.mock(AlexaAdapterLog.class);
        Whitebox.setInternalState(AlexaAdapterLog.class, "sAlexaLogUtils",
                adapterLog);
        when(AlexaAdapterLog.getLogInstance())
                .thenReturn(adapterLog);
        Whitebox.setInternalState(mAlexaMediaNotification, "mAlexaMediaListeners",
                mAlexaMediaListeners);
        Whitebox.setInternalState(mAlexaMediaNotification, "mHandler",
                mHandler);
        when(mAlexaMediaListeners.beginBroadcast())
                .thenReturn(1);
        when(mAlexaMediaListeners.getBroadcastItem(0))
                .thenReturn(mAlexaMediaListener);
    }


    /**
     * Method to test register alexa media listener.
     */
    @Test
    public void test_registerAlexaMediaListener() {
        IAlexaMediaListener listener = mock(IAlexaMediaListener.class);
        mAlexaMediaNotification.registerAlexaMediaListener(listener);
        verify(mAlexaMediaListeners).register(listener);
    }

    /**
     * Method to test unregister alexa media listener.
     */
    @Test
    public void test_unRegisterAlexaMediaListener() {
        IAlexaMediaListener listener = mock(IAlexaMediaListener.class);
        mAlexaMediaNotification.unRegisterAlexaMediaListener(listener);
        verify(mAlexaMediaListeners).unregister(listener);
    }

    /**
     * Method to test on_thumb down changed.
     */
    @Test
    public void test_onThumbDownChanged() {
        mAlexaMediaNotification.onThumbDownChanged(true);
        ArgumentCaptor<Integer> type = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Object> status = ArgumentCaptor.forClass(Object.class);
        verify(mHandler).obtainMessage(type.capture(), status.capture());
        assertEquals(Constants.AidlMediaNotifications.THUMB_DOWN_CHANGED, ((int) type.getValue()));
        assertEquals(true, status.getValue());
        verify(mHandler).sendMessage(any());
    }

    /**
     * Method to test on_thumb_up changed.
     */
    @Test
    public void test_onThumbUpChanged() {
        mAlexaMediaNotification.onThumbUpChanged(true);
        ArgumentCaptor<Integer> type = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Object> status = ArgumentCaptor.forClass(Object.class);
        verify(mHandler).obtainMessage(type.capture(), status.capture());
        assertEquals(Constants.AidlMediaNotifications.THUMB_UP_CHANGED, ((int) type.getValue()));
        assertEquals(true, status.getValue());
        verify(mHandler).sendMessage(any());
    }

    /**
     * Method to test on_shuffle_mode changed.
     */
    @Test
    public void test_onShuffleModeChanged() {
        mAlexaMediaNotification.onShuffleModeChanged(true);
        ArgumentCaptor<Integer> type = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Object> status = ArgumentCaptor.forClass(Object.class);
        verify(mHandler).obtainMessage(type.capture(), status.capture());
        assertEquals(Constants.AidlMediaNotifications.SHUFFLE_MODE_CHANGED, ((int) type.getValue()));
        assertEquals(true, status.getValue());
        verify(mHandler).sendMessage(any());
    }

    /**
     * Method to test on_loop_mode changed.
     */
    @Test
    public void test_onLoopModeChanged() {
        mAlexaMediaNotification.onLoopModeChanged(true);
        ArgumentCaptor<Integer> type = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Object> status = ArgumentCaptor.forClass(Object.class);
        verify(mHandler).obtainMessage(type.capture(), status.capture());
        assertEquals(Constants.AidlMediaNotifications.LOOP_MODE_CHANGED, ((int) type.getValue()));
        assertEquals(true, status.getValue());
        verify(mHandler).sendMessage(any());
    }

    /**
     * Method to test on_play_state changed.
     */
    @Test
    public void test_onPlayStateChanged() {
        int playState = PlaybackStateCompat.STATE_PLAYING;
        mAlexaMediaNotification.onPlayStateChanged(playState);
        ArgumentCaptor<Integer> type = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Object> status = ArgumentCaptor.forClass(Object.class);
        verify(mHandler).obtainMessage(type.capture(), status.capture());
        assertEquals(Constants.AidlMediaNotifications.PLAY_STATE_CHANGED, ((int) type.getValue()));
        assertEquals(playState, status.getValue());
        verify(mHandler).sendMessage(any());
    }

    /**
     * Method to test on_auth_state changed.
     */
    @Test
    public void test_onAuthStateChanged() {
        mAlexaMediaNotification.onAuthStateChanged(true);
        ArgumentCaptor<Integer> type = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Object> status = ArgumentCaptor.forClass(Object.class);
        verify(mHandler).obtainMessage(type.capture(), status.capture());
        assertEquals(Constants.AidlMediaNotifications.AUTH_STATE_CHANGED, ((int) type.getValue()));
        assertEquals(true, status.getValue());
        verify(mHandler).sendMessage(any());
    }

    /**
     * Method to test on_controller changed.
     */
    @Test
    public void test_onControllerChanged() {
        Controller controller = new Controller(ControlType.PLAY_PAUSE, true, true);
        List<Controller> controllerList = Collections.singletonList(controller);
        mAlexaMediaNotification.onControllerChanged(controllerList);
        ArgumentCaptor<Integer> type = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Object> status = ArgumentCaptor.forClass(Object.class);
        verify(mHandler).obtainMessage(type.capture(), status.capture());
        assertEquals(Constants.AidlMediaNotifications.CONTROLLER_CHANGED, ((int) type.getValue()));
        assertEquals(controllerList, status.getValue());
        verify(mHandler).sendMessage(any());

    }

    /**
     * Method to test on_playback_time changed.
     */
    @Test
    public void test_onPlaybackTimeChanged() {
        long time = 500L;
        mAlexaMediaNotification.onPlaybackTimeChanged(time);
        ArgumentCaptor<Integer> type = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Object> status = ArgumentCaptor.forClass(Object.class);
        verify(mHandler).obtainMessage(type.capture(), status.capture());
        assertEquals(Constants.AidlMediaNotifications.PLAYBACK_TIME_CHANGED, ((int) type.getValue()));
        assertEquals(time, status.getValue());
        verify(mHandler).sendMessage(any());
    }

    /**
     * Method to test on_album_cover_art changed.
     */
    @Test
    public void test_onAlbumCoverArtChanged() {
        SharedMemory coverArt = mock(SharedMemory.class);
        mAlexaMediaNotification.onAlbumCoverArtChanged(coverArt);
        ArgumentCaptor<Integer> type = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Object> status = ArgumentCaptor.forClass(Object.class);
        verify(mHandler).obtainMessage(type.capture(), status.capture());
        assertEquals(Constants.AidlMediaNotifications.ALBUM_COVER_ART_CHANGED, ((int) type.getValue()));
        assertEquals(coverArt, status.getValue());
        verify(mHandler).sendMessage(any());
    }

    /**
     * Method to test on_msp_logo changed.
     */
    @Test
    public void test_onMspLogoChanged() {
        Message message = mock(Message.class);
        when(mHandler.obtainMessage(anyInt())).thenReturn(message);
        SharedMemory sharedMemoryDay = mock(SharedMemory.class);
        SharedMemory sharedMemoryNight = mock(SharedMemory.class);
        mAlexaMediaNotification.onMspLogoChanged(sharedMemoryDay, sharedMemoryNight);
        ArgumentCaptor<Integer> type = ArgumentCaptor.forClass(Integer.class);
        verify(mHandler).obtainMessage(type.capture());
        assertEquals(Constants.AidlMediaNotifications.MSP_LOGO_CHANGED, ((int) type.getValue()));
        verify(mHandler).sendMessage(any());
    }

    /**
     * Method to test on_metadata changed.
     */
    @Test
    public void test_onMetadataChanged() {
        MediaMetadata mediaMetadata = new MediaMetadata("artist", "album", "title", 0L);
        mAlexaMediaNotification.onMetadataChanged(mediaMetadata);
        ArgumentCaptor<Integer> type = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Object> status = ArgumentCaptor.forClass(Object.class);
        verify(mHandler).obtainMessage(type.capture(), status.capture());
        assertEquals(Constants.AidlMediaNotifications.METADATA_CHANGED, ((int) type.getValue()));
        assertEquals(mediaMetadata, status.getValue());
        verify(mHandler).sendMessage(any());
    }

    /**
     * Method to test begin broadcast.
     */
    @Test
    public void test_beginBroadcast() {
        mAlexaMediaNotification.beginBroadcast();
        verify(mAlexaMediaListeners).beginBroadcast();
    }

    /**
     * Method to test finish broadcast.
     */
    @Test
    public void test_finishBroadcast() {
        mAlexaMediaNotification.finishBroadcast();
        verify(mAlexaMediaListeners).finishBroadcast();
    }

    /**
     * Method to test get broadcast item.
     */
    @Test
    public void test_getBroadcastItem() {
        mAlexaMediaNotification.getBroadcastItem(1);
        verify(mAlexaMediaListeners).getBroadcastItem(anyInt());
    }
}