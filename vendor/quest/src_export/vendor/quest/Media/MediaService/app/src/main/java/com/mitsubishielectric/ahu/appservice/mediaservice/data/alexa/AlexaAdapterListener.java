/**
 * @file        AlexaAdapterListener.java
 * @brief       This class is responsible for starting Alexa Adapter and listening its call backs
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarath C G
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.alexa;

import android.os.SharedMemory;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterMediaListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.MediaMetadata;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief This class is responsible for listening Alexa adapter call backs
 */
public class AlexaAdapterListener implements IAlexaAdapterMediaListener {

    /**
     * Member variable for keeping instance of AlexaManager.
     */
    private AlexaManager mAlexaManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor of AlexaAdapterListener
     * @param alexaManager : AlexaManager instance
     */
    public AlexaAdapterListener(AlexaManager alexaManager) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mAlexaManager = alexaManager;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to thumps down button status.
     * @param state : thumps down state true if enabled.
     */
    @Override
    public void onThumbDownChanged(boolean state) {
        TraceLog.entryLog();
        if (mAlexaManager != null) {
            mAlexaManager.onThumbDownChanged(state);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAdapterListener onThumbDownChanged mAlexaManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to thumps up button status.
     * @param state : thumps up button state true if enabled.
     */
    @Override
    public void onThumbUpChanged(boolean state) {
        TraceLog.entryLog();
        if (mAlexaManager != null) {
            mAlexaManager.onThumbUpChanged(state);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAdapterListener onThumbUpChanged mAlexaManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify shuffle mode status.
     * @param shuffleMode : shuffle mode status true enabled else false.
     */
    @Override
    public void onShuffleModeChanged(boolean shuffleMode) {
        TraceLog.entryLog();
        if (mAlexaManager != null) {
            mAlexaManager.onShuffleModeChanged(shuffleMode);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAdapterListener onShuffleModeChanged mAlexaManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify repeat mode status.
     * @param loopMode : loop status true enabled else false.
     */
    @Override
    public void onLoopModeChanged(boolean loopMode) {
        TraceLog.entryLog();
        if (mAlexaManager != null) {
            mAlexaManager.onLoopModeChanged(loopMode);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAdapterListener onLoopModeChanged mAlexaManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify play state.
     * @param playState : play state .
     */
    @Override
    public void onPlayStateChanged(int playState) {
        TraceLog.entryLog();
        if (mAlexaManager != null) {
            mAlexaManager.onPlayStateChanged(playState);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAdapterListener onPlayStateChanged mAlexaManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify authentication status.
     * @param authState : authentication state.
     */
    @Override
    public void onAuthStateChanged(boolean authState) {
        TraceLog.entryLog();
        if (mAlexaManager != null) {
            mAlexaManager.onAuthStateChanged(authState);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAdapterListener onAuthStateChanged mAlexaManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify all play control status.
     * @param controllers : list of controllers.
     */
    @Override
    public void onControllerChanged(List<Controller> controllers) {
        TraceLog.entryLog();
        if (mAlexaManager != null) {
            mAlexaManager.onControllerChanged(controllers);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAdapterListener onControllerChanged mAlexaManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify current song progress time.
     * @param time : time.
     */
    @Override
    public void onPlaybackTimeChanged(long time) {
        TraceLog.entryLog();
        if (mAlexaManager != null) {
            mAlexaManager.onPlaybackTimeChanged(time);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAdapterListener onPlaybackTimeChanged mAlexaManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify album art change to media.
     * @param coverArt : cover-art.
     */
    @Override
    public void onAlbumCoverArtChanged(SharedMemory coverArt) {
        TraceLog.entryLog();
        if (mAlexaManager != null) {
            mAlexaManager.onAlbumCoverArtChanged(coverArt);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAdapterListener onAlbumCoverArtChanged mAlexaManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify music service provider logo change.
     * @param sharedMemoryDay : light theme logo.
     * @param sharedMemoryNight : dark theme logo.
     */
    @Override
    public void onMspLogoChanged(SharedMemory sharedMemoryDay, SharedMemory sharedMemoryNight) {
        TraceLog.entryLog();
        if (mAlexaManager != null) {
            mAlexaManager.onMspLogoChanged(sharedMemoryDay, sharedMemoryNight);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAdapterListener onMspLogoChanged mAlexaManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send metadata to media application.
     * @param mediaMetadata : media metadata.
     */
    @Override
    public void onMetadataChanged(MediaMetadata mediaMetadata) {
        TraceLog.entryLog();
        if (mAlexaManager != null) {
            mAlexaManager.onMetadataChanged(mediaMetadata);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAdapterListener onMetadataChanged mAlexaManager");
        }
        TraceLog.exitLog();
    }

}
