/**
 * @file       PersonalAccountAvatarCategoryPresenter.java
 * @brief      PersonalAccountAvatarCategoryPresenter class act as a interface between Profile
 *             Change Avatar view and model.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Fayaz Nizar
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountAvatarCategoryModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountAvatarCategoryView;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;

/**
 * @brief PersonalAccountChangeAvatarPresenter class act as a interface between
 *        Profile Change Avatar Category view and  model.
 */
public class PersonalAccountAvatarCategoryPresenter implements IPersonalAccountAvatarCategoryPresenter {

    /**
     * Instance of Profile  Change Avatar Category Model interface.
     */
    private PersonalAccountAvatarCategoryModel mProfileAvatarCategoryModel;

    /**
     * Instance of Profile  Change Avatar Category Model interface.
     */
    private IPersonalAccountAvatarCategoryView mProfileAvatarCategoryView;

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Constructor of PersonalAccountChangeAvatarPresenter.
     */
    public PersonalAccountAvatarCategoryPresenter(IPersonalAccountAvatarCategoryView profileChangeAvatarFragment) {
        mProfileAvatarCategoryModel = new PersonalAccountAvatarCategoryModel();
        mProfileAvatarCategoryView = profileChangeAvatarFragment;
    }

    /**
     * @brief Method to get available avatar from service
     * @param editAvatarFlag flag
     */
    @Override
    public void getAvailableAvatarCategory(boolean editAvatarFlag, int selectedAvatarId) {
        List<PersonalAvatarData> availableAvatar = mProfileAvatarCategoryModel
                .getAvailableAvatarCategory(editAvatarFlag, selectedAvatarId);
        mProfileAvatarCategoryView.updateAllAvatarCategoryView(availableAvatar);
    }

    /**
     * method to clear instance
     */
    @Override
    public void nullifyInstance() {
        mProfileAvatarCategoryView = null;
        mProfileAvatarCategoryModel = null;
    }
}
