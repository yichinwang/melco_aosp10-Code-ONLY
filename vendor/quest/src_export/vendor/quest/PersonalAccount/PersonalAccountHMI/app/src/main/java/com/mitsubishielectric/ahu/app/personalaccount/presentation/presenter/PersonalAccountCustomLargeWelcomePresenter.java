/**
 @file          PersonalAccountCustomLargeWelcomePresenter.java
 * @brief       This file contains the account all tab presenter implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION .
 *              ALL RIGHTS RESERVED.
 * @author      Binil S
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import android.os.AsyncTask;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.IPersonalAccountAllTabModelNotify;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountCustomLargeWelcomeModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountCustomLargeWelcomeView;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountCustomLargeWelcomeFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;

/**
 * @brief PersonalAccountAllTabPresenter contains the implementation for IPersonalAccountAllTabPresenter.
 */
public class PersonalAccountCustomLargeWelcomePresenter implements IPersonalAccountCustomWelcomePresenter,
        IPersonalAccountAllTabModelNotify {
    /**
     * Instance of MvpTemplate main view interface.
     */
    private IPersonalAccountCustomLargeWelcomeView mProfileAccountCustomLargeWelcomeView;

    /**
     * Instance of Profile All Tab Model interface.
     */
    private PersonalAccountCustomLargeWelcomeModel mProfilePersonalAccountCustomLargeWelcomeModel;

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Constructor of PersonalAccountAllTabPresenter.
     * @param personalAccountCustomLargeWelcomeFragment : Instance of PersonalAccountCustomLargeWelcomeFragment.
     */
    public PersonalAccountCustomLargeWelcomePresenter(PersonalAccountCustomLargeWelcomeFragment
                                                              personalAccountCustomLargeWelcomeFragment) {
        mProfileAccountCustomLargeWelcomeView = personalAccountCustomLargeWelcomeFragment;
        mProfilePersonalAccountCustomLargeWelcomeModel = new PersonalAccountCustomLargeWelcomeModel();
    }

    /**
     * @brief Method to get all profile details.
     */
    @Override
    public void loadAllProfileView() {
        new FetchAllProfileAsyncTask().execute();
    }

    /**
     * @brief  AsyncTask to fetch the profile details
     */
    private class FetchAllProfileAsyncTask extends AsyncTask<Void, Void, List<PersonalAccountData>> {

        @Override
        protected List<PersonalAccountData> doInBackground(Void[] voids) {
            List<PersonalAccountData> profileList = mProfilePersonalAccountCustomLargeWelcomeModel
                    .getAllAccounts();
            return profileList;
        }

        @Override
        protected void onPostExecute(List<PersonalAccountData> profileList) {
            super.onPostExecute(profileList);
            int profileSize = profileList.size();
            mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_PROFILE_LIST_POST_EXECUTE, profileSize);
            if (profileSize > UiConstants.COMMON_DATA_VALUE_ZERO) {
                mProfileAccountCustomLargeWelcomeView.updatedAllProfileView(profileList);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_LOAD_VIEW_PROFILE_LIST_NULL);
            }
        }
    }

    /**
     * @brief Method to start account switching.
     * @param accountId : Id of account.
     */
    @Override
    public void switchAccount(int accountId) {
        mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_SWITCH_ACCOUNT_ID, accountId);
        int status = mProfilePersonalAccountCustomLargeWelcomeModel.switchAccount(accountId);
        if (status == PersonalAccountConstants.OperationStatus.SUCCESS) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_SWITCH_ACCOUNT_STATUS, "Switch account success");
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_SWITCH_ACCOUNT_STATUS, "Account switch failed");
        }
    }

    /**
     * @brief Method to get driver distraction status.
     */
    @Override
    public int getDriverDistractionStatus() {
        int distractionStatus = mProfilePersonalAccountCustomLargeWelcomeModel.getDriverDistractionStatus();
        mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_GET_DD_STATUS, distractionStatus);
        notifyDistractionStatus(distractionStatus);
        return distractionStatus;
    }

    /**
     * @brief Method to set Profile Order.
     * @param profileOrder : List of profile names in order
     * @return int : Status of profile order setting
     */
    @Override
    public int setProfileOrder(List<String> profileOrder) {
        int status = mProfilePersonalAccountCustomLargeWelcomeModel.setProfileOrder(profileOrder);
        mLogUtility.info(LogUtilityConstants.PA_CUSTM_LARG_WEL_PRESENTER_SET_PROFILE_REORDER_STATUS, status);
        if (status == PersonalAccountConstants.OperationStatus.SUCCESS) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_SET_PROFILE_ORDER_STATUS, "Profile Reorder Success");
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_SET_PROFILE_ORDER_STATUS, "Profile Reorder failed");
        }
        return status;
    }

    @Override
    public void playBonkTone() {
        mProfilePersonalAccountCustomLargeWelcomeModel.playBonkTone();
    }

    /**
     * @brief Method to get top activity
     * @return String : Top activity name
     */
    @Override
    public String getTopActivity() {
        return mProfilePersonalAccountCustomLargeWelcomeModel.getTopActivity();
    }

    /**
     * @brief Method to get vehicle model
     * @return int : vehicle model
     */
    @Override
    public int getVehicleModel() {
        return mProfilePersonalAccountCustomLargeWelcomeModel.getVehicleModel();
    }

    /**
     * @brief method to get memory seat feature availability
     * @return boolean : memory seat availability
     */
    @Override
    public boolean isMemorySeatApplicable() {
        return mProfilePersonalAccountCustomLargeWelcomeModel.isMemorySeatApplicable(getVehicleModel());
    }

    /**
     * @brief method used to clear instance.
     */
    @Override
    public void nullifyInstance() {
        mProfileAccountCustomLargeWelcomeView = null;
        mProfilePersonalAccountCustomLargeWelcomeModel = null;
    }


    @Override
    public void onDistractionStatusChanged(int distractionStatus) {
        mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_ON_DD_STATE_CHANGED, distractionStatus);
        notifyDistractionStatus(distractionStatus);
    }

    /**
     * @brief Method to notify distraction status to View.
     * @param distractionStatus : Distraction status.
     */
    private void notifyDistractionStatus(int distractionStatus) {
        if (distractionStatus == PersonalAccountConstants.JudgmentState.RESTRICTED) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_PRESENTER_NOTIFY_DD_ENABLE_RESTRICTION_MODE);
            mProfileAccountCustomLargeWelcomeView.enableRestrictionMode();
        }
    }

    @Override
    public void onValetModeStatusChanged(int valetModeStatus) {

    }

    @Override
    public void onIgnOffEvent() {

    }
}
