/**
 * @file        IProfileChangeNameModel.java
 * @brief       This Class provides Interface details of Profile Change Name Model Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Gina Mathew
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

/**
 * @brief This Class provides Interface details of Profile Change Name Model Class.
 *        The below interface methods will be available for other classes to update the
 *        Profile Change Name Model Class.
 */
public interface IPersonalAccountChangeNameModel {

    /**
     * @brief Interface to set profile name to service.
     * @param accountId : Id of account.
     * @param profileNewName : New profile name.
     * @return int : Status.
     */
    int setAccountName(int accountId, String profileNewName);

    /**
     * @brief Interface to set full screen visibility
     * @param status : Status of full screen
     */
    void setFullScreenVisible(boolean status);

    /**
     * @brief This method request to play confirm tone after a key press.
     */
    void onKeyPressed();
}
