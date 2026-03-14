/**
 * @file        SettingsPresenterImpl.java
 * @brief       This file contains the settings presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.SettingsListItem;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SiriusxmSettingsListItem;
import com.mitsubishielectric.ahu.app.media.domain.model.ISettingsModel;
import com.mitsubishielectric.ahu.app.media.domain.model.SettingsModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISettingsView;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SoundSettingAdjust;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LeagueInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation of SettingsPresenterImpl class.
 */
public class SettingsPresenterImpl extends MediaBasePresenterImpl implements ISettingPresenter {

    /**
     * variable store object of ISettingsView
     */
    private ISettingsView mSettingView;

    /**
     * variable store object of ISettingsModel
     */
    private ISettingsModel mSettingsModel;

    /**
     * @brief SettingsPresenterImpl constructor
     * @param settingView : object of ISettingsView
     */
    public SettingsPresenterImpl(ISettingsView settingView) {
        mSettingView = settingView;
        mSettingsModel = new SettingsModelImpl(this);
        initBasePresenter(mSettingView, mSettingsModel);
    }

    /**
     * @brief Method to get the Balance/Fade settings.
     * @return BalanceFadeValues: Balance/Fade value
     */
    @Override
    public BalanceFadeValues getBalanceFadeSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getBalanceFadeSettings();
    }

    /**
     * @brief Method to set the Balance/Fade settings.
     * @param balanceFadeValue : Balance/Fade values
     */
    @Override
    public void setBalanceFadeSettings(BalanceFadeValues balanceFadeValue) {
        TraceLog.entryLog();
        mSettingsModel.setBalanceFadeSettings(balanceFadeValue);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to stop the station seek. When this method is called
     *        seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    @Override
    public int stopSeek() {
        return mSettingsModel.stopSeek();
    }

    /**
     * @brief Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    @Override
    public boolean getSeekProgress() {
        return mSettingsModel.getSeekProgress();
    }

    /**
     * @brief Method to request stop fast seek.
     */
    @Override
    public void stopTuneScan() {
        TraceLog.entryLog();
        mSettingsModel.stopTuneScan();
        TraceLog.exitLog();

    }

    /**
     * @brief Method to get the seek progress.
     * @return boolean : status of the fast seek.
     */
    @Override
    public boolean getFastSeekProgress() {
        return mSettingsModel.getFastSeekProgress();
    }

    /**
     * @brief Method handles the BalanceFadeChange notification.
     * @param balanceFadeValue : Balance/Fade values
     */
    @Override
    public void onNotifyBalanceFadeChange(BalanceFadeValues balanceFadeValue) {
        TraceLog.entryLog();
        mSettingView.onNotifyBalanceFadeChange(balanceFadeValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Speed Adjusted Vol Setting
     * @return int: Speed Adjusted Vol Setting
     */
    @Override
    public int getSpeedAdjustedVolSetting() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getSpeedAdjustedVolSetting();
    }

    /**
     * @brief Method to set Speed Adjusted Vol Setting
     * @param status : Speed Adjusted Vol Setting
     */
    @Override
    public void setSpeedAdjustedVolSetting(int status) {
        TraceLog.entryLog();
        mSettingsModel.setSpeedAdjustedVolSetting(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method handles the SpeedAdjustedVol notification.
     * @param status : Speed Adjusted Vol Setting
     */
    @Override
    public void onNotifySpeedAdjustedVolumeChange(int status) {
        TraceLog.entryLog();
        mSettingView.onNotifySpeedAdjustedVolumeChange(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Surround Sound Setting
     * @return int: Surround Sound Setting
     */
    @Override
    public int getSurroundSoundSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getSurroundSoundSettings();
    }

    /**
     * @brief Method to set Surround Sound Setting
     * @param status : Surround Sound Setting
     */
    @Override
    public void setSurroundSoundSettings(int status) {
        TraceLog.entryLog();
        mSettingsModel.setSurroundSoundSettings(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method handles the SurroundSound notification.
     * @param status : Surround Sound settings
     */
    @Override
    public void onNotifySurroundSoundChange(int status) {
        TraceLog.entryLog();
        mSettingView.onNotifySurroundSoundChange(status);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to set equalizer bass Settings status
     * @param level : contains key event and current equalizer level
     */
    @Override
    public void setEqualizerBassSettings(SoundSettingAdjust level) {
        TraceLog.entryLog();
        mSettingsModel.setEqualizerBassSettings(level);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set equalizer middle Settings status
     * @param level : contains key event and current equalizer level
     */
    @Override
    public void setEqualizerMiddleSettings(SoundSettingAdjust level) {
        TraceLog.entryLog();
        mSettingsModel.setEqualizerMiddleSettings(level);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set equalizer Treble Settings status
     * @param level : contains key event and current equalizer level
     */
    @Override
    public void setEqualizerTrebleSettings(SoundSettingAdjust level) {
        TraceLog.entryLog();
        mSettingsModel.setEqualizerTrebleSettings(level);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get equalizer settings values
     * @return EqualizerValues: current value of Bass,Middle,Treble
     */
    @Override
    public EqualizerValues getEqualizerSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getEqualizerSettings();
    }

    /**
     * @brief Method to set aux volume offset value
     * @param  auxVolOffset : current value volume offset along with key event
     */
    @Override
    public void setAuxVolOffsetSettings(SoundSettingAdjust auxVolOffset) {
        TraceLog.entryLog();
        mSettingsModel.setAuxVolOffsetSettings(auxVolOffset);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get aux volume offset value
     * @return int: current volume offset value
     */
    @Override
    public int getAuxVolOffsetSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getAuxVolOffsetSettings();
    }

    /**
     * @brief Callback method to notify Equalizer status
     * @param equalizerVal : Equalizer Value
     */
    @Override
    public void onNotifyEqualizerStatus(EqualizerValues equalizerVal) {
        TraceLog.entryLog();
        mSettingView.onNotifyEqualizerStatus(equalizerVal);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify AuxVolOffsetStatus
     * @param auxVolOffset : Aux Volume Offset
     */
    @Override
    public void onNotifyAuxVolumeOffsetStatus(int auxVolOffset) {
        TraceLog.entryLog();
        mSettingView.onNotifyAuxVolumeOffsetStatus(auxVolOffset);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify source change
     * @param sourceStateInfo : current source state
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mSettingView.onNotifySourceStateChange(sourceStateInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set auto radio settings status
     * @param settingsStatus : auto radio settings status
     */
    @Override
    public void setAutoRadioSettings(int settingsStatus) {
        mSettingsModel.setAutoRadioSettings(settingsStatus);
    }

    /**
     * @brief Method to get the auto radio settings status.
     * @return int:auto radio settings status
     */
    @Override
    public int getAutoRadioSettings() {
        return mSettingsModel.getAutoRadioSettings();
    }

    /**
     * @brief Method to set loudness settings status
     * @param loudnessSettingsStatus : loudness settings status
     */
    @Override
    public void setLoudnessSettings(int loudnessSettingsStatus) {
        mSettingsModel.setLoudnessSettings(loudnessSettingsStatus);
    }

    /**
     * @brief Method to get the loudness settings status.
     * @return int:loudness settings status
     */
    @Override
    public int getLoudnessSettings() {
        return mSettingsModel.getLoudnessSettings();
    }

    /**
     * @brief Method to set radio off with door settings status
     * @param settingsStatus : radio off with door settings status
     */
    @Override
    public void setRadioOffWithDoorSettings(int settingsStatus) {
        mSettingsModel.setRadioOffWithDoorSettings(settingsStatus);
    }

    /**
     * @brief Method to get the auto radio settings status.
     * @return int:auto radio settings status
     */
    @Override
    public int getRadioOffWithDoorSettings() {
        return mSettingsModel.getRadioOffWithDoorSettings();
    }

    /**
     * @brief Method to set auto play settings status
     * @param autoPlayStatus : auto play settings status
     */
    @Override
    public void setAutoPlaySettings(int autoPlayStatus) {
        mSettingsModel.setAutoPlaySettings(autoPlayStatus);
    }

    /**
     * @brief Method to get the auto play settings status.
     * @return int:auto play settings status
     */
    @Override
    public int getAutoPlaySettings() {
        return mSettingsModel.getAutoPlaySettings();
    }

    /**
     * @brief Method to get audio settings available status.
     * @param setting : setting item.
     * @return boolean : audio settings available status.
     */
    public boolean isSettingAbsent(int setting) {
        return mSettingsModel.isSettingAbsent(setting);
    }

    /**
     * @brief Method to request skip
     * @param direction : skip direction(NEXT/PREV)
     * @param skipCount : skip count
     */
    @Override
    public void skip(int direction, int skipCount) {
        mSettingsModel.skip(direction, skipCount);
    }

    /**
     * @brief Method to notify the auto play settings status.
     * @param autoPlayStatus : auto play status setting
     */
    @Override
    public void onNotifyAutoPlayStatus(int autoPlayStatus) {
        TraceLog.entryLog();
        mSettingView.onNotifyAutoPlayStatus(autoPlayStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the auto radio settings status.
     * @param autoRadioStatus : auto radio on settings status
     */
    @Override
    public void onNotifyAutoRadioStatus(int autoRadioStatus) {
        TraceLog.entryLog();
        mSettingView.onNotifyAutoRadioStatus(autoRadioStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the radio off with door settings status.
     * @param radioOffWithDoorStatus : radio off with door settings status
     */
    @Override
    public void onNotifyRadioOffWithDoorStatus(int radioOffWithDoorStatus) {
        TraceLog.entryLog();
        mSettingView.onNotifyRadioOffWithDoorStatus(radioOffWithDoorStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove the notification of corresponding artist or song.
     * @param index : Index of the artist or song.
     */
    @Override
    public void removeArtistAndSongAlert(int index) {
        TraceLog.entryLog();
        mSettingsModel.removeArtistAndSongAlert(index);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to enable notifications for artist and songs.
     * @param  disableOrEnable : Int constant for point the operation enable or disable.
     * @return int : Status of the api call will be returned.
     */
    @Override
    public int enablArtistAndSongAlertAll(int disableOrEnable) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.enablArtistAndSongAlertAll(disableOrEnable);
    }

    /**
     * @brief Method to get the list of items enabled for sports notification.
     * @return int : Status of api call.
     */
    @Override
    public int getSportsAlerts() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getSportsAlerts();
    }

    /**
     * @brief Method to enable notifications for sports teams.
     * @param  teamId : Team id
     * @param  leagueId : Id of league.
     */
    @Override
    public int enableOrDisableTeamSportsAlerts(int teamId, int leagueId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.enableOrDisableTeamSportsAlerts(teamId, leagueId);
    }

    /**
     * @brief Method to get the list leagues.
     * @return int : Status of api call.
     */
    @Override
    public int getSportsLeagueList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getSportsLeagueList();
    }

    /**
     * @brief Method to get parking  status.
     */
    public int getParkingStatus(int judgementType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getParkingStatus(judgementType);
    }

    /**
     * @brief Method to get the list of teams in particular league.
     * @param  leagueId : Id of selected league.
     * @return int : Status of api call.
     */
    @Override
    public int getSportsLeagueTeamList(int leagueId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getSportsLeagueTeamList(leagueId);
    }

    /**
     * @brief  Method for  adding new team to alert list
     * @param  sportsTeamAlertInfo  : Sports team info.
     * @param  position             : Selected position.
     * @return int                  : Status of api call.
     */
    @Override
    public int addNewSportsTeamAlerts(SportsTeamAlertInfo sportsTeamAlertInfo, int position) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.addNewSportsTeamAlerts(sportsTeamAlertInfo, position);
    }

    /**
     * @brief  Method to remove the notification of corresponding sports team.
     * @param  index     : Index of the sports team.
     * @param  leagueId : Sports team league id.
     * @param  position : Selected position.
     * @return int      : Status of api call.
     */
    @Override
    public int removeSportsTeamAlert(int index, int leagueId, int position) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.removeSportsTeamAlert(index, leagueId, position);

    }

    /**
     * @brief Method to enable notifications for sports.
     * @param  enableStatus : Int constant for point the operation enable or disable.
     * @return int : Status of api call.
     */
    @Override
    public int enableSportsAlert(int enableStatus) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.enableSportsAlert(enableStatus);

    }

    /**
     * @brief Method to enable or disable tune Start.
     * @param status : True to enable and false to disable.
     */
    @Override
    public void setTuneStart(boolean status) {
        TraceLog.entryLog();
        mSettingsModel.setTuneStart(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to enable or disable block explicit settings.
     * @param status : True to enable and false to disable.
     */
    @Override
    public void setBlockExplicit(boolean status) {
        TraceLog.entryLog();
        mSettingsModel.setBlockExplicit(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the block explicit status.
     * @return int : Api call status.
     */
    @Override
    public int getBlockExplicit() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getBlockExplicit();
    }

    /**
     * @brief Method to get the tune start status.
     * @return int : Api call status.
     */
    @Override
    public int getTuneStart() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getTuneStart();
    }

    /**
     * @brief Method to get siriusxm manage notification setting list.
     * @return List :  Array list of type SiriusxmSettingsListItem.
     */
    public List<SiriusxmSettingsListItem> getAvailableNotificationSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getAvailableNotificationSettings();
    }

    /**
     * @brief Method to get available browsing categories.
     * @return {@List of SettingsListItem} : Array list of type SettingsListItem.
     */
    public List<SettingsListItem> getAvailableSettingsListCategory() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getAvailableSettingsListCategory();
    }

    /**
     * @brief Method to get artist and song notification enable status.
     * @return int : Enable or disable.
     */
    @Override
    public int getArtistSongNotificationStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getArtistSongNotificationStatus();
    }

    /**
     * @brief Method to get sports notification enable status.
     * @return int : Enable or disable.
     */
    @Override
    public int getSportsNotificationStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getSportsNotificationStatus();
    }

    /**
     * @brief This method will notify when the block explicit status.
     * @param status : The object containing the current block explicit value.
     */
    @Override
    public void onNotifyFamilySafe(boolean status) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mSettingView.onNotifyFamilySafe(status);
    }

    /**
     * @brief This method will notify when the tune start value status.
     * @param status : The object containing the current tune start value.
     */
    @Override
    public void onNotifyTuneStart(boolean status) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mSettingView.onNotifyTuneStart(status);
    }

    /**
     * @brief Method to get the block explicit status.
     * @return boolean : True if enabled, false if disabled.
     */
    public boolean getBlockExplicitStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getBlockExplicitStatus();
    }

    /**
     * @brief Method to get the tune start status.
     * @return boolean : True if enabled, false if disabled.
     */
    public boolean getTuneStartStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getTuneStartStatus();
    }

    /**
     * @brief Method to get the subscription status.
     * @return int : Status of the subscription
     */
    @Override
    public int getSubscriptionStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getSubscriptionStatus();
    }

    /**
     * @brief Method to get the subscription status from Hmi data.
     * @return int : Status of the subscription
     */
    @Override
    public int getSubscriptionStatusFromHmi() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getSubscriptionStatusFromHmiData();
    }

    /**
     * @brief This method is used to show the subscription modal popup.
     * @return int : Status of the api call.
     */
    @Override
    public int showSubscriptionModal() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.showSubscriptionModal();
    }

    /**
     * @brief Method used to enable all notifications.
     * @param disableOrEnable : Variable to store notification action.
     */
    @Override
    public void setAllNotifications(int disableOrEnable) {
        TraceLog.entryLog();
        mSettingsModel.setAllNotifications(disableOrEnable);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will receive all notification event.
     * @param  notificationStatus : The notification are enabled or not.
     */
    @Override
    public void onNotifyAllNotificationStatus(boolean notificationStatus) {
        TraceLog.entryLog();
        mSettingView.onNotifyAllNotificationStatus(notificationStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will receive all  artist and song notification event.
     * @param  areArtistSongAlertsEnabled : The notification are enabled or not.
     */
    @Override
    public void onNotifyAllArtistSongAlertStatus(boolean areArtistSongAlertsEnabled) {
        mSettingView.onNotifyAllArtistSongAlertStatus(areArtistSongAlertsEnabled);
    }

    /**
     * @brief This method will receive all sports notification event.
     * @param  sportAlertsEnabled : The notification are enabled or not.
     */
    @Override
    public void onNotifyAllSportsTeamAlertStatus(boolean sportAlertsEnabled) {
        mSettingView.onNotifyAllSportsTeamAlertStatus(sportAlertsEnabled);
    }

    /**
     * @brief This method will notify the team list having sports alert.
     * @param list : List of team having sports alerts.
     */
    @Override
    public void onNotifyFavouriteSportsTeamList(List<SportsTeamAlertInfo> list) {
        TraceLog.entryLog();
        mSettingView.onNotifyFavouriteSportsTeamList(list);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify the list of team for a particular league.
     * @param list : League team list.
     * @param leagueId :Id of a league.
     */
    @Override
    public void onNotifySportsTeamListForLeague(int leagueId, List<SportsTeamAlertInfo> list) {
        mSettingView.onNotifySportsTeamListForLeague(leagueId, list);
    }

    /**
     * @brief This method will notify the list of leagues.
     * @param list : Sports league list.
     */
    @Override
    public void onNotifySportsLeagueList(List<LeagueInfo> list) {
        mSettingView.onNotifySportsLeagueList(list);
    }

    /**
     * @brief Method used to get all notifications.
     * @return int : Status of the notification.
     */
    public int getAllNotifications() {
        return mSettingsModel.getAllNotifications();
    }

    /**
     * @brief Method to set all notification status from Hmidata.
     * @return boolean :True or False.
     */
    @Override
    public boolean getAllNotificationStatus() {
        return mSettingsModel.getAllNotificationStatus();
    }

    /**
     * @brief Method to get sports notification status from Hmidata.
     * @return boolean :True or False.
     */
    @Override
    public boolean getSportsAlertStatus() {
        return mSettingsModel.getSportsAlertStatus();
    }

    /**
     * @brief Method to get sports notification status from Hmidata.
     * @return boolean :True or False.
     */
    @Override
    public boolean getSongArtistAlertStatus() {
        return mSettingsModel.getSongArtistAlertStatus();
    }

    /**
     * @brief This method will parking status
     * @param judgementType : Sports league list
     */
    @Override
    public void onNotifyParkingStatus(int judgementType, int judgementState) {
        mSettingView.onNotifyParkingStatus(judgementType, judgementState);
    }

    /**
     * @brief Method used to get contact phone number.
     * @return int : Status of the event.
     */
    @Override
    public int getContactPhoneNumber() {
        return mSettingsModel.getContactPhoneNumber();
    }

    /**
     * @brief This method is called to notify support contact number.
     * @param value : String value returned from the service.
     */
    @Override
    public void onNotifyContactPhoneNumber(String value) {
        mSettingView.onNotifyContactPhoneNumber(value);
    }

    /**
     * @brief This method is called to get the Radio id.
     * @return String : The radio id be returned.
     */
    @Override
    public String getRadioId() {
        return mSettingsModel.getRadioId();
    }

    /**
     * @brief Method to return the service state.
     * @return int : Service state.
     */
    @Override
    public int getServiceState() {
        return mSettingsModel.getServiceState();
    }

    /**
     * @brief Method to get sports notification status from hmi data.
     * @return boolean : Status where the alert is enabled or disabled.
     */
    @Override
    public boolean getAllSportsAlertStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getAllSportsAlertStatus();
    }

    /**
     * @brief Method to get artist notification status from hmi data.
     * @return boolean : Status where the alert is enabled or disabled.
     */
    @Override
    public boolean getAllArtistAlertStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getAllArtistAlertStatus();
    }

    /**
     * @brief This method is called to get supportweb address.
     * @return int : The api status success or failure.
     */
    @Override
    public int getSupportWebAddress() {
        return mSettingsModel.getSupportWebAddress();
    }

    /**
     * @brief This method is called to notify support web address.
     * @param webAddress : Customer care web address.
     */
    @Override
    public void notifySupportWebAddress(String webAddress) {
        TraceLog.entryLog();
        mSettingView.notifySupportWebAddress(webAddress);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get Active Phone.
     * @return String : Device Address.
     */
    public String getActivePhone() {
        return mSettingsModel.getActivePhone();
    }

    /**
     * @brief To start dialing a number.
     * @param number :  Number to be dialed.
     * @param deviceId :  Device address à deviceData.getDeviceId().
     */
    @Override
    public void dial(String number, String deviceId) {
        mSettingsModel.dial(number, deviceId);
    }

    /**
     * @brief Call status notification.
     * @param callActive : True if call is active.
     */
    @Override
    public void notifyCallStatusChanged(boolean callActive) {
        mSettingView.notifyCallStatusChanged(callActive);
    }

    /**
     * @brief This method returns the call is active or not.
     * @return boolean : call active or not (True/ false).
     */
    @Override
    public boolean isActiveCallAvailable() {
        return mSettingsModel.isActiveCallAvailable();
    }

    /**
     * @brief Notify bluetooth profile status changed.
     * @param status : True if connected and false if disconnected.
     */
    @Override
    public void notifyProfileStatusChanged(boolean status) {
        mSettingView.notifyProfileStatusChanged(status);
    }

    /**
     * @brief This method is notified when there is change in siriusxm service state.
     * @param state : State of the service.
     */
    @Override
    public void onNotifyServiceStateReady(int state) {
        if (state == SiriusxmConstants.ServiceState.READY) {
            mSettingView.onNotifyServiceStateReady(state);
        } else {
            TraceLog.log(Log.INFO, TAG, "Siriusxm Service state is stopped");
        }
    }

    /**
     * @brief This method will notify subscription status change.
     * @param subscriptionStatus : Subscription status change.
     *                             SubscriptionStatus[Error, Subscribed, NotSubscribed].
     */
    @Override
    public void onNotifySubscriptionStatusChange(int subscriptionStatus) {
        mSettingView.onNotifySubscriptionStatusChange(subscriptionStatus);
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
        return mSettingsModel.addSportsTeamAlertState(teamId, leagueId, state);
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        TraceLog.entryLog();
        mSettingView.sxmScreenNavigationEvent(screen);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the siriusxm manage notification coaching popup status.
     * @return boolean : Manage notification pop up status.
     */
    @Override
    public boolean getManageNotificationPopupStatus() {
        return mSettingsModel.getManageNotificationPopupStatus();
    }

    /**
     * @brief Method for get all volume levels
     * @param requestId : request Id
     */
    @Override
    public void getAllVolumeLevel(int requestId) {
        TraceLog.entryLog();
        mSettingsModel.getAllVolumeLevel(requestId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set volume adjustment value
     * @param volumeData : volume data
     */
    @Override
    public void setVolumeGroupVolLevel(VolumeData volumeData) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mSettingsModel.setVolumeGroupVolLevel(volumeData);
    }

    @Override
    public List<ArtistSongAlertInfo> getArtistAndSongAlerts() {
        return mSettingsModel.getArtistAndSongAlerts();
    }


    /**
     * @brief Method to notify LoudnessStatus
     * @param loudness : loudness
     */
    @Override
    public void onNotifyLoudnessStatus(int loudness) {
        TraceLog.entryLog();
        mSettingView.onNotifyLoudnessStatus(loudness);
        TraceLog.exitLog();
    }

    /**
     * @brief Default function to notify volume change status.
     * @param volumeData : volume data
     */
    @Override
    public void notifyAllVolumeLevel(VolumeData volumeData) {
        TraceLog.entryLog();
        mSettingView.notifyAllVolumeLevel(volumeData);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify Logo update event.
     * @param logoItemType : The type of logo currently updated.
     */
    @Override
    public void onNotifyLogoUpdateEvent(int logoItemType) {
        mSettingView.onNotifyLogoUpdateEvent(logoItemType);
    }

    /**
     * @brief Method to get previous source state
     * @return SourceStateInfo : source state info
     */
    public SourceStateInfo getPreviousSourceInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getPreviousSourceInfo();
    }

    /**
     * @brief This method is to notify sports team alert status.
     * @param position      : Selected team item position.
     * @param alertStatus   : Sports team alert status.
     */
    @Override
    public void onNotifySportsTeamAlertStatus(int position, int alertStatus) {
        mSettingView.onNotifySportsTeamAlertStatus(position, alertStatus);
    }

    /**
     * @brief This method is called to notify surround sound status.
     * @param isEnabled : Integer surround sound status.
     */
    @Override
    public void onSurroundSoundAvailabilityChange(boolean isEnabled) {
        mSettingView.onSurroundSoundAvailabilityChange(isEnabled);
    }

    /**
     * @brief  This method is called to tune channel with direction of knob.
     * @param  direction : HardKeyDirection next or previous.
     * @param  step      : Step size.
     * @return int       : Api call status success or fail.
     */
    @Override
    public void tuneChannelWithStep(int direction, int step) {
        mSettingsModel.tuneChannelWithStep(direction, step);
    }

    /**
     * @brief Method to get next valid frequency on step.
     * @param direction : step next/previous station.
     * @param mode : seek mode either through frequency  or PI.
     * @param startFrequencyKhz : starting frequency from which step need to be start.
     * @param stepSize : value of rotary for next/previous directions
     */
    @Override
    public void step(int direction, int mode, int startFrequencyKhz, int stepSize) {
        mSettingsModel.step(direction, mode, startFrequencyKhz, stepSize);
    }
}
