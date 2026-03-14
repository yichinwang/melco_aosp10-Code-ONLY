/**
 * @file IMediaServiceRequests.java
 * @brief Interface for defining HMI requests to Media Service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.media;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Interface for defining HMI requests to Media Service.
 */
public interface IMediaServiceRequests {
    /**
     * string variable to store media hmi tag name.
     */
    String TAG = MediaConstants.TAG;

    /**
     * @brief Default method to get current source from service
     * @return SourceStateInfo : Source state details
     */
    default SourceStateInfo getCurrentSourceState() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .getCurrentSourceState();
    }

    /**
     * @brief Default method to get connection status from service
     * @param source : Source type
     * @return int : Connection status
     */
    default int getConnectionStatus(int source) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .getConnectionStatus(source);
    }

    /**
     * @brief Default method to get play status from service
     * @return int : Play status.
     */
    default int getCurrentPlayStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .getCurrentPlayStatus();
    }

    /**
     * @brief Default method to get shuffle status from service
     * @return int : Shuffle status.
     */
    default int getShuffleStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .getShuffleStatus();
    }

    /**
     * @brief Default method to get repeat status from service
     * @return int : Repeat status
     */
    default int getRepeatStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .getRepeatStatus();
    }

    /**
     * @brief Default method to request source switch
     * @param sourceType : Source type
     */
    default void switchSource(int sourceType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .switchSource(sourceType);
        TraceLog.exitLog();
    }

    /**
     * @brief Default method to request play
     */
    default void play() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .play();
        TraceLog.exitLog();
    }

    /**
     * @breif Method to request play with touch action.
     * @param pressAction : touch action.
     */
    default void playPressAction(int pressAction) {
        TraceLog.entryLog();
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .playPressAction(pressAction);
        TraceLog.exitLog();
    }

    /**
     * @brief Default method to request pause
     */
    default void pause() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .pause();
        TraceLog.exitLog();
    }

    /**
     * @breif Method to request pause with touch action.
     * @param pressAction : touch action.
     */
    default void pausePressAction(int pressAction) {
        TraceLog.entryLog();
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .pausePressAction(pressAction);
        TraceLog.exitLog();
    }

    /**
     * @brief Default method to request skip
     * @param direction : skip direction
     * @param skipCount : skip count
     */
    default void skip(int direction, int skipCount) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .skip(direction, skipCount);
        TraceLog.exitLog();
    }

    /**
     * @brief Default method to request forwardRewindSkip
     * @param direction : skip direction
     */
    default void forwardRewindSkip(int direction) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "forwardRewindSkip invoked");
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .forwardRewindSkip(direction);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request next/fastforward with press status
     * @param pressAction : touch action
     */
    default void nextPressAction(int pressAction) {
        TraceLog.entryLog();
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .nextPressAction(pressAction);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request previous/fastrewind with press status
     * @param pressAction : touch action
     */
    default void previousPressAction(int pressAction) {
        TraceLog.entryLog();
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .previousPressAction(pressAction);
        TraceLog.exitLog();
    }

    /**
     * @brief Default method to request seek to a position
     * @param seekTime : seek time
     */
    default void jumpToPosition(int seekTime) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .jumpToPosition(seekTime);
        TraceLog.exitLog();
    }

    /**
     * @brief Default method to set shuffle status
     * @param shuffleStatus : shuffle status
     */
    default void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .setShuffleStatus(shuffleStatus);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set shuffle status with touch action.
     * @param shuffleStatus : shuffle status.
     * @param pressAction : touch action.
     */
    default void setShuffleStatusPressAction(int shuffleStatus, int pressAction) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .setShuffleStatusPressAction(shuffleStatus, pressAction);
        TraceLog.exitLog();
    }

    /**
     * @brief Default method to set repeat status
     * @param repeatStatus : repeat status
     */
    default void setRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .setRepeatStatus(repeatStatus);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set repeat status with touch action.
     * @param repeatStatus : repeat status.
     * @param pressAction : touch action.
     */
    default void setRepeatStatusPressAction(int repeatStatus, int pressAction) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .setRepeatStatusPressAction(repeatStatus, pressAction);
        TraceLog.exitLog();
    }

    /**
     * @brief Default method to get the Album art path.
     * @return String : Current album art path
     */
    default String getCurrentAlbumArtPath() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .getCurrentAlbumArt();
    }

    /**
     * @brief Default method to get the Msp Logo path.
     * @return String : Current Msp Logo path
     */
    default String getCurrentMspLogoPath() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .getCurrentMspLogo();
    }

    /**
     * @brief Default method to get track info from service
     * @return TrackInfo : Track info
     */
    default TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .getCurrentTrackInfo();
    }

    /**
     * @brief Default method to get error status from service
     * @return int : errorStatus
     */
    default int getErrorStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .getErrorStatus();
    }

    /**
     * @brief Default method to get the source order.
     * @return int[] :Source order from the service
     */
    default int[] getSourceOrder() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .getSourceItems();
    }

    /**
     * @brief Default method to set the source order.
     * @param sourceOrder : Source order.
     */
    default void updateSourceOrder(int[] sourceOrder) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .setSourceItems(sourceOrder);
    }

    /**
     * @brief Default method to get the favorite order.
     * @return int[] : Favorite order
     */
    default int[] getFavoriteBarContent() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .getFavoriteSources();
    }

    /**
     * @brief Default method to update the favorite order.
     * @param favBarSources : Favorite order.
     */
    default void updateFavoriteBarSources(int[] favBarSources) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .setFavouriteSources(favBarSources);
    }

    /**
     * @brief Default method to fast forward or rewind.
     * @param seekInfo : seek direction and status.
     */
    default void seekMedia(SeekInfo seekInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .seekMedia(seekInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Default method to get indexing status from service
     * @return MediaIndexingStatus : Media indexing status.
     */
    default MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .getIndexingStatus();
    }

    /**
     * @brief Default method to get vehicle configuration from service
     * @return VehicleConfig : Vehicle Configuration.
     */
    default VehicleConfig getVehicleConfiguration() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .getVehicleConfiguration();
    }

    /**
     * @brief Default method to get previous source state
     * @return SourceStateInfo : source state info
     */
    default SourceStateInfo getPreviousSourceInfo() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .getLastSourceInfo();
    }

    /**
     * @brief Default method check alexa link status
     * @return boolean : Alexa Link Status
     */
    default boolean isAlexaLinked() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .isAlexaLinked();
    }

    /**
     * @brief Method to set thumb up state
     * @param thumbUpState : thumbUpState(True/False)
     */
    default void setThumbUpState(boolean thumbUpState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .setThumbUpState(thumbUpState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set thumb down state
     * @param thumbDownState : thumbDownState(True/False)
     */
    default void setThumbDownState(boolean thumbDownState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .setThumbDownState(thumbDownState);
        TraceLog.exitLog();
    }

    /**
     * @brief Default method to get thumb up state
     * @return boolean : thumbUpState
     */
    default boolean getThumbUpState() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .getThumbUpState();
    }

    /**
     * @brief Default method to get thumb down state
     * @return boolean : thumbDownState
     */
    default boolean getThumbDownState() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .getThumbDownState();
    }

    /**
     * @brief Default method to get controller list
     * @return boolean : controllerList
     */
    default ControllerList getControllerList() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .getControllerList();
    }

    /**
     * @brief Method to show KeySense Entertainment Mute Popup.
     */
    default void showKeySenseEntertainmentMutePopup() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .showKeySenseEntertainmentMutePopup();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to open alexa session
     */
    default void alexaButtonActivated() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .alexaButtonActivated();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to getStartedButtonActivated
     */
    default void getStartedButtonActivated() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .getStartedButtonActivated();
        TraceLog.exitLog();
    }
}
