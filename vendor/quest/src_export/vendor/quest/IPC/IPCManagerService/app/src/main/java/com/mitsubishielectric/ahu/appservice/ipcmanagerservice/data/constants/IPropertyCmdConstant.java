/**
 * @file       IPropertyCmdConstant.java
 * @brief      Interface for IPropertyCmdConstant.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants;

import java.util.HashMap;

/**
 * @brief IPropertyCmdConstant.java: This Interface interacts with PropertyCmdConstant.
 */
public interface IPropertyCmdConstant {

    /**
     * @brief Method to get the command as per property name
     * @return HashMap:maplist
     */
    HashMap<Integer, Integer> propertyCmdMapConstant();

}
