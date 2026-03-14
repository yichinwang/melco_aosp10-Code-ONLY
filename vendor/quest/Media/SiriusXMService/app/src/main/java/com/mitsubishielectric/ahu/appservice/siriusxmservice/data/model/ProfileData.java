/*
 * @file      ProfileData.java
 * @brief     This is the class for saving the profile settings and alerts.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth T S
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.model;

import com.siriusxm.emma.generated.Presets;
import com.siriusxm.emma.generated.VectorArtistAndSongAlert;
import com.siriusxm.emma.generated.VectorSportsFavoriteItem;

/**
 * @brief     This is the class for saving the profile settings and alerts.
 */
public class ProfileData {

    /**
     * Member variable for keeping profile settings varibales.
     */
    private ProfileSetting mProfileSetting;

    /**
     * Member variable for keeping sports alert emma object.
     */
    private VectorSportsFavoriteItem mVectorSportsFavoriteItem;

    /**
     * Member variable for keeping artist and song alerts.
     */
    private VectorArtistAndSongAlert mArtistAndSongAlert;

    /**
     * Member variable for keeping preset emma object.
     */
    private Presets mPresets;

    /**
     * Default constructor.
     */
    public ProfileData() {
        this.mProfileSetting = new ProfileSetting();
    }

    /**
     * @brief This method is getter method for profile settings.
     * @return ProfileSetting : Profile setting stored pojo class.
     */
    public ProfileSetting getProfileSetting() {
        return mProfileSetting;
    }

    /**
     * @brief This method is setter method for sports alert.
     * @param vectorSportsFavoriteItem : Emma sports alert object.
     */
    public void setVectorSportsFavoriteItem(VectorSportsFavoriteItem vectorSportsFavoriteItem) {
        this.mVectorSportsFavoriteItem = vectorSportsFavoriteItem;
    }


    /**
     * @brief This method is getter method for sports alert.
     * @return Preset : Emma sports alert object.
     */
    public VectorSportsFavoriteItem getVectorSportsFavoriteItem() {
        return mVectorSportsFavoriteItem;
    }

    /**
     * @brief This method is setter method for artist and song object.
     * @param artistAndSongAlert : Emma artist and song object.
     */
    public void setArtistAndSongAlert(VectorArtistAndSongAlert artistAndSongAlert) {
        this.mArtistAndSongAlert = artistAndSongAlert;
    }

    /**
     * @brief This method is getter method for preset.
     * @return Preset : Emma preset object.
     */
    public VectorArtistAndSongAlert getArtistAndSongAlert() {
        return mArtistAndSongAlert;
    }

    /**
     * @brief This method is setter method for presets.
     * @param presets : Emma preset object.
     */
    public void setPresets(Presets presets) {
        this.mPresets = presets;
    }

    /**
     * @brief This method is getter method for preset.
     * @return Preset : Emma preset object.
     */
    public Presets getPresets() {
        return mPresets;
    }

    /**
     * @return String value in readable format of the object.
     * @brief This method will print the object members in string format.
     */
    @Override
    public String toString() {
        return "ProfileData{"
                + "PS=" + mProfileSetting
                + "|Sports=" + (mVectorSportsFavoriteItem != null
                && !mVectorSportsFavoriteItem.isNull() ? mVectorSportsFavoriteItem.size() : "empty")
                + "|ArtistSong=" + (mArtistAndSongAlert != null
                && !mArtistAndSongAlert.isNull() ? mArtistAndSongAlert.size() : "empty")
                + "|Preset=" + (mPresets != null && !mPresets.isNull() ? mPresets.count() : "empty") + '}';
    }
}
