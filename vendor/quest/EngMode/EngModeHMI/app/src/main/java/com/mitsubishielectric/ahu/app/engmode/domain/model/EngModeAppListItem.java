/**
 * @file        EngModeAppListItem.java
 * @brief       EngModeAppListItem class holds the App list parameter.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC.
 *              CORPORATION ALL RIGHTS RESERVED
 * @author      Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

/**
 * @brief EngModeAppListItem class holds the App list parameter.
 */
public class EngModeAppListItem {

    /**
     * Variable to hold property name.
     */
    private String mPropertyName;

    /**
     * Variable to hold property value.
     */
    private String mPropertyValue;

    public EngModeAppListItem() {
    }

    public EngModeAppListItem(String mPropertyName, String mPropertyValue) {
        this.mPropertyName = mPropertyName;
        this.mPropertyValue = mPropertyValue;
    }

    /**
     * @brief Getter method for property name variable.
     * @return int : propertyName.
     */
    public String getPropertyName() {
        return mPropertyName;
    }

    /**
     * @brief Setter method for Property Name variable.
     * @param  mPropertyName : String type.
     */
    public void setPropertyName(String mPropertyName) {
        this.mPropertyName = mPropertyName;
    }

    /**
     * @brief Getter method for property Value variable.
     * @return String : propertyValue.
     */
    public String getPropertyValue() {
        return mPropertyValue;
    }

    /**
     * @brief Setter method for Property Value variable.
     * @param  mPropertyValue : String type.
     */
    public void setPropertyValue(String mPropertyValue) {
        this.mPropertyValue = mPropertyValue;
    }
}
