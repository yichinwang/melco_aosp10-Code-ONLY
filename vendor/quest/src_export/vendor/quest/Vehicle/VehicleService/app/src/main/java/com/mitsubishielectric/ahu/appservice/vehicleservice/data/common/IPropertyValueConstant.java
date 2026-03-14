/**
 * @file       IPropertyValueConstant.java
 * @brief      Interface for PropertyValueConstant.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.common;

import java.util.HashMap;

/**
 * @brief IPropertyValueConstant.java: This Interface interacts with PropertyValueConstant.
 */
public interface IPropertyValueConstant {

    /**
     * @brief Method to get the property value from property name
     * @return HashMap:maplist
     */
    HashMap<Integer, Integer> propertyValueMapConstant();

    /**
     * @brief Interface to get Time Format default value
     * @return int : Time Format default value.
     */
    int getTimeFormatDefaultValue();
}
