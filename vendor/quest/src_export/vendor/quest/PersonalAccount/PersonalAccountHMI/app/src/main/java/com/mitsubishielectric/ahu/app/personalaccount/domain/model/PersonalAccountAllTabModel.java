/**
 * @file        PersonalAccountAllTabModel.java
 * @brief       PersonalAccountAllTabModel contains the profile all profile tab model implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.components.IPersonalAccountPropertyObserver;
import com.mitsubishielectric.ahu.app.personalaccount.common.components.PersonalAccountProperty;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.Property;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.lang.ref.WeakReference;
import java.util.List;

/**
 * @brief This Class provides implementation details of Profile All Tab Model Class.
 */
public class PersonalAccountAllTabModel implements IPersonalAccountAllTabModel, IPersonalAccountPropertyObserver {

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
     * Profile property for valet mode status changes
     */
    private PersonalAccountProperty mValetModeStatusChange;

    /**
     * Handler instance for climate front model.
     */
    private ProfileAllTabHandler mHandler;

    /**
     * Profile property denoting black screen.
     */
    private PersonalAccountProperty mBlackScreen;



    /**
     * Instance of Log utility
     */
    private  LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Constructor for PersonalAccountAllTabModel.
     */
    public PersonalAccountAllTabModel() {
        PersonalAccountPropertyPool personalAccountPropertyPool = PersonalAccountPropertyPool.getInstance();
        mProfileDriverDistraction = personalAccountPropertyPool
                .getObservable(Property.DRIVER_DISTRACTION);
        mValetModeStatusChange = personalAccountPropertyPool
                .getObservable(Property.VALET_MODE_STATUS_CHANGES);
        mBlackScreen = personalAccountPropertyPool
                .getObservable(Property.BLACK_SCREEN);
    }

    @Override
    public PersonalAccountData getActiveProfile() {
        return mProfileServiceManager.getActiveAccount();
    }

    /**
     * @brief Method to get all available profile details.
     * @return List&lt;ProfileData&gt; : List of profile details.
     */
    @Override
    public List<PersonalAccountData> getAllAccounts() {
        return mProfileServiceManager.getAllAccounts();
    }

    /**
     * @brief Method to switch active profile.
     * @param accountId : Id of account to activate.
     * @return int : Status of profile switching.
     */
    @Override
    public int switchAccount(int accountId) {
        mLogUtility.info(LogUtilityConstants.PA_ALL_MODEL_SWITCH_ACCOUNT_ID, accountId);
        int status = mProfileServiceManager.switchAccount(accountId);
        mLogUtility.info(LogUtilityConstants.PA_ALL_MODEL_SWITCH_ACCOUNT_STATUS, status);
        return status;
    }

    /**
     * @brief Method to set Profile Order.
     * @param profileOrder : List of profile names in order.
     * @return int : Status of profile order setting.
     */
    @Override
    public int setProfileOrder(List<String> profileOrder) {
        return mProfileServiceManager.setProfileOrder(profileOrder);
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
     * @brief Method to get connected profile account name
     * @return name of account
     */
    @Override
    public String getCurrentCpaAccountName() {
        return mProfileServiceManager.getCurrentCpaAccountName();
    }

    /**
     * @brief Method to get valet mode status
     * @return int : status of valet mode
     */
    @Override
    public int getValetModeStatus() {
        return mProfileServiceManager.getValetModeStatus();
    }

    @Override
    public boolean getCloudConnectionStatus() {
        return mProfileServiceManager.getCloudConnectionStatus();
    }

    /**
     * @brief Method to get account switch status
     * @return int : status of account switch
     */
    @Override
    public int getAccountSwitchStatus() {
        return mProfileServiceManager.getAccountSwitchStatus();
    }

    /**
     * @brief Method to get restriction status
     * @return boolean : status of restriction
     */
    @Override
    public boolean getRestrictionStatus() {
        return mProfileServiceManager.getRestrictionStatus();
    }

    /**
     * @brief Method to set restriction status
     * @param status : restriction state
     */
    @Override
    public void setRestrictionStatus(boolean status) {
        mProfileServiceManager.setRestrictionStatus(status);
    }

    /**
     * @brief Method to get top activity name
     * @return String : Top activity name
     */
    @Override
    public String getTopActivity() {
        return mProfileServiceManager.getTopActivity();
    }

    /**
     * @brief change memory seat of current account using hard key
     * @param accountId : Id of account.
     * @param memorySeat : new memory seat
     */
    @Override
    public int setHardKeyMemorySeatToAccount(int accountId, int memorySeat) {
        return mProfileServiceManager.setHardKeyMemorySeatToAccount(accountId, memorySeat);
    }

    @Override
    public void setLastActiveProfileScreen(int lastActiveProfileScreen) {
        mProfileServiceManager.setLastActiveProfileScreen(lastActiveProfileScreen);
    }

    /**
     * @brief method to get memory seat feature availability
     * @param vehicleModel : The Vehicle Model
     * @return boolean : memory seat availability
     */
    @Override
    public boolean isMemorySeatApplicable(int vehicleModel) {
        return mProfileServiceManager.isMemorySeatApplicable(vehicleModel);
    }

    /**
     * @brief Method to get driver distraction status.
     * @return int : Status of driver distraction.
     */
    @Override
    public int getDriverDistractionStatus() {
        int distractionStatus = mProfileServiceManager.getDistractionJudgementState();
        mLogUtility.info(LogUtilityConstants.PA_ALL_MODEL_GET_DD_STATUS, distractionStatus);
        return distractionStatus;
    }

    /**
     * @brief Method to start observing profile property.
     */
    @Override
    public void startObserving() {
        mProfileDriverDistraction.registerObserver(this);
        mValetModeStatusChange.registerObserver(this);
        mBlackScreen.registerObserver(this);
    }

    /**
     * @brief Method to stop observing profile property.
     */
    @Override
    public void stopObserving() {
        mProfileDriverDistraction.unRegisterObserver(this);
        mValetModeStatusChange.unRegisterObserver(this);
        mBlackScreen.unRegisterObserver(this);
    }

    /**
     * @brief Method to add presenter listener.
     * @param presenterListener : Instance of InterfaceModel.
     */
    @Override
    public void addPresenterListener(IPersonalAccountAllTabModelNotify presenterListener) {
        mHandler = new ProfileAllTabHandler(presenterListener);
    }

    /**
     * @brief Method to notify property change.
     * @param propertyType : Profile property type.
     * @param data : Profile property value.
     */
    @Override
    public void notifyPropertyChange(int propertyType, int data) {
        mLogUtility.info(LogUtilityConstants.PA_ALL_MODEL_NOTIFY_PROPERTY_CHANGE_PROPERTY_TYPE, propertyType);
        mLogUtility.info(LogUtilityConstants.PA_ALL_MODEL_NOTIFY_PROPERTY_CHANGE_DATA, data);
        Bundle bundle = new Bundle();
        bundle.putInt(UiConstants.NOTIFY_PROPERTY_TYPE, propertyType);
        bundle.putInt(UiConstants.NOTIFY_PROPERTY_DATA, data);
        PersonalAccountUtilities.sendBroadCastMessage(bundle, mHandler);
    }

    /**
     * @brief This Class provides implementation details of ProfileAllTabHandler class.
     *        This Class extends Handler class to get the functions of message handling.
     */
    private static class ProfileAllTabHandler extends Handler {

        /**
         * Instance of Log utility
         */
        private  LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

        /**
         * Weak reference object
         */
        private WeakReference<IPersonalAccountAllTabModelNotify> mPresenterInstance;

        /**
         * @brief Parameterized constructor for All Tab handler.
         * @param presenter : Object of IProfileFrontModelNotify interface.
         */
        private ProfileAllTabHandler(IPersonalAccountAllTabModelNotify presenter) {
            mPresenterInstance = new WeakReference<>(presenter);
        }

        /**
         * @brief Message handler method
         * @param msg : Message from handler
         */
        @Override
        public void handleMessage(Message msg) {
            if (msg != null) {
                Bundle bundle = msg.getData();
                int propertyType = bundle.getInt(UiConstants.NOTIFY_PROPERTY_TYPE);
                int value = bundle.getInt(UiConstants.NOTIFY_PROPERTY_DATA);
                IPersonalAccountAllTabModelNotify presenterInstance = mPresenterInstance.get();
                if (presenterInstance != null) {
                    switch (propertyType) {
                        case Property.DRIVER_DISTRACTION:
                            presenterInstance.onDistractionStatusChanged(value);
                            break;
                        case Property.VALET_MODE_STATUS_CHANGES:
                            presenterInstance.onValetModeStatusChanged(value);
                            break;
                        case Property.BLACK_SCREEN:
                            presenterInstance.onIgnOffEvent();
                            break;

                        default:
                            mLogUtility.info(LogUtilityConstants.PA_ALL_TAB_MODEL_HANDLE_MESSAGE_PROPERTY_NOT_FOUND);
                            break;
                    }
                }
            } else {
                mLogUtility.info(LogUtilityConstants.PA_ALL_TAB_MODEL_HANDLE_MESSAGE_ISNULL);
            }
        }
    }
}
