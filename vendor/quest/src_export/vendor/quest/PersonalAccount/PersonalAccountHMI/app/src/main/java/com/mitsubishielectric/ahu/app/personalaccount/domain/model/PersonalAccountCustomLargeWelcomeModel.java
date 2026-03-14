/**
 * @file        PersonalAccountAllTabModel.java
 * @brief       PersonalAccountAllTabModel contains the profile all profile tab model implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;

/**
 * @brief This Class provides implementation details of Profile All Tab Model Class.
 */
public class PersonalAccountCustomLargeWelcomeModel implements IPersonalAccountCustomWelcomeModel {

    /**
     * Instance of PersonalAccountServiceInterfaceManager.
     */
    private final PersonalAccountServiceInterfaceManager mProfileServiceManager =
            PersonalAccountServiceInterfaceManager.getInstance();


    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Constructor for PersonalAccountAllTabModel.
     */
    public PersonalAccountCustomLargeWelcomeModel() { }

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
     * @brief Method to get top activity name
     * @return String : Top activity name
     */
    @Override
    public String getTopActivity() {
        return mProfileServiceManager.getTopActivity();
    }

    @Override
    public int getDriverDistractionStatus() {
        int distractionStatus = mProfileServiceManager.getDistractionJudgementState();
        mLogUtility.info(LogUtilityConstants.PA_ALL_MODEL_GET_DD_STATUS, distractionStatus);
        return distractionStatus;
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
}
