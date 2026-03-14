/**
 * @file        PersonalAccountModuleInfo.java
 * @brief       Model class for module setting info.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Al Ameen.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database;




/**
 * Model class for module setting info.
 */
public class PersonalAccountModuleInfo {

    /**
     * Account id for the current setting.
     */
    private int mAccountId;

    /**
     * Module id for the stored setting.
     */
    private int mModuleId;

    /**
     * Setting key for the module
     */
    private String mSettingKey;

    /**
     * Setting value for the module.
     */
    private String mSettingValue;

    /**
     * Method to get the account id for the stored module setting.
     *
     * @return Account id.
     */
    public int getAccountId() {
        return mAccountId;
    }

    /**
     * Method to set the account id for the setting.
     *
     * @param accountId Account id
     */
    public void setAccountId(int accountId) {
        this.mAccountId = accountId;
    }

    /**
     * Method for getting the module id for the stored settings.
     *
     * @return Module id.
     */
    public int getModuleId() {
        return mModuleId;
    }

    /**
     * Method for setting the module id for the current settings.
     *
     * @param moduleId Module Id
     */
    public void setModuleId(int moduleId) {
        this.mModuleId = moduleId;
    }

    /**
     * Method to get the setting key.
     *
     * @return Setting key.
     */
    public String getSettingKey() {
        return mSettingKey;
    }

    /**
     * Method to set the setting key.
     *
     * @param settingKey Setting key
     */
    public void setSettingKey(String settingKey) {
        this.mSettingKey = settingKey;
    }

    /**
     * Method to get the setting value.
     *
     * @return The setting value
     */
    public String getSettingValue() {
        return mSettingValue;
    }

    /**
     * Method to set the setting value.
     *
     * @param settingValue The setting value.
     */
    public void setSettingValue(String settingValue) {
        this.mSettingValue = settingValue;
    }

}
