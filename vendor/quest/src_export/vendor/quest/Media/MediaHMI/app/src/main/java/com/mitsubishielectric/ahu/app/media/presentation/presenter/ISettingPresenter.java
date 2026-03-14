/**
 * @file        ISettingPresenter.java
 * @brief       This file contains the setting presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.SettingsListItem;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SiriusxmSettingsListItem;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SoundSettingAdjust;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LeagueInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;

import java.util.List;

/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media.presentation.presenter.ISettingPresenter}
 */
public interface ISettingPresenter extends  IMediaBasePresenter {
    /**
     * Method to get Balance/Fade values.
     */
    BalanceFadeValues getBalanceFadeSettings();

    /**
     * Method to set Balance/Fade values.
     */
    void setBalanceFadeSettings(BalanceFadeValues balanceFadeValue);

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
     * @brief Method to get audio settings available status.
     * @param setting : setting item.
     */
    boolean isSettingAbsent(int setting);

    /**
     * Method to get Speed Adjusted Vol Setting
     */
    int getSpeedAdjustedVolSetting();

    /**
     * Method to set Speed Adjusted Vol Setting
     */
    void setSpeedAdjustedVolSetting(int status);

    /**
     * Method to get Surround sound Setting
     */
    int getSurroundSoundSettings();

    /**
     * Method to set Surround sound Setting
     */
    void setSurroundSoundSettings(int status);

    /**
     * Method to set setEqualizerBassSettings
     */
    void setEqualizerBassSettings(SoundSettingAdjust level);

    /**
     * Method to set setEqualizerMiddleSettings
     */
    void setEqualizerMiddleSettings(SoundSettingAdjust level);

    /**
     * Method to set setEqualizerTrebleSettings
     */
    void setEqualizerTrebleSettings(SoundSettingAdjust level);

    /**
     * Method to get equalizer settings value
     */
    EqualizerValues getEqualizerSettings();

    /**
     * Method to set aux volume offset
     */
    void setAuxVolOffsetSettings(SoundSettingAdjust auxVolOffset);

    /**
     * Method to get aux volume offset value
     */
    int getAuxVolOffsetSettings();

    /**
     * @brief Method to set auto radio setting status
     * @param settingsStatus :auto radio setting status
     */
    void setAutoRadioSettings(int settingsStatus);

    /**
     * @brief Method to get auto radio setting status
     */
    int getAutoRadioSettings();

    /**
     * @brief Method to set loudness setting status
     * @param loudnessSettingsStatus :loudness setting status
     */
    void setLoudnessSettings(int loudnessSettingsStatus);

    /**
     * @brief Method to get loudness setting status
     */
    int getLoudnessSettings();

    /**
     * @brief Method to set radio off with door setting status
     * @param settingsStatus :radio off with door setting status
     */
    void setRadioOffWithDoorSettings(int settingsStatus);

    /**
     * @brief Method to get radio off with door setting status
     */
    int getRadioOffWithDoorSettings();

    /**
     * @brief Method to set auto play setting status
     * @param autoPlayStatus :auto play setting status
     */
    void setAutoPlaySettings(int autoPlayStatus);

    /**
     * @brief Method to get auto play setting status
     */
    int getAutoPlaySettings();

    /**
     * Method to request skip
     */
    void skip(int direction, int skipCount);

    /**
     * Method to get setting list
     */
    List<SettingsListItem> getAvailableSettingsListCategory();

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
     * @brief  Method to enable notifications for sports teams.
     * @param  teamId : Team id.
     * @param  leagueId : Id of league.
     * @return int : Status of api call.
     */
    int enableOrDisableTeamSportsAlerts(int teamId, int leagueId);

    /**
     * @brief  Method to get the list of items enabled for sports notification.
     * @return int : Status of api call.
     */
    int getSportsAlerts();

    /**
     * @brief  Method for  adding new sports team to alert list
     * @param  sportsTeamAlertInfo  : Sports team info.
     * @param  position             : Selected position.
     * @return int                  : Status of api call.
     */
    int addNewSportsTeamAlerts(SportsTeamAlertInfo sportsTeamAlertInfo, int position);

    /**
     * @brief  Method to get ParkingStatus
     */
    int  getParkingStatus(int judgementType);

    /**
     * @brief  Method to get the list leagues.
     * @return int : Status of api call.
     */
    int getSportsLeagueList();

    /**
     * @brief  Method to get the list of teams in particular league.
     * @param  leagueId : Id of selected league.
     * @return int : Status of the api call.
     */
    int getSportsLeagueTeamList(int leagueId);

    /**
     * @brief  Method to remove an item from the adapter.
     * @param  teamId   : Id of the team.
     * @param  leagueId : Id of the league.
     * @param  position : Selected position.
     * @return int      : Status of api call.
     */
    int removeSportsTeamAlert(int teamId, int leagueId, int position);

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
     * @brief  Method to get siriusxm setting list.
     * @return List :  Array list of type SiriusxmSettingsListItem.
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
     * @brief This method will notify the team list having sports alert.
     * @param list : List of team having sports alerts.
     */
    void onNotifyFavouriteSportsTeamList(List<SportsTeamAlertInfo> list);

    /**
     * @brief This method will notify the list of team for a particular league.
     * @param list : League team list.
     * @param leagueId : Id of a league.
     */
    void onNotifySportsTeamListForLeague(int leagueId, List<SportsTeamAlertInfo> list);

    /**
     * @brief This method will notify the list of leagues
     * @param list : Sports league list
     */
    void onNotifySportsLeagueList(List<LeagueInfo> list);

    /**
     * @brief This method will parking status
     * @param judgementType : Sports league list
     */
    void onNotifyParkingStatus(int judgementType, int judgementState);

    /**
     * @brief This method will notify when the block explicit status changes.
     * @param status : True or false.
     */
    void onNotifyFamilySafe(boolean status);

    /**
     * @brief This method will notify when the tune start value status.
     * @param status : True or false.
     */
    void onNotifyTuneStart(boolean status);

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
     * @return int : Status of the subscription
     */
    int getSubscriptionStatus();

    /**
     * @brief  Method to get the subscription status from Hmi.
     * @return int : Status of the subscription
     */
    int getSubscriptionStatusFromHmi();

    /**
     * @brief  This method is used to show the subscription modal popup.
     * @return int : Status of the api call.
     */
    int showSubscriptionModal();

    /**
     * @brief Method used to enable all notifications.
     * @param disableOrEnable : Variable to store notification action.
     */
    void setAllNotifications(int disableOrEnable);

    /**
     * @brief  This method will receive all notification event.
     * @param  notificationStatus : The notification are enabled or not.
     */
    void onNotifyAllNotificationStatus(boolean notificationStatus);

    /**
     * @brief  Method used to get all notifications.
     * @return int : Status of the notification.
     */
    int getAllNotifications();

    /**
     * @brief  Method to set all notification status from Hmidata.
     * @return boolean : True or False.
     */
    boolean getAllNotificationStatus();

    /**
     * @brief  Method to set sports notification status from Hmidata.
     * @return boolean : True or False.
     */
    boolean getSportsAlertStatus();

    /**
     * @brief  Method to set song and artist notification status from Hmidata.
     * @return boolean : True or False.
     */
    boolean getSongArtistAlertStatus();

    /**
     * @brief  This method will receive all  artist and song notification event.
     * @param  areArtistSongAlertsEnabled : The notification are enabled or not.
     */
    void onNotifyAllArtistSongAlertStatus(boolean areArtistSongAlertsEnabled);

    /**
     * @brief  This method will receive all sports notification event.
     * @param  sportAlertsEnabled : The notification are enabled or not.
     */
    void onNotifyAllSportsTeamAlertStatus(boolean sportAlertsEnabled);

    /**
     * @brief  Method used to get contact phone number.
     * @return int : Status of the event.
     */
    int getContactPhoneNumber();

    /**
     * @brief This method is called to notify support contact number.
     * @param value : String value returned from the service.
     */
    void onNotifyContactPhoneNumber(String value);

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
     * @brief  Method to get artist notification status from hmi data.
     * @return boolean : Status where the alert is enabled or disabled.
     */
    boolean getAllArtistAlertStatus();

    /**
     * @brief  This method is called to get supportweb address.
     * @return int : The api status success or failure.
     */
    int getSupportWebAddress();

    /**
     * @brief This method is called to notify support web address.
     * @param webAddress : Customer care web address.
     */
    void notifySupportWebAddress(String webAddress);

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
     * @brief Call status notification.
     * @param callActive : True if call is active.
     */
    void notifyCallStatusChanged(boolean callActive);

    /**
     * @brief This method returns the call is active or not.
     * @return boolean : call active or not (True/ false).
     */
    boolean isActiveCallAvailable();

    /**
     * @brief Notify bluetooth profile status changed.
     * @param callActive : True if connected and false if disconnected.
     */
    void notifyProfileStatusChanged(boolean callActive);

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
     * @brief  This method is called to add sport team to alerts.
     * @param  teamId   : Team id of the sports team.
     * @param  leagueId : League id of the sports team.
     * @param  state    : Notification disable or enable state.
     * @return Integer  : Status of the api call will be returned.
     */
    int addSportsTeamAlertState(int teamId, int leagueId, boolean state);

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    void sxmScreenNavigationEvent(String screen);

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
     * @brief  Method to get Artist and Songs list.
     * @return List :  Array list of type ArtistSongAlertInfo.
     */
    List<ArtistSongAlertInfo> getArtistAndSongAlerts();

    /**
     * @brief This method is called to notify Logo update event.
     * @param logoItemType : The type of logo currently updated.
     */
    void onNotifyLogoUpdateEvent(int logoItemType);

    /**
     * @brief Method to get previous source state
     * @return SourceStateInfo : source state info
     */
    SourceStateInfo getPreviousSourceInfo();

    /**
     * @brief This method is called to notify sports team alert status.
     * @param position      : Selected team item position.
     * @param alertStatus   : Sports team alert status.
     */
    void onNotifySportsTeamAlertStatus(int position, int alertStatus);

    /**
     * @brief This method is called to notify surround sound availability.
     * @param isEnabled      : Boolean surround sound availability.
     */
    void onSurroundSoundAvailabilityChange(boolean isEnabled);

    /**
     * @brief  This method is called to tune channel with direction of knob.
     * @param  direction : HardKeyDirection next or previous.
     * @param  step      : Step size.
     */
    void tuneChannelWithStep(int direction, int step);

    /**
     * @brief Method to get next valid frequency on step.
     * @param direction : seek next/previous station.
     * @param mode : seek mode either through frequency  or PI.
     * @param startFrequencyKhz : starting frequency from which step need to be start.
     * @param stepSize : value of rotary for next/previous directions
     */
    void step(int direction, int mode, int startFrequencyKhz, int stepSize);

}
