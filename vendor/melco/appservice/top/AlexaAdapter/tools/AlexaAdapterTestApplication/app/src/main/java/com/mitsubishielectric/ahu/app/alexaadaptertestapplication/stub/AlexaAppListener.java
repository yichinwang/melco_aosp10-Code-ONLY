/**
 * @file       AlexaAppListener.java
 * @brief      AlexaAppListener will handle callbacks methods from AlexaAdapter as similar to AlexaApp.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.stub;

import android.os.SharedMemory;

import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.IAlexaAppCallback;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.CarPlayConnectionState;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterManagerListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ImageType;

public class AlexaAppListener implements IAlexaAdapterManagerListener {
    private static final String TAG = AlexaAppListener.class.getSimpleName();
    private IAlexaAppCallback mAlexaAppCallbacks = null;

    /**
     * @brief Method to register callback objects to notify changes.
     * @param alexaAppCallback : Object of IAlexaAppCallback.
     */
    public void register(IAlexaAppCallback alexaAppCallback) {
        mAlexaAppCallbacks = alexaAppCallback;
    }

    /**
     * @brief This method is called when shared memory to store image data is allocated.
     * @param imageType Type of image to be stored in shared memory.
     * @param sharedMemory Instance of shared memory.
     */
    @Override
    public void onSharedMemory(ImageType imageType, SharedMemory sharedMemory) {
        if (mAlexaAppCallbacks != null) {
            mAlexaAppCallbacks.onSharedMemory(imageType, sharedMemory);
        }
    }

    /**
     * @brief This method is called when requesting Alexa session open.
     */
    @Override
    public void onOpenAlexaSession() {
        if (mAlexaAppCallbacks != null) {
            mAlexaAppCallbacks.onOpenAlexaSession();
        }
    }

    /**
     * @brief This method is called when requesting Alexa session close.
     */
    @Override
    public void onCloseAlexaSession() {
        if (mAlexaAppCallbacks != null) {
            mAlexaAppCallbacks.onCloseAlexaSession();
        }
    }

    /**
     * @brief This method is called when requesting Alexa session interrupt.
     */
    @Override
    public void onInterruptAlexaSession() {
        if (mAlexaAppCallbacks != null) {
            mAlexaAppCallbacks.onInterruptAlexaSession();
        }
    }

    /**
     * @brief Method for a callback that receives actions regarding audio source changes.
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
        if (mAlexaAppCallbacks != null) {
            mAlexaAppCallbacks.onAudioSourceActionChange(audioSourceId, action);
        }
    }

    /**
     * @brief This method is called when connection-state of CarPlay has changed.
     * @param deviceId the Phone ID of the phone that correspond to this connection-state change.
     * @param connectionState connection-state.
     */
    @Override
    public void onCarPlayConnectionStateChanged(String deviceId, CarPlayConnectionState connectionState) {
        if (mAlexaAppCallbacks != null) {
            mAlexaAppCallbacks.onCarPlayConnectionStateChanged(deviceId, connectionState);
        }
    }

    /**
     * @brief This method is called when Primary Phone has been changed.
     * @param deviceId : A unique ID which identifies Primary Phone.
     */
    @Override
    public void onPrimaryPhoneChanged(String deviceId) {
        if (mAlexaAppCallbacks != null) {
            mAlexaAppCallbacks.onPrimaryPhoneChanged(deviceId);
        }
    }

    /**
     * @brief This method is called when shared memory to store audio data is allocated.
     * @param audioBuffer : Instance of shared memory.
     */
    @Override
    public void onAudioBufferReady(SharedMemory audioBuffer) {
        if (mAlexaAppCallbacks != null) {
            mAlexaAppCallbacks.onAudioBufferReady(audioBuffer);
        }
    }

}
