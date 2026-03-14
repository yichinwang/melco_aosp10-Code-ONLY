/**
 * @file       IAlexaMediaCallback.java
 * @brief      Interfaces for Media callbacks.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils;

import android.os.SharedMemory;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.MediaMetadata;

import java.util.List;

public interface IAlexaMediaCallback {
    /*
     * Method to thumps down button status.
     * @param thumps down : thumps down state true if enabled.
     */
    void onThumbDownChanged(boolean state);

    /*
     * Method to thumps up button status.
     * @param thumps up : thumps up button state true if enabled.
     */
    void onThumbUpChanged(boolean state);

    /*
     * Method to notifiy shuffle mode status.
     * @param shuffleMode: shuffle mode status true enabled else false.
     */
    void onShuffleModeChanged(boolean shuffleMode);

    /*
     * Method to notifiy repeat mode status.
     * @param loopMode: loop status true enabled else false.
     */
    void onLoopModeChanged(boolean loopMode);

    /*
     * Method to notifiy play state.
     * @param playState: play state .
     */
    void onPlayStateChanged(int playState);

    /*
     * Method to notifiy authentication status.
     * @param authState: authentication state.
     */
    void onAuthStateChanged(boolean authState);

    /*
     * Method to notifiy all play control status.
     * @param controllers: list of cover-art.
     */
    void onControllerChanged(List<Controller> controllers);

    /*
     * Method to notifiy current song progress time.
     * @param coverArt: cover-art.
     */
    void onPlaybackTimeChanged(long time);

    /*
     * Method to notifiy album art change to media.
     * @param coverArt: cover-art.
     */
    void onAlbumCoverArtChanged(SharedMemory coverArt);

    /*
     * Method to notifiy music service provider logo change.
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
