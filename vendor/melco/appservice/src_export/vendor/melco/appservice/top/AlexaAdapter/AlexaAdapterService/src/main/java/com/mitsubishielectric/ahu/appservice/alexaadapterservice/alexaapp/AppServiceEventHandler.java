/**
 * @file        AppServiceEventHandler.java
 * Class used to test the alexa app notification events.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.alexaapp;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.os.SharedMemory;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.CarPlayConnectionState;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAppListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ImageType;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterServiceLogId;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;

import java.lang.ref.WeakReference;

/**
 * Class used to test alexa app notification event handler.
 */
public class AppServiceEventHandler extends Handler {

    /**
     * Variable to store week reference of AlexaAppNotification object
     */
    private final WeakReference<AlexaAppNotification> mAlexaAppNotificationWeakReference;

    /**
     * Constructor for the app event handler.
     * @param appManager : app notification manager.
     */
    public AppServiceEventHandler(AlexaAppNotification appManager, Looper looper) {
        super(looper);
        mAlexaAppNotificationWeakReference = new WeakReference<>(appManager);
    }

    /**
     * Method to handle the handler message object.
     * @param msg : message.
     */
    @Override
    public void handleMessage(@NonNull Message msg) {
        super.handleMessage(msg);
        AlexaAppNotification notification = mAlexaAppNotificationWeakReference.get();
        if (notification != null) {
            int broadcastCount = notification.beginBroadcast();
            try {
                for (int i = 0; i < broadcastCount; i++) {
                    IAlexaAppListener alexaAppListener = notification.getBroadcastItem(i);
                    handleMessage(msg, alexaAppListener);
                }
            } catch (RemoteException e) {
                AlexaAdapterLog.getLogInstance()
                        .warn(AlexaAdapterServiceLogId.AAS_EXCEPTION_LOG, "RemoteException: ", e);
            } finally {
                notification.finishBroadcast();
            }
        }
    }

    /**
     * Method to handle the message.
     * @param msg : msg object.
     * @param notification : notification.
     */
    private void handleMessage(@NonNull Message msg,
                               IAlexaAppListener notification) throws RemoteException {
        Bundle bundle = msg.getData();
        int messageType = msg.what;
        switch (messageType) {
            case Constants.AidlAppNotifications.SHARED_MEMORY:
                ImageType type = bundle.getParcelable(Constants.ARGUMENT1);
                SharedMemory memory = bundle.getParcelable(Constants.ARGUMENT2);
                notification.onSharedMemory(type, memory);
                break;
            case Constants.AidlAppNotifications.OPEN_ALEXA_SESSION:
                notification.onOpenAlexaSession();
                break;
            case Constants.AidlAppNotifications.CLOSE_ALEXA_SESSION:
                notification.onCloseAlexaSession();
                break;
            case Constants.AidlAppNotifications.INTERRUPT_ALEXA_SESSION:
                notification.onInterruptAlexaSession();
                break;
            case Constants.AidlAppNotifications.AUDIO_SOURCE_ACTION_CHANGE:
                notification.onAudioSourceActionChange(msg.arg1, msg.arg2);
                break;
            case Constants.AidlAppNotifications.CAR_PLAY_CONNECTION_STATE_CHANGED:
                String deviceId = bundle.getString(Constants.ARGUMENT1);
                CarPlayConnectionState state = bundle.getParcelable(Constants.ARGUMENT2);
                notification.onCarPlayConnectionStateChanged(deviceId, state);
                break;
            case Constants.AidlAppNotifications.PRIMARY_PHONE_CHANGED:
                notification.onPrimaryPhoneChanged((String) msg.obj);
                break;
            case Constants.AidlAppNotifications.AUDIO_BUFFER_READY:
                SharedMemory audioBuffer = (SharedMemory) msg.obj;
                notification.onAudioBufferReady(audioBuffer);
                break;
            default:
                AlexaAdapterLog.log("AppServiceEventHandler",
                        "AppServiceEventHandler handleMessage event not handled" + messageType);
                break;
        }
    }
}
