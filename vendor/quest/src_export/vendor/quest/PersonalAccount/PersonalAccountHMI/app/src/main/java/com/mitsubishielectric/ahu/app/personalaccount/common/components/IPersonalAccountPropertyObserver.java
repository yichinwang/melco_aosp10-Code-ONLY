/**
 * @file        IPersonalAccountPropertyObserver.java
 * @brief       IPersonalAccountPropertyObserver class provides interface for Profile property observers.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.common.components;

/**
 * @brief IPersonalAccountPropertyObserver class provides observers needed by Profile HMI.
 */
public interface IPersonalAccountPropertyObserver {

    /**
     * @breif Interface for notify profile property change.
     * @param propertyType : Profile property type.
     * @param data : Profile property value.
     */
    void notifyPropertyChange(int propertyType, int data);
}
