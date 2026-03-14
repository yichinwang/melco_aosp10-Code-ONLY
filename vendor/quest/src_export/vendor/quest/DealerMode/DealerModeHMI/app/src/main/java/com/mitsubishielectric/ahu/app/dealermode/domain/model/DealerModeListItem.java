/**
 * @file        DealerModeListItem.java
 * @brief       DealerModeListItem class holds the DealerMode list parameter.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC.
 *              CORPORATION ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief DealerModeListItem class holds the DealerModes list parameter. This class contains the
 *        definition of members which is the part of each DealerMode list item.
 */
public class DealerModeListItem {

    /**
     * Variable to hold property ID.
     */
    private int mPropertyId;


    /**
     * Variable to hold property Value.
     */
    private String mPropertyValue = null;

    /**
     * Variable to hold property name.
     */
    private String mPropertyName;

    /**
     * Variable to hold property Type.
     */
    private int mPropertyType;

    /**
     * Variable to hold property Unit Id.
     */
    private int mPropertyUnitId;


    public DealerModeListItem(){}

    /**
     * @brief Constructor with params.
     * @param propertyId : DealerMode property Id
     * @param propertyValue : DealerMode property Value
     */

    public DealerModeListItem(int propertyId, String propertyValue) {
        this.mPropertyId = propertyId;
        this.mPropertyValue = propertyValue;
    }

    /**
     * @brief Constructor with params.
     * @param propertyId : DealerMode property Id
     * @param propertyType : DealerMode property Type
     * @param propertyName : DealerMode property name
     * @param propertyValue : DealerMode property Value
     */
    public DealerModeListItem(int propertyId, int propertyType, String propertyName, String propertyValue) {
        this.mPropertyId = propertyId;
        this.mPropertyType = propertyType;
        this.mPropertyName = propertyName;
        this.mPropertyValue = propertyValue;
    }

    /**
     * Constructor with params.
     * @param propertyId : DealerMode property Id
     * @param propertyType : DealerMode property Type
     * @param propertyValue : DealerMode property Value
     * @param propertyUnitId : DealerMode property unit Id
     */
    public DealerModeListItem(int propertyId, int propertyType, String propertyValue, int propertyUnitId) {
        this.mPropertyId = propertyId;
        this.mPropertyType = propertyType;
        this.mPropertyValue = propertyValue;
        this.mPropertyUnitId = propertyUnitId;
    }

    /**
     * @brief Getter method for property Id variable.
     * @return int : propertyId.
     */
    public int getPropertyId() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPropertyId;
    }

    /**
     * @brief Setter method for Property Id variable.
     * @param propertyId : property Id.
     */
    public void setPropertyId(int propertyId) {

        TraceLog.entryLog();
        this.mPropertyId = propertyId;
        TraceLog.exitLog();
    }


    /**
     * @brief Getter method for property value variable.
     * @return String : propertyValue.
     */
    public String getPropertyValue() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPropertyValue;
    }

    /**
     * @brief Setter method for Property Value variable.
     * @param propertyValue : property value.
     */
    public void setPropertyValue(String propertyValue) {
        TraceLog.entryLog();
        this.mPropertyValue = propertyValue;
        TraceLog.exitLog();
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
}
