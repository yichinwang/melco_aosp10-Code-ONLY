/**
 * @file        ISettingsView.java
 * @brief       This file contains the source view methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.SettingsListItem;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SiriusxmSettingsListItem;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SoundSettingAdjust;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LeagueInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;

import java.util.List;

/**
 * @brief This interface is for
 * {@link com.mitsubishielectric.ahu.app.media.presentation.view.SettingsFragment}
 */
public interface ISettingsView extends IMediaBaseView {

    /**
     * @brief Method to get current source state
     * @return SourceStateInfo : source state info
     */
    SourceStateInfo getCurrentSourceState();

    /**
     * @brief Method to get Speed Adjusted Vol Setting
     * @return int : Speed Adjusted Vol Setting
     */
    int getSpeedAdjustedVolSetting();

    /**
     * @brief Method to set Speed Adjusted Vol Setting
     * @param  status : Speed Adjusted Vol Setting
     */
    void setSpeedAdjustedVolSetting(int status);

    /**
     * @brief Method to get Surround Sound Setting
     * @return int : Surround Sound Setting
     */
    int getSurroundSoundSettings();

    /**
     * @brief Method to set Surround Sound Setting
     * @param status  : Surround Sound Setting
     */
    void setSurroundSoundSettings(int status);

    /**
     * @brief Method to set the Balance/Fade settings.
     * @param balanceFadeValue : Balance/Fade values
     */
    void setBalanceFadeSettings(BalanceFadeValues balanceFadeValue);

    /**
     * @brief Method to get the Balance/Fade settings.
     * @return BalanceFadeValues : Balance/Fade value
     */
    BalanceFadeValues getBalanceFadeSettings();

    /**
     * @brief Method to set auto radio settings status
     * @param settingsStatus : auto radio settings status
     */
    void setAutoRadioSettings(int settingsStatus);

    /**
     * @brief Method to get auto radio status settings
     */
    int getAutoRadioSettings();

    /**
     * @brief Method to set loudness settings status
     * @param loudnessSettingsStatus : loudness settings status
     */
    void setLoudnessSettings(int loudnessSettingsStatus);


    /**
     * @brief Method to get loudness status settings
     */
    int getLoudnessSettings();


    /**
     * @brief Method to set radio off with door settings status
     * @param settingsStatus : radio off with door settings status
     */
    void setRadioOffWithDoorSettings(int settingsStatus);

    /**
     * @brief Method to get radio off with door settings status
     * @return int : radio off with door settings status
     */
    int getRadioOffWithDoorSettings();

    /**
     * @brief Method to set auto play settings status
     * @param autoPlayStatus : auto play settings status
     */
    void setAutoPlaySettings(int autoPlayStatus);

    /**
     * @brief Method to get auto play settings status
     * @return int : auto play status
     */
    int getAutoPlaySettings();

    /**
     * @brief Method to get aux volume value
     * @return int : aux volume offset
     */
    int getAuxVolOffsetSettings();

    /**
     * Method to set aux volume offset
     */
    void setAuxVolOffsetSettings(SoundSettingAdjust auxVolOffset);

    /**
     * Method to get equalizer settings value
     */
    EqualizerValues getEqualizerSettings();

    /**
     * @brief Method to set equalizer bass value
     * @param bassSettings : bass adjust value
     */
    void setEqualizerBassSettings(SoundSettingAdjust bassSettings);

    /**
     * @brief Method to set equalizer middle value
     * @param middleSettings : middle adjust value
     */
    void setEqualizerMiddleSettings(SoundSettingAdjust middleSettings);

    /**
     * @brief Method to set equalizer treble value
     * @param trebleSettings : treble adjust value
     */
    void setEqualizerTrebleSettings(SoundSettingAdjust trebleSettings);

    /**
     * @brief To switch to the required settings screen
     * @param itemId  : id of setting category
     * @param clickFrom : Bundle value for sxm, it represent the navigate page is artist/sports.
     */
    void switchToSettingItemFragment(int itemId, int clickFrom, int layoutId);

    /**
     * @brief Method to switch to previous screen when back button is selected
     */
    void onBackButtonSelected();

    /**
     * @brief Method to get setting list
     * @return List : array of list items
     */
    List<SettingsListItem> getAvailableSettingsListCategory();

    /**
     * @brief Method to get last settings scroll position
     * @return int : last scroll position
     */
    int getLastSettingsScrollPosition();

    /**
     * @brief Method to set last settings scroll position
     * @param position : last scroll position
     */
    void setLastSettingsScrollPosition(int position);

    /**
     * @brief Method to switch to the desired fragment on item click.
     * @param itemId : Id of the corresponding list item.
     * @param screenNavigation : Screen name of sxm.
     */
    void switchToSiriusxmSettingsItemFragment(int itemId, int screenNavigation);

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
     * @brief  Method to get the list of teams enabled for sports notification.
     */
    void getSportsAlerts();

    /**
     * @brief  Method to enable or disable sports team notification.
     * @param  teamId : Sports team id.
     * @param  leagueId : Sports league id.
     * @return int : Status of the api call.
     */
    int enableOrDisableTeamSportsAlerts(int teamId, int leagueId);

    /**
     * @brief  Method for  adding new team to alert list
     * @param  sportsTeamAlertInfo   : Object of SportsTeamAlertInfo.
     * @param  position              : Selected position.
     * @return SportsTeamAlertInfo  : team info.
     */
    int addNewSportsTeamAlerts(SportsTeamAlertInfo sportsTeamAlertInfo, int position);

    /**
     * @brief  Method to get ParkingStatus
     */
    int  getParkingStatus(int judgementType);

    /**
     * @brief  Method to get the list leagues.
     */
    void  getSportsLeagueList();

    /**
     * @brief  Method to get the list of team of a particular league.
     * @param  leagueId : Id of selected league
     */
    void getSportsLeagueTeamList(int leagueId);

    /**
     * @brief Method to remove an item from the adapter.
     * @param teamId    : Id of the team.
     * @param leagueId  : Id of the league.
     * @param position  : Selected position.
     */
    int removeSportsTeamAlert(int teamId, int leagueId, int position);

    /**
     * @brief Method to enable notifications for sports.
     * @param enableStatus : Int constant for point the operation enable or disable..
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
     * @return boolean : Returns true if enabled or false if disabled.
     */
    boolean getBlockExplicitStatus();

    /**
     * @brief  Method to get the tune start status.
     * @return boolean : Returns true if enabled or false if disabled.
     */
    boolean getTuneStartStatus();

    /**
     * @brief  Method to get siriusxm setting list.
     * @return List :  Array list of type SiriusxmSettingsListItem.
     */
    List<SiriusxmSettingsListItem> getAvailableNotificationSettings();

    /**
     * @brief Method to switch the fragment to corresponding notification list fragments.
     * @param itemId : Id of the corresponding item.
     */
    void switchToSiriusxmNotificationItemFragment(int itemId);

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
     * @brief Method to get the block explicit notification status.
     * @param status : True or false.
     */
    void onNotifyFamilySafe(boolean status);

    /**
     * @brief Method to handle the tune start notify event.
     * @param status : True or false.
     */
    void onNotifyTuneStart(boolean status);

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
     * @brief This method is called to play confirmation tone.
     * @param toneType : Type of tone to be played.
     */
    void playConfirmationTone(int toneType);

    /**
     * @brief  Method to get the subscription status.
     * @return int : Status of the subscription
     */
    int getSubscriptionStatus();

    /**
     * @brief  Method to get the subscription status from HMI.
     * @return int : Status of the subscription
     */
    int getSubscriptionStatusFromHmi();

    /**
     * @brief  This method is used to show the subscription modal popup.
     * @return int : Status of the api call.
     */
    int showSubscriptionModal();

    /**
     * @brief This method will notify the team list having sports alert.
     * @param list : list of team having sports alerts.
     */
    void onNotifyFavouriteSportsTeamList(List<SportsTeamAlertInfo> list);

    /**
     * @brief This method will notify the list of team for a particular league.
     * @param list : League team list
     * @param leagueId :Id of a league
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
     * @brief  Method to set song artist notification status from Hmidata.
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
     * @brief This method is called to notify support web address.
     * @param webAddress : Customer care web address.
     */
    void notifySupportWebAddress(String webAddress);

    /**
     * @brief  This method is called to get supportweb address.
     * @return int : The api status success or failure.
     */
    int getSupportWebAddress();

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
     * @brief Method to get audio settings available status.
     * @param setting : setting item.
     */
    boolean isSettingAbsent(int setting);

    /**
     * @brief This method returns the call is active or not.
     * @return boolean : call active or not (True/ false).
     */
    boolean isActiveCallAvailable();

    /**
     * @brief Notify bluetooth profile status changed.
     * @param status : True if connected and false if disconnected.
     */
    void notifyProfileStatusChanged(boolean status);

    /**
     * @brief Method to set the current selected fragment.
     * @param selectedFragment : Current selected fragment.
     */
    void setCurrentFragment(int selectedFragment);

    /**
     * @brief  Method to get the current selected fragment.
     * @return int : Current selected fragment.
     */
    int getCurrentFragment();

    /**
     * @brief  Method to get the touch listner of siriusxm notification fragment.
     * @param mSelectedItemPosition : Current selected item position.
     */
    void onTouch(int mSelectedItemPosition);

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
     * @brief Method to remove coaching popup.
     */
    void removeCoachingPopup();

    /**
     * @brief Method to add coaching popup.
     * @param screenName : screen name for display
     */
    void addCoachingPopup(String screenName);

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
     * @brief This method is called to notify Logo update event.
     * @param logoItemType : The type of logo currently updated.
     */
    void onNotifyLogoUpdateEvent(int logoItemType);

    /**
     * @brief Method is called when the back button is pressed from SXM Notification fragment or
     *        contact siriusxm page.
     * @param sxmStatus : Status of selected from SXM page.
     */
    void setFromSxmStatus(int sxmStatus);

    /**
     * @brief Method is called when the back button is pressed from SXM Notification fragment or
     *        contact siriusxm page.
     *  @return sxmStatus : Status of selected from SXM page.
     */
    int getFromSxmStatus();

    /**
     * @brief Method is called when the back button is pressed from SXM Notification fragment or
     *        contact siriusxm page to load siriusxm settings page.
     */
    void addSettingFragment();

    /**
     * @brief This method is to notify sports team alert status.
     * @param position      : Selected sports team position.
     * @param alertStatus   : Sports team alert status.
     */
    void onNotifySportsTeamAlertStatus(int position, int alertStatus);

    /**
     * @brief This method is called to notify surround sound availability.
     * @param isEnabled      : Boolean surround sound availability.
     */
    void onSurroundSoundAvailabilityChange(boolean isEnabled);
}
