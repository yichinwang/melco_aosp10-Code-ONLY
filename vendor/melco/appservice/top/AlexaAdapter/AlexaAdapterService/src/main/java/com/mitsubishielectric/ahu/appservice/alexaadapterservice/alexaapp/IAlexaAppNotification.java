/**
 * @file        IAlexaAppNotification.java
 * Class used to send event to AlexaApp.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.alexaapp;

import android.os.SharedMemory;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.CarPlayConnectionState;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ImageType;

/**
 * Class used to send event to AlexaApp.
 */

public interface IAlexaAppNotification {

    /**
     * This interface is called when shared memory to store image data is allocated.
     * @param imageType : Type of image to be stored in shared memory.
     * @param sharedMemory : Instance of shared memory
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
     *
     * @param audioSourceId The ID of the AudioSource that changed state.
     * @param action one of {@link AlexaAdapterManager#ACTION_START},
     *                      {@link AlexaAdapterManager#ACTION_STOP},
     *                      {@link AlexaAdapterManager#ACTION_PAUSE},
     *                      {@link AlexaAdapterManager#ACTION_RESUME},
     *                      {@link AlexaAdapterManager#ACTION_WAIT},
     *                      {@link AlexaAdapterManager#ACTION_DENY}
     */
    void onAudioSourceActionChange(int audioSourceId, int action);

    /**
     * This interface is called when connection-state of CarPlay has changed.
     *
     * @param deviceId the Phone ID of the phone that correspond to this connection-state change.
     * @param connectionState connection-state
     */
    void onCarPlayConnectionStateChanged(String deviceId, CarPlayConnectionState connectionState);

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
    void onPrimaryPhoneChanged(String deviceId);

    /**
     * This interface is called when shared memory to store audio data is allocated.
     * @param audioBuffer Instance of shared memory
     */
    void onAudioBufferReady(SharedMemory audioBuffer);
}
