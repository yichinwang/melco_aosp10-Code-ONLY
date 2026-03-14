/**
 * @file        IMediaBaseView.java
 * @brief       This file contains the media base view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.IMediaServiceNotifications;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

/**
 * @brief  This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment}
 */
public interface IMediaBaseView extends IMediaServiceNotifications {

    /**
     * @brief Function to get the listener of tune knob browse enter pressed.
     */
    default void onTuneKnobBrowseEnter() {
        // Default method used to notify tune knob browse enter.
    }

    /**
     * @brief Function to get the listener of tune knob scrolling right.
     * @param stepSize : Rotated step size of tune knob.
     */
    default void onTuneKnobScrolledRight(int stepSize) {
        // Default method used to notify tune knob scrolling right.
    }

    /**
     * @brief Function to get the listener of tune knob scrolling left.
     * @param stepSize : Rotated step size of tune knob.
     */
    default void onTuneKnobScrolledLeft(int stepSize) {
        // Default method used to notify tune knob scrolling left.
    }

    /**
     * @brief Function to get the listener of tune knob seek up long press.
     */
    default void onSeekUpKeyLongPress() {
        // Default method used to notify tune knob seek up long press.
    }

    /**
     * @brief Function to get the listener of tune knob seek down long press.
     */
    default void onSeekDownKeyLongPress() {
        // Default method used to notify tune knob seek down long press.
    }

    /**
     * @brief Function to get the listener of tune knob seek release.
     */
    default void onSeekDownKeyRelease() {
        // Default method used to notify tune knob seek release.
    }

    /**
     * @brief Function to get the listener of preset button pressed.
     * @param index : Highlight index of preset.
     * @param stationIdInfo : StationIdInfo of the selected preset.
     * @param presetKey : Preset key of the selected preset.
     * @param band : Band of the selected preset.
     */
    default void onPresetButtonPressed(int index, StationIdInfo stationIdInfo, int presetKey, int band) {
        // Default method used to notify preset button pressed.
    }

    /**
     * @brief Method used to notify tune status.
     * @param stationInfo : Object of StationInfo class.
     */
    default void onTuneComplete(StationInfo stationInfo) {
        // Default method used to notify tune status.
    }

    /**
     * @brief Method used to notify tune scan continue for fast seek.
     * @param stationInfo : Object of StationInfo class.
     */
    default void onTuneScanContinue(StationInfo stationInfo) {
        // Default method used to notify tune scan continue for fast seek.
    }

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : seek status success or cancelled.
     * @param stationInfo : object of StationInfo.
     */
    default void onSeekComplete(int result, StationInfo stationInfo) {
        //default method notified when seek is cancelled.
    }

    /**
     * @brief Default function to notify when radio personal account ready.
     */
    default void onRadioPersonalAccountReady() {
        //default method notified when radio personal account ready.
    }

    /**
     * @brief Callback for listening to back button event
     */
    default void onBackButtonPressed(){

    }


    /**
     * @brief Callback for listening to screen off event.
     */
    default void notifyScreenOffStatus(boolean isScreenOff){

    }

    /**
     * @brief Default function to notify auth state status
     */
    default void onNotifyAuthStateChange(boolean authState) {

    }
}
