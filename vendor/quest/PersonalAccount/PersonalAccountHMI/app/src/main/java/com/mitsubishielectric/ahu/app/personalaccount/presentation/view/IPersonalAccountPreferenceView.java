/**
 * @file        IProfileAllProfileTabView.java
 * @brief       This Class provides Interface details of Profile Preference fragment class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

/**
 * @brief This Class provides Interface details of Profile Preference fragment class.
 *        The below interface methods will be available for other classes to update the
 *        Profile Preference fragment Class.
 */
public interface IPersonalAccountPreferenceView {

    /**
     * @brief Interface to notify profile is created successfully.
     */
    void profileCreationSuccess();

    /**
     * @brief Interface to notify profile creation is failed.
     */
    void profileCreationFailed();
}
