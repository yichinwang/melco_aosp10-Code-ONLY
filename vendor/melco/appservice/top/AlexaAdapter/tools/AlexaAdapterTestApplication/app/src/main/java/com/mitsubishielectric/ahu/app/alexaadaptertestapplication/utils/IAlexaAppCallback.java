/**
 * @file       IAlexaAppCallback.java
 * @brief      Interfaces for AlexaApp callbacks.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils;

import android.os.SharedMemory;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.CarPlayConnectionState;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ImageType;

public interface IAlexaAppCallback {
    /**
     * This interface is called when shared memory to store image data is allocated.
     * @param imageType Type of image to be stored in shared memory.
     * @param sharedMemory Instance of shared memory
     */
    void onSharedMemory(ImageType imageType, SharedMemory sharedMemory);

    /**
     * This interface is called when requesting Alexa session open.
     */
    void onOpenAlexaSession();

    /**
     * This interface is called when requesting Alexa session close.
     */
    void onCloseAlexaSession();

    /**
     * This interface is called when requesting Alexa session interrupt.
     */
    void onInterruptAlexaSession();

    /**
     * Interface for a callback that receives actions regarding audio source changes.
     */
    void onAudioSourceActionChange(int audioSourceId, int action);

    /**
     * This interface is called when connection-state of CarPlay has changed.
     *
     * @param deviceId the Phone ID of the phone that correspond to this connection-state change.
     */
    void onCarPlayConnectionStateChanged(String deviceId, CarPlayConnectionState connectionState);

    /**
     * This interface is called when Primary Phone has been changed.
     * @param deviceId an unique ID which identifies Primary Phone
     */
    void onPrimaryPhoneChanged(String deviceId);

    /**
     * This interface is called when shared memory to store audio data is allocated.
     */
    void onAudioBufferReady(SharedMemory audioBuffer);

    /**
     * This interface used to request auth state.
     */
    void requestAuthState();
}
