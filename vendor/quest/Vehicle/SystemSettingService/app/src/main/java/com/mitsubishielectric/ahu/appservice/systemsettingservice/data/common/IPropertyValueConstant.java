/**
 * @file       IPropertyValueConstant.java
 * @brief      Interface for PropertyValueConstant.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common;

import android.content.Context;

import java.util.HashMap;

/**
 * @brief IPropertyValueConstant.java: This Interface interacts with PropertyValueConstant.
 */
public interface IPropertyValueConstant {

    /**
     * @brief Method to get the property value from property name
     * @return HashMap:maplist
     */
    HashMap<Integer, Integer> propertyValueMapContant();

    /**
     * @brief Method to get the Date and time properties.
     * @param context : reference to context.
     * @return HashMap : map of dateTimeList.
     */
    HashMap<Integer, Integer> dateAndTimeListConstant(Context context);
}
