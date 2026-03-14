/**
 * @file        IPersonalAccountBasePresenter.java
 * @brief       This Class provides Interface details of Profile Base Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;

/**
 * @brief This Class provides Interface details of Profile Base Fragment Class.
 *        The below interface methods will be available for other classes to update the
 *        Profile Base Fragment Class.
 */
public interface IPersonalAccountBasePresenter {

    /**
     * @brief Interface to initialize service.
     * @param context : Application context.
     */
    void initialize(Context context);

    /**
     * @brief Interface to start observe profile properties.
     */
    void startObserving();

    /**
     * @brief Interface to stop observe profile properties.
     */
    void stopObserving();

    /**
     * @brief Method used to notify when the account switches.
     * @param id : Id of current switching account.
     */
    void onAccountSwitch(int id);

    /**
     * @brief Method used to switch back to last active account.
     */
    void switchToLastAccount();

    /**
     * @brief  Method used to un initialize the presenter.
     * @param context Application context
     */
    void unInitialize(Context context);

    /**
     * @brief Method to get running status
     * @return int : Timer running status
     */
    int getTimerRunningStatus();


    /**
     * @brief Method to get restriction state
     * @param status : restriction state
     */
    void setRestrictionStatus(boolean status);

    /**
     * @brief Method to get last active profile screen
     * @return int : last active profile screen
     */
    int getLastActiveProfileScreen();

    /**
     * @brief Interface to set lastActiveProfileScreen id
     * @param lastActiveProfileScreen : Id of lastActiveProfileScreen
     */
    void setLastActiveProfileScreen(int lastActiveProfileScreen);

    /**
     * @brief Method to get top activity
     * @return String : Top activity name
     */
    String getTopActivity();

    /**
     * @brief Method to play bonk tone.
     */
    void playBonkTone();

    /**
     * Method to return the active account data
     * @return Current account data
     */
    PersonalAccountData getActiveAccount();

    boolean isServiceConnected();

    /**
     * @brief Method to clear context.
     */
    void nullifyActivityContext();
}
