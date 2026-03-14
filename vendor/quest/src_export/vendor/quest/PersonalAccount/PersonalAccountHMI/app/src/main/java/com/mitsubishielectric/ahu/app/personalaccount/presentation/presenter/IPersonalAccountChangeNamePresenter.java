/**
 * @file        IPersonalAccountChangeNamePresenter.java
 * @brief       This Class provides Interface details of Profile Change Name Presenter
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

/**
 * @brief IPersonalAccountChangeNamePresenter defines interfaces available in Profile Change Name Presenter
 */
public interface IPersonalAccountChangeNamePresenter {

    /**
     * @brief Interface to set new profile name
     * @param accountId : Id of account
     * @param newAccountName : new account name
     */
    void setAccountName(int accountId, String newAccountName);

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
