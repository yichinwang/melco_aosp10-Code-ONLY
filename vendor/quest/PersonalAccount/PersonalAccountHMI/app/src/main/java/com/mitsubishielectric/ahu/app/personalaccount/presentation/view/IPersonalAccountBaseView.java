/**
 * @file        IPersonalAccountBaseView.java
 * @brief       This Class provides Interface details of Profile Base Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;

/**
 * @brief This Class provides Interface details of Profile Base Fragment Class.
 *        The below interface methods will be available for other classes to update the
 *        Profile Base fragment Class.
 */
public interface IPersonalAccountBaseView {

    /**
     * @brief Interface to update the tabs in profile when service is connected.
     */
    void updateTabs();

    /**
     * @brief Interface to notify profile switching is completed.
     */
    void onAccountSwitchCompleted();

    /**
     * @brief Interface to notify the profile details are updated.
     */
    void onAccountDetailsUpdate();

    /**
     * @brief Interface to notify when account is switching to presenter.
     * @param accountId : account data.
     */
    void onAccountSwitching(int accountId);

    /**
     * @brief Interface to notify when account is deleting to presenter.
     * @param accountId : account data.
     */
    void onAccountDeleting(int accountId);

    /**
     * @brief Method used to handle when account is loading.
     * @param personalAccountData : Instance of PersonalAccountData.
     */
    void onAccountLoading(PersonalAccountData personalAccountData);


    /**
     * @brief  Method used to switch to last active account.
     */
    void onSwitchToLastAccount();

    /**
     * Method to update the UI when configuration changes
     */
    void updateConfiguration();

    /**
     * @brief Interface to notify restrict tab click
     */
    void onRestrictTabClick();

    /**
     * @brief Interface to notify clear personal account triggered
     */
    void onClearPersonalAccount();

    /**
     * @brief Interface to notify finish Profile Hmi
     */
    void onFinishProfileHmi();

    /**
     * @brief Interface to notify cancel profile creation triggered
     */
    void onCancelProfileCreation();

    /**
     * @brief Interface to notify cloud account event
     */
    void onCpaEvent(int event);

    /**
     * @brief Interface to notify cloud account may be later
     */
    void onNotifyMayBeLater();

    /**
     * @brief Interface to notify to update HMI
     */
    void updateHmi();

    /**
     * @brief Interface to enable restriction mode.
     */
    void enableRestrictionMode();

    /**
     * @brief Interface to disable restriction mode.
     */
    void disableRestrictionMode();

    /**
     * @brief Method for clear all popup
     */
    void onClearAllPopup();
}
