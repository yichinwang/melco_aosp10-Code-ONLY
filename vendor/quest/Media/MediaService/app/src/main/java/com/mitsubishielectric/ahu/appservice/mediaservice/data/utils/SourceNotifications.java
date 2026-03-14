/**
 * @file        SourceNotifications.java
 * @brief       Class for passing notification to Handler.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceHandler;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class for passing notification to Handler.
 */
public class SourceNotifications implements ISourceNotifications {

    /**
     * Member variable for keeping the instance of Handler.
     */
    private Handler mMediaHandler;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief constructor to get media handler
     */
    public SourceNotifications() {
        MediaServiceManager mediaServiceManager = MediaServiceManager.getMediaServiceManager();
        TraceLog.log(Log.INFO, TAG, "SourceNotifications:mediaServiceManager "
                + mediaServiceManager);
        mMediaHandler = new MediaServiceHandler(mediaServiceManager);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Function to notify play status with HMI apps
     * @param playStatus : play status
     */
    @Override
    public void notifyPlayStatus(int playStatus) {
        mMediaHandler.sendMessage(
                mMediaHandler.obtainMessage(Constants.AIDL_NOTIFY_PLAY_STATUS, playStatus));
    }

    /**
     * @brief Function to notify track change with HMI apps
     * @param trackInfo : track info.
     */
    @Override
    public void notifyTrackChange(TrackInfo trackInfo) {
        TraceLog.log(Log.INFO, TAG, "notifyTrackChange");
        mMediaHandler.removeMessages(Constants.AIDL_NOTIFY_TRACK_CHANGE);
        mMediaHandler.sendMessage(
                mMediaHandler.obtainMessage(Constants.AIDL_NOTIFY_TRACK_CHANGE, trackInfo));
    }

    /**
     * @brief Function to notify device connection with HMI apps
     * @param deviceConnectionInfo : device connection info
     */
    @Override
    public void notifyDeviceConnection(DeviceConnectionInfo deviceConnectionInfo) {
        mMediaHandler.sendMessage(mMediaHandler
                .obtainMessage(Constants.AIDL_NOTIFY_CONNECTION_STATUS, deviceConnectionInfo));
    }

    /**
     * @brief Function to notify shuffle status change with HMI apps
     * @param status : shuffle status
     */
    @Override
    public void notifyShuffleStatus(int status) {
        mMediaHandler.sendMessage(
                mMediaHandler.obtainMessage(Constants.AIDL_NOTIFY_SHUFFLE_STATUS, status));
    }

    /**
     * @brief Function to notify repeat status change with HMI apps
     * @param status : Repeat status
     */
    @Override
    public void notifyRepeatStatus(int status) {
        mMediaHandler.sendMessage(
                mMediaHandler.obtainMessage(Constants.AIDL_NOTIFY_REPEAT_STATUS, status));
    }

    /**
     * @brief Function to notify progress update change with HMI apps
     * @param elapsedTime :   current time
     * @param totalDuration : total song duration
     */
    @Override
    public void notifyProgressUpdate(int elapsedTime, int totalDuration) {
        mMediaHandler.removeMessages(Constants.AIDL_NOTIFY_PROGRESS_UPDATE);
        mMediaHandler.sendMessage(
                mMediaHandler.obtainMessage(Constants.AIDL_NOTIFY_PROGRESS_UPDATE, elapsedTime,
                        totalDuration));
    }

    /**
     * @brief Function to notify track list availability with HMI apps
     * @param status : track list availability status
     */
    @Override
    public void notifyTrackListAvailability(boolean status) {
        TraceLog.log(Log.INFO, TAG, "notifyTrackListAvailability not implemented");
    }

    /**
     * @brief Function to notify error with HMI apps
     * @param errorType : type of the error
     */
    @Override
    public void notifyError(int errorType) {
        //Send clear audio to IPC when playback failed from media source.
        if (errorType != Constants.ErrorStatus.NO_ERROR) {
            MediaIpcSrvManager.getInstance().notifyClearAudio();
        }
        mMediaHandler.sendMessage(
                mMediaHandler.obtainMessage(Constants.AIDL_NOTIFY_ERROR_STATUS, errorType));
    }

    /**
     * @brief Function to notify indexing update with HMI apps
     * @param mediaIndexingStatus : indexing status object
     */
    @Override
    public void notifyIndexingStatus(MediaIndexingStatus mediaIndexingStatus) {
        TraceLog.entryLog();
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(Constants.AIDL_NOTIFY_INDEXING_STATUS,
                mediaIndexingStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify track number with HMI apps
     * @param currentTrack : index of current song
     * @param totalTracks :  total song list size
     */
    @Override
    public void notifyTrackNumber(int currentTrack, int totalTracks) {
        TraceLog.log(Log.INFO, TAG, "notifyTrackNumber not implemented");
    }

    /**
     * @brief Function to notify current source state info with HMI apps.
     * @param sourceStateInfo : current source state info
     */
    @Override
    public void notifySourceStateInfo(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifySourceStateInfo: status "
                + sourceStateInfo.getSourceStatus());
        mMediaHandler.sendMessage(
                mMediaHandler.obtainMessage(Constants.AIDL_NOTIFY_SOURCE_STATE_INFO,
                        sourceStateInfo));
        TraceLog.exitLog();
    }

    /**
     * @brief Function notifies changed favorites to HMI
     * @param favoriteSources : integer array representing favorite sources
     */
    @Override
    public void notifyFavoriteChange(int[] favoriteSources) {
        mMediaHandler.sendMessage(
                mMediaHandler.obtainMessage(Constants.AIDL_NOTIFY_FAVORITE_CHANGE,
                        favoriteSources));
    }

    /**
     * @brief Function notifies HMI that Database writing has failed
     */
    @Override
    public void notifyDbError() {
        mMediaHandler.sendMessage(
                mMediaHandler.obtainMessage(Constants.AIDL_NOTIFY_DB_ERROR));
    }

    /**
     * @brief Function notifies category list items
     * @param browseList : Browse list items
     */
    @Override
    public void notifyCategoryListItems(BrowseList browseList) {
        mMediaHandler.removeMessages(Constants.AIDL_NOTIFY_CATEGORY_LIST_ITEMS);
        mMediaHandler.sendMessage(
                mMediaHandler.obtainMessage(Constants.AIDL_NOTIFY_CATEGORY_LIST_ITEMS, browseList));
    }

    /**
     * @brief Function notifies folder list items
     * @param browseList : Browse list items
     */
    @Override
    public void notifyFolderListItems(BrowseList browseList) {
        mMediaHandler.removeMessages(Constants.AIDL_NOTIFY_FOLDER_LIST_ITEMS);
        mMediaHandler.sendMessage(
                mMediaHandler.obtainMessage(Constants.AIDL_NOTIFY_FOLDER_LIST_ITEMS, browseList));
    }

    /**
     * @brief Function notifies track list items
     * @param browseList : Browse list items
     */
    @Override
    public void notifyCurrentTrackListItems(BrowseList browseList) {
        mMediaHandler.removeMessages(Constants.AIDL_NOTIFY_CURRENT_TRACK_LIST_ITEMS);
        mMediaHandler.sendMessage(
                mMediaHandler.obtainMessage(Constants.AIDL_NOTIFY_CURRENT_TRACK_LIST_ITEMS, browseList));
    }

    /**
     * @brief Function to notify cover art path update
     * @param coverArtPath : coverArt Path
     */
    @Override
    public void notifyArtWorkChange(String coverArtPath) {
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_COVER_ART_PATH, coverArtPath));
    }

    /**
     * @brief Function to notify service ready
     * @param isReady : service ready status
     */
    @Override
    public void notifyServiceReady(boolean isReady) {
        mLogUtility.info(MediaServiceLogIds
                .MEDIA_SRV_MGR_NOTIFY_SERVICE_READY, "notifyServiceReady status : " + isReady);
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_SERVICE_READY, isReady));
    }

    /**
     * @brief Function is invoked when Driver Distraction restriction state changed
     * @param judgementType : judgement Type
     * @param restrictionState : State of Driver Distraction restricted/ non restricted
     *
     */
    @Override
    public void notifyERestrictionStateChanged(int judgementType, int restrictionState) {
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_DD_JUDGEMENT_STATE, judgementType, restrictionState));
    }

    /**
     * @brief Function which will be invoked when there is a account switched
     * @param updateStatus : Variable to indicate the status of update.
     */
    @Override
    public void notifyPersonalAccountChange(int updateStatus) {
        TraceLog.log(Log.INFO, TAG, "SourceNotifications:notifyPersonalAccountChange "
                + updateStatus);
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_PERSONAL_ACCOUNT_CHANGE, updateStatus));
    }

    /**
     * @brief Notify the Category List Size
     * @param listSize : browse list size
     */
    @Override
    public void notifyBrowseCategoryListSize(int listSize) {
        mMediaHandler.removeMessages(Constants.AIDL_NOTIFY_BROWSE_LIST_SIZE);
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_BROWSE_LIST_SIZE, listSize));
    }

    /**
     * @brief Notify mute state
     * @param muteState : mute State
     */
    @Override
    public void notifyMuteState(int muteState) {
        mMediaHandler.removeMessages(Constants.AIDL_NOTIFY_MUTE_STATE);
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_MUTE_STATE, muteState));
    }

    /**
     * @brief Funtion to notify the camera state
     * @param cameraState : camera State
     */
    @Override
    public void notifyCameraStatus(int cameraState) {
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_CAMERA_STATE, cameraState));
    }

    /**
     * @brief Function to notify the volume change state
     * @param volumeGroup : volume group.
     * @param volumeLevel : volume level.
     */
    @Override
    public void notifyVolumeChange(int volumeGroup, int volumeLevel) {
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_VOLUME_CHANGE, volumeGroup, volumeLevel));
    }

    /**
     * @brief Function to notify the projection source activated status
     * @param status : projection source activated status
     */
    @Override
    public void notifyProjectionSourceActivated(boolean status) {
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_PROJECTION_SOURCE_ACTIVE, status));
    }

    /**
     * @brief Function to notify the available character candidates.
     * @param characterCandidates : Available character Candidate String.
     */
    @Override
    public void notifyAvailSearchCandicates(String characterCandidates) {
        mMediaHandler.removeMessages(Constants.NOTIFY_CHARACTER_CANDIDATES);
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.NOTIFY_CHARACTER_CANDIDATES, characterCandidates));
    }

    /**
     * @brief Function to notify Bt Now playing changed.
     */
    @Override
    public void notifyBtNowPlayingChange() {
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_BT_NOW_PLAYING_CHANGE));
    }

    /**
     * @brief Function to notify top activity change
     * @param topActivity : top Activity details.
     */
    @Override
    public void notifyTopActivity(String topActivity) {
        mMediaHandler.removeMessages(Constants.AIDL_NOTIFY_TOP_ACTIVITY);
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_TOP_ACTIVITY, topActivity));
    }

    /**
     * @brief Method to notify that the current play list is changed
     */
    @Override
    public void notifyCurrentPlayListChanged() {
        mMediaHandler.removeMessages(Constants.AIDL_NOTIFY_CURRENT_PLAYLIST_CHANGED);
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_CURRENT_PLAYLIST_CHANGED));
    }

    /**
     * @brief Method to notify shortcut source switch source.
     * @param sourceType : service type.
     */
    @Override
    public void notifyShortcutSourceSwitch(int sourceType) {
        mMediaHandler.removeMessages(Constants.AIDL_NOTIFY_SOURCE_CHANGE_REQUESTED);
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_SOURCE_CHANGE_REQUESTED, sourceType));
    }

    /**
     * @brief Function to notify emergency call status
     * @param emergencyCallStatus : Status of emergecy call
     */
    @Override
    public void notifyEmergencyCallStatus(int emergencyCallStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_NTYFN_NOTIFY_EMERGENCY_CALL_STATUS, emergencyCallStatus);
        TraceLog.log(Log.INFO, TAG, "emergencyCallStatus" + emergencyCallStatus);
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_EMERGENCY_CALL_STATUS, emergencyCallStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify dab presence changed
     * @param dabPresence :dab Presence status
     */
    @Override
    public void notifyDabPresenceChanged(boolean dabPresence) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_NTYFN_NOTIFY_DAB_PRESENCE, dabPresence);
        TraceLog.log(Log.INFO, TAG, "notifyDabPresenceChanged");
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_DAB_PRESENCE_CHANGED, dabPresence));
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify the a2dp status
     * @param connectionStatus : a2dp status.
     * @param source : Source Type.
     */
    @Override
    public void notifyA2dpChange(int connectionStatus, int source) {
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_A2DP_STATUS, connectionStatus, source));
    }

    /**
     * @brief Notify load initial browse screen
     */
    @Override
    public void notifyLoadInitialBrowseScreen() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyBtLoadInitialBrowseScreen");
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_LOAD_INITIAL_BROWSE_SCREEN));
        TraceLog.exitLog();
    }

    /**
     * @brief Notify language change to HMI.
     */
    @Override
    public void notifyLanguageChange() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyLanguageChange");
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_LOCALE_CHANGE));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Alexa authentication state
     * @param mAuthState : Alexa auth state
     */
    @Override
    public void notifyAuthStateChange(boolean mAuthState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyAuthStateChange");
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_AUTH_STATE_CHANGE, mAuthState));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Alexa presence change
     * @param alexaPresence : Alexa Presence status
     */
    @Override
    public void notifyAlexaPresenceChange(int alexaPresence) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyAlexaPresenceChange");
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_ALEXA_PRESENCE_CHANGE, alexaPresence));
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify msp logo path update
     * @param mspLogoPath : Msp Logo Path
     */
    @Override
    public void notifyMspLogoChange(String mspLogoPath) {
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_MSP_LOGO_PATH, mspLogoPath));
    }

    /**
     * @brief Function notifies Alexa controller list
     * @param controllerList : Controller list
     */
    @Override
    public void notifyControllerChanged(ControllerList controllerList) {
        mMediaHandler.removeMessages(Constants.AIDL_NOTIFY_CONTROLLER_CHANGED);
        mMediaHandler.sendMessage(
                mMediaHandler.obtainMessage(Constants.AIDL_NOTIFY_CONTROLLER_CHANGED, controllerList));
    }

    /**
     * @brief Method to notify thumbs down button state.
     * @param thumbDownState : thumbs down state true if enabled.
     */
    @Override
    public void notifyThumbDownState(boolean thumbDownState) {
        mMediaHandler.sendMessage(
                mMediaHandler.obtainMessage(Constants.AIDL_NOTIFY_THUMB_DOWN_STATE, thumbDownState));
    }

    /**
     * @brief Method to notify thumbs up button state.
     * @param thumbUpState : thumbs up state true if enabled.
     */
    @Override
    public void notifyThumbUpState(boolean thumbUpState) {
        mMediaHandler.sendMessage(
                mMediaHandler.obtainMessage(Constants.AIDL_NOTIFY_THUMB_UP_STATE, thumbUpState));
    }

    /**
     * @brief Method to notify configuration change
     */
    @Override
    public void notifyConfigurationChange() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyConfigurationChange");
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_CONFIGURATION_CHANGE));
        TraceLog.exitLog();
    }

    /**
     * @brief Notify to check if MediaHmi is Live
     */
    @Override
    public void isMediaHmiAlive() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "isMediaHmiAlive");
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_MEDIA_HMI_IS_LIVE));
        TraceLog.exitLog();
    }

    /**
     * @brief Notify the KeySense Volume Limit Status.
     * @param volumeLimitStatus : volume Limit Status status.
     * @param volumeLimitLevel : volume Limit level.
     */
    @Override
    public void notifyKeySenseVolumeLimitStatus(int volumeLimitStatus, int volumeLimitLevel) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyKeySenseVolumeLimitStatus");
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_KEY_SENSE_VOLUME_LIMIT, volumeLimitStatus, volumeLimitLevel));
        TraceLog.exitLog();
    }

    /**
     * @brief Notify Notify that the KeySense Entertainment Mute status have changed.
     * @param muteStatus : keysense mute status.
     * @param popupStatus : sbr popup status.
     */
    @Override
    public void notifyKeySenseEntertainmentMuteStatus(int muteStatus, int popupStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyKeySenseEntertainmentMuteStatus");
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.AIDL_NOTIFY_KEY_SENSE_ENTERTAINMENT_MUTE, muteStatus, popupStatus));
        TraceLog.exitLog();
    }
}