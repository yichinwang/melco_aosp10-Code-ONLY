/**
 * @file       PersonalAccountChangeWelcomePopupPresenter.java
 * @brief      PersonalAccountChangeWelcomePopupPresenter class act as a interface between
 *             Profile Change Welcome Popup view and model.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *             ALL RIGHTS RESERVED
 * @author     Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountChooseAvatarModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountChooseAvatarView;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountChooseAvatarFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;

/**
 * @brief PersonalAccountChooseAvatarPresenter class act as a interface between choose
 *        avatar view and choose avatar popup model.
 */
public class PersonalAccountChooseAvatarPresenter implements IPersonalAccountChooseAvatarPresenter {

    /**
     * Instance of IPersonalAccountChooseAvatarView.
     */
    private final IPersonalAccountChooseAvatarView mProfileChooseAvatarView;

    /**
     * Instance of PersonalAccountChooseAvatarModel.
     */
    private final PersonalAccountChooseAvatarModel mProfileChooseAvatarModel = new PersonalAccountChooseAvatarModel();

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Constructor of PersonalAccountChooseAvatarPresenter.
     * @param profileChooseAvatarFragment : Instance of PersonalAccountChooseAvatarFragment.
     */
    public PersonalAccountChooseAvatarPresenter(PersonalAccountChooseAvatarFragment profileChooseAvatarFragment) {
        mProfileChooseAvatarView = profileChooseAvatarFragment;
    }

    /**
     * @brief Method to get available avatar.
     */
    @Override
    public void getAvailableAvatar() {
        List<PersonalAvatarData> availableAvatars = mProfileChooseAvatarModel.getAvailableAvatars();
        mLogUtility.info(LogUtilityConstants
                .PA_CHOOSE_AVATAR_PRESENTER_AVAILABLE_AVATAR_COUNT, availableAvatars.size());
        if (mProfileChooseAvatarView != null) {
            mProfileChooseAvatarView.updateAvatarView(availableAvatars);
        } else {
            mLogUtility.info(LogUtilityConstants
                    .PA_CHOOSE_AVATAR_PRESENTER_AVAILABLE_AVATAR_VIEW_NULL, availableAvatars.size());
        }
    }

    /**
     * @brief Method to add new profile.
     * @param profileName : Name of the profile.
     * @param avatar : Avatar image detail.
     */
    @Override
    public void addProfile(String profileName, int avatar, int connectedAccountStatus) {
        int profileCreationStatus = mProfileChooseAvatarModel.addProfile(profileName, avatar, connectedAccountStatus);
        if (profileCreationStatus > PersonalAccountConstants.OperationStatus.SUCCESS) {
            mLogUtility.info(LogUtilityConstants
                    .PA_CHOOSE_AVATAR_PRESENTER_PROFILE_CREATION_SUCCESS, profileCreationStatus);
            mProfileChooseAvatarView.profileCreationSuccess(profileCreationStatus);
        } else {
            mLogUtility.info(LogUtilityConstants
                    .PA_CHOOSE_AVATAR_PRESENTER_PROFILE_CREATION_FAIL);
            mProfileChooseAvatarView.profileCreationFailed();
        }

    }

    @Override
    public void getAvailableAvatarCategory(boolean editAvatarFlag, int selectedAvatarId) {
        List<PersonalAvatarData> availableAvatar = mProfileChooseAvatarModel
                .getAvailableAvatarCategory(editAvatarFlag, selectedAvatarId);
        mProfileChooseAvatarView.updateAvatarCategoryView(availableAvatar);
    }

    /**
     * @brief Method to get available avatar.
     */
    @Override
    public void getAvatarByCategory(String category) {
        List<PersonalAvatarData> availableAvatars = mProfileChooseAvatarModel.getAvatarByCategory(category);
        mLogUtility.info(LogUtilityConstants
                .PA_CHOOSE_AVATAR_PRESENTER_AVAILABLE_AVATAR_COUNT, availableAvatars.size());
        if (mProfileChooseAvatarView != null) {
            mProfileChooseAvatarView.updateAvatarView(availableAvatars);
        } else {
            mLogUtility.info(LogUtilityConstants
                    .PA_CHOOSE_AVATAR_PRESENTER_GET_AVATAR_BYCATEGORY_VIEW_NULL);
        }
    }
}
