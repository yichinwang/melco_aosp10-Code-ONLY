/**
 * @file        IDealerModePropertyObserver.java
 * @brief       IDealerModePropertyObserver class provides interface for DealerMode property
 *              observers and broadcast the changes to all observer classes.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC.
 *              CORPORATION ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.common.components;

/**
 * @brief IDealerModePropertyObserver class provides observers needed by Dealer Mode HMI.
 */
public interface IDealerModePropertyObserver {

    /**
     * @brief Interface for notify  property change.
     * @param propertyType : Dealer mode property type.
     * @param data : Dealer mode property value.
     */
    void notifyPropertyChange(int propertyType, int data);
}