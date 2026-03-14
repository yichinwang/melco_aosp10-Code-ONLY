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
public interface IPersonalAccountCustomLargeWelcomeView {

    /**
     * @brief Interface to update the All Profile view with current profiles.
     * @param profileList : List of the currently available profiles.
     */
    void updatedAllProfileView(List<PersonalAccountData> profileList);

    /**
     * @brief Interface to enable restriction mode.
     */
    void enableRestrictionMode();

}
