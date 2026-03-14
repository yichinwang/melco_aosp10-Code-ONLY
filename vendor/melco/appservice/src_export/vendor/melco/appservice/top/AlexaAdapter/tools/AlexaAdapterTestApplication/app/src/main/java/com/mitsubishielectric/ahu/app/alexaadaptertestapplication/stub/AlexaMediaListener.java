/**
 * @file       AlexaMediaListener.java
 * @brief      AlexaMediaListener will handle callbacks methods from AlexaAdapter as similar to MediaService.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.stub;

import android.os.SharedMemory;

import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.IAlexaMediaCallback;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterMediaListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.MediaMetadata;

import java.util.List;

public class AlexaMediaListener implements IAlexaAdapterMediaListener {
    private static final String TAG = AlexaMediaListener.class.getSimpleName();
    private IAlexaMediaCallback mAlexaMediaCallbacks = null;

    /**
     * @brief Method to register IAlexaMediaCallback to notify callbacks received from AlexaAdapter.
     * @param alexaMediaCallback : Object of IAlexaMediaCallback.
     */
    public void register(IAlexaMediaCallback alexaMediaCallback) {
        mAlexaMediaCallbacks = alexaMediaCallback;
    }

    /**
     * @brief Method to send metadata to media application.
     * @param mediaMetadata : media metadata.
     */
    @Override
    public void onMetadataChanged(MediaMetadata mediaMetadata) {
        if (mAlexaMediaCallbacks != null) {
            mAlexaMediaCallbacks.onMetadataChanged(mediaMetadata);
        }
    }

    /**
     * @brief Method receive thumps down button status.
     * @param state : thumps down state true if enabled.
     */
    @Override
    public void onThumbDownChanged(boolean state) {
        if (mAlexaMediaCallbacks != null) {
            mAlexaMediaCallbacks.onThumbDownChanged(state);
        }
    }

    /**
     * @brief Method receive thumps up button status.
     * @param state : thumps up button state true if enabled.
     */
    @Override
    public void onThumbUpChanged(boolean state) {
        if (mAlexaMediaCallbacks != null) {
            mAlexaMediaCallbacks.onThumbUpChanged(state);
        }
    }

    /**
     * @brief Method to notify shuffle mode status.
     * @param shuffleMode : shuffle mode status true enabled else false.
     */
    @Override
    public void onShuffleModeChanged(boolean shuffleMode) {
        if (mAlexaMediaCallbacks != null) {
            mAlexaMediaCallbacks.onShuffleModeChanged(shuffleMode);
        }
    }

    /**
     * @brief Method to notify repeat mode status.
     * @param loopMode : loop status true enabled else false.
     */
    @Override
    public void onLoopModeChanged(boolean loopMode) {
        if (mAlexaMediaCallbacks != null) {
            mAlexaMediaCallbacks.onLoopModeChanged(loopMode);
        }
    }

    /**
     * @brief Method to notify play state.
     * @param playState : play state .
     */
    @Override
    public void onPlayStateChanged(int playState) {
        if (mAlexaMediaCallbacks != null) {
            mAlexaMediaCallbacks.onPlayStateChanged(playState);
        }
    }

    /**
     * @brief Method to notify authentication status.
     * @param authState : authentication state.
     */
    @Override
    public void onAuthStateChanged(boolean authState) {
        //AlexaAdapterLog.log(TAG, "#onAuthStateChanged()" + authState);
        if (mAlexaMediaCallbacks != null) {
            mAlexaMediaCallbacks.onAuthStateChanged(authState);
        }
    }

    /**
     * @brief Method to notify all play control status.
     * @param controllers : list of Controller.
     */
    @Override
    public void onControllerChanged(List<Controller> controllers) {
        if (mAlexaMediaCallbacks != null) {
            mAlexaMediaCallbacks.onControllerChanged(controllers);
        }
    }

    /**
     * @brief Method to notify current song progress time.
     * @param time : time.
     */
    @Override
    public void onPlaybackTimeChanged(long time) {
        if (mAlexaMediaCallbacks != null) {
            mAlexaMediaCallbacks.onPlaybackTimeChanged(time);
        }
    }

    /**
     * @brief Method to notify album art change to media.
     * @param coverArt : cover-art.
     */
    @Override
    public void onAlbumCoverArtChanged(SharedMemory coverArt) {
        if (mAlexaMediaCallbacks != null) {
            mAlexaMediaCallbacks.onAlbumCoverArtChanged(coverArt);
        }
    }

    /**
     * @brief Method to notify music service provider logo change.
     * @param sharedMemoryDay : light theme logo.
     * @param sharedMemoryNight : dark theme logo.
     */
    @Override
    public void onMspLogoChanged(SharedMemory sharedMemoryDay, SharedMemory sharedMemoryNight) {
        if (mAlexaMediaCallbacks != null) {
            mAlexaMediaCallbacks.onMspLogoChanged(sharedMemoryDay, sharedMemoryNight);
        }
    }
}
