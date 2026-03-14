/**
 * @file        IAlexaAdapterMediaListener.java
 * interface to send data to media application from AlexaAdapter
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadaptermanager;

import android.os.SharedMemory;

import java.util.List;

/**
 * Event Interface definition for AlexaMedia listener.
 */

public interface IAlexaAdapterMediaListener {

    /**
     * Method to thumps down button status.
     * @param state : thumps down state true if enabled.
     */
    void onThumbDownChanged(boolean state);

    /**
     * Method to thumps up button status.
     * @param state : thumps up button state true if enabled.
     */
    void onThumbUpChanged(boolean state);

    /**
     * Method to notify shuffle mode status.
     * @param shuffleMode : shuffle mode status true enabled else false.
     */
    void onShuffleModeChanged(boolean shuffleMode);

    /**
     * Method to notify repeat mode status.
     * @param loopMode : loop status true enabled else false.
     */
    void onLoopModeChanged(boolean loopMode);

    /**
     * Method to notify play state.
     * @param playState : play state .
     * @see AlexaAdapterManager.PlaybackState for the possible playback states.
     */
    void onPlayStateChanged(int playState);

    /**
     * Method to notify authentication status.
     * @param authState : authentication state.
     */
    void onAuthStateChanged(boolean authState);

    /**
     * Method to notify all play control status.
     * @param controllers : list of cover-art.
     */
    void onControllerChanged(List<Controller> controllers);

    /**
     * Method to notify current song progress time.
     * @param time : time.
     */
    void onPlaybackTimeChanged(long time);

    /**
     * Method to notify album art change to media.
     * @param coverArt : cover-art.
     */
    void onAlbumCoverArtChanged(SharedMemory coverArt);

    /**
     * Method to notify music service provider logo change.
     * @param sharedMemoryDay : light theme logo.
     * @param sharedMemoryNight : dark theme logo.
     */
    void onMspLogoChanged(SharedMemory sharedMemoryDay, SharedMemory sharedMemoryNight);

    /**
     * Method to send metadata to media application.
     * @param mediaMetadata : media metadata.
     */
    void onMetadataChanged(MediaMetadata mediaMetadata);
}
