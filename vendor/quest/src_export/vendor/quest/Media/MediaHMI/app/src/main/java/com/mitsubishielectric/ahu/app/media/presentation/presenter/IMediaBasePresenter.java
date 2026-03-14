/**
 * @file        IMediaBasePresenter.java
 * @brief       This file contains the media base presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.IMediaServiceNotifications;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

/**
 * @brief  This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media
 *          .presentation.presenter.MediaBasePresenterImpl}
 */
public interface IMediaBasePresenter extends IMediaServiceNotifications {
    /**
     * Method to start presenter
     */
    void start();

    /**
     * Method to stop model
     */
    void stop();

    /**
     * Method to get current source
     */
    SourceStateInfo getCurrentSourceState();

    /**
     * Method to get connection status
     */
    int getConnectionStatus(int source);

    /**
     * Method to get connected device type
     */
    int getConnectedDeviceType(int source);

    /**
     * Method to get connected device type
     */
    int getLastAttachedDeviceType(int source);

    /**
     * Method to get current play status
     */
    int getCurrentPlayStatus();

    /**
     * @brief Method to get current station
     * @return : StationInfo object
     */
    StationInfo getRadioStationInfo();

    /**
     * @brief  Method used to fetch the siriusxmHmi ChannelData.
     * @return siriusxmHmi ChannelData : Object of SiriusxmHmiChannelData.
     */
    SiriusxmHmiChannelData getChannelContent();

    /**
     * @brief Function to get the listener of tune knob browse enter pressed.
     */
    void onTuneKnobBrowseEnter();

    /**
     * @brief Function to get the listener of tune knob scrolling right.
     * @param stepSize : Rotated step size of tune knob.
     */
    void onTuneKnobScrolledRight(int stepSize);

    /**
     * @brief Function to get the listener of tune knob scrolling left.
     * @param stepSize : Rotated step size of tune knob.
     */
    void onTuneKnobScrolledLeft(int stepSize);

    /**
     * @brief Function to get the listener of tune knob seek up long press.
     */
    void onSeekUpKeyLongPress();

    /**
     * @brief Function to get the listener of tune knob seek down long press.
     */
    void onSeekDownKeyLongPress();

    /**
     * @brief Function to get the listener of tune knob seek release.
     */
    void onSeekDownKeyRelease();

    /**
     * @brief Function to get the listener of preset button pressed.
     * @param index : Highlight index of preset.
     * @param stationIdInfo : StationIdInfo of the selected preset.
     * @param presetKey : Preset key of the selected preset.
     * @param band : Band of the selected preset.
     */
    void onPresetButtonPressed(int index, StationIdInfo stationIdInfo, int presetKey, int band);

    /**
     * @brief Method for notify tune complete.
     * @param stationInfo : Object of StationInfo class.
     */
    void onTuneComplete(StationInfo stationInfo);

    /**
     * @brief  Method to get the current selected fragment.
     * @return int : current selected fragment.
     */
    int getCurrentFragment();

    /**
     * @brief  Method to get the active settings category id.
     * @return int : active settings category id.
     */
    int getSettingsActiveCategoryId();

    /**
     * @brief  Method to set the active settings category id.
     * @param  activeCategoryId : active settings category id.
     */
    void setSettingsActiveCategoryId(int activeCategoryId);

    /**
     * @brief  Method to get the app active status.
     * @return int : returning app active status.
     */
    int getAppActiveStatus();

    /**
     * @brief Method to set the app active status.
     * @param activeStatus : app active status..
     */
    void setAppActiveStatus(int activeStatus);

    /**
     * @brief Method to set the current selected fragment.
     * @param selectedFragment : current selected fragment.
     */
    void setCurrentFragment(int selectedFragment);

    /**
     * @brief Method to get the current judgement state.
     * @param judgementType : judgement type value.
     */
    int getJudgementState(int judgementType);

    /**
     * @brief Method to get the current judgement type.
     */
    int getJudgementType();

    /**
     * @brief Method to get the dd judgement state from service.
     * @param judgementType : judgement type value.
     */
    int getDdState(int judgementType);

    /**
     * Method to get the indexing status.
     */
    MediaIndexingStatus getIndexingStatus();

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    void playConfirmationTone(int toneType);

    /**
     * @brief Method to get vehicle configuration
     */
    VehicleConfig getVehicleConfiguration();

    /**
     * @brief method to get projection type
     * @param sourceType : source type
     * @return projectionType: usb1 projection type
     */
    int getProjectionType(int sourceType);

    /**
     * @brief Method to request the state of audio ie,Mute On or Mute Off.
     * @return int : Mute state either mute on or mute off.
     */
    int requestRadioMuteState();

    /**
     * @brief Method to changing the audio mute state.
     * @param state : Mute state either mute on or mute off.
     */
    void changeRadioMute(int state);

    /**
     * @brief Method to request source switch.
     * @param sourceType : source type.
     */
    void switchSource(int sourceType);

    /**
     * @brief  This method is called to get AM setting information.
     * @return AmSettingInfo : returns AM setting information.
     */
    AmSettingInfo getAmSettingInfo();

    /**
     * @brief  This method is called to get FM setting information.
     * @return FmSettingInfo : returns FM setting information.
     */
    FmSettingInfo getFmSettingInfo();

    /**
     * @brief Method to check source is projection or not.
     * @param sourceType : type of the source.
     * @return true if source is projection else false.
     */
    boolean isProjection(int sourceType);

    /**
     * @brief Method to check last connected source is projection or not.
     * @param sourceType : type of the source.
     * @return true if last source connected as projection else false.
     */
    boolean isLastProjectionSource(int sourceType);

    /**
     * @brief  Method to find the call status whether active or not.
     * @return EPhoneCallState : status of call.
     */
    int getPhoneCallActiveState();

    /**
     * @brief Method to check projection source active status.
     * @return true if projection source active else false.
     */
    boolean isLastProjectionSourceActive();

    /**
     * @brief  Method used for getting the fm2 presence.
     * @return int: Returns the presence of fm2.
     */
    int getFm2Presence();

    /**
     * @brief Method to set the sxm screen name for sxm notification.
     * @param sxmNotificationScreen : Screen name.
     */
    void setSxmNotificationScreen(String sxmNotificationScreen);

    /**
     * @brief  Method to get the sxm screen name for sxm notification.
     * @return String : Screen name.
     */
    String getSxmNotificationScreen();

    /**
     * @brief  Method to get the favorite bar visible status
     * @return int : returning favorite bar visible status
     */
    boolean getFavoriteBarVisibility();

    /**
     * @brief Method to set the favorite bar visible status
     * @param visibility : favorite bar visible status
     */
    void setFavoriteBarVisibility(boolean visibility);

    /**
     * @brief Method to check whether the source is supported.
     * @param sourceType : source type
     * @return true if the source supports projection else false.
     */
    boolean isProjectionSupportedSource(int sourceType);

    /**
     * @brief Method to change to projection source when offline.
     * @param sourceType : source type.
     */
    void changeAudioSource(int sourceType);

    /**
     * @brief Default function to notify when radio personal account ready.
     */
    void onRadioPersonalAccountReady();

    /**
     * @brief  Method used for getting the radio personal account status.
     * @return boolean: Returns the radio personal account status.
     */
    boolean getRadioPersonalAccountStatus();

    /**
     * @brief  Method used for getting the emergency call status.
     * @return int: Returns the emergency call status.
     */
    int getEmergencyCallStatus();

    /**
     * @brief Method to show ecall popup
     * @param moduleType : Module type
     */
    void showEmergencyCallActivePopup(int moduleType);

    /**
     * @brief  Method to get current top activity information.
     * @return int : activity id.
     */
    int getTopActivity();

    /**
     * @brief Method to check if btsa supported devices present
     * @return boolean: true if btsa supported devices present else false
     */
    boolean isBtPairedDeviceAvailable();

    /**
     * @brief Function to get the listener of HK back button.
     */
    void onBackButtonPressed();

    /**
     * @brief Function to subscribe external key.
     */
    void registerExtInputKey();

    /**
     * @brief Function to unsubscribe external key.
     */
    void unRegisterExtInputKey();

    /**
     * @brief Function to subscribe Hard Key back button.
     */
    void subscribeHkBackBtn();

    /**
     * @brief Function to unsubscribe Hard Key back button.
     */
    void unsubscribeHkBackBtn();

    /**
     * @brief Function to unsubscribe Hard Key back button.
     */
    void notifyScreenOffChange(boolean isScreenOff);

    /**
     * @brief Function to notify auth state change.
     */
    void onNotifyAuthStateChange(boolean authState);

    /**
     * @brief Method to get current Keysense status.
     * @return int : Current Keysense status.
     */
    int getKeySenseMuteStatus();

    /**
     * @brief Function to Show keysense popup
     */
    void showKeySenseEntertainmentPopup();

    /**
     * @brief Method to get alexaAuthState
     */
    boolean isAlexaLinked();
}
