/*
 * @file      ProfileSetting.java
 * @brief     This is the class for saving the profile settings.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth T S
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.model;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;

/**
 * @brief This is the class for saving the profile settings.
 */
public class ProfileSetting {

    /**
     * Member variable for saving tune start status.
     */
    private int mTuneStart;
    /**
     * Member variable for saving family safe status.
     */
    private int mFamilySafe;
    /**
     * Member variable for saving artist and song alert status.
     */
    private int mArtistAndSongAlert;
    /**
     * Member variable for saving sports alert status.
     */
    private int mSportsAlert;
    /**
     * Member variable for saving all alert status.
     */
    private int mAllAlert;

    /**
     * Default constructor.
     */
    ProfileSetting() {
        mTuneStart = SiriusxmConstants.INVALID_VALUE;
        mFamilySafe = SiriusxmConstants.INVALID_VALUE;
        mArtistAndSongAlert = SiriusxmConstants.INVALID_VALUE;
        mSportsAlert = SiriusxmConstants.INVALID_VALUE;
        mAllAlert = SiriusxmConstants.INVALID_VALUE;
    }

    /**
     * @brief This method will return a valid value saved or not for tune start.
     * @return boolean : Valid or not.
     */
    public boolean isValidTuneStart() {
        return isValidValue(this.mTuneStart);
    }

    /**
     * @brief This method will return a valid value saved or not for family safe.
     * @return boolean : Valid or not.
     */
    public boolean isValidFamilySafe() {
        return isValidValue(this.mFamilySafe);
    }

    /**
     * @brief This method will return a valid value saved or not for artist song alert.
     * @return boolean : Valid or not.
     */
    public boolean isValidArtistSongAlert() {
        return isValidValue(this.mArtistAndSongAlert);
    }

    /**
     * @brief This method will return a valid value saved or not for sports alert.
     * @return boolean : Valid or not.
     */
    public boolean isValidSportsAlert() {
        return isValidValue(this.mSportsAlert);
    }

    /**
     * @brief  This method will return a valid value saved or not for all alerts.
     * @return boolean : Valid or not.
     */
    public boolean isValidAllAlerts() {
        return isValidValue(this.mAllAlert);
    }

    /**
     * @brief This is the setter method for tune start status.
     * @param tuneStart : Tune start enable or disabled.
     */
    public void setTuneStart(boolean tuneStart) {
        this.mTuneStart = enabledOrDisabled(tuneStart);
    }

    /**
     * @brief  This is the getter method for tune start status.
     * @return mTuneStart : Tune start enable or disabled.
     */
    public boolean getTuneStart() {
        return enabledOrDisabled(mTuneStart);
    }

    /**
     * @brief This is the getter method for family safe status.
     * @param familySafe : Family safe enable or disabled.
     */
    public void setFamilySafe(boolean familySafe) {
        this.mFamilySafe = enabledOrDisabled(familySafe);
    }

    /**
     * @brief  This is the getter method for family safe status.
     * @return mFamilySafe : Family safe enable or disabled.
     */
    public boolean getFamilySafe() {
        return enabledOrDisabled(mFamilySafe);
    }

    /**
     * @brief This is the setter method for artist and song alert status.
     * @param artistSongNotification : Artist and song alert enable or disabled.
     */
    public void setArtistSongNotification(boolean artistSongNotification) {
        this.mArtistAndSongAlert = enabledOrDisabled(artistSongNotification);
    }

    /**
     * @brief  This is the getter method for artist and song alert status.
     * @return mArtistAndSongAlert : Artist and song alert enable or disabled.
     */
    public boolean getArtistSongNotification() {
        return enabledOrDisabled(mArtistAndSongAlert);
    }

    /**
     * @brief This is the setter method for sports alerts status.
     * @param sportsAlert : Sports alerts enable or disabled.
     */
    public void setSportsAlert(boolean sportsAlert) {
        this.mSportsAlert = enabledOrDisabled(sportsAlert);
    }

    /**
     * @brief  This is the getter method for sports alerts status.
     * @return mSportsAlert : Sports alerts enable or disabled.
     */
    public boolean getSportsAlert() {
        return enabledOrDisabled(mSportsAlert);
    }

    /**
     * @brief This is the setter method for all alerts status.
     * @param notification :  All alerts enable or disabled.
     */
    public void setAllNotification(boolean notification) {
        this.mAllAlert = enabledOrDisabled(notification);
    }

    /**
     * @brief  This is the setter method for all alerts status.
     * @return mAllAlert :  All alerts enable or disabled.
     */
    public boolean getAllNotification() {
        return enabledOrDisabled(mAllAlert);
    }

    /**
     * @brief  This method is used to convert boolean to enable or disable int.
     * @param  status  : Boolean status enabled or disables.
     * @return Integer : Alert enabled or disabled.
     */
    private int enabledOrDisabled(boolean status) {
        return status ? SiriusxmConstants.AlertNotifications.ENABLE
                : SiriusxmConstants.AlertNotifications.DISABLE;
    }

    /**
     * @brief  This method is used to convert disable or enable to boolean.
     * @param  status  : Alert enabled or disabled.
     * @return Boolean : Boolean status enabled or disables.
     */
    private boolean enabledOrDisabled(int status) {
        return status == SiriusxmConstants.AlertNotifications.ENABLE;
    }

    /**
     * @brief  This method is used to check is alert variable have valid value or not.
     * @param  status  : Alert enabled or disabled.
     * @return Boolean : Boolean status valid or not.
     */
    private boolean isValidValue(int status) {
        return status == SiriusxmConstants.AlertNotifications.ENABLE
                || status == SiriusxmConstants.AlertNotifications.DISABLE;
    }

    /**
     * @return String value in readable format of the object.
     * @brief This method will print the object members in string format.
     */
    @Override
    public String toString() {
        return "ProfileSetting{"
                + "TS=" + mTuneStart
                + "|FS=" + mFamilySafe
                + "|AA=" + mArtistAndSongAlert
                + "|SA=" + mSportsAlert
                + "|ALL=" + mAllAlert + '}';
    }
}