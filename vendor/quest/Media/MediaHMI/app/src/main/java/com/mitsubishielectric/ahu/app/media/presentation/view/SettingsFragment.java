/**
 * @file        SettingsFragment.java
 * @brief       This file contains the implementation of settings fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.PAGE_POSITION;

import android.os.Bundle;
import android.util.Log;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SettingsListItem;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SiriusxmSettingsListItem;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.ISettingPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SoundSettingAdjust;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation for SettingsFragment class.
 */
public abstract class SettingsFragment extends MediaBaseFragment implements ISettingsView, IBasePager {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store page position.
     */
    private int mPagePosition;

    /**
     * @brief SettingsFragment constructor
     */
    public SettingsFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to update settings view
     * @param  isRefresh : boolean refresh value.
     */
    public abstract void updateView(boolean isRefresh);

    /**
     * @brief Method to get setting presenter instance
     */
    public abstract ISettingPresenter getPresenter();

    /**
     * @brief Method to set sxm settings index
     */
    public abstract void setSxmSettingsIndex(int position);

    /**
     * @brief This method is used to navigate manage artist and song or mange sports notification.
     * @param clickFrom : It represent the navigate page is artist/sports.
     */
    public abstract void switchToManageNotification(int clickFrom);

    /**
     * @brief Method to get current source state info
     * @return SourceStateInfo : Current source state info
     */
    @Override
    public SourceStateInfo getCurrentSourceState() {
        return getPresenter().getCurrentSourceState();
    }

    /**
     * @brief  onCreate Method
     * @param savedInstanceState : object of Bundle
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onCreate(savedInstanceState);
        Bundle bundle = getArguments();
        if (bundle != null) {
            mPagePosition = bundle.getInt(PAGE_POSITION);
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_FRAGMENT_ON_CREATE,
                SettingsFragment.class.getSimpleName() + mPagePosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show or hide media tab.
     */
    public void showHideMediaTab(boolean status) {
        Fragment fragment = getParentFragment();
        TraceLog.log(Log.INFO, TAG, "showHideMediaTab" + status);
        if (fragment instanceof MediaFragment) {
            if (((MediaFragment) fragment).getCurrentTabIndex() == MediaConstants.TabIndex.SETTINGS) {
                ((MediaFragment) fragment).showHideMediaTab(status);
            }
        }
    }

    /**
     * @brief Method to switch multi page tab.
     * @param position : Tab position.
     */
    public void switchTab(int position) {
        TraceLog.entryLog();
        Fragment fragment = getParentFragment();
        if (fragment instanceof MediaFragment) {
            ((MediaFragment) fragment).switchTab(position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Speed Adjusted Volume Setting.
     * @return int : Speed Adjusted Vol Setting.
     */
    @Override
    public int getSpeedAdjustedVolSetting() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getSpeedAdjustedVolSetting();
    }

    /**
     * @brief Method to set Speed Adjusted Vol Setting.
     * @param  status : Speed Adjusted Vol Setting.
     */
    @Override
    public void setSpeedAdjustedVolSetting(int status) {
        TraceLog.entryLog();
        getPresenter().setSpeedAdjustedVolSetting(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Surround Sound Setting.
     * @return int : Surround Sound Setting.
     */
    @Override
    public int getSurroundSoundSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getSurroundSoundSettings();
    }

    /**
     * @brief Method to set Surround Sound Setting.
     * @param status : Surround Sound Setting.
     */
    @Override
    public void setSurroundSoundSettings(int status) {
        TraceLog.entryLog();
        getPresenter().setSurroundSoundSettings(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the Balance/Fade settings.
     * @param balanceFadeValue : Balance/Fade values.
     */
    @Override
    public void setBalanceFadeSettings(BalanceFadeValues balanceFadeValue) {
        TraceLog.entryLog();
        getPresenter().setBalanceFadeSettings(balanceFadeValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Balance/Fade settings.
     * @return BalanceFadeValues : Balance/Fade value.
     */
    @Override
    public BalanceFadeValues getBalanceFadeSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getBalanceFadeSettings();
    }

    /**
     * @brief Method to set auto radio settings status.
     * @param settingsStatus : auto radio settings status.
     */
    @Override
    public void setAutoRadioSettings(int settingsStatus) {
        TraceLog.entryLog();
        getPresenter().setAutoRadioSettings(settingsStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get auto radio status settings.
     */
    @Override
    public int getAutoRadioSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getAutoRadioSettings();
    }

    /**
     * @brief Method to set Loudness settings status
     * @param loudnessSettingsStatus : loudness settings status
     */
    @Override
    public void setLoudnessSettings(int loudnessSettingsStatus) {
        TraceLog.entryLog();
        getPresenter().setLoudnessSettings(loudnessSettingsStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get loudness status settings
     */
    @Override
    public int getLoudnessSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getLoudnessSettings();
    }

    /**
     * @brief Method to set radio off with door settings status.
     * @param settingsStatus : radio off with door settings status.
     */
    @Override
    public void setRadioOffWithDoorSettings(int settingsStatus) {
        TraceLog.entryLog();
        getPresenter().setRadioOffWithDoorSettings(settingsStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get radio off with door settings status.
     * @return int : radio off with door settings status.
     */
    @Override
    public int getRadioOffWithDoorSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getRadioOffWithDoorSettings();
    }

    /**
     * @brief Method for get all volume levels
     * @param requestId : request Id
     */
    @Override
    public void getAllVolumeLevel(int requestId) {
        TraceLog.entryLog();
        getPresenter().getAllVolumeLevel(requestId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set volume adjustment value
     * @param volumeData : volume data
     */
    @Override
    public void setVolumeGroupVolLevel(VolumeData volumeData) {
        TraceLog.entryLog();
        getPresenter().setVolumeGroupVolLevel(volumeData);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set auto play settings status.
     * @param autoPlayStatus : Auto play settings status.
     */
    @Override
    public void setAutoPlaySettings(int autoPlayStatus) {
        TraceLog.entryLog();
        getPresenter().setAutoPlaySettings(autoPlayStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get auto play settings status.
     * @return int : Auto play status.
     */
    @Override
    public int getAutoPlaySettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getAutoPlaySettings();
    }

    /**
     * @brief Method to get aux volume offset.
     * @return int : Aux volume offset.
     */
    @Override
    public int getAuxVolOffsetSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getAuxVolOffsetSettings();
    }

    /**
     * @brief Method to set aux volume offset
     * @param auxVolOffset : aux volume offset
     */
    @Override
    public void setAuxVolOffsetSettings(SoundSettingAdjust auxVolOffset) {
        TraceLog.entryLog();
        getPresenter().setAuxVolOffsetSettings(auxVolOffset);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get equalizer values
     * @return EqualizerValues : equalizer values
     */
    @Override
    public EqualizerValues getEqualizerSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getEqualizerSettings();
    }

    /**
     * @brief Method to set equalizer bass value
     * @param bassSettings : bass adjust value
     */
    @Override
    public void setEqualizerBassSettings(SoundSettingAdjust bassSettings) {
        TraceLog.entryLog();
        getPresenter().setEqualizerBassSettings(bassSettings);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set equalizer middle value
     * @param middleSettings : middle adjust value
     */
    @Override
    public void setEqualizerMiddleSettings(SoundSettingAdjust middleSettings) {
        TraceLog.entryLog();
        getPresenter().setEqualizerMiddleSettings(middleSettings);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set equalizer treble value
     * @param trebleSettings : treble adjust value
     */
    @Override
    public void setEqualizerTrebleSettings(SoundSettingAdjust trebleSettings) {
        TraceLog.entryLog();
        getPresenter().setEqualizerTrebleSettings(trebleSettings);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get available browsing categories
     * @return List : Array of type SettingsListItem
     */
    public List<SettingsListItem> getAvailableSettingsListCategory() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getAvailableSettingsListCategory();
    }

    /**
     * @brief This method is called to play confirmation tone.
     * @param toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        getPresenter().playConfirmationTone(toneType);
    }

    /**
     * @brief Method to remove the notification of corresponding artist or song.
     * @param index : Index of the artist or song.
     */
    @Override
    public void removeArtistAndSongAlert(int index) {
        TraceLog.entryLog();
        getPresenter().removeArtistAndSongAlert(index);
        TraceLog.exitLog();

    }

    /**
     * @brief Method to enable notifications for artist and songs.
     * @param  disableOrEnable : Int constant for point the operation enable or disable.
     * @return int             : Status of the api call will be returned.
     */
    @Override
    public int enablArtistAndSongAlertAll(int disableOrEnable) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().enablArtistAndSongAlertAll(disableOrEnable);
    }

    /**
     * @brief Method to enable notifications for sports teams.
     * @param  teamId : Team id
     * @param  leagueId  :  Id of league.
     */
    @Override
    public int enableOrDisableTeamSportsAlerts(int teamId, int leagueId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().enableOrDisableTeamSportsAlerts(teamId, leagueId);
    }

    /**
     * @brief Method to get the list of items enabled for sports notification.
     */
    @Override
    public void getSportsAlerts() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        getPresenter().getSportsAlerts();
    }

    /**
     * @brief Method to get parking  status.
     */
    public int getParkingStatus(int judgementType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getParkingStatus(judgementType);
    }

    /**
     * @brief  Method for  adding new team to alert list
     * @param  sportsTeamAlertInfo   : Object of SportsTeamAlertInfo.
     * @param  position              : Selected position.
     * @return SportsTeamAlertInfo  : team info.
     */
    @Override
    public int addNewSportsTeamAlerts(SportsTeamAlertInfo sportsTeamAlertInfo, int position) {
        return getPresenter().addNewSportsTeamAlerts(sportsTeamAlertInfo, position);
    }

    /**
     * @brief Method to get the list leagues.
     */
    @Override
    public void getSportsLeagueList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        getPresenter().getSportsLeagueList();
    }

    /**
     * @brief Method to get the list of teams of selected league.
     * @param leagueId : Id of selected league
     */
    @Override
    public void getSportsLeagueTeamList(int leagueId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        getPresenter().getSportsLeagueTeamList(leagueId);
    }

    /**
     * @brief Method to remove an item from the adapter.
     * @param teamId    : Id of the team.
     * @param leagueId  : Id of the league.
     * @param position  : Selected position.
     */
    @Override
    public int removeSportsTeamAlert(int teamId, int leagueId, int position) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().removeSportsTeamAlert(teamId, leagueId, position);

    }

    /**
     * @brief Method to enable notifications for sports.
     * @param enableStatus : Int constant for point the operation enable or disable.
     */
    @Override
    public int enableSportsAlert(int enableStatus) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().enableSportsAlert(enableStatus);

    }

    /**
     * @brief Method to enable or disable tune Start.
     * @param status : True to enable and false to disable.
     */
    @Override
    public void setTuneStart(boolean status) {
        TraceLog.entryLog();
        getPresenter().setTuneStart(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to enable or disable block explicit settings.
     * @param status : True to enable and false to disable.
     */
    @Override
    public void setBlockExplicit(boolean status) {
        TraceLog.entryLog();
        getPresenter().setBlockExplicit(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the block explicit status.
     * @return boolean : Returns true if enabled or false if disabled.
     */
    @Override
    public boolean getBlockExplicitStatus() {
        return getPresenter().getBlockExplicitStatus();
    }

    /**
     * @brief Method to get the tune start status.
     * @return boolean : Returns true if enabled or false if disabled.
     */
    @Override
    public boolean getTuneStartStatus() {
        return getPresenter().getTuneStartStatus();
    }

    /**
     * @brief Method to get siriusxm manage notifications setting list.
     * @return List : Array list of type SiriusxmSettingsListItem.
     */
    @Override
    public List<SiriusxmSettingsListItem> getAvailableNotificationSettings() {
        return getPresenter().getAvailableNotificationSettings();
    }

    /**
     * @brief Method to set multi page tab visibility.
     * @param visibility : Tab visibility.
     */
    public void setMediaTabVisibility(boolean visibility) {
        TraceLog.entryLog();
        Fragment fragment = getParentFragment();
        if (fragment instanceof MediaFragment) {
            MediaFragment mediaFragment = (MediaFragment) fragment;
            int tabIndex = mediaFragment.getCurrentTabIndex();
            if (tabIndex == MediaConstants.TabIndex.SETTINGS) {
                mediaFragment.showHideMediaTab(visibility);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get artist and song notification enable status.
     * @return int : Enable or disable.
     */
    @Override
    public int getArtistSongNotificationStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getArtistSongNotificationStatus();
    }

    /**
     * @brief Method to get sports notification enable status.
     * @return int : Enable or disable.
     */
    @Override
    public int getSportsNotificationStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getSportsNotificationStatus();
    }

    /**
     * @brief Method used to enable all notifications.
     * @param disableOrEnable : Variable to store notification action.
     */
    @Override
    public void setAllNotifications(int disableOrEnable) {
        TraceLog.entryLog();
        getPresenter().setAllNotifications(disableOrEnable);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the current selected fragment.
     * @param selectedFragment : Current selected fragment.
     */
    @Override
    public void setCurrentFragment(int selectedFragment) {
        TraceLog.entryLog();
        getPresenter().setCurrentFragment(selectedFragment);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current selected fragment.
     * @return int : Current selected fragment.
     */
    @Override
    public int getCurrentFragment() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getCurrentFragment();

    }

    /**
     * @brief Method to get the block explicit status.
     * @return int : Api call status.
     */
    @Override
    public int getBlockExplicit() {
        return getPresenter().getBlockExplicit();
    }

    /**
     * @brief Method to get the tune start status.
     * @return int : Api call status.
     */
    @Override
    public int getTuneStart() {
        return getPresenter().getTuneStart();
    }

    /**
     * @brief Method to get the subscription status.
     * @return int : Status of the subscription
     */
    @Override
    public int getSubscriptionStatus() {
        return getPresenter().getSubscriptionStatus();
    }

    /**
     * @brief Method to get the subscription status.
     * @return int : Status of the subscription
     */
    @Override
    public int getSubscriptionStatusFromHmi() {
        return getPresenter().getSubscriptionStatusFromHmi();
    }

    /**
     * @brief This method is used to show the subscription modal popup.
     * @return int : Status of the api call.
     */
    @Override
    public int showSubscriptionModal() {
        return getPresenter().showSubscriptionModal();
    }

    /**
     * @brief Method used to get all notifications.
     * @return int : Status of the notification.
     */
    public int getAllNotifications() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getAllNotifications();
    }

    /**
     * @brief Method to get all notification status from Hmidata.
     * @return boolean :True or False.
     */
    @Override
    public boolean getAllNotificationStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getAllNotificationStatus();
    }

    /**
     * @brief Method to get sports notification status from hmi data.
     * @return boolean : Status where the alert is enabled or disabled.
     */
    @Override
    public boolean getAllSportsAlertStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getAllSportsAlertStatus();
    }

    /**
     * @brief Method to get artist notification status from hmi data.
     * @return boolean : Status where the alert is enabled or disabled.
     */
    @Override
    public boolean getAllArtistAlertStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getAllArtistAlertStatus();
    }

    /**
     * @brief Method to get sports notification status from Hmidata.
     * @return boolean :True or False.
     */
    @Override
    public boolean getSportsAlertStatus() {
        return getPresenter().getSportsAlertStatus();
    }

    /**
     * @brief Method to get sports notification status from Hmidata.
     * @return boolean :True or False.
     */
    @Override
    public boolean getSongArtistAlertStatus() {
        return getPresenter().getSongArtistAlertStatus();
    }

    /**
     * @brief Method used to get contact phone number.
     * @return int : Status of the event.
     */
    @Override
    public int getContactPhoneNumber() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getContactPhoneNumber();
    }

    /**
     * @brief This method is called to get the Radio id.
     * @return String : The radio id be returned.
     */
    @Override
    public String getRadioId() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getPresenter().getRadioId();
    }

    /**
     * @brief This method is called to get supportweb address.
     * @return int : The api status success or failure.
     */
    @Override
    public int getSupportWebAddress() {
        return getPresenter().getSupportWebAddress();
    }

    /**
     * @brief Method for get Active Phone.
     * @return String : Device Address.
     */
    @Override
    public String getActivePhone() {
        return getPresenter().getActivePhone();
    }

    /**
     * @brief To start dialing a number.
     * @param number :  Number to be dialed.
     * @param deviceId :  Device address à deviceData.getDeviceId().
     */
    @Override
    public void dial(String number, String deviceId) {
        getPresenter().dial(number, deviceId);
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
        return getPresenter().isSettingAbsent(setting);
    }

    /**
     * @brief This method returns the call is active or not.
     * @return boolean : call active or not (True/ false).
     */
    @Override
    public boolean isActiveCallAvailable() {
        return getPresenter().isActiveCallAvailable();
    }

    /**
     * @brief This method is called to add sport team to alerts.
     * @param  teamId   : Team id of the sports team.
     * @param  leagueId : League id of the sports team.
     * @param  state    : Notification disable or enable state.
     * @return Integer  : Status of the api call will be returned.
     */
    @Override
    public int addSportsTeamAlertState(int teamId, int leagueId, boolean state) {
        return getPresenter().addSportsTeamAlertState(teamId, leagueId, state);
    }

    /**
     * @brief  Method to set tab position to reload fragment in view pager
     */
    @Override
    public void setPagePosition(int pagePosition) {
        TraceLog.entryLog();
        mPagePosition = pagePosition;
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_FRAGMENT_SET_PAGE_POS,
                SettingsFragment.class.getSimpleName() + mPagePosition);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get page position
     * @return Integer page position
     */
    @Override
    public int getPagePosition() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_FRAGMENT_GET_PAGE_POS,
                SettingsFragment.class.getSimpleName() + mPagePosition);
        TraceLog.exitLog();
        return mPagePosition;
    }

    /**
     * @brief Function to notify surround sound availablity.
     * @param isEnabled : integer surround sound is enabled or not.
     */
    @Override
    public void onSurroundSoundAvailabilityChange(boolean isEnabled) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTING_SURROUND_AVAILABLE_STATUS, isEnabled);
        updateView(true);
        TraceLog.exitLog();
    }
}