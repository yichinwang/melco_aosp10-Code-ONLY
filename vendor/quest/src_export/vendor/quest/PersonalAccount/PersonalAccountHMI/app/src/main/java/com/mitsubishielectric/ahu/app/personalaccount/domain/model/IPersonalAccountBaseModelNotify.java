/**
 * @file        IProfileBaseModelNotify.java
 * @brief       This Class provides Interface details of Profile Base Model Notify Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

/**
 * @brief This Class provides Interface details of Profile Base Model Notify Class.
 *        The below interface methods will be available for other classes to update the
 *        Profile Base Presenter Class.
 */
public interface IPersonalAccountBaseModelNotify {

    /**
     * @brief Interface to notify service connection status to presenter.
     * @param connectionStatus : Status whether service is connected.
     */
    void onServiceConnected(int connectionStatus);

    /**
     * @brief Interface to notify when account is switching to presenter.
     * @param accountId : account data.
     */
    void onAccountSwitching(int accountId);

    /**
     * @brief Interface to notify when account switching completed to presenter.
     * @param accountId : account data.
     */
    void onAccountSwitchCompleted(int accountId);

    /**
     * @brief Interface to notify when account is deleting to presenter.
     * @param accountId : account data.
     */
    void onAccountDeleting(int accountId);

    /**
     * @brief Interface to notify restrict tab click
     */
    void onRestrictTabClick();

    /**
     * @brief Interface to notify clear personal account trigger
     */
    void onClearPersonalAccount();

    /**
     * @brief Interface to notify finishing profile hmi
     */
    void onFinishProfileHmi();

    /**
     * @brief Interface to notify cancel profile creation by click on other windows,status bar
     */
    void onCancelProfileCreation();

    /**
     * @brief Interface to notify cloud account event
     */
    void onCpaEvent(int data);

    /**
     * @brief Interface to notify cloud account may be later
     */
    void onNotifyMayBeLater();

    /**
     * @brief Interface to notify updateHMI
     */
    void updateHmi();

    /**
     * @brief Interface to notify distraction status to presenter.
     * @param distractionStatus : Status of Distraction.
     */
    void onDistractionStatusChanged(int distractionStatus);

    /**
     * @brief Method for clear all popup
     */
    void onClearAllPopup();
}
