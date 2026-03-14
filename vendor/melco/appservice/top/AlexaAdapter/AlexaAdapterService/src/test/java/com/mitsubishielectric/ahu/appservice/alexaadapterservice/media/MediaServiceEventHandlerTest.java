/**
 * @file        MediaServiceEventHandler.java
 * Class used to test app service events.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */
package com.mitsubishielectric.ahu.appservice.alexaadapterservice.media;

import android.os.Bundle;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.os.SharedMemory;
import android.support.v4.media.session.PlaybackStateCompat;

import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.CarPlayConnectionState;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaMediaListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ImageType;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.MediaMetadata;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Class used to test app service events.
 */

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class, Message.class, ImageType.class,
        CarPlayConnectionState.class, Bundle.class, AlexaAdapterLog.class, LogdogCyclicData.class})
public class MediaServiceEventHandlerTest {
    /**
     * Variable to store the object of WeakReference.
     */
    @Mock
    private WeakReference<AlexaMediaNotification> mMediaNotificationWeakReference;
    /**
     * Variable to store the object of AlexaAppNotification.
     */
    @Mock
    private AlexaMediaNotification mMediaNotification;
    /**
     * Variable to store the object of AppServiceEventHandler.
     */
    private MediaServiceEventHandler mMediaServiceEventHandler;
    /**
     * Variable to store the object of Message.
     */
    @Mock
    public Message mMessage;
    /**
     * Variable to store the object of Bundle.
     */
    @Mock
    public Bundle mBundle;
    /**
     * Variable to store the object of AlexaAdapterLog.
     */
    @Mock
    public AlexaAdapterLog mLogUtility;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.mockStatic(ImageType.class);
        mLogUtility = PowerMockito.mock(AlexaAdapterLog.class);
        PowerMockito.when(AlexaAdapterLog.getLogInstance())
                        .thenReturn(mLogUtility);
        PowerMockito.mockStatic(Message.class);
        Looper looper = mock(Looper.class);
        mMediaServiceEventHandler = new MediaServiceEventHandler(mMediaNotification, looper);
        Whitebox.setInternalState(mMediaServiceEventHandler, "mMediaNotificationWeakReference",
                mMediaNotificationWeakReference);
        when(mMessage.getData())
                .thenReturn(mBundle);
    }

    /**
     * Method to test handleMessage_notificationNull.
     */
    @Test
    public void test_handleMessage_notificationNull() {
        Message message = mock(Message.class);
        when(mMediaNotificationWeakReference.get())
                .thenReturn(null);
        mMediaServiceEventHandler.handleMessage(message);
    }

    /**
     * Method to test handleMessage_broadcastCountEmpty.
     */
    @Test
    public void test_handleMessage_broadcastCountEmpty() {
        AlexaMediaNotification alexaMediaNotification = mock(AlexaMediaNotification.class);
        when(mMediaNotificationWeakReference.get())
                .thenReturn(alexaMediaNotification);
        when(alexaMediaNotification.beginBroadcast()).thenReturn(0);
        Message message = mock(Message.class);
        mMediaServiceEventHandler.handleMessage(message);
    }

    /**
     * Method to test handleMessage_broadcastCountNotEmpty.
     */
    @Test
    public void test_handleMessage_broadcastCountNotEmpty() {
        AlexaMediaNotification alexaMediaNotification = mock(AlexaMediaNotification.class);
        when(mMediaNotificationWeakReference.get())
                .thenReturn(alexaMediaNotification);
        when(alexaMediaNotification.beginBroadcast()).thenReturn(1);
        Whitebox.setInternalState(mMessage, "what",
                -1);
        mMediaServiceEventHandler.handleMessage(mMessage);
    }

    /**
     * Method to test handleMessage_throwsException.
     * @throws RemoteException : exception.
     */
    @Test
    public void test_handleMessage_throwsException() throws RemoteException {
        AlexaMediaNotification alexaMediaNotification = mock(AlexaMediaNotification.class);
        when(mMediaNotificationWeakReference.get())
                .thenReturn(alexaMediaNotification);
        when(alexaMediaNotification.beginBroadcast()).thenReturn(1);
        IAlexaMediaListener mediaListener = mock(IAlexaMediaListener.class);
        when(alexaMediaNotification.getBroadcastItem(0))
                .thenReturn(mediaListener);
        doThrow(RemoteException.class).when(mediaListener)
                .onPlayStateChanged(PlaybackStateCompat.STATE_PLAYING);
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlMediaNotifications.PLAY_STATE_CHANGED);
        Whitebox.setInternalState(mMessage, "obj",
                PlaybackStateCompat.STATE_PLAYING);
        mMediaServiceEventHandler.handleMessage(mMessage);
    }

    /**
     * Method to test handleMessage_onThumbDownChanged.
     * @throws Exception : exception.
     */
    @Test
    public void test_handleMessage_onThumbDownChanged() throws Exception {
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlMediaNotifications.THUMB_DOWN_CHANGED);
        Whitebox.setInternalState(mMessage, "obj",
                true);
        IAlexaMediaListener iAlexaMediaListener = mock(IAlexaMediaListener.class);
        Whitebox.invokeMethod(mMediaServiceEventHandler, "handleMessage", mMessage,
                iAlexaMediaListener);
        verify(iAlexaMediaListener).onThumbDownChanged(true);
    }

    /**
     * Method to test handleMessage_onThumbUpChanged.
     * @throws Exception : exception.
     */
    @Test
    public void test_handleMessage_onThumbUpChanged() throws Exception {
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlMediaNotifications.THUMB_UP_CHANGED);
        Whitebox.setInternalState(mMessage, "obj",
                true);
        IAlexaMediaListener iAlexaAppListener = mock(IAlexaMediaListener.class);
        Whitebox.invokeMethod(mMediaServiceEventHandler, "handleMessage", mMessage,
                iAlexaAppListener);
        verify(iAlexaAppListener).onThumbUpChanged(true);
    }

    /**
     * Method to test handleMessage_onShuffleModeChanged.
     * @throws Exception : exception.
     */
    @Test
    public void test_handleMessage_onShuffleModeChanged() throws Exception {
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlMediaNotifications.SHUFFLE_MODE_CHANGED);
        Whitebox.setInternalState(mMessage, "obj",
                true);
        IAlexaMediaListener iAlexaMediaListener = mock(IAlexaMediaListener.class);
        Whitebox.invokeMethod(mMediaServiceEventHandler, "handleMessage", mMessage,
                iAlexaMediaListener);
        verify(iAlexaMediaListener).onShuffleModeChanged(true);
    }

    /**
     * Method to test handleMessage_onLoopModeChanged.
     * @throws Exception : exception.
     */
    @Test
    public void test_handleMessage_onLoopModeChanged() throws Exception {
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlMediaNotifications.LOOP_MODE_CHANGED);
        Whitebox.setInternalState(mMessage, "obj",
                true);
        IAlexaMediaListener iAlexaMediaListener = mock(IAlexaMediaListener.class);
        Whitebox.invokeMethod(mMediaServiceEventHandler, "handleMessage", mMessage,
                iAlexaMediaListener);
        verify(iAlexaMediaListener).onLoopModeChanged(true);
    }

    /**
     * Method to test handleMessage_onPlayStateChanged.
     * @throws Exception : exception.
     */
    @Test
    public void test_handleMessage_onPlayStateChanged() throws Exception {
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlMediaNotifications.PLAY_STATE_CHANGED);
        Whitebox.setInternalState(mMessage, "obj",
                PlaybackStateCompat.STATE_PLAYING);
        IAlexaMediaListener iAlexaMediaListener = mock(IAlexaMediaListener.class);
        Whitebox.invokeMethod(mMediaServiceEventHandler, "handleMessage", mMessage,
                iAlexaMediaListener);
        verify(iAlexaMediaListener).onPlayStateChanged(PlaybackStateCompat.STATE_PLAYING);
    }

    /**
     * Method to test handleMessage_authStateChange.
     * @throws Exception : exception.
     */
    @Test
    public void test_handleMessage_authStateChange() throws Exception {
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlMediaNotifications.AUTH_STATE_CHANGED);
        Whitebox.setInternalState(mMessage, "obj",
                true);
        IAlexaMediaListener iAlexaMediaListener = mock(IAlexaMediaListener.class);
        Whitebox.invokeMethod(mMediaServiceEventHandler, "handleMessage", mMessage,
                iAlexaMediaListener);
        verify(iAlexaMediaListener).onAuthStateChanged(true);
    }

    /**
     * Method to test handleMessage_onControllerChanged.
     * @throws Exception : exception.
     */
    @Test
    public void test_handleMessage_onControllerChanged() throws Exception {
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlMediaNotifications.CONTROLLER_CHANGED);
        List<Controller> controllers = new ArrayList<>();
        Whitebox.setInternalState(mMessage, "obj",
                controllers);
        IAlexaMediaListener iAlexaMediaListener = mock(IAlexaMediaListener.class);
        Whitebox.invokeMethod(mMediaServiceEventHandler, "handleMessage", mMessage,
                iAlexaMediaListener);
        verify(iAlexaMediaListener).onControllerChanged(controllers);
    }

    /**
     * Method to test handleMessage_onPlaybackTimeChanged.
     * @throws Exception : exception.
     */
    @Test
    public void test_handleMessage_onPlaybackTimeChanged() throws Exception {
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlMediaNotifications.PLAYBACK_TIME_CHANGED);
        Whitebox.setInternalState(mMessage, "obj",
                100L);
        IAlexaMediaListener iAlexaMediaListener = mock(IAlexaMediaListener.class);
        Whitebox.invokeMethod(mMediaServiceEventHandler, "handleMessage", mMessage,
                iAlexaMediaListener);
        verify(iAlexaMediaListener).onPlaybackTimeChanged(100L);
    }

    /**
     * Method to test handleMessage_onAlbumCoverArtChanged.
     * @throws Exception : exception.
     */
    @Test
    public void test_handleMessage_onAlbumCoverArtChanged() throws Exception {
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlMediaNotifications.ALBUM_COVER_ART_CHANGED);
        SharedMemory sharedMemory = mock(SharedMemory.class);
        Whitebox.setInternalState(mMessage, "obj",
                sharedMemory);
        IAlexaMediaListener iAlexaMediaListener = mock(IAlexaMediaListener.class);
        Whitebox.invokeMethod(mMediaServiceEventHandler, "handleMessage", mMessage,
                iAlexaMediaListener);
        verify(iAlexaMediaListener).onAlbumCoverArtChanged(sharedMemory);
    }
    /**
     * Method to test handleMessage_onMspLogoChanged.
     * @throws Exception : exception.
     */
    @Test
    public void test_handleMessage_onMspLogoChanged() throws Exception {
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlMediaNotifications.MSP_LOGO_CHANGED);
        SharedMemory dayMemory = mock(SharedMemory.class);
        SharedMemory nightMemory = mock(SharedMemory.class);
        when(mBundle.getParcelable(Constants.ARGUMENT1))
                .thenReturn(dayMemory);
        when(mBundle.getParcelable(Constants.ARGUMENT2))
                .thenReturn(nightMemory);
        IAlexaMediaListener iAlexaMediaListener = mock(IAlexaMediaListener.class);
        Whitebox.invokeMethod(mMediaServiceEventHandler, "handleMessage", mMessage,
                iAlexaMediaListener);
        verify(iAlexaMediaListener).onMspLogoChanged(dayMemory, nightMemory);
    }

    /**
     * Method to test handleMessage_onMetadataChanged.
     * @throws Exception : exception.
     */
    @Test
    public void test_handleMessage_onMetadataChanged() throws Exception {
        Whitebox.setInternalState(mMessage, "what",
                Constants.AidlMediaNotifications.METADATA_CHANGED);
        MediaMetadata mediaMetadata = mock(MediaMetadata.class);
        Whitebox.setInternalState(mMessage, "obj",
                mediaMetadata);
        IAlexaMediaListener iAlexaMediaListener = mock(IAlexaMediaListener.class);
        Whitebox.invokeMethod(mMediaServiceEventHandler, "handleMessage", mMessage,
                iAlexaMediaListener);
        verify(iAlexaMediaListener).onMetadataChanged(mediaMetadata);
    }
}