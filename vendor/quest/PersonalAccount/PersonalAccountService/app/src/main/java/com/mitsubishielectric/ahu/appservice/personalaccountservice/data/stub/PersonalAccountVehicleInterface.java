/**
 * @file        PersonalAccountVehicleInterface.java
 * @brief       This class is used to handle vehicle module interface events.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountVehicleInterface;

/**
 * @brief This class is used to handle vehicle module interface events.
 */
public class PersonalAccountVehicleInterface extends IPersonalAccountVehicleInterface.Stub {

    /**
     * Member variable for keeping the instance of PersonalAccountManager.
     */
    private final PersonalAccountManager mPersonalAccountManagerInstance = PersonalAccountManager
            .getAccountManagerInstance();

    /**
     * @brief This method is used to restore all settings to default profile.
     */
    @Override
    public void restoreSettingsToDefault() {
        mPersonalAccountManagerInstance.restoreVehicleModuleSettingsToDefault();
    }

    /**
     * @brief This method is used to clear all personal account data.
     * @param requestType : request type.
     */
    @Override
    public void clearPersonalAccountData(int requestType) {
        mPersonalAccountManagerInstance.clearPersonalAccountDataForVehicleModule(requestType);
    }

    /**
     * @brief Method to get default text language
     */
    @Override
    public int getDefaultTextLanguage() {
        return mPersonalAccountManagerInstance.getTextLanguage();
    }

    /**
     * @brief Method to get default voice language
     */
    @Override
    public int getDefaultVoiceLanguage() {
        return mPersonalAccountManagerInstance.getVoiceLanguage();
    }

    /**
     * @brief Method to get default cluster language
     */
    @Override
    public int getDefaultClusterLanguage() {
        return mPersonalAccountManagerInstance.getClusterLanguage();
    }

    /**
     * @brief Method to get  text language set
     */
    @Override
    public int[] getTextLanguagetSet() {
        return mPersonalAccountManagerInstance.getTextLanguageSet();
    }

    /**
     * @brief Method to get voice language set
     */
    @Override
    public int[] getVoiceLanguagetSet() {
        return mPersonalAccountManagerInstance.getVoiceLanguageSet();
    }

    /**
     * @brief Method to get cluster language set
     */
    @Override
    public int[] getClusterLanguagetSet() {
        return mPersonalAccountManagerInstance.getClusterLanguageSet();

    }

    /**
     * @brief Method to get additional language set
     */
    @Override
    public int[] getAdditionalLanguagetSet() {
        return mPersonalAccountManagerInstance.getAdditionalLanguageSet();
    }

    /**
     * Method to get active account name
     * @return will return the name os String
     */
    @Override
    public String getAccountName()  {
        return mPersonalAccountManagerInstance.getAccountName();
    }

    /**
     * @param status : Variable to indicate the status.
     */
    @Override
    public void onSettingsLoaded(boolean status) {
        mPersonalAccountManagerInstance.onSettingsLoaded(status);

    }

    /**
     * @brief : Method to get Valet mode status
     * @return Valet mode Active : 1 , Valet mode not active : 0
     */
    @Override
    public int getValetModeStatus() {
        return mPersonalAccountManagerInstance.valetModeStatus();
    }

    /**
     * @brief Method to get current language set
     */
    @Override
    public int getCurrentLanguageSet() {
        return mPersonalAccountManagerInstance.getCurrentLanguageSet();
    }

    /**
     * @brief Method to notify language change from vehicle.
     */
    @Override
    public void onLanguageChangedFromVehicle(int value) {
        mPersonalAccountManagerInstance.onLanguageChangedFromVehicle(value);
    }

}


