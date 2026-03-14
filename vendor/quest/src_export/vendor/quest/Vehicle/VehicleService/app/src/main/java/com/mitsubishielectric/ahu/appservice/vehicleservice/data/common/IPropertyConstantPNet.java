/**
 * @file       IPropertyCfgConstant.java
 * @brief      Interface for IPropertyCfgConstant.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Swarna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.common;

import java.util.HashMap;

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

    /**
     * @brief Method to get the command as per Profile property name
     * @return HashMap:maplist
     */
    HashMap<Integer, Integer> propertyProfileCmdMapConstantPNet();


    /**
     * @brief ethod to get the cfg featureId corresponding to property name
     * @return HashMap:maplist
     */
    HashMap<Integer, Integer> propertyCfgMapUnitConstant();

    /**
     * @brief Method to get the cfg featureId corresponding to property name
     * @return HashMap: maplist
     */
    HashMap<Integer, Integer> propertyCfgMapCloudSettings();

}