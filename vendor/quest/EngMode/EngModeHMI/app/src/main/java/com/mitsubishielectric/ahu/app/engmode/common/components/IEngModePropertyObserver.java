/**
 * @file        IEngineeringPropertyObserver.java
 * @brief       IEngineeringPropertyObserver class provides interface for EngineeringMode property
 *              observers and broadcast the changes to all observer classes.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC.
 *              CORPORATION ALL RIGHTS RESERVED
 * @author      Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.common.components;

/**
 * @brief IEngineeringPropertyObserver class provides observers needed by Engineering HMI.
 */
public interface IEngModePropertyObserver {

    /**
     * @brief Interface for notify profile property change.
     * @param propertyType : Engineering property type.
     * @param data : Engineering property value.
     */
    void notifyPropertyChange(int propertyType, int data);
}