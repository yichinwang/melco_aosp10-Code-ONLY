/**
 * @file        IMediaBaseModel.java
 * @brief       This file contains the base model methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.IMediaServiceRequests;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl}
 */
public interface IMediaBaseModel extends IMediaServiceRequests {

    /**
     * Method to start model
     */
    void start();

    /**
     * Method to stop model
     */
    void stop();

    /**
     * Method to get service event data
     */
    Object getEventData(int event);

    /**
     * Method to set service event data
     */
    void setEventData(int event, Object data);

    /**
     * Method to get event observable
     */
    Subject getEventObservable(int observableType);

    /**
     * Method to get service interface manager object
     */
    ServiceInterfaceManager getServiceInterfaceManager();

    /**
     * Method to get service event manager object
     */
    ServiceEventManager getServiceEventManager();

    /**
     * Method to get hmi service interface object
     */
    MediaHmiServiceInterface getMediaHmiServiceInterface();

    /**
     * Method to get hmi settings service interface object
     */
    MediaHmiSettingsServiceInterface getMediaHmiSettingsServiceInterface();

    /**
     * Method to get radio hmi service interface object
     */
    RadioHmiServiceInterface getRadioHmiServiceInterface();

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
     * Method to get siriusxm hmi service interface object
     */
    SiriusxmHmiServiceInterface getSiriusxmHmiServiceInterface();

    /**
     * @brief  Method to get the current selected fragment.
     * @return int : active settings category id.
     */
    int getCurrentFragment();

    /**
     * @brief Method to set the current selected fragment.
     * @param selectedFragment : current selected fragment.
     */
    void setCurrentFragment(int selectedFragment);

    /**
     * @brief  Method to get the active settings category id.
     * @return int : active settings category id.
     */
    int getSettingsActiveCategoryId();

    /**
     * @brief Method to set the active settings category id.
     * @param activeCategoryId : active settings category id.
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
     * Method to get connected device type
     */
    int getConnectedDeviceType(int source);

    /**
     * Method to get connected device type
     */
    int getLastAttachedDeviceType(int source);

    /**
     * Method to get current Driver distraction judgement state
     */
    int getJudgementState(int judgementType);

    /**
     * Method to get current Driver distraction judgement type.
     */
    int getJudgementType();

    /**
     * @brief Method to get current Driver distraction judgement state from service
     * @param judgementType : represent type of judgement
     */
    int getDdState(int judgementType);

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    void playConfirmationTone(int toneType);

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
     * @brief  Method used for getting the fm2 presence.
     * @return int: Returns the presence of fm2.
     */
    int getFm2Presence();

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
     * @brief Method to set the sxm screen name for sxm notification.
     * @param sxmNotificationScreen : Screen name.
     */
    void setSxmNotificationScreen(String sxmNotificationScreen);

    /**
     * @brief Method to get the sxm screen name for sxm notification.
     * @return String : Screen name.
     */
    String getSxmNotificationScreen();

    /**
     * @brief  Method to get the favorite bar visible status
     * @return boolean : returning favorite bar visible status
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
     * @brief Method to show energency call active popup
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
     * @brief Function to subscribe for Hard Key back button.
     */
    void subscribeHkBackBtn();

    /**
     * @brief Function to subscribe for External Key.
     */
    void registerExtInputKey();

    /**
     * @brief Function to unsubscribe External Key.
     */
    void unRegisterExtInputKey();


    /**
     * @brief Function to unsubscribe for Hard Key back button.
     */
    void unsubscribeHkBackBtn();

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
