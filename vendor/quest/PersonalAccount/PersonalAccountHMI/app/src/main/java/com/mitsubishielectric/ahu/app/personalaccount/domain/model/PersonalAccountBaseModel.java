/**
 * @file        PersonalAccountBaseModel.java
 * @brief       PersonalAccountBaseModel contains the profile base model implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.components.IPersonalAccountPropertyObserver;

import com.mitsubishielectric.ahu.app.personalaccount.common.components.PersonalAccountProperty;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;


/**
 * @brief This Class provides implementation details of Profile Base Model Class.
 */
public class PersonalAccountBaseModel implements IPersonalAccountBaseModel, IPersonalAccountPropertyObserver {

    /**
     * Instance of Profile Service Interface Manager.
     */
    private PersonalAccountServiceInterfaceManager mPersonalAccountServiceInterfaceManager =
            PersonalAccountServiceInterfaceManager.getInstance();

    /**
     * Instance of IPersonalAccountBaseModelNotify.
     */
    private IPersonalAccountBaseModelNotify mProfileBasePresenter;

    /**
     * Profile property for service initialization.
     */
    private PersonalAccountProperty mProfileServiceInitialize;

    /**
     * Profile property for driver distraction.
     */
    private PersonalAccountProperty mProfileDriverDistraction;

    /**
     * Profile property for account related actions.
     */
    private PersonalAccountProperty mDeleting;
    private PersonalAccountProperty mAccountSwitching;
    private PersonalAccountProperty mCompleted;
    private PersonalAccountProperty mRestrictTabView;
    private PersonalAccountProperty mClearPersonalAccount;
    private PersonalAccountProperty mFinishProfileHmi;
    private PersonalAccountProperty mCancelProfileCreation;
    private PersonalAccountProperty mClearAllPopup;
    private PersonalAccountProperty mEventCpaConnected;
    private PersonalAccountProperty mMayBeLater;
    private PersonalAccountProperty mUpdateHmi;


    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Parameterized constructor for PersonalAccountBaseModel.
     */
    public PersonalAccountBaseModel() {
        PersonalAccountPropertyPool personalAccountPropertyPool = PersonalAccountPropertyPool
                .getInstance();
        mProfileServiceInitialize = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.PROFILE_SERVICE_CONNECTION);
        mDeleting = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.ACCOUNT_DELETING);
        mCompleted = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.ACCOUNT_SWITCH_COMPLETED);
        mAccountSwitching = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.ACCOUNT_SWITCHING);
        mRestrictTabView = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.TAB_RESTRICTION_STATE_CHANGE);
        mClearPersonalAccount = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.CLEAR_PERSONAL_DATA);
        mFinishProfileHmi = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.FINISH_PROFILE_HMI);
        mCancelProfileCreation = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.CANCEL_PROFILE_SETUP);
        mEventCpaConnected = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.EVENT_CPA);
        mProfileDriverDistraction = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.DRIVER_DISTRACTION);
        mClearAllPopup = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.ACTION_CLEAR_POPUP);
        mMayBeLater = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.MAYBE_LATER);
        mUpdateHmi = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.UPDATE_HMI);
    }

    /**
     * @brief Method to initialize profile service.
     * @param appContext : Current app context.
     */
    @Override
    public void initializeService(Context appContext) {
        mPersonalAccountServiceInterfaceManager.serviceBindRequest(appContext, false);
    }

    /**
     * @brief Method used when switching current account.
     * @param id : current switching account id.
     * @return PersonalAccountData : Instance of  PersonalAccountData.
     */
    @NonNull
    @Override
    public PersonalAccountData activeAccountSwitching(int id) {
        mLogUtility.info(LogUtilityConstants.PA_BASE_MODEL_ACTIVE_ACCOUNT_SWITCHING_ID, id);
        return mPersonalAccountServiceInterfaceManager.onAccountSwitching(id);

    }

    /**
     * @brief Method used to get last active account.
     */
    @Override
    public PersonalAccountData getLastActiveAccount() {
        return mPersonalAccountServiceInterfaceManager.getActiveAccount();
    }

    /**
     * @brief  Method used to un initialize the model.
     * @param context Application context
     */
    @Override
    public void unInitializeService(Context context) {
        mPersonalAccountServiceInterfaceManager.unBindServices(context);
    }

    /**
     * @brief Method to get timer running status
     * @return int : Timer running status
     */
    @Override
    public int getTimerRunningStatus() {
        return mPersonalAccountServiceInterfaceManager.getTimerRunningStatus();
    }

    @Override
    public void setRestrictionStatus(boolean status) {
        mPersonalAccountServiceInterfaceManager.setRestrictionStatus(status);
    }

    @Override
    public int getLastActiveProfileScreen() {
        return mPersonalAccountServiceInterfaceManager.getLastActiveProfileScreen();
    }

    @Override
    public void setLastActiveProfileScreen(int lastActiveProfileScreen) {
        mPersonalAccountServiceInterfaceManager.setLastActiveProfileScreen(lastActiveProfileScreen);
    }

    @Override
    public String getTopActivity() {
        return mPersonalAccountServiceInterfaceManager.getTopActivity();
    }

    /**
     * @brief Method to play bonk tone
     */
    @Override
    public void playBonkTone() {
        mPersonalAccountServiceInterfaceManager.playBonkTone();
    }

    @Override
    public boolean isServiceConnected() {
        return mPersonalAccountServiceInterfaceManager.isServiceConnected();
    }

    /**
     * method to clear instance.
     */
    @Override
    public void nullifyActivityContext() {
        if (mPersonalAccountServiceInterfaceManager != null) {
            mPersonalAccountServiceInterfaceManager.nullifyActivityContext();
        }
    }

    /**
     * @brief Method to notify property change.
     * @param propertyType : Profile property type.
     * @param data : Profile property value.
     */
    @Override
    public void notifyPropertyChange(final int propertyType, final int data) {
        mLogUtility.info(LogUtilityConstants.PA_BASE_MODEL_NOTIFY_PROPERTY_CHANGE_PROPERTY_TYPE, propertyType);
        mLogUtility.info(LogUtilityConstants.PA_BASE_MODEL_NOTIFY_PROPERTY_CHANGE_DATA, data);
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                if (propertyType == PersonalAccountConstants.Property.PROFILE_SERVICE_CONNECTION) {
                    mProfileBasePresenter.onServiceConnected(data);
                } else if (propertyType == PersonalAccountConstants.Property.ACCOUNT_SWITCHING) {
                    PersonalAccountUtilities.setAccountSwitchInitiated(true);
                    PersonalAccountUtilities.setWelComePopupDisplayed(false);
                    mProfileBasePresenter.onAccountSwitching(data);
                } else if (propertyType == PersonalAccountConstants.Property.ACCOUNT_DELETING) {
                    mProfileBasePresenter.onAccountDeleting(data);

                } else if (propertyType == PersonalAccountConstants.Property.ACCOUNT_SWITCH_COMPLETED) {
                    PersonalAccountUtilities.setAccountSwitchInitiated(false);
                    mProfileBasePresenter.onAccountSwitchCompleted(data);
                } else if (propertyType == PersonalAccountConstants.Property.TAB_RESTRICTION_STATE_CHANGE) {
                    setRestrictionStatus(true);
                    mProfileBasePresenter.onRestrictTabClick();
                } else if (propertyType == PersonalAccountConstants.Property.CLEAR_PERSONAL_DATA) {
                    mProfileBasePresenter.onClearPersonalAccount();
                } else if (propertyType == PersonalAccountConstants.Property.FINISH_PROFILE_HMI) {
                    mProfileBasePresenter.onFinishProfileHmi();
                } else if (propertyType == PersonalAccountConstants.Property.CANCEL_PROFILE_SETUP) {
                    mProfileBasePresenter.onCancelProfileCreation();
                } else if (propertyType == PersonalAccountConstants.Property.EVENT_CPA) {
                    mProfileBasePresenter.onCpaEvent(data);
                } else if (propertyType == PersonalAccountConstants.Property.DRIVER_DISTRACTION) {
                    mProfileBasePresenter.onDistractionStatusChanged(data);
                } else if (propertyType == PersonalAccountConstants.Property.ACTION_CLEAR_POPUP) {
                    mProfileBasePresenter.onClearAllPopup();
                } else if (propertyType == PersonalAccountConstants.Property.MAYBE_LATER) {
                    mProfileBasePresenter.onNotifyMayBeLater();
                } else if (propertyType == PersonalAccountConstants.Property.UPDATE_HMI) {
                    mProfileBasePresenter.updateHmi();
                } else {
                    mLogUtility.info(LogUtilityConstants.PA_BASE_MODEL_NOTIFY_PROPERTY_CHANGE_INVALID, data);
                }
            }
        });

    }

    /**
     * @brief Method to start observing profile property.
     */
    @Override
    public void startObserving() {
        mCompleted.registerObserver(this);
        mDeleting.registerObserver(this);
        mAccountSwitching.registerObserver(this);
        mProfileServiceInitialize.registerObserver(this);
        mRestrictTabView.registerObserver(this);
        mClearPersonalAccount.registerObserver(this);
        mFinishProfileHmi.registerObserver(this);
        mCancelProfileCreation.registerObserver(this);
        mEventCpaConnected.registerObserver(this);
        mProfileDriverDistraction.registerObserver(this);
        mClearAllPopup.registerObserver(this);
        mMayBeLater.registerObserver(this);
        mUpdateHmi.registerObserver(this);
    }

    /**
     * @brief Method to stop observing profile property.
     */
    @Override
    public void stopObserving() {
        mCompleted.unRegisterObserver(this);
        mDeleting.unRegisterObserver(this);
        mAccountSwitching.unRegisterObserver(this);
        mProfileServiceInitialize.unRegisterObserver(this);
        mRestrictTabView.unRegisterObserver(this);
        mClearPersonalAccount.unRegisterObserver(this);
        mFinishProfileHmi.unRegisterObserver(this);
        mCancelProfileCreation.unRegisterObserver(this);
        mEventCpaConnected.unRegisterObserver(this);
        mProfileDriverDistraction.unRegisterObserver(this);
        mClearAllPopup.unRegisterObserver(this);
        mMayBeLater.unRegisterObserver(this);
        mUpdateHmi.unRegisterObserver(this);
    }

    /**
     * @brief Method to add presenter listener.
     * @param presenterListener : Instance of InterfaceModel.
     */
    @Override
    public void addPresenterListener(IPersonalAccountBaseModelNotify presenterListener) {
        mProfileBasePresenter = presenterListener;
    }
}
