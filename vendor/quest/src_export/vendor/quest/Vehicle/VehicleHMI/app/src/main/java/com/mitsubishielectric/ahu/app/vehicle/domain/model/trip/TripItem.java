/**
 * @file        TripItem.java
 * @brief       TripItem class holds the Trip list parameter
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.trip;

/**
 * @brief This class is the object of trip detail item.
 */
public class TripItem {

    /**
     * Variable to hold trip ID.
     */
    private int mTripDetailId;

    /**
     * Variable to hold property value.
     */
    private String mPropertyValue;

    /**
     * Variable to hold property unit.
     */
    private int mPropertyUnitId;

    /**
     * @brief Constructor for this class
     * @param tripDetailId : Trip Detail Id
     * @param propertyValue : Trip property value.
     * @param propertyUnit : Trip property unit.
     */
    public TripItem(int tripDetailId, String propertyValue, int propertyUnit) {
        this.mTripDetailId = tripDetailId;
        this.mPropertyValue = propertyValue;
        this.mPropertyUnitId = propertyUnit;
    }

    /**
     * @brief Getter method for Trip ID variable.
     * @return Tab ID : int type.
     */
    public int getTripDetailId() {
        return mTripDetailId;
    }

    /**
     * @brief Setter method for Trip ID variable.
     * @param tripId : int type.
     */
    public void setTripDetailId(int tripId) {
        this.mTripDetailId = tripId;
    }

    /**
     * @brief Getter method for property value variable.
     * @return Property Value : String type.
     */
    public String getPropertyValue() {
        return mPropertyValue;
    }

    /**
     * @brief Setter method for Trip ID variable.
     * @param propertyValue : String type.
     */
    public void setPropertyValue(String propertyValue) {
        this.mPropertyValue = propertyValue;
    }

    /**
     * @brief Getter method for property unit variable.
     * @return Property Unit : String type.
     */
    public int getPropertyUnitId() {
        return mPropertyUnitId;
    }

    /**
     * @brief Setter method for Trip ID variable.
     * @param propertyUnitId : String type.
     */
    public void setPropertyUnitId(int propertyUnitId) {
        this.mPropertyUnitId = propertyUnitId;
    }

}