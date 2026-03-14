/**
 * @file        AlexaAppListener.java.java
 * Class used to send data to handle alexa app.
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
 * Class used to send data to handle alexa app.
 */

class AlexaAppListener extends IAlexaAppListener.Stub {

    /**
     * AlexaAdapter event listeners.
     */
    @NonNull
    private final List<IAlexaAdapterManagerListener> mAlexaAdapterAppListeners = new CopyOnWriteArrayList<>();

    /**
     * Variable to store the alexa app notification listener.
     */
    private final Object mAdapterAppListenerLock;

    /**
     * Constructor for alexa  app listener.
     */
    public AlexaAppListener(Object adapterAppListenerLock) {
        mAdapterAppListenerLock = adapterAppListenerLock;
    }

    /**
     * This interface is called when shared memory to store image data is allocated.
     * @param imageType Type of image to be stored in shared memory.
     * @param sharedMemory Instance of shared memory
     */
    @Override
    public void onSharedMemory(ImageType imageType, SharedMemory sharedMemory) {
        synchronized (mAdapterAppListenerLock) {
            for (IAlexaAdapterManagerListener adapterManagerListener : mAlexaAdapterAppListeners) {
                adapterManagerListener.onSharedMemory(imageType, sharedMemory);
            }
        }
    }

    /**
     * This interface is called when requesting Alexa session open.
     */
    @Override
    public void onOpenAlexaSession() {
        synchronized (mAdapterAppListenerLock) {
            for (IAlexaAdapterManagerListener listener : mAlexaAdapterAppListeners) {
                listener.onOpenAlexaSession();
            }
        }
    }

    /**
     * This interface is called when requesting Alexa session close.
     */
    @Override
    public void onCloseAlexaSession() {
        synchronized (mAdapterAppListenerLock) {
            for (IAlexaAdapterManagerListener listener : mAlexaAdapterAppListeners) {
                listener.onCloseAlexaSession();
            }
        }
    }

    /**
     * This interface is called when requesting Alexa session interrupt.
     */
    @Override
    public void onInterruptAlexaSession() {
        synchronized (mAdapterAppListenerLock) {
            for (IAlexaAdapterManagerListener listener : mAlexaAdapterAppListeners) {
                listener.onInterruptAlexaSession();
            }
        }
    }

    /**
     * Interface for a callback that receives actions regarding audio source changes.
     *
     * @param audioSourceId The ID of the AudioSource that changed state.
     * @param action one of {@link AlexaAdapterManager#ACTION_START},
     *                      {@link AlexaAdapterManager#ACTION_STOP},
     *                      {@link AlexaAdapterManager#ACTION_PAUSE},
     *                      {@link AlexaAdapterManager#ACTION_RESUME},
     *                      {@link AlexaAdapterManager#ACTION_WAIT},
     *                      {@link AlexaAdapterManager#ACTION_DENY}
     */
    @Override
    public void onAudioSourceActionChange(int audioSourceId, int action) {
        synchronized (mAdapterAppListenerLock) {
            for (IAlexaAdapterManagerListener listener : mAlexaAdapterAppListeners) {
                listener.onAudioSourceActionChange(audioSourceId, action);
            }
        }
    }

    /**
     * This interface is called when connection-state of CarPlay has changed.
     *
     * @param deviceId the Phone ID of the phone that correspond to this connection-state change.
     * @param connectionState connection-state
     */
    @Override
    public void onCarPlayConnectionStateChanged(String deviceId,
                                                CarPlayConnectionState connectionState) {
        synchronized (mAdapterAppListenerLock) {
            for (IAlexaAdapterManagerListener listener : mAlexaAdapterAppListeners) {
                listener.onCarPlayConnectionStateChanged(deviceId, connectionState);
            }
        }
    }

    /**
     * This interface is called when Primary Phone has been changed.
     * This interface is called if:
     * <ol>
     *     <li>The first phone is connected.</li>
     *     <li>While two phones are connected,
     *     the user switched Primary Phone is switched from one phone to another.</li>
     *     <li>While two phones are connected,
     *     the Primary phone is disconnected. (In this case Primary Phone is automatically switched)</li>
     *     <li>While two phones are connected,
     *     incoming call is received on the non-Primary Phone.
     *     (In this case Primary Phone is automatically switched)</li>
     * </ol>
     * @param deviceId an unique ID which identifies Primary Phone
     */
    @Override
    public void onPrimaryPhoneChanged(String deviceId) {
        synchronized (mAdapterAppListenerLock) {
            for (IAlexaAdapterManagerListener listener : mAlexaAdapterAppListeners) {
                listener.onPrimaryPhoneChanged(deviceId);
            }
        }
    }

    /**
     * This interface is called when shared memory to store audio data is allocated.
     * @param audioBuffer Instance of shared memory
     */
    @Override
    public void onAudioBufferReady(SharedMemory audioBuffer) {
        synchronized (mAdapterAppListenerLock) {
            for (IAlexaAdapterManagerListener listener : mAlexaAdapterAppListeners) {
                listener.onAudioBufferReady(audioBuffer);
            }
        }
    }

    /**
     * Method used to add new alexa app listener.
     * @param listener : listener object.
     */
    public void addAdapterListener(IAlexaAdapterManagerListener listener) {
        synchronized (mAlexaAdapterAppListeners) {
            if (listener != null) {
                mAlexaAdapterAppListeners.add(listener);
            }
        }
    }

    /**
     * Method used to remove alexa app listener.
     * @param listener : listener object.
     */
    public void removeAdapterListener(IAlexaAdapterManagerListener listener) {
        synchronized (mAlexaAdapterAppListeners) {
            mAlexaAdapterAppListeners.remove(listener);
        }
    }

    /**
     * Method to check if app item list is empty or not.
     * @return true of app list is empty or not.
     */
    public boolean isAppListEmpty() {
        return mAlexaAdapterAppListeners.isEmpty();
    }
}
