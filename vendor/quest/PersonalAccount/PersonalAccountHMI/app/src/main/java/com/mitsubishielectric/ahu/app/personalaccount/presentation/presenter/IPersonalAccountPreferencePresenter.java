/**
 * @file        IProfilePreferencePresenter.java
 * @brief       This Class provides Interface details of Profile Edit-Tab Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

/**
 * @brief This Class provides Interface details of Profile Preference Fragment Class.
 *        The below interface methods will be available for other classes to update the
 *        Profile Preference Fragment Class.
 */
public interface IPersonalAccountPreferencePresenter {

    /**
     * @brief Interface to create new profile.
     * @param profileName : Name of the profile.
     * @param avatar : Avatar image detail.
     * @param restorePreference : Preference status.
     */
    void addProfile(String profileName, int avatar, int restorePreference);

    /**
     * @brief Method to get restriction state
     * @param status : restriction state
     */
    void setRestrictionStatus(boolean status);
}
