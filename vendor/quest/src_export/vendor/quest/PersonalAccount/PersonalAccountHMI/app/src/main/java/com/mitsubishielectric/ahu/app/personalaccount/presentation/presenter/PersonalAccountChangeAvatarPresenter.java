/**
 * @file       PersonalAccountChangeAvatarPresenter.java
 * @brief      PersonalAccountChangeAvatarPresenter class act as a interface between Profile
 *             Change Avatar view and model.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Gina Mathew
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountChangeAvatarModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountChangeAvatarView;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;

/**
 * @brief PersonalAccountChangeAvatarPresenter class act as a interface between
 *        Profile Change Avatar view and  model.
 */
public class PersonalAccountChangeAvatarPresenter implements IPersonalAccountChangeAvatarPresenter {

    /**
     * Instance of Profile  Change Avatar Model interface.
     */
    private PersonalAccountChangeAvatarModel mProfileChangeAvatarModel;

    /**
     * Instance of Profile  Change Avatar Model interface.
     */
    private IPersonalAccountChangeAvatarView mProfileChangeAvatarView;

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Constructor of PersonalAccountChangeAvatarPresenter.
     */
    public PersonalAccountChangeAvatarPresenter(IPersonalAccountChangeAvatarView profileChangeAvatarFragment) {
        mProfileChangeAvatarModel = new PersonalAccountChangeAvatarModel();
        mProfileChangeAvatarView = profileChangeAvatarFragment;
    }

    /**
     * @brief Method to get available avatar from service
     */
    @Override
    public void getAvailableAvatar() {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_PRESENTER_GET_AVAILABLE_AVATAR);
        List<PersonalAvatarData> availableAvatar = mProfileChangeAvatarModel.getAvailableAvatar();
        mProfileChangeAvatarView.updateAllAvatarView(availableAvatar, UiConstants.CHANGE_AVATAR_MODE);
    }

    /**
     * @brief Method to set avatar to service.
     * @param accountId : Id of current account id.
     */
    @Override
    public void setAccountAvatar(int accountId, int avatar) {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_PRESENTER_SET_AVATAR_ACCOUNT_ID, accountId);
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_PRESENTER_SET_AVATAR_ID, avatar);
        int status = mProfileChangeAvatarModel.setAccountAvatar(accountId, avatar);
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_PRESENTER_SET_AVATAR_STATUS, status);
        if (status != PersonalAccountConstants.OperationStatus.FAILURE) {
            if (PersonalAccountUtilities.isNewProfileSetupValue()
                    == UiConstants.PROFILE_SETUP_START_EDIT_USERNAME) {
                mProfileChangeAvatarModel.notifyAppEvent(PersonalAccountConstants
                        .AppEventType.GET_STARTED_COMPLETE);
            }
            PersonalAccountUtilities.setNewProfileSetupValue(UiConstants.PROFILE_SETUP_EDIT_AVATAR);
            mProfileChangeAvatarView.updateEditTabView();
        } else {
            mLogUtility.warn(LogUtilityConstants.PA_CHANGE_AVATAR_PRESENTER_SET_ACCOUNT_AVATAR_FAILED);
        }
    }

    @Override
    public void getAvailableAvatarCategory(boolean editAvatarFlag, int selectedAvatarId) {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_PRESENTER_GET_AVAILABLE_AVATAR_CATEGORY);
        List<PersonalAvatarData> availableAvatar = mProfileChangeAvatarModel
                .getAvailableAvatarCategory(editAvatarFlag, selectedAvatarId);
        mLogUtility.info(LogUtilityConstants
                .PA_CHANGE_AVATAR_PRESENTER_GET_AVAILABLE_AVATAR_DATA, availableAvatar.size());
        mProfileChangeAvatarView.updateAllAvatarCategoryView(availableAvatar);
    }

    /**
     * @brief Method to clear instance
     */
    @Override
    public void nullifyInstance() {
        mProfileChangeAvatarView = null;
        mProfileChangeAvatarModel = null;
    }

    /**
     * @brief Method to get available avatar.
     */
    @Override
    public void getAvatarByCategory(String category, int mode) {
        List<PersonalAvatarData> availableAvatars = mProfileChangeAvatarModel.getAvatarByCategory(category);
        mLogUtility.info(LogUtilityConstants
                .PA_CHOOSE_AVATAR_PRESENTER_AVAILABLE_AVATAR_COUNT, availableAvatars.size());
        if (mProfileChangeAvatarView != null) {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_PRESENTER_GET_AVATAR_BY_CATEGORY_UPDATE_CALLED);
            if (mode == UiConstants.ITEM_SELECTION) {
                mProfileChangeAvatarView.updateAllAvatarViewFiltering(availableAvatars, UiConstants.CHANGE_AVATAR_MODE);
            } else {
                mProfileChangeAvatarView.updateAllAvatarView(availableAvatars, UiConstants.CHANGE_AVATAR_MODE);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_PRESENTER_GET_AVATAR_BY_CATEGORY_VIEW_NULL);
        }
    }
}
