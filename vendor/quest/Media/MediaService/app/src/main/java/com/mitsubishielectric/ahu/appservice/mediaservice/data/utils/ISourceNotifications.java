/**
 * @file        ISourceNotifications.java
 * @brief       Interface for passing notification to Media Service Manager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;

/**
 * @brief Interface for passing notification to Media Service Manager class.
 */
public interface ISourceNotifications {

    /**
     * @brief Function to notify play status with HMI apps
     * @param playStatus : play status
     */
    void notifyPlayStatus(int playStatus);

    /**
     * @brief Function to notify track change with HMI apps
     * @param trackInfo : track info
     */
    void notifyTrackChange(TrackInfo trackInfo);

    /**
     * @brief Function to notify device connection with HMI apps
     * @param deviceConnectInfo : device connection info
     */
    void notifyDeviceConnection(DeviceConnectionInfo deviceConnectInfo);

    /**
     * @brief Function to notify shuffle status change with HMI apps
     * @param status : shuffle status
     */
    void notifyShuffleStatus(int status);

    /**
     * @brief Function to notify repeat status change with HMI apps
     * @param status : repeat status
     */
    void notifyRepeatStatus(int status);

    /**
     * @brief Function to notify progress update change with HMI apps
     *
     * @param elapsedTime :   current time
     * @param totalDuration : total song duration
     */
    void notifyProgressUpdate(int elapsedTime, int totalDuration);

    /**
     * @brief Function to notify track list availability with HMI apps
     * @param status : track list availability status
     */
    void notifyTrackListAvailability(boolean status);

    /**
     * @brief Function to notify error with HMI apps
     * @param errorType : type of the error
     */
    void notifyError(int errorType);

    /**
     * @brief Function to notify indexing update with HMI apps
     * @param mediaIndexingStatus : indexing status
     */
    void notifyIndexingStatus(MediaIndexingStatus mediaIndexingStatus);

    /**
     * @brief Function to notify track number with HMI apps
     * @param currentTrack : index of current song
     * @param totalTracks :  total song list size
     */
    void notifyTrackNumber(int currentTrack, int totalTracks);

    /**
     * @brief Function to notify current source state info
     * @param  sourceStateInfo : Current source state info
     */
    void notifySourceStateInfo(SourceStateInfo sourceStateInfo);

    /**
     * @brief Function notifies changed favorites to HMI
     * @param favoriteSources : integer array representing favorite sources
     */
    void notifyFavoriteChange(int[] favoriteSources);

    /**
     * @brief Function notifies HMI that Database writing has failed
     */
    void notifyDbError();

    /**
     * @brief Function notifies category lists items
     * @param browseList : Browse list items
     */
    void notifyCategoryListItems(BrowseList browseList);

    /**
     * @brief Function notifies folder list items
     * @param browseList : Browse list items
     */
    void notifyFolderListItems(BrowseList browseList);

    /**
     * @brief Function notifies track list items
     * @param browseList : Browse list items
     */
    void notifyCurrentTrackListItems(BrowseList browseList);

    /**
     * @brief Function to notify cover art path update with HMI apps
     * @param coverArtPath : coverArt Path
     */
    void notifyArtWorkChange(String coverArtPath);

    /**
     * @brief Function to notify service ready
     * @param isReady : service ready status
     */
    void notifyServiceReady(boolean isReady);

    /**
     * @brief Function is invoked when Driver Distraction restriction state changed
     * @param judgementType : judgement Type
     * @param restrictionState : State of Driver Distraction restricted/ non restricted
     *
     */
    void notifyERestrictionStateChanged(int judgementType, int restrictionState);

    /**
     * @brief Function which will be invoked when there is a account switch
     * @param updateStatus : Variable to indicate the status of update.
     */
    void notifyPersonalAccountChange(int updateStatus);

    /**
     * @brief Notify the Category List Size
     * @param listSize : browse list size
     */
    void notifyBrowseCategoryListSize(int listSize);

    /**
     * @brief Notify mute state
     * @param muteState : mute State
     */
    void notifyMuteState(int muteState);

    /**
     * @brief Funtion to notify the camera state
     * @param cameraState : camera State
     */
    void notifyCameraStatus(int cameraState);

    /**
     * @brief Function to notify the volume change state
     * @param volumeGroup : volume group.
     * @param volumeLevel : volume level setting value.
     */
    void notifyVolumeChange(int volumeGroup, int volumeLevel);

    /**
     * @brief Function to notify the projection source activated status
     * @param status : projection source activated status
     */
    void notifyProjectionSourceActivated(boolean status);

    /**
     * @brief Function to notify the available character candidates.
     * @param characterCandidates : Available character Candidate String.
     */
    void notifyAvailSearchCandicates(String characterCandidates);

    /**
     * @brief Function to notify bt now playing changed
     */
    void notifyBtNowPlayingChange();

    /**
     * @brief Function to notify top activity change
     * @param topActivity : top Activity details.
     */
    void notifyTopActivity(String topActivity);

    /**
     * @brief Notify that the current play list have changed
     */
    void notifyCurrentPlayListChanged();

    /**
     * @brief Method to notify shortcut source switch source.
     * @param sourceType : service type.
     */
    void notifyShortcutSourceSwitch(int sourceType);

    /**
     * @brief Function to notify emergency call status
     * @param emergencyCallStatus : Status of emergecy call
     */
    void notifyEmergencyCallStatus(int emergencyCallStatus);

    /**
     * @brief Function to notify dab presence changed
     * @param dabPresence : Status of dab presence
     */
    void notifyDabPresenceChanged(boolean dabPresence);

    /**
     * @brief Function to notify the a2dp status
     * @param connectionStatus : a2dp status.
     * @param source : Source Type.
     */
    void notifyA2dpChange(int connectionStatus, int source);

    /**
     * @brief Notify load initial browse screen
     */
    void notifyLoadInitialBrowseScreen();

    /**
     * @brief Notify to check if MediaHmi is Live
     */
    void isMediaHmiAlive();

    /**
     * @brief Notify the KeySense Volume Limit Status.
     * @param volumeLimitStatus : volume Limit Status status.
     * @param volumeLimitLevel : volume Limit level.
     */
    void notifyKeySenseVolumeLimitStatus(int volumeLimitStatus, int volumeLimitLevel);

    /**
     * @brief Notify that the KeySense Entertainment Mute status have changed.
     * @param muteStatus : keysense mute status.
     * @param popupStatus : sbr popup status.
     */
    void notifyKeySenseEntertainmentMuteStatus(int muteStatus, int popupStatus);

    /**
     * Notify language change to HMI.
     */
    void notifyLanguageChange();

    /**
     * @brief Notify that the Alexa authentication state have changed.
     * @param mAuthState : Alexa authState
     */
    void notifyAuthStateChange(boolean mAuthState);

    /**
     * @brief Function to notify Alexa presence change
     * @param alexaPresence : Alexa Presence status
     */
    void notifyAlexaPresenceChange(int alexaPresence);

    /**
     * @brief Function to notify cover art path update with HMI apps
     * @param mspLogoPath : mspLogo Path
     */
    void notifyMspLogoChange(String mspLogoPath);

    /**
     * @brief Function notifies Alexa controller list
     * @param controllerList : Controller list
     */
    void notifyControllerChanged(ControllerList controllerList);

    /**
     * @brief Method to notify thumbs down button state.
     * @param thumbDownState : thumbs down state true if enabled.
     */
    void notifyThumbDownState(boolean thumbDownState);

    /**
     * @brief Method notify to thumbs up button state.
     * @param thumbUpState : thumbs up state true if enabled.
     */
    void notifyThumbUpState(boolean thumbUpState);

    /**
     * @brief Method to notify configuration change
     */
    void notifyConfigurationChange();
}