/**
 * @file        PersonalAccountDialogModel.java
 * @brief       PersonalAccountBaseModel contains the profile dialog model implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.app.personalaccount.common.components.IPersonalAccountPropertyObserver;
import com.mitsubishielectric.ahu.app.personalaccount.common.components.PersonalAccountProperty;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief This Class provides implementation details of Profile Dialog Model Class.
 */
public class PersonalAccountDialogModel implements IPersonalAccountDialogModel, IPersonalAccountPropertyObserver {

    /**
     * Instance of IPersonalAccountBaseModelNotify.
     */
    private IPersonalAccountDialogModelNotify mProfileDialogPresenter;

    /**
     * Instance of PersonalAccountServiceInterfaceManager
     */
    private final PersonalAccountServiceInterfaceManager mPersonalAccountServiceInterfaceManager =
            PersonalAccountServiceInterfaceManager.getInstance();

    /**
     * Profile property for service initialization.
     */
    private PersonalAccountProperty mProfileDriverDistraction;

    /**
     * Instance of Log utility
     */
    private final LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);


    /**
     * Profile property for rvc state change
     */
    private PersonalAccountProperty mRvcStateChanged;

    /**
     * @brief Parameterized constructor for PersonalAccountBaseModel.
     */
    public PersonalAccountDialogModel() {
        PersonalAccountPropertyPool personalAccountPropertyPool = PersonalAccountPropertyPool.getInstance();
        mProfileDriverDistraction = personalAccountPropertyPool.getObservable(PersonalAccountConstants.Property
                .DRIVER_DISTRACTION);
        mRvcStateChanged = personalAccountPropertyPool.getObservable(PersonalAccountConstants.Property
                .RVC_STATE_CHANGED);
    }

    /**
     * @brief Method to notify property change.
     * @param propertyType : Profile property type.
     * @param data : Profile property value.
     */
    @Override
    public void notifyPropertyChange(int propertyType, int data) {
        if (mProfileDialogPresenter != null) {
            if (propertyType == PersonalAccountConstants.Property.DRIVER_DISTRACTION) {
                mProfileDialogPresenter.onDistractionStatusChanged(data);
            } else if (propertyType == PersonalAccountConstants.Property.RVC_STATE_CHANGED) {
                boolean fullScreenStatus = mPersonalAccountServiceInterfaceManager.getFullScreenStatus();
                mLogUtility.info(LogUtilityConstants
                        .PA_DIALOG_MODEL_NOTIFY_PROPERTY_CHNG_FULL_SCREEN_STATUS, fullScreenStatus);
                if (fullScreenStatus) {
                    mProfileDialogPresenter.onRvcStateChanged();
                } else {
                    mLogUtility.info(LogUtilityConstants.PA_DIALOG_MODEL_NOTIFY_PROPERTY_CHNG_NOT_FULL_SCREEN);
                }
            } else {
                mLogUtility.info(LogUtilityConstants.PA_DIALOG_MODEL_NOTIFY_PROPERTY_CHNG_UNKNOWN_PROPERTY_CHNG);
            }
        }
    }

    /**
     * @brief Method to start observing profile property.
     */
    @Override
    public void startObserving() {
        mRvcStateChanged.registerObserver(this);
        mProfileDriverDistraction.registerObserver(this);
    }

    /**
     * @brief Method to stop observing profile property.
     */
    @Override
    public void stopObserving() {
        mRvcStateChanged.unRegisterObserver(this);
        mProfileDriverDistraction.unRegisterObserver(this);
    }

    /**
     * @brief Method to add presenter listener.
     * @param presenterListener : Instance of InterfaceModel.
     */
    @Override
    public void addPresenterListener(IPersonalAccountDialogModelNotify presenterListener) {
        mProfileDialogPresenter = presenterListener;
    }

    /**
     * @brief Interface to get Driver Distraction status.
     * @return int : Status.
     */
    @Override
    public int getDriverDistractionStatus() {
        return PersonalAccountConstants.JudgmentState.NOT_RESTRICTED;
    }
}
