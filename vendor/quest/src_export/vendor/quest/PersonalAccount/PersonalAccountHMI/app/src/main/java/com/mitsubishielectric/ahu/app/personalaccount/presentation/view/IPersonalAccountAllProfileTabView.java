/**
 * @file        IPersonalAccountAllProfileTabView.java
 * @brief       This Class provides Interface details of Profile All Profile Tab Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;

import java.util.List;

/**
 * @brief This Class provides Interface details of All Profile Tab Fragment Class.
 *        The below interface methods will be available for other classes to update the
 *        All Profile Tab fragment Class.
 */
public interface IPersonalAccountAllProfileTabView {

    /**
     * @brief Interface to update the All Profile view with current profiles.
     * @param profileList : List of the currently available profiles.
     */
    void updatedAllProfileView(List<PersonalAccountData> profileList);

    /**
     * @brief Interface to update the All Profile view with current profiles and memory seat.
     * @param profileList : List of the currently available profiles.
     */
    void updatedProfileViewWithMemorySeat(List<PersonalAccountData> profileList);

    /**
     * @brief Interface to notify the profile switching is completed.
     */
    void onProfileSwitchCompleted();

    /**
     * @brief Interface called when the profile reorder is success from the service
     * @param status : status returned from the service
     */
    void setProfileOrderSuccess(int status);

    /**
     * @brief Interface called when the profile reorder is failure from the service
     * @param status : status returned from the service
     */
    void setProfileOrderFailure(int status);

    /**
     * @brief Interface to enable restriction mode.
     */
    void enableRestrictionMode();

    /**
     * @brief Interface to disable restriction mode.
     */
    void disableRestrictionMode();

    /**
     * @brief Method to activate valet mode
     */
    void activateValetMode();

    /**
     * @brief Method to deactivate valet mode
     */
    void deactivateValetMode();

    /**
     * @brief Method used to set visibility of max profile reached text
     * @param visibilityStatus : true for show, false for hide
     */
    void maxProfileReachedTextVisibility(boolean visibilityStatus);

    /**
     * @brief Method to show driver distraction popup with bonk tone
     */
    void showDriverDistractionPopupWithTone(PersonalAccountData personalAccountData);

    /**
     * @brief Interface to update PersonalAccountAllTabFragment.
     */
    void onIgnOffEvent();

}
