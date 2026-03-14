/**
 * @file        AlexaAppNotification.java
 * Class used to send event to AlexaApp.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.alexaapp;

import android.os.Bundle;
import android.os.HandlerThread;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.SharedMemory;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.CarPlayConnectionState;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAppListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ImageType;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;

/**
 * Class used to send event to AlexaApp multiple listeners.
 */

public class AlexaAppNotification implements IAlexaAppNotification {

    /**
     * Variable to store the list of alexa app listeners.
     */
    private final RemoteCallbackList<IAlexaAppListener> mAlexaAppListeners = new RemoteCallbackList<>();

    /**
     * Variable to store the object of app service event listener.
     */
    private final AppServiceEventHandler mHandler;

    /**
     * Constructor
     */
    public AlexaAppNotification() {
        HandlerThread thread = new HandlerThread(AlexaAppNotification.class.getName());
        thread.start();
        mHandler = new AppServiceEventHandler(this, thread.getLooper());
    }

    /**
     * Method to register alexa app listener.
     * @param listener : listener
     */
    public void registerAlexaAppListener(IAlexaAppListener listener) {
        mAlexaAppListeners.register(listener);
    }

    /**
     * Method to un-register alexa app listener.
     * @param listener : listener
     */
    public void unRegisterAlexaAppListener(IAlexaAppListener listener) {
        mAlexaAppListeners.unregister(listener);
    }

    /**
     * Method to begin the broadcast for alexa app listener.
     * @return remote callback list.
     */
    public int beginBroadcast() {
        return mAlexaAppListeners.beginBroadcast();
    }

    /**
     * Method to finish broadcast the alexa app listener.
     */
    public void finishBroadcast() {
        mAlexaAppListeners.finishBroadcast();
    }

    /**
     * Method to get the broadcast item the alexa app listener.
     * @return : broadcast item.
     */
    public IAlexaAppListener getBroadcastItem(int item) {
        return mAlexaAppListeners.getBroadcastItem(item);
    }

    /**
     * This interface is called when shared memory to store image data is allocated.
     * @param imageType : Type of image to be stored in shared memory.
     * @param sharedMemory : Instance of shared memory
     */
    @Override
    public void onSharedMemory(ImageType imageType, SharedMemory sharedMemory) {
        Message message = mHandler.obtainMessage(Constants.AidlAppNotifications.SHARED_MEMORY);
        Bundle bundle = new Bundle();
        bundle.putParcelable(Constants.ARGUMENT1, imageType);
        bundle.putParcelable(Constants.ARGUMENT2, sharedMemory);
        message.setData(bundle);
        mHandler.sendMessage(message);
    }

    /**
     * This interface is called when requesting Alexa session open.
     */
    @Override
    public void onOpenAlexaSession() {
        Message message = mHandler.obtainMessage(Constants.AidlAppNotifications.OPEN_ALEXA_SESSION);
        mHandler.sendMessage(message);
    }

    /**
     * This interface is called when requesting Alexa session close.
     */
    @Override
    public void onCloseAlexaSession() {
        Message message = mHandler.obtainMessage(Constants.AidlAppNotifications.CLOSE_ALEXA_SESSION);
        mHandler.sendMessage(message);
    }

    /**
     * This interface is called when requesting Alexa session interrupt.
     */
    @Override
    public void onInterruptAlexaSession() {
        Message message = mHandler.obtainMessage(Constants.AidlAppNotifications.INTERRUPT_ALEXA_SESSION);
        mHandler.sendMessage(message);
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
        Message message = mHandler.obtainMessage(Constants.AidlAppNotifications.AUDIO_SOURCE_ACTION_CHANGE,
                audioSourceId, action);
        mHandler.sendMessage(message);
    }

    /**
     * This interface is called when connection-state of CarPlay has changed.
     *
     * @param deviceId the Phone ID of the phone that correspond to this connection-state change.
     * @param connectionState connection-state
     */
    @Override
    public void onCarPlayConnectionStateChanged(String deviceId, CarPlayConnectionState connectionState) {
        Message message = mHandler.obtainMessage(Constants.AidlAppNotifications.CAR_PLAY_CONNECTION_STATE_CHANGED);
        Bundle bundle = new Bundle();
        bundle.putString(Constants.ARGUMENT1, deviceId);
        bundle.putParcelable(Constants.ARGUMENT2, connectionState);
        message.setData(bundle);
        mHandler.sendMessage(message);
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
        Message message = mHandler.obtainMessage(Constants.AidlAppNotifications.PRIMARY_PHONE_CHANGED,
                deviceId);
        mHandler.sendMessage(message);
    }

    /**
     * This interface is called when shared memory to store audio data is allocated.
     * @param audioBuffer Instance of shared memory
     */
    @Override
    public void onAudioBufferReady(SharedMemory audioBuffer) {
        Message msg = mHandler.obtainMessage(Constants.AidlAppNotifications.AUDIO_BUFFER_READY,
                audioBuffer);
        mHandler.sendMessage(msg);
    }

    /**
     * Method to check if alexa app is registered or not.
     * @return true of registered else false.
     */
    public boolean isAlexaAppRegistered() {
        int broadcastCount = beginBroadcast();
        finishBroadcast();
        return broadcastCount != 0;
    }
}
