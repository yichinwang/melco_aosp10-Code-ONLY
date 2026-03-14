/**
 * @file        AlexaMediaListenerTest.java
 * Class used to test alexa media listener.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadaptermanager;

import static junit.framework.TestCase.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.SharedMemory;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Class used to test alexa media listener.
 */
public class AlexaMediaListenerTest {

    /**
     * Variable to store the mock object List of IAlexaAdapterMediaListener.
     */
    @Mock
    private List<IAlexaAdapterMediaListener> mAlexaAdapterMediaListeners;

    /**
     * Variable to store the mock object Object.
     */
    @Mock
    private Object mAdapterMediaListenerLock;

    /**
     * Variable to store the mock object AlexaMediaListener.
     */
    @InjectMocks
    private AlexaMediaListener mAlexaMediaListener;

    /**
     * Variable to store the mock object of IAlexaAdapterMediaListener.
     */
    @Mock
    private IAlexaAdapterMediaListener mAdapterManagerListener;

    /**
     * Variable to store the mock object of shared memory.
     */
    @Mock
    private SharedMemory mSharedMemory;

    /**
     * Method to test alexa media listener test.
     * @throws NoSuchFieldException : exception.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        ArrayList<IAlexaAdapterMediaListener> listeners = new ArrayList<>();
        listeners.add(mAdapterManagerListener);
        Whitebox.setInternalState(mAlexaMediaListener, "mAlexaAdapterMediaListeners",
                listeners);
    }

    /**
     * Method to test on thumb down changed.
     */
    @Test
    public void test_onThumbDownChanged() {
        mAlexaMediaListener.onThumbDownChanged(true);
        verify(mAdapterManagerListener, atMost(1)).onThumbDownChanged(true);
    }

    /**
     * Method to test on thumb up changed.
     */
    @Test
    public void test_onThumbUpChanged() {
        mAlexaMediaListener.onThumbUpChanged(true);
        verify(mAdapterManagerListener, atMost(1)).onThumbUpChanged(true);
    }

    /**
     * Method to test on shuffle mode changed.
     */
    @Test
    public void test_onShuffleModeChanged() {
        mAlexaMediaListener.onShuffleModeChanged(true);
        verify(mAdapterManagerListener, atMost(1)).onShuffleModeChanged(true);
    }

    /**
     * Method to test on loop mode changed.
     */
    @Test
    public void test_onLoopModeChanged() {
        mAlexaMediaListener.onLoopModeChanged(true);
        verify(mAdapterManagerListener, atMost(1)).onLoopModeChanged(true);
    }

    /**
     * Method to test on play state changed.
     */
    @Test
    public void test_onPlayStateChanged() {
        mAlexaMediaListener.onPlayStateChanged(0);
        verify(mAdapterManagerListener, atMost(1)).onPlayStateChanged(0);
    }

    /**
     * Method to test on auth state changed.
     */
    @Test
    public void test_onAuthStateChanged() {
        mAlexaMediaListener.onAuthStateChanged(true);
        verify(mAdapterManagerListener, atMost(1)).onAuthStateChanged(true);
    }

    /**
     * Method to test on controller changed.
     */
    @Test
    public void test_onControllerChanged_controllerPause() {
        Controller controller = new Controller(ControlType.PLAY_PAUSE, true, true);
        mAlexaMediaListener.onControllerChanged(Collections.singletonList(controller));
        verify(mAdapterManagerListener, atMost(1))
                .onControllerChanged(Collections.singletonList(controller));
    }

    /**
     * Method to test on playback time changed.
     */
    @Test
    public void test_onPlaybackTimeChanged() {
        mAlexaMediaListener.onPlaybackTimeChanged(0L);
        verify(mAdapterManagerListener, atMost(1)).onPlaybackTimeChanged(0L);
    }

    /**
     * Method to test on album cover art changed.
     */
    @Test
    public void test_onAlbumCoverArtChanged() {
        mAlexaMediaListener.onAlbumCoverArtChanged(mSharedMemory);
        verify(mAdapterManagerListener, atMost(1)).onAlbumCoverArtChanged(mSharedMemory);
    }

    /**
     * Method to test on msp logo changed.
     */
    @Test
    public void test_onMspLogoChanged() {
        mAlexaMediaListener.onMspLogoChanged(mSharedMemory, mSharedMemory);
        verify(mAdapterManagerListener, atMost(1)).onMspLogoChanged(mSharedMemory, mSharedMemory);
    }

    /**
     * Method to test on metadata changed.
     */
    @Test
    public void test_onMetadataChanged() {
        MediaMetadata mediaMetadata = mock(MediaMetadata.class);
        mAlexaMediaListener.onMetadataChanged(mediaMetadata);
        verify(mAdapterManagerListener, atMost(1)).onMetadataChanged(mediaMetadata);
    }

    /**
     * Method to test add media listener.
     */
    @Test
    public void test_addMediaListener() {
        setAlexaMediaListener();
        IAlexaAdapterMediaListener listener = mock(IAlexaAdapterMediaListener.class);
        mAlexaMediaListener.addMediaListener(listener);
        verify(mAlexaAdapterMediaListeners, atMost(1)).add(listener);
    }

    /**
     * Method to test add media listener null.
     */
    @Test
    public void test_addMediaListener_listenerNull() {
        setAlexaMediaListener();
        mAlexaMediaListener.addMediaListener(null);
        verify(mAlexaAdapterMediaListeners, never()).add(any());
    }

    /**
     * Method to test remove media listener.
     */
    @Test
    public void test_removeMediaListener() {
        setAlexaMediaListener();
        IAlexaAdapterMediaListener listener = mock(IAlexaAdapterMediaListener.class);
        mAlexaMediaListener.removeMediaListener(listener);
        verify(mAlexaAdapterMediaListeners, atMost(1)).remove(listener);
    }

    /**
     * Method to Test is media list empty.
     */
    @Test
    public void test_isMediaListEmpty() {
        setAlexaMediaListener();
        when(mAlexaAdapterMediaListeners.isEmpty()).thenReturn(true);
        boolean result = mAlexaMediaListener.isMediaListEmpty();
        assertTrue(result);
    }

    private void setAlexaMediaListener() {
        Whitebox.setInternalState(mAlexaMediaListener, "mAlexaAdapterMediaListeners",
                mAlexaAdapterMediaListeners);
    }
}