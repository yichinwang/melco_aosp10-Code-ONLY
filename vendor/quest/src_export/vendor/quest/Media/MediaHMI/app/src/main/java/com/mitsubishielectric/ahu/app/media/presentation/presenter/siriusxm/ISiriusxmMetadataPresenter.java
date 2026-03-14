/**
 * @file        ISiriusxmMetadataPresenter.java
 * @brief       This file contains the metadata presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.graphics.Bitmap;
import android.net.Uri;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.NowPlayingSportsTeamAlertInfo;


/**
 * @brief This interface is for
 *        {@link SiriusxmMetadataPresenterImpl}.
 */
public interface ISiriusxmMetadataPresenter extends IMediaBasePresenter {

    /**
     * @brief  This method is used to get the image uri for specified channel.
     * @return Uri: Image Uri of the specified channel.
     */
    Uri getImageUriString();

    /**
     * @brief Default function to notify siriusxm metadata change.
     * @param metadataInfo : Object of MetadataInfo.
     */
    void onNotifyMetaDataChange(MetadataInfo metadataInfo);

    /**
     * @brief Default function to notify siriusxm channel change.
     * @param channelInfo : Object of ChannelInfo.
     */
    void onNotifyChannelChange(ChannelInfo channelInfo);

    /**
     * @brief  Method to get siriusxm current channel artist and song alert information.
     * @return ArtistSongAlertInfo : Object of ArtistSongAlertInfo class.
     */
    ArtistSongAlertInfo getCurrentArtistAndSongAlertDetails();

    /**
     * @brief  Method to get siriusxm current channel sports alert information.
     * @return int : status of get current sports alert details.
     */
    int getCurrentSportsAlertDetails();

    /**
     * @brief Method to fetch channel information on view initialisation.
     */
    void onInitialiseView();

    /**
     * @brief  Method to get siriusxm current channel type information.
     * @return int : Channel type ie-Sports or Live.
     */
    int getCurrentChannelType();

    /**
     * @brief This method will notify tune request event.
     * @param status : The status success or failure.
     */
    void onNotifyTuneRequestEvent(int status);

    /**
     * @brief This method will notify the audio is available or not.
     * @param availability : Boolean availability true or false.
     * @param audioTimeOut : Boolean for audio timeout status.
     */
    void onNotifyAudioAvailable(boolean availability, boolean audioTimeOut);

    /**
     * @brief This method is called to start timer for showing
     *        loading screen for minimum 3 seconds..
     */
    void startTimer();

    /**
     * @brief This method will notify the signal state - ie: available or not.
     * @param availability : Boolean availability true or false.
     */
    void onNotifySignalStateChangeEvent(boolean availability);

    /**
     * @brief This method will notify get current sports team alert details.
     * @param nowPlayingSportsTeamAlertInfo : Instance of NowPlayingSportTeamAlertInfo.
     */
    void onNotifyCurrentSportsTeamDetails(NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo);

    /**
     * @brief This method will notify antenna state change.
     * @param isAntennaAvailable : Antenna available or not.
     */
    void onNotifyAntennaStateChangeEvent(boolean isAntennaAvailable);

    /**
     * @brief This callback is notified when channel is not available.
     */
    void onNotifyChannelNotAvailable();

    /**
     * @brief This method is to tune a sports team.
     * @param type : Team type ie:- home or away.
     */
    void sportsTeamTuner(int type);

    /**
     * @brief This method is notified when there is change in siriusxm service state.
     * @param state : State of the service.
     */
    void onNotifyServiceStateReady(int state);

    /**
     * @brief This method will notify subscription status change.
     * @param subscriptionStatus : Subscription status change.
     *                             SubscriptionStatus[Error, Subscribed, NotSubscribed].
     */
    void onNotifySubscriptionStatusChange(int subscriptionStatus);

    /**
     * @brief Method to check the subscription status of the user.
     */
    void checkSubscriptionStatus();

    /**
     * @brief  This method is used to show the subscription modal popup.
     * @return int : Status of the api call.
     */
    int showSubscriptionModal();

    /**
     * @brief Method to get current metadata info.
     */
    MetadataInfo getCurrentMetaData();

    /**
     * @brief Method to get current channel info.
     */
    ChannelInfo getCurrentChannelInfo();

    /**
     * @brief This method is called to get signal state.
     * @return : Signal state.
     */
    boolean getSignalState();

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    void sxmScreenNavigationEvent(String screen);

    /**
     * @brief This method is called to notify Logo update event.
     * @param logoItemType : The type of logo currently updated.
     */
    void onNotifyLogoUpdateEvent(int logoItemType);

    /**
     * @brief Method to set channel number.
     * @param direction  : Next or Previous channel.
     */
    default void tuneToNextOrPreviousChannel(int direction) {
    }

    /**
     * @brief This method is used to set the replay toggle state.
     * @param state : State of the replay button.ie ON/OFF.
     */
    void setReplayToggleState(boolean state);

    /**
     * @brief  This method is used to get the replay toggle state.
     * @return boolean : State of the replay button.ie ON/OFF.
     */
    boolean getReplayToggleState();

    /**
     * @brief This method is called to stop the timer when metadata is
     *        available or audio is available.
     */
    void killTimer();

    /**
     * @brief Method to dismiss notification dialogue if showing.
     */
    void dismissNotificationDialogue();

    /**
     * @brief This method is to notify Emma fault event.
     * @param faultEventType : Fault Event Type.
     */
    void onNotifyFaultEvent(int faultEventType);

    /**
     * @brief Method to notify tune Started event.
     */
    void onNotifyTuneStartedEvent();

    /**
     * @brief Method to get the background timer status.
     * @return boolean : Status of the background timer status.
     */
    boolean getBackgroundTimerStatus();

    /**
     * @brief Method to remove background timer.
     */
    void killBackGroundTimer();

    /**
     * @brief Method to get the channel tuned status.
     * @return boolean : True if channel tuning is done.
     */
    boolean getChannelTunedStatus();

    /**
     * @brief Method to get the previous channel uri, if current ChannelInfo is null.
     * @return Uri : Image uri of the previous channel.
     */
    Uri getPrevChannelUri();

    /**
     * @brief Method to get sxm background.
     * @param sxmBackGround : Bitmap image of sxm category background.
     */
    void setSxmBackGround(Bitmap sxmBackGround);

    /**
     * @brief  Method to set sxm background.
     * @return Bitmap : Bitmap image.
     */
    Bitmap getSxmBackGround();
}
