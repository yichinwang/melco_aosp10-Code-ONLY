/**
  @file        ProfileAddNameFragment.java
 * @brief       This file contains the account all tab presenter implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION .
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import static com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants.DATA_VALUE_ZERO;

import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.IPersonalAccountAllTabModelNotify;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountAllTabModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountAllProfileTabView;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountAllTabFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;



/**
 * @brief PersonalAccountAllTabPresenter contains the implementation for IPersonalAccountAllTabPresenter.
 */
public class PersonalAccountAllTabPresenter implements IPersonalAccountAllTabPresenter,
        IPersonalAccountAllTabModelNotify {

    /**
     * Instance of MvpTemplate main view interface.
     */
    private final IPersonalAccountAllProfileTabView mProfileAllTabView;

    /**
     * Instance of Profile All Tab Model interface.
     */
    private final PersonalAccountAllTabModel mProfileAllTabModel;

    /**
     * Variable to denote profile status.
     */
    private int mAllProfileCount = 0;

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Constructor of PersonalAccountAllTabPresenter.
     * @param profileAllTabFragment : Instance of PersonalAccountAllTabFragment.
     */
    public PersonalAccountAllTabPresenter(PersonalAccountAllTabFragment profileAllTabFragment) {
        mProfileAllTabView = profileAllTabFragment;
        mProfileAllTabModel = new PersonalAccountAllTabModel();
        mProfileAllTabModel.addPresenterListener(PersonalAccountAllTabPresenter.this);
    }

    /**
     * @brief Method to get all profile details.
     */
    @Override
    public void loadAllProfileView() {
        ArrayList<PersonalAccountData> profileList = (ArrayList<PersonalAccountData>) mProfileAllTabModel
                .getAllAccounts();
        if (profileList != null) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_LOAD_VIEW_PROFILE_LIST_NOT_NULL);

            //  Set driver distraction status
            int driverDistractionStatus = mProfileAllTabModel.getDriverDistractionStatus();
            mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_LOAD_VIEW_DD_STATUS, driverDistractionStatus);
            if (driverDistractionStatus == PersonalAccountConstants.JudgmentState.NOT_RESTRICTED) {
                mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_LOAD_VIEW_DD_OFF);
                mProfileAllTabView.disableRestrictionMode();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_LOAD_VIEW_DD_ON);
                mProfileAllTabView.enableRestrictionMode();
            }

            // Set profile count status
            mAllProfileCount = profileList.size();
            mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_LOAD_VIEW_PROFILE_COUNT, mAllProfileCount);
            if (mAllProfileCount >= UiConstants.MAX_PROFILE) {
                mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_LOAD_VIEW_MAX_REACHED);
                mProfileAllTabView.maxProfileReachedTextVisibility(true);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_LOAD_VIEW_MAX_NOT_REACHED);
                mProfileAllTabView.maxProfileReachedTextVisibility(false);
            }

            // Set valet mode status
            int valetModeStatus = mProfileAllTabModel.getValetModeStatus();
            mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_LOAD_VIEW_VALET_STATUS, valetModeStatus);
            if (valetModeStatus == PersonalAccountConstants.VALET_MODE_ACTIVE) {
                mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_LOAD_VIEW_VALET_ACTIVE);
                mProfileAllTabView.activateValetMode();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_LOAD_VIEW_VALET_NOT_ACTIVE);
                mProfileAllTabView.deactivateValetMode();
            }
            // Update profile view
            mProfileAllTabView.updatedAllProfileView(profileList);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_LOAD_VIEW_PROFILE_LIST_NULL);
        }
    }

    /**
     * @brief Method to start account switching.
     * @param accountId : Id of account.
     */
    @Override
    public void switchAccount(int accountId) {
        mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_SWITCH_ACCOUNT_ID, accountId);
        PersonalAccountUtilities.setChangeUserTempName(null);
        int status = mProfileAllTabModel.switchAccount(accountId);
        if (status == PersonalAccountConstants.OperationStatus.SUCCESS) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_SWITCH_ACCOUNT_STATUS, "Switch account success");
        } else if (status == PersonalAccountConstants.OperationStatus.SUCCESS_DRIVER_DISTRACTION_RESTRICTED) {
            PersonalAccountData activePersonalAccountData = mProfileAllTabModel.getActiveProfile();
            if (activePersonalAccountData.getMemorySeat() > DATA_VALUE_ZERO && isMemorySeatAvailable()) {
                mProfileAllTabView.showDriverDistractionPopupWithTone(activePersonalAccountData);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_SWITCH_ACCOUNT_STATUS, "Account switch failed");
        }
    }

    /**
     * @brief Method to set Profile Order.
     * @param profileOrder : List of profile names in order
     * @return int : Status of profile order setting
     */
    @Override
    public int setProfileOrder(List<String> profileOrder) {
        int status = mProfileAllTabModel.setProfileOrder(profileOrder);
        if (status == PersonalAccountConstants.OperationStatus.SUCCESS) {
            mProfileAllTabView.setProfileOrderSuccess(status);
            mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_SET_PROFILE_ORDER_STATUS, "Profile Reorder Success");
        } else {
            mProfileAllTabView.setProfileOrderFailure(status);
            mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_SET_PROFILE_ORDER_STATUS, "Profile Reorder failed");
        }
        return status;
    }

    /**
     * @brief Method to get driver distraction status.
     */
    @Override
    public int getDriverDistractionStatus() {
        int distractionStatus = mProfileAllTabModel.getDriverDistractionStatus();
        mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_GET_DD_STATUS, distractionStatus);
        notifyDistractionStatus(distractionStatus);
        return distractionStatus;
    }

    /**
     * @brief Method to start observe profile properties.
     */
    @Override
    public void startObserving() {
        mProfileAllTabModel.startObserving();
    }

    /**
     * @brief Method to start observe profile properties.
     */
    @Override
    public void stopObserving() {
        mProfileAllTabModel.stopObserving();
    }

    /**
     * @brief Method to play bonk tone
     */
    @Override
    public void playBonkTone() {
        mProfileAllTabModel.playBonkTone();
    }

    @Override
    public String getCurrentCpaAccountName() {
        return mProfileAllTabModel.getCurrentCpaAccountName();
    }

    /**
     * @brief Method to get vehicle model
     * @return int : vehicle model
     */
    @Override
    public int getVehicleModel() {
        return mProfileAllTabModel.getVehicleModel();
    }

    /**
     * @brief Method to get valet mode status
     * @return int : valet mode status
     */
    @Override
    public int getValetModeStatus() {
        return mProfileAllTabModel.getValetModeStatus();
    }

    /**
     * @brief Method to get cloud connection status
     */
    @Override
    public boolean getCloudConnectionStatus() {
        return mProfileAllTabModel.getCloudConnectionStatus();
    }

    /**
     * @brief Method to get account switch status
     * @return int : account switch status
     */
    @Override
    public int getAccountSwitchStatus() {
        return mProfileAllTabModel.getAccountSwitchStatus();
    }

    /**
     * @brief Method to get restriction status
     * @return boolean : restriction status
     */
    @Override
    public boolean getRestrictionStatus() {
        return mProfileAllTabModel.getRestrictionStatus();
    }

    /**
     * @brief Method to set restriction status
     * @param status : restriction state
     */
    @Override
    public void setRestrictionStatus(boolean status) {
        mProfileAllTabModel.setRestrictionStatus(status);
    }

    /**
     * @brief Method to get top activity
     * @return String : Top activity name
     */
    @Override
    public String getTopActivity() {
        return mProfileAllTabModel.getTopActivity();
    }

    /**
     * @brief change memory seat of current account using hard key
     * @param accountId : Id of account.
     * @param memorySeat : new memory seat
     */
    @Override
    public int setHardKeyMemorySeatToAccount(int accountId, int memorySeat) {
        return mProfileAllTabModel.setHardKeyMemorySeatToAccount(accountId, memorySeat);
    }

    @Override
    public void updateProfileViewWithMemorySeat() {
        ArrayList<PersonalAccountData> profileList = (ArrayList<PersonalAccountData>) mProfileAllTabModel
                .getAllAccounts();
        mProfileAllTabView.updatedProfileViewWithMemorySeat(profileList);
    }

    @Override
    public void setLastActiveProfileScreen(int lastActiveProfileScreen) {
        mProfileAllTabModel.setLastActiveProfileScreen(lastActiveProfileScreen);
    }

    /**
     * @brief method to get memory seat feature availability
     * @return boolean : memory seat availability
     */
    @Override
    public boolean isMemorySeatAvailable() {
        return mProfileAllTabModel.isMemorySeatApplicable(getVehicleModel());
    }

    /**
     * @brief Method to notify Distraction status change.
     * @param distractionStatus : Status of Distraction.
     */
    @Override
    public void onDistractionStatusChanged(int distractionStatus) {
        mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_ON_DD_STATE_CHANGED, distractionStatus);
        notifyDistractionStatus(distractionStatus);
    }

    /**
     * @brief Method to notify valet mode status changes
     * @param valetModeStatus : Status of valet mode
     */
    @Override
    public void onValetModeStatusChanged(int valetModeStatus) {
        if (valetModeStatus == PersonalAccountConstants.VALET_MODE_ACTIVE) {
            mProfileAllTabView.activateValetMode();
        } else {
            mProfileAllTabView.deactivateValetMode();
        }
    }

    /**
     * @brief Interface to notify ign off status to presenter.
     */
    @Override
    public void onIgnOffEvent() {
        mProfileAllTabView.onIgnOffEvent();
    }



    /**
     * @brief Method to notify distraction status to View.
     * @param distractionStatus : Distraction status.
     */
    private void notifyDistractionStatus(int distractionStatus) {
        if (distractionStatus == PersonalAccountConstants.JudgmentState.NOT_RESTRICTED) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_NOTIFY_DD_DISABLE_RESTRICTION_MODE);
            mProfileAllTabView.disableRestrictionMode();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_NOTIFY_DD_ENABLE_RESTRICTION_MODE);
            mProfileAllTabView.enableRestrictionMode();
        }
    }
}
