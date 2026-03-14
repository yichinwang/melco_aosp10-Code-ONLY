/**
 * @file        SettingsModelImpl.java
 * @brief       This file contains the setting model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ITEM_INVALID;
import static com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants.XM_TAG;

import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SettingsListItem;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SiriusxmSettingsListItem;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.ISettingPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SoundSettingAdjust;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LeagueInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief Implementation for SettingsModelImpl class.
 */
public class SettingsModelImpl extends MediaBaseModelImpl implements ISettingsModel {

    /**
     * variable to store object of ISettingPresenter
     */
    private ISettingPresenter mSettingPresenter;

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store SatModuleError fault event status ("SAT Hardware Error").
     */
    private boolean mSatModuleError;

    /**
     * @brief SettingsModelImpl constructor
     * @param settingPresenter : object of ISettingPresenter
     */
    public SettingsModelImpl(ISettingPresenter settingPresenter) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSettingPresenter = settingPresenter;
        //Initialize media base model class
        initBaseModel(settingPresenter);

        //Register the events to be observed
        TraceLog.log(Log.INFO, TAG, "Events add start");
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_BALANCE_FADE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SURROUND_SOUND_SETTINGS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_PLAY_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_RADIO_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUX_VOLUME_SETTINGS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_EQUALIZER_SETTINGS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SPORT_ALERT_LIST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SPORT_TEAM_LIST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SPORT_LEAGUE_LIST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_START);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FAMILY_SAFE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DRIVER_DISTRACTION_TYPE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_ALL_NOTIFICATIONS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CONTACT_PHONE_NUMBER);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_ARTIST_NOTIFICATION_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_STATE_READY);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_NOTIFICATION_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CALL_STATUS_CHANGED);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_BT_PROFILE_CHANGED);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SUBSCRIPTION_STATUS_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_LOUDNESS_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_ALL_VOLUME_LEVEL);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_LOGO_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_NOTIFY_SPORTS_TEAM_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FAULT_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SURROUND_SOUND_STATUS_CHANGED);
        TraceLog.log(Log.INFO, TAG, "Events add complete");
    }

    /**
     * @brief Method to set the Balance/Fade settings.
     * @param balanceFadeValue : Balance/Fade values
     */
    @Override
    public void setBalanceFadeSettings(BalanceFadeValues balanceFadeValue) {
        TraceLog.entryLog();
        getMediaHmiSettingsServiceInterface().setBalanceFadeSettings(balanceFadeValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Balance/Fade settings.
     * @return BalanceFadeValues : Balance/Fade value
     */
    @Override
    public BalanceFadeValues getBalanceFadeSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiSettingsServiceInterface().getBalanceFadeSettings();
    }

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *          seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    @Override
    public int stopSeek() {
        return getRadioHmiServiceInterface().stopSeek();
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    @Override
    public boolean getSeekProgress() {
        return  getRadioHmiServiceInterface().getSeekProgressStatus();
    }

    /**
     * @brief Method to stop fast seek
     */
    @Override
    public void stopTuneScan() {
        TraceLog.entryLog();
        getRadioHmiServiceInterface().stopTuneScan();
        TraceLog.exitLog();

    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the fast seek.
     */
    @Override
    public boolean getFastSeekProgress() {
        return getRadioHmiServiceInterface().getFastSeekProgressStatus();
    }

    /**
     * @brief Method to get Surround Sound Setting
     * @return int : Surround Sound Setting
     */
    @Override
    public int getSurroundSoundSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiSettingsServiceInterface().getSurroundSoundSetting();
    }

    /**
     * @brief Method to set Surround Sound Setting
     * @param status : Surround Sound Setting
     */
    @Override
    public void setSurroundSoundSettings(int status) {
        TraceLog.entryLog();
        getMediaHmiSettingsServiceInterface().setSurroundSoundSettings(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Speed Adjusted Vol Setting
     * @return int : Speed Adjusted Vol Setting
     */
    @Override
    public int getSpeedAdjustedVolSetting() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiSettingsServiceInterface().getSpeedAdjustVolSettings();
    }

    /**
     * @brief Method to set Speed Adjusted Vol Setting
     * @param status : Speed Adjusted Vol Setting
     */
    @Override
    public void setSpeedAdjustedVolSetting(int status) {
        TraceLog.entryLog();
        getMediaHmiSettingsServiceInterface().setSpeedAdjustVolSettings(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle notification from service
     * @param event : service event id
     * @param data : service event data
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "event:" + event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SOURCE_STATE_CHANGE");
                mSettingPresenter.onNotifySourceStateChange((SourceStateInfo) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_BALANCE_FADE_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_BALANCE_FADE_CHANGE");
                mSettingPresenter.onNotifyBalanceFadeChange((BalanceFadeValues) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE");
                mSettingPresenter.onNotifySpeedAdjustedVolumeChange((int) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SURROUND_SOUND_SETTINGS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SURROUND_SOUND_STATUS_CHANGE");
                mSettingPresenter.onNotifySurroundSoundChange((int) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_PLAY_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_AUTO_PLAY_STATUS");
                mSettingPresenter.onNotifyAutoPlayStatus((int) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_RADIO_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_AUTO_RADIO_STATUS");
                mSettingPresenter.onNotifyAutoRadioStatus((int) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS");
                mSettingPresenter.onNotifyRadioOffWithDoorStatus((int) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_AUX_VOLUME_SETTINGS :
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_AUX_VOLUME_SETTINGS");
                mSettingPresenter.onNotifyAuxVolumeOffsetStatus((int) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_EQUALIZER_SETTINGS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_EQUALIZER_SETTINGS");
                mSettingPresenter.onNotifyEqualizerStatus((EqualizerValues) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_LOUDNESS_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_LOUDNESS_STATUS");
                mSettingPresenter.onNotifyLoudnessStatus((int) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_ALL_VOLUME_LEVEL:
                VolumeData volumeData = (VolumeData) data;
                mSettingPresenter.notifyAllVolumeLevel(volumeData);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_DEVICE_CONNECT");
                mSettingPresenter.onNotifyDeviceConnectionChange((DeviceConnectionInfo) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SPORT_ALERT_LIST:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SIRIUSXM_SPORT_ALERT_LIST");
                mSettingPresenter.onNotifyFavouriteSportsTeamList((List<SportsTeamAlertInfo>) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SPORT_TEAM_LIST:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SIRIUSXM_SPORT_TEAM_LIST");
                Bundle bundle1 = (Bundle) data;
                int leagueId = bundle1.getInt(SiriusXmConstants.LEAGUE_ID);
                List<SportsTeamAlertInfo> leagueTeamList = bundle1.getParcelableArrayList(
                        SiriusXmConstants.LEAGUE_LIST);
                mSettingPresenter.onNotifySportsTeamListForLeague(leagueId, leagueTeamList);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SPORT_LEAGUE_LIST:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SIRIUSXM_SPORT_LEAGUE_LIST");
                mSettingPresenter.onNotifySportsLeagueList((List<LeagueInfo>) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_START:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TUNE_START");
                getSiriusxmHmiData().setTuneStartStatus((boolean) data);
                mSettingPresenter.onNotifyTuneStart((boolean) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_FAMILY_SAFE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_FAMILY_SAFE");
                getSiriusxmHmiData().setBlockExplicitStatus((boolean) data);
                mSettingPresenter.onNotifyFamilySafe((boolean) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_DRIVER_DISTRACTION_TYPE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_DRIVER_DISTRACTION_TYPE");
                HashMap map = (HashMap) data;
                int judgementType = (int) map.get(MediaConstants.KEY_DD_TYPE);
                int judgementState = (int) map.get(MediaConstants.KEY_DD_STATUS);
                if (judgementType == Constants.JudgmentType.TYPE_4) {
                    getSiriusxmHmiData().setParkingStatus(judgementType, judgementState);
                    mSettingPresenter.onNotifyParkingStatus(judgementType, judgementState);
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_ALL_NOTIFICATIONS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SIRIUSXM_ALL_NOTIFICATIONS");
                getSiriusxmHmiData().setAllNotificationStatus((boolean) data);
                mSettingPresenter.onNotifyAllNotificationStatus((boolean) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CONTACT_PHONE_NUMBER:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SIRIUSXM_CONTACT_PHONE_NUMBER");
                mSettingPresenter.onNotifyContactPhoneNumber((String) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_ARTIST_NOTIFICATION_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_ARTIST_NOTIFICATION_STATUS");
                mSettingPresenter.onNotifyAllArtistSongAlertStatus((boolean) data);
                getSiriusxmHmiData().setArtistSongNotificationStatus((boolean) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_NOTIFICATION_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SPORTS_NOTIFICATION_STATUS");
                mSettingPresenter.onNotifyAllSportsTeamAlertStatus((boolean) data);
                getSiriusxmHmiData().setSportsNotificationStatus((boolean) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_STATE_READY:
                if ((int) data == MediaConstants.SERVICE_STATUS && !getSiriusxmHmiServiceInterface()
                        .getAppStopStatus()) {
                    getSiriusxmHmiServiceInterface().getBlockExplicit();
                    getSiriusxmHmiServiceInterface().getTuneStart();
                    getSiriusxmHmiServiceInterface().getAllArtistAndSongAlertStatus();
                    getSiriusxmHmiServiceInterface().getAllNotifications();
                    getSiriusxmHmiServiceInterface().getAllSportsTeamAlertStatus();
                }
                mSettingPresenter.onNotifyServiceStateReady((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CUSTOMER_SUPPORT_WEB_ADDRESS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_CUSTOMER_SUPPORT_WEB_ADDRESS");
                mSettingPresenter.notifySupportWebAddress((String) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CALL_STATUS_CHANGED:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_CALL_STATUS_CHANGED");
                mSettingPresenter.notifyCallStatusChanged((boolean) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_BT_PROFILE_CHANGED:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_BT_PROFILE_CHANGED");
                mSettingPresenter.notifyProfileStatusChanged((boolean) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SUBSCRIPTION_STATUS_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SUBSCRIPTION_STATUS_CHANGE");
                mSettingPresenter.onNotifySubscriptionStatusChange((int) data);
                getSiriusxmHmiData().setSubscriptionStatus((int) data);
                mSatModuleError = false;
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT:
                TraceLog.log(Log.INFO, XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT inside Settings model");
                Bundle bundle = ((Bundle) data);
                if (bundle != null) {
                    String screen = bundle.getString(SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM);
                    setSxmNotificationScreen(screen);
                    mSettingPresenter.sxmScreenNavigationEvent(screen);
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_LOGO_CHANGE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SXM_LOGO_CHANGE");
                int logoItemType = (int) data;
                if (logoItemType == SiriusxmConstants.LogoItem.SPORTS_LEAGUE
                        || logoItemType == SiriusxmConstants.LogoItem.SPORTS_TEAM) {
                    mSettingPresenter.onNotifyLogoUpdateEvent(logoItemType);
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_NOTIFY_SPORTS_TEAM_STATUS:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SXM_NOTIFY_SPORTS_TEAM_STATUS");
                Bundle alertBundle = (Bundle) data;
                if (alertBundle != null) {
                    int position = alertBundle.getInt(SiriusXmConstants
                            .BUNDLE_SXM_SPORTS_TEAM_POSITION);
                    int alertStatus = alertBundle.getInt(SiriusXmConstants.BUNDLE_SXM_SPORTS_TEAM_ALERT_STATUS);
                    mSettingPresenter.onNotifySportsTeamAlertStatus(position, alertStatus);
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_FAULT_EVENT:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_FAULT_EVENT");
                if ((int) data == SiriusxmConstants.FaultEvent.SAT_MODULE_ERROR) {
                    // For hiding subscribe button when SAT module fault received
                    mSatModuleError = true;
                    mSettingPresenter
                            .onNotifySubscriptionStatusChange(SiriusxmConstants.SubscriptionStatus.ERROR);
                } else {
                    TraceLog.log(Log.INFO, TAG, "unhandled fault event");
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SURROUND_SOUND_STATUS_CHANGED:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_SURROUND_SOUND_STATUS_CHANGED received");
                boolean isSurroundAvailable = (Boolean) data;
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTING_MODEL_SURROUND_AVAILABLE_STATUS, isSurroundAvailable);
                getMediaHmiData().setSurroundSoundAvailable(isSurroundAvailable);
                TraceLog.log(Log.INFO, TAG,
                        "AIDL_NOTIFY_SURROUND_SOUND_STATUS_CHANGED SoundAvailableValue : "
                        +  getMediaHmiData().isSurroundSoundAvailable());
                mSettingPresenter.onSurroundSoundAvailabilityChange(isSurroundAvailable);
                break;

            default:
                TraceLog.log(Log.INFO, TAG, "Event not handled");
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get Equalizer Settings
     * @return EqualizerValues : equalizer values
     */
    @Override
    public EqualizerValues getEqualizerSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiSettingsServiceInterface().getEqualizerSettings();
    }

    /**
     * @brief Method for get aux volume offset value
     * @return int : Aux volume offset
     */
    @Override
    public int getAuxVolOffsetSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiSettingsServiceInterface().getAuxVolOffsetSettings();
    }

    /**
     * @brief Default method to set aux volume offset
     * @param auxVolOffset : aux volume offset values
     */
    @Override
    public void setAuxVolOffsetSettings(SoundSettingAdjust auxVolOffset) {
        TraceLog.entryLog();
        getMediaHmiSettingsServiceInterface().setAuxVolOffsetSettings(auxVolOffset);
        TraceLog.exitLog();
    }

    /**
     * @brief Default method to set equalizer Treble
     * @param level : SoundSettingAdjust values
     */
    @Override
    public void setEqualizerTrebleSettings(SoundSettingAdjust level) {
        TraceLog.entryLog();
        getMediaHmiSettingsServiceInterface().setEqualizerTrebleSettings(level);
        TraceLog.exitLog();
    }

    /**
     * @brief Default method to set Equalizer Middle
     * @param level : SoundSettingAdjust values
     */
    @Override
    public void setEqualizerMiddleSettings(SoundSettingAdjust level) {
        TraceLog.entryLog();
        getMediaHmiSettingsServiceInterface().setEqualizerMiddleSettings(level);
        TraceLog.exitLog();
    }

    /**
     * @brief Default method to set Equalizer Bass
     * @param level : SoundSettingAdjust values
     */
    @Override
    public void setEqualizerBassSettings(SoundSettingAdjust level) {
        TraceLog.entryLog();
        getMediaHmiSettingsServiceInterface().setEqualizerBassSettings(level);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set auto radio settings status
     * @param settingsStatus : auto radio settings status
     */
    public void setAutoRadioSettings(int settingsStatus) {
        TraceLog.entryLog();
        getMediaHmiSettingsServiceInterface().setAutoRadioSettings(settingsStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the auto radio settings status.
     * @return int : auto radio settings status.
     */
    public int getAutoRadioSettings() {
        return getMediaHmiSettingsServiceInterface().getAutoRadioSettings();
    }

    /**
     * @brief Method to set loudness settings status
     * @param loudnessSettingsStatus : loudness settings status
     */
    public void setLoudnessSettings(int loudnessSettingsStatus) {
        TraceLog.entryLog();
        getMediaHmiSettingsServiceInterface().setLoudnessSettings(loudnessSettingsStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the loudness settings status.
     * @return int : loudness settings status.
     */
    public int getLoudnessSettings() {
        return getMediaHmiSettingsServiceInterface().getLoudnessSettings();
    }

    /**
     * @brief Method to set radio off with door settings status
     * @param settingsStatus : radio off with door settings status
     */
    public void setRadioOffWithDoorSettings(int settingsStatus) {
        TraceLog.entryLog();
        getMediaHmiSettingsServiceInterface().setRadioOffWithDoorSettings(settingsStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the auto radio settings status.
     * @return int : auto radio settings status.
     */
    public int getRadioOffWithDoorSettings() {
        return getMediaHmiSettingsServiceInterface().getRadioOffWithDoorSettings();
    }

    /**
     * @brief Method to set auto play settings status
     * @param autoPlayStatus : auto play settings status
     */
    public void setAutoPlaySettings(int autoPlayStatus) {
        TraceLog.entryLog();
        getMediaHmiSettingsServiceInterface().setAutoPlaySettings(autoPlayStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the auto play settings status.
     * @return int : auto play settings status
     */
    public int getAutoPlaySettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiSettingsServiceInterface().getAutoPlaySettings();
    }

    /**
     * @brief Method to get audio settings available status.
     * @param setting : setting item.
     * @return boolean : audio settings available status.
     */
    @Override
    public boolean isSettingAbsent(int setting) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiSettingsServiceInterface().isSettingAbsent(setting);
    }

    /**
     * @brief Method to remove the notification of corresponding artist or song.
     * @param index : Index of the artist or song.
     */
    @Override
    public void removeArtistAndSongAlert(int index) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to enable notifications for artist and songs.
     * @param  disableOrEnable : Int constant for point the operation enable or disable.
     * @return int : Status of the api call will be returned.
     */
    @Override
    public int enablArtistAndSongAlertAll(int disableOrEnable) {
        return getSiriusxmHmiServiceInterface().enableArtistAndSongAlertAll(disableOrEnable);
    }

    /**
     * @brief  Method to get the sports alerts.
     * @return int : Status of api call.
     */
    @Override
    public int getSportsAlerts() {
        return getSiriusxmHmiServiceInterface().getSportsAlerts();
    }

    /**
     * @brief  Method to enable notifications for sports teams.
     * @param  teamId : Team id.
     * @param  leagueId : Id of league.
     * @return int : Status of api call.
     */
    @Override
    public int enableOrDisableTeamSportsAlerts(int teamId, int leagueId) {
        return getSiriusxmHmiServiceInterface().enableOrDisableTeamSportsAlerts(teamId, leagueId);
    }

    /**
     * @brief Method to get parking  status.
     */
    public int getParkingStatus(int judgementType) {
        return getMediaHmiServiceInterface().getParkingStatus(judgementType);
    }

    /**
     * @brief  Method to get the list leagues.
     * @return int : Status of api call.
     */
    @Override
    public int getSportsLeagueList() {
        return getSiriusxmHmiServiceInterface().getSportsLeagueList();
    }

    /**
     * @brief  Method to get the list of teams in particular league.
     * @param  leagueId : Id of selected league.
     * @return int : Status of api call.
     */
    @Override
    public int getSportsLeagueTeamList(int leagueId) {
        return getSiriusxmHmiServiceInterface().getSportsLeagueTeamList(leagueId);
    }

    /**
     * @brief  Method for  adding new team to alert list.
     * @param  sportsTeamAlertInfo  : Sports team info.
     * @param  position             : Selected position.
     * @return int                  : Status of api call.
     */
    @Override
    public int addNewSportsTeamAlerts(SportsTeamAlertInfo sportsTeamAlertInfo, int position) {
        return getSiriusxmHmiServiceInterface().addNewSportsTeamAlerts(sportsTeamAlertInfo, position);
    }

    /**
     * @brief  Method to remove an item from the adapter.
     * @param  teamId   : Id of the team.
     * @param  leagueId : Id of the league.
     * @param  position : Selected position.
     * @return int      : Status of api call.
     */
    @Override
    public int removeSportsTeamAlert(int teamId, int leagueId, int position) {
        return getSiriusxmHmiServiceInterface().removeSportsTeamAlert(teamId, leagueId, position);
    }

    /**
     * @brief Method to enable notifications for sports.
     * @param enableStatus : Int constant for point the operation enable or disable..
     */
    @Override
    public int enableSportsAlert(int enableStatus) {
        return getSiriusxmHmiServiceInterface().enableSportsAlert(enableStatus);
    }

    /**
     * @brief Method to enable or disable tune Start.
     * @param status : True to enable and false to disable.
     */
    @Override
    public void setTuneStart(boolean status) {
        TraceLog.entryLog();
        getSiriusxmHmiServiceInterface().setTuneStart(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to enable or disable block explicit settings.
     * @param status : True to enable and false to disable.
     */
    @Override
    public void setBlockExplicit(boolean status) {
        TraceLog.entryLog();
        getSiriusxmHmiServiceInterface().setBlockExplicit(status);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the block explicit status.
     * @return int : Api call status.
     */
    @Override
    public int getBlockExplicit() {
        return getSiriusxmHmiServiceInterface().getBlockExplicit();
    }

    /**
     * @brief  Method to get the tune start status.
     * @return int : Api call status.
     */
    @Override
    public int getTuneStart() {
        return getSiriusxmHmiServiceInterface().getTuneStart();
    }

    /**
     * @brief Method to get available browsing categories.
     * @return List<SettingsListItem/> : array list of type SettingsListItem.
     */
    public List<SettingsListItem> getAvailableSettingsListCategory() {
        TraceLog.entryLog();
        List<SettingsListItem> settingsListItems = new ArrayList<>();
        SourceStateInfo sourceStateInfo = getMediaHmiData().getCurrentSourceStateData();
        VehicleConfig vehicleConfig = getMediaHmiServiceInterface().getVehicleConfiguration();
        Map settingPresenceList = getMediaHmiSettingsServiceInterface().getSettingsPresence();

        if (sourceStateInfo != null
                && settingPresenceList != null
                && !settingPresenceList.isEmpty()) {
            boolean isBalanceFadeAbsent = (boolean) settingPresenceList.get(
                    Constants.SettingsId.BALANCE_AND_FADE);
            if (!isBalanceFadeAbsent) {
                settingsListItems.add(new SettingsListItem(
                        MediaConstants.SettingsCategoryId.BALANCE_FADE,
                        MediaConstants.SettingsListState.ENABLED));
            }

            boolean isEqualizerAbsent = (boolean) settingPresenceList.get(
                    Constants.SettingsId.EQUALIZER);
            if (!isEqualizerAbsent) {
                settingsListItems.add(new SettingsListItem(
                        MediaConstants.SettingsCategoryId.EQUALIZER,
                        MediaConstants.SettingsListState.ENABLED));
            }

            boolean isSpeedVolAbsent = (boolean) settingPresenceList.get(
                    Constants.SettingsId.SPEED_ADJUSTED_VOL);
            if (!isSpeedVolAbsent) {
                settingsListItems.add(new SettingsListItem(
                        MediaConstants.SettingsCategoryId.SPEED_ADJUSTED_VOLUME,
                        MediaConstants.SettingsListState.ENABLED));
            }

            boolean isSurSoundAbsent = (boolean) settingPresenceList.get(
                    Constants.SettingsId.SURROUND_SOUND);
            if (!isSurSoundAbsent) {
                int surroundStatus;
                if (getMediaHmiData().isSurroundSoundAvailable()) {
                    surroundStatus = MediaConstants.SettingsListState.ENABLED;
                } else {
                    surroundStatus = MediaConstants.SettingsListState.DISABLED;
                }
                settingsListItems.add(new SettingsListItem(
                        MediaConstants.SettingsCategoryId.SURROUND_SOUND,
                        surroundStatus));
            }

            boolean isLoudnessAbsent = (boolean) settingPresenceList.get(
                    Constants.SettingsId.LOUDNESS);
            if (!isLoudnessAbsent) {
                settingsListItems.add(new SettingsListItem(
                        MediaConstants.SettingsCategoryId.LOUDNESS,
                        MediaConstants.SettingsListState.ENABLED));
            }

            boolean isAuxOffsetAbsent = (boolean) settingPresenceList.get(
                    Constants.SettingsId.AUX_VOLUME_OFFSET);
            if (!isAuxOffsetAbsent) {
                //Aux volume offset will be disabled when current source is not AUX
                int currentSource = sourceStateInfo.getSourceType();
                int auxItemState = MediaConstants.SettingsListState.ENABLED;
                if (currentSource != Constants.SourceType.AUX) {
                    auxItemState = MediaConstants.SettingsListState.DISABLED;
                }
                settingsListItems.add(new SettingsListItem(
                        MediaConstants.SettingsCategoryId.AUX_VOLUME_OFFSET,
                        auxItemState));
            }

            settingsListItems.add(new SettingsListItem(
                    MediaConstants.SettingsCategoryId.AUTO_PLAY,
                    MediaConstants.SettingsListState.ENABLED));
            if (vehicleConfig != null) {
                int canArchitectureStatus = vehicleConfig.getPNetArchStatus();
                TraceLog.log(Log.INFO, TAG,
                        " CAN Architecture " + canArchitectureStatus);
                if (canArchitectureStatus != ITEM_INVALID
                        && canArchitectureStatus != MediaConstants.ICanArchitecture.P_NET) {
                    settingsListItems.add(new SettingsListItem(
                            MediaConstants.SettingsCategoryId.AUTO_ON_RADIO,
                            MediaConstants.SettingsListState.ENABLED));
                    settingsListItems.add(new SettingsListItem(
                            MediaConstants.SettingsCategoryId.RADIO_OFF_WITH_DOOR,
                            MediaConstants.SettingsListState.ENABLED));
                } else {
                    TraceLog.log(Log.INFO, TAG,
                            " CAN Architecture received as INVALID ");
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "Radio off with door vehicleConfig is null");
            }
            settingsListItems.add(new SettingsListItem(
                    MediaConstants.SettingsCategoryId.VOLUME_ADJUSTMENT,
                    MediaConstants.SettingsListState.ENABLED));

            if (vehicleConfig != null) {
                boolean siriusxmPresence = vehicleConfig.getSiriusxmPresence();
                if (siriusxmPresence) {
                    settingsListItems.add(new SettingsListItem(
                            MediaConstants.SettingsCategoryId.SIRIUSXM_SETTINGS,
                            MediaConstants.SettingsListState.ENABLED));
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "vehicleConfig is null");
            }
        } else {
            TraceLog.log(Log.WARN, TAG,
                    "sourceStateInfo is null or settingPresenceList  is null or empty");
        }

        TraceLog.exitLog();
        return settingsListItems;
    }

    /**
     * @brief  Method to get siriusxm manage notifications setting list.
     * @return List :  Array list of type SiriusxmSettingsListItem.
     */
    public List<SiriusxmSettingsListItem> getAvailableNotificationSettings() {
        List<SiriusxmSettingsListItem> siriusxmNotificationItems = new ArrayList<>();
        SourceStateInfo sourceStateInfo = getMediaHmiData().getCurrentSourceStateData();
        if (sourceStateInfo != null) {
            siriusxmNotificationItems.add(new SiriusxmSettingsListItem(SiriusXmConstants
                    .SiriusxmNotificationSettings.ARTIST_SONG_NOTIFICATION, MediaConstants.SettingsListState
                    .ENABLED, SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_TYPE_BUTTON));
            siriusxmNotificationItems.add(new SiriusxmSettingsListItem(SiriusXmConstants
                    .SiriusxmNotificationSettings.MANAGE_ARTIST_SONG_NOTIFICATION, MediaConstants
                    .SettingsListState.ENABLED, SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_TYPE_NORMAL));
            siriusxmNotificationItems.add(new SiriusxmSettingsListItem(SiriusXmConstants
                    .SiriusxmNotificationSettings.SPORTS_NOTIFICATION, MediaConstants.SettingsListState
                    .ENABLED, SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_TYPE_BUTTON));
            siriusxmNotificationItems.add(new SiriusxmSettingsListItem(SiriusXmConstants
                    .SiriusxmNotificationSettings.MANAGE_SPORTS_NOTIFICATION, MediaConstants.SettingsListState
                    .ENABLED, SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_TYPE_NORMAL));
        }
        return siriusxmNotificationItems;
    }

    /**
     * @brief  Method to get artist and song notification enable status.
     * @return int : Enable or disable.
     */
    @Override
    public int getArtistSongNotificationStatus() {
        return getSiriusxmHmiServiceInterface().getAllArtistAndSongAlertStatus();
    }

    /**
     * @brief  Method to get sports notification enable status.
     * @return int : Enable or disable.
     */
    @Override
    public int getSportsNotificationStatus() {
        return getSiriusxmHmiServiceInterface().getAllSportsTeamAlertStatus();
    }

    /**
     * @brief  Method to get the block explicit status.
     * @return boolean : True if enabled, false if disabled.
     */
    public boolean getBlockExplicitStatus() {
        return getSiriusxmHmiData().getBlockExplicitStatus();
    }

    /**
     * @brief  Method to get the tune start status.
     * @return boolean : True if enabled, false if disabled.
     */
    public boolean getTuneStartStatus() {
        return getSiriusxmHmiData().getTuneStartStatus();
    }

    /**
     * @brief  Method to get the subscription status.
     * @return int : Status of the subscription
     */
    @Override
    public int getSubscriptionStatus() {
        return getSiriusxmHmiServiceInterface().getSubscriptionStatus();
    }

    /**
     * @brief  Method to get the subscription status.
     * @return int : Status of the subscription
     */
    @Override
    public int getSubscriptionStatusFromHmiData() {
        int subscriptionStatus;
        if (mSatModuleError) {
            subscriptionStatus = SiriusxmConstants.SubscriptionStatus.ERROR;
        } else {
            subscriptionStatus = getSiriusxmHmiData().getSubscriptionStatus();
        }
        return subscriptionStatus;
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
     * @brief Method used to enable all notifications.
     * @param disableOrEnable : Variable to store notification action.
     */
    @Override
    public void setAllNotifications(int disableOrEnable) {
        getSiriusxmHmiServiceInterface().setAllNotifications(disableOrEnable);
    }

    /**
     * @brief  Method used to get all notifications.
     * @return int : Status of the notification.
     */
    public int getAllNotifications() {
        return getSiriusxmHmiServiceInterface().getAllNotifications();
    }

    /**
     * @brief  Method to set all notification status from Hmidata.
     * @return boolean : True or False.
     */
    @Override
    public boolean getAllNotificationStatus() {
        return getSiriusxmHmiData().getAllNotificationStatus();
    }

    /**
     * @brief  Method to get sports notification status from Hmidata.
     * @return boolean : True or False.
     */
    @Override
    public boolean getSportsAlertStatus() {
        return getSiriusxmHmiData().getSportsNotificationStatus();
    }

    /**
     * @brief  Method to get sports notification status from Hmidata.
     * @return boolean : True or False.
     */
    @Override
    public boolean getSongArtistAlertStatus() {
        return getSiriusxmHmiData().getArtistSongNotificationStatus();
    }

    /**
     * @brief  Method used to get contact phone number.
     * @return int : Status of the event.
     */
    @Override
    public int getContactPhoneNumber() {
        return getSiriusxmHmiServiceInterface().getContactPhoneNumber();
    }

    /**
     * @brief  This method is called to get the Radio id.
     * @return String : The radio id be returned.
     */
    @Override
    public String getRadioId() {
        return getSiriusxmHmiServiceInterface().getRadioId();
    }

    /**
     * @brief Method to return the service state.
     * @return int : Service state.
     */
    @Override
    public int getServiceState() {
        int serviceState = getSiriusxmHmiServiceInterface().getServiceState();
        mLogUtility.info(SiriusxmHmiLogIds.MEDIA_HMI_SETTING_MODEL_SERVICE_STATE, serviceState);
        return serviceState;
    }

    /**
     * @brief  Method to get sports notification status from hmi data.
     * @return boolean : Status where the alert is enabled or disabled.
     */
    @Override
    public boolean getAllSportsAlertStatus() {
        return getSiriusxmHmiData().getSportsNotificationStatus();
    }

    /**
     * @brief  Method to get artist notification status from hmi data.
     * @return boolean : Status where the alert is enabled or disabled.
     */
    @Override
    public boolean getAllArtistAlertStatus() {
        return getSiriusxmHmiData().getArtistSongNotificationStatus();
    }

    /**
     * @brief  This method is called to get supportweb address.
     * @return int : The api status success or failure.
     */
    @Override
    public int getSupportWebAddress() {
        return getSiriusxmHmiServiceInterface().getSupportWebAddress();
    }

    /**
     * @brief  Method for get Active Phone.
     * @return String : Device Address.
     */
    public String getActivePhone() {
        return getSiriusxmHmiServiceInterface().getActivePhone();
    }

    /**
     * @brief To start dialing a number.
     * @param number :  Number to be dialed.
     * @param deviceId :  Device address à deviceData.getDeviceId().
     */
    @Override
    public void dial(String number, String deviceId) {
        getSiriusxmHmiServiceInterface().dial(number, deviceId);
    }

    /**
     * @brief This method returns the call is active or not.
     * @return boolean : call active or not (True/ false).
     */
    @Override
    public boolean isActiveCallAvailable() {
        return getSiriusxmHmiServiceInterface().isActiveCallAvailable();
    }

    /**
     * @brief  This method is called to add sport team to alerts.
     * @param  teamId   : Team id of the sports team.
     * @param  leagueId : League id of the sports team.
     * @param  state    : Notification disable or enable state.
     * @return Integer  : Status of the api call will be returned.
     */
    @Override
    public int addSportsTeamAlertState(int teamId, int leagueId, boolean state) {
        return getSiriusxmHmiServiceInterface().addSportsTeamAlertState(teamId, leagueId, state);
    }

    /**
     * @brief  Method to set the siriusxm manage notification coaching popup status.
     * @return boolean : Manage notification pop up status.
     */
    @Override
    public boolean getManageNotificationPopupStatus() {
        return getSiriusxmHmiData().getManageNotificationPopupStatus();
    }

    /**
     * @brief Method for get all volume levels
     * @param requestId : request Id
     */
    @Override
    public void getAllVolumeLevel(int requestId) {
        TraceLog.entryLog();
        getMediaHmiSettingsServiceInterface().getAllVolumeLevel(requestId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set volume adjustment value
     * @param volumeData : volume data
     */
    @Override
    public void setVolumeGroupVolLevel(VolumeData volumeData) {
        TraceLog.entryLog();
        getMediaHmiSettingsServiceInterface().setVolumeGroupVolLevel(volumeData);
        TraceLog.exitLog();
    }

    /**
     * @brief   Method to set volume adjustment value
     * @return  getArtistAndSongAlerts : getArtistAndSongAlerts
     */
    @Override
    public List<ArtistSongAlertInfo> getArtistAndSongAlerts() {
        return getSiriusxmHmiServiceInterface().getArtistAndSongAlerts();
    }

    /**
     * @brief  This method is called to tune channel with direction of knob.
     * @param  direction : HardKeyDirection next or previous.
     * @param  step      : Step size.
     * @return int       : Api call status success or fail.
     */
    @Override
    public void tuneChannelWithStep(int direction, int step) {
        getSiriusxmHmiServiceInterface().tuneLeftRight(direction,step);
    }

    /**
     * @brief Method to get next valid frequency on step.
     * @param direction : seek next/previous station.
     * @param mode : seek mode either through frequency  or PI.
     * @param startFrequencyKhz : starting frequency from which step need to be start.
     * @param stepSize : value of rotary for next/previous directions
     */
    @Override
    public void step(int direction, int mode, int startFrequencyKhz, int stepSize) {
        getRadioHmiServiceInterface().step(direction, mode, startFrequencyKhz, stepSize);
    }
}
