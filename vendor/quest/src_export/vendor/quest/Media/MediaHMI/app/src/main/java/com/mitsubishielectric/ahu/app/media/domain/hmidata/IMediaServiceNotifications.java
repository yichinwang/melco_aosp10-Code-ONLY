/**
 * @file        IMediaServiceNotifications.java
 * @brief       Interface for defining notification to HMI from Media Service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaProgress;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.ProjectionDeviceInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief  Interface for defining notification to HMI from Media Service.
 */
public interface IMediaServiceNotifications {

    /**
     * string variable to store media hmi tag name.
     */
    String TAG = MediaConstants.TAG;

    /**
     * @brief Default function to notify sourceState change.
     * @param sourceStateInfo : Source state info.
     */
    default void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify playStatus
     * @param playStatus : Play status.
     */
    default void onNotifyPlayStatus(int playStatus) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify thumb up change
     * @param thumbUpState : thumb up status.
     */
    default void onNotifyThumbUpChanged(boolean thumbUpState) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify thumb down change
     * @param thumbDownState : thumb down status
     */
    default void onNotifyThumbDownChanged(boolean thumbDownState) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify controller change
     * @param controllerList : controller List.
     */
    default void onNotifyControllerChanged(ControllerList controllerList) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify track change.
     * @param trackInfo : Track info
     */
    default void onNotifyTrackChange(TrackInfo trackInfo) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify progress update
     * @param mediaProgress : Media progress data.
     */
    default void onNotifyProgressUpdate(MediaProgress mediaProgress) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify device connection.
     * @param deviceConnectInfo : Device connection info.
     */
    default void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectInfo) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify shuffle status
     * @param shuffleStatus : Shuffle status
     */
    default void onNotifyShuffleStatus(int shuffleStatus) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify repeat status
     * @param repeatStatus : Repeat status
     */
    default void onNotifyRepeatStatus(int repeatStatus) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify Error.
     * @param errorType : Type of error.
     */
    default void onNotifyFileError(int errorType) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }


    /**
     * @brief Default function to notify favorite change.
     * @param favoriteList : Favorite bar list
     */
    default void onNotifyFavoriteChange(int[] favoriteList) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify indexing status.
     * @param indexingStatus : Indexing status
     */
    default void onNotifyIndexingStatus(MediaIndexingStatus indexingStatus) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify equalizer status
     * @param equalizerVal : Equalizer details
     */
    default void onNotifyEqualizerStatus(EqualizerValues equalizerVal) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify Aux Volume Offset.
     * @param auxVolOffset : Aux Volume Offset
     */
    default void onNotifyAuxVolumeOffsetStatus(int auxVolOffset) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify balance fade change.
     * @param balanceFadeValue : Balance fade value
     */
    default void onNotifyBalanceFadeChange(BalanceFadeValues balanceFadeValue) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify speed adjusted volume change
     * @param status : Speed adjusted volume
     */
    default void onNotifySpeedAdjustedVolumeChange(int status) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify surround sound change
     * @param status : surround sound details.
     */
    default void onNotifySurroundSoundChange(int status) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify auto radio status change
     * @param status : auto radio status.
     */
    default void onNotifyAutoRadioStatus(int status) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify radio off with door status change
     * @param status : radio off with door status.
     */
    default void onNotifyRadioOffWithDoorStatus(int status) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Method for notify source change from auto play status
     * @param autoPlayStatus : auto play status
     */
    default void onNotifyAutoPlayStatus(int autoPlayStatus) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Method handles the browse list items notification
     * @param browseItems : Browse items list.
     */
    default void onNotifyCategoryListItems(BrowseList browseItems) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Method handles the cover art notification
     * @param coverArtPath : cover art path.
     */
    default void onNotifyCoverArtPath(String coverArtPath) {
        TraceLog.log(Log.INFO, TAG, "onNotifyCoverArtPath method invoked");
    }

    /**
     * @brief Method handles the msp logo notification
     * @param mspLogoPath : msp logo path.
     */
    default void onNotifyMspLogoPath(String mspLogoPath) {
        TraceLog.log(Log.INFO, TAG, "onNotifyMspLogoPath method invoked");
    }

    /**
     * @brief Method handles the current track list notification
     * @param list : Current track list
     */
    default void onNotifyCurrentTrackListItems(BrowseList list) {
        TraceLog.log(Log.INFO, TAG, "onNotifyTrackListItems method invoked");
    }

    /**
     * @brief Method handles the bt now playing change
     */
    default void onNotifyBtNowPlayingChange() {
        TraceLog.log(Log.INFO, TAG, "onNotifyBtNowPlayingChange method invoked");
    }

    /**
     * @brief Driver Distraction restriction state changed
     * @param judgementType : judgement Type
     * @param restrictionState : State of Driver Distraction restricted/ non restricted
     */
    default void onNotifyDdStateChanged(int judgementType, int restrictionState) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Driver Distraction restriction state changed
     * @param muteStatus : mte status
     */
    default void onNotifyKeySenseMuteChanged(int muteStatus) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief keysense volume limit changes
     * @param volumeLimitStatus : limit status
     * @param volumeLevel : volume level
     */
    default void onNotifyKeySenseVolumeLimitChanged(int volumeLimitStatus, int volumeLevel) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Personal Account data updated
     * @param updateStatus : update status
     */
    default void onNotifyPersonalAccountUpdated(int updateStatus) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify Device Connection Status state changed
     * @param deviceConnectionInfo : DeviceConnectionInfo Type
     */
    default void onNotifyDeviceConnectionChange(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Function to notify projection device
     * @param projectionDevice : Device projection
     */
    default void onNotifyProjectionDevices(ProjectionDeviceInfo projectionDevice) {
        TraceLog.log(Log.DEBUG, TAG, "onNotifyProjectionDevices");
    }

    /**
     * @brief Function to notify projection play status
     * @param projectionPlayStatus : projection play status
     */
    default void onNotifyProjectionPlayStatus(boolean projectionPlayStatus) {
        TraceLog.log(Log.DEBUG, TAG, "onNotifyProjectionPlayStatus");
    }

    /**
     * @brief Method handles the MTP browse category list size notification
     * @param listSize : MTP browse category list size
     */
    default void onNotifyMtpBrowseListSize(int listSize) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Funtion to notify the camera state
     * @param cameraState : camera State
     */
    default void onNotifyCameraStatus(int cameraState) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Function to notify the projection source activated status
     * @param activeStatus : projection source activated status
     */
    default void notifyProjectionSourceActiveStatus(boolean activeStatus) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Function to notify the available character candidates.
     * @param characterCandidates : Available character Candidate String.
     */
    default void onNotifyMtpAvailableCharacterCandidates(String characterCandidates) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : seek status success or cancelled.
     * @param stationInfo : object of StationInfo.
     */
    default void onSeekComplete(int result, StationInfo stationInfo) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify Loudness status.
     * @param loudness : Loudness status
     */
    default void onNotifyLoudnessStatus(int loudness) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify volume change status.
     * @param volumeData : volume data
     */
    default void notifyAllVolumeLevel(VolumeData volumeData) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Default function to notify top activity status.
     * @param topActivity : top Activity
     */
    default void notifyTopActivityChange(String topActivity) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }

    /**
     * @brief Function to notify emergency call status
     * @param emergencyCallStatus : Status of emergecy call
     */
    default void notifyEmergencyCallStatus(int emergencyCallStatus) {
        TraceLog.log(Log.INFO, TAG, "notifyEmergencyCallStatus: Default method invoked");
    }

    /**
     * @brief Function to notify dab presence changed
     */
    default void notifyDabPresenceChanged() {
        TraceLog.log(Log.INFO, TAG, "notifyDabPresenceChanged: Default method invoked");
    }

    /**
     * @brief Function to notify alexa presence changed
     */
    default void onNotifyAlexaPresenceChange(int alexaPresence) {
        TraceLog.log(Log.INFO, TAG, "notifyAlexaPresenceChanged: Default method invoked");
    }

    /**
     * Notify load initial browse screen
     */
    default void notifyLoadInitialBrowseScreen() {
        TraceLog.log(Log.INFO, TAG, "default:notifyLoadInitialBrowseScreen");
    }
}