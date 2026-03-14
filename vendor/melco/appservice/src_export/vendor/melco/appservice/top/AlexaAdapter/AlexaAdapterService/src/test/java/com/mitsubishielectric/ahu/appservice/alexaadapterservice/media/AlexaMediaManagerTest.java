/**
 * @file        AlexaMediaManagerTest.java
 * Class used to alexa adapter manager instance.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.media;

import static junit.framework.Assert.assertNull;
import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertFalse;
import static junit.framework.TestCase.assertNotNull;
import static junit.framework.TestCase.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

import android.content.Context;
import android.os.Bundle;
import android.os.SharedMemory;
import android.support.v4.media.MediaBrowserCompat;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.MediaControllerCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;
import android.system.ErrnoException;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ControlType;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaMediaListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.MediaMetadata;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.AlexaAdapterServiceManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio.AlexaAudioModeManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaVehicleConfigManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.IpcServiceManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.VehicleConfig;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Class used to alexa adapter manager instance.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class, AlexaVehicleConfigManager.class, IpcServiceManager.class,
        LogdogCyclicData.class, SharedMemory.class, MediaBrowserCompat.class, AlexaAdapterServiceManager.class,
        EAudioMode.class, ESystemState.class, EISState.class, AlexaAudioModeManager.class,
        MediaControllerCompat.class, MediaControllerCompat.TransportControls.class,
        MediaMetadataCompat.class, PlaybackStateCompat.class, MediaSessionCompat.Token.class})
public class AlexaMediaManagerTest {

    /**
     * Variable to store the object of AlexaMediaNotification.
     */
    @Mock
    private AlexaMediaNotification mAlexaMediaNotification;

    /**
     * Variable to store the object of AlexaMediaManager.
     */
    private AlexaMediaManager mAlexaMediaManager;

    /**
     * Variable to store the object of MediaBrowserCompat.
     */
    private MediaBrowserCompat mBrowserCompat;

    /**
     * Variable to store the object of MediaControllerCompat.
     */
    private MediaControllerCompat mMediaControllerCompat;

    /**
     * Variable to store the object of MediaControllerCompat.
     */
    private MediaControllerCompat.TransportControls mTransportControls;

    /**
     * Variable to store tho object of AlexaVehicleConfigManager.
     */
    private AlexaVehicleConfigManager mAlexaVehicleConfigManager;

    /**
     * Variable to store tho object of IpcServiceManager.
     */
    private IpcServiceManager mIpcServiceManager;

    /**
     * Variable to store tho object of IpcServiceManager.
     */
    private AlexaAudioModeManager mAudioModeManager;

    /**
     * Variable to store the value of AlexaAdapterServiceManager.
     */
    private AlexaAdapterServiceManager mAlexaAdapterServiceManager;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() throws ErrnoException {
        PowerMockito.mockStatic(SharedMemory.class);
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.mockStatic(IpcServiceManager.class);
        PowerMockito.mockStatic(MediaBrowserCompat.class);
        PowerMockito.mockStatic(AlexaAudioModeManager.class);
        PowerMockito.mockStatic(MediaControllerCompat.class);
        PowerMockito.mockStatic(AlexaVehicleConfigManager.class);
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        PowerMockito.mockStatic(MediaControllerCompat.TransportControls.class);
        PowerMockito.suppress(methodsDeclaredIn(AlexaAdapterLog.class));
        PowerMockito.suppress(methodsDeclaredIn(MediaControllerCompat.class));

        AlexaVehicleConfigManager manager = mock(AlexaVehicleConfigManager.class);
        Whitebox.setInternalState(AlexaVehicleConfigManager.class, "sAlexaVehicleConfigManager",
                manager);
        mAudioModeManager = mock(AlexaAudioModeManager.class);
        Whitebox.setInternalState(AlexaAudioModeManager.class, "sAudioModeManager",
                mAudioModeManager);
        when(AlexaAudioModeManager.getInstance()).thenReturn(mAudioModeManager);
        when(AlexaVehicleConfigManager.getInstance())
                .thenReturn(manager);

        IpcServiceManager ipcServiceManager = mock(IpcServiceManager.class);
        Whitebox.setInternalState(IpcServiceManager.class, "sInstance",
                ipcServiceManager);
        when(IpcServiceManager.getInstance()).thenReturn(ipcServiceManager);

        mAlexaAdapterServiceManager = mock(AlexaAdapterServiceManager.class);
        when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(mAlexaAdapterServiceManager);

        mBrowserCompat = PowerMockito.mock(MediaBrowserCompat.class);
        mMediaControllerCompat = PowerMockito.mock(MediaControllerCompat.class);
        mTransportControls = PowerMockito.mock(MediaControllerCompat.TransportControls.class);

        MockitoAnnotations.openMocks(this);

        mAlexaMediaManager = new AlexaMediaManager(AlexaAdapterManager.ALEXA_APP_PACKAGE_NAME,
                AlexaAdapterManager.ALEXA_APP_BROWSER_CLASS_NAME, Constants.MediaManagerType.MEDIA_MANAGER);
        AlexaAdapterLog logUtility = PowerMockito.mock(AlexaAdapterLog.class);
        Whitebox.setInternalState(mAlexaMediaManager, "mLogUtility", logUtility);
        Whitebox.setInternalState(mAlexaMediaManager, "mAlexaMediaNotification",
                mAlexaMediaNotification);
        Whitebox.setInternalState(mAlexaMediaManager,
                "mMediaBrowserCompat", mBrowserCompat);
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaControllerCompat",
                mMediaControllerCompat);
        when(mMediaControllerCompat.getTransportControls())
                .thenReturn(mTransportControls);
        SharedMemory sharedMemory = PowerMockito.mock(SharedMemory.class);
        when(SharedMemory.create("mAudioBuffer", Constants.SHM_TOTAL_BUFFER_SIZE))
                .thenReturn(sharedMemory);
        when(SharedMemory.create("AlbumArt", Constants.ALBUM_ART_SIZE))
                .thenReturn(sharedMemory);
        when(SharedMemory.create("mspLogoDay", Constants.ALBUM_ART_SIZE))
                .thenReturn(sharedMemory);
        when(SharedMemory.create("mspLogoNight", Constants.ALBUM_ART_SIZE))
                .thenReturn(sharedMemory);

        mAlexaVehicleConfigManager = AlexaVehicleConfigManager.getInstance();
        Whitebox.setInternalState(AlexaVehicleConfigManager.class, "sAlexaVehicleConfigManager",
                mAlexaVehicleConfigManager);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mLogUtility",
                logUtility);

        mIpcServiceManager = mock(IpcServiceManager.class);
        Whitebox.setInternalState(IpcServiceManager.class, "sInstance",
                mIpcServiceManager);
        when(IpcServiceManager.getInstance()).thenReturn(ipcServiceManager);
        Whitebox.setInternalState(mIpcServiceManager, "mLogUtility",
                logUtility);
        when(mAudioModeManager.isAlexaSourceActive()).thenReturn(true);
    }

    /**
     * Method to test init.
     */
    @Test
    public void test_init() {
        mAlexaMediaManager.init(mock(Context.class));
        assertTrue(Whitebox.getInternalState(mAlexaMediaManager, "mIsServiceInitialized"));
    }

    /**
     * Method to test register alexa media listener.
     */
    @Test
    public void test_registerAlexaMediaListener() {
        IAlexaMediaListener listener = mock(IAlexaMediaListener.class);
        mAlexaMediaManager.registerAlexaMediaListener(listener);
        verify(mAlexaMediaNotification).registerAlexaMediaListener(listener);
    }

    /**
     * Method to test change audio source.
     */
    @Test
    public void test_changeAudioSource() {
        mAlexaMediaManager.changeAudioSource();
        verify(mTransportControls).play();
    }

    /**
     * Method to test to force change audio source.
     */
    @Test
    public void test_forceChangeAudioSource() {
        mAlexaMediaManager.forceChangeAudioSource();
        verify(mTransportControls).play();
    }

    /**
     * Method to test change shuffle mode.
     */
    @Test
    public void test_sendCustomAction_shuffle() {
        mAlexaMediaManager.changeShuffleMode(true);
        ArgumentCaptor<Bundle> bundleCapture = ArgumentCaptor.forClass(Bundle.class);
        ArgumentCaptor<String> stringCapture = ArgumentCaptor.forClass(String.class);
        verify(mTransportControls).sendCustomAction(stringCapture.capture(), bundleCapture.capture());
        assertEquals(stringCapture.getValue(), Constants.AlexaCustomAction.SHUFFLE_ACTION);
    }

    /**
     * Method to test change shuffle mode on TransportControllerNull.
     */
    @Test
    public void test_sendCustomAction_shuffle_onTransportControllerNull() {
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaControllerCompat", (Object) null);
        mAlexaMediaManager.changeShuffleMode(true);
        verify(mTransportControls, never()).sendCustomAction(anyString(), any());
    }

    /**
     * Method to test change loop mode.
     */
    @Test
    public void test_sendCustomAction_loop() {
        mAlexaMediaManager.changeLoopMode(true);
        ArgumentCaptor<Bundle> bundleCapture = ArgumentCaptor.forClass(Bundle.class);
        ArgumentCaptor<String> stringCapture = ArgumentCaptor.forClass(String.class);
        verify(mTransportControls).sendCustomAction(stringCapture.capture(), bundleCapture.capture());
        assertEquals(stringCapture.getValue(), Constants.AlexaCustomAction.LOOP_ACTION);
    }

    /**
     * Method to test change loop mode.
     */
    @Test
    public void test_sendCustomAction_loop_onTransportControllerNull() {
        when(mMediaControllerCompat.getTransportControls()).thenReturn(null);
        mAlexaMediaManager.changeLoopMode(true);
        verify(mTransportControls, never()).sendCustomAction(anyString(), any());
    }

    /**
     * Method to test change thumb up state.
     */
    @Test
    public void test_sendCustomAction_thumbUpState() {
        mAlexaMediaManager.changeThumbUpState(true);
        ArgumentCaptor<Bundle> bundleCapture = ArgumentCaptor.forClass(Bundle.class);
        ArgumentCaptor<String> stringCapture = ArgumentCaptor.forClass(String.class);
        verify(mTransportControls).sendCustomAction(stringCapture.capture(), bundleCapture.capture());
        assertEquals(stringCapture.getValue(), Constants.AlexaCustomAction.THUMBS_UP_ACTION);
    }

    /**
     * Method to test change thumb up state.
     */
    @Test
    public void test_sendCustomAction_thumbUpState_onTransportControllerNull() {
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaControllerCompat", (Object) null);
        mAlexaMediaManager.changeThumbUpState(true);
        verify(mTransportControls, never()).sendCustomAction(anyString(), any());
    }

    /**
     * Method to test change thumb down state.
     */
    @Test
    public void test_sendCustomAction_thumbDownState() {
        mAlexaMediaManager.changeThumbDownState(true);
        ArgumentCaptor<Bundle> bundleCapture = ArgumentCaptor.forClass(Bundle.class);
        ArgumentCaptor<String> stringCapture = ArgumentCaptor.forClass(String.class);
        verify(mTransportControls).sendCustomAction(stringCapture.capture(), bundleCapture.capture());
        assertEquals(stringCapture.getValue(), Constants.AlexaCustomAction.THUMBS_DOWN_ACTION);
    }

    /**
     * Method to test change thumb down state.
     */
    @Test
    public void test_sendCustomAction_thumbDownState_onTransportControllerNull() {
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaControllerCompat", (Object) null);
        mAlexaMediaManager.changeThumbDownState(true);
        verify(mTransportControls, never()).sendCustomAction(anyString(), any());
    }

    /**
     * Method to test play next.
     */
    @Test
    public void test_playNext() {
        mAlexaMediaManager.playNext();
        verify(mTransportControls).skipToNext();
    }

    /**
     * Method to test play next.
     */
    @Test
    public void test_playNext_onTransportControllerNull() {
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaControllerCompat", (Object) null);
        mAlexaMediaManager.playNext();
        verify(mTransportControls, never()).skipToNext();
    }

    /**
     * Method to test play previous.
     */
    @Test
    public void test_playPrevious() {
        mAlexaMediaManager.playPrevious();
        verify(mTransportControls).skipToPrevious();
    }

    /**
     * Method to test play previous.
     */
    @Test
    public void test_playPrevious_onTransportControllerNull() {
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaControllerCompat", (Object) null);
        mAlexaMediaManager.playPrevious();
        verify(mTransportControls, never()).skipToPrevious();
    }

    /**
     * Method to test play.
     */
    @Test
    public void test_play() {
        mAlexaMediaManager.play();
        verify(mTransportControls).play();
    }

    /**
     * Method to test play onControllerEmpty.
     */
    @Test
    public void test_play_onTransportControllerNull() {
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaControllerCompat", (Object) null);
        mAlexaMediaManager.play();
        verify(mTransportControls, never()).play();
    }

    /**
     * Method to test pause.
     */
    @Test
    public void test_pause() {
        mAlexaMediaManager.pause();
        verify(mTransportControls).stop();
    }

    /**
     * Method to test pause.
     */
    @Test
    public void test_pause_onTransportControllerNull() {
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaControllerCompat", (Object) null);
        mAlexaMediaManager.pause();
        verify(mTransportControls, never()).stop();
    }

    /**
     * Method to test update playback controller.
     */
    @Test
    public void test_updatePlaybackController_playPause() {
        Controller controller = new Controller(ControlType.PLAY_PAUSE, true, true);
        List<Controller> controllers = Collections.singletonList(controller);
        mAlexaMediaManager.updatePlaybackController(controllers, true);
        verify(mAlexaMediaNotification).onControllerChanged(controllers);
    }

    /**
     * Method to test update playback controller.
     */
    @Test
    public void test_updatePlaybackController_empty() {
        List<Controller> controllers = new ArrayList<>();
        mAlexaMediaManager.updatePlaybackController(controllers, true);
        verify(mAlexaMediaNotification, never()).onControllerChanged(controllers);
    }

    /**
     * Method to test update multiple playback controllers.
     */
    @Test
    public void test_updatePlaybackController() {
        Controller controllerPlay = new Controller(ControlType.PLAY_PAUSE, true, true);
        Controller controllerNext = new Controller(ControlType.NEXT, true, true);
        Controller controllerPrevious = new Controller(ControlType.PREVIOUS, true, true);
        List<Controller> controllers = new ArrayList<>();
        controllers.add(controllerPlay);
        controllers.add(controllerNext);
        controllers.add(controllerPrevious);
        mAlexaMediaManager.updatePlaybackController(controllers, true);
        verify(mAlexaMediaNotification).onControllerChanged(controllers);
    }

    /**
     * Method to test update playback controller shuffle.
     */
    @Test
    public void test_onControllerChanged_shuffle() {
        Controller controllerPlay = new Controller(ControlType.SHUFFLE, true, true);
        List<Controller> controllers = Collections.singletonList(controllerPlay);
        mAlexaMediaManager.updatePlaybackController(controllers, true);
        verify(mAlexaMediaNotification).onShuffleModeChanged(true);
    }

    /**
     * Method to test update playback controller loop.
     */
    @Test
    public void test_updatePlaybackController_loop() {
        Controller controllerPlay = new Controller(ControlType.LOOP, true, true);
        List<Controller> controllers = Collections.singletonList(controllerPlay);
        mAlexaMediaManager.updatePlaybackController(controllers, true);
        verify(mAlexaMediaNotification).onLoopModeChanged(true);
    }

    /**
     * Method to test update playback controller thumbs down.
     */
    @Test
    public void test_onControllerChanged_thumbsDown() {
        Controller controllerPlay = new Controller(ControlType.THUMBS_DOWN, true, true);
        List<Controller> controllers = Collections.singletonList(controllerPlay);
        mAlexaMediaManager.updatePlaybackController(controllers, true);
        verify(mAlexaMediaNotification).onThumbDownChanged(true);
    }

    /**
     * Method to test update playback controller thumbs up.
     */
    @Test
    public void test_onControllerChanged_thumbsUp() {
        Controller controllerPlay = new Controller(ControlType.THUMBS_UP, true, true);
        List<Controller> controllers = Collections.singletonList(controllerPlay);
        mAlexaMediaManager.updatePlaybackController(controllers, true);
        verify(mAlexaMediaNotification).onThumbUpChanged(true);
    }

    /**
     * Method to test update playback controller thumbs up disabled.
     */
    @Test
    public void test_onControllerChanged_thumbsUpDisabled() {
        Controller controllerPlay = new Controller(ControlType.THUMBS_UP, false, true);
        List<Controller> controllers = Collections.singletonList(controllerPlay);
        mAlexaMediaManager.updatePlaybackController(controllers, false);
        verify(mAlexaMediaNotification).onControllerChanged(controllers);
    }

    /**
     * Method to test un register alexa media listener.
     */
    @Test
    public void test_unRegisterAlexaMediaListener() {
        IAlexaMediaListener listener = mock(IAlexaMediaListener.class);
        mAlexaMediaManager.unRegisterAlexaMediaListener(listener);
        verify(mAlexaMediaNotification).unRegisterAlexaMediaListener(listener);
    }

    /**
     * Method to test get cover art.
     */
    @Test
    public void test_getCoverArt() {
        SharedMemory result = mAlexaMediaManager.getCoverArt();
        Assert.assertEquals(AlexaAdapterServiceManager.getInstance().getCoverArt(), result);
    }

    /**
     * Method to test get msp logo day.
     */
    @Test
    public void test_getMspLogoDay() {
        SharedMemory result = mAlexaMediaManager.getMspLogoDay();
        Assert.assertEquals(AlexaAdapterServiceManager.getInstance().getMspLogoDay(), result);
    }

    /**
     * Method to test get msp logo night.
     */
    @Test
    public void test_getMspLogoNight() {
        SharedMemory result = mAlexaMediaManager.getMspLogoNight();
        Assert.assertEquals(AlexaAdapterServiceManager.getInstance().getMspLogoNight(), result);
    }

    /**
     * Method to test request metadata.
     */
    @Test
    public void test_requestMetadata() {
        MediaMetadataCompat metadataCompat = PowerMockito.mock(MediaMetadataCompat.class);
        when(mMediaControllerCompat.getMetadata())
                .thenReturn(metadataCompat);
        Bundle bundle = mock(Bundle.class);
        when(metadataCompat.getBundle())
                .thenReturn(bundle);
        when(bundle.containsKey(MediaMetadataCompat.METADATA_KEY_ALBUM))
                .thenReturn(true);
        when(bundle.getString(MediaMetadataCompat.METADATA_KEY_ALBUM))
        .thenReturn("test");
        mAlexaMediaManager.requestMetadata();
        verify(mAlexaMediaNotification).onMetadataChanged(any());
    }

    /**
     * Method to test request metadata.
     */
    @Test
    public void test_requestMetadata_onTransportControllerNull() {
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaControllerCompat", (Object) null);
        MediaMetadataCompat metadataCompat = PowerMockito.mock(MediaMetadataCompat.class);
        when(mMediaControllerCompat.getMetadata())
                .thenReturn(metadataCompat);
        when(metadataCompat.getBundle())
                .thenReturn(mock(Bundle.class));
        mAlexaMediaManager.requestMetadata();
        verify(mAlexaMediaNotification, never()).onMetadataChanged(any());
    }

    /**
     * Method to test request metadata.
     */
    @Test
    public void test_requestMetadata_metadataNull() {
        when(mMediaControllerCompat.getMetadata())
                .thenReturn(null);
        mAlexaMediaManager.requestMetadata();
        verify(mAlexaMediaNotification, never()).onMetadataChanged(any());
    }

    /**
     * Method to test request metadata.
     */
    @Test
    public void test_requestAuthState() {
        Whitebox.setInternalState(mAlexaMediaManager, "mIsAuthenticated", true);
        mAlexaMediaManager.requestAuthState();
        verify(mAlexaMediaNotification).onAuthStateChanged(true);
    }

    /**
     * Method to test request playback state.
     */
    @Test
    public void test_requestPlaybackState_playing() {
        PlaybackStateCompat stateCompat = PowerMockito.mock(PlaybackStateCompat.class);
        int value = PlaybackStateCompat.STATE_PLAYING;
        when(stateCompat.getState())
                .thenReturn(value);
        when(mMediaControllerCompat.getPlaybackState())
                .thenReturn(stateCompat);
        mAlexaMediaManager.requestPlaybackState();
        verify(mAlexaMediaNotification).onPlayStateChanged(value);
    }

    /**
     * Method to test request playback state unknown.
     */
    @Test
    public void test_requestPlaybackState_unknown() {
        PlaybackStateCompat stateCompat = PowerMockito.mock(PlaybackStateCompat.class);
        int value = PlaybackStateCompat.STATE_CONNECTING;
        when(stateCompat.getState())
                .thenReturn(value);
        when(mMediaControllerCompat.getPlaybackState())
                .thenReturn(stateCompat);
        mAlexaMediaManager.requestPlaybackState();
        verify(mAlexaMediaNotification).onPlayStateChanged(value);
    }

    /**
     * Method to test request playback state unknown.
     */
    @Test
    public void test_requestPlaybackState_onTransportControllerNull() {
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaControllerCompat", (Object) null);
        PlaybackStateCompat stateCompat = PowerMockito.mock(PlaybackStateCompat.class);
        int value = PlaybackStateCompat.STATE_CONNECTING;
        when(stateCompat.getState())
                .thenReturn(value);
        when(mMediaControllerCompat.getPlaybackState())
                .thenReturn(stateCompat);
        mAlexaMediaManager.requestPlaybackState();
        verify(mAlexaMediaNotification, never()).onPlayStateChanged(value);
    }

    /**
     * Method to test request playback state unknown.
     */
    @Test
    public void test_requestPlaybackState_stateEmpty() {
        when(mMediaControllerCompat.getPlaybackState())
                .thenReturn(null);
        mAlexaMediaManager.requestPlaybackState();
        verify(mAlexaMediaNotification, never()).onPlayStateChanged(anyInt());
    }

    /**
     * Method to test media browser connection callback.
     */
    @Test
    public void test_connectionCallback_onConnected_mediaBrowserCompat_NonNull() {
        Whitebox.setInternalState(mAlexaMediaManager,
                "mMediaBrowserCompat", (Object) null);
        MediaBrowserCompat.ConnectionCallback callback = Whitebox.getInternalState(mAlexaMediaManager,
                "mConnectionCallback");
        when(mBrowserCompat.getSessionToken())
                .thenReturn(PowerMockito.mock(MediaSessionCompat.Token.class));
        callback.onConnected();
        MediaControllerCompat compat = Whitebox.getInternalState(mAlexaMediaManager,
                "mMediaControllerCompat");
        assertNotNull(compat);
    }

    /**
     * Method to test media browser connection callback.
     */
    @Test
    public void test_connectionCallback_onConnected() {
        Whitebox.setInternalState(mAlexaMediaManager,
                "mMediaControllerCompat", (Object) null);
        MediaBrowserCompat.ConnectionCallback callback = Whitebox.getInternalState(mAlexaMediaManager,
                "mConnectionCallback");
        when(mBrowserCompat.isConnected()).thenReturn(true);
        when(mBrowserCompat.getSessionToken())
                .thenReturn(PowerMockito.mock(MediaSessionCompat.Token.class));
        callback.onConnected();
        MediaControllerCompat compat = Whitebox.getInternalState(mAlexaMediaManager,
                "mMediaControllerCompat");
        assertNull(compat);
    }

    /**
     * Method to test media browser connection callback.
     */
    @Test
    public void test_connectionCallback_extractMetadata() throws Exception {
        MediaBrowserCompat.ConnectionCallback callback = Whitebox.getInternalState(mAlexaMediaManager,
                "mConnectionCallback");
        MediaMetadataCompat mediaMetadataCompat = PowerMockito.mock(MediaMetadataCompat.class);
        Bundle bundle = mock(Bundle.class);
        when(mediaMetadataCompat.getBundle()).thenReturn(bundle);
        when(bundle.containsKey(Constants.ALEXA_ACCOUNT_LINKED_KEY)).thenReturn(false);
        when(mMediaControllerCompat.getMetadata()).thenReturn(mediaMetadataCompat);
        Whitebox.setInternalState(mAlexaMediaManager, "mIsAuthenticated", false);
        Whitebox.invokeMethod(callback, "extractMetadata");
        assertFalse(Whitebox.getInternalState(mAlexaMediaManager, "mIsAuthenticated"));
    }

    /**
     * Method to test media controller callback failed.
     */
    @Test
    public void test_connectionCallback_onConnectionFailed() {
        Whitebox.setInternalState(mAlexaMediaManager,
                "mMediaControllerCompat", (Object) null);
        MediaBrowserCompat.ConnectionCallback callback = Whitebox.getInternalState(mAlexaMediaManager,
                "mConnectionCallback");
        when(mBrowserCompat.getSessionToken())
                .thenReturn(PowerMockito.mock(MediaSessionCompat.Token.class));
        callback.onConnectionFailed();
        MediaControllerCompat compat = Whitebox.getInternalState(mAlexaMediaManager,
                "mMediaControllerCompat");
        assertNull(compat);
    }

    /**
     * Method to test media controller callback suspended.
     */
    @Test
    public void test_connectionCallback_onConnectionSuspended() {
        Whitebox.setInternalState(mAlexaMediaManager,
                "mMediaControllerCompat", (Object) null);
        MediaBrowserCompat.ConnectionCallback callback = Whitebox.getInternalState(mAlexaMediaManager,
                "mConnectionCallback");
        when(mBrowserCompat.getSessionToken())
                .thenReturn(PowerMockito.mock(MediaSessionCompat.Token.class));
        callback.onConnectionSuspended();
        MediaControllerCompat compat = Whitebox.getInternalState(mAlexaMediaManager,
                "mMediaControllerCompat");
        assertNull(compat);
    }

    /**
     * Method to test media controller compat callback.
     */
    @Test
    public void test_mediaControllerCompatCallback_onMetadataChanged() {
        Whitebox.setInternalState(mAlexaMediaManager,
                "mMediaControllerCompat", (Object) null);
        MediaControllerCompat.Callback callback = Whitebox.getInternalState(mAlexaMediaManager,
                "mMediaControllerCompatCallback");
        MediaMetadataCompat mediaMetadataCompat = PowerMockito.mock(MediaMetadataCompat.class);
        Bundle bundle = mock(Bundle.class);
        when(mediaMetadataCompat.getBundle()).thenReturn(bundle);
        when(bundle.containsKey(MediaMetadataCompat.METADATA_KEY_ALBUM))
                .thenReturn(true);
        when(bundle.containsKey(MediaMetadataCompat.METADATA_KEY_ALBUM_ART))
                .thenReturn(true);
        callback.onMetadataChanged(mediaMetadataCompat);
        verify(mAlexaMediaNotification).onMetadataChanged(any());
    }

    /**
     * Method to test media controller compat callback.
     */
    @Test
    public void test_mediaControllerCompatCallback_onMetadataChanged_null() {
        Whitebox.setInternalState(mAlexaMediaManager,
                "mMediaControllerCompat", (Object) null);
        MediaControllerCompat.Callback callback = Whitebox.getInternalState(mAlexaMediaManager,
                "mMediaControllerCompatCallback");
        callback.onMetadataChanged(null);
        verify(mAlexaMediaNotification, never()).onMetadataChanged(any());
    }

    /**
     * Method to test media controller compat callback auth state.
     */
    @Test
    public void test_mediaControllerCompatCallback_onMetadataChangedAuthStateChange() {
        Whitebox.setInternalState(mAlexaMediaManager,
                "mMediaControllerCompat", (Object) null);
        MediaControllerCompat.Callback callback = Whitebox.getInternalState(mAlexaMediaManager,
                "mMediaControllerCompatCallback");
        MediaMetadataCompat mediaMetadataCompat = PowerMockito.mock(MediaMetadataCompat.class);
        Bundle bundle = mock(Bundle.class);
        when(mediaMetadataCompat.getBundle()).thenReturn(bundle);
        when(bundle.containsKey(Constants.ALEXA_ACCOUNT_LINKED_KEY))
                .thenReturn(true);
        when(bundle.getString(Constants.ALEXA_ACCOUNT_LINKED_KEY))
                .thenReturn(String.valueOf(true));
        when(bundle.containsKey(MediaMetadataCompat.METADATA_KEY_ALBUM_ART))
                .thenReturn(true);
        callback.onMetadataChanged(mediaMetadataCompat);
        verify(mAlexaMediaNotification).onAuthStateChanged(true);
    }

    /**
     * Method to test media controller compat callback auth state.
     */
    @Test
    public void test_mediaControllerCompatCallback_onMetadataChangedNoAuthStateChange() {
        Whitebox.setInternalState(mAlexaMediaManager,
                "mMediaControllerCompat", (Object) null);
        MediaControllerCompat.Callback callback = Whitebox.getInternalState(mAlexaMediaManager,
                "mMediaControllerCompatCallback");
        MediaMetadataCompat mediaMetadataCompat = PowerMockito.mock(MediaMetadataCompat.class);
        Bundle bundle = mock(Bundle.class);
        when(mediaMetadataCompat.getBundle()).thenReturn(bundle);
        when(bundle.containsKey(Constants.ALEXA_ACCOUNT_LINKED_KEY))
                .thenReturn(false);
        callback.onMetadataChanged(mediaMetadataCompat);
        verify(mAlexaMediaNotification, never()).onAuthStateChanged(true);
    }

    /**
     * Method to test media controller compat callback auth state.
     */
    @Test
    public void test_mediaControllerCompatCallback_onMetadataChanged_sendAuthentication() throws Exception {
        MediaControllerCompat.Callback callback = Whitebox.getInternalState(mAlexaMediaManager,
                "mMediaControllerCompatCallback");
        MediaMetadataCompat mediaMetadataCompat = PowerMockito.mock(MediaMetadataCompat.class);
        Bundle bundle = mock(Bundle.class);
        when(mediaMetadataCompat.getBundle()).thenReturn(bundle);
        when(bundle.containsKey(Constants.ALEXA_ACCOUNT_LINKED_KEY))
                .thenReturn(false);
        Whitebox.invokeMethod(callback, "sendAuthentication", mediaMetadataCompat);
        verify(mAlexaMediaNotification, never()).onAuthStateChanged(anyBoolean());
    }

    /**
     * Method to test media controller compat callback auth state.
     */
    @Test
    public void test_mediaControllerCompatCallback_onMetadataChanged_handleMetadata() throws Exception {
        MediaControllerCompat.Callback callback = Whitebox.getInternalState(mAlexaMediaManager,
                "mMediaControllerCompatCallback");
        Bundle bundle = mock(Bundle.class);
        when(bundle.containsKey(Constants.ALEXA_ACCOUNT_LINKED_KEY))
                .thenReturn(false);
        Whitebox.invokeMethod(callback, "handleMetadata", (Object) null);
        verify(mAlexaMediaNotification, never()).onAuthStateChanged(anyBoolean());
    }

    /**
     * Method to test media controller compat callback play control.
     */
    @Test
    public void test_mediaControllerCompatCallback_onPlaybackStateChangedStatePlay() {
        Whitebox.setInternalState(mAlexaMediaManager,
                "mMediaControllerCompat", (Object) null);
        MediaControllerCompat.Callback callback = Whitebox.getInternalState(mAlexaMediaManager,
                "mMediaControllerCompatCallback");
        PlaybackStateCompat playbackStateCompat = PowerMockito.mock(PlaybackStateCompat.class);
        int statePlaying = PlaybackStateCompat.STATE_PLAYING;
        when(playbackStateCompat.getState())
                .thenReturn(statePlaying);
        callback.onPlaybackStateChanged(playbackStateCompat);
        verify(mAlexaMediaNotification).onPlayStateChanged(statePlaying);
    }

    /**
     * Method to test media controller compat callback play control.
     */
    @Test
    public void test_mediaControllerCompatCallback_onPlaybackStateChangedStateNull() {
        Whitebox.setInternalState(mAlexaMediaManager,
                "mMediaControllerCompat", (Object) null);
        MediaControllerCompat.Callback callback = Whitebox.getInternalState(mAlexaMediaManager,
                "mMediaControllerCompatCallback");
        PlaybackStateCompat playbackStateCompat = PowerMockito.mock(PlaybackStateCompat.class);
        int statePlaying = PlaybackStateCompat.STATE_PLAYING;
        when(playbackStateCompat.getState())
                .thenReturn(statePlaying);
        callback.onPlaybackStateChanged(null);
        verify(mAlexaMediaNotification, never()).onPlayStateChanged(statePlaying);
    }

    /**
     * Method to test media controller compat callback play control duration.
     */
    @Test
    public void test_mediaControllerCompatCallback_onPlaybackStateChangedDuration() {
        Whitebox.setInternalState(mAlexaMediaManager,
                "mMediaControllerCompat", (Object) null);
        MediaControllerCompat.Callback callback = Whitebox.getInternalState(mAlexaMediaManager,
                "mMediaControllerCompatCallback");
        PlaybackStateCompat playbackStateCompat = PowerMockito.mock(PlaybackStateCompat.class);
        when(playbackStateCompat.getPosition())
                .thenReturn(500L);
        callback.onPlaybackStateChanged(playbackStateCompat);
        verify(mAlexaMediaNotification).onPlaybackTimeChanged(500L);
    }

    /**
     * Method to test get media manager.
     */
    @Test
    public void test_getMediaMgrType() {
        String value = Constants.MediaManagerType.MEDIA_MANAGER;
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaMgrType",
                value);
        String result = mAlexaMediaManager.getMediaMgrType();
        assertEquals(value, result);
    }

    /**
     * Method to test de init serviceInit.
     */
    @Test
    public void test_deInit_serviceInit() {
        Whitebox.setInternalState(mAlexaMediaManager, "mIsServiceInitialized", true);
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaBrowserCompat", mBrowserCompat);
        mAlexaMediaManager.deInit();
        assertFalse(Whitebox.getInternalState(mAlexaMediaManager, "mIsServiceInitialized"));
    }

    /**
     * Method to test de init serviceNotInit.
     */
    @Test
    public void test_deInit_serviceNotInit() {
        Whitebox.setInternalState(mAlexaMediaManager, "mIsServiceInitialized", false);
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaBrowserCompat", mBrowserCompat);
        mAlexaMediaManager.deInit();
        assertFalse(Whitebox.getInternalState(mAlexaMediaManager, "mIsServiceInitialized"));
    }

    /**
     * Method to test de init serviceNotInit.
     */
    @Test
    public void test_deInit_serviceInitCompactNull() {
        Whitebox.setInternalState(mAlexaMediaManager, "mIsServiceInitialized", true);
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaBrowserCompat", (Object) null);
        mAlexaMediaManager.deInit();
        assertTrue(Whitebox.getInternalState(mAlexaMediaManager, "mIsServiceInitialized"));
    }

    /**
     * Method to test de init mediaBrowserCompatNull.
     */
    @Test
    public void test_deInit_mediaBrowserCompatNull() {
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaBrowserCompat",
                (Object) null);
        mAlexaMediaManager.deInit();
        assertFalse(Whitebox.getInternalState(mAlexaMediaManager, "mIsServiceInitialized"));
    }

    /**
     * Method to test mediaMgr_onAudioModeChangeOff.
     */
    @Test
    public void test_mediaMgr_onAudioModeChangeOff() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                vehicleConfig);
        MediaMetadataCompat metadataCompat = mock(MediaMetadataCompat.class);
        when(mMediaControllerCompat.getMetadata())
                .thenReturn(metadataCompat);
        Bundle bundle = mock(Bundle.class);
        when(metadataCompat.getBundle()).thenReturn(bundle);
        when(AlexaVehicleConfigManager.getInstance()
                .validateVehicleModel(Constants.getWlBaseModels()))
                .thenReturn(true);
        when(bundle.containsKey(MediaMetadataCompat.METADATA_KEY_ALBUM)).thenReturn(true);
        mAlexaMediaManager.onAudioModeChange(EAudioMode.Off);
        verifyNoMoreInteractions(IpcServiceManager.getInstance());
    }

    /**
     * Method to test mediaMgr_onAudioModeChangeOnExEnt.
     */
    @Test
    public void test_mediaMgr_onAudioModeChangeOnExEnt() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                vehicleConfig);
        MediaMetadataCompat metadataCompat = mock(MediaMetadataCompat.class);
        when(mMediaControllerCompat.getMetadata())
                .thenReturn(metadataCompat);
        Bundle bundle = mock(Bundle.class);
        when(metadataCompat.getBundle()).thenReturn(bundle);
        when(AlexaVehicleConfigManager.getInstance()
                .validateVehicleModel(Constants.getWlBaseModels()))
                .thenReturn(true);
        when(bundle.containsKey(MediaMetadataCompat.METADATA_KEY_ALBUM)).thenReturn(true);
        mAlexaMediaManager.onAudioModeChange(EAudioMode.OnExEnt);
        verifyNoMoreInteractions(IpcServiceManager.getInstance());
    }

    /**
     * Method to test mediaMgr_onAudioModeChangeOnExEnt.
     */
    @Test
    public void test_mediaMgr_onAudioModeChangeServiceNotReady() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        when(mAudioModeManager.isAlexaSourceActive()).thenReturn(false);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                vehicleConfig);
        MediaMetadataCompat metadataCompat = mock(MediaMetadataCompat.class);
        when(mMediaControllerCompat.getMetadata())
                .thenReturn(metadataCompat);
        Bundle bundle = mock(Bundle.class);
        when(metadataCompat.getBundle()).thenReturn(bundle);
        when(AlexaVehicleConfigManager.getInstance()
                .validateVehicleModel(Constants.getWlBaseModels()))
                .thenReturn(true);
        when(bundle.containsKey(MediaMetadataCompat.METADATA_KEY_ALBUM)).thenReturn(true);
        mAlexaMediaManager.onAudioModeChange(EAudioMode.OnExEnt);
        verifyNoMoreInteractions(IpcServiceManager.getInstance());
    }

    /**
     * Method to test mediaMgr_onAudioModeChangeNull.
     */
    @Test
    public void test_mediaMgr_onAudioModeChangeNull() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                vehicleConfig);
        MediaMetadataCompat metadataCompat = mock(MediaMetadataCompat.class);
        when(mMediaControllerCompat.getMetadata())
                .thenReturn(metadataCompat);
        Bundle bundle = mock(Bundle.class);
        when(metadataCompat.getBundle()).thenReturn(bundle);
        when(AlexaVehicleConfigManager.getInstance()
                .validateVehicleModel(Constants.getWlBaseModels()))
                .thenReturn(true);
        when(bundle.containsKey(MediaMetadataCompat.METADATA_KEY_ALBUM)).thenReturn(true);
        mAlexaMediaManager.onAudioModeChange(null);
        verifyNoMoreInteractions(IpcServiceManager.getInstance());
    }

    /**
     * Method to test mediaMgr_onEisStateChange.
     */
    @Test
    public void test_mediaMgr_onEisStateChange() {
        mAlexaMediaManager.onEisStateChange(mock(EISState.class));
        verifyNoMoreInteractions(IpcServiceManager.getInstance());
    }

    /**
     * Method to test mediaMgr_onSystemStateChange.
     */
    @Test
    public void test_mediaMgr_onSystemStateChange() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                vehicleConfig);
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaMetadata",
                mock(MediaMetadata.class));
        when(AlexaVehicleConfigManager.getInstance()
                .validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(true);
        mAlexaMediaManager.onSystemStateChange(mock(ESystemState.class));
    }

    /**
     * Method to test mediaMgr_onSystemStateChange_null.
     */
    @Test
    public void test_mediaMgr_onSystemStateChange_null() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                vehicleConfig);
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaMetadata",
                mock(MediaMetadata.class));
        when(AlexaVehicleConfigManager.getInstance()
                .validateVehicleModel(Constants.getGen4BaseModels())).thenReturn(true);
        mAlexaMediaManager.onSystemStateChange(null);
        verify(IpcServiceManager.getInstance(), never()).notifyAudioStatus(anyString(), anyString(), anyString());
    }

    /**
     * Method to test mediaMgr_onSystemStateChange_systemStateIdle.
     */
    @Test
    public void test_mediaMgr_onSystemStateChange_systemStateIdle() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                vehicleConfig);
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaMetadata",
                mock(MediaMetadata.class));
        when(AlexaVehicleConfigManager.getInstance()
                .validateVehicleModel(Constants.getGen4BaseModels())).thenReturn(true);
        mAlexaMediaManager.onSystemStateChange(ESystemState.FULL);
        verify(IpcServiceManager.getInstance()).notifyAudioStatus(anyString(), anyString(), anyString());
    }

    /**
     * Method to test mediaMgr_onSystemStateChange_systemStateIdle.
     */
    @Test
    public void test_mediaMgr_getMediaMetadata() throws Exception {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                vehicleConfig);
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaMetadata",
                mock(MediaMetadata.class));
        when(AlexaVehicleConfigManager.getInstance()
                .validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(true);
        assertNotNull(Whitebox.invokeMethod(mAlexaMediaManager, "getMediaMetadata"));
    }

    /**
     * Method to test device locale change.
     */
    @Test
    public void test_deviceLocaleChangeEvent() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                vehicleConfig);
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaMetadata",
                mock(MediaMetadata.class));
        when(AlexaVehicleConfigManager.getInstance()
                .validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(true);
        Whitebox.setInternalState(AlexaAdapterServiceManager.getInstance(),
                "mIsServiceReady", true);
        mAlexaMediaManager.deviceLanguageChanged();
        verify(IpcServiceManager.getInstance()).notifyAudioStatus(anyString(), anyString(), anyString());
    }

    /**
     * Method to test device locale change.
     */
    @Test
    public void test_deviceLocaleChangeEvent_sourceNotActive() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                vehicleConfig);
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaMetadata",
                mock(MediaMetadata.class));
        when(AlexaVehicleConfigManager.getInstance()
                .validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(true);
        Whitebox.setInternalState(AlexaAdapterServiceManager.getInstance(),
                "mIsServiceReady", true);
        when(mAudioModeManager.isAlexaSourceActive()).thenReturn(false);
        mAlexaMediaManager.deviceLanguageChanged();
        verify(IpcServiceManager.getInstance(), never()).notifyAudioStatus(anyString(), anyString(), anyString());
    }

    /**
     * Method to test device locale change.
     */
    @Test
    public void test_deviceLocaleChangeEvent_getMediaMetadataNull() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                vehicleConfig);
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaMetadata",
                (Object) null);
        when(AlexaVehicleConfigManager.getInstance()
                .validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(true);
        Whitebox.setInternalState(AlexaAdapterServiceManager.getInstance(),
                "mIsServiceReady", true);
        when(mAudioModeManager.isAlexaSourceActive()).thenReturn(true);
        mAlexaMediaManager.deviceLanguageChanged();
        verify(IpcServiceManager.getInstance(), never()).notifyAudioStatus(anyString(), anyString(), anyString());
    }

    /**
     * Method to test getStartedButtonActivated.
     */
    @Test
    public void test_getStartedButtonActivated() {
        mAlexaMediaManager.getStartedButtonActivated();
        ArgumentCaptor<String> action = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Bundle> args = ArgumentCaptor.forClass(Bundle.class);
        verify(mTransportControls).sendCustomAction(action.capture(), args.capture());
        assertEquals(action.getValue(), Constants.AlexaCustomAction.GET_STARTED);
    }

    /**
     * Method to test getStartedButtonActivated onTransportControllerNull.
     */
    @Test
    public void test_getStartedButtonActivated_onTransportControllerNull() {
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaControllerCompat", (Object) null);
        mAlexaMediaManager.getStartedButtonActivated();
        verify(mTransportControls, never()).sendCustomAction(anyString(), any());
    }
    /**
     * Method to test device locale change.
     */
    @Test
    public void test_browserConnected_extractMetadata() throws Exception {
        MediaBrowserCompat.ConnectionCallback callback
                = Whitebox.getInternalState(mAlexaMediaManager, "mConnectionCallback");
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaBrowserCompat", mBrowserCompat);
        when(mBrowserCompat.getSessionToken()).thenReturn(mock(MediaSessionCompat.Token.class));
        MediaMetadataCompat metadataCompat = mock(MediaMetadataCompat.class);
        when(mMediaControllerCompat.getMetadata()).thenReturn(metadataCompat);
        Bundle bundle = mock(Bundle.class);
        when(metadataCompat.getBundle()).thenReturn(bundle);
        when(bundle.containsKey(MediaMetadataCompat.METADATA_KEY_ALBUM))
                .thenReturn(true);
        when(bundle.getString(MediaMetadataCompat.METADATA_KEY_ALBUM))
                .thenReturn("data");
        Whitebox.invokeMethod(callback, "extractMetadata");
        MediaMetadata mediaMetadata = Whitebox.getInternalState(mAlexaMediaManager,
                "mMediaMetadata");
        assertEquals(bundle.getString(MediaMetadataCompat.METADATA_KEY_ALBUM), mediaMetadata.getAlbum());
    }

    /**
     * Method to test device locale change.
     */
    @Test
    public void test_extractMetadata_emptyControllerMetadata() throws Exception {
        MediaBrowserCompat.ConnectionCallback callback
                = Whitebox.getInternalState(mAlexaMediaManager, "mConnectionCallback");
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaBrowserCompat", mBrowserCompat);
        when(mBrowserCompat.getSessionToken()).thenReturn(mock(MediaSessionCompat.Token.class));
        MediaMetadataCompat metadataCompat = mock(MediaMetadataCompat.class);
        when(mMediaControllerCompat.getMetadata()).thenReturn(metadataCompat);
        Bundle bundle = mock(Bundle.class);
        when(metadataCompat.getBundle()).thenReturn(bundle);
        when(bundle.containsKey(MediaMetadataCompat.METADATA_KEY_ALBUM))
                .thenReturn(false);
        Whitebox.invokeMethod(callback, "extractMetadata");
        MediaMetadata mediaMetadata = Whitebox.getInternalState(mAlexaMediaManager,
                "mMediaMetadata");
        assertNull(mediaMetadata);
    }

    /**
     * Method to test extractMetadata_nullMetadata.
     */
    @Test
    public void test_extractMetadata_nullMetadata() throws Exception {
        MediaBrowserCompat.ConnectionCallback callback
                = Whitebox.getInternalState(mAlexaMediaManager, "mConnectionCallback");
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaBrowserCompat", mBrowserCompat);
        when(mBrowserCompat.getSessionToken()).thenReturn(mock(MediaSessionCompat.Token.class));
        MediaMetadataCompat metadataCompat = mock(MediaMetadataCompat.class);
        when(mMediaControllerCompat.getMetadata()).thenReturn(metadataCompat);
        Bundle bundle = mock(Bundle.class);
        when(metadataCompat.getBundle()).thenReturn(bundle);
        when(bundle.containsKey(MediaMetadataCompat.METADATA_KEY_ALBUM))
                .thenReturn(false);
        Whitebox.invokeMethod(callback, "extractMetadata");
        MediaMetadata mediaMetadata = Whitebox.getInternalState(mAlexaMediaManager,
                "mMediaMetadata");
        assertNull(mediaMetadata);
    }

    /**
     * Method to test extractMetadata_nullMetadata.
     */
    @Test
    public void test_extractMetadata_authStateExist() throws Exception {
        MediaBrowserCompat.ConnectionCallback callback
                = Whitebox.getInternalState(mAlexaMediaManager, "mConnectionCallback");
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaBrowserCompat", mBrowserCompat);
        when(mBrowserCompat.getSessionToken()).thenReturn(mock(MediaSessionCompat.Token.class));
        MediaMetadataCompat metadataCompat = mock(MediaMetadataCompat.class);
        when(mMediaControllerCompat.getMetadata()).thenReturn(metadataCompat);
        Bundle bundle = mock(Bundle.class);
        when(metadataCompat.getBundle()).thenReturn(bundle);
        when(bundle.containsKey(Constants.ALEXA_ACCOUNT_LINKED_KEY))
                .thenReturn(true);
        when(bundle.getString(Constants.ALEXA_ACCOUNT_LINKED_KEY))
                .thenReturn("true");
        Whitebox.invokeMethod(callback, "extractMetadata");
        boolean mIsAuthenticated = Whitebox.getInternalState(mAlexaMediaManager,
                "mIsAuthenticated");
        assertTrue(mIsAuthenticated);
    }

    /**
     * Method to test extractMetadata_nullMetadata.
     */
    @Test
    public void test_extractMetadata_authStateExistFase() throws Exception {
        MediaBrowserCompat.ConnectionCallback callback
                = Whitebox.getInternalState(mAlexaMediaManager, "mConnectionCallback");
        Whitebox.setInternalState(mAlexaMediaManager, "mMediaBrowserCompat", mBrowserCompat);
        when(mBrowserCompat.getSessionToken()).thenReturn(mock(MediaSessionCompat.Token.class));
        MediaMetadataCompat metadataCompat = mock(MediaMetadataCompat.class);
        when(mMediaControllerCompat.getMetadata()).thenReturn(metadataCompat);
        Bundle bundle = mock(Bundle.class);
        when(metadataCompat.getBundle()).thenReturn(bundle);
        when(bundle.containsKey(Constants.ALEXA_ACCOUNT_LINKED_KEY))
                .thenReturn(false);
        when(bundle.getString(Constants.ALEXA_ACCOUNT_LINKED_KEY))
                .thenReturn("true");
        Whitebox.invokeMethod(callback, "extractMetadata");
        boolean mIsAuthenticated = Whitebox.getInternalState(mAlexaMediaManager,
                "mIsAuthenticated");
        assertFalse(mIsAuthenticated);
    }

    /**
     * Method to test getTrackName.
     */
    @Test
    public void test_getTrackName() throws Exception {
        MediaMetadata mediaMetadata = mock(MediaMetadata.class);
        String title = "title";
        when(mediaMetadata.getTitle())
                .thenReturn(title);
        String result = Whitebox.invokeMethod(mAlexaMediaManager,
                "getTrackName", mediaMetadata);
        assertEquals(title, result);
    }

    /**
     * Method to test getTrackName_nullMetadata.
     */
    @Test
    public void test_getTrackName_nullMetadata() throws Exception {
        String result = Whitebox.invokeMethod(mAlexaMediaManager,
                "getTrackName", (Object) null);
        assertNull(result);
    }

    /**
     * Method to test getTrackName_nullTrackName.
     */
    @Test
    public void test_getTrackName_nullTrackName() throws Exception {
        MediaMetadata mediaMetadata = mock(MediaMetadata.class);
        when(mediaMetadata.getTitle())
                .thenReturn(null);
        String result = Whitebox.invokeMethod(mAlexaMediaManager,
                "getTrackName", mediaMetadata);
        assertEquals(result, Constants.EMPTY_STRING);
    }


    /**
     * Method to test getTrackName_nullTrackName.
     */
    @Test
    public void test_getTrackName_emptyTrackName() throws Exception {
        MediaMetadata mediaMetadata = mock(MediaMetadata.class);
        when(mediaMetadata.getTitle())
                .thenReturn(Constants.EMPTY_STRING);
        String result = Whitebox.invokeMethod(mAlexaMediaManager,
                "getTrackName", mediaMetadata);
        assertEquals(result, Constants.EMPTY_STRING);
    }

    /**
     * Method to test getTrackName.
     */
    @Test
    public void test_getArtistName() throws Exception {
        MediaMetadata mediaMetadata = mock(MediaMetadata.class);
        String title = "artist";
        when(mediaMetadata.getArtist())
                .thenReturn(title);
        String result = Whitebox.invokeMethod(mAlexaMediaManager,
                "getArtistName", mediaMetadata);
        assertEquals(title, result);
    }

    /**
     * Method to test handlePlaybackState.
     */
    @Test
    public void test_handlePlaybackState() throws Exception {
        Whitebox.setInternalState(mAlexaMediaManager, "mCurrentPlaybackState", AlexaAdapterManager.STATE_PLAYING);
        PlaybackStateCompat stateCompat = mock(PlaybackStateCompat.class);
        Whitebox.invokeMethod(mAlexaMediaManager, "handlePlaybackState", stateCompat);
        verify(mAlexaMediaNotification).onPlayStateChanged(stateCompat.getState());
    }

    /**
     * Method to test handlePlaybackState emptyState.
     */
    @Test
    public void test_handlePlaybackState_emptyState() throws Exception {
        Whitebox.setInternalState(mAlexaMediaManager, "mCurrentPlaybackState", AlexaAdapterManager.STATE_PLAYING);
        Whitebox.invokeMethod(mAlexaMediaManager, "handlePlaybackState", (Object) null);
        verify(mAlexaMediaNotification, never()).onPlayStateChanged(anyInt());
    }

    /**
     * Method to test requestPlaybackState stateNotNone.
     */
    @Test
    public void test_requestPlaybackState_stateNotNone() {
        Whitebox.setInternalState(mAlexaMediaManager, "mCurrentPlaybackState", AlexaAdapterManager.STATE_PLAYING);
        mAlexaMediaManager.requestPlaybackState();
        verify(mAlexaMediaNotification).onPlayStateChanged(anyInt());
    }

    /**
     * Method to test onPlaybackStateChanged timeChange.
     */
    @Test
    public void test_onPlaybackStateChanged_timeChange() {
        MediaControllerCompat.Callback mMediaControllerCompatCallback = Whitebox.getInternalState(mAlexaMediaManager,
                "mMediaControllerCompatCallback");
        PlaybackStateCompat stateCompat = mock(PlaybackStateCompat.class);
        long duration = 1000L;
        when(stateCompat.getPosition()).thenReturn(duration);
        mMediaControllerCompatCallback.onPlaybackStateChanged(stateCompat);
        verify(mAlexaMediaNotification).onPlaybackTimeChanged(duration);
    }

    /**
     * Method to test onPlaybackStateChanged timeChange.
     */
    @Test
    public void test_onPlaybackStateChanged_cancelChange() {
        long duration = Constants.INVALID_VALUE;
        MediaControllerCompat.Callback mMediaControllerCompatCallback = Whitebox.getInternalState(mAlexaMediaManager,
                "mMediaControllerCompatCallback");
        PlaybackStateCompat stateCompat = mock(PlaybackStateCompat.class);
        when(stateCompat.getPosition()).thenReturn(duration);
        mMediaControllerCompatCallback.onPlaybackStateChanged(stateCompat);
        verify(mAlexaMediaNotification, never()).onPlaybackTimeChanged(duration);
    }
    /**
     * Method to test getTrackName_nullMetadata.
     */
    @Test
    public void test_getArtistName_nullMetadata() throws Exception {
        String result = Whitebox.invokeMethod(mAlexaMediaManager,
                "getArtistName", (Object) null);
        assertNull(result);
    }

    /**
     * Method to test getTrackName_nullTrackName.
     */
    @Test
    public void test_getArtistName_nullArtist() throws Exception {
        MediaMetadata mediaMetadata = mock(MediaMetadata.class);
        when(mediaMetadata.getArtist())
                .thenReturn(null);
        String result = Whitebox.invokeMethod(mAlexaMediaManager,
                "getArtistName", mediaMetadata);
        assertEquals(result, Constants.EMPTY_STRING);
    }

    /**
     * Method to test getTrackName_nullTrackName.
     */
    @Test
    public void test_getArtistName_emptyArtist() throws Exception {
        MediaMetadata mediaMetadata = mock(MediaMetadata.class);
        when(mediaMetadata.getArtist())
                .thenReturn(Constants.EMPTY_STRING);
        String result = Whitebox.invokeMethod(mAlexaMediaManager,
                "getArtistName", mediaMetadata);
        assertEquals(result, Constants.EMPTY_STRING);
    }

    /**
     * Method to test updatePlayControllerStates_controllers.
     */
    @Test
    public void test_updatePlayControllerStates_controllers() throws Exception {
        List<Controller> controllers = new ArrayList<>();
        Whitebox.invokeMethod(mAlexaMediaManager,
                "updatePlayControllerStates", controllers);
        Whitebox.invokeMethod(mAlexaMediaManager,
                "updatePlayControllerStates", (Object) null);
        controllers.add(mock(Controller.class));
        Whitebox.invokeMethod(mAlexaMediaManager,
                "updatePlayControllerStates", controllers);
    }

    /**
     * Method to test showIpcInfo_notSource.
     */
    @Test
    public void test_showIpcInfo_notSource() throws Exception {
        when(mAudioModeManager.isAlexaSourceActive()).thenReturn(true);
        Whitebox.invokeMethod(mAlexaMediaManager,
                "showIpcInfo", mock(MediaMetadata.class));
    }

    /**
     * Method to test isAlbumArtExists_metadataNull.
     */
    @Test
    public void test_isAlbumArtExists_metadataNull() throws Exception {
        Whitebox.invokeMethod(mAlexaMediaManager,
                "isAlbumArtExists", (Object) null);
        Whitebox.invokeMethod(mAlexaMediaManager,
                "isAuthStateExists", (Object) null);
    }

    /**
     * Method to test sendCustomAction_metadataNull.
     */
    @Test
    public void test_sendCustomAction_metadataNull() throws Exception {
        Whitebox.invokeMethod(mAlexaMediaManager,
                "sendCustomAction", true, Constants.AlexaCustomAction.SHUFFLE_ACTION);
        Whitebox.invokeMethod(mAlexaMediaManager,
                "sendCustomAction", false, Constants.AlexaCustomAction.SHUFFLE_ACTION);
        Whitebox.setInternalState(mAlexaMediaManager, "mIsServiceInitialized", true);
        mAlexaMediaManager.init(mock(Context.class));
    }

    /**
     * Method used in after call.
     */
    @After
    public void after() {
        mAlexaMediaNotification = null;
        mAlexaMediaManager = null;
        mBrowserCompat = null;
        mMediaControllerCompat = null;
        mTransportControls = null;
        mAlexaVehicleConfigManager = null;
        mIpcServiceManager = null;
    }
}
