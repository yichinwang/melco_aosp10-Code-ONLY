/**
 * @file        SiriusxmMetadataModelImpl.java
 * @brief       This file contains the metadata model implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import static com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants.XM_TAG;

import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmMetadataPresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.NowPlayingSportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for SiriusxmMetadataModelImpl class.
 *        SiriusxmMetadataModelImpl contains the implementations required Metadata Model.
 */
public class SiriusxmMetadataModelImpl extends MediaBaseModelImpl implements
        ISiriusxmMetadataModel {

    /**
     * Variable to store object of ISiriusxmMetadataPresenter.
     */
    private ISiriusxmMetadataPresenter mSiriusxmMetadataPresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief SiriusxmMetadataModelImpl constructor.
     * @param siriusxmMetadataPresenter : object of ISiriusxmoMetadataPresenter.
     */
    public SiriusxmMetadataModelImpl(ISiriusxmMetadataPresenter siriusxmMetadataPresenter) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSiriusxmMetadataPresenter = siriusxmMetadataPresenter;
        // Initialize media base model class
        initBaseModel(mSiriusxmMetadataPresenter);

        TraceLog.log(Log.INFO, XM_TAG, "Events add start");
        // Register hmi events here
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_METADATA);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_REQUEST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUDIO_AVAILABILITY);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_TEAM_DETAILS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_NOT_AVAILABLE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_STATE_READY);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SUBSCRIPTION_STATUS_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_LOGO_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FAMILY_SAFE);
        observeEvent(MediaConstants.MediaRequest.HMI_REQUEST_SXM_MANAGE_NOTIFICATION);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FAULT_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_STARTED_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_CALLED);
        TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Events add complete");
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is used to get the image uri for specified channel.
     * @param  type : The type of image to be displayed (SiriusxmConstants.ImageType).
     * @param  channelNumber : The channel number.
     * @return Uri: Image Uri of the specified channel.
     */
    @Override
    public Uri getImageUriString(int type, long channelNumber) {
        return getSiriusxmHmiServiceInterface().getImageUriString(type, channelNumber);
    }

    /**
     * @brief Method to handle notification from service.
     * @param event : hmi event id.
     * @param data : hmi event data.
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, XM_TAG, "hmi event: " + event);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_METADATA_NOTIFYEVENT, event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_METADATA:
                TraceLog.log(Log.INFO, XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SIRIUSXM_METADATA");
                mSiriusxmMetadataPresenter.onNotifyMetaDataChange((MetadataInfo) data);
                getSiriusxmHmiData().setCurrentChannelAvailability(true);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE:
                TraceLog.log(Log.INFO, XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE");
                mSiriusxmMetadataPresenter.onNotifyChannelChange((ChannelInfo) data);
                getSiriusxmHmiData().setChannelNumber(((ChannelInfo) data).getChannelNumber());
                getSiriusxmHmiData().setCurrentChannelInfo((ChannelInfo) data);
                getSiriusxmHmiData().setCurrentChannelAvailability(true);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_REQUEST:
                TraceLog.log(Log.INFO, XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_TUNE_REQUEST");
                mSiriusxmMetadataPresenter.onNotifyTuneRequestEvent(((Bundle) data)
                        .getInt(SiriusXmConstants.BUNDLE_SXM_TUNE_STATUS));
                getSiriusxmHmiData().setHomeLogoUri(null);
                getSiriusxmHmiData().setVisitorLogoUri(null);
                getSiriusxmHmiData().setAwayTeamChannel(MediaConstants.INVALID_POSITION);
                getSiriusxmHmiData().setHomeTeamChannel(MediaConstants.INVALID_POSITION);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_AUDIO_AVAILABILITY:
                TraceLog.log(Log.INFO, XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_AUDIO_AVAILABILITY");
                int audioAvailability = ((Bundle) data)
                        .getInt(SiriusXmConstants.BUNDLE_AUDIO_AVAILABILITY);
                boolean audioTimeOut = ((Bundle) data)
                        .getBoolean(SiriusXmConstants.BUNDLE_AUDIO_TIME_OUT);
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_AUDIO_AVAILABILITY audioAvailability:"
                                + audioAvailability);
                boolean isAudioAvailable = audioAvailability == SiriusxmConstants.Audio.AVAILABLE;
                mSiriusxmMetadataPresenter.onNotifyAudioAvailable(isAudioAvailable, audioTimeOut);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE:
                TraceLog.log(Log.INFO, XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE");
                getSiriusxmHmiData().setSignalState((boolean) data);
                mSiriusxmMetadataPresenter.onNotifySignalStateChangeEvent((boolean) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_TEAM_DETAILS:
                TraceLog.log(Log.INFO, XM_TAG, "Received siriusxm AIDL_NOTIFY_SPORTS_TEAM_DETAILS");
                mSiriusxmMetadataPresenter.onNotifyCurrentSportsTeamDetails((NowPlayingSportsTeamAlertInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT:
                TraceLog.log(Log.INFO, XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT");
                getSiriusxmHmiData().setSignalState((boolean) data);
                mSiriusxmMetadataPresenter.onNotifyAntennaStateChangeEvent((boolean) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_NOT_AVAILABLE:
                TraceLog.log(Log.INFO, XM_TAG, "Received siriusxm AIDL_NOTIFY_CHANNEL_NOT_AVAILABLE");
                mSiriusxmMetadataPresenter.onNotifyChannelNotAvailable();
                getSiriusxmHmiData().setCurrentChannelAvailability(false);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_STATE_READY:
                TraceLog.log(Log.INFO, XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SERVICE_STATE_READY");
                mSiriusxmMetadataPresenter.onNotifyServiceStateReady((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SUBSCRIPTION_STATUS_CHANGE:
                TraceLog.log(Log.INFO, XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SUBSCRIPTION_STATUS_CHANGE");
                mSiriusxmMetadataPresenter.onNotifySubscriptionStatusChange((int) data);
                getSiriusxmHmiData().setSubscriptionStatus((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_LOGO_CHANGE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SXM_LOGO_CHANGE");
                mSiriusxmMetadataPresenter.onNotifyLogoUpdateEvent((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT :
                TraceLog.log(Log.INFO, XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT inside sxm metadata model");
                Bundle bundle = ((Bundle) data);
                if (bundle != null) {
                    String screen = bundle.getString(SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM);
                    mSiriusxmMetadataPresenter.sxmScreenNavigationEvent(screen);
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_FAMILY_SAFE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_FAMILY_SAFE");
                getSiriusxmHmiData().setBlockExplicitStatus((boolean) data);
                break;

            case MediaConstants.MediaRequest.HMI_REQUEST_SXM_MANAGE_NOTIFICATION:
                TraceLog.log(Log.INFO, TAG, "Received HMI_REQUEST_SXM_MANAGE_NOTIFICATION");
                mSiriusxmMetadataPresenter.dismissNotificationDialogue();
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_FAULT_EVENT:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_FAULT_EVENT");
                mSiriusxmMetadataPresenter.onNotifyFaultEvent((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_STARTED_EVENT:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TUNE_STARTED_EVENT");
                mSiriusxmMetadataPresenter.onNotifyTuneStartedEvent();
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_CALLED:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TUNE_CALLED");
                mSiriusxmMetadataPresenter.killBackGroundTimer();
                break;

            default:
                TraceLog.log(Log.INFO, XM_TAG, "Event not handled : " + event);
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method for get current channel Information for siriusxm.
     * @return ChannelInfo : current channel info.
     */
    @Override
    public ChannelInfo getCurrentChannelInfo() {
        TraceLog.log(Log.INFO, TAG, "getCurrentChannelInfo is called");
        ChannelInfo channelInfo = getSiriusxmHmiServiceInterface().getCurrentChannelInfo();
        if (channelInfo != null) {
            getSiriusxmHmiData().setChannelNumber(channelInfo.getChannelNumber());
            getSiriusxmHmiData().setCurrentChannelInfo(channelInfo);
        }
        return channelInfo;
    }

    /**
     * @brief This method is called to get signal state.
     * @return : Signal state.
     */
    @Override
    public boolean getSignalState() {
        return getSiriusxmHmiData().getSignalState();
    }

    /**
     * @brief  Method for get current metadata Information for siriusxm.
     * @return MetadataInfo : current metadata info.
     */
    @Override
    public MetadataInfo getCurrentMetadata() {
        return getSiriusxmHmiServiceInterface().getCurrentMetaData();
    }

    /**
     * @brief  Method to get siriusxm current channel artist and song alert information.
     * @return ArtistSongAlertInfo : Object of ArtistSongAlertInfo class.
     */
    public ArtistSongAlertInfo getCurrentArtistAndSongAlertDetails() {
        return  getSiriusxmHmiServiceInterface().getCurrentArtistAndSongAlertDetails();
    }

    /**
     * @brief  Method to get siriusxm current channel sports alert information.
     * @return int : status of get current sports alert details.
     */
    public int getCurrentSportsAlertDetails() {
        return  getSiriusxmHmiServiceInterface().getCurrentSportsAlertDetails();
    }

    /**
     * @brief  Method to tune channel in playing screen.
     * @param  channelNumber : Channel number.
     * @return int : Tune status.
     */
    @Override
    public int tuneChannel(long channelNumber) {
        return getSiriusxmHmiServiceInterface().tuneChannel(channelNumber);
    }

    /**
     * @brief  This method is called switch broadcast between home and away team.
     * @param  broadCastTeam : Which team broadcast to be tuned. Constants - BroadCast[AWAY,HOME].
     * @return int           : The status of the api call.
     */
    @Override
    public int tuneToTeamBroadcast(int broadCastTeam) {
        return getSiriusxmHmiServiceInterface().tuneToTeamBroadcast(broadCastTeam);
    }

    /**
     * @brief  This method is used to get channel name and number for now playing
     *         loading screen.
     * @return ChannelData : Pojo class which contains name and number of channel.
     */
    @Override
    public ChannelData getLoadingStateInfo() {
        return getSiriusxmHmiServiceInterface().getLoadingStateInfo();
    }

    /**
     * @brief  This method is called to get channel availability.
     * @param  channelNumber : Channel number for checking availability.
     * @return Boolean : Channel available or not.
     */
    public boolean getChannelAvailabilability(long channelNumber) {
        return getSiriusxmHmiServiceInterface().getChannelAvailabilability(channelNumber);
    }

    /**
     * @brief  This method is to set current channel availability status
     * @param status : channel availability status
     */
    @Override
    public void setCurrentChannelAvailability(boolean status) {
        getSiriusxmHmiData().setCurrentChannelAvailability(status);
    }

    /**
     * @brief Method to return the service state.
     * @return int : Service state.
     */
    @Override
    public int getServiceState() {
        return getSiriusxmHmiData().getServiceState();
    }

    /**
     * @brief  Method to get the subscription status.
     * @return int : Status of the subscription.
     */
    @Override
    public int getSubscriptionStatus() {
        return getSiriusxmHmiData().getSubscriptionStatus();
    }

    /**
     * @brief  This method is used to show the subscription modal popup.
     * @return int : Status of the api call.
     */
    @Override
    public int showSubscriptionModal() {
        return getSiriusxmHmiServiceInterface().showSubscriptionModal();
    }

    /**
     * @brief This method is used to set a flag used to call getChannelIndex() API to change the
     *        channel before NowPlayUpdate is triggered in Linear tuner.
     *        Situation: When Next/Prev play button press before Nowplay is triggered, channel tile is focused on same
     *        channel shown previous.
     * @param nowPlayUpdateReceiveFlag  : Flag with true/false value.
     */
    @Override
    public void setNowPlayUpdateReceiveFlag(boolean nowPlayUpdateReceiveFlag) {
        getSiriusxmHmiServiceInterface().setNowPlayUpdateReceiveFlag(nowPlayUpdateReceiveFlag);
    }

    /**
     * @brief Method to set home team channel number.
     * @param homeAudioFeedChannel  : Channel number.
     */
    @Override
    public void setHomeTeamChannel(long homeAudioFeedChannel) {
        getSiriusxmHmiData().setHomeTeamChannel(homeAudioFeedChannel);
    }

    /**
     * @brief Method to set away team channel number.
     * @param awayAudioFeedChannel  : Channel number.
     */
    @Override
    public void setAwayTeamChannel(long awayAudioFeedChannel) {
        getSiriusxmHmiData().setAwayTeamChannel(awayAudioFeedChannel);
    }

    /**
     * @brief Method to set the preset fallback status.
     * @param presetFallbackStatus : Status of the preset fallback.
     */
    public void setPresetFallbackStatus(boolean presetFallbackStatus) {
        getSiriusxmHmiData().setPresetFallbackStatus(presetFallbackStatus);
    }

    /**
     * @brief  This method is used to get the fallback status.
     * @return Array of integers : Array for storing fallback status.
     */
    @Override
    public int[] getFallBackStatus() {
        return getSiriusxmHmiServiceInterface().getFallBackStatus();
    }

    /**
     * @brief Method to set channel number.
     * @param direction  : Next or Previous channel.
     */
    @Override
    public void tuneToNextOrPreviousChannel(int direction) {
        getSiriusxmHmiServiceInterface().tuneToNextOrPreviousChannel(direction);
    }

    /**
     * @brief Method to get the block explicit status.
     * @return boolean : True if enabled, false if disabled.
     */
    public boolean getBlockExplicitStatus() {
        return getSiriusxmHmiData().getBlockExplicitStatus();
    }

    /**
     * @brief Method to set channel number.
     * @param number : Channel number to be stored.
     */
    @Override
    public void setCurrentChannelNumber(long number) {
        getSiriusxmHmiData().setChannelNumber(number);
    }

    /**
     * @brief This method is used to set the replay toggle state.
     * @param state : State of the replay button.ie ON/OFF.
     */
    @Override
    public void setReplayToggleState(boolean state) {
        getSiriusxmHmiServiceInterface().setReplayToggleState(state);
    }

    /**
     * @brief  This method is used to get the replay toggle state.
     * @return boolean : State of the replay button.ie ON/OFF.
     */
    @Override
    public boolean getReplayToggleState() {
        return getSiriusxmHmiServiceInterface().getReplayToggleState();
    }

    /**
     * @brief Method to get the sound state of the event.
     * @return boolean : Availability of the sound.
     */
    public boolean getSoundState() {
        return getSiriusxmHmiServiceInterface().getSoundState();
    }

    /**
     * @brief  This method is used to get signal during start up.
     * @return boolean : Start up status.
     */
    public boolean getStartUpStatus() {
        return getSiriusxmHmiServiceInterface().getStartUpStatus();
    }

    /**
     * @brief Method to get the channel tuned status.
     * @return boolean : True if channel tuning is done.
     */
    public boolean getChannelTunedStatus() {
        return getSiriusxmHmiServiceInterface().getChannelTunedStatus();
    }

    /**
     * @brief Method to get sxm background.
     * @param sxmBackGround : Bitmap image of sxm category background.
     */
    public void setSxmBackGround(Bitmap sxmBackGround) {
        getSiriusxmHmiData().setSxmBackGround(sxmBackGround);
    }

    /**
     * @brief  Method to set sxm background.
     * @return Bitmap : Bitmap image.
     */
    public Bitmap getSxmBackGround() {
        return getSiriusxmHmiData().getSxmBackGround();
    }
}
