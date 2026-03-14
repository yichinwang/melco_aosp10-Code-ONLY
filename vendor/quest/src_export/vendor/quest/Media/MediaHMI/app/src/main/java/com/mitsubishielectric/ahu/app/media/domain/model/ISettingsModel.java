/**
 * @file        ISettingsModel.java
 * @brief       Interface for Setting Model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Parveen P G
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.SettingsListItem;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SiriusxmSettingsListItem;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SoundSettingAdjust;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;

import java.util.List;

/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media.domain.model.SettingsModelImpl}
 */
public interface ISettingsModel extends IMediaBaseModel {
    /**
     * Method to get Balance/Fade values.
     */
    BalanceFadeValues getBalanceFadeSettings();

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *          seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    int stopSeek();

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    boolean getSeekProgress();

    /**
     * @brief Method to stop fast seek.
     */
    void stopTuneScan();

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the fast seek.
     */
    boolean getFastSeekProgress();

    /**
     * Method to set Balance/Fade values.
     */
    void setBalanceFadeSettings(BalanceFadeValues balanceFadeValue);

    /**
     * Method to get equalizer settings value.
     */
    EqualizerValues getEqualizerSettings();

    /**
     * Method to get aux volume offset value.
     */
    int getAuxVolOffsetSettings();

    /**
     * Method to set aux volume offset value.
     */
    void setAuxVolOffsetSettings(SoundSettingAdjust auxVolOffset);

    /**
     * Method to set equalizer treble value.
     */
    void setEqualizerTrebleSettings(SoundSettingAdjust level);

    /**
     * Method to set equalizer middle value.
     */
    void setEqualizerMiddleSettings(SoundSettingAdjust level);

    /**
     * Method to set equalizer bass value.
     */
    void setEqualizerBassSettings(SoundSettingAdjust level);

    /**
     * Method to set the speed adjust volume value.
     */
    void setSpeedAdjustedVolSetting(int status);

    /**
     * Method to get speed adjust volume value.
     */
    int getSpeedAdjustedVolSetting();

    /**
     * Method to set the surround sound settings.
     */
    void setSurroundSoundSettings(int status);

    /**
     * Method to get surround sound settings.
     */
    int getSurroundSoundSettings();

    /**
     * Method to get setting list.
     */
    List<SettingsListItem> getAvailableSettingsListCategory();

    /**
     * Method to set auto radio settings.
     */
    void setAutoRadioSettings(int settingsStatus);

    /**
     * Method to get auto radio settings.
     */
    int getAutoRadioSettings();

    /**
     * Method to set loudness settings
     */
    void setLoudnessSettings(int loudnessSettingsStatus);

    /**
     * Method to get loudness settings
     */
    int getLoudnessSettings();

    /**
     * Method to set radio off with door settings.
     */
    void setRadioOffWithDoorSettings(int settingsStatus);

    /**
     * Method to get radio off with door settings.
     */
    int getRadioOffWithDoorSettings();

    /**
     * Method to set auto play settings.
     */
    void setAutoPlaySettings(int autoPlayStatus);

    /**
     * Method to get auto play settings.
     */
    int getAutoPlaySettings();

    /**
     * @brief Method to remove the notification of corresponding artist or song.
     * @param index : Index of the artist or song.
     */
    void removeArtistAndSongAlert(int index);

    /**
     * @brief  Method to enable notifications for artist and songs.
     * @param  disableOrEnable : Int constant for point the operation enable or disable.
     * @return int : Status of the api call will be returned.
     */
    int enablArtistAndSongAlertAll(int disableOrEnable);

    /**
     * @brief Method to get sports alerts.
     * @return int : Status of api call.
     */
    int getSportsAlerts();

    /**
     * @brief  Method to set enabling or disabling sports team alerts.
     * @param  teamId : Sports team id.
     * @param  leagueId : Sports league id.
     * @return int : Status of api call.
     */
    int enableOrDisableTeamSportsAlerts(int teamId, int leagueId);

    /**
     * @brief Method to get sports league list.
     */
    int getSportsLeagueList();

    /**
     * @brief  Method to get the list of teams in particular league.
     * @param leagueId : Id of selected league.
     */
    int getSportsLeagueTeamList(int leagueId);

    /**
     * @brief  Method to get ParkingStatus.
     */
    int  getParkingStatus(int judgementType);

    /**
     * @brief  Method for  adding new team to alert list
     * @param  sportsTeamAlertInfo : team info.
     * @param  position            : Selected position.
     * @return int                 : Status of api call.
     */
    int  addNewSportsTeamAlerts(SportsTeamAlertInfo sportsTeamAlertInfo, int position);

    /**
     * @brief  Method to remove the notification of corresponding sports team.
     * @param  index    : Index of the sports team.
     * @param  leagueId : Sports team league id.
     * @param  position : Selected position.
     * @return int      : Status of api call.
     */
    int removeSportsTeamAlert(int index, int leagueId, int position);

    /**
     * @brief Method to enable notifications for sports.
     * @param enableStatus : Int constant for point the operation enable or disable.
     */
    int enableSportsAlert(int enableStatus);

    /**
     * @brief Method to enable or disable tune Start.
     * @param status : True to enable and false to disable.
     */
    void setTuneStart(boolean status);

    /**
     * @brief Method to enable or disable block explicit settings.
     * @param status : True to enable and false to disable.
     */
    void setBlockExplicit(boolean status);

    /**
     * @brief Method to get audio settings available status.
     * @param setting : setting item.
     */
    boolean isSettingAbsent(int setting);

    /**
     * @brief  Method to get the block explicit status.
     * @return int : Api call status.
     */
    int getBlockExplicit();

    /**
     * @brief  Method to get the tune start status.
     * @return int : Api call status.
     */
    int getTuneStart();

    /**
     * @brief  Method to fetch the siriusxm notification settings.
     * @return List : Siriusxm notification list.
     */
    List<SiriusxmSettingsListItem> getAvailableNotificationSettings();

    /**
     * @brief  Method to get artist and song notification enable status.
     * @return int : Enable or disable.
     */
    int getArtistSongNotificationStatus();

    /**
     * @brief  Method to get sports notification enable status.
     * @return int : Enable or disable.
     */
    int getSportsNotificationStatus();

    /**
     * @brief  Method to get the block explicit status.
     * @return boolean : True if enabled, false if disabled.
     */
    boolean getBlockExplicitStatus();

    /**
     * @brief  Method to get the tune start status.
     * @return boolean : True if enabled, false if disabled.
     */
    boolean getTuneStartStatus();

    /**
     * @brief  Method to get the subscription status.
     * @return int : Status of the subscription.
     */
    int getSubscriptionStatus();

    /**
     * @brief  Method to get the subscription status from HMI data.
     * @return int : Status of the subscription.
     */
    int getSubscriptionStatusFromHmiData();

    /**
     * @brief  This method is called to show the subscription modal popup.
     * @return Integer : The api status success or failure.
     */
    int showSubscriptionModal();

    /**
     * @brief Method used to set all notifications.
     * @param disableOrEnable : Variable to store notification action.
     */
    void setAllNotifications(int disableOrEnable);

    /**
     * @brief  Method used to get all notifications.
     * @return int : Status of the notification.
     */
    int getAllNotifications();

    /**
     * @brief  Method to get all notification status from Hmidata.
     * @return boolean : True or False.
     */
    boolean getAllNotificationStatus();

    /**
     * @brief  Method to get sports notification status from Hmidata.
     * @return boolean : True or False.
     */
    boolean getSportsAlertStatus();

    /**
     * @brief  Method to get song and artist notification status from Hmidata.
     * @return boolean : True or False.
     */
    boolean getSongArtistAlertStatus();

    /**
     * @brief  Method used to get contact phone number.
     * @return int : Status of the event.
     */
    int getContactPhoneNumber();

    /**
     * @brief  This method is called to get the Radio id.
     * @return String : The radio id be returned.
     */
    String getRadioId();

    /**
     * @brief Method to return the service state.
     * @return int : Service state.
     */
    int getServiceState();

    /**
     * @brief  Method to get sports notification status from hmi data.
     * @return boolean : Status where the alert is enabled or disabled.
     */
    boolean getAllSportsAlertStatus();

    /**
     * @brief  This method is called to get supportweb address.
     * @return int : The api status success or failure.
     */
    int getSupportWebAddress();

    /**
     * @brief  Method to get artist notification status from hmi data.
     * @return boolean : Status where the alert is enabled or disabled.
     */
    boolean getAllArtistAlertStatus();

    /**
     * @brief  Method for get Active Phone.
     * @return String : Device Address.
     */
    String getActivePhone();

    /**
     * @brief To start dialing a number.
     * @param number :  Number to be dialed.
     * @param deviceId :  Device address à deviceData.getDeviceId().
     */
    void dial(String number, String deviceId);

    /**
     * @brief This method returns the call is active or not.
     * @return boolean : call active or not (True/ false).
     */
    boolean isActiveCallAvailable();

    /**
     * @brief  This method is called to add sport team to alerts.
     * @param  teamId   : Team id of the sports team.
     * @param  leagueId : League id of the sports team.
     * @param  state    : Notification disable or enable state.
     * @return Integer  : Status of the api call will be returned.
     */
    int addSportsTeamAlertState(int teamId, int leagueId, boolean state);

    /**
     * @brief  Method to set the siriusxm manage notification coaching popup status.
     * @return boolean : Manage notification pop up status.
     */
    boolean getManageNotificationPopupStatus();

    /**
     * @brief Method for get all volume levels
     * @param requestId : request Id
     */
    void getAllVolumeLevel(int requestId);

    /**
     * @brief Method to set volume adjustment value
     * @param volumeData : volume data
     */
    void setVolumeGroupVolLevel(VolumeData volumeData);

    /**
     * @brief   Method to fetch the List Artist Song Alert Info.
     * @return  List : Artist SongAlert Info
     */
    List<ArtistSongAlertInfo> getArtistAndSongAlerts();

    /**
     * @brief  This method is called to tune channel with direction of knob.
     * @param  direction : HardKeyDirection next or previous.
     * @param  step      : Step size.
     * @return int       : Api call status success or fail.
     */
    void tuneChannelWithStep(int direction, int step);

    /**
     * @brief Method to get next valid frequency on step.
     * @param direction : step next/previous station.
     * @param mode : seek mode either through frequency  or PI.
     * @param startFrequencyKhz : starting frequency from which step need to be start.
     * @param stepSize : value of rotary for next/previous directions
     */
    void step(int direction, int mode, int startFrequencyKhz, int stepSize);
}
