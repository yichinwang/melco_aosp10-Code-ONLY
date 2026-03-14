/**
 * @file        MediaSettingsHandler.java
 * @brief       Handler class for passing AIDL broadcast settings notification.
 *              This will avoid concurrent notification.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.settings;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief Handler class for passing AIDL broadcast settings notification.
 *        This will avoid concurrent notification.
 */
public class MediaSettingsHandler extends Handler {

    /**
     * Member variable for keeping week reference of MediaSettingsManager;
     */
    private WeakReference<MediaSettingsManager> mMediaSettingsInstance;

    /**
     * @brief Constructor for initialization.
     */
    MediaSettingsHandler(MediaSettingsManager settingsManager) {
        mMediaSettingsInstance = new WeakReference<>(settingsManager);
    }

    /**
     * @brief Function to be called on handle message
     * @param message :  Message message
     */
    @Override
    public void handleMessage(Message message) {
        TraceLog.entryLog();
        MediaSettingsManager mediaSettingsManager = mMediaSettingsInstance.get();
        if (mediaSettingsManager != null) {
            int broadcastCount = mediaSettingsManager.beginBroadcast();
            /**
             * This for loop iterates through number of application bind to service
             */
            for (int i = 0; i < broadcastCount; i++) {
                try {
                    switch (message.what) {
                        case Constants.SettingsAidlTags.AUTO_PLAY_STATUS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:auto play status " + message.obj);
                            mediaSettingsManager.getCallbackList().getBroadcastItem(
                                    i).notifyAutoPlayStatus(
                                    (int) message.obj);
                            break;
                        case Constants.SettingsAidlTags.AUTO_ON_RADIO_STATUS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:auto on radio values " + message.obj);
                            mediaSettingsManager.getCallbackList().getBroadcastItem(
                                    i).notifyAutoOnRadioStatus(
                                    (int) message.obj);
                            break;
                        case Constants.SettingsAidlTags.RADIO_OFF_DOOR_STATUS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:radio off door values " + message.obj);
                            mediaSettingsManager.getCallbackList().getBroadcastItem(
                                    i).notifyRadioOffWithDoorStatus(
                                    (int) message.obj);
                            break;
                        case Constants.SettingsAidlTags.BALANCE_FADE_DATA:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:balance fade values " + message.obj);
                            mediaSettingsManager.getCallbackList().getBroadcastItem(
                                    i).notifyBalanceFadeStatus(
                                    (BalanceFadeValues) message.obj);
                            break;
                        case Constants.SettingsAidlTags.SURROUND_SOUND_STATUS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:surround sound values " + message.obj);
                            mediaSettingsManager.getCallbackList().getBroadcastItem(
                                    i).notifySurroundSoundStatus(
                                    (int) message.obj);
                            break;
                        case Constants.SettingsAidlTags.SPEED_ADJUSTED_VOL_STATUS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:speed adjusted volume values "
                                            + message.obj);
                            mediaSettingsManager.getCallbackList().getBroadcastItem(
                                    i).notifySpeedAdjustedVolStatus(
                                    (int) message.obj);
                            break;
                        case Constants.SettingsAidlTags.EQUALIZER_STATUS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:equalizer values " + message.obj);
                            mediaSettingsManager.getCallbackList().getBroadcastItem(
                                    i).notifyEqualizerStatus((EqualizerValues) message.obj);
                            break;
                        case Constants.SettingsAidlTags.AUX_VOLUME_OFFSET_STATUS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:aux volume " + message.obj);
                            mediaSettingsManager.getCallbackList().getBroadcastItem(
                                    i).notifyAuxVolOffsetStatus((int) message.obj);
                            break;
                        case Constants.SettingsAidlTags.LOUDNESS_SETTINGS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:loudness settings " + message.obj);
                            mediaSettingsManager.getCallbackList().getBroadcastItem(
                                    i).notifyLoudnessStatus((int) message.obj);
                            break;
                        case Constants.SettingsAidlTags.VOLUME_ADJUSTMENT_SETTINGS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:volume adj settings1 " + message.arg1);
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:volume adj settings2 " + message.arg2);
                            mediaSettingsManager.getCallbackList().getBroadcastItem(
                                    i).notifyVolumeAdjustment(message.arg1, message.arg2);
                            break;
                        case Constants.SettingsAidlTags.ALL_VOLUME_LEVEL:
                            VolumeData volumeData = (VolumeData) message.obj;
                            TraceLog.log(Log.INFO, TAG, "handleMessage: AIDL_NOTIFY_ALL_VOLUME_LEVEL "
                                    + volumeData);
                            mediaSettingsManager.getCallbackList().getBroadcastItem(
                                    i).notifyAllVolumeLevel(volumeData);
                            break;
                        case Constants.SettingsAidlTags.SURROUND_SOUND_AVAILABILITY_CHANGE:
                            boolean isEnabled = (boolean) message.obj;
                            TraceLog.log(Log.INFO, TAG, "handleMessage: SURROUND_SOUND_AVAILABILITY_CHANGE "
                                    + isEnabled);
                            mediaSettingsManager.getCallbackList().getBroadcastItem(
                                    i).onSurroundSoundAvailabilityChange(isEnabled);
                            break;
                        case Constants.SettingsAidlTags.SOURCE_CHANGE:
                            int sourceType = (int) message.obj;
                            TraceLog.log(Log.INFO, TAG, "handleMessage SOURCE_CHANGE: " + sourceType);
                            mediaSettingsManager.getCallbackList().getBroadcastItem(
                                    i).notifySourceChange(sourceType);
                            break;
                        default:
                            break;
                    }
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("RemoteException: ", e);
                } catch (IllegalStateException e) {
                    TraceLog.exceptionLog("IllegalStateException: ", e);
                }
            }
            mediaSettingsManager.finishBroadcast();
        }
        TraceLog.exitLog();
    }
}
