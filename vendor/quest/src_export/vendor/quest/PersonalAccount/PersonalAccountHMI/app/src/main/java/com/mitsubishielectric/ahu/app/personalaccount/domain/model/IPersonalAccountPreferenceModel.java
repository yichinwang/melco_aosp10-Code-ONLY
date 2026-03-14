/**
 * @file        IProfilePreferenceModel.java
 * @brief       This Class provides Interface details of Profile Preference Model Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

/**
 * @brief This Class provides Interface details of Profile Preference Model Class.
 *        The below interface methods will be available for other classes to update the
 *        Profile Preference Model Class.
 */
public interface IPersonalAccountPreferenceModel {

    /**
     * @brief Interface to add new profile to service.
     * @param profileName : Name of the new profile.
     * @param avatar : New avatar id.
     * @param restorePreference : Preference saving status.
     * @return int  : Profile creation status.
     */
    int addProfile(String profileName, int avatar, int restorePreference);

    /**
     * @brief Method to get restriction state
     * @param status : restriction state
     */
    void setRestrictionStatus(boolean status);
}
