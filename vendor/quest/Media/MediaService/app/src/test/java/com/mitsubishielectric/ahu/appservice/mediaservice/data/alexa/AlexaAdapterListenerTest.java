/**
 * @file       AlexaAdapterListenerTest.java
 * @brief      This file contains implementation of AlexaAdapterListenerTest class
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Sarath C G
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.alexa;

import android.os.SharedMemory;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ImageType;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.MediaMetadata;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @brief This class contains Test cases for all methods of AlexaManager class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class AlexaAdapterListenerTest {

    /**
     * Member variable for keeping the instance of AlexaManager.
     */
    @Mock
    private AlexaManager mAlexaManager;

    /**
     * Member variable for keeping the instance of AlexaAdapterListener.
     */
    private AlexaAdapterListener mAlexaAdapterListener;

    /**
     * Member variable for keeping the instance of AlexaAdapterListener.
     */
    private AlexaAdapterListener mAlexaAdapterListenerManagerNull;

    /**
     * @brief Method to initialise all object
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        mAlexaAdapterListener = new AlexaAdapterListener(mAlexaManager);
        mAlexaAdapterListenerManagerNull = new AlexaAdapterListener(null);
    }

    /**
     * @brief Method to test onThumbDownChanged with true
     */
    @Test
    public void test_onThumbDownChanged_true() {
        mAlexaAdapterListener.onThumbDownChanged(true);
        verify(mAlexaManager).onThumbDownChanged(true);
        mAlexaAdapterListenerManagerNull.onThumbDownChanged(true);
    }

    /**
     * @brief Method to test onThumbDownChanged with false
     */
    @Test
    public void test_onThumbDownChanged_false() {
        mAlexaAdapterListener.onThumbDownChanged(false);
        verify(mAlexaManager).onThumbDownChanged(false);
        mAlexaAdapterListenerManagerNull.onThumbDownChanged(true);
    }

    /**
     * @brief Method to test onThumbUpChanged with true
     */
    @Test
    public void test_onThumbUpChanged_true() {
        mAlexaAdapterListener.onThumbUpChanged(true);
        verify(mAlexaManager).onThumbUpChanged(true);
        mAlexaAdapterListenerManagerNull.onThumbUpChanged(true);
    }

    /**
     * @brief Method to test onThumbUpChanged with false
     */
    @Test
    public void test_onThumbUpChanged_false() {
        mAlexaAdapterListener.onThumbUpChanged(false);
        verify(mAlexaManager).onThumbUpChanged(false);
        mAlexaAdapterListenerManagerNull.onThumbUpChanged(true);
    }

    /**
     * @brief Method for testing onShuffleModeChanged method.
     */
    @Test
    public void test_onShuffleModeChanged() {
        mAlexaAdapterListener.onShuffleModeChanged(true);
        verify(mAlexaManager).onShuffleModeChanged(true);
        mAlexaAdapterListenerManagerNull.onShuffleModeChanged(true);
    }

    /**
     * @brief Method for testing onLoopModeChanged method.
     */
    @Test
    public void test_onLoopModeChanged() {
        mAlexaAdapterListener.onLoopModeChanged(true);
        verify(mAlexaManager).onLoopModeChanged(true);
        mAlexaAdapterListenerManagerNull.onLoopModeChanged(true);
    }

    /**
     * @brief Method for testing onPlayStateChanged method.
     */
    @Test
    public void test_onPlayStateChanged() {
        mAlexaAdapterListener.onPlayStateChanged(AlexaAdapterManager.STATE_PLAYING);
        verify(mAlexaManager).onPlayStateChanged(AlexaAdapterManager.STATE_PLAYING);
        mAlexaAdapterListenerManagerNull.onPlayStateChanged(AlexaAdapterManager.STATE_PLAYING);
    }

    /**
     * @brief Method to test onAuthStateChanged with true
     */
    @Test
    public void test_onAuthStateChanged() {
        mAlexaAdapterListener.onAuthStateChanged(true);
        verify(mAlexaManager).onAuthStateChanged(true);
        mAlexaAdapterListenerManagerNull.onAuthStateChanged(true);
    }

    /**
     * @brief Method to test onAuthStateChanged with false
     */
    @Test
    public void test_onAuthStateChanged_false() {
        mAlexaAdapterListener.onAuthStateChanged(false);
        verify(mAlexaManager).onAuthStateChanged(false);
        mAlexaAdapterListenerManagerNull.onAuthStateChanged(false);
    }

    /**
     * @brief Method for testing onPlaybackTimeChanged method.
     */
    @Test
    public void test_onPlaybackTimeChanged() {
        mAlexaAdapterListener.onPlaybackTimeChanged(0);
        verify(mAlexaManager).onPlaybackTimeChanged(0);
        mAlexaAdapterListenerManagerNull.onPlaybackTimeChanged(0);
    }

    /**
     * @brief Method for testing onAlbumCoverArtChanged method.
     */
    @Test
    public void test_onAlbumCoverArtChanged() {
        SharedMemory coverArt = mock(SharedMemory.class);
        mAlexaAdapterListener.onAlbumCoverArtChanged(coverArt);
        verify(mAlexaManager).onAlbumCoverArtChanged(any());
        mAlexaAdapterListenerManagerNull.onAlbumCoverArtChanged(coverArt);
    }

    /**
     * @brief Method for testing onMspLogoChanged method.
     */
    @Test
    public void test_onMspLogoChanged() {
        SharedMemory sharedMemoryDay = mock(SharedMemory.class);
        SharedMemory sharedMemoryNight = mock(SharedMemory.class);
        mAlexaAdapterListener.onMspLogoChanged(sharedMemoryDay, sharedMemoryNight);
        verify(mAlexaManager).onMspLogoChanged(any(), any());
        mAlexaAdapterListenerManagerNull.onMspLogoChanged(sharedMemoryDay, sharedMemoryNight);
    }

    /**
     * @brief Method for testing onMetadataChanged method.
     */
    @Test
    public void test_onMetadataChanged() {
        MediaMetadata mediaMetadata = mock(MediaMetadata.class);
        mAlexaAdapterListener.onMetadataChanged(mediaMetadata);
        verify(mAlexaManager).onMetadataChanged(any());
        mAlexaAdapterListenerManagerNull.onMetadataChanged(mediaMetadata);
    }

    /**
     * @brief Method for testing onControllerChanged method.
     */
    @Test
    public void test_onControllerChanged() {
        ArrayList<Controller> controllers = new ArrayList<>();
        mAlexaAdapterListener.onControllerChanged(controllers);
        verify(mAlexaManager).onControllerChanged(any());
        mAlexaAdapterListenerManagerNull.onControllerChanged(controllers);
    }
}