/**
 * @file      IUtil.java
 * @brief     IUtil This class provides interfaces to Util class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.common.components;

import android.content.Context;

/**
 * @brief IUtil class provides interfaces to Util class.
 */
public interface IUtil {

    /**
     * @brief Interface to button type from propertyId.
     * @param propertyId : int property Id
     * @return Button type : int returns button type
     */
    int getButtonType(int propertyId);

    /**
     * @brief Interface to String from Property.
     * @param propertyId : property Id
     * @return String : resource of Property
     */
    int propertyToString(int propertyId);

    /**
     * @brief Method to get the name of the given property.
     * @param context : application context
     * @param value : value of the checkbox
     * @return String : Name of the constant.
     */
    String checkBoxToString(Context context, int value);

    /**
     * @brief Method to get the header name of the given property.
     * @param context : application context
     * @param propertyId : property Id
     * @return String : Name of the constant.
     */
    String propertyToStringHeader(Context context, int propertyId);


    /**
     * @brief Method to get engmode unit name.
     * @param context : application context
     * @param unitId : EngMode Detail Id.
     * @return Property Unit name.
     */
    String getPropertyUnitName(Context context, int unitId);

    /**
     * @brief Property to string Language
     * @param context : context of the class
     * @param propertyId : language Id
     * @return String : Language name
     */
    String propertyToStringLanguage(Context context, int propertyId);

}
