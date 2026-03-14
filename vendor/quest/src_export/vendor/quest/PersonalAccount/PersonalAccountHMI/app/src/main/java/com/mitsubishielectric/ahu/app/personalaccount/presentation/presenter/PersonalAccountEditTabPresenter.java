/**
 * @file       PersonalAccountEditTabPresenter.java
 * @brief      PersonalAccountEditTabPresenter class act as a interface between
 *             Profile Edit Tab view and model.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *             ALL RIGHTS RESERVED
 * @author     Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import android.graphics.Bitmap;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.IPersonalAccountEditTabModelNotify;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountEditTabModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountEditTabView;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountEditTabFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief PersonalAccountEditTabPresenter class act as a interface between edit tab view and
 *        edi tab model.
 */
public class PersonalAccountEditTabPresenter implements IPersonalAccountEditTabPresenter,
        IPersonalAccountEditTabModelNotify, IPersonalAccountChangeMemorySeatPresenter {

    /**
     * Instance of Profile  Edit Tab Model interface.
     */
    private final PersonalAccountEditTabModel mProfileEditTabModel;

    /**
     * Instance of IPersonalAccountEditTabView.
     */
    private final IPersonalAccountEditTabView mProfileEditTabView;

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Constructor of PersonalAccountEditTabPresenter.
     * @param profileEditTabFragment : Instance of PersonalAccountEditTabPresenter.
     */
    public PersonalAccountEditTabPresenter(PersonalAccountEditTabFragment profileEditTabFragment) {
        mProfileEditTabModel = new PersonalAccountEditTabModel();
        mProfileEditTabView = profileEditTabFragment;
        mProfileEditTabModel.addPresenterListener(PersonalAccountEditTabPresenter.this);
    }

    /**
     * @brief Method to get active profile from service
     */
    @Override
    public void getActiveProfile() {
        PersonalAccountData activePersonalAccountData = mProfileEditTabModel.getActiveProfile();
        mProfileEditTabView.onUpdateActiveProfile(activePersonalAccountData);
    }

    /**
     * @brief Method to get driver distraction status.
     */
    @Override
    public int getDriverDistractionStatus() {
        int distractionStatus = mProfileEditTabModel.getDriverDistractionStatus();
        mLogUtility.info(LogUtilityConstants.PA_EDIT_PRESENTER_GET_DD_STATUS, distractionStatus);
        notifyDistractionStatus(distractionStatus);
        return distractionStatus;
    }

    /**
     * @brief Method to start observing profile property.
     */
    @Override
    public void startObserving() {
        mProfileEditTabModel.startObserving();
    }

    /**
     *  @brief Method to stop observing profile property.
     */
    @Override
    public void stopObserving() {
        mProfileEditTabModel.stopObserving();
    }

    /**
     * @brief Method to register tune knob service.
     */
    @Override
    public void tuneKnobRegisterService() {
        mProfileEditTabModel.tuneKnobRegisterService();
    }

    /**
     * @brief Method to unregister tune knob service.
     */
    @Override
    public void tuneKnobUnRegisterService() {
        mProfileEditTabModel.tuneKnobUnRegisterService();
    }

    /**
     * @brief Method to notify Distraction status change.
     * @param distractionStatus : Status of Distraction.
     */
    @Override
    public void onDistractionStatusChanged(int distractionStatus) {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_PRESENTER_ON_DD_STATUS_CHANGED_STATUS, distractionStatus);
        notifyDistractionStatus(distractionStatus);
    }

    /**
     * @brief Method used to handle hard key scroll selection event.
     */
    @Override
    public void onScrollEnter() {
        mProfileEditTabView.onScrollEnter();
    }

    /**
     * @brief Method used to handle hard key scroll left event.
     * @param stepSize : steps according to the scroll.
     */
    @Override
    public void onScrollLeft(int stepSize) {
        mProfileEditTabView.onScrollLeft(stepSize);
    }

    /**
     * @brief Method used to handle hard key scroll right event.
     * @param stepSize : steps according to the scroll.
     */
    @Override
    public void onScrollRight(int stepSize) {
        mProfileEditTabView.onScrollRight(stepSize);
    }

    /**
     * @brief Interface to notify screen off status to presenter.
     */
    @Override
    public void onScreenOffEvent() {
        mProfileEditTabView.onScreenOffEvent();
    }

    @Override
    public void onUpdateEditTabUiByInitiatedMemoryRecalls() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_PRESENTER_INITIATED_MEMORY_RECALL_UI_CHANGE);
        mProfileEditTabView.updateAccountScreen();
    }

    /**
     * @brief Method to play bonk tone
     */
    @Override
    public void playBonkTone() {
        mProfileEditTabModel.playBonkTone();
    }

    /**
     * @brief Method to get vehicle model
     * @return int : vehicle model
     */
    @Override
    public int getVehicleModel() {
        return mProfileEditTabModel.getVehicleModel();
    }

    /**
     * @brief Method to get top activity
     * @return String : Top activity name
     */
    @Override
    public String getTopActivity() {
        return mProfileEditTabModel.getTopActivity();
    }

    @Override
    public void setLastActiveProfileScreen(int lastActiveProfileScreen) {
        mProfileEditTabModel.setLastActiveProfileScreen(lastActiveProfileScreen);
    }

    /**
     * @brief Method to get all profile details
     * @return Profile List
     */
    @Override
    public List<PersonalAccountData> getAllDriverDetails() {
        ArrayList<PersonalAccountData> profileList = (ArrayList<PersonalAccountData>) mProfileEditTabModel
                .getAllAccounts();
        return profileList;
    }

    /**
     * @brief method to get memory seat feature availability
     * @param vehicleModel The Vehicle Model
     * @return boolean : memory seat availability
     */
    @Override
    public boolean isMemorySeatAvailable(int vehicleModel) {
        return mProfileEditTabModel.isMemorySeatAvailable(vehicleModel);
    }

    /**
     * @brief Method to notify an event top service
     * @param eventType : Event type
     */
    @Override
    public void notifyAppEvent(int eventType) {
        mProfileEditTabModel.notifyAppEvent(eventType);
    }

    /**
     * @brief Method to get active profile from service
     * @return activePersonalAccountData
     */
    @Override
    public PersonalAccountData getProfileData() {
        PersonalAccountData activePersonalAccountData = mProfileEditTabModel.getActiveProfile();
        return activePersonalAccountData;
    }

    /**
     * @brief Method to set bitmap image to view element
     * @param colorBitmap : image
     */
    @Override
    public void isColorAvatarShapeSquare(Bitmap colorBitmap) {
        mProfileEditTabView.isColorAvatarShapeSquare(mProfileEditTabModel.isAvatarShapeSquare(), colorBitmap);
    }

    /**
     * @brief Method to notify Distraction status change to View.
     * @param distractionStatus : Distraction status.
     */
    private void notifyDistractionStatus(int distractionStatus) {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_PRESENTER_NOTIFY_DD_STATUS, distractionStatus);
        if (distractionStatus == PersonalAccountConstants.JudgmentState.NOT_RESTRICTED) {
            mProfileEditTabView.disableRestrictionMode();
        } else {
            mProfileEditTabView.enableRestrictionMode();
        }
    }

    /**
     * @brief Method to change profile memory seat.
     * @param accountId : id of an account.
     * @param memorySeat : memory seat number
     */
    @Override
    public void setAccountMemorySeat(int accountId, int memorySeat) {
        mProfileEditTabModel.setAccountMemorySeat(accountId, memorySeat);
    }
}
