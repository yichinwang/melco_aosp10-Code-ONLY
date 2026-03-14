/**
 * @file        AlexaMediaListener.java.java
 * Class used to send data to media application.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadaptermanager;

import android.os.SharedMemory;
import androidx.annotation.NonNull;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Class used to send data to media application.
 */
public class AlexaMediaListener extends IAlexaMediaListener.Stub {

    /**
     * Instance of AlexaAdapter media listeners.
     */
    @NonNull
    private final List<IAlexaAdapterMediaListener> mAlexaAdapterMediaListeners = new CopyOnWriteArrayList<>();

    /**
     * Variable to store the alexa media notification listener.
     */
    private final Object mAdapterMediaListenerLock;

    /**
     * Constructor for alexa  media listener.
     */
    public AlexaMediaListener(Object adapterMediaListenerLock) {
        mAdapterMediaListenerLock = adapterMediaListenerLock;
    }

    /**
     * Method to thumps down button status.
     * @param state : thumps down state true if enabled.
     */
    @Override
    public void onThumbDownChanged(boolean state) {
        synchronized (mAdapterMediaListenerLock) {
            for (IAlexaAdapterMediaListener listener :mAlexaAdapterMediaListeners) {
                listener.onThumbDownChanged(state);
            }
        }
    }

    /**
     * Method to thumps up button status.
     * @param state : thumps up button state true if enabled.
     */
    @Override
    public void onThumbUpChanged(boolean state) {
        synchronized (mAdapterMediaListenerLock) {
            for (IAlexaAdapterMediaListener listener :mAlexaAdapterMediaListeners) {
                listener.onThumbUpChanged(state);
            }
        }
    }

    /**
     * Method to notify shuffle mode status.
     * @param shuffleMode : shuffle mode status true enabled else false.
     */
    @Override
    public void onShuffleModeChanged(boolean shuffleMode) {
        synchronized (mAdapterMediaListenerLock) {
            for (IAlexaAdapterMediaListener listener :mAlexaAdapterMediaListeners) {
                listener.onShuffleModeChanged(shuffleMode);
            }
        }
    }

    /**
     * Method to notify repeat mode status.
     * @param loopMode : loop status true enabled else false.
     */
    @Override
    public void onLoopModeChanged(boolean loopMode) {
        synchronized (mAdapterMediaListenerLock) {
            for (IAlexaAdapterMediaListener listener :mAlexaAdapterMediaListeners) {
                listener.onLoopModeChanged(loopMode);
            }
        }
    }

    /**
     * Method to notify play state.
     * @param playState : play state .
     */
    @Override
    public void onPlayStateChanged(int playState) {
        synchronized (mAdapterMediaListenerLock) {
            for (IAlexaAdapterMediaListener listener :mAlexaAdapterMediaListeners) {
                listener.onPlayStateChanged(playState);
            }
        }
    }

    /**
     * Method to notify authentication status.
     * @param authState : authentication state.
     */
    @Override
    public void onAuthStateChanged(boolean authState) {
        synchronized (mAdapterMediaListenerLock) {
            for (IAlexaAdapterMediaListener listener :mAlexaAdapterMediaListeners) {
                listener.onAuthStateChanged(authState);
            }
        }
    }

    /**
     * Method to notify all play control status.
     * @param controllers : list of cover-art.
     */
    @Override
    public void onControllerChanged(List<Controller> controllers) {
        synchronized (mAdapterMediaListenerLock) {
            for (IAlexaAdapterMediaListener listener :mAlexaAdapterMediaListeners) {
                listener.onControllerChanged(controllers);
            }
        }
    }

    /**
     * Method to notify current song progress time.
     * @param time : time.
     */
    @Override
    public void onPlaybackTimeChanged(long time) {
        synchronized (mAdapterMediaListenerLock) {
            for (IAlexaAdapterMediaListener listener :mAlexaAdapterMediaListeners) {
                listener.onPlaybackTimeChanged(time);
            }
        }
    }

    /**
     * Method to notify album art change to media.
     * @param coverArt : cover-art.
     */
    @Override
    public void onAlbumCoverArtChanged(SharedMemory coverArt) {
        synchronized (mAdapterMediaListenerLock) {
            for (IAlexaAdapterMediaListener listener :mAlexaAdapterMediaListeners) {
                listener.onAlbumCoverArtChanged(coverArt);
            }
        }
    }

    /**
     * Method to notify music service provider logo change.
     * @param sharedMemoryDay : light theme logo.
     * @param sharedMemoryNight : dark theme logo.
     */
    @Override
    public void onMspLogoChanged(SharedMemory sharedMemoryDay,
                                 SharedMemory sharedMemoryNight) {
        synchronized (mAdapterMediaListenerLock) {
            for (IAlexaAdapterMediaListener listener : mAlexaAdapterMediaListeners) {
                listener.onMspLogoChanged(sharedMemoryDay, sharedMemoryNight);
            }
        }
    }

    /**
     * Method to send metadata to media application.
     * @param mediaMetadata : media metadata.
     */
    @Override
    public void onMetadataChanged(MediaMetadata mediaMetadata) {
        synchronized (mAdapterMediaListenerLock) {
            for (IAlexaAdapterMediaListener listener : mAlexaAdapterMediaListeners) {
                listener.onMetadataChanged(mediaMetadata);
            }
        }
    }

    /**
     * Method used to add new media listener.
     * @param listener : listener object.
     */
    public void addMediaListener(IAlexaAdapterMediaListener listener) {
        synchronized (mAlexaAdapterMediaListeners) {
            if (listener != null) {
                mAlexaAdapterMediaListeners.add(listener);
            }
        }
    }

    /**
     * Method used to remove media listener.
     * @param listener : listener object.
     */
    public void removeMediaListener(IAlexaAdapterMediaListener listener) {
        synchronized (mAlexaAdapterMediaListeners) {
            mAlexaAdapterMediaListeners.remove(listener);
        }
    }

    /**
     * Method to check if media item list is empty or not.
     * @return true of media list is empty or not.
     */
    public boolean isMediaListEmpty() {
        return mAlexaAdapterMediaListeners.isEmpty();
    }
}
