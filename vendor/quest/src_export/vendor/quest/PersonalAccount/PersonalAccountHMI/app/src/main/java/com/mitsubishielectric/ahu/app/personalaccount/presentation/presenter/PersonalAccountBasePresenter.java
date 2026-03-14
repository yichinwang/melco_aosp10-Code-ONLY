/**
 * @file        PersonalAccountBasePresenter.java
 * @brief       This file contains the profile base presenter implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION .
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.IPersonalAccountBaseModelNotify;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountBaseModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountBaseView;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief PersonalAccountBasePresenter contains the base implementation for IPersonalAccountBasePresenter.
 */
public class PersonalAccountBasePresenter implements IPersonalAccountBasePresenter, IPersonalAccountBaseModelNotify {

    /**
     * Instance of Profile main model instance.
     */
    private final PersonalAccountBaseModel mProfileBaseModel;

    /**
     * Instance of IPersonalAccountBaseView.
     */
    private final IPersonalAccountBaseView mProfileBaseView;

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Parameterized constructor of PersonalAccountBasePresenter.
     * @param profileBaseView : Instance of IPersonalAccountBaseView.
     */
    public PersonalAccountBasePresenter(IPersonalAccountBaseView profileBaseView) {
        mProfileBaseView = profileBaseView;
        mProfileBaseModel = new PersonalAccountBaseModel();
        mProfileBaseModel.addPresenterListener(PersonalAccountBasePresenter.this);
    }

    /**
     * @brief Method to initialize service.
     * @param context : Application context.
     */
    @Override
    public void initialize(Context context) {
        mProfileBaseModel.initializeService(context);
    }

    /**
     * @brief Method to start observe profile properties.
     */
    @Override
    public void startObserving() {
        mProfileBaseModel.startObserving();
    }

    /**
     * @brief Method to start observe profile properties.
     */
    @Override
    public void stopObserving() {
        mProfileBaseModel.stopObserving();
    }

    /**
     * @brief Method to notify service connection status to update the tab view.
     */
    @Override
    public void onServiceConnected(int connectionStatus) {
        mLogUtility.info(LogUtilityConstants.PA_BASE_PRESENTER_SERVICE_CONNECTION_STATUS, connectionStatus);
        if (connectionStatus == UiConstants.SERVICE_CONNECTION_SUCCESS) {
            PersonalAccountUtilities.setValetModePopup(false);
            mProfileBaseView.updateTabs();
        } else {
            mLogUtility.warn(LogUtilityConstants.PA_BASE_PRESENTER_SERVICE_CONNECTED_FAILED);
        }
    }

    /**
     * @brief Method used when switching current account.
     * @param id : current switching account id.
     */
    @Override
    public void onAccountSwitch(int id) {
        mLogUtility.info(LogUtilityConstants.PA_BASE_PRESENTER_ACCOUNT_SWITCH_ID, id);
    }

    /**
     * @brief Interface to notify when account is switching to presenter.
     * @param accountId : account data.
     */
    @Override
    public void onAccountSwitching(int accountId) {
        PersonalAccountData personalAccountData = mProfileBaseModel.activeAccountSwitching(accountId);
        mProfileBaseView.onAccountLoading(personalAccountData);
    }

    /**
     * @brief Method used to switch to last active account.
     */
    @Override
    public void switchToLastAccount() {
        PersonalAccountData personalAccountData = mProfileBaseModel.getLastActiveAccount();
        if (personalAccountData != null) {
            mProfileBaseView.onAccountLoading(personalAccountData);
        }
    }

    /**
     * @brief  Method used to un initialize the presenter.
     * @param context Application context
     */
    @Override
    public void unInitialize(Context context) {
        if (mProfileBaseModel != null) {
            mProfileBaseModel.unInitializeService(context);
        }
    }

    /**
     * @brief Method to get timer running status
     * @return int : Timer running status
     */
    @Override
    public int getTimerRunningStatus() {
        return mProfileBaseModel.getTimerRunningStatus();
    }

    /**
     * @brief Method to set restriction state
     * @param status : restriction state
     */
    @Override
    public void setRestrictionStatus(boolean status) {
        mProfileBaseModel.setRestrictionStatus(status);
    }


    /**
     * @brief method to get last active profile screen
     * @return last active profile screen id
     */
    @Override
    public int getLastActiveProfileScreen() {
        return mProfileBaseModel.getLastActiveProfileScreen();
    }

    /**
     * @brief method to set last active profile screen
     * @param lastActiveProfileScreen : id of lastActiveProfileScreen
     */
    @Override
    public void setLastActiveProfileScreen(int lastActiveProfileScreen) {
        mProfileBaseModel.setLastActiveProfileScreen(lastActiveProfileScreen);
    }

    @Override
    public String getTopActivity() {
        return mProfileBaseModel.getTopActivity();
    }

    /**
     * @brief Method to play bonk tone
     */
    @Override
    public void playBonkTone() {
        mProfileBaseModel.playBonkTone();
    }

    /**
     * @brief Method to get currently active account.
     * @return Current account object.
     */
    @Override
    public PersonalAccountData getActiveAccount() {
        return mProfileBaseModel.getLastActiveAccount();
    }

    @Override
    public boolean isServiceConnected() {
        return mProfileBaseModel.isServiceConnected();
    }

    /**
     * @brief Method to clear context.
    */
    @Override
    public void nullifyActivityContext() {
        if (mProfileBaseModel != null) {
            mProfileBaseModel.nullifyActivityContext();
        }
    }

    /**
     * @brief Interface to notify when account switching completed to presenter.
     * @param accountId : account data.
     */
    @Override
    public void onAccountSwitchCompleted(int accountId) {
        if (mProfileBaseView != null) {
            mProfileBaseView.onAccountSwitchCompleted();
        }
    }

    /**
     * @brief Interface to notify when account is deleting to presenter.
     * @param accountId : account data.
     */
    @Override
    public void onAccountDeleting(int accountId) {
        mLogUtility.info(LogUtilityConstants.PA_BASE_PRESENTER_ACCOUNT_DELETING_ID, accountId);
        mProfileBaseView.onAccountDeleting(accountId);
    }

    /**
     * @brief Method to notify Distraction status change.
     * @param distractionStatus : Status of Distraction.
     */
    @Override
    public void onDistractionStatusChanged(int distractionStatus) {
        mLogUtility.info(LogUtilityConstants.PA_BASE_PRESENTER_NOTIFY_DD_DISABLE_RESTRICTION_MODE, distractionStatus);
        notifyDistractionStatus(distractionStatus);
    }

    /**
     * @brief Method to notify distraction status to View.
     * @param distractionStatus : Distraction status.
     */
    private void notifyDistractionStatus(int distractionStatus) {
        if (distractionStatus == PersonalAccountConstants.JudgmentState.NOT_RESTRICTED) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_NOTIFY_DD_DISABLE_RESTRICTION_MODE);
            mProfileBaseView.disableRestrictionMode();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_NOTIFY_DD_ENABLE_RESTRICTION_MODE);
            mProfileBaseView.enableRestrictionMode();
        }
    }

    /**
     * @brief Method to notify restriction on tab click
     */
    @Override
    public void onRestrictTabClick() {
        mProfileBaseView.onRestrictTabClick();
    }

    /**
     * @brief Method to notify clear personal account
     */
    @Override
    public void onClearPersonalAccount() {
        mProfileBaseView.onClearPersonalAccount();
    }

    @Override
    public void onFinishProfileHmi() {
        mProfileBaseView.onFinishProfileHmi();
    }

    /**
     * @brief Method to notify update HMI
     */
    @Override
    public void updateHmi() {
        mProfileBaseView.updateHmi();
    }

    /**
     * @brief Method to notify cancel profile creation
     */
    @Override
    public void onCancelProfileCreation() {
        mProfileBaseView.onCancelProfileCreation();
    }

    /**
     * @brief Method for clear all popup
     */
    @Override
    public void onClearAllPopup() {
        mProfileBaseView.onClearAllPopup();
    }


    /**
     * @brief Method for notifying cpa event
     * @param data cloud connection status
     */
    @Override
    public void onCpaEvent(int data) {
        mProfileBaseView.onCpaEvent(data);
    }

    /**
     * @brief Method to notify cloud account may be later
     */
    @Override
    public void onNotifyMayBeLater() {
        mProfileBaseView.onNotifyMayBeLater();
    }
}
