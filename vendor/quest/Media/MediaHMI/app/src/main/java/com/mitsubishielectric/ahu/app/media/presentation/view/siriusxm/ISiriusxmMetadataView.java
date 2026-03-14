/**
 * @file        ISiriusxmMetadataView.java
 * @brief       This file contains the siriusxm metadata view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.net.Uri;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.NowPlayingSportsTeamAlertInfo;

import java.util.List;


/**
 * @brief This interface is for
 *        {@link SiriusxmMetadataFragment}.
 */
public interface ISiriusxmMetadataView extends IMediaBaseView {

    /**
     * @brief Method to handle channel album art and update UI.
     * @param albumArtUri : Album art uri.
     */
    default void updateAlbumArt(Uri albumArtUri) {

    }

    /**
     * @brief Method to handle Antenna state change.
     * @param isAntennaAvailable : Check if antenna is availabe.
     */
    default void onNotifyAntennaStateEvent(Boolean isAntennaAvailable) {

    }

    /**
     * @brief This method will notify the related channel list.
     * @param channelInfoList : The list containing the details of related channels.
     */
    default void onNotifyRelatedChannelList(List<ChannelInfo> channelInfoList) {

    }

    /**
     * @brief Method to notify related list API error.
     */
    default void onNotifyRelatedListApiError() {

    }

    /**
     * @brief Clear stored now playing background image.
     * @param isThemeUpdate : Whether need to update status bar theme or not.
     */
    default void removeBackgroundImage(boolean isThemeUpdate) {

    }

    /**
     * @brief Method to display the play head control.
     */
    default void enablePlayHeadControls() {

    }

    /**
     * @brief Method to disable the play head control.
     */
    default void disablePlayHeadControl() {

    }

    /**
     * @brief Method to dismiss set artist notification fragment.
     */
    default void dismissSetArtistNotificationView() {

    }

    /**
     * @brief Method to dismiss set artist notification fragment.
     */
    default void dismissSetSportsNotificationView() {

    }

    /**
     * @brief Method to set visitor team logo in sports pxp.
     * @param imageUriString : Visitor logo image uri.
     */
    default void setVisitorTeamLogo(Uri imageUriString) {

    }

    /**
     * @brief Method to set home team logo in sports pxp.
     * @param imageUriString : Home logo image uri.
     */
    default void setHomeTeamLogo(Uri imageUriString) {

    }

    /**
     * @brief Method to set sports layout visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    default void setSportsLayoutVisibility(int status) {

    }

    /**
     * @brief Method to set live channel layout visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    default void setLiveLayoutVisibility(int status) {

    }

    /**
     * @brief Method to set live channel number to the view.
     * @param channelNumber : Live channel number.
     */
    default void setLiveChannelNumberText(String channelNumber) {

    }

    /**
     * @brief Method to set live channel name to the view.
     * @param channelNameText : Live channel name.
     */
    default void setLiveChannelNameText(String channelNameText) {

    }

    /**
     * @brief Method to set live channel name to the view.
     * @param channelNameText : live channel name.
     * @param channeLNumber : live channel number.
     */
    default void setLiveChannelNumberNameText(String channelNameText, String channeLNumber) {

    }

    /**
     * @brief Method to set sports channel number to the view.
     * @param channelNumber : Sports channel name.
     */
    default void setSportsChannelNumberText(String channelNumber) {

    }

    /**
     * @brief Method to set sports channel number to the view.
     * @param channelNumber : Sports channel number.
     * @param channelName : channelName
     */
    default void setSportsChannelNameNumberText(String channelNumber, String channelName) {

    }

    /**
     * @brief Method to set sports channel name to the view.
     * @param channelName : Sports channel name.
     */
    default void setSportsChannelNameText(String channelName) {

    }

    /**
     * @brief Method to set live channel artist name in view.
     * @param artistName : Channel artist name.
     */
    default void setLiveArtistNameText(String artistName) {

    }

    /**
     * @brief Method to set live channel track name in view.
     * @param trackName : Channel track name.
     */
    default void setLiveTrackNameText(String trackName) {

    }

    /**
     * @brief Method to set sports channel live score in view.
     * @param score : Sports channel score.
     */
    default void setSportsScoreText(String score) {

    }

    /**
     * @brief Method to set sports channel live game time in view.
     * @param gameTime : Sports channel game time.
     */
    default void setSportsGameTimeText(String gameTime) {

    }

    /**
     * @brief Method to set sports channel home team feed icon visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    default void setSportsHomeFeedIconVisibility(int status) {

    }

    /**
     * @brief Method to set sports channel visitor team feed icon visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    default void setSportsVisitFeedIconVisibility(int status) {

    }

    /**
     * @brief Method to set sports home ball position icon visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    default void setSportsHomePosnVisibility(int status) {

    }

    /**
     * @brief Method to set sports visitor ball position icon visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    default void setSportsVisitorPosnVisibility(int status) {

    }

    /**
     * @brief Method to set sports top/bottom indicator icon visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    default void setSportsTopBotIconVisibility(int status) {

    }

    /**
     * @brief Method to set sports top/bottom indicator icon rotation.
     * @param angle : Imageview rotation angle.
     */
    default void setSportsTopBotIconRotation(int angle) {

    }

    /**
     * @brief Method to set sports visitor team favorite icon visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    default void setSportsVisitFavIconVisibility(int status) {

    }

    /**
     * @brief Method to set sports visitor team favorite resource to view.
     * @param resourceId : Icon resource id.
     */
    default void setSportsVisitFavImgResource(int resourceId) {

    }

    /**
     * @brief Method to set sports home team favorite icon visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    default void setSportsHomeFavIconVisibility(int status) {

    }

    /**
     * @brief Method to set sports home team favorite resource to view.
     * @param resourceId : Icon resource id.
     */
    default void setSportsHomeFavImgResource(int resourceId) {

    }

    /**
     * @brief Method to set the now playing background image according to existence of uri.
     */
    default void setBackgroundImage() {

    }

    /**
     * Method to hide the album art.
     */
    default void hideAlbumArt() {

    }

    /**
     * @brief  Method to get the string from Resource handler.
     * @param  resourceName : Resource name.
     * @return String : Resource name.
     */
    default String getStringResource(int resourceName) {
        return null;
    }

    /**
     * @brief  Method to get the string from Resource manager for translation.
     * @param  resourceName : Resource name.
     * @return String : Resource name.
     */
    default String getStringFromResource(String resourceName) {
        return null;
    }

    /**
     * @brief This method will notify get current sports team alert details.
     * @param nowPlayingSportsTeamAlertInfo : Instance of NowPlayingSportsTeamAlertInfo.
     */
    default void onNotifyCurrentSportsTeamDetails(NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo) {

    }

    /**
     * @brief Method to show the Related button.
     * @param status : True to enable the related button.
     */
    default void enableRelatedButton(boolean status) {

    }

    /**
     * @brief Method is used to notify siriusxm metadata.
     * @param metadataInfo : Metadata information of the currently playing channel.
     */
    default void onNotifyMetaDataChange(MetadataInfo metadataInfo) {

    }

    /**
     * @brief Method is used set home and visitor team abbreviation.
     * @param homeTeamAbvn : Home team abbreviation.
     * @param awayTeamAbvn : Visitor team abbreviation.
     */
    default void setHomeVisitorAbbrev(String homeTeamAbvn, String awayTeamAbvn){

    }

    /**
     * @brief Method to set artist or song alert info.
     * @param artistSongAlertInfo : Object of ArtistSongAlertInfo.
     */
    default void setArtistSongAlertInfo(ArtistSongAlertInfo artistSongAlertInfo) {

    }

    /**
     * @brief Method to set notification icon based on the status received.
     * @param enableStatus : True to enable or false to disable notification icon.
     */
    default void setNotificationIcon(boolean enableStatus) {

    }

    /**
     * @brief Method to set the fallback handling status.
     * @param isFallback : Fallback status.
     */
    default void setFallbackStatus(boolean isFallback) {

    }

    /**
     * @brief This method will notify the signal is available or not.
     * @param availability : Boolean availability true or false.
     */
    default void onNotifySignalStateChangeEvent(boolean availability) {

    }

    /**
     * @brief This method will notify the audio is available or not.
     * @param availability : Boolean availability true or false.
     */
    default void onNotifyAudioAvailable(boolean availability) {

    }

    /**
     * @brief Method to set the channel logo.
     * @param channelLogoUri   : Channel logo uri.
     * @param shortName        : Channel short name.
     */
    default void setChannelLogo(Uri channelLogoUri, String shortName) {

    }

    /**
     * @brief Method to hide subscribe button.
     */
    default void hideSubscribeButton() {

    }

    /**
     * @brief Method to hide subscribe button.
     */
    default void showSubscribeButton() {

    }

    /**
     *@brief Method to get the screen size.
     */
    default int getScreenSize() {
        return 0;
    }

    /**
     * @brief Method to set league logo in sports nowplay.
     * @param leagueLogoUri : League logo uri.
     * @param channelName : Channel name.
     */
    default void setLeagueLogo(Uri leagueLogoUri, String channelName){

    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    default void sxmScreenNavigationEvent(String screen) {

    }

    /**
     * @brief This method is called to notify Logo update event.
     * @param logoItemType : The type of logo currently updated.
     */
    default void onNotifyLogoUpdateEvent(int logoItemType) {
    }

    /**
     * @brief Callback method to notify siriusxm station change.
     * @param channelInfo : current station info.
     */
    default void onNotifyChannelChange(ChannelInfo channelInfo) {
    }

    /**
     * @brief Method to enable and disable play controls.
     * @param status : True to enable the play controls.
     */
    default void enableOrDisablePlayControl(boolean status) {

    }

    /**
     * @brief Method to enable and disable replay button.
     * @param status : True to enable the replay button.
     */
    default void updateReplayButton(boolean status) {
    }
}
