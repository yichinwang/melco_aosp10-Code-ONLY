/**
 * @file        PersonalAccountEditTabModel.java
 * @brief       PersonalAccountEditTabModel provides interface to connect with Profile service
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Gina Mathew
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.components.IPersonalAccountPropertyObserver;
import com.mitsubishielectric.ahu.app.personalaccount.common.components.PersonalAccountProperty;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.lang.ref.WeakReference;

import java.util.List;

/**
 * @brief This Class provides implementation details of Edit Tab Model Class.
 */
public class PersonalAccountEditTabModel implements IPersonalAccountEditTabModel,
        IPersonalAccountPropertyObserver, IPersonalAccountChangeMemorySeatModel {

    /**
     * Instance of PersonalAccountServiceInterfaceManager.
     */
    private final PersonalAccountServiceInterfaceManager mProfileServiceManager =
            PersonalAccountServiceInterfaceManager.getInstance();

    /**
     * Profile property for driver distraction.
     */
    private PersonalAccountProperty mProfileDriverDistraction;

    /**
     * Profile property denoting scroll action.
     */
    private PersonalAccountProperty mTuneKnobEnter;

    /**
     * Profile property denoting scroll action.
     */
    private PersonalAccountProperty mTuneKnobLeft;

    /**
     * Profile property denoting scroll action.
     */
    private PersonalAccountProperty mTuneKnobRight;

    /**
     * Profile property denoting screen off  action.
     */
    private PersonalAccountProperty mScreenOff;

    /**
     * Instance of Log utility
     */
    private final LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);


    /**
     * Profile property denoting ui change in initiated memory recall.
     */
    private PersonalAccountProperty mInitiatedMemoryRecallUiChange;

    /**
     * Handler instance for profile  model.
     */
    private ProfileEditTabHandler mHandler;

    /**
     * Constructor for PersonalAccountEditTabModel.
     */
    public PersonalAccountEditTabModel() {
        PersonalAccountPropertyPool personalAccountPropertyPool = PersonalAccountPropertyPool.getInstance();
        mProfileDriverDistraction = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.DRIVER_DISTRACTION);
        mTuneKnobEnter = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.TUNE_KNOB_BROWSE_ENTER);
        mTuneKnobLeft = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.TUNE_KNOB_SCROLL_LEFT);
        mTuneKnobRight = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.TUNE_KNOB_SCROLL_RIGHT);
        mScreenOff = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.SCREEN_OFF);
        mInitiatedMemoryRecallUiChange = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.INITIATED_MEMORY_RECALL_UI_CHANGE);

    }

    /**
     * @brief Method to get active profile.
     * @return ProfileData: Profile details of active profile
     */
    @Override
    public PersonalAccountData getActiveProfile() {
        return mProfileServiceManager.getActiveAccount();
    }

    /**
     * @brief Method to get driver distraction status.
     * @return int: Status of driver distraction.
     */
    @Override
    public int getDriverDistractionStatus() {
        return mProfileServiceManager.getDistractionJudgementState();
    }


    /**
     * @brief Method to register tune knob service.
     */
    @Override
    public void tuneKnobRegisterService() {
        if (mProfileServiceManager != null) {
            try {
                mProfileServiceManager.tuneKnobRegisterService();
            } catch (RemoteException exception) {
                mLogUtility.warn(LogUtilityConstants.PA_EDIT_TAB_MODEL_TUNEKNOB_REGISTER_SERVICE_EXCEPTION);
            }
        } else {
            mLogUtility.warn(LogUtilityConstants.PA_EDIT_TAB_MODEL_TUNEKNOB_REGISTER_SERVICE_NULL);
        }
    }

    /**
     * @brief Method to unregister tune knob service.
     */
    @Override
    public void tuneKnobUnRegisterService() {
        if (mProfileServiceManager != null) {
            try {
                mProfileServiceManager.tuneKnobUnRegisterService();
            } catch (RemoteException exception) {
                mLogUtility.warn(LogUtilityConstants.PA_EDIT_TAB_MODEL_TUNEKNOB_UNREGISTER_SERVICE_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_TAB_MODEL_TUNEKNOB_REGISTER_SERVICE_NULL);
        }
    }

    /**
     * @brief Method to start observing profile property.
     */
    @Override
    public void startObserving() {
        mProfileDriverDistraction.registerObserver(this);
        mTuneKnobEnter.registerObserver(this);
        mTuneKnobRight.registerObserver(this);
        mTuneKnobLeft.registerObserver(this);
        mScreenOff.registerObserver(this);
        mInitiatedMemoryRecallUiChange.registerObserver(this);
    }

    /**
     * @brief Method to stop observing profile property.
     */
    @Override
    public void stopObserving() {
        mProfileDriverDistraction.unRegisterObserver(this);
        mTuneKnobEnter.unRegisterObserver(this);
        mTuneKnobRight.unRegisterObserver(this);
        mTuneKnobLeft.unRegisterObserver(this);
        mScreenOff.unRegisterObserver(this);
        mInitiatedMemoryRecallUiChange.unRegisterObserver(this);
    }

    /**
     * @brief Method to add presenter listener.
     * @param presenterListener : Instance of InterfaceModel.
     */
    @Override
    public void addPresenterListener(IPersonalAccountEditTabModelNotify presenterListener) {
        mHandler = new ProfileEditTabHandler(presenterListener);
    }

    /**
     * @brief Method to notify property change.
     * @param propertyType : Profile property type.
     * @param data : Profile property value.
     */
    @Override
    public void notifyPropertyChange(int propertyType, int data) {
        Bundle bundle = new Bundle();
        bundle.putInt(UiConstants.NOTIFY_PROPERTY_TYPE, propertyType);
        bundle.putInt(UiConstants.NOTIFY_PROPERTY_DATA, data);
        PersonalAccountUtilities.sendBroadCastMessage(bundle, mHandler);
    }

    /**
     * @brief Method to play bonk tone
     */
    @Override
    public void playBonkTone() {
        mProfileServiceManager.playBonkTone();
    }

    /**
     * @brief Method to get vehicle model
     * @return int : vehicle model
     */
    @Override
    public int getVehicleModel() {
        return mProfileServiceManager.getVehicleModel();
    }

    /**
     * @brief Method to fet top activity
     * @return String : top activity name
     */
    @Override
    public String getTopActivity() {
        return mProfileServiceManager.getTopActivity();
    }

    @Override
    public void setLastActiveProfileScreen(int lastActiveProfileScreen) {
        mProfileServiceManager.setLastActiveProfileScreen(lastActiveProfileScreen);
    }

    /**
     * @brief Method to fetch profile list
     * @return profile list
     */
    @Override
    public List<PersonalAccountData> getAllAccounts() {
        return mProfileServiceManager.getAllAccounts();
    }

    /**
     * @brief method to get memory seat feature availability
     * @param vehicleModel : The Vehicle Model
     * @return memory seat availability
     */
    @Override
    public boolean isMemorySeatAvailable(int vehicleModel) {
        return mProfileServiceManager.isMemorySeatApplicable(vehicleModel);
    }

    /**
     * @brief Method to notify an event top service
     * @param eventType : Event type
     */
    @Override
    public void notifyAppEvent(int eventType) {
        mProfileServiceManager.notifyAppEvent(eventType);
    }

    /**
     * @brief Method return avatar shape flag
     * @return boolean whether the avatar is square
     */
    @Override
    public boolean isAvatarShapeSquare() {
        return PersonalAccountServiceInterfaceManager.getInstance().isAvatarShapeSquare();
    }

    @Override
    public void setAccountMemorySeat(int accountId, int memorySeat) {
        mProfileServiceManager.changeAccountMemorySeat(accountId, memorySeat);
    }

    /**
     * @brief This Class provides implementation details of ProfileAllTabHandler class.
     *        This Class extends Handler class to get the functions of message handling.
     */
    private class ProfileEditTabHandler extends Handler {

        /**
         * Weak reference object
         */
        private WeakReference<IPersonalAccountEditTabModelNotify> mPresenterInstance;

        /**
         * @brief Parameterized constructor for All Tab handler.
         * @param presenter : Object of IProfileFrontModelNotify interface.
         */
        public ProfileEditTabHandler(IPersonalAccountEditTabModelNotify presenter) {
            mPresenterInstance = new WeakReference<>(presenter);
        }

        /**
         * @brief Message handler method
         * @param msg : Message from handler
         */
        @Override
        public void handleMessage(Message msg) {
            Bundle bundle = msg.getData();
            int propertyType = bundle.getInt(UiConstants.NOTIFY_PROPERTY_TYPE);
            int value = bundle.getInt(UiConstants.NOTIFY_PROPERTY_DATA);
            String hndleMsgInfo = "propertyType" + propertyType + "value" + value;
            mLogUtility.info(LogUtilityConstants.PA_EDIT_TAB_MODEL_HANDLE_MESSAGE, hndleMsgInfo);
            IPersonalAccountEditTabModelNotify presenterInstance = mPresenterInstance.get();
            if (presenterInstance != null) {
                if (propertyType == PersonalAccountConstants.Property.TUNE_KNOB_BROWSE_ENTER) {
                    presenterInstance.onScrollEnter();
                } else if (propertyType == PersonalAccountConstants.Property.TUNE_KNOB_SCROLL_RIGHT) {
                    presenterInstance.onScrollRight(value);
                } else if (propertyType == PersonalAccountConstants.Property.TUNE_KNOB_SCROLL_LEFT) {
                    presenterInstance.onScrollLeft(value);
                } else if (propertyType == PersonalAccountConstants.Property.DRIVER_DISTRACTION) {
                    presenterInstance.onDistractionStatusChanged(value);
                } else if (propertyType == PersonalAccountConstants.Property.SCREEN_OFF) {
                    presenterInstance.onScreenOffEvent();
                } else if (propertyType == PersonalAccountConstants.Property.INITIATED_MEMORY_RECALL_UI_CHANGE) {
                    presenterInstance.onUpdateEditTabUiByInitiatedMemoryRecalls();
                } else {
                    mLogUtility.info(LogUtilityConstants.PA_EDIT_TAB_MODEL_HANDLE_MESSAGE_INVALID);
                }
            }
        }
    }
}
