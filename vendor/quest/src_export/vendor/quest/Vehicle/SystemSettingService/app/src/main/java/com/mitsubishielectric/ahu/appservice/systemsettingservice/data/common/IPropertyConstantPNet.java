/**
 * @file       IPropertyValueConstant.java
 * @brief      Interface for PropertyValueConstant.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Aswathi
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common;

import java.util.HashMap;

/**
 * @brief IPropertyValueConstant.java: This Interface interacts with PropertyValueConstant.
 */
public interface IPropertyConstantPNet {

    /**
     * @brief Method to get the cfg featureId corresponding to property name
     * @return HashMap:maplist
     */
    HashMap<Integer, Integer> propertyCfgMapConstant();

    /**
     * @brief Method to get the command as per property name
     * @return HashMap:maplist
     */
    HashMap<Integer, Integer> propertyCmdMapConstantPNet();
}