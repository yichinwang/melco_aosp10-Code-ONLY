/**
 * @file       SettingsServiceEventListener.java
 * @brief      This file contains the media settings service event listener implementation
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaSettingsListener;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for SettingsServiceEventListener class.
 *          ServiceEventListener contains the implementations for listening the events from settings
 *          Service.
 */
public class SettingsServiceEventListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * Variable to store object of IMediaSettingsListener stub
     */
    private final IMediaSettingsListener mMediaSettingsListener = new IMediaSettingsListener.Stub() {

        /**
         * @brief Service callback method to notify Balance/Fade Status
         * @param balanceFadeValues : Balance/Fade values
         * @throws RemoteException : remote exception
         */
        @Override
        public void notifyBalanceFadeStatus(BalanceFadeValues balanceFadeValues)
                throws RemoteException {
            TraceLog.entryLog();
            Message msg = mServiceEventHandler.obtainMessage(MediaConstants.ServiceEvent
                    .AIDL_NOTIFY_BALANCE_FADE_CHANGE, balanceFadeValues);
            TraceLog.log(Log.INFO, TAG, "BalanceFadeValues :" + balanceFadeValues);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify Equalizer Status
         * @param equalizerValues : Equalizer values
         * @throws RemoteException : remote exception
         */
        @Override
        public void notifyEqualizerStatus(EqualizerValues equalizerValues)
                throws RemoteException {
            TraceLog.entryLog();
            Message msg = mServiceEventHandler.obtainMessage(MediaConstants.ServiceEvent
                    .AIDL_NOTIFY_EQUALIZER_SETTINGS, equalizerValues);
            TraceLog.log(Log.INFO, TAG, "equalizerValues :" + equalizerValues);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify Speed Adjusted Volume Status
         * @param volumeValues : Speed Adjusted Volume values
         * @throws RemoteException : remote exception
         */
        @Override
        public void notifySpeedAdjustedVolStatus(int volumeValues)
                throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "mSpeedAdjustedVolStatus :" + volumeValues);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE,
                    volumeValues);
            mServiceEventHandler.sendMessage(msg);

            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify AUX volume off set Status
         * @param auxVolStatus : AUX volume off set Status
         * @throws RemoteException : remote exception
         */
        @Override
        public void notifyAuxVolOffsetStatus(int auxVolStatus) throws RemoteException {
            TraceLog.entryLog();
            Message msg = mServiceEventHandler.obtainMessage(MediaConstants.ServiceEvent
                    .AIDL_NOTIFY_AUX_VOLUME_SETTINGS, auxVolStatus);
            TraceLog.log(Log.INFO, TAG, "auxVolStatus :" + auxVolStatus);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify Surround Sound values.
         * @param surroundSound : Surround Sound Status
         * @throws RemoteException : remote exception
         */
        @Override
        public void notifySurroundSoundStatus(int surroundSound) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "mSurroundSoundStatus :" + surroundSound);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_SURROUND_SOUND_SETTINGS,
                    surroundSound);
            mServiceEventHandler.sendMessage(msg);

            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify auto play status.
         * @param autoPlayStatus : Auto Play status
         * @throws RemoteException : remote exception
         */
        @Override
        public void notifyAutoPlayStatus(int autoPlayStatus)
                throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "notifyAutoPlayStatus: " + autoPlayStatus);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_PLAY_STATUS,
                    autoPlayStatus);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify radio off with door.
         * @param radioOffDoorStatus : Radio off with door status
         * @throws RemoteException : remote exception
         */
        @Override
        public void notifyRadioOffWithDoorStatus(int radioOffDoorStatus)
                throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG,
                    "notifyRadioOffWithDoorStatus: " + radioOffDoorStatus);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS,
                    radioOffDoorStatus);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify auto on radio status.
         * @param radioStatus : Auto on radio status
         * @throws RemoteException : remote exception
         */
        @Override
        public void notifyAutoOnRadioStatus(int radioStatus) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "notifyAutoOnRadioStatus: " + radioStatus);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_RADIO_STATUS,
                    radioStatus);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify loudness status.
         * @param loudnessStatus : loudness status
         * @throws RemoteException : remote exception

         */
        @Override
        public void notifyLoudnessStatus(int loudnessStatus) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "notifyLoudnessStatus: " + loudnessStatus);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_LOUDNESS_STATUS,
                    loudnessStatus);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify volume adjustment status.
         * @param volumeGroup : volume Group
         * @param volumeLevel : volume level
         * @throws RemoteException : remote exception

         */
        @Override
        public void notifyVolumeAdjustment(int volumeGroup, int volumeLevel) throws RemoteException {
            TraceLog.entryLog();
            //Do nothing
            TraceLog.exitLog();
        }

        /**
         * @brief Function to notify all volume level
         * @param volumeData : volume data
         * @throws RemoteException : Handles remote exception
         */
        @Override
        public void notifyAllVolumeLevel(VolumeData volumeData) throws RemoteException {
            TraceLog.entryLog();
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_ALL_VOLUME_LEVEL, volumeData);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Function to notify surround sound vailablity
         * @param isEnabled : integer surround sound is enabled or not.
         * @throws RemoteException : Handles remote exception
         */
        @Override
        public void onSurroundSoundAvailabilityChange(boolean isEnabled) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG,
                    "AIDL_NOTIFY_SURROUND_SOUND_STATUS_CHANGED surround status :"
                            + isEnabled);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_SURROUND_SOUND_STATUS_CHANGED, isEnabled);
            if (ServiceInterfaceManager.getInstance().getMediaHmiData().isServiceReady()) {
                mServiceEventHandler.sendMessage(msg);
            } else {
                TraceLog.log(Log.INFO, TAG,
                        "onSurroundSoundAvailabilityChange service not ready");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to notify source change.
         * @param sourceType : new source.
         */
        @Override
        public void notifySourceChange(int sourceType) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_SOURCE_CHANGE sourceType :" + sourceType);
            //Do nothing
            TraceLog.exitLog();
        }
    };

    /**
     * Variable to store object of ServiceEventHandler
     */
    private ServiceEventHandler mServiceEventHandler;

    /**
     * @brief ServiceEventListener constructor
     * @param serviceEventHandler : object of ServiceEventHandler
     */
    SettingsServiceEventListener(ServiceEventHandler serviceEventHandler) {
        mServiceEventHandler = serviceEventHandler;
    }

    /**
     * @brief Function to get the listener object
     * @return IMediaSettingsListenerListener : media settings service listener
     */
    IMediaSettingsListener getMediaSettingsListener() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaSettingsListener;
    }
}
