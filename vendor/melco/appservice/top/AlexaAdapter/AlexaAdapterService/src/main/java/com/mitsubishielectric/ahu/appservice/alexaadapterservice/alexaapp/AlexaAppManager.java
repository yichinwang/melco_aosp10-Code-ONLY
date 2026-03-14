/**
 * @file        AlexaAppManager.java
 * Class used to manages all events from AlexaApp.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.alexaapp;

import android.text.TextUtils;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.CarPlayConnectionState;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAppListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ImageType;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.AlexaAdapterServiceManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterServiceLogId;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AudioBufferManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 *Class used to manages all events from AlexaApp.
 */

public class AlexaAppManager {

    /**
     * Variable to store the instance of alexa app notification.
     */
    private final AlexaAppNotification mAlexaAppNotification =  new AlexaAppNotification();

    /**
     * Variable to store the instance of log utility.
     */
    private final AlexaAdapterLog mLogUtility;

    /**
     * Variable to store the object of primary device id.
     */
    private String mPrimaryDeviceId = null;

    private boolean mIsBufferReady = false;

    /**
     * Variable to store the source action list.
     */
    private final Map<Integer, Integer> mSourceActionMap = new ConcurrentHashMap<>();

    /**
     * Constructor for {@link AlexaAppManager}
     */
    public AlexaAppManager() {
        mLogUtility = AlexaAdapterLog.getLogInstance();
    }

    /**
     * Method to initialize AlexaAppManager class.
     */
    public void init() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_APP_MGR_INIT);
        notifySharedMemory();
        notifyPrimaryDeviceId();
        closeAlexaSession();
    }

    /**
     * Notify shared memory for audio buffer.
     */
    public void notifyAudioBufferSharedMemory() {
        setBufferReady(true);
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_ALEXA_AUDIO_BUFFER_SHARED_MEMORY);
        mAlexaAppNotification.onAudioBufferReady(AlexaAdapterServiceManager.getInstance().getAudioBuffer());
    }

    /**
     * Method to register alexa app listener.
     * @param listener : listener
     */
    public void registerAlexaAppListener(IAlexaAppListener listener) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_APP_MGR_REGISTER_ALEXA_APP_LISTENER);
        int mediaLastAction = AlexaAdapterManager.ACTION_STOP;
        if (mSourceActionMap.containsKey(AlexaAdapterManager.MEDIA)) {
            mediaLastAction = mSourceActionMap.get(AlexaAdapterManager.MEDIA);
        }
        mSourceActionMap.clear();
        mSourceActionMap.put(AlexaAdapterManager.MEDIA, mediaLastAction);
        mAlexaAppNotification.registerAlexaAppListener(listener);
    }

    /**
     * Method to notify shared memory objects to alexa app.
     */
    public void notifySharedMemory() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_APP_MGR_NOTIFY_SHARED_MEMORY);
        mAlexaAppNotification.onSharedMemory(ImageType.COVER_ART,
                AlexaAdapterServiceManager.getInstance().getCoverArt());
        mAlexaAppNotification.onSharedMemory(ImageType.MSP_LOGO_DAY,
                AlexaAdapterServiceManager.getInstance().getMspLogoDay());
        mAlexaAppNotification.onSharedMemory(ImageType.MSP_LOGO_NIGHT,
                AlexaAdapterServiceManager.getInstance().getMspLogoNight());
    }

    /**
     * Interface for a callback that receives actions regarding audio source changes.
     *
     * @param audioSource The ID of the AudioSource that changed state.
     * @param action one of {@link AlexaAdapterManager#ACTION_START},
     *                      {@link AlexaAdapterManager#ACTION_STOP},
     *                      {@link AlexaAdapterManager#ACTION_PAUSE},
     *                      {@link AlexaAdapterManager#ACTION_RESUME},
     *                      {@link AlexaAdapterManager#ACTION_WAIT},
     *                      {@link AlexaAdapterManager#ACTION_DENY}
     */
    public void onAlexaSourceAction(int audioSource, int action) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_APP_MGR_ON_ALEXA_SOURCE_ACTION,
                new Integer[]{audioSource, action});
        if (audioSource == AlexaAdapterManager.MEDIA) {
            sendSourceAction(audioSource, action);
        } else if (audioSource == AlexaAdapterManager.VOICE || audioSource == AlexaAdapterManager.WUW
                || audioSource == AlexaAdapterManager.CALL) {
            if (action == AlexaAdapterManager.ACTION_START
                    || action == AlexaAdapterManager.ACTION_RESUME) {
                AudioBufferManager.getInstance()
                        .startRecording();
            } else if (action == AlexaAdapterManager.ACTION_PAUSE
                    && audioSource != AlexaAdapterManager.WUW) {
                AudioBufferManager.getInstance()
                        .stopRecording();
            } else {
                AlexaAdapterLog.log("AlexaAppManager onAlexaSourceAction for VR",
                        "event not handled for " + audioSource);
            }
            sendSourceAction(audioSource, action);
        } else  {
            sendSourceAction(audioSource, action);
            AlexaAdapterLog.log("AlexaAppManager onAlexaSourceAction",
                    "event not handled");
        }
    }

    /**
     * Method to send the source action request.
     * @param audioSource : audio source.
     * @param action : action.
     */
    public void sendSourceAction(int audioSource, int action) {
        mSourceActionMap.put(audioSource, action);
        mAlexaAppNotification.onAudioSourceActionChange(audioSource, action);
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_APP_MGR_SEND_ALEXA_SOURCE_ACTION,
                new Integer[] {audioSource, action});
    }

    /**
     * This interface is called when requesting Alexa session interrupt.
     */
    public void interruptAlexaSession() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_APP_MGR_INTERRUPT_ALEXA_SESSION);
        mAlexaAppNotification.onInterruptAlexaSession();
    }

    /**
     * This interface is called when requesting Alexa session close.
     */
    public void closeAlexaSession() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_APP_MGR_CLOSE_ALEXA_SESSION);
        mAlexaAppNotification.onCloseAlexaSession();
    }

    /**
     * This interface is called when requesting Alexa session open.
     */
    public void onOpenAlexaSession() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_APP_MGR_OPEN_ALEXA_SESSION);
        mAlexaAppNotification.onOpenAlexaSession();
    }

    /**
     * Method to un-register callback from AlexaAdapter to AlexaApp.
     * @param listener : alexaAdapter event to AlexaApp.
     */
    public void unRegisterAlexaAppListener(IAlexaAppListener listener) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_APP_MGR_UN_REGISTER_ALEXA_APP_LISTENER);
        mAlexaAppNotification.unRegisterAlexaAppListener(listener);
    }

    /**
     * Method to handle primary phone device changed event.
     * @param deviceId : device id.
     */
    public void onPrimaryPhoneChanged(String deviceId) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_APP_MGR_PRIMARY_DEVICE_CHANGED, deviceId);
        if (AlexaAdapterServiceManager.getInstance().isServiceReady()) {
            mAlexaAppNotification.onPrimaryPhoneChanged(deviceId);
        }
        mPrimaryDeviceId = deviceId;
    }

    /**
     * This interface is called when connection-state of CarPlay has changed.
     *
     * @param deviceId the Phone ID of the phone that correspond to this connection-state change.
     * @param connectionState connection-state
     */
    public void onCarPlayConnectionStateChanged(String deviceId, CarPlayConnectionState connectionState) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_APP_MGR_CAR_PLAY_CONNECTION_STATE_CHANGED,
                "deviceId :" + deviceId + " connectionState :" + connectionState);
        mAlexaAppNotification.onCarPlayConnectionStateChanged(deviceId, connectionState);
    }

    /**
     * Method to update the primary device change event.
     */
    public void notifyPrimaryDeviceId() {
        if (!TextUtils.isEmpty(mPrimaryDeviceId)) {
            mAlexaAppNotification.onPrimaryPhoneChanged(mPrimaryDeviceId);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAppManager notifyPrimaryDeviceId mPrimaryDeviceId null");
        }
    }

    /**
     * Method to get previous source action.
     * @param source : source
     * @return action.
     */
    public int getPreviousSourceAction(int source) {
        int action = Constants.INVALID_VALUE;
        if (mSourceActionMap.containsKey(source)) {
            action = mSourceActionMap.get(source);
        }
        mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                "AlexaAppManager getPreviousSourceAction source :" + source + " action :" + action);
        return action;
    }

    /**
     * Method to send the source action request.
     *
     * @param source : source.
     */
    public void resetPreviousSourceValue(int source) {
        mSourceActionMap.remove(source);
    }

    /**
     * Method to handle app manager de initialize sequence.
     */
    public void deInit() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_APP_MGR_DE_INIT);
        mPrimaryDeviceId = null;
    }

    /**
     * Method to get isIsBufferReady .
     */
    public boolean isIsBufferReady() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_BUFFER_READY, mIsBufferReady);
        return mIsBufferReady;
    }

    /**
     * Method to set buffer ready value.
     *
     * @param value : value.
     */
    public void setBufferReady(boolean value) {
        mIsBufferReady = value;
    }

    /**
     * Method to check if alexa app is registered or not.
     * @return true of registered else false.
     */
    public boolean isAlexaAppRegistered() {
        return mAlexaAppNotification.isAlexaAppRegistered();
    }
}