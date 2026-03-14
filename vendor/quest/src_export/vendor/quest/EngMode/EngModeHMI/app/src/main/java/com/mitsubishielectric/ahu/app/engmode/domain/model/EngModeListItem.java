/**
 * @file        EngModeListItem.java
 * @brief       EngModeListItem class holds the EngMode list parameter.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC.
 *              CORPORATION ALL RIGHTS RESERVED
 * @author      Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

/**
 * @brief EngModeListItem class holds the EngModes list parameter. This class contains the
 *        definition of members which is the part of each EngMode list item.
 */
public class EngModeListItem {

    /**
     * Variable to hold property optionlist.
     */
    private  int[] mPropertyOptionList;
    /**
     * Variable to hold property ID.
     */
    private int mPropertyId;

    /**
     * Variable to hold property name.
     */
    private String mPropertyName;

    /**
     * Variable to hold property Type.
     */
    private int mPropertyType;

    /**
     * Variable to hold property value.
     */
    private String mPropertyValue;

    /**
     * Variable to hold property Unit Id.
     */
    private int mPropertyUnitId;

    /**
     * Variable to enable or disable radio button status.
     */
    private int mPropertyStatus;

    /**
     * @brief Constructor with params.
     * @param propertyId : engMode property Id
     * @param propertyType : engMode property Type
     * @param propertyName : engMode property name
     * @param propertyValue : engMode property Value
     */
    public EngModeListItem(int propertyId, int propertyType, String propertyName, String propertyValue) {
        this.mPropertyId = propertyId;
        this.mPropertyType = propertyType;
        this.mPropertyName = propertyName;
        this.mPropertyValue = propertyValue;
    }

    /**
     * Constructor with params.
     * @param propertyId : engMode property Id
     * @param propertyType : engMode property Type
     * @param propertyValue : engMode property Value
     * @param propertyUnitId : engMode property unit Id
     */
    public EngModeListItem(int propertyId, int propertyType, String propertyValue, int propertyUnitId) {
        this.mPropertyId = propertyId;
        this.mPropertyType = propertyType;
        this.mPropertyValue = propertyValue;
        this.mPropertyUnitId = propertyUnitId;
    }

    /**
     * Constructor with params.
     * @param propertyId : engMode property Id
     * @param propertyType : engMode property Type
     * @param optionsList : engMode property option list
     * @param propertyStatus : engMode property status
     */
    public EngModeListItem(int propertyId, int propertyType, int[] optionsList, int propertyStatus) {
        this.mPropertyId = propertyId;
        this.mPropertyType = propertyType;
        this.mPropertyOptionList = optionsList.clone();
        this.mPropertyStatus = propertyStatus;
    }


    /**
     * @brief Getter method for property UnitId variable.
     * @return int : propertyType.
     */
    public int getPropertyUnitId() {
        return mPropertyUnitId;
    }

    /**
     * @brief Setter method for Property Unit variable.
     * @param  propertyUnitId : int type.
     */
    public void setPropertyUnitId(int propertyUnitId) {
        this.mPropertyUnitId = propertyUnitId;
    }

    /**
     * @brief Getter method for property Type variable.
     * @return int : propertyType.
     */
    public int getPropertyType() {
        return mPropertyType;
    }

    /**
     * @brief Setter method for Property Type variable.
     * @param  propertyType : int type.
     */
    public void setPropertyType(int propertyType) {
        this.mPropertyType = propertyType;
    }

    /**
     * @brief Getter method for property Value variable.
     * @return int : propertyValue.
     */
    public String getPropertyValue() {
        return mPropertyValue;
    }


    /**
     * @brief Setter method for Property Value variable.
     * @param  propertyValue : int type.
     */
    public void setPropertyValue(String propertyValue) {
        this.mPropertyValue = propertyValue;
    }

    /**
     * @brief Getter method for property Id variable.
     * @return int : propertyId.
     */
    public int getPropertyId() {
        return mPropertyId;
    }

    /**
     * @brief Setter method for Property Id variable.
     * @param propertyId : int type.
     */
    public void setPropertyId(int propertyId) {
        this.mPropertyId = propertyId;
    }

    /**
     * @brief Getter method for property name variable.
     * @return Property Name : String type.
     */
    public String getPropertyName() {
        return mPropertyName;
    }

    /**
     * @brief Setter method for Property name variable.
     * @param propertyName : String type.
     */
    public void setPropertyName(String propertyName) {
        this.mPropertyName = propertyName;
    }

    /**
     * @brief Getter method for property name variable.
     * @return Property Name : int array.
     */
    public int[] getPropertyOptionList() {
        return mPropertyOptionList.clone();
    }

    /**
     * @brief Setter method for Property name variable.
     * @param propertyOptionList : int array
     */
    public void setPropertyOptionList(int[] propertyOptionList) {
        this.mPropertyOptionList = propertyOptionList.clone();
    }


    /**
     * @brief Getter method for radio property status variable.
     * @return Property value : int.
     */
    public int getPropertyStatus() {
        return mPropertyStatus;
    }

    /**
     * @brief Setter method for Property status variable.
     * @param isEnable : int
     */
    public void setPropertyStatus(int isEnable) {
        this.mPropertyStatus = isEnable;
    }

}
